package com.fitguard.app.ui.theme

import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

/**
 * Renders the design-system specimen in light, dark and large-text modes and
 * writes PNG evidence to shared Pictures storage (survives test-app cleanup).
 */
class ThemeScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lightThemeScreenshot() {
        capture(fileName = "theme-light.png", darkTheme = false, largeText = false)
    }

    @Test
    fun darkThemeScreenshot() {
        capture(fileName = "theme-dark.png", darkTheme = true, largeText = false)
    }

    @Test
    fun largeTextThemeScreenshot() {
        capture(fileName = "theme-large-text.png", darkTheme = false, largeText = true)
    }

    private fun capture(fileName: String, darkTheme: Boolean, largeText: Boolean) {
        composeRule.setContent {
            FitGuardTheme(darkTheme = darkTheme, largeText = largeText) {
                ThemeSpecimen()
            }
        }
        composeRule.waitForIdle()

        val bitmap = composeRule
            .onNodeWithTag("theme-specimen")
            .captureToImage()
            .asAndroidBitmap()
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

@Composable
private fun ThemeSpecimen() {
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val dataColors = LocalFitGuardDataColors.current

    Column(
        modifier = Modifier
            .testTag("theme-specimen")
            .fillMaxSize()
            .background(scheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "FitGuard theme",
            style = typography.headlineMedium,
            color = scheme.onBackground,
        )

        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(text = "Primary action", style = typography.labelLarge)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = {}) {
                        Text(
                            text = "Secondary",
                            style = typography.labelLarge,
                            color = scheme.secondary,
                        )
                    }
                    Surface(
                        color = scheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "Attention notice",
                            style = typography.labelLarge,
                            color = scheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                Text(
                    text = "Error text (always paired with explanation)",
                    style = typography.bodyMedium,
                    color = scheme.error,
                )
            }
        }

        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DataSwatch(
                        label = "Glucose",
                        colour = dataColors.glucose,
                        modifier = Modifier.weight(1f),
                    )
                    DataSwatch(
                        label = "Water",
                        colour = dataColors.water,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DataSwatch(
                        label = "Activity",
                        colour = dataColors.activity,
                        modifier = Modifier.weight(1f),
                    )
                    DataSwatch(
                        label = "Medication",
                        colour = dataColors.medication,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Display", style = typography.displayLarge, color = scheme.onSurface)
                Text("Headline", style = typography.headlineMedium, color = scheme.onSurface)
                Text("Title", style = typography.titleLarge, color = scheme.onSurface)
                Text("Body large", style = typography.bodyLarge, color = scheme.onSurface)
                Text("Body", style = typography.bodyMedium, color = scheme.onSurface)
                Text("Label", style = typography.labelLarge, color = scheme.onSurfaceVariant)
            }
        }

        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "Tabular figures: 126 mg/dL · 128/82 mmHg",
                    style = typography.bodyLarge.tabularFigures(),
                    color = scheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun DataSwatch(
    label: String,
    colour: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(colour, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
