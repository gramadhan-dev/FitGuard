package com.fitguard.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.fitguard.app.ui.theme.tabularFigures

/**
 * DESIGN_SYSTEM.md §4 — label above the field, unit suffix, inline error text,
 * ≥ 48dp input height. Numeric fields use the numeric keyboard and tabular
 * figures so digits do not jitter. Errors are explained in text, never by
 * colour alone.
 */
@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    unit: String? = null,
    errorText: String? = null,
    placeholder: String? = null,
    numeric: Boolean = false,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String? = null,
) {
    val errorMessage = errorText
    val fieldDescription = if (unit != null) "$label, $unit" else label
    val textStyle = if (numeric) {
        MaterialTheme.typography.bodyLarge.tabularFigures()
    } else {
        MaterialTheme.typography.bodyLarge
    }
    val placeholderContent: (@Composable () -> Unit)? = if (placeholder != null) {
        {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        null
    }
    val unitContent: (@Composable () -> Unit)? = if (unit != null) {
        {
            Text(
                text = unit,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        null
    }
    val errorContent: (@Composable () -> Unit)? = if (errorMessage != null) {
        {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(tween(durationMillis = FitGuardMotionDurationMs)),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .semantics {
                    contentDescription = fieldDescription
                    if (errorMessage != null) {
                        error(errorMessage)
                    }
                },
            enabled = enabled,
            textStyle = textStyle,
            placeholder = placeholderContent,
            suffix = unitContent,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            isError = errorMessage != null,
            supportingText = errorContent,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            shape = FitGuardCardShape,
        )
    }
}
