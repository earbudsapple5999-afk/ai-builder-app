package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class AiBuilderExtendedColors(
    val border: Color,
    val borderSubtle: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val textTertiary: Color,
    val gradientStart: Color,
    val gradientEnd: Color
)

private val DarkExtendedColors = AiBuilderExtendedColors(
    border = NavyBorder,
    borderSubtle = NavyBorderSubtle,
    success = StatusEmerald,
    successContainer = StatusEmeraldContainerDark,
    warning = StatusAmber,
    warningContainer = StatusAmberContainerDark,
    danger = StatusRose,
    dangerContainer = StatusRoseContainerDark,
    info = CyanSpark,
    infoContainer = StatusCyanContainerDark,
    textTertiary = InkDarkTertiary,
    gradientStart = ElectricBlue,
    gradientEnd = IndigoViolet
)

private val LightExtendedColors = AiBuilderExtendedColors(
    border = SlateBorder,
    borderSubtle = SlateSurfaceHigh,
    success = Color(0xFF059669),
    successContainer = StatusEmeraldContainerLight,
    warning = Color(0xFFD97706),
    warningContainer = StatusAmberContainerLight,
    danger = Color(0xFFDC2626),
    dangerContainer = StatusRoseContainerLight,
    info = Color(0xFF0891B2),
    infoContainer = StatusCyanContainerLight,
    textTertiary = InkLightTertiary,
    gradientStart = ElectricBlueDeep,
    gradientEnd = IndigoViolet
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlueBright,
    onPrimary = Obsidian,
    primaryContainer = Color(0xFF172D5C),
    onPrimaryContainer = Color(0xFFDCEAFF),
    secondary = VioletSoft,
    onSecondary = Obsidian,
    secondaryContainer = Color(0xFF281E52),
    onSecondaryContainer = Color(0xFFE7DEFF),
    tertiary = CyanSpark,
    onTertiary = Obsidian,
    tertiaryContainer = StatusCyanContainerDark,
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = DeepNavy,
    onBackground = InkDarkPrimary,
    surface = DeepNavy,
    onSurface = InkDarkPrimary,
    surfaceVariant = NavySurface,
    onSurfaceVariant = InkDarkSecondary,
    surfaceContainerLowest = Obsidian,
    surfaceContainerLow = Color(0xFF0E1426),
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceHighest,
    outline = NavyBorder,
    outlineVariant = NavyBorderSubtle,
    error = StatusRose,
    onError = Color.White,
    errorContainer = StatusRoseContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlueDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF102A63),
    secondary = IndigoViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    tertiaryContainer = StatusCyanContainerLight,
    onTertiaryContainer = Color(0xFF164E63),
    background = SlateCanvas,
    onBackground = InkLightPrimary,
    surface = SlateCanvas,
    onSurface = InkLightPrimary,
    surfaceVariant = SlateSurfaceLow,
    onSurfaceVariant = InkLightSecondary,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = CrispWhite,
    surfaceContainerHigh = SlateSurfaceLow,
    surfaceContainerHighest = SlateSurfaceHigh,
    outline = SlateBorder,
    outlineVariant = Color(0xFFE6ECF5),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = StatusRoseContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

@Composable
fun AIBuilderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AiBuilderTypography,
            shapes = AiBuilderShapes,
            content = content
        )
    }
}

object AiBuilderTheme {
    val extended: AiBuilderExtendedColors
        @Composable get() = LocalExtendedColors.current
}
