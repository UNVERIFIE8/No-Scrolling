package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object SmartNotificationScheduler {

    const val ACTION_PAUSE_ENDED = "com.example.action.PAUSE_ENDED"
    const val ACTION_CURIOUS_WARNING = "com.example.action.CURIOUS_WARNING"
    const val ACTION_POMODORO_DONE = "com.example.action.POMODORO_DONE"
    const val ACTION_DAILY_REMINDER = "com.example.action.DAILY_REMINDER"

    const val EXTRA_APP_NAME = "extra_app_name"
    const val EXTRA_POMODORO_MINUTES = "extra_pomodoro_minutes"

    private const val REQ_PAUSE_ENDED = 2001
    private const val REQ_CURIOUS_WARNING = 2002
    private const val REQ_POMODORO_DONE = 2003
    private const val REQ_DAILY_REMINDER = 2004

    fun schedulePauseEndAlert(context: Context, triggerAtMs: Long) {
        if (triggerAtMs <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            action = ACTION_PAUSE_ENDED
        }
        scheduleOneShot(context, REQ_PAUSE_ENDED, triggerAtMs, intent)
    }

    fun cancelPauseEndAlert(context: Context) {
        cancelAlarm(context, REQ_PAUSE_ENDED, ACTION_PAUSE_ENDED)
    }

    fun scheduleCuriousWarningAlert(context: Context, triggerAtMs: Long, appName: String) {
        if (triggerAtMs <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            action = ACTION_CURIOUS_WARNING
            putExtra(EXTRA_APP_NAME, appName)
        }
        scheduleOneShot(context, REQ_CURIOUS_WARNING, triggerAtMs, intent)
    }

    fun cancelCuriousWarningAlert(context: Context) {
        cancelAlarm(context, REQ_CURIOUS_WARNING, ACTION_CURIOUS_WARNING)
    }

    fun schedulePomodoroEndAlert(context: Context, triggerAtMs: Long, durationMinutes: Int) {
        if (triggerAtMs <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            action = ACTION_POMODORO_DONE
            putExtra(EXTRA_POMODORO_MINUTES, durationMinutes)
        }
        scheduleOneShot(context, REQ_POMODORO_DONE, triggerAtMs, intent)
    }

    fun cancelPomodoroEndAlert(context: Context) {
        cancelAlarm(context, REQ_POMODORO_DONE, ACTION_POMODORO_DONE)
    }

    fun scheduleDailyTaskReminder(context: Context, reminderMinutes: Int, nowMs: Long = System.currentTimeMillis()) {
        val triggerAtMs = computeNextDailyTriggerMs(nowMs, reminderMinutes)
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        scheduleOneShot(context, REQ_DAILY_REMINDER, triggerAtMs, intent)
    }

    fun cancelDailyTaskReminder(context: Context) {
        cancelAlarm(context, REQ_DAILY_REMINDER, ACTION_DAILY_REMINDER)
    }

    fun computeNextDailyTriggerMs(nowMs: Long, reminderMinutes: Int): Long {
        val hour = (reminderMinutes / 60).coerceIn(0, 23)
        val minute = (reminderMinutes % 60).coerceIn(0, 59)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    private fun scheduleOneShot(
        context: Context,
        requestCode: Int,
        triggerAtMs: Long,
        intent: Intent
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
    }

    private fun cancelAlarm(context: Context, requestCode: Int, action: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SmartNotificationReceiver::class.java).apply {
            this.action = action
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
