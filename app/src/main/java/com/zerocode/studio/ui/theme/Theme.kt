package com.zerocode.studio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ZeroCodeDarkColorScheme = darkColorScheme(
    primary = CrimsonRed,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonDark,
    onPrimaryContainer = TextPrimary,
    secondary = CyberRed,
    onSecondary = PitchBlack,
    secondaryContainer = CrimsonDark,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonRed,
    onTertiary = PitchBlack,
    background = PitchBlack,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    outlineVariant = BorderGlow,
    error = ErrorRed,
    onError = TextPrimary,
    errorContainer = Color(0xFF4A1515),
    onErrorContainer = ErrorRed,
    inverseSurface = TextPrimary,
    inverseOnSurface = PitchBlack,
    inversePrimary = CrimsonDark,
    scrim = Color(0x80000000),
    surfaceTint = CrimsonRed,
)

@Composable
fun ZeroCodeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZeroCodeDarkColorScheme,
        typography = ZeroCodeTypography,
        content = content
    )
}
