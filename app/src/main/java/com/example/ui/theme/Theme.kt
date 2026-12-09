package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.ThemeAccent

val LocalJoshColors = staticCompositionLocalOf { buildExtendedColors(ThemeAccent.MLM_PRIDE) }

@Composable
fun JoshMusicTheme(
    accent: ThemeAccent = ThemeAccent.MLM_PRIDE,
    content: @Composable () -> Unit,
) {
    val extended = buildExtendedColors(accent)
    val colorScheme = darkColorScheme(
        primary = extended.primaryAccent,
        onPrimary = ObsidianBg,
        primaryContainer = extended.miniPlayerBg,
        onPrimaryContainer = TextPrimary,
        secondary = extended.secondaryAccent,
        onSecondary = TextPrimary,
        secondaryContainer = ObsidianSurfaceElevated,
        onSecondaryContainer = TextPrimary,
        tertiary = MlmSkyBlue,
        onTertiary = ObsidianBg,
        background = ObsidianBg,
        onBackground = TextPrimary,
        surface = ObsidianSurface,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianSurfaceElevated,
        onSurfaceVariant = TextSecondary,
        outline = Color(0x339BA8BE),
        outlineVariant = ObsidianBorder,
    )

    CompositionLocalProvider(LocalJoshColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
