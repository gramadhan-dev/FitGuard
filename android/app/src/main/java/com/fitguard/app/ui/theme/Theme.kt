package com.fitguard.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

// Every Material 3 role is set from DESIGN_SYSTEM.md tokens so no baseline
// purple-tinted default surfaces/containers leak into the UI.
val FitGuardLightColorScheme = lightColorScheme(
    primary = FitGuardPrimary,
    onPrimary = FitGuardOnPrimary,
    primaryContainer = FitGuardPrimaryContainer,
    onPrimaryContainer = FitGuardOnPrimaryContainer,
    primaryFixed = FitGuardPrimaryFixed,
    primaryFixedDim = FitGuardPrimaryFixedDim,
    onPrimaryFixed = FitGuardOnPrimaryFixed,
    onPrimaryFixedVariant = FitGuardOnPrimaryFixedVariant,
    secondary = FitGuardSecondary,
    onSecondary = FitGuardOnSecondary,
    secondaryContainer = FitGuardSecondaryContainer,
    onSecondaryContainer = FitGuardOnSecondaryContainer,
    secondaryFixed = FitGuardSecondaryFixed,
    secondaryFixedDim = FitGuardSecondaryFixedDim,
    onSecondaryFixed = FitGuardOnSecondaryFixed,
    onSecondaryFixedVariant = FitGuardOnSecondaryFixedVariant,
    tertiary = FitGuardTertiary,
    onTertiary = FitGuardOnTertiary,
    tertiaryContainer = FitGuardTertiaryContainer,
    onTertiaryContainer = FitGuardOnTertiaryContainer,
    tertiaryFixed = FitGuardTertiaryFixed,
    tertiaryFixedDim = FitGuardTertiaryFixedDim,
    onTertiaryFixed = FitGuardOnTertiaryFixed,
    onTertiaryFixedVariant = FitGuardOnTertiaryFixedVariant,
    error = FitGuardError,
    onError = FitGuardOnError,
    errorContainer = FitGuardErrorContainer,
    onErrorContainer = FitGuardOnErrorContainer,
    background = FitGuardBackground,
    onBackground = FitGuardOnBackground,
    surface = FitGuardSurface,
    onSurface = FitGuardOnSurface,
    surfaceVariant = FitGuardSurfaceVariant,
    onSurfaceVariant = FitGuardOnSurfaceVariant,
    surfaceTint = FitGuardPrimary,
    surfaceContainerLowest = FitGuardSurfaceContainerLowest,
    surfaceContainerLow = FitGuardSurfaceContainerLow,
    surfaceContainer = FitGuardSurfaceContainer,
    surfaceContainerHigh = FitGuardSurfaceContainerHigh,
    surfaceContainerHighest = FitGuardSurfaceContainerHighest,
    surfaceDim = FitGuardSurfaceDim,
    surfaceBright = FitGuardSurfaceBright,
    outline = FitGuardOutline,
    outlineVariant = FitGuardOutlineVariant,
    inverseSurface = FitGuardInverseSurface,
    inverseOnSurface = FitGuardInverseOnSurface,
    inversePrimary = FitGuardInversePrimary,
    scrim = FitGuardScrim,
)

val FitGuardDarkColorScheme = darkColorScheme(
    primary = FitGuardDarkPrimary,
    onPrimary = FitGuardDarkOnPrimary,
    primaryContainer = FitGuardDarkPrimaryContainer,
    onPrimaryContainer = FitGuardDarkOnPrimaryContainer,
    primaryFixed = FitGuardPrimaryFixed,
    primaryFixedDim = FitGuardPrimaryFixedDim,
    onPrimaryFixed = FitGuardOnPrimaryFixed,
    onPrimaryFixedVariant = FitGuardOnPrimaryFixedVariant,
    secondary = FitGuardDarkSecondary,
    onSecondary = FitGuardDarkOnSecondary,
    secondaryContainer = FitGuardDarkSecondaryContainer,
    onSecondaryContainer = FitGuardDarkOnSecondaryContainer,
    secondaryFixed = FitGuardSecondaryFixed,
    secondaryFixedDim = FitGuardSecondaryFixedDim,
    onSecondaryFixed = FitGuardOnSecondaryFixed,
    onSecondaryFixedVariant = FitGuardOnSecondaryFixedVariant,
    tertiary = FitGuardDarkTertiary,
    onTertiary = FitGuardDarkOnTertiary,
    tertiaryContainer = FitGuardDarkTertiaryContainer,
    onTertiaryContainer = FitGuardDarkOnTertiaryContainer,
    tertiaryFixed = FitGuardTertiaryFixed,
    tertiaryFixedDim = FitGuardTertiaryFixedDim,
    onTertiaryFixed = FitGuardOnTertiaryFixed,
    onTertiaryFixedVariant = FitGuardOnTertiaryFixedVariant,
    error = FitGuardDarkError,
    onError = FitGuardDarkOnError,
    errorContainer = FitGuardDarkErrorContainer,
    onErrorContainer = FitGuardDarkOnErrorContainer,
    background = FitGuardDarkBackground,
    onBackground = FitGuardDarkOnBackground,
    surface = FitGuardDarkSurface,
    onSurface = FitGuardDarkOnSurface,
    surfaceVariant = FitGuardDarkSurfaceVariant,
    onSurfaceVariant = FitGuardDarkOnSurfaceVariant,
    surfaceTint = FitGuardDarkPrimary,
    surfaceContainerLowest = FitGuardDarkSurfaceContainerLowest,
    surfaceContainerLow = FitGuardDarkSurfaceContainerLow,
    surfaceContainer = FitGuardDarkSurfaceContainer,
    surfaceContainerHigh = FitGuardDarkSurfaceContainerHigh,
    surfaceContainerHighest = FitGuardDarkSurfaceContainerHighest,
    surfaceDim = FitGuardDarkSurfaceDim,
    surfaceBright = FitGuardDarkSurfaceBright,
    outline = FitGuardDarkOutline,
    outlineVariant = FitGuardDarkOutlineVariant,
    inverseSurface = FitGuardDarkInverseSurface,
    inverseOnSurface = FitGuardDarkInverseOnSurface,
    inversePrimary = FitGuardDarkInversePrimary,
    scrim = FitGuardScrim,
)

val LocalFitGuardDataColors = staticCompositionLocalOf { FitGuardLightDataColors }

@Composable
fun FitGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) FitGuardDarkColorScheme else FitGuardLightColorScheme
    val typography = if (largeText) FitGuardLargeTextTypography else FitGuardTypography
    val dataColors = if (darkTheme) FitGuardDarkDataColors else FitGuardLightDataColors

    CompositionLocalProvider(LocalFitGuardDataColors provides dataColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
