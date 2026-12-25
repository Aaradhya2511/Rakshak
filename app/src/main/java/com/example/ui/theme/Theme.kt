package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RakshakDarkColorScheme = darkColorScheme(
    primary = RescueOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B1812),
    onPrimaryContainer = Color(0xFFFFDBD1),
    secondary = TacticalAmber,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = Color(0xFF3A2E05),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = EmeraldReady,
    onTertiary = Color(0xFF002114),
    tertiaryContainer = Color(0xFF083826),
    onTertiaryContainer = Color(0xFF6EE7B7),
    error = RescueCrimson,
    onError = Color.White,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = TacticalBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RakshakDarkColorScheme,
        typography = Typography,
        content = content
    )
}
