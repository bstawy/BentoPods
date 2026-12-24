package eu.darken.capod.main.ui.overview.cards.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import eu.darken.capod.common.theming.BentoPalette
import eu.darken.capod.pods.core.apple.ble.devices.DualApplePods.LidState

/** A glossy earbud (no silicone tip, AirPods 4 style). [scale] 1 ≈ 90px tall. */
fun DrawScope.drawBud(
    centerX: Float,
    topY: Float,
    scale: Float,
    mirrored: Boolean,
    alpha: Float = 1f,
    dark: Boolean = false,
) {
    translate(left = centerX, top = topY) {
        scale(scaleX = (if (mirrored) -1f else 1f) * scale, scaleY = scale, pivot = Offset.Zero) {
            val head = Path().apply {
                moveTo(-26f, 30f)
                cubicTo(-30f, 6f, -12f, -8f, 6f, -6f)
                cubicTo(24f, -4f, 32f, 10f, 28f, 26f)
                cubicTo(25f, 38f, 16f, 44f, 8f, 46f)
                lineTo(6f, 84f)
                cubicTo(5f, 92f, -4f, 92f, -5f, 84f)
                lineTo(-8f, 48f)
                cubicTo(-18f, 46f, -24f, 40f, -26f, 30f)
                close()
            }
            val brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha),
                    Color(0xFFDFDFE6).copy(alpha = alpha),
                ),
                start = Offset(-30f, -8f),
                end = Offset(30f, 92f),
            )
            drawPath(head, brush)
            drawPath(
                head,
                color = Color(0xFFC7C7CC).copy(alpha = 0.6f * alpha),
                style = Stroke(width = 1.6f),
            )
            // Speaker mesh hint
            drawOval(
                color = Color(0xFFAEAEB2).copy(alpha = 0.8f * alpha),
                topLeft = Offset(2f, 8f),
                size = Size(16f, 22f),
            )
            // Stem tip contact
            drawRoundRect(
                color = Color(0xFFC7C7CC).copy(alpha = alpha),
                topLeft = Offset(-5f, 80f),
                size = Size(11f, 7f),
                cornerRadius = CornerRadius(3f, 3f),
            )
        }
    }
}

/** Small bud/case glyph used inside the battery rings instead of text labels. */
@Composable
fun RingGlyph(kind: GlyphKind, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        when (kind) {
            GlyphKind.LEFT_BUD, GlyphKind.RIGHT_BUD -> drawBud(
                centerX = size.width / 2f,
                topY = size.height * 0.06f,
                scale = size.height / 108f,
                mirrored = kind == GlyphKind.RIGHT_BUD,
            )
            GlyphKind.CASE -> {
                val w = size.width * 0.86f
                val h = size.height * 0.72f
                val x = (size.width - w) / 2f
                val y = size.height * 0.16f
                val r = w * 0.24f
                val brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFDEDEE5)),
                    start = Offset(x, y),
                    end = Offset(x + w, y + h),
                )
                drawRoundRect(brush, Offset(x, y), Size(w, h), CornerRadius(r, r))
                drawRoundRect(
                    Color(0xFFC7C7CC).copy(alpha = 0.6f),
                    Offset(x, y), Size(w, h), CornerRadius(r, r),
                    style = Stroke(width = 1.4f),
                )
                drawLine(
                    Color(0xFFC7C7CC).copy(alpha = 0.7f),
                    Offset(x + 3f, y + h * 0.34f),
                    Offset(x + w - 3f, y + h * 0.34f),
                    strokeWidth = 1.4f,
                )
                drawCircle(BentoPalette.Green, radius = 2.6f, center = Offset(size.width / 2f, y + h * 0.62f))
            }
        }
    }
}

enum class GlyphKind { LEFT_BUD, RIGHT_BUD, CASE }
