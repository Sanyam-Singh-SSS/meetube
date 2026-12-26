package com.newtube.mobile.compose.settings

import android.content.Context
import com.newtube.mobile.ui.settings.SettingsPages

/**
 * Helper bridge mapping MeeTube's declarative SettingsPages/SettingsRow definitions
 * into immutable Compose SettingsUiState models so every existing preference page
 * stays 100% intact.
 */
object SettingsBridge {
    fun buildPageTitles(): List<Pair<String, String>> = listOf(
        SettingsPages.GENERAL to "General",
        SettingsPages.CUSTOMIZE to "Customization",
        SettingsPages.CUSTOMIZE_THEME to "Theme & Colors",
        SettingsPages.CUSTOMIZE_LISTS to "Lists & Cards",
        SettingsPages.CUSTOMIZE_PLAYER to "Player UI",
        SettingsPages.CUSTOMIZE_BARS to "Bars & Tabs",
        SettingsPages.CUSTOMIZE_NAV to "Navigation",
        SettingsPages.FEEDS to "Feeds",
        SettingsPages.PRIVACY to "History & Privacy",
        SettingsPages.PLAYBACK to "Playback",
        SettingsPages.QUALITY to "Video Quality",
        SettingsPages.AUDIO to "Audio Quality",
        SettingsPages.CAPTIONS to "Captions",
        SettingsPages.SPONSORBLOCK to "SponsorBlock",
        SettingsPages.DEARROW to "DeArrow",
        SettingsPages.DOWNLOADS to "Downloads",
        SettingsPages.NOTIFICATIONS to "Notifications",
        SettingsPages.DISCORD to "Discord",
        SettingsPages.BACKUP to "Backup & Restore",
        SettingsPages.STORAGE to "Storage",
        SettingsPages.BATTERY to "Battery",
        SettingsPages.ADVANCED to "Advanced",
        SettingsPages.ABOUT to "About",
    )

    fun rootUiState(searchQuery: String = ""): SettingsUiState {
        val all = buildPageTitles().map { (id, title) ->
            SettingsItemModel.Link(id = id, title = title)
        }
        val filtered: List<SettingsItemModel> = if (searchQuery.isBlank()) {
            buildList<SettingsItemModel> {
                add(SettingsItemModel.Header("h_app", "App"))
                addAll(all.take(10))
                add(SettingsItemModel.Header("h_video", "Video & Audio"))
                addAll(all.drop(10).take(6))
                add(SettingsItemModel.Header("h_other", "Other"))
                addAll(all.drop(16))
            }
        } else {
            val q = searchQuery.trim().lowercase()
            all.filter { it.title.lowercase().contains(q) }
        }
        return SettingsUiState(
            pageId = SettingsPages.ROOT,
            title = "Settings",
            searchQuery = searchQuery,
            items = filtered,
        )
    }

    @Suppress("UNUSED_PARAMETER")
    fun contextNote(context: Context): String =
        "Material 3 Expressive UI powered by MeeTube's unchanged Media3/SABR backend."
}
