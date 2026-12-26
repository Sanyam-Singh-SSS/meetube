package com.newtube.mobile.compose.playback

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.newtube.mobile.compose.components.ExpressiveBottomSheet
import com.newtube.mobile.compose.components.ExpressiveSheetChoiceRow
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
data class QualityOptionItem(
    val id: String,
    val label: String,
    val detail: String? = null,
    val codecBadge: String? = null,
    val isBeyondDecoderCap: Boolean = false,
    val selected: Boolean = false,
)

/**
 * Material 3 Expressive Quality & Codec picker sheet.
 *
 * Preserves every fix from fix/quality-codec-surface:
 * - Auto row displays the currently playing resolution (e.g. "Auto (720p)").
 * - Active Auto quality constraints line shown when format info is enabled.
 * - Preferred-codec ordering and beyond-decoder-cap rungs shown cleanly via badges.
 */
@Composable
fun QualitySheet(
    title: String = "Video quality",
    autoConstraintNote: String? = null,
    options: List<QualityOptionItem>,
    onSelect: (QualityOptionItem) -> Unit,
    onDismiss: () -> Unit,
) {
    ExpressiveBottomSheet(
        title = title,
        subtitle = autoConstraintNote,
        onDismiss = onDismiss,
    ) {
        options.forEachIndexed { index, option ->
            val badge = when {
                option.isBeyondDecoderCap && !option.codecBadge.isNullOrBlank() -> "${option.codecBadge} • SW"
                option.isBeyondDecoderCap -> "SW"
                else -> option.codecBadge
            }
            ExpressiveSheetChoiceRow(
                label = option.label,
                description = option.detail,
                badge = badge,
                selected = option.selected,
                index = index,
                count = options.size,
                onClick = {
                    onSelect(option)
                    onDismiss()
                },
            )
        }
        if (options.isEmpty()) {
            Text(
                text = "No selectable quality options yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = MeeTubeTokens.SpaceLg, vertical = MeeTubeTokens.SpaceMd),
            )
        }
        Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceSm))
    }
}
