package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalBotanicalAccents

enum class TactileTone {
    EMERALD,
    COBALT,
    AMBER,
    CORAL,
    VIOLET,
    TEAL
}

@Composable
fun toneGradientColors(tone: TactileTone): Triple<Color, Color, Color> {
    val accents = LocalBotanicalAccents.current
    return when (tone) {
        TactileTone.EMERALD -> Triple(accents.emeraldStart, accents.emeraldEnd, accents.emeraldLip)
        TactileTone.COBALT -> Triple(accents.cobaltStart, accents.cobaltEnd, accents.cobaltLip)
        TactileTone.AMBER -> Triple(accents.amberStart, accents.amberEnd, accents.amberLip)
        TactileTone.CORAL -> Triple(accents.coralStart, accents.coralEnd, accents.coralLip)
        TactileTone.VIOLET -> Triple(accents.violetStart, accents.violetEnd, accents.violetLip)
        TactileTone.TEAL -> Triple(accents.tealStart, accents.tealEnd, accents.tealLip)
    }
}

@Composable
fun toneTextColor(tone: TactileTone): Color {
    val accents = LocalBotanicalAccents.current
    val (start, end, _) = toneGradientColors(tone)
    return if (accents.isDark) start else end
}

@Composable
fun AtmosphericBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val baseBg = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        content()
    }
}

@Composable
fun ColorfulIconBadge(
    icon: ImageVector,
    tone: TactileTone,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 13.dp,
    contentDescription: String? = null
) {
    val (start, end, _) = toneGradientColors(tone)
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val bgBrush = remember(start, end) { Brush.linearGradient(listOf(start, end)) }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun Tactile3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: TactileTone = TactileTone.EMERALD,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    minHeight: Dp = 48.dp
) {
    val (rawStart, rawEnd, _) = toneGradientColors(tone)
    val startColor = if (enabled) rawStart else MaterialTheme.colorScheme.surfaceVariant
    val endColor = if (enabled) rawEnd else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactileBtnScale"
    )
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val faceBrush = remember(startColor, endColor) { Brush.horizontalGradient(listOf(startColor, endColor)) }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(faceBrush)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TactileOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: TactileTone = TactileTone.EMERALD,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    minHeight: Dp = 46.dp
) {
    val accents = LocalBotanicalAccents.current
    val (accentStart, _, _) = toneGradientColors(tone)
    val accentText = toneTextColor(tone)
    val tintColor = if (enabled) accentText else MaterialTheme.colorScheme.onSurfaceVariant
    val faceBg = if (enabled) {
        accentStart.copy(alpha = if (accents.isDark) 0.12f else 0.08f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val borderColor = if (enabled) accentStart.copy(alpha = 0.36f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactileOutlineScale"
    )
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(faceBg)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = tintColor),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = tintColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TactileTileChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: TactileTone = TactileTone.EMERALD,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val accents = LocalBotanicalAccents.current
    val (start, end, _) = toneGradientColors(tone)
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(14.dp) }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant

    val bgColor = when {
        !enabled -> surfaceVariantColor.copy(alpha = 0.55f)
        selected -> if (accents.isDark) start.copy(alpha = 0.24f) else start
        else -> surfaceColor
    }
    val borderColor = when {
        !enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        selected -> if (accents.isDark) start else end
        else -> accents.neutralCardBorder
    }
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        selected -> if (accents.isDark) start else Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = if (selected) 1.3.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (selected && !accents.isDark) Color.White else start),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) contentColor else start,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VibrantSectionCard(
    modifier: Modifier = Modifier,
    accentTone: TactileTone? = null,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val accentColor = accentTone?.let { toneGradientColors(it).first }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = remember(accentTone, accents.isDark, accentColor, accents.neutralCardBorder) {
        if (accentColor != null) {
            accentColor.copy(alpha = if (accents.isDark) 0.28f else 0.22f)
        } else {
            accents.neutralCardBorder
        }
    }

    Surface(
        shape = shape,
        color = surfaceColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}
