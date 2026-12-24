package com.fitguard.app.ui.components

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.R
import com.fitguard.app.ui.theme.FitGuardTheme
import com.fitguard.app.ui.theme.LocalFitGuardDataColors
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Renders every core component in light and dark themes, normal and
 * large-text modes, asserts the component is not clipped by the screen, and
 * writes PNG evidence to shared Pictures storage (survives test-app cleanup).
 */
class ComponentScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private enum class ShowcaseCase(val caseId: String, val tag: String) {
        PRIMARY_BUTTON("primary-button", "showcase_primary_button"),
        QUICK_ADD_ROW("quick-add-row", "showcase_quick_add_row"),
        STAT_CARD("stat-card", "showcase_stat_card"),
        GOAL_RING("goal-ring", "showcase_goal_ring"),
        MEDICATION_ROW("medication-row", "showcase_medication_row"),
        INSIGHT_CARD("insight-card", "showcase_insight_card"),
        INFO_BANNER("info-banner", "showcase_info_banner"),
        LABELED_FIELD("labeled-field", "showcase_labeled_field"),
    }

    @Test
    fun normalTextComponentScreenshots() {
        captureAll(darkTheme = false, largeText = false, suffix = "normal")
    }

    @Test
    fun largeTextComponentScreenshots() {
        captureAll(darkTheme = false, largeText = true, suffix = "large-text")
    }

    @Test
    fun darkNormalTextComponentScreenshots() {
        captureAll(darkTheme = true, largeText = false, suffix = "dark-normal")
    }

    @Test
    fun darkLargeTextComponentScreenshots() {
        captureAll(darkTheme = true, largeText = true, suffix = "dark-large-text")
    }

    private fun captureAll(darkTheme: Boolean, largeText: Boolean, suffix: String) {
        val selected = mutableStateOf(ShowcaseCase.PRIMARY_BUTTON)
        composeRule.setContent {
            FitGuardTheme(darkTheme = darkTheme, largeText = largeText) {
                Box(
                    modifier = Modifier
                        .testTag("component_showcase_root")
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(20.dp),
                ) {
                    ShowcaseContent(case = selected.value)
                }
            }
        }
        composeRule.waitForIdle()

        for (case in ShowcaseCase.entries) {
            composeRule.runOnUiThread { selected.value = case }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(case.tag).assertExists()

            val rootBounds = composeRule.onNodeWithTag("component_showcase_root")
                .fetchSemanticsNode().boundsInRoot
            val bounds = composeRule.onNodeWithTag(case.tag)
                .fetchSemanticsNode().boundsInRoot
            assertTrue(
                "${case.name} ($suffix) clipped left: $bounds vs $rootBounds",
                bounds.left >= rootBounds.left - 1f,
            )
            assertTrue(
                "${case.name} ($suffix) clipped top: $bounds vs $rootBounds",
                bounds.top >= rootBounds.top - 1f,
            )
            assertTrue(
                "${case.name} ($suffix) clipped right: $bounds vs $rootBounds",
                bounds.right <= rootBounds.right + 1f,
            )
            assertTrue(
                "${case.name} ($suffix) clipped bottom: $bounds vs $rootBounds",
                bounds.bottom <= rootBounds.bottom + 1f,
            )
            assertTrue(
                "${case.name} ($suffix) has no size",
                bounds.width > 0f && bounds.height > 0f,
            )

            val bitmap = composeRule.onNodeWithTag(case.tag)
                .captureToImage()
                .asAndroidBitmap()
            saveToPictures(bitmap, "component-${case.caseId}-$suffix.png")
        }
    }

    @Composable
    private fun ShowcaseContent(case: ShowcaseCase) {
        val dataColors = LocalFitGuardDataColors.current
        when (case) {
            ShowcaseCase.PRIMARY_BUTTON -> PrimaryButton(
                text = stringResource(R.string.preview_primary_action),
                onClick = {},
                modifier = Modifier.testTag(case.tag),
                icon = Icons.Filled.Check,
            )

            ShowcaseCase.QUICK_ADD_ROW -> QuickAddRow(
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
                modifier = Modifier.testTag(case.tag),
            )

            ShowcaseCase.STAT_CARD -> StatCard(
                label = stringResource(R.string.preview_stat_label),
                value = stringResource(R.string.preview_stat_value),
                unit = stringResource(R.string.preview_stat_unit),
                caption = stringResource(R.string.preview_stat_caption),
                trend = StatTrend.UP,
                accentColor = dataColors.glucose,
                modifier = Modifier.testTag(case.tag),
            )

            ShowcaseCase.GOAL_RING -> GoalRing(
                label = stringResource(R.string.preview_goal_label),
                progress = 0.65f,
                color = dataColors.water,
                modifier = Modifier.testTag(case.tag),
            )

            ShowcaseCase.MEDICATION_ROW -> MedicationRow(
                name = stringResource(R.string.preview_medication_name),
                nextDoseTime = stringResource(R.string.preview_medication_time),
                onTaken = {},
                onSnooze = {},
                onMissed = {},
                modifier = Modifier.testTag(case.tag),
            )

            ShowcaseCase.INSIGHT_CARD -> InsightCard(
                title = stringResource(R.string.preview_insight_title),
                insight = stringResource(R.string.preview_insight_body),
                details = stringResource(R.string.preview_insight_details),
                initiallyExpanded = true,
                modifier = Modifier.testTag(case.tag),
            )

            ShowcaseCase.INFO_BANNER -> Column(
                modifier = Modifier.testTag(case.tag),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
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

            ShowcaseCase.LABELED_FIELD -> Column(
                modifier = Modifier.testTag(case.tag),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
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
    }

    private fun saveToPictures(bitmap: Bitmap, fileName: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/FitGuardEvidence",
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create MediaStore entry for $fileName")
        try {
            val output = resolver.openOutputStream(uri)
                ?: error("Could not open output stream for $fileName")
            output.use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) {
                    "Could not write $fileName"
                }
            }
        } finally {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
    }
}
