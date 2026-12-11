package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ShovelColorScheme = darkColorScheme(
    primary = AccentLime,
    onPrimary = OnAccentDark,
    primaryContainer = ObsidianElevated,
    onPrimaryContainer = TextPrimary,
    secondary = AccentEmerald,
    onSecondary = OnAccentDark,
    secondaryContainer = GlassSheetTop,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentPeach,
    onTertiary = OnAccentDark,
    background = ObsidianBase,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline,
    error = AccentDanger,
    onError = TextPrimary
)

@Composable
fun ShovelTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShovelColorScheme,
        typography = ShovelTypography,
        content = content
    )
}
