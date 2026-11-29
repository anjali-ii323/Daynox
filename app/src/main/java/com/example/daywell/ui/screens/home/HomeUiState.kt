package com.example.daywell.ui.screens.home

import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.domain.model.WordOfTheDay
import java.time.LocalDate

data class HomeUiState(
    val isLoading: Boolean = true,
    val activities: List<ActivityWithStats> = emptyList(),
    val wordOfTheDay: WordOfTheDay? = null,
    val today: LocalDate = LocalDate.now(),
    val userName: String = "",
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val showReminderDialog: Boolean = false,
    val weekStartsOn: String = "Monday"
)
