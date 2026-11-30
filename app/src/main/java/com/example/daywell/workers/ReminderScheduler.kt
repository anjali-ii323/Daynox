package com.example.daywell.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    const val WORK_MORNING = "daynox_reminder_morning"
    const val WORK_MIDDAY = "daynox_reminder_midday"
    const val WORK_EVENING = "daynox_reminder_evening"
    private const val LEGACY_WORK_NAME = "daywell_daily_reminder_work"

    fun scheduleReminders(
        context: Context,
        enabled: Boolean,
        mode: String = "3_TIMES",
        eveningHour: Int = 20,
        eveningMinute: Int = 30
    ) {
        val workManager = WorkManager.getInstance(context)

        // Always cancel legacy single work if any
        workManager.cancelUniqueWork(LEGACY_WORK_NAME)

        if (!enabled) {
            cancelAll(context)
            return
        }

        if (mode == "3_TIMES") {
            // Slot 1: Morning 8:30 AM
            scheduleSlot(context, WORK_MORNING, 8, 30, "MORNING")
            // Slot 2: Midday 2:00 PM (14:00)
            scheduleSlot(context, WORK_MIDDAY, 14, 0, "MIDDAY")
            // Slot 3: Evening Wrap-up (default 8:30 PM / user-chosen hour)
            scheduleSlot(context, WORK_EVENING, eveningHour, eveningMinute, "EVENING")
        } else {
            // 1_TIME mode: Only evening wrap-up
            workManager.cancelUniqueWork(WORK_MORNING)
            workManager.cancelUniqueWork(WORK_MIDDAY)
            scheduleSlot(context, WORK_EVENING, eveningHour, eveningMinute, "EVENING")
        }
    }

    private fun scheduleSlot(
        context: Context,
        workName: String,
        hour: Int,
        minute: Int,
        slotName: String
    ) {
        val workManager = WorkManager.getInstance(context)

        val now = LocalDateTime.now()
        var targetTime = now.with(LocalTime.of(hour, minute, 0))
        if (!targetTime.isAfter(now)) {
            targetTime = targetTime.plusDays(1)
        }

        val initialDelayMinutes = Duration.between(now, targetTime).toMinutes().coerceAtLeast(1)

        val inputData = workDataOf("SLOT_KEY" to slotName)

        val dailyWorkRequest = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setInputData(inputData)
            .build()

        workManager.enqueueUniquePeriodicWork(
            workName,
            ExistingPeriodicWorkPolicy.UPDATE,
            dailyWorkRequest
        )
    }

    // Compatibility overload for single-time invocations
    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
        scheduleReminders(context, enabled = true, mode = "3_TIMES", eveningHour = hour, eveningMinute = minute)
    }

    fun cancelReminder(context: Context) {
        cancelAll(context)
    }

    fun cancelAll(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(WORK_MORNING)
        workManager.cancelUniqueWork(WORK_MIDDAY)
        workManager.cancelUniqueWork(WORK_EVENING)
        workManager.cancelUniqueWork(LEGACY_WORK_NAME)
    }
}
