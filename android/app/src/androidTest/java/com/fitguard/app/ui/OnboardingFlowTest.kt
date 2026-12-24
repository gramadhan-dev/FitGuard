package com.fitguard.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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
import org.junit.Rule
import org.junit.Test

class OnboardingFlowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun str(@StringRes res: Int, vararg args: Any): String = context.getString(res, *args)

    private val primaryTag = "primary_button"

    private fun setOnboarding() {
        composeRule.setContent {
            FitGuardTheme(darkTheme = false, largeText = false) {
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

    private fun goFromWelcomeToAuth() {
        composeRule.onNodeWithText(str(R.string.welcome_title)).assertIsDisplayed()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.auth_title)).assertIsDisplayed()
    }

    private fun submitValidSignIn() {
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

    private fun fillAboutStep() {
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

    @Test
    fun fullWalkthrough_welcomeAuthProfileSetupToHome() {
        setOnboarding()

        // Welcome
        composeRule.onNodeWithTag("bottom_navigation").assertDoesNotExist()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithText(str(R.string.welcome_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.welcome_body)).assertIsDisplayed()
        for (point in listOf(
            R.string.welcome_point_log,
            R.string.welcome_point_medication,
            R.string.welcome_point_prediction,
        )) {
            composeRule.onNodeWithText(str(point)).performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithText(str(R.string.welcome_footnote)).performScrollTo().assertIsDisplayed()
        clickPrimary()

        // Auth entry (sign in default)
        composeRule.onNodeWithText(str(R.string.auth_title)).assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_navigation").assertDoesNotExist()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithTag("auth_email_field").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_field").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.auth_primary_signin)).assertIsDisplayed()

        // Switch to sign up: verification copy appears, primary action stays unique.
        composeRule.onNodeWithTag("auth_switch_mode").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.auth_verification_note)).assertExists()
        composeRule.onNodeWithText(str(R.string.auth_primary_signup)).assertExists()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)

        // Invalid submit explains errors in place and stays on auth.
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.auth_error_email_required)).assertExists()
        composeRule.onNodeWithText(str(R.string.auth_error_password_required)).assertExists()
        composeRule.onNodeWithText(str(R.string.auth_title)).assertIsDisplayed()

        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextInput("siti@example.com")
        composeRule.onNodeWithTag("auth_password_field")
            .performScrollTo()
            .performTextInput("1234567")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.auth_error_password_too_short)).assertExists()
        composeRule.onNodeWithText(str(R.string.auth_error_email_required)).assertDoesNotExist()

        composeRule.onNodeWithTag("auth_password_field")
            .performScrollTo()
            .performTextReplacement("rahasia123")
        Espresso.closeSoftKeyboard()
        clickPrimary()

        // Profile setup step 1: about you
        composeRule.onNodeWithText(str(R.string.setup_step_about_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.onboarding_step_progress, 1, 3)).assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_navigation").assertDoesNotExist()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithText(str(R.string.setup_bmi_empty)).performScrollTo().assertIsDisplayed()

        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_error_required)).assertExists()
        composeRule.onNodeWithText(str(R.string.setup_birth_year_error)).assertExists()
        composeRule.onNodeWithText(str(R.string.setup_sex_error)).assertExists()
        composeRule.onNodeWithText(str(R.string.setup_height_error)).assertExists()
        composeRule.onNodeWithText(str(R.string.setup_weight_error)).assertExists()

        fillAboutStep()
        composeRule.onNodeWithTag("setup_sex_female").performScrollTo().assertIsSelected()
        composeRule.onNodeWithTag("setup_sex_male").performScrollTo().assertIsNotSelected()
        composeRule.onNodeWithTag("setup_bmi_value")
            .performScrollTo()
            .assertTextContains(str(R.string.setup_bmi_result, "23.4"))
        composeRule.onNodeWithText(str(R.string.setup_bmi_normal)).assertExists()
        composeRule.onNodeWithText(str(R.string.setup_error_required)).assertDoesNotExist()
        clickPrimary()

        // Profile setup step 2: diabetes status with plain-language explanations
        composeRule.onNodeWithText(str(R.string.setup_step_diabetes_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.onboarding_step_progress, 2, 3)).assertIsDisplayed()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        val diabetesSpecs = listOf(
            "type1" to (R.string.setup_diabetes_type1_title to R.string.setup_diabetes_type1_body),
            "type2" to (R.string.setup_diabetes_type2_title to R.string.setup_diabetes_type2_body),
            "none" to (R.string.setup_diabetes_none_title to R.string.setup_diabetes_none_body),
            "unknown" to (R.string.setup_diabetes_unknown_title to R.string.setup_diabetes_unknown_body),
        )
        for ((value, pair) in diabetesSpecs) {
            val (titleRes, bodyRes) = pair
            composeRule.onNodeWithTag("setup_diabetes_$value")
                .performScrollTo()
                .assertIsDisplayed()
                .assertIsNotSelected()
            composeRule.onNodeWithText(str(titleRes)).assertExists()
            composeRule.onNodeWithText(str(bodyRes)).assertExists()
        }
        composeRule.onNodeWithText(str(R.string.setup_diabetes_gating_note))
            .performScrollTo()
            .assertIsDisplayed()

        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_diabetes_error)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.setup_step_diabetes_title)).assertIsDisplayed()

        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_diabetes_none").assertIsSelected()
        composeRule.onNodeWithTag("setup_diabetes_unknown").assertIsNotSelected()
        composeRule.onNodeWithText(str(R.string.setup_diabetes_error)).assertDoesNotExist()
        clickPrimary()

        // Profile setup step 3: goals and preferences
        composeRule.onNodeWithText(str(R.string.setup_step_prefs_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.onboarding_step_progress, 3, 3)).assertIsDisplayed()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .assertTextContains("2000")
        composeRule.onNodeWithTag("setup_steps_goal")
            .performScrollTo()
            .assertTextContains("8000")
        composeRule.onNodeWithTag("setup_large_text_toggle")
            .performScrollTo()
            .assertIsOff()
            .assertIsDisplayed()
            .assertHasClickAction()
        composeRule.onNodeWithTag("setup_language_id").performScrollTo().assertIsSelected()
        composeRule.onNodeWithTag("setup_language_en").performScrollTo().assertIsNotSelected()

        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .performTextReplacement("5")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_water_goal_error))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.setup_step_prefs_title)).assertIsDisplayed()

        composeRule.onNodeWithTag("setup_water_goal")
            .performScrollTo()
            .performTextReplacement("2500")
        composeRule.onNodeWithTag("setup_large_text_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("setup_large_text_toggle").assertIsOn()
        composeRule.onNodeWithTag("setup_language_en").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_language_en").assertIsSelected()
        composeRule.onNodeWithTag("setup_language_id").assertIsNotSelected()
        composeRule.onNodeWithText(str(R.string.setup_water_goal_error)).assertDoesNotExist()

        clickPrimary()

        // Finishing lands on Home in the four-tab shell.
        composeRule.onNodeWithTag("bottom_navigation").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_item_home").assertIsSelected()
        composeRule.onNodeWithText(str(R.string.home_greeting)).assertIsDisplayed()
        composeRule.onAllNodesWithText(str(R.string.welcome_title)).assertCountEquals(0)
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
    }

    @Test
    fun auth_resetFlow_validatesEmailAndShowsConfirmationState() {
        setOnboarding()
        goFromWelcomeToAuth()

        composeRule.onNodeWithTag("auth_forgot_password").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.auth_intro_reset)).assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_field").assertDoesNotExist()
        composeRule.onNodeWithTag("auth_google_button").assertDoesNotExist()
        composeRule.onNodeWithText(str(R.string.auth_primary_reset)).assertIsDisplayed()

        clickPrimary()
        composeRule.onNodeWithText(str(R.string.auth_error_email_required)).assertExists()
        composeRule.onNodeWithTag("auth_reset_sent").assertDoesNotExist()

        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextInput("bukan-email")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.auth_error_email_invalid)).assertExists()
        composeRule.onNodeWithTag("auth_reset_sent").assertDoesNotExist()

        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextReplacement("siti@example.com")
        Espresso.closeSoftKeyboard()
        clickPrimary()
        composeRule.onNodeWithTag("auth_reset_sent").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.auth_reset_sent)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(str(R.string.cd_dismiss))
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)

        composeRule.onNodeWithTag("auth_reset_back").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_password_field").assertExists()
        composeRule.onNodeWithText(str(R.string.auth_primary_signin)).assertIsDisplayed()
        composeRule.onNodeWithTag("auth_reset_sent").assertDoesNotExist()
    }

    @Test
    fun auth_googleButton_opensProfileSetup() {
        setOnboarding()
        goFromWelcomeToAuth()

        composeRule.onNodeWithTag("auth_google_button")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(56.dp)
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.setup_step_about_title)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.onboarding_step_progress, 1, 3)).assertIsDisplayed()
    }

    @Test
    fun profileSetup_backNavigation_preservesEnteredValues() {
        setOnboarding()
        goFromWelcomeToAuth()
        composeRule.onNodeWithTag("navigate_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.welcome_title)).assertIsDisplayed()

        clickPrimary()
        submitValidSignIn()
        fillAboutStep()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_step_diabetes_title)).assertIsDisplayed()
        composeRule.onNodeWithTag("setup_diabetes_unknown").performScrollTo().performClick()
        clickPrimary()
        composeRule.onNodeWithText(str(R.string.setup_step_prefs_title)).assertIsDisplayed()

        composeRule.onNodeWithTag("navigate_back").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.setup_step_diabetes_title)).assertExists()
        composeRule.onNodeWithTag("setup_diabetes_unknown").performScrollTo().assertIsSelected()

        composeRule.onNodeWithTag("navigate_back").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(str(R.string.setup_step_about_title)).assertExists()
        composeRule.onNodeWithTag("setup_name").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("setup_name").assertTextContains("Siti")
        composeRule.onNodeWithTag("setup_height").performScrollTo().assertTextContains("160")
        composeRule.onNodeWithTag("setup_sex_female").performScrollTo().assertIsSelected()
    }

    @Test
    fun everyOnboardingScreen_hasExactlyOnePrimaryAction() {
        setOnboarding()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)

        clickPrimary()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithTag("auth_forgot_password").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithTag("auth_reset_back").performScrollTo().performClick()
        composeRule.waitForIdle()

        submitValidSignIn()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        fillAboutStep()
        clickPrimary()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        clickPrimary()
        composeRule.onAllNodesWithTag(primaryTag).assertCountEquals(1)
    }
}
