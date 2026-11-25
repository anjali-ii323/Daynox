package com.example.daywell.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = SageOnContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariant,
    onSecondaryContainer = CharcoalDark,
    background = OffWhiteBackground,
    onBackground = CharcoalDark,
    surface = WarmCardSurface,
    onSurface = CharcoalDark,
    surfaceVariant = WarmBeigeSurface,
    onSurfaceVariant = CharcoalMedium,
    outline = SubtleBorder,
    outlineVariant = SubtleBorderFocused,
    error = ErrorMuted,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SageSecondary,
    onPrimary = CharcoalDark,
    primaryContainer = SagePrimaryVariant,
    onPrimaryContainer = SageContainer,
    secondary = SagePrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2C322C),
    onSecondaryContainer = OffWhiteBackground,
    background = Color(0xFF171A18),
    onBackground = Color(0xFFEAECE8),
    surface = Color(0xFF202421),
    onSurface = Color(0xFFEAECE8),
    surfaceVariant = Color(0xFF2B302C),
    onSurfaceVariant = Color(0xFFC3C7C0),
    outline = Color(0xFF3C443E),
    outlineVariant = Color(0xFF5A665D),
    error = Color(0xFFCF6679),
    onError = Color.Black
)

@Composable
fun DaywellTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowCompat.getInsetsController(window, view)
                // Force dark status bar & navigation icons against the light cream background
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
