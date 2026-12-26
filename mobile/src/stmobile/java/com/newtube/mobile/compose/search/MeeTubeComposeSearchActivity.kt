package com.newtube.mobile.compose.search

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video
import com.liskovsoft.smartyoutubetv2.common.app.models.data.VideoGroup
import com.liskovsoft.smartyoutubetv2.common.app.models.search.MediaServiceSearchTagProvider
import com.liskovsoft.smartyoutubetv2.common.app.models.search.vineyard.Tag
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter
import com.liskovsoft.smartyoutubetv2.common.app.views.SearchView
import com.newtube.mobile.compose.theme.MeeTubeTheme
import com.newtube.mobile.ui.common.MobileActivity

/**
 * Live Material 3 Expressive Compose Search Activity wired directly to SearchPresenter.
 */
class MeeTubeComposeSearchActivity : MobileActivity(), SearchView {

    private lateinit var searchPresenter: SearchPresenter
    private var tagsProvider: MediaServiceSearchTagProvider? = null
    private val results = mutableListOf<Video>()
    private val uiState = mutableStateOf(SearchUiState())

    private val voiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { res ->
        val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()?.takeIf { it.isNotBlank() }
        if (spoken != null) {
            submitQuery(spoken)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        searchPresenter = SearchPresenter.instance(this)
        searchPresenter.setView(this)
        searchPresenter.onViewInitialized()

        setContent {
            MeeTubeTheme {
                SearchScreen(
                    state = uiState.value,
                    onQueryChange = { q -> onQueryChanged(q) },
                    onSubmitQuery = { q -> submitQuery(q) },
                    onClearQuery = { onQueryChanged("") },
                    onVoiceSearch = { startVoiceRecognition() },
                    onSelectFilter = { },
                    onVideoClick = { video -> searchPresenter.onVideoItemClicked(video) },
                    onVideoMenuClick = { video -> searchPresenter.onVideoItemLongClicked(video) },
                    onBack = { finish() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        searchPresenter.setView(this)
        searchPresenter.onViewResumed()
    }

    private fun onQueryChanged(query: String) {
        uiState.value = uiState.value.copy(
            query = query,
            showingSuggestions = true,
        )
        tagsProvider?.search(query) { tags ->
            runOnUiThread {
                val labels = tags.mapNotNull { it.tag?.takeIf { s -> s.isNotBlank() } }
                uiState.value = uiState.value.copy(suggestions = labels)
            }
        }
    }

    private fun submitQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        results.clear()
        uiState.value = uiState.value.copy(
            query = trimmed,
            showingSuggestions = false,
            isLoading = true,
            results = emptyList(),
        )
        searchPresenter.onSearch(trimmed)
    }

    override fun updateSearch(group: VideoGroup?) {
        group ?: return
        when (group.action) {
            VideoGroup.ACTION_REPLACE, VideoGroup.ACTION_SYNC -> {
                results.clear()
                group.videos?.let { results.addAll(it) }
            }
            VideoGroup.ACTION_REMOVE -> {
                group.videos?.let { results.removeAll(it.toSet()) }
            }
            else -> {
                group.videos?.let { results.addAll(it) }
            }
        }
        uiState.value = uiState.value.copy(
            results = results.toList(),
            showingSuggestions = false,
            isLoading = false,
        )
    }

    override fun clearSearch() {
        results.clear()
        uiState.value = uiState.value.copy(
            results = emptyList(),
            showingSuggestions = true,
            isLoading = false,
        )
    }

    override fun clearSearchTags() {
        uiState.value = uiState.value.copy(suggestions = emptyList())
    }

    override fun removeSearchTag(tag: Tag?) {
        val label = tag?.tag ?: return
        uiState.value = uiState.value.copy(
            suggestions = uiState.value.suggestions.filterNot { it == label },
        )
    }

    override fun setTagsProvider(provider: MediaServiceSearchTagProvider?) {
        tagsProvider = provider
        if (uiState.value.query.isBlank()) {
            provider?.search("") { tags ->
                runOnUiThread {
                    val labels = tags.mapNotNull { it.tag?.takeIf { s -> s.isNotBlank() } }
                    uiState.value = uiState.value.copy(suggestions = labels)
                }
            }
        }
    }

    override fun showProgressBar(show: Boolean) {
        uiState.value = uiState.value.copy(isLoading = show)
    }

    override fun startSearch(searchText: String?) {
        val text = searchText?.trim().orEmpty()
        if (text.isNotEmpty()) {
            submitQuery(text)
        } else {
            onQueryChanged("")
        }
    }

    override fun getSearchText(): String = uiState.value.query

    override fun startVoiceRecognition() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            }
            voiceLauncher.launch(intent)
        } catch (_: Throwable) {
        }
    }

    override fun finishReally() {
        finish()
    }
}
