package com.fitguard.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.model.DiabetesStatus
import com.fitguard.app.navigation.ProfileSection
import com.fitguard.app.ui.components.FitGuardCardShape
import com.fitguard.app.ui.components.FitGuardMinTouchTarget
import com.fitguard.app.ui.components.FitGuardMotionDurationMs
import com.fitguard.app.ui.components.PrimaryButton

/**
 * Profile shell (DESIGN_SYSTEM.md §5): account, goals, accessibility, the
 * gated prediction entry (PRD.md §6.5 — only users who are not diagnosed),
 * data export, privacy and sign out. Secondary and destructive rows stay
 * behind a progressive "Show more" disclosure.
 */
@Composable
fun ProfileScreen(
    diabetesStatus: DiabetesStatus,
    onOpenPrediction: () -> Unit,
    onOpenSection: (ProfileSection) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMore by rememberSaveable { mutableStateOf(false) }
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (showMore) 180f else 0f,
        animationSpec = tween(durationMillis = FitGuardMotionDurationMs),
        label = "profileMoreChevron",
    )
    val disclosureState = stringResource(
        if (showMore) R.string.profile_show_more_expanded else R.string.profile_show_more_collapsed,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_profile),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        if (diabetesStatus.showsPredictionEntry) {
            PredictionEntryCard(onOpenPrediction = onOpenPrediction)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = FitGuardCardShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.animateContentSize(
                    tween(durationMillis = FitGuardMotionDurationMs),
                ),
            ) {
                ProfileMenuRow(
                    iconRes = R.drawable.ic_nav_profile,
                    title = stringResource(R.string.profile_account_title),
                    subtitle = stringResource(R.string.profile_account_subtitle),
                    onClick = { onOpenSection(ProfileSection.ACCOUNT) },
                    modifier = Modifier.testTag("profile_row_account"),
                )
                MenuDivider()
                ProfileMenuRow(
                    iconRes = R.drawable.ic_profile_goals,
                    title = stringResource(R.string.profile_goals_title),
                    subtitle = stringResource(R.string.profile_goals_subtitle),
                    onClick = { onOpenSection(ProfileSection.GOALS) },
                    modifier = Modifier.testTag("profile_row_goals"),
                )
                MenuDivider()
                ProfileMenuRow(
                    iconRes = R.drawable.ic_profile_accessibility,
                    title = stringResource(R.string.profile_accessibility_title),
                    subtitle = stringResource(R.string.profile_accessibility_subtitle),
                    onClick = { onOpenSection(ProfileSection.ACCESSIBILITY) },
                    modifier = Modifier.testTag("profile_row_accessibility"),
                )
                if (showMore) {
                    MenuDivider()
                    ProfileMenuRow(
                        iconRes = R.drawable.ic_profile_export,
                        title = stringResource(R.string.profile_export_title),
                        subtitle = stringResource(R.string.profile_export_subtitle),
                        onClick = { onOpenSection(ProfileSection.DATA_EXPORT) },
                        modifier = Modifier.testTag("profile_row_export"),
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        iconRes = R.drawable.ic_profile_privacy,
                        title = stringResource(R.string.profile_privacy_title),
                        subtitle = stringResource(R.string.profile_privacy_subtitle),
                        onClick = { onOpenSection(ProfileSection.PRIVACY) },
                        modifier = Modifier.testTag("profile_row_privacy"),
                    )
                    MenuDivider()
                    ProfileMenuRow(
                        iconRes = R.drawable.ic_profile_signout,
                        title = stringResource(R.string.profile_signout_title),
                        subtitle = stringResource(R.string.profile_signout_subtitle),
                        onClick = { showSignOutDialog = true },
                        modifier = Modifier.testTag("profile_row_signout"),
                    )
                }
            }
        }

        TextButton(
            onClick = { showMore = !showMore },
            modifier = Modifier
                .heightIn(min = FitGuardMinTouchTarget)
                .testTag("profile_disclosure")
                .semantics { stateDescription = disclosureState },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(
                    if (showMore) R.string.profile_show_less else R.string.profile_show_more,
                ),
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(chevronRotation),
            )
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            modifier = Modifier.testTag("signout_dialog"),
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(text = stringResource(R.string.profile_signout_dialog_title)) },
            text = { Text(text = stringResource(R.string.profile_signout_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                    modifier = Modifier
                        .heightIn(min = FitGuardMinTouchTarget)
                        .testTag("signout_dialog_confirm"),
                ) {
                    Text(text = stringResource(R.string.profile_signout_title))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutDialog = false },
                    modifier = Modifier
                        .heightIn(min = FitGuardMinTouchTarget)
                        .testTag("signout_dialog_cancel"),
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun PredictionEntryCard(
    onOpenPrediction: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prediction_entry"),
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_log_glucose),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = stringResource(R.string.profile_prediction_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = stringResource(R.string.profile_prediction_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryButton(
                text = stringResource(R.string.profile_prediction_action),
                onClick = onOpenPrediction,
                modifier = Modifier.testTag(PRIMARY_ACTION_TAG),
            )
        }
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun ProfileMenuRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) {},
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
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
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
