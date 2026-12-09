package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.model.ThemeAccent

// MLM Pride Flag (gayflagblog 2018-2019 7-stripe palette)
val MlmDarkTeal = Color(0xFF078D70)
val MlmEmerald = Color(0xFF26CEAA)
val MlmMint = Color(0xFF98E8C1)
val MlmWhite = Color(0xFFFFFFFF)
val MlmSkyBlue = Color(0xFF7BADE2)
val MlmIndigo = Color(0xFF5049CC)
val MlmDeepViolet = Color(0xFF3D1A78)

// Dark Luxury Obsidian Palette
val ObsidianBg = Color(0xFF080B12)
val ObsidianSurface = Color(0xFF101622)
val ObsidianSurfaceElevated = Color(0xFF172030)
val ObsidianCardGlass = Color(0xCC151E2D)
val ObsidianBorder = Color(0x24FFFFFF)
val TextPrimary = Color(0xFFF6F8FC)
val TextSecondary = Color(0xFF9BA8BE)
val TextMuted = Color(0xFF6B7890)

// Classic Luxury Gold Reference Tokens
val LuxuryGoldPrimary = Color(0xFFD49A42)
val LuxuryGoldMini = Color(0xFFC88A36)

val MlmPrideFlagColors = listOf(
    MlmDarkTeal,
    MlmEmerald,
    MlmMint,
    MlmWhite,
    MlmSkyBlue,
    MlmIndigo,
    MlmDeepViolet,
)

val MlmPrideAccentColors = listOf(
    MlmDarkTeal,
    MlmEmerald,
    MlmSkyBlue,
    MlmIndigo,
    MlmDeepViolet,
)

@Immutable
data class JoshExtendedColors(
    val accent: ThemeAccent,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val miniPlayerBg: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val textMuted: Color,
    val prideBrush: Brush,
    val accentBrush: Brush,
)

fun buildExtendedColors(accent: ThemeAccent): JoshExtendedColors {
    val primary = Color(accent.primaryHex)
    val secondary = Color(accent.secondaryHex)
    val mini = Color(accent.miniPlayerHex)
    val brushColors = if (accent == ThemeAccent.MLM_PRIDE) {
        listOf(MlmDarkTeal, MlmEmerald, MlmSkyBlue, MlmIndigo)
    } else {
        listOf(mini, primary, secondary)
    }
    return JoshExtendedColors(
        accent = accent,
        primaryAccent = primary,
        secondaryAccent = secondary,
        miniPlayerBg = mini,
        glassSurface = ObsidianCardGlass,
        glassBorder = ObsidianBorder,
        textMuted = TextSecondary,
        prideBrush = Brush.horizontalGradient(MlmPrideAccentColors),
        accentBrush = Brush.horizontalGradient(brushColors),
    )
}
