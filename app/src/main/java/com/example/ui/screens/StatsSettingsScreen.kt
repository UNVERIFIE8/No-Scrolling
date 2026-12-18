package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.VibrationPatternOption
import com.example.service.SoundAndVibrationPlayer
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.StaggeredRevealItem
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.toneGradientColors
import com.example.ui.components.toneTextColor
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFloatingBarInset
import com.example.ui.viewmodel.DashboardUiState

private enum class SettingsSection(
    val icon: ImageVector,
    val tone: TactileTone
) {
    LANGUAGE(
        icon = Icons.Default.Language,
        tone = TactileTone.COBALT
    ),
    APPEARANCE(
        icon = Icons.Default.Palette,
        tone = TactileTone.VIOLET
    ),
    STATS_BADGES(
        icon = Icons.Default.BarChart,
        tone = TactileTone.EMERALD
    ),
    SHIELD_RULES(
        icon = Icons.Default.Lock,
        tone = TactileTone.CORAL
    ),
    NOTIFICATIONS(
        icon = Icons.Default.Notifications,
        tone = TactileTone.COBALT
    ),
    SOUND_VIBRATION(
        icon = Icons.Default.MusicNote,
        tone = TactileTone.TEAL
    ),
    PERMISSIONS(
        icon = Icons.Default.Shield,
        tone = TactileTone.AMBER
    );

    fun title(s: AppStrings): String = when (this) {
        LANGUAGE -> s.secLanguageTitle
        APPEARANCE -> s.secAppearanceTitle
        STATS_BADGES -> s.secStatsTitle
        SHIELD_RULES -> s.secRulesTitle
        NOTIFICATIONS -> s.secNotifsTitle
        SOUND_VIBRATION -> s.secSoundTitle
        PERMISSIONS -> s.secPermsTitle
    }

    fun subtitle(s: AppStrings): String = when (this) {
        LANGUAGE -> s.secLanguageSub
        APPEARANCE -> s.secAppearanceSub
        STATS_BADGES -> s.secStatsSub
        SHIELD_RULES -> s.secRulesSub
        NOTIFICATIONS -> s.secNotifsSub
        SOUND_VIBRATION -> s.secSoundSub
        PERMISSIONS -> s.secPermsSub
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsSettingsScreen(
    uiState: DashboardUiState,
    rootResetSignal: Int = 0,
    openStatsSignal: Int = 0,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onUpdateCuriousConfig: (dailyLimit: Int, durationMinutes: Int) -> Unit,
    onUpdateScheduleConfig: (enabled: Boolean, startMinutes: Int, endMinutes: Int) -> Unit,
    onToggleWorkToUnlock: (Boolean) -> Unit,
    onToggleStrictLock: (Boolean) -> Unit,
    onUpdateNotificationSettings: (timerAlerts: Boolean, pomodoroEnd: Boolean, dailyReminder: Boolean, dailyMinutes: Int) -> Unit,
    onUpdateSoundAndVibration: (
        soundPreset: NotificationSoundPreset,
        customSoundUri: String,
        customSoundLabel: String,
        vibrationPattern: VibrationPatternOption,
        vibrateOnPauseEnd: Boolean
    ) -> Unit,
    onPreviewSound: (soundPreset: NotificationSoundPreset, customSoundUri: String) -> Unit,
    onPreviewVibration: (VibrationPatternOption) -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRefreshPermissions: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    var activeSectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val activeSection = remember(activeSectionName) {
        activeSectionName?.let { name -> SettingsSection.entries.firstOrNull { it.name == name } }
    }

    LaunchedEffect(rootResetSignal) {
        if (rootResetSignal > 0) {
            activeSectionName = null
        }
    }

    var lastHandledStatsSignal by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(openStatsSignal) {
        if (openStatsSignal > lastHandledStatsSignal) {
            activeSectionName = SettingsSection.STATS_BADGES.name
            lastHandledStatsSignal = openStatsSignal
        }
    }

    BackHandler(enabled = activeSection != null) {
        activeSectionName = null
    }

    var notifPromptStartedAtMs by remember { mutableLongStateOf(0L) }
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            onRefreshPermissions()
            if (!granted && System.currentTimeMillis() - notifPromptStartedAtMs < 350L &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                runCatching { context.startActivity(intent) }
            }
        }
    )
    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPromptStartedAtMs = System.currentTimeMillis()
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri = result.data?.let { data ->
                IntentCompat.getParcelableExtra(data, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            }
            if (pickedUri != null) {
                val title = SoundAndVibrationPlayer.resolveAudioTitle(context, pickedUri, s.customToneFallback)
                onUpdateSoundAndVibration(
                    NotificationSoundPreset.CUSTOM,
                    pickedUri.toString(),
                    title,
                    uiState.prefs.vibrationPattern,
                    uiState.prefs.vibrateOnPauseEnd
                )
                onPreviewSound(NotificationSoundPreset.CUSTOM, pickedUri.toString())
            }
        }
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val title = SoundAndVibrationPlayer.resolveAudioTitle(context, uri, s.customToneFallback)
            onUpdateSoundAndVibration(
                NotificationSoundPreset.CUSTOM,
                uri.toString(),
                title,
                uiState.prefs.vibrationPattern,
                uiState.prefs.vibrateOnPauseEnd
            )
            onPreviewSound(NotificationSoundPreset.CUSTOM, uri.toString())
        }
    }

    var pickingStartTime by remember { mutableStateOf(false) }
    var pickingEndTime by remember { mutableStateOf(false) }
    var pickingDailyReminderTime by remember { mutableStateOf(false) }

    val badges = remember(uiState.prefs, s) { s.buildBadges(uiState.prefs) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = activeSection,
            transitionSpec = {
                fadeIn(tween(110, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(80, easing = FastOutSlowInEasing))
            },
            label = "settingsSubPageNav",
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) { section ->
            if (section == null) {
                SettingsCategoryHub(
                    uiState = uiState,
                    unlockedBadges = badges.count { it.unlocked },
                    totalBadges = badges.size,
                    onSelectSection = { chosen -> activeSectionName = chosen.name }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "subpage_topbar", contentType = "topbar") {
                        SettingsSubPageTopBar(
                            section = section,
                            onBack = { activeSectionName = null }
                        )
                    }

                    when (section) {
                        SettingsSection.LANGUAGE -> {
                            item(key = "sub_language", contentType = "language") {
                                LanguageSettingsSection(
                                    selectedLanguage = uiState.prefs.appLanguage,
                                    onSelectLanguage = onSelectAppLanguage
                                )
                            }
                        }

                        SettingsSection.APPEARANCE -> {
                            item(key = "sub_appearance", contentType = "appearance") {
                                AppearanceSettingsSection(
                                    selectedThemeMode = uiState.prefs.themeMode,
                                    onSelectThemeMode = onSelectThemeMode
                                )
                            }
                        }

                        SettingsSection.STATS_BADGES -> {
                            item(key = "sub_badges", contentType = "badges") {
                                BadgesCollectionSection(badges = badges)
                            }
                            item(key = "sub_weekly_chart", contentType = "weekly_chart") {
                                WeeklyStatsSection(uiState = uiState)
                            }
                            if (uiState.topBlockedApps.isNotEmpty()) {
                                item(key = "sub_top_apps", contentType = "top_apps") {
                                    TopBlockedAppsSection(uiState = uiState)
                                }
                            }
                        }

                        SettingsSection.SHIELD_RULES -> {
                            item(key = "sub_antitrap", contentType = "anti_trap") {
                                AntiTrapRulesSection(
                                    uiState = uiState,
                                    onToggleWorkToUnlock = onToggleWorkToUnlock,
                                    onToggleStrictLock = onToggleStrictLock
                                )
                            }
                            item(key = "sub_curious", contentType = "curious_config") {
                                CuriousConfigSection(
                                    uiState = uiState,
                                    onUpdateCuriousConfig = onUpdateCuriousConfig
                                )
                            }
                            item(key = "sub_schedule", contentType = "focus_schedule") {
                                FocusScheduleSection(
                                    uiState = uiState,
                                    onUpdateScheduleConfig = onUpdateScheduleConfig,
                                    onPickStartTime = { pickingStartTime = true },
                                    onPickEndTime = { pickingEndTime = true }
                                )
                            }
                        }

                        SettingsSection.NOTIFICATIONS -> {
                            item(key = "sub_notifications", contentType = "notifications") {
                                NotificationsSettingsSection(
                                    uiState = uiState,
                                    hasNotificationPerm = uiState.hasNotificationPermission,
                                    onRequestNotificationPerm = requestNotificationPermission,
                                    onUpdateNotificationSettings = onUpdateNotificationSettings,
                                    onPickDailyReminderTime = { pickingDailyReminderTime = true },
                                    onSendTestNotification = onSendTestNotification
                                )
                            }
                        }

                        SettingsSection.SOUND_VIBRATION -> {
                            item(key = "sub_sound_vibration", contentType = "sound_vibration") {
                                SoundVibrationSettingsSection(
                                    uiState = uiState,
                                    onUpdateSoundAndVibration = onUpdateSoundAndVibration,
                                    onPreviewSound = onPreviewSound,
                                    onPreviewVibration = onPreviewVibration,
                                    onPickRingtone = {
                                        val existingUri = uiState.prefs.customSoundUri
                                            .takeIf { it.isNotBlank() }
                                            ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                        val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, s.pickRingtoneTitle)
                                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                            if (existingUri != null) {
                                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                            }
                                        }
                                        runCatching { ringtonePickerLauncher.launch(pickerIntent) }
                                    },
                                    onPickAudioFile = {
                                        runCatching { audioFilePickerLauncher.launch(arrayOf("audio/*")) }
                                    }
                                )
                            }
                        }

                        SettingsSection.PERMISSIONS -> {
                            item(key = "sub_permissions", contentType = "permissions") {
                                SystemPermissionsSection(
                                    isAccessibilityEnabled = uiState.isAccessibilityEnabled,
                                    hasNotificationPerm = uiState.hasNotificationPermission,
                                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                                    onRequestNotificationPerm = requestNotificationPermission
                                )
                            }
                        }
                    }

                    item(key = "sub_bottom_spacer", contentType = "spacer") {
                        Spacer(
                            modifier = Modifier
                                .navigationBarsPadding()
                                .height(12.dp + LocalFloatingBarInset.current)
                        )
                    }
                }
            }
        }
    }

    if (pickingStartTime) {
        val state = rememberTimePickerState(
            initialHour = uiState.prefs.scheduleStartMinutes / 60,
            initialMinute = uiState.prefs.scheduleStartMinutes % 60
        )
        AlertDialog(
            onDismissRequest = { pickingStartTime = false },
            title = { Text(s.pickStartTimeTitle) },
            text = { TimePicker(state = state) },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateScheduleConfig(
                            uiState.prefs.scheduleEnabled,
                            state.hour * 60 + state.minute,
                            uiState.prefs.scheduleEndMinutes
                        )
                        pickingStartTime = false
                    }
                ) {
                    Text(s.okBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartTime = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (pickingEndTime) {
        val state = rememberTimePickerState(
            initialHour = uiState.prefs.scheduleEndMinutes / 60,
            initialMinute = uiState.prefs.scheduleEndMinutes % 60
        )
        AlertDialog(
            onDismissRequest = { pickingEndTime = false },
            title = { Text(s.pickEndTimeTitle) },
            text = { TimePicker(state = state) },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateScheduleConfig(
                            uiState.prefs.scheduleEnabled,
                            uiState.prefs.scheduleStartMinutes,
                            state.hour * 60 + state.minute
                        )
                        pickingEndTime = false
                    }
                ) {
                    Text(s.okBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingEndTime = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }

    if (pickingDailyReminderTime) {
        val state = rememberTimePickerState(
            initialHour = uiState.prefs.dailyReminderMinutes / 60,
            initialMinute = uiState.prefs.dailyReminderMinutes % 60
        )
        AlertDialog(
            onDismissRequest = { pickingDailyReminderTime = false },
            title = { Text(s.dailyReminderTimeTitle) },
            text = { TimePicker(state = state) },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateNotificationSettings(
                            uiState.prefs.notifyTimerAlertsEnabled,
                            uiState.prefs.notifyPomodoroEndEnabled,
                            uiState.prefs.notifyDailyReminderEnabled,
                            state.hour * 60 + state.minute
                        )
                        pickingDailyReminderTime = false
                    }
                ) {
                    Text(s.setBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingDailyReminderTime = false }) {
                    Text(s.cancelBtn)
                }
            }
        )
    }
}

@Composable
private fun SettingsCategoryHub(
    uiState: DashboardUiState,
    unlockedBadges: Int,
    totalBadges: Int,
    onSelectSection: (SettingsSection) -> Unit
) {
    val sections = SettingsSection.entries
    val s = LocalAppStrings.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "settings_hub_header", contentType = "header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Settings,
                    tone = TactileTone.AMBER,
                    size = 44.dp,
                    iconSize = 22.dp
                )
                Column {
                    Text(
                        text = s.settingsTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.settingsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        itemsIndexed(
            items = sections,
            key = { _, section -> section.name },
            contentType = { _, _ -> "settings_category_row" }
        ) { index, section ->
            val liveSummary = remember(
                section,
                s,
                uiState.prefs,
                uiState.isAccessibilityEnabled,
                unlockedBadges,
                totalBadges
            ) {
                when (section) {
                    SettingsSection.LANGUAGE -> {
                        val lang = uiState.prefs.appLanguage
                        if (lang == AppLanguage.ENGLISH) {
                            "${lang.nativeName} (${s.langDefaultTag})"
                        } else {
                            "${lang.nativeName} • ${lang.englishName}"
                        }
                    }
                    SettingsSection.APPEARANCE -> s.themeTitle(uiState.prefs.themeMode)
                    SettingsSection.STATS_BADGES -> s.fmt(s.statsBadgesSummary, unlockedBadges, totalBadges)
                    SettingsSection.SHIELD_RULES -> {
                        val lockText = if (uiState.prefs.strictLockEnabled) s.strictLockOnShort else s.strictLockOffShort
                        s.fmt(s.rulesSummary, lockText, uiState.prefs.curiousDailyLimit)
                    }
                    SettingsSection.NOTIFICATIONS -> {
                        val activeAlerts = listOf(
                            uiState.prefs.notifyTimerAlertsEnabled,
                            uiState.prefs.notifyPomodoroEndEnabled,
                            uiState.prefs.notifyDailyReminderEnabled
                        ).count { it }
                        s.fmt(s.notifsSummary, activeAlerts)
                    }
                    SettingsSection.SOUND_VIBRATION ->
                        "${s.soundTitle(uiState.prefs.soundPreset)} • ${s.vibrationTitle(uiState.prefs.vibrationPattern)}"
                    SettingsSection.PERMISSIONS ->
                        if (uiState.isAccessibilityEnabled) s.permActiveShort else s.permNeededShort
                }
            }

            StaggeredRevealItem(index = index) {
                SettingsCategoryRow(
                    section = section,
                    liveSummary = liveSummary,
                    onClick = { onSelectSection(section) }
                )
            }
        }

        item(key = "settings_hub_spacer", contentType = "spacer") {
            Spacer(
                modifier = Modifier
                    .navigationBarsPadding()
                    .height(12.dp + LocalFloatingBarInset.current)
            )
        }
    }
}

@Composable
private fun SettingsCategoryRow(
    section: SettingsSection,
    liveSummary: String,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val (accentColor, _, _) = toneGradientColors(section.tone)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "settingsCategoryScale"
    )
    val cardShape = remember { RoundedCornerShape(22.dp) }

    VibrantSectionCard(
        accentTone = section.tone,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        modifier = Modifier
            .graphicsLayer {
                val scale = scaleState.value
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = accentColor),
                onClick = onClick
            )
            .testTag("settings_category_${section.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ColorfulIconBadge(
                icon = section.icon,
                tone = section.tone,
                size = 44.dp,
                iconSize = 22.dp,
                cornerRadius = 14.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = section.title(s),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = liveSummary,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = toneTextColor(section.tone),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = s.openDesc,
                    tint = toneTextColor(section.tone),
                    modifier = Modifier
                        .padding(6.dp)
                        .size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsSubPageTopBar(
    section: SettingsSection,
    onBack: () -> Unit
) {
    val s = LocalAppStrings.current
    val (accentColor, _, _) = toneGradientColors(section.tone)
    val backShape = remember { RoundedCornerShape(16.dp) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = backShape,
            color = accentColor.copy(alpha = 0.16f),
            contentColor = toneTextColor(section.tone),
            modifier = Modifier
                .size(48.dp)
                .clip(backShape)
                .clickable(onClick = onBack)
                .testTag("settings_back_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = s.backToSettingsDesc,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        ColorfulIconBadge(
            icon = section.icon,
            tone = section.tone,
            size = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 13.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = section.title(s),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = section.subtitle(s),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
