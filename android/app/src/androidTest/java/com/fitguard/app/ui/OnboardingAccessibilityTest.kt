package com.fitguard.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.R
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.theme.FitGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun str(@StringRes res: Int, vararg args: Any): String = context.getString(res, *args)

    private val primaryTag = "primary_button"

    private fun setOnboarding(largeText: Boolean = false) {
        composeRule.setContent {
            FitGuardTheme(darkTheme = false, largeText = largeText) {
                FitGuardApp(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(APP_ROOT_TAG),
                    diabetesStatus = DiabetesStatus.NONE,
                    startOnboarding = true,
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun clickPrimary() {
        composeRule.onNodeWithTag(primaryTag).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    private fun fillAbout() {
        composeRule.onNodeWithTag("setup_name")
            .performScrollTo()
            .performTextInput("Siti")
        composeRule.onNodeWithTag("setup_birth_year")
            .performScrollTo()
            .performTextInput("1975")
        composeRule.onNodeWithTag("setup_sex_female")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("setup_height")
            .performScrollTo()
            .performTextInput("160")
        composeRule.onNodeWithTag("setup_weight")
            .performScrollTo()
            .performTextInput("60")
        Espresso.closeSoftKeyboard()
    }

    private fun submitSignInAndReachAbout() {
        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextReplacement("siti@example.com")
        composeRule.onNodeWithTag("auth_password_field")
            .performScrollTo()
            .performTextInput("rahasia123")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_step_about_title)).assertIsDisplayed()
    }

    private fun assertAllContentWithinRootWidth(label: String) {
        val root = composeRule.onNodeWithTag(APP_ROOT_TAG)
            .fetchSemanticsNode().boundsInRoot
        val nodes = composeRule.onAllNodes(
            SemanticsMatcher("all semantics nodes") { true },
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("No semantics nodes found on $label", nodes.isNotEmpty())
        for (node in nodes) {
            val bounds = node.boundsInRoot
            if (bounds.width <= 0f) continue
            assertTrue(
                "$label node ${node.config} clipped left: $bounds vs $root",
                bounds.left >= root.left - 1f,
            )
            assertTrue(
                "$label node ${node.config} clipped right: $bounds vs $root",
                bounds.right <= root.right + 1f,
            )
        }
    }

    @Test
    fun largeText_allOnboardingScreensAndErrorStatesStayWithinScreenWidth() {
        setOnboarding(largeText = true)

        assertAllContentWithinRootWidth("welcome")
        clickPrimary()

        assertAllContentWithinRootWidth("auth sign in")
        clickPrimary()
        assertAllContentWithinRootWidth("auth sign in errors")

        composeRule.onNodeWithTag("auth_switch_mode").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("auth sign up")

        composeRule.onNodeWithTag("auth_switch_mode").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_forgot_password").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("auth reset")
        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextInput("siti@example.com")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        assertAllContentWithinRootWidth("auth reset sent")
        composeRule.onNodeWithTag("auth_reset_back").performScrollTo().performClick()
        composeRule.waitForIdle()

        submitSignInAndReachAbout()
        clickPrimary()
        assertAllContentWithinRootWidth("setup about errors")

        fillAbout()
        assertAllContentWithinRootWidth("setup about filled")
        clickPrimary()

        composeRule.onNodeWithText(str(R.string.setup_step_diabetes_title)).assertIsDisplayed()
        clickPrimary()
        assertAllContentWithinRootWidth("setup diabetes error")
        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("setup diabetes selected")
        clickPrimary()

        composeRule.onNodeWithText(str(R.string.setup_step_prefs_title)).assertIsDisplayed()
        assertAllContentWithinRootWidth("setup preferences")
        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .performTextReplacement("5")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        assertAllContentWithinRootWidth("setup preferences error")
        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .performTextReplacement("2500")
        Espresso.closeSoftKeyboard()
        composeRule.onNodeWithTag("setup_large_text_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertAllContentWithinRootWidth("setup preferences toggled")
    }

    @Test
    fun screenReaderOrder_followsVisualOrderOnEveryOnboardingScreen() {
        setOnboarding(largeText = false)

        fun topOfTag(tag: String): Float =
            composeRule.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

        fun topOfText(@StringRes res: Int): Float =
            composeRule.onNodeWithText(str(res)).fetchSemanticsNode().positionInRoot.y

        fun assertIncreasing(label: String, tops: List<Float>) {
            for (index in 0 until tops.lastIndex) {
                assertTrue(
                    "$label must read top-to-bottom: $tops",
                    tops[index] < tops[index + 1],
                )
            }
        }

        assertIncreasing(
            "Welcome",
            listOf(
                topOfText(R.string.welcome_title),
                topOfText(R.string.welcome_body),
                topOfTag("welcome_points"),
                topOfTag(primaryTag),
                topOfText(R.string.welcome_footnote),
            ),
        )
        clickPrimary()

        assertIncreasing(
            "Auth sign in",
            listOf(
                topOfTag("auth_email_field"),
                topOfTag("auth_password_field"),
                topOfTag(primaryTag),
                topOfTag("auth_google_button"),
                topOfTag("auth_forgot_password"),
                topOfTag("auth_switch_mode"),
                topOfText(R.string.auth_password_note),
            ),
        )
        submitSignInAndReachAbout()

        assertIncreasing(
            "Setup about",
            listOf(
                topOfTag("setup_name"),
                topOfTag("setup_birth_year"),
                topOfTag("setup_sex_male"),
                topOfTag("setup_sex_female"),
                topOfTag("setup_height"),
                topOfTag("setup_weight"),
                topOfTag("setup_bmi_card"),
                topOfTag(primaryTag),
            ),
        )
        fillAbout()
        clickPrimary()

        assertIncreasing(
            "Setup diabetes",
            listOf(
                topOfTag("setup_diabetes_type1"),
                topOfTag("setup_diabetes_type2"),
                topOfTag("setup_diabetes_none"),
                topOfTag("setup_diabetes_unknown"),
                topOfText(R.string.setup_diabetes_gating_note),
                topOfTag(primaryTag),
            ),
        )
        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        clickPrimary()

        assertIncreasing(
            "Setup preferences",
            listOf(
                topOfTag("setup_water_goal"),
                topOfTag("setup_steps_goal"),
                topOfTag("setup_large_text_toggle"),
                topOfTag("setup_language_id"),
                topOfTag("setup_language_en"),
                topOfTag(primaryTag),
            ),
        )
    }

    @Test
    fun touchTargets_areAtLeast48dpOnEveryOnboardingScreen() {
        setOnboarding(largeText = false)

        composeRule.onNodeWithTag(primaryTag)
            .assertHeightIsAtLeast(56.dp)
            .assertWidthIsAtLeast(48.dp)
        clickPrimary()

        composeRule.onNodeWithTag("navigate_back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag("auth_password_field")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag(primaryTag)
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag("auth_google_button")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
            .assertWidthIsAtLeast(48.dp)
        composeRule.onNodeWithTag("auth_forgot_password")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        composeRule.onNodeWithTag("auth_switch_mode")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)

        submitSignInAndReachAbout()
        composeRule.onNodeWithTag("navigate_back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        for (tag in listOf("setup_name", "setup_birth_year", "setup_height", "setup_weight")) {
            composeRule.onNodeWithTag(tag)
                .performScrollTo()
                .assertHeightIsAtLeast(56.dp)
        }
        for (tag in listOf("setup_sex_male", "setup_sex_female")) {
            composeRule.onNodeWithTag(tag)
                .performScrollTo()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .assertHasClickAction()
        }
        fillAbout()
        clickPrimary()

        composeRule.onNodeWithTag("navigate_back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        for (value in listOf("type1", "type2", "none", "unknown")) {
            composeRule.onNodeWithTag("setup_diabetes_$value")
                .performScrollTo()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .assertHasClickAction()
        }
        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        clickPrimary()

        composeRule.onNodeWithTag("navigate_back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag("setup_steps_goal")
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
        composeRule.onNodeWithTag("setup_large_text_toggle")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .assertHasClickAction()
        for (value in listOf("id", "en")) {
            composeRule.onNodeWithTag("setup_language_$value")
                .performScrollTo()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
                .assertHasClickAction()
        }
        composeRule.onNodeWithTag(primaryTag)
            .performScrollTo()
            .assertHeightIsAtLeast(56.dp)
    }

    @Test
    fun iconButtons_haveScreenReaderLabels() {
        setOnboarding(largeText = false)
        clickPrimary()

        composeRule.onNodeWithContentDescription(str(R.string.cd_navigate_back))
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)

        composeRule.onNodeWithTag("auth_forgot_password").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextInput("siti@example.com")
        Espresso.closeSoftKeyboard()
        clickPrimary()

        composeRule.onNodeWithContentDescription(str(R.string.cd_dismiss))
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_reset_sent").assertDoesNotExist()
    }
}
