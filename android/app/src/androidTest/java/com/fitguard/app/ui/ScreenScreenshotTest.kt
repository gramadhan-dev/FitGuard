package com.fitguard.app.ui

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.theme.FitGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Captures every shell screen and sub-destination in light and dark themes,
 * normal and large-text modes, asserting the captured root has real size.
 * PNGs are written to shared Pictures storage so they survive test-app
 * cleanup.
 */
class ScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun normalTextScreenScreenshots() {
        captureScreens(darkTheme = false, largeText = false, suffix = "normal")
    }

    @Test
    fun largeTextScreenScreenshots() {
        captureScreens(darkTheme = false, largeText = true, suffix = "large-text")
    }

    @Test
    fun darkNormalTextScreenScreenshots() {
        captureScreens(darkTheme = true, largeText = false, suffix = "dark-normal")
    }

    @Test
    fun darkLargeTextScreenScreenshots() {
        captureScreens(darkTheme = true, largeText = true, suffix = "dark-large-text")
    }

    private fun captureScreens(
        darkTheme: Boolean,
        largeText: Boolean,
        suffix: String,
    ) {
        val status = mutableStateOf(DiabetesStatus.NONE)
        composeRule.setContent {
            FitGuardTheme(darkTheme = darkTheme, largeText = largeText) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(APP_ROOT_TAG),
                ) {
                    FitGuardApp(
                        modifier = Modifier.fillMaxSize(),
                        diabetesStatus = status.value,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        capture("screen-home-$suffix.png")

        composeRule.onNodeWithTag("nav_item_log").performClick()
        composeRule.waitForIdle()
        capture("screen-log-$suffix.png")

        val logScreens = listOf(
            "log_tile_glucose_bp" to "glucose",
            "log_tile_meal" to "meal",
            "log_tile_water" to "water",
            "log_tile_activity" to "activity",
            "log_tile_medication_dose" to "medication-dose",
        )
        for ((tag, id) in logScreens) {
            composeRule.onNodeWithTag(tag).performScrollTo().performClick()
            composeRule.waitForIdle()
            capture("screen-log-entry-$id-$suffix.png")
            composeRule.onNodeWithTag("navigate_back").performClick()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("nav_item_medication").performClick()
        composeRule.waitForIdle()
        capture("screen-medication-$suffix.png")
        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("screen-add-medication-$suffix.png")
        composeRule.onNodeWithTag("navigate_back").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_item_profile").performClick()
        composeRule.waitForIdle()
        capture("screen-profile-$suffix.png")

        // Diagnosis status hides the prediction entry (PRD §6.5 gate).
        composeRule.runOnUiThread { status.value = DiabetesStatus.TYPE_1 }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("prediction_entry").fetchSemanticsNodes().let {
            assertTrue("Prediction entry must be hidden for diagnosed users", it.isEmpty())
        }
        capture("screen-profile-gated-$suffix.png")

        composeRule.runOnUiThread { status.value = DiabetesStatus.NONE }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("primary_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("screen-prediction-$suffix.png")
        composeRule.onNodeWithTag("navigate_back").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("profile_disclosure").performScrollTo().performClick()
        composeRule.waitForIdle()
        capture("screen-profile-expanded-$suffix.png")

        val profileSections = listOf(
            "profile_row_account" to "account",
            "profile_row_goals" to "goals",
            "profile_row_accessibility" to "accessibility",
            "profile_row_export" to "export",
            "profile_row_privacy" to "privacy",
        )
        for ((tag, id) in profileSections) {
            composeRule.onNodeWithTag(tag).performScrollTo().performClick()
            composeRule.waitForIdle()
            capture("screen-profile-section-$id-$suffix.png")
            composeRule.onNodeWithTag("navigate_back").performClick()
            composeRule.waitForIdle()
        }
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
