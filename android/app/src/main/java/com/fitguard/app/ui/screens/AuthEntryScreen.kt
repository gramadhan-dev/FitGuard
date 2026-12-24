package com.fitguard.app.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.model.AuthFieldIssue
import com.fitguard.app.model.OnboardingValidation
import com.fitguard.app.ui.components.FitGuardCardShape
import com.fitguard.app.ui.components.InfoBanner
import com.fitguard.app.ui.components.LabeledField
import com.fitguard.app.ui.components.PrimaryButton

private enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
    RESET,
}

/**
 * Auth entry UI (PRD.md §6.1, prompt 02-04): email/password sign-in and
 * sign-up, Google entry, password reset entry and the email-verification
 * reminder. Static/UI-only: local validation and mode switching only; no
 * Firebase call, password logging or password storage happens here. Prompt
 * 04-01 wires Firebase Auth behind [onContinue].
 */
@Composable
fun AuthEntryScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by rememberSaveable { mutableStateOf(AuthMode.SIGN_IN) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var resetSent by rememberSaveable { mutableStateOf(false) }

    val emailIssue = if (attempted) OnboardingValidation.authEmailIssue(email) else null
    val passwordIssue = if (
        attempted && mode != AuthMode.RESET
    ) {
        OnboardingValidation.authPasswordIssue(password, isSignUp = mode == AuthMode.SIGN_UP)
    } else {
        null
    }
    val emailError = authErrorMessage(emailIssue)
    val passwordError = authErrorMessage(passwordIssue)

    fun selectMode(newMode: AuthMode) {
        mode = newMode
        attempted = false
        resetSent = false
        password = ""
    }

    fun submit() {
        attempted = true
        val emailOk = OnboardingValidation.authEmailIssue(email) == null
        when (mode) {
            AuthMode.SIGN_IN, AuthMode.SIGN_UP -> {
                val passwordOk = OnboardingValidation.authPasswordIssue(
                    password,
                    isSignUp = mode == AuthMode.SIGN_UP,
                ) == null
                if (emailOk && passwordOk) onContinue()
            }

            AuthMode.RESET -> {
                if (emailOk) resetSent = true
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(title = stringResource(R.string.auth_title), onBack = onBack)
        Text(
            text = stringResource(
                when (mode) {
                    AuthMode.SIGN_IN -> R.string.auth_intro_signin
                    AuthMode.SIGN_UP -> R.string.auth_intro_signup
                    AuthMode.RESET -> R.string.auth_intro_reset
                },
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        LabeledField(
            label = stringResource(R.string.auth_email_label),
            value = email,
            onValueChange = {
                email = it
                if (resetSent) resetSent = false
            },
            modifier = Modifier,
            errorText = emailError,
            placeholder = stringResource(R.string.auth_email_placeholder),
            imeAction = if (mode == AuthMode.RESET) ImeAction.Done else ImeAction.Next,
            keyboardType = KeyboardType.Email,
            testTag = "auth_email_field",
        )

        if (mode != AuthMode.RESET) {
            LabeledField(
                label = stringResource(R.string.auth_password_label),
                value = password,
                onValueChange = { password = it },
                modifier = Modifier,
                errorText = passwordError,
                placeholder = stringResource(R.string.auth_password_placeholder),
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password,
                visualTransformation = PasswordVisualTransformation(),
                testTag = "auth_password_field",
            )
        }

        if (mode == AuthMode.SIGN_UP) {
            AuthNoticeCard(
                text = stringResource(R.string.auth_verification_note),
                modifier = Modifier.testTag("auth_verification_note"),
            )
        }

        if (mode == AuthMode.RESET && resetSent) {
            InfoBanner(
                text = stringResource(R.string.auth_reset_sent),
                onDismiss = { resetSent = false },
                modifier = Modifier.testTag("auth_reset_sent"),
            )
        }

        PrimaryButton(
            text = stringResource(
                when (mode) {
                    AuthMode.SIGN_IN -> R.string.auth_primary_signin
                    AuthMode.SIGN_UP -> R.string.auth_primary_signup
                    AuthMode.RESET -> R.string.auth_primary_reset
                },
            ),
            onClick = ::submit,
            modifier = Modifier.testTag(PRIMARY_ACTION_TAG),
        )

        if (mode != AuthMode.RESET) {
            OutlinedButton(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("auth_google_button"),
                shape = FitGuardCardShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.auth_google),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (mode == AuthMode.SIGN_IN) {
            AuthTextButton(
                text = stringResource(R.string.auth_forgot_password),
                onClick = { selectMode(AuthMode.RESET) },
                modifier = Modifier.testTag("auth_forgot_password"),
            )
            AuthTextButton(
                text = stringResource(R.string.auth_switch_to_signup),
                onClick = { selectMode(AuthMode.SIGN_UP) },
                modifier = Modifier.testTag("auth_switch_mode"),
            )
        } else if (mode == AuthMode.SIGN_UP) {
            AuthTextButton(
                text = stringResource(R.string.auth_switch_to_signin),
                onClick = { selectMode(AuthMode.SIGN_IN) },
                modifier = Modifier.testTag("auth_switch_mode"),
            )
        } else {
            AuthTextButton(
                text = stringResource(R.string.auth_reset_back),
                onClick = { selectMode(AuthMode.SIGN_IN) },
                modifier = Modifier.testTag("auth_reset_back"),
            )
        }

        Text(
            text = stringResource(R.string.auth_password_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun authErrorMessage(issue: AuthFieldIssue?): String? {
    val res = when (issue) {
        AuthFieldIssue.EMAIL_REQUIRED -> R.string.auth_error_email_required
        AuthFieldIssue.EMAIL_INVALID -> R.string.auth_error_email_invalid
        AuthFieldIssue.PASSWORD_REQUIRED -> R.string.auth_error_password_required
        AuthFieldIssue.PASSWORD_TOO_SHORT -> R.string.auth_error_password_too_short
        null -> null
    }
    return if (res != null) stringResource(res) else null
}

@Composable
private fun AuthNoticeCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = FitGuardCardShape,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(24.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AuthTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}
