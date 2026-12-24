package com.fitguard.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTokensTest {
    @Test
    fun canonicalLightTokensMatchDesignSystem() {
        val expected = mapOf(
            "primary" to Color(0xFF0B6E4F),
            "onPrimary" to Color(0xFFFFFFFF),
            "secondary" to Color(0xFF2B6CB0),
            "tertiary" to Color(0xFFB7791F),
            "error" to Color(0xFFB3261E),
            "background" to Color(0xFFF7FAF8),
            "surface" to Color(0xFFFFFFFF),
            "onSurface" to Color(0xFF16211C),
            "outline" to Color(0xFFC7D2CC),
        )
        val scheme = FitGuardLightColorScheme
        val actual = mapOf(
            "primary" to scheme.primary,
            "onPrimary" to scheme.onPrimary,
            "secondary" to scheme.secondary,
            "tertiary" to scheme.tertiary,
            "error" to scheme.error,
            "background" to scheme.background,
            "surface" to scheme.surface,
            "onSurface" to scheme.onSurface,
            "outline" to scheme.outline,
        )
        assertEquals(expected, actual)

        val expectedData = mapOf(
            "glucose" to Color(0xFF0B6E4F),
            "water" to Color(0xFF2B6CB0),
            "activity" to Color(0xFFB7791F),
            "medication" to Color(0xFF6B4FA1),
        )
        assertEquals(
            expectedData,
            mapOf(
                "glucose" to FitGuardLightDataColors.glucose,
                "water" to FitGuardLightDataColors.water,
                "activity" to FitGuardLightDataColors.activity,
                "medication" to FitGuardLightDataColors.medication,
            ),
        )
    }

    @Test
    fun lightThemeTextPairsPassWcagAa() {
        assertTextPairsPass("light", FitGuardLightColorScheme)
    }

    @Test
    fun darkThemeTextPairsPassWcagAa() {
        assertTextPairsPass("dark", FitGuardDarkColorScheme)
    }

    @Test
    fun fixedRoleTextPairsPassWcagAa() {
        for ((themeName, scheme) in listOf(
            "light" to FitGuardLightColorScheme,
            "dark" to FitGuardDarkColorScheme,
        )) {
            val pairs = listOf(
                "onPrimaryFixed on primaryFixed" to
                    (scheme.onPrimaryFixed to scheme.primaryFixed),
                "onPrimaryFixedVariant on primaryFixed" to
                    (scheme.onPrimaryFixedVariant to scheme.primaryFixed),
                "onSecondaryFixed on secondaryFixed" to
                    (scheme.onSecondaryFixed to scheme.secondaryFixed),
                "onSecondaryFixedVariant on secondaryFixed" to
                    (scheme.onSecondaryFixedVariant to scheme.secondaryFixed),
                "onTertiaryFixed on tertiaryFixed" to
                    (scheme.onTertiaryFixed to scheme.tertiaryFixed),
                "onTertiaryFixedVariant on tertiaryFixed" to
                    (scheme.onTertiaryFixedVariant to scheme.tertiaryFixed),
            )
            for ((name, pair) in pairs) {
                assertContrastAtLeast("$themeName $name", pair.second, pair.first, 4.5)
            }
        }
    }

    @Test
    fun dataColoursMeetNonTextContrastOnSurfaces() {
        for ((themeName, scheme) in listOf(
            "light" to FitGuardLightColorScheme,
            "dark" to FitGuardDarkColorScheme,
        )) {
            val dataColors = if (themeName == "light") FitGuardLightDataColors else FitGuardDarkDataColors
            val pairs = listOf(
                "glucose" to dataColors.glucose,
                "water" to dataColors.water,
                "activity" to dataColors.activity,
                "medication" to dataColors.medication,
            )
            for ((name, colour) in pairs) {
                assertContrastAtLeast("$themeName $name on surface", scheme.surface, colour, 3.0)
            }
        }
    }

    @Test
    fun baseTypeScaleMatchesDesignSystem() {
        val expected = mapOf(
            "displayLarge" to Triple(32, 45, FontWeightKind.Regular),
            "displayMedium" to Triple(32, 45, FontWeightKind.Regular),
            "displaySmall" to Triple(32, 45, FontWeightKind.Regular),
            "headlineLarge" to Triple(24, 34, FontWeightKind.Medium),
            "headlineMedium" to Triple(24, 34, FontWeightKind.Medium),
            "headlineSmall" to Triple(24, 34, FontWeightKind.Medium),
            "titleLarge" to Triple(20, 28, FontWeightKind.Medium),
            "titleMedium" to Triple(20, 28, FontWeightKind.Medium),
            "titleSmall" to Triple(20, 28, FontWeightKind.Medium),
            "bodyLarge" to Triple(18, 26, FontWeightKind.Regular),
            "bodyMedium" to Triple(16, 23, FontWeightKind.Regular),
            "bodySmall" to Triple(16, 23, FontWeightKind.Regular),
            "labelLarge" to Triple(14, 20, FontWeightKind.Medium),
            "labelMedium" to Triple(14, 20, FontWeightKind.Medium),
            "labelSmall" to Triple(14, 20, FontWeightKind.Medium),
        )
        assertTypography(FitGuardTypography, expected)
    }

    @Test
    fun largeTextTypeScaleMeetsMinimums() {
        val expected = mapOf(
            "displayLarge" to Triple(40, 56, FontWeightKind.Regular),
            "displayMedium" to Triple(40, 56, FontWeightKind.Regular),
            "displaySmall" to Triple(40, 56, FontWeightKind.Regular),
            "headlineLarge" to Triple(30, 42, FontWeightKind.Medium),
            "headlineMedium" to Triple(30, 42, FontWeightKind.Medium),
            "headlineSmall" to Triple(30, 42, FontWeightKind.Medium),
            "titleLarge" to Triple(24, 34, FontWeightKind.Medium),
            "titleMedium" to Triple(24, 34, FontWeightKind.Medium),
            "titleSmall" to Triple(24, 34, FontWeightKind.Medium),
            "bodyLarge" to Triple(22, 31, FontWeightKind.Regular),
            "bodyMedium" to Triple(20, 28, FontWeightKind.Regular),
            "bodySmall" to Triple(20, 28, FontWeightKind.Regular),
            "labelLarge" to Triple(17, 24, FontWeightKind.Medium),
            "labelMedium" to Triple(17, 24, FontWeightKind.Medium),
            "labelSmall" to Triple(17, 24, FontWeightKind.Medium),
        )
        assertTypography(FitGuardLargeTextTypography, expected)
    }

    @Test
    fun allTypographyRolesKeepLineHeightAtLeastOnePointFourTimes() {
        for ((name, typography) in listOf(
            "base" to FitGuardTypography,
            "large" to FitGuardLargeTextTypography,
        )) {
            for ((role, style) in typography.roles()) {
                val ratio = style.lineHeight.value / style.fontSize.value
                assertTrue(
                    "$name $role line-height ratio $ratio is below 1.4",
                    ratio >= 1.4f - 0.001f,
                )
            }
        }
    }

    @Test
    fun tabularFiguresSetsTnumFeature() {
        assertNull(FitGuardTypography.bodyLarge.fontFeatureSettings)
        assertEquals("tnum", FitGuardTypography.bodyLarge.tabularFigures().fontFeatureSettings)
        assertEquals(
            "tnum",
            FitGuardLargeTextTypography.bodyLarge.tabularFigures().fontFeatureSettings,
        )
    }

    private fun assertTextPairsPass(themeName: String, scheme: ColorScheme) {
        val pairs = listOf(
            "onPrimary on primary" to (scheme.onPrimary to scheme.primary),
            "onPrimaryContainer on primaryContainer" to
                (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondary on secondary" to (scheme.onSecondary to scheme.secondary),
            "onSecondaryContainer on secondaryContainer" to
                (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiary on tertiary" to (scheme.onTertiary to scheme.tertiary),
            "onTertiaryContainer on tertiaryContainer" to
                (scheme.onTertiaryContainer to scheme.tertiaryContainer),
            "onError on error" to (scheme.onError to scheme.error),
            "onErrorContainer on errorContainer" to
                (scheme.onErrorContainer to scheme.errorContainer),
            "onBackground on background" to (scheme.onBackground to scheme.background),
            "onSurface on surface" to (scheme.onSurface to scheme.surface),
            "onSurface on surfaceContainerHighest" to
                (scheme.onSurface to scheme.surfaceContainerHighest),
            "onSurfaceVariant on surface" to (scheme.onSurfaceVariant to scheme.surface),
            "onSurfaceVariant on background" to (scheme.onSurfaceVariant to scheme.background),
            "onSurfaceVariant on surfaceVariant" to
                (scheme.onSurfaceVariant to scheme.surfaceVariant),
            "onSurfaceVariant on surfaceContainerHigh" to
                (scheme.onSurfaceVariant to scheme.surfaceContainerHigh),
            "primary on background" to (scheme.primary to scheme.background),
            "error on background" to (scheme.error to scheme.background),
            "inverseOnSurface on inverseSurface" to
                (scheme.inverseOnSurface to scheme.inverseSurface),
            "primary on surface" to (scheme.primary to scheme.surface),
            "secondary on surface" to (scheme.secondary to scheme.surface),
            "error on surface" to (scheme.error to scheme.surface),
            "onSurface on background" to (scheme.onSurface to scheme.background),
        )
        for ((name, pair) in pairs) {
            assertContrastAtLeast("$themeName $name", pair.second, pair.first, 4.5)
        }
    }

    private fun assertContrastAtLeast(
        label: String,
        background: Color,
        foreground: Color,
        minimum: Double,
    ) {
        val ratio = contrastRatio(background, foreground)
        assertTrue(
            "$label contrast ${"%.2f".format(Locale.US, ratio)}:1 is below $minimum:1",
            ratio >= minimum,
        )
    }

    private fun assertTypography(
        typography: Typography,
        expected: Map<String, Triple<Int, Int, FontWeightKind>>,
    ) {
        val roles = typography.roles().toMap()
        assertEquals(expected.keys, roles.keys)
        for ((role, spec) in expected) {
            val style = roles.getValue(role)
            val (size, lineHeight, weight) = spec
            assertEquals("$role font size", size.toFloat(), style.fontSize.value)
            assertEquals("$role line height", lineHeight.toFloat(), style.lineHeight.value)
            val isMedium = style.fontWeight == FontWeight.Medium
            assertEquals("$role weight", weight == FontWeightKind.Medium, isMedium)
        }
    }

    private fun Typography.roles(): List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to displayLarge,
        "displayMedium" to displayMedium,
        "displaySmall" to displaySmall,
        "headlineLarge" to headlineLarge,
        "headlineMedium" to headlineMedium,
        "headlineSmall" to headlineSmall,
        "titleLarge" to titleLarge,
        "titleMedium" to titleMedium,
        "titleSmall" to titleSmall,
        "bodyLarge" to bodyLarge,
        "bodyMedium" to bodyMedium,
        "bodySmall" to bodySmall,
        "labelLarge" to labelLarge,
        "labelMedium" to labelMedium,
        "labelSmall" to labelSmall,
    )

    private enum class FontWeightKind { Regular, Medium }

    private fun contrastRatio(background: Color, foreground: Color): Double {
        val lighter = maxOf(background.relativeLuminance(), foreground.relativeLuminance())
        val darker = minOf(background.relativeLuminance(), foreground.relativeLuminance())
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun Color.relativeLuminance(): Double =
        0.2126 * linearize(red) + 0.7152 * linearize(green) + 0.0722 * linearize(blue)

    private fun linearize(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
    }
}
