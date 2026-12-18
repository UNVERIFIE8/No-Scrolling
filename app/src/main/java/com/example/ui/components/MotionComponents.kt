package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.i18n.LocalAppStrings

@Composable
fun rememberIsScreenResumed(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return isResumed
}

@Composable
fun StaggeredRevealItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (modifier == Modifier) {
        content()
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

@Composable
fun RollingBengaliCounter(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    Text(
        text = text,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        maxLines = maxLines,
        modifier = modifier
    )
}

@Composable
fun ShieldProtectionWaveOrb(
    isProtected: Boolean,
    isPaused: Boolean,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    lipColor: Color,
    modifier: Modifier = Modifier
) {
    val active = isProtected || isPaused
    val isResumed = rememberIsScreenResumed()
    val animateWaves = active && isResumed
    val targetStart = if (active) startColor else MaterialTheme.colorScheme.outline
    val targetEnd = if (active) endColor else MaterialTheme.colorScheme.onSurfaceVariant

    val animatedStart by animateColorAsState(
        targetValue = targetStart,
        animationSpec = tween(260),
        label = "orbStartColor"
    )
    val animatedEnd by animateColorAsState(
        targetValue = targetEnd,
        animationSpec = tween(260),
        label = "orbEndColor"
    )
    val orbScaleState = animateFloatAsState(
        targetValue = if (isProtected) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "orbActiveScale"
    )

    val wavePhase1State: androidx.compose.runtime.State<Float>
    val wavePhase2State: androidx.compose.runtime.State<Float>
    val orbitAngleState: androidx.compose.runtime.State<Float>
    if (animateWaves) {
        val waveTransition = rememberInfiniteTransition(label = "shieldWave")
        wavePhase1State = waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase1"
        )
        wavePhase2State = waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, delayMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase2"
        )
        orbitAngleState = waveTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbitAngle"
        )
    } else {
        wavePhase1State = remember { mutableStateOf(0f) }
        wavePhase2State = remember { mutableStateOf(0f) }
        orbitAngleState = remember { mutableStateOf(0f) }
    }

    val orbBgBrush = remember(animatedStart, animatedEnd) {
        Brush.linearGradient(listOf(animatedStart, animatedEnd))
    }
    val orbShape = remember { RoundedCornerShape(18.dp) }

    Box(
        modifier = modifier
            .size(72.dp)
            .drawWithCache {
                val baseBox = 54.dp.toPx()
                val maxExpand = 18.dp.toPx()
                val baseRadius = 18.dp.toPx()
                val extraRadius = 6.dp.toPx()
                val waveStroke = Stroke(width = 2.2.dp.toPx())
                val arcPad = 4.dp.toPx()
                val arcSize = Size(size.width - arcPad * 2, size.height - arcPad * 2)
                val arcTopLeft = Offset(arcPad, arcPad)
                val arcStroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                val sweepBrush = Brush.sweepGradient(
                    listOf(
                        Color.Transparent,
                        animatedStart.copy(alpha = 0.65f),
                        Color.Transparent
                    )
                )

                onDrawBehind {
                    if (animateWaves) {
                        val p1 = wavePhase1State.value
                        val p2 = wavePhase2State.value

                        val side1 = baseBox + maxExpand * p1
                        val r1 = baseRadius + extraRadius * p1
                        drawRoundRect(
                            color = animatedStart.copy(alpha = (1f - p1).coerceIn(0f, 1f) * 0.45f),
                            topLeft = Offset((size.width - side1) / 2f, (size.height - side1) / 2f),
                            size = Size(side1, side1),
                            cornerRadius = CornerRadius(r1, r1),
                            style = waveStroke
                        )

                        val side2 = baseBox + maxExpand * p2
                        val r2 = baseRadius + extraRadius * p2
                        drawRoundRect(
                            color = animatedStart.copy(alpha = (1f - p2).coerceIn(0f, 1f) * 0.45f),
                            topLeft = Offset((size.width - side2) / 2f, (size.height - side2) / 2f),
                            size = Size(side2, side2),
                            cornerRadius = CornerRadius(r2, r2),
                            style = waveStroke
                        )

                        if (isProtected) {
                            withTransform({ rotate(degrees = orbitAngleState.value) }) {
                                drawArc(
                                    brush = sweepBrush,
                                    startAngle = 0f,
                                    sweepAngle = 110f,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = arcStroke
                                )
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    val s = orbScaleState.value
                    scaleX = s
                    scaleY = s
                }
                .clip(orbShape)
                .background(orbBgBrush)
                .border(
                    width = 1.2.dp,
                    color = if (active) Color.White.copy(alpha = 0.48f) else lipColor.copy(alpha = 0.25f),
                    shape = orbShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = icon,
                transitionSpec = {
                    (scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(tween(150))) togetherWith (scaleOut() + fadeOut(tween(120)))
                },
                label = "shieldIconMorph"
            ) { targetIcon ->
                Icon(
                    imageVector = targetIcon,
                    contentDescription = LocalAppStrings.current.shieldIconDesc,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun BreathingFocusAura(
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier
) {
    val isResumed = rememberIsScreenResumed()
    val breathFractionState: androidx.compose.runtime.State<Float>
    val ringRotationState: androidx.compose.runtime.State<Float>
    if (isResumed) {
        val infiniteTransition = rememberInfiniteTransition(label = "breathingFocus")
        breathFractionState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathFraction"
        )
        ringRotationState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 10000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "breathRingRot"
        )
    } else {
        breathFractionState = remember { mutableStateOf(0f) }
        ringRotationState = remember { mutableStateOf(0f) }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = (size.minDimension / 2f).coerceAtLeast(1f)
                    val auraBrush = Brush.radialGradient(
                        listOf(
                            accentStart.copy(alpha = 0.42f),
                            accentEnd.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    )
                    val ringBrush = Brush.sweepGradient(
                        listOf(
                            Color.White.copy(alpha = 0.78f),
                            accentStart.copy(alpha = 0.4f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.78f)
                        )
                    )
                    val ringStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)

                    onDrawBehind {
                        val b = breathFractionState.value
                        val outerScale = 0.64f + 0.34f * b
                        val innerR = maxR * (0.40f + 0.24f * b)

                        withTransform({ scale(scaleX = outerScale, scaleY = outerScale, pivot = center) }) {
                            drawCircle(
                                brush = auraBrush,
                                radius = maxR,
                                center = center
                            )
                        }

                        withTransform({ rotate(degrees = ringRotationState.value, pivot = center) }) {
                            drawCircle(
                                brush = ringBrush,
                                radius = innerR,
                                center = center,
                                style = ringStroke
                            )
                        }

                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = maxR * (0.14f + 0.06f * b),
                            center = center
                        )
                    }
                }
        )

        val s = LocalAppStrings.current
        val isInhale by remember { derivedStateOf { breathFractionState.value < 0.5f } }
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.46f)
        ) {
            Text(
                text = if (isInhale) s.breatheIn else s.breatheOut,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
