package com.example.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.example.ScrollBirotiApplication
import com.example.data.model.BlockScope
import com.example.data.model.ShieldMode
import com.example.data.repository.ShieldRepository
import com.example.domain.InterceptActionType
import com.example.domain.ShieldDecision
import com.example.domain.ShieldDecisionEngine
import com.example.ui.i18n.AppStringsCatalog
import com.example.ui.interception.ShieldInterceptionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import android.os.PowerManager
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ScrollShieldAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())
    private lateinit var repository: ShieldRepository

    private var lastInterceptPkg: String = ""
    private var lastInterceptTimeMs: Long = 0L
    private var awaitingReelsExitPkg: String = ""
    private var awaitingReelsExitSinceMs: Long = 0L
    private var lastReelsScanPkg: String = ""
    private var lastReelsScanTimeMs: Long = 0L
    @Volatile
    private var currentForegroundPkg: String = ""
    private var shortsAttemptDateKey: String = ""
    private var shortsAttemptCount: Int = 0
    private var activeToast: Toast? = null
    private var autoBreakerJob: Job? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        repository = (application as ScrollBirotiApplication).container.shieldRepository
        observeCuriousSessionAutoBreaker()
    }

    private fun observeCuriousSessionAutoBreaker() {
        serviceScope.launch {
            repository.prefsFlow
                .map { it.curiousSessionActiveUntilMs to it.curiousSessionPackage }
                .distinctUntilChanged()
                .collect { (untilMs, targetPkg) ->
                    autoBreakerJob?.cancel()
                    val remainingMs = untilMs - System.currentTimeMillis()
                    if (untilMs > 0L && targetPkg.isNotBlank() && remainingMs > 0L) {
                        autoBreakerJob = serviceScope.launch {
                            delay(remainingMs)
                            repository.clearExpiredCuriousSession()

                            val powerManager = getSystemService(PowerManager::class.java)
                            val isScreenInteractive = powerManager?.isInteractive ?: true
                            if (!isScreenInteractive) return@launch

                            val rootNode = runCatching { rootInActiveWindow }.getOrNull()
                            val activeRootPkg = rootNode?.packageName?.toString()
                            val isTargetForeground = if (activeRootPkg != null) {
                                activeRootPkg == targetPkg
                            } else {
                                currentForegroundPkg == targetPkg
                            }
                            if (!isTargetForeground) return@launch

                            val rule = repository.getRuleSnapshot(targetPkg)
                            if (rule != null && !rule.isEnabled) return@launch
                            val appName = rule?.appName ?: targetPkg
                            val scope = rule?.blockScope ?: BlockScope.REELS_ONLY

                            if (scope == BlockScope.REELS_ONLY) {
                                val inShortFeed = ReelsNodeDetector.isShortFormFeedVisible(
                                    packageName = targetPkg,
                                    rootNode = rootNode,
                                    eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                                )
                                if (!inShortFeed) return@launch
                            }

                            val prefs = repository.prefsFlow.value
                            val pendingTask = repository.getTopPendingTaskSnapshot()?.title

                            val now = System.currentTimeMillis()
                            lastInterceptPkg = targetPkg
                            lastInterceptTimeMs = now
                            if (scope == BlockScope.REELS_ONLY) {
                                awaitingReelsExitPkg = targetPkg
                                awaitingReelsExitSinceMs = now
                                performGlobalAction(GLOBAL_ACTION_BACK)
                            } else {
                                performGlobalAction(GLOBAL_ACTION_HOME)
                            }
                            repository.recordBlockEvent(targetPkg, appName, scope)
                            delay(INTERVENTION_LAUNCH_DELAY_MS)
                            val intent = ShieldInterceptionActivity.createIntent(
                                context = this@ScrollShieldAccessibilityService,
                                packageName = targetPkg,
                                appName = appName,
                                effectiveMode = ShieldMode.FULL_BLOCK,
                                effectiveScope = scope,
                                curiousRemaining = 0,
                                curiousDurationMinutes = prefs.curiousDurationMinutes,
                                isScheduleForced = false,
                                isDeepFocusForced = false,
                                workToUnlockEnabled = prefs.workToUnlockEnabled,
                                earnedCuriousCredits = prefs.earnedCuriousCredits,
                                isAutoBreakerTriggered = true,
                                pendingTaskTitle = pendingTask
                            )
                            startActivity(intent)
                        }
                    }
                }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !::repository.isInitialized) return

        val eventType = event.eventType
        if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED &&
            eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            return
        }

        val powerManager = getSystemService(PowerManager::class.java)
        if (powerManager?.isInteractive == false) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg != packageName && !IGNORED_SYSTEM_PACKAGES.contains(pkg)) {
            currentForegroundPkg = pkg
        }
        if (pkg == packageName || IGNORED_SYSTEM_PACKAGES.contains(pkg)) return

        val rule = repository.getRuleSnapshot(pkg) ?: return
        if (!rule.isEnabled) return

        val now = System.currentTimeMillis()
        // Wait for back/home transition to settle before evaluating any new events for the same app.
        val settleWindow = if (rule.blockScope == BlockScope.REELS_ONLY) {
            POST_BACK_SETTLE_MS
        } else {
            INTERCEPT_COOLDOWN_MS
        }
        if (pkg == lastInterceptPkg && now - lastInterceptTimeMs < settleWindow) {
            return
        }

        val todayKey = ShieldDecisionEngine.currentDateKey(now)
        if (shortsAttemptDateKey != todayKey) {
            shortsAttemptDateKey = todayKey
            shortsAttemptCount = 0
        }

        val prefs = repository.prefsFlow.value
        val decision = ShieldDecisionEngine.evaluate(
            prefs = prefs,
            rule = rule,
            nowEpochMs = now,
            todayKey = todayKey,
            currentMinuteOfDay = ShieldDecisionEngine.currentMinuteOfDay(now)
        )

        if (decision !is ShieldDecision.Block) return

        val shouldTrigger = when (decision.effectiveScope) {
            BlockScope.FULL_APP -> true
            BlockScope.REELS_ONLY -> {
                // Scan immediately on window transitions, throttle noisy scroll/content bursts.
                if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                    pkg == lastReelsScanPkg &&
                    now - lastReelsScanTimeMs < REELS_SCAN_THROTTLE_MS
                ) {
                    return
                }
                lastReelsScanPkg = pkg
                lastReelsScanTimeMs = now

                val root = runCatching { rootInActiveWindow }.getOrNull()
                val inShortFeed = ReelsNodeDetector.isShortFormFeedVisible(
                    packageName = pkg,
                    rootNode = root,
                    eventType = eventType
                )
                if (!inShortFeed) {
                    if (awaitingReelsExitPkg == pkg) {
                        awaitingReelsExitPkg = ""
                    }
                    false
                } else if (awaitingReelsExitPkg == pkg &&
                    now - awaitingReelsExitSinceMs < RETRY_STUCK_REELS_MS
                ) {
                    // Still settling from the previous BACK action; avoid double-firing BACK onto app Home.
                    false
                } else {
                    true
                }
            }
        }

        if (!shouldTrigger) return

        lastInterceptPkg = pkg
        lastInterceptTimeMs = now
        if (decision.effectiveScope == BlockScope.REELS_ONLY) {
            awaitingReelsExitPkg = pkg
            awaitingReelsExitSinceMs = now
        } else {
            awaitingReelsExitPkg = ""
        }

        val resolution = ShieldDecisionEngine.resolveInterceptAction(
            decision = decision,
            currentReelsAttemptCount = shortsAttemptCount
        )
        shortsAttemptCount = resolution.nextAttemptCount

        serviceScope.launch {
            repository.recordBlockEvent(pkg, rule.appName, decision.effectiveScope)
        }

        when (resolution.actionType) {
            InterceptActionType.BACK_TO_APP_WITH_TOAST -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                val strings = AppStringsCatalog.forLanguage(prefs.appLanguage)
                val msg = strings.fmt(
                    strings.shortsBlockedToast,
                    rule.appName,
                    resolution.displayAttemptNumber,
                    ShieldDecisionEngine.SHORTS_ESCALATION_THRESHOLD
                )
                showBottomToast(msg)
            }
            InterceptActionType.BACK_AND_OPEN_INTERVENTION -> {
                performGlobalAction(GLOBAL_ACTION_BACK)
                val pendingTaskTitle = repository.getTopPendingTaskSnapshot()?.title
                val intent = ShieldInterceptionActivity.createIntent(
                    context = this,
                    packageName = pkg,
                    appName = rule.appName,
                    effectiveMode = decision.effectiveMode,
                    effectiveScope = decision.effectiveScope,
                    curiousRemaining = decision.curiousRemaining,
                    curiousDurationMinutes = decision.curiousDurationMinutes,
                    isScheduleForced = decision.isScheduleForced,
                    isDeepFocusForced = decision.isDeepFocusForced,
                    workToUnlockEnabled = decision.workToUnlockEnabled,
                    earnedCuriousCredits = decision.earnedCuriousCredits,
                    isAutoBreakerTriggered = false,
                    isEscalatedTenAttempts = resolution.isEscalatedTenAttempts,
                    pendingTaskTitle = pendingTaskTitle
                )
                serviceScope.launch {
                    delay(INTERVENTION_LAUNCH_DELAY_MS)
                    startActivity(intent)
                }
            }
            InterceptActionType.HOME_AND_OPEN_INTERVENTION -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                val pendingTaskTitle = repository.getTopPendingTaskSnapshot()?.title
                val intent = ShieldInterceptionActivity.createIntent(
                    context = this,
                    packageName = pkg,
                    appName = rule.appName,
                    effectiveMode = decision.effectiveMode,
                    effectiveScope = decision.effectiveScope,
                    curiousRemaining = decision.curiousRemaining,
                    curiousDurationMinutes = decision.curiousDurationMinutes,
                    isScheduleForced = decision.isScheduleForced,
                    isDeepFocusForced = decision.isDeepFocusForced,
                    workToUnlockEnabled = decision.workToUnlockEnabled,
                    earnedCuriousCredits = decision.earnedCuriousCredits,
                    isAutoBreakerTriggered = false,
                    isEscalatedTenAttempts = false,
                    pendingTaskTitle = pendingTaskTitle
                )
                serviceScope.launch {
                    delay(INTERVENTION_LAUNCH_DELAY_MS)
                    startActivity(intent)
                }
            }
        }
    }

    private fun showBottomToast(message: String) {
        mainHandler.post {
            activeToast?.cancel()
            activeToast = Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).also {
                it.show()
            }
        }
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        autoBreakerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val INTERCEPT_COOLDOWN_MS = 1800L
        private const val POST_BACK_SETTLE_MS = 900L
        private const val RETRY_STUCK_REELS_MS = 3200L
        private const val INTERVENTION_LAUNCH_DELAY_MS = 240L
        private const val REELS_SCAN_THROTTLE_MS = 350L
        private val IGNORED_SYSTEM_PACKAGES = setOf(
            "com.android.systemui",
            "com.android.settings",
            "com.google.android.apps.nexuslauncher",
            "com.android.launcher",
            "com.android.launcher3"
        )
    }
}
