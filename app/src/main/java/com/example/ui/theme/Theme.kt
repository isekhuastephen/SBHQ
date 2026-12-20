package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ScreenbukaColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = PureWhite,
    secondary = EmeraldGreen,
    onSecondary = MidnightVoid,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldBright,
    tertiary = SkyGlow,
    onTertiary = MidnightVoid,
    background = MidnightVoid,
    onBackground = PureWhite,
    surface = SapphireSurface,
    onSurface = PureWhite,
    surfaceVariant = SapphireElevated,
    onSurfaceVariant = IceMist,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = SapphireSurface,
    surfaceContainer = SapphireElevated,
    surfaceContainerHigh = SapphireHigh,
    surfaceContainerHighest = SapphireHighest,
    outline = SapphireOutline,
    outlineVariant = SapphireOutlineSubtle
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
