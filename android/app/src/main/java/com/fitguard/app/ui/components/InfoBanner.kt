package com.fitguard.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fitguard.app.R

enum class InfoBannerTone { INFO, ATTENTION }

/**
 * DESIGN_SYSTEM.md §4 — calm notice with icon, text and a labelled dismiss
 * button. INFO uses the secondary container; ATTENTION uses the tertiary
 * (amber) container, never error red.
 */
@Composable
fun InfoBanner(
    text: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    tone: InfoBannerTone = InfoBannerTone.INFO,
    @StringRes dismissContentDescriptionRes: Int = R.string.cd_dismiss,
) {
    val containerColor: Color
    val contentColor: Color
    val icon: ImageVector
    when (tone) {
        InfoBannerTone.INFO -> {
            containerColor = MaterialTheme.colorScheme.secondaryContainer
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            icon = Icons.Filled.Info
        }

        InfoBannerTone.ATTENTION -> {
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            icon = Icons.Filled.Warning
        }
    }
    val dismissLabel = stringResource(dismissContentDescriptionRes)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = containerColor,
        contentColor = contentColor,
        shape = FitGuardCardShape,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(24.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(FitGuardMinTouchTarget),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = dismissLabel,
                )
            }
        }
    }
}
