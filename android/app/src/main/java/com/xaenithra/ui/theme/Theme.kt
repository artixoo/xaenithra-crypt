package com.xaenithra.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Minimal Black Color Palette
val BlackPrimary = Color(0xFF000000)
val DarkGray = Color(0xFF121212)
val NeonAccent = Color(0xFF00E676) // Subtle green accent for status
val ErrorRed = Color(0xFFCF6679)
val TextWhite = Color(0xFFFFFFFF)
val TextGray = Color(0xFFAAAAAA)

private val DarkColorScheme = darkColorScheme(
    primary = TextWhite,
    secondary = NeonAccent,
    tertiary = TextGray,
    background = BlackPrimary,
    surface = DarkGray,
    onPrimary = BlackPrimary,
    onSecondary = BlackPrimary,
    onTertiary = BlackPrimary,
    onBackground = TextWhite,
    onSurface = TextWhite,
)

@Composable
fun XaenithraTheme(
    darkTheme: Boolean = true, // Force Dark Theme
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
