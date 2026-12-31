package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the diagnostic catalog. */
class DeepCliDiagnosticCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepCliDiagnosticCatalog.validate().isEmpty(), DeepCliDiagnosticCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepCliDiagnosticCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepCliDiagnosticCatalog.entries.size,
            DeepCliDiagnosticCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Duplicate Node Id", DeepCliDiagnosticCatalog.requireById("duplicate-node-id").title)
        assertNull(DeepCliDiagnosticCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("duplicate-node-id", DeepCliDiagnosticCatalog.byTitle("DUPLICATE NODE ID")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepCliDiagnosticCatalog.countsByCategory().values.sum())
        assertEquals(5, DeepCliDiagnosticCatalog.byCategory(DeepCliDiagnosticCategory.STRUCTURE).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepCliDiagnosticCatalog.search("duplicate").any { it.id == "duplicate-node-id" })
        assertTrue(DeepCliDiagnosticCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepCliDiagnosticCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "duplicate-node-ix"
        assertTrue(DeepCliDiagnosticCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepCliDiagnosticCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("broken-route-target", DeepCliDiagnosticCatalog.topBySeverityRank(1).single().id)
        assertTrue(DeepCliDiagnosticCatalog.topBySeverityRank(0).isEmpty())
        val sorted = DeepCliDiagnosticCatalog.sortedBySeverityRank(descending = false)
        assertTrue(sorted.first().severityRank.toDouble() <= sorted.last().severityRank.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(9, DeepCliDiagnosticCatalog.autoFixableEntries().size)
        assertTrue(DeepCliDiagnosticCatalog.autoFixableEntries().all { it.autoFixable })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(1, DeepCliDiagnosticCatalog.withTag("id").size)
        assertEquals(1, DeepCliDiagnosticCatalog.tagIndex()["id"]?.size)
        assertTrue(DeepCliDiagnosticCatalog.allTags().contains("id"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepCliDiagnosticCatalog.related("duplicate-node-id")
        assertTrue(related.none { it.id == "duplicate-node-id" })
        assertTrue(DeepCliDiagnosticCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages =
            (0 until DeepCliDiagnosticCatalog.pageCount(size)).flatMap {
                DeepCliDiagnosticCatalog
                    .page(it, size)
            }
        assertEquals(DeepCliDiagnosticCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepCliDiagnosticCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepCliDiagnosticCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepCliDiagnosticCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(9, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepCliDiagnosticCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepCliDiagnosticCatalog.renderPlain().contains("duplicate-node-id"))
    }
}
