package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MangaColorScheme = lightColorScheme(
    primary = SpotRed,
    onPrimary = PaperSurface,
    primaryContainer = PaperSurfaceVariant,
    onPrimaryContainer = InkBlack,
    secondary = InkBlack,
    onSecondary = PaperSurface,
    secondaryContainer = PaperSurfaceVariant,
    onSecondaryContainer = InkBlack,
    tertiary = SpotRed,
    background = PaperBackground,
    onBackground = InkBlack,
    surface = PaperSurface,
    onSurface = InkBlack,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkDark,
    outline = InkBlack,
    error = SpotRed,
    onError = PaperSurface
)

@Composable
fun V2RayVpnTheme(
    darkTheme: Boolean = false, // Manga theme relies on Paper Ink aesthetics
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PaperBackground.toArgb()
            window.navigationBarColor = PaperBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = MangaColorScheme,
        typography = Typography,
        content = content
    )
}
