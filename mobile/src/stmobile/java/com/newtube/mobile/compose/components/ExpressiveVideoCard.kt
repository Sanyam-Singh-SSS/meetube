package com.newtube.mobile.compose.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.newtube.mobile.compose.theme.LocalMeeTubeColors
import com.newtube.mobile.compose.theme.MeeTubeTokens

/**
 * Full-width Material 3 Expressive video feed card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveVideoCard(
    video: Video,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onChannelClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val thumbUrl = video.cardImageUrl ?: video.bgImageUrl
    val title = video.getTitle().orEmpty()
    val meta = video.secondTitle?.toString()?.takeIf { it.isNotBlank() }
        ?: listOfNotNull(
            video.author?.takeIf { it.isNotBlank() },
            video.description?.takeIf { it.isNotBlank() },
        ).joinToString(" • ")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MeeTubeTokens.SpaceSm, vertical = 5.dp)
            .clip(RoundedCornerShape(MeeTubeTokens.RadiusLg))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = RoundedCornerShape(MeeTubeTokens.RadiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(MeeTubeTokens.ThumbnailCorner)),
            ) {
                ExpressiveImage(
                    url = thumbUrl,
                    contentDescription = title,
                    modifier = Modifier.matchParentSize(),
                )
                ThumbnailBadges(
                    video = video,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                )
                if (video.percentWatched > 0f) {
                    WatchProgressBar(
                        progress = (video.percentWatched / 100f).coerceIn(0f, 1f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (!video.altCardImageUrl.isNullOrBlank()) {
                    ExpressiveImage(
                        url = video.altCardImageUrl,
                        contentDescription = video.author,
                        modifier = Modifier
                            .size(MeeTubeTokens.AvatarMd)
                            .clip(CircleShape)
                            .then(
                                if (onChannelClick != null) {
                                    Modifier.combinedClickable(onClick = onChannelClick)
                                } else Modifier
                            ),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (meta.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (onMenuClick != null) {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact horizontal video row card (used in List layout, Search results, Up Next, Library).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveVideoRow(
    video: Video,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val thumbUrl = video.cardImageUrl ?: video.bgImageUrl
    val title = video.getTitle().orEmpty()
    val author = video.author.orEmpty()
    val desc = video.secondTitle?.toString()?.takeIf { it.isNotBlank() } ?: video.description.orEmpty()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MeeTubeTokens.SpaceSm, vertical = 4.dp)
            .clip(RoundedCornerShape(MeeTubeTokens.RadiusMd))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(MeeTubeTokens.CompactThumbnailWidth)
                .height(MeeTubeTokens.CompactThumbnailHeight)
                .clip(RoundedCornerShape(MeeTubeTokens.RadiusSm)),
        ) {
            ExpressiveImage(
                url = thumbUrl,
                contentDescription = title,
                modifier = Modifier.matchParentSize(),
            )
            ThumbnailBadges(
                video = video,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
            )
            if (video.percentWatched > 0f) {
                WatchProgressBar(
                    progress = (video.percentWatched / 100f).coerceIn(0f, 1f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (author.isNotBlank()) {
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (desc.isNotBlank()) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onMenuClick != null) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Vertical Shorts tile card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveShortsCard(
    video: Video,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val thumbUrl = video.cardImageUrl ?: video.bgImageUrl
    val title = video.getTitle().orEmpty()
    Box(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(MeeTubeTokens.RadiusMd))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        ExpressiveImage(
            url = thumbUrl,
            contentDescription = title,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(LocalMeeTubeColors.current.scrimSoft)
                .padding(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ThumbnailBadges(
    video: Video,
    modifier: Modifier = Modifier,
) {
    val extended = LocalMeeTubeColors.current
    val badge = video.badge
    val isLive = video.isLive
    val isPlaylist = video.hasPlaylist() && !isLive

    if (isLive) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(MeeTubeTokens.RadiusXs),
            color = extended.liveBadge,
        ) {
            Text(
                text = "LIVE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    } else if (isPlaylist) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(MeeTubeTokens.RadiusXs),
            color = Color(0xCC000000),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
                if (!badge.isNullOrBlank()) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }
    } else if (!badge.isNullOrBlank()) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(MeeTubeTokens.RadiusXs),
            color = Color(0xCC000000),
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun WatchProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val track = LocalMeeTubeColors.current.progressTrack
    Box(
        modifier = modifier
            .height(3.dp)
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(3.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}
