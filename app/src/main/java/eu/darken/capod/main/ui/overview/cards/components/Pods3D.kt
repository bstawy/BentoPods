package eu.darken.capod.main.ui.overview.cards.components

import android.graphics.Paint
import android.util.Base64
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import eu.darken.capod.pods.core.apple.ble.devices.DualApplePods.LidState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Live 3D AirPods (Falah3D "AirPods 4", CC BY) animated by real device state:
 * the lid swings with the physical case, a bud lifts out when it leaves the
 * case / goes in-ear and returns when put back, charging tints the bud and
 * lights the case LED. The model itself is the state indicator.
 *
 * Geometry is embedded (see PodsModelData) and rendered with a small
 * painter's-algorithm renderer (backface culled, smooth normals, GPU
 * drawVertices) — no native 3D dependency, so it cannot destabilize the app.
 */
private class PodsModel {
    class Part(val verts: FloatArray, val normals: FloatArray, val faces: IntArray, val palette: ByteArray)

    val parts: List<Part> = run {
        val bytes = Base64.decode(PodsModelData.base64, Base64.DEFAULT)
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        PodsModelData.partNames.indices.map { pi ->
            buf.position(PodsModelData.partOffsets[pi])
            val nv = PodsModelData.partVerts[pi]
            val nf = PodsModelData.partFaces[pi]
            val verts = FloatArray(nv * 3)
            for (i in verts.indices) verts[i] = buf.short / 20000f
            val normals = FloatArray(nv * 3)
            for (i in normals.indices) normals[i] = buf.get() / 127f
            val faces = IntArray(nf * 3)
            val palette = ByteArray(nf)
            for (f in 0 until nf) {
                faces[f * 3] = buf.short.toInt() and 0xFFFF
                faces[f * 3 + 1] = buf.short.toInt() and 0xFFFF
                faces[f * 3 + 2] = buf.short.toInt() and 0xFFFF
                palette[f] = buf.get()
            }
            Part(verts, normals, faces, palette)
        }
    }
}

private val paletteRgb = arrayOf(
    floatArrayOf(0.97f, 0.97f, 0.98f), // glossy white shell
    floatArrayOf(0.80f, 0.81f, 0.84f), // silver
    floatArrayOf(0.32f, 0.32f, 0.35f), // mesh / interior
)

@Composable
fun Pods3DHero(
    lidState: LidState?,
    leftInEar: Boolean?,
    rightInEar: Boolean?,
    leftCharging: Boolean,
    rightCharging: Boolean,
    caseCharging: Boolean,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    val springSpec = spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow)
    val lidOpen by animateFloatAsState(
        targetValue = if (lidState == LidState.OPEN || lidState == LidState.NOT_IN_CASE) 1f else 0f,
        animationSpec = springSpec, label = "lidOpen",
    )
    val leftOut by animateFloatAsState(
        targetValue = if (leftInEar == true) 1f else 0f,
        animationSpec = springSpec, label = "leftOut",
    )
    val rightOut by animateFloatAsState(
        targetValue = if (rightInEar == true) 1f else 0f,
        animationSpec = springSpec, label = "rightOut",
    )
    val model = remember { PodsModel() }
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
    // Reused frame buffers (max visible tris after culling < total faces)
    val totalFaces = remember { PodsModelData.partFaces.sum() }
    val triVerts = remember { FloatArray(totalFaces * 6) }
    val triColors = remember { IntArray(totalFaces * 3) }
    val order = remember { IntArray(totalFaces) }
    val depths = remember { FloatArray(totalFaces) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp),
    ) {
        val alpha = if (isLive) 1f else 0.45f
        val ay = Math.toRadians(-16.0)
        val ax = Math.toRadians(14.0)
        val cosY = cos(ay).toFloat(); val sinY = sin(ay).toFloat()
        val cosX = cos(ax).toFloat(); val sinX = sin(ax).toFloat()
        val scale = size.width * 8.6f
        val cx = size.width / 2f
        val cy = size.height * 0.66f

        var triCount = 0
        // First pass: transform + cull into staging arrays indexed by triCount
        val stageVerts = triVerts
        val stageColors = triColors
        model.parts.forEachIndexed { pi, part ->
            val name = PodsModelData.partNames[pi]
            val budOut = when (name) {
                "budL" -> leftOut
                "budR" -> rightOut
                else -> 0f
            }
            val budSide = if (name == "budL") -1f else 1f
            val charging = when (name) {
                "budL" -> leftCharging
                "budR" -> rightCharging
                else -> false
            }
            // Buds are inside the closed case: fade them out as the lid shuts
            val partAlpha = if (name == "budL" || name == "budR") {
                alpha * max(budOut, min(1f, max(0f, (lidOpen - 0.25f) / 0.5f)))
            } else {
                alpha
            }
            if (partAlpha <= 0.01f) return@forEachIndexed

            val lidAng = Math.toRadians(112.0 * (1f - lidOpen))
            val lidCos = cos(lidAng).toFloat(); val lidSin = sin(lidAng).toFloat()

            val nv = part.verts.size / 3
            val tv = FloatArray(nv * 3)
            val tn = FloatArray(nv * 3)
            for (i in 0 until nv) {
                var x = part.verts[i * 3]; var y = part.verts[i * 3 + 1]; var z = part.verts[i * 3 + 2]
                var nx = part.normals[i * 3]; var ny = part.normals[i * 3 + 1]; var nz = part.normals[i * 3 + 2]
                when (name) {
                    "lid" -> {
                        val dy = y - 0.009f; val dz = z + 0.008f
                        y = 0.009f + dy * lidCos - dz * lidSin
                        z = -0.008f + dy * lidSin + dz * lidCos
                        val tny = ny * lidCos - nz * lidSin
                        nz = ny * lidSin + nz * lidCos; ny = tny
                    }
                    "budL", "budR" -> {
                        y += -0.027f * (1f - lidOpen) + budOut * 0.016f
                        x += budSide * budOut * 0.014f
                        z += budOut * 0.010f
                    }
                }
                // camera rotate Y then X
                var rx = x * cosY + z * sinY
                var rz = -x * sinY + z * cosY
                var ry = y * cosX - rz * sinX
                rz = y * sinX + rz * cosX
                tv[i * 3] = rx; tv[i * 3 + 1] = ry; tv[i * 3 + 2] = rz
                rx = nx * cosY + nz * sinY
                rz = -nx * sinY + nz * cosY
                ry = ny * cosX - rz * sinX
                rz = ny * sinX + rz * cosX
                tn[i * 3] = rx; tn[i * 3 + 1] = ry; tn[i * 3 + 2] = rz
            }

            val nf = part.faces.size / 3
            for (f in 0 until nf) {
                val a = part.faces[f * 3]; val b = part.faces[f * 3 + 1]; val c = part.faces[f * 3 + 2]
                val axp = tv[a * 3]; val ayp = tv[a * 3 + 1]
                val bxp = tv[b * 3]; val byp = tv[b * 3 + 1]
                val cxp = tv[c * 3]; val cyp = tv[c * 3 + 1]
                val area = (bxp - axp) * (cyp - ayp) - (cxp - axp) * (byp - ayp)
                if (area <= 0f) continue // backface
                val base = paletteRgb[part.palette[f].toInt()]
                val idx = intArrayOf(a, b, c)
                for (k in 0..2) {
                    val vi = idx[k]
                    val nx = tn[vi * 3]; val ny = tn[vi * 3 + 1]; val nz = tn[vi * 3 + 2]
                    val diff = max(0f, nx * -0.35f + ny * 0.75f + nz * 0.55f)
                    val light = 0.62f + 0.38f * diff
                    var r = base[0] * light; var g = base[1] * light; var bl = base[2] * light
                    if (charging) { // green charge tint on the bud itself
                        g = min(1f, g + 0.10f); r *= 0.92f; bl *= 0.92f
                    }
                    val ai = (partAlpha * 255).toInt()
                    stageColors[triCount * 3 + k] =
                        (ai shl 24) or ((r * 255).toInt() shl 16) or ((g * 255).toInt() shl 8) or (bl * 255).toInt()
                    stageVerts[(triCount * 3 + k) * 2] = cx + tv[vi * 3] * scale
                    stageVerts[(triCount * 3 + k) * 2 + 1] = cy - tv[vi * 3 + 1] * scale
                }
                depths[triCount] = (tv[a * 3 + 2] + tv[b * 3 + 2] + tv[c * 3 + 2]) / 3f
                order[triCount] = triCount
                triCount++
            }
        }

        // Painter's algorithm: far to near
        val sorted = order.copyOf(triCount).sortedBy { depths[it] }
        val outVerts = FloatArray(triCount * 6)
        val outColors = IntArray(triCount * 3)
        sorted.forEachIndexed { oi, ti ->
            System.arraycopy(stageVerts, ti * 6, outVerts, oi * 6, 6)
            System.arraycopy(stageColors, ti * 3, outColors, oi * 3, 3)
        }
        drawContext.canvas.nativeCanvas.drawVertices(
            android.graphics.Canvas.VertexMode.TRIANGLES,
            triCount * 3, outVerts, 0, null, 0, outColors, 0, null, 0, 0, paint,
        )

        // Case LED: green while charging / connected, gray otherwise
        val ledColor = when {
            caseCharging -> android.graphics.Color.rgb(48, 209, 88)
            isLive -> android.graphics.Color.rgb(48, 209, 88)
            else -> android.graphics.Color.rgb(134, 134, 139)
        }
        paint.color = ledColor
        paint.alpha = (alpha * 255).toInt()
        drawContext.canvas.nativeCanvas.drawCircle(cx, cy + size.height * 0.10f, 5f, paint)
        paint.alpha = 255
    }
}
