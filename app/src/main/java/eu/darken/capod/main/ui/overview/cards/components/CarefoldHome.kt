package eu.darken.capod.main.ui.overview.cards.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.darken.capod.common.theming.Carefold
import kotlin.math.cos
import kotlin.math.sin

/** Uniform Carefold bento-card shape (38dp on every corner, mockups v4). */
val CarefoldCardShape = RoundedCornerShape(Carefold.CardRadius)

/**
 * Dark follows the theme the app actually resolved (in-app override included), not just the
 * system setting: the Carefold light background is pale, the dark one is near-black.
 */
@Composable
fun carefoldDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun carefoldBackgroundBrush(): Brush =
    if (carefoldDark()) Carefold.DarkBackgroundGradient else Carefold.BackgroundGradient

/** White bento card in light mode, deep-green card in dark mode. */
@Composable
fun carefoldCardColor(): Color =
    if (carefoldDark()) Carefold.DarkCard else Color.White

@Composable
fun carefoldPeriwinkle(): Color =
    if (carefoldDark()) Carefold.DarkPeriwinkle else Carefold.Periwinkle

@Composable
fun carefoldTeal(): Color =
    if (carefoldDark()) Carefold.DarkTeal else Carefold.Teal

/** Lime→mint hero; deepened in dark mode so white illustrations/text stay readable. */
@Composable
fun carefoldHeroBrush(): Brush =
    if (carefoldDark()) {
        Brush.linearGradient(listOf(Color(0xFF303034), Carefold.DarkCard))
    } else {
        Carefold.HeroGradient
    }

/** Circular white (dark: deep-green) icon button, per mockups v4. */
@Composable
fun CarefoldCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = carefoldCardColor(),
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier.size(46.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * Tick-ring gauge (mockups v4): short radial ticks around a circle, lit up to [progress]
 * (0f..1f, null/unknown = track only). [content] sits in the middle.
 */
@Composable
fun TickRingGauge(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    activeColor: Color = Carefold.Mint,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    tickCount: Int = 40,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outer = this.size.minDimension / 2f
            val tickLength = outer * 0.16f
            val inner = outer - tickLength
            val stroke = (this.size.minDimension * 0.045f).coerceAtLeast(2f)
            val lit = progress?.coerceIn(0f, 1f)
            for (i in 0 until tickCount) {
                val fraction = i.toFloat() / tickCount
                val angle = Math.toRadians(-90.0 + fraction * 360.0)
                val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(
                    color = if (lit != null && fraction < lit) activeColor else trackColor,
                    start = center + dir * inner,
                    end = center + dir * outer,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
        content()
    }
}
