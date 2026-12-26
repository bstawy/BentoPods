package eu.darken.capod.main.ui.devicesettings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Mic
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.theming.Carefold

@Composable
internal fun <T> SegmentedSettingRow(
    icon: ImageVector,
    title: String,
    options: List<Pair<String, T>>,
    selected: T,
    onSelected: (T) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    // Carefold: pale periwinkle bento sub-card, uniform card radius.
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(Carefold.CardRadius),
        modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SettingsCompoundHeader(
                icon = icon,
                title = title,
                subtitle = subtitle,
                enabled = enabled,
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Carefold: white pill track, teal (light) / lime (dark) selected pill.
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp),
            ) {
                options.forEachIndexed { index, (label, value) ->
                    SegmentedButton(
                        selected = value == selected,
                        onClick = { if (enabled) onSelected(value) },
                        enabled = enabled,
                        shape = RoundedCornerShape(50),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.primary,
                            activeContentColor = MaterialTheme.colorScheme.onPrimary,
                            inactiveContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            activeBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                            inactiveBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        ),
                        icon = {},
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (value == selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Preview2
@Composable
private fun SegmentedSettingRowPreview() = PreviewWrapper {
    SegmentedSettingRow(
        icon = Icons.TwoTone.Mic,
        title = "Microphone Mode",
        subtitle = "Which microphone to use during calls",
        options = listOf("Auto" to "auto", "Left" to "left", "Right" to "right"),
        selected = "auto",
        onSelected = {},
        enabled = true,
    )
}
