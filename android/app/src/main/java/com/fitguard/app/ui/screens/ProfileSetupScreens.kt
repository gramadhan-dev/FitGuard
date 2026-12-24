package com.fitguard.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.model.AppLanguage
import com.fitguard.app.model.BmiCalculator
import com.fitguard.app.model.BmiCategory
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.model.OnboardingValidation
import com.fitguard.app.model.Sex
import com.fitguard.app.ui.components.FitGuardCardShape
import com.fitguard.app.ui.components.LabeledField
import com.fitguard.app.ui.components.PrimaryButton

private const val SETUP_TOTAL_STEPS = 3

/**
 * Profile setup step 1 of 3 (PRD.md §6.1, prompt 02-04): name, birth year,
 * sex, height and weight with a live BMI preview. Static/UI-only — prompt
 * 04-02 adds the ViewModel/Firestore persistence.
 */
@Composable
fun ProfileSetupAboutScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var birthYear by rememberSaveable { mutableStateOf("") }
    var selectedSexValue by rememberSaveable { mutableStateOf("") }
    var heightCm by rememberSaveable { mutableStateOf("") }
    var weightKg by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }

    val selectedSex = Sex.entries.firstOrNull { it.storedValue == selectedSexValue }
    val nameError = if (attempted && OnboardingValidation.nameIssue(name) != null) {
        stringResource(R.string.setup_error_required)
    } else {
        null
    }
    val birthYearError = if (attempted && OnboardingValidation.birthYearIssue(birthYear) != null) {
        stringResource(R.string.setup_birth_year_error)
    } else {
        null
    }
    val heightError = if (attempted && OnboardingValidation.heightIssue(heightCm) != null) {
        stringResource(R.string.setup_height_error)
    } else {
        null
    }
    val weightError = if (attempted && OnboardingValidation.weightIssue(weightKg) != null) {
        stringResource(R.string.setup_weight_error)
    } else {
        null
    }
    val bmi = BmiCalculator.fromInput(heightCm = heightCm, weightKg = weightKg)

    SetupScaffold(
        title = stringResource(R.string.setup_step_about_title),
        step = 1,
        onBack = onBack,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.setup_step_about_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LabeledField(
            label = stringResource(R.string.setup_name_label),
            value = name,
            onValueChange = { name = it },
            modifier = Modifier,
            errorText = nameError,
            placeholder = stringResource(R.string.setup_name_placeholder),
            imeAction = ImeAction.Next,
            testTag = "setup_name",
        )
        LabeledField(
            label = stringResource(R.string.setup_birth_year_label),
            value = birthYear,
            onValueChange = { birthYear = it },
            modifier = Modifier,
            errorText = birthYearError,
            placeholder = stringResource(R.string.setup_birth_year_placeholder),
            numeric = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Number,
            testTag = "setup_birth_year",
        )
        Text(
            text = stringResource(R.string.setup_sex_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChoiceOptionCard(
                selected = selectedSex == Sex.MALE,
                onClick = { selectedSexValue = Sex.MALE.storedValue },
                title = stringResource(R.string.setup_sex_male),
                modifier = Modifier.testTag("setup_sex_male"),
            )
            ChoiceOptionCard(
                selected = selectedSex == Sex.FEMALE,
                onClick = { selectedSexValue = Sex.FEMALE.storedValue },
                title = stringResource(R.string.setup_sex_female),
                modifier = Modifier.testTag("setup_sex_female"),
            )
        }
        if (attempted && selectedSex == null) {
            FieldErrorText(
                text = stringResource(R.string.setup_sex_error),
                modifier = Modifier.testTag("setup_sex_error"),
            )
        }
        LabeledField(
            label = stringResource(R.string.setup_height_label),
            value = heightCm,
            onValueChange = { heightCm = it },
            modifier = Modifier,
            unit = stringResource(R.string.setup_height_unit),
            errorText = heightError,
            placeholder = stringResource(R.string.setup_height_placeholder),
            numeric = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Decimal,
            testTag = "setup_height",
        )
        LabeledField(
            label = stringResource(R.string.setup_weight_label),
            value = weightKg,
            onValueChange = { weightKg = it },
            modifier = Modifier,
            unit = stringResource(R.string.setup_weight_unit),
            errorText = weightError,
            placeholder = stringResource(R.string.setup_weight_placeholder),
            numeric = true,
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Decimal,
            testTag = "setup_weight",
        )
        BmiPreviewCard(bmi = bmi)
        PrimaryButton(
            text = stringResource(R.string.action_continue),
            onClick = {
                attempted = true
                val valid = OnboardingValidation.nameIssue(name) == null &&
                    OnboardingValidation.birthYearIssue(birthYear) == null &&
                    selectedSex != null &&
                    OnboardingValidation.heightIssue(heightCm) == null &&
                    OnboardingValidation.weightIssue(weightKg) == null
                if (valid) onContinue()
            },
            modifier = Modifier.testTag(PRIMARY_ACTION_TAG),
        )
    }
}

private data class DiabetesOption(
    val status: DiabetesStatus,
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int,
)

private val diabetesOptions = listOf(
    DiabetesOption(
        status = DiabetesStatus.TYPE_1,
        titleRes = R.string.setup_diabetes_type1_title,
        bodyRes = R.string.setup_diabetes_type1_body,
    ),
    DiabetesOption(
        status = DiabetesStatus.TYPE_2,
        titleRes = R.string.setup_diabetes_type2_title,
        bodyRes = R.string.setup_diabetes_type2_body,
    ),
    DiabetesOption(
        status = DiabetesStatus.NONE,
        titleRes = R.string.setup_diabetes_none_title,
        bodyRes = R.string.setup_diabetes_none_body,
    ),
    DiabetesOption(
        status = DiabetesStatus.UNKNOWN,
        titleRes = R.string.setup_diabetes_unknown_title,
        bodyRes = R.string.setup_diabetes_unknown_body,
    ),
)

/**
 * Profile setup step 2 of 3 (PRD.md §6.1, §6.5): diabetes status with
 * plain-language explanations. The selected stored value maps exactly to
 * `DiabetesStatus` so prediction gating (only `none` shows the entry) follows
 * the same enum as Profile.
 */
@Composable
fun ProfileSetupDiabetesScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedValue by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val selected = DiabetesStatus.entries.firstOrNull { it.storedValue == selectedValue }

    SetupScaffold(
        title = stringResource(R.string.setup_step_diabetes_title),
        step = 2,
        onBack = onBack,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.setup_step_diabetes_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            diabetesOptions.forEach { option ->
                ChoiceOptionCard(
                    selected = selected == option.status,
                    onClick = { selectedValue = option.status.storedValue },
                    title = stringResource(option.titleRes),
                    body = stringResource(option.bodyRes),
                    modifier = Modifier.testTag("setup_diabetes_${option.status.storedValue}"),
                )
            }
        }
        if (attempted && selected == null) {
            FieldErrorText(
                text = stringResource(R.string.setup_diabetes_error),
                modifier = Modifier.testTag("setup_diabetes_error"),
            )
        }
        Text(
            text = stringResource(R.string.setup_diabetes_gating_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.setup_diabetes_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PrimaryButton(
            text = stringResource(R.string.action_continue),
            onClick = {
                attempted = true
                if (selected != null) onContinue()
            },
            modifier = Modifier.testTag(PRIMARY_ACTION_TAG),
        )
    }
}

/**
 * Profile setup step 3 of 3 (PRD.md §6.1): daily water/steps goals, large-text
 * toggle and language choice. Static/UI-only — prompt 04-02 applies the
 * preferences immediately and persists them to `users/{uid}/profile`.
 */
@Composable
fun ProfileSetupPreferencesScreen(
    onBack: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var waterGoalMl by rememberSaveable { mutableStateOf("2000") }
    var stepsGoal by rememberSaveable { mutableStateOf("8000") }
    var largeText by rememberSaveable { mutableStateOf(false) }
    var languageValue by rememberSaveable {
        mutableStateOf(AppLanguage.INDONESIAN.storedValue)
    }
    var attempted by rememberSaveable { mutableStateOf(false) }

    val selectedLanguage = AppLanguage.entries.firstOrNull { it.storedValue == languageValue }
        ?: AppLanguage.INDONESIAN
    val waterError = if (attempted && OnboardingValidation.waterGoalIssue(waterGoalMl) != null) {
        stringResource(R.string.setup_water_goal_error)
    } else {
        null
    }
    val stepsError = if (attempted && OnboardingValidation.stepsGoalIssue(stepsGoal) != null) {
        stringResource(R.string.setup_steps_goal_error)
    } else {
        null
    }

    SetupScaffold(
        title = stringResource(R.string.setup_step_prefs_title),
        step = 3,
        onBack = onBack,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.setup_step_prefs_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LabeledField(
            label = stringResource(R.string.setup_water_goal_label),
            value = waterGoalMl,
            onValueChange = { waterGoalMl = it },
            modifier = Modifier,
            unit = stringResource(R.string.setup_water_goal_unit),
            errorText = waterError,
            placeholder = stringResource(R.string.setup_water_goal_placeholder),
            numeric = true,
            imeAction = ImeAction.Next,
            keyboardType = KeyboardType.Number,
            testTag = "setup_water_goal",
        )
        LabeledField(
            label = stringResource(R.string.setup_steps_goal_label),
            value = stepsGoal,
            onValueChange = { stepsGoal = it },
            modifier = Modifier,
            unit = stringResource(R.string.setup_steps_goal_unit),
            errorText = stepsError,
            placeholder = stringResource(R.string.setup_steps_goal_placeholder),
            numeric = true,
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Number,
            testTag = "setup_steps_goal",
        )
        ToggleOptionCard(
            checked = largeText,
            onCheckedChange = { largeText = it },
            title = stringResource(R.string.setup_large_text_title),
            body = stringResource(R.string.setup_large_text_body),
            modifier = Modifier.testTag("setup_large_text_toggle"),
        )
        Text(
            text = stringResource(R.string.setup_language_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLanguage.entries.forEach { language ->
                ChoiceOptionCard(
                    selected = selectedLanguage == language,
                    onClick = { languageValue = language.storedValue },
                    title = stringResource(language.labelRes()),
                    modifier = Modifier.testTag("setup_language_${language.storedValue}"),
                )
            }
        }
        Text(
            text = stringResource(R.string.setup_language_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PrimaryButton(
            text = stringResource(R.string.setup_prefs_finish),
            onClick = {
                attempted = true
                val valid = OnboardingValidation.waterGoalIssue(waterGoalMl) == null &&
                    OnboardingValidation.stepsGoalIssue(stepsGoal) == null
                if (valid) onFinish()
            },
            modifier = Modifier.testTag(PRIMARY_ACTION_TAG),
        )
    }
}

@StringRes
private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.INDONESIAN -> R.string.setup_language_indonesian
    AppLanguage.ENGLISH -> R.string.setup_language_english
}

@StringRes
private fun bmiCategoryRes(category: BmiCategory): Int = when (category) {
    BmiCategory.UNDER -> R.string.setup_bmi_under
    BmiCategory.NORMAL -> R.string.setup_bmi_normal
    BmiCategory.OVER -> R.string.setup_bmi_over
    BmiCategory.OBESE -> R.string.setup_bmi_obese
}

@Composable
private fun SetupScaffold(
    title: String,
    step: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(title = title, onBack = onBack)
        Text(
            text = stringResource(R.string.onboarding_step_progress, step, SETUP_TOTAL_STEPS),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("setup_step_progress"),
        )
        LinearProgressIndicator(
            progress = { step.toFloat() / SETUP_TOTAL_STEPS },
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
        )
        content()
    }
}

@Composable
private fun ChoiceOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .semantics(mergeDescendants = true) {},
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (body != null) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .toggleable(
                    value = checked,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                )
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun BmiPreviewCard(
    bmi: Double?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("setup_bmi_card"),
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.setup_bmi_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (bmi != null) {
                Text(
                    text = stringResource(R.string.setup_bmi_result, BmiCalculator.format(bmi)),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("setup_bmi_value"),
                )
                Text(
                    text = stringResource(bmiCategoryRes(BmiCalculator.category(bmi))),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.setup_bmi_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = stringResource(R.string.setup_bmi_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FieldErrorText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
