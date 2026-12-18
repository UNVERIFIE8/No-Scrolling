package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ScrollBirotiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? ScrollBirotiApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        val repository = app.container.shieldRepository
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = repository.prefsFlow.first()
                val now = System.currentTimeMillis()
                if (prefs.notifyDailyReminderEnabled) {
                    SmartNotificationScheduler.scheduleDailyTaskReminder(
                        context = context,
                        reminderMinutes = prefs.dailyReminderMinutes,
                        nowMs = now
                    )
                }
                if (prefs.notifyTimerAlertsEnabled && prefs.pauseUntilEpochMs > now) {
                    SmartNotificationScheduler.schedulePauseEndAlert(
                        context = context,
                        triggerAtMs = prefs.pauseUntilEpochMs
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
