package com.wangzan101.mika.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.EmptyNote
import com.wangzan101.mika.ui.components.GroupCard
import com.wangzan101.mika.ui.components.Hairline
import com.wangzan101.mika.ui.components.RowChevron
import com.wangzan101.mika.ui.components.SearchField
import com.wangzan101.mika.ui.theme.MikaSize
import com.wangzan101.mika.ui.theme.MikaTheme
import com.wangzan101.mika.ui.theme.MikaType
import java.text.Normalizer

internal sealed interface SettingsDestination {
    data class Page(val page: SettingsPage) : SettingsDestination
    data object Models : SettingsDestination
    data object Memory : SettingsDestination
    data object AutoArchive : SettingsDestination
    data object Proxy : SettingsDestination
    data object WebSearch : SettingsDestination
    data object About : SettingsDestination
}

internal enum class SettingsRequirement { Memory, Proxy, WebSearch, Sandbox, McpServers, Root, Recovery, Developer }

internal data class SettingsSearchEntry(
    val id: String,
    val destination: SettingsDestination,
    @StringRes val title: Int,
    val path: List<Int> = emptyList(),
    val requires: SettingsRequirement? = null,
)

internal data class SettingsSearchItem(val entry: SettingsSearchEntry, val title: String, val path: String)
internal data class SettingsSearchHit(val item: SettingsSearchItem, val titleMatches: List<IntRange>, val pathMatches: List<IntRange>)

internal object SettingsSearchIndex {
    private val BASIC = R.string.settings_basic
    private val DATA = R.string.settings_privacy
    private val ADVANCED = R.string.settings_advanced
    private val CONNECTIONS = R.string.settings_connections

    val entries = listOf(
        SettingsSearchEntry("models", SettingsDestination.Models, R.string.settings_model, listOf(BASIC)),
        SettingsSearchEntry("phone_ops", SettingsDestination.Page(SettingsPage.PhoneOps), R.string.settings_phone_ops, listOf(BASIC)),
        SettingsSearchEntry("calls", SettingsDestination.Page(SettingsPage.Calls), R.string.calls_title, listOf(BASIC)),
        SettingsSearchEntry("wechat", SettingsDestination.Page(SettingsPage.Wechat), R.string.wechat_title, listOf(BASIC)),
        SettingsSearchEntry("during_work", SettingsDestination.Page(SettingsPage.DuringWork), R.string.settings_during_work, listOf(BASIC)),
        SettingsSearchEntry("capsule", SettingsDestination.Page(SettingsPage.Capsule), R.string.capsule_settings_title, listOf(BASIC)),
        SettingsSearchEntry("language", SettingsDestination.Page(SettingsPage.Language), R.string.settings_language_appearance, listOf(BASIC)),
        SettingsSearchEntry("notifications", SettingsDestination.Page(SettingsPage.Notifications), R.string.notifications_title, listOf(BASIC)),
        SettingsSearchEntry("memory", SettingsDestination.Memory, R.string.settings_memory_data, listOf(DATA), SettingsRequirement.Memory),
        SettingsSearchEntry("auto_archive", SettingsDestination.AutoArchive, R.string.settings_auto_archive, listOf(DATA)),
        SettingsSearchEntry("recommendations", SettingsDestination.Page(SettingsPage.Recommendations), R.string.recommendations_title, listOf(DATA)),
        SettingsSearchEntry("app_access", SettingsDestination.Page(SettingsPage.AppAccess), R.string.appaccess_title, listOf(DATA)),
        SettingsSearchEntry("advanced", SettingsDestination.Page(SettingsPage.Advanced), ADVANCED, listOf(R.string.settings_other)),
        SettingsSearchEntry("proxy", SettingsDestination.Proxy, R.string.net_proxy, listOf(ADVANCED, CONNECTIONS), SettingsRequirement.Proxy),
        SettingsSearchEntry("web_search", SettingsDestination.WebSearch, R.string.web_search_title, listOf(ADVANCED, CONNECTIONS), SettingsRequirement.WebSearch),
        SettingsSearchEntry("sandbox", SettingsDestination.Page(SettingsPage.Sandbox), R.string.settings_sandbox, listOf(ADVANCED, CONNECTIONS), SettingsRequirement.Sandbox),
        SettingsSearchEntry("computer_access", SettingsDestination.Page(SettingsPage.ComputerAccess), R.string.mcp_title, listOf(ADVANCED, CONNECTIONS)),
        SettingsSearchEntry("mcp_servers", SettingsDestination.Page(SettingsPage.McpServers), R.string.mcp_servers_title, listOf(ADVANCED, CONNECTIONS), SettingsRequirement.McpServers),
        SettingsSearchEntry("root", SettingsDestination.Page(SettingsPage.Root), R.string.phone_root_group, listOf(ADVANCED, CONNECTIONS), SettingsRequirement.Root),
        SettingsSearchEntry("recovery", SettingsDestination.Page(SettingsPage.Recovery), R.string.settings_recovery, listOf(ADVANCED, R.string.settings_maintenance), SettingsRequirement.Recovery),
        SettingsSearchEntry("self_check", SettingsDestination.Page(SettingsPage.SelfCheck), R.string.selfcheck_title, listOf(ADVANCED, R.string.settings_recovery), SettingsRequirement.Recovery),
        SettingsSearchEntry("developer", SettingsDestination.Page(SettingsPage.Developer), R.string.settings_developer, listOf(ADVANCED, R.string.settings_developer_group), SettingsRequirement.Developer),
        SettingsSearchEntry("run_stats", SettingsDestination.Page(SettingsPage.RunStats), R.string.metrics_title, listOf(ADVANCED, R.string.settings_developer), SettingsRequirement.Developer),
        SettingsSearchEntry("about", SettingsDestination.About, R.string.settings_about, listOf(R.string.settings_other)),
    )

    val unindexedPages = setOf(SettingsPage.Home)

    fun available(have: Set<SettingsRequirement>): List<SettingsSearchEntry> =
        entries.filter { it.requires == null || it.requires in have }

    fun resolve(entries: List<SettingsSearchEntry>, text: (Int) -> String): List<SettingsSearchItem> =
        entries.map { SettingsSearchItem(it, text(it.title), it.path.joinToString(" › ") { id -> text(id) }) }
}

internal object SettingsSearch {
    fun search(items: List<SettingsSearchItem>, query: String): List<SettingsSearchHit> {
        val words = fold(query).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return items.mapNotNull { item -> score(item, words) }
            .sortedWith(compareBy<Pair<SettingsSearchHit, Int>> { it.second }.thenBy { it.first.item.title.length })
            .map { it.first }
    }

    private fun score(item: SettingsSearchItem, words: List<String>): Pair<SettingsSearchHit, Int>? {
        val title = fold(item.title)
        val path = fold(item.path)
        var total = 0
        for (word in words) {
            val at = title.indexOf(word)
            total += when {
                at == 0 -> 0
                at > 0 && wordStartIn(title, word) -> 1
                at > 0 -> 2
                path.contains(word) -> 3
                else -> return null
            }
        }
        return SettingsSearchHit(item, ranges(title, words), ranges(path, words)) to total
    }

    private fun wordStartIn(text: String, word: String): Boolean {
        var at = text.indexOf(word)
        while (at >= 0) {
            if (at == 0 || !text[at - 1].isLetterOrDigit()) return true
            at = text.indexOf(word, at + 1)
        }
        return false
    }

    private fun ranges(text: String, words: List<String>): List<IntRange> {
        val found = buildList {
            for (word in words) {
                var at = text.indexOf(word)
                while (at >= 0) {
                    add(at until at + word.length)
                    at = text.indexOf(word, at + 1)
                }
            }
        }.sortedBy { it.first }
        val merged = mutableListOf<IntRange>()
        for (range in found) {
            val last = merged.lastOrNull()
            if (last != null && range.first <= last.last + 1) merged[merged.lastIndex] = last.first..maxOf(last.last, range.last)
            else merged += range
        }
        return merged
    }

    fun fold(text: String): String = buildString(text.length) { for (char in text) append(foldChar(char)) }

    private fun foldChar(char: Char): Char {
        if (char == 'đ' || char == 'Đ') return 'd'
        if (char == 'ı') return 'i'
        val base = Normalizer.normalize(char.toString(), Normalizer.Form.NFD)
        val stripped = if (base.length > 1 && base[0].code < 0x0250 && base.drop(1).all { Character.getType(it) == Character.NON_SPACING_MARK.toInt() }) base[0] else char
        return stripped.lowercaseChar()
    }
}

@Composable
internal fun SettingsSearchBar(query: String, onQuery: (String) -> Unit) {
    SearchField(query, onQuery, stringResource(R.string.settings_search_hint), Modifier.testTag("settings-search-input"),
        onClear = { onQuery("") }, clearTag = "settings-search-clear")
}

@Composable
internal fun SettingsSearchResults(query: String, available: List<SettingsSearchEntry>, onOpen: (SettingsDestination) -> Unit) {
    val resources = LocalContext.current.resources
    val items = SettingsSearchIndex.resolve(available) { resources.getString(it) }
    val hits = SettingsSearch.search(items, query)
    if (hits.isEmpty()) {
        EmptyNote(stringResource(R.string.settings_search_empty), Modifier.testTag("settings-search-empty"))
        return
    }
    val accent = MikaTheme.colors.accent
    GroupCard(Modifier.testTag("settings-search-results")) {
        hits.forEachIndexed { index, hit ->
            if (index > 0) Hairline(16.dp)
            SettingsSearchResultRow(hit, accent) { onOpen(hit.item.entry.destination) }
        }
    }
}

@Composable
private fun SettingsSearchResultRow(hit: SettingsSearchHit, accent: Color, onClick: () -> Unit) {
    val colors = MikaTheme.colors
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = MikaSize.RowMin).padding(horizontal = 16.dp)
            .testTag("settings-search-${hit.item.entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(Modifier.weight(1f).padding(vertical = 11.dp)) {
            Text(highlighted(hit.item.title, hit.titleMatches, accent), style = MikaType.Body, color = colors.ink)
            if (hit.item.path.isNotEmpty()) {
                Text(highlighted(hit.item.path, hit.pathMatches, accent), Modifier.padding(top = 2.dp), style = MikaType.Caption, color = colors.ink3)
            }
        }
        RowChevron()
    }
}

internal fun highlighted(text: String, ranges: List<IntRange>, color: Color): AnnotatedString = buildAnnotatedString {
    append(text)
    val style = SpanStyle(color = color, fontWeight = FontWeight.SemiBold)
    for (range in ranges) addStyle(style, range.first, range.last + 1)
}
