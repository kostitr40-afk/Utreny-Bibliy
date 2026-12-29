package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.prefs.ThemeMode

data class SacredNeonTokens(
    val isDark: Boolean,
    val isFlat: Boolean = false,
    val neonIntensity: Float,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val sacredGold: Color,
    val cardBorder: Color,
    val statusReady: Color
)

val LocalSacredNeon = staticCompositionLocalOf {
    SacredNeonTokens(
        isDark = true,
        isFlat = false,
        neonIntensity = 0.78f,
        glowPrimary = NeonPurplePrimary,
        glowSecondary = NeonOrchidSecondary,
        sacredGold = SacredGoldAccentDark,
        cardBorder = DarkOutline,
        statusReady = StatusReadyGreenDark
    )
}

private val MorningDarkColorScheme = darkColorScheme(
    primary = NeonPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = NeonGlowSoft,
    onPrimaryContainer = DarkTextPrimary,
    secondary = NeonOrchidSecondary,
    onSecondary = Color(0xFF1A052D),
    secondaryContainer = Color(0xFF311650),
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SacredGoldAccentDark,
    onTertiary = Color(0xFF291B00),
    background = AmoledBackground,
    onBackground = DarkTextPrimary,
    surface = AmoledSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = AmoledCard,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledSurface,
    surfaceContainer = AmoledCard,
    surfaceContainerHigh = AmoledCardElevated,
    surfaceContainerHighest = Color(0xFF35245E),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2E1E4E),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningLightColorScheme = lightColorScheme(
    primary = LightNeonPrimary,
    onPrimary = Color.White,
    primaryContainer = LightNeonContainer,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightNeonSecondary,
    onSecondary = Color.White,
    secondaryContainer = LavenderCardElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = SacredGoldAccentLight,
    onTertiary = Color.White,
    background = LavenderBackground,
    onBackground = LightTextPrimary,
    surface = LavenderSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LavenderCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LavenderCard,
    surfaceContainerLow = LavenderSurface,
    surfaceContainer = LavenderCard,
    surfaceContainerHigh = LavenderCardElevated,
    surfaceContainerHighest = Color(0xFFE5D4FF),
    outline = LightOutline,
    outlineVariant = Color(0xFFE6D9FA),
    error = Color(0xFFB3264E),
    onError = Color.White
)

private val MorningFlatLightColorScheme = lightColorScheme(
    primary = Color(0xFF6B3FA0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE6F7),
    onPrimaryContainer = LightTextPrimary,
    secondary = Color(0xFF8B5CC2),
    onSecondary = Color.White,
    secondaryContainer = FlatPaperCardElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = SacredGoldAccentLight,
    onTertiary = Color.White,
    background = FlatPaperBackground,
    onBackground = LightTextPrimary,
    surface = FlatPaperSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = FlatPaperCard,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = FlatPaperCard,
    surfaceContainerLow = FlatPaperSurface,
    surfaceContainer = FlatPaperCard,
    surfaceContainerHigh = FlatPaperCardElevated,
    surfaceContainerHighest = Color(0xFFE6DEEE),
    outline = FlatPaperOutline,
    outlineVariant = Color(0xFFECE6F2),
    error = Color(0xFFB3264E),
    onError = Color.White
)

private val MorningShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MorningBibleTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    neonIntensity: Float = 0.78f,
    content: @Composable () -> Unit
) {
    // SYSTEM is intentionally a calm flat light theme, distinct from 3D LIGHT and 3D DARK
    val isDark = themeMode == ThemeMode.DARK
    val isFlat = themeMode == ThemeMode.SYSTEM

    val colorScheme = when (themeMode) {
        ThemeMode.SYSTEM -> MorningFlatLightColorScheme
        ThemeMode.DARK -> MorningDarkColorScheme
        ThemeMode.LIGHT -> MorningLightColorScheme
    }
    val clampedNeon = if (isFlat) (neonIntensity * 0.35f).coerceIn(0f, 1f) else neonIntensity.coerceIn(0f, 1f)

    val sacredTokens = SacredNeonTokens(
        isDark = isDark,
        isFlat = isFlat,
        neonIntensity = clampedNeon,
        glowPrimary = (if (isDark) NeonPurplePrimary else if (isFlat) Color(0xFF6B3FA0) else LightNeonPrimary)
            .copy(alpha = if (isFlat) 0.14f else 0.18f + 0.65f * clampedNeon),
        glowSecondary = (if (isDark) NeonOrchidSecondary else if (isFlat) Color(0xFF8B5CC2) else LightNeonSecondary)
            .copy(alpha = if (isFlat) 0.12f else 0.12f + 0.5f * clampedNeon),
        sacredGold = if (isDark) SacredGoldAccentDark else SacredGoldAccentLight,
        cardBorder = when {
            isFlat -> FlatPaperOutline
            isDark -> NeonPurplePrimary.copy(alpha = 0.18f + 0.38f * clampedNeon)
            else -> LightNeonPrimary.copy(alpha = 0.12f + 0.24f * clampedNeon)
        },
        statusReady = if (isDark) StatusReadyGreenDark else StatusReadyGreenLight
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalSacredNeon provides sacredTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MorningBibleTypography,
            shapes = MorningShapes,
            content = content
        )
    }
}
