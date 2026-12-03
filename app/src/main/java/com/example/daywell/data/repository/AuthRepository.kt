package com.example.daywell.data.repository

import com.example.daywell.domain.model.User
import com.example.daywell.preferences.DataStoreManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val dataStoreManager: DataStoreManager
) {
    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        null
    }

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _currentUser = MutableStateFlow<User?>(buildInitialFirebaseUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        repoScope.launch {
            val isLoggedIn = dataStoreManager.isLoggedIn.first()
            val uid = dataStoreManager.userUid.first()
            val savedName = dataStoreManager.userName.first()
            val savedEmail = dataStoreManager.userEmail.first()

            val firebaseUser = if (isFirebaseConfigured()) auth?.currentUser else null
            if (firebaseUser != null) {
                val fbEmail = firebaseUser.email ?: savedEmail
                var resolvedName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: savedName.takeIf {
                        it.isNotBlank() && (savedEmail.isBlank() || savedEmail.equals(fbEmail, ignoreCase = true))
                    }

                if (resolvedName.isNullOrBlank()) {
                    resolvedName = fetchCloudDisplayName(firebaseUser.uid)
                }

                val finalName = resolvedName?.takeIf { it.isNotBlank() }
                    ?: fallbackNameFromEmail(fbEmail)

                val user = User(
                    uid = firebaseUser.uid,
                    email = fbEmail,
                    displayName = finalName
                )
                _currentUser.value = user
                dataStoreManager.saveUserProfile(finalName, fbEmail, firebaseUser.uid)

                if (firebaseUser.displayName.isNullOrBlank() && finalName.isNotBlank()) {
                    try {
                        firebaseUser.updateProfile(
                            UserProfileChangeRequest.Builder().setDisplayName(finalName).build()
                        ).await()
                    } catch (_: Exception) {
                    }
                }
            } else if (isLoggedIn && uid.isNotEmpty() && !isFirebaseConfigured()) {
                _currentUser.value = User(uid = uid, email = savedEmail, displayName = savedName)
            }
        }
    }

    private fun buildInitialFirebaseUser(): User? {
        if (!isFirebaseConfigured()) return null
        val fb = auth?.currentUser ?: return null
        return User(
            uid = fb.uid,
            email = fb.email ?: "",
            displayName = fb.displayName ?: ""
        )
    }

    private fun fallbackNameFromEmail(email: String): String {
        val prefix = email.substringBefore("@").trim()
        return if (prefix.isNotEmpty()) {
            prefix.replaceFirstChar { it.uppercase() }
        } else {
            "Member"
        }
    }

    private suspend fun fetchCloudDisplayName(uid: String): String? {
        if (!isFirebaseConfigured() || firestore == null) return null
        return try {
            withTimeoutOrNull(2500L) {
                val doc = firestore.collection("users").document(uid).get().await()
                doc.getString("displayName")?.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun pushCloudProfileAsync(uid: String, displayName: String, email: String) {
        if (!isFirebaseConfigured() || firestore == null) return
        repoScope.launch {
            try {
                firestore.collection("users").document(uid)
                    .set(
                        mapOf(
                            "displayName" to displayName,
                            "email" to email,
                            "updatedAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    private fun isFirebaseConfigured(): Boolean {
        return try {
            val app = FirebaseApp.getInstance()
            val apiKey = app.options.apiKey
            apiKey.isNotBlank() &&
                !apiKey.contains("Placeholder", ignoreCase = true) &&
                !apiKey.contains("Dummy", ignoreCase = true) &&
                !apiKey.contains("000000")
        } catch (e: Exception) {
            false
        }
    }

    fun isUserLoggedIn(): Boolean {
        return _currentUser.value != null || (isFirebaseConfigured() && auth?.currentUser != null)
    }

    fun getCurrentUserId(): String {
        return _currentUser.value?.uid
            ?: (if (isFirebaseConfigured()) auth?.currentUser?.uid else null)
            ?: ""
    }

    suspend fun register(name: String, email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim()
            val cleanEmail = email.trim()

            if (isFirebaseConfigured() && auth != null) {
                return@withContext try {
                    val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                    val firebaseUser = authResult.user ?: throw Exception("User creation failed.")

                    if (cleanName.isNotEmpty()) {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(cleanName)
                            .build()
                        try {
                            firebaseUser.updateProfile(profileUpdates).await()
                        } catch (_: Exception) {
                        }
                    }

                    val finalName = cleanName.ifBlank { fallbackNameFromEmail(cleanEmail) }
                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: cleanEmail,
                        displayName = finalName
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid)
                    pushCloudProfileAsync(user.uid, user.displayName, user.email)
                    Result.success(user)
                } catch (firebaseEx: Exception) {
                    Result.failure(firebaseEx)
                }
            }

            Result.failure(Exception("Authentication service is unavailable. Please check your connection and try again."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()

            if (isFirebaseConfigured() && auth != null) {
                return@withContext try {
                    val authResult = auth.signInWithEmailAndPassword(cleanEmail, password).await()
                    val firebaseUser = authResult.user ?: throw Exception("Login failed.")

                    val savedName = dataStoreManager.userName.first()
                    val savedEmail = dataStoreManager.userEmail.first()

                    var resolvedName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    if (resolvedName.isNullOrBlank()) {
                        resolvedName = fetchCloudDisplayName(firebaseUser.uid)
                    }
                    if (resolvedName.isNullOrBlank() &&
                        savedName.isNotBlank() &&
                        savedEmail.equals(cleanEmail, ignoreCase = true)
                    ) {
                        resolvedName = savedName
                    }
                    val finalName = resolvedName?.takeIf { it.isNotBlank() }
                        ?: fallbackNameFromEmail(cleanEmail)

                    if (firebaseUser.displayName.isNullOrBlank() && finalName.isNotBlank()) {
                        try {
                            firebaseUser.updateProfile(
                                UserProfileChangeRequest.Builder().setDisplayName(finalName).build()
                            ).await()
                        } catch (_: Exception) {
                        }
                    }

                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: cleanEmail,
                        displayName = finalName
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid)
                    pushCloudProfileAsync(user.uid, user.displayName, user.email)
                    Result.success(user)
                } catch (firebaseEx: Exception) {
                    Result.failure(firebaseEx)
                }
            }

            Result.failure(Exception("Authentication service is unavailable. Please check your connection and try again."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(name: String) = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val currentUid = getCurrentUserId()

        val existing = _currentUser.value
        val verifiedEmail = (if (isFirebaseConfigured()) auth?.currentUser?.email else null)
            ?.takeIf { it.isNotBlank() }
            ?: existing?.email
            ?: ""

        val updatedUser = User(
            uid = currentUid.ifBlank { existing?.uid ?: "" },
            email = verifiedEmail,
            displayName = cleanName.ifBlank { existing?.displayName ?: "" }
        )
        _currentUser.value = updatedUser
        dataStoreManager.saveUserProfile(updatedUser.displayName, updatedUser.email, updatedUser.uid)

        if (isFirebaseConfigured() && auth?.currentUser != null) {
            val fbUser = auth.currentUser!!
            if (cleanName.isNotBlank()) {
                try {
                    fbUser.updateProfile(
                        UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                    ).await()
                } catch (_: Exception) {
                }
            }
            pushCloudProfileAsync(fbUser.uid, updatedUser.displayName, updatedUser.email)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            FirebaseAuth.getInstance().sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is com.google.firebase.auth.FirebaseAuthInvalidUserException ->
                    "No account found with this email address."
                is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                    "Please enter a valid email address."
                else -> e.localizedMessage ?: "Failed to send reset link. Please try again."
            }
            Result.failure(Exception(message, e))
        }
    }

    fun getAccountCreationTimestamp(): Long? {
        return try {
            if (isFirebaseConfigured()) auth?.currentUser?.metadata?.creationTimestamp else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteAccount(password: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!isFirebaseConfigured() || auth == null) {
                return@withContext Result.failure(Exception("Account service is unavailable."))
            }
            val fbUser = auth.currentUser
                ?: return@withContext Result.failure(Exception("No signed-in account found."))

            val uid = fbUser.uid
            val email = fbUser.email
            if (email.isNullOrBlank()) {
                return@withContext Result.failure(Exception("Account email could not be verified."))
            }

            // Re-authenticate before destructive delete so Firebase Auth & Firestore delete cleanly
            val credential = EmailAuthProvider.getCredential(email, password)
            fbUser.reauthenticate(credential).await()

            // Remove cloud user data while still authenticated
            firestore?.let { db ->
                try {
                    val userDocRef = db.collection("users").document(uid)
                    val activities = userDocRef.collection("activities").get().await()
                    for (doc in activities.documents) {
                        doc.reference.delete().await()
                    }
                    val records = userDocRef.collection("records").get().await()
                    for (doc in records.documents) {
                        doc.reference.delete().await()
                    }
                    userDocRef.delete().await()
                } catch (_: Exception) {
                }
            }

            fbUser.delete().await()
            _currentUser.value = null
            dataStoreManager.clearAccountData()
            Result.success(uid)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseAuthInvalidCredentialsException -> "Incorrect password. Please try again."
                else -> e.localizedMessage ?: "Failed to delete account. Please try again."
            }
            Result.failure(Exception(message, e))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try {
            if (isFirebaseConfigured()) {
                auth?.signOut()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _currentUser.value = null
        dataStoreManager.clearSession()
    }
}
