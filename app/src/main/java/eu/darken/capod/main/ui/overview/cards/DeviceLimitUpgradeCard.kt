package eu.darken.capod.main.ui.overview.cards

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.DevicesOther
import androidx.compose.material.icons.twotone.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.darken.capod.R
import eu.darken.capod.main.ui.overview.cards.components.CarefoldCardShape
import eu.darken.capod.main.ui.overview.cards.components.carefoldPeriwinkle
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ButtonDefaults
import eu.darken.capod.common.theming.Carefold
import androidx.compose.material3.CardDefaults
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.upgrade.UpgradeRepo

@Composable
fun DeviceLimitUpgradeCard(
    hiddenCount: Int,
    upgradeType: UpgradeRepo.Type,
    onUpgrade: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = CarefoldCardShape,
        colors = CardDefaults.cardColors(containerColor = carefoldPeriwinkle()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.TwoTone.DevicesOther,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Text(
                    text = pluralStringResource(R.plurals.overview_more_devices_upgrade, hiddenCount, hiddenCount),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.upgrade_capod_description),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onUpgrade,
                colors = ButtonDefaults.buttonColors(containerColor = Carefold.Lime, contentColor = Carefold.Ink),
                modifier = Modifier.align(Alignment.End),
            ) {
                Icon(
                    imageVector = Icons.TwoTone.Stars,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = stringResource(
                        when (upgradeType) {
                            UpgradeRepo.Type.FOSS -> R.string.general_donate_action
                            UpgradeRepo.Type.GPLAY -> R.string.general_upgrade_action
                        }
                    ),
                )
            }
        }
    }
}

@Preview2
@Composable
private fun DeviceLimitUpgradeCardGplayPreview() = PreviewWrapper {
    DeviceLimitUpgradeCard(
        hiddenCount = 2,
        upgradeType = UpgradeRepo.Type.GPLAY,
        onUpgrade = {},
    )
}

@Preview2
@Composable
private fun DeviceLimitUpgradeCardFossPreview() = PreviewWrapper {
    DeviceLimitUpgradeCard(
        hiddenCount = 1,
        upgradeType = UpgradeRepo.Type.FOSS,
        onUpgrade = {},
    )
}
