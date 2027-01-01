package com.abhii.instaarchive.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ThemeMode

@Immutable
data class InstaArchiveColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val dialogSurface: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val errorContainer: Color,
    val success: Color,
    val warning: Color,
    val snackbarBg: Color,
    val snackbarFg: Color,
    val snackbarErrorBg: Color,
    val snackbarErrorFg: Color
)

/** Exact --m3-* light monochrome palette from src/index.css */
val LightInstaArchiveColors = InstaArchiveColors(
    isDark = false,
    bg = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFEBEBEB),
    surfaceHighest = Color(0xFFDEDEDE),
    dialogSurface = Color(0xFFFFFFFF),
    primary = Color(0xFF141414),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E4),
    onPrimaryContainer = Color(0xFF141414),
    onSurface = Color(0xFF141414),
    onSurfaceVariant = Color(0xFF5E5E5E),
    outline = Color(0xFFC8C8C8),
    outlineVariant = Color(0xFFE5E5E5),
    error = Color(0xFF262626),
    errorContainer = Color(0xFFEAEAEA),
    success = Color(0xFF1F1F1F),
    warning = Color(0xFF525252),
    snackbarBg = Color(0xFF1F1F1F),
    snackbarFg = Color(0xFFF5F5F5),
    snackbarErrorBg = Color(0xFF000000),
    snackbarErrorFg = Color(0xFFFFFFFF)
)

/** Exact --m3-* AMOLED dark monochrome palette from src/index.css */
val DarkInstaArchiveColors = InstaArchiveColors(
    isDark = true,
    bg = Color(0xFF000000),
    surface = Color(0xFF121212),
    surfaceHigh = Color(0xFF1D1D1D),
    surfaceHighest = Color(0xFF292929),
    dialogSurface = Color(0xFF191919),
    primary = Color(0xFFF2F2F2),
    onPrimary = Color(0xFF0F0F0F),
    primaryContainer = Color(0xFF2A2A2A),
    onPrimaryContainer = Color(0xFFF5F5F5),
    onSurface = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF9E9E9E),
    outline = Color(0xFF333333),
    outlineVariant = Color(0xFF222222),
    error = Color(0xFFE5E5E5),
    errorContainer = Color(0xFF242424),
    success = Color(0xFFEDEDED),
    warning = Color(0xFFB8B8B8),
    snackbarBg = Color(0xFFE8E8E8),
    snackbarFg = Color(0xFF111111),
    snackbarErrorBg = Color(0xFFFFFFFF),
    snackbarErrorFg = Color(0xFF000000)
)

val LocalInstaArchiveColors = staticCompositionLocalOf { LightInstaArchiveColors }

val DmSansFontFamily = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_medium, FontWeight.Medium),
    Font(R.font.dm_sans_semibold, FontWeight.SemiBold),
    Font(R.font.dm_sans_bold, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold)
)

val InstaArchiveTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.64).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.56).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.22).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        letterSpacing = 0.13.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

val InstaArchiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object InstaArchiveTheme {
    val colors: InstaArchiveColors
        @Composable
        @ReadOnlyComposable
        get() = LocalInstaArchiveColors.current
}

/** Strict monochrome theme with NO dynamic color and NO Material purple. */
@Composable
fun InstaArchiveTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.BLACK -> true
        ThemeMode.WHITE -> false
    }
    val palette = if (isDark) DarkInstaArchiveColors else LightInstaArchiveColors
    val m3Scheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.primary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryContainer,
            onSecondaryContainer = palette.onPrimaryContainer,
            background = palette.bg,
            onBackground = palette.onSurface,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceHigh,
            onSurfaceVariant = palette.onSurfaceVariant,
            surfaceContainerLowest = palette.bg,
            surfaceContainerLow = palette.surface,
            surfaceContainer = palette.surface,
            surfaceContainerHigh = palette.surfaceHigh,
            surfaceContainerHighest = palette.surfaceHighest,
            outline = palette.outline,
            outlineVariant = palette.outlineVariant,
            error = palette.error,
            errorContainer = palette.errorContainer,
            onError = palette.onPrimary,
            onErrorContainer = palette.onSurface
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.primary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.primaryContainer,
            onSecondaryContainer = palette.onPrimaryContainer,
            background = palette.bg,
            onBackground = palette.onSurface,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceHigh,
            onSurfaceVariant = palette.onSurfaceVariant,
            surfaceContainerLowest = palette.surface,
            surfaceContainerLow = palette.bg,
            surfaceContainer = palette.surface,
            surfaceContainerHigh = palette.surfaceHigh,
            surfaceContainerHighest = palette.surfaceHighest,
            outline = palette.outline,
            outlineVariant = palette.outlineVariant,
            error = palette.error,
            errorContainer = palette.errorContainer,
            onError = palette.onPrimary,
            onErrorContainer = palette.onSurface
        )
    }

    CompositionLocalProvider(LocalInstaArchiveColors provides palette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = InstaArchiveTypography,
            shapes = InstaArchiveShapes,
            content = content
        )
    }
}
