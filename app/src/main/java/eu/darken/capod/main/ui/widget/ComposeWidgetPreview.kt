package eu.darken.capod.main.ui.widget

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.pods.core.apple.ble.isKnownBattery
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ComposeWidgetPreview(
    state: WidgetRenderState,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is WidgetRenderState.DualPod -> DualPodPreview(state, modifier)
        is WidgetRenderState.SinglePod -> SinglePodPreview(state, modifier)
        is WidgetRenderState.Message -> MessagePreview(state, modifier)
        is WidgetRenderState.Loading -> LoadingPreview(state, modifier)
    }
}

@Composable
fun CheckerboardBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val lightColor = Color(0xFFE8E8E8)
    val darkColor = Color(0xFFD0D0D0)

    Box(
        modifier = modifier.clipToBounds().drawBehind {
            val cellSize = 8.dp.toPx()
            val cols = (size.width / cellSize).toInt() + 1
            val rows = (size.height / cellSize).toInt() + 1
            drawRect(lightColor)
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    if ((row + col) % 2 == 0) {
                        drawRect(
                            color = darkColor,
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize, cellSize),
                        )
                    }
                }
            }
        },
    ) {
        content()
    }
}

@Composable
private fun DualPodPreview(
    state: WidgetRenderState.DualPod,
    modifier: Modifier = Modifier,
) {
    val bgColor = Color(state.resolvedBgColor)
    val textColor = Color(state.resolvedTextColor)
    val iconTint = ColorFilter.tint(Color(state.resolvedIconColor))

    when (state.layout) {
        BatteryLayout.WIDE -> {
            WidgetContainer(bgColor = bgColor, modifier = modifier) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PodItemRow(state.leftIcon, state.leftPercent, state.leftCharging, state.leftInEar, textColor, iconTint, stacked = true, iconSize = 30, percentSize = 16, estimate = state.leftEstimate, estimateBelow = true, modifier = Modifier.weight(1f))
                    PodItemRow(state.caseIcon, state.casePercent, state.caseCharging, false, textColor, iconTint, stacked = true, iconSize = 30, percentSize = 16, modifier = Modifier.weight(1f))
                    PodItemRow(state.rightIcon, state.rightPercent, state.rightCharging, state.rightInEar, textColor, iconTint, stacked = true, iconSize = 30, percentSize = 16, estimate = state.rightEstimate, estimateBelow = true, modifier = Modifier.weight(1f))
                }
                DeviceLabel(
                    label = state.deviceLabel,
                    visible = state.theme.showDeviceLabel,
                    textColor = textColor,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
        }

        BatteryLayout.NARROW -> {
            WidgetContainer(bgColor = bgColor, modifier = modifier) {
                Column(horizontalAlignment = Alignment.Start) {
                    PodItemRow(state.leftIcon, state.leftPercent, state.leftCharging, state.leftInEar, textColor, iconTint, iconSize = 28, percentSize = 18, estimate = state.leftEstimate)
                    PodItemRow(state.rightIcon, state.rightPercent, state.rightCharging, state.rightInEar, textColor, iconTint, iconSize = 28, percentSize = 18, estimate = state.rightEstimate)
                    PodItemRow(state.caseIcon, state.casePercent, state.caseCharging, false, textColor, iconTint, iconSize = 28, percentSize = 18)
                }
                DeviceLabel(
                    label = state.deviceLabel,
                    visible = state.theme.showDeviceLabel,
                    textColor = textColor,
                )
            }
        }

        BatteryLayout.TINY_COLUMN -> {
            WidgetContainer(
                bgColor = bgColor,
                modifier = modifier,
                horizontalPadding = 4.dp,
                verticalPadding = 0.dp,
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    TinyPodItem(state.leftIcon, state.leftPercent, state.leftCharging, textColor)
                    TinyPodItem(state.rightIcon, state.rightPercent, state.rightCharging, textColor)
                    TinyPodItem(state.caseIcon, state.casePercent, state.caseCharging, textColor)
                }
            }
        }
    }
}

@Composable
private fun SinglePodPreview(
    state: WidgetRenderState.SinglePod,
    modifier: Modifier = Modifier,
) {
    val bgColor = Color(state.resolvedBgColor)
    val textColor = Color(state.resolvedTextColor)
    val iconTint = ColorFilter.tint(Color(state.resolvedIconColor))

    when (state.layout) {
        BatteryLayout.WIDE, BatteryLayout.NARROW -> {
            WidgetContainer(bgColor = bgColor, modifier = modifier) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Actual headset illustration, untinted.
                    Image(
                        painter = painterResource(state.headsetIcon),
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                    )
                    TickRingPreview(
                        percent = state.percent,
                        charging = state.charging,
                        accentColor = Color(state.resolvedIconColor),
                        textColor = textColor,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        if (state.estimate != null) {
                            Text(
                                text = state.estimate,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                maxLines = 1,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.charging) {
                                Image(
                                    painter = painterResource(R.drawable.ic_baseline_power_24),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    colorFilter = iconTint,
                                )
                            }
                            if (state.worn) {
                                Image(
                                    painter = painterResource(R.drawable.ic_baseline_hearing_24),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    colorFilter = iconTint,
                                )
                            }
                        }
                    }
                }
                DeviceLabel(
                    label = state.deviceLabel,
                    visible = state.theme.showDeviceLabel,
                    textColor = textColor,
                )
            }
        }

        BatteryLayout.TINY_COLUMN -> {
            WidgetContainer(
                bgColor = bgColor,
                modifier = modifier,
                horizontalPadding = 4.dp,
                verticalPadding = 0.dp,
            ) {
                TinyPodItem(state.headsetIcon, state.percent, state.charging, textColor)
            }
        }
    }
}

/** Tick-ring gauge drawn with Canvas; mirrors the Glance bitmap ring. */
@Composable
private fun TickRingPreview(
    percent: Float,
    charging: Boolean,
    accentColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    val filledColor = percentColor(percent, charging, accentColor)
    val trackColor = textColor.copy(alpha = 0.22f)
    Box(modifier = modifier.size(64.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 5.dp.toPx()
            val tickLength = 6.dp.toPx()
            val ticks = 40
            val filled = if (isKnownBattery(percent)) {
                (percent.coerceIn(0f, 1f) * ticks).roundToInt()
            } else {
                0
            }
            for (i in 0 until ticks) {
                val angle = Math.toRadians(-90.0 + i * 360.0 / ticks)
                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()
                drawLine(
                    color = if (i < filled) filledColor else trackColor,
                    start = Offset(
                        center.x + cosA * (radius - tickLength),
                        center.y + sinA * (radius - tickLength),
                    ),
                    end = Offset(center.x + cosA * radius, center.y + sinA * radius),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Text(
            text = formatPercent(percent),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun MessagePreview(
    state: WidgetRenderState.Message,
    modifier: Modifier = Modifier,
) {
    val bgColor = Color(state.resolvedBgColor)
    val textColor = Color(state.resolvedTextColor)
    val isCompact = state.layout == BatteryLayout.TINY_COLUMN

    WidgetContainer(
        bgColor = bgColor,
        modifier = modifier,
        horizontalPadding = if (isCompact) 4.dp else 16.dp,
        verticalPadding = if (isCompact) 0.dp else 4.dp,
    ) {
        Text(
            text = state.primaryText,
            fontSize = if (isCompact) 10.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = if (isCompact) 2 else Int.MAX_VALUE,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!isCompact && state.secondaryText != null) {
            Text(
                text = state.secondaryText,
                fontSize = 12.sp,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LoadingPreview(
    state: WidgetRenderState.Loading,
    modifier: Modifier = Modifier,
) {
    val bgColor = Color(state.resolvedBgColor)
    val textColor = Color(state.resolvedTextColor)
    val isCompact = state.layout == BatteryLayout.TINY_COLUMN

    WidgetContainer(
        bgColor = bgColor,
        modifier = modifier,
        horizontalPadding = if (isCompact) 4.dp else 16.dp,
        verticalPadding = if (isCompact) 0.dp else 4.dp,
    ) {
        Text(
            text = "…",
            fontSize = if (isCompact) 10.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WidgetContainer(
    bgColor: Color,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 4.dp,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}

@Composable
private fun PodItemRow(
    icon: Int,
    percent: Float,
    charging: Boolean,
    inEar: Boolean,
    textColor: Color,
    iconTint: ColorFilter,
    iconSize: Int = 20,
    percentSize: Int = 18,
    stacked: Boolean = false,
    estimate: String? = null,
    estimateBelow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (stacked) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Actual illustration image, untinted.
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(iconSize.dp),
            )
            if (!stacked) {
                Text(
                    text = formatPercent(percent) + if (estimateBelow) "" else estimateSuffix(estimate),
                    fontSize = percentSize.sp,
                    fontWeight = FontWeight.Bold,
                    color = percentColor(percent, charging, textColor),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            if (charging) {
                Image(
                    painter = painterResource(R.drawable.ic_baseline_power_24),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    colorFilter = iconTint,
                )
            }
            if (inEar) {
                Image(
                    painter = painterResource(R.drawable.ic_baseline_hearing_24),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    colorFilter = iconTint,
                )
            }
        }
        if (stacked) {
            Text(
                text = formatPercent(percent),
                fontSize = percentSize.sp,
                fontWeight = FontWeight.Bold,
                color = percentColor(percent, charging, textColor),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        if (estimateBelow && estimate != null) {
            Text(
                text = estimate,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.67f),
                maxLines = 1,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun TinyPodItem(
    icon: Int,
    percent: Float,
    charging: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = formatPercent(percent),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = percentColor(percent, charging, textColor),
            maxLines = 1,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun DeviceLabel(
    label: String?,
    visible: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    if (visible && label != null) {
        Box(
            modifier = modifier
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(textColor.copy(alpha = 0.12f))
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun percentColor(percent: Float, charging: Boolean, fallback: Color): Color = when {
    charging || !isKnownBattery(percent) -> fallback
    percent <= 0.10f -> Color(0xFFFF3B30)
    percent <= 0.20f -> Color(0xFFFF9500)
    else -> fallback
}

private fun formatPercent(percent: Float): String =
    if (isKnownBattery(percent)) "${(percent * 100).roundToInt()}%" else "—"

private fun estimateSuffix(estimate: String?): String = estimate?.let { " · $it" } ?: ""

@Preview2
@Composable
private fun PreviewDualTiny11() = PreviewWrapper {
    ComposeWidgetPreview(
        state = WidgetRenderState.previewDualPod(layout = BatteryLayout.TINY_COLUMN),
        modifier = Modifier.size(40.dp),
    )
}

@Preview2
@Composable
private fun PreviewDualTinyTall() = PreviewWrapper {
    ComposeWidgetPreview(
        state = WidgetRenderState.previewDualPod(layout = BatteryLayout.TINY_COLUMN),
        modifier = Modifier.size(width = 40.dp, height = 110.dp),
    )
}

@Preview2
@Composable
private fun PreviewDualNarrow() = PreviewWrapper {
    ComposeWidgetPreview(state = WidgetRenderState.previewDualPod(layout = BatteryLayout.NARROW))
}

@Preview2
@Composable
private fun PreviewDualWide() = PreviewWrapper {
    ComposeWidgetPreview(
        state = WidgetRenderState.previewDualPod(layout = BatteryLayout.WIDE),
        modifier = Modifier.width(340.dp),
    )
}
