package com.example

import com.example.data.local.AppRuleEntity
import com.example.data.model.AppModeOverride
import com.example.data.model.BadgeCatalog
import com.example.data.model.BlockScope
import com.example.data.model.GardenStage
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.ShieldMode
import com.example.domain.ShieldDecision
import com.example.domain.ShieldDecisionEngine
import com.example.domain.toBengaliDigits
import com.example.service.ReelsNodeDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShieldDecisionEngineTest {

    private val instagramRule = AppRuleEntity(
        packageName = "com.instagram.android",
        appName = "Instagram",
        isSocialPreset = true,
        isEnabled = true,
        blockScopeName = BlockScope.REELS_ONLY.name,
        modeOverrideName = AppModeOverride.FOLLOW_GLOBAL.name
    )

    @Test
    fun `pause timer temporarily allows enabled app`() {
        val now = 1_000_000L
        val prefs = GlobalShieldPrefs(
            isMasterEnabled = true,
            pauseUntilEpochMs = now + 5 * 60_000L
        )
        val decision = ShieldDecisionEngine.evaluate(
            prefs = prefs,
            rule = instagramRule,
            nowEpochMs = now,
            todayKey = "2026-12-12",
            currentMinuteOfDay = 600
        )
        assertEquals(ShieldDecision.Allow, decision)
    }

    @Test
    fun `curious mode switches to full block when daily quota exhausted and workToUnlock is off`() {
        val prefs = GlobalShieldPrefs(
            isMasterEnabled = true,
            globalMode = ShieldMode.CURIOUS,
            workToUnlockEnabled = false,
            curiousDailyLimit = 3,
            curiousUsedToday = 3,
            curiousLastResetDate = "2026-12-12"
        )
        val decision = ShieldDecisionEngine.evaluate(
            prefs = prefs,
            rule = instagramRule,
            nowEpochMs = 1_000_000L,
            todayKey = "2026-12-12",
            currentMinuteOfDay = 600
        )
        assertTrue(decision is ShieldDecision.Block)
        val block = decision as ShieldDecision.Block
        assertEquals(ShieldMode.FULL_BLOCK, block.effectiveMode)
        assertEquals(0, block.curiousRemaining)
    }

    @Test
    fun `workToUnlock limits curious quota by earned credits`() {
        val prefs = GlobalShieldPrefs(
            isMasterEnabled = true,
            globalMode = ShieldMode.CURIOUS,
            workToUnlockEnabled = true,
            earnedCuriousCredits = 2,
            curiousDailyLimit = 5
        )
        assertEquals(2, prefs.remainingCuriousQuota("2026-12-12"))

        val zeroCredits = prefs.copy(earnedCuriousCredits = 0)
        assertEquals(0, zeroCredits.remainingCuriousQuota("2026-12-12"))
    }

    @Test
    fun `deep focus lock overrides pause and curious mode to full block`() {
        val now = 1_000_000L
        val prefs = GlobalShieldPrefs(
            isMasterEnabled = true,
            globalMode = ShieldMode.CURIOUS,
            pauseUntilEpochMs = now + 10 * 60_000L,
            deepFocusUntilMs = now + 20 * 60_000L
        )
        val decision = ShieldDecisionEngine.evaluate(
            prefs = prefs,
            rule = instagramRule,
            nowEpochMs = now,
            todayKey = "2026-12-12",
            currentMinuteOfDay = 600
        )
        assertTrue(decision is ShieldDecision.Block)
        val block = decision as ShieldDecision.Block
        assertEquals(ShieldMode.FULL_BLOCK, block.effectiveMode)
        assertTrue(block.isDeepFocusForced)
    }

    @Test
    fun `overnight schedule enforces full block even when master switch is off`() {
        val prefs = GlobalShieldPrefs(
            isMasterEnabled = false,
            globalMode = ShieldMode.CURIOUS,
            scheduleEnabled = true,
            scheduleStartMinutes = 23 * 60,
            scheduleEndMinutes = 7 * 60
        )
        val decision = ShieldDecisionEngine.evaluate(
            prefs = prefs,
            rule = instagramRule,
            nowEpochMs = 1_000_000L,
            todayKey = "2026-12-12",
            currentMinuteOfDay = 2 * 60
        )
        assertTrue(decision is ShieldDecision.Block)
        val block = decision as ShieldDecision.Block
        assertEquals(ShieldMode.FULL_BLOCK, block.effectiveMode)
        assertTrue(block.isScheduleForced)
    }

    @Test
    fun `garden stage and badges progress accurately with XP and milestones`() {
        assertEquals(GardenStage.SEED, GardenStage.fromXp(10))
        assertEquals(GardenStage.SPROUT, GardenStage.fromXp(50))
        assertEquals(GardenStage.BUD, GardenStage.fromXp(200))
        assertEquals(GardenStage.TREE, GardenStage.fromXp(400))
        assertEquals(GardenStage.SANCTUARY, GardenStage.fromXp(800))

        val prefs = GlobalShieldPrefs(
            focusXp = 360,
            currentStreakDays = 3,
            totalTasksCompleted = 2,
            totalBlocksLifetime = 30,
            totalFocusSessionsCompleted = 3
        )
        val badges = BadgeCatalog.buildBadges(prefs)
        assertTrue(badges.all { it.unlocked })
    }

    @Test
    fun `reels node detector distinguishes youtube shorts from normal watch screen`() {
        assertTrue(
            ReelsNodeDetector.matchesShortFormNode(
                packageName = "com.google.android.youtube",
                viewId = "com.google.android.youtube:id/reel_watch_fragment",
                contentDescription = "",
                text = "",
                isSelected = false
            )
        )
        assertFalse(
            ReelsNodeDetector.matchesShortFormNode(
                packageName = "com.google.android.youtube",
                viewId = "com.google.android.youtube:id/shorts_pivot_button",
                contentDescription = "Shorts",
                text = "Shorts",
                isSelected = false
            )
        )
        assertFalse(
            ReelsNodeDetector.matchesShortFormNode(
                packageName = "com.google.android.youtube",
                viewId = "com.google.android.youtube:id/reel_item_container",
                contentDescription = "Shorts",
                text = "Shorts",
                isSelected = true
            )
        )
        assertFalse(
            ReelsNodeDetector.matchesShortFormNode(
                packageName = "com.instagram.android",
                viewId = "com.instagram.android:id/clips_tab",
                contentDescription = "Reels",
                text = "",
                isSelected = false,
                viewIdHints = listOf("com.instagram.android:id/clips_tab")
            )
        )
    }

    @Test
    fun `bengali digits converter formats numbers accurately`() {
        assertEquals("১২:০৫", "12:05".toBengaliDigits())
        assertEquals("৩০", 30.toBengaliDigits())
    }

    @Test
    fun `daily reminder scheduler picks today if future and tomorrow if passed`() {
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, 11, 12, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val nowMs = cal.timeInMillis

        // 11:30 AM today -> should be same day
        val sameDayMs = com.example.service.SmartNotificationScheduler.computeNextDailyTriggerMs(nowMs, 11 * 60 + 30)
        val sameDayCal = java.util.Calendar.getInstance().apply { timeInMillis = sameDayMs }
        assertEquals(12, sameDayCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(11, sameDayCal.get(java.util.Calendar.HOUR_OF_DAY))

        // 9:00 AM already passed at 10:00 AM -> should roll over to day 13
        val nextDayMs = com.example.service.SmartNotificationScheduler.computeNextDailyTriggerMs(nowMs, 9 * 60)
        val nextDayCal = java.util.Calendar.getInstance().apply { timeInMillis = nextDayMs }
        assertEquals(13, nextDayCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(9, nextDayCal.get(java.util.Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `sound presets and vibration patterns provide valid alert configs`() {
        val activeVibrations = com.example.data.model.VibrationPatternOption.entries.filter {
            it != com.example.data.model.VibrationPatternOption.NONE
        }
        assertTrue(activeVibrations.all { it.timingsMs.isNotEmpty() && it.timingsMs[0] == 0L })
        assertTrue(com.example.data.model.VibrationPatternOption.NONE.timingsMs.isEmpty())
        assertEquals(5, com.example.data.model.NotificationSoundPreset.entries.size)

        val defaultPrefs = GlobalShieldPrefs()
        assertEquals(com.example.data.model.NotificationSoundPreset.DEFAULT, defaultPrefs.soundPreset)
        assertEquals(com.example.data.model.VibrationPatternOption.DOUBLE, defaultPrefs.vibrationPattern)
        assertTrue(defaultPrefs.vibrateOnPauseEnd)
    }

    @Test
    fun `reels only full block backs to social app for attempts 1 to 9 and escalates on 10th`() {
        val block = ShieldDecision.Block(
            effectiveMode = ShieldMode.FULL_BLOCK,
            effectiveScope = BlockScope.REELS_ONLY,
            curiousRemaining = 0,
            curiousDurationMinutes = 2,
            isScheduleForced = false
        )

        var count = 0
        for (attempt in 1..9) {
            val res = ShieldDecisionEngine.resolveInterceptAction(block, count)
            assertEquals(com.example.domain.InterceptActionType.BACK_TO_APP_WITH_TOAST, res.actionType)
            assertEquals(attempt, res.displayAttemptNumber)
            assertEquals(attempt, res.nextAttemptCount)
            assertFalse(res.isEscalatedTenAttempts)
            count = res.nextAttemptCount
        }

        val tenth = ShieldDecisionEngine.resolveInterceptAction(block, count)
        assertEquals(com.example.domain.InterceptActionType.BACK_AND_OPEN_INTERVENTION, tenth.actionType)
        assertEquals(10, tenth.displayAttemptNumber)
        assertEquals(0, tenth.nextAttemptCount)
        assertTrue(tenth.isEscalatedTenAttempts)
    }

    @Test
    fun `curious reels mode opens unlock popup and full app scope navigates home`() {
        val curiousReels = ShieldDecision.Block(
            effectiveMode = ShieldMode.CURIOUS,
            effectiveScope = BlockScope.REELS_ONLY,
            curiousRemaining = 3,
            curiousDurationMinutes = 2,
            isScheduleForced = false
        )
        val curiousRes = ShieldDecisionEngine.resolveInterceptAction(curiousReels, 4)
        assertEquals(com.example.domain.InterceptActionType.BACK_AND_OPEN_INTERVENTION, curiousRes.actionType)
        assertEquals(4, curiousRes.nextAttemptCount)
        assertFalse(curiousRes.isEscalatedTenAttempts)

        val fullAppBlock = curiousReels.copy(
            effectiveMode = ShieldMode.FULL_BLOCK,
            effectiveScope = BlockScope.FULL_APP
        )
        val fullRes = ShieldDecisionEngine.resolveInterceptAction(fullAppBlock, 4)
        assertEquals(com.example.domain.InterceptActionType.HOME_AND_OPEN_INTERVENTION, fullRes.actionType)
        assertEquals(4, fullRes.nextAttemptCount)
    }

    @Test
    fun `default language is english and all eight requested languages resolve cleanly`() {
        val defaultPrefs = GlobalShieldPrefs()
        assertEquals(com.example.data.model.AppLanguage.ENGLISH, defaultPrefs.appLanguage)
        assertEquals(8, com.example.data.model.AppLanguage.entries.size)

        val expectedCodes = setOf("en", "bn", "ar", "ur", "hi", "ru", "ja", "zh")
        assertEquals(expectedCodes, com.example.data.model.AppLanguage.entries.map { it.code }.toSet())

        assertTrue(com.example.data.model.AppLanguage.ARABIC.isRtl)
        assertTrue(com.example.data.model.AppLanguage.URDU.isRtl)
        assertFalse(com.example.data.model.AppLanguage.ENGLISH.isRtl)
        assertFalse(com.example.data.model.AppLanguage.BENGALI.isRtl)

        com.example.data.model.AppLanguage.entries.forEach { lang ->
            val strings = com.example.ui.i18n.AppStringsCatalog.forLanguage(lang)
            assertEquals(lang, strings.language)
            assertTrue(strings.settingsTitle.isNotBlank())
            assertTrue(strings.secLanguageTitle.isNotBlank())
            assertTrue(strings.shortsBlockedToast.isNotBlank())
        }
    }
}
