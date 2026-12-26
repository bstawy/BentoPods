package eu.darken.capod.main.ui.overview.cards.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.darken.capod.R
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.monitor.core.battery.BatteryTier
import java.util.Locale

/** One unit of the Home hero trio: illustration, percentage, and state label. */
data class HeroUnit(
    @DrawableRes val iconRes: Int,
    val percentText: String,
    val stateLabel: String?,
    val gaugeDescription: String,
    val tier: BatteryTier,
    val percentColor: Color?,
)

/**
 * Home hero with connection status and the
 * left/case/right illustration trio with percentage + state under each unit.
 * Every unit gets an equal-weight column and an identical image box with
 * [ContentScale.Fit], so the left and right pods always render the same size
 * (fixed-size images in an overflowing row squeezed the last pod in beta9).
 * Illustrations are untinted and never dimmed, so they don't wash green.
 */
@Composable
fun PodsIllustrationHero(
    units: List<HeroUnit>,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
) {
    val preview = LocalInspectionMode.current
    val reveal = remember { Animatable(if (preview) 1f else 0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 220f))
    }
    val onHero = if (carefoldDark()) Color.White else Carefold.Ink
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CarefoldCardShape)
            .background(carefoldHeroBrush())
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = carefoldCardColor(),
        ) {
            Text(
                text = stringResource(
                    if (isConnected) R.string.nav_home_connected else R.string.nav_home_not_connected
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom,
        ) {
            units.forEachIndexed { index, unit ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .batteryTierState(unit.tier)
                        .semantics { contentDescription = unit.gaugeDescription },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(unit.iconRes),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .graphicsLayer {
                                    val remaining = 1f - reveal.value
                                    translationX = (units.lastIndex / 2f - index) * size.width * 0.32f * remaining
                                    translationY = size.height * 0.12f * remaining
                                    alpha = reveal.value.coerceIn(0f, 1f)
                                },
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = unit.percentText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = (-0.3).sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = unit.percentColor ?: onHero,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    Text(
                        text = unit.stateLabel?.uppercase(Locale.ROOT) ?: " ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.4.sp,
                        ),
                        color = onHero.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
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
        contentScale = ContentScale.Fit,
    )
}
