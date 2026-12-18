package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ScrollBirotiApplication
import com.example.data.local.AppRuleEntity
import com.example.data.local.FocusTaskEntity
import com.example.data.model.AppBlockedCount
import com.example.data.model.AppLanguage
import com.example.data.model.AppModeOverride
import com.example.data.model.AppThemeMode
import com.example.data.model.BlockScope
import com.example.data.model.DailyStatPoint
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.InstallableAppInfo
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.ShieldMode
import com.example.data.model.TaskPriority
import com.example.data.model.VibrationPatternOption
import com.example.data.repository.ShieldRepository
import com.example.domain.ShieldDecisionEngine
import com.example.service.AccessibilityStatusHelper
import com.example.service.NotificationHelper
import com.example.service.SoundAndVibrationPlayer
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.AppStringsCatalog
import com.example.ui.util.AppIconCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppListFilter {
    ALL,
    SOCIAL,
    ACTIVE
}

@Immutable
sealed class ProtectedAction {
    abstract fun localizedLabel(s: AppStrings): String

    data object DisableMasterShield : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.actionDisableMaster
    }

    data class StartPause(val minutes: Int) : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.fmt(s.actionStartPause, minutes)
    }

    data class DisableAppRule(val rule: AppRuleEntity) : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.fmt(s.actionDisableApp, rule.appName)
    }

    data class RemoveAppRule(val rule: AppRuleEntity) : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.fmt(s.actionRemoveApp, rule.appName)
    }

    data object DisableStrictLock : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.actionDisableStrictLock
    }

    data object DisableWorkToUnlock : ProtectedAction() {
        override fun localizedLabel(s: AppStrings): String = s.actionDisableWorkToUnlock
    }
}

@Immutable
data class DashboardUiState(
    val prefs: GlobalShieldPrefs = GlobalShieldPrefs(),
    val isAccessibilityEnabled: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val rules: List<AppRuleEntity> = emptyList(),
    val filteredRules: List<AppRuleEntity> = emptyList(),
    val installedApps: List<InstallableAppInfo> = emptyList(),
    val tasks: List<FocusTaskEntity> = emptyList(),
    val todayFocusMinutes: Int = 0,
    val searchQuery: String = "",
    val selectedFilter: AppListFilter = AppListFilter.ALL,
    val todayBlockedCount: Int = 0,
    val weeklyStats: List<DailyStatPoint> = emptyList(),
    val topBlockedApps: List<AppBlockedCount> = emptyList(),
    val nowEpochMs: Long = System.currentTimeMillis(),
    val isSyncingApps: Boolean = false,
    // Pomodoro Timer State
    val selectedPomodoroMinutes: Int = 25,
    val pomodoroRemainingSeconds: Int = 25 * 60,
    val isPomodoroRunning: Boolean = false,
    // Celebration & Strict Lock UI State
    val celebrationMessage: String? = null,
    val pendingStrictAction: ProtectedAction? = null,
    val activeAppsCount: Int = 0,
    val pendingTasksCount: Int = 0,
    val completedTasksCount: Int = 0
) {
    val todayKey: String get() = ShieldDecisionEngine.currentDateKey(nowEpochMs)
    val curiousUsedEffectiveToday: Int
        get() = if (prefs.curiousLastResetDate == todayKey) prefs.curiousUsedToday else 0
    val remainingCuriousToday: Int get() = prefs.remainingCuriousQuota(todayKey)
    val isPausedNow: Boolean get() = prefs.isPaused(nowEpochMs)
    val remainingPauseSeconds: Long get() = prefs.remainingPauseSeconds(nowEpochMs)
    val isDeepFocusActive: Boolean get() = prefs.isDeepFocusActive(nowEpochMs)
    val isCuriousSessionActiveNow: Boolean
        get() = !isDeepFocusActive && prefs.curiousSessionActiveUntilMs > nowEpochMs
    val isScheduleActiveNow: Boolean
        get() = prefs.scheduleEnabled && ShieldDecisionEngine.isWithinSchedule(
            currentMinuteOfDay = ShieldDecisionEngine.currentMinuteOfDay(nowEpochMs),
            startMinutes = prefs.scheduleStartMinutes,
            endMinutes = prefs.scheduleEndMinutes
        )
    val estimatedMinutesSavedToday: Int get() = todayBlockedCount * 2
}

private data class DerivedRulesSnapshot(
    val rules: List<AppRuleEntity>,
    val filteredRules: List<AppRuleEntity>,
    val activeAppsCount: Int
)

private data class DateKeyedStatsSnapshot(
    val todayBlocked: Int,
    val todayFocusMinutes: Int,
    val weeklyStats: List<DailyStatPoint>,
    val topApps: List<AppBlockedCount>
)

private data class BaseDataSnapshot(
    val prefs: GlobalShieldPrefs,
    val derivedRules: DerivedRulesSnapshot,
    val tasks: List<FocusTaskEntity>,
    val pendingTasksCount: Int,
    val completedTasksCount: Int,
    val todayBlocked: Int,
    val todayFocusMinutes: Int,
    val weeklyStats: List<DailyStatPoint>,
    val topApps: List<AppBlockedCount>
)

private data class UiControlSnapshot(
    val accessibilityEnabled: Boolean,
    val notificationPermissionGranted: Boolean,
    val searchQuery: String,
    val filter: AppListFilter,
    val syncing: Boolean,
    val nowMs: Long
)

private data class InteractiveStateSnapshot(
    val selectedPomodoroMin: Int,
    val pomodoroRemainingSec: Int,
    val pomodoroRunning: Boolean,
    val celebrationMessage: String?,
    val pendingStrictAction: ProtectedAction?
)

class MainDashboardViewModel(
    application: Application,
    private val repository: ShieldRepository
) : AndroidViewModel(application) {

    private val isAccessibilityEnabled = MutableStateFlow(
        AccessibilityStatusHelper.isServiceEnabled(application)
    )
    private val hasNotificationPermission = MutableStateFlow(
        NotificationHelper.hasNotificationPermission(application)
    )
    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(AppListFilter.ALL)
    private val isSyncingApps = MutableStateFlow(false)
    private val installedApps = MutableStateFlow<List<InstallableAppInfo>>(emptyList())

    private val selectedPomodoroMinutes = MutableStateFlow(25)
    private val pomodoroRemainingSeconds = MutableStateFlow(25 * 60)
    private val isPomodoroRunning = MutableStateFlow(false)
    private val celebrationMessage = MutableStateFlow<String?>(null)
    private val pendingStrictAction = MutableStateFlow<ProtectedAction?>(null)
    private var pomodoroJob: Job? = null

    // Emit only at 60-second schedule boundaries (or immediate expiry of active timers)
    // so the entire UI tree never recomposes every second when idle or scrolling.
    private val boundaryClockFlow = flow {
        while (true) {
            val now = System.currentTimeMillis()
            emit(now)
            val prefs = repository.prefsFlow.value
            val nextBoundaryMs = listOfNotNull(
                prefs.pauseUntilEpochMs.takeIf { it > now }?.plus(50L),
                prefs.deepFocusUntilMs.takeIf { it > now }?.plus(50L),
                prefs.curiousSessionActiveUntilMs.takeIf { it > now }?.plus(50L),
                now + (60_000L - (now % 60_000L)).coerceAtLeast(1_000L)
            ).minOrNull() ?: (now + 60_000L)
            delay((nextBoundaryMs - now).coerceIn(250L, 60_000L))
        }
    }

    // Isolate search/filter work on Default dispatcher so Pomodoro ticks never re-filter rules.
    private val derivedRulesFlow = combine(
        repository.appRulesFlow,
        searchQuery,
        selectedFilter
    ) { rules, query, filter ->
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty() && filter == AppListFilter.ALL) {
            rules
        } else {
            rules.filter { rule ->
                val matchesQuery = trimmed.isEmpty() ||
                    rule.appName.lowercase().contains(trimmed) ||
                    rule.packageName.lowercase().contains(trimmed)
                val matchesFilter = when (filter) {
                    AppListFilter.ALL -> true
                    AppListFilter.SOCIAL -> rule.isSocialPreset
                    AppListFilter.ACTIVE -> rule.isEnabled
                }
                matchesQuery && matchesFilter
            }
        }
        DerivedRulesSnapshot(
            rules = rules,
            filteredRules = filtered,
            activeAppsCount = rules.count { it.isEnabled }
        )
    }.distinctUntilChanged().flowOn(Dispatchers.Default)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val dateKeyedStatsFlow = boundaryClockFlow
        .map { ShieldDecisionEngine.currentDateKey(it) }
        .distinctUntilChanged()
        .flatMapLatest { todayKey ->
            combine(
                repository.observeTodayBlockedCount(todayKey),
                repository.observeTodayFocusMinutes(todayKey),
                repository.observeWeeklyStats(todayKey),
                repository.observeTopBlockedApps(todayKey)
            ) { todayBlocked, todayFocusMinutes, weeklyStats, topApps ->
                DateKeyedStatsSnapshot(
                    todayBlocked = todayBlocked,
                    todayFocusMinutes = todayFocusMinutes,
                    weeklyStats = weeklyStats,
                    topApps = topApps
                )
            }
        }

    private val baseDataFlow = combine(
        repository.prefsFlow,
        derivedRulesFlow,
        repository.tasksFlow,
        dateKeyedStatsFlow
    ) { prefs, derivedRules, tasks, stats ->
        val completedCount = tasks.count { it.isCompleted }
        BaseDataSnapshot(
            prefs = prefs,
            derivedRules = derivedRules,
            tasks = tasks,
            pendingTasksCount = tasks.size - completedCount,
            completedTasksCount = completedCount,
            todayBlocked = stats.todayBlocked,
            todayFocusMinutes = stats.todayFocusMinutes,
            weeklyStats = stats.weeklyStats,
            topApps = stats.topApps
        )
    }

    private val controlsFlow = combine<Any?, UiControlSnapshot>(
        isAccessibilityEnabled,
        hasNotificationPermission,
        searchQuery,
        selectedFilter,
        isSyncingApps,
        boundaryClockFlow
    ) { values ->
        UiControlSnapshot(
            accessibilityEnabled = values[0] as Boolean,
            notificationPermissionGranted = values[1] as Boolean,
            searchQuery = values[2] as String,
            filter = values[3] as AppListFilter,
            syncing = values[4] as Boolean,
            nowMs = values[5] as Long
        )
    }

    private val interactiveFlow = combine(
        selectedPomodoroMinutes,
        pomodoroRemainingSeconds,
        isPomodoroRunning,
        celebrationMessage,
        pendingStrictAction
    ) { selMin, remSec, running, celeb, strictAction ->
        InteractiveStateSnapshot(selMin, remSec, running, celeb, strictAction)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        baseDataFlow,
        controlsFlow,
        interactiveFlow,
        installedApps
    ) { base, ctrl, interactive, deviceApps ->
        DashboardUiState(
            prefs = base.prefs,
            isAccessibilityEnabled = ctrl.accessibilityEnabled,
            hasNotificationPermission = ctrl.notificationPermissionGranted,
            rules = base.derivedRules.rules,
            filteredRules = base.derivedRules.filteredRules,
            installedApps = deviceApps,
            tasks = base.tasks,
            todayFocusMinutes = base.todayFocusMinutes,
            searchQuery = ctrl.searchQuery,
            selectedFilter = ctrl.filter,
            todayBlockedCount = base.todayBlocked,
            weeklyStats = base.weeklyStats,
            topBlockedApps = base.topApps,
            nowEpochMs = ctrl.nowMs,
            isSyncingApps = ctrl.syncing,
            selectedPomodoroMinutes = interactive.selectedPomodoroMin,
            pomodoroRemainingSeconds = interactive.pomodoroRemainingSec,
            isPomodoroRunning = interactive.pomodoroRunning,
            celebrationMessage = interactive.celebrationMessage,
            pendingStrictAction = interactive.pendingStrictAction,
            activeAppsCount = base.derivedRules.activeAppsCount,
            pendingTasksCount = base.pendingTasksCount,
            completedTasksCount = base.completedTasksCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DashboardUiState()
    )

    init {
        viewModelScope.launch {
            isSyncingApps.value = true
            try {
                repository.clearPrepopulatedAppsIfNeeded()
                val loaded = repository.loadInstalledDeviceApps()
                installedApps.value = loaded
                val rulePackages = repository.appRulesFlow.value.map { it.packageName }
                val prewarmList = (rulePackages + loaded.take(20).map { it.packageName }).distinct()
                launch(Dispatchers.IO) {
                    AppIconCache.prewarm(getApplication(), prewarmList, maxCount = 28)
                }
            } finally {
                isSyncingApps.value = false
            }
        }
        viewModelScope.launch {
            repository.prefsFlow
                .map { it.deepFocusUntilMs }
                .distinctUntilChanged()
                .collect { deepUntilMs ->
                    val now = System.currentTimeMillis()
                    if (deepUntilMs > now && !isPomodoroRunning.value) {
                        val remSec = ((deepUntilMs - now + 999L) / 1000L).toInt().coerceAtLeast(1)
                        val inferredMins = ((remSec + 59) / 60).coerceIn(5, 90)
                        if (selectedPomodoroMinutes.value * 60 < remSec) {
                            selectedPomodoroMinutes.value = inferredMins
                        }
                        pomodoroRemainingSeconds.value = remSec
                        isPomodoroRunning.value = true
                        launchPomodoroTicker(deepUntilMs)
                    } else if (deepUntilMs == 0L && isPomodoroRunning.value) {
                        val rem = pomodoroRemainingSeconds.value
                        isPomodoroRunning.value = false
                        pomodoroJob?.cancel()
                        pomodoroRemainingSeconds.value = selectedPomodoroMinutes.value * 60
                        if (rem <= 2) {
                            val strings = AppStringsCatalog.forLanguage(repository.prefsFlow.value.appLanguage)
                            celebrationMessage.value = strings.celebSessionCompleted
                        }
                    }
                }
        }
    }

    fun refreshInstalledApps(force: Boolean = true) {
        if (!force && installedApps.value.isNotEmpty()) return
        if (isSyncingApps.value) return
        viewModelScope.launch {
            isSyncingApps.value = true
            try {
                val loaded = repository.loadInstalledDeviceApps()
                installedApps.value = loaded
                launch(Dispatchers.IO) {
                    AppIconCache.prewarm(getApplication(), loaded.take(24).map { it.packageName }, maxCount = 24)
                }
            } finally {
                isSyncingApps.value = false
            }
        }
    }

    fun addAppRule(app: InstallableAppInfo) {
        viewModelScope.launch {
            repository.addAppRule(app)
        }
    }

    fun removeAppRule(rule: AppRuleEntity) {
        if (rule.isEnabled && repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.RemoveAppRule(rule)
            return
        }
        viewModelScope.launch {
            repository.removeAppRule(rule.packageName)
        }
    }

    fun refreshAccessibilityStatus(context: Context) {
        refreshPermissionStates(context)
    }

    fun refreshPermissionStates(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            isAccessibilityEnabled.value = AccessibilityStatusHelper.isServiceEnabled(appContext)
            hasNotificationPermission.value = NotificationHelper.hasNotificationPermission(appContext)
        }
    }

    fun setMasterEnabled(enabled: Boolean) {
        if (!enabled && repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.DisableMasterShield
            return
        }
        executeSetMasterEnabled(enabled)
    }

    private fun executeSetMasterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setMasterEnabled(enabled)
            if (!enabled) {
                NotificationHelper.cancelPauseNotification(getApplication())
            }
        }
    }

    fun setGlobalMode(mode: ShieldMode) {
        viewModelScope.launch {
            repository.setGlobalMode(mode)
        }
    }

    fun startPauseTimer(minutes: Int) {
        if (repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.StartPause(minutes)
            return
        }
        executeStartPause(minutes)
    }

    private fun executeStartPause(minutes: Int) {
        viewModelScope.launch {
            repository.startPauseTimer(minutes)
            val strings = AppStringsCatalog.forLanguage(repository.prefsFlow.value.appLanguage)
            NotificationHelper.showPauseNotification(getApplication(), minutes, strings)
        }
    }

    fun cancelPauseTimer() {
        viewModelScope.launch {
            repository.cancelPauseTimer()
            NotificationHelper.cancelPauseNotification(getApplication())
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateFilter(filter: AppListFilter) {
        selectedFilter.value = filter
    }

    fun toggleAppEnabled(rule: AppRuleEntity, enabled: Boolean) {
        if (!enabled && repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.DisableAppRule(rule)
            return
        }
        viewModelScope.launch {
            repository.toggleAppEnabled(rule, enabled)
        }
    }

    fun updateAppScope(rule: AppRuleEntity, scope: BlockScope) {
        viewModelScope.launch {
            repository.updateAppScope(rule, scope)
        }
    }

    fun updateAppModeOverride(rule: AppRuleEntity, override: AppModeOverride) {
        viewModelScope.launch {
            repository.updateAppModeOverride(rule, override)
        }
    }

    fun setCuriousConfig(dailyLimit: Int, durationMinutes: Int) {
        viewModelScope.launch {
            repository.setCuriousConfig(dailyLimit, durationMinutes)
        }
    }

    fun setScheduleConfig(enabled: Boolean, startMinutes: Int, endMinutes: Int) {
        viewModelScope.launch {
            repository.setScheduleConfig(enabled, startMinutes, endMinutes)
        }
    }

    fun setWorkToUnlockEnabled(enabled: Boolean) {
        if (!enabled && repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.DisableWorkToUnlock
            return
        }
        viewModelScope.launch {
            repository.setWorkToUnlockEnabled(enabled)
        }
    }

    fun setStrictLockEnabled(enabled: Boolean) {
        if (!enabled && repository.prefsFlow.value.strictLockEnabled) {
            pendingStrictAction.value = ProtectedAction.DisableStrictLock
            return
        }
        viewModelScope.launch {
            repository.setStrictLockEnabled(enabled)
        }
    }

    fun setNotificationSettings(
        timerAlertsEnabled: Boolean,
        pomodoroEndEnabled: Boolean,
        dailyReminderEnabled: Boolean,
        dailyReminderMinutes: Int
    ) {
        viewModelScope.launch {
            repository.setNotificationSettings(
                timerAlertsEnabled = timerAlertsEnabled,
                pomodoroEndEnabled = pomodoroEndEnabled,
                dailyReminderEnabled = dailyReminderEnabled,
                dailyReminderMinutes = dailyReminderMinutes
            )
        }
    }

    fun sendTestNotification(context: Context) {
        NotificationHelper.showTestNotification(context, uiState.value.prefs)
    }

    fun setSoundAndVibration(
        soundPreset: NotificationSoundPreset,
        customSoundUri: String,
        customSoundLabel: String,
        vibrationPattern: VibrationPatternOption,
        vibrateOnPauseEnd: Boolean
    ) {
        viewModelScope.launch {
            repository.setSoundAndVibration(
                soundPreset = soundPreset,
                customSoundUri = customSoundUri,
                customSoundLabel = customSoundLabel,
                vibrationPattern = vibrationPattern,
                vibrateOnPauseEnd = vibrateOnPauseEnd
            )
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setAppLanguage(language)
            NotificationHelper.ensureChannels(
                getApplication(),
                AppStringsCatalog.forLanguage(language)
            )
        }
    }

    fun previewSound(context: Context, preset: NotificationSoundPreset, customUri: String) {
        SoundAndVibrationPlayer.playSound(context, preset, customUri)
    }

    fun previewVibration(context: Context, pattern: VibrationPatternOption) {
        SoundAndVibrationPlayer.playVibration(context, pattern)
    }

    fun confirmStrictChallenge() {
        val action = pendingStrictAction.value ?: return
        pendingStrictAction.value = null
        viewModelScope.launch {
            when (action) {
                ProtectedAction.DisableMasterShield -> executeSetMasterEnabled(false)
                is ProtectedAction.StartPause -> executeStartPause(action.minutes)
                is ProtectedAction.DisableAppRule -> repository.toggleAppEnabled(action.rule, false)
                is ProtectedAction.RemoveAppRule -> repository.removeAppRule(action.rule.packageName)
                ProtectedAction.DisableStrictLock -> repository.setStrictLockEnabled(false)
                ProtectedAction.DisableWorkToUnlock -> repository.setWorkToUnlockEnabled(false)
            }
        }
    }

    fun dismissStrictChallenge() {
        pendingStrictAction.value = null
    }

    // Focus Tasks
    fun addFocusTask(title: String, priority: TaskPriority) {
        viewModelScope.launch {
            repository.addFocusTask(title, priority)
        }
    }

    fun toggleFocusTask(task: FocusTaskEntity) {
        viewModelScope.launch {
            val newlyRewarded = repository.toggleTaskCompleted(task)
            if (newlyRewarded) {
                val strings = AppStringsCatalog.forLanguage(repository.prefsFlow.value.appLanguage)
                celebrationMessage.value = strings.celebTaskCompleted
            }
        }
    }

    fun deleteFocusTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteFocusTask(taskId)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }

    // Pomodoro Deep Focus Timer
    fun selectPomodoroMinutes(minutes: Int) {
        if (isPomodoroRunning.value) return
        val clamped = minutes.coerceIn(5, 90)
        selectedPomodoroMinutes.value = clamped
        pomodoroRemainingSeconds.value = clamped * 60
    }

    fun startPomodoro() {
        if (isPomodoroRunning.value) return
        val remSec = pomodoroRemainingSeconds.value.coerceAtLeast(1)
        val remMin = ((remSec + 59) / 60).coerceAtLeast(1)
        val endMs = System.currentTimeMillis() + remSec * 1000L
        isPomodoroRunning.value = true
        viewModelScope.launch {
            repository.startDeepFocusLock(remMin)
        }
        launchPomodoroTicker(endMs)
    }

    private fun launchPomodoroTicker(endEpochMs: Long) {
        pomodoroJob?.cancel()
        pomodoroJob = viewModelScope.launch {
            while (isPomodoroRunning.value) {
                val now = System.currentTimeMillis()
                val remaining = ((endEpochMs - now + 999L) / 1000L).toInt().coerceAtLeast(0)
                pomodoroRemainingSeconds.value = remaining
                if (remaining <= 0) break
                val nextTickDelay = ((endEpochMs - now) % 1000L).let { mod ->
                    if (mod in 50L..1000L) mod else 1000L
                }
                delay(nextTickDelay)
            }
            if (isPomodoroRunning.value && pomodoroRemainingSeconds.value <= 0) {
                isPomodoroRunning.value = false
                val completedMins = selectedPomodoroMinutes.value
                repository.completeFocusSession(completedMins)
                pomodoroRemainingSeconds.value = completedMins * 60
                val strings = AppStringsCatalog.forLanguage(repository.prefsFlow.value.appLanguage)
                celebrationMessage.value = strings.celebSessionCompleted
            }
        }
    }

    fun pausePomodoro() {
        isPomodoroRunning.value = false
        pomodoroJob?.cancel()
        viewModelScope.launch {
            repository.clearDeepFocusLock()
        }
    }

    fun resetPomodoro() {
        isPomodoroRunning.value = false
        pomodoroJob?.cancel()
        pomodoroRemainingSeconds.value = selectedPomodoroMinutes.value * 60
        viewModelScope.launch {
            repository.clearDeepFocusLock()
        }
    }

    fun dismissCelebration() {
        celebrationMessage.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as ScrollBirotiApplication
                MainDashboardViewModel(app, app.container.shieldRepository)
            }
        }
    }
}
