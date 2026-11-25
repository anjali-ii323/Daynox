package com.example.daywell.domain.model

import java.time.LocalDate

data class ActivityItem(
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val targetDaysPerWeek: Int = 7,
    val scheduledDaysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon .. 7=Sun
    val category: String = "Personal Growth",
    val iconName: String = "routine"
)

data class ActivityRecord(
    val id: Long = 0,
    val activityId: Int,
    val date: LocalDate,
    val completedAt: Long = System.currentTimeMillis(),
    val photoUri: String? = null,
    val note: String? = null
)

data class ActivityWithStats(
    val activity: ActivityItem,
    val currentStreak: Int,
    val longestStreak: Int,
    val completedToday: Boolean,
    val todayRecord: ActivityRecord? = null,
    val weeklyCompletionCount: Int = 0,
    val weeklyTarget: Int = 7,
    val completionRateThisWeek: Float = 0f,
    val totalCompletions: Int = 0
)

data class StreakInsights(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCompletions: Int,
    val weeklyCompletionRate: Float,
    val monthlyCompletionRate: Float,
    val bestDayOfWeek: String,
    val recordsByDate: Map<LocalDate, ActivityRecord>
)

data class WordOfTheDay(
    val word: String,
    val pronunciation: String,
    val meaning: String,
    val example: String
)
