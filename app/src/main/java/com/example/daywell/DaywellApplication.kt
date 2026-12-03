package com.example.daywell

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.daywell.workers.ReminderWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DaywellApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.deleteNotificationChannel(ReminderWorker.LEGACY_CHANNEL_ID)
            val channel = NotificationChannel(
                ReminderWorker.CHANNEL_ID,
                "Daynox Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily activity streak reminders"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
}
