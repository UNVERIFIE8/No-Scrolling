package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BotanicalAccents(
    val emeraldStart: Color,
    val emeraldEnd: Color,
    val emeraldLip: Color,
    val cobaltStart: Color,
    val cobaltEnd: Color,
    val cobaltLip: Color,
    val amberStart: Color,
    val amberEnd: Color,
    val amberLip: Color,
    val coralStart: Color,
    val coralEnd: Color,
    val coralLip: Color,
    val violetStart: Color,
    val violetEnd: Color,
    val violetLip: Color,
    val tealStart: Color,
    val tealEnd: Color,
    val tealLip: Color,
    val neutralLip: Color,
    val neutralCardBorder: Color,
    val isDark: Boolean
)

private val LightBotanicalAccents = BotanicalAccents(
    emeraldStart = EmeraldGradStart,
    emeraldEnd = EmeraldGradEnd,
    emeraldLip = EmeraldLipColor,
    cobaltStart = CobaltGradStart,
    cobaltEnd = CobaltGradEnd,
    cobaltLip = CobaltLipColor,
    amberStart = AmberGradStart,
    amberEnd = AmberGradEnd,
    amberLip = AmberLipColor,
    coralStart = CoralGradStart,
    coralEnd = CoralGradEnd,
    coralLip = CoralLipColor,
    violetStart = VioletGradStart,
    violetEnd = VioletGradEnd,
    violetLip = VioletLipColor,
    tealStart = TealGradStart,
    tealEnd = TealGradEnd,
    tealLip = TealLipColor,
    neutralLip = Color(0xFFC5DBD2),
    neutralCardBorder = Color(0xFFD5E8E0),
    isDark = false
)

private val DarkBotanicalAccents = BotanicalAccents(
    emeraldStart = Color(0xFF10B981),
    emeraldEnd = Color(0xFF059669),
    emeraldLip = Color(0xFF044E3B),
    cobaltStart = Color(0xFF60A5FA),
    cobaltEnd = Color(0xFF2563EB),
    cobaltLip = Color(0xFF172E6E),
    amberStart = Color(0xFFFCD34D),
    amberEnd = Color(0xFFD97706),
    amberLip = Color(0xFF78350F),
    coralStart = Color(0xFFFB7185),
    coralEnd = Color(0xFFE11D48),
    coralLip = Color(0xFF70102A),
    violetStart = Color(0xFFA78BFA),
    violetEnd = Color(0xFF7C3AED),
    violetLip = Color(0xFF3E187C),
    tealStart = Color(0xFF2DD4BF),
    tealEnd = Color(0xFF0D9488),
    tealLip = Color(0xFF0B4F4A),
    neutralLip = Color(0xFF0A1412),
    neutralCardBorder = Color(0xFF25423B),
    isDark = true
)

val LocalBotanicalAccents = staticCompositionLocalOf { LightBotanicalAccents }
val LocalFloatingBarInset = staticCompositionLocalOf { 0.dp }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

val ScrollBirotiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ScrollBirotiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val accents = if (darkTheme) DarkBotanicalAccents else LightBotanicalAccents

    CompositionLocalProvider(LocalBotanicalAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ScrollBirotiTypography,
            shapes = ScrollBirotiShapes
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                content = content
            )
        }
    }
}
