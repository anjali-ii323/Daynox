package com.example.daywell.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.daywell.MainActivity
import com.example.daywell.R
import com.example.daywell.data.local.dao.ActivityDao
import com.example.daywell.data.local.dao.ActivityRecordDao
import com.example.daywell.preferences.DataStoreManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ReminderWorkerEntryPoint {
        fun activityDao(): ActivityDao
        fun activityRecordDao(): ActivityRecordDao
        fun dataStoreManager(): DataStoreManager
    }

    companion object {
        const val CHANNEL_ID = "daynox_reminders_channel_v2"
        const val LEGACY_CHANNEL_ID = "daywell_reminders_channel"
    }

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                ReminderWorkerEntryPoint::class.java
            )
            val activityDao = entryPoint.activityDao()
            val activityRecordDao = entryPoint.activityRecordDao()
            val dataStoreManager = entryPoint.dataStoreManager()

            // Verify reminders are still enabled
            val isEnabled = dataStoreManager.reminderEnabled.first()
            if (!isEnabled) {
                return Result.success()
            }

            val userId = dataStoreManager.userUid.first()
            if (userId.isBlank()) {
                return Result.success()
            }
            val slot = inputData.getString("SLOT_KEY") ?: "EVENING"
            val today = LocalDate.now()
            val todayStr = today.toString()
            val dayOfWeek = today.dayOfWeek.value // 1 (Mon) to 7 (Sun)

            val activeActivities = activityDao.getAllActiveActivitiesDirect(userId)
            val scheduledToday = activeActivities.filter { activity ->
                val days = activity.scheduledDaysOfWeek.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()
                    .ifEmpty { setOf(1, 2, 3, 4, 5, 6, 7) }
                days.contains(dayOfWeek)
            }

            val recordsToday = activityRecordDao.getRecordsForDateDirect(todayStr, userId)
            val completedTodayIds = recordsToday.map { it.activityId }.toSet()

            val totalScheduled = scheduledToday.size
            val completedCount = scheduledToday.count { completedTodayIds.contains(it.id) }
            val pendingCount = (totalScheduled - completedCount).coerceAtLeast(0)

            when (slot) {
                "MORNING" -> {
                    if (totalScheduled == 0) {
                        showNotification(
                            context = context,
                            title = "Daynox • Own Your Day",
                            message = "Start your morning with focus. Create your first practice to build streaks!",
                            notificationId = 1001
                        )
                    } else if (pendingCount == 0) {
                        // Already finished early; skip silently
                    } else {
                        showNotification(
                            context = context,
                            title = "Daynox • Morning Intentions",
                            message = "Good morning! You have $totalScheduled ${if (totalScheduled == 1) "practice" else "practices"} to complete today. Start strong!",
                            notificationId = 1001
                        )
                    }
                }
                "MIDDAY" -> {
                    if (totalScheduled > 0 && pendingCount > 0) {
                        val msg = if (completedCount > 0) {
                            "$completedCount done, $pendingCount to go. Take a quick moment now to keep your momentum alive!"
                        } else {
                            "Halfway through the day! Take a moment for your $pendingCount daily ${if (pendingCount == 1) "practice" else "practices"}."
                        }
                        showNotification(
                            context = context,
                            title = "Daynox • Midday Momentum",
                            message = msg,
                            notificationId = 1002
                        )
                    }
                }
                else -> { // "EVENING"
                    if (totalScheduled == 0) {
                        showNotification(
                            context = context,
                            title = "Daynox",
                            message = "Wind down your evening and plan tomorrow's habits to own your day.",
                            notificationId = 1003
                        )
                    } else if (pendingCount == 0) {
                        showNotification(
                            context = context,
                            title = "Daynox • Streak Protected!",
                            message = "You owned today! 100% of your practices completed. Enjoy your evening rest.",
                            notificationId = 1003
                        )
                    } else {
                        showNotification(
                            context = context,
                            title = "Daynox • Protect Your Streak",
                            message = "Only $pendingCount ${if (pendingCount == 1) "practice remains" else "practices remain"} today. Check it off before midnight!",
                            notificationId = 1003
                        )
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daynox Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Smart daily practice and streak reminders"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF3D5A45.toInt())
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setBadgeIconType(NotificationCompat.BADGE_ICON_NONE)
            .setNumber(0)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
