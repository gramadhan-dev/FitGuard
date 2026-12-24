package com.fitguard.app.model

import java.time.Year

/**
 * Values collected during onboarding (PRD.md §6.1, prompt 02-04). Persistence
 * to `users/{uid}/profile` (DATABASE.md §1) is wired in prompt 04-02; these
 * types keep the UI state and validation in one place until then.
 */
enum class Sex(val storedValue: String) {
    MALE("male"),
    FEMALE("female"),
}

enum class AppLanguage(val storedValue: String) {
    INDONESIAN("id"),
    ENGLISH("en"),
}

enum class BmiCategory {
    UNDER,
    NORMAL,
    OVER,
    OBESE,
}

/**
 * BMI helper for the onboarding preview (prompt 02-04) and profile screen
 * (prompt 04-02). Uses the same height/weight validation bounds as the form
 * so the shown value always matches valid input.
 */
object BmiCalculator {
    private const val UNDER_THRESHOLD = 18.5
    private const val OVER_THRESHOLD = 25.0
    private const val OBESE_THRESHOLD = 30.0

    fun fromInput(heightCm: String, weightKg: String): Double? {
        if (OnboardingValidation.heightIssue(heightCm) != null) return null
        if (OnboardingValidation.weightIssue(weightKg) != null) return null
        val height = heightCm.trim().replace(',', '.').toDoubleOrNull() ?: return null
        val weight = weightKg.trim().replace(',', '.').toDoubleOrNull() ?: return null
        val meters = height / 100.0
        val bmi = weight / (meters * meters)
        return if (bmi.isFinite()) bmi else null
    }

    fun category(bmi: Double): BmiCategory = when {
        bmi < UNDER_THRESHOLD -> BmiCategory.UNDER
        bmi < OVER_THRESHOLD -> BmiCategory.NORMAL
        bmi < OBESE_THRESHOLD -> BmiCategory.OVER
        else -> BmiCategory.OBESE
    }

    fun format(bmi: Double): String = String.format(java.util.Locale.US, "%.1f", bmi)
}

data class ProfileSetupDraft(
    val name: String = "",
    val birthYear: String = "",
    val sex: Sex? = null,
    val heightCm: String = "",
    val weightKg: String = "",
    val diabetesStatus: DiabetesStatus? = null,
    val waterGoalMl: String = "2000",
    val stepsGoal: String = "8000",
    val largeText: Boolean = false,
    val language: AppLanguage = AppLanguage.INDONESIAN,
)

enum class AuthFieldIssue {
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
}

enum class TextFieldIssue {
    REQUIRED,
    INVALID,
}

/**
 * Client-side validation for onboarding (DESIGN_SYSTEM.md §1.5, §7). These
 * checks only explain mistakes in the same field; `SECURITY.md` §4 requires
 * the real validation again in Firestore Rules/backend once persistence is
 * added in 04-02. No password is stored, logged, or persisted here.
 */
object OnboardingValidation {
    private const val MIN_PASSWORD_LENGTH = 8
    private const val MIN_BIRTH_YEAR = 1900

    private val EMAIL_PATTERN = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun authEmailIssue(value: String): AuthFieldIssue? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> AuthFieldIssue.EMAIL_REQUIRED
            !EMAIL_PATTERN.matches(trimmed) -> AuthFieldIssue.EMAIL_INVALID
            else -> null
        }
    }

    fun authPasswordIssue(value: String, isSignUp: Boolean): AuthFieldIssue? = when {
        value.isEmpty() -> AuthFieldIssue.PASSWORD_REQUIRED
        isSignUp && value.length < MIN_PASSWORD_LENGTH -> AuthFieldIssue.PASSWORD_TOO_SHORT
        else -> null
    }

    fun nameIssue(value: String): TextFieldIssue? =
        if (value.trim().isEmpty()) TextFieldIssue.REQUIRED else null

    fun birthYearIssue(
        value: String,
        currentYear: Int = Year.now().value,
    ): TextFieldIssue? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return TextFieldIssue.REQUIRED
        if (trimmed.length != 4 || !trimmed.all { it.isDigit() }) return TextFieldIssue.INVALID
        val year = trimmed.toIntOrNull() ?: return TextFieldIssue.INVALID
        return if (year in MIN_BIRTH_YEAR..currentYear) null else TextFieldIssue.INVALID
    }

    fun heightIssue(value: String): TextFieldIssue? = decimalIssue(value, 50.0, 250.0)

    fun weightIssue(value: String): TextFieldIssue? = decimalIssue(value, 10.0, 500.0)

    fun waterGoalIssue(value: String): TextFieldIssue? = integerIssue(value, 100, 20_000)

    fun stepsGoalIssue(value: String): TextFieldIssue? = integerIssue(value, 100, 100_000)

    private fun decimalIssue(value: String, min: Double, max: Double): TextFieldIssue? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return TextFieldIssue.REQUIRED
        val parsed = trimmed.replace(',', '.').toDoubleOrNull() ?: return TextFieldIssue.INVALID
        if (parsed.isNaN() || parsed.isInfinite() || parsed !in min..max) {
            return TextFieldIssue.INVALID
        }
        return null
    }

    private fun integerIssue(value: String, min: Int, max: Int): TextFieldIssue? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return TextFieldIssue.REQUIRED
        val parsed = trimmed.toIntOrNull() ?: return TextFieldIssue.INVALID
        return if (parsed in min..max) null else TextFieldIssue.INVALID
    }
}
