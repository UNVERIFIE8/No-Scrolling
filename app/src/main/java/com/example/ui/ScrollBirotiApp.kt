package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.service.AccessibilityStatusHelper
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.StrictLockDialog
import com.example.ui.components.TactileTone
import com.example.ui.components.toneGradientColors
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.AppStringsCatalog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StatsSettingsScreen
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.theme.LocalFloatingBarInset
import com.example.ui.viewmodel.MainDashboardViewModel

private sealed class NavTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tone: TactileTone,
    val testTag: String
) {
    abstract fun label(s: AppStrings): String

    data object Home : NavTab(
        route = "home",
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        tone = TactileTone.EMERALD,
        testTag = "nav_home_tab"
    ) {
        override fun label(s: AppStrings): String = s.navHome
    }

    data object Focus : NavTab(
        route = "focus",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        tone = TactileTone.COBALT,
        testTag = "nav_focus_tab"
    ) {
        override fun label(s: AppStrings): String = s.navFocus
    }

    data object Apps : NavTab(
        route = "apps",
        selectedIcon = Icons.Filled.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        tone = TactileTone.VIOLET,
        testTag = "nav_apps_tab"
    ) {
        override fun label(s: AppStrings): String = s.navApps
    }

    data object Stats : NavTab(
        route = "stats",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        tone = TactileTone.AMBER,
        testTag = "nav_stats_tab"
    ) {
        override fun label(s: AppStrings): String = s.navSettings
    }
}

private val NAV_TABS = listOf(NavTab.Home, NavTab.Focus, NavTab.Apps, NavTab.Stats)
private val TAB_ORDER = mapOf(
    NavTab.Home.route to 0,
    NavTab.Focus.route to 1,
    NavTab.Apps.route to 2,
    NavTab.Stats.route to 3
)

@Composable
fun ScrollBirotiApp(
    initialTab: String? = null,
    onConsumedInitialTab: () -> Unit = {},
    viewModel: MainDashboardViewModel = viewModel(factory = MainDashboardViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavTab.Home.route
    var settingsRootResetCount by remember { mutableIntStateOf(0) }
    var statsDirectOpenSignal by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissionStates(context)
    }

    val tabs = NAV_TABS

    fun navigateToTab(route: String) {
        if (route == NavTab.Stats.route && currentRoute == NavTab.Stats.route) {
            settingsRootResetCount++
            return
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(initialTab) {
        if (initialTab == NavTab.Focus.route || initialTab == NavTab.Apps.route || initialTab == NavTab.Stats.route) {
            navigateToTab(initialTab)
            onConsumedInitialTab()
        } else if (initialTab != null) {
            onConsumedInitialTab()
        }
    }

    val strings = remember(uiState.prefs.appLanguage) {
        AppStringsCatalog.forLanguage(uiState.prefs.appLanguage)
    }
    val layoutDirection = if (uiState.prefs.appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        AtmosphericBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                CompositionLocalProvider(
                    LocalFloatingBarInset provides (if (useRail) 0.dp else 86.dp)
                ) {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        ),
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    ) {
                                Spacer(modifier = Modifier.weight(0.05f))
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    val (accentStart, _, _) = toneGradientColors(tab.tone)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label(strings)
                                            )
                                        },
                                        label = { Text(tab.label(strings), maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = accentStart,
                                            selectedTextColor = accentStart,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = accentStart.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = NavTab.Home.route,
                            enterTransition = { fadeIn(tween(110, easing = FastOutSlowInEasing)) },
                            exitTransition = { fadeOut(tween(80, easing = FastOutSlowInEasing)) },
                            popEnterTransition = { fadeIn(tween(110, easing = FastOutSlowInEasing)) },
                            popExitTransition = { fadeOut(tween(80, easing = FastOutSlowInEasing)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(NavTab.Home.route) {
                                HomeScreen(
                                    uiState = uiState,
                                    onOpenAccessibilitySettings = {
                                        AccessibilityStatusHelper.openAccessibilitySettings(context)
                                    },
                                    onRefreshPermissions = {
                                        viewModel.refreshPermissionStates(context)
                                    },
                                    onToggleMaster = viewModel::setMasterEnabled,
                                    onSelectMode = viewModel::setGlobalMode,
                                    onStartPause = viewModel::startPauseTimer,
                                    onCancelPause = viewModel::cancelPauseTimer,
                                    onNavigateToApps = { navigateToTab(NavTab.Apps.route) },
                                    onNavigateToFocus = { navigateToTab(NavTab.Focus.route) },
                                    onNavigateToStats = {
                                        statsDirectOpenSignal++
                                        navigateToTab(NavTab.Stats.route)
                                    }
                                )
                            }
                            composable(NavTab.Focus.route) {
                                FocusScreen(
                                    uiState = uiState,
                                    onSelectPomodoroMinutes = viewModel::selectPomodoroMinutes,
                                    onStartPomodoro = viewModel::startPomodoro,
                                    onPausePomodoro = viewModel::pausePomodoro,
                                    onResetPomodoro = viewModel::resetPomodoro,
                                    onAddTask = viewModel::addFocusTask,
                                    onToggleTask = viewModel::toggleFocusTask,
                                    onDeleteTask = viewModel::deleteFocusTask,
                                    onClearCompleted = viewModel::clearCompletedTasks
                                )
                            }
                            composable(NavTab.Apps.route) {
                                AppsScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectFilter = viewModel::updateFilter,
                                    onRefreshInstalledApps = { force -> viewModel.refreshInstalledApps(force) },
                                    onAddApp = viewModel::addAppRule,
                                    onRemoveApp = viewModel::removeAppRule,
                                    onToggleApp = viewModel::toggleAppEnabled,
                                    onUpdateScope = viewModel::updateAppScope,
                                    onUpdateModeOverride = viewModel::updateAppModeOverride
                                )
                            }
                            composable(NavTab.Stats.route) {
                                StatsSettingsScreen(
                                    uiState = uiState,
                                    rootResetSignal = settingsRootResetCount,
                                    openStatsSignal = statsDirectOpenSignal,
                                    onSelectAppLanguage = viewModel::setAppLanguage,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onUpdateCuriousConfig = viewModel::setCuriousConfig,
                                    onUpdateScheduleConfig = viewModel::setScheduleConfig,
                                    onToggleWorkToUnlock = viewModel::setWorkToUnlockEnabled,
                                    onToggleStrictLock = viewModel::setStrictLockEnabled,
                                    onUpdateNotificationSettings = viewModel::setNotificationSettings,
                                    onUpdateSoundAndVibration = viewModel::setSoundAndVibration,
                                    onPreviewSound = { preset, uri -> viewModel.previewSound(context, preset, uri) },
                                    onPreviewVibration = { pattern -> viewModel.previewVibration(context, pattern) },
                                    onSendTestNotification = { viewModel.sendTestNotification(context) },
                                    onOpenAccessibilitySettings = {
                                        AccessibilityStatusHelper.openAccessibilitySettings(context)
                                    },
                                    onRefreshPermissions = {
                                        viewModel.refreshPermissionStates(context)
                                    }
                                )
                            }
                        }
                    }

                            if (!useRail) {
                                FloatingBottomNavBar(
                                    tabs = tabs,
                                    currentRoute = currentRoute,
                                    onSelectTab = { navigateToTab(it) },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }

            CelebrationOverlay(
                message = uiState.celebrationMessage,
                onDismiss = viewModel::dismissCelebration
            )

            val strictAction = uiState.pendingStrictAction
            if (strictAction != null) {
                StrictLockDialog(
                    actionLabel = strictAction.localizedLabel(strings),
                    onConfirmed = viewModel::confirmStrictChallenge,
                    onDismiss = viewModel::dismissStrictChallenge
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomNavBar(
    tabs: List<NavTab>,
    currentRoute: String,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val barShape = remember { RoundedCornerShape(28.dp) }
    val pillShape = remember { RoundedCornerShape(22.dp) }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val glassBrush = remember(accents.isDark, surfaceColor) {
        if (accents.isDark) {
            Brush.verticalGradient(
                listOf(
                    surfaceColor.copy(alpha = 0.56f),
                    surfaceColor.copy(alpha = 0.40f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.62f),
                    surfaceColor.copy(alpha = 0.44f)
                )
            )
        }
    }
    val borderBrush = remember(accents.isDark, accents.neutralCardBorder) {
        if (accents.isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.24f),
                    accents.neutralCardBorder.copy(alpha = 0.42f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.85f),
                    accents.neutralCardBorder.copy(alpha = 0.52f)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(barShape)
            .background(glassBrush)
            .border(width = 1.dp, brush = borderBrush, shape = barShape)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val (startColor, endColor, _) = toneGradientColors(tab.tone)
                val tintColor = if (selected) {
                    if (accents.isDark) startColor else endColor
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                }
                val pillBg = if (selected) {
                    startColor.copy(alpha = if (accents.isDark) 0.22f else 0.16f)
                } else {
                    Color.Transparent
                }
                val pillBorder = if (selected) {
                    startColor.copy(alpha = if (accents.isDark) 0.42f else 0.32f)
                } else {
                    Color.Transparent
                }
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(pillShape)
                        .background(pillBg)
                        .then(
                            if (selected) {
                                Modifier.border(width = 1.dp, color = pillBorder, shape = pillShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = startColor),
                            onClick = { onSelectTab(tab.route) }
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label(s),
                            tint = tintColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label(s),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = tintColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
