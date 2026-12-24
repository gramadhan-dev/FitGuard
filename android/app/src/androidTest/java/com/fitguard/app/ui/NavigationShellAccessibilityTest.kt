package com.fitguard.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.R
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.theme.FitGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NavigationShellAccessibilityTest {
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

    private val tileTags = listOf(
        "log_tile_glucose_bp",
        "log_tile_meal",
        "log_tile_water",
        "log_tile_activity",
        "log_tile_medication_dose",
    )

    private fun assertAllContentWithinRootWidth(tab: String) {
        val root = composeRule.onNodeWithTag(APP_ROOT_TAG)
            .fetchSemanticsNode().boundsInRoot
        val nodes = composeRule.onAllNodes(
            SemanticsMatcher("all semantics nodes") { true },
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("No semantics nodes found on $tab", nodes.isNotEmpty())
        for (node in nodes) {
            val bounds = node.boundsInRoot
            if (bounds.width <= 0f) continue
            assertTrue(
                "$tab node ${node.config} clipped left: $bounds vs $root",
                bounds.left >= root.left - 1f,
            )
            assertTrue(
                "$tab node ${node.config} clipped right: $bounds vs $root",
                bounds.right <= root.right + 1f,
            )
        }
    }

    @Test
    fun largeText_allTabsStayWithinScreenWidth() {
        setShell(diabetesStatus = DiabetesStatus.NONE, largeText = true)

        assertAllContentWithinRootWidth("home")
        composeRule.onNodeWithText(str(R.string.home_greeting)).assertIsDisplayed()
        composeRule.onNodeWithTag("primary_button").assertHeightIsAtLeast(56.dp)

        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("log")
        for (tag in tileTags) {
            composeRule.onNodeWithTag(tag)
                .performScrollTo()
                .assertIsDisplayed()
                .assertHeightIsAtLeast(80.dp)
        }

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("medication")
        composeRule.onNodeWithText(str(R.string.medication_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithTag("primary_button").assertHeightIsAtLeast(56.dp)

        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("profile")
        composeRule.onNodeWithTag("prediction_entry").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_disclosure").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("profile_disclosure").performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("profile expanded")
        for (tag in listOf("profile_row_export", "profile_row_privacy", "profile_row_signout")) {
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }

        for (id in listOf("home", "log", "medication", "profile")) {
            composeRule.onNodeWithTag("nav_item_$id")
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
    }

    @Test
    fun screenReaderOrder_followsVisualOrderOnEveryTab() {
        setShell(diabetesStatus = DiabetesStatus.NONE)

        fun topOf(tag: String): Float =
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.top

        fun topOfText(@StringRes res: Int): Float =
            composeRule.onNodeWithText(str(res)).fetchSemanticsNode().boundsInRoot.top

        assertTrue(topOfText(R.string.home_greeting) < topOfText(R.string.home_summary_title))
        assertTrue(topOfText(R.string.home_summary_title) < topOf("primary_button"))

        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        val tileTops = tileTags.map { topOf(it) }
        for (index in 0 until tileTops.lastIndex) {
            assertTrue(
                "Log tiles must be read top-to-bottom: $tileTops",
                tileTops[index] < tileTops[index + 1],
            )
        }

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        assertTrue(topOfText(R.string.medication_empty_title) < topOf("primary_button"))

        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()
        val profileTops = listOf(
            topOf("prediction_entry"),
            topOf("profile_row_account"),
            topOf("profile_row_goals"),
            topOf("profile_row_accessibility"),
            topOf("profile_disclosure"),
        )
        for (index in 0 until profileTops.lastIndex) {
            assertTrue(
                "Profile items must be read top-to-bottom: $profileTops",
                profileTops[index] < profileTops[index + 1],
            )
        }

        val navLefts = listOf("home", "log", "medication", "profile").map { id ->
            composeRule.onNodeWithTag("nav_item_$id")
                .fetchSemanticsNode().boundsInRoot.left
        }
        for (index in 0 until navLefts.lastIndex) {
            assertTrue(
                "Bottom nav must be read left-to-right: $navLefts",
                navLefts[index] < navLefts[index + 1],
            )
        }
    }

    @Test
    fun oneHanded_bottomNavStaysReachableOnSubScreens() {
        setShell()
        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("log_tile_glucose_bp").performClick()
        composeRule.waitForIdle()

        val root = composeRule.onNodeWithTag(APP_ROOT_TAG)
            .fetchSemanticsNode().boundsInRoot
        for (id in listOf("home", "log", "medication", "profile")) {
            val item = composeRule.onNodeWithTag("nav_item_$id")
                .assertIsDisplayed()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
            val bounds = item.fetchSemanticsNode().boundsInRoot
            assertTrue("$id should remain in lower half on sub-screens", bounds.center.y > root.center.y)
            assertTrue("$id should stay inside the screen", bounds.bottom <= root.bottom + 1f)
        }
    }
}
