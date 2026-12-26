package eu.darken.capod.common.theming

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * BentoPods design foundation.
 * Carefold direction (mockups v4, approved 26 Dec 2026): pale gradient
 * background, oversized bento cards with uniform corner radius, lime-mint
 * hero, periwinkle/teal cards, white pill chips, huge typography.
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

object Carefold {
    val Ink = Color(0xFF14201A)
    val InkSecondary = Color(0xFF5A6B60)
    val Lime = Color(0xFFC8F542)
    val Mint = Color(0xFF7ED3A6)
    val Periwinkle = Color(0xFF8B9CF9)
    val Teal = Color(0xFF1F7A72)
    val BgTop = Color(0xFFEFF7E4)
    val BgBottom = Color(0xFFE4EEFA)
    val DarkBgTop = Color(0xFF101A14)
    val DarkBgBottom = Color(0xFF101623)
    val DarkCard = Color(0xFF1E2A22)
    val DarkPeriwinkle = Color(0xFF3D4A8F)
    val DarkTeal = Color(0xFF14524C)
    val HeroGradient = Brush.linearGradient(listOf(Lime, Mint))
    val BackgroundGradient = Brush.verticalGradient(listOf(BgTop, BgBottom))
    val DarkBackgroundGradient = Brush.verticalGradient(listOf(DarkBgTop, DarkBgBottom))
    /** Uniform radius on all four corners, per Mohamed's v4 feedback. */
    val CardRadius = 38.dp
    val SheetRadius = 44.dp
}

val BentoShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(38.dp),
    extraLarge = RoundedCornerShape(44.dp),
)

fun bentoLightColorScheme(): ColorScheme = lightColorScheme(
    primary = Carefold.Teal,
    onPrimary = Color.White,
    primaryContainer = Carefold.Lime,
    onPrimaryContainer = BentoPalette.TextPrimary,
    secondary = Carefold.Periwinkle,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E8FE),
    onSecondaryContainer = BentoPalette.TextPrimary,
    tertiary = Carefold.Mint,
    onTertiary = Color.White,
    error = BentoPalette.Red,
    onError = Color.White,
    background = Carefold.BgTop,
    onBackground = Carefold.Ink,
    surface = BentoPalette.Surface,
    onSurface = Carefold.Ink,
    surfaceVariant = Color(0xFFF2F7EC),
    onSurfaceVariant = Carefold.InkSecondary,
    outline = BentoPalette.Hairline,
    outlineVariant = BentoPalette.Hairline,
    surfaceContainerLowest = BentoPalette.Surface,
    surfaceContainerLow = BentoPalette.Surface,
    surfaceContainer = BentoPalette.Surface,
    surfaceContainerHigh = BentoPalette.Background,
    surfaceContainerHighest = BentoPalette.Hairline,
)

fun bentoDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = Carefold.Lime,
    onPrimary = Carefold.Ink,
    primaryContainer = Carefold.DarkTeal,
    onPrimaryContainer = BentoPalette.DarkTextPrimary,
    secondary = Carefold.Periwinkle,
    onSecondary = Color.White,
    secondaryContainer = Carefold.DarkPeriwinkle,
    onSecondaryContainer = BentoPalette.DarkTextPrimary,
    tertiary = Carefold.Mint,
    onTertiary = Color.White,
    error = Color(0xFFFF453A),
    onError = Color.White,
    background = Carefold.DarkBgTop,
    onBackground = BentoPalette.DarkTextPrimary,
    surface = Carefold.DarkCard,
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
