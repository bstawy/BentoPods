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
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.ble.formatBatteryPercent

private val AppleSheetShape = RoundedCornerShape(38.dp)
private val AppleGreen = Color(0xFF34C759)
private val AppleAmber = Color(0xFFFF9500)
private val AppleRed = Color(0xFFFF3B30)
private val AppleSettleEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
fun PopUpContent(
    device: PodDevice,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val cardColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    val rimColor = if (isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.05f)
    val closeBgColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    val closeIconColor = if (isDark) Color(0xFF98989F) else Color(0xFF8E8E93)
    val primaryTextColor = if (isDark) Color(0xFFF5F5F7) else Color(0xFF1D1D1F)
    val secondaryTextColor = if (isDark) Color(0xFF98989F) else Color(0xFF86868B)

    // Staggered Apple entrance states
    var heroEntered by remember { mutableStateOf(false) }
    var batteriesEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        heroEntered = true
        batteriesEntered = true
    }

    val heroEntrance by animateFloatAsState(
        targetValue = if (heroEntered) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 260f,
        ),
        label = "appleHeroEntrance",
    )

    val batteryEntrance by animateFloatAsState(
        targetValue = if (batteriesEntered) 1f else 0f,
        animationSpec = tween(
            durationMillis = 420,
            delayMillis = 120,
            easing = AppleSettleEasing,
        ),
        label = "appleBatteryEntrance",
    )

    // Continuous living Apple-style 3D float & subtle yaw rotation showcase
    val infiniteTransition = rememberInfiniteTransition(label = "appleFloat")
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

    val closeLabel = stringResource(R.string.general_close_action)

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
                    shape = AppleSheetShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.22f),
                ),
            shape = AppleSheetShape,
            color = cardColor,
            border = BorderStroke(0.5.dp, rimColor),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Iconic iOS circular close button in top-right corner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp, end = 14.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = closeLabel }
                        .clickable(
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClose,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(closeBgColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = closeIconColor,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 28.dp, bottom = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Clean centered Apple device title
                    Text(
                        text = device.label?.takeIf { it.isNotBlank() } ?: device.getLabel(context),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.4).sp,
                        ),
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 36.dp)
                            .alpha(0.35f + 0.65f * heroEntrance),
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Living 3D-perspective hero artwork stage (pure card surface, no gray box)
                    when {
                        device.hasDualPods -> AppleDualHeroStage(
                            leftPodIcon = device.leftPodIcon,
                            caseIcon = if (device.hasCase) device.caseIcon else null,
                            rightPodIcon = device.rightPodIcon,
                            isCaseCharging = device.isCaseCharging ?: false,
                            entrance = heroEntrance,
                            floatPhase = floatPhase,
                            yawPhase = yawPhase,
                            ledPulse = ledPulse,
                            isDark = isDark,
                        )

                        device.model != PodModel.UNKNOWN -> AppleSingleHeroStage(
                            iconRes = device.iconRes,
                            entrance = heroEntrance,
                            floatPhase = floatPhase,
                            yawPhase = yawPhase,
                            isDark = isDark,
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Staggered Apple horizontal battery section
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
                            device.hasDualPods -> AppleDualBatteryRow(
                                device = device,
                                primaryTextColor = primaryTextColor,
                                secondaryTextColor = secondaryTextColor,
                                isDark = isDark,
                            )

                            device.model != PodModel.UNKNOWN -> AppleSingleBatteryRow(
                                device = device,
                                primaryTextColor = primaryTextColor,
                                secondaryTextColor = secondaryTextColor,
                                isDark = isDark,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleDualHeroStage(
    leftPodIcon: Int,
    caseIcon: Int?,
    rightPodIcon: Int,
    isCaseCharging: Boolean,
    entrance: Float,
    floatPhase: Float,
    yawPhase: Float,
    ledPulse: Float,
    isDark: Boolean,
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
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left earbud — floats slightly higher & offset out-of-phase for natural depth
            Image(
                painter = painterResource(leftPodIcon),
                contentDescription = null,
                modifier = Modifier
                    .size(84.dp)
                    .graphicsLayer {
                        translationY = (entranceLift + baseBob * 1.15f - 4f) * density
                        translationX = ((1f - entrance) * 16f) * density
                        rotationZ = -3f + yawPhase * 2f
                    },
                contentScale = ContentScale.Fit,
            )

            if (caseIcon != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(contentAlignment = Alignment.BottomCenter) {
                    Image(
                        painter = painterResource(caseIcon),
                        contentDescription = null,
                        modifier = Modifier
                            .size(112.dp)
                            .graphicsLayer {
                                translationY = (entranceLift + baseBob * 0.7f + 4f) * density
                            },
                        contentScale = ContentScale.Fit,
                    )
                    // Subtle glowing green charging LED indicator when case is charging
                    if (isCaseCharging) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-6).dp)
                                .size(7.dp)
                                .alpha(ledPulse)
                                .shadow(6.dp, CircleShape, ambientColor = AppleGreen, spotColor = AppleGreen)
                                .clip(CircleShape)
                                .background(AppleGreen),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Spacer(modifier = Modifier.width(24.dp))
            }

            // Right earbud — mirrors left bud entrance & phase
            Image(
                painter = painterResource(rightPodIcon),
                contentDescription = null,
                modifier = Modifier
                    .size(84.dp)
                    .graphicsLayer {
                        translationY = (entranceLift - baseBob * 0.85f - 4f) * density
                        translationX = ((1f - entrance) * -16f) * density
                        rotationZ = 3f - yawPhase * 2f
                    },
                contentScale = ContentScale.Fit,
            )
        }

        // Soft diffused ground shadow breathing inversely with float height
        GroundShadow(
            width = 196.dp,
            height = 14.dp,
            scale = shadowScale,
            alpha = shadowAlpha,
        )
    }
}

@Composable
private fun AppleSingleHeroStage(
    iconRes: Int,
    entrance: Float,
    floatPhase: Float,
    yawPhase: Float,
    isDark: Boolean,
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
        Box(
            modifier = Modifier.height(142.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(134.dp)
                    .graphicsLayer {
                        translationY = (entranceLift + baseBob) * density
                    },
                contentScale = ContentScale.Fit,
            )
        }

        GroundShadow(
            width = 128.dp,
            height = 14.dp,
            scale = shadowScale,
            alpha = shadowAlpha,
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

@Composable
private fun AppleDualBatteryRow(
    device: PodDevice,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDark: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppleBatteryItem(
            badgeLabel = "L",
            miniIconRes = null,
            batteryPercent = device.batteryLeft,
            isCharging = device.isLeftPodCharging ?: false,
            primaryTextColor = primaryTextColor,
            secondaryTextColor = secondaryTextColor,
            isDark = isDark,
            modifier = Modifier.weight(1f),
        )

        if (device.hasCase) {
            AppleBatteryItem(
                badgeLabel = null,
                miniIconRes = device.caseIcon,
                batteryPercent = device.batteryCase,
                isCharging = device.isCaseCharging ?: false,
                primaryTextColor = primaryTextColor,
                secondaryTextColor = secondaryTextColor,
                isDark = isDark,
                modifier = Modifier.weight(1f),
            )
        }

        AppleBatteryItem(
            badgeLabel = "R",
            miniIconRes = null,
            batteryPercent = device.batteryRight,
            isCharging = device.isRightPodCharging ?: false,
            primaryTextColor = primaryTextColor,
            secondaryTextColor = secondaryTextColor,
            isDark = isDark,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AppleSingleBatteryRow(
    device: PodDevice,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDark: Boolean,
) {
    AppleBatteryItem(
        badgeLabel = null,
        miniIconRes = null,
        batteryPercent = device.batteryHeadset,
        isCharging = device.isHeadsetBeingCharged ?: false,
        primaryTextColor = primaryTextColor,
        secondaryTextColor = secondaryTextColor,
        isDark = isDark,
    )
}

@Composable
private fun AppleBatteryItem(
    badgeLabel: String?,
    miniIconRes: Int?,
    batteryPercent: Float,
    isCharging: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val badgeBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Subtle Apple-style part identifier above the battery bar (L/R pill or mini case silhouette)
        if (badgeLabel != null) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryTextColor,
                    lineHeight = 11.sp,
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
        } else if (miniIconRes != null) {
            Image(
                painter = painterResource(miniIconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.height(7.dp))
        }

        // Authentic iOS horizontal battery glyph with animated fill & charging bolt
        AppleBatteryBar(
            percent = batteryPercent,
            isCharging = isCharging,
            isDark = isDark,
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Tabular percentage matching SF Pro numerals
        Text(
            text = formatBatteryPercent(context, batteryPercent),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                fontFeatureSettings = "tnum",
            ),
            color = primaryTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Authentic iOS horizontal battery glyph: crisp rounded capsule, right terminal nub,
 * smooth animated fill bar, and optional charging lightning bolt overlay.
 */
@Composable
private fun AppleBatteryBar(
    percent: Float,
    isCharging: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val isKnown = percent >= 0f && percent <= 1f
    val targetFraction = if (isKnown) percent.coerceIn(0f, 1f) else 0f

    val animatedFill by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(
            durationMillis = 680,
            delayMillis = 150,
            easing = AppleSettleEasing,
        ),
        label = "appleBatteryFill",
    )

    val fillColor = when {
        !isKnown -> Color.Transparent
        isCharging -> AppleGreen
        percent <= 0.10f -> AppleRed
        percent <= 0.20f -> AppleAmber
        else -> AppleGreen
    }
    val outlineColor = if (isDark) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.22f)
    val trackColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f)
    val boltTint = if (isCharging) {
        if (isDark) Color.Black else Color.White
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .width(38.dp)
            .height(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 1.3.dp.toPx()
            val nubWidth = 2.6.dp.toPx()
            val nubHeight = size.height * 0.40f
            val nubGap = 1.5.dp.toPx()
            val bodyWidth = size.width - nubWidth - nubGap
            val corner = 4.2.dp.toPx()

            // Track background
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(bodyWidth - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(corner, corner),
            )

            // Crisp battery shell outline
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(bodyWidth - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokePx),
            )

            // Positive terminal nub on right
            val nubPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = bodyWidth + nubGap,
                        top = (size.height - nubHeight) / 2f,
                        right = bodyWidth + nubGap + nubWidth,
                        bottom = (size.height + nubHeight) / 2f,
                        topRightCornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        bottomRightCornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    )
                )
            }
            drawPath(path = nubPath, color = outlineColor)

            // Animated inner fill level
            if (isKnown && animatedFill > 0.01f) {
                val inset = strokePx + 1.4.dp.toPx()
                val maxFillWidth = (bodyWidth - inset * 2f).coerceAtLeast(0f)
                val fillWidth = (maxFillWidth * animatedFill).coerceAtLeast(3.dp.toPx().coerceAtMost(maxFillWidth))
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(inset, inset),
                    size = Size(fillWidth, size.height - inset * 2f),
                    cornerRadius = CornerRadius(2.4.dp.toPx(), 2.4.dp.toPx()),
                )
            }
        }

        if (isCharging) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                modifier = Modifier
                    .size(12.dp)
                    .offset(x = (-1.5).dp),
                tint = boltTint,
            )
        }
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
