package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ShieldMode
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.FocusGardenCard
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.RollingBengaliCounter
import com.example.ui.components.StaggeredRevealItem
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileTileChip
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.rememberIsScreenResumed
import com.example.ui.components.toneGradientColors
import com.example.ui.components.toneTextColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.theme.LocalFloatingBarInset
import com.example.ui.viewmodel.DashboardUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: DashboardUiState,
    onOpenAccessibilitySettings: () -> Unit,
    onRefreshPermissions: () -> Unit = {},
    onToggleMaster: (Boolean) -> Unit,
    onSelectMode: (ShieldMode) -> Unit,
    onStartPause: (Int) -> Unit,
    onCancelPause: () -> Unit,
    onNavigateToApps: () -> Unit,
    onNavigateToFocus: () -> Unit,
    onNavigateToStats: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    var showGuideSheet by remember { mutableStateOf(false) }
    var showPauseSheet by remember { mutableStateOf(false) }
    var showCustomPauseDialog by remember { mutableStateOf(false) }
    var notifPromptStartedAtMs by remember { mutableLongStateOf(0L) }
    val accents = LocalBotanicalAccents.current

    val needsNotificationPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !uiState.hasNotificationPermission
    val hasPendingPermissions = !uiState.isAccessibilityEnabled || needsNotificationPerm

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshPermissions()
        // If Android auto-denied without showing the dialog (permanently denied), open app notification settings.
        if (!granted && System.currentTimeMillis() - notifPromptStartedAtMs < 350L &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPromptStartedAtMs = System.currentTimeMillis()
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val activeTimerUntilMs = when {
        uiState.isDeepFocusActive -> uiState.prefs.deepFocusUntilMs
        uiState.isPausedNow -> uiState.prefs.pauseUntilEpochMs
        uiState.isCuriousSessionActiveNow -> uiState.prefs.curiousSessionActiveUntilMs
        else -> 0L
    }
    val liveEpochMs = rememberLiveEpochMs(activeUntilMs = activeTimerUntilMs)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compact Brand Header + Auto-Hiding Permission Pill & Floating Cards
            item(key = "home_header", contentType = "header") {
                Column(modifier = Modifier.fillMaxWidth()) {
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
                                icon = Icons.Default.Shield,
                                tone = TactileTone.COBALT,
                                size = 42.dp,
                                iconSize = 22.dp,
                                cornerRadius = 14.dp
                            )
                            Column {
                                Text(
                                    text = s.appName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = s.fmt(s.appsProtectedSubtitle, uiState.activeAppsCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedVisibility(
                                visible = hasPendingPermissions,
                                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f),
                                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f)
                            ) {
                                val (pillStart, pillEnd, _) = toneGradientColors(TactileTone.CORAL)
                                LiquidGlassPill(
                                    gradientColors = listOf(pillStart, pillEnd),
                                    accentColor = pillStart,
                                    shadowElevation = 0.dp,
                                    modifier = Modifier
                                        .clickable {
                                            if (!uiState.isAccessibilityEnabled) onOpenAccessibilitySettings()
                                            else requestNotificationPermission()
                                        }
                                        .testTag("accessibility_status_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = s.permissionNeededShort,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = s.permissionButtonShort,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Switch(
                                checked = uiState.prefs.isMasterEnabled,
                                onCheckedChange = onToggleMaster,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = accents.cobaltStart
                                ),
                                modifier = Modifier.testTag("master_shield_switch")
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = !uiState.isAccessibilityEnabled,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(tween(220)),
                        exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(tween(180))
                    ) {
                        VibrantSectionCard(
                            accentTone = TactileTone.CORAL,
                            modifier = Modifier
                                .padding(top = 14.dp)
                                .testTag("home_perm_card")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ColorfulIconBadge(
                                        icon = Icons.Default.WarningAmber,
                                        tone = TactileTone.CORAL
                                    )
                                    Column {
                                        Text(
                                            text = s.permTitleNeeded,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = s.permDescNeeded,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Tactile3DButton(
                                        text = s.permBtnGrant,
                                        onClick = onOpenAccessibilitySettings,
                                        tone = TactileTone.CORAL,
                                        icon = Icons.Default.Shield,
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("grant_accessibility_button")
                                    )
                                    TactileOutlinedButton(
                                        text = s.permBtnGuide,
                                        onClick = { showGuideSheet = true },
                                        tone = TactileTone.COBALT,
                                        icon = Icons.Outlined.Info,
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .testTag("permission_guide_button")
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = needsNotificationPerm,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(tween(220)),
                        exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(tween(180))
                    ) {
                        VibrantSectionCard(
                            accentTone = TactileTone.AMBER,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .testTag("home_notif_perm_card")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ColorfulIconBadge(
                                    icon = Icons.Default.NotificationsActive,
                                    tone = TactileTone.AMBER
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.notifPermTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = s.notifPermDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Tactile3DButton(
                                    text = s.notifPermBtnEnable,
                                    onClick = requestNotificationPermission,
                                    tone = TactileTone.AMBER,
                                    minHeight = 44.dp,
                                    cornerRadius = 14.dp,
                                    modifier = Modifier.testTag("home_grant_notification_button")
                                )
                            }
                        }
                    }
                }
            }

            // State-Reactive NoScroll-Inspired Hero Section + 3-Metric Capsule Pill
            item(key = "home_engaging_hero", contentType = "engaging_hero") {
                StaggeredRevealItem(index = 0) {
                    EngagingShieldHeroSection(
                        uiState = uiState,
                        liveEpochMs = liveEpochMs,
                        onCancelPause = onCancelPause,
                        onEnableMaster = { onToggleMaster(true) },
                        onNavigateToStats = onNavigateToStats
                    )
                }
            }

            // Plan Header + Pause Pill + Plan Info Pill + Compact Mode Tiles
            item(key = "home_plan_section", contentType = "plan_section") {
                StaggeredRevealItem(index = 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.choosePlanTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            val pausePillTone = if (uiState.isPausedNow) TactileTone.EMERALD else TactileTone.AMBER
                            val (pStart, pEnd, _) = toneGradientColors(pausePillTone)
                            LiquidGlassPill(
                                gradientColors = listOf(pStart, pEnd),
                                accentColor = pStart,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .clickable {
                                        if (uiState.isPausedNow) onCancelPause()
                                        else showPauseSheet = true
                                    }
                                    .testTag(if (uiState.isPausedNow) "cancel_pause_button" else "open_pause_sheet_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPausedNow) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (uiState.isPausedNow) s.resumeShieldBtn else s.pauseBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Active Plan Explanation Pill (like NoScroll's sleek banner)
                        val activePlanTone = when {
                            uiState.prefs.globalMode == ShieldMode.CURIOUS -> TactileTone.COBALT
                            else -> TactileTone.CORAL
                        }
                        val (bannerColor, _, _) = toneGradientColors(activePlanTone)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bannerColor.copy(alpha = if (accents.isDark) 0.16f else 0.10f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = bannerColor,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (uiState.prefs.globalMode == ShieldMode.CURIOUS) {
                                                Icons.Default.Psychology
                                            } else {
                                                Icons.Default.Block
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (uiState.prefs.globalMode == ShieldMode.CURIOUS) {
                                        if (uiState.prefs.workToUnlockEnabled) {
                                            s.fmt(
                                                s.planBannerCuriousWork,
                                                uiState.prefs.curiousDurationMinutes,
                                                uiState.prefs.curiousDailyLimit
                                            )
                                        } else {
                                            s.fmt(s.planBannerCuriousAuto, uiState.prefs.curiousDurationMinutes)
                                        }
                                    } else {
                                        s.planBannerFullBlock
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Compact 3-Tile Mode Selector Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactPlanTile(
                                title = s.tileFullBlockTitle,
                                subtitle = s.tileFullBlockSub,
                                icon = Icons.Default.Block,
                                selected = uiState.prefs.globalMode == ShieldMode.FULL_BLOCK,
                                tone = TactileTone.CORAL,
                                onClick = { onSelectMode(ShieldMode.FULL_BLOCK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_full_block_card")
                            )
                            CompactPlanTile(
                                title = s.tileCuriousTitle,
                                subtitle = s.fmt(s.tileCuriousLeftSub, uiState.remainingCuriousToday),
                                icon = Icons.Default.Psychology,
                                selected = uiState.prefs.globalMode == ShieldMode.CURIOUS,
                                tone = TactileTone.COBALT,
                                onClick = { onSelectMode(ShieldMode.CURIOUS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_curious_card")
                            )
                            CompactPlanTile(
                                title = s.tileDeepFocusTitle,
                                subtitle = if (uiState.isDeepFocusActive) s.tileDeepFocusRunningSub else s.tileDeepFocusIdleSub,
                                icon = Icons.Default.Timer,
                                selected = uiState.isDeepFocusActive,
                                tone = TactileTone.VIOLET,
                                onClick = onNavigateToFocus,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_focus_mode_tile")
                            )
                        }

                        TactileOutlinedButton(
                            text = s.manageAppsBtn,
                            onClick = onNavigateToApps,
                            tone = TactileTone.EMERALD,
                            icon = Icons.Default.Apps,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_manage_apps_button")
                        )
                    }
                }
            }

            // Live Focus Garden Hero Card
            item(key = "home_garden", contentType = "garden_card") {
                StaggeredRevealItem(index = 2) {
                    FocusGardenCard(prefs = uiState.prefs)
                }
            }

            // Today's Top Focus Task Quick Prompt
            item(key = "home_focus_prompt", contentType = "focus_prompt") {
                StaggeredRevealItem(index = 3) {
                    val topPending = uiState.tasks.firstOrNull { !it.isCompleted }
                    VibrantSectionCard(
                        accentTone = TactileTone.COBALT,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onNavigateToFocus)
                            .testTag("home_focus_prompt_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ColorfulIconBadge(
                                    icon = Icons.AutoMirrored.Filled.Assignment,
                                    tone = TactileTone.COBALT
                                )
                                Column {
                                    Text(
                                        text = if (topPending != null) {
                                            s.fmt(s.nextTaskPrefix, topPending.title)
                                        } else {
                                            s.createTaskListTitle
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (uiState.isDeepFocusActive) {
                                            s.fmt(
                                                s.deepFocusRunningSub,
                                                s.formatSeconds(uiState.prefs.remainingDeepFocusSeconds(liveEpochMs))
                                            )
                                        } else {
                                            s.taskRewardSub
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accents.cobaltStart.copy(alpha = 0.14f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = s.openBtn,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = toneTextColor(TactileTone.COBALT)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = toneTextColor(TactileTone.COBALT),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clean bottom breathing space so cards scroll smoothly behind and above the floating bar
            item(key = "home_bottom_spacer", contentType = "spacer") {
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(12.dp + LocalFloatingBarInset.current)
                )
            }
        }
    }

    if (showPauseSheet) {
        ModalBottomSheet(onDismissRequest = { showPauseSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColorfulIconBadge(icon = Icons.Default.Pause, tone = TactileTone.AMBER)
                    Column {
                        Text(
                            text = s.pauseSheetTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = s.pauseSheetSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        5 to s.pause5m,
                        15 to s.pause15m,
                        30 to s.pause30m
                    ).forEach { (mins, label) ->
                        TactileTileChip(
                            label = label,
                            selected = false,
                            onClick = {
                                showPauseSheet = false
                                onStartPause(mins)
                            },
                            tone = TactileTone.COBALT,
                            icon = Icons.Default.AccessTime,
                            modifier = Modifier.testTag("pause_chip_$mins")
                        )
                    }
                    TactileTileChip(
                        label = s.pauseCustom,
                        selected = true,
                        onClick = {
                            showPauseSheet = false
                            showCustomPauseDialog = true
                        },
                        tone = TactileTone.VIOLET,
                        icon = Icons.Default.Timer,
                        modifier = Modifier.testTag("pause_chip_custom")
                    )
                }
            }
        }
    }

    if (showGuideSheet) {
        ModalBottomSheet(onDismissRequest = { showGuideSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColorfulIconBadge(icon = Icons.Default.Shield, tone = TactileTone.EMERALD)
                    Text(
                        text = s.permGuideTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Text(s.permGuideStep1, style = MaterialTheme.typography.bodyLarge)
                Text(s.permGuideStep2, style = MaterialTheme.typography.bodyLarge)
                Text(s.permGuideStep3, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = s.permGuidePrivacyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Tactile3DButton(
                    text = s.permGoSettings,
                    onClick = {
                        showGuideSheet = false
                        onOpenAccessibilitySettings()
                    },
                    tone = TactileTone.EMERALD,
                    icon = Icons.Default.Shield,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 24.dp)
                )
            }
        }
    }

    if (showCustomPauseDialog) {
        var minutesText by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { showCustomPauseDialog = false },
            shape = RoundedCornerShape(26.dp),
            icon = { ColorfulIconBadge(icon = Icons.Default.Timer, tone = TactileTone.VIOLET) },
            title = { Text(s.customPauseTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.customPauseDesc,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = minutesText,
                        onValueChange = { input ->
                            minutesText = input.filter { it.isDigit() }.take(3)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(s.minutesLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_pause_input")
                    )
                }
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileOutlinedButton(
                        text = s.cancelBtn,
                        onClick = { showCustomPauseDialog = false },
                        tone = TactileTone.COBALT,
                        modifier = Modifier.weight(1f)
                    )
                    Tactile3DButton(
                        text = s.startPauseBtn,
                        onClick = {
                            val mins = (minutesText.toIntOrNull() ?: 10).coerceIn(1, 120)
                            onStartPause(mins)
                            showCustomPauseDialog = false
                        },
                        tone = TactileTone.VIOLET,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )
    }
}

private enum class HeroVisualState {
    OFF,
    PAUSED,
    DEEP_FOCUS,
    CURIOUS_ALERT,
    PROTECTED
}

@Composable
private fun EngagingShieldHeroSection(
    uiState: DashboardUiState,
    liveEpochMs: Long,
    onCancelPause: () -> Unit,
    onEnableMaster: () -> Unit,
    onNavigateToStats: () -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val isScrollWarning = uiState.isCuriousSessionActiveNow ||
        (uiState.prefs.globalMode == ShieldMode.CURIOUS && uiState.todayBlockedCount > 0)

    val heroState = when {
        !uiState.prefs.isMasterEnabled -> HeroVisualState.OFF
        uiState.isDeepFocusActive -> HeroVisualState.DEEP_FOCUS
        uiState.isPausedNow -> HeroVisualState.PAUSED
        isScrollWarning -> HeroVisualState.CURIOUS_ALERT
        else -> HeroVisualState.PROTECTED
    }

    val (targetStart, targetEnd, heroIcon) = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> Triple(Color(0xFFEF4444), Color(0xFFE11D48), Icons.Default.Psychology)
        HeroVisualState.PROTECTED -> Triple(Color(0xFF2563EB), Color(0xFF0EA5E9), Icons.Default.Shield)
        HeroVisualState.DEEP_FOCUS -> Triple(Color(0xFF6366F1), Color(0xFF4F46E5), Icons.Default.Lock)
        HeroVisualState.PAUSED -> Triple(Color(0xFFF59E0B), Color(0xFFD97706), Icons.Default.Pause)
        HeroVisualState.OFF -> Triple(Color(0xFF64748B), Color(0xFF475569), Icons.Default.PlayArrow)
    }

    val secondaryArcColor = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> Color(0xFF2563EB) // Dual Blue/Red contrast like NoScroll!
        else -> accents.tealStart
    }

    val (auroraBaseTopTarget, auroraBaseBottomTarget, auroraHighlightTarget) = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> Triple(Color(0xFF420D23), Color(0xFF1A1442), Color(0xFFFDA4AF))
        HeroVisualState.PROTECTED -> Triple(Color(0xFF0C1E4A), Color(0xFF133873), Color(0xFF7DD3FC))
        HeroVisualState.DEEP_FOCUS -> Triple(Color(0xFF1E1B4B), Color(0xFF2D1966), Color(0xFFC4B5FD))
        HeroVisualState.PAUSED -> Triple(Color(0xFF3E2009), Color(0xFF341421), Color(0xFFFDE68A))
        HeroVisualState.OFF -> Triple(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFFCBD5E1))
    }

    val orbStart by animateColorAsState(
        targetValue = targetStart,
        animationSpec = tween(420),
        label = "heroOrbStart"
    )
    val orbEnd by animateColorAsState(
        targetValue = targetEnd,
        animationSpec = tween(420),
        label = "heroOrbEnd"
    )
    val auroraTop by animateColorAsState(
        targetValue = auroraBaseTopTarget,
        animationSpec = tween(520),
        label = "heroAuroraTop"
    )
    val auroraBottom by animateColorAsState(
        targetValue = auroraBaseBottomTarget,
        animationSpec = tween(520),
        label = "heroAuroraBottom"
    )
    val auroraHighlight by animateColorAsState(
        targetValue = auroraHighlightTarget,
        animationSpec = tween(420),
        label = "heroAuroraHighlight"
    )

    val isActive = heroState != HeroVisualState.OFF
    val countdownSeconds = when (heroState) {
        HeroVisualState.DEEP_FOCUS -> uiState.prefs.remainingDeepFocusSeconds(liveEpochMs)
        HeroVisualState.PAUSED -> uiState.prefs.remainingPauseSeconds(liveEpochMs)
        HeroVisualState.CURIOUS_ALERT -> if (uiState.isCuriousSessionActiveNow) {
            ((uiState.prefs.curiousSessionActiveUntilMs - liveEpochMs).coerceAtLeast(0L) + 999L) / 1000L
        } else 0L
        else -> 0L
    }

    val modeChipLabel = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> s.heroChipCuriousAlert
        HeroVisualState.DEEP_FOCUS -> s.heroChipDeepFocus
        HeroVisualState.PAUSED -> s.heroChipPaused
        HeroVisualState.OFF -> s.heroChipOff
        HeroVisualState.PROTECTED -> if (uiState.prefs.globalMode == ShieldMode.CURIOUS) {
            s.heroChipCuriousReady
        } else {
            s.heroChipFullBlockActive
        }
    }

    val heroTitle = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> if (uiState.isCuriousSessionActiveNow) s.heroTitleCuriousSession else s.heroTitleCuriousCooldown
        HeroVisualState.DEEP_FOCUS -> s.heroTitleDeepFocus
        HeroVisualState.PAUSED -> s.heroTitlePaused
        HeroVisualState.PROTECTED -> s.heroTitleProtected
        HeroVisualState.OFF -> s.heroTitleOff
    }
    val heroSubtitle = when (heroState) {
        HeroVisualState.CURIOUS_ALERT -> if (uiState.isCuriousSessionActiveNow) {
            s.heroSubCuriousSession
        } else {
            s.heroSubCuriousCooldown
        }
        HeroVisualState.DEEP_FOCUS -> s.heroSubDeepFocus
        HeroVisualState.PAUSED -> s.heroSubPaused
        HeroVisualState.PROTECTED -> if (uiState.isScheduleActiveNow) s.heroSubProtectedSchedule else s.heroSubProtectedDefault
        HeroVisualState.OFF -> s.heroSubOff
    }

    val orbGradient = remember(orbStart, orbEnd) {
        Brush.linearGradient(listOf(orbStart, orbEnd))
    }
    val heroShape = remember { RoundedCornerShape(24.dp) }
    val heroBgBrush = remember(auroraTop, auroraBottom) {
        Brush.verticalGradient(listOf(auroraTop, auroraBottom))
    }
    val heroBorderColor = remember(orbStart) {
        orbStart.copy(alpha = 0.44f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .background(heroBgBrush)
            .border(width = 1.dp, color = heroBorderColor, shape = heroShape)
            .testTag("hero_aurora_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Active Mode Pill Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(auroraHighlight)
                    )
                    Text(
                        text = modeChipLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Crisp State-Reactive Hero Shield Orb (zero 60fps continuous redraw)
            Box(
                modifier = Modifier
                    .size(122.dp)
                    .clickable(
                        enabled = heroState == HeroVisualState.OFF || heroState == HeroVisualState.PAUSED,
                        onClick = {
                            if (heroState == HeroVisualState.OFF) onEnableMaster()
                            else if (heroState == HeroVisualState.PAUSED) onCancelPause()
                        }
                    )
                    .drawWithCache {
                        val centerPt = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f
                        val haloBrush = Brush.radialGradient(
                            colors = listOf(
                                orbStart.copy(alpha = 0.34f),
                                Color.Transparent
                            ),
                            center = centerPt,
                            radius = maxR
                        )
                        val ringRadius = maxR * 0.74f
                        val trackStroke = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        onDrawBehind {
                            if (isActive) {
                                drawCircle(brush = haloBrush, radius = maxR, center = centerPt)
                            }
                            drawCircle(
                                color = Color.White.copy(alpha = 0.16f),
                                radius = ringRadius,
                                center = centerPt,
                                style = trackStroke
                            )
                            if (isActive) {
                                drawArc(
                                    color = orbStart,
                                    startAngle = -70f,
                                    sweepAngle = 210f,
                                    useCenter = false,
                                    topLeft = Offset(centerPt.x - ringRadius, centerPt.y - ringRadius),
                                    size = Size(ringRadius * 2f, ringRadius * 2f),
                                    style = trackStroke
                                )
                                drawArc(
                                    color = auroraHighlight.copy(alpha = 0.85f),
                                    startAngle = 165f,
                                    sweepAngle = 95f,
                                    useCenter = false,
                                    topLeft = Offset(centerPt.x - ringRadius, centerPt.y - ringRadius),
                                    size = Size(ringRadius * 2f, ringRadius * 2f),
                                    style = trackStroke
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(orbGradient)
                        .border(1.2.dp, Color.White.copy(alpha = 0.48f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = heroIcon,
                        contentDescription = heroTitle,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = heroTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = heroSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(visible = countdownSeconds > 0L) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, auroraHighlight.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = auroraHighlight,
                            modifier = Modifier.size(16.dp)
                        )
                        RollingBengaliCounter(
                            text = s.formatSeconds(countdownSeconds),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Iconic 3-Metric Capsule Pill (Sessions | Blocked | Saved Time ->)
            val pillBrush = remember(accents.cobaltStart, accents.cobaltEnd) {
                Brush.linearGradient(
                    listOf(
                        Color(0xFF2563EB),
                        Color(0xFF3B82F6),
                        Color(0xFF1D4ED8)
                    )
                )
            }
            val pillShape = remember { RoundedCornerShape(30.dp) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(pillShape)
                    .background(pillBrush)
                    .border(1.1.dp, Color.White.copy(alpha = 0.45f), pillShape)
                    .clickable(onClick = onNavigateToStats)
                    .padding(start = 16.dp, end = 8.dp, top = 11.dp, bottom = 11.dp)
                    .testTag("hero_stats_capsule_pill")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeroMetricItem(
                        icon = Icons.Default.Timer,
                        value = s.digits(uiState.curiousUsedEffectiveToday + uiState.prefs.totalFocusSessionsCompleted),
                        label = s.heroMetricSessions,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(28.dp),
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.3f)
                    )
                    HeroMetricItem(
                        icon = Icons.Default.Block,
                        value = s.digits(uiState.todayBlockedCount),
                        label = s.heroMetricBlocked,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(28.dp),
                        thickness = 1.dp,
                        color = Color.White.copy(alpha = 0.3f)
                    )
                    HeroMetricItem(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        value = s.fmt(s.minuteShortUnit, uiState.estimatedMinutesSavedToday),
                        label = s.heroMetricSavedTime,
                        modifier = Modifier.weight(1.15f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.84f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = s.heroStatsDesc,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricItem(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactPlanTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    tone: TactileTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    val (startColor, _, _) = toneGradientColors(tone)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "compactTilePress"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) startColor else accents.neutralCardBorder,
        animationSpec = tween(220),
        label = "compactTileBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            startColor.copy(alpha = if (accents.isDark) 0.22f else 0.14f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = if (accents.isDark) 0.42f else 0.65f)
        },
        animationSpec = tween(220),
        label = "compactTileBg"
    )
    val shape = remember { RoundedCornerShape(20.dp) }

    Column(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .background(bgColor)
            .border(width = if (selected) 1.7.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = startColor),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = startColor,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) toneTextColor(tone) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) startColor else Color.Transparent)
        )
    }
}

@Composable
private fun rememberLiveEpochMs(activeUntilMs: Long): Long {
    var nowMs by remember(activeUntilMs) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeUntilMs) {
        if (activeUntilMs <= 0L) return@LaunchedEffect
        while (System.currentTimeMillis() < activeUntilMs) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
        nowMs = System.currentTimeMillis()
    }
    return nowMs
}
