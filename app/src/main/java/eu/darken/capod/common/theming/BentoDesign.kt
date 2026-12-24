package eu.darken.capod.common.theming

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * BentoPods design foundation (mockups v3, approved 24 Dec 2026).
 * Apple palette: premium, restrained, one blue and one green accent.
 */
object BentoPalette {
    val Background = Color(0xFFF5F5F7)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF1D1D1F)
    val TextSecondary = Color(0xFF86868B)
    val Blue = Color(0xFF0071E3)
    val Green = Color(0xFF30D158)
    val Hairline = Color(0xFFE8E8ED)
    val RingTrack = Color(0xFFE8E8ED)
    val Red = Color(0xFFFF3B30)
    val Orange = Color(0xFFFF9500)

    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkTextPrimary = Color(0xFFF5F5F7)
    val DarkTextSecondary = Color(0xFF98989F)
    val DarkHairline = Color(0xFF38383A)
    val DarkRingTrack = Color(0xFF2C2C2E)
}

val BentoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

fun bentoLightColorScheme(): ColorScheme = lightColorScheme(
    primary = BentoPalette.Blue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F1FC),
    onPrimaryContainer = BentoPalette.TextPrimary,
    secondary = BentoPalette.Green,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4F8EA),
    onSecondaryContainer = BentoPalette.TextPrimary,
    tertiary = BentoPalette.Blue,
    onTertiary = Color.White,
    error = BentoPalette.Red,
    onError = Color.White,
    background = BentoPalette.Background,
    onBackground = BentoPalette.TextPrimary,
    surface = BentoPalette.Surface,
    onSurface = BentoPalette.TextPrimary,
    surfaceVariant = BentoPalette.Background,
    onSurfaceVariant = BentoPalette.TextSecondary,
    outline = BentoPalette.Hairline,
    outlineVariant = BentoPalette.Hairline,
    surfaceContainerLowest = BentoPalette.Surface,
    surfaceContainerLow = BentoPalette.Surface,
    surfaceContainer = BentoPalette.Surface,
    surfaceContainerHigh = BentoPalette.Background,
    surfaceContainerHighest = BentoPalette.Hairline,
)

fun bentoDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2A4A),
    onPrimaryContainer = BentoPalette.DarkTextPrimary,
    secondary = BentoPalette.Green,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0E3319),
    onSecondaryContainer = BentoPalette.DarkTextPrimary,
    tertiary = Color(0xFF0A84FF),
    onTertiary = Color.White,
    error = Color(0xFFFF453A),
    onError = Color.White,
    background = BentoPalette.DarkBackground,
    onBackground = BentoPalette.DarkTextPrimary,
    surface = BentoPalette.DarkSurface,
    onSurface = BentoPalette.DarkTextPrimary,
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = BentoPalette.DarkTextSecondary,
    outline = BentoPalette.DarkHairline,
    outlineVariant = BentoPalette.DarkHairline,
    surfaceContainerLowest = BentoPalette.DarkBackground,
    surfaceContainerLow = BentoPalette.DarkSurface,
    surfaceContainer = BentoPalette.DarkSurface,
    surfaceContainerHigh = Color(0xFF2C2C2E),
    surfaceContainerHighest = BentoPalette.DarkHairline,
)
