package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.GlobalShieldPrefs
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.AppStringsCatalog

object NotificationHelper {

    const val CHANNEL_STATUS = "scroll_biroti_status"
    const val CHANNEL_TIMER_ALERTS = "scroll_biroti_timer_alerts_custom"
    const val CHANNEL_DAILY_REMINDERS = "scroll_biroti_daily_reminders_custom"

    private const val PAUSE_STATUS_NOTIFICATION_ID = 1001
    private const val PAUSE_ENDED_NOTIFICATION_ID = 1002
    private const val CURIOUS_WARNING_NOTIFICATION_ID = 1003
    private const val POMODORO_DONE_NOTIFICATION_ID = 1004
    private const val DAILY_REMINDER_NOTIFICATION_ID = 1005
    private const val TEST_NOTIFICATION_ID = 1006

    fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannels(
        context: Context,
        strings: AppStrings = AppStringsCatalog.forLanguage(AppLanguage.ENGLISH)
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            val statusChannel = NotificationChannel(
                CHANNEL_STATUS,
                strings.chStatusName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = strings.chStatusDesc
                setSound(null, null)
                enableVibration(false)
            }

            // Custom sound & waveform vibration are driven by SoundAndVibrationPlayer
            // so user edits in Settings take effect immediately without OS channel caching.
            val timerAlertChannel = NotificationChannel(
                CHANNEL_TIMER_ALERTS,
                strings.chTimerName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = strings.chTimerDesc
                setSound(null, null)
                enableVibration(false)
            }

            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY_REMINDERS,
                strings.chDailyName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.chDailyDesc
                setSound(null, null)
                enableVibration(false)
            }

            manager.createNotificationChannels(listOf(statusChannel, timerAlertChannel, dailyChannel))
        }
    }

    fun showPauseNotification(
        context: Context,
        minutes: Int,
        strings: AppStrings = AppStringsCatalog.forLanguage(AppLanguage.ENGLISH)
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context, strings)

        val notification = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(strings.notifPauseTitle)
            .setContentText(strings.fmt(strings.notifPauseBody, minutes))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, null, 10))
            .build()

        safeNotify(context, PAUSE_STATUS_NOTIFICATION_ID, notification)
    }

    fun cancelPauseNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(PAUSE_STATUS_NOTIFICATION_ID)
    }

    fun showPauseEndedAlert(context: Context, prefs: GlobalShieldPrefs) {
        cancelPauseNotification(context)
        SoundAndVibrationPlayer.playAlertFeedback(context, prefs, isPauseEnd = true)

        if (!hasNotificationPermission(context)) return
        val s = AppStringsCatalog.forLanguage(prefs.appLanguage)
        ensureChannels(context, s)

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(s.notifPauseEndTitle)
            .setContentText(s.notifPauseEndBody)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, "home", 11))
            .build()

        safeNotify(context, PAUSE_ENDED_NOTIFICATION_ID, notification)
    }

    fun showCuriousPreWarningAlert(context: Context, appName: String, prefs: GlobalShieldPrefs) {
        SoundAndVibrationPlayer.playAlertFeedback(context, prefs, isPauseEnd = false)

        if (!hasNotificationPermission(context)) return
        val s = AppStringsCatalog.forLanguage(prefs.appLanguage)
        ensureChannels(context, s)

        val label = appName.ifBlank { s.socialAppFallback }
        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(s.notifCuriousWarnTitle)
            .setContentText(s.fmt(s.notifCuriousWarnBody, label))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, "focus", 12))
            .build()

        safeNotify(context, CURIOUS_WARNING_NOTIFICATION_ID, notification)
    }

    fun showPomodoroCompletedAlert(context: Context, durationMinutes: Int, prefs: GlobalShieldPrefs) {
        SoundAndVibrationPlayer.playAlertFeedback(context, prefs, isPauseEnd = false)

        if (!hasNotificationPermission(context)) return
        val s = AppStringsCatalog.forLanguage(prefs.appLanguage)
        ensureChannels(context, s)

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(s.notifPomodoroTitle)
            .setContentText(s.fmt(s.notifPomodoroBody, durationMinutes))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, "focus", 13))
            .build()

        safeNotify(context, POMODORO_DONE_NOTIFICATION_ID, notification)
    }

    fun showDailyTaskReminder(
        context: Context,
        topPendingTaskTitle: String?,
        pendingCount: Int,
        todayBlocks: Int,
        prefs: GlobalShieldPrefs
    ) {
        SoundAndVibrationPlayer.playAlertFeedback(context, prefs, isPauseEnd = false)

        if (!hasNotificationPermission(context)) return
        val s = AppStringsCatalog.forLanguage(prefs.appLanguage)
        ensureChannels(context, s)

        val title: String
        val body: String
        if (!topPendingTaskTitle.isNullOrBlank()) {
            title = s.fmt(s.notifDailyPendingTitle, pendingCount)
            body = s.fmt(s.notifDailyPendingBody, topPendingTaskTitle)
        } else {
            title = s.notifDailyEmptyTitle
            body = if (todayBlocks > 0) {
                s.fmt(s.notifDailyEmptyBodyWithBlocks, todayBlocks)
            } else {
                s.notifDailyEmptyBodyDefault
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, "focus", 14))
            .build()

        safeNotify(context, DAILY_REMINDER_NOTIFICATION_ID, notification)
    }

    fun showTestNotification(context: Context, prefs: GlobalShieldPrefs) {
        SoundAndVibrationPlayer.playAlertFeedback(context, prefs, isPauseEnd = true)

        if (!hasNotificationPermission(context)) return
        val s = AppStringsCatalog.forLanguage(prefs.appLanguage)
        ensureChannels(context, s)

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERTS)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentTitle(s.notifTestTitle)
            .setContentText(
                s.fmt(
                    s.notifTestBody,
                    s.soundTitle(prefs.soundPreset),
                    s.vibrationTitle(prefs.vibrationPattern)
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(createOpenTabIntent(context, "focus", 15))
            .build()

        safeNotify(context, TEST_NOTIFICATION_ID, notification)
    }

    private fun safeNotify(context: Context, notificationId: Int, notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked concurrently by the user.
        }
    }

    private fun createOpenTabIntent(context: Context, tab: String?, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (tab != null) {
                putExtra(MainActivity.EXTRA_START_TAB, tab)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
