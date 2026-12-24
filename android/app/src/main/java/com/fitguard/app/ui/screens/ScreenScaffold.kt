package com.fitguard.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.navigation.ProfileSection
import com.fitguard.app.ui.components.FitGuardCardShape
import com.fitguard.app.ui.components.FitGuardMinTouchTarget

/**
 * Shared header for single-purpose screens opened from a Log tile or a
 * Profile setting. Back is a 48dp labelled icon button; the title wraps in
 * large-text mode instead of truncating.
 */
@Composable
internal fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(FitGuardMinTouchTarget)
                .testTag("navigate_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_navigate_back),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun SinglePurposePlaceholderScreen(
    title: String,
    body: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    footnote: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(title = title, onBack = onBack)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = FitGuardCardShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (footnote != null) {
                    Text(
                        text = footnote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

// --- The five single-purpose log destinations (forms built in phase-04). ---

@Composable
fun GlucoseBpLogScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.log_tile_glucose_title),
        body = stringResource(R.string.log_entry_glucose_body),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun MealLogScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.log_tile_meal_title),
        body = stringResource(R.string.log_entry_meal_body),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun WaterLogScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.log_tile_water_title),
        body = stringResource(R.string.log_entry_water_body),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun ActivityLogScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.log_tile_activity_title),
        body = stringResource(R.string.log_entry_activity_body),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun MedicationDoseLogScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.log_tile_medication_title),
        body = stringResource(R.string.log_entry_medication_body),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun AddMedicationScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.medication_add_action),
        body = stringResource(R.string.medication_add_placeholder),
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * Prediction destination. Reached only from the gated Profile entry
 * (PRD.md §6.5); always carries the screening disclaimer copy.
 */
@Composable
fun PredictionScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SinglePurposePlaceholderScreen(
        title = stringResource(R.string.prediction_screen_title),
        body = stringResource(R.string.prediction_placeholder_body),
        footnote = stringResource(R.string.screening_disclaimer),
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun ProfileSectionScreen(
    section: ProfileSection,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SinglePurposePlaceholderScreen(
        title = stringResource(section.titleRes),
        body = stringResource(section.placeholderRes),
        onBack = onBack,
        modifier = modifier,
    )
}
