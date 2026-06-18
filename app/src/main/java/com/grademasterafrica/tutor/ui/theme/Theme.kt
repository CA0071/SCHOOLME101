package com.grademasterafrica.tutor.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Grade Master Africa — African Electric Theme
private val DeepElectricBlue = Color(0xFF0A0E27)
private val Gold = Color(0xFFFFD700)
private val GoldDark = Color(0xFFCCAA00)
private val BrightOrange = Color(0xFFFF6B00)
private val NeonGreen = Color(0xFF00FF88)
private val White = Color(0xFFFFFFFF)
private val LightGray = Color(0xFFE2E2E6)
private val MediumGray = Color(0xFF9A9A9A)
private val DarkSurface = Color(0xFF0F1424)
private val CardSurface = Color(0xFF151A35)
private val ErrorRed = Color(0xFFD32F2F)
private val ErrorRedLight = Color(0xFFEF5350)

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = DeepElectricBlue,
    primaryContainer = GoldDark,
    onPrimaryContainer = White,
    secondary = BrightOrange,
    onSecondary = White,
    secondaryContainer = Color(0xFF4D2000),
    onSecondaryContainer = Color(0xFFFFDBC8),
    tertiary = NeonGreen,
    onTertiary = DeepElectricBlue,
    tertiaryContainer = Color(0xFF003D1F),
    onTertiaryContainer = Color(0xFFB8FFD6),
    background = DeepElectricBlue,
    onBackground = White,
    surface = DarkSurface,
    onSurface = LightGray,
    surfaceVariant = CardSurface,
    onSurfaceVariant = MediumGray,
    error = ErrorRedLight,
    onError = White,
    outline = Color(0xFF3A4070),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1A237E),
    onPrimary = White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF0A0E27),
    secondary = BrightOrange,
    onSecondary = White,
    secondaryContainer = Color(0xFFFFDBC8),
    onSecondaryContainer = Color(0xFF4D2000),
    tertiary = Color(0xFF006B3F),
    onTertiary = White,
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF0A0E27),
    surface = White,
    onSurface = Color(0xFF0A0E27),
    surfaceVariant = Color(0xFFE8EAFF),
    onSurfaceVariant = Color(0xFF44474E),
    error = ErrorRed,
    onError = White,
    outline = Color(0xFF74777F),
)

private val AppTypography = Typography()

@Composable
fun GradeMasterTheme(
    darkTheme: Boolean = true, // Default to dark mode
    content: @Composable () -> Unit,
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
        typography = AppTypography,
        content = content,
    )
}
