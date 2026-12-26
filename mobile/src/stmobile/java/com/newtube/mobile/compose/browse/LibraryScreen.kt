package com.newtube.mobile.compose.browse

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveVideoRow
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
data class LibraryShortcutItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val sectionId: Int = -1,
)

/**
 * Pure Material 3 Expressive You / Library tab.
 */
@Composable
fun LibraryScreen(
    accountName: String?,
    accountAvatarUrl: String?,
    shortcuts: List<LibraryShortcutItem>,
    recentVideos: List<Video>,
    onAccountClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenMeeTune: () -> Unit,
    onShortcutClick: (LibraryShortcutItem) -> Unit,
    onVideoClick: (Video) -> Unit,
    onVideoMenuClick: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp),
    ) {
        // Account hero card
        item(key = "library_account_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 6.dp)
                    .clip(RoundedCornerShape(MeeTubeTokens.RadiusXl))
                    .clickable(onClick = onAccountClick),
                shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(MeeTubeTokens.SpaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!accountAvatarUrl.isNullOrBlank()) {
                        ExpressiveImage(
                            url = accountAvatarUrl,
                            contentDescription = accountName,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(56.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = accountName?.takeIf { it.isNotBlank() } ?: "Sign in",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (accountName.isNullOrBlank()) "Tap to sync subscriptions & history"
                            else "Switch account or manage profile",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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

        // Quick action pills (MeeTune + Settings)
        item(key = "library_quick_actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = onOpenMeeTune,
                    shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MeeTune")
                }
                FilledTonalButton(
                    onClick = onSettingsClick,
                    shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Settings")
                }
            }
        }

        // Recent history strip
        if (recentVideos.isNotEmpty()) {
            item(key = "library_history_header") {
                Text(
                    text = "Recently watched",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(
                        horizontal = MeeTubeTokens.SpaceMd,
                        vertical = 10.dp,
                    ),
                )
            }
            item(key = "library_history_strip") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = MeeTubeTokens.SpaceMd),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(recentVideos.take(12), key = { it.videoId ?: it.hashCode().toString() }) { video ->
                        Surface(
                            modifier = Modifier
                                .width(172.dp)
                                .clip(RoundedCornerShape(MeeTubeTokens.RadiusMd))
                                .clickable { onVideoClick(video) },
                            shape = RoundedCornerShape(MeeTubeTokens.RadiusMd),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column {
                                ExpressiveImage(
                                    url = video.cardImageUrl ?: video.bgImageUrl,
                                    contentDescription = video.getTitle(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(96.dp)
                                        .clip(RoundedCornerShape(MeeTubeTokens.RadiusMd)),
                                )
                                Text(
                                    text = video.getTitle().orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Segmented Library shortcuts group
        if (shortcuts.isNotEmpty()) {
            item(key = "library_shortcuts_header") {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(
                        horizontal = MeeTubeTokens.SpaceMd,
                        vertical = 8.dp,
                    ),
                )
            }
            itemsIndexed(
                items = shortcuts,
                key = { _, item -> item.id },
            ) { index, item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 1.dp)
                        .clip(MeeTubeTokens.segmentedShape(index, shortcuts.size))
                        .clickable { onShortcutClick(item) },
                    shape = MeeTubeTokens.segmentedShape(index, shortcuts.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(MeeTubeTokens.RadiusSm),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (!item.subtitle.isNullOrBlank()) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        }
    }
}
