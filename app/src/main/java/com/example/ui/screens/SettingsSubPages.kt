package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.DailyStatPoint
import com.example.data.model.FocusBadge
import com.example.data.model.NotificationSoundPreset
import com.example.data.model.VibrationPatternOption
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileTileChip
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.toneTextColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.viewmodel.DashboardUiState
import kotlin.math.roundToInt

@Composable
internal fun LanguageSettingsSection(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val s = LocalAppStrings.current
    val accents = LocalBotanicalAccents.current
    VibrantSectionCard(accentTone = TactileTone.COBALT) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Language,
                    tone = TactileTone.COBALT,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = s.languageCardTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = s.languageCardSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == selectedLanguage
                    val rowShape = RoundedCornerShape(16.dp)
                    Surface(
                        shape = rowShape,
                        color = if (selected) {
                            accents.cobaltStart.copy(alpha = if (accents.isDark) 0.22f else 0.13f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f)
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) accents.cobaltStart else accents.neutralCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .clickable { onSelectLanguage(lang) }
                            .testTag("language_option_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) accents.cobaltStart else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = lang.code.uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (lang == AppLanguage.ENGLISH) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = accents.emeraldStart.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = s.langDefaultTag,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = toneTextColor(TactileTone.EMERALD),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = lang.nativeName,
                                    tint = accents.cobaltStart,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = s.languageActiveNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceSettingsSection(
    selectedThemeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit
) {
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.VIOLET) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Palette,
                    tone = TactileTone.VIOLET,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = s.themeCardTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = s.themeCardSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val themeOptions = listOf(
                    Triple(AppThemeMode.SYSTEM, Icons.Default.BrightnessAuto, TactileTone.TEAL),
                    Triple(AppThemeMode.LIGHT, Icons.Default.LightMode, TactileTone.AMBER),
                    Triple(AppThemeMode.DARK, Icons.Default.DarkMode, TactileTone.VIOLET)
                )
                themeOptions.forEach { (mode, icon, tone) ->
                    TactileTileChip(
                        label = s.themeTitle(mode),
                        selected = selectedThemeMode == mode,
                        onClick = { onSelectThemeMode(mode) },
                        tone = tone,
                        icon = icon,
                        modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BadgesCollectionSection(badges: List<FocusBadge>) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.AMBER) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColorfulIconBadge(
                        icon = Icons.Default.EmojiEvents,
                        tone = TactileTone.AMBER,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Text(
                        text = s.badgesCardTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accents.amberStart.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accents.amberStart.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${s.digits(badges.count { it.unlocked })}/${s.digits(badges.size)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = toneTextColor(TactileTone.AMBER),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 2
            ) {
                badges.forEach { badge ->
                    BadgeTile(
                        badge = badge,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun WeeklyStatsSection(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier,
    floatingHighlight: Boolean = false
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val totalWeekBlocked = remember(uiState.weeklyStats) {
        uiState.weeklyStats.sumOf { it.blockedCount }
    }
    val totalWeekCurious = remember(uiState.weeklyStats) {
        uiState.weeklyStats.sumOf { it.curiousCount }
    }
    val peakDay = remember(uiState.weeklyStats) {
        uiState.weeklyStats.maxByOrNull { it.blockedCount + it.curiousCount }
    }

    val cardContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ColorfulIconBadge(
                        icon = Icons.Default.BarChart,
                        tone = TactileTone.EMERALD,
                        size = 40.dp,
                        iconSize = 21.dp
                    )
                    Column {
                        Text(
                            text = s.weeklyStatsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = s.weeklyStatsSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (floatingHighlight) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accents.emeraldStart.copy(alpha = if (accents.isDark) 0.22f else 0.14f),
                        border = BorderStroke(1.dp, accents.emeraldStart.copy(alpha = 0.36f))
                    ) {
                        Text(
                            text = s.fmt(s.savedMinBadge, totalWeekBlocked * 2),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = toneTextColor(TactileTone.EMERALD),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Weekly KPI Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatKpiMiniCard(
                    value = s.digits(totalWeekBlocked),
                    label = s.kpiTotalBlocks,
                    accent = accents.emeraldStart,
                    tone = TactileTone.EMERALD,
                    modifier = Modifier.weight(1f)
                )
                StatKpiMiniCard(
                    value = s.fmt(s.minuteShortUnit, totalWeekBlocked * 2),
                    label = s.kpiTimeSaved,
                    accent = accents.cobaltStart,
                    tone = TactileTone.COBALT,
                    modifier = Modifier.weight(1f)
                )
                StatKpiMiniCard(
                    value = if (peakDay != null && (peakDay.blockedCount + peakDay.curiousCount) > 0) {
                        "${s.dayShort(peakDay.dayOfWeek)} (${s.digits(peakDay.blockedCount)})"
                    } else {
                        "—"
                    },
                    label = s.kpiPeakDay,
                    accent = accents.amberStart,
                    tone = TactileTone.AMBER,
                    modifier = Modifier.weight(1.1f)
                )
            }

            if (uiState.weeklyStats.isNotEmpty()) {
                WeeklyBarChart(points = uiState.weeklyStats)
            }

            if (totalWeekBlocked == 0 && totalWeekCurious == 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accents.cobaltStart.copy(alpha = if (accents.isDark) 0.14f else 0.08f),
                    border = BorderStroke(1.dp, accents.cobaltStart.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.weeklyEmptyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    VibrantSectionCard(
        accentTone = TactileTone.EMERALD,
        modifier = modifier
    ) {
        cardContent()
    }
}

@Composable
private fun StatKpiMiniCard(
    value: String,
    label: String,
    accent: Color,
    tone: TactileTone,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (accents.isDark) 0.16f else 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (accents.isDark) 0.34f else 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = toneTextColor(tone),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun TopBlockedAppsSection(uiState: DashboardUiState) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val totalBlocks = remember(uiState.topBlockedApps) {
        uiState.topBlockedApps.sumOf { it.count }.coerceAtLeast(1)
    }
    val maxCount = remember(uiState.topBlockedApps) {
        uiState.topBlockedApps.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    }
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (accents.isDark) 0.14f else 0.09f)

    VibrantSectionCard(accentTone = TactileTone.TEAL) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.topAppsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = s.fmt(s.totalTimesCount, totalBlocks),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = toneTextColor(TactileTone.TEAL)
                )
            }
            var hasAnimatedBars by rememberSaveable { mutableStateOf(false) }
            val barFillProgress = remember { Animatable(if (hasAnimatedBars) 1f else 0f) }
            val barBrush = remember(accents.emeraldStart, accents.cobaltStart) {
                Brush.horizontalGradient(listOf(accents.emeraldStart, accents.cobaltStart))
            }
            val barShape = remember { RoundedCornerShape(50) }
            LaunchedEffect(Unit) {
                if (!hasAnimatedBars) {
                    barFillProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                    )
                    hasAnimatedBars = true
                }
            }
            uiState.topBlockedApps.forEachIndexed { index, app ->
                val targetRatio = (app.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
                val sharePct = ((app.count * 100f) / totalBlocks).roundToInt().coerceIn(1, 100)
                val savedMin = app.count * 2
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accents.tealStart.copy(alpha = if (accents.isDark) 0.22f else 0.14f)
                            ) {
                                Text(
                                    text = "#${s.digits(index + 1)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = toneTextColor(TactileTone.TEAL),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = s.fmt(s.appBarDetail, app.count, sharePct, savedMin),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = toneTextColor(TactileTone.EMERALD)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(barShape)
                            .background(trackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    scaleX = (targetRatio * barFillProgress.value).coerceIn(0.01f, 1f)
                                }
                                .clip(barShape)
                                .background(barBrush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AntiTrapRulesSection(
    uiState: DashboardUiState,
    onToggleWorkToUnlock: (Boolean) -> Unit,
    onToggleStrictLock: (Boolean) -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.CORAL) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Lock,
                    tone = TactileTone.CORAL,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = s.antiTrapTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = accents.emeraldStart,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.workToUnlockTitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Text(
                        text = s.workToUnlockDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.workToUnlockEnabled,
                    onCheckedChange = onToggleWorkToUnlock,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.emeraldStart
                    ),
                    modifier = Modifier.testTag("work_to_unlock_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.strictLockOptionTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = s.strictLockOptionDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.strictLockEnabled,
                    onCheckedChange = onToggleStrictLock,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.coralStart
                    ),
                    modifier = Modifier.testTag("strict_lock_switch")
                )
            }
        }
    }
}

@Composable
internal fun CuriousConfigSection(
    uiState: DashboardUiState,
    onUpdateCuriousConfig: (dailyLimit: Int, durationMinutes: Int) -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    var draftDailyLimit by remember(uiState.prefs.curiousDailyLimit) {
        mutableIntStateOf(uiState.prefs.curiousDailyLimit)
    }
    var draftDurationMinutes by remember(uiState.prefs.curiousDurationMinutes) {
        mutableIntStateOf(uiState.prefs.curiousDurationMinutes)
    }
    VibrantSectionCard(accentTone = TactileTone.AMBER) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.HourglassTop,
                    tone = TactileTone.AMBER,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = s.curiousSettingsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.curiousDailyLimitLabel, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = s.fmt(s.timesCount, draftDailyLimit),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = toneTextColor(TactileTone.AMBER)
                    )
                }
                Slider(
                    value = draftDailyLimit.toFloat(),
                    onValueChange = { draftDailyLimit = it.roundToInt() },
                    onValueChangeFinished = {
                        onUpdateCuriousConfig(draftDailyLimit, draftDurationMinutes)
                    },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = accents.amberEnd,
                        activeTrackColor = accents.amberStart
                    ),
                    modifier = Modifier.testTag("curious_limit_slider")
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.curiousBreakLengthLabel, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = s.fmt(s.minutesCount, draftDurationMinutes),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = toneTextColor(TactileTone.AMBER)
                    )
                }
                Slider(
                    value = draftDurationMinutes.toFloat(),
                    onValueChange = { draftDurationMinutes = it.roundToInt() },
                    onValueChangeFinished = {
                        onUpdateCuriousConfig(draftDailyLimit, draftDurationMinutes)
                    },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = accents.amberEnd,
                        activeTrackColor = accents.amberStart
                    ),
                    modifier = Modifier.testTag("curious_duration_slider")
                )
            }
        }
    }
}

@Composable
internal fun FocusScheduleSection(
    uiState: DashboardUiState,
    onUpdateScheduleConfig: (enabled: Boolean, startMinutes: Int, endMinutes: Int) -> Unit,
    onPickStartTime: () -> Unit,
    onPickEndTime: () -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.VIOLET) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ColorfulIconBadge(
                        icon = Icons.Default.Schedule,
                        tone = TactileTone.VIOLET,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = s.scheduleTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = s.scheduleSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = uiState.prefs.scheduleEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateScheduleConfig(
                            enabled,
                            uiState.prefs.scheduleStartMinutes,
                            uiState.prefs.scheduleEndMinutes
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.violetStart
                    ),
                    modifier = Modifier.testTag("schedule_toggle_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileOutlinedButton(
                    text = s.fmt(s.scheduleStartBtn, s.formatTimeOfDay(uiState.prefs.scheduleStartMinutes)),
                    onClick = onPickStartTime,
                    tone = TactileTone.VIOLET,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("schedule_start_button")
                )
                TactileOutlinedButton(
                    text = s.fmt(s.scheduleEndBtn, s.formatTimeOfDay(uiState.prefs.scheduleEndMinutes)),
                    onClick = onPickEndTime,
                    tone = TactileTone.VIOLET,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("schedule_end_button")
                )
            }
        }
    }
}

@Composable
internal fun NotificationsSettingsSection(
    uiState: DashboardUiState,
    hasNotificationPerm: Boolean,
    onRequestNotificationPerm: () -> Unit,
    onUpdateNotificationSettings: (timerAlerts: Boolean, pomodoroEnd: Boolean, dailyReminder: Boolean, dailyMinutes: Int) -> Unit,
    onPickDailyReminderTime: () -> Unit,
    onSendTestNotification: () -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.COBALT) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Notifications,
                    tone = TactileTone.COBALT,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = s.smartPushTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (!hasNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accents.coralStart.copy(alpha = 0.14f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, accents.coralStart.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.notifPermBannerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Tactile3DButton(
                            text = s.permBtnGrant,
                            onClick = onRequestNotificationPerm,
                            tone = TactileTone.CORAL,
                            minHeight = 42.dp,
                            cornerRadius = 13.dp,
                            modifier = Modifier.testTag("grant_notification_perm_button")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.notifyTimerTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = s.notifyTimerDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.notifyTimerAlertsEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(
                            enabled,
                            uiState.prefs.notifyPomodoroEndEnabled,
                            uiState.prefs.notifyDailyReminderEnabled,
                            uiState.prefs.dailyReminderMinutes
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.cobaltStart
                    ),
                    modifier = Modifier.testTag("notify_timer_alerts_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.notifyPomodoroTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = s.notifyPomodoroDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.notifyPomodoroEndEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(
                            uiState.prefs.notifyTimerAlertsEnabled,
                            enabled,
                            uiState.prefs.notifyDailyReminderEnabled,
                            uiState.prefs.dailyReminderMinutes
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.cobaltStart
                    ),
                    modifier = Modifier.testTag("notify_pomodoro_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.notifyDailyTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = s.notifyDailyDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.notifyDailyReminderEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateNotificationSettings(
                            uiState.prefs.notifyTimerAlertsEnabled,
                            uiState.prefs.notifyPomodoroEndEnabled,
                            enabled,
                            uiState.prefs.dailyReminderMinutes
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.cobaltStart
                    ),
                    modifier = Modifier.testTag("notify_daily_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileOutlinedButton(
                    text = s.fmt(s.reminderTimeBtn, s.formatTimeOfDay(uiState.prefs.dailyReminderMinutes)),
                    onClick = onPickDailyReminderTime,
                    enabled = uiState.prefs.notifyDailyReminderEnabled,
                    tone = TactileTone.COBALT,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("daily_reminder_time_button")
                )
                Tactile3DButton(
                    text = s.testNotifBtn,
                    onClick = {
                        if (!hasNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            onRequestNotificationPerm()
                        } else {
                            onSendTestNotification()
                        }
                    },
                    tone = TactileTone.COBALT,
                    icon = Icons.Default.Notifications,
                    minHeight = 48.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("test_notification_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SoundVibrationSettingsSection(
    uiState: DashboardUiState,
    onUpdateSoundAndVibration: (
        soundPreset: NotificationSoundPreset,
        customSoundUri: String,
        customSoundLabel: String,
        vibrationPattern: VibrationPatternOption,
        vibrateOnPauseEnd: Boolean
    ) -> Unit,
    onPreviewSound: (soundPreset: NotificationSoundPreset, customSoundUri: String) -> Unit,
    onPreviewVibration: (VibrationPatternOption) -> Unit,
    onPickRingtone: () -> Unit,
    onPickAudioFile: () -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.TEAL) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.MusicNote,
                    tone = TactileTone.TEAL,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Column {
                    Text(
                        text = s.soundVibTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = s.soundVibSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.soundPresetHeader,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NotificationSoundPreset.entries.forEach { preset ->
                        val selected = uiState.prefs.soundPreset == preset
                        TactileTileChip(
                            label = s.soundTitle(preset),
                            selected = selected,
                            onClick = {
                                onUpdateSoundAndVibration(
                                    preset,
                                    uiState.prefs.customSoundUri,
                                    uiState.prefs.customSoundLabel,
                                    uiState.prefs.vibrationPattern,
                                    uiState.prefs.vibrateOnPauseEnd
                                )
                                if (preset != NotificationSoundPreset.SILENT) {
                                    onPreviewSound(preset, uiState.prefs.customSoundUri)
                                }
                            },
                            tone = TactileTone.TEAL,
                            modifier = Modifier.testTag("sound_preset_${preset.name.lowercase()}")
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accents.tealStart.copy(alpha = 0.1f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, accents.tealStart.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            val activeLabel = if (uiState.prefs.soundPreset == NotificationSoundPreset.CUSTOM) {
                                uiState.prefs.customSoundLabel.ifBlank { s.noCustomAudioText }
                            } else {
                                s.soundDesc(uiState.prefs.soundPreset)
                            }
                            Text(
                                text = s.fmt(s.currentSoundLabel, s.soundTitle(uiState.prefs.soundPreset)),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = activeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Tactile3DButton(
                            text = s.listenBtn,
                            onClick = {
                                onPreviewSound(uiState.prefs.soundPreset, uiState.prefs.customSoundUri)
                            },
                            tone = TactileTone.TEAL,
                            icon = Icons.Default.PlayArrow,
                            minHeight = 42.dp,
                            cornerRadius = 13.dp,
                            modifier = Modifier.testTag("preview_sound_button")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TactileOutlinedButton(
                            text = s.pickRingtoneBtn,
                            onClick = onPickRingtone,
                            tone = TactileTone.TEAL,
                            icon = Icons.Default.GraphicEq,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_ringtone_button")
                        )

                        TactileOutlinedButton(
                            text = s.audioFileBtn,
                            onClick = onPickAudioFile,
                            tone = TactileTone.COBALT,
                            icon = Icons.Default.MusicNote,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_audio_file_button")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        tint = accents.violetStart,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.vibrationPatternHeader,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VibrationPatternOption.entries.forEach { option ->
                        val selected = uiState.prefs.vibrationPattern == option
                        TactileTileChip(
                            label = s.vibrationTitle(option),
                            selected = selected,
                            onClick = {
                                onUpdateSoundAndVibration(
                                    uiState.prefs.soundPreset,
                                    uiState.prefs.customSoundUri,
                                    uiState.prefs.customSoundLabel,
                                    option,
                                    uiState.prefs.vibrateOnPauseEnd
                                )
                                onPreviewVibration(option)
                            },
                            tone = TactileTone.VIOLET,
                            modifier = Modifier.testTag("vibration_pattern_${option.name.lowercase()}")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = s.vibrateOnPauseEndTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = s.vibrateOnPauseEndDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.prefs.vibrateOnPauseEnd,
                    onCheckedChange = { enabled ->
                        onUpdateSoundAndVibration(
                            uiState.prefs.soundPreset,
                            uiState.prefs.customSoundUri,
                            uiState.prefs.customSoundLabel,
                            uiState.prefs.vibrationPattern,
                            enabled
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accents.tealStart
                    ),
                    modifier = Modifier.testTag("vibrate_on_pause_end_switch")
                )
            }
        }
    }
}

@Composable
internal fun SystemPermissionsSection(
    isAccessibilityEnabled: Boolean,
    hasNotificationPerm: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestNotificationPerm: () -> Unit
) {
    val s = LocalAppStrings.current
    VibrantSectionCard(accentTone = TactileTone.EMERALD) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ColorfulIconBadge(
                    icon = Icons.Default.Shield,
                    tone = TactileTone.EMERALD,
                    size = 38.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = s.sysPermsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.accessibilityServiceLabel, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (isAccessibilityEnabled) s.statusActive else s.statusOff,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isAccessibilityEnabled) {
                            toneTextColor(TactileTone.EMERALD)
                        } else {
                            toneTextColor(TactileTone.CORAL)
                        }
                    )
                }
                TactileOutlinedButton(
                    text = s.settingsBtn,
                    onClick = onOpenAccessibilitySettings,
                    tone = TactileTone.EMERALD,
                    minHeight = 44.dp
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.notifPermLabel, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (hasNotificationPerm) s.statusGranted else s.statusDenied,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (hasNotificationPerm) {
                                toneTextColor(TactileTone.EMERALD)
                            } else {
                                toneTextColor(TactileTone.CORAL)
                            }
                        )
                    }
                    if (!hasNotificationPerm) {
                        TactileOutlinedButton(
                            text = s.permBtnGrant,
                            onClick = onRequestNotificationPerm,
                            tone = TactileTone.COBALT,
                            minHeight = 44.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeTile(
    badge: FocusBadge,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (badge.unlocked) {
            accents.amberStart.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = if (badge.unlocked) 1.4.dp else 1.dp,
            color = if (badge.unlocked) {
                accents.amberStart.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        ),
        modifier = modifier.widthIn(min = 120.dp, max = 320.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (badge.unlocked) {
                    ColorfulIconBadge(
                        icon = Icons.Default.WorkspacePremium,
                        tone = TactileTone.AMBER,
                        size = 30.dp,
                        iconSize = 17.dp,
                        cornerRadius = 10.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = badge.progressLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (badge.unlocked) toneTextColor(TactileTone.AMBER) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = badge.titleBn,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = badge.descriptionBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(points: List<DailyStatPoint>) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val gridColor = onSurfaceColor.copy(alpha = if (accents.isDark) 0.14f else 0.12f)
    val trackColor = onSurfaceColor.copy(alpha = if (accents.isDark) 0.08f else 0.055f)
    val selectedSlotBg = accents.emeraldStart.copy(alpha = if (accents.isDark) 0.16f else 0.10f)
    val scaleMax = remember(points) {
        val rawMax = points.maxOfOrNull { it.blockedCount + it.curiousCount }?.coerceAtLeast(1) ?: 1
        if (rawMax <= 2) 2 else ((rawMax + 1) / 2) * 2
    }
    val scaleMid = scaleMax / 2

    val pointsSignature = remember(points) { points.map { it.dateKey } }
    val defaultSelectedIdx = remember(pointsSignature) {
        val peakIdx = points.indices.maxByOrNull { points[it].blockedCount + points[it].curiousCount }
        peakIdx ?: (points.lastIndex.coerceAtLeast(0))
    }
    var selectedIndex by remember(pointsSignature) { mutableIntStateOf(defaultSelectedIdx) }
    val clampedSelectedIndex = selectedIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val selectedPoint = points.getOrNull(clampedSelectedIndex)

    var hasAnimatedChart by rememberSaveable { mutableStateOf(false) }
    val riseAnim = remember { Animatable(if (hasAnimatedChart) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!hasAnimatedChart) {
            riseAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
            hasAnimatedChart = true
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Selected Day Insight Pill
        if (selectedPoint != null) {
            val savedMin = selectedPoint.blockedCount * 2
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accents.emeraldStart.copy(alpha = if (accents.isDark) 0.16f else 0.10f),
                border = BorderStroke(1.dp, accents.emeraldStart.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.fmt(
                            s.dayInsightText,
                            s.dayShort(selectedPoint.dayOfWeek),
                            selectedPoint.blockedCount,
                            selectedPoint.curiousCount
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = toneTextColor(TactileTone.EMERALD)
                    )
                    Text(
                        text = s.fmt(s.approxSavedMin, savedMin),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = toneTextColor(TactileTone.COBALT)
                    )
                }
            }
        }

        // Y-Axis Scale + Bar Plot Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .width(26.dp)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = s.digits(scaleMax),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = s.digits(scaleMid),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = s.digits(0),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(points) {
                        detectTapGestures { tapOffset ->
                            val count = points.size.coerceAtLeast(1)
                            val idx = ((tapOffset.x / size.width.coerceAtLeast(1)) * count).toInt()
                                .coerceIn(0, count - 1)
                            selectedIndex = idx
                        }
                    }
                    .drawWithCache {
                        val count = points.size.coerceAtLeast(1)
                        val slotWidth = size.width / count
                        val barWidth = (slotWidth * 0.50f).coerceIn(14.dp.toPx(), 26.dp.toPx())
                        val barRadius = 8.dp.toPx()
                        val trackCorner = CornerRadius(barRadius, barRadius)
                        val curiousCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        val slotHighlightCorner = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        val gapPx = 2.dp.toPx()
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()), 0f)
                        val gridStrokePx = 1.dp.toPx()
                        val selectedBorderStroke = Stroke(width = 1.6.dp.toPx())

                        val emeraldBrush = Brush.verticalGradient(
                            colors = listOf(accents.emeraldStart, accents.emeraldEnd),
                            startY = 0f,
                            endY = size.height
                        )
                        val amberBrush = Brush.verticalGradient(
                            colors = listOf(accents.amberStart, accents.coralStart),
                            startY = 0f,
                            endY = size.height
                        )
                        onDrawBehind {
                            // Horizontal gridlines (max, mid, baseline)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, 1f),
                                end = Offset(size.width, 1f),
                                strokeWidth = gridStrokePx,
                                pathEffect = dashEffect
                            )
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = gridStrokePx,
                                pathEffect = dashEffect
                            )
                            drawLine(
                                color = onSurfaceColor.copy(alpha = if (accents.isDark) 0.22f else 0.18f),
                                start = Offset(0f, size.height - 1f),
                                end = Offset(size.width, size.height - 1f),
                                strokeWidth = 1.2.dp.toPx()
                            )

                            val anim = riseAnim.value
                            points.forEachIndexed { index, point ->
                                val slotLeft = index * slotWidth
                                if (index == clampedSelectedIndex) {
                                    drawRoundRect(
                                        color = selectedSlotBg,
                                        topLeft = Offset(slotLeft + 2.dp.toPx(), 0f),
                                        size = Size((slotWidth - 4.dp.toPx()).coerceAtLeast(1f), size.height),
                                        cornerRadius = slotHighlightCorner
                                    )
                                }

                                val x = slotLeft + (slotWidth - barWidth) / 2f
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = trackCorner
                                )

                                val staggerScale = ((anim * 1.28f) - (index * 0.045f)).coerceIn(0f, 1f)
                                val blockedHeight = (point.blockedCount.toFloat() / scaleMax) * size.height * staggerScale
                                val curiousHeight = (point.curiousCount.toFloat() / scaleMax) * size.height * staggerScale

                                val drawBlockedH = if (blockedHeight > 0f) blockedHeight.coerceAtLeast(6.dp.toPx()) else 0f
                                if (drawBlockedH > 0f) {
                                    val topY = (size.height - drawBlockedH).coerceAtLeast(0f)
                                    drawRoundRect(
                                        brush = emeraldBrush,
                                        topLeft = Offset(x, topY),
                                        size = Size(barWidth, drawBlockedH),
                                        cornerRadius = trackCorner
                                    )
                                    if (index == clampedSelectedIndex) {
                                        drawRoundRect(
                                            color = accents.emeraldStart,
                                            topLeft = Offset(x, topY),
                                            size = Size(barWidth, drawBlockedH),
                                            cornerRadius = trackCorner,
                                            style = selectedBorderStroke
                                        )
                                    }
                                }
                                if (curiousHeight > 0f) {
                                    val gap = if (drawBlockedH > 0f) gapPx else 0f
                                    val drawCuriousH = curiousHeight.coerceAtLeast(5.dp.toPx())
                                    val topY = (size.height - drawBlockedH - gap - drawCuriousH).coerceAtLeast(0f)
                                    drawRoundRect(
                                        brush = amberBrush,
                                        topLeft = Offset(x, topY),
                                        size = Size(barWidth, drawCuriousH),
                                        cornerRadius = curiousCorner
                                    )
                                }
                            }
                        }
                    }
            )
        }

        // Day labels row (clickable to select any day cleanly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 34.dp)
        ) {
            points.forEachIndexed { index, point ->
                val isSelected = index == clampedSelectedIndex
                val hasActivity = point.blockedCount > 0 || point.curiousCount > 0
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) accents.emeraldStart.copy(alpha = if (accents.isDark) 0.22f else 0.14f)
                            else Color.Transparent
                        )
                        .clickable { selectedIndex = index }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = s.digits(point.blockedCount),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (hasActivity || isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (hasActivity) {
                            toneTextColor(TactileTone.EMERALD)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        }
                    )
                    Text(
                        text = s.dayShort(point.dayOfWeek),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) {
                            toneTextColor(TactileTone.EMERALD)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = accents.emeraldStart, label = s.legendBlocked)
            LegendDot(color = accents.amberStart, label = s.legendCurious)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = RoundedCornerShape(3.dp),
            color = color
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
