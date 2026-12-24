package com.fitguard.app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.ui.theme.FitGuardTheme
import com.fitguard.app.ui.theme.LocalFitGuardDataColors

// DESIGN_SYSTEM.md §8 — every core component is previewed in normal and
// large-text modes (light + dark) using string resources for all copy.
@Preview(name = "Normal", showBackground = true, widthDp = 360, heightDp = 640)
@Preview(
    name = "Normal (dark)",
    showBackground = true,
    widthDp = 360,
    heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class NormalComponentPreview

@Preview(name = "Large text", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(
    name = "Large text (dark)",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class LargeTextComponentPreview

@Composable
private fun PreviewFrame(
    largeText: Boolean,
    content: @Composable () -> Unit,
) {
    FitGuardTheme(largeText = largeText) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun PrimaryButtonPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        PrimaryButton(
            text = stringResource(R.string.preview_primary_action),
            onClick = {},
            icon = Icons.Filled.Check,
        )
    }
}

@NormalComponentPreview
@Composable
private fun PrimaryButtonNormalPreview() {
    PrimaryButtonPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun PrimaryButtonLargeTextPreview() {
    PrimaryButtonPreviewContent(largeText = true)
}

@Composable
private fun QuickAddRowPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        QuickAddRow(
            options = listOf(
                QuickAddOption(
                    label = stringResource(R.string.preview_quick_add_water_glass),
                    icon = Icons.Filled.AddCircle,
                    onClick = {},
                ),
                QuickAddOption(
                    label = stringResource(R.string.preview_quick_add_water_100),
                    icon = Icons.Filled.Add,
                    onClick = {},
                ),
                QuickAddOption(
                    label = stringResource(R.string.preview_quick_add_water_custom),
                    icon = Icons.Filled.Edit,
                    onClick = {},
                ),
            ),
        )
    }
}

@NormalComponentPreview
@Composable
private fun QuickAddRowNormalPreview() {
    QuickAddRowPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun QuickAddRowLargeTextPreview() {
    QuickAddRowPreviewContent(largeText = true)
}

@Composable
private fun StatCardPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        StatCard(
            label = stringResource(R.string.preview_stat_label),
            value = stringResource(R.string.preview_stat_value),
            unit = stringResource(R.string.preview_stat_unit),
            caption = stringResource(R.string.preview_stat_caption),
            trend = StatTrend.UP,
            accentColor = LocalFitGuardDataColors.current.glucose,
        )
    }
}

@NormalComponentPreview
@Composable
private fun StatCardNormalPreview() {
    StatCardPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun StatCardLargeTextPreview() {
    StatCardPreviewContent(largeText = true)
}

@Composable
private fun GoalRingPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            GoalRing(
                label = stringResource(R.string.preview_goal_label),
                progress = 0.65f,
                color = LocalFitGuardDataColors.current.water,
            )
        }
    }
}

@NormalComponentPreview
@Composable
private fun GoalRingNormalPreview() {
    GoalRingPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun GoalRingLargeTextPreview() {
    GoalRingPreviewContent(largeText = true)
}

@Composable
private fun MedicationRowPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        MedicationRow(
            name = stringResource(R.string.preview_medication_name),
            nextDoseTime = stringResource(R.string.preview_medication_time),
            onTaken = {},
            onSnooze = {},
            onMissed = {},
        )
    }
}

@NormalComponentPreview
@Composable
private fun MedicationRowNormalPreview() {
    MedicationRowPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun MedicationRowLargeTextPreview() {
    MedicationRowPreviewContent(largeText = true)
}

@Composable
private fun InsightCardPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        InsightCard(
            title = stringResource(R.string.preview_insight_title),
            insight = stringResource(R.string.preview_insight_body),
            details = stringResource(R.string.preview_insight_details),
        )
    }
}

@NormalComponentPreview
@Composable
private fun InsightCardNormalPreview() {
    InsightCardPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun InsightCardLargeTextPreview() {
    InsightCardPreviewContent(largeText = true)
}

@Composable
private fun InfoBannerPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        InfoBanner(
            text = stringResource(R.string.preview_banner_offline),
            onDismiss = {},
            tone = InfoBannerTone.INFO,
        )
        InfoBanner(
            text = stringResource(R.string.preview_banner_cohort),
            onDismiss = {},
            tone = InfoBannerTone.ATTENTION,
        )
    }
}

@NormalComponentPreview
@Composable
private fun InfoBannerNormalPreview() {
    InfoBannerPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun InfoBannerLargeTextPreview() {
    InfoBannerPreviewContent(largeText = true)
}

@Composable
private fun LabeledFieldPreviewContent(largeText: Boolean) {
    PreviewFrame(largeText) {
        LabeledField(
            label = stringResource(R.string.preview_field_label),
            value = stringResource(R.string.preview_field_value),
            onValueChange = {},
            unit = stringResource(R.string.preview_field_unit),
            placeholder = stringResource(R.string.preview_field_placeholder),
            numeric = true,
        )
        LabeledField(
            label = stringResource(R.string.preview_field_label),
            value = stringResource(R.string.preview_field_error_value),
            onValueChange = {},
            unit = stringResource(R.string.preview_field_unit),
            errorText = stringResource(R.string.preview_field_error),
            numeric = true,
        )
    }
}

@NormalComponentPreview
@Composable
private fun LabeledFieldNormalPreview() {
    LabeledFieldPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun LabeledFieldLargeTextPreview() {
    LabeledFieldPreviewContent(largeText = true)
}
