package eu.darken.capod.main.ui.devicesettings.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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

@Composable
internal fun MoreDeviceSettingsCard(
    sectionNames: List<String>,
    onLearnMore: () -> Unit = {},
) {
    val separator = stringResource(R.string.device_settings_more_settings_separator)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Carefold: periwinkle colored action card with a lime pill action.
    OutlinedCard(
        onClick = onLearnMore,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(Carefold.CardRadius),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (dark) Carefold.DarkPeriwinkle else Carefold.Periwinkle,
        ),
        border = BorderStroke(1.dp, Color.Transparent),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.device_settings_more_settings_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sectionNames.joinToString(separator),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.device_settings_more_settings_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.device_settings_more_settings_action),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Carefold.Ink,
                modifier = Modifier
                    .align(Alignment.End)
                    .background(Carefold.Lime, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

@Preview2
@Composable
private fun MoreDeviceSettingsCardPreview() = PreviewWrapper {
    MoreDeviceSettingsCard(sectionNames = listOf("Noise control", "Sound", "Controls"))
}
