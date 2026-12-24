package com.fitguard.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fitguard.app.R

/**
 * DESIGN_SYSTEM.md §4 — medication name, next dose time and Taken / Snooze /
 * Missed actions. Actions wrap in large-text mode, meet the 48dp touch target
 * and pair every icon with a label.
 */
@Composable
fun MedicationRow(
    name: String,
    nextDoseTime: String,
    onTaken: () -> Unit,
    onSnooze: () -> Unit,
    onMissed: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes takenLabelRes: Int = R.string.medication_taken,
    @StringRes snoozeLabelRes: Int = R.string.medication_snooze,
    @StringRes missedLabelRes: Int = R.string.medication_missed,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = nextDoseTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MedicationActionButton(
                    label = stringResource(takenLabelRes),
                    icon = Icons.Filled.Check,
                    onClick = onTaken,
                    emphasis = ActionEmphasis.PRIMARY,
                )
                MedicationActionButton(
                    label = stringResource(snoozeLabelRes),
                    icon = Icons.Filled.Notifications,
                    onClick = onSnooze,
                    emphasis = ActionEmphasis.SECONDARY,
                )
                MedicationActionButton(
                    label = stringResource(missedLabelRes),
                    icon = Icons.Filled.Close,
                    onClick = onMissed,
                    emphasis = ActionEmphasis.NEUTRAL,
                )
            }
        }
    }
}

private enum class ActionEmphasis { PRIMARY, SECONDARY, NEUTRAL }

@Composable
private fun MedicationActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    emphasis: ActionEmphasis,
) {
    val contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    val buttonModifier = Modifier.heightIn(min = FitGuardMinTouchTarget)
    val content: @Composable RowScope.() -> Unit = {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
    }

    when (emphasis) {
        ActionEmphasis.PRIMARY -> FilledTonalButton(
            onClick = onClick,
            modifier = buttonModifier,
            contentPadding = contentPadding,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            content = content,
        )

        ActionEmphasis.SECONDARY -> FilledTonalButton(
            onClick = onClick,
            modifier = buttonModifier,
            contentPadding = contentPadding,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            content = content,
        )

        ActionEmphasis.NEUTRAL -> OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            contentPadding = contentPadding,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            content = content,
        )
    }
}
