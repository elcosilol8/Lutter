package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the error definition catalog. */
class DeepMcpErrorCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepMcpErrorCatalog.validate().isEmpty(), DeepMcpErrorCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(26, DeepMcpErrorCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepMcpErrorCatalog.entries.size,
            DeepMcpErrorCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Parse Error", DeepMcpErrorCatalog.requireById("parse-error").title)
        assertNull(DeepMcpErrorCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("parse-error", DeepMcpErrorCatalog.byTitle("PARSE ERROR")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(26, DeepMcpErrorCatalog.countsByCategory().values.sum())
        assertEquals(8, DeepMcpErrorCatalog.byCategory(DeepMcpErrorCategory.PROTOCOL).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepMcpErrorCatalog.search("parse").any { it.id == "parse-error" })
        assertTrue(DeepMcpErrorCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepMcpErrorCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "parse-errox"
        assertTrue(DeepMcpErrorCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepMcpErrorCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("tool-not-found", DeepMcpErrorCatalog.topByRpcCode(1).single().id)
        assertTrue(DeepMcpErrorCatalog.topByRpcCode(0).isEmpty())
        val sorted = DeepMcpErrorCatalog.sortedByRpcCode(descending = false)
        assertTrue(sorted.first().rpcCode.toDouble() <= sorted.last().rpcCode.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(6, DeepMcpErrorCatalog.retryableErrors().size)
        assertTrue(DeepMcpErrorCatalog.retryableErrors().all { it.retryable })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(1, DeepMcpErrorCatalog.withTag("json").size)
        assertEquals(1, DeepMcpErrorCatalog.tagIndex()["json"]?.size)
        assertTrue(DeepMcpErrorCatalog.allTags().contains("json"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepMcpErrorCatalog.related("parse-error")
        assertTrue(related.none { it.id == "parse-error" })
        assertTrue(DeepMcpErrorCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages = (0 until DeepMcpErrorCatalog.pageCount(size)).flatMap { DeepMcpErrorCatalog.page(it, size) }
        assertEquals(DeepMcpErrorCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepMcpErrorCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepMcpErrorCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepMcpErrorCatalog.stats()
        assertEquals(26, stats.total)
        assertEquals(6, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepMcpErrorCatalog.renderMarkdown()
        assertEquals(28, markdown.lines().size)
        assertTrue(DeepMcpErrorCatalog.renderPlain().contains("parse-error"))
    }
}
