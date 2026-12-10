package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.model.CustomThemeSpec
import com.example.data.model.LgbtFlag
import com.example.data.model.ThemeAccent
import com.example.data.model.ThemePreferences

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
    val backgroundColor: Color,
    val textColor: Color,
    val buttonColor: Color,
    val iconColor: Color,
    val barColor: Color,
    val cardColor: Color,
    val progressColor: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val textMuted: Color,
    val lgbtFlag: LgbtFlag,
    val prideBrush: Brush,
    val accentBrush: Brush,
)

fun buildExtendedColors(prefs: ThemePreferences): JoshExtendedColors {
    val custom: CustomThemeSpec? = prefs.customTheme
    val primary = if (custom != null) Color(custom.buttonHex) else Color(prefs.accent.primaryHex)
    val secondary = Color(prefs.accent.secondaryHex)
    val mini = if (custom != null) Color(custom.barHex) else Color(prefs.accent.miniPlayerHex)

    val bg = if (custom != null) Color(custom.backgroundHex) else ObsidianBg
    val txt = if (custom != null) Color(custom.textHex) else TextPrimary
    val btn = if (custom != null) Color(custom.buttonHex) else primary
    val icon = if (custom != null) Color(custom.iconHex) else primary
    val bar = if (custom != null) Color(custom.barHex) else ObsidianSurface
    val card = if (custom != null) Color(custom.cardHex) else ObsidianCardGlass
    val progress = if (custom != null) Color(custom.progressHex) else primary

    val flagColors = if (prefs.lgbtFlag != LgbtFlag.HIDDEN && prefs.lgbtFlag.stripeHexes.isNotEmpty()) {
        prefs.lgbtFlag.stripeHexes.map { Color(it) }
    } else {
        MlmPrideAccentColors
    }

    val brushColors = if (custom != null) {
        listOf(bar, btn)
    } else if (prefs.accent == ThemeAccent.MLM_PRIDE) {
        listOf(MlmDarkTeal, MlmEmerald, MlmSkyBlue, MlmIndigo)
    } else {
        listOf(mini, primary, secondary)
    }

    return JoshExtendedColors(
        accent = prefs.accent,
        primaryAccent = primary,
        secondaryAccent = secondary,
        miniPlayerBg = mini,
        backgroundColor = bg,
        textColor = txt,
        buttonColor = btn,
        iconColor = icon,
        barColor = bar,
        cardColor = card,
        progressColor = progress,
        glassSurface = card,
        glassBorder = ObsidianBorder,
        textMuted = txt.copy(alpha = 0.68f),
        lgbtFlag = prefs.lgbtFlag,
        prideBrush = Brush.horizontalGradient(flagColors),
        accentBrush = Brush.horizontalGradient(brushColors),
    )
}
