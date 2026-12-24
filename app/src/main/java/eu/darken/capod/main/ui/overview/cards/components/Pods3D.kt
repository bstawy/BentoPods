package eu.darken.capod.main.ui.overview.cards.components

import android.graphics.PixelFormat
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Build
import android.util.Base64
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import eu.darken.capod.pods.core.apple.ble.devices.DualApplePods.LidState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.max
import kotlin.math.min

/**
 * Live 3D AirPods (Falah3D "AirPods 4", CC BY) animated by real device state:
 * the lid swings with the physical case, a bud lifts out when it goes in-ear
 * and returns when put back, charging tints the bud subtly and lights the
 * case LED. The model itself is the state indicator.
 *
 * Rendered with OpenGL ES 2.0 (depth-tested, per-vertex lighting in shader)
 * from the embedded geometry in PodsModelData — no native 3D dependency.
 * The previous Canvas drawVertices renderer corrupted colors/artifacts on
 * device at this vertex count, hence real GL.
 */
private class PodsModel {
    class Part(
        val name: String,
        val positions: FloatBuffer,
        val normals: FloatBuffer,
        val colors: FloatBuffer,
        val indices: ShortBuffer,
        val indexCount: Int,
    )

    val parts: List<Part> = run {
        val bytes = Base64.decode(PodsModelData.base64, Base64.DEFAULT)
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        PodsModelData.partNames.indices.map { pi ->
            buf.position(PodsModelData.partOffsets[pi])
            val nv = PodsModelData.partVerts[pi]
            val nf = PodsModelData.partFaces[pi]
            val positions = directFloats(nv * 3)
            for (i in 0 until nv * 3) positions.put(buf.short / 20000f)
            val normals = directFloats(nv * 3)
            for (i in 0 until nv * 3) normals.put(buf.get() / 127f)
            val indices = ByteBuffer.allocateDirect(nf * 3 * 2)
                .order(ByteOrder.nativeOrder()).asShortBuffer()
            val facePalette = ByteArray(nf)
            for (f in 0 until nf) {
                indices.put(buf.short); indices.put(buf.short); indices.put(buf.short)
                facePalette[f] = buf.get()
            }
            // Expand palette to per-vertex color (last face wins on shared
            // verts; palette regions are material-separated in the source).
            val colors = directFloats(nv * 3)
            val vertPalette = ByteArray(nv)
            indices.rewind()
            for (f in 0 until nf) {
                repeat(3) { vertPalette[indices.get().toInt() and 0xFFFF] = facePalette[f] }
            }
            for (v in 0 until nv) {
                val rgb = paletteRgb[vertPalette[v].toInt()]
                colors.put(rgb[0]); colors.put(rgb[1]); colors.put(rgb[2])
            }
            positions.rewind(); normals.rewind(); colors.rewind(); indices.rewind()
            Part(PodsModelData.partNames[pi], positions, normals, colors, indices, nf * 3)
        }
    }

    companion object {
        // Glossy white shell, silver accents, dark mesh/interior detail.
        val paletteRgb = arrayOf(
            floatArrayOf(0.965f, 0.965f, 0.975f),
            floatArrayOf(0.80f, 0.81f, 0.84f),
            floatArrayOf(0.30f, 0.30f, 0.33f),
        )

        fun directFloats(count: Int): FloatBuffer = ByteBuffer
            .allocateDirect(count * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    }
}

private class PodsRenderer(private val model: PodsModel) : GLSurfaceView.Renderer {
    @Volatile var lidOpen = 0f
    @Volatile var leftOut = 0f
    @Volatile var rightOut = 0f
    @Volatile var leftCharging = false
    @Volatile var rightCharging = false
    @Volatile var alpha = 1f

    private var program = 0
    private var aspect = 1f
    private val mvp = FloatArray(16)
    private val modelM = FloatArray(16)
    private val viewM = FloatArray(16)
    private val projM = FloatArray(16)
    private val tmpM = FloatArray(16)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        program = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspect = width.toFloat() / max(1, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        if (program == 0) return
        GLES20.glUseProgram(program)

        // Orthographic framing matching the approved mockup angle.
        val halfH = 0.046f
        val halfW = halfH * aspect
        Matrix.orthoM(projM, 0, -halfW, halfW, -halfH, halfH, -0.2f, 0.2f)
        Matrix.setIdentityM(viewM, 0)
        Matrix.translateM(viewM, 0, 0f, -0.002f, 0f)
        Matrix.rotateM(viewM, 0, 14f, 1f, 0f, 0f)
        Matrix.rotateM(viewM, 0, -16f, 0f, 1f, 0f)

        val posLoc = GLES20.glGetAttribLocation(program, "aPos")
        val normLoc = GLES20.glGetAttribLocation(program, "aNormal")
        val colLoc = GLES20.glGetAttribLocation(program, "aColor")
        val mvpLoc = GLES20.glGetUniformLocation(program, "uMvp")
        val modelLoc = GLES20.glGetUniformLocation(program, "uModel")
        val alphaLoc = GLES20.glGetUniformLocation(program, "uAlpha")
        val tintLoc = GLES20.glGetUniformLocation(program, "uTint")

        model.parts.forEach { part ->
            val budOut = when (part.name) {
                "budL" -> leftOut
                "budR" -> rightOut
                else -> 0f
            }
            val isBud = part.name == "budL" || part.name == "budR"
            // Buds sit inside the closed case: fade as the lid shuts.
            val partAlpha = if (isBud) {
                alpha * max(budOut, min(1f, max(0f, (lidOpen - 0.25f) / 0.5f)))
            } else {
                alpha
            }
            if (partAlpha <= 0.01f) return@forEach

            Matrix.setIdentityM(modelM, 0)
            when (part.name) {
                "lid" -> {
                    // Rotate about the hinge line (y=0.009, z=-0.008).
                    Matrix.translateM(modelM, 0, 0f, 0.009f, -0.008f)
                    Matrix.rotateM(modelM, 0, 112f * (1f - lidOpen), 1f, 0f, 0f)
                    Matrix.translateM(modelM, 0, 0f, -0.009f, 0.008f)
                }
                "budL", "budR" -> {
                    val side = if (part.name == "budL") -1f else 1f
                    // Model buds are posed floating; seat them in the case,
                    // lift up/out/toward viewer when in-ear.
                    Matrix.translateM(
                        modelM, 0,
                        side * budOut * 0.016f,
                        -0.027f + budOut * 0.026f,
                        budOut * 0.012f,
                    )
                }
            }

            Matrix.multiplyMM(tmpM, 0, viewM, 0, modelM, 0)
            Matrix.multiplyMM(mvp, 0, projM, 0, tmpM, 0)
            GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mvp, 0)
            GLES20.glUniformMatrix4fv(modelLoc, 1, false, tmpM, 0)
            GLES20.glUniform1f(alphaLoc, partAlpha)
            val charging = when (part.name) {
                "budL" -> leftCharging
                "budR" -> rightCharging
                else -> false
            }
            GLES20.glUniform1f(tintLoc, if (charging) 1f else 0f)

            part.positions.rewind(); part.normals.rewind(); part.colors.rewind()
            part.indices.rewind()
            GLES20.glEnableVertexAttribArray(posLoc)
            GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, part.positions)
            GLES20.glEnableVertexAttribArray(normLoc)
            GLES20.glVertexAttribPointer(normLoc, 3, GLES20.GL_FLOAT, false, 0, part.normals)
            GLES20.glEnableVertexAttribArray(colLoc)
            GLES20.glVertexAttribPointer(colLoc, 3, GLES20.GL_FLOAT, false, 0, part.colors)
            GLES20.glDrawElements(
                GLES20.GL_TRIANGLES, part.indexCount,
                GLES20.GL_UNSIGNED_SHORT, part.indices,
            )
            GLES20.glDisableVertexAttribArray(posLoc)
            GLES20.glDisableVertexAttribArray(normLoc)
            GLES20.glDisableVertexAttribArray(colLoc)
        }
    }

    private fun buildProgram(vertex: String, fragment: String): Int {
        fun shader(type: Int, source: String): Int {
            val id = GLES20.glCreateShader(type)
            GLES20.glShaderSource(id, source)
            GLES20.glCompileShader(id)
            return id
        }
        val id = GLES20.glCreateProgram()
        GLES20.glAttachShader(id, shader(GLES20.GL_VERTEX_SHADER, vertex))
        GLES20.glAttachShader(id, shader(GLES20.GL_FRAGMENT_SHADER, fragment))
        GLES20.glLinkProgram(id)
        return id
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec3 aPos;
            attribute vec3 aNormal;
            attribute vec3 aColor;
            uniform mat4 uMvp;
            uniform mat4 uModel;
            varying vec3 vColor;
            varying vec3 vNormal;
            void main() {
                gl_Position = uMvp * vec4(aPos, 1.0);
                vColor = aColor;
                vNormal = normalize(mat3(uModel) * aNormal);
            }
        """

        // Soft studio lighting: ambient + key diffuse + fill + specular sheen,
        // so the glossy white shell reads white with gray form shading.
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            varying vec3 vColor;
            varying vec3 vNormal;
            uniform float uAlpha;
            uniform float uTint;
            void main() {
                vec3 n = normalize(vNormal);
                if (!gl_FrontFacing) n = -n;
                float key = max(dot(n, normalize(vec3(-0.4, 0.8, 0.45))), 0.0);
                float fill = max(dot(n, normalize(vec3(0.6, 0.2, 0.5))), 0.0);
                vec3 halfVec = normalize(vec3(-0.2, 0.55, 0.81));
                float spec = pow(max(dot(n, halfVec), 0.0), 48.0) * 0.35;
                float light = 0.70 + 0.36 * key + 0.08 * fill;
                vec3 color = vColor * light + spec;
                // Subtle charging tint: pale green wash, never solid green.
                color = mix(color, vec3(0.82, 0.97, 0.86), uTint * 0.18);
                gl_FragColor = vec4(min(color, vec3(1.0)), uAlpha);
            }
        """
    }
}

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
    val inspection = LocalInspectionMode.current
    val isRobolectric = remember {
        Build.FINGERPRINT?.contains("robolectric", ignoreCase = true) == true
    }

    Box(modifier = modifier.fillMaxWidth().height(250.dp)) {
        // Soft ground shadow so the white case separates from the white card.
        Canvas(Modifier.fillMaxSize()) {
            drawOval(
                color = Color(0xFF1D1D1F).copy(alpha = 0.10f),
                topLeft = Offset(size.width * 0.24f, size.height * 0.76f),
                size = Size(size.width * 0.52f, size.height * 0.07f),
            )
        }
        if (!inspection && !isRobolectric) {
            val model = remember { PodsModel() }
            val renderer = remember { PodsRenderer(model) }
            val glViewRef = remember { arrayOfNulls<GLSurfaceView>(1) }
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    GLSurfaceView(context).apply {
                        setEGLContextClientVersion(2)
                        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                        holder.setFormat(PixelFormat.TRANSLUCENT)
                        setZOrderMediaOverlay(true)
                        setRenderer(renderer)
                        renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
                        glViewRef[0] = this
                    }
                },
                onRelease = { it.onPause() },
            )
            SideEffect {
                renderer.lidOpen = lidOpen
                renderer.leftOut = leftOut
                renderer.rightOut = rightOut
                renderer.leftCharging = leftCharging
                renderer.rightCharging = rightCharging
                renderer.alpha = if (isLive) 1f else 0.45f
                glViewRef[0]?.requestRender()
            }
        }
        // Case LED: green while charging / connected, gray otherwise.
        Canvas(Modifier.fillMaxSize()) {
            val led = when {
                caseCharging || isLive -> Color(0xFF30D158)
                else -> Color(0xFF86868B)
            }
            drawCircle(
                color = led.copy(alpha = if (isLive) 1f else 0.45f),
                radius = 5f,
                center = Offset(size.width / 2f, size.height * 0.62f),
            )
        }
    }
}
