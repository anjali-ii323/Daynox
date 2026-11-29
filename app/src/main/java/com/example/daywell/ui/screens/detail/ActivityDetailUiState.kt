package com.example.daywell.ui.screens.detail

import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.domain.model.StreakInsights
import java.time.LocalDate
import java.time.YearMonth

enum class DetailDialog {
    NONE,
    WEEKLY_PLAN,
    STREAK_INSIGHTS,
    EDIT_ACTIVITY,
    VIEW_PHOTO,
    DELETE_CONFIRM
}

data class ActivityDetailUiState(
    val isLoading: Boolean = true,
    val activityWithStats: ActivityWithStats? = null,
    val streakInsights: StreakInsights? = null,
    val currentMonth: YearMonth = YearMonth.now(),
    val monthlyRecords: Map<LocalDate, ActivityRecord> = emptyMap(),
    val selectedDate: LocalDate = LocalDate.now(),
    val activeDialog: DetailDialog = DetailDialog.NONE,
    val selectedPhotoPath: String? = null,
    val isArchivedOrDeleted: Boolean = false
)
