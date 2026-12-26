package eu.darken.capod.main.ui.overview

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.main.ui.overview.cards.components.CarefoldCircleButton
import eu.darken.capod.main.ui.overview.cards.components.carefoldBackgroundBrush
import eu.darken.capod.main.ui.overview.cards.components.carefoldCardColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.darken.capod.R
import eu.darken.capod.common.SystemTimeSource
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.compose.plus
import eu.darken.capod.common.compose.preview.MockPodDataProvider
import eu.darken.capod.common.debug.logging.Logging.Priority.WARN
import eu.darken.capod.common.debug.logging.log
import eu.darken.capod.common.debug.logging.logTag
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.hasApiLevel
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.permissions.Permission
import eu.darken.capod.common.upgrade.UpgradeRepo
import eu.darken.capod.main.core.MonitorMode
import eu.darken.capod.main.ui.overview.cards.BackgroundMonitoringOffCard
import eu.darken.capod.main.ui.overview.cards.BluetoothDisabledCard
import eu.darken.capod.main.ui.overview.cards.DeviceLimitUpgradeCard
import eu.darken.capod.main.ui.overview.cards.DualPodsCard
import eu.darken.capod.main.ui.overview.cards.MonitoringActiveCard
import eu.darken.capod.main.ui.overview.cards.NoProfilesCard
import eu.darken.capod.main.ui.overview.cards.PermissionCard
import eu.darken.capod.main.ui.overview.cards.ReactionsMovedHintCard
import eu.darken.capod.main.ui.overview.cards.ReviewCard
import eu.darken.capod.main.ui.overview.cards.SinglePodsCard
import eu.darken.capod.main.ui.overview.cards.TroubleshootSuggestionCard
import eu.darken.capod.main.ui.overview.cards.UnknownPodDeviceCard
import eu.darken.capod.main.ui.overview.cards.UnmatchedDevicesCard
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.monitor.core.battery.BatteryEstimate
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.aap.protocol.AapSetting
import eu.darken.capod.profiles.core.DeviceProfile
import java.time.Instant

internal fun profiledDeviceKey(
    device: PodDevice,
    index: Int,
    duplicateProfileIds: Set<String>,
): String {
    val pid = requireNotNull(device.profileId)
    return if (pid !in duplicateProfileIds) {
        "profiled:$pid"
    } else {
        "profiled:$pid:${device.identifier ?: "idx:$index"}"
    }
}

internal fun unmatchedDeviceKey(device: PodDevice, index: Int): String =
    "unmatched:${device.identifier ?: "idx:$index"}"

private val TAG = logTag("Overview", "Screen")

@Composable
fun OverviewScreenHost(vm: OverviewViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val offRejectedMessage = stringResource(R.string.device_settings_anc_off_rejected_message)
    val ancNotConfirmedMessage = stringResource(R.string.anc_mode_not_confirmed_message)
    val companionLinkFailedMessage = stringResource(R.string.overview_companion_link_failed_message)

    // Collect workerAutolaunch passively to keep it active
    LaunchedEffect(Unit) {
        vm.workerAutolaunch.collect {}
    }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                OverviewViewModel.Event.OffModeRejectedByDevice -> {
                    snackbarHostState.showSnackbar(offRejectedMessage)
                }

                OverviewViewModel.Event.AncModeNotConfirmedByDevice -> {
                    snackbarHostState.showSnackbar(ancNotConfirmedMessage)
                }

                OverviewViewModel.Event.CompanionLinkFailed -> {
                    snackbarHostState.showSnackbar(companionLinkFailedMessage)
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        vm.onPermissionResult()
    }

    // Settings-based permissions return here, and a linked device's presence changes the battery
    // optimization exemption while CAPod is in the background.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.refreshCompanionLinks()
        vm.onResumeRecheck()
    }

    // Handle permission request events
    LaunchedEffect(Unit) {
        vm.requestPermissionEvent.collect { permission ->
            when (permission) {
                Permission.IGNORE_BATTERY_OPTIMIZATION -> {
                    val batteryList = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    val appDetails = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri(),
                    )
                    // From Android 12 the choice ("Unrestricted") sits on the app's own battery page, reached via app info.
                    val candidates = if (hasApiLevel(Build.VERSION_CODES.S)) {
                        listOf(appDetails, batteryList)
                    } else {
                        listOf(batteryList, appDetails)
                    }
                    val opened = candidates.any { intent ->
                        try {
                            context.startActivity(intent)
                            true
                        } catch (e: ActivityNotFoundException) {
                            false
                        } catch (e: SecurityException) {
                            false
                        }
                    }
                    if (!opened) log(TAG, WARN) { "No battery optimization settings screen available" }
                }

                Permission.SYSTEM_ALERT_WINDOW -> {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:${context.packageName}".toUri()
                        )
                    )
                }

                else -> {
                    permissionLauncher.launch(permission.permissionId)
                }
            }
        }
    }

    val companionLinkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val launchFailed = result.resultCode == Activity.RESULT_CANCELED &&
                result.data?.hasExtra(ActivityResultContracts.StartIntentSenderForResult.EXTRA_SEND_INTENT_EXCEPTION) == true
        vm.onCompanionLinkResult(launchFailed)
    }

    LaunchedEffect(Unit) {
        vm.requestCompanionLinkEvent.collect { consent ->
            if (vm.isCompanionLinkCurrent(consent)) {
                companionLinkLauncher.launch(IntentSenderRequest.Builder(consent.intentSender).build())
            }
        }
    }

    val state by vm.state.collectAsStateWithLifecycle(initialValue = null)
    val currentState = state ?: return

    // Play's in-app review flow needs a hosting Activity. Without one the card still renders, but
    // with its review action disabled instead of silently doing nothing.
    val activity = context as? Activity

    OverviewScreen(
        state = currentState,
        snackbarHostState = snackbarHostState,
        onRequestPermission = { vm.requestPermission(it) },
        onLinkCompanion = { vm.linkCompanion(it) },
        onDismissCompanionLink = { vm.dismissCompanionLink(it) },
        onBluetoothSettings = {
            try {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            } catch (_: SecurityException) {
                // Some devices require BT permission to open BT settings
            }
        },
        onManageDevices = { vm.goToDeviceManager() },
        onSettings = { vm.goToSettings() },
        onWidgets = { vm.goToWidgets() },
        onTroubleShooter = { vm.goToTroubleShooter() },
        onUpgrade = { vm.onUpgrade() },
        onToggleUnmatched = { vm.toggleUnmatchedDevices() },
        onAncModeChange = { device, mode -> vm.setAncMode(device, mode) },
        onDeviceSettings = { device ->
            if (currentState.showReactionsHint) vm.dismissReactionsHint()
            vm.goToDeviceSettings(device)
        },
        onEditProfile = { device -> vm.goToEditProfile(device) },
        onEqualizer = { device -> vm.goToEqualizer(device) },
        onToggleDeviceExpansion = { device ->
            device.profileId?.let { vm.toggleDeviceExpansion(it) }
        },
        onSetupPairedDevice = {
            currentState.soleProfileId?.let { vm.goToEditProfile(it) } ?: vm.goToDeviceManager()
        },
        onReviewNow = activity?.let { host -> { vm.reviewNow(host) } },
        onReviewDismiss = { vm.reviewDismiss() },
    )
}

@Composable
fun OverviewScreen(
    state: OverviewViewModel.State,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onRequestPermission: (Permission) -> Unit,
    onLinkCompanion: (DeviceProfile) -> Unit = {},
    onDismissCompanionLink: (DeviceProfile) -> Unit = {},
    onBluetoothSettings: () -> Unit,
    onManageDevices: () -> Unit,
    onSettings: () -> Unit,
    onWidgets: () -> Unit = {},
    onTroubleShooter: () -> Unit = {},
    onUpgrade: () -> Unit,
    onToggleUnmatched: () -> Unit,
    onAncModeChange: (PodDevice, AapSetting.AncMode.Value) -> Unit = { _, _ -> },
    onDeviceSettings: (PodDevice) -> Unit = {},
    onEqualizer: (PodDevice) -> Unit = {},
    onEditProfile: (PodDevice) -> Unit = {},
    onToggleDeviceExpansion: (PodDevice) -> Unit = {},
    onSetupPairedDevice: () -> Unit = {},
    onReviewNow: (() -> Unit)? = null,
    onReviewDismiss: () -> Unit = {},
) {
    // Carefold pale gradient background (dark variant in dark theme)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(carefoldBackgroundBrush()),
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            // Adaptive pill nav, icons only (mockups v4); labels stay as
            // content descriptions for accessibility.
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = carefoldCardColor(),
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 26.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HomeNavItem(
                        icon = BentoIcons.Home,
                        label = stringResource(R.string.nav_home_label),
                        selected = true,
                        onClick = {},
                    )
                    HomeNavItem(
                        icon = BentoIcons.Headphones,
                        label = stringResource(R.string.nav_device_label),
                        selected = false,
                        onClick = {
                            val first = state.visibleProfiledDevices.firstOrNull()
                            if (first != null) onDeviceSettings(first) else onManageDevices()
                        },
                    )
                    HomeNavItem(
                        icon = BentoIcons.LayoutGrid,
                        label = stringResource(R.string.nav_widget_label),
                        selected = false,
                        onClick = onWidgets,
                    )
                    HomeNavItem(
                        icon = BentoIcons.SlidersHorizontal,
                        label = stringResource(R.string.settings_general_label),
                        selected = false,
                        onClick = onSettings,
                    )
                }
            }
        },
        topBar = {
            // Mockups v4 top row: white device pill (grow) + circular icon buttons.
            // No device switcher exists, so the pill only becomes tappable (chevron,
            // opens device manager) when more than one device is visible; the two
            // circles carry the existing Bluetooth and device-settings actions.
            val firstDevice = state.visibleProfiledDevices.firstOrNull()
            val pillLabel = firstDevice?.label
                ?: firstDevice?.model?.label
                ?: state.profiles.firstOrNull()?.label
                ?: stringResource(R.string.nav_home_title)
            val multipleDevices = state.visibleProfiledDevices.size > 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = carefoldCardColor(),
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (multipleDevices) {
                                Modifier.clickable(onClick = onManageDevices)
                            } else {
                                Modifier
                            }
                        ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = pillLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (multipleDevices) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = BentoIcons.ChevronDown,
                                contentDescription = stringResource(R.string.general_manage_devices_action),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                val btState = state.bluetoothIconState
                CarefoldCircleButton(
                    icon = BentoIcons.Bluetooth,
                    contentDescription = stringResource(
                        when (btState) {
                            OverviewViewModel.BluetoothIconState.DISABLED ->
                                R.string.overview_bluetooth_disabled_icon_cd
                            OverviewViewModel.BluetoothIconState.CONNECTED ->
                                R.string.overview_bluetooth_connected_icon_cd
                            OverviewViewModel.BluetoothIconState.NEARBY ->
                                R.string.overview_bluetooth_nearby_icon_cd
                            else -> R.string.overview_bluetooth_open_cd
                        }
                    ),
                    onClick = onBluetoothSettings,
                    tint = if (btState == OverviewViewModel.BluetoothIconState.DISABLED) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )

                CarefoldCircleButton(
                    icon = BentoIcons.SlidersHorizontal,
                    contentDescription = stringResource(
                        if (firstDevice?.profileId != null) R.string.device_settings_open_cd
                        else R.string.general_manage_devices_action
                    ),
                    onClick = {
                        if (firstDevice?.profileId != null) onDeviceSettings(firstDevice)
                        else onManageDevices()
                    },
                )

                // Upgrade/donate stays reachable on free tiers as an extra circle.
                val info = state.upgradeInfo
                when {
                    info.type == UpgradeRepo.Type.GPLAY && !info.isPro -> {
                        CarefoldCircleButton(
                            icon = Icons.TwoTone.Stars,
                            contentDescription = stringResource(R.string.general_upgrade_action),
                            onClick = onUpgrade,
                        )
                    }

                    info.type == UpgradeRepo.Type.FOSS && !info.isPro -> {
                        CarefoldCircleButton(
                            icon = Icons.TwoTone.Stars,
                            contentDescription = stringResource(R.string.general_donate_action),
                            onClick = onUpgrade,
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding + PaddingValues(top = 10.dp, bottom = 16.dp),
        ) {
            // 1. Permission cards
            items(
                items = state.permissions.sortedByDescending { it.isScanBlocking },
                key = { it.permissionId },
            ) { permission ->
                PermissionCard(
                    permission = permission,
                    onRequest = onRequestPermission,
                )
            }

            // 2. Bluetooth disabled card
            if (!state.isBluetoothEnabled && !state.isScanBlocked) {
                item(key = "bluetooth_disabled") {
                    BluetoothDisabledCard()
                }
            }

            // 3. No profiles card
            if (state.profiles.isEmpty() && !state.isScanBlocked && state.isBluetoothEnabled) {
                item(key = "no_profiles") {
                    NoProfilesCard(onManageDevices = onManageDevices)
                }
            }

            // 3b. Review prompt, only shown while no higher priority card is on screen
            if (state.showReviewCard) {
                item(key = "review") {
                    ReviewCard(
                        onReview = onReviewNow,
                        onDismiss = onReviewDismiss,
                    )
                }
            }

            // 4. Profiled device cards (limited to 1 for free users)
            if (!state.isScanBlocked && state.isBluetoothEnabled) {
                if (state.monitoringStatus == OverviewViewModel.MonitoringStatus.BACKGROUND_OFF) {
                    item(key = "monitoring_off") {
                        BackgroundMonitoringOffCard(onSetupPairedDevice = onSetupPairedDevice)
                    }
                }

                if (state.showReactionsHint && state.visibleProfiledDevices.isNotEmpty()) {
                    item(key = "reactions_hint") {
                        ReactionsMovedHintCard()
                    }
                }

                val duplicateProfileIds = state.visibleProfiledDevices
                    .mapNotNull { it.profileId }
                    .groupingBy { it }
                    .eachCount()
                    .filterValues { it > 1 }
                    .keys
                itemsIndexed(
                    items = state.visibleProfiledDevices,
                    key = { index, device -> profiledDeviceKey(device, index, duplicateProfileIds) },
                ) { index, device ->
                    val isCollapsed = !state.isExpanded(device, index)
                    val isToggleable = state.isToggleable(device, index)
                    val linkPrompt = state.companionLinkPromptFor(device)
                    PodDeviceCard(
                        device = device,
                        isPro = state.upgradeInfo.isPro,
                        showDebug = state.isDebug,
                        now = state.now,
                        isCollapsed = isCollapsed,
                        showHeader = index > 0,
                        batteryEstimate = state.estimateFor(device),
                        onToggleCollapse = if (isToggleable) {
                            { onToggleDeviceExpansion(device) }
                        } else null,
                        onAncModeChange = { mode -> onAncModeChange(device, mode) },
                        onUpgrade = onUpgrade,
                        onDeviceSettings = { onDeviceSettings(device) },
                        onEditProfile = { onEditProfile(device) },
                        onEqualizer = { onEqualizer(device) },
                        showEqualizerWhileOff = !state.hideEqualizerWhileOff,
                        onLinkCompanion = linkPrompt?.let { prompt -> { onLinkCompanion(prompt.profile) } },
                        companionLinkRequiredForVolume = linkPrompt?.requiredForVolume == true,
                        onDismissCompanionLink = linkPrompt
                            ?.takeIf { !it.requiredForVolume }
                            ?.let { prompt -> { onDismissCompanionLink(prompt.profile) } },
                    )
                }

                // 4b. Upgrade card when additional devices are hidden
                if (state.hiddenProfiledDeviceCount > 0) {
                    item(key = "device_limit_upgrade") {
                        DeviceLimitUpgradeCard(
                            hiddenCount = state.hiddenProfiledDeviceCount,
                            upgradeType = state.upgradeInfo.type,
                            onUpgrade = onUpgrade,
                        )
                    }
                }

                // 4c. Troubleshooter suggestion — connected via audio but no live data is reaching us
                if (state.showTroubleshootSuggestion) {
                    item(key = "troubleshoot_suggestion") {
                        TroubleshootSuggestionCard(onTroubleShooter = onTroubleShooter)
                    }
                }

                // 5. Monitoring active card
                if (state.monitoringStatus == OverviewViewModel.MonitoringStatus.SEARCHING) {
                    item(key = "monitoring_active") {
                        MonitoringActiveCard()
                    }
                }

                // 6. Unmatched devices section
                if (state.shouldShowUnmatchedSection) {
                    item(key = "unmatched_header") {
                        UnmatchedDevicesCard(
                            count = state.visibleUnmatchedDevices.size,
                            isExpanded = state.showUnmatchedDevices,
                            onToggle = onToggleUnmatched,
                        )
                    }

                    if (state.showUnmatchedDevices) {
                        itemsIndexed(
                            items = state.visibleUnmatchedDevices,
                            key = { index, device -> unmatchedDeviceKey(device, index) },
                        ) { _, device ->
                            PodDeviceCard(
                                device = device,
                                isPro = state.upgradeInfo.isPro,
                                showDebug = state.isDebug,
                                now = state.now,
                                showHeader = true,
                                onAncModeChange = { mode -> onAncModeChange(device, mode) },
                                onUpgrade = onUpgrade,
                                onDeviceSettings = { onDeviceSettings(device) },
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

/** Icon-only bottom-nav item; [label] is the accessibility name. */
@Composable
private fun HomeNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent, RoundedCornerShape(50))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun PodDeviceCard(
    device: PodDevice,
    isPro: Boolean,
    showDebug: Boolean,
    now: Instant,
    isCollapsed: Boolean = false,
    showHeader: Boolean = false,
    batteryEstimate: BatteryEstimate? = null,
    onToggleCollapse: (() -> Unit)? = null,
    onAncModeChange: (AapSetting.AncMode.Value) -> Unit,
    onUpgrade: () -> Unit,
    onDeviceSettings: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onEqualizer: (() -> Unit)? = null,
    showEqualizerWhileOff: Boolean = true,
    onLinkCompanion: (() -> Unit)? = null,
    companionLinkRequiredForVolume: Boolean = false,
    onDismissCompanionLink: (() -> Unit)? = null,
) {
    when {
        device.hasDualPods -> DualPodsCard(
            device = device, isPro = isPro, showDebug = showDebug, now = now,
            isCollapsed = isCollapsed,
            batteryEstimate = batteryEstimate,
            onToggleCollapse = onToggleCollapse,
            onAncModeChange = onAncModeChange,
            onUpgrade = onUpgrade,
            onDeviceSettings = onDeviceSettings,
            onEditProfile = onEditProfile,
            onEqualizer = onEqualizer,
            showEqualizerWhileOff = showEqualizerWhileOff,
            onLinkCompanion = onLinkCompanion,
            companionLinkRequiredForVolume = companionLinkRequiredForVolume,
            onDismissCompanionLink = onDismissCompanionLink,
            showHeader = showHeader,
        )
        device.model != PodModel.UNKNOWN -> SinglePodsCard(
            device = device, isPro = isPro, showDebug = showDebug, now = now,
            isCollapsed = isCollapsed,
            batteryEstimate = batteryEstimate,
            onToggleCollapse = onToggleCollapse,
            onAncModeChange = onAncModeChange,
            onUpgrade = onUpgrade,
            onDeviceSettings = onDeviceSettings,
            onEditProfile = onEditProfile,
            onEqualizer = onEqualizer,
            showEqualizerWhileOff = showEqualizerWhileOff,
            onLinkCompanion = onLinkCompanion,
            companionLinkRequiredForVolume = companionLinkRequiredForVolume,
            onDismissCompanionLink = onDismissCompanionLink,
            showHeader = showHeader,
        )
        else -> UnknownPodDeviceCard(device = device, showDebug = showDebug)
    }
}

@Preview2
@Composable
private fun OverviewScreenWithDevicesPreview() = PreviewWrapper {
    OverviewScreen(
        state = OverviewViewModel.State(
            now = SystemTimeSource.now(),
            permissions = emptySet(),
            devices = listOf(
                MockPodDataProvider.dualPodFullyLoaded(),
                MockPodDataProvider.singlePodMonitored(),
                MockPodDataProvider.unknownMonitored(),
            ),
            isDebug = false,
            isBluetoothEnabled = true,
            effectiveMode = MonitorMode.AUTOMATIC,
            profiles = listOf(
                MockPodDataProvider.profile("My AirPods Pro", PodModel.AIRPODS_PRO2),
                MockPodDataProvider.profile("AirPods Max", PodModel.AIRPODS_MAX),
            ),
            upgradeInfo = MockPodDataProvider.fossInfo(),
            showUnmatchedDevices = false,
            showReactionsHint = true,
            userExpandedIds = setOf("preview-single"),
            batteryEstimates = mapOf(
                "preview-dual-full" to BatteryEstimate(
                    left = BatteryEstimate.Pod(minutesRemaining = 135, fractionPerHour = 0.18f, source = BatteryEstimate.Source.LIVE),
                    right = BatteryEstimate.Pod(minutesRemaining = 122, fractionPerHour = 0.20f, source = BatteryEstimate.Source.LIVE),
                ),
                "preview-single" to BatteryEstimate(
                    headset = BatteryEstimate.Pod(minutesRemaining = 320, fractionPerHour = 0.09f, source = BatteryEstimate.Source.LEARNED),
                ),
            ),
        ),
        onRequestPermission = {},
        onBluetoothSettings = {},
        onManageDevices = {},
        onSettings = {},
        onUpgrade = {},
        onToggleUnmatched = {},
    )
}

@Preview2
@Composable
private fun OverviewScreenEmptyPreview() = PreviewWrapper {
    OverviewScreen(
        state = OverviewViewModel.State(
            now = SystemTimeSource.now(),
            permissions = emptySet(),
            devices = emptyList(),
            isDebug = false,
            isBluetoothEnabled = true,
            effectiveMode = MonitorMode.AUTOMATIC,
            profiles = listOf(MockPodDataProvider.profile("My AirPods", PodModel.AIRPODS_PRO2)),
            upgradeInfo = MockPodDataProvider.fossInfo(),
            showUnmatchedDevices = false,
        ),
        onRequestPermission = {},
        onBluetoothSettings = {},
        onManageDevices = {},
        onSettings = {},
        onUpgrade = {},
        onToggleUnmatched = {},
    )
}

@Preview2
@Composable
private fun OverviewScreenNoProfilesPreview() = PreviewWrapper {
    OverviewScreen(
        state = OverviewViewModel.State(
            now = SystemTimeSource.now(),
            permissions = emptySet(),
            devices = emptyList(),
            isDebug = false,
            isBluetoothEnabled = true,
            effectiveMode = MonitorMode.MANUAL,
            profiles = emptyList(),
            upgradeInfo = MockPodDataProvider.gplayInfo(),
            showUnmatchedDevices = false,
        ),
        onRequestPermission = {},
        onBluetoothSettings = {},
        onManageDevices = {},
        onSettings = {},
        onUpgrade = {},
        onToggleUnmatched = {},
    )
}

@Preview2
@Composable
private fun OverviewScreenBluetoothOffPreview() = PreviewWrapper {
    OverviewScreen(
        state = OverviewViewModel.State(
            now = SystemTimeSource.now(),
            permissions = emptySet(),
            devices = emptyList(),
            isDebug = false,
            isBluetoothEnabled = false,
            effectiveMode = MonitorMode.AUTOMATIC,
            profiles = listOf(MockPodDataProvider.profile("My AirPods", PodModel.AIRPODS_PRO2)),
            upgradeInfo = MockPodDataProvider.fossInfo(isPro = true),
            showUnmatchedDevices = false,
        ),
        onRequestPermission = {},
        onBluetoothSettings = {},
        onManageDevices = {},
        onSettings = {},
        onUpgrade = {},
        onToggleUnmatched = {},
    )
}

@Preview2
@Composable
private fun OverviewScreenMonitoringOffPreview() = PreviewWrapper {
    OverviewScreen(
        state = OverviewViewModel.State(
            now = SystemTimeSource.now(),
            permissions = emptySet(),
            devices = emptyList(),
            isDebug = false,
            isBluetoothEnabled = true,
            effectiveMode = MonitorMode.MANUAL,
            profiles = listOf(
                MockPodDataProvider.profile("My AirPods", PodModel.AIRPODS_PRO2, address = null),
            ),
            upgradeInfo = MockPodDataProvider.fossInfo(),
            showUnmatchedDevices = false,
        ),
        onRequestPermission = {},
        onBluetoothSettings = {},
        onManageDevices = {},
        onSettings = {},
        onUpgrade = {},
        onToggleUnmatched = {},
    )
}
