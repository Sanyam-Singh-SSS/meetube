package com.newtube.mobile.compose.browse

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.newtube.mobile.compose.components.ExpressiveBottomBar
import com.newtube.mobile.compose.components.ExpressiveChipBar
import com.newtube.mobile.compose.components.ExpressiveChipItem
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveLoading
import com.newtube.mobile.compose.components.ExpressiveMiniPlayerBar
import com.newtube.mobile.compose.components.ExpressiveNavItem
import com.newtube.mobile.compose.components.ExpressiveStateMessage
import com.newtube.mobile.compose.components.ExpressiveVideoCard
import com.newtube.mobile.compose.components.ExpressiveVideoRow
import com.newtube.mobile.compose.theme.MeeTubeTokens

const val TAB_HOME = MediaGroup.TYPE_HOME
const val TAB_SHORTS = MediaGroup.TYPE_SHORTS
const val TAB_SUBSCRIPTIONS = MediaGroup.TYPE_SUBSCRIPTIONS
const val TAB_LIBRARY = -900

@Immutable
data class MiniPlayerUiState(
    val visible: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val progress: Float = 0f,
)

@Immutable
data class BrowseUiState(
    val selectedTabId: Int = TAB_HOME,
    val tabs: List<ExpressiveNavItem> = defaultBrowseTabs(),
    val brandTitle: String = "MeeTube",
    val chips: List<ExpressiveChipItem> = emptyList(),
    val selectedChipId: String = "",
    val videos: List<Video> = emptyList(),
    val libraryShortcuts: List<LibraryShortcutItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isListLayout: Boolean = false,
    val errorTitle: String? = null,
    val errorSubtitle: String? = null,
    val accountName: String? = null,
    val accountAvatarUrl: String? = null,
    val hasUnreadNotifications: Boolean = false,
    val miniPlayer: MiniPlayerUiState = MiniPlayerUiState(),
)

fun defaultBrowseTabs(): List<ExpressiveNavItem> = listOf(
    ExpressiveNavItem(TAB_HOME, "Home", Icons.Outlined.Home, Icons.Rounded.Home),
    ExpressiveNavItem(TAB_SHORTS, "Shorts", Icons.Outlined.PlayArrow, Icons.Rounded.PlayArrow),
    ExpressiveNavItem(TAB_SUBSCRIPTIONS, "Subs", Icons.Outlined.Subscriptions, Icons.Rounded.Subscriptions),
    ExpressiveNavItem(TAB_LIBRARY, "You", Icons.Outlined.Person, Icons.Rounded.Person),
)

/**
 * Pure Material 3 Expressive Home / Browse shell for MeeTube.
 *
 * Zero real-time blurs: tonal surface containers + spring motion + floating nav bar +
 * pull-to-refresh + animated tab transitions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseScreen(
    state: BrowseUiState,
    onSelectTab: (Int) -> Unit,
    onSelectChip: (ExpressiveChipItem) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onVideoClick: (Video) -> Unit,
    onVideoLongClick: (Video) -> Unit,
    onVideoMenuClick: (Video) -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenMeeTune: () -> Unit,
    onShortcutClick: (LibraryShortcutItem) -> Unit,
    onMiniPlayerOpen: () -> Unit,
    onMiniPlayerTogglePlay: () -> Unit,
    onMiniPlayerDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val shouldLoadMore by remember(listState, state.videos.size) {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 5
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !state.isLoading && state.selectedTabId != TAB_LIBRARY) {
            onLoadMore()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BrowseTopHeader(
                title = state.brandTitle,
                accountAvatarUrl = state.accountAvatarUrl,
                hasUnreadNotifications = state.hasUnreadNotifications,
                onSearchClick = onSearchClick,
                onMeeTuneClick = onOpenMeeTune,
                onNotificationsClick = onNotificationsClick,
                onAccountClick = onAccountClick,
                onSettingsClick = onSettingsClick,
            )

            val tabFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            AnimatedContent(
                targetState = state.selectedTabId,
                transitionSpec = { fadeIn(tabFadeSpec) togetherWith fadeOut(tabFadeSpec) },
                label = "browseTabContent",
                modifier = Modifier.weight(1f),
            ) { tabId ->
                if (tabId == TAB_LIBRARY) {
                    LibraryScreen(
                        accountName = state.accountName,
                        accountAvatarUrl = state.accountAvatarUrl,
                        shortcuts = state.libraryShortcuts,
                        recentVideos = state.videos,
                        onAccountClick = onAccountClick,
                        onSettingsClick = onSettingsClick,
                        onOpenMeeTune = onOpenMeeTune,
                        onShortcutClick = onShortcutClick,
                        onVideoClick = onVideoClick,
                        onVideoMenuClick = onVideoMenuClick,
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (state.chips.isNotEmpty()) {
                            ExpressiveChipBar(
                                items = state.chips,
                                selectedId = state.selectedChipId,
                                onSelect = onSelectChip,
                            )
                        }

                        PullToRefreshBox(
                            isRefreshing = state.isRefreshing,
                            onRefresh = onRefresh,
                            modifier = Modifier.weight(1f),
                        ) {
                            when {
                                state.isLoading && state.videos.isEmpty() -> {
                                    ExpressiveLoading(modifier = Modifier.fillMaxSize())
                                }
                                state.errorTitle != null && state.videos.isEmpty() -> {
                                    ExpressiveStateMessage(
                                        title = state.errorTitle,
                                        subtitle = state.errorSubtitle,
                                        actionLabel = "Retry",
                                        onAction = onRefresh,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                state.videos.isEmpty() -> {
                                    ExpressiveStateMessage(
                                        title = "Nothing here yet",
                                        subtitle = "Pull down to refresh your feed.",
                                        actionLabel = "Refresh",
                                        onAction = onRefresh,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                else -> {
                                    VideoFeedList(
                                        videos = state.videos,
                                        listState = listState,
                                        isListLayout = state.isListLayout,
                                        isLoadingMore = state.isLoading,
                                        bottomPadding = if (state.miniPlayer.visible) 168.dp else 98.dp,
                                        onVideoClick = onVideoClick,
                                        onVideoLongClick = onVideoLongClick,
                                        onVideoMenuClick = onVideoMenuClick,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(
                visible = state.miniPlayer.visible,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                ExpressiveMiniPlayerBar(
                    title = state.miniPlayer.title,
                    subtitle = state.miniPlayer.subtitle,
                    artworkUrl = state.miniPlayer.artworkUrl,
                    isPlaying = state.miniPlayer.isPlaying,
                    progress = state.miniPlayer.progress,
                    onOpen = onMiniPlayerOpen,
                    onTogglePlayPause = onMiniPlayerTogglePlay,
                    onDismiss = onMiniPlayerDismiss,
                )
            }
            ExpressiveBottomBar(
                items = state.tabs,
                selectedId = state.selectedTabId,
                onSelect = onSelectTab,
            )
        }
    }
}

@Composable
private fun BrowseTopHeader(
    title: String,
    accountAvatarUrl: String?,
    hasUnreadNotifications: Boolean,
    onSearchClick: () -> Unit,
    onMeeTuneClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                IconButton(onClick = onMeeTuneClick, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Open MeeTune",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onSearchClick, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box {
                    IconButton(onClick = onNotificationsClick, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 2.dp, end = 6.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAccountClick),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!accountAvatarUrl.isNullOrBlank()) {
                        ExpressiveImage(
                            url = accountAvatarUrl,
                            contentDescription = "Account",
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = "Account",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoFeedList(
    videos: List<Video>,
    listState: LazyListState,
    isListLayout: Boolean,
    isLoadingMore: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onVideoClick: (Video) -> Unit,
    onVideoLongClick: (Video) -> Unit,
    onVideoMenuClick: (Video) -> Unit,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(
            items = videos,
            key = { index, video -> "${video.videoId ?: video.playlistId ?: video.channelId ?: index}_$index" },
        ) { _, video ->
            if (isListLayout) {
                ExpressiveVideoRow(
                    video = video,
                    onClick = { onVideoClick(video) },
                    onLongClick = { onVideoLongClick(video) },
                    onMenuClick = { onVideoMenuClick(video) },
                )
            } else {
                ExpressiveVideoCard(
                    video = video,
                    onClick = { onVideoClick(video) },
                    onLongClick = { onVideoLongClick(video) },
                    onMenuClick = { onVideoMenuClick(video) },
                )
            }
        }
        if (isLoadingMore) {
            item(key = "feed_loading_more") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MeeTubeTokens.SpaceLg),
                    contentAlignment = Alignment.Center,
                ) {
                    ExpressiveLoading()
                }
            }
        }
    }
}
