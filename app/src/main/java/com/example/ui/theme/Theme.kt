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
    val statusReady: Color,
    val cardGradTop: Color = Color(0xFF34235E),
    val cardGradMid: Color = Color(0xFF231744),
    val cardGradBot: Color = Color(0xFF160E2E),
    val cardBevelBottom: Color = Color(0xFF0C0618),
    val heroGradStart: Color = Color(0xFF311B5C),
    val heroGradMid: Color = Color(0xFF1D1138),
    val heroGradEnd: Color = Color(0xFF351366)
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

private val MorningDawnGoldColorScheme = darkColorScheme(
    primary = DawnPrimary,
    onPrimary = Color(0xFF1F1606),
    primaryContainer = DawnContainer,
    onPrimaryContainer = DawnTextPrimary,
    secondary = DawnSecondary,
    onSecondary = Color(0xFF221A0B),
    secondaryContainer = DawnCardElevated,
    onSecondaryContainer = DawnTextPrimary,
    tertiary = DawnGold,
    onTertiary = Color(0xFF261C08),
    background = DawnBackground,
    onBackground = DawnTextPrimary,
    surface = DawnSurface,
    onSurface = DawnTextPrimary,
    surfaceVariant = DawnCard,
    onSurfaceVariant = DawnTextSecondary,
    surfaceContainerLowest = DawnBackground,
    surfaceContainerLow = DawnSurface,
    surfaceContainer = DawnCard,
    surfaceContainerHigh = DawnCardElevated,
    surfaceContainerHighest = Color(0xFF3E342B),
    outline = DawnOutline,
    outlineVariant = Color(0xFF382F26),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningSapphireColorScheme = darkColorScheme(
    primary = SapphirePrimary,
    onPrimary = Color(0xFF07162A),
    primaryContainer = SapphireContainer,
    onPrimaryContainer = SapphireTextPrimary,
    secondary = SapphireSecondary,
    onSecondary = Color(0xFF081A31),
    secondaryContainer = SapphireCardElevated,
    onSecondaryContainer = SapphireTextPrimary,
    tertiary = SapphireGold,
    onTertiary = Color(0xFF251A04),
    background = SapphireBackground,
    onBackground = SapphireTextPrimary,
    surface = SapphireSurface,
    onSurface = SapphireTextPrimary,
    surfaceVariant = SapphireCard,
    onSurfaceVariant = SapphireTextSecondary,
    surfaceContainerLowest = SapphireBackground,
    surfaceContainerLow = SapphireSurface,
    surfaceContainer = SapphireCard,
    surfaceContainerHigh = SapphireCardElevated,
    surfaceContainerHighest = Color(0xFF294168),
    outline = SapphireOutline,
    outlineVariant = Color(0xFF203452),
    error = StatusErrorRose,
    onError = Color.White
)

private val MorningOliveColorScheme = darkColorScheme(
    primary = OlivePrimary,
    onPrimary = Color(0xFF0D1B10),
    primaryContainer = OliveContainer,
    onPrimaryContainer = OliveTextPrimary,
    secondary = OliveSecondary,
    onSecondary = Color(0xFF132014),
    secondaryContainer = OliveCardElevated,
    onSecondaryContainer = OliveTextPrimary,
    tertiary = OliveGold,
    onTertiary = Color(0xFF231A07),
    background = OliveBackground,
    onBackground = OliveTextPrimary,
    surface = OliveSurface,
    onSurface = OliveTextPrimary,
    surfaceVariant = OliveCard,
    onSurfaceVariant = OliveTextSecondary,
    surfaceContainerLowest = OliveBackground,
    surfaceContainerLow = OliveSurface,
    surfaceContainer = OliveCard,
    surfaceContainerHigh = OliveCardElevated,
    surfaceContainerHighest = Color(0xFF34473A),
    outline = OliveOutline,
    outlineVariant = Color(0xFF253529),
    error = StatusErrorRose,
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
    val isDark = themeMode != ThemeMode.LIGHT && themeMode != ThemeMode.SYSTEM
    val isFlat = themeMode == ThemeMode.SYSTEM

    val colorScheme = when (themeMode) {
        ThemeMode.SYSTEM -> MorningFlatLightColorScheme
        ThemeMode.DARK -> MorningDarkColorScheme
        ThemeMode.LIGHT -> MorningLightColorScheme
        ThemeMode.DAWN_GOLD -> MorningDawnGoldColorScheme
        ThemeMode.HEAVENLY_SAPPHIRE -> MorningSapphireColorScheme
        ThemeMode.OLIVE_GROVE -> MorningOliveColorScheme
    }
    val clampedNeon = if (isFlat) (neonIntensity * 0.35f).coerceIn(0f, 1f) else neonIntensity.coerceIn(0f, 1f)

    val sacredTokens = when (themeMode) {
        ThemeMode.DAWN_GOLD -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.65f).coerceIn(0f, 1f),
            glowPrimary = DawnPrimary.copy(alpha = 0.16f + 0.44f * clampedNeon),
            glowSecondary = DawnSecondary.copy(alpha = 0.12f + 0.36f * clampedNeon),
            sacredGold = DawnGold,
            cardBorder = DawnPrimary.copy(alpha = 0.18f + 0.28f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF332B23),
            cardGradMid = Color(0xFF26201B),
            cardGradBot = Color(0xFF1A1511),
            cardBevelBottom = Color(0xFF0E0B08),
            heroGradStart = Color(0xFF3B2E1E),
            heroGradMid = Color(0xFF241D17),
            heroGradEnd = Color(0xFF35281B)
        )
        ThemeMode.HEAVENLY_SAPPHIRE -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.72f).coerceIn(0f, 1f),
            glowPrimary = SapphirePrimary.copy(alpha = 0.16f + 0.48f * clampedNeon),
            glowSecondary = SapphireSecondary.copy(alpha = 0.12f + 0.38f * clampedNeon),
            sacredGold = SapphireGold,
            cardBorder = SapphirePrimary.copy(alpha = 0.18f + 0.30f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF203658),
            cardGradMid = Color(0xFF162640),
            cardGradBot = Color(0xFF0E192B),
            cardBevelBottom = Color(0xFF060D17),
            heroGradStart = Color(0xFF1D3B66),
            heroGradMid = Color(0xFF11213A),
            heroGradEnd = Color(0xFF1C3559)
        )
        ThemeMode.OLIVE_GROVE -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = (clampedNeon * 0.62f).coerceIn(0f, 1f),
            glowPrimary = OlivePrimary.copy(alpha = 0.16f + 0.42f * clampedNeon),
            glowSecondary = OliveSecondary.copy(alpha = 0.12f + 0.34f * clampedNeon),
            sacredGold = OliveGold,
            cardBorder = OlivePrimary.copy(alpha = 0.18f + 0.28f * clampedNeon),
            statusReady = StatusReadyGreenDark,
            cardGradTop = Color(0xFF2A3A2F),
            cardGradMid = Color(0xFF1F2B23),
            cardGradBot = Color(0xFF141D17),
            cardBevelBottom = Color(0xFF090E0A),
            heroGradStart = Color(0xFF2A4030),
            heroGradMid = Color(0xFF18241C),
            heroGradEnd = Color(0xFF25392B)
        )
        ThemeMode.LIGHT -> SacredNeonTokens(
            isDark = false,
            isFlat = false,
            neonIntensity = clampedNeon,
            glowPrimary = LightNeonPrimary.copy(alpha = 0.18f + 0.65f * clampedNeon),
            glowSecondary = LightNeonSecondary.copy(alpha = 0.12f + 0.5f * clampedNeon),
            sacredGold = SacredGoldAccentLight,
            cardBorder = LightNeonPrimary.copy(alpha = 0.12f + 0.24f * clampedNeon),
            statusReady = StatusReadyGreenLight,
            cardGradTop = Color(0xFFFFFFFF),
            cardGradMid = Color(0xFFFAF6FF),
            cardGradBot = Color(0xFFE9DCFB),
            cardBevelBottom = Color(0xFF9C7BCC),
            heroGradStart = Color(0xFFF3EAFF),
            heroGradMid = Color(0xFFFFFFFF),
            heroGradEnd = Color(0xFFE7D3FF)
        )
        ThemeMode.SYSTEM -> SacredNeonTokens(
            isDark = false,
            isFlat = true,
            neonIntensity = clampedNeon,
            glowPrimary = Color(0xFF6B3FA0).copy(alpha = 0.14f),
            glowSecondary = Color(0xFF8B5CC2).copy(alpha = 0.12f),
            sacredGold = SacredGoldAccentLight,
            cardBorder = FlatPaperOutline,
            statusReady = StatusReadyGreenLight
        )
        ThemeMode.DARK -> SacredNeonTokens(
            isDark = true,
            isFlat = false,
            neonIntensity = clampedNeon,
            glowPrimary = NeonPurplePrimary.copy(alpha = 0.18f + 0.65f * clampedNeon),
            glowSecondary = NeonOrchidSecondary.copy(alpha = 0.12f + 0.5f * clampedNeon),
            sacredGold = SacredGoldAccentDark,
            cardBorder = NeonPurplePrimary.copy(alpha = 0.18f + 0.38f * clampedNeon),
            statusReady = StatusReadyGreenDark
        )
    }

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

