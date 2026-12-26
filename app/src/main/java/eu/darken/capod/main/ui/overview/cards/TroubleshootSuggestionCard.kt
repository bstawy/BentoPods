package eu.darken.capod.main.ui.overview.cards

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Troubleshoot
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import eu.darken.capod.R
import eu.darken.capod.main.ui.overview.cards.components.CarefoldCardShape
import eu.darken.capod.main.ui.overview.cards.components.carefoldCardColor
import androidx.compose.material3.ButtonDefaults
import eu.darken.capod.common.theming.Carefold
import androidx.compose.material3.CardDefaults
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper

@Composable
fun TroubleshootSuggestionCard(onTroubleShooter: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = CarefoldCardShape,
        colors = CardDefaults.cardColors(containerColor = carefoldCardColor()),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.TwoTone.Troubleshoot,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = stringResource(R.string.overview_troubleshoot_suggestion_label),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.overview_troubleshoot_suggestion_description),
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onTroubleShooter,
                colors = ButtonDefaults.buttonColors(containerColor = Carefold.Ink, contentColor = Carefold.Lime),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(text = stringResource(R.string.overview_troubleshoot_suggestion_action))
            }
        }
    }
}

@Preview2
@Composable
private fun TroubleshootSuggestionCardPreview() = PreviewWrapper {
    TroubleshootSuggestionCard(onTroubleShooter = {})
}
