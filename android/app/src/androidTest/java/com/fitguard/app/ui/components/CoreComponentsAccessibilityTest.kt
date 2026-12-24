package com.fitguard.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.R
import com.fitguard.app.ui.theme.FitGuardTheme
import com.fitguard.app.ui.theme.LocalFitGuardDataColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CoreComponentsAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun primaryButton_isLargeTappableAndLabelled() {
        var clicked = false
        composeRule.setContent {
            FitGuardTheme {
                PrimaryButton(
                    text = stringResource(R.string.preview_primary_action),
                    onClick = { clicked = true },
                    modifier = Modifier.testTag("primary_button"),
                    icon = Icons.Filled.Check,
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.preview_primary_action))
            .assertIsDisplayed()
        composeRule.onNodeWithTag("primary_button")
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(56.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue("PrimaryButton onClick not invoked", clicked) }
    }

    @Test
    fun quickAddRow_chipsMeetTouchTargetsAndInvokeCallbacks() {
        val clicked = mutableListOf<String>()
        val labelRes = listOf(
            R.string.preview_quick_add_water_glass,
            R.string.preview_quick_add_water_100,
            R.string.preview_quick_add_water_custom,
        )
        composeRule.setContent {
            FitGuardTheme {
                val labels = labelRes.map { stringResource(it) }
                QuickAddRow(
                    options = listOf(
                        QuickAddOption(labels[0], Icons.Filled.AddCircle) { clicked += labels[0] },
                        QuickAddOption(labels[1], Icons.Filled.Add) { clicked += labels[1] },
                        QuickAddOption(labels[2], Icons.Filled.Edit) { clicked += labels[2] },
                    ),
                    modifier = Modifier.testTag("quick_add_row"),
                )
            }
        }

        val labels = labelRes.map { context.getString(it) }
        for (label in labels) {
            composeRule.onNodeWithText(label)
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .performClick()
        }
        composeRule.runOnIdle {
            assertEquals(labels, clicked)
        }
    }

    @Test
    fun statCard_announcesTrendAndShowsValueAndCaption() {
        composeRule.setContent {
            FitGuardTheme {
                StatCard(
                    label = stringResource(R.string.preview_stat_label),
                    value = stringResource(R.string.preview_stat_value),
                    unit = stringResource(R.string.preview_stat_unit),
                    caption = stringResource(R.string.preview_stat_caption),
                    trend = StatTrend.UP,
                    modifier = Modifier.testTag("stat_card"),
                    accentColor = LocalFitGuardDataColors.current.glucose,
                )
            }
        }

        for (res in listOf(
            R.string.preview_stat_label,
            R.string.preview_stat_value,
            R.string.preview_stat_unit,
            R.string.preview_stat_caption,
        )) {
            composeRule.onNodeWithText(context.getString(res)).assertIsDisplayed()
        }
        composeRule.onNodeWithContentDescription(context.getString(R.string.stat_trend_up))
            .assertIsDisplayed()
        composeRule.onNodeWithTag("stat_card").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun goalRing_exposesPercentAndProgressSemantics() {
        composeRule.setContent {
            FitGuardTheme {
                GoalRing(
                    label = stringResource(R.string.preview_goal_label),
                    progress = 0.65f,
                    modifier = Modifier.testTag("goal_ring"),
                )
            }
        }

        val label = context.getString(R.string.preview_goal_label)
        val description = context.getString(R.string.goal_ring_progress, label, 65)
        composeRule.onNodeWithTag("goal_ring")
            .assertContentDescriptionEquals(description)
            .assert(
                SemanticsMatcher("progress is 0.65 of 0..1") { node ->
                    val info = node.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)
                    info != null &&
                        info.current == 0.65f &&
                        info.range == 0f..1f &&
                        info.steps == 0
                },
            )
    }

    @Test
    fun medicationRow_actionsMeetTouchTargetsAndInvokeCallbacks() {
        val actions = mutableListOf<String>()
        composeRule.setContent {
            FitGuardTheme {
                MedicationRow(
                    name = stringResource(R.string.preview_medication_name),
                    nextDoseTime = stringResource(R.string.preview_medication_time),
                    onTaken = { actions += "taken" },
                    onSnooze = { actions += "snooze" },
                    onMissed = { actions += "missed" },
                    modifier = Modifier.testTag("medication_row"),
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.preview_medication_name))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.preview_medication_time))
            .assertIsDisplayed()
        val actionRes = listOf(
            R.string.medication_taken,
            R.string.medication_snooze,
            R.string.medication_missed,
        )
        for (res in actionRes) {
            composeRule.onNodeWithText(context.getString(res))
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .performClick()
        }
        composeRule.runOnIdle {
            assertEquals(listOf("taken", "snooze", "missed"), actions)
        }
    }

    @Test
    fun insightCard_disclosesAndCollapsesDetails() {
        composeRule.setContent {
            FitGuardTheme {
                InsightCard(
                    title = stringResource(R.string.preview_insight_title),
                    insight = stringResource(R.string.preview_insight_body),
                    details = stringResource(R.string.preview_insight_details),
                    modifier = Modifier.testTag("insight_card"),
                )
            }
        }

        val detailsLabel = context.getString(R.string.insight_details)
        val detailsText = context.getString(R.string.preview_insight_details)
        val collapsed = context.getString(R.string.insight_details_collapsed)
        val expanded = context.getString(R.string.insight_details_expanded)

        composeRule.onNodeWithText(context.getString(R.string.preview_insight_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.preview_insight_body))
            .assertIsDisplayed()
        composeRule.onNodeWithText(detailsText).assertDoesNotExist()
        composeRule.onNodeWithText(detailsLabel)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    collapsed,
                ),
            )
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(detailsText).assertIsDisplayed()
        composeRule.onNodeWithText(detailsLabel)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.StateDescription,
                    expanded,
                ),
            )
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(detailsText).assertDoesNotExist()
    }

    @Test
    fun infoBanner_hasLiveRegionAndLabelledDismissTarget() {
        var dismissed = false
        composeRule.setContent {
            FitGuardTheme {
                InfoBanner(
                    text = stringResource(R.string.preview_banner_offline),
                    onDismiss = { dismissed = true },
                    modifier = Modifier.testTag("info_banner"),
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.preview_banner_offline))
            .assertIsDisplayed()
        composeRule.onNodeWithTag("info_banner")
            .assert(
                SemanticsMatcher("polite live region") { node ->
                    node.config.getOrNull(SemanticsProperties.LiveRegion) ==
                        LiveRegionMode.Polite
                },
            )
        composeRule.onNodeWithContentDescription(context.getString(R.string.cd_dismiss))
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeRule.runOnIdle { assertTrue("InfoBanner onDismiss not invoked", dismissed) }
    }

    @Test
    fun labeledField_showsUnitAndInlineErrorAndReportsTyping() {
        val typed = mutableListOf<String>()
        composeRule.setContent {
            FitGuardTheme {
                LabeledField(
                    label = stringResource(R.string.preview_field_label),
                    value = stringResource(R.string.preview_field_error_value),
                    onValueChange = { typed += it },
                    unit = stringResource(R.string.preview_field_unit),
                    errorText = stringResource(R.string.preview_field_error),
                    numeric = true,
                    modifier = Modifier.testTag("labeled_field"),
                )
            }
        }

        val label = context.getString(R.string.preview_field_label)
        val unit = context.getString(R.string.preview_field_unit)
        val error = context.getString(R.string.preview_field_error)
        composeRule.onNodeWithText(label).assertIsDisplayed()
        composeRule.onNodeWithText(unit).assertIsDisplayed()
        composeRule.onNodeWithText(error).assertIsDisplayed()
        composeRule.onNode(hasSetTextAction())
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithContentDescription("$label, $unit").assertExists()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("126")
        composeRule.runOnIdle { assertEquals(listOf("126"), typed) }
    }

    @Test
    fun largeTextComponentsStayWithinScreenWidth() {
        composeRule.setContent {
            FitGuardTheme(largeText = true) {
                Column(
                    modifier = Modifier
                        .testTag("large_text_column")
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                ) {
                    PrimaryButton(
                        text = stringResource(R.string.preview_primary_action),
                        onClick = {},
                        modifier = Modifier.testTag("lt_primary_button"),
                        icon = Icons.Filled.Check,
                    )
                    QuickAddRow(
                        options = listOf(
                            QuickAddOption(
                                stringResource(R.string.preview_quick_add_water_glass),
                                Icons.Filled.AddCircle,
                                onClick = {},
                            ),
                            QuickAddOption(
                                stringResource(R.string.preview_quick_add_water_100),
                                Icons.Filled.Add,
                                onClick = {},
                            ),
                            QuickAddOption(
                                stringResource(R.string.preview_quick_add_water_custom),
                                Icons.Filled.Edit,
                                onClick = {},
                            ),
                        ),
                        modifier = Modifier.testTag("lt_quick_add_row"),
                    )
                    StatCard(
                        label = stringResource(R.string.preview_stat_label),
                        value = stringResource(R.string.preview_stat_value),
                        unit = stringResource(R.string.preview_stat_unit),
                        caption = stringResource(R.string.preview_stat_caption),
                        modifier = Modifier.testTag("lt_stat_card"),
                        accentColor = LocalFitGuardDataColors.current.glucose,
                    )
                    GoalRing(
                        label = stringResource(R.string.preview_goal_label),
                        progress = 0.65f,
                        modifier = Modifier.testTag("lt_goal_ring"),
                    )
                    MedicationRow(
                        name = stringResource(R.string.preview_medication_name),
                        nextDoseTime = stringResource(R.string.preview_medication_time),
                        onTaken = {},
                        onSnooze = {},
                        onMissed = {},
                        modifier = Modifier.testTag("lt_medication_row"),
                    )
                    InsightCard(
                        title = stringResource(R.string.preview_insight_title),
                        insight = stringResource(R.string.preview_insight_body),
                        details = stringResource(R.string.preview_insight_details),
                        modifier = Modifier.testTag("lt_insight_card"),
                    )
                    InfoBanner(
                        text = stringResource(R.string.preview_banner_offline),
                        onDismiss = {},
                        modifier = Modifier.testTag("lt_info_banner"),
                    )
                    LabeledField(
                        label = stringResource(R.string.preview_field_label),
                        value = stringResource(R.string.preview_field_error_value),
                        onValueChange = {},
                        unit = stringResource(R.string.preview_field_unit),
                        errorText = stringResource(R.string.preview_field_error),
                        numeric = true,
                        modifier = Modifier.testTag("lt_labeled_field"),
                    )
                }
            }
        }

        val rootBounds = composeRule.onNodeWithTag("large_text_column")
            .fetchSemanticsNode().boundsInRoot
        for (tag in listOf(
            "lt_primary_button",
            "lt_quick_add_row",
            "lt_stat_card",
            "lt_goal_ring",
            "lt_medication_row",
            "lt_insight_card",
            "lt_info_banner",
            "lt_labeled_field",
        )) {
            val node = composeRule.onNodeWithTag(tag)
            node.performScrollTo()
            val bounds = node.fetchSemanticsNode().boundsInRoot
            assertTrue("$tag width <= 0 in large text: $bounds", bounds.width > 0f)
            assertTrue("$tag clipped left: $bounds", bounds.left >= rootBounds.left - 1f)
            assertTrue("$tag clipped right: $bounds vs $rootBounds", bounds.right <= rootBounds.right + 1f)
        }
    }
}
