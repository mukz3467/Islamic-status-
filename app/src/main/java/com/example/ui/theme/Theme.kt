package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

private val ErrorContainerText = Color(0xFFFFD8DC)

private val DarkStudioScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color(0xFF061610),
    primaryContainer = EmeraldMuted,
    onPrimaryContainer = Color(0xFFB7EED8),
    secondary = ChampagneGold,
    onSecondary = StudioBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = SoftGold,
    tertiary = SoftGold,
    onTertiary = StudioBlack,
    background = StudioBlack,
    onBackground = TextPrimary,
    surface = StudioBg,
    onSurface = TextPrimary,
    surfaceVariant = StudioPanel,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioBlack,
    surfaceContainerLow = StudioBg,
    surfaceContainer = StudioPanel,
    surfaceContainerHigh = StudioPanelElevated,
    surfaceContainerHighest = StudioPanelHighest,
    outline = StudioDivider,
    outlineVariant = StudioPanelElevated,
    error = ErrorCoral,
    onError = StudioBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainerText
)

private val EmeraldNightScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color(0xFF061610),
    primaryContainer = EmeraldMuted,
    onPrimaryContainer = Color(0xFFB7EED8),
    secondary = ChampagneGold,
    onSecondary = EmeraldNightBg,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = SoftGold,
    background = EmeraldNightBg,
    onBackground = TextPrimary,
    surface = EmeraldNightBg,
    onSurface = TextPrimary,
    surfaceVariant = EmeraldNightPanel,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = EmeraldNightBg,
    surfaceContainerLow = EmeraldNightPanel,
    surfaceContainer = EmeraldNightPanel,
    surfaceContainerHigh = EmeraldNightElevated,
    surfaceContainerHighest = StudioPanelHighest,
    outline = EmeraldNightBorder,
    outlineVariant = EmeraldNightElevated,
    error = ErrorCoral,
    onError = EmeraldNightBg,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainerText
)

val NoorShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun NoorVideoTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_STUDIO,
    content: @Composable () -> Unit
) {
    val scheme = if (themeMode == AppThemeMode.EMERALD_NIGHT) EmeraldNightScheme else DarkStudioScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
