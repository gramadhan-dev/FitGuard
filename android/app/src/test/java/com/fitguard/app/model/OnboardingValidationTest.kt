package com.fitguard.app.model

import java.time.Year
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OnboardingValidationTest {
    @Test
    fun authEmail_requiresFormatAndTrimsWhitespace() {
        assertEquals(AuthFieldIssue.EMAIL_REQUIRED, OnboardingValidation.authEmailIssue(""))
        assertEquals(AuthFieldIssue.EMAIL_REQUIRED, OnboardingValidation.authEmailIssue("   "))
        assertEquals(AuthFieldIssue.EMAIL_INVALID, OnboardingValidation.authEmailIssue("siti"))
        assertEquals(AuthFieldIssue.EMAIL_INVALID, OnboardingValidation.authEmailIssue("siti@"))
        assertEquals(AuthFieldIssue.EMAIL_INVALID, OnboardingValidation.authEmailIssue("siti@email"))
        assertNull(OnboardingValidation.authEmailIssue("siti@example.com"))
        assertNull(OnboardingValidation.authEmailIssue("  siti@example.com  "))
    }

    @Test
    fun authPassword_signUpRequiresEightCharacters_signInOnlyRequiresPresence() {
        assertEquals(AuthFieldIssue.PASSWORD_REQUIRED, OnboardingValidation.authPasswordIssue("", isSignUp = false))
        assertEquals(
            AuthFieldIssue.PASSWORD_REQUIRED,
            OnboardingValidation.authPasswordIssue("", isSignUp = true),
        )
        assertNull(OnboardingValidation.authPasswordIssue("short", isSignUp = false))
        assertEquals(
            AuthFieldIssue.PASSWORD_TOO_SHORT,
            OnboardingValidation.authPasswordIssue("1234567", isSignUp = true),
        )
        assertNull(OnboardingValidation.authPasswordIssue("12345678", isSignUp = true))
        assertNull(OnboardingValidation.authPasswordIssue("longer-password", isSignUp = true))
    }

    @Test
    fun name_requiresNonBlankValue() {
        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.nameIssue(""))
        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.nameIssue("   "))
        assertNull(OnboardingValidation.nameIssue("Siti"))
    }

    @Test
    fun birthYear_acceptsFourDigitYearsInRange() {
        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.birthYearIssue("", currentYear = 2026))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.birthYearIssue("75", currentYear = 2026))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.birthYearIssue("abcd", currentYear = 2026))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.birthYearIssue("1899", currentYear = 2026))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.birthYearIssue("2027", currentYear = 2026))
        assertNull(OnboardingValidation.birthYearIssue("1900", currentYear = 2026))
        assertNull(OnboardingValidation.birthYearIssue(" 1975 ", currentYear = 2026))
        assertNull(OnboardingValidation.birthYearIssue("2026", currentYear = 2026))
        assertEquals(
            TextFieldIssue.INVALID,
            OnboardingValidation.birthYearIssue((Year.now().value + 1).toString()),
        )
    }

    @Test
    fun heightWeight_acceptRangesAndCommaDecimals() {
        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.heightIssue(""))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.heightIssue("49.9"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.heightIssue("250.1"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.heightIssue("abc"))
        assertNull(OnboardingValidation.heightIssue("50"))
        assertNull(OnboardingValidation.heightIssue("165"))
        assertNull(OnboardingValidation.heightIssue("165,5"))
        assertNull(OnboardingValidation.heightIssue("250"))

        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.weightIssue(" "))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.weightIssue("9.9"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.weightIssue("500.1"))
        assertNull(OnboardingValidation.weightIssue("10"))
        assertNull(OnboardingValidation.weightIssue("62"))
        assertNull(OnboardingValidation.weightIssue("62,5"))
        assertNull(OnboardingValidation.weightIssue("500"))
    }

    @Test
    fun dailyGoals_requireIntegersInRange() {
        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.waterGoalIssue(""))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.waterGoalIssue("99"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.waterGoalIssue("20001"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.waterGoalIssue("2.5"))
        assertNull(OnboardingValidation.waterGoalIssue("100"))
        assertNull(OnboardingValidation.waterGoalIssue("2000"))
        assertNull(OnboardingValidation.waterGoalIssue("20000"))

        assertEquals(TextFieldIssue.REQUIRED, OnboardingValidation.stepsGoalIssue(""))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.stepsGoalIssue("99"))
        assertEquals(TextFieldIssue.INVALID, OnboardingValidation.stepsGoalIssue("100001"))
        assertNull(OnboardingValidation.stepsGoalIssue("100"))
        assertNull(OnboardingValidation.stepsGoalIssue("8000"))
        assertNull(OnboardingValidation.stepsGoalIssue("100000"))
    }

    @Test
    fun bmi_computesOnlyFromValidHeightAndWeight() {
        assertEquals(23.4375, BmiCalculator.fromInput("160", "60")!!, 0.0001)
        assertEquals(22.0385, BmiCalculator.fromInput("165", "60")!!, 0.001)
        assertEquals(23.4375, BmiCalculator.fromInput("160,0", "60,0")!!, 0.0001)
        assertNull(BmiCalculator.fromInput("", "60"))
        assertNull(BmiCalculator.fromInput("160", ""))
        assertNull(BmiCalculator.fromInput("250.1", "60"))
        assertNull(BmiCalculator.fromInput("160", "500.1"))
        assertNull(BmiCalculator.fromInput("abc", "60"))
        assertEquals("23.4", BmiCalculator.format(BmiCalculator.fromInput("160", "60")!!))
    }

    @Test
    fun bmiCategory_usesStandardBoundaries() {
        assertEquals(BmiCategory.UNDER, BmiCalculator.category(18.4))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(18.5))
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(24.9))
        assertEquals(BmiCategory.OVER, BmiCalculator.category(25.0))
        assertEquals(BmiCategory.OVER, BmiCalculator.category(29.9))
        assertEquals(BmiCategory.OBESE, BmiCalculator.category(30.0))
    }

    @Test
    fun storedValues_matchProfileContractForLaterPersistence() {
        assertEquals("male", Sex.MALE.storedValue)
        assertEquals("female", Sex.FEMALE.storedValue)
        assertEquals("id", AppLanguage.INDONESIAN.storedValue)
        assertEquals("en", AppLanguage.ENGLISH.storedValue)
        assertEquals(
            listOf("type1", "type2", "none", "unknown"),
            DiabetesStatus.entries.map { it.storedValue },
        )
        assertEquals("id", ProfileSetupDraft().language.storedValue)
        assertEquals("2000", ProfileSetupDraft().waterGoalMl)
        assertEquals("8000", ProfileSetupDraft().stepsGoal)
    }
}
