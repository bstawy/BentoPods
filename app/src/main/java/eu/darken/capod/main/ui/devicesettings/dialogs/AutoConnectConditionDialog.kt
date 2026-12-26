package eu.darken.capod.main.ui.devicesettings.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.reaction.core.autoconnect.AutoConnectCondition

@Composable
internal fun AutoConnectConditionDialog(
    current: AutoConnectCondition,
    hasEarDetection: Boolean,
    hasCase: Boolean,
    onSelect: (AutoConnectCondition) -> Unit,
    onDismiss: () -> Unit,
) {
    val options = AutoConnectCondition.entries.filter { condition ->
        when (condition) {
            AutoConnectCondition.IN_EAR -> hasEarDetection
            AutoConnectCondition.CASE_OPEN -> hasCase
            AutoConnectCondition.WHEN_SEEN -> true
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Carefold.CardRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(text = stringResource(R.string.settings_autoconnect_condition_label)) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { condition ->
                    val isSelected = condition == current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = isSelected,
                                onClick = { onSelect(condition) },
                                role = Role.RadioButton,
                            )
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    Color.Transparent
                                },
                            )
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        Text(
                            text = stringResource(condition.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

@Preview2
@Composable
private fun AutoConnectConditionDialogFullPreview() = PreviewWrapper {
    AutoConnectConditionDialog(
        current = AutoConnectCondition.IN_EAR,
        hasEarDetection = true,
        hasCase = true,
        onSelect = {},
        onDismiss = {},
    )
}

@Preview2
@Composable
private fun AutoConnectConditionDialogMinimalPreview() = PreviewWrapper {
    AutoConnectConditionDialog(
        current = AutoConnectCondition.WHEN_SEEN,
        hasEarDetection = false,
        hasCase = false,
        onSelect = {},
        onDismiss = {},
    )
}
