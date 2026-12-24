package com.fitguard.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.R
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.theme.FitGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationShellTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun str(@StringRes res: Int): String = context.getString(res)

    private fun setShell(
        diabetesStatus: DiabetesStatus = DiabetesStatus.NONE,
        largeText: Boolean = false,
    ) {
        composeRule.setContent {
            FitGuardTheme(darkTheme = false, largeText = largeText) {
                FitGuardApp(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(APP_ROOT_TAG),
                    diabetesStatus = diabetesStatus,
                )
            }
        }
        composeRule.waitForIdle()
    }

    private data class TileSpec(
        val tag: String,
        @StringRes val titleRes: Int,
        @StringRes val bodyRes: Int,
    )

    private val tileSpecs = listOf(
        TileSpec("log_tile_glucose_bp", R.string.log_tile_glucose_title, R.string.log_entry_glucose_body),
        TileSpec("log_tile_meal", R.string.log_tile_meal_title, R.string.log_entry_meal_body),
        TileSpec("log_tile_water", R.string.log_tile_water_title, R.string.log_entry_water_body),
        TileSpec("log_tile_activity", R.string.log_tile_activity_title, R.string.log_entry_activity_body),
        TileSpec(
            "log_tile_medication_dose",
            R.string.log_tile_medication_title,
            R.string.log_entry_medication_body,
        ),
    )

    @Test
    fun bottomNav_hasFourItemsOnlyInOrderAndInLowerScreen() {
        setShell()

        val items = listOf(
            "home" to R.string.nav_home,
            "log" to R.string.nav_log,
            "medication" to R.string.nav_medication,
            "profile" to R.string.nav_profile,
        )
        composeRule.onAllNodes(
            SemanticsMatcher("bottom navigation item") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)
                    ?.startsWith("nav_item_") == true
            },
        ).assertCountEquals(4)

        val root = composeRule.onNodeWithTag(APP_ROOT_TAG)
            .fetchSemanticsNode().boundsInRoot
        var previousLeft = root.left - 1f
        for ((id, labelRes) in items) {
            val item = composeRule.onNodeWithTag("nav_item_$id")
            item.assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .assert(
                    SemanticsMatcher("nav item $id exposes its label") { node ->
                        node.config.getOrNull(SemanticsProperties.Text)
                            ?.any { it.text == str(labelRes) } == true
                    },
                )
            val bounds = item.fetchSemanticsNode().boundsInRoot
            assertTrue("$id must be laid out left-to-right ($bounds)", bounds.left > previousLeft)
            assertTrue("$id must sit in the lower half for one-handed use", bounds.center.y > root.center.y)
            assertTrue("$id must stay inside the screen ($bounds vs $root)", bounds.right <= root.right + 1f)
            previousLeft = bounds.left
        }

        composeRule.onNodeWithTag("nav_item_home").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_log").assertIsNotSelected()
        composeRule.onNodeWithText(str(R.string.home_greeting)).assertIsDisplayed()
    }

    @Test
    fun tabs_switchScreensAndTrackSelection() {
        setShell()

        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_log").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_home").assertIsNotSelected()
        composeRule.onNodeWithText(str(R.string.log_prompt)).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_medication").assertIsSelected()
        composeRule.onNodeWithText(str(R.string.medication_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.medication_add_action)).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_profile").assertIsSelected()
        composeRule.onNodeWithText(str(R.string.profile_account_title)).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_home").assertIsSelected()
        composeRule.onNodeWithText(str(R.string.home_greeting)).assertIsDisplayed()
    }

    @Test
    fun logTab_showsExactlyFiveLargeTiles_andEachOpensSinglePurposeScreen() {
        setShell()
        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodes(
            SemanticsMatcher("log tile") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)
                    ?.startsWith("log_tile_") == true
            },
        ).assertCountEquals(5)
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(0)
        composeRule.onNodeWithText(str(R.string.log_prompt)).assertIsDisplayed()

        for (tile in tileSpecs) {
            composeRule.onNodeWithTag(tile.tag)
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(80.dp)
                .assertWidthIsAtLeast(48.dp)
                .performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithText(str(tile.titleRes)).assertIsDisplayed()
            composeRule.onNodeWithText(str(tile.bodyRes)).assertIsDisplayed()
            composeRule.onAllNodesWithTag("primary_button").assertCountEquals(0)
            composeRule.onNodeWithTag("bottom_navigation").assertIsDisplayed()
            composeRule.onNodeWithContentDescription(str(R.string.cd_navigate_back))
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
                .performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag(tile.tag).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun homeAndMedicationPrimaryActions_navigate_andTabOrBackReturnsToRoot() {
        setShell()

        composeRule.onNodeWithTag("primary_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_log").assertIsSelected()
        composeRule.onNodeWithText(str(R.string.log_prompt)).assertIsDisplayed()

        composeRule.onNodeWithTag("log_tile_glucose_bp").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.log_entry_glucose_body)).assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_log").assertIsSelected()
        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.log_prompt)).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("primary_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.medication_add_placeholder)).assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_medication").assertIsSelected()

        composeRule.onNodeWithTag("navigate_back").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.medication_add_action)).assertIsDisplayed()

        composeRule.onNodeWithTag("nav_item_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.home_greeting)).assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_home").assertIsSelected()
    }

    @Test
    fun systemBack_returnsFromSubScreenToItsTabRoot() {
        setShell()
        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("log_tile_water").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.log_entry_water_body)).assertIsDisplayed()

        Espresso.pressBack()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(str(R.string.log_prompt)).assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_log").assertIsSelected()
    }

    @Test
    fun predictionEntry_isShownOnlyWhenNotDiagnosed() {
        val status = mutableStateOf(DiabetesStatus.UNKNOWN)
        composeRule.setContent {
            FitGuardTheme(darkTheme = false) {
                FitGuardApp(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(APP_ROOT_TAG),
                    diabetesStatus = status.value,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()

        val hiddenStatuses = listOf(
            DiabetesStatus.TYPE_1,
            DiabetesStatus.TYPE_2,
            DiabetesStatus.UNKNOWN,
        )
        for (hidden in hiddenStatuses) {
            composeRule.runOnUiThread { status.value = hidden }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("prediction_entry").assertDoesNotExist()
            composeRule.onAllNodesWithText(str(R.string.profile_prediction_title))
                .assertCountEquals(0)
            composeRule.onAllNodesWithTag("primary_button").assertCountEquals(0)
        }

        composeRule.runOnUiThread { status.value = DiabetesStatus.NONE }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prediction_entry").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.profile_prediction_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.profile_prediction_body)).assertIsDisplayed()
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(1)

        composeRule.onNodeWithTag("primary_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.prediction_placeholder_body)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.screening_disclaimer)).assertIsDisplayed()
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(0)
        composeRule.onNodeWithTag("nav_item_profile").assertIsSelected()

        composeRule.onNodeWithTag("navigate_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("prediction_entry").assertIsDisplayed()
    }

    @Test
    fun profile_progressiveDisclosureRevealsSecondaryItemsAndSignOutDialog() {
        setShell(DiabetesStatus.NONE)
        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()

        for (tag in listOf("profile_row_export", "profile_row_privacy", "profile_row_signout")) {
            composeRule.onNodeWithTag(tag).assertDoesNotExist()
        }
        for (tag in listOf("profile_row_account", "profile_row_goals", "profile_row_accessibility")) {
            composeRule.onNodeWithTag(tag)
                .performScrollTo()
                .assertIsDisplayed()
                .assertHasClickAction()
                .assertHeightIsAtLeast(48.dp)
        }

        val collapsed = str(R.string.profile_show_more_collapsed)
        val expanded = str(R.string.profile_show_more_expanded)
        composeRule.onNodeWithTag("profile_disclosure")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, collapsed),
            )
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_disclosure")
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expanded),
            )

        for (tag in listOf("profile_row_export", "profile_row_privacy", "profile_row_signout")) {
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }

        composeRule.onNodeWithTag("profile_row_privacy").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.profile_privacy_placeholder)).assertIsDisplayed()
        composeRule.onNodeWithTag("navigate_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_row_export").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("profile_row_signout").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("signout_dialog").assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.profile_signout_dialog_title)).assertIsDisplayed()
        composeRule.onNodeWithTag("signout_dialog_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("signout_dialog").assertDoesNotExist()

        composeRule.onNodeWithTag("profile_row_signout").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("signout_dialog_confirm").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("signout_dialog").assertDoesNotExist()

        composeRule.onNodeWithTag("profile_disclosure")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_row_export").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_disclosure")
            .assert(
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, collapsed),
            )
    }

    @Test
    fun everyTopLevelTab_hasAtMostOnePrimaryAction() {
        setShell(DiabetesStatus.NONE)
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(1)

        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(0)

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(1)

        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("primary_button").assertCountEquals(1)
    }
}

internal const val APP_ROOT_TAG = "app_root"
