package com.abhii.instaarchive.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.abhii.instaarchive.domain.model.AppSettings
import com.abhii.instaarchive.domain.model.ThemeMode

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

private val DarkColorScheme = darkColorScheme(
    primary = AmoledTextPrimary,
    onPrimary = AmoledBackground,
    primaryContainer = AmoledCard,
    onPrimaryContainer = AmoledTextPrimary,
    secondary = AmoledTextSecondary,
    onSecondary = AmoledBackground,
    background = AmoledBackground,
    onBackground = AmoledTextPrimary,
    surface = AmoledBackground,
    onSurface = AmoledTextPrimary,
    surfaceVariant = AmoledCard,
    onSurfaceVariant = AmoledTextSecondary,
    outline = AmoledBorder,
    outlineVariant = AmoledBorderSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = WhiteTextPrimary,
    onPrimary = WhiteBackground,
    primaryContainer = WhiteCard,
    onPrimaryContainer = WhiteTextPrimary,
    secondary = WhiteTextSecondary,
    onSecondary = WhiteBackground,
    background = WhiteBackground,
    onBackground = WhiteTextPrimary,
    surface = WhiteBackground,
    onSurface = WhiteTextPrimary,
    surfaceVariant = WhiteCard,
    onSurfaceVariant = WhiteTextSecondary,
    outline = WhiteBorder,
    outlineVariant = WhiteBorderSubtle
)

@Composable
fun InstaArchiveTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val themeMode = settings.theme
    val isDark = themeMode == ThemeMode.BLACK
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = !isDark
            windowInsetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalAppSettings provides settings) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
