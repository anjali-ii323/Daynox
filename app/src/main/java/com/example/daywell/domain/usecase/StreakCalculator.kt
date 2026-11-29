package com.example.daywell.domain.usecase

import com.example.daywell.domain.model.ActivityItem
import com.example.daywell.domain.model.ActivityRecord
import com.example.daywell.domain.model.ActivityWithStats
import com.example.daywell.domain.model.StreakInsights
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object StreakCalculator {

    fun calculateStats(
        activity: ActivityItem,
        records: List<ActivityRecord>,
        today: LocalDate = LocalDate.now()
    ): ActivityWithStats {
        val recordMap = records.associateBy { it.date }
        val recordDates = recordMap.keys
        val completedToday = recordDates.contains(today)
        val todayRecord = recordMap[today]

        val currentStreak = computeCurrentStreak(activity, recordDates, today)
        val longestStreak = computeLongestStreak(activity, recordDates, today).coerceAtLeast(currentStreak)

        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

        val weeklyCompletionCount = recordDates.count { !it.isBefore(monday) && !it.isAfter(sunday) }
        val target = activity.targetDaysPerWeek.coerceIn(1, 7)
        val completionRateThisWeek = (weeklyCompletionCount.toFloat() / target).coerceIn(0f, 1f)

        return ActivityWithStats(
            activity = activity,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            completedToday = completedToday,
            todayRecord = todayRecord,
            weeklyCompletionCount = weeklyCompletionCount,
            weeklyTarget = target,
            completionRateThisWeek = completionRateThisWeek,
            totalCompletions = records.size
        )
    }

    fun computeStreakInsights(
        activity: ActivityItem,
        records: List<ActivityRecord>,
        today: LocalDate = LocalDate.now()
    ): StreakInsights {
        val recordMap = records.associateBy { it.date }
        val recordDates = recordMap.keys

        val currentStreak = computeCurrentStreak(activity, recordDates, today)
        val longestStreak = computeLongestStreak(activity, recordDates, today).coerceAtLeast(currentStreak)

        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val weeklyCompletions = recordDates.count { !it.isBefore(monday) && !it.isAfter(sunday) }
        val weeklyRate = (weeklyCompletions.toFloat() / activity.targetDaysPerWeek.coerceIn(1, 7)).coerceIn(0f, 1f)

        val firstDayOfMonth = today.with(TemporalAdjusters.firstDayOfMonth())
        val daysInMonthSoFar = today.dayOfMonth
        val monthlyCompletions = recordDates.count { !it.isBefore(firstDayOfMonth) && !it.isAfter(today) }
        val monthlyRate = if (daysInMonthSoFar > 0) {
            (monthlyCompletions.toFloat() / daysInMonthSoFar).coerceIn(0f, 1f)
        } else 0f

        // Best Day of Week
        val dayCountMap = mutableMapOf<DayOfWeek, Int>()
        for (date in recordDates) {
            val dow = date.dayOfWeek
            dayCountMap[dow] = (dayCountMap[dow] ?: 0) + 1
        }
        val bestDow = dayCountMap.maxByOrNull { it.value }?.key?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "None yet"

        return StreakInsights(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalCompletions = records.size,
            weeklyCompletionRate = weeklyRate,
            monthlyCompletionRate = monthlyRate,
            bestDayOfWeek = bestDow,
            recordsByDate = recordMap
        )
    }

    private fun computeCurrentStreak(
        activity: ActivityItem,
        recordDates: Set<LocalDate>,
        today: LocalDate
    ): Int {
        val scheduledDays = if (activity.scheduledDaysOfWeek.isEmpty()) {
            setOf(1, 2, 3, 4, 5, 6, 7)
        } else {
            activity.scheduledDaysOfWeek
        }

        var streak = 0
        val isTodayDone = recordDates.contains(today)

        val startCheckDate: LocalDate
        if (isTodayDone) {
            streak = 1
            startCheckDate = today.minusDays(1)
        } else {
            // If today is not done, check if today is a scheduled day.
            // If today is scheduled and not done yet, the streak isn't broken yet if yesterday was completed.
            startCheckDate = today.minusDays(1)
        }

        var checkDay = startCheckDate
        // Bound lookback to at most 1000 days or until streak breaks
        var lookback = 0
        while (lookback < 1000) {
            val dow = checkDay.dayOfWeek.value
            val isScheduled = scheduledDays.contains(dow)
            val isDone = recordDates.contains(checkDay)

            if (isScheduled) {
                if (isDone) {
                    streak++
                    checkDay = checkDay.minusDays(1)
                } else {
                    // Missed a scheduled day; streak breaks here
                    break
                }
            } else {
                // Not scheduled
                if (isDone) {
                    streak++
                }
                // Missed non-scheduled day does NOT break streak
                checkDay = checkDay.minusDays(1)
            }
            lookback++
        }

        return streak
    }

    private fun computeLongestStreak(
        activity: ActivityItem,
        recordDates: Set<LocalDate>,
        today: LocalDate
    ): Int {
        if (recordDates.isEmpty()) return 0

        val scheduledDays = if (activity.scheduledDaysOfWeek.isEmpty()) {
            setOf(1, 2, 3, 4, 5, 6, 7)
        } else {
            activity.scheduledDaysOfWeek
        }

        val sortedDates = recordDates.sorted()
        val earliest = sortedDates.first()

        var maxStreak = 0
        var runningStreak = 0

        var currentDay = earliest
        while (!currentDay.isAfter(today)) {
            val dow = currentDay.dayOfWeek.value
            val isScheduled = scheduledDays.contains(dow)
            val isDone = recordDates.contains(currentDay)

            if (isDone) {
                runningStreak++
                if (runningStreak > maxStreak) {
                    maxStreak = runningStreak
                }
            } else if (isScheduled) {
                runningStreak = 0
            }
            // Non-scheduled days that aren't completed don't reset runningStreak

            currentDay = currentDay.plusDays(1)
        }

        return maxStreak
    }
}

