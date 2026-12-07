package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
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
data class StudioExtendedColors(
    val accent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val hairline: Color,
    val hairlineStrong: Color
)

private val LightExtendedColors = StudioExtendedColors(
    accent = StudioAccent,
    accentContainer = StudioAccentSoftLight,
    onAccentContainer = StudioAccentOnSoftLight,
    success = StudioEmerald,
    successContainer = StudioEmeraldSoftLight,
    warning = StudioAmber,
    hairline = LightBorder,
    hairlineStrong = LightBorderStrong
)

private val DarkExtendedColors = StudioExtendedColors(
    accent = StudioAccentDark,
    accentContainer = StudioAccentSoftDark,
    onAccentContainer = StudioAccentOnSoftDark,
    success = StudioEmerald,
    successContainer = StudioEmeraldSoftDark,
    warning = StudioAmber,
    hairline = DarkBorder,
    hairlineStrong = DarkBorderStrong
)

val LocalStudioColors = staticCompositionLocalOf { LightExtendedColors }

private val LightStudioColorScheme = lightColorScheme(
    primary = LightInk,
    onPrimary = Color.White,
    primaryContainer = StudioAccentSoftLight,
    onPrimaryContainer = StudioAccentOnSoftLight,
    secondary = StudioAccent,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceSubtle,
    onSecondaryContainer = LightInk,
    tertiary = StudioEmerald,
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceElevated,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceSubtle,
    outline = LightBorderStrong,
    outlineVariant = LightBorder,
    error = StudioRose,
    onError = Color.White,
    errorContainer = StudioRoseSoftLight,
    onErrorContainer = StudioRose
)

private val DarkStudioColorScheme = darkColorScheme(
    primary = DarkInk,
    onPrimary = DarkCanvas,
    primaryContainer = StudioAccentSoftDark,
    onPrimaryContainer = StudioAccentOnSoftDark,
    secondary = StudioAccentDark,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkSurfaceSubtle,
    onSecondaryContainer = DarkInk,
    tertiary = StudioEmerald,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkBorderStrong,
    outlineVariant = DarkBorder,
    error = StudioRose,
    onError = Color.White,
    errorContainer = StudioRoseSoftDark,
    onErrorContainer = Color(0xFFFFB4C1)
)

private val EdgeVoiceShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object EdgeVoiceThemeTokens {
    val extended: StudioExtendedColors
        @Composable
        get() = LocalStudioColors.current
}

@Composable
fun EdgeVoiceTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkStudioColorScheme else LightStudioColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalStudioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EdgeVoiceTypography,
            shapes = EdgeVoiceShapes,
            content = content
        )
    }
}
