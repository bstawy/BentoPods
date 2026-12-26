package eu.darken.capod.reaction.ui.popup

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.compose.preview.MockPodDataProvider
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.ble.formatBatteryPercent

private val CarefoldSheetShape = RoundedCornerShape(Carefold.SheetRadius)
private val CarefoldAmber = Color(0xFFFF9500)
private val CarefoldRed = Color(0xFFFF3B30)
private val CarefoldSettleEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Carefold case-open popup (mockups v4): gradient bottom sheet with uniform
 * radius, white "Connected" pill, the actual illustration trio with huge
 * percentages underneath (never Left/Right/Case text), and a lime pill Close.
 */
@Composable
fun PopUpContent(
    device: PodDevice,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val rimColor = if (isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.05f)
    val primaryTextColor = if (isDark) Color(0xFFF5F5F7) else Carefold.Ink
    val secondaryTextColor = if (isDark) Color(0xFF98989F) else Carefold.InkSecondary

    var heroEntered by remember { mutableStateOf(false) }
    var batteriesEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        heroEntered = true
        batteriesEntered = true
    }

    val heroEntrance by animateFloatAsState(
        targetValue = if (heroEntered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "carefoldHeroEntrance",
    )
    val batteryEntrance by animateFloatAsState(
        targetValue = if (batteriesEntered) 1f else 0f,
        animationSpec = tween(durationMillis = 420, delayMillis = 120, easing = CarefoldSettleEasing),
        label = "carefoldBatteryEntrance",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "carefoldFloat")
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatPhase",
    )
    val yawPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "yawPhase",
    )
    val ledPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ledPulse",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 28.dp else 22.dp,
                    shape = CarefoldSheetShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.22f),
                ),
            shape = CarefoldSheetShape,
            color = if (isDark) Carefold.DarkBgTop else Carefold.BgTop,
            border = BorderStroke(0.5.dp, rimColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) Carefold.DarkBackgroundGradient else Carefold.BackgroundGradient,
                    )
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 20.dp),
            ) {
                // White pill status chip + device label.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(0.35f + 0.65f * heroEntrance),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color.White,
                        contentColor = Carefold.Ink,
                        shape = CircleShape,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Carefold.Teal),
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = stringResource(R.string.device_settings_status_connected),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Carefold.Ink,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = device.label?.takeIf { it.isNotBlank() } ?: device.getLabel(context),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = batteryEntrance
                            translationY = (1f - batteryEntrance) * 14.dp.toPx()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        device.hasDualPods -> CarefoldDualUnits(
                            device = device,
                            entrance = heroEntrance,
                            floatPhase = floatPhase,
                            yawPhase = yawPhase,
                            ledPulse = ledPulse,
                            isDark = isDark,
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                        )

                        device.model != PodModel.UNKNOWN -> CarefoldSingleUnit(
                            device = device,
                            entrance = heroEntrance,
                            floatPhase = floatPhase,
                            yawPhase = yawPhase,
                            isDark = isDark,
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Lime pill Close.
                val closeLabel = stringResource(R.string.general_close_action)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(Carefold.Lime)
                        .semantics { contentDescription = closeLabel }
                        .clickable(
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = closeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Carefold.Ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun CarefoldDualUnits(
    device: PodDevice,
    entrance: Float,
    floatPhase: Float,
    yawPhase: Float,
    ledPulse: Float,
    isDark: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
) {
    val density = LocalDensity.current.density
    val baseBob = (floatPhase - 0.5f) * 6f
    val entranceLift = (1f - entrance) * 20f
    val yawAngle = yawPhase * 7f + (1f - entrance) * -14f
    val shadowScale = (1f - floatPhase * 0.14f) * (0.75f + 0.25f * entrance)
    val shadowAlpha = (if (isDark) 0.42f else 0.16f) * (1f - floatPhase * 0.22f) * entrance

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entrance.coerceIn(0f, 1f)
                val s = 0.86f + 0.14f * entrance
                scaleX = s
                scaleY = s
                rotationY = yawAngle
                cameraDistance = 14f * density
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            CarefoldUnit(
                iconRes = device.leftPodIcon,
                iconSize = 76.dp,
                batteryPercent = device.batteryLeft,
                isCharging = device.isLeftPodCharging ?: false,
                isInEar = device.isLeftInEar ?: false,
                primaryTextColor = primaryTextColor,
                secondaryTextColor = secondaryTextColor,
                isDark = isDark,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationY = (entranceLift + baseBob * 1.15f - 4f) * density
                        translationX = ((1f - entrance) * 16f) * density
                    },
                imageModifier = Modifier.graphicsLayer { rotationZ = -3f + yawPhase * 2f },
            )
            if (device.hasCase) {
                CarefoldUnit(
                    iconRes = device.caseIcon,
                    iconSize = 96.dp,
                    batteryPercent = device.batteryCase,
                    isCharging = device.isCaseCharging ?: false,
                    isInEar = false,
                    showLed = device.isCaseCharging ?: false,
                    ledPulse = ledPulse,
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                    isDark = isDark,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            translationY = (entranceLift + baseBob * 0.7f + 4f) * density
                        },
                )
            }
            CarefoldUnit(
                iconRes = device.rightPodIcon,
                iconSize = 76.dp,
                batteryPercent = device.batteryRight,
                isCharging = device.isRightPodCharging ?: false,
                isInEar = device.isRightInEar ?: false,
                primaryTextColor = primaryTextColor,
                secondaryTextColor = secondaryTextColor,
                isDark = isDark,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationY = (entranceLift - baseBob * 0.85f - 4f) * density
                        translationX = ((1f - entrance) * -16f) * density
                    },
                imageModifier = Modifier.graphicsLayer { rotationZ = 3f - yawPhase * 2f },
            )
        }
        GroundShadow(width = 196.dp, height = 14.dp, scale = shadowScale, alpha = shadowAlpha)
    }
}

@Composable
private fun CarefoldSingleUnit(
    device: PodDevice,
    entrance: Float,
    floatPhase: Float,
    yawPhase: Float,
    isDark: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
) {
    val density = LocalDensity.current.density
    val baseBob = (floatPhase - 0.5f) * 7f
    val entranceLift = (1f - entrance) * 20f
    val yawAngle = yawPhase * 10f + (1f - entrance) * -16f
    val shadowScale = (1f - floatPhase * 0.14f) * (0.75f + 0.25f * entrance)
    val shadowAlpha = (if (isDark) 0.42f else 0.16f) * (1f - floatPhase * 0.22f) * entrance

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entrance.coerceIn(0f, 1f)
                val s = 0.86f + 0.14f * entrance
                scaleX = s
                scaleY = s
                rotationY = yawAngle
                cameraDistance = 14f * density
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CarefoldUnit(
            iconRes = device.iconRes,
            iconSize = 124.dp,
            batteryPercent = device.batteryHeadset,
            isCharging = device.isHeadsetBeingCharged ?: false,
            isInEar = device.isBeingWorn ?: false,
            primaryTextColor = primaryTextColor,
            secondaryTextColor = secondaryTextColor,
            isDark = isDark,
            modifier = Modifier.graphicsLayer {
                translationY = (entranceLift + baseBob) * density
            },
        )
        GroundShadow(width = 128.dp, height = 14.dp, scale = shadowScale, alpha = shadowAlpha)
    }
}

/** One illustration with its huge percentage and status underneath. */
@Composable
private fun CarefoldUnit(
    iconRes: Int,
    iconSize: Dp,
    batteryPercent: Float,
    isCharging: Boolean,
    isInEar: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
    showLed: Boolean = false,
    ledPulse: Float = 1f,
) {
    val context = LocalContext.current
    val percentColor = when {
        batteryPercent in 0f..0.10f && !isCharging -> CarefoldRed
        batteryPercent in 0f..0.20f && !isCharging -> CarefoldAmber
        else -> primaryTextColor
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = imageModifier, contentAlignment = Alignment.BottomCenter) {
            // Actual illustration image, untinted.
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                contentScale = ContentScale.Fit,
            )
            if (showLed) {
                Box(
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .size(7.dp)
                        .alpha(ledPulse)
                        .shadow(6.dp, CircleShape, ambientColor = Carefold.Mint, spotColor = Carefold.Mint)
                        .clip(CircleShape)
                        .background(if (isDark) Carefold.Lime else Carefold.Teal),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatBatteryPercent(context, batteryPercent),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    lineHeight = 32.sp,
                    letterSpacing = (-0.6).sp,
                    fontFeatureSettings = "tnum",
                ),
                fontWeight = FontWeight.Bold,
                color = percentColor,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            if (isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (isDark) Carefold.Lime else Carefold.Teal,
                )
            }
        }
        // Fixed-height status line so the trio stays aligned.
        Text(
            text = when {
                isCharging -> stringResource(R.string.pods_charging_label).uppercase()
                isInEar -> stringResource(R.string.pods_inear_label).uppercase()
                else -> " "
            },
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            fontWeight = FontWeight.Bold,
            color = secondaryTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GroundShadow(
    width: Dp,
    height: Dp,
    scale: Float,
    alpha: Float,
) {
    Canvas(
        modifier = Modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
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

@Preview2
@Composable
private fun PopUpContentDualPodPreview() = PreviewWrapper {
    PopUpContent(device = MockPodDataProvider.dualPodMonitoredMixed(), onClose = {})
}

@Preview2
@Composable
private fun PopUpContentSinglePodPreview() = PreviewWrapper {
    PopUpContent(device = MockPodDataProvider.singlePodMonitored(), onClose = {})
}
