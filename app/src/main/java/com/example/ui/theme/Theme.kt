package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF2B395C)

private val HorizonDarkColorScheme = darkColorScheme(
    primary = SunriseCoral,
    onPrimary = ObsidianBg,
    primaryContainer = SunriseCoralDark,
    onPrimaryContainer = SunriseCoralSoft,
    secondary = SkyCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = SkyCyanDark,
    onSecondaryContainer = SkyCyan,
    tertiary = HorizonMint,
    onTertiary = ObsidianBg,
    tertiaryContainer = HorizonMintDark,
    onTertiaryContainer = HorizonMint,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianBg,
    onSurface = TextPrimary,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = TerminalBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceHigh,
    surfaceContainerHigh = MidnightSurfaceHighest,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineVariant,
    error = CriticalCrimson,
    onError = ObsidianBg,
    errorContainer = CriticalCrimsonDark,
    onErrorContainer = CriticalCrimson,
)

val HorizonShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HorizonOSTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HorizonDarkColorScheme,
        typography = HorizonTypography,
        shapes = HorizonShapes,
        content = content,
    )
}
