package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.local.AppRuleEntity
import com.example.data.local.BlockEventEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.FocusTaskEntity
import com.example.data.local.ShieldDao
import com.example.data.model.AppBlockedCount
import com.example.data.model.AppLanguage
import com.example.data.model.AppModeOverride
import com.example.data.model.AppThemeMode
import com.example.data.model.BlockActionType
import com.example.data.model.BlockScope
import com.example.data.model.DailyStatPoint
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.InstallableAppInfo
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.ShieldMode
import com.example.data.model.TaskPriority
import com.example.data.model.VibrationPatternOption
import com.example.data.preferences.ShieldPreferencesStore
import com.example.domain.ShieldDecisionEngine
import com.example.domain.SocialAppCatalog
import com.example.domain.toBengaliDigits
import com.example.service.NotificationHelper
import com.example.service.SmartNotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ShieldRepository(
    private val context: Context,
    private val shieldDao: ShieldDao,
    private val preferencesStore: ShieldPreferencesStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pomodoroCompletionMutex = Mutex()

    val prefsFlow: StateFlow<GlobalShieldPrefs> = preferencesStore.prefsFlow
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = GlobalShieldPrefs()
        )

    val appRulesFlow: StateFlow<List<AppRuleEntity>> = shieldDao.observeAllRules()
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val tasksFlow: StateFlow<List<FocusTaskEntity>> = shieldDao.observeAllTasks()
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun observeTodayBlockedCount(todayKey: String = ShieldDecisionEngine.currentDateKey()): Flow<Int> {
        return shieldDao.observeTodayBlockedCount(todayKey).distinctUntilChanged()
    }

    fun observeTodayFocusMinutes(todayKey: String = ShieldDecisionEngine.currentDateKey()): Flow<Int> {
        return shieldDao.observeTodayFocusMinutes(todayKey).distinctUntilChanged()
    }

    fun observeWeeklyStats(todayKey: String = ShieldDecisionEngine.currentDateKey()): Flow<List<DailyStatPoint>> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val anchorCal = Calendar.getInstance().apply {
            val parsed = runCatching { dateFormat.parse(todayKey) }.getOrNull()
            if (parsed != null) time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val sinceMs = anchorCal.timeInMillis

        return shieldDao.observeEventsSince(sinceMs).map { events ->
            val grouped = events.groupBy { it.dateKey }
            val points = mutableListOf<DailyStatPoint>()
            val cursor = Calendar.getInstance().apply { timeInMillis = sinceMs }
            repeat(7) {
                val key = dateFormat.format(cursor.time)
                val dayEvents = grouped[key].orEmpty()
                val blocked = dayEvents.count { it.actionType == BlockActionType.BLOCKED.name }
                val curious = dayEvents.count { it.actionType == BlockActionType.CURIOUS_GRANTED.name }
                val dayOfWeek = cursor.get(Calendar.DAY_OF_WEEK)
                val label = bengaliDayShort(dayOfWeek)
                points.add(
                    DailyStatPoint(
                        dateKey = key,
                        labelBengali = label,
                        blockedCount = blocked,
                        curiousCount = curious,
                        dayOfWeek = dayOfWeek
                    )
                )
                cursor.add(Calendar.DAY_OF_YEAR, 1)
            }
            points
        }
            .distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }

    fun observeTopBlockedApps(todayKey: String = ShieldDecisionEngine.currentDateKey()): Flow<List<AppBlockedCount>> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply {
            val parsed = runCatching { dateFormat.parse(todayKey) }.getOrNull()
            if (parsed != null) time = parsed
            add(Calendar.DAY_OF_YEAR, -6)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return shieldDao.observeTopBlockedApps(cal.timeInMillis).distinctUntilChanged()
    }

    suspend fun clearPrepopulatedAppsIfNeeded() = withContext(Dispatchers.IO) {
        if (!preferencesStore.isPrepopulatedAppsCleared()) {
            shieldDao.clearAllRules()
            preferencesStore.markPrepopulatedAppsCleared()
        }
    }

    suspend fun loadInstalledDeviceApps(): List<InstallableAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val myPkg = context.packageName
        val discovered = linkedMapOf<String, InstallableAppInfo>()

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == myPkg || discovered.containsKey(pkg)) continue

            val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
            val isSocial = SocialAppCatalog.findPreset(pkg) != null
            discovered[pkg] = InstallableAppInfo(
                packageName = pkg,
                appName = label,
                isSocialPreset = isSocial
            )
        }

        discovered.values.sortedWith(
            compareByDescending<InstallableAppInfo> { it.isSocialPreset }
                .thenBy { it.appName.lowercase() }
        )
    }

    suspend fun addAppRule(app: InstallableAppInfo) {
        val preset = SocialAppCatalog.findPreset(app.packageName)
        shieldDao.upsertRule(
            AppRuleEntity(
                packageName = app.packageName,
                appName = app.appName,
                isSocialPreset = app.isSocialPreset || preset != null,
                isEnabled = true,
                blockScopeName = (preset?.defaultScope ?: BlockScope.REELS_ONLY).name,
                modeOverrideName = AppModeOverride.FOLLOW_GLOBAL.name
            )
        )
    }

    suspend fun removeAppRule(packageName: String) {
        shieldDao.deleteRuleByPackage(packageName)
    }

    suspend fun toggleAppEnabled(rule: AppRuleEntity, enabled: Boolean) {
        shieldDao.upsertRule(rule.copy(isEnabled = enabled))
    }

    suspend fun updateAppScope(rule: AppRuleEntity, scope: BlockScope) {
        shieldDao.upsertRule(rule.copy(blockScopeName = scope.name))
    }

    suspend fun updateAppModeOverride(rule: AppRuleEntity, override: AppModeOverride) {
        shieldDao.upsertRule(rule.copy(modeOverrideName = override.name))
    }

    suspend fun setMasterEnabled(enabled: Boolean) {
        preferencesStore.setMasterEnabled(enabled)
        if (!enabled) {
            SmartNotificationScheduler.cancelPauseEndAlert(context)
        }
    }

    suspend fun setGlobalMode(mode: ShieldMode) = preferencesStore.setGlobalMode(mode)

    suspend fun startPauseTimer(minutes: Int) {
        val now = System.currentTimeMillis()
        preferencesStore.startPauseTimer(minutes, now)
        if (prefsFlow.value.notifyTimerAlertsEnabled) {
            SmartNotificationScheduler.schedulePauseEndAlert(
                context = context,
                triggerAtMs = now + minutes.coerceAtLeast(1) * 60_000L
            )
        }
    }

    suspend fun cancelPauseTimer() {
        preferencesStore.cancelPauseTimer()
        SmartNotificationScheduler.cancelPauseEndAlert(context)
    }

    suspend fun setCuriousConfig(dailyLimit: Int, durationMinutes: Int) =
        preferencesStore.setCuriousConfig(dailyLimit, durationMinutes)

    suspend fun setScheduleConfig(enabled: Boolean, startMinutes: Int, endMinutes: Int) =
        preferencesStore.setScheduleConfig(enabled, startMinutes, endMinutes)

    suspend fun setWorkToUnlockEnabled(enabled: Boolean) =
        preferencesStore.setWorkToUnlockEnabled(enabled)

    suspend fun setStrictLockEnabled(enabled: Boolean) =
        preferencesStore.setStrictLockEnabled(enabled)

    suspend fun setNotificationSettings(
        timerAlertsEnabled: Boolean,
        pomodoroEndEnabled: Boolean,
        dailyReminderEnabled: Boolean,
        dailyReminderMinutes: Int
    ) {
        preferencesStore.setNotificationSettings(
            timerAlertsEnabled = timerAlertsEnabled,
            pomodoroEndEnabled = pomodoroEndEnabled,
            dailyReminderEnabled = dailyReminderEnabled,
            dailyReminderMinutes = dailyReminderMinutes
        )
        if (!timerAlertsEnabled) {
            SmartNotificationScheduler.cancelPauseEndAlert(context)
            SmartNotificationScheduler.cancelCuriousWarningAlert(context)
        }
        if (!pomodoroEndEnabled) {
            SmartNotificationScheduler.cancelPomodoroEndAlert(context)
        }
        if (dailyReminderEnabled) {
            SmartNotificationScheduler.scheduleDailyTaskReminder(context, dailyReminderMinutes)
        } else {
            SmartNotificationScheduler.cancelDailyTaskReminder(context)
        }
    }

    suspend fun setSoundAndVibration(
        soundPreset: NotificationSoundPreset,
        customSoundUri: String,
        customSoundLabel: String,
        vibrationPattern: VibrationPatternOption,
        vibrateOnPauseEnd: Boolean
    ) {
        preferencesStore.setSoundAndVibration(
            soundPreset = soundPreset,
            customSoundUri = customSoundUri,
            customSoundLabel = customSoundLabel,
            vibrationPattern = vibrationPattern,
            vibrateOnPauseEnd = vibrateOnPauseEnd
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) = preferencesStore.setThemeMode(mode)

    suspend fun setAppLanguage(language: AppLanguage) = preferencesStore.setAppLanguage(language)

    suspend fun startDeepFocusLock(durationMinutes: Int) {
        val now = System.currentTimeMillis()
        preferencesStore.startDeepFocusLock(durationMinutes, now)
        if (prefsFlow.value.notifyPomodoroEndEnabled) {
            SmartNotificationScheduler.schedulePomodoroEndAlert(
                context = context,
                triggerAtMs = now + durationMinutes.coerceAtLeast(1) * 60_000L,
                durationMinutes = durationMinutes
            )
        }
    }

    suspend fun clearDeepFocusLock() {
        preferencesStore.clearDeepFocusLock()
        SmartNotificationScheduler.cancelPomodoroEndAlert(context)
    }

    suspend fun clearExpiredCuriousSession() {
        preferencesStore.clearExpiredCuriousSession()
        SmartNotificationScheduler.cancelCuriousWarningAlert(context)
    }

    // Focus Tasks & Rewards
    suspend fun addFocusTask(title: String, priority: TaskPriority) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        shieldDao.insertTask(
            FocusTaskEntity(
                title = clean,
                priorityName = priority.name,
                isCompleted = false,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTaskCompleted(task: FocusTaskEntity): Boolean {
        val nowCompleted = !task.isCompleted
        shieldDao.updateTask(
            task.copy(
                isCompleted = nowCompleted,
                completedAtMs = if (nowCompleted) System.currentTimeMillis() else null
            )
        )
        if (nowCompleted && task.completedAtMs == null) {
            // Reward XP + Curious Credit on first completion
            preferencesStore.awardProgress(
                xpDelta = 25,
                todayKey = ShieldDecisionEngine.currentDateKey(),
                grantCuriousCredit = true,
                incrementTask = true
            )
            return true
        }
        return false
    }

    suspend fun deleteFocusTask(taskId: Long) {
        shieldDao.deleteTaskById(taskId)
    }

    suspend fun clearCompletedTasks() {
        shieldDao.clearCompletedTasks()
    }

    suspend fun completeFocusSession(durationMinutes: Int) = pomodoroCompletionMutex.withLock {
        val now = System.currentTimeMillis()
        val todayKey = ShieldDecisionEngine.currentDateKey(now)
        val currentPrefs = prefsFlow.value
        if (currentPrefs.deepFocusUntilMs <= 0L) return@withLock
        preferencesStore.clearDeepFocusLock()
        SmartNotificationScheduler.cancelPomodoroEndAlert(context)
        shieldDao.insertFocusSession(
            FocusSessionEntity(
                durationMinutes = durationMinutes.coerceAtLeast(1),
                dateKey = todayKey,
                completedAtMs = now
            )
        )
        if (currentPrefs.notifyPomodoroEndEnabled) {
            NotificationHelper.showPomodoroCompletedAlert(context, durationMinutes, currentPrefs)
        }
        preferencesStore.awardProgress(
            xpDelta = 30,
            todayKey = todayKey,
            grantCuriousCredit = true,
            incrementSession = true
        )
    }

    suspend fun getTopPendingTask(): FocusTaskEntity? = shieldDao.getTopPendingTask()

    suspend fun grantCuriousSession(packageName: String, appName: String, scope: BlockScope): Boolean {
        val now = System.currentTimeMillis()
        val todayKey = ShieldDecisionEngine.currentDateKey(now)
        val granted = preferencesStore.consumeCuriousAllowance(packageName, todayKey, now)
        if (granted) {
            val prefs = prefsFlow.value
            val durationMs = prefs.curiousDurationMinutes * 60_000L
            if (prefs.notifyTimerAlertsEnabled && durationMs > 30_000L) {
                SmartNotificationScheduler.scheduleCuriousWarningAlert(
                    context = context,
                    triggerAtMs = now + durationMs - 30_000L,
                    appName = appName
                )
            }
            shieldDao.insertBlockEvent(
                BlockEventEntity(
                    packageName = packageName,
                    appName = appName,
                    actionType = BlockActionType.CURIOUS_GRANTED.name,
                    scopeTriggered = scope.name,
                    dateKey = todayKey,
                    timestampMs = now
                )
            )
        }
        return granted
    }

    suspend fun recordBlockEvent(packageName: String, appName: String, scope: BlockScope) {
        val now = System.currentTimeMillis()
        val todayKey = ShieldDecisionEngine.currentDateKey(now)
        shieldDao.insertBlockEvent(
            BlockEventEntity(
                packageName = packageName,
                appName = appName,
                actionType = BlockActionType.BLOCKED.name,
                scopeTriggered = scope.name,
                dateKey = todayKey,
                timestampMs = now
            )
        )
        preferencesStore.awardProgress(
            xpDelta = 10,
            todayKey = todayKey,
            grantCuriousCredit = false,
            incrementBlock = true
        )
    }

    fun getRuleSnapshot(packageName: String): AppRuleEntity? =
        appRulesFlow.value.firstOrNull { it.packageName == packageName }

    fun getTopPendingTaskSnapshot(): FocusTaskEntity? =
        tasksFlow.value.firstOrNull { !it.isCompleted }

    private fun bengaliDayShort(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "শনি"
        Calendar.SUNDAY -> "রবি"
        Calendar.MONDAY -> "সোম"
        Calendar.TUESDAY -> "মঙ্গল"
        Calendar.WEDNESDAY -> "বুধ"
        Calendar.THURSDAY -> "বৃহঃ"
        Calendar.FRIDAY -> "শুক্র"
        else -> "".toBengaliDigits()
    }
}
