package com.yusifalakbarzade.studyplanner.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yusifalakbarzade.studyplanner.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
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
    }
}
