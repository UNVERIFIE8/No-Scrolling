package com.example.data.model

import androidx.compose.runtime.Immutable

enum class ShieldMode {
    FULL_BLOCK,
    CURIOUS
}

enum class AppModeOverride {
    FOLLOW_GLOBAL,
    FULL_BLOCK,
    CURIOUS
}

enum class BlockScope {
    REELS_ONLY,
    FULL_APP
}

enum class BlockActionType {
    BLOCKED,
    CURIOUS_GRANTED
}

enum class TaskPriority {
    URGENT,
    NORMAL
}

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English", "English", isRtl = false),
    BENGALI("bn", "বাংলা", "Bengali", isRtl = false),
    ARABIC("ar", "العربية", "Arabic", isRtl = true),
    URDU("ur", "اردو", "Urdu", isRtl = true),
    HINDI("hi", "हिन्दी", "Hindi", isRtl = false),
    RUSSIAN("ru", "Русский", "Russian", isRtl = false),
    JAPANESE("ja", "日本語", "Japanese", isRtl = false),
    CHINESE("zh", "中文", "Chinese", isRtl = false);

    companion object {
        fun fromCode(value: String?): AppLanguage {
            if (value.isNullOrBlank()) return ENGLISH
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) || it.code.equals(value, ignoreCase = true)
            } ?: ENGLISH
        }
    }
}

enum class AppThemeMode(val titleBn: String) {
    SYSTEM("সিস্টেম"),
    LIGHT("লাইট"),
    DARK("ডার্ক")
}

enum class NotificationSoundPreset(
    val titleBn: String,
    val descBn: String
) {
    DEFAULT("ডিফল্ট টোন", "ফোনের সাধারণ নোটিফিকেশন সাউন্ড"),
    CHIME("শান্ত চাইম", "মৃদু ও আরামদায়ক ফোকাস ধ্বনি"),
    ALERT_BELL("স্পষ্ট ঘণ্টা", "পজ শেষ হলে জোরালো সতর্কতা"),
    SILENT("নিঃশব্দ", "কোনো সাউন্ড বাজবে না"),
    CUSTOM("কাস্টম অডিও", "ফোন থেকে বেছে নেওয়া নিজের টোন")
}

enum class VibrationPatternOption(
    val titleBn: String,
    val timingsMs: LongArray
) {
    SHORT("হালকা (১ বার)", longArrayOf(0L, 220L)),
    DOUBLE("ডাবল ট্যাপ (২ বার)", longArrayOf(0L, 200L, 140L, 240L)),
    HEARTBEAT("হার্টবিট প্যাটার্ন", longArrayOf(0L, 160L, 110L, 360L, 160L, 160L)),
    URGENT_LONG("দীর্ঘ সতর্কতা (৩ বার)", longArrayOf(0L, 420L, 150L, 420L, 150L, 520L)),
    NONE("বন্ধ", longArrayOf())
}

enum class GardenStage(
    val levelNumber: Int,
    val minXp: Int,
    val nextLevelXp: Int,
    val titleBn: String,
    val subtitleBn: String
) {
    SEED(
        levelNumber = 1,
        minXp = 0,
        nextLevelXp = 50,
        titleBn = "অঙ্কুরিত বীজ",
        subtitleBn = "প্রথম পদক্ষেপ — স্ক্রল এড়িয়ে যাত্রা শুরু"
    ),
    SPROUT(
        levelNumber = 2,
        minXp = 50,
        nextLevelXp = 150,
        titleBn = "সবুজ চারা",
        subtitleBn = "ধীরে ধীরে ফোকাসের শিকড় গজাচ্ছে"
    ),
    BUD(
        levelNumber = 3,
        minXp = 150,
        nextLevelXp = 350,
        titleBn = "প্রস্ফুটিত কুঁড়ি",
        subtitleBn = "আপনার মনোযোগে নতুন প্রাণ ফিরছে"
    ),
    TREE(
        levelNumber = 4,
        minXp = 350,
        nextLevelXp = 700,
        titleBn = "সবুজ বৃক্ষ",
        subtitleBn = "শক্তিশালী ফোকাস অভ্যাস গড়ে উঠেছে"
    ),
    SANCTUARY(
        levelNumber = 5,
        minXp = 700,
        nextLevelXp = 1200,
        titleBn = "ফুলেল অভয়ারণ্য",
        subtitleBn = "অসাধারণ আত্মনিয়ন্ত্রণ ও প্রোডাক্টিভিটি!"
    );

    companion object {
        fun fromXp(xp: Int): GardenStage {
            return entries.lastOrNull { xp >= it.minXp } ?: SEED
        }
    }
}

@Immutable
data class FocusBadge(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val unlocked: Boolean,
    val progressLabel: String
)

@Immutable
data class GlobalShieldPrefs(
    val isMasterEnabled: Boolean = true,
    val globalMode: ShieldMode = ShieldMode.FULL_BLOCK,
    val pauseUntilEpochMs: Long = 0L,
    val curiousDailyLimit: Int = 3,
    val curiousDurationMinutes: Int = 2,
    val curiousUsedToday: Int = 0,
    val curiousLastResetDate: String = "",
    val curiousSessionActiveUntilMs: Long = 0L,
    val curiousSessionPackage: String = "",
    val scheduleEnabled: Boolean = false,
    val scheduleStartMinutes: Int = 23 * 60,
    val scheduleEndMinutes: Int = 7 * 60,
    // v2 Productivity, Garden & Anti-Trap
    val focusXp: Int = 0,
    val currentStreakDays: Int = 0,
    val lastActiveStreakDate: String = "",
    val earnedCuriousCredits: Int = 0,
    val workToUnlockEnabled: Boolean = true,
    val strictLockEnabled: Boolean = false,
    val deepFocusUntilMs: Long = 0L,
    val totalTasksCompleted: Int = 0,
    val totalFocusSessionsCompleted: Int = 0,
    val totalBlocksLifetime: Int = 0,
    // Smart Local Notifications
    val notifyTimerAlertsEnabled: Boolean = true,
    val notifyPomodoroEndEnabled: Boolean = true,
    val notifyDailyReminderEnabled: Boolean = true,
    val dailyReminderMinutes: Int = 9 * 60,
    // Custom Sound & Vibration
    val soundPreset: NotificationSoundPreset = NotificationSoundPreset.DEFAULT,
    val customSoundUri: String = "",
    val customSoundLabel: String = "",
    val vibrationPattern: VibrationPatternOption = VibrationPatternOption.DOUBLE,
    val vibrateOnPauseEnd: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH
) {
    fun isPaused(nowMs: Long): Boolean = pauseUntilEpochMs > nowMs && !isDeepFocusActive(nowMs)

    fun remainingPauseSeconds(nowMs: Long): Long =
        ((pauseUntilEpochMs - nowMs).coerceAtLeast(0L) + 999L) / 1000L

    fun isDeepFocusActive(nowMs: Long): Boolean = deepFocusUntilMs > nowMs

    fun remainingDeepFocusSeconds(nowMs: Long): Long =
        ((deepFocusUntilMs - nowMs).coerceAtLeast(0L) + 999L) / 1000L

    fun isCuriousSessionActive(packageName: String, nowMs: Long): Boolean =
        !isDeepFocusActive(nowMs) &&
            curiousSessionActiveUntilMs > nowMs &&
            (curiousSessionPackage.isEmpty() || curiousSessionPackage == packageName)

    fun remainingCuriousQuota(todayKey: String): Int {
        val used = if (curiousLastResetDate == todayKey) curiousUsedToday else 0
        val dailyLeft = (curiousDailyLimit - used).coerceAtLeast(0)
        return if (workToUnlockEnabled) {
            minOf(dailyLeft, earnedCuriousCredits.coerceAtLeast(0))
        } else {
            dailyLeft
        }
    }

    fun gardenStage(): GardenStage = GardenStage.fromXp(focusXp)

    fun stageProgressFraction(): Float {
        val stage = gardenStage()
        val span = (stage.nextLevelXp - stage.minXp).coerceAtLeast(1)
        return ((focusXp - stage.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}

object BadgeCatalog {
    fun buildBadges(prefs: GlobalShieldPrefs): List<FocusBadge> = listOf(
        FocusBadge(
            id = "first_block",
            titleBn = "প্রথম প্রতিরোধ",
            descriptionBn = "১ম বার স্ক্রলিং আটকানো",
            unlocked = prefs.totalBlocksLifetime >= 1,
            progressLabel = "${prefs.totalBlocksLifetime.coerceAtMost(1)}/১"
        ),
        FocusBadge(
            id = "first_task",
            titleBn = "কর্মঠ সূচনা",
            descriptionBn = "প্রথম দৈনিক কাজ সম্পন্ন",
            unlocked = prefs.totalTasksCompleted >= 1,
            progressLabel = "${prefs.totalTasksCompleted.coerceAtMost(1)}/১"
        ),
        FocusBadge(
            id = "deep_thinker",
            titleBn = "গভীর মনোযোগী",
            descriptionBn = "৩টি ফোকাস টাইমার সেশন সম্পন্ন",
            unlocked = prefs.totalFocusSessionsCompleted >= 3,
            progressLabel = "${prefs.totalFocusSessionsCompleted.coerceAtMost(3)}/৩"
        ),
        FocusBadge(
            id = "streak_3",
            titleBn = "৩ দিনের শৃঙ্খলা",
            descriptionBn = "টানা ৩ দিন ফোকাস স্ট্রিক",
            unlocked = prefs.currentStreakDays >= 3,
            progressLabel = "${prefs.currentStreakDays.coerceAtMost(3)}/৩"
        ),
        FocusBadge(
            id = "scroll_slayer",
            titleBn = "রিলস জয়ী",
            descriptionBn = "২৫ বার অপ্রয়োজনীয় স্ক্রল ব্লক",
            unlocked = prefs.totalBlocksLifetime >= 25,
            progressLabel = "${prefs.totalBlocksLifetime.coerceAtMost(25)}/২৫"
        ),
        FocusBadge(
            id = "garden_keeper",
            titleBn = "বাগান রক্ষক",
            descriptionBn = "৩৫০+ ফোকাস XP অর্জন",
            unlocked = prefs.focusXp >= 350,
            progressLabel = "${prefs.focusXp.coerceAtMost(350)}/৩৫০"
        )
    )
}

@Immutable
data class DailyStatPoint(
    val dateKey: String,
    val labelBengali: String,
    val blockedCount: Int,
    val curiousCount: Int,
    val dayOfWeek: Int = 7
)

@Immutable
data class AppBlockedCount(
    val packageName: String,
    val appName: String,
    val count: Int
)

@Immutable
data class InstallableAppInfo(
    val packageName: String,
    val appName: String,
    val isSocialPreset: Boolean
)
