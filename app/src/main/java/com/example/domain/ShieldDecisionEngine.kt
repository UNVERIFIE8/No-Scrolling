package com.example.domain

import com.example.data.local.AppRuleEntity
import com.example.data.model.AppModeOverride
import com.example.data.model.BlockScope
import com.example.data.model.GlobalShieldPrefs
import com.example.data.model.ShieldMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class ShieldDecision {
    data object Allow : ShieldDecision()
    data class Block(
        val effectiveMode: ShieldMode,
        val effectiveScope: BlockScope,
        val curiousRemaining: Int,
        val curiousDurationMinutes: Int,
        val isScheduleForced: Boolean,
        val isDeepFocusForced: Boolean = false,
        val workToUnlockEnabled: Boolean = true,
        val earnedCuriousCredits: Int = 0
    ) : ShieldDecision()
}

object ShieldDecisionEngine {

    fun evaluate(
        prefs: GlobalShieldPrefs,
        rule: AppRuleEntity?,
        nowEpochMs: Long,
        todayKey: String,
        currentMinuteOfDay: Int
    ): ShieldDecision {
        if (rule == null || !rule.isEnabled) {
            return ShieldDecision.Allow
        }

        val deepFocusForced = prefs.isDeepFocusActive(nowEpochMs)
        if (!deepFocusForced) {
            if (prefs.isPaused(nowEpochMs)) {
                return ShieldDecision.Allow
            }
            if (prefs.isCuriousSessionActive(rule.packageName, nowEpochMs)) {
                return ShieldDecision.Allow
            }
        }

        val scheduleForced = prefs.scheduleEnabled &&
            isWithinSchedule(
                currentMinuteOfDay = currentMinuteOfDay,
                startMinutes = prefs.scheduleStartMinutes,
                endMinutes = prefs.scheduleEndMinutes
            )

        if (!prefs.isMasterEnabled && !scheduleForced && !deepFocusForced) {
            return ShieldDecision.Allow
        }

        val effectiveMode = if (scheduleForced || deepFocusForced) {
            ShieldMode.FULL_BLOCK
        } else {
            when (rule.modeOverride) {
                AppModeOverride.FOLLOW_GLOBAL -> prefs.globalMode
                AppModeOverride.FULL_BLOCK -> ShieldMode.FULL_BLOCK
                AppModeOverride.CURIOUS -> ShieldMode.CURIOUS
            }
        }

        val remainingCurious = prefs.remainingCuriousQuota(todayKey)
        val resolvedMode = if (effectiveMode == ShieldMode.CURIOUS && !prefs.workToUnlockEnabled && remainingCurious <= 0) {
            ShieldMode.FULL_BLOCK
        } else {
            effectiveMode
        }

        return ShieldDecision.Block(
            effectiveMode = resolvedMode,
            effectiveScope = rule.blockScope,
            curiousRemaining = remainingCurious,
            curiousDurationMinutes = prefs.curiousDurationMinutes,
            isScheduleForced = scheduleForced,
            isDeepFocusForced = deepFocusForced,
            workToUnlockEnabled = prefs.workToUnlockEnabled,
            earnedCuriousCredits = prefs.earnedCuriousCredits
        )
    }

    fun isWithinSchedule(
        currentMinuteOfDay: Int,
        startMinutes: Int,
        endMinutes: Int
    ): Boolean {
        if (startMinutes == endMinutes) return true
        return if (startMinutes < endMinutes) {
            currentMinuteOfDay in startMinutes until endMinutes
        } else {
            currentMinuteOfDay >= startMinutes || currentMinuteOfDay < endMinutes
        }
    }

    fun currentDateKey(nowEpochMs: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(nowEpochMs))
    }

    fun currentMinuteOfDay(nowEpochMs: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowEpochMs }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    const val SHORTS_ESCALATION_THRESHOLD = 10

    fun resolveInterceptAction(
        decision: ShieldDecision.Block,
        currentReelsAttemptCount: Int,
        threshold: Int = SHORTS_ESCALATION_THRESHOLD
    ): ReelsInterceptResolution {
        if (decision.effectiveScope == BlockScope.FULL_APP) {
            return ReelsInterceptResolution(
                actionType = InterceptActionType.HOME_AND_OPEN_INTERVENTION,
                nextAttemptCount = currentReelsAttemptCount,
                isEscalatedTenAttempts = false,
                displayAttemptNumber = 0
            )
        }

        if (decision.effectiveMode == ShieldMode.CURIOUS) {
            return ReelsInterceptResolution(
                actionType = InterceptActionType.BACK_AND_OPEN_INTERVENTION,
                nextAttemptCount = currentReelsAttemptCount,
                isEscalatedTenAttempts = false,
                displayAttemptNumber = 0
            )
        }

        val safeThreshold = threshold.coerceAtLeast(1)
        val newAttempt = currentReelsAttemptCount + 1
        return if (newAttempt >= safeThreshold) {
            ReelsInterceptResolution(
                actionType = InterceptActionType.BACK_AND_OPEN_INTERVENTION,
                nextAttemptCount = 0,
                isEscalatedTenAttempts = true,
                displayAttemptNumber = safeThreshold
            )
        } else {
            ReelsInterceptResolution(
                actionType = InterceptActionType.BACK_TO_APP_WITH_TOAST,
                nextAttemptCount = newAttempt,
                isEscalatedTenAttempts = false,
                displayAttemptNumber = newAttempt
            )
        }
    }
}

enum class InterceptActionType {
    BACK_TO_APP_WITH_TOAST,
    BACK_AND_OPEN_INTERVENTION,
    HOME_AND_OPEN_INTERVENTION
}

data class ReelsInterceptResolution(
    val actionType: InterceptActionType,
    val nextAttemptCount: Int,
    val isEscalatedTenAttempts: Boolean,
    val displayAttemptNumber: Int
)

fun Int.toBengaliDigits(): String = this.toString().toBengaliDigits()

fun Long.toBengaliDigits(): String = this.toString().toBengaliDigits()

fun String.toBengaliDigits(): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(length) {
        for (ch in this@toBengaliDigits) {
            if (ch in '0'..'9') {
                append(map[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

fun formatSecondsBengali(totalSeconds: Long): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    val raw = String.format(Locale.US, "%02d:%02d", mins, secs)
    return raw.toBengaliDigits()
}

fun formatTimeOfDayBengali(totalMinutes: Int): String {
    val hour24 = (totalMinutes / 60) % 24
    val minute = totalMinutes % 60
    val period = when {
        hour24 < 5 -> "রাত"
        hour24 < 12 -> "সকাল"
        hour24 < 16 -> "দুপুর"
        hour24 < 19 -> "বিকাল"
        else -> "রাত"
    }
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return "$period ${String.format(Locale.US, "%d:%02d", hour12, minute).toBengaliDigits()}"
}
