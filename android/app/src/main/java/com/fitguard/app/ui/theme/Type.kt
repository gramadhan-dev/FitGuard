package com.fitguard.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// DESIGN_SYSTEM.md §3 — system default (Roboto), line height ≥ 1.4×.
// Scale (sp): Display 32 / Headline 24 / Title 20 / BodyLarge 18 / Body 16
// / Label 14. Every Material 3 role is mapped so no baseline size leaks in.
private val DefaultFontFamily = FontFamily.Default

private fun fitGuardTextStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
) = TextStyle(
    fontFamily = DefaultFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

val FitGuardTypography = Typography(
    displayLarge = fitGuardTextStyle(32, 45),
    displayMedium = fitGuardTextStyle(32, 45),
    displaySmall = fitGuardTextStyle(32, 45),
    headlineLarge = fitGuardTextStyle(24, 34, FontWeight.Medium),
    headlineMedium = fitGuardTextStyle(24, 34, FontWeight.Medium),
    headlineSmall = fitGuardTextStyle(24, 34, FontWeight.Medium),
    titleLarge = fitGuardTextStyle(20, 28, FontWeight.Medium),
    titleMedium = fitGuardTextStyle(20, 28, FontWeight.Medium),
    titleSmall = fitGuardTextStyle(20, 28, FontWeight.Medium),
    bodyLarge = fitGuardTextStyle(18, 26),
    bodyMedium = fitGuardTextStyle(16, 23),
    bodySmall = fitGuardTextStyle(16, 23),
    labelLarge = fitGuardTextStyle(14, 20, FontWeight.Medium),
    labelMedium = fitGuardTextStyle(14, 20, FontWeight.Medium),
    labelSmall = fitGuardTextStyle(14, 20, FontWeight.Medium),
)

// Large-text mode (DESIGN_SYSTEM.md §1.4, §3): Body ≥ 20sp, Title ≥ 24sp.
val FitGuardLargeTextTypography = Typography(
    displayLarge = fitGuardTextStyle(40, 56),
    displayMedium = fitGuardTextStyle(40, 56),
    displaySmall = fitGuardTextStyle(40, 56),
    headlineLarge = fitGuardTextStyle(30, 42, FontWeight.Medium),
    headlineMedium = fitGuardTextStyle(30, 42, FontWeight.Medium),
    headlineSmall = fitGuardTextStyle(30, 42, FontWeight.Medium),
    titleLarge = fitGuardTextStyle(24, 34, FontWeight.Medium),
    titleMedium = fitGuardTextStyle(24, 34, FontWeight.Medium),
    titleSmall = fitGuardTextStyle(24, 34, FontWeight.Medium),
    bodyLarge = fitGuardTextStyle(22, 31),
    bodyMedium = fitGuardTextStyle(20, 28),
    bodySmall = fitGuardTextStyle(20, 28),
    labelLarge = fitGuardTextStyle(17, 24, FontWeight.Medium),
    labelMedium = fitGuardTextStyle(17, 24, FontWeight.Medium),
    labelSmall = fitGuardTextStyle(17, 24, FontWeight.Medium),
)

// DESIGN_SYSTEM.md §3 — numeric entry uses tabular figures so glucose/BP
// values don't jitter as digits change.
fun TextStyle.tabularFigures(): TextStyle = copy(fontFeatureSettings = "tnum")
