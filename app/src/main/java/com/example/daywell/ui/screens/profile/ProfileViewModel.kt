package com.example.daywell.ui.screens.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.daywell.data.repository.ActivityRepository
import com.example.daywell.data.repository.AuthRepository
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.preferences.DataStoreManager
import com.example.daywell.workers.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val isLoggedIn: Boolean = false,
    val memberSinceText: String = "Mindful Member",
    val avatarUri: String = "",
    val customPhotoUri: String? = null,
    val weekStartsOn: String = "Monday",
    val lastBackup: String = "Active",
    val isSyncing: Boolean = false,
    val showEditDialog: Boolean = false,
    val backupSuccessMessage: String? = null,
    val backupIsError: Boolean = false,
    val currentStreak: Int = 0,
    val completionRate: Int = 0,
    val totalCheckins: Int = 0,
    val reminderEnabled: Boolean = true,
    val reminderMode: String = "3_TIMES",
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val hapticEnabled: Boolean = true,
    val showReminderDialog: Boolean = false,
    val exportDataJson: String? = null,
    val activePractices: List<ActivityWithStats> = emptyList(),
    val isDeletingAccount: Boolean = false,
    val deleteAccountError: String? = null
)

private data class AccountInfo(
    val name: String,
    val email: String,
    val isLoggedIn: Boolean,
    val avatarUri: String
)

private data class ReminderPrefs(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val mode: String
)

private data class PreferencesInfo(
    val reminderEnabled: Boolean,
    val reminderMode: String,
    val reminderHour: Int,
    val reminderMinute: Int,
    val hapticEnabled: Boolean,
    val weekStartsOn: String
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val authRepository: AuthRepository,
    private val activityRepository: ActivityRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _showEditDialog = MutableStateFlow(false)
    private val _showReminderDialog = MutableStateFlow(false)
    private val _exportDataJson = MutableStateFlow<String?>(null)
    private val _backupStatus = MutableStateFlow<Pair<String?, Boolean>>(null to false)
    private val _isSyncing = MutableStateFlow(false)
    private val _deleteAccountState = MutableStateFlow<Pair<Boolean, String?>>(false to null)
    private val _logoutEvent = MutableSharedFlow<Unit>()
    val logoutEvent = _logoutEvent.asSharedFlow()

    private val accountInfoFlow = combine(
        dataStoreManager.userName,
        dataStoreManager.userEmail,
        dataStoreManager.isLoggedIn,
        dataStoreManager.userAvatar
    ) { name, email, loggedIn, avatar ->
        AccountInfo(name, email, loggedIn, avatar)
    }

    private val reminderPrefsFlow = combine(
        dataStoreManager.reminderEnabled,
        dataStoreManager.reminderHour,
        dataStoreManager.reminderMinute,
        dataStoreManager.reminderMode
    ) { enabled, hour, min, mode ->
        ReminderPrefs(enabled, hour, min, mode)
    }

    private val preferencesInfoFlow = combine(
        reminderPrefsFlow,
        dataStoreManager.hapticEnabled,
        dataStoreManager.weekStartsOn
    ) { reminder, haptic, weekStarts ->
        PreferencesInfo(
            reminderEnabled = reminder.enabled,
            reminderMode = reminder.mode,
            reminderHour = reminder.hour,
            reminderMinute = reminder.minute,
            hapticEnabled = haptic,
            weekStartsOn = weekStarts
        )
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        accountInfoFlow,
        preferencesInfoFlow,
        activityRepository.getAllActivitiesWithStats(),
        combine(
            combine(dataStoreManager.lastBackup, _isSyncing) { backup, syncing -> backup to syncing },
            _showEditDialog,
            _showReminderDialog,
            _exportDataJson,
            _backupStatus
        ) { backupPair, showEdit, showReminder, exportJson, statusPair ->
            DialogsAndStatus(
                lastBackup = backupPair.first,
                isSyncing = backupPair.second,
                showEditDialog = showEdit,
                showReminderDialog = showReminder,
                exportDataJson = exportJson,
                backupSuccessMessage = statusPair.first,
                backupIsError = statusPair.second
            )
        },
        _deleteAccountState
    ) { account, prefs, activities, dialogs, deleteState ->
        val maxStreak = activities.maxOfOrNull { it.currentStreak } ?: 0
        val totalCheckinsCount = activities.sumOf { it.totalCompletions }
        val completedCount = activities.count { it.completedToday }
        val rate = if (activities.isNotEmpty()) {
            ((completedCount.toFloat() / activities.size) * 100).toInt()
        } else 0

        val customPhotoPath = findLatestCustomAvatarFile()?.absolutePath
        val creationTimestamp = authRepository.getAccountCreationTimestamp()
        val memberSinceLabel = if (creationTimestamp != null && creationTimestamp > 0L) {
            val formatted = Instant.ofEpochMilli(creationTimestamp)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH))
            "Member since $formatted"
        } else {
            "Mindful Member"
        }

        ProfileUiState(
            name = account.name,
            email = account.email,
            isLoggedIn = account.isLoggedIn,
            memberSinceText = memberSinceLabel,
            avatarUri = account.avatarUri,
            customPhotoUri = customPhotoPath,
            weekStartsOn = prefs.weekStartsOn,
            lastBackup = dialogs.lastBackup,
            isSyncing = dialogs.isSyncing,
            showEditDialog = dialogs.showEditDialog,
            backupSuccessMessage = dialogs.backupSuccessMessage,
            backupIsError = dialogs.backupIsError,
            currentStreak = maxStreak,
            completionRate = rate,
            totalCheckins = totalCheckinsCount,
            reminderEnabled = prefs.reminderEnabled,
            reminderMode = prefs.reminderMode,
            reminderHour = prefs.reminderHour,
            reminderMinute = prefs.reminderMinute,
            hapticEnabled = prefs.hapticEnabled,
            showReminderDialog = dialogs.showReminderDialog,
            exportDataJson = dialogs.exportDataJson,
            activePractices = activities.filter { !it.activity.isArchived },
            isDeletingAccount = deleteState.first,
            deleteAccountError = deleteState.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )

    fun setUserAvatar(avatar: String) {
        viewModelScope.launch {
            dataStoreManager.setUserAvatar(avatar)
        }
    }

    private fun findLatestCustomAvatarFile(): File? {
        val avatarFiles = context.filesDir.listFiles { _, name ->
            name == "user_profile_avatar.jpg" || (name.startsWith("user_profile_avatar_") && name.endsWith(".jpg") && !name.contains("_raw"))
        }
        return avatarFiles?.filter { it.exists() && it.length() > 0L }?.maxByOrNull { it.lastModified() }
    }

    fun getRawAvatarFile(): File? {
        val raw = File(context.filesDir, "user_profile_avatar_raw.jpg")
        if (raw.exists() && raw.length() > 0L) return raw
        return findLatestCustomAvatarFile()
    }

    suspend fun prepareRawImageForCrop(sourceUri: Uri): File? = withContext(Dispatchers.IO + NonCancellable) {
        try {
            val rawFile = File(context.filesDir, "user_profile_avatar_raw.jpg")
            val copiedBytes = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                rawFile.outputStream().use { output ->
                    val bytes = input.copyTo(output)
                    output.flush()
                    try {
                        output.fd.sync()
                    } catch (_: Exception) {
                    }
                    bytes
                }
            } ?: 0L
            if (copiedBytes > 0L && rawFile.exists() && rawFile.length() > 0L) rawFile else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun decodeSampledBitmap(path: String, maxDimension: Int = 2048): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var inSampleSize = 1
        while (bounds.outWidth / inSampleSize > maxDimension || bounds.outHeight / inSampleSize > maxDimension) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return BitmapFactory.decodeFile(path, opts)
    }

    fun cropAndSaveAvatar(
        sourceFile: File,
        scale: Float,
        panX: Float,
        panY: Float,
        viewportSizePx: Float
    ) {
        viewModelScope.launch(Dispatchers.IO + NonCancellable) {
            try {
                var bitmap = decodeSampledBitmap(sourceFile.absolutePath) ?: return@launch
                bitmap = rotateBitmapIfRequired(bitmap, sourceFile.absolutePath)

                val w = bitmap.width.toFloat()
                val h = bitmap.height.toFloat()

                // Base scale maps the bitmap into the square viewport via ContentScale.Fit
                val baseScale = minOf(viewportSizePx / w, viewportSizePx / h)
                val totalScale = baseScale * scale

                // Diameter of viewport in bitmap coordinates
                val cropDiameterBitmap = viewportSizePx / totalScale

                // Center of the crop in bitmap coordinates:
                val centerX = w / 2f - (panX / totalScale)
                val centerY = h / 2f - (panY / totalScale)

                val cropLeft = centerX - cropDiameterBitmap / 2f
                val cropTop = centerY - cropDiameterBitmap / 2f

                // High quality square output bitmap (1080x1080)
                val outputSize = 1080
                val outputBitmap = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(outputBitmap)

                // 1. Fill background with dark backdrop #141816 (matching crop preview)
                canvas.drawColor(Color.parseColor("#141816"))

                // 2. Draw the bitmap mapped onto the output canvas
                val s = outputSize.toFloat() / cropDiameterBitmap
                val destLeft = (0f - cropLeft) * s
                val destTop = (0f - cropTop) * s
                val destRight = destLeft + w * s
                val destBottom = destTop + h * s

                val destRect = RectF(destLeft, destTop, destRight, destBottom)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(bitmap, null, destRect, paint)

                val outputFile = File(context.filesDir, "user_profile_avatar_${System.currentTimeMillis()}.jpg")
                outputFile.outputStream().use { out ->
                    outputBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    out.flush()
                    try {
                        out.fd.sync()
                    } catch (_: Exception) {
                    }
                }

                if (outputFile.exists() && outputFile.length() > 0L) {
                    dataStoreManager.setUserAvatar(outputFile.absolutePath)
                    context.filesDir.listFiles { _, name ->
                        (name == "user_profile_avatar.jpg" || (name.startsWith("user_profile_avatar_") && name.endsWith(".jpg") && !name.contains("_raw"))) &&
                            name != outputFile.name
                    }?.forEach { oldFile ->
                        oldFile.delete()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun rotateBitmapIfRequired(bitmap: Bitmap, path: String): Bitmap {
        return try {
            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                else -> return bitmap
            }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }

    fun removeAvatar() {
        viewModelScope.launch(Dispatchers.IO + NonCancellable) {
            dataStoreManager.setUserAvatar("")
            context.filesDir.listFiles { _, name ->
                name == "user_profile_avatar.jpg" ||
                    (name.startsWith("user_profile_avatar_") && name.endsWith(".jpg"))
            }?.forEach { file ->
                if (file.exists()) file.delete()
            }
        }
    }

    fun setWeekStartsOn(weekStartsOn: String) {
        viewModelScope.launch {
            dataStoreManager.setWeekStartsOn(weekStartsOn)
        }
    }

    fun openEditProfile() {
        _showEditDialog.update { true }
    }

    fun closeEditProfile() {
        _showEditDialog.update { false }
    }

    fun openReminderDialog() {
        _showReminderDialog.update { true }
    }

    fun closeReminderDialog() {
        _showReminderDialog.update { false }
    }

    fun setReminderSettings(enabled: Boolean, mode: String = "3_TIMES") {
        viewModelScope.launch {
            dataStoreManager.setReminderEnabled(enabled)
            dataStoreManager.setReminderMode(mode)
            dataStoreManager.setReminderTime(20, 0)
            ReminderScheduler.scheduleReminders(context, enabled, mode)
            _showReminderDialog.update { false }
        }
    }

    fun toggleHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setHapticEnabled(enabled)
        }
    }

    fun saveProfile(name: String) {
        viewModelScope.launch {
            authRepository.updateUserProfile(name)
            _showEditDialog.update { false }
        }
    }

    fun triggerBackup() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            _backupStatus.value = null to false
            val result = activityRepository.syncNow()
            _isSyncing.value = false
            if (result.isSuccess) {
                val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm"))
                dataStoreManager.updateBackupStatus("Synced: $nowStr")
                _backupStatus.value = "Habits & streaks synced to your cloud account." to false
            } else {
                val msg = result.exceptionOrNull()?.localizedMessage ?: "Sync failed. Please try again."
                _backupStatus.value = msg to true
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            activityRepository.clearSyncCache()
            authRepository.logout()
            _logoutEvent.emit(Unit)
        }
    }

    fun clearDeleteAccountError() {
        _deleteAccountState.update { it.first to null }
    }

    fun deleteAccount(password: String) {
        if (_deleteAccountState.value.first) return
        viewModelScope.launch {
            _deleteAccountState.value = true to null
            val result = authRepository.deleteAccount(password)
            if (result.isSuccess) {
                val uid = result.getOrNull().orEmpty()
                activityRepository.clearLocalUserData(uid)
                ReminderScheduler.scheduleReminders(context, false, "3_TIMES")
                withContext(Dispatchers.IO) {
                    context.filesDir.listFiles { _, name ->
                        name == "user_profile_avatar.jpg" ||
                            (name.startsWith("user_profile_avatar_") && name.endsWith(".jpg"))
                    }?.forEach { if (it.exists()) it.delete() }
                }
                _deleteAccountState.value = false to null
                _logoutEvent.emit(Unit)
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Failed to delete account."
                _deleteAccountState.value = false to errorMsg
            }
        }
    }

    val archivedActivities: StateFlow<List<ActivityWithStats>> = activityRepository
        .getArchivedActivitiesWithStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun unarchiveActivity(activityId: Int) {
        viewModelScope.launch {
            activityRepository.unarchiveActivity(activityId)
        }
    }

    fun deleteActivity(activityId: Int) {
        viewModelScope.launch {
            activityRepository.deleteActivity(activityId)
        }
    }
}

private data class DialogsAndStatus(
    val lastBackup: String,
    val isSyncing: Boolean,
    val showEditDialog: Boolean,
    val showReminderDialog: Boolean,
    val exportDataJson: String?,
    val backupSuccessMessage: String?,
    val backupIsError: Boolean
)