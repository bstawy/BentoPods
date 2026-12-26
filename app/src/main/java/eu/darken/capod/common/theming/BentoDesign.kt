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
 * Neutral grouped surfaces, blue controls and green battery indicators.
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
    val Ink = Color(0xFF1D1D1F)
    val InkSecondary = Color(0xFF636366)
    val Lime = Color(0xFF78B9FF)
    val Mint = Color(0xFF30D158)
    val Periwinkle = Color(0xFF005EBF)
    val Teal = Color(0xFF0064D2)
    val BgTop = Color(0xFFF2F2F7)
    val BgBottom = Color(0xFFF2F2F7)
    val DarkBgTop = Color(0xFF000000)
    val DarkBgBottom = Color(0xFF000000)
    val DarkCard = Color(0xFF1C1C1E)
    val DarkPeriwinkle = Color(0xFF293B58)
    val DarkTeal = Color(0xFF183558)
    val HeroGradient = Brush.linearGradient(listOf(Color.White, Color(0xFFE1ECFA)))
    val BackgroundGradient = Brush.verticalGradient(listOf(BgTop, BgBottom))
    val DarkBackgroundGradient = Brush.verticalGradient(listOf(DarkBgTop, DarkBgBottom))
    /** Uniform radius on all four corners, per Mohamed's v4 feedback. */
    val CardRadius = 22.dp
    val SheetRadius = 28.dp
}

val BentoShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(18.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

fun bentoLightColorScheme(): ColorScheme = lightColorScheme(
    primary = Carefold.Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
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
    surfaceVariant = Color(0xFFE9E9EF),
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
