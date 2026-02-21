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
    tertiaryContainer = Color(0xFFB71C1C),
    onTertiaryContainer = Color(0xFFFFCDD2),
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
    primary = TurquoiseDark,
    onPrimary = Color.White,
    primaryContainer = TurquoiseLight,
    onPrimaryContainer = DarkNavy,
    secondary = GoldDark,
    onSecondary = Color.White,
    secondaryContainer = GoldAccent,
    onSecondaryContainer = DarkNavy,
    tertiary = RedAccent,
    onTertiary = Color.White,
    tertiaryContainer = RedLight,
    onTertiaryContainer = Color(0xFFB71C1C),
    background = LightBackground,
    onBackground = TextOnLight,
    surface = LightSurface,
    onSurface = TextOnLight,
    surfaceVariant = LightBlueAccent,
    onSurfaceVariant = TextOnLight2,
    outline = TurquoiseDark,
    outlineVariant = Color(0xFFB0BEC5),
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
