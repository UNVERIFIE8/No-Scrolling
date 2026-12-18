package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalBotanicalAccents

@Composable
fun LiquidGlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = LocalBotanicalAccents.current.emeraldStart,
    secondaryAccent: Color = LocalBotanicalAccents.current.cobaltStart,
    baseAlpha: Float? = null,
    shadowElevation: Dp = 0.dp,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val resolvedColor = if (baseAlpha != null) {
        tintColor.copy(alpha = baseAlpha.coerceIn(0f, 1f))
    } else {
        tintColor.copy(alpha = 0.56f)
    }
    val borderColor = remember(accents.isDark, accentColor, accents.neutralCardBorder) {
        accentColor.copy(alpha = if (accents.isDark) 0.34f else 0.28f)
    }

    Surface(
        shape = shape,
        color = resolvedColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = shadowElevation,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Box(contentAlignment = contentAlignment) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                content()
            }
        }
    }
}

@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    gradientColors: List<Color>? = null,
    accentColor: Color = LocalBotanicalAccents.current.emeraldStart,
    shadowElevation: Dp = 0.dp,
    shape: Shape = RoundedCornerShape(50),
    content: @Composable BoxScope.() -> Unit
) {
    val accents = LocalBotanicalAccents.current
    val surfaceColor = MaterialTheme.colorScheme.surface

    val gradBrush = remember(gradientColors) {
        if (gradientColors != null && gradientColors.size >= 2) {
            Brush.horizontalGradient(gradientColors)
        } else {
            null
        }
    }

    val borderColor = if (gradBrush != null) {
        Color.White.copy(alpha = 0.28f)
    } else {
        accentColor.copy(alpha = if (accents.isDark) 0.42f else 0.32f)
    }
    val defaultTextColor = if (gradientColors != null) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = shape,
        color = if (gradBrush != null) Color.Transparent else surfaceColor.copy(alpha = 0.94f),
        contentColor = defaultTextColor,
        shadowElevation = shadowElevation,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(shape)
            .then(if (gradBrush != null) Modifier.background(gradBrush) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides defaultTextColor) {
                content()
            }
        }
    }
}
