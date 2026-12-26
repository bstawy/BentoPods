package eu.darken.capod.main.ui.overview.cards

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import eu.darken.capod.main.ui.overview.cards.components.MissingPairedDeviceBanner
import eu.darken.capod.main.ui.overview.cards.components.SignalIndicator
import eu.darken.capod.main.ui.overview.cards.components.batteryTierState
import eu.darken.capod.main.ui.overview.cards.components.carefoldCardColor
import eu.darken.capod.main.ui.overview.cards.components.carefoldDark
import eu.darken.capod.main.ui.overview.cards.components.carefoldHeroBrush
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.monitor.core.battery.BatteryEstimate
import eu.darken.capod.monitor.core.battery.batteryTier
import eu.darken.capod.monitor.core.cachedBatteryFormatted
import eu.darken.capod.monitor.core.visibleAncModes
import eu.darken.capod.pods.core.apple.aap.AapPodState
import eu.darken.capod.pods.core.apple.aap.protocol.AapSetting
import eu.darken.capod.pods.core.apple.ble.formatBatteryDurationShort
import eu.darken.capod.pods.core.apple.ble.formatBatteryPercent
import java.time.Instant
import java.util.Locale

/**
 * Home single-pod section in the mockups v4 language: no outer white wrapper or
 * duplicate header for the primary device; lime hero with connection chip,
 * illustration, percentage and state, then the teal Noise control card.
 */
@Composable
fun SinglePodsCard(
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
            SingleDeviceHeader(
                device = device,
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
            SinglePodsCardExpanded(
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
private fun SingleDeviceHeader(
    device: PodDevice,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = device.getLabel(context),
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
private fun ColumnScope.SinglePodsCardExpanded(
    device: PodDevice,
    showDebug: Boolean,
    now: Instant,
    batteryEstimate: BatteryEstimate?,
    onAncModeChange: ((AapSetting.AncMode.Value) -> Unit)?,
    onEqualizer: (() -> Unit)?,
    showEqualizerWhileOff: Boolean,
) {
    val context = LocalContext.current
    val percent = device.batteryHeadset
    val tier = batteryTier(percent)
    val onHero = if (carefoldDark()) Color.White else Carefold.Ink

    val headsetState = device.headsetChargingState
        ?: device.isHeadsetBeingCharged?.let {
            if (it) AapPodState.ChargingState.CHARGING else null
        }
    val untilCharged = batteryEstimate?.headset?.minutesUntilCharged
        ?.let { formatBatteryDurationShort(context, it) }
    val timeRemaining = batteryEstimate?.headset
        ?.let { formatBatteryDurationShort(context, it.minutesRemaining) }
    val stateLabel = when {
        headsetState == AapPodState.ChargingState.CHARGING_OPTIMIZED ->
            stringResource(R.string.pods_charging_optimized_label)
        headsetState == AapPodState.ChargingState.CHARGING ->
            untilCharged?.let { "${stringResource(R.string.pods_charging_label)} · $it" }
                ?: stringResource(R.string.pods_charging_label)
        device.isBeingWorn == true -> stringResource(R.string.pods_inear_label)
        else -> null
    }
    val subLabel = when {
        stateLabel != null && timeRemaining != null &&
            headsetState != AapPodState.ChargingState.CHARGING -> "$stateLabel · $timeRemaining"
        stateLabel != null -> stateLabel
        else -> timeRemaining
    }

    // Lime hero: connection chip, untinted illustration, percentage + state.
    Column(
        modifier = Modifier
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
                    if (device.isLive) R.string.nav_home_connected
                    else R.string.nav_home_not_connected
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (device.isLive) Carefold.Teal
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .batteryTierState(tier)
                .semantics {
                    contentDescription = context.getString(
                        R.string.pods_headset_battery_cd,
                        formatBatteryPercent(context, percent),
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(device.iconRes),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Text(
                text = formatBatteryPercent(context, percent),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = tier.textColorOrNull() ?: onHero,
                maxLines = 1,
            )
            Text(
                text = subLabel?.uppercase(Locale.ROOT) ?: " ",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.4.sp,
                ),
                color = onHero.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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

@Preview2
@Composable
private fun SinglePodsCardFullPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodMonitoredWithAap(),
        showDebug = false,
        now = SystemTimeSource.now(),
        onDeviceSettings = {},
    )
}

@Preview2
@Composable
private fun SinglePodsCardEstimatePreview() = PreviewWrapper {
    // Worn (not charging) so the "in ear" chip shows alongside the estimate.
    SinglePodsCard(
        device = MockPodDataProvider.singlePodMonitored(),
        showDebug = false,
        now = SystemTimeSource.now(),
        batteryEstimate = BatteryEstimate(
            headset = BatteryEstimate.Pod(minutesRemaining = 320, fractionPerHour = 0.09f, source = BatteryEstimate.Source.LEARNED),
        ),
        onDeviceSettings = {},
    )
}

@Preview2
@Composable
private fun SinglePodsCardWarnPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodBattery(percent = 0.20f),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun SinglePodsCardCriticalPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodBattery(percent = 0.08f),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun SinglePodsCardMinimalPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodMonitored(),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun SinglePodsCardCachedPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodCachedOnly(),
        showDebug = false,
        now = SystemTimeSource.now(),
    )
}

@Preview2
@Composable
private fun SinglePodsCardCollapsedPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodMonitored(),
        showDebug = false,
        now = SystemTimeSource.now(),
        isCollapsed = true,
        onToggleCollapse = {},
    )
}

@Preview2
@Composable
private fun SinglePodsCardMissingAddressPreview() = PreviewWrapper {
    SinglePodsCard(
        device = MockPodDataProvider.singlePodMissingPairedDevice(),
        showDebug = false,
        now = SystemTimeSource.now(),
        onEditProfile = {},
    )
}
