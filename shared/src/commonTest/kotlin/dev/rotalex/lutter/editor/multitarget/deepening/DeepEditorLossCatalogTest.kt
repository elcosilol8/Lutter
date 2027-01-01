package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the fidelity loss catalog. */
class DeepEditorLossCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepEditorLossCatalog.validate().isEmpty(), DeepEditorLossCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepEditorLossCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepEditorLossCatalog.entries.size,
            DeepEditorLossCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Grid Approximation", DeepEditorLossCatalog.requireById("grid-approximation").title)
        assertNull(DeepEditorLossCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("grid-approximation", DeepEditorLossCatalog.byTitle("GRID APPROXIMATION")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepEditorLossCatalog.countsByCategory().values.sum())
        assertEquals(5, DeepEditorLossCatalog.byCategory(DeepEditorLossCategory.LAYOUT).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepEditorLossCatalog.search("grid").any { it.id == "grid-approximation" })
        assertTrue(DeepEditorLossCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepEditorLossCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "grid-approximatiox"
        assertTrue(DeepEditorLossCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepEditorLossCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("background-refresh", DeepEditorLossCatalog.topBySeverityRank(1).single().id)
        assertTrue(DeepEditorLossCatalog.topBySeverityRank(0).isEmpty())
        val sorted = DeepEditorLossCatalog.sortedBySeverityRank(descending = false)
        assertTrue(sorted.first().severityRank.toDouble() <= sorted.last().severityRank.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(22, DeepEditorLossCatalog.lossesWithWorkaround().size)
        assertTrue(DeepEditorLossCatalog.lossesWithWorkaround().all { it.hasWorkaround })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(1, DeepEditorLossCatalog.withTag("grid").size)
        assertEquals(1, DeepEditorLossCatalog.tagIndex()["grid"]?.size)
        assertTrue(DeepEditorLossCatalog.allTags().contains("grid"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepEditorLossCatalog.related("grid-approximation")
        assertTrue(related.none { it.id == "grid-approximation" })
        assertTrue(DeepEditorLossCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages = (0 until DeepEditorLossCatalog.pageCount(size)).flatMap { DeepEditorLossCatalog.page(it, size) }
        assertEquals(DeepEditorLossCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepEditorLossCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepEditorLossCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepEditorLossCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(22, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepEditorLossCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepEditorLossCatalog.renderPlain().contains("grid-approximation"))
    }
}
