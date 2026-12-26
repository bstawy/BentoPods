package eu.darken.capod.main.ui.widget

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import eu.darken.capod.R
import eu.darken.capod.main.ui.MainActivity
import eu.darken.capod.pods.core.apple.ble.isKnownBattery
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Carefold battery widget (mockups v4). Glance has no gradient brush or
 * Canvas, so the background is the solid Carefold color resolved by
 * [WidgetRenderStateMapper], the uniform 22dp radius comes from
 * `cornerRadius`, and the tick-ring gauge is a small generated bitmap.
 * Device illustrations are shown as actual images, never tinted; only the
 * small status glyphs (charging / in-ear) take the icon tint.
 */
@Composable
fun GlanceWidgetContent(
    state: WidgetRenderState,
    context: android.content.Context,
) {
    val openApp = actionStartActivity(
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    )

    when (state) {
        is WidgetRenderState.DualPod -> GlanceDualPod(state, GlanceModifier.clickable(openApp))
        is WidgetRenderState.SinglePod -> GlanceSinglePod(state, GlanceModifier.clickable(openApp))
        is WidgetRenderState.Message -> GlanceMessage(state, GlanceModifier.clickable(openApp))
        is WidgetRenderState.Loading -> GlanceLoading(state, GlanceModifier.clickable(openApp))
    }
}

@Composable
private fun GlanceDualPod(
    state: WidgetRenderState.DualPod,
    clickModifier: GlanceModifier,
) {
    val iconTint = ColorFilter.tint(fixedColor(state.resolvedIconColor))

    when (state.layout) {
        BatteryLayout.WIDE -> {
            val height = LocalSize.current.height
            val stacked = height >= 64.dp
            val iconSize = if (stacked) 30 else 18
            val percentSize = if (stacked) 16 else 13
            GlanceWidgetRoot(state.resolvedBgColor, clickModifier, horizontalPadding = 6.dp, verticalPadding = 0.dp) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlancePodItem(state.leftIcon, state.leftPercent, state.leftCharging, state.leftInEar, state, iconTint, stacked = stacked, iconSize = iconSize, percentSize = percentSize, estimate = state.leftEstimate.takeIf { height >= 110.dp }, estimateBelow = true, modifier = GlanceModifier.defaultWeight())
                    GlancePodItem(state.caseIcon, state.casePercent, state.caseCharging, false, state, iconTint, stacked = stacked, iconSize = iconSize, percentSize = percentSize, modifier = GlanceModifier.defaultWeight())
                    GlancePodItem(state.rightIcon, state.rightPercent, state.rightCharging, state.rightInEar, state, iconTint, stacked = stacked, iconSize = iconSize, percentSize = percentSize, estimate = state.rightEstimate.takeIf { height >= 110.dp }, estimateBelow = true, modifier = GlanceModifier.defaultWeight())
                }
                GlanceDeviceLabel(state.deviceLabel, state.theme.showDeviceLabel && height >= 90.dp, state.resolvedTextColor)
            }
        }

        BatteryLayout.NARROW -> {
            GlanceWidgetRoot(state.resolvedBgColor, clickModifier) {
                Column(horizontalAlignment = Alignment.Start) {
                    GlancePodItem(state.leftIcon, state.leftPercent, state.leftCharging, state.leftInEar, state, iconTint, iconSize = 28, percentSize = 18, estimate = state.leftEstimate)
                    GlancePodItem(state.rightIcon, state.rightPercent, state.rightCharging, state.rightInEar, state, iconTint, iconSize = 28, percentSize = 18, estimate = state.rightEstimate)
                    GlancePodItem(state.caseIcon, state.casePercent, state.caseCharging, false, state, iconTint, iconSize = 28, percentSize = 18)
                }
                GlanceDeviceLabel(state.deviceLabel, state.theme.showDeviceLabel, state.resolvedTextColor)
            }
        }

        BatteryLayout.TINY_COLUMN -> {
            GlanceWidgetRoot(
                bgColor = state.resolvedBgColor,
                clickModifier = clickModifier,
                horizontalPadding = 4.dp,
                verticalPadding = 0.dp,
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    GlanceTinyPodItem(state.leftIcon, state.leftPercent, state.leftCharging, state)
                    GlanceTinyPodItem(state.rightIcon, state.rightPercent, state.rightCharging, state)
                    GlanceTinyPodItem(state.caseIcon, state.casePercent, state.caseCharging, state)
                }
            }
        }
    }
}

@Composable
private fun GlanceSinglePod(
    state: WidgetRenderState.SinglePod,
    clickModifier: GlanceModifier,
) {
    val iconTint = ColorFilter.tint(fixedColor(state.resolvedIconColor))

    when (state.layout) {
        BatteryLayout.WIDE, BatteryLayout.NARROW -> {
            GlanceWidgetRoot(state.resolvedBgColor, clickModifier) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Actual headset illustration, untinted.
                    Image(
                        provider = ImageProvider(state.headsetIcon),
                        contentDescription = null,
                        modifier = GlanceModifier.size(52.dp),
                    )
                    GlanceTickRing(
                        percent = state.percent,
                        charging = state.charging,
                        accentColor = state.resolvedIconColor,
                        textColor = state.resolvedTextColor,
                        modifier = GlanceModifier.padding(horizontal = 10.dp),
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        if (state.estimate != null) {
                            Text(
                                text = state.estimate,
                                style = TextStyle(
                                    color = fixedColor(state.resolvedTextColor),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.charging) {
                                Image(
                                    provider = ImageProvider(R.drawable.ic_baseline_power_24),
                                    contentDescription = null,
                                    modifier = GlanceModifier.size(18.dp),
                                    colorFilter = iconTint,
                                )
                            }
                            if (state.worn) {
                                Image(
                                    provider = ImageProvider(R.drawable.ic_baseline_hearing_24),
                                    contentDescription = null,
                                    modifier = GlanceModifier.size(18.dp),
                                    colorFilter = iconTint,
                                )
                            }
                        }
                    }
                }
                GlanceDeviceLabel(state.deviceLabel, state.theme.showDeviceLabel, state.resolvedTextColor)
            }
        }

        BatteryLayout.TINY_COLUMN -> {
            GlanceWidgetRoot(
                bgColor = state.resolvedBgColor,
                clickModifier = clickModifier,
                horizontalPadding = 4.dp,
                verticalPadding = 0.dp,
            ) {
                GlanceTinyPodItem(state.headsetIcon, state.percent, state.charging, state)
            }
        }
    }
}

/** Tick-ring gauge: generated bitmap ring with the percentage in the middle. */
@Composable
private fun GlanceTickRing(
    percent: Float,
    charging: Boolean,
    accentColor: Int,
    textColor: Int,
    modifier: GlanceModifier = GlanceModifier,
) {
    val filledColor = percentColor(percent, charging, accentColor)
    val trackColor = applyAlpha(textColor, 56)
    val bitmap = remember(percent, filledColor, trackColor) {
        tickRingBitmap(percent, filledColor, trackColor)
    }
    Box(
        modifier = modifier.size(64.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            modifier = GlanceModifier.size(64.dp),
        )
        Text(
            text = formatGlancePercent(percent),
            style = TextStyle(
                color = fixedColor(textColor),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
    }
}

private fun tickRingBitmap(percent: Float, filledColor: Int, trackColor: Int): Bitmap {
    val sizePx = 160
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 11f
        strokeCap = Paint.Cap.ROUND
    }
    val center = sizePx / 2f
    val radius = center - 12f
    val tickLength = 13f
    val ticks = 40
    val filled = if (isKnownBattery(percent)) (percent.coerceIn(0f, 1f) * ticks).roundToInt() else 0
    for (i in 0 until ticks) {
        val angle = Math.toRadians(-90.0 + i * 360.0 / ticks)
        val cosA = cos(angle).toFloat()
        val sinA = sin(angle).toFloat()
        paint.color = if (i < filled) filledColor else trackColor
        canvas.drawLine(
            center + cosA * (radius - tickLength),
            center + sinA * (radius - tickLength),
            center + cosA * radius,
            center + sinA * radius,
            paint,
        )
    }
    return bitmap
}

@Composable
private fun GlanceMessage(
    state: WidgetRenderState.Message,
    clickModifier: GlanceModifier,
) {
    val isCompact = state.layout == BatteryLayout.TINY_COLUMN
    val fontSize = if (isCompact) 10.sp else 14.sp
    val hPad = if (isCompact) 4.dp else 16.dp
    val vPad = if (isCompact) 0.dp else 4.dp

    GlanceWidgetRoot(
        bgColor = state.resolvedBgColor,
        clickModifier = clickModifier,
        horizontalPadding = hPad,
        verticalPadding = vPad,
    ) {
        Text(
            text = state.primaryText,
            style = TextStyle(
                color = fixedColor(state.resolvedTextColor),
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            modifier = GlanceModifier.fillMaxWidth(),
            maxLines = if (isCompact) 2 else Int.MAX_VALUE,
        )
        if (!isCompact && state.secondaryText != null) {
            Text(
                text = state.secondaryText,
                style = TextStyle(
                    color = fixedColor(applyAlpha(state.resolvedTextColor, 190)),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                ),
                modifier = GlanceModifier.fillMaxWidth(),
                maxLines = 4,
            )
        }
    }
}

@Composable
private fun GlanceLoading(
    state: WidgetRenderState.Loading,
    clickModifier: GlanceModifier,
) {
    val isCompact = state.layout == BatteryLayout.TINY_COLUMN
    GlanceWidgetRoot(
        bgColor = state.resolvedBgColor,
        clickModifier = clickModifier,
        horizontalPadding = if (isCompact) 4.dp else 16.dp,
        verticalPadding = if (isCompact) 0.dp else 4.dp,
    ) {
        Text(
            text = "…",
            style = TextStyle(
                color = fixedColor(state.resolvedTextColor),
                fontSize = if (isCompact) 10.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            modifier = GlanceModifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GlanceWidgetRoot(
    bgColor: Int,
    clickModifier: GlanceModifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 4.dp,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = clickModifier
            .fillMaxSize()
            .background(fixedColor(bgColor))
            .cornerRadius(22.dp)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun GlancePodItem(
    icon: Int,
    percent: Float,
    charging: Boolean,
    inEar: Boolean,
    state: WidgetRenderState,
    iconTint: ColorFilter,
    iconSize: Int = 20,
    percentSize: Int = 18,
    stacked: Boolean = false,
    estimate: String? = null,
    estimateBelow: Boolean = false,
    modifier: GlanceModifier = GlanceModifier,
) {
    val percentStyle = TextStyle(
        color = fixedColor(percentColor(percent, charging, state.resolvedTextColor)),
        fontSize = percentSize.sp,
        fontWeight = FontWeight.Bold,
    )
    val estimateStyle = TextStyle(
        color = fixedColor(applyAlpha(state.resolvedTextColor, 170)),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
    )
    Column(
        modifier = modifier,
        horizontalAlignment = if (stacked) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Actual illustration image, untinted — it identifies the part.
            Image(
                provider = ImageProvider(icon),
                contentDescription = null,
                modifier = GlanceModifier.size(iconSize.dp),
            )
            if (!stacked) {
                Text(
                    text = formatGlancePercent(percent) + if (estimateBelow) "" else estimateSuffix(estimate),
                    style = percentStyle,
                    maxLines = 1,
                    modifier = GlanceModifier.padding(horizontal = 4.dp),
                )
            }
            if (charging) {
                Image(
                    provider = ImageProvider(R.drawable.ic_baseline_power_24),
                    contentDescription = null,
                    modifier = GlanceModifier.size(18.dp),
                    colorFilter = iconTint,
                )
            }
            if (inEar) {
                Image(
                    provider = ImageProvider(R.drawable.ic_baseline_hearing_24),
                    contentDescription = null,
                    modifier = GlanceModifier.size(18.dp),
                    colorFilter = iconTint,
                )
            }
        }
        if (stacked) {
            Text(
                text = formatGlancePercent(percent),
                style = percentStyle,
                maxLines = 1,
                modifier = GlanceModifier.padding(horizontal = 4.dp),
            )
        }
        if (estimateBelow && estimate != null) {
            Text(
                text = estimate,
                style = estimateStyle,
                maxLines = 1,
                modifier = GlanceModifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun GlanceTinyPodItem(
    icon: Int,
    percent: Float,
    charging: Boolean,
    state: WidgetRenderState,
    modifier: GlanceModifier = GlanceModifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            provider = ImageProvider(icon),
            contentDescription = null,
            modifier = GlanceModifier.size(14.dp),
        )
        Text(
            text = formatGlancePercent(percent),
            style = TextStyle(
                color = fixedColor(percentColor(percent, charging, state.resolvedTextColor)),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            modifier = GlanceModifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun GlanceDeviceLabel(
    label: String?,
    visible: Boolean,
    textColor: Int,
) {
    if (visible && label != null) {
        // White-pill style chip, derived from the text color so custom themes
        // keep a readable label.
        Box(
            modifier = GlanceModifier
                .padding(top = 4.dp)
                .background(fixedColor(applyAlpha(textColor, 30)))
                .cornerRadius(999.dp)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = fixedColor(textColor),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
        }
    }
}

private fun fixedColor(argb: Int): ColorProvider = ColorProvider(Color(argb))

private fun applyAlpha(color: Int, alpha: Int): Int = android.graphics.Color.argb(
    alpha,
    android.graphics.Color.red(color),
    android.graphics.Color.green(color),
    android.graphics.Color.blue(color),
)

/** Low battery reads red/amber; otherwise the theme text color. */
private fun percentColor(percent: Float, charging: Boolean, textColor: Int): Int = when {
    charging || !isKnownBattery(percent) -> textColor
    percent <= 0.10f -> 0xFFFF3B30.toInt()
    percent <= 0.20f -> 0xFFFF9500.toInt()
    else -> textColor
}

private fun formatGlancePercent(percent: Float): String =
    if (isKnownBattery(percent)) "${(percent * 100).roundToInt()}%" else "—"

private fun estimateSuffix(estimate: String?): String = estimate?.let { " · $it" } ?: ""
