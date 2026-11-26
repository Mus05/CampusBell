package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    LIQUID_GLASS,
    LIQUID_GLASS_2
}

val LocalIsLiquidGlass = staticCompositionLocalOf { false }
val LocalIsLiquidGlass2 = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val CampusLightColorScheme = lightColorScheme(
    primary = OxfordNavy,
    onPrimary = Color.White,
    primaryContainer = OxfordNavyContainer,
    onPrimaryContainer = OnOxfordNavyContainer,
    secondary = VarsityTerracotta,
    onSecondary = Color.White,
    secondaryContainer = VarsityTerracottaContainer,
    onSecondaryContainer = OnVarsityTerracottaContainer,
    tertiary = SageLibrary,
    onTertiary = Color.White,
    tertiaryContainer = SageLibraryContainer,
    onTertiaryContainer = OnSageLibraryContainer,
    background = WarmIvoryBackground,
    onBackground = InkCharcoal,
    surface = CrispPaperSurface,
    onSurface = InkCharcoal,
    surfaceVariant = SoftLinenContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = CrispPaperSurface,
    surfaceContainerLow = ElevatedPaperContainer,
    surfaceContainer = SoftLinenContainer,
    surfaceContainerHigh = Color(0xFFE7E3D8),
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val CampusDarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = Color(0xFF0A1D33),
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = Color(0xFFD6E4F5),
    secondary = NightSecondary,
    onSecondary = Color(0xFF3E1206),
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = Color(0xFFFCE3DA),
    tertiary = NightTertiary,
    onTertiary = Color(0xFF0A2E1E),
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = Color(0xFFD6EFE3),
    background = NightChalkBackground,
    onBackground = ChalkWhite,
    surface = NightSurface,
    onSurface = ChalkWhite,
    surfaceVariant = NightSurfaceContainer,
    onSurfaceVariant = ChalkMuted,
    surfaceContainerLowest = NightChalkBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

// Liquid Glass 1.0 (2026 Optimized): Luminous frosted crystal palette with WCAG AA/AAA ink contrast
// and crisp translucent slate borders so text, dialogs, inputs, and chips remain razor-sharp.
private val CampusLiquidGlassColorScheme = lightColorScheme(
    primary = Color(0xFF0D3E7E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = Color(0xFF061E3E),
    secondary = Color(0xFFD94F2E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE1D6),
    onSecondaryContainer = Color(0xFF4B1406),
    tertiary = Color(0xFF146850),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD0F3E7),
    onTertiaryContainer = Color(0xFF062A1F),
    background = Color(0xFFEAF2FC),
    onBackground = Color(0xFF091322),
    surface = Color(0xF5F6FAFF),
    onSurface = Color(0xFF091322),
    surfaceVariant = Color(0xE0E5EFFB),
    onSurfaceVariant = Color(0xFF243750),
    surfaceContainerLowest = Color(0xFAFFFFFF),
    surfaceContainerLow = Color(0xE0EFF6FF),
    surfaceContainer = Color(0xEAE6F0FC),
    surfaceContainerHigh = Color(0xF5EBF3FE),
    outline = Color(0xFF6480A3),
    outlineVariant = Color(0xFF9EB5D1),
    error = Color(0xFFC62828),
    onError = Color.White
)

// Liquid Glass 2.0 (2026 Optimized): Pitch-black OLED canvas (#000000) with pure-white primary text,
// high-clarity silver secondary copy, and visible frosted outlines for inputs, chips, and sheets.
private val CampusLiquidGlass2ColorScheme = darkColorScheme(
    primary = Color(0xFF8EC5FF),
    onPrimary = Color(0xFF061526),
    primaryContainer = Color(0xFF1D314D),
    onPrimaryContainer = Color(0xFFEBF4FF),
    secondary = Color(0xFFFF8666),
    onSecondary = Color(0xFF210903),
    secondaryContainer = Color(0xFF3E1D15),
    onSecondaryContainer = Color(0xFFFFE6DE),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF04241E),
    tertiaryContainer = Color(0xFF13332E),
    onTertiaryContainer = Color(0xFFD9FFF7),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF141418),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1D1D24),
    onSurfaceVariant = Color(0xFFB8B8C6),
    surfaceContainerLowest = Color(0xFF0A0A0D),
    surfaceContainerLow = Color(0xFF18181F),
    surfaceContainer = Color(0xFF1D1D25),
    surfaceContainerHigh = Color(0xFF252530),
    outline = Color(0x70FFFFFF),
    outlineVariant = Color(0x30FFFFFF),
    error = Color(0xFFFF7575),
    onError = Color(0xFF2C0404)
)

val CampusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CampusBellTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isLiquidGlass = themeMode == AppThemeMode.LIQUID_GLASS
    val isLiquidGlass2 = themeMode == AppThemeMode.LIQUID_GLASS_2
    val isDark = when (themeMode) {
        AppThemeMode.DARK, AppThemeMode.LIQUID_GLASS_2 -> true
        AppThemeMode.LIGHT, AppThemeMode.LIQUID_GLASS -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = when (themeMode) {
        AppThemeMode.SYSTEM -> if (systemDark) CampusDarkColorScheme else CampusLightColorScheme
        AppThemeMode.LIGHT -> CampusLightColorScheme
        AppThemeMode.DARK -> CampusDarkColorScheme
        AppThemeMode.LIQUID_GLASS -> CampusLiquidGlassColorScheme
        AppThemeMode.LIQUID_GLASS_2 -> CampusLiquidGlass2ColorScheme
    }

    CompositionLocalProvider(
        LocalIsLiquidGlass provides isLiquidGlass,
        LocalIsLiquidGlass2 provides isLiquidGlass2,
        LocalIsDarkTheme provides isDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = CampusShapes,
            content = content
        )
    }
}
