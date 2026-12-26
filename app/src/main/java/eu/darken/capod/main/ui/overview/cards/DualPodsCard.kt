package eu.darken.capod.main.ui.overview.cards

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.darken.capod.R
import eu.darken.capod.common.SystemTimeSource
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.compose.preview.MockPodDataProvider
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.common.theming.textColorOrNull
import eu.darken.capod.main.ui.overview.cards.components.AncModeSelector
import eu.darken.capod.main.ui.overview.cards.components.CarefoldCardShape
import eu.darken.capod.main.ui.overview.cards.components.CarefoldCircleButton
import eu.darken.capod.main.ui.overview.cards.components.CompanionLinkBanner
import eu.darken.capod.main.ui.overview.cards.components.CompactBatterySummary
import eu.darken.capod.main.ui.overview.cards.components.DebugSection
import eu.darken.capod.main.ui.overview.cards.components.DeviceConnectionBadge
import eu.darken.capod.main.ui.overview.cards.components.EqualizerRow
import eu.darken.capod.main.ui.overview.cards.components.HeroUnit
import eu.darken.capod.main.ui.overview.cards.components.MissingPairedDeviceBanner
import eu.darken.capod.main.ui.overview.cards.components.PodsIllustrationHero
import eu.darken.capod.main.ui.overview.cards.components.SignalIndicator
import eu.darken.capod.main.ui.overview.cards.components.TickRingGauge
import eu.darken.capod.main.ui.overview.cards.components.carefoldCardColor
import eu.darken.capod.main.ui.overview.cards.components.carefoldPeriwinkle
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.monitor.core.battery.BatteryEstimate
import eu.darken.capod.monitor.core.battery.CaseCharges
import eu.darken.capod.monitor.core.battery.batteryTier
import eu.darken.capod.monitor.core.battery.caseCharges
import eu.darken.capod.monitor.core.batteryCaseReading
import eu.darken.capod.monitor.core.cachedBatteryFormatted
import eu.darken.capod.monitor.core.visibleAncModes
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.aap.AapPodState
import eu.darken.capod.pods.core.apple.aap.protocol.AapSetting
import eu.darken.capod.pods.core.apple.ble.devices.DualApplePods
import eu.darken.capod.pods.core.apple.ble.devices.DualApplePods.LidState
import eu.darken.capod.pods.core.apple.ble.devices.HasPodStyle
import eu.darken.capod.pods.core.apple.ble.formatBatteryDurationShort
import eu.darken.capod.pods.core.apple.ble.formatBatteryPercent
import java.time.Instant

/**
 * Home device section, mockups v4 layout: no outer white wrapper and no duplicate
 * header (the top pill in OverviewScreen names the primary device). The lime hero
 * carries the trio with percentages/states, then the periwinkle case-charges +
 * white Overall bento row, then the teal Noise control card.
 * [showHeader] keeps a compact identity row for collapsed/secondary/unmatched
 * devices so their label and device-settings action stay reachable.
 */
@Composable
fun DualPodsCard(
    device: PodDevice,
    isPro: Boolean = true,
    showDebug: Boolean,
    now: Instant,
    isCollapsed: Boolean = false,
    batteryEstimate: BatteryEstimate? = null,
    onToggleCollapse: (() -> Unit)? = null,
    onAncModeChange: ((AapSetting.AncMode.Value) -> Unit)? = null,
    onEqualizer: (() -> Unit)? = null,
    showEqualizerWhileOff: Boolean = true,
    onUpgrade: (() -> Unit)? = null,
    onDeviceSettings: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onLinkCompanion: (() -> Unit)? = null,
    companionLinkRequiredForVolume: Boolean = false,
    onDismissCompanionLink: (() -> Unit)? = null,
    showHeader: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .animateContentSize(),
    ) {
        if (showHeader || isCollapsed) {
            DualDeviceHeader(
                device = device,
                showDebug = showDebug,
                onToggleCollapse = onToggleCollapse,
                onDeviceSettings = onDeviceSettings,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (!isCollapsed
            && device.profileId != null
            && !device.hasSelectedPairedDevice
            && onEditProfile != null
        ) {
            MissingPairedDeviceBanner(onClick = onEditProfile)
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (onLinkCompanion != null) {
            CompanionLinkBanner(
                requiredForVolume = companionLinkRequiredForVolume,
                onClick = onLinkCompanion,
                onDismiss = onDismissCompanionLink,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (isCollapsed) {
            Surface(
                shape = CarefoldCardShape,
                color = carefoldCardColor(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    CompactBatterySummary(device = device)
                }
            }
        } else {
            DualPodsCardExpanded(
                device = device,
                showDebug = showDebug,
                now = now,
                batteryEstimate = batteryEstimate,
                onAncModeChange = onAncModeChange,
                onEqualizer = onEqualizer,
                showEqualizerWhileOff = showEqualizerWhileOff,
            )
        }
    }
}

/** Compact identity pill for secondary/collapsed/unmatched devices. */
@Composable
private fun DualDeviceHeader(
    device: PodDevice,
    showDebug: Boolean,
    onToggleCollapse: (() -> Unit)?,
    onDeviceSettings: (() -> Unit)?,
) {
    val context = LocalContext.current
    Surface(
        shape = CircleShape,
        color = carefoldCardColor(),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onToggleCollapse != null) Modifier.clickable(onClick = onToggleCollapse)
                else Modifier
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Image(
                painter = painterResource(device.iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = device.label ?: "?",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    SignalIndicator(
                        signalQuality = device.rssiQuality,
                        isLive = device.isLive,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                val deviceLabel = buildString {
                    append(device.getLabel(context))
                    val podStyle = device.ble as? HasPodStyle
                    if (podStyle != null && showDebug) {
                        append(" (${podStyle.podStyle.getColor(context)})")
                    }
                    val dualApple = device.ble as? DualApplePods
                    if (dualApple != null && showDebug) {
                        append(" [${dualApple.primaryPod.name}]")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = deviceLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    DeviceConnectionBadge(
                        state = device.connectionState,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            if (device.profileId != null && onDeviceSettings != null) {
                CarefoldCircleButton(
                    icon = BentoIcons.SlidersHorizontal,
                    contentDescription = stringResource(R.string.device_settings_open_cd),
                    onClick = onDeviceSettings,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.DualPodsCardExpanded(
    device: PodDevice,
    showDebug: Boolean,
    now: Instant,
    batteryEstimate: BatteryEstimate?,
    onAncModeChange: ((AapSetting.AncMode.Value) -> Unit)?,
    onEqualizer: (() -> Unit)?,
    showEqualizerWhileOff: Boolean,
) {
    val context = LocalContext.current

    @Composable
    fun podStateLabel(
        chargingState: AapPodState.ChargingState?,
        isInEar: Boolean,
        showEarDetection: Boolean,
        isMicrophone: Boolean,
        showMicrophone: Boolean,
        timeRemaining: String?,
        untilCharged: String?,
    ): String? {
        val state = when {
            chargingState == AapPodState.ChargingState.CHARGING_OPTIMIZED ->
                stringResource(R.string.pods_charging_optimized_label)
            chargingState == AapPodState.ChargingState.CHARGING ->
                untilCharged?.let { "${stringResource(R.string.pods_charging_label)} · $it" }
                    ?: stringResource(R.string.pods_charging_label)
            showEarDetection && isInEar -> stringResource(R.string.pods_inear_label)
            showMicrophone && isMicrophone -> stringResource(R.string.pods_microphone_label)
            else -> null
        }
        return when {
            state != null && timeRemaining != null &&
                chargingState != AapPodState.ChargingState.CHARGING -> "$state · $timeRemaining"
            state != null -> state
            else -> timeRemaining
        }
    }

    @Composable
    fun heroUnit(
        iconRes: Int,
        batteryPercent: Float,
        stateLabel: String?,
        gaugeLabelRes: Int,
    ): HeroUnit {
        val tier = batteryTier(batteryPercent)
        return HeroUnit(
            iconRes = iconRes,
            percentText = formatBatteryPercent(context, batteryPercent),
            stateLabel = stateLabel,
            gaugeDescription = stringResource(
                gaugeLabelRes,
                formatBatteryPercent(context, batteryPercent),
            ),
            tier = tier,
            percentColor = tier.textColorOrNull(),
        )
    }

    // Hero trio, left / case / right (mockups v4), percentages + states underneath.
    val units = buildList {
        add(
            heroUnit(
                iconRes = device.leftPodIcon,
                batteryPercent = device.batteryLeft,
                stateLabel = podStateLabel(
                    chargingState = device.leftPodChargingState
                        ?: device.isLeftPodCharging?.let {
                            if (it) AapPodState.ChargingState.CHARGING else null
                        },
                    isInEar = device.isLeftInEar ?: false,
                    showEarDetection = device.hasEarDetection && device.hasDualPods,
                    isMicrophone = device.isLeftPodMicrophone ?: false,
                    showMicrophone = device.hasDualMicrophone,
                    timeRemaining = batteryEstimate?.left?.let {
                        formatBatteryDurationShort(context, it.minutesRemaining)
                    },
                    untilCharged = batteryEstimate?.left?.minutesUntilCharged?.let {
                        formatBatteryDurationShort(context, it)
                    },
                ),
                gaugeLabelRes = R.string.pods_left_battery_cd,
            )
        )
        if (device.hasCase) {
            add(
                heroUnit(
                    iconRes = device.caseIcon,
                    batteryPercent = device.batteryCase,
                    stateLabel = podStateLabel(
                        chargingState = device.caseChargingState
                            ?: device.isCaseCharging?.let {
                                if (it) AapPodState.ChargingState.CHARGING else null
                            },
                        isInEar = false,
                        showEarDetection = false,
                        isMicrophone = false,
                        showMicrophone = false,
                        timeRemaining = when (device.caseLidState) {
                            LidState.OPEN -> stringResource(R.string.pods_case_status_open_label)
                            LidState.CLOSED -> stringResource(R.string.pods_case_status_closed_label)
                            else -> null
                        },
                        untilCharged = null,
                    ),
                    gaugeLabelRes = R.string.pods_case_battery_cd,
                )
            )
        }
        add(
            heroUnit(
                iconRes = device.rightPodIcon,
                batteryPercent = device.batteryRight,
                stateLabel = podStateLabel(
                    chargingState = device.rightPodChargingState
                        ?: device.isRightPodCharging?.let {
                            if (it) AapPodState.ChargingState.CHARGING else null
                        },
                    isInEar = device.isRightInEar ?: false,
                    showEarDetection = device.hasEarDetection && device.hasDualPods,
                    isMicrophone = device.isRightPodMicrophone ?: false,
                    showMicrophone = device.hasDualMicrophone,
                    timeRemaining = batteryEstimate?.right?.let {
                        formatBatteryDurationShort(context, it.minutesRemaining)
                    },
                    untilCharged = batteryEstimate?.right?.minutesUntilCharged?.let {
                        formatBatteryDurationShort(context, it)
                    },
                ),
                gaugeLabelRes = R.string.pods_right_battery_cd,
            )
        )
    }
    PodsIllustrationHero(
        units = units,
        isConnected = device.isLive,
    )

    val charges = if (device.hasCase) {
        caseCharges(device.model.caseSpec, device.batteryCaseReading)
    } else {
        null
    }
    // Bento row: periwinkle case-charges card + white tick-ring Overall card,
    // equal height (mockups v4).
    val knownLevels = listOf(device.batteryLeft, device.batteryRight, device.batteryCase)
        .filter { it.isFinite() && it >= 0f }
    if (charges != null || knownLevels.isNotEmpty()) {
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (charges != null) {
                Surface(
                    shape = CarefoldCardShape,
                    color = carefoldPeriwinkle(),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CaseChargesLine(charges = charges)
                    }
                }
            }
            if (knownLevels.isNotEmpty()) {
                val overall = knownLevels.average().toFloat()
                Surface(
                    shape = CarefoldCardShape,
                    color = carefoldCardColor(),
                    modifier = Modifier
                        .then(
                            if (charges != null) Modifier.width(128.dp)
                            else Modifier.weight(1f)
                        )
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        TickRingGauge(
                            progress = overall.coerceIn(0f, 1f),
                            size = 86.dp,
                            activeColor = Carefold.Mint,
                        ) {
                            Text(
                                text = "${(overall.coerceIn(0f, 1f) * 100).toInt()}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.home_overall_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    // Cached battery indicator
    if (device.isBatteryCached && !device.isLive) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.battery_cached_label, device.cachedBatteryFormatted(now)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End),
        )
    }

    // Teal Noise control card with the real mode selector (mockups v4)
    val ancMode = device.ancMode
    if (device.isAapConnected && device.hasAncControl && ancMode != null) {
        Spacer(modifier = Modifier.height(14.dp))
        AncModeSelector(
            currentMode = ancMode.current,
            supportedModes = device.visibleAncModes,
            onModeSelected = { onAncModeChange?.invoke(it) },
            pendingMode = device.pendingAncMode,
            homeStyle = true,
        )
    }

    val customEq = device.customEq
    if (device.isAapConnected && customEq != null && (customEq.enabled || showEqualizerWhileOff)) {
        Spacer(modifier = Modifier.height(12.dp))
        EqualizerRow(eq = customEq, onClick = onEqualizer)
    }

    // Debug info
    if (showDebug) {
        DebugSection(rawDataHex = device.rawDataHex)
    }
}

/**
 * Periwinkle case-charges card content (mockups v4): small label, "~2 more" in
 * huge type, lime "Full charges" chip. The full sentence stays as the content
 * description and the adequacy as the state description, so no information is
 * lost versus the old one-line text.
 */
@Composable
private fun CaseChargesLine(
    charges: CaseCharges,
    modifier: Modifier = Modifier,
) {
    val fullText = when (charges.display) {
        CaseCharges.Display.EMPTY -> stringResource(R.string.battery_case_charges_empty)
        CaseCharges.Display.LESS_THAN_ONE -> stringResource(R.string.battery_case_charges_less_than_one)
        CaseCharges.Display.UNCERTAIN -> stringResource(R.string.battery_case_charges_uncertain)
        CaseCharges.Display.AT_LEAST -> pluralStringResource(
            R.plurals.battery_case_charges_at_least,
            charges.count,
            charges.count,
        )
        CaseCharges.Display.APPROXIMATE -> pluralStringResource(
            R.plurals.battery_case_charges_approx,
            charges.count,
            charges.count,
        )
    }
    val shortText = when (charges.display) {
        CaseCharges.Display.EMPTY -> stringResource(R.string.home_case_charges_empty_short)
        CaseCharges.Display.LESS_THAN_ONE -> stringResource(R.string.home_case_charges_less_than_one_short)
        CaseCharges.Display.UNCERTAIN -> stringResource(R.string.home_case_charges_uncertain_short)
        CaseCharges.Display.AT_LEAST -> stringResource(
            R.string.home_case_charges_at_least_short,
            charges.count,
        )
        CaseCharges.Display.APPROXIMATE -> stringResource(
            R.string.home_case_charges_approx_short,
            charges.count,
        )
    }
    // The same visible count can be adequate or not depending on how coarse the reading was, so
    // the adequacy needs its own announcement rather than riding on the case battery's state.
    val state = when (charges.adequacy) {
        CaseCharges.Adequacy.ENOUGH -> stringResource(R.string.battery_case_charges_state_enough_cd)
        CaseCharges.Adequacy.NOT_ENOUGH -> stringResource(R.string.battery_case_charges_state_not_enough_cd)
        CaseCharges.Adequacy.UNCERTAIN -> stringResource(R.string.battery_case_charges_state_uncertain_cd)
    }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.home_case_charges_label),
            style = MaterialTheme.typography.bodyMedium,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
        )
        Text(
            text = shortText,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = (-0.5).sp,
            ),
            color = androidx.compose.ui.graphics.Color.White,
            maxLines = 1,
            modifier = Modifier
                .padding(vertical = 6.dp)
                .semantics {
                    contentDescription = fullText
                    stateDescription = state
                },
        )
        Surface(
            shape = CircleShape,
            color = Carefold.Lime,
        ) {
            Text(
                text = stringResource(R.string.home_full_charges_chip),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Carefold.Ink,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

@Preview2
@Composable
private fun DualPodsCardFullPreview() = PreviewWrapper {
    DualPodsCard(
        device = MockPodDataProvider.dualPodFullyLoaded(),
        showDebug = false,
        now = SystemTimeSource.now(),
        isPro = false,
        batteryEstimate = BatteryEstimate(
            left = BatteryEstimate.Pod(minutesRemaining = 135, fractionPerHour = 0.18f, source = BatteryEstimate.Source.LIVE),
            right = BatteryEstimate.Pod(minutesRemaining = 122, fractionPerHour = 0.20f, source = BatteryEstimate.Source.LIVE),
        ),
        onDeviceSettings = {},
    )
}

@Preview2
@Composable
private fun DualPodsCardEstimateLearnedPreview() = PreviewWrapper {
    // LEARNED: rate seeded from persisted history on reconnect, before this session has gathered
    // enough live samples.
    DualPodsCard(
        device = MockPodDataProvider.dualPodFullyLoaded(),
        showDebug = false,
        now = SystemTimeSource.now(),
        isPro = false,
        batteryEstimate = BatteryEstimate(
            left = BatteryEstimate.Pod(minutesRemaining = 92, fractionPerHour = 0.27f, source = BatteryEstimate.Source.LEARNED),
            right = BatteryEstimate.Pod(minutesRemaining = 100, fractionPerHour = 0.25f, source = BatteryEstimate.Source.LEARNED),
        ),
        onDeviceSettings = {},
    )
}

@Preview2
@Composable
private fun DualPodsCardEstimateProvisionalPreview() = PreviewWrapper {
    // SPEC: rated estimate shown immediately on connect, before any drain has been measured.
    DualPodsCard(
        device = MockPodDataProvider.dualPodFullyLoaded(),
        showDebug = false,
        now = SystemTimeSource.now(),
        isPro = false,
        batteryEstimate = BatteryEstimate(
            left = BatteryEstimate.Pod(minutesRemaining = 360, fractionPerHour = 0.167f, source = BatteryEstimate.Source.SPEC),
            right = BatteryEstimate.Pod(minutesRemaining = 360, fractionPerHour = 0.167f, source = BatteryEstimate.Source.SPEC),
        ),
        onDeviceSettings = {},
    )
}

@Preview2
@Composable
private fun DualPodsCardWarnPreview() = PreviewWrapper {
    // Case at 30% of a 4.0-charge spec: even the bottom of the decile band clears a full charge.
    DualPodsCard(
        device = MockPodDataProvider.dualPodBatteries(left = 0.22f, right = 0.18f, case = 0.30f),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardCriticalPreview() = PreviewWrapper {
    // Case at 10%: the whole band stays under a full charge.
    DualPodsCard(
        device = MockPodDataProvider.dualPodBatteries(left = 0.10f, right = 0.05f, case = 0.10f),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardCaseChargesUncertainPreview() = PreviewWrapper {
    // Case at 20%: the decile band straddles a full charge, so the line makes no claim.
    DualPodsCard(
        device = MockPodDataProvider.dualPodBatteries(case = 0.20f),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardCaseWithoutSpecPreview() = PreviewWrapper {
    // PowerBeats Pro has a case, but Apple publishes no figures for it, so there is no line.
    DualPodsCard(
        device = MockPodDataProvider.dualPodBatteries(
            case = 0.60f,
            model = PodModel.POWERBEATS_PRO,
            label = "PowerBeats Pro",
        ),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardMinimalPreview() = PreviewWrapper {
    DualPodsCard(
        device = MockPodDataProvider.dualPodMonitored(),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardCachedPreview() = PreviewWrapper {
    DualPodsCard(
        device = MockPodDataProvider.dualPodCachedOnly(),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun DualPodsCardCollapsedPreview() = PreviewWrapper {
    DualPodsCard(
        device = MockPodDataProvider.dualPodMonitored(),
        showDebug = false,
        now = SystemTimeSource.now(),
        isCollapsed = true,
        onToggleCollapse = {},
    )
}

@Preview2
@Composable
private fun DualPodsCardMissingAddressPreview() = PreviewWrapper {
    DualPodsCard(
        device = MockPodDataProvider.dualPodMissingPairedDevice(),
        showDebug = false,
        now = SystemTimeSource.now(),
        onEditProfile = {},
    )
}
