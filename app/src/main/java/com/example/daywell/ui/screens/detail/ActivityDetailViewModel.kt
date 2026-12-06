package com.example.daywell.ui.screens.detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.daywell.data.repository.ActivityRepository
import com.example.daywell.ui.components.buildCalendarWeeks
import com.example.daywell.util.PhotoStorageHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

private data class LocalUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val activeDialog: DetailDialog = DetailDialog.NONE,
    val selectedPhotoPath: String? = null,
    val isArchivedOrDeleted: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActivityDetailViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    savedStateHandle: SavedStateHandle,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    val activityId: Int = checkNotNull(savedStateHandle.get<Int>("activityId"))

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _activeDialog = MutableStateFlow(DetailDialog.NONE)
    private val _selectedPhotoPath = MutableStateFlow<String?>(null)
    private val _isArchivedOrDeleted = MutableStateFlow(false)

    private val monthlyRecordsFlow = _currentMonth.flatMapLatest { month ->
        activityRepository.getMonthlyRecords(activityId, month)
    }

    private val localStateFlow = combine(
        _currentMonth,
        _selectedDate,
        _activeDialog,
        _selectedPhotoPath,
        _isArchivedOrDeleted
    ) { month, date, dialog, photoPath, isArchived ->
        LocalUiState(
            currentMonth = month,
            selectedDate = date,
            activeDialog = dialog,
            selectedPhotoPath = photoPath,
            isArchivedOrDeleted = isArchived
        )
    }

    private val _uiState = MutableStateFlow(ActivityDetailUiState())
    val uiState: StateFlow<ActivityDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            combine(
                activityRepository.getActivityDetailData(activityId),
                monthlyRecordsFlow,
                localStateFlow
            ) { (stats, insights), records, local ->
                val today = LocalDate.now()
                val weeks = buildCalendarWeeks(local.currentMonth, records, today)
                val selectedValidPhoto = records[local.selectedDate]
                    ?.photoUri
                    ?.takeIf { File(it).exists() }

                ActivityDetailUiState(
                    isLoading = stats == null && !local.isArchivedOrDeleted,
                    activityWithStats = stats,
                    streakInsights = insights,
                    currentMonth = local.currentMonth,
                    monthlyRecords = records,
                    calendarWeeks = weeks,
                    selectedDate = local.selectedDate,
                    selectedDateValidPhotoUri = selectedValidPhoto,
                    activeDialog = local.activeDialog,
                    selectedPhotoPath = local.selectedPhotoPath,
                    isArchivedOrDeleted = local.isArchivedOrDeleted
                )
            }.collect { computedState ->
                _uiState.value = computedState
            }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _selectedDate.update { date }
        val record = uiState.value.monthlyRecords[date]
        if (record?.photoUri != null) {
            _selectedPhotoPath.update { record.photoUri }
            _activeDialog.update { DetailDialog.VIEW_PHOTO }
        }
    }

    fun previousMonth() {
        _currentMonth.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        _currentMonth.update { it.plusMonths(1) }
    }

    fun toggleDateCompletion(date: LocalDate) {
        if (date != LocalDate.now()) return // Strict Today-Only lock
        viewModelScope.launch {
            activityRepository.toggleDateCompletion(activityId, date)
        }
    }

    fun attachPhotoProof(date: LocalDate, sourceUri: Uri) {
        if (date != LocalDate.now()) return // Strict Today-Only lock
        viewModelScope.launch(NonCancellable) {
            val savedPath = PhotoStorageHelper.saveProofPhoto(
                context = context,
                sourceUri = sourceUri,
                activityId = activityId,
                dateStr = date.toString()
            )
            if (savedPath != null) {
                activityRepository.attachPhotoProof(activityId, date, savedPath)
            }
        }
    }

    fun removePhotoProof(date: LocalDate) {
        viewModelScope.launch {
            val record = uiState.value.monthlyRecords[date]
            if (record?.photoUri != null) {
                PhotoStorageHelper.deleteProofPhoto(record.photoUri)
            }
            PhotoStorageHelper.deleteAllProofPhotosForDate(context, activityId, date.toString())
            activityRepository.removePhotoProof(activityId, date)
            if (_activeDialog.value == DetailDialog.VIEW_PHOTO) {
                _activeDialog.update { DetailDialog.NONE }
            }
        }
    }

    fun showDialog(dialog: DetailDialog) {
        _activeDialog.update { dialog }
    }

    fun dismissDialog() {
        _activeDialog.update { DetailDialog.NONE }
    }

    fun viewPhoto(photoPath: String, date: LocalDate) {
        _selectedPhotoPath.update { photoPath }
        _selectedDate.update { date }
        _activeDialog.update { DetailDialog.VIEW_PHOTO }
    }

    fun updateWeeklyPlan(targetDays: Int, scheduledDays: Set<Int>) {
        val currentActivity = uiState.value.activityWithStats?.activity ?: return
        viewModelScope.launch {
            activityRepository.updateActivity(
                id = currentActivity.id,
                name = currentActivity.name,
                description = currentActivity.description,
                targetDaysPerWeek = targetDays,
                scheduledDays = scheduledDays,
                category = currentActivity.category
            )
            dismissDialog()
        }
    }

    fun updateActivity(name: String, description: String, category: String) {
        val currentActivity = uiState.value.activityWithStats?.activity ?: return
        viewModelScope.launch {
            activityRepository.updateActivity(
                id = currentActivity.id,
                name = name,
                description = description,
                targetDaysPerWeek = currentActivity.targetDaysPerWeek,
                scheduledDays = currentActivity.scheduledDaysOfWeek,
                category = category
            )
            dismissDialog()
        }
    }

    fun archiveActivity() {
        viewModelScope.launch {
            activityRepository.archiveActivity(activityId)
            _isArchivedOrDeleted.update { true }
            dismissDialog()
        }
    }

    fun deleteActivity() {
        viewModelScope.launch {
            activityRepository.deleteActivity(activityId)
            _isArchivedOrDeleted.update { true }
            dismissDialog()
        }
    }
}
