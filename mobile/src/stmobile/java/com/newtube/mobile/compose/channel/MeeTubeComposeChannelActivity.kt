package com.newtube.mobile.compose.channel

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.liskovsoft.smartyoutubetv2.common.app.models.data.VideoGroup
import com.liskovsoft.smartyoutubetv2.common.app.presenters.ChannelPresenter
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter
import com.liskovsoft.smartyoutubetv2.common.app.views.ChannelView
import com.newtube.mobile.compose.components.ExpressiveChipItem
import com.newtube.mobile.compose.theme.MeeTubeTheme
import com.newtube.mobile.ui.common.MobileActivity

/**
 * Live Material 3 Expressive Compose Channel Activity wired directly to ChannelPresenter.
 */
class MeeTubeComposeChannelActivity : MobileActivity(), ChannelView {

    private lateinit var channelPresenter: ChannelPresenter
    private val videos = mutableListOf<Video>()
    private val uiState = mutableStateOf(ChannelUiState(isLoading = true))

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        channelPresenter = ChannelPresenter.instance(this)
        channelPresenter.setView(this)
        channelPresenter.onViewInitialized()

        setContent {
            MeeTubeTheme {
                ChannelScreen(
                    state = uiState.value,
                    onBack = { finish() },
                    onSearch = { SearchPresenter.instance(this).startSearch(null) },
                    onToggleSubscribe = {
                        uiState.value = uiState.value.copy(isSubscribed = !uiState.value.isSubscribed)
                    },
                    onSelectTab = { chip ->
                        uiState.value = uiState.value.copy(selectedTabId = chip.id)
                    },
                    onVideoClick = { video -> channelPresenter.onVideoItemClicked(video) },
                    onVideoMenuClick = { video -> channelPresenter.onVideoItemLongClicked(video) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        channelPresenter.setView(this)
        channelPresenter.onViewResumed()
    }

    override fun update(videoGroup: VideoGroup?) {
        videoGroup ?: return
        val incoming = videoGroup.videos.orEmpty()
        if (incoming.isNotEmpty() && uiState.value.title.isBlank()) {
            val first = incoming.first()
            uiState.value = uiState.value.copy(
                title = first.author?.takeIf { it.isNotBlank() } ?: videoGroup.title.orEmpty(),
                avatarUrl = first.altCardImageUrl ?: first.cardImageUrl,
                subscriberCount = first.subscriberCount,
                isSubscribed = first.isSubscribed,
            )
        }
        when (videoGroup.action) {
            VideoGroup.ACTION_REPLACE, VideoGroup.ACTION_SYNC -> {
                videos.clear()
                videos.addAll(incoming)
            }
            VideoGroup.ACTION_REMOVE -> {
                videos.removeAll(incoming.toSet())
            }
            else -> {
                videos.addAll(incoming)
            }
        }
        val groupTitle = videoGroup.title?.takeIf { it.isNotBlank() }
        val updatedTabs = if (groupTitle != null && uiState.value.tabs.none { it.id == groupTitle }) {
            uiState.value.tabs + ExpressiveChipItem(groupTitle, groupTitle)
        } else {
            uiState.value.tabs
        }
        uiState.value = uiState.value.copy(
            videos = videos.toList(),
            tabs = updatedTabs,
            selectedTabId = uiState.value.selectedTabId.ifBlank { updatedTabs.firstOrNull()?.id.orEmpty() },
            isLoading = false,
        )
    }

    override fun setPosition(index: Int) {}

    override fun showProgressBar(show: Boolean) {
        uiState.value = uiState.value.copy(isLoading = show)
    }

    override fun clear() {
        videos.clear()
        uiState.value = uiState.value.copy(videos = emptyList(), isLoading = true)
    }
}
