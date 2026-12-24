package eu.darken.capod.main.ui.overview.cards.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * Home hero: the app's own per-model AirPods illustrations (the same artwork the
 * case-open popup uses) — left bud, case, right bud — on a soft panel so the
 * glossy white pods read against the white card. State (charging, in-ear, lid)
 * is carried by the rings and chips below, not by the artwork.
 */
@Composable
fun PodsIllustrationHero(
    @DrawableRes leftPodIcon: Int,
    @DrawableRes caseIcon: Int?,
    @DrawableRes rightPodIcon: Int,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "heroEntrance",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .alpha(if (isLive) 1f else 0.65f),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .scale(0.92f + 0.08f * entrance)
                .alpha(entrance),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(leftPodIcon),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
            )
            if (caseIcon != null) {
                Image(
                    painter = painterResource(caseIcon),
                    contentDescription = null,
                    modifier = Modifier.size(112.dp),
                )
            }
            Image(
                painter = painterResource(rightPodIcon),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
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
