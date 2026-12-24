package com.example.wordle.ui.theme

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

private val DarkColors = darkColorScheme(
    primary = Color(0xFF35BCA5),
    onPrimary = Color(0xFF00211B),
    secondaryContainer = Color(0xFF46346E),
    onSecondaryContainer = Color(0xFFEADFFF),
    background = Color(0xFF101116),
    onBackground = Color(0xFFECECF3),
    surface = Color(0xFF101116),
    onSurface = Color(0xFFECECF3),
    surfaceVariant = Color(0xFF2B2D3A),
    onSurfaceVariant = Color(0xFFD5D7E3),
    surfaceContainerHigh = Color(0xFF1E2029),
    surfaceContainerHighest = Color(0xFF2B2D3A),
    outline = Color(0xFF74788F),
    outlineVariant = Color(0xFF3A3D4C),
    error = Color(0xFFFF9A90)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF14786A),
    onPrimary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6DAFB),
    onSecondaryContainer = Color(0xFF2D1A54),
    background = Color(0xFFFAFAFE),
    onBackground = Color(0xFF1A1B22),
    surface = Color(0xFFFAFAFE),
    onSurface = Color(0xFF1A1B22),
    surfaceVariant = Color(0xFFDFE1EB),
    onSurfaceVariant = Color(0xFF3B3E4D),
    surfaceContainerHigh = Color(0xFFEEEFF6),
    surfaceContainerHighest = Color(0xFFE2E4EE),
    outline = Color(0xFF767A8F),
    outlineVariant = Color(0xFFC6C9D7),
    error = Color(0xFFB3261E)
)

@Composable
fun WordleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // Saat ve pil simgeleri seçilen temada da okunabilsin
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
