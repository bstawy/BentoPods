package eu.darken.capod.main.ui.overview.cards.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.darken.capod.R
import androidx.compose.ui.graphics.Color
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.main.ui.equalizer.EqCurve
import eu.darken.capod.main.ui.equalizer.customEqStateLabel
import eu.darken.capod.pods.core.apple.aap.protocol.AapSetting

/**
 * The pods' equalizer as a card row under the listening-mode picker, in the same track style.
 * The whole row is the tap target.
 */
@Composable
fun EqualizerRow(
    eq: AapSetting.CustomEq,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = CarefoldCardShape,
        color = carefoldPeriwinkle(),
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The label takes what it needs, capped so a long translation can't squeeze the curve out.
            Column(modifier = Modifier.widthIn(max = 160.dp)) {
                Text(
                    text = stringResource(R.string.device_settings_equalizer_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = customEqStateLabel(eq),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            EqCurve(
                low = eq.low,
                mid = eq.mid,
                high = eq.high,
                isActive = eq.enabled,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
                    .height(40.dp),
            )
            Icon(
                imageVector = Icons.AutoMirrored.TwoTone.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Preview2
@Composable
private fun EqualizerRowPreview() = PreviewWrapper {
    Column(modifier = Modifier.padding(8.dp)) {
        EqualizerRow(eq = AapSetting.CustomEq(enabled = true, low = 70, mid = 45, high = 60), onClick = {})
        Spacer(modifier = Modifier.height(8.dp))
        EqualizerRow(eq = AapSetting.CustomEq(enabled = true, low = 70, mid = 50, high = 50), onClick = {})
        Spacer(modifier = Modifier.height(8.dp))
        EqualizerRow(eq = AapSetting.CustomEq(enabled = false, low = 70, mid = 45, high = 60), onClick = {})
    }
}
