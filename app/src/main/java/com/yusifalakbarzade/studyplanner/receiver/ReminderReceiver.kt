package com.yusifalakbarzade.studyplanner.receiver

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.yusifalakbarzade.studyplanner.MainActivity
import com.yusifalakbarzade.studyplanner.R
import com.yusifalakbarzade.studyplanner.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        showNotification(context)

        val pendingResult = goAsync()
        val repository = SettingsRepository(context)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val (isEnabled, hour, minute) = repository.getReminderSettings()
                if (isEnabled) {
                    ReminderScheduler.scheduleDailyReminder(context, hour, minute)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context) {
        ReminderScheduler.createNotificationChannel(context)

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_book)
            .setContentTitle("Hume — Daily Check-in")
            .setContentText("Time to review your study goals, habits, and missions!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Time to review your study goals, habits, and missions!")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = NotificationManagerCompat.from(context)
        try {
            notificationManager.notify(1001, builder.build())
        } catch (_: SecurityException) {
            // Notification permission might be revoked
        }
    }
}
