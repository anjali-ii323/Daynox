package com.example.daywell.data.repository

import com.example.daywell.domain.model.User
import com.example.daywell.preferences.DataStoreManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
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

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            val isLoggedIn = dataStoreManager.isLoggedIn.first()
            val uid = dataStoreManager.userUid.first()
            val name = dataStoreManager.userName.first()
            val email = dataStoreManager.userEmail.first()

            val firebaseUser = if (isFirebaseConfigured()) auth?.currentUser else null
            if (firebaseUser != null) {
                val user = User(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: email,
                    displayName = firebaseUser.displayName ?: name
                )
                _currentUser.value = user
                dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid)
            } else if (isLoggedIn && uid.isNotEmpty()) {
                _currentUser.value = User(uid = uid, email = email, displayName = name)
            }
        }
    }

    fun isCloudAuthEnabled(): Boolean {
        return isFirebaseConfigured() && auth != null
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
        return _currentUser.value?.uid ?: (if (isFirebaseConfigured()) auth?.currentUser?.uid else null) ?: ""
    }

    suspend fun register(name: String, email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            if (isFirebaseConfigured() && auth != null) {
                try {
                    val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
                    val firebaseUser = authResult.user ?: throw Exception("User creation failed.")

                    // Update display name
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(name.trim())
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()

                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: email.trim(),
                        displayName = name.trim()
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
                    return@withContext Result.success(user)
                } catch (firebaseEx: Exception) {
                    val msg = firebaseEx.message ?: ""
                    val isConfigIssue = msg.contains("API key not valid", ignoreCase = true) ||
                        msg.contains("internal error", ignoreCase = true) ||
                        msg.contains("network error", ignoreCase = true)

                    if (!isConfigIssue) {
                        return@withContext Result.failure(firebaseEx)
                    }
                }
            }

            // Local offline user creation
            val existingEmail = dataStoreManager.userEmail.first()
            val existingUid = dataStoreManager.userUid.first()
            if (existingEmail.isNotBlank() && existingEmail.equals(email.trim(), ignoreCase = true)) {
                return@withContext Result.failure(Exception("An account with this email already exists. Please log in instead."))
            }

            val finalUid = "user_${UUID.randomUUID().toString().take(12)}"
            val user = User(
                uid = finalUid,
                email = email.trim(),
                displayName = name.trim()
            )
            _currentUser.value = user
            dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            if (isFirebaseConfigured() && auth != null) {
                try {
                    val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
                    val firebaseUser = authResult.user ?: throw Exception("Login failed.")

                    val user = User(
                        uid = firebaseUser.uid,
                        email = firebaseUser.email ?: email.trim(),
                        displayName = firebaseUser.displayName ?: dataStoreManager.userName.first().ifBlank { "Member" }
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
                    return@withContext Result.success(user)
                } catch (firebaseEx: Exception) {
                    val msg = firebaseEx.message ?: ""
                    val isConfigIssue = msg.contains("API key not valid", ignoreCase = true) ||
                        msg.contains("internal error", ignoreCase = true) ||
                        msg.contains("network error", ignoreCase = true)

                    if (!isConfigIssue) {
                        return@withContext Result.failure(firebaseEx)
                    }
                }
            }

            // Local offline login
            val savedEmail = dataStoreManager.userEmail.first()
            val savedPassword = dataStoreManager.userPassword.first()
            val savedUid = dataStoreManager.userUid.first()
            val savedName = dataStoreManager.userName.first()

            if (savedEmail.isNotBlank()) {
                if (savedEmail.equals(email.trim(), ignoreCase = true)) {
                    if (savedPassword.isNotEmpty() && savedPassword != password) {
                        return@withContext Result.failure(Exception("Incorrect password."))
                    }
                    val user = User(
                        uid = savedUid.ifBlank { "user_${UUID.randomUUID().toString().take(12)}" },
                        email = savedEmail,
                        displayName = savedName.ifBlank { "Member" }
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
                    Result.success(user)
                } else {
                    val newUid = "user_${UUID.randomUUID().toString().take(12)}"
                    val user = User(
                        uid = newUid,
                        email = email.trim(),
                        displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                    )
                    _currentUser.value = user
                    dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
                    Result.success(user)
                }
            } else {
                val newUid = "user_${UUID.randomUUID().toString().take(12)}"
                val user = User(
                    uid = newUid,
                    email = email.trim(),
                    displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                )
                _currentUser.value = user
                dataStoreManager.saveUserProfile(user.displayName, user.email, user.uid, password)
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            if (isCloudAuthEnabled()) {
                auth!!.sendPasswordResetEmail(cleanEmail).await()
                return@withContext Result.success(Unit)
            }
            Result.failure(
                Exception("Cloud email reset requires Firebase configuration (replace placeholder google-services.json).")
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetLocalPassword(email: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim()
            val savedEmail = dataStoreManager.userEmail.first()
            if (savedEmail.isBlank() || !savedEmail.equals(cleanEmail, ignoreCase = true)) {
                return@withContext Result.failure(
                    Exception("No local account found for \"$cleanEmail\" on this device.")
                )
            }
            if (newPassword.length < 6) {
                return@withContext Result.failure(
                    Exception("New password must be at least 6 characters.")
                )
            }
            dataStoreManager.updateLocalPassword(newPassword)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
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
