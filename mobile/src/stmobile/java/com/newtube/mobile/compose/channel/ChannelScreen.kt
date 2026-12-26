package com.newtube.mobile.compose.channel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.newtube.mobile.compose.components.ExpressiveChipBar
import com.newtube.mobile.compose.components.ExpressiveChipItem
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveLoading
import com.newtube.mobile.compose.components.ExpressiveVideoCard
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
data class ChannelUiState(
    val title: String = "",
    val handle: String? = null,
    val subscriberCount: String? = null,
    val bannerUrl: String? = null,
    val avatarUrl: String? = null,
    val isSubscribed: Boolean = false,
    val tabs: List<ExpressiveChipItem> = emptyList(),
    val selectedTabId: String = "",
    val videos: List<Video> = emptyList(),
    val isLoading: Boolean = false,
)

/**
 * Pure Material 3 Expressive Channel page with expressive banner, avatar, morphing
 * Subscribe button, chip tabs, and video feed.
 */
@Composable
fun ChannelScreen(
    state: ChannelUiState,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onSelectTab: (ExpressiveChipItem) -> Unit,
    onVideoClick: (Video) -> Unit,
    onVideoMenuClick: (Video) -> Unit,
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
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onSearch) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search channel",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            item(key = "channel_hero") {
                Column(modifier = Modifier.padding(horizontal = MeeTubeTokens.SpaceMd)) {
                    if (!state.bannerUrl.isNullOrBlank()) {
                        ExpressiveImage(
                            url = state.bannerUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 4.2f)
                                .clip(RoundedCornerShape(MeeTubeTokens.RadiusLg)),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(MeeTubeTokens.SpaceMd),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExpressiveImage(
                                url = state.avatarUrl,
                                contentDescription = state.title,
                                modifier = Modifier
                                    .size(MeeTubeTokens.AvatarLg)
                                    .clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val meta = listOfNotNull(
                                    state.handle?.takeIf { it.isNotBlank() },
                                    state.subscriberCount?.takeIf { it.isNotBlank() },
                                ).joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (state.isSubscribed) {
                            FilledTonalButton(
                                onClick = onToggleSubscribe,
                                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Subscribed")
                            }
                        } else {
                            Button(
                                onClick = onToggleSubscribe,
                                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Subscribe")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (state.tabs.isNotEmpty()) {
                item(key = "channel_tabs") {
                    ExpressiveChipBar(
                        items = state.tabs,
                        selectedId = state.selectedTabId,
                        onSelect = onSelectTab,
                    )
                }
            }

            if (state.isLoading && state.videos.isEmpty()) {
                item(key = "channel_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MeeTubeTokens.SpaceXxl),
                        contentAlignment = Alignment.Center,
                    ) {
                        ExpressiveLoading()
                    }
                }
            } else {
                itemsIndexed(
                    items = state.videos,
                    key = { idx, video -> "${video.videoId ?: idx}_$idx" },
                ) { _, video ->
                    ExpressiveVideoCard(
                        video = video,
                        onClick = { onVideoClick(video) },
                        onMenuClick = { onVideoMenuClick(video) },
                    )
                }
            }
        }
    }
}
