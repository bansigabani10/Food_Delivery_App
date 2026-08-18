package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ZomatoRed,
    onPrimary = TextOnRed,
    primaryContainer = ZomatoRedDark,
    onPrimaryContainer = TextOnRed,
    secondary = RatingGreen,
    onSecondary = TextOnRed,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = VibrantPurple,
    onTertiary = TextOnRed,
    tertiaryContainer = Color(0xFF3B0764),
    onTertiaryContainer = Color(0xFFE9D5FF),
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceCardDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    outline = BorderMedium,
    outlineVariant = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = ZomatoRed,
    onPrimary = TextOnRed,
    primaryContainer = ZomatoRedLight,
    onPrimaryContainer = ZomatoRedDark,
    secondary = RatingGreen,
    onSecondary = TextOnRed,
    secondaryContainer = VegGreenBg,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = VibrantPurple,
    onTertiary = TextOnRed,
    tertiaryContainer = VibrantPurpleBg,
    onTertiaryContainer = Color(0xFF581C87),
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderMedium,
    outlineVariant = BorderLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
