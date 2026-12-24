package com.fitguard.app.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.ui.components.FitGuardCardShape

// DESIGN_SYSTEM.md §5: Log = five large tiles only (Glucose/BP, Meal, Water,
// Activity, +Medication dose mark). Each opens a single-purpose screen.
enum class LogTile(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    @DrawableRes val iconRes: Int,
) {
    GLUCOSE_BP(
        titleRes = R.string.log_tile_glucose_title,
        subtitleRes = R.string.log_tile_glucose_subtitle,
        iconRes = R.drawable.ic_log_glucose,
    ),
    MEAL(
        titleRes = R.string.log_tile_meal_title,
        subtitleRes = R.string.log_tile_meal_subtitle,
        iconRes = R.drawable.ic_log_meal,
    ),
    WATER(
        titleRes = R.string.log_tile_water_title,
        subtitleRes = R.string.log_tile_water_subtitle,
        iconRes = R.drawable.ic_log_water,
    ),
    ACTIVITY(
        titleRes = R.string.log_tile_activity_title,
        subtitleRes = R.string.log_tile_activity_subtitle,
        iconRes = R.drawable.ic_log_activity,
    ),
    MEDICATION_DOSE(
        titleRes = R.string.log_tile_medication_title,
        subtitleRes = R.string.log_tile_medication_subtitle,
        iconRes = R.drawable.ic_log_medication_dose,
    ),
    ;

    val testTag: String
        get() = "log_tile_${name.lowercase()}"
}

private val LogTileMinHeight = 88.dp

@Composable
fun LogScreen(
    onOpenLog: (LogTile) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_log),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.log_prompt),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LogTile.entries.forEach { tile ->
            LogTileCard(tile = tile, onClick = { onOpenLog(tile) })
        }
    }
}

@Composable
private fun LogTileCard(
    tile: LogTile,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LogTileMinHeight)
            .testTag(tile.testTag)
            .semantics(mergeDescendants = true) {},
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(tile.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(tile.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(tile.subtitleRes),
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
