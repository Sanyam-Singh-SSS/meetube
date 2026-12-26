package com.newtube.mobile.compose.playback

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.newtube.mobile.compose.theme.MeeTubeTokens

/**
 * Material 3 Expressive Shorts VerticalPager hosting MeeTube's ShortsPeekPlayer / Media3 view
 * so persistent SurfaceTexture lifecycle stays untouched.
 */
@Composable
fun ShortsScreen(
    shorts: List<Video>,
    initialPage: Int = 0,
    onPageChanged: (Int, Video) -> Unit,
    playerViewFactory: () -> View,
    onLike: (Video) -> Unit,
    onDislike: (Video) -> Unit,
    onComments: (Video) -> Unit,
    onShare: (Video) -> Unit,
    onChannelClick: (Video) -> Unit,
    onSubscribe: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (shorts.isEmpty()) return
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, shorts.lastIndex),
        pageCount = { shorts.size },
    )

    LaunchedEffect(pagerState.currentPage, shorts) {
        val current = shorts.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
        onPageChanged(pagerState.currentPage, current)
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) { page ->
        val video = shorts[page]
        Box(modifier = Modifier.fillMaxSize()) {
            if (page == pagerState.currentPage) {
                AndroidView(
                    factory = { playerViewFactory() },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                ExpressiveImage(
                    url = video.cardImageUrl ?: video.bgImageUrl,
                    contentDescription = video.getTitle(),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Right rail action pills
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(end = 12.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ShortsActionPill(Icons.Rounded.ThumbUp, video.likeCount ?: "Like") { onLike(video) }
                ShortsActionPill(Icons.Rounded.ThumbDown, "Dislike") { onDislike(video) }
                ShortsActionPill(Icons.AutoMirrored.Rounded.Comment, "Chat") { onComments(video) }
                ShortsActionPill(Icons.Rounded.Share, "Share") { onShare(video) }
            }

            // Bottom metadata overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.78f)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(start = 16.dp, bottom = 96.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onChannelClick(video) },
                ) {
                    Text(
                        text = video.author.orEmpty(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubscribe(video) },
                        shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                    ) {
                        Text("Subscribe", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = video.getTitle().orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ShortsActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.45f),
            modifier = Modifier.size(46.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
        )
    }
}
