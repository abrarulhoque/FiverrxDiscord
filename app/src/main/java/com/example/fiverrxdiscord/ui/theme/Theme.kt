package com.example.fiverrxdiscord.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = FiverrGreen,
    onPrimary = Color.White,
    primaryContainer = FiverrGreenDark,
    onPrimaryContainer = FiverrGreenLight,
    secondary = DiscordBlurple,
    onSecondary = Color.White,
    secondaryContainer = DiscordBlurpleDark,
    onSecondaryContainer = DiscordBlurpleLight,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkCard,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFB0B0C0),
    error = ErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = FiverrGreen,
    onPrimary = Color.White,
    primaryContainer = FiverrGreenLight,
    onPrimaryContainer = FiverrGreenDark,
    secondary = DiscordBlurple,
    onSecondary = Color.White,
    secondaryContainer = DiscordBlurpleLight,
    onSecondaryContainer = DiscordBlurpleDark,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightCard,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    onSurfaceVariant = Color(0xFF555566),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun FiverrXDiscordTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
