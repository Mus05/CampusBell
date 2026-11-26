package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Campus Editorial Light Palette (Warm Architectural Ivory & Oxford Ink)
val OxfordNavy = Color(0xFF1E3A5F)
val OxfordNavyDark = Color(0xFF132640)
val OxfordNavyContainer = Color(0xFFD6E4F5)
val OnOxfordNavyContainer = Color(0xFF0E223A)

val VarsityTerracotta = Color(0xFFD95D39)
val VarsityTerracottaContainer = Color(0xFFFCE3DA)
val OnVarsityTerracottaContainer = Color(0xFF471608)

val SageLibrary = Color(0xFF2D6A4F)
val SageLibraryContainer = Color(0xFFD6EFE3)
val OnSageLibraryContainer = Color(0xFF0A2E1E)

val WarmIvoryBackground = Color(0xFFF7F5F0)
val CrispPaperSurface = Color(0xFFFFFFFF)
val SoftLinenContainer = Color(0xFFEEECE4)
val ElevatedPaperContainer = Color(0xFFF3F0E8)
val InkCharcoal = Color(0xFF171C26)
val InkMuted = Color(0xFF535E70)
val PaperOutline = Color(0xFFD9D3C7)
val PaperOutlineVariant = Color(0xFFE7E2D8)

// Campus Late-Night Study Dark Palette (Slate Chalkboard & Warm Chalk)
val NightChalkBackground = Color(0xFF11151C)
val NightSurface = Color(0xFF1A202B)
val NightSurfaceContainer = Color(0xFF222A38)
val NightSurfaceHigh = Color(0xFF2B3546)
val NightPrimary = Color(0xFF8BB7ED)
val NightPrimaryContainer = Color(0xFF1E3A5F)
val NightSecondary = Color(0xFFF39377)
val NightSecondaryContainer = Color(0xFF5E2312)
val NightTertiary = Color(0xFF72C9A0)
val NightTertiaryContainer = Color(0xFF194533)
val ChalkWhite = Color(0xFFF2EFE9)
val ChalkMuted = Color(0xFFA4AFBF)
val NightOutline = Color(0xFF394457)
val NightOutlineVariant = Color(0xFF2A3342)

data class CourseColorSwatch(
    val id: Int,
    val label: String,
    val accent: Color,
    val darkAccent: Color,
    val lightContainer: Color,
    val darkContainer: Color,
    val accentHexInt: Int
) {
    fun readableAccent(isDark: Boolean): Color = if (isDark) darkAccent else accent
}

val CourseSwatches = listOf(
    CourseColorSwatch(
        id = 0,
        label = "Oxford Cobalt",
        accent = Color(0xFF1E4C85),
        darkAccent = Color(0xFF8CC5FF),
        lightContainer = Color(0xFFE5EFFA),
        darkContainer = Color(0xFF1D314B),
        accentHexInt = 0xFF25548F.toInt()
    ),
    CourseColorSwatch(
        id = 1,
        label = "Terracotta",
        accent = Color(0xFFC94B27),
        darkAccent = Color(0xFFFF9A7B),
        lightContainer = Color(0xFFFCE9E3),
        darkContainer = Color(0xFF472318),
        accentHexInt = 0xFFD95D39.toInt()
    ),
    CourseColorSwatch(
        id = 2,
        label = "Sage Library",
        accent = Color(0xFF216045),
        darkAccent = Color(0xFF6EE7B7),
        lightContainer = Color(0xFFE4F3EC),
        darkContainer = Color(0xFF183629),
        accentHexInt = 0xFF2D6A4F.toInt()
    ),
    CourseColorSwatch(
        id = 3,
        label = "Ochre Gold",
        accent = Color(0xFF9C6311),
        darkAccent = Color(0xFFFCD34D),
        lightContainer = Color(0xFFFAF0DC),
        darkContainer = Color(0xFF3F2E13),
        accentHexInt = 0xFFB7791F.toInt()
    ),
    CourseColorSwatch(
        id = 4,
        label = "Academic Plum",
        accent = Color(0xFF5D3E7E),
        darkAccent = Color(0xFFCDB4FF),
        lightContainer = Color(0xFFF0EBF7),
        darkContainer = Color(0xFF2D213D),
        accentHexInt = 0xFF6B4C8C.toInt()
    ),
    CourseColorSwatch(
        id = 5,
        label = "Campus Teal",
        accent = Color(0xFF156969),
        darkAccent = Color(0xFF5EEAD4),
        lightContainer = Color(0xFFE2F3F3),
        darkContainer = Color(0xFF153636),
        accentHexInt = 0xFF1F7A7A.toInt()
    ),
    CourseColorSwatch(
        id = 6,
        label = "Brick Crimson",
        accent = Color(0xFFA82C3C),
        darkAccent = Color(0xFFFF94A3),
        lightContainer = Color(0xFFFBE7E9),
        darkContainer = Color(0xFF421A20),
        accentHexInt = 0xFFB83B4A.toInt()
    ),
    CourseColorSwatch(
        id = 7,
        label = "Slate Graphite",
        accent = Color(0xFF3B485A),
        darkAccent = Color(0xFFCBD5E1),
        lightContainer = Color(0xFFECEFF3),
        darkContainer = Color(0xFF262F3D),
        accentHexInt = 0xFF475569.toInt()
    )
)

fun swatchById(colorIndex: Int): CourseColorSwatch =
    CourseSwatches.getOrElse(colorIndex) { CourseSwatches.first() }
