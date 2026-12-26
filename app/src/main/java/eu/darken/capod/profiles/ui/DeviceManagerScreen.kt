package eu.darken.capod.profiles.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.ArrowBack
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.DragHandle
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.compose.ReorderableAutoScroll
import eu.darken.capod.common.compose.plus
import eu.darken.capod.common.compose.preview.MockPodDataProvider
import eu.darken.capod.common.compose.reorderableItemModifier
import eu.darken.capod.common.compose.rememberReorderableState
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.profiles.core.DeviceProfile
import eu.darken.capod.profiles.core.ProfileId

@Composable
fun DeviceManagerScreenHost(vm: DeviceManagerViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    val state by vm.state.collectAsStateWithLifecycle(initialValue = null)
    state?.let {
        DeviceManagerScreen(
            state = it,
            onBack = { vm.navUp() },
            onAddDevice = { vm.onAddDevice() },
            onEditProfile = { profile -> vm.onEditProfile(profile) },
            onDeviceSettings = { profile -> vm.onDeviceSettings(profile) },
            onReorder = { ids -> vm.onReorder(ids) },
        )
    }
}

@Composable
fun DeviceManagerScreen(
    state: DeviceManagerViewModel.State,
    onBack: () -> Unit,
    onAddDevice: () -> Unit,
    onEditProfile: (DeviceProfile) -> Unit,
    onDeviceSettings: (DeviceProfile) -> Unit = {},
    onReorder: (List<ProfileId>) -> Unit = {},
) {
    val lazyListState = rememberLazyListState()
    val reorderableState = rememberReorderableState(lazyListState, state.profiles) { it.id }

    LaunchedEffect(state.profiles) {
        reorderableState.syncItems(state.profiles)
    }

    ReorderableAutoScroll(reorderableState)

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
                        text = stringResource(R.string.settings_devices_label),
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
                            imageVector = Icons.AutoMirrored.TwoTone.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddDevice,
                shape = CircleShape,
                containerColor = Carefold.Lime,
                contentColor = Carefold.Ink,
            ) {
                Icon(
                    imageVector = Icons.TwoTone.Add,
                    contentDescription = stringResource(R.string.profiles_add_action),
                )
            }
        },
    ) { innerPadding ->
        if (state.profiles.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onAddDevice = onAddDevice,
            )
        } else {
            val showDragHandles = reorderableState.items.size >= 2
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding + PaddingValues(bottom = 88.dp),
            ) {
                itemsIndexed(
                    items = reorderableState.items,
                    key = { _, profile -> profile.id },
                ) { index, profile ->
                    val isDraggingThis = reorderableState.draggedIndex == index
                    ProfileRow(
                        modifier = Modifier
                            .then(if (!isDraggingThis) Modifier.animateItem() else Modifier)
                            .then(
                                reorderableItemModifier(
                                    state = reorderableState,
                                    index = index,
                                    item = profile,
                                    enabled = showDragHandles,
                                    onReorder = { reordered -> onReorder(reordered.map { it.id }) },
                                )
                            ),
                        profile = profile,
                        onClick = { if (!reorderableState.isDragging) onEditProfile(profile) },
                        onDeviceSettings = { onDeviceSettings(profile) },
                        showDragHandle = showDragHandles,
                    )
                }

                if (state.profiles.size >= 2) {
                    item {
                        PriorityHint()
                    }
                }
            }
        }
    }
    }
}

@Preview2
@Composable
private fun DeviceManagerScreenWithProfilesPreview() = PreviewWrapper {
    DeviceManagerScreen(
        state = DeviceManagerViewModel.State(
            profiles = listOf(
                MockPodDataProvider.profile("Work AirPods", PodModel.AIRPODS_PRO2),
                MockPodDataProvider.profile("AirPods Max", PodModel.AIRPODS_MAX),
                MockPodDataProvider.profile("Gym Beats", PodModel.POWERBEATS_PRO),
            ),
        ),
        onBack = {},
        onAddDevice = {},
        onEditProfile = {},
    )
}

@Preview2
@Composable
private fun DeviceManagerScreenEmptyPreview() = PreviewWrapper {
    DeviceManagerScreen(
        state = DeviceManagerViewModel.State(profiles = emptyList()),
        onBack = {},
        onAddDevice = {},
        onEditProfile = {},
    )
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    onAddDevice: () -> Unit,
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Carefold.CardRadius),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.profiles_empty_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.profiles_empty_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onAddDevice,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Carefold.Lime,
                        contentColor = Carefold.Ink,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.TwoTone.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.profiles_add_action))
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(
    modifier: Modifier = Modifier,
    profile: DeviceProfile,
    onClick: () -> Unit,
    onDeviceSettings: () -> Unit = {},
    showDragHandle: Boolean = false,
) {
    // Carefold: each profile is a white bento card, uniform radius.
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Carefold.CardRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(Carefold.CardRadius))
                .clickable(onClick = onClick)
                .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(profile.model.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = profile.model.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDeviceSettings,
                modifier = Modifier.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    CircleShape,
                ),
            ) {
                Icon(
                    imageVector = Icons.TwoTone.Tune,
                    contentDescription = stringResource(R.string.device_settings_open_cd),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (showDragHandle) {
                Icon(
                    imageVector = Icons.TwoTone.DragHandle,
                    contentDescription = stringResource(R.string.profiles_drag_handle_description),
                    modifier = Modifier
                        .size(48.dp)
                        .padding(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PriorityHint() {
    Text(
        text = stringResource(R.string.profiles_priority_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
    )
}
