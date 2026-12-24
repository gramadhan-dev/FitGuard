package com.fitguard.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// DESIGN_SYSTEM.md §2 — light theme is canonical; every value below is a
// Material 3 role derived from the documented tokens (no baseline purple).
val FitGuardPrimary = Color(0xFF0B6E4F)
val FitGuardOnPrimary = Color(0xFFFFFFFF)
val FitGuardPrimaryContainer = Color(0xFFD3F0E3)
val FitGuardOnPrimaryContainer = Color(0xFF00382A)
val FitGuardPrimaryFixed = Color(0xFFA6F2D3)
val FitGuardPrimaryFixedDim = Color(0xFF6FD3AD)
val FitGuardOnPrimaryFixed = Color(0xFF00382A)
val FitGuardOnPrimaryFixedVariant = Color(0xFF00513C)

val FitGuardSecondary = Color(0xFF2B6CB0)
val FitGuardOnSecondary = Color(0xFFFFFFFF)
val FitGuardSecondaryContainer = Color(0xFFD6E7F8)
val FitGuardOnSecondaryContainer = Color(0xFF0A2E4E)
val FitGuardSecondaryFixed = Color(0xFFD3E4FF)
val FitGuardSecondaryFixedDim = Color(0xFF9DC7F0)
val FitGuardOnSecondaryFixed = Color(0xFF003258)
val FitGuardOnSecondaryFixedVariant = Color(0xFF124A78)

// #B7791F on the light surface is 3.64:1, so use tertiary for icons/marks or
// large text only; normal-size attention copy uses onTertiaryContainer on
// tertiaryContainer (10.85:1) or onSurface with the icon.
val FitGuardTertiary = Color(0xFFB7791F)
// Dark ink on the #B7791F amber: 4.95:1 (white would be 3.64:1, failing AA).
val FitGuardOnTertiary = Color(0xFF1F1500)
val FitGuardTertiaryContainer = Color(0xFFFBE2B7)
val FitGuardOnTertiaryContainer = Color(0xFF3E2A00)
val FitGuardTertiaryFixed = Color(0xFFFFDEA8)
val FitGuardTertiaryFixedDim = Color(0xFFE5B96B)
val FitGuardOnTertiaryFixed = Color(0xFF402D00)
val FitGuardOnTertiaryFixedVariant = Color(0xFF5C4200)

val FitGuardError = Color(0xFFB3261E)
val FitGuardOnError = Color(0xFFFFFFFF)
val FitGuardErrorContainer = Color(0xFFF9DEDC)
val FitGuardOnErrorContainer = Color(0xFF410E0B)

val FitGuardBackground = Color(0xFFF7FAF8)
val FitGuardOnBackground = Color(0xFF16211C)
val FitGuardSurface = Color(0xFFFFFFFF)
val FitGuardOnSurface = Color(0xFF16211C)
val FitGuardSurfaceVariant = Color(0xFFDDE5DF)
val FitGuardOnSurfaceVariant = Color(0xFF3F4A44)
val FitGuardSurfaceContainerLowest = Color(0xFFFFFFFF)
val FitGuardSurfaceContainerLow = Color(0xFFF1F6F3)
val FitGuardSurfaceContainer = Color(0xFFEBF1ED)
val FitGuardSurfaceContainerHigh = Color(0xFFE5ECE7)
val FitGuardSurfaceContainerHighest = Color(0xFFDFE7E2)
val FitGuardSurfaceDim = Color(0xFFD7DFDA)
val FitGuardSurfaceBright = Color(0xFFF7FAF8)
val FitGuardOutline = Color(0xFFC7D2CC)
val FitGuardOutlineVariant = Color(0xFFA9B5AE)
val FitGuardInverseSurface = Color(0xFF2B322E)
val FitGuardInverseOnSurface = Color(0xFFECF1ED)
val FitGuardInversePrimary = Color(0xFF6FD3AD)
val FitGuardScrim = Color(0xFF000000)

// Semantic data colours (DESIGN_SYSTEM.md §2, always paired with a label/icon).
val FitGuardGlucose = Color(0xFF0B6E4F)
val FitGuardWater = Color(0xFF2B6CB0)
val FitGuardActivity = Color(0xFFB7791F)
val FitGuardMedication = Color(0xFF6B4FA1)

@Immutable
data class FitGuardDataColors(
    val glucose: Color,
    val water: Color,
    val activity: Color,
    val medication: Color,
)

val FitGuardLightDataColors = FitGuardDataColors(
    glucose = FitGuardGlucose,
    water = FitGuardWater,
    activity = FitGuardActivity,
    medication = FitGuardMedication,
)

// Dark theme: same hues, lightened per Material 3 tonal palette — not a redesign.
val FitGuardDarkPrimary = Color(0xFF6FD3AD)
val FitGuardDarkOnPrimary = Color(0xFF00382A)
val FitGuardDarkPrimaryContainer = Color(0xFF00513C)
val FitGuardDarkOnPrimaryContainer = Color(0xFFA6F2D3)
val FitGuardDarkSecondary = Color(0xFF9DC7F0)
val FitGuardDarkOnSecondary = Color(0xFF003258)
val FitGuardDarkSecondaryContainer = Color(0xFF124A78)
val FitGuardDarkOnSecondaryContainer = Color(0xFFD3E4FF)
val FitGuardDarkTertiary = Color(0xFFE5B96B)
val FitGuardDarkOnTertiary = Color(0xFF402D00)
val FitGuardDarkTertiaryContainer = Color(0xFF5C4200)
val FitGuardDarkOnTertiaryContainer = Color(0xFFFFDEA8)
val FitGuardDarkError = Color(0xFFF2B8B5)
val FitGuardDarkOnError = Color(0xFF601410)
val FitGuardDarkErrorContainer = Color(0xFF8C1D18)
val FitGuardDarkOnErrorContainer = Color(0xFFF9DEDC)
val FitGuardDarkBackground = Color(0xFF0E1512)
val FitGuardDarkOnBackground = Color(0xFFE3EAE5)
val FitGuardDarkSurface = Color(0xFF16211C)
val FitGuardDarkOnSurface = Color(0xFFE3EAE5)
val FitGuardDarkSurfaceVariant = Color(0xFF3F4A44)
val FitGuardDarkOnSurfaceVariant = Color(0xFFBFC9C3)
val FitGuardDarkSurfaceContainerLowest = Color(0xFF0A100D)
val FitGuardDarkSurfaceContainerLow = Color(0xFF121B17)
val FitGuardDarkSurfaceContainer = Color(0xFF16211C)
val FitGuardDarkSurfaceContainerHigh = Color(0xFF202B26)
val FitGuardDarkSurfaceContainerHighest = Color(0xFF2B3631)
val FitGuardDarkSurfaceDim = Color(0xFF0E1512)
val FitGuardDarkSurfaceBright = Color(0xFF343F3A)
val FitGuardDarkOutline = Color(0xFF89958E)
val FitGuardDarkOutlineVariant = Color(0xFF3F4A44)
val FitGuardDarkInverseSurface = Color(0xFFE3EAE5)
val FitGuardDarkInverseOnSurface = Color(0xFF2B322E)
val FitGuardDarkInversePrimary = Color(0xFF0B6E4F)

val FitGuardDarkDataColors = FitGuardDataColors(
    glucose = Color(0xFF6FD3AD),
    water = Color(0xFF9DC7F0),
    activity = Color(0xFFE5B96B),
    medication = Color(0xFFB9A0E8),
)
