package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.FocusBadge
import com.example.data.model.GardenStage
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.VibrationPatternOption
import com.example.domain.toBengaliDigits
import java.util.Calendar
import java.util.Locale

@Immutable
abstract class AppStrings {
    abstract val language: AppLanguage
    open val useBengaliDigits: Boolean = false
    open val appName: String = "No Scrolling"

    // Navigation
    abstract val navHome: String
    abstract val navFocus: String
    abstract val navApps: String
    abstract val navSettings: String

    // Home Screen
    abstract val appsProtectedSubtitle: String // "{0} apps protected"
    abstract val permissionNeededShort: String
    abstract val permissionButtonShort: String
    abstract val permTitleNeeded: String
    abstract val permDescNeeded: String
    abstract val permBtnGrant: String
    abstract val permBtnGuide: String
    abstract val permGuideTitle: String
    abstract val permGuideStep1: String
    abstract val permGuideStep2: String
    abstract val permGuideStep3: String
    abstract val permGuidePrivacyNote: String
    abstract val permGoSettings: String
    abstract val notifPermTitle: String
    abstract val notifPermDesc: String
    abstract val notifPermBtnEnable: String

    // Hero Card
    abstract val heroChipCuriousAlert: String
    abstract val heroChipDeepFocus: String
    abstract val heroChipPaused: String
    abstract val heroChipOff: String
    abstract val heroChipCuriousReady: String
    abstract val heroChipFullBlockActive: String
    abstract val heroTitleCuriousSession: String
    abstract val heroTitleCuriousCooldown: String
    abstract val heroTitleDeepFocus: String
    abstract val heroTitlePaused: String
    abstract val heroTitleProtected: String
    abstract val heroTitleOff: String
    abstract val heroSubCuriousSession: String
    abstract val heroSubCuriousCooldown: String
    abstract val heroSubDeepFocus: String
    abstract val heroSubPaused: String
    abstract val heroSubProtectedSchedule: String
    abstract val heroSubProtectedDefault: String
    abstract val heroSubOff: String
    abstract val heroMetricSessions: String
    abstract val heroMetricBlocked: String
    abstract val heroMetricSavedTime: String
    abstract val minuteShortUnit: String // "{0}m"
    abstract val heroStatsDesc: String

    // Plan & Pause
    abstract val choosePlanTitle: String
    abstract val resumeShieldBtn: String
    abstract val pauseBtn: String
    abstract val planBannerCuriousWork: String // "{0}" duration, "{1}" limit
    abstract val planBannerCuriousAuto: String // "{0}" duration
    abstract val planBannerFullBlock: String
    abstract val tileFullBlockTitle: String
    abstract val tileFullBlockSub: String
    abstract val tileCuriousTitle: String
    abstract val tileCuriousLeftSub: String // "{0} left"
    abstract val tileDeepFocusTitle: String
    abstract val tileDeepFocusRunningSub: String
    abstract val tileDeepFocusIdleSub: String
    abstract val manageAppsBtn: String
    abstract val nextTaskPrefix: String // "Next task: {0}"
    abstract val createTaskListTitle: String
    abstract val deepFocusRunningSub: String // "Deep Focus active: {0}"
    abstract val taskRewardSub: String
    abstract val openBtn: String
    abstract val pauseSheetTitle: String
    abstract val pauseSheetSub: String
    abstract val pause5m: String
    abstract val pause15m: String
    abstract val pause30m: String
    abstract val pauseCustom: String
    abstract val customPauseTitle: String
    abstract val customPauseDesc: String
    abstract val minutesLabel: String
    abstract val cancelBtn: String
    abstract val startPauseBtn: String

    // Focus Garden
    abstract val gardenLevelLabel: String // "Level {0} • {1}"
    abstract val gardenStreakLabel: String // "{0} day streak"
    abstract val gardenCreditsLabel: String // "Break credits: {0}"
    abstract val gardenXpLabel: String // "Focus XP: {0}"
    abstract val gardenNextStepLabel: String // "Next stage: {0} XP"
    abstract val stageSeedTitle: String
    abstract val stageSeedSub: String
    abstract val stageSproutTitle: String
    abstract val stageSproutSub: String
    abstract val stageBudTitle: String
    abstract val stageBudSub: String
    abstract val stageTreeTitle: String
    abstract val stageTreeSub: String
    abstract val stageSanctuaryTitle: String
    abstract val stageSanctuarySub: String

    // Focus Screen
    abstract val focusScreenTitle: String
    abstract val focusScreenSub: String
    abstract val focusTodayBadge: String // "Today: {0}m"
    abstract val pomodoroCardTitle: String
    abstract val deepLockChip: String
    abstract val pomodoroRunningStatus: String
    abstract val pomodoroReadyStatus: String
    abstract val minutesChipLabel: String // "{0} min"
    abstract val startFocusBtn: String
    abstract val resetBtn: String
    abstract val tasksListTitle: String
    abstract val clearCompletedBtn: String
    abstract val taskInputPlaceholder: String
    abstract val priorityUrgent: String
    abstract val priorityNormal: String
    abstract val addBtn: String
    abstract val noTasksTitle: String
    abstract val noTasksSub: String
    abstract val quickTask1Chip: String
    abstract val quickTask1Title: String
    abstract val quickTask2Chip: String
    abstract val quickTask2Title: String
    abstract val quickTask3Chip: String
    abstract val quickTask3Title: String
    abstract val taskDoneDesc: String
    abstract val taskPendingDesc: String
    abstract val taskRewardChip: String
    abstract val deleteTaskDesc: String
    abstract val celebTaskCompleted: String
    abstract val celebSessionCompleted: String

    // Apps Screen
    abstract val appsScreenTitle: String
    abstract val appsScreenEmptySub: String
    abstract val appsScreenActiveSub: String // "{0} apps protected"
    abstract val appsSearchHint: String
    abstract val clearSearchDesc: String
    abstract val filterAll: String
    abstract val filterSocial: String
    abstract val filterActive: String
    abstract val appsEmptyTitle: String
    abstract val appsEmptyDesc: String
    abstract val addAppBtn: String
    abstract val appsNotFoundTitle: String
    abstract val appsNotFoundDesc: String
    abstract val pickerTitle: String
    abstract val pickerSub: String
    abstract val refreshListDesc: String
    abstract val pickerSearchHint: String
    abstract val pickerLoading: String
    abstract val pickerSocialTag: String
    abstract val pickerAddedTag: String
    abstract val socialBadge: String
    abstract val scopeReelsOnly: String
    abstract val scopeFullApp: String
    abstract val ruleActiveScope: String // "Active • {0}"
    abstract val rulePaused: String
    abstract val removeAppDesc: String
    abstract val howToBlockLabel: String
    abstract val appModeLabel: String
    abstract val modeFollowGlobal: String
    abstract val modeFullBlock: String
    abstract val modeCurious: String

    // Interception Screen & Service
    abstract val socialAppFallback: String
    abstract val focusSceneDesc: String
    abstract val shieldIconDesc: String
    abstract val breatheIn: String
    abstract val breatheOut: String
    abstract val interceptBadgeAutoBreaker: String // "{0} • Auto-Breaker"
    abstract val interceptBadgeTenAttempts: String // "{0} • 10/10 Attempts"
    abstract val interceptBadgeScope: String // "{0} • {1}"
    abstract val interceptTitleAutoBreaker: String
    abstract val interceptTitleTenAttempts: String
    abstract val interceptTitleDeepFocus: String
    abstract val interceptTitleFullBlock: String
    abstract val interceptTitleCurious: String
    abstract val interceptSubAutoBreaker: String
    abstract val interceptSubTenAttempts: String
    abstract val interceptSubDeepFocus: String
    abstract val interceptSubSchedule: String
    abstract val interceptSubFullBlock: String
    abstract val interceptSubCurious: String
    abstract val interceptEarnedCredits: String // "Earned breaks: {0}"
    abstract val interceptRemainingCredits: String // "Curious breaks left today: {0}"
    abstract val interceptPendingTaskLabel: String
    abstract val interceptWorkToUnlockWarn: String
    abstract val interceptBtnWorkOnTask: String
    abstract val interceptBtnUnlockViaWork: String
    abstract val interceptBtnReturnFocus: String
    abstract val interceptBtnWait: String // "Please wait ({0}s)"
    abstract val interceptBtnTakeBreak: String // "Take Curious Break ({0}m)"
    abstract val shortsBlockedToast: String // "{0} Shorts blocked ({1}/{2})"

    // Strict Lock Dialog
    abstract val strictLockTitle: String
    abstract val strictLockPrompt: String // "To \"{0}\", solve this math check..."
    abstract val strictLockAnswerLabel: String
    abstract val strictLockGoBack: String
    abstract val strictLockConfirm: String
    abstract val strictLockWrongAnswer: String
    abstract val actionDisableMaster: String
    abstract val actionStartPause: String // "Start {0}-min pause timer"
    abstract val actionDisableApp: String // "Disable {0} protection"
    abstract val actionRemoveApp: String // "Remove {0} from list"
    abstract val actionDisableStrictLock: String
    abstract val actionDisableWorkToUnlock: String

    // Settings Hub & Sections
    abstract val settingsTitle: String
    abstract val settingsSubtitle: String
    abstract val openDesc: String
    abstract val backToSettingsDesc: String
    abstract val secLanguageTitle: String
    abstract val secLanguageSub: String
    abstract val secAppearanceTitle: String
    abstract val secAppearanceSub: String
    abstract val secStatsTitle: String
    abstract val secStatsSub: String
    abstract val secRulesTitle: String
    abstract val secRulesSub: String
    abstract val secNotifsTitle: String
    abstract val secNotifsSub: String
    abstract val secSoundTitle: String
    abstract val secSoundSub: String
    abstract val secPermsTitle: String
    abstract val secPermsSub: String
    abstract val langDefaultTag: String
    abstract val statsBadgesSummary: String // "{0}/{1} badges • Weekly chart"
    abstract val strictLockOnShort: String
    abstract val strictLockOffShort: String
    abstract val rulesSummary: String // "{0} • {1} daily breaks"
    abstract val notifsSummary: String // "{0} alerts active"
    abstract val permActiveShort: String
    abstract val permNeededShort: String

    // Language Sub-Page
    abstract val languageCardTitle: String
    abstract val languageCardSub: String
    abstract val languageActiveNote: String

    // Appearance Sub-Page
    abstract val themeCardTitle: String
    abstract val themeCardSub: String
    abstract val themeSystem: String
    abstract val themeLight: String
    abstract val themeDark: String

    // Stats & Badges Sub-Page
    abstract val badgesCardTitle: String
    abstract val weeklyStatsTitle: String
    abstract val weeklyStatsSub: String
    abstract val savedMinBadge: String // "{0}m saved"
    abstract val kpiTotalBlocks: String
    abstract val kpiTimeSaved: String
    abstract val kpiPeakDay: String
    abstract val weeklyEmptyHint: String
    abstract val dayInsightText: String // "{0}: {1} blocked • {2} breaks"
    abstract val approxSavedMin: String // "~{0}m saved"
    abstract val legendBlocked: String
    abstract val legendCurious: String
    abstract val topAppsTitle: String
    abstract val totalTimesCount: String // "Total {0}x"
    abstract val appBarDetail: String // "{0}x • {1}% (~{2}m)"
    abstract val badgeFirstBlockTitle: String
    abstract val badgeFirstBlockDesc: String
    abstract val badgeFirstTaskTitle: String
    abstract val badgeFirstTaskDesc: String
    abstract val badgeDeepThinkerTitle: String
    abstract val badgeDeepThinkerDesc: String
    abstract val badgeStreak3Title: String
    abstract val badgeStreak3Desc: String
    abstract val badgeScrollSlayerTitle: String
    abstract val badgeScrollSlayerDesc: String
    abstract val badgeGardenKeeperTitle: String
    abstract val badgeGardenKeeperDesc: String

    // Shield Rules Sub-Page
    abstract val antiTrapTitle: String
    abstract val workToUnlockTitle: String
    abstract val workToUnlockDesc: String
    abstract val strictLockOptionTitle: String
    abstract val strictLockOptionDesc: String
    abstract val curiousSettingsTitle: String
    abstract val curiousDailyLimitLabel: String
    abstract val timesCount: String // "{0} times"
    abstract val curiousBreakLengthLabel: String
    abstract val minutesCount: String // "{0} min"
    abstract val scheduleTitle: String
    abstract val scheduleSub: String
    abstract val scheduleStartBtn: String // "Start: {0}"
    abstract val scheduleEndBtn: String // "End: {0}"
    abstract val pickStartTimeTitle: String
    abstract val pickEndTimeTitle: String
    abstract val okBtn: String

    // Notifications Sub-Page
    abstract val smartPushTitle: String
    abstract val notifPermBannerText: String
    abstract val notifyTimerTitle: String
    abstract val notifyTimerDesc: String
    abstract val notifyPomodoroTitle: String
    abstract val notifyPomodoroDesc: String
    abstract val notifyDailyTitle: String
    abstract val notifyDailyDesc: String
    abstract val reminderTimeBtn: String // "Time: {0}"
    abstract val testNotifBtn: String
    abstract val dailyReminderTimeTitle: String
    abstract val setBtn: String

    // Sound & Vibration Sub-Page
    abstract val soundVibTitle: String
    abstract val soundVibSub: String
    abstract val soundPresetHeader: String
    abstract val currentSoundLabel: String // "Current sound: {0}"
    abstract val noCustomAudioText: String
    abstract val listenBtn: String
    abstract val pickRingtoneTitle: String
    abstract val pickRingtoneBtn: String
    abstract val audioFileBtn: String
    abstract val vibrationPatternHeader: String
    abstract val vibrateOnPauseEndTitle: String
    abstract val vibrateOnPauseEndDesc: String
    abstract val soundDefaultTitle: String
    abstract val soundDefaultDesc: String
    abstract val soundChimeTitle: String
    abstract val soundChimeDesc: String
    abstract val soundBellTitle: String
    abstract val soundBellDesc: String
    abstract val soundSilentTitle: String
    abstract val soundSilentDesc: String
    abstract val soundCustomTitle: String
    abstract val soundCustomDesc: String
    abstract val customToneFallback: String
    abstract val vibShortTitle: String
    abstract val vibDoubleTitle: String
    abstract val vibHeartbeatTitle: String
    abstract val vibUrgentTitle: String
    abstract val vibNoneTitle: String

    // Permissions Sub-Page
    abstract val sysPermsTitle: String
    abstract val accessibilityServiceLabel: String
    abstract val statusActive: String
    abstract val statusOff: String
    abstract val settingsBtn: String
    abstract val notifPermLabel: String
    abstract val statusGranted: String
    abstract val statusDenied: String

    // Notification Channels & Alerts
    abstract val chStatusName: String
    abstract val chStatusDesc: String
    abstract val chTimerName: String
    abstract val chTimerDesc: String
    abstract val chDailyName: String
    abstract val chDailyDesc: String
    abstract val notifPauseTitle: String
    abstract val notifPauseBody: String // "{0}" minutes
    abstract val notifPauseEndTitle: String
    abstract val notifPauseEndBody: String
    abstract val notifCuriousWarnTitle: String
    abstract val notifCuriousWarnBody: String // "{0}" appName
    abstract val notifPomodoroTitle: String
    abstract val notifPomodoroBody: String // "{0}" durationMinutes
    abstract val notifDailyPendingTitle: String // "{0}" pendingCount
    abstract val notifDailyPendingBody: String // "{0}" topTask
    abstract val notifDailyEmptyTitle: String
    abstract val notifDailyEmptyBodyWithBlocks: String // "{0}" todayBlocks
    abstract val notifDailyEmptyBodyDefault: String
    abstract val notifTestTitle: String
    abstract val notifTestBody: String // "{0}" soundTitle, "{1}" vibTitle

    // Weekdays & Time Formatting
    abstract val daySunShort: String
    abstract val dayMonShort: String
    abstract val dayTueShort: String
    abstract val dayWedShort: String
    abstract val dayThuShort: String
    abstract val dayFriShort: String
    abstract val daySatShort: String
    abstract val amLabel: String
    abstract val pmLabel: String
    open val useBengaliPeriodFormat: Boolean = false

    fun digits(value: Int): String = digits(value.toString())

    fun digits(value: Long): String = digits(value.toString())

    fun digits(value: String): String = if (useBengaliDigits) value.toBengaliDigits() else value

    fun fmt(template: String, vararg args: Any): String {
        var result = template
        args.forEachIndexed { index, arg ->
            val formatted = when (arg) {
                is Int -> digits(arg)
                is Long -> digits(arg)
                else -> arg.toString()
            }
            result = result.replace("{$index}", formatted)
        }
        return result
    }

    fun formatSeconds(totalSeconds: Long): String {
        val mins = totalSeconds / 60
        val secs = totalSeconds % 60
        return digits(String.format(Locale.US, "%02d:%02d", mins, secs))
    }

    fun formatTimeOfDay(totalMinutes: Int): String {
        val hour24 = (totalMinutes / 60) % 24
        val minute = totalMinutes % 60
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val clock = digits(String.format(Locale.US, "%d:%02d", hour12, minute))
        if (useBengaliPeriodFormat) {
            val period = when {
                hour24 < 5 -> "রাত"
                hour24 < 12 -> "সকাল"
                hour24 < 16 -> "দুপুর"
                hour24 < 19 -> "বিকাল"
                else -> "রাত"
            }
            return "$period $clock"
        }
        val amPm = if (hour24 < 12) amLabel else pmLabel
        return "$clock $amPm"
    }

    fun dayShort(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SUNDAY -> daySunShort
        Calendar.MONDAY -> dayMonShort
        Calendar.TUESDAY -> dayTueShort
        Calendar.WEDNESDAY -> dayWedShort
        Calendar.THURSDAY -> dayThuShort
        Calendar.FRIDAY -> dayFriShort
        Calendar.SATURDAY -> daySatShort
        else -> daySatShort
    }

    fun themeTitle(mode: AppThemeMode): String = when (mode) {
        AppThemeMode.SYSTEM -> themeSystem
        AppThemeMode.LIGHT -> themeLight
        AppThemeMode.DARK -> themeDark
    }

    fun soundTitle(preset: NotificationSoundPreset): String = when (preset) {
        NotificationSoundPreset.DEFAULT -> soundDefaultTitle
        NotificationSoundPreset.CHIME -> soundChimeTitle
        NotificationSoundPreset.ALERT_BELL -> soundBellTitle
        NotificationSoundPreset.SILENT -> soundSilentTitle
        NotificationSoundPreset.CUSTOM -> soundCustomTitle
    }

    fun soundDesc(preset: NotificationSoundPreset): String = when (preset) {
        NotificationSoundPreset.DEFAULT -> soundDefaultDesc
        NotificationSoundPreset.CHIME -> soundChimeDesc
        NotificationSoundPreset.ALERT_BELL -> soundBellDesc
        NotificationSoundPreset.SILENT -> soundSilentDesc
        NotificationSoundPreset.CUSTOM -> soundCustomDesc
    }

    fun vibrationTitle(option: VibrationPatternOption): String = when (option) {
        VibrationPatternOption.SHORT -> vibShortTitle
        VibrationPatternOption.DOUBLE -> vibDoubleTitle
        VibrationPatternOption.HEARTBEAT -> vibHeartbeatTitle
        VibrationPatternOption.URGENT_LONG -> vibUrgentTitle
        VibrationPatternOption.NONE -> vibNoneTitle
    }

    fun gardenStageTitle(stage: GardenStage): String = when (stage) {
        GardenStage.SEED -> stageSeedTitle
        GardenStage.SPROUT -> stageSproutTitle
        GardenStage.BUD -> stageBudTitle
        GardenStage.TREE -> stageTreeTitle
        GardenStage.SANCTUARY -> stageSanctuaryTitle
    }

    fun gardenStageSubtitle(stage: GardenStage): String = when (stage) {
        GardenStage.SEED -> stageSeedSub
        GardenStage.SPROUT -> stageSproutSub
        GardenStage.BUD -> stageBudSub
        GardenStage.TREE -> stageTreeSub
        GardenStage.SANCTUARY -> stageSanctuarySub
    }

    fun buildBadges(prefs: GlobalShieldPrefs): List<FocusBadge> = listOf(
        FocusBadge(
            id = "first_block",
            titleBn = badgeFirstBlockTitle,
            descriptionBn = badgeFirstBlockDesc,
            unlocked = prefs.totalBlocksLifetime >= 1,
            progressLabel = "${digits(prefs.totalBlocksLifetime.coerceAtMost(1))}/${digits(1)}"
        ),
        FocusBadge(
            id = "first_task",
            titleBn = badgeFirstTaskTitle,
            descriptionBn = badgeFirstTaskDesc,
            unlocked = prefs.totalTasksCompleted >= 1,
            progressLabel = "${digits(prefs.totalTasksCompleted.coerceAtMost(1))}/${digits(1)}"
        ),
        FocusBadge(
            id = "deep_thinker",
            titleBn = badgeDeepThinkerTitle,
            descriptionBn = badgeDeepThinkerDesc,
            unlocked = prefs.totalFocusSessionsCompleted >= 3,
            progressLabel = "${digits(prefs.totalFocusSessionsCompleted.coerceAtMost(3))}/${digits(3)}"
        ),
        FocusBadge(
            id = "streak_3",
            titleBn = badgeStreak3Title,
            descriptionBn = badgeStreak3Desc,
            unlocked = prefs.currentStreakDays >= 3,
            progressLabel = "${digits(prefs.currentStreakDays.coerceAtMost(3))}/${digits(3)}"
        ),
        FocusBadge(
            id = "scroll_slayer",
            titleBn = badgeScrollSlayerTitle,
            descriptionBn = badgeScrollSlayerDesc,
            unlocked = prefs.totalBlocksLifetime >= 25,
            progressLabel = "${digits(prefs.totalBlocksLifetime.coerceAtMost(25))}/${digits(25)}"
        ),
        FocusBadge(
            id = "garden_keeper",
            titleBn = badgeGardenKeeperTitle,
            descriptionBn = badgeGardenKeeperDesc,
            unlocked = prefs.focusXp >= 350,
            progressLabel = "${digits(prefs.focusXp.coerceAtMost(350))}/${digits(350)}"
        )
    )
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishAppStrings }
