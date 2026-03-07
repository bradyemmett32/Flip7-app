package com.flip7.scorekeeper.ui.theme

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
    primary = TurquoisePrimary,
    onPrimary = DarkNavy,
    primaryContainer = TurquoiseDark,
    onPrimaryContainer = TurquoiseLight,
    secondary = GoldAccent,
    onSecondary = DarkNavy,
    secondaryContainer = GoldDark,
    onSecondaryContainer = GoldLight,
    tertiary = RedAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF6B1515),
    onTertiaryContainer = RedLight,
    background = DarkNavy,
    onBackground = TextOnDark,
    surface = DarkSurface,
    onSurface = TextOnDark,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextOnDark2,
    outline = TurquoiseDark,
    outlineVariant = DarkCardBorder,
    error = RedAccent,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = TurquoisePrimary,
    onPrimary = Color.White,
    primaryContainer = TurquoiseSurface,
    onPrimaryContainer = TurquoiseDark,
    secondary = GoldAccent,
    onSecondary = TextOnLight,
    secondaryContainer = GoldLight,
    onSecondaryContainer = TextOnLight,
    tertiary = RedAccent,
    onTertiary = Color.White,
    tertiaryContainer = RedLight,
    onTertiaryContainer = RedAccent,
    background = LightBackground,
    onBackground = TextOnLight,
    surface = LightSurface,
    onSurface = TextOnLight,
    surfaceVariant = LightBlueAccent,
    onSurfaceVariant = TextOnLight2,
    outline = TurquoiseDark,
    outlineVariant = Color(0xFFB0D5D3),
    error = RedAccent,
    onError = Color.White
)

@Composable
fun Flip7Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Flip7Typography,
        content = content
    )
}
