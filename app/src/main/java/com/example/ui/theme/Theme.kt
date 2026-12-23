package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppFontOption

private val AvenoteLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlueTint,
    onPrimaryContainer = BrandBlueDeep,
    secondary = SoftMintAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftMintContainer,
    onSecondaryContainer = SoftMintOnContainer,
    tertiary = NavyInk,
    onTertiary = Color.White,
    tertiaryContainer = SoftBlueTint,
    onTertiaryContainer = NavyInk,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkSecondary,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = SoftRoseError,
    onError = Color.White,
    errorContainer = SoftRoseContainer,
    onErrorContainer = Color(0xFF961D29),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = Color(0xFFEEF2F8),
    surfaceContainerHigh = Color(0xFFE5EAF3),
    surfaceContainerHighest = Color(0xFFDBE2EE)
)

private val AvenoteDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF0A2E25),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkSecondaryOnContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF0E2540),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkTertiaryOnContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = Color(0xFF47161F),
    errorContainer = DarkErrorContainer,
    onErrorContainer = Color(0xFFFFD0D6),
    surfaceContainerLowest = Color(0xFF10141E),
    surfaceContainerLow = Color(0xFF171D2B),
    surfaceContainer = Color(0xFF1F2738),
    surfaceContainerHigh = Color(0xFF283146),
    surfaceContainerHighest = Color(0xFF323D55)
)

private val AvenoteShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun AvenoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appFont: AppFontOption = AppFontOption.PLAYFUL_CLEAN,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AvenoteDarkColorScheme else AvenoteLightColorScheme
    val typography = remember(appFont) { buildAvenoteTypography(appFont) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AvenoteShapes,
        content = content
    )
}
