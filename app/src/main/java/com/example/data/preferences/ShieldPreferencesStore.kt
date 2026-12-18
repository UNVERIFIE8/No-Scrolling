package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.ShieldMode
import com.example.data.model.VibrationPatternOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Context.shieldDataStore: DataStore<Preferences> by preferencesDataStore(name = "scroll_biroti_prefs")

class ShieldPreferencesStore(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val GLOBAL_MODE = stringPreferencesKey("global_mode")
        val PAUSE_UNTIL_MS = longPreferencesKey("pause_until_ms")
        val CURIOUS_DAILY_LIMIT = intPreferencesKey("curious_daily_limit")
        val CURIOUS_DURATION_MINUTES = intPreferencesKey("curious_duration_minutes")
        val CURIOUS_USED_TODAY = intPreferencesKey("curious_used_today")
        val CURIOUS_LAST_RESET_DATE = stringPreferencesKey("curious_last_reset_date")
        val CURIOUS_SESSION_UNTIL_MS = longPreferencesKey("curious_session_until_ms")
        val CURIOUS_SESSION_PACKAGE = stringPreferencesKey("curious_session_package")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_START_MINUTES = intPreferencesKey("schedule_start_minutes")
        val SCHEDULE_END_MINUTES = intPreferencesKey("schedule_end_minutes")
        // v2 keys
        val FOCUS_XP = intPreferencesKey("focus_xp")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STREAK_DATE = stringPreferencesKey("last_streak_date")
        val EARNED_CURIOUS_CREDITS = intPreferencesKey("earned_curious_credits")
        val WORK_TO_UNLOCK_ENABLED = booleanPreferencesKey("work_to_unlock_enabled")
        val STRICT_LOCK_ENABLED = booleanPreferencesKey("strict_lock_enabled")
        val DEEP_FOCUS_UNTIL_MS = longPreferencesKey("deep_focus_until_ms")
        val TOTAL_TASKS_COMPLETED = intPreferencesKey("total_tasks_completed")
        val TOTAL_SESSIONS_COMPLETED = intPreferencesKey("total_sessions_completed")
        val TOTAL_BLOCKS_LIFETIME = intPreferencesKey("total_blocks_lifetime")
        // Notification keys
        val NOTIFY_TIMER_ALERTS = booleanPreferencesKey("notify_timer_alerts")
        val NOTIFY_POMODORO_END = booleanPreferencesKey("notify_pomodoro_end")
        val NOTIFY_DAILY_REMINDER = booleanPreferencesKey("notify_daily_reminder")
        val DAILY_REMINDER_MINUTES = intPreferencesKey("daily_reminder_minutes")
        // Sound & Vibration keys
        val SOUND_PRESET = stringPreferencesKey("sound_preset")
        val CUSTOM_SOUND_URI = stringPreferencesKey("custom_sound_uri")
        val CUSTOM_SOUND_LABEL = stringPreferencesKey("custom_sound_label")
        val VIBRATION_PATTERN = stringPreferencesKey("vibration_pattern")
        val VIBRATE_ON_PAUSE_END = booleanPreferencesKey("vibrate_on_pause_end")
        val PREPOPULATED_APPS_CLEARED = booleanPreferencesKey("prepopulated_apps_cleared_v1")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val prefsFlow: Flow<GlobalShieldPrefs> = context.shieldDataStore.data.map { prefs ->
        GlobalShieldPrefs(
            isMasterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            globalMode = runCatching {
                ShieldMode.valueOf(prefs[Keys.GLOBAL_MODE] ?: ShieldMode.FULL_BLOCK.name)
            }.getOrDefault(ShieldMode.FULL_BLOCK),
            pauseUntilEpochMs = prefs[Keys.PAUSE_UNTIL_MS] ?: 0L,
            curiousDailyLimit = prefs[Keys.CURIOUS_DAILY_LIMIT] ?: 3,
            curiousDurationMinutes = prefs[Keys.CURIOUS_DURATION_MINUTES] ?: 2,
            curiousUsedToday = prefs[Keys.CURIOUS_USED_TODAY] ?: 0,
            curiousLastResetDate = prefs[Keys.CURIOUS_LAST_RESET_DATE] ?: "",
            curiousSessionActiveUntilMs = prefs[Keys.CURIOUS_SESSION_UNTIL_MS] ?: 0L,
            curiousSessionPackage = prefs[Keys.CURIOUS_SESSION_PACKAGE] ?: "",
            scheduleEnabled = prefs[Keys.SCHEDULE_ENABLED] ?: false,
            scheduleStartMinutes = prefs[Keys.SCHEDULE_START_MINUTES] ?: (23 * 60),
            scheduleEndMinutes = prefs[Keys.SCHEDULE_END_MINUTES] ?: (7 * 60),
            focusXp = prefs[Keys.FOCUS_XP] ?: 0,
            currentStreakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastActiveStreakDate = prefs[Keys.LAST_STREAK_DATE] ?: "",
            earnedCuriousCredits = prefs[Keys.EARNED_CURIOUS_CREDITS] ?: 0,
            workToUnlockEnabled = prefs[Keys.WORK_TO_UNLOCK_ENABLED] ?: true,
            strictLockEnabled = prefs[Keys.STRICT_LOCK_ENABLED] ?: false,
            deepFocusUntilMs = prefs[Keys.DEEP_FOCUS_UNTIL_MS] ?: 0L,
            totalTasksCompleted = prefs[Keys.TOTAL_TASKS_COMPLETED] ?: 0,
            totalFocusSessionsCompleted = prefs[Keys.TOTAL_SESSIONS_COMPLETED] ?: 0,
            totalBlocksLifetime = prefs[Keys.TOTAL_BLOCKS_LIFETIME] ?: 0,
            notifyTimerAlertsEnabled = prefs[Keys.NOTIFY_TIMER_ALERTS] ?: true,
            notifyPomodoroEndEnabled = prefs[Keys.NOTIFY_POMODORO_END] ?: true,
            notifyDailyReminderEnabled = prefs[Keys.NOTIFY_DAILY_REMINDER] ?: true,
            dailyReminderMinutes = prefs[Keys.DAILY_REMINDER_MINUTES] ?: (9 * 60),
            soundPreset = runCatching {
                NotificationSoundPreset.valueOf(prefs[Keys.SOUND_PRESET] ?: NotificationSoundPreset.DEFAULT.name)
            }.getOrDefault(NotificationSoundPreset.DEFAULT),
            customSoundUri = prefs[Keys.CUSTOM_SOUND_URI] ?: "",
            customSoundLabel = prefs[Keys.CUSTOM_SOUND_LABEL] ?: "",
            vibrationPattern = runCatching {
                VibrationPatternOption.valueOf(prefs[Keys.VIBRATION_PATTERN] ?: VibrationPatternOption.DOUBLE.name)
            }.getOrDefault(VibrationPatternOption.DOUBLE),
            vibrateOnPauseEnd = prefs[Keys.VIBRATE_ON_PAUSE_END] ?: true,
            themeMode = runCatching {
                AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
            }.getOrDefault(AppThemeMode.SYSTEM),
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
        )
    }

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.MASTER_ENABLED] = enabled
            if (!enabled) {
                prefs[Keys.PAUSE_UNTIL_MS] = 0L
            }
        }
    }

    suspend fun setGlobalMode(mode: ShieldMode) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.GLOBAL_MODE] = mode.name
        }
    }

    suspend fun startPauseTimer(durationMinutes: Int, nowMs: Long = System.currentTimeMillis()) {
        val untilMs = nowMs + durationMinutes.coerceAtLeast(1) * 60_000L
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.MASTER_ENABLED] = true
            prefs[Keys.PAUSE_UNTIL_MS] = untilMs
        }
    }

    suspend fun cancelPauseTimer() {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.PAUSE_UNTIL_MS] = 0L
        }
    }

    suspend fun setCuriousConfig(dailyLimit: Int, durationMinutes: Int) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.CURIOUS_DAILY_LIMIT] = dailyLimit.coerceIn(1, 10)
            prefs[Keys.CURIOUS_DURATION_MINUTES] = durationMinutes.coerceIn(1, 15)
        }
    }

    suspend fun setWorkToUnlockEnabled(enabled: Boolean) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.WORK_TO_UNLOCK_ENABLED] = enabled
        }
    }

    suspend fun setStrictLockEnabled(enabled: Boolean) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.STRICT_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setNotificationSettings(
        timerAlertsEnabled: Boolean,
        pomodoroEndEnabled: Boolean,
        dailyReminderEnabled: Boolean,
        dailyReminderMinutes: Int
    ) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_TIMER_ALERTS] = timerAlertsEnabled
            prefs[Keys.NOTIFY_POMODORO_END] = pomodoroEndEnabled
            prefs[Keys.NOTIFY_DAILY_REMINDER] = dailyReminderEnabled
            prefs[Keys.DAILY_REMINDER_MINUTES] = dailyReminderMinutes.coerceIn(0, 24 * 60 - 1)
        }
    }

    suspend fun setSoundAndVibration(
        soundPreset: NotificationSoundPreset,
        customSoundUri: String,
        customSoundLabel: String,
        vibrationPattern: VibrationPatternOption,
        vibrateOnPauseEnd: Boolean
    ) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.SOUND_PRESET] = soundPreset.name
            prefs[Keys.CUSTOM_SOUND_URI] = customSoundUri
            prefs[Keys.CUSTOM_SOUND_LABEL] = customSoundLabel
            prefs[Keys.VIBRATION_PATTERN] = vibrationPattern.name
            prefs[Keys.VIBRATE_ON_PAUSE_END] = vibrateOnPauseEnd
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }

    suspend fun startDeepFocusLock(durationMinutes: Int, nowMs: Long = System.currentTimeMillis()) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.DEEP_FOCUS_UNTIL_MS] = nowMs + durationMinutes.coerceAtLeast(1) * 60_000L
            prefs[Keys.PAUSE_UNTIL_MS] = 0L
            prefs[Keys.CURIOUS_SESSION_UNTIL_MS] = 0L
        }
    }

    suspend fun clearDeepFocusLock() {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.DEEP_FOCUS_UNTIL_MS] = 0L
        }
    }

    suspend fun clearExpiredCuriousSession() {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.CURIOUS_SESSION_UNTIL_MS] = 0L
            prefs[Keys.CURIOUS_SESSION_PACKAGE] = ""
        }
    }

    suspend fun consumeCuriousAllowance(
        packageName: String,
        todayKey: String,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        var granted = false
        context.shieldDataStore.edit { prefs ->
            val limit = prefs[Keys.CURIOUS_DAILY_LIMIT] ?: 3
            val durationMin = prefs[Keys.CURIOUS_DURATION_MINUTES] ?: 2
            val workToUnlock = prefs[Keys.WORK_TO_UNLOCK_ENABLED] ?: true
            val credits = prefs[Keys.EARNED_CURIOUS_CREDITS] ?: 0
            val lastDate = prefs[Keys.CURIOUS_LAST_RESET_DATE] ?: ""
            val currentUsed = if (lastDate == todayKey) (prefs[Keys.CURIOUS_USED_TODAY] ?: 0) else 0

            val hasCredit = !workToUnlock || credits > 0
            if (currentUsed < limit && hasCredit) {
                prefs[Keys.CURIOUS_LAST_RESET_DATE] = todayKey
                prefs[Keys.CURIOUS_USED_TODAY] = currentUsed + 1
                if (workToUnlock) {
                    prefs[Keys.EARNED_CURIOUS_CREDITS] = (credits - 1).coerceAtLeast(0)
                }
                prefs[Keys.CURIOUS_SESSION_UNTIL_MS] = nowMs + durationMin * 60_000L
                prefs[Keys.CURIOUS_SESSION_PACKAGE] = packageName
                granted = true
            }
        }
        return granted
    }

    suspend fun awardProgress(
        xpDelta: Int,
        todayKey: String,
        grantCuriousCredit: Boolean = false,
        incrementTask: Boolean = false,
        incrementSession: Boolean = false,
        incrementBlock: Boolean = false
    ) {
        context.shieldDataStore.edit { prefs ->
            val currentXp = prefs[Keys.FOCUS_XP] ?: 0
            prefs[Keys.FOCUS_XP] = (currentXp + xpDelta).coerceAtLeast(0)

            if (grantCuriousCredit) {
                val credits = prefs[Keys.EARNED_CURIOUS_CREDITS] ?: 0
                prefs[Keys.EARNED_CURIOUS_CREDITS] = (credits + 1).coerceAtMost(20)
            }
            if (incrementTask) {
                prefs[Keys.TOTAL_TASKS_COMPLETED] = (prefs[Keys.TOTAL_TASKS_COMPLETED] ?: 0) + 1
            }
            if (incrementSession) {
                prefs[Keys.TOTAL_SESSIONS_COMPLETED] = (prefs[Keys.TOTAL_SESSIONS_COMPLETED] ?: 0) + 1
            }
            if (incrementBlock) {
                prefs[Keys.TOTAL_BLOCKS_LIFETIME] = (prefs[Keys.TOTAL_BLOCKS_LIFETIME] ?: 0) + 1
            }

            // Update Daily Streak cleanly
            val lastStreakDate = prefs[Keys.LAST_STREAK_DATE] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            if (lastStreakDate != todayKey) {
                val yesterdayKey = yesterdayDateKey()
                val nextStreak = if (lastStreakDate == yesterdayKey) currentStreak + 1 else 1
                prefs[Keys.STREAK_DAYS] = nextStreak
                prefs[Keys.LAST_STREAK_DATE] = todayKey
            } else if (currentStreak == 0) {
                prefs[Keys.STREAK_DAYS] = 1
            }
        }
    }

    suspend fun setScheduleConfig(enabled: Boolean, startMinutes: Int, endMinutes: Int) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.SCHEDULE_ENABLED] = enabled
            prefs[Keys.SCHEDULE_START_MINUTES] = startMinutes.coerceIn(0, 24 * 60 - 1)
            prefs[Keys.SCHEDULE_END_MINUTES] = endMinutes.coerceIn(0, 24 * 60 - 1)
        }
    }

    suspend fun isPrepopulatedAppsCleared(): Boolean {
        val prefs = context.shieldDataStore.data.first()
        return prefs[Keys.PREPOPULATED_APPS_CLEARED] ?: false
    }

    suspend fun markPrepopulatedAppsCleared() {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.PREPOPULATED_APPS_CLEARED] = true
        }
    }

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}
