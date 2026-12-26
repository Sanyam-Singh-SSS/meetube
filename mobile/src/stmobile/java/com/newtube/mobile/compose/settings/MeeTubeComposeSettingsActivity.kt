package com.newtube.mobile.compose.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.newtube.mobile.compose.theme.MeeTubeTheme
import com.newtube.mobile.ui.common.MobileActivity
import com.newtube.mobile.ui.settings.MobileSettingsActivity
import com.newtube.mobile.ui.settings.SettingsComposeBridge
import com.newtube.mobile.ui.settings.SettingsPages
import com.newtube.mobile.ui.settings.SettingsRow

/**
 * Live Material 3 Expressive Compose Settings Activity backed directly by MeeTube's
 * real SettingsPages / SettingsRow preference definitions via SettingsComposeBridge.
 */
class MeeTubeComposeSettingsActivity : MobileActivity() {

    private val backStack = mutableListOf(SettingsPages.ROOT)
    private var currentRowMap = emptyMap<String, SettingsComposeBridge.RowData>()
    private val uiState = mutableStateOf(SettingsUiState())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val initialPage = intent?.getStringExtra(EXTRA_PAGE)
        if (!initialPage.isNullOrBlank() && initialPage != SettingsPages.ROOT) {
            backStack.add(initialPage)
        }
        reloadPage()

        setContent {
            MeeTubeTheme {
                SettingsScreen(
                    state = uiState.value,
                    onBack = { navigateBack() },
                    onSearchQueryChange = { q ->
                        uiState.value = uiState.value.copy(searchQuery = q)
                        reloadPage(q)
                    },
                    onLinkClick = { link ->
                        val row = currentRowMap[link.id]
                        val target = row?.targetPage
                        if (!target.isNullOrBlank()) {
                            backStack.add(target)
                            reloadPage()
                        } else {
                            // Fall back to legacy SettingsActivity for complex custom action sheets
                            startActivity(Intent(this, MobileSettingsActivity::class.java))
                        }
                    },
                    onToggleChange = { toggle, checked ->
                        val row = currentRowMap[toggle.id] ?: return@SettingsScreen
                        SettingsComposeBridge.applyToggle(row, checked)
                        reloadPage(uiState.value.searchQuery)
                    },
                    onChoiceClick = { choice ->
                        uiState.value = uiState.value.copy(activeChoiceDialog = choice)
                    },
                    onChoiceSelect = { choice, opt ->
                        val row = currentRowMap[choice.id] ?: return@SettingsScreen
                        val rawOpt = row.options.firstOrNull { it.id == opt.id } ?: return@SettingsScreen
                        SettingsComposeBridge.applyChoice(row, rawOpt)
                        reloadPage(uiState.value.searchQuery)
                    },
                    onDismissChoice = {
                        uiState.value = uiState.value.copy(activeChoiceDialog = null)
                    },
                )
            }
        }
    }

    private fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            reloadPage()
        } else {
            finish()
        }
    }

    private fun reloadPage(searchQuery: String = "") {
        val pageId = backStack.last()
        val page = SettingsComposeBridge.buildPage(this, pageId)
        val map = mutableMapOf<String, SettingsComposeBridge.RowData>()
        val models = page.rows.mapNotNull { row ->
            map[row.id] = row
            when (row.kind) {
                SettingsRow.KIND_HEADER -> SettingsItemModel.Header(row.id, row.title)
                SettingsRow.KIND_NOTE -> SettingsItemModel.Note(row.id, row.title.ifBlank { row.summary.orEmpty() })
                SettingsRow.KIND_SWITCH -> SettingsItemModel.Toggle(
                    id = row.id,
                    title = row.title,
                    summary = row.summary,
                    checked = row.checked,
                    enabled = row.enabled,
                )
                SettingsRow.KIND_CHOICE -> SettingsItemModel.Choice(
                    id = row.id,
                    title = row.title,
                    currentLabel = row.currentLabel,
                    options = row.options.map { opt ->
                        ChoiceOption(
                            id = opt.id,
                            label = opt.label,
                            description = opt.description,
                            selected = opt.selected,
                        )
                    },
                    enabled = row.enabled,
                )
                SettingsRow.KIND_LINK -> SettingsItemModel.Link(
                    id = row.id,
                    title = row.title,
                    summary = row.summary,
                    destructive = row.destructive,
                    enabled = row.enabled,
                )
                else -> null
            }
        }
        val filtered = if (pageId == SettingsPages.ROOT && searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            models.filter { item ->
                when (item) {
                    is SettingsItemModel.Link -> item.title.lowercase().contains(q) || item.summary?.lowercase()?.contains(q) == true
                    is SettingsItemModel.Toggle -> item.title.lowercase().contains(q)
                    is SettingsItemModel.Choice -> item.title.lowercase().contains(q)
                    else -> false
                }
            }
        } else {
            models
        }
        currentRowMap = map
        uiState.value = SettingsUiState(
            pageId = pageId,
            title = page.title,
            searchQuery = searchQuery,
            items = filtered,
        )
    }

    companion object {
        const val EXTRA_PAGE = "compose_settings_page"
    }
}
