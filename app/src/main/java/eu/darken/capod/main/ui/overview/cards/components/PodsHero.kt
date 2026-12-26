package eu.darken.capod.main.ui.overview.cards.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * Carefold Home hero: per-model AirPods artwork (Image, untinted) on the lime-mint gradient
 * with a diffused ground shadow and gentle living 3D motion when connected.
 */
@Composable
fun PodsIllustrationHero(
    @DrawableRes leftPodIcon: Int,
    @DrawableRes caseIcon: Int?,
    @DrawableRes rightPodIcon: Int,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val density = LocalDensity.current.density

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "heroEntrance",
    )

    val floatPhase: Float
    val yawPhase: Float
    if (isLive) {
        val infiniteTransition = rememberInfiniteTransition(label = "heroFloat")
        floatPhase = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "heroFloatPhase",
        ).value
        yawPhase = infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "heroYawPhase",
        ).value
    } else {
        floatPhase = 0.5f
        yawPhase = 0f
    }

    val bob = if (isLive) (floatPhase - 0.5f) * 5f else 0f
    val shadowScale = (1f - floatPhase * 0.1f) * (0.8f + 0.2f * entrance)
    val shadowAlpha = (if (isDark) 0.36f else 0.12f) * entrance * (if (isLive) 1f else 0.6f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CarefoldCardShape)
            .background(carefoldHeroBrush())
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .alpha(if (isLive) 1f else 0.65f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        val s = 0.90f + 0.10f * entrance
                        scaleX = s
                        scaleY = s
                        alpha = entrance
                        rotationY = yawPhase * 5f
                        cameraDistance = 14f * density
                    },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(leftPodIcon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            translationY = (bob * 1.1f - 3f) * density
                            rotationZ = -2.5f + yawPhase * 1.5f
                        },
                    contentScale = ContentScale.Fit,
                )
                if (caseIcon != null) {
                    Image(
                        painter = painterResource(caseIcon),
                        contentDescription = null,
                        modifier = Modifier
                            .size(114.dp)
                            .graphicsLayer {
                                translationY = (bob * 0.65f + 4f) * density
                            },
                        contentScale = ContentScale.Fit,
                    )
                }
                Image(
                    painter = painterResource(rightPodIcon),
                    contentDescription = null,
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            translationY = (-bob * 0.85f - 3f) * density
                            rotationZ = 2.5f - yawPhase * 1.5f
                        },
                    contentScale = ContentScale.Fit,
                )
            }
        }

        // Diffused ground shadow underneath the floating AirPods
        Canvas(
            modifier = Modifier
                .width(196.dp)
                .height(14.dp)
                .graphicsLayer {
                    scaleX = shadowScale
                    scaleY = shadowScale
                    alpha = shadowAlpha
                },
        ) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black, Color.Transparent),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.width / 2f,
                ),
                topLeft = Offset.Zero,
                size = size,
            )
        }
    }
}

/** Illustration shown inside a battery ring instead of a Left/Right/Case label. */
@Composable
fun RingIllustration(
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(iconRes),
        contentDescription = null,
        modifier = modifier,
    )
}
