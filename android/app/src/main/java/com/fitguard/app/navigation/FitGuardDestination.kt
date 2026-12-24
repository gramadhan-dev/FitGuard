package com.fitguard.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.fitguard.app.R
import kotlinx.serialization.Serializable

// Typed Navigation Compose routes (CODE_STYLE.md: typed routes).
@Serializable
data object HomeRoute

@Serializable
data object LogRoute

@Serializable
data object MedicationRoute

@Serializable
data object ProfileRoute

// Single-purpose destinations opened from the five Log tiles. The forms
// themselves are built in phase-04 (prompts 04-04 and 04-06).
@Serializable
data object GlucoseBpLogRoute

@Serializable
data object MealLogRoute

@Serializable
data object WaterLogRoute

@Serializable
data object ActivityLogRoute

@Serializable
data object MedicationDoseLogRoute

// Opened from the single primary action on the Medication tab (phase-04).
@Serializable
data object AddMedicationRoute

// DESIGN_SYSTEM.md §1.2: prediction lives inside Profile/Health, and
// PRD.md §6.5 gates it to users who are not diagnosed.
@Serializable
data object PredictionRoute

// Profile destinations reached from the menu rows. Secondary rows sit
// behind progressive disclosure (DESIGN_SYSTEM.md §1.1).
@Serializable
enum class ProfileSection {
    ACCOUNT,
    GOALS,
    ACCESSIBILITY,
    DATA_EXPORT,
    PRIVACY,
    ;

    @get:StringRes
    val titleRes: Int
        get() = when (this) {
            ACCOUNT -> R.string.profile_account_title
            GOALS -> R.string.profile_goals_title
            ACCESSIBILITY -> R.string.profile_accessibility_title
            DATA_EXPORT -> R.string.profile_export_title
            PRIVACY -> R.string.profile_privacy_title
        }

    @get:StringRes
    val placeholderRes: Int
        get() = when (this) {
            ACCOUNT -> R.string.profile_account_placeholder
            GOALS -> R.string.profile_goals_placeholder
            ACCESSIBILITY -> R.string.profile_accessibility_placeholder
            DATA_EXPORT -> R.string.profile_export_placeholder
            PRIVACY -> R.string.profile_privacy_placeholder
        }
}

@Serializable
data class ProfileSectionRoute(val section: ProfileSection)

// Onboarding flow (PRD.md §6.1). UI-only in phase-02; auth (04-01) and profile
// persistence (04-02) wire behind these routes.
@Serializable
data object WelcomeRoute

@Serializable
data object AuthEntryRoute

@Serializable
data object ProfileSetupAboutRoute

@Serializable
data object ProfileSetupDiabetesRoute

@Serializable
data object ProfileSetupPreferencesRoute

// DESIGN_SYSTEM.md §1.2: bottom navigation has four items only, in this order.
enum class FitGuardDestination(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    HOME(labelRes = R.string.nav_home, iconRes = R.drawable.ic_nav_home),
    LOG(labelRes = R.string.nav_log, iconRes = R.drawable.ic_nav_log),
    MEDICATION(labelRes = R.string.nav_medication, iconRes = R.drawable.ic_nav_medication),
    PROFILE(labelRes = R.string.nav_profile, iconRes = R.drawable.ic_nav_profile),
}
