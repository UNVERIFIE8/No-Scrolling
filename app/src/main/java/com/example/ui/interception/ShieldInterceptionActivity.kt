package com.example.ui.interception

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MainActivity
import com.example.R
import com.example.ScrollBirotiApplication
import com.example.enableHighestDisplayRefreshRate
import com.example.data.model.AppThemeMode
import com.example.data.model.BlockScope
import com.example.data.model.ShieldMode
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.BreathingFocusAura
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.LiquidGlassPill
import com.example.ui.components.StaggeredRevealItem
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.toneGradientColors
import com.example.ui.i18n.AppStringsCatalog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.theme.ScrollBirotiTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ShieldInterceptionActivity : ComponentActivity() {

    private var activeIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        enableHighestDisplayRefreshRate()
        activeIntent = intent

        val repository = (application as ScrollBirotiApplication).container.shieldRepository

        setContent {
            val currentIntent = activeIntent ?: intent
            val targetPackage = currentIntent.getStringExtra(EXTRA_PACKAGE).orEmpty()
            val appName = currentIntent.getStringExtra(EXTRA_APP_NAME).orEmpty()
            val mode = runCatching {
                ShieldMode.valueOf(currentIntent.getStringExtra(EXTRA_MODE) ?: ShieldMode.FULL_BLOCK.name)
            }.getOrDefault(ShieldMode.FULL_BLOCK)
            val scope = runCatching {
                BlockScope.valueOf(currentIntent.getStringExtra(EXTRA_SCOPE) ?: BlockScope.REELS_ONLY.name)
            }.getOrDefault(BlockScope.REELS_ONLY)
            val curiousRemaining = currentIntent.getIntExtra(EXTRA_CURIOUS_REMAINING, 0)
            val curiousMinutes = currentIntent.getIntExtra(EXTRA_CURIOUS_MINUTES, 2)
            val isScheduleForced = currentIntent.getBooleanExtra(EXTRA_SCHEDULE_FORCED, false)
            val isDeepFocusForced = currentIntent.getBooleanExtra(EXTRA_DEEP_FOCUS_FORCED, false)
            val workToUnlockEnabled = currentIntent.getBooleanExtra(EXTRA_WORK_TO_UNLOCK, true)
            val earnedCredits = currentIntent.getIntExtra(EXTRA_EARNED_CREDITS, 0)
            val isAutoBreaker = currentIntent.getBooleanExtra(EXTRA_AUTO_BREAKER, false)
            val isEscalatedTenAttempts = currentIntent.getBooleanExtra(EXTRA_ESCALATED_TEN_ATTEMPTS, false)
            val pendingTaskTitle = currentIntent.getStringExtra(EXTRA_PENDING_TASK_TITLE)

            val prefs by repository.prefsFlow.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (prefs.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            val strings = AppStringsCatalog.forLanguage(prefs.appLanguage)
            val layoutDirection = if (prefs.appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ScrollBirotiTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(
                    LocalAppStrings provides strings,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    val coroutineScope = rememberCoroutineScope()
                    var isGrantingCurious by remember(currentIntent) { mutableStateOf(false) }
                    val returnFromIntervention: () -> Unit = {
                        if (scope == BlockScope.REELS_ONLY) {
                            finish()
                        } else {
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            startActivity(homeIntent)
                            finish()
                        }
                    }
                    BackHandler(onBack = returnFromIntervention)
                    ShieldInterceptionScreen(
                        appName = appName,
                        mode = mode,
                        scope = scope,
                        curiousRemaining = curiousRemaining,
                        curiousMinutes = curiousMinutes,
                        isScheduleForced = isScheduleForced,
                        isDeepFocusForced = isDeepFocusForced,
                        workToUnlockEnabled = workToUnlockEnabled,
                        earnedCredits = earnedCredits,
                        isAutoBreaker = isAutoBreaker,
                        isEscalatedTenAttempts = isEscalatedTenAttempts,
                        pendingTaskTitle = pendingTaskTitle,
                        isGrantingCurious = isGrantingCurious,
                        onReturnToFocusHome = returnFromIntervention,
                        onOpenFocusTasks = {
                            val appIntent = Intent(this@ShieldInterceptionActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                putExtra(MainActivity.EXTRA_START_TAB, "focus")
                            }
                            startActivity(appIntent)
                            finish()
                        },
                        onGrantCurious = {
                            if (isGrantingCurious) return@ShieldInterceptionScreen
                            isGrantingCurious = true
                            coroutineScope.launch {
                                try {
                                    val resolvedName = appName.ifBlank { strings.socialAppFallback }
                                    val granted = repository.grantCuriousSession(
                                        packageName = targetPackage,
                                        appName = resolvedName,
                                        scope = scope
                                    )
                                    if (granted && targetPackage.isNotBlank()) {
                                        val launchIntent = packageManager.getLaunchIntentForPackage(targetPackage)
                                        if (launchIntent != null) {
                                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            startActivity(launchIntent)
                                        }
                                    }
                                    finish()
                                } catch (t: Throwable) {
                                    isGrantingCurious = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        activeIntent = intent
    }

    companion object {
        private const val EXTRA_PACKAGE = "extra_pkg"
        private const val EXTRA_APP_NAME = "extra_app_name"
        private const val EXTRA_MODE = "extra_mode"
        private const val EXTRA_SCOPE = "extra_scope"
        private const val EXTRA_CURIOUS_REMAINING = "extra_curious_remaining"
        private const val EXTRA_CURIOUS_MINUTES = "extra_curious_minutes"
        private const val EXTRA_SCHEDULE_FORCED = "extra_schedule_forced"
        private const val EXTRA_DEEP_FOCUS_FORCED = "extra_deep_focus_forced"
        private const val EXTRA_WORK_TO_UNLOCK = "extra_work_to_unlock"
        private const val EXTRA_EARNED_CREDITS = "extra_earned_credits"
        private const val EXTRA_AUTO_BREAKER = "extra_auto_breaker"
        private const val EXTRA_ESCALATED_TEN_ATTEMPTS = "extra_escalated_ten_attempts"
        private const val EXTRA_PENDING_TASK_TITLE = "extra_pending_task_title"

        fun createIntent(
            context: Context,
            packageName: String,
            appName: String,
            effectiveMode: ShieldMode,
            effectiveScope: BlockScope,
            curiousRemaining: Int,
            curiousDurationMinutes: Int,
            isScheduleForced: Boolean,
            isDeepFocusForced: Boolean = false,
            workToUnlockEnabled: Boolean = true,
            earnedCuriousCredits: Int = 0,
            isAutoBreakerTriggered: Boolean = false,
            isEscalatedTenAttempts: Boolean = false,
            pendingTaskTitle: String? = null
        ): Intent = Intent(context, ShieldInterceptionActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_PACKAGE, packageName)
            putExtra(EXTRA_APP_NAME, appName)
            putExtra(EXTRA_MODE, effectiveMode.name)
            putExtra(EXTRA_SCOPE, effectiveScope.name)
            putExtra(EXTRA_CURIOUS_REMAINING, curiousRemaining)
            putExtra(EXTRA_CURIOUS_MINUTES, curiousDurationMinutes)
            putExtra(EXTRA_SCHEDULE_FORCED, isScheduleForced)
            putExtra(EXTRA_DEEP_FOCUS_FORCED, isDeepFocusForced)
            putExtra(EXTRA_WORK_TO_UNLOCK, workToUnlockEnabled)
            putExtra(EXTRA_EARNED_CREDITS, earnedCuriousCredits)
            putExtra(EXTRA_AUTO_BREAKER, isAutoBreakerTriggered)
            putExtra(EXTRA_ESCALATED_TEN_ATTEMPTS, isEscalatedTenAttempts)
            putExtra(EXTRA_PENDING_TASK_TITLE, pendingTaskTitle)
        }
    }
}

@Composable
fun ShieldInterceptionScreen(
    appName: String,
    mode: ShieldMode,
    scope: BlockScope,
    curiousRemaining: Int,
    curiousMinutes: Int,
    isScheduleForced: Boolean,
    isDeepFocusForced: Boolean,
    workToUnlockEnabled: Boolean,
    earnedCredits: Int,
    isAutoBreaker: Boolean,
    isEscalatedTenAttempts: Boolean = false,
    pendingTaskTitle: String?,
    isGrantingCurious: Boolean = false,
    onReturnToFocusHome: () -> Unit,
    onOpenFocusTasks: () -> Unit,
    onGrantCurious: () -> Unit
) {
    val canUnlockCurious = mode == ShieldMode.CURIOUS &&
        curiousRemaining > 0 &&
        (!workToUnlockEnabled || earnedCredits > 0)

    var countdown by remember(canUnlockCurious) {
        mutableIntStateOf(if (canUnlockCurious) 5 else 0)
    }
    LaunchedEffect(canUnlockCurious) {
        while (countdown > 0) {
            delay(1000L)
            countdown--
        }
    }

    val s = LocalAppStrings.current
    val displayAppName = appName.ifBlank { s.socialAppFallback }
    val heroTone = if (mode == ShieldMode.FULL_BLOCK || isAutoBreaker) TactileTone.CORAL else TactileTone.AMBER
    val (badgeStart, badgeEnd, _) = toneGradientColors(heroTone)
    val accents = LocalBotanicalAccents.current

    AtmosphericBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StaggeredRevealItem(index = 0) {
                    VibrantSectionCard(
                        accentTone = heroTone,
                        cornerRadius = 26.dp,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_focus_shield_1797079235406),
                                    contentDescription = s.focusSceneDesc,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Black.copy(alpha = 0.28f),
                                                    Color.Black.copy(alpha = 0.45f)
                                                )
                                            )
                                        )
                                )
                                BreathingFocusAura(
                                    accentStart = accents.emeraldStart,
                                    accentEnd = accents.cobaltStart,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }

                        // Floating overlapping Liquid Glass mode badge
                        LiquidGlassPill(
                            gradientColors = listOf(badgeStart, badgeEnd),
                            accentColor = badgeStart,
                            shadowElevation = 8.dp,
                            modifier = Modifier.offset(y = (-16).dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isAutoBreaker -> Icons.Default.TimerOff
                                        mode == ShieldMode.FULL_BLOCK -> Icons.Default.Block
                                        else -> Icons.Default.HourglassTop
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                val scopeLabel = if (scope == BlockScope.REELS_ONLY) {
                                    s.scopeReelsOnly
                                } else {
                                    s.scopeFullApp
                                }
                                Text(
                                    text = when {
                                        isAutoBreaker -> s.fmt(s.interceptBadgeAutoBreaker, displayAppName)
                                        isEscalatedTenAttempts -> s.fmt(s.interceptBadgeTenAttempts, displayAppName)
                                        else -> s.fmt(s.interceptBadgeScope, displayAppName, scopeLabel)
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = when {
                                    isAutoBreaker -> s.interceptTitleAutoBreaker
                                    isEscalatedTenAttempts -> s.interceptTitleTenAttempts
                                    isDeepFocusForced -> s.interceptTitleDeepFocus
                                    mode == ShieldMode.FULL_BLOCK -> s.interceptTitleFullBlock
                                    else -> s.interceptTitleCurious
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = when {
                                    isAutoBreaker -> s.interceptSubAutoBreaker
                                    isEscalatedTenAttempts -> s.interceptSubTenAttempts
                                    isDeepFocusForced -> s.interceptSubDeepFocus
                                    isScheduleForced -> s.interceptSubSchedule
                                    mode == ShieldMode.FULL_BLOCK -> s.interceptSubFullBlock
                                    else -> s.interceptSubCurious
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            if (mode == ShieldMode.CURIOUS && !isAutoBreaker) {
                                LiquidGlassPill(
                                    accentColor = accents.amberStart,
                                    shadowElevation = 4.dp
                                ) {
                                    Text(
                                        text = if (workToUnlockEnabled) {
                                            s.fmt(s.interceptEarnedCredits, earnedCredits)
                                        } else {
                                            s.fmt(s.interceptRemainingCredits, curiousRemaining)
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // Pending Task Reminder Card
                if (!pendingTaskTitle.isNullOrBlank()) {
                    StaggeredRevealItem(index = 1) {
                    VibrantSectionCard(
                        accentTone = TactileTone.COBALT,
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ColorfulIconBadge(
                                icon = Icons.AutoMirrored.Filled.Assignment,
                                tone = TactileTone.COBALT
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.interceptPendingTaskLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = pendingTaskTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    }
                }

                // Work-to-Unlock empty credit warning
                if (mode == ShieldMode.CURIOUS && !isAutoBreaker && workToUnlockEnabled && earnedCredits <= 0) {
                    StaggeredRevealItem(index = 2) {
                    VibrantSectionCard(
                        accentTone = TactileTone.AMBER,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ColorfulIconBadge(
                                icon = Icons.Default.Lock,
                                tone = TactileTone.AMBER,
                                size = 36.dp,
                                iconSize = 18.dp
                            )
                            Text(
                                text = s.interceptWorkToUnlockWarn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    }
                }

                StaggeredRevealItem(index = 3) {
                    Tactile3DButton(
                        text = if (!pendingTaskTitle.isNullOrBlank()) {
                            s.interceptBtnWorkOnTask
                        } else {
                            s.interceptBtnUnlockViaWork
                        },
                        onClick = onOpenFocusTasks,
                        tone = TactileTone.COBALT,
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intercept_open_focus_tasks_button")
                    )
                }

                StaggeredRevealItem(index = 4) {
                    Tactile3DButton(
                        text = s.interceptBtnReturnFocus,
                        onClick = onReturnToFocusHome,
                        tone = TactileTone.EMERALD,
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intercept_return_focus_button")
                    )
                }

                AnimatedVisibility(visible = canUnlockCurious && !isAutoBreaker) {
                    TactileOutlinedButton(
                        text = if (countdown > 0) {
                            s.fmt(s.interceptBtnWait, countdown)
                        } else {
                            s.fmt(s.interceptBtnTakeBreak, curiousMinutes)
                        },
                        onClick = onGrantCurious,
                        enabled = countdown == 0 && !isGrantingCurious,
                        tone = TactileTone.AMBER,
                        icon = Icons.Default.Shield,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intercept_curious_grant_button")
                    )
                }
            }
        }
    }
}
