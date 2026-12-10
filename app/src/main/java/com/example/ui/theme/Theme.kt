package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.ThemePreferences

val LocalJoshColors = staticCompositionLocalOf { buildExtendedColors(ThemePreferences()) }

@Composable
fun JoshMusicTheme(
    themePrefs: ThemePreferences = ThemePreferences(),
    content: @Composable () -> Unit,
) {
    val extended = buildExtendedColors(themePrefs)
    val colorScheme = darkColorScheme(
        primary = extended.buttonColor,
        onPrimary = extended.backgroundColor,
        primaryContainer = extended.miniPlayerBg,
        onPrimaryContainer = extended.textColor,
        secondary = extended.secondaryAccent,
        onSecondary = extended.textColor,
        secondaryContainer = extended.cardColor,
        onSecondaryContainer = extended.textColor,
        tertiary = extended.progressColor,
        onTertiary = extended.backgroundColor,
        background = extended.backgroundColor,
        onBackground = extended.textColor,
        surface = extended.barColor,
        onSurface = extended.textColor,
        surfaceVariant = extended.cardColor,
        onSurfaceVariant = extended.textMuted,
        outline = Color(0x339BA8BE),
        outlineVariant = extended.glassBorder,
    )

    CompositionLocalProvider(LocalJoshColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
