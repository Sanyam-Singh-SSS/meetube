package com.newtube.mobile.compose.browse

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.runtime.mutableStateOf
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup
import com.liskovsoft.smartyoutubetv2.common.app.models.data.BrowseSection
import com.liskovsoft.smartyoutubetv2.common.app.models.data.SettingsGroup
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.liskovsoft.smartyoutubetv2.common.app.models.data.VideoGroup
import com.liskovsoft.smartyoutubetv2.common.app.models.errors.ErrorFragmentData
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter
import com.liskovsoft.smartyoutubetv2.common.app.presenters.YTSignInPresenter
import com.liskovsoft.smartyoutubetv2.common.app.views.BrowseView
import com.liskovsoft.smartyoutubetv2.common.misc.VideoDownloads
import com.newtube.mobile.compose.components.ExpressiveChipItem
import com.newtube.mobile.compose.settings.MeeTubeComposeSettingsActivity
import com.newtube.mobile.compose.theme.MeeTubeTheme
import com.newtube.mobile.ui.common.MobileActivity
import com.newtube.mobile.ui.meetune.MeeTuneActivity
import com.newtube.mobile.ui.notifications.MobileNotificationsActivity

/**
 * Pure Material 3 Expressive Compose Browse activity wired directly to MeeTube's
 * existing BrowsePresenter and MediaServiceCore backend.
 */
class MeeTubeComposeBrowseActivity : MobileActivity(), BrowseView {

    private lateinit var browsePresenter: BrowsePresenter
    private val uiState = mutableStateOf(
        BrowseUiState(
            libraryShortcuts = defaultLibraryShortcuts(),
            chips = defaultHomeChips(),
            selectedChipId = MediaGroup.TYPE_HOME.toString(),
        ),
    )

    private val sections = mutableListOf<BrowseSection>()
    private val sectionVideos = mutableMapOf<Int, MutableList<Video>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        browsePresenter = BrowsePresenter.instance(this)
        browsePresenter.setView(this)
        browsePresenter.onViewInitialized()

        setContent {
            MeeTubeTheme {
                BrowseScreen(
                    state = uiState.value,
                    onSelectTab = { tabId -> selectTab(tabId) },
                    onSelectChip = { chip -> selectChip(chip) },
                    onRefresh = { browsePresenter.refresh() },
                    onLoadMore = {
                        val sectionId = currentBackendSectionId()
                        val list = sectionVideos[sectionId]
                        val last = list?.lastOrNull()
                        if (last != null) {
                            browsePresenter.onScrollEnd(last)
                        }
                    },
                    onVideoClick = { video -> browsePresenter.onVideoItemClicked(video) },
                    onVideoLongClick = { video -> browsePresenter.onVideoItemLongClicked(video) },
                    onVideoMenuClick = { video -> browsePresenter.onVideoItemLongClicked(video) },
                    onSearchClick = { SearchPresenter.instance(this).startSearch(null) },
                    onNotificationsClick = {
                        startActivity(Intent(this, MobileNotificationsActivity::class.java))
                    },
                    onAccountClick = { YTSignInPresenter.instance(this).start() },
                    onSettingsClick = {
                        startActivity(Intent(this, MeeTubeComposeSettingsActivity::class.java))
                    },
                    onOpenMeeTune = {
                        startActivity(Intent(this, MeeTuneActivity::class.java))
                    },
                    onShortcutClick = { shortcut ->
                        if (shortcut.sectionId >= 0) {
                            browsePresenter.selectSection(shortcut.sectionId)
                        }
                    },
                    onMiniPlayerOpen = { },
                    onMiniPlayerTogglePlay = { },
                    onMiniPlayerDismiss = {
                        uiState.value = uiState.value.copy(miniPlayer = MiniPlayerUiState(visible = false))
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        browsePresenter.setView(this)
        browsePresenter.onViewResumed()
    }

    private fun currentBackendSectionId(): Int {
        val tab = uiState.value.selectedTabId
        return if (tab == TAB_LIBRARY) MediaGroup.TYPE_HISTORY else tab
    }

    private fun selectTab(tabId: Int) {
        val videos = sectionVideos[if (tabId == TAB_LIBRARY) MediaGroup.TYPE_HISTORY else tabId].orEmpty()
        uiState.value = uiState.value.copy(
            selectedTabId = tabId,
            videos = videos.toList(),
            chips = if (tabId == TAB_HOME) defaultHomeChips() else emptyList(),
            errorTitle = null,
            errorSubtitle = null,
        )
        if (tabId != TAB_LIBRARY) {
            browsePresenter.selectSection(tabId)
        }
    }

    private fun selectChip(chip: ExpressiveChipItem) {
        val sectionId = chip.id.toIntOrNull() ?: return
        uiState.value = uiState.value.copy(selectedChipId = chip.id, errorTitle = null, errorSubtitle = null)
        browsePresenter.selectSection(sectionId)
    }

    override fun addSection(index: Int, section: BrowseSection?) {
        section ?: return
        val safeIdx = index.coerceIn(0, sections.size)
        sections.removeAll { it.id == section.id }
        sections.add(safeIdx.coerceAtMost(sections.size), section)
    }

    override fun removeSection(category: BrowseSection?) {
        category ?: return
        sections.removeAll { it.id == category.id }
        sectionVideos.remove(category.id)
    }

    override fun removeAllSections() {
        sections.clear()
        sectionVideos.clear()
    }

    override fun selectSection(index: Int, focusOnContent: Boolean) {
        val section = sections.getOrNull(index) ?: return
        val list = sectionVideos[section.id].orEmpty()
        uiState.value = uiState.value.copy(
            selectedTabId = section.id,
            videos = list.toList(),
        )
    }

    override fun updateSection(group: VideoGroup?) {
        group ?: return
        val sectionId = group.section?.id ?: currentBackendSectionId()
        val list = sectionVideos.getOrPut(sectionId) { mutableListOf() }
        when (group.action) {
            VideoGroup.ACTION_REPLACE, VideoGroup.ACTION_SYNC -> {
                list.clear()
                group.videos?.let { list.addAll(it) }
            }
            VideoGroup.ACTION_REMOVE -> {
                group.videos?.let { list.removeAll(it.toSet()) }
            }
            else -> {
                group.videos?.let { list.addAll(it) }
            }
        }
        if (sectionId == currentBackendSectionId() || (uiState.value.selectedTabId == TAB_HOME && sectionId == uiState.value.selectedChipId.toIntOrNull())) {
            uiState.value = uiState.value.copy(
                videos = list.toList(),
                isLoading = false,
                isRefreshing = false,
                errorTitle = null,
                errorSubtitle = null,
            )
        }
    }

    override fun updateSection(group: SettingsGroup?) {
        // Settings are rendered natively by Compose SettingsScreen.
    }

    override fun clearSection(section: BrowseSection?) {
        section ?: return
        sectionVideos[section.id]?.clear()
        if (section.id == currentBackendSectionId()) {
            uiState.value = uiState.value.copy(videos = emptyList())
        }
    }

    override fun selectSectionItem(index: Int) {}
    override fun selectSectionItem(item: Video?) {}

    override fun showError(data: ErrorFragmentData?) {
        uiState.value = uiState.value.copy(
            isLoading = false,
            isRefreshing = false,
            errorTitle = data?.message ?: "Couldn't load feed",
            errorSubtitle = "Check your connection and try again.",
        )
    }

    override fun showProgressBar(show: Boolean) {
        uiState.value = uiState.value.copy(isLoading = show)
    }

    override fun isProgressBarShowing(): Boolean = uiState.value.isLoading
    override fun focusOnContent() {}
    override fun isEmpty(): Boolean = uiState.value.videos.isEmpty()
    override fun updateBadge() {}

    private fun defaultHomeChips(): List<ExpressiveChipItem> = listOf(
        ExpressiveChipItem(MediaGroup.TYPE_HOME.toString(), "All"),
        ExpressiveChipItem(MediaGroup.TYPE_MUSIC.toString(), "Music"),
        ExpressiveChipItem(MediaGroup.TYPE_GAMING.toString(), "Gaming"),
        ExpressiveChipItem(MediaGroup.TYPE_NEWS.toString(), "News"),
        ExpressiveChipItem(MediaGroup.TYPE_SPORTS.toString(), "Sports"),
        ExpressiveChipItem(MediaGroup.TYPE_LIVE.toString(), "Live"),
    )

    private fun defaultLibraryShortcuts(): List<LibraryShortcutItem> = listOf(
        LibraryShortcutItem("history", "History", "Videos you've watched", Icons.Rounded.History, MediaGroup.TYPE_HISTORY),
        LibraryShortcutItem("downloads", "Downloads", "Saved offline videos", Icons.Rounded.Download, VideoDownloads.SECTION_ID),
        LibraryShortcutItem("subs", "Subscriptions", "Channels you follow", Icons.Rounded.Subscriptions, MediaGroup.TYPE_SUBSCRIPTIONS),
        LibraryShortcutItem("playlists", "Playlists", "Your saved lists", Icons.AutoMirrored.Rounded.PlaylistPlay, MediaGroup.TYPE_USER_PLAYLISTS),
        LibraryShortcutItem("watch_later", "Watch later", null, Icons.Rounded.WatchLater, MediaGroup.TYPE_USER_PLAYLISTS),
        LibraryShortcutItem("liked", "Liked videos", null, Icons.Rounded.ThumbUp, MediaGroup.TYPE_USER_PLAYLISTS),
    )
}
