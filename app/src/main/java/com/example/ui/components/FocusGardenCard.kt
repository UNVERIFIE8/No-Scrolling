package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GardenStage
import com.example.data.model.GlobalShieldPrefs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GardenLeafHighlight
import com.example.ui.theme.GardenSunDark
import com.example.ui.theme.GardenSunLight
import com.example.ui.theme.GardenTrunk
import com.example.ui.theme.LocalBotanicalAccents
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusGardenCard(
    prefs: GlobalShieldPrefs,
    modifier: Modifier = Modifier
) {
    val stage = prefs.gardenStage()
    val progress = prefs.stageProgressFraction()
    val accents = LocalBotanicalAccents.current
    val s = LocalAppStrings.current
    val isResumed = rememberIsScreenResumed()

    val animatedProgressState = animateFloatAsState(
        targetValue = progress.coerceIn(0.03f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "gardenXpProgress"
    )
    val plantGrowthScale = remember { Animatable(1f) }
    LaunchedEffect(stage, prefs.focusXp) {
        if (prefs.focusXp > 0) {
            plantGrowthScale.snapTo(0.96f)
            plantGrowthScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val skyTop = if (accents.isDark) {
        accents.cobaltEnd.copy(alpha = 0.26f)
    } else {
        accents.cobaltStart.copy(alpha = 0.14f)
    }
    val skyMid = accents.emeraldStart.copy(alpha = if (accents.isDark) 0.14f else 0.10f)
    val skyBottom = MaterialTheme.colorScheme.surface
    val leafPrimary = accents.emeraldEnd
    val leafBright = GardenLeafHighlight
    val flowerAccent = accents.amberStart
    val hasActiveGardenLife = prefs.focusXp > 0 || prefs.currentStreakDays > 0

    val skyBrush = remember(skyTop, skyMid, skyBottom) {
        Brush.verticalGradient(listOf(skyTop, skyMid, skyBottom))
    }
    val emeraldBadgeBrush = remember(accents.emeraldStart, accents.emeraldEnd) {
        Brush.linearGradient(listOf(accents.emeraldStart, accents.emeraldEnd))
    }
    val amberBadgeBrush = remember(accents.amberStart, accents.amberEnd) {
        Brush.linearGradient(listOf(accents.amberStart, accents.amberEnd))
    }
    val progressBrush = remember(accents.emeraldStart, accents.tealStart, accents.cobaltStart) {
        Brush.horizontalGradient(listOf(accents.emeraldStart, accents.tealStart, accents.cobaltStart))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, accents.emeraldStart.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("focus_garden_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(skyBrush)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .drawWithCache {
                            val w = size.width
                            val h = size.height
                            val groundY = h * 0.84f
                            val centerX = w * 0.5f

                            val sunCenter = Offset(w * 0.82f, h * 0.24f)
                            val sunAuraBrush = Brush.radialGradient(
                                colors = listOf(GardenSunLight.copy(alpha = 0.52f), Color.Transparent),
                                center = sunCenter,
                                radius = 88f
                            )
                            val sunCoreBrush = Brush.linearGradient(listOf(GardenSunLight, GardenSunDark))
                            val distantHillColor = accents.tealStart.copy(alpha = 0.16f)
                            val frontHillColor = leafPrimary.copy(alpha = 0.22f)
                            val groundRectColor = leafPrimary.copy(alpha = 0.16f)
                            val breezeColor = Color.White.copy(alpha = 0.20f)
                            val breezeStroke = Stroke(width = 3f, cap = StrokeCap.Round)
                            val particleAlpha = if (hasActiveGardenLife) 0.60f else 0.25f
                            val particleColor = flowerAccent.copy(alpha = particleAlpha)
                            val particles = listOf(0.18f, 0.34f, 0.62f, 0.76f, 0.48f, 0.88f)

                            val leafGradH1 = Brush.horizontalGradient(listOf(leafBright, leafPrimary))
                            val leafGradH2 = Brush.horizontalGradient(listOf(leafPrimary, leafBright))
                            val leafGradV = Brush.verticalGradient(listOf(leafBright, leafPrimary))
                            val seedGrad = Brush.verticalGradient(listOf(flowerAccent, GardenTrunk))
                            val treeTrunkPath = Path().apply {
                                moveTo(centerX - 18f, groundY)
                                lineTo(centerX - 9f, groundY - 120f)
                                lineTo(centerX + 9f, groundY - 120f)
                                lineTo(centerX + 18f, groundY)
                                close()
                            }
                            val sanctuaryTrunkPath = Path().apply {
                                moveTo(centerX - 22f, groundY)
                                lineTo(centerX - 11f, groundY - 130f)
                                lineTo(centerX + 11f, groundY - 130f)
                                lineTo(centerX + 22f, groundY)
                                close()
                            }

                            onDrawBehind {
                                drawCircle(
                                    brush = sunAuraBrush,
                                    radius = 88f,
                                    center = sunCenter
                                )
                                drawCircle(
                                    brush = sunCoreBrush,
                                    radius = 21f,
                                    center = sunCenter
                                )

                                drawOval(
                                    color = distantHillColor,
                                    topLeft = Offset(-w * 0.18f, groundY - 34f),
                                    size = Size(w * 0.9f, 105f)
                                )
                                drawOval(
                                    color = frontHillColor,
                                    topLeft = Offset(w * 0.12f, groundY - 24f),
                                    size = Size(w * 1.05f, 96f)
                                )
                                drawRect(
                                    color = groundRectColor,
                                    topLeft = Offset(0f, groundY),
                                    size = Size(w, h - groundY)
                                )

                                drawArc(
                                    color = breezeColor,
                                    startAngle = 195f,
                                    sweepAngle = 80f,
                                    useCenter = false,
                                    topLeft = Offset(w * 0.10f, h * 0.28f),
                                    size = Size(90f, 36f),
                                    style = breezeStroke
                                )

                                for (idx in particles.indices) {
                                    val xFrac = particles[idx]
                                    val py = groundY - 46f - (idx * 15f)
                                    val px = w * xFrac
                                    drawCircle(
                                        color = particleColor,
                                        radius = 4f + (idx % 2) * 2f,
                                        center = Offset(px, py)
                                    )
                                }

                                scale(scale = plantGrowthScale.value, pivot = Offset(centerX, groundY)) {
                                    drawGardenPlantCached(
                                        stage = stage,
                                        centerX = centerX,
                                        groundY = groundY,
                                        trunkColor = GardenTrunk,
                                        leafPrimary = leafPrimary,
                                        leafBright = leafBright,
                                        flowerAccent = flowerAccent,
                                        seedGrad = seedGrad,
                                        leafGradH1 = leafGradH1,
                                        leafGradH2 = leafGradH2,
                                        leafGradV = leafGradV,
                                        treeTrunkPath = treeTrunkPath,
                                        sanctuaryTrunkPath = sanctuaryTrunkPath
                                    )
                                }
                            }
                        }
                )

                // Top floating Liquid Glass pills (Level + Streak)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPill(
                        accentColor = accents.emeraldStart,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(emeraldBadgeBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Park,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = s.fmt(s.gardenLevelLabel, stage.levelNumber, s.gardenStageTitle(stage)),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    LiquidGlassPill(
                        accentColor = accents.amberStart,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(amberBadgeBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = s.fmt(s.gardenStreakLabel, prefs.currentStreakDays),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Bottom XP & Credits bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.gardenStageSubtitle(stage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    LiquidGlassPill(
                        accentColor = accents.cobaltStart,
                        shadowElevation = 3.dp,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = accents.cobaltStart,
                                modifier = Modifier.size(14.dp)
                            )
                            RollingBengaliCounter(
                                text = s.fmt(s.gardenCreditsLabel, prefs.earnedCuriousCredits),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (accents.isDark) accents.cobaltStart else accents.cobaltEnd
                            )
                        }
                    }
                }

                // Custom Gradient Progress Bar (deferred draw width read)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .drawWithCache {
                            onDrawBehind {
                                val frac = animatedProgressState.value.coerceIn(0f, 1f)
                                drawRect(
                                    brush = progressBrush,
                                    size = Size(size.width * frac, size.height)
                                )
                            }
                        }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RollingBengaliCounter(
                        text = s.fmt(s.gardenXpLabel, prefs.focusXp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.fmt(s.gardenNextStepLabel, stage.nextLevelXp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGardenPlantCached(
    stage: GardenStage,
    centerX: Float,
    groundY: Float,
    trunkColor: Color,
    leafPrimary: Color,
    leafBright: Color,
    flowerAccent: Color,
    seedGrad: Brush,
    leafGradH1: Brush,
    leafGradH2: Brush,
    leafGradV: Brush,
    treeTrunkPath: Path,
    sanctuaryTrunkPath: Path
) {
    when (stage) {
        GardenStage.SEED -> {
            drawOval(
                color = trunkColor.copy(alpha = 0.78f),
                topLeft = Offset(centerX - 42f, groundY - 12f),
                size = Size(84f, 24f)
            )
            drawOval(
                brush = seedGrad,
                topLeft = Offset(centerX - 13f, groundY - 30f),
                size = Size(26f, 32f)
            )
            drawLine(
                color = leafBright,
                start = Offset(centerX, groundY - 26f),
                end = Offset(centerX + 10f, groundY - 48f),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = leafPrimary,
                topLeft = Offset(centerX + 4f, groundY - 54f),
                size = Size(18f, 10f)
            )
        }
        GardenStage.SPROUT -> {
            drawLine(
                color = leafPrimary,
                start = Offset(centerX, groundY),
                end = Offset(centerX, groundY - 82f),
                strokeWidth = 10f,
                cap = StrokeCap.Round
            )
            drawOval(
                brush = leafGradH1,
                topLeft = Offset(centerX - 46f, groundY - 76f),
                size = Size(44f, 26f)
            )
            drawOval(
                brush = leafGradH2,
                topLeft = Offset(centerX + 4f, groundY - 94f),
                size = Size(46f, 26f)
            )
        }
        GardenStage.BUD -> {
            drawLine(
                color = trunkColor,
                start = Offset(centerX, groundY),
                end = Offset(centerX, groundY - 110f),
                strokeWidth = 13f,
                cap = StrokeCap.Round
            )
            drawCircle(color = leafPrimary, radius = 36f, center = Offset(centerX - 26f, groundY - 96f))
            drawCircle(color = leafPrimary, radius = 36f, center = Offset(centerX + 26f, groundY - 96f))
            drawCircle(
                brush = leafGradV,
                radius = 40f,
                center = Offset(centerX, groundY - 126f)
            )
            drawCircle(color = flowerAccent, radius = 12f, center = Offset(centerX, groundY - 146f))
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = 4f, center = Offset(centerX - 2f, groundY - 149f))
        }
        GardenStage.TREE -> {
            drawPath(treeTrunkPath, color = trunkColor)
            drawCircle(color = leafPrimary.copy(alpha = 0.94f), radius = 50f, center = Offset(centerX - 44f, groundY - 120f))
            drawCircle(color = leafPrimary.copy(alpha = 0.94f), radius = 50f, center = Offset(centerX + 44f, groundY - 120f))
            drawCircle(
                brush = leafGradV,
                radius = 58f,
                center = Offset(centerX, groundY - 148f)
            )
        }
        GardenStage.SANCTUARY -> {
            drawPath(sanctuaryTrunkPath, color = trunkColor)
            drawCircle(color = leafPrimary, radius = 56f, center = Offset(centerX - 52f, groundY - 126f))
            drawCircle(color = leafPrimary, radius = 56f, center = Offset(centerX + 52f, groundY - 126f))
            drawCircle(
                brush = leafGradV,
                radius = 64f,
                center = Offset(centerX, groundY - 156f)
            )
            val blossoms = listOf(
                Offset(centerX - 48f, groundY - 136f),
                Offset(centerX + 46f, groundY - 132f),
                Offset(centerX - 16f, groundY - 178f),
                Offset(centerX + 22f, groundY - 162f),
                Offset(centerX, groundY - 126f)
            )
            blossoms.forEach { pos ->
                drawCircle(color = flowerAccent, radius = 9.5f, center = pos)
                drawCircle(color = Color.White, radius = 3.5f, center = pos)
            }
        }
    }
}
