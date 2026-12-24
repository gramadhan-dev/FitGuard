package com.fitguard.app.ui

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.theme.FitGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Captures the onboarding UI walkthrough (PRD.md §6.1) in light and dark
 * themes, normal and large-text modes. PNGs go to shared Pictures storage so
 * they survive test-app cleanup.
 */
class OnboardingScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun normalTextOnboardingScreenshots() {
        captureOnboarding(darkTheme = false, largeText = false, suffix = "normal")
    }

    @Test
    fun largeTextOnboardingScreenshots() {
        captureOnboarding(darkTheme = false, largeText = true, suffix = "large-text")
    }

    @Test
    fun darkNormalTextOnboardingScreenshots() {
        captureOnboarding(darkTheme = true, largeText = false, suffix = "dark-normal")
    }

    @Test
    fun darkLargeTextOnboardingScreenshots() {
        captureOnboarding(darkTheme = true, largeText = true, suffix = "dark-large-text")
    }

    private fun captureOnboarding(
        darkTheme: Boolean,
        largeText: Boolean,
        suffix: String,
    ) {
        composeRule.setContent {
            FitGuardTheme(darkTheme = darkTheme, largeText = largeText) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(APP_ROOT_TAG),
                ) {
                    FitGuardApp(
                        modifier = Modifier.fillMaxSize(),
                        diabetesStatus = DiabetesStatus.NONE,
                        startOnboarding = true,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        capture("onboarding-welcome-$suffix.png")

        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("onboarding-auth-signin-$suffix.png")

        // Reset-password mode: empty form and sent confirmation banner.
        composeRule.onNodeWithTag("auth_forgot_password").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("navigate_back").performScrollTo()
        composeRule.waitForIdle()
        capture("onboarding-auth-reset-$suffix.png")

        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextReplacement("siti@example.com")
        Espresso.closeSoftKeyboard()
        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_reset_sent").performScrollTo()
        composeRule.waitForIdle()
        capture("onboarding-auth-reset-sent-$suffix.png")

        composeRule.onNodeWithTag("auth_reset_back").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextReplacement("")
        Espresso.closeSoftKeyboard()

        composeRule.onNodeWithTag("auth_switch_mode").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("navigate_back").performScrollTo()
        composeRule.waitForIdle()
        capture("onboarding-auth-signup-$suffix.png")

        composeRule.onNodeWithTag("auth_email_field")
            .performScrollTo()
            .performTextReplacement("siti@example.com")
        composeRule.onNodeWithTag("auth_password_field")
            .performScrollTo()
            .performTextReplacement("rahasia123")
        Espresso.closeSoftKeyboard()
        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("onboarding-setup-about-$suffix.png")

        composeRule.onNodeWithTag("setup_name")
            .performScrollTo()
            .performTextInput("Siti")
        composeRule.onNodeWithTag("setup_birth_year")
            .performScrollTo()
            .performTextInput("1975")
        composeRule.onNodeWithTag("setup_sex_female").performScrollTo().performClick()
        composeRule.onNodeWithTag("setup_height")
            .performScrollTo()
            .performTextInput("160")
        composeRule.onNodeWithTag("setup_weight")
            .performScrollTo()
            .performTextInput("60")
        Espresso.closeSoftKeyboard()
        composeRule.onNodeWithTag("setup_bmi_card").performScrollTo()
        composeRule.waitForIdle()
        capture("onboarding-setup-about-bmi-$suffix.png")

        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_diabetes_none").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("navigate_back").performScrollTo()
        composeRule.waitForIdle()
        capture("onboarding-setup-diabetes-$suffix.png")

        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("onboarding-setup-preferences-$suffix.png")
    }

    private fun capture(fileName: String) {
        val root = composeRule.onNodeWithTag(APP_ROOT_TAG)
        val bounds = root.fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Root has no size for $fileName: $bounds",
            bounds.width > 0f && bounds.height > 0f,
        )
        val bitmap = root.captureToImage().asAndroidBitmap()
        saveToPictures(bitmap, fileName)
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
