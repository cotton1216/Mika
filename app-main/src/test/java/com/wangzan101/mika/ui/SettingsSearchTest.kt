package com.wangzan101.mika.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {
    private fun item(id: String, title: String, path: String = "") =
        SettingsSearchItem(SettingsSearchEntry(id, SettingsDestination.Models, 0), title, path)

    private val sample = listOf(
        item("tasks", "Scheduled tasks", "Common"),
        item("work", "Task running", "Common"),
        item("sandbox", "Files & computing environment", "Advanced › Runtime"),
        item("files", "Files", "Common"),
    )

    private fun ids(query: String, items: List<SettingsSearchItem> = sample) =
        SettingsSearch.search(items, query).map { it.item.entry.id }

    @Test fun multiWordMatchingAndRanking() {
        assertTrue(ids(" ").isEmpty())
        assertEquals(listOf("sandbox"), ids("files runtime"))
        assertTrue(ids("files missing").isEmpty())
        assertEquals(listOf("files", "sandbox"), ids("FILES"))
        assertEquals(listOf("work", "tasks"), ids("task"))
    }

    @Test fun accentsAndHighlightRanges() {
        assertEquals(listOf("vi"), ids("ngon ngu", listOf(item("vi", "Ngôn ngữ"))))
        val hit = SettingsSearch.search(sample, "comp run").single()
        assertEquals(listOf(8..11), hit.titleMatches)
        assertEquals(listOf(11..13), hit.pathMatches)
        assertEquals(listOf(6..15), SettingsSearch.search(listOf(item("a", "Saved checklists")), "check checklists").single().titleMatches)
        assertEquals("Ngôn ngữ".length, SettingsSearch.fold("Ngôn ngữ").length)
    }

    @Test fun indexCoversOnlyReachablePagesAndHonorsVisibility() {
        val entries = SettingsSearchIndex.entries
        assertEquals(entries.size, entries.map { it.id }.distinct().size)
        val indexed = entries.mapNotNull { (it.destination as? SettingsDestination.Page)?.page }.toSet()
        assertEquals(SettingsPage.entries.toSet(), indexed + SettingsSearchIndex.unindexedPages)
        assertTrue((indexed intersect SettingsSearchIndex.unindexedPages).isEmpty())
        val default = SettingsSearchIndex.available(emptySet()).map { it.id }.toSet()
        assertTrue(listOf("models", "calls", "auto_archive", "computer_access", "about").all { it in default })
        assertTrue(listOf("memory", "proxy", "web_search", "sandbox", "mcp_servers", "root", "recovery", "self_check", "developer", "run_stats").none { it in default })
        for (requirement in SettingsRequirement.entries) {
            val available = SettingsSearchIndex.available(setOf(requirement))
            assertEquals(entries.filter { it.requires == null || it.requires == requirement }, available)
        }
        assertFalse(entries.any { it.id in setOf("plans", "files", "pause", "backup") })
    }

    @Test fun resolvesLocalizedTitleAndPath() {
        val resolved = SettingsSearchIndex.resolve(SettingsSearchIndex.entries) { "resource:$it" }
        assertTrue(resolved.all { it.title.startsWith("resource:") })
        assertTrue(resolved.single { it.entry.id == "self_check" }.path.contains(" › "))
    }
}
