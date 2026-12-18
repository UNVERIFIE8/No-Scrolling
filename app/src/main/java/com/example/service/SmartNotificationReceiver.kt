package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ScrollBirotiApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SmartNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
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
                when (intent.action) {
                    SmartNotificationScheduler.ACTION_PAUSE_ENDED -> {
                        if (prefs.notifyTimerAlertsEnabled) {
                            NotificationHelper.showPauseEndedAlert(context, prefs)
                        } else if (prefs.vibrateOnPauseEnd) {
                            SoundAndVibrationPlayer.playVibration(context, prefs.vibrationPattern)
                        }
                    }
                    SmartNotificationScheduler.ACTION_CURIOUS_WARNING -> {
                        if (prefs.notifyTimerAlertsEnabled && prefs.curiousSessionActiveUntilMs > System.currentTimeMillis()) {
                            val appName = intent.getStringExtra(SmartNotificationScheduler.EXTRA_APP_NAME).orEmpty()
                            NotificationHelper.showCuriousPreWarningAlert(context, appName, prefs)
                        }
                    }
                    SmartNotificationScheduler.ACTION_POMODORO_DONE -> {
                        if (prefs.deepFocusUntilMs > 0L) {
                            val mins = intent.getIntExtra(SmartNotificationScheduler.EXTRA_POMODORO_MINUTES, 25)
                            repository.completeFocusSession(mins)
                        }
                    }
                    SmartNotificationScheduler.ACTION_DAILY_REMINDER -> {
                        if (prefs.notifyDailyReminderEnabled) {
                            val tasks = repository.tasksFlow.first()
                            val pendingTasks = tasks.filter { !it.isCompleted }
                            val topTask = pendingTasks.firstOrNull()?.title
                            val todayBlocks = repository.observeTodayBlockedCount().first()
                            NotificationHelper.showDailyTaskReminder(
                                context = context,
                                topPendingTaskTitle = topTask,
                                pendingCount = pendingTasks.size,
                                todayBlocks = todayBlocks,
                                prefs = prefs
                            )
                            SmartNotificationScheduler.scheduleDailyTaskReminder(
                                context = context,
                                reminderMinutes = prefs.dailyReminderMinutes
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
