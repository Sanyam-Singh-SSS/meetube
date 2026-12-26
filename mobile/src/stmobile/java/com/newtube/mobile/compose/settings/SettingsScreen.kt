package com.newtube.mobile.compose.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.newtube.mobile.compose.components.ExpressiveBottomSheet
import com.newtube.mobile.compose.components.ExpressiveSheetChoiceRow
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
sealed interface SettingsItemModel {
    val id: String

    @Immutable
    data class Header(override val id: String, val title: String) : SettingsItemModel

    @Immutable
    data class Link(
        override val id: String,
        val title: String,
        val summary: String? = null,
        val icon: ImageVector? = null,
        val destructive: Boolean = false,
        val enabled: Boolean = true,
    ) : SettingsItemModel

    @Immutable
    data class Toggle(
        override val id: String,
        val title: String,
        val summary: String? = null,
        val checked: Boolean,
        val enabled: Boolean = true,
    ) : SettingsItemModel

    @Immutable
    data class Choice(
        override val id: String,
        val title: String,
        val currentLabel: String,
        val options: List<ChoiceOption>,
        val enabled: Boolean = true,
    ) : SettingsItemModel

    @Immutable
    data class Note(override val id: String, val text: String) : SettingsItemModel
}

@Immutable
data class ChoiceOption(
    val id: String,
    val label: String,
    val description: String? = null,
    val selected: Boolean = false,
)

@Immutable
data class SettingsUiState(
    val pageId: String = "root",
    val title: String = "Settings",
    val searchQuery: String = "",
    val items: List<SettingsItemModel> = emptyList(),
    val activeChoiceDialog: SettingsItemModel.Choice? = null,
)

/**
 * Pure Material 3 Expressive Settings screen supporting all of MeeTube's declarative
 * SettingsPages with segmented tonal cards, morphing switches, animated page transitions,
 * expressive choice sheets, and instant live search.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onLinkClick: (SettingsItemModel.Link) -> Unit,
    onToggleChange: (SettingsItemModel.Toggle, Boolean) -> Unit,
    onChoiceClick: (SettingsItemModel.Choice) -> Unit,
    onChoiceSelect: (SettingsItemModel.Choice, ChoiceOption) -> Unit,
    onDismissChoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = state.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        // Expressive pill search bar on root settings
        if (state.pageId == "root") {
            Surface(
                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Search settings",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        val pageFade = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        AnimatedContent(
            targetState = state.pageId,
            transitionSpec = { fadeIn(pageFade) togetherWith fadeOut(pageFade) },
            label = "settingsPageTransition",
            modifier = Modifier.weight(1f),
        ) { _ ->
            // Compute run boundaries so contiguous interactive rows share segmented M3E group corners
            val runs = computeCardRuns(state.items)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
            ) {
                itemsIndexed(
                    items = state.items,
                    key = { _, item -> item.id },
                ) { index, item ->
                    when (item) {
                        is SettingsItemModel.Header -> {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(
                                    start = MeeTubeTokens.SpaceLg,
                                    end = MeeTubeTokens.SpaceLg,
                                    top = 18.dp,
                                    bottom = 6.dp,
                                ),
                            )
                        }
                        is SettingsItemModel.Note -> {
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    horizontal = MeeTubeTokens.SpaceLg,
                                    vertical = 8.dp,
                                ),
                            )
                        }
                        is SettingsItemModel.Link -> {
                            val (pos, count) = runs[index]
                            SegmentedRowSurface(pos, count, item.enabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = item.enabled) { onLinkClick(item) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.icon != null) {
                                        Surface(
                                            shape = RoundedCornerShape(MeeTubeTokens.RadiusSm),
                                            color = if (item.destructive) MaterialTheme.colorScheme.errorContainer
                                            else MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = null,
                                                    tint = if (item.destructive) MaterialTheme.colorScheme.onErrorContainer
                                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (item.destructive) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (!item.summary.isNullOrBlank()) {
                                            Text(
                                                text = item.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        is SettingsItemModel.Toggle -> {
                            val (pos, count) = runs[index]
                            SegmentedRowSurface(pos, count, item.enabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = item.enabled) { onToggleChange(item, !item.checked) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (!item.summary.isNullOrBlank()) {
                                            Text(
                                                text = item.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = item.checked,
                                        enabled = item.enabled,
                                        onCheckedChange = { onToggleChange(item, it) },
                                    )
                                }
                            }
                        }
                        is SettingsItemModel.Choice -> {
                            val (pos, count) = runs[index]
                            SegmentedRowSurface(pos, count, item.enabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = item.enabled) { onChoiceClick(item) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = item.currentLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val choice = state.activeChoiceDialog
    if (choice != null) {
        ExpressiveBottomSheet(
            title = choice.title,
            onDismiss = onDismissChoice,
        ) {
            choice.options.forEachIndexed { idx, opt ->
                ExpressiveSheetChoiceRow(
                    label = opt.label,
                    description = opt.description,
                    selected = opt.selected,
                    index = idx,
                    count = choice.options.size,
                    onClick = {
                        onChoiceSelect(choice, opt)
                        onDismissChoice()
                    },
                )
            }
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceSm))
        }
    }
}

@Composable
private fun SegmentedRowSurface(
    indexInRun: Int,
    runCount: Int,
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 1.dp)
            .clip(MeeTubeTokens.segmentedShape(indexInRun, runCount)),
        shape = MeeTubeTokens.segmentedShape(indexInRun, runCount),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = if (enabled) 1f else 0.6f),
    ) {
        content()
    }
}

private fun computeCardRuns(items: List<SettingsItemModel>): List<Pair<Int, Int>> {
    val result = MutableList(items.size) { 0 to 1 }
    var i = 0
    while (i < items.size) {
        if (items[i] is SettingsItemModel.Header || items[i] is SettingsItemModel.Note) {
            i++
            continue
        }
        val start = i
        while (i < items.size && items[i] !is SettingsItemModel.Header && items[i] !is SettingsItemModel.Note) {
            i++
        }
        val count = i - start
        for (j in start until i) {
            result[j] = (j - start) to count
        }
    }
    return result
}
