package eu.darken.capod.main.ui.devicesettings.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.main.ui.devicesettings.DeviceSettingsViewModel.ConnectionStatus

@Composable
internal fun NotConnectedCard(
    isNearby: Boolean,
    isNudgeAvailable: Boolean,
    isForceConnecting: Boolean,
    onConnect: (() -> Unit)?,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Carefold: nearby = teal colored action card with lime pill button; not nearby stays white.
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(Carefold.CardRadius),
        colors = CardDefaults.outlinedCardColors(
            containerColor = when {
                isNearby && dark -> Carefold.DarkTeal
                isNearby -> Carefold.Teal
                else -> MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            1.dp,
            if (isNearby) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(40.dp)
                        .background(
                            if (isNearby) Color.White else MaterialTheme.colorScheme.secondaryContainer,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    ConnectionStatusIcon(
                        status = if (isNearby) ConnectionStatus.NEARBY else ConnectionStatus.NOT_NEARBY,
                        contentDescription = null,
                    )
                }
                Text(
                    text = stringResource(
                        if (isNearby) R.string.device_settings_not_connected_label
                        else R.string.device_settings_status_not_nearby
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isNearby) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (isNearby) R.string.device_settings_not_connected_description
                    else R.string.device_settings_connection_not_nearby_description
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isNearby) {
                    Color.White.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            if (onConnect != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onConnect,
                    enabled = !isForceConnecting,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Carefold.Lime,
                        contentColor = Carefold.Ink,
                    ),
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(
                        text = stringResource(
                            if (isNudgeAvailable) R.string.device_settings_not_connected_connect_action
                            else R.string.device_settings_not_connected_open_settings_action
                        ),
                    )
                }
            }
        }
    }
}

@Preview2
@Composable
private fun NotConnectedCardNudgeAvailablePreview() = PreviewWrapper {
    NotConnectedCard(
        isNearby = true,
        isNudgeAvailable = true,
        isForceConnecting = false,
        onConnect = {},
    )
}

@Preview2
@Composable
private fun NotConnectedCardNudgeUnavailablePreview() = PreviewWrapper {
    NotConnectedCard(
        isNearby = true,
        isNudgeAvailable = false,
        isForceConnecting = false,
        onConnect = {},
    )
}

@Preview2
@Composable
private fun NotConnectedCardForceConnectingPreview() = PreviewWrapper {
    NotConnectedCard(
        isNearby = true,
        isNudgeAvailable = true,
        isForceConnecting = true,
        onConnect = {},
    )
}

@Preview2
@Composable
private fun NotConnectedCardNotNearbyPreview() = PreviewWrapper {
    NotConnectedCard(
        isNearby = false,
        isNudgeAvailable = true,
        isForceConnecting = false,
        onConnect = null,
    )
}
