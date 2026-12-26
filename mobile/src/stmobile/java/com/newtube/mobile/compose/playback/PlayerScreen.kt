package com.newtube.mobile.compose.playback

import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveVideoRow
import com.newtube.mobile.compose.theme.LocalMeeTubeColors
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
data class PlayerUiState(
    val title: String = "",
    val channelName: String = "",
    val channelAvatarUrl: String? = null,
    val metaLine: String = "",
    val subscriberCount: String? = null,
    val isSubscribed: Boolean = false,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val likeCount: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isFullscreen: Boolean = false,
    val isLive: Boolean = false,
    val controlsVisible: Boolean = true,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val qualityLabel: String = "Auto",
    val speedLabel: String = "1x",
    val captionsEnabled: Boolean = false,
    val suggestions: List<Video> = emptyList(),
)

/**
 * Pure Material 3 Expressive watch screen wrapping MeeTube's existing Media3 PlayerView
 * via AndroidView so VideoRenderer.AUTO (including the OMX.qcom persistent TextureView fix)
 * and every quality/codec fix stay 100% intact.
 */
@Composable
fun PlayerScreen(
    state: PlayerUiState,
    playerViewFactory: () -> View,
    onToggleControls: () -> Unit,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenQuality: () -> Unit,
    onOpenSpeed: () -> Unit,
    onToggleCaptions: () -> Unit,
    onOpenMore: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit,
    onOpenComments: () -> Unit,
    onChannelClick: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onSuggestionClick: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalMeeTubeColors.current
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (state.isFullscreen) Color.Black else MaterialTheme.colorScheme.background)
            .then(
                if (state.isFullscreen) Modifier
                else Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ),
    ) {
        // Video Surface container — untouched Media3 PlayerView / VideoRenderer.AUTO
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (state.isFullscreen) Modifier.fillMaxSize() else Modifier.aspectRatio(16f / 9f))
                .background(Color.Black)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onToggleControls,
                ),
        ) {
            AndroidView(
                factory = { playerViewFactory() },
                modifier = Modifier.fillMaxSize(),
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = state.controlsVisible,
                enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(extended.scrimSoft),
                ) {
                    // Top overlay bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Minimize",
                                tint = Color.White,
                            )
                        }
                        if (state.isFullscreen) {
                            Text(
                                text = state.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        IconButton(onClick = onToggleCaptions) {
                            Icon(
                                imageVector = Icons.Rounded.ClosedCaption,
                                contentDescription = "Captions",
                                tint = if (state.captionsEnabled) MaterialTheme.colorScheme.primary else Color.White,
                            )
                        }
                        IconButton(onClick = onOpenQuality) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = "Quality",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = onOpenMore) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More",
                                tint = Color.White,
                            )
                        }
                    }

                    // Center expressive transport controls
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        IconButton(onClick = onPrevious, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        IconButton(onClick = onSeekBack, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Replay10, "Back 10s", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(if (state.isPlaying) 20.dp else 32.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(if (state.isPlaying) 20.dp else 32.dp))
                                .clickable(onClick = onTogglePlayPause),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                        IconButton(onClick = onSeekForward, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Forward10, "Forward 10s", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }

                    // Bottom seek bar + pills + fullscreen toggle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        val safeDuration = state.durationMs.coerceAtLeast(1L)
                        Slider(
                            value = (state.positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { frac -> onSeekTo((frac * safeDuration).toLong()) },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (state.isLive) "LIVE"
                                else "${formatTime(state.positionMs)} / ${formatTime(state.durationMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.isLive) extended.liveBadge else Color.White,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            OverlayPill(label = state.qualityLabel, onClick = onOpenQuality)
                            Spacer(modifier = Modifier.width(6.dp))
                            OverlayPill(label = state.speedLabel, onClick = onOpenSpeed)
                            IconButton(onClick = onToggleFullscreen, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (state.isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable watch page details below the player
        if (!state.isFullscreen) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item(key = "player_title_meta") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 12.dp),
                    ) {
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (state.metaLine.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.metaLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item(key = "player_channel_bar") {
                    Surface(
                        shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MeeTubeTokens.SpaceMd),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onChannelClick)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExpressiveImage(
                                url = state.channelAvatarUrl,
                                contentDescription = state.channelName,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.channelName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!state.subscriberCount.isNullOrBlank()) {
                                    Text(
                                        text = state.subscriberCount,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (state.isSubscribed) {
                                FilledTonalButton(
                                    onClick = onToggleSubscribe,
                                    shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                                ) {
                                    Text("Subscribed")
                                }
                            } else {
                                Button(
                                    onClick = onToggleSubscribe,
                                    shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                                ) {
                                    Text("Subscribe")
                                }
                            }
                        }
                    }
                }

                item(key = "player_actions_strip") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = MeeTubeTokens.SpaceMd, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            ActionPill(
                                icon = Icons.Rounded.ThumbUp,
                                label = state.likeCount ?: "Like",
                                active = state.isLiked,
                                onClick = onLike,
                            )
                        }
                        item {
                            ActionPill(
                                icon = Icons.Rounded.ThumbDown,
                                label = "Dislike",
                                active = state.isDisliked,
                                onClick = onDislike,
                            )
                        }
                        item { ActionPill(Icons.Rounded.Share, "Share", false, onShare) }
                        item { ActionPill(Icons.Rounded.Download, "Download", false, onDownload) }
                        item { ActionPill(Icons.AutoMirrored.Rounded.Comment, "Comments", false, onOpenComments) }
                        item { ActionPill(Icons.Rounded.HighQuality, state.qualityLabel, false, onOpenQuality) }
                        item { ActionPill(Icons.Rounded.Speed, state.speedLabel, false, onOpenSpeed) }
                    }
                }

                if (state.suggestions.isNotEmpty()) {
                    item(key = "player_up_next_header") {
                        Text(
                            text = "Up next",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 6.dp),
                        )
                    }
                    itemsIndexed(
                        items = state.suggestions,
                        key = { idx, video -> "${video.videoId ?: idx}_$idx" },
                    ) { _, video ->
                        ExpressiveVideoRow(
                            video = video,
                            onClick = { onSuggestionClick(video) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayPill(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
        color = Color.Black.copy(alpha = 0.55f),
        modifier = Modifier
            .clip(RoundedCornerShape(MeeTubeTokens.RadiusPill))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
        color = if (active) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .clip(RoundedCornerShape(MeeTubeTokens.RadiusPill))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%d:%02d", m, s)
}
