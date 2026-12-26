package eu.darken.capod.profiles.ui.creation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Check
import androidx.compose.material.icons.twotone.Delete
import androidx.compose.material.icons.twotone.DevicesOther
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.Link
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.SettingsInputAntenna
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.darken.capod.R
import eu.darken.capod.common.bluetooth.BluetoothDevice2
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.settings.SettingsSection
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.common.toHex
import eu.darken.capod.main.ui.overview.cards.components.StatusChip
import eu.darken.capod.pods.core.apple.PodModel

@Composable
fun DeviceProfileCreationScreenHost(
    profileId: String? = null,
    vm: DeviceProfileCreationViewModel = hiltViewModel(),
) {
    LaunchedEffect(Unit) { vm.initialize(profileId) }

    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    val state by vm.state.collectAsStateWithLifecycle(initialValue = null)

    var showUnsavedChangesDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(vm.showUnsavedChangesEvent) {
        vm.showUnsavedChangesEvent.collect { showUnsavedChangesDialog = true }
    }
    LaunchedEffect(vm.showDeleteConfirmationEvent) {
        vm.showDeleteConfirmationEvent.collect { showDeleteDialog = true }
    }

    BackHandler {
        vm.onBackPressed()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val companionLinkFailedMessage = stringResource(R.string.overview_companion_link_failed_message)
    val companionUnlinkFailedMessage = stringResource(R.string.profiles_device_link_unlink_failed_message)
    val companionLinkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val launchFailed = result.resultCode == Activity.RESULT_CANCELED &&
                result.data?.hasExtra(ActivityResultContracts.StartIntentSenderForResult.EXTRA_SEND_INTENT_EXCEPTION) == true
        vm.onCompanionLinkResult(launchFailed)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.refreshCompanionLinks()
    }

    LaunchedEffect(Unit) {
        vm.requestCompanionLinkEvent.collect { consent ->
            if (vm.isCompanionLinkCurrent(consent)) {
                companionLinkLauncher.launch(IntentSenderRequest.Builder(consent.intentSender).build())
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.companionLinkFailedEvent.collect { snackbarHostState.showSnackbar(companionLinkFailedMessage) }
    }

    LaunchedEffect(Unit) {
        vm.companionUnlinkFailedEvent.collect { snackbarHostState.showSnackbar(companionUnlinkFailedMessage) }
    }

    state?.let {
        DeviceProfileCreationScreen(
            state = it,
            snackbarHostState = snackbarHostState,
            onLinkCompanion = { vm.linkCompanion() },
            onUnlinkCompanion = { vm.unlinkCompanion() },
            onBack = { vm.onBackPressed() },
            onSave = { vm.saveProfile() },
            onDelete = { vm.requestDeleteProfile() },
            onNameChange = { name -> vm.updateName(name) },
            onModelChange = { model -> vm.updateModel(model) },
            onDeviceChange = { device -> vm.updateSelectedDevice(device) },
            onIdentityKeyChange = { key -> vm.updateIdentityKey(key) },
            onEncryptionKeyChange = { key -> vm.updateEncryptionKey(key) },
            onSignalQualityChange = { quality -> vm.updateMinimumSignalQuality(quality) },
            onKeyGuide = { vm.openKeyGuide() },
        )
    }

    if (showUnsavedChangesDialog) {
        UnsavedChangesDialog(
            onSave = {
                showUnsavedChangesDialog = false
                vm.saveProfile()
            },
            onDiscard = {
                showUnsavedChangesDialog = false
                vm.discardChanges()
            },
            onKeepEditing = {
                showUnsavedChangesDialog = false
            },
        )
    }

    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDelete = {
                showDeleteDialog = false
                vm.deleteProfile()
            },
            onCancel = {
                showDeleteDialog = false
            },
        )
    }
}

@Composable
fun DeviceProfileCreationScreen(
    state: DeviceProfileCreationViewModel.State,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onNameChange: (String) -> Unit,
    onModelChange: (PodModel) -> Unit,
    onDeviceChange: (BluetoothDevice2?) -> Unit,
    onIdentityKeyChange: (ByteArray?) -> Unit,
    onEncryptionKeyChange: (ByteArray?) -> Unit,
    onSignalQualityChange: (Float) -> Unit,
    onKeyGuide: () -> Unit,
    onLinkCompanion: () -> Unit = {},
    onUnlinkCompanion: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val title = if (state.isEditMode) {
        stringResource(R.string.settings_devices_label)
    } else {
        stringResource(R.string.profiles_create_title)
    }

    // Carefold: pale gradient background (dark variant in dark theme).
    val carefoldGradient = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        Carefold.DarkBackgroundGradient
    } else {
        Carefold.BackgroundGradient
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(carefoldGradient),
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
                title = {
                    // Carefold: huge title.
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-0.6).sp,
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(
                            MaterialTheme.colorScheme.surface,
                            CircleShape,
                        ),
                    ) {
                        Icon(
                            imageVector = BentoIcons.ChevronLeft,
                            contentDescription = null,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSave,
                        enabled = state.canSave,
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .background(MaterialTheme.colorScheme.surface, CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.TwoTone.Save,
                            contentDescription = stringResource(R.string.profiles_save_action),
                            tint = if (state.canSave) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            },
                        )
                    }
                    if (state.isEditMode) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .background(MaterialTheme.colorScheme.surface, CircleShape),
                        ) {
                            Icon(
                                imageVector = Icons.TwoTone.Delete,
                                contentDescription = stringResource(R.string.profiles_delete_action),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState, modifier = Modifier.imePadding()) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(vertical = 8.dp),
        ) {
            DeviceInfoCard(
                name = state.name,
                nameError = state.nameError,
                selectedModel = state.selectedModel,
                availableModels = state.availableModels,
                selectedDevice = state.selectedDevice,
                bondedDeviceItems = state.bondedDeviceItems,
                onNameChange = onNameChange,
                onModelChange = onModelChange,
                onDeviceChange = onDeviceChange,
            )

            state.deviceLink?.let { link ->
                Spacer(modifier = Modifier.height(4.dp))
                DeviceLinkCard(
                    status = link,
                    unlinkStopsAudioControl = state.unlinkStopsAudioControl,
                    onLink = onLinkCompanion,
                    onUnlink = onUnlinkCompanion,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            KeyCard(
                title = stringResource(R.string.profiles_identitykey_label),
                description = stringResource(R.string.profiles_maindevice_identitykey_explanation),
                keyValue = state.identityKey,
                onKeyChange = onIdentityKeyChange,
                onKeyGuide = onKeyGuide,
            )

            Spacer(modifier = Modifier.height(4.dp))

            KeyCard(
                title = stringResource(R.string.profiles_maindevice_encryptionkey_label),
                description = stringResource(R.string.profiles_maindevice_encryptionkey_explanation),
                keyValue = state.encryptionKey,
                onKeyChange = onEncryptionKeyChange,
                onKeyGuide = onKeyGuide,
            )

            Spacer(modifier = Modifier.height(4.dp))

            SignalQualityCard(
                minimumSignalQuality = state.minimumSignalQuality,
                onSignalQualityChange = onSignalQualityChange,
            )

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
    }
}

@Composable
private fun ProfileSectionCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    headerEnd: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Carefold: grouped white bento card (section surface, circular icon tile).
    SettingsSection(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (headerEnd != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    headerEnd()
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            content()
        }
    }
}

@Composable
private fun DeviceLinkCard(
    status: DeviceProfileCreationViewModel.DeviceLinkStatus,
    unlinkStopsAudioControl: Boolean,
    onLink: () -> Unit,
    onUnlink: () -> Unit,
) {
    val isLinked = status == DeviceProfileCreationViewModel.DeviceLinkStatus.LINKED
    var showUnlinkDialog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isLinked) { if (!isLinked) showUnlinkDialog = false }
    if (showUnlinkDialog && isLinked) {
        AlertDialog(
            onDismissRequest = { showUnlinkDialog = false },
            shape = RoundedCornerShape(Carefold.CardRadius),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(text = stringResource(R.string.profiles_device_link_unlink_title)) },
            text = {
                Text(
                    text = stringResource(
                        if (unlinkStopsAudioControl) R.string.profiles_device_link_unlink_message_volume
                        else R.string.profiles_device_link_unlink_message
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnlinkDialog = false
                        onUnlink()
                    },
                ) {
                    Text(text = stringResource(R.string.profiles_device_link_unlink_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlinkDialog = false }) {
                    Text(text = stringResource(R.string.general_cancel_action))
                }
            },
        )
    }
    ProfileSectionCard(
        icon = Icons.TwoTone.Link,
        title = stringResource(R.string.profiles_device_link_title),
        description = stringResource(
            if (isLinked) R.string.profiles_device_link_linked_description
            else R.string.profiles_device_link_unlinked_description
        ),
        headerEnd = {
            ProfileStatusChip(
                label = stringResource(
                    if (isLinked) R.string.profiles_device_link_status_linked
                    else R.string.profiles_device_link_status_not_linked
                ),
                isPositive = isLinked,
            )
        },
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.weight(1f))
            if (isLinked) {
                OutlinedButton(
                    onClick = { showUnlinkDialog = true },
                    shape = RoundedCornerShape(50),
                ) {
                    Text(text = stringResource(R.string.profiles_device_link_unlink_action))
                }
            } else {
                Button(
                    onClick = onLink,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Carefold.Lime,
                        contentColor = Carefold.Ink,
                    ),
                ) {
                    Text(text = stringResource(R.string.profiles_device_link_action))
                }
            }
        }
    }
}

@Composable
private fun ProfileStatusChip(
    label: String,
    isPositive: Boolean,
) {
    StatusChip(
        icon = if (isPositive) Icons.TwoTone.Check else null,
        label = label,
        containerColor = if (isPositive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (isPositive) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}

@Composable
private fun DeviceInfoCard(
    name: String,
    nameError: String?,
    selectedModel: PodModel?,
    availableModels: List<PodModel>,
    selectedDevice: BluetoothDevice2?,
    bondedDeviceItems: List<DeviceProfileCreationViewModel.BondedDeviceItem>,
    onNameChange: (String) -> Unit,
    onModelChange: (PodModel) -> Unit,
    onDeviceChange: (BluetoothDevice2?) -> Unit,
) {
    ProfileSectionCard(
        icon = Icons.TwoTone.DevicesOther,
        title = stringResource(R.string.profiles_basic_info_title),
        description = stringResource(R.string.profiles_basic_info_description),
    ) {
        // Name input
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(text = stringResource(R.string.profiles_name_label)) },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(text = it) } },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Model dropdown
        var modelExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = modelExpanded,
            onExpandedChange = { modelExpanded = it },
        ) {
            OutlinedTextField(
                value = selectedModel?.label ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(text = stringResource(R.string.profiles_model_label)) },
                leadingIcon = selectedModel?.let {
                    {
                        // Image, not Icon: Icon tints the illustration to a flat silhouette
                        Image(
                            painter = painterResource(it.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = modelExpanded,
                onDismissRequest = { modelExpanded = false },
            ) {
                availableModels.forEach { model ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(model.iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = model.label)
                            }
                        },
                        onClick = {
                            onModelChange(model)
                            modelExpanded = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Paired device dropdown
        var deviceExpanded by remember { mutableStateOf(false) }
        val noneLabel = stringResource(R.string.profiles_paired_device_none)
        val unknownLabel = stringResource(R.string.pods_unknown_label)
        val deviceDisplayText = if (selectedDevice != null) {
            "${selectedDevice.name ?: unknownLabel} (${selectedDevice.address})"
        } else {
            noneLabel
        }

        ExposedDropdownMenuBox(
            expanded = deviceExpanded,
            onExpandedChange = { deviceExpanded = it },
        ) {
            OutlinedTextField(
                value = deviceDisplayText,
                onValueChange = {},
                readOnly = true,
                label = { Text(text = stringResource(R.string.profiles_paired_device_label)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deviceExpanded) },
                shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = deviceExpanded,
                onDismissRequest = { deviceExpanded = false },
            ) {
                // "None" option
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(text = noneLabel)
                            Text(
                                text = stringResource(R.string.profiles_paired_device_none_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        onDeviceChange(null)
                        deviceExpanded = false
                    },
                )
                bondedDeviceItems.forEach { item ->
                    val isClaimed = item.claimedByProfile != null
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = item.device.name ?: unknownLabel,
                                    color = if (isClaimed) {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = if (isClaimed) {
                                        stringResource(R.string.profiles_paired_device_used_by, item.claimedByProfile!!)
                                    } else {
                                        item.device.address
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isClaimed) {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        },
                        enabled = !isClaimed,
                        onClick = {
                            onDeviceChange(item.device)
                            deviceExpanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyCard(
    title: String,
    description: String,
    keyValue: ByteArray?,
    onKeyChange: (ByteArray?) -> Unit,
    onKeyGuide: () -> Unit,
) {
    val keyRegex = remember { Regex("^([0-9A-Fa-f]{2}[- ]){15}[0-9A-Fa-f]{2}$") }
    val exampleKey = "FE-D0-1C-54-11-81-BC-BC-87-D2-C4-3F-31-64-5F-EE"

    var textFieldValue by rememberSaveable { mutableStateOf(keyValue?.toHex() ?: "") }
    // BentoPods: keys are masked by default; eye toggle reveals for paste verification.
    var keyVisible by rememberSaveable { mutableStateOf(false) }
    var keyError by rememberSaveable { mutableStateOf<String?>(null) }

    // Sync from external state changes (e.g. profile load)
    LaunchedEffect(keyValue) {
        val externalHex = keyValue?.toHex() ?: ""
        if (textFieldValue.replace(" ", "").replace("-", "") !=
            externalHex.replace(" ", "").replace("-", "")
        ) {
            textFieldValue = externalHex
            keyError = null
        }
    }

    val invalidFormatLabel = stringResource(R.string.profiles_key_invalid_format)
    val expectedFormatLabel = stringResource(R.string.profiles_key_expected_format, exampleKey)

    // Derive chip state from local validation, not from external keyValue
    val isConfigured = textFieldValue.isNotEmpty() && keyError == null

    ProfileSectionCard(
        icon = Icons.TwoTone.Key,
        title = title,
        description = description,
        headerEnd = {
            ProfileStatusChip(
                label = stringResource(
                    if (isConfigured) R.string.profiles_key_status_configured
                    else R.string.profiles_key_status_not_set
                ),
                isPositive = isConfigured,
            )
        },
    ) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { text ->
                textFieldValue = text
                when {
                    text.isEmpty() -> {
                        keyError = null
                        onKeyChange(null)
                    }

                    text.matches(keyRegex) -> {
                        keyError = null
                        try {
                            val normalized = text
                                .replace(" ", "")
                                .replace("-", "")
                                .chunked(2)
                                .map { it.toInt(16).toByte() }
                                .toByteArray()
                            onKeyChange(normalized)
                        } catch (_: Exception) {
                            keyError = invalidFormatLabel
                        }
                    }

                    else -> {
                        keyError = expectedFormatLabel
                        onKeyChange(null)
                    }
                }
            },
            label = {
                Text(
                    text = stringResource(R.string.general_example_label, exampleKey),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            isError = keyError != null,
            supportingText = keyError?.let { { Text(text = it) } },
            singleLine = true,
            visualTransformation = if (keyVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = { keyVisible = !keyVisible },
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer,
                            CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = if (keyVisible) Icons.TwoTone.VisibilityOff else Icons.TwoTone.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = onKeyGuide,
                shape = RoundedCornerShape(50),
            ) {
                Text(text = stringResource(R.string.general_guide_action))
            }
        }
    }
}

@Composable
private fun SignalQualityCard(
    minimumSignalQuality: Float,
    onSignalQualityChange: (Float) -> Unit,
) {
    val clamped = minimumSignalQuality.coerceIn(0f, 1f)
    val percentage = (clamped * 100).toInt()

    ProfileSectionCard(
        icon = Icons.TwoTone.SettingsInputAntenna,
        title = stringResource(R.string.profiles_signal_quality_title),
        description = stringResource(R.string.profiles_signal_quality_description),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Slider(
                value = clamped * 100f,
                onValueChange = { onSignalQualityChange(it / 100f) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.profiles_signal_quality_min_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.profiles_signal_quality_max_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun UnsavedChangesDialog(
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onKeepEditing: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        shape = RoundedCornerShape(Carefold.CardRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(text = stringResource(R.string.general_unsaved_changes_title)) },
        text = { Text(text = stringResource(R.string.general_unsaved_changes_message)) },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(text = stringResource(R.string.general_save_and_exit_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text(text = stringResource(R.string.general_discard_action))
            }
        },
    )
}

@Preview2
@Composable
private fun DeviceProfileCreationScreenNewPreview() = PreviewWrapper {
    DeviceProfileCreationScreen(
        state = DeviceProfileCreationViewModel.State(
            isEditMode = false,
            name = "",
            nameError = null,
            selectedModel = null,
            availableModels = PodModel.entries.filter { it != PodModel.UNKNOWN },
            identityKey = null,
            encryptionKey = null,
            selectedDevice = null,
            bondedDeviceItems = emptyList(),
            minimumSignalQuality = 0.15f,
            canSave = false,
        ),
        onBack = {},
        onSave = {},
        onDelete = {},
        onNameChange = {},
        onModelChange = {},
        onDeviceChange = {},
        onIdentityKeyChange = {},
        onEncryptionKeyChange = {},
        onSignalQualityChange = {},
        onKeyGuide = {},
    )
}

@Preview2
@Composable
private fun DeviceProfileCreationScreenEditPreview() = PreviewWrapper {
    DeviceProfileCreationScreen(
        state = DeviceProfileCreationViewModel.State(
            isEditMode = true,
            name = "My AirPods Pro",
            nameError = null,
            selectedModel = PodModel.AIRPODS_PRO2,
            availableModels = PodModel.entries.filter { it != PodModel.UNKNOWN },
            identityKey = null,
            encryptionKey = null,
            selectedDevice = null,
            bondedDeviceItems = emptyList(),
            minimumSignalQuality = 0.25f,
            canSave = true,
        ),
        onBack = {},
        onSave = {},
        onDelete = {},
        onNameChange = {},
        onModelChange = {},
        onDeviceChange = {},
        onIdentityKeyChange = {},
        onEncryptionKeyChange = {},
        onSignalQualityChange = {},
        onKeyGuide = {},
    )
}

@Preview2
@Composable
private fun DeviceProfileCreationScreenWithKeysPreview() = PreviewWrapper {
    DeviceProfileCreationScreen(
        state = DeviceProfileCreationViewModel.State(
            isEditMode = true,
            name = "My AirPods Pro",
            nameError = null,
            selectedModel = PodModel.AIRPODS_PRO2,
            availableModels = PodModel.entries.filter { it != PodModel.UNKNOWN },
            identityKey = byteArrayOf(
                0xFE.toByte(), 0xD0.toByte(), 0x1C.toByte(), 0x54.toByte(),
                0x11.toByte(), 0x81.toByte(), 0xBC.toByte(), 0xBC.toByte(),
                0x87.toByte(), 0xD2.toByte(), 0xC4.toByte(), 0x3F.toByte(),
                0x31.toByte(), 0x64.toByte(), 0x5F.toByte(), 0xEE.toByte(),
            ),
            encryptionKey = byteArrayOf(
                0xAB.toByte(), 0xCD.toByte(), 0xEF.toByte(), 0x01.toByte(),
                0x23.toByte(), 0x45.toByte(), 0x67.toByte(), 0x89.toByte(),
                0xAB.toByte(), 0xCD.toByte(), 0xEF.toByte(), 0x01.toByte(),
                0x23.toByte(), 0x45.toByte(), 0x67.toByte(), 0x89.toByte(),
            ),
            selectedDevice = null,
            bondedDeviceItems = emptyList(),
            minimumSignalQuality = 0.35f,
            canSave = true,
        ),
        onBack = {},
        onSave = {},
        onDelete = {},
        onNameChange = {},
        onModelChange = {},
        onDeviceChange = {},
        onIdentityKeyChange = {},
        onEncryptionKeyChange = {},
        onSignalQualityChange = {},
        onKeyGuide = {},
    )
}

@Composable
private fun DeleteConfirmationDialog(
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        shape = RoundedCornerShape(Carefold.CardRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(text = stringResource(R.string.profiles_delete_title)) },
        text = { Text(text = stringResource(R.string.profiles_delete_message)) },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(text = stringResource(R.string.profiles_delete_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = stringResource(R.string.general_cancel_action))
            }
        },
    )
}
