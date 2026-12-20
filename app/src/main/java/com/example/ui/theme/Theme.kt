package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorHexSurfaceHigh = androidx.compose.ui.graphics.Color(0xFF20202C)
private val ColorHexSurfaceHighest = androidx.compose.ui.graphics.Color(0xFF2A2A3A)

private val ScreenbukaColorScheme = darkColorScheme(
    primary = ScreenbukaCrimson,
    onPrimary = Alabaster,
    primaryContainer = ScreenbukaCrimsonSoft,
    onPrimaryContainer = Alabaster,
    secondary = CinemaGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = CinemaGoldSoft,
    onSecondaryContainer = CinemaGold,
    tertiary = LiveEmerald,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = Alabaster,
    surface = ObsidianSurface,
    onSurface = Alabaster,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = SilverMist,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ColorHexSurfaceHigh,
    surfaceContainerHighest = ColorHexSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle
)

private val ScreenbukaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ScreenbukaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ScreenbukaColorScheme,
        typography = Typography,
        shapes = ScreenbukaShapes,
        content = content
    )
}
