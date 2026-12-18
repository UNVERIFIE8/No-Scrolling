package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.FocusTaskEntity
import com.example.data.model.TaskPriority
import com.example.ui.components.ColorfulIconBadge
import com.example.ui.components.RollingBengaliCounter
import com.example.ui.components.StaggeredRevealItem
import com.example.ui.components.Tactile3DButton
import com.example.ui.components.TactileOutlinedButton
import com.example.ui.components.TactileTileChip
import com.example.ui.components.TactileTone
import com.example.ui.components.VibrantSectionCard
import com.example.ui.components.rememberIsScreenResumed
import com.example.ui.components.toneTextColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalBotanicalAccents
import com.example.ui.theme.LocalFloatingBarInset
import com.example.ui.viewmodel.DashboardUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(
    uiState: DashboardUiState,
    onSelectPomodoroMinutes: (Int) -> Unit,
    onStartPomodoro: () -> Unit,
    onPausePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onAddTask: (String, TaskPriority) -> Unit,
    onToggleTask: (FocusTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var taskInput by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.URGENT) }
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current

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
            item(key = "focus_header", contentType = "header") {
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
                            icon = Icons.Default.Timer,
                            tone = TactileTone.COBALT,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Column {
                            Text(
                                text = s.focusScreenTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = s.focusScreenSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accents.cobaltStart.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accents.cobaltStart.copy(alpha = 0.35f))
                    ) {
                        RollingBengaliCounter(
                            text = s.fmt(s.focusTodayBadge, uiState.todayFocusMinutes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = toneTextColor(TactileTone.COBALT),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Pomodoro Deep Focus Timer Card
            item(key = "focus_pomodoro_card", contentType = "pomodoro_card") {
                StaggeredRevealItem(index = 0) {
                val totalSec = (uiState.selectedPomodoroMinutes * 60).coerceAtLeast(1)
                val targetFraction = (uiState.pomodoroRemainingSeconds.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
                val animatedFractionState = animateFloatAsState(
                    targetValue = targetFraction,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                    label = "pomodoroDialSweep"
                )
                val trackColor = MaterialTheme.colorScheme.surfaceVariant

                VibrantSectionCard(accentTone = TactileTone.COBALT) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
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
                                    icon = Icons.Default.Timer,
                                    tone = TactileTone.COBALT,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Text(
                                    text = s.pomodoroCardTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            AnimatedVisibility(
                                visible = uiState.isPomodoroRunning || uiState.isDeepFocusActive,
                                enter = scaleIn(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                ) + fadeIn(),
                                exit = scaleOut() + fadeOut()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accents.coralStart.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, accents.coralStart.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = toneTextColor(TactileTone.CORAL),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = s.deepLockChip,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = toneTextColor(TactileTone.CORAL)
                                        )
                                    }
                                }
                            }
                        }

                        // Glowing Dual-Ring Timer Dial
                        Box(
                            modifier = Modifier
                                .size(174.dp)
                                .drawWithCache {
                                    val baseRadius = size.minDimension / 2f
                                    val auraAlpha = if (uiState.isPomodoroRunning) 0.24f else 0.12f
                                    val auraBrush = Brush.radialGradient(
                                        listOf(accents.cobaltStart.copy(alpha = auraAlpha), Color.Transparent),
                                        radius = baseRadius.coerceAtLeast(1f)
                                    )
                                    val sweepBrush = Brush.sweepGradient(
                                        listOf(
                                            accents.cobaltStart,
                                            accents.tealStart,
                                            accents.emeraldStart,
                                            accents.cobaltStart
                                        )
                                    )
                                    val ringStroke = Stroke(width = 18f, cap = StrokeCap.Round)
                                    onDrawBehind {
                                        drawCircle(
                                            brush = auraBrush,
                                            radius = baseRadius
                                        )
                                        drawArc(
                                            color = trackColor,
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = ringStroke
                                        )
                                        drawArc(
                                            brush = sweepBrush,
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedFractionState.value,
                                            useCenter = false,
                                            style = ringStroke
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                RollingBengaliCounter(
                                    text = s.formatSeconds(uiState.pomodoroRemainingSeconds.toLong()),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (uiState.isPomodoroRunning) s.pomodoroRunningStatus else s.pomodoroReadyStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = toneTextColor(TactileTone.COBALT)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(15, 25, 45).forEach { mins ->
                                TactileTileChip(
                                    label = s.fmt(s.minutesChipLabel, mins),
                                    selected = uiState.selectedPomodoroMinutes == mins,
                                    enabled = !uiState.isPomodoroRunning,
                                    onClick = { onSelectPomodoroMinutes(mins) },
                                    tone = TactileTone.COBALT,
                                    modifier = Modifier.testTag("pomodoro_preset_$mins")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Tactile3DButton(
                                text = if (uiState.isPomodoroRunning) s.pauseBtn else s.startFocusBtn,
                                onClick = {
                                    if (uiState.isPomodoroRunning) onPausePomodoro() else onStartPomodoro()
                                },
                                tone = if (uiState.isPomodoroRunning) TactileTone.AMBER else TactileTone.COBALT,
                                icon = if (uiState.isPomodoroRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                modifier = Modifier
                                    .weight(1.6f)
                                    .testTag("pomodoro_start_pause_button")
                            )
                            TactileOutlinedButton(
                                text = s.resetBtn,
                                onClick = onResetPomodoro,
                                tone = TactileTone.COBALT,
                                icon = Icons.Default.Refresh,
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("pomodoro_reset_button")
                            )
                        }
                    }
                }
                }
            }

            // Floating 7-Day Interactive Progress Graph Card
            item(key = "focus_weekly_graph_card", contentType = "weekly_graph_card") {
                StaggeredRevealItem(index = 1) {
                    WeeklyStatsSection(
                        uiState = uiState,
                        floatingHighlight = true,
                        modifier = Modifier.testTag("focus_floating_graph_card")
                    )
                }
            }

            // Add Daily Task Card
            item(key = "focus_add_task_card", contentType = "add_task_card") {
                StaggeredRevealItem(index = 2) {
                VibrantSectionCard(accentTone = TactileTone.EMERALD) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    icon = Icons.AutoMirrored.Filled.Assignment,
                                    tone = TactileTone.EMERALD,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Text(
                                    text = s.tasksListTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            if (uiState.completedTasksCount > 0) {
                                TextButton(onClick = onClearCompleted) {
                                    Text(s.clearCompletedBtn)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = taskInput,
                            onValueChange = { taskInput = it },
                            placeholder = { Text(s.taskInputPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_title_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TactileTileChip(
                                    label = s.priorityUrgent,
                                    selected = selectedPriority == TaskPriority.URGENT,
                                    onClick = { selectedPriority = TaskPriority.URGENT },
                                    tone = TactileTone.CORAL
                                )
                                TactileTileChip(
                                    label = s.priorityNormal,
                                    selected = selectedPriority == TaskPriority.NORMAL,
                                    onClick = { selectedPriority = TaskPriority.NORMAL },
                                    tone = TactileTone.EMERALD
                                )
                            }

                            Tactile3DButton(
                                text = s.addBtn,
                                onClick = {
                                    if (taskInput.isNotBlank()) {
                                        onAddTask(taskInput, selectedPriority)
                                        taskInput = ""
                                    }
                                },
                                tone = TactileTone.EMERALD,
                                icon = Icons.Default.Add,
                                minHeight = 46.dp,
                                cornerRadius = 15.dp,
                                modifier = Modifier.testTag("add_task_button")
                            )
                        }
                    }
                }
                }
            }

            if (uiState.tasks.isEmpty()) {
                item(key = "focus_empty_tasks", contentType = "empty_tasks") {
                    StaggeredRevealItem(index = 3) {
                    VibrantSectionCard(accentTone = TactileTone.AMBER) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorfulIconBadge(
                                    icon = Icons.Default.AutoAwesome,
                                    tone = TactileTone.AMBER,
                                    size = 38.dp,
                                    iconSize = 20.dp
                                )
                                Column {
                                    Text(
                                        text = s.noTasksTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = s.noTasksSub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TactileTileChip(
                                    label = s.quickTask1Chip,
                                    selected = false,
                                    onClick = { onAddTask(s.quickTask1Title, TaskPriority.URGENT) },
                                    tone = TactileTone.COBALT
                                )
                                TactileTileChip(
                                    label = s.quickTask2Chip,
                                    selected = false,
                                    onClick = { onAddTask(s.quickTask2Title, TaskPriority.URGENT) },
                                    tone = TactileTone.EMERALD
                                )
                                TactileTileChip(
                                    label = s.quickTask3Chip,
                                    selected = false,
                                    onClick = { onAddTask(s.quickTask3Title, TaskPriority.NORMAL) },
                                    tone = TactileTone.VIOLET
                                )
                            }
                        }
                    }
                    }
                }
            } else {
                items(
                    items = uiState.tasks,
                    key = { it.id },
                    contentType = { "focus_task" }
                ) { task ->
                    FocusTaskRow(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onDelete = { onDeleteTask(task.id) },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(150),
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            fadeOutSpec = tween(120)
                        )
                    )
                }
            }

            item(key = "focus_bottom_spacer", contentType = "spacer") {
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(12.dp + LocalFloatingBarInset.current)
                )
            }
        }
    }
}

@Composable
private fun FocusTaskRow(
    task: FocusTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val rowTone = when {
        task.isCompleted -> null
        task.priority == TaskPriority.URGENT -> TactileTone.CORAL
        else -> TactileTone.EMERALD
    }
    val checkScaleState = animateFloatAsState(
        targetValue = if (task.isCompleted) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "taskCheckScale"
    )
    val checkTint by animateColorAsState(
        targetValue = if (task.isCompleted) {
            accents.emeraldStart
        } else if (task.priority == TaskPriority.URGENT) {
            accents.coralStart
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(220),
        label = "taskCheckTint"
    )
    val titleColor by animateColorAsState(
        targetValue = if (task.isCompleted) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(220),
        label = "taskTitleColor"
    )

    VibrantSectionCard(
        accentTone = rowTone,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer {
                            val s = checkScaleState.value
                            scaleX = s
                            scaleY = s
                        }
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (task.isCompleted) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.RadioButtonUnchecked
                        },
                        contentDescription = if (task.isCompleted) s.taskDoneDesc else s.taskPendingDesc,
                        tint = checkTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = titleColor
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (task.priority == TaskPriority.URGENT && !task.isCompleted) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accents.coralStart.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = s.priorityUrgent,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = toneTextColor(TactileTone.CORAL),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (!task.isCompleted) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accents.emeraldStart.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = s.taskRewardChip,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = toneTextColor(TactileTone.EMERALD),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_task_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = s.deleteTaskDesc,
                    tint = accents.coralStart.copy(alpha = 0.85f)
                )
            }
        }
    }
}
