package com.fitguard.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fitguard.app.R
import com.fitguard.app.ui.theme.tabularFigures

enum class StatTrend { UP, DOWN, FLAT }

/**
 * DESIGN_SYSTEM.md §4 — label, large tabular number, trend arrow + plain
 * language caption. Direction is conveyed by arrow shape and spoken
 * contentDescription, never colour alone.
 */
@Composable
fun StatCard(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    trend: StatTrend = StatTrend.FLAT,
    trendDescription: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val defaultTrendDescription = stringResource(
        when (trend) {
            StatTrend.UP -> R.string.stat_trend_up
            StatTrend.DOWN -> R.string.stat_trend_down
            StatTrend.FLAT -> R.string.stat_trend_flat
        },
    )
    val icon: ImageVector = when (trend) {
        StatTrend.UP -> Icons.Filled.KeyboardArrowUp
        StatTrend.DOWN -> Icons.Filled.KeyboardArrowDown
        StatTrend.FLAT -> Icons.AutoMirrored.Filled.KeyboardArrowRight
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        color = MaterialTheme.colorScheme.surface,
        shape = FitGuardCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.displayLarge.tabularFigures(),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (unit != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.titleSmall.tabularFigures(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Icon(
                    imageVector = icon,
                    contentDescription = trendDescription ?: defaultTrendDescription,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
