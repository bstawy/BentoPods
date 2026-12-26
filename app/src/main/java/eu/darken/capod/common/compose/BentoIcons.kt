package eu.darken.capod.common.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * One consistent modern stroke icon set for BentoPods (mockups v3):
 * Lucide-style geometry, single 2dp stroke, round caps/joins, no fills.
 * Hand-authored vectors (no new dependency); swap for the Lucide library
 * later without changing call sites.
 */
private fun lucideIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = androidx.compose.ui.graphics.PathFillType.NonZero,
            pathBuilder = block,
        )
    }.build()

object BentoIcons {

    val Home: ImageVector by lazy {
        lucideIcon("bento-home") {
            moveTo(3f, 10.5f)
            lineTo(12f, 3f)
            lineTo(21f, 10.5f)
            moveTo(5f, 9.5f)
            lineTo(5f, 20f)
            curveTo(5f, 20.55f, 5.45f, 21f, 6f, 21f)
            lineTo(18f, 21f)
            curveTo(18.55f, 21f, 19f, 20.55f, 19f, 20f)
            lineTo(19f, 9.5f)
            moveTo(9.5f, 21f)
            lineTo(9.5f, 15f)
            lineTo(14.5f, 15f)
            lineTo(14.5f, 21f)
        }
    }

    val Headphones: ImageVector by lazy {
        lucideIcon("bento-headphones") {
            moveTo(4f, 15f)
            lineTo(4f, 13f)
            curveTo(4f, 8.58f, 7.58f, 5f, 12f, 5f)
            curveTo(16.42f, 5f, 20f, 8.58f, 20f, 13f)
            lineTo(20f, 15f)
            moveTo(4f, 13f)
            curveTo(2.9f, 13f, 2f, 13.9f, 2f, 15f)
            lineTo(2f, 17f)
            curveTo(2f, 18.1f, 2.9f, 19f, 4f, 19f)
            lineTo(6f, 19f)
            curveTo(6.55f, 19f, 7f, 18.55f, 7f, 18f)
            lineTo(7f, 14f)
            curveTo(7f, 13.45f, 6.55f, 13f, 6f, 13f)
            close()
            moveTo(20f, 13f)
            curveTo(21.1f, 13f, 22f, 13.9f, 22f, 15f)
            lineTo(22f, 17f)
            curveTo(22f, 18.1f, 21.1f, 19f, 20f, 19f)
            lineTo(18f, 19f)
            curveTo(17.45f, 19f, 17f, 18.55f, 17f, 18f)
            lineTo(17f, 14f)
            curveTo(17f, 13.45f, 17.45f, 13f, 18f, 13f)
            close()
        }
    }

    val LayoutGrid: ImageVector by lazy {
        lucideIcon("bento-layout-grid") {
            moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
            moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
            moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
            moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
        }
    }

    val SlidersHorizontal: ImageVector by lazy {
        lucideIcon("bento-sliders-horizontal") {
            moveTo(3f, 6f); lineTo(11f, 6f)
            moveTo(17f, 6f); lineTo(21f, 6f)
            moveTo(14f, 3.5f); lineTo(14f, 8.5f)
            moveTo(3f, 12f); lineTo(5f, 12f)
            moveTo(11f, 12f); lineTo(21f, 12f)
            moveTo(8f, 9.5f); lineTo(8f, 14.5f)
            moveTo(3f, 18f); lineTo(13f, 18f)
            moveTo(19f, 18f); lineTo(21f, 18f)
            moveTo(16f, 15.5f); lineTo(16f, 20.5f)
        }
    }

    val ChevronLeft: ImageVector by lazy {
        lucideIcon("bento-chevron-left") {
            moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        lucideIcon("bento-chevron-right") {
            moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
        }
    }

    val Bluetooth: ImageVector by lazy {
        lucideIcon("bento-bluetooth") {
            moveTo(7f, 7f)
            lineTo(17f, 17f)
            lineTo(12f, 22f)
            lineTo(12f, 2f)
            lineTo(17f, 7f)
            lineTo(7f, 17f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        lucideIcon("bento-chevron-down") {
            moveTo(5f, 9f); lineTo(12f, 16f); lineTo(19f, 9f)
        }
    }
}
