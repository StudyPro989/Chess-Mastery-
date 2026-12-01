package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AcademyDarkColorScheme = darkColorScheme(
    primary = MetallicGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = MutedGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedGraphite,
    onSecondaryContainer = IvoryText,
    tertiary = EvalBest,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = CharcoalSlate,
    onSurface = IvoryText,
    surfaceVariant = ElevatedGraphite,
    onSurfaceVariant = WarmGrey,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalSlate,
    surfaceContainer = ElevatedGraphite,
    surfaceContainerHigh = SoftGraphite,
    outline = HairlineBorder,
    outlineVariant = ColorTokens.SubtleGoldBorder,
    error = EvalBlunder,
    onError = IvoryText
)

object ColorTokens {
    val SubtleGoldBorder = MetallicGold.copy(alpha = 0.28f)
    val SoftGoldGlow = MetallicGold.copy(alpha = 0.12f)
}

val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ChessMasteryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AcademyDarkColorScheme,
        typography = Typography,
        shapes = AcademyShapes,
        content = content
    )
}
