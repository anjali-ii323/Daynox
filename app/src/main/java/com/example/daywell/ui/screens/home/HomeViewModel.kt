package com.example.daywell.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.imageLoader
import coil.request.ImageRequest
import com.example.daywell.data.repository.ActivityRepository
import com.example.daywell.data.repository.AuthRepository
import com.example.daywell.data.repository.WordOfTheDayRepository
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.preferences.DataStoreManager
import com.example.daywell.workers.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

private data class ReminderSettings(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val mode: String
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val authRepository: AuthRepository,
    private val wordOfTheDayRepository: WordOfTheDayRepository,
    private val dataStoreManager: DataStoreManager,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _showReminderDialog = MutableStateFlow(false)

    private val reminderSettingsFlow = combine(
        dataStoreManager.reminderEnabled,
        dataStoreManager.reminderHour,
        dataStoreManager.reminderMinute,
        dataStoreManager.reminderMode
    ) { enabled, hour, minute, mode ->
        ReminderSettings(enabled, hour, minute, mode)
    }

    init {
        viewModelScope.launch {
            activityRepository.ensureUserDataSynced()
            activityRepository.deduplicateActivities()
            activityRepository.restoreOrphanedProofPhotos()
            preloadCurrentMonthThumbnails()

            val enabled = dataStoreManager.reminderEnabled.first()
            val mode = dataStoreManager.reminderMode.first()
            ReminderScheduler.scheduleReminders(context, enabled, mode)
        }
    }

    private fun preloadCurrentMonthThumbnails() {
        viewModelScope.launch(Dispatchers.IO) {
            val uris = activityRepository.getCurrentMonthPhotoUris()
            val imageLoader = context.imageLoader
            for (path in uris) {
                val request = ImageRequest.Builder(context)
                    .data(File(path))
                    .size(120)
                    .build()
                imageLoader.enqueue(request)
            }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        activityRepository.getAllActivitiesWithStats(),
        reminderSettingsFlow,
        combine(
            dataStoreManager.userName,
            authRepository.currentUser
        ) { storedName, currentUser ->
            currentUser?.displayName?.takeIf { it.isNotBlank() } ?: storedName
        },
        dataStoreManager.weekStartsOn,
        _showReminderDialog
    ) { activities, reminder, userName, weekStarts, showDialog ->
        HomeUiState(
            isLoading = false,
            activities = activities,
            wordOfTheDay = wordOfTheDayRepository.getWordOfTheDay(LocalDate.now()),
            today = LocalDate.now(),
            userName = userName,
            reminderEnabled = reminder.enabled,
            reminderMode = reminder.mode,
            reminderHour = reminder.hour,
            reminderMinute = reminder.minute,
            showReminderDialog = showDialog,
            weekStartsOn = weekStarts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun toggleActivityCompletion(activityId: Int) {
        viewModelScope.launch {
            activityRepository.toggleTodayCompletion(activityId)
        }
    }

    fun toggleDateCompletion(activityId: Int, date: LocalDate) {
        if (date != LocalDate.now()) return // Strict Today-Only rule
        viewModelScope.launch {
            activityRepository.toggleDateCompletion(activityId, date)
        }
    }

    fun attachPhotoProof(activityId: Int, date: LocalDate, sourceUri: android.net.Uri) {
        if (date != LocalDate.now()) return // Strict Today-Only rule
        viewModelScope.launch(NonCancellable) {
            val savedPath = com.example.daywell.util.PhotoStorageHelper.saveProofPhoto(
                context = context,
                sourceUri = sourceUri,
                activityId = activityId,
                dateStr = date.toString()
            )
            if (savedPath != null) {
                activityRepository.attachPhotoProof(activityId, date, savedPath)
                preloadCurrentMonthThumbnails()
            }
        }
    }

    fun getMonthlyRecords(activityId: Int, yearMonth: java.time.YearMonth) =
        activityRepository.getMonthlyRecords(activityId, yearMonth)

    val archivedActivities: StateFlow<List<ActivityWithStats>> = activityRepository
        .getArchivedActivitiesWithStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun archiveActivity(activityId: Int) {
        viewModelScope.launch {
            activityRepository.archiveActivity(activityId)
        }
    }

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

    fun openReminderSettings() {
        _showReminderDialog.update { true }
    }

    fun closeReminderSettings() {
        _showReminderDialog.update { false }
    }

    fun updateReminderSettings(enabled: Boolean, mode: String = "3_TIMES") {
        viewModelScope.launch {
            dataStoreManager.setReminderEnabled(enabled)
            dataStoreManager.setReminderMode(mode)
            dataStoreManager.setReminderTime(20, 0)
            ReminderScheduler.scheduleReminders(context, enabled, mode)
            _showReminderDialog.update { false }
        }
    }
}
