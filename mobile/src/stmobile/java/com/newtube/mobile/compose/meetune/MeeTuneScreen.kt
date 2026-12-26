package com.newtube.mobile.compose.meetune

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
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.newtube.mobile.compose.components.ExpressiveBottomBar
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveMiniPlayerBar
import com.newtube.mobile.compose.components.ExpressiveNavItem
import com.newtube.mobile.compose.theme.MeeTubeTokens

const val MEETUNE_HOME = 0
const val MEETUNE_EXPLORE = 1
const val MEETUNE_LIBRARY = 2
const val MEETUNE_SEARCH = 3

@Immutable
data class MeeTuneTrackUi(
    val id: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val artworkUrl: String? = null,
    val durationLabel: String? = null,
)

@Immutable
data class MeeTuneLyricLine(
    val timeMs: Long,
    val text: String,
)

@Immutable
data class MeeTuneUiState(
    val selectedTab: Int = MEETUNE_HOME,
    val tracks: List<MeeTuneTrackUi> = emptyList(),
    val nowPlaying: MeeTuneTrackUi? = null,
    val isPlaying: Boolean = false,
    val isLiked: Boolean = false,
    val isShuffled: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 1L,
    val lyrics: List<MeeTuneLyricLine> = emptyList(),
    val activeLyricIndex: Int = -1,
    val showNowPlaying: Boolean = false,
    val showLyrics: Boolean = false,
)

/**
 * Pure Material 3 Expressive MeeTune music shell (Home, Explore, Library, Search, MiniPlayer).
 */
@Composable
fun MeeTuneScreen(
    state: MeeTuneUiState,
    onSelectTab: (Int) -> Unit,
    onTrackClick: (MeeTuneTrackUi) -> Unit,
    onCloseMeeTune: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onCloseNowPlaying: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navItems = listOf(
        ExpressiveNavItem(MEETUNE_HOME, "Home", Icons.Outlined.Home, Icons.Rounded.Home),
        ExpressiveNavItem(MEETUNE_EXPLORE, "Explore", Icons.Outlined.Explore, Icons.Rounded.Explore),
        ExpressiveNavItem(MEETUNE_LIBRARY, "Library", Icons.Outlined.LibraryMusic, Icons.Rounded.LibraryMusic),
        ExpressiveNavItem(MEETUNE_SEARCH, "Search", Icons.Outlined.Search, Icons.Rounded.Search),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "MeeTune",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCloseMeeTune) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Back to MeeTube",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 168.dp),
            ) {
                itemsIndexed(
                    items = state.tracks,
                    key = { idx, t -> "${t.id}_$idx" },
                ) { index, track ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 1.dp)
                            .clip(MeeTubeTokens.segmentedShape(index, state.tracks.size))
                            .clickable { onTrackClick(track) },
                        shape = MeeTubeTokens.segmentedShape(index, state.tracks.size),
                        color = if (state.nowPlaying?.id == track.id) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExpressiveImage(
                                url = track.artworkUrl,
                                contentDescription = track.title,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(MeeTubeTokens.RadiusSm)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!track.durationLabel.isNullOrBlank()) {
                                Text(
                                    text = track.durationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.align(Alignment.BottomCenter)) {
            val active = state.nowPlaying
            AnimatedVisibility(
                visible = active != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                if (active != null) {
                    ExpressiveMiniPlayerBar(
                        title = active.title,
                        subtitle = active.artist,
                        artworkUrl = active.artworkUrl,
                        isPlaying = state.isPlaying,
                        progress = (state.positionMs.toFloat() / state.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f),
                        onOpen = onOpenNowPlaying,
                        onTogglePlayPause = onTogglePlayPause,
                        onDismiss = onCloseNowPlaying,
                    )
                }
            }
            ExpressiveBottomBar(
                items = navItems,
                selectedId = state.selectedTab,
                onSelect = onSelectTab,
            )
        }

        AnimatedVisibility(
            visible = state.showNowPlaying && state.nowPlaying != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            val track = state.nowPlaying
            if (track != null) {
                NowPlayingScreen(
                    track = track,
                    isPlaying = state.isPlaying,
                    isLiked = state.isLiked,
                    isShuffled = state.isShuffled,
                    positionMs = state.positionMs,
                    durationMs = state.durationMs,
                    showLyrics = state.showLyrics,
                    lyrics = state.lyrics,
                    activeLyricIndex = state.activeLyricIndex,
                    onCollapse = onCloseNowPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onSeekTo = onSeekTo,
                    onToggleLike = onToggleLike,
                    onToggleShuffle = onToggleShuffle,
                    onToggleLyrics = onToggleLyrics,
                    onOpenQueue = onOpenQueue,
                )
            }
        }
    }
}

/**
 * Full-screen Material 3 Expressive Now Playing view with morphing play/pause shape,
 * wavy progress indicator, and synced lyrics view (zero heavy blurs).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NowPlayingScreen(
    track: MeeTuneTrackUi,
    isPlaying: Boolean,
    isLiked: Boolean,
    isShuffled: Boolean,
    positionMs: Long,
    durationMs: Long,
    showLyrics: Boolean,
    lyrics: List<MeeTuneLyricLine>,
    activeLyricIndex: Int,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val fadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = MeeTubeTokens.SpaceLg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onCollapse) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = if (showLyrics) "Lyrics" else "Now playing",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleLyrics) {
                Icon(
                    imageVector = Icons.Rounded.Lyrics,
                    contentDescription = "Lyrics",
                    tint = if (showLyrics) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        AnimatedContent(
            targetState = showLyrics,
            transitionSpec = { fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec) },
            label = "nowPlayingBody",
            modifier = Modifier.weight(1f),
        ) { lyricsMode ->
            if (lyricsMode) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(lyrics, key = { idx, line -> "${line.timeMs}_$idx" }) { idx, line ->
                        val active = idx == activeLyricIndex
                        Text(
                            text = line.text,
                            style = if (active) MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            else MaterialTheme.typography.titleMedium,
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSeekTo(line.timeMs) },
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                        tonalElevation = 8.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .aspectRatio(1f),
                    ) {
                        ExpressiveImage(
                            url = track.artworkUrl,
                            contentDescription = track.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        // Title / Artist / Like
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Material 3 Expressive wavy progress indicator + seek slider
        if (isPlaying) {
            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Slider(
            value = progress,
            onValueChange = { frac -> onSeekTo((frac * safeDuration).toLong()) },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Transport controls with expressive shape morph on Play/Pause
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Rounded.SkipPrevious, "Previous", modifier = Modifier.size(34.dp))
            }
            Surface(
                shape = RoundedCornerShape(if (isPlaying) 24.dp else 40.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(if (isPlaying) 24.dp else 40.dp))
                    .clickable(onClick = onTogglePlayPause),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
            IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                Icon(Icons.Rounded.SkipNext, "Next", modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onOpenQueue) {
                Icon(Icons.AutoMirrored.Rounded.QueueMusic, "Queue", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceLg))
    }
}
