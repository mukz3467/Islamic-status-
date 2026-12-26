package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorText = androidx.compose.ui.graphics.Color(0xFFFFDAD6)

private val NoorDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianNight,
    primaryContainer = GoldContainer,
    onPrimaryContainer = SoftGold,
    secondary = RichTealAccent,
    onSecondary = IvoryText,
    secondaryContainer = EmeraldSurfaceElevated,
    onSecondaryContainer = IvoryText,
    tertiary = AntiqueGold,
    onTertiary = ObsidianNight,
    tertiaryContainer = GoldContainerSubtle,
    onTertiaryContainer = SoftGold,
    background = ObsidianNight,
    onBackground = IvoryText,
    surface = DeepEmeraldBlack,
    onSurface = IvoryText,
    surfaceVariant = EmeraldSurface,
    onSurfaceVariant = SageMuted,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = DeepEmeraldBlack,
    surfaceContainer = EmeraldSurface,
    surfaceContainerHigh = EmeraldSurfaceElevated,
    surfaceContainerHighest = EmeraldSurfaceHighest,
    outline = EmeraldBorder,
    outlineVariant = EmeraldSurfaceElevated,
    error = ErrorCoral,
    onError = ObsidianNight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ColorErrorText
)

val NoorShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NoorVideoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoorDarkColorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
