package com.fitguard.app.ui.screens

import androidx.compose.runtime.Composable
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.ui.components.LargeTextComponentPreview
import com.fitguard.app.ui.components.NormalComponentPreview
import com.fitguard.app.ui.theme.FitGuardTheme

@Composable
private fun ScreenPreviewFrame(largeText: Boolean, content: @Composable () -> Unit) {
    FitGuardTheme(largeText = largeText) {
        content()
    }
}

@Composable
private fun HomePreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        HomeScreen(onLogNow = {})
    }
}

@NormalComponentPreview
@Composable
private fun HomeNormalPreview() {
    HomePreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun HomeLargeTextPreview() {
    HomePreviewContent(largeText = true)
}

@Composable
private fun LogPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        LogScreen(onOpenLog = {})
    }
}

@NormalComponentPreview
@Composable
private fun LogNormalPreview() {
    LogPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun LogLargeTextPreview() {
    LogPreviewContent(largeText = true)
}

@Composable
private fun MedicationPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        MedicationScreen(onAddMedication = {})
    }
}

@NormalComponentPreview
@Composable
private fun MedicationNormalPreview() {
    MedicationPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun MedicationLargeTextPreview() {
    MedicationPreviewContent(largeText = true)
}

@Composable
private fun ProfilePreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        ProfileScreen(
            diabetesStatus = DiabetesStatus.NONE,
            onOpenPrediction = {},
            onOpenSection = {},
            onSignOut = {},
        )
    }
}

@NormalComponentPreview
@Composable
private fun ProfileNormalPreview() {
    ProfilePreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun ProfileLargeTextPreview() {
    ProfilePreviewContent(largeText = true)
}

@Composable
private fun WelcomePreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        WelcomeScreen(onStart = {})
    }
}

@NormalComponentPreview
@Composable
private fun WelcomeNormalPreview() {
    WelcomePreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun WelcomeLargeTextPreview() {
    WelcomePreviewContent(largeText = true)
}

@Composable
private fun AuthEntryPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        AuthEntryScreen(onBack = {}, onContinue = {})
    }
}

@NormalComponentPreview
@Composable
private fun AuthEntryNormalPreview() {
    AuthEntryPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun AuthEntryLargeTextPreview() {
    AuthEntryPreviewContent(largeText = true)
}

@Composable
private fun ProfileSetupAboutPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        ProfileSetupAboutScreen(onBack = {}, onContinue = {})
    }
}

@NormalComponentPreview
@Composable
private fun ProfileSetupAboutNormalPreview() {
    ProfileSetupAboutPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun ProfileSetupAboutLargeTextPreview() {
    ProfileSetupAboutPreviewContent(largeText = true)
}

@Composable
private fun ProfileSetupDiabetesPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        ProfileSetupDiabetesScreen(onBack = {}, onContinue = {})
    }
}

@NormalComponentPreview
@Composable
private fun ProfileSetupDiabetesNormalPreview() {
    ProfileSetupDiabetesPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun ProfileSetupDiabetesLargeTextPreview() {
    ProfileSetupDiabetesPreviewContent(largeText = true)
}

@Composable
private fun ProfileSetupPreferencesPreviewContent(largeText: Boolean) {
    ScreenPreviewFrame(largeText) {
        ProfileSetupPreferencesScreen(onBack = {}, onFinish = {})
    }
}

@NormalComponentPreview
@Composable
private fun ProfileSetupPreferencesNormalPreview() {
    ProfileSetupPreferencesPreviewContent(largeText = false)
}

@LargeTextComponentPreview
@Composable
private fun ProfileSetupPreferencesLargeTextPreview() {
    ProfileSetupPreferencesPreviewContent(largeText = true)
}
