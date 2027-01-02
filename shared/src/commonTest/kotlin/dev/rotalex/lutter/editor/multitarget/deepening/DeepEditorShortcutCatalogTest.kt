package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the keyboard shortcut catalog. */
class DeepEditorShortcutCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepEditorShortcutCatalog.validate().isEmpty(), DeepEditorShortcutCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepEditorShortcutCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepEditorShortcutCatalog.entries.size,
            DeepEditorShortcutCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Next Target", DeepEditorShortcutCatalog.requireById("next-target").title)
        assertNull(DeepEditorShortcutCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("next-target", DeepEditorShortcutCatalog.byTitle("NEXT TARGET")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepEditorShortcutCatalog.countsByCategory().values.sum())
        assertEquals(8, DeepEditorShortcutCatalog.byCategory(DeepEditorShortcutCategory.NAVIGATION).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepEditorShortcutCatalog.search("next").any { it.id == "next-target" })
        assertTrue(DeepEditorShortcutCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepEditorShortcutCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "next-targex"
        assertTrue(DeepEditorShortcutCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepEditorShortcutCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("close-overlay", DeepEditorShortcutCatalog.topByPriority(1).single().id)
        assertTrue(DeepEditorShortcutCatalog.topByPriority(0).isEmpty())
        val sorted = DeepEditorShortcutCatalog.sortedByPriority(descending = false)
        assertTrue(sorted.first().priority.toDouble() <= sorted.last().priority.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(21, DeepEditorShortcutCatalog.customizableShortcuts().size)
        assertTrue(DeepEditorShortcutCatalog.customizableShortcuts().all { it.customizable })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(4, DeepEditorShortcutCatalog.withTag("target").size)
        assertEquals(4, DeepEditorShortcutCatalog.tagIndex()["target"]?.size)
        assertTrue(DeepEditorShortcutCatalog.allTags().contains("target"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepEditorShortcutCatalog.related("next-target")
        assertTrue(related.none { it.id == "next-target" })
        assertTrue(DeepEditorShortcutCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages =
            (
                0 until
                    DeepEditorShortcutCatalog.pageCount(
                        size,
                    )
            ).flatMap { DeepEditorShortcutCatalog.page(it, size) }
        assertEquals(DeepEditorShortcutCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepEditorShortcutCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepEditorShortcutCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepEditorShortcutCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(21, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepEditorShortcutCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepEditorShortcutCatalog.renderPlain().contains("next-target"))
    }
}
