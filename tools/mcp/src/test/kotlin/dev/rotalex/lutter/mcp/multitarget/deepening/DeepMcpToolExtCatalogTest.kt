package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the extended tool catalog. */
class DeepMcpToolExtCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepMcpToolExtCatalog.validate().isEmpty(), DeepMcpToolExtCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepMcpToolExtCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepMcpToolExtCatalog.entries.size,
            DeepMcpToolExtCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Diff Documents", DeepMcpToolExtCatalog.requireById("diff-documents").title)
        assertNull(DeepMcpToolExtCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("diff-documents", DeepMcpToolExtCatalog.byTitle("DIFF DOCUMENTS")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepMcpToolExtCatalog.countsByCategory().values.sum())
        assertEquals(9, DeepMcpToolExtCatalog.byCategory(DeepMcpToolExtCategory.ANALYZE).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepMcpToolExtCatalog.search("diff").any { it.id == "diff-documents" })
        assertTrue(DeepMcpToolExtCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepMcpToolExtCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "diff-documentx"
        assertTrue(DeepMcpToolExtCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepMcpToolExtCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("generate-all-targets", DeepMcpToolExtCatalog.topByCostTokens(1).single().id)
        assertTrue(DeepMcpToolExtCatalog.topByCostTokens(0).isEmpty())
        val sorted = DeepMcpToolExtCatalog.sortedByCostTokens(descending = false)
        assertTrue(sorted.first().costTokens.toDouble() <= sorted.last().costTokens.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(30, DeepMcpToolExtCatalog.readOnlyTools().size)
        assertTrue(DeepMcpToolExtCatalog.readOnlyTools().all { it.readOnly })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(1, DeepMcpToolExtCatalog.withTag("diff").size)
        assertEquals(1, DeepMcpToolExtCatalog.tagIndex()["diff"]?.size)
        assertTrue(DeepMcpToolExtCatalog.allTags().contains("diff"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepMcpToolExtCatalog.related("diff-documents")
        assertTrue(related.none { it.id == "diff-documents" })
        assertTrue(DeepMcpToolExtCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages = (0 until DeepMcpToolExtCatalog.pageCount(size)).flatMap { DeepMcpToolExtCatalog.page(it, size) }
        assertEquals(DeepMcpToolExtCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepMcpToolExtCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepMcpToolExtCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepMcpToolExtCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(30, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepMcpToolExtCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepMcpToolExtCatalog.renderPlain().contains("diff-documents"))
    }
}
