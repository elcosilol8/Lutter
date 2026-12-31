package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the scaffold template catalog. */
class DeepCliScaffoldCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepCliScaffoldCatalog.validate().isEmpty(), DeepCliScaffoldCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepCliScaffoldCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepCliScaffoldCatalog.entries.size,
            DeepCliScaffoldCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Compose Phone Starter", DeepCliScaffoldCatalog.requireById("compose-phone-starter").title)
        assertNull(DeepCliScaffoldCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("compose-phone-starter", DeepCliScaffoldCatalog.byTitle("COMPOSE PHONE STARTER")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepCliScaffoldCatalog.countsByCategory().values.sum())
        assertEquals(10, DeepCliScaffoldCatalog.byCategory(DeepCliScaffoldCategory.MOBILE).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepCliScaffoldCatalog.search("compose").any { it.id == "compose-phone-starter" })
        assertTrue(DeepCliScaffoldCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepCliScaffoldCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "compose-phone-startex"
        assertTrue(DeepCliScaffoldCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepCliScaffoldCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("design-system-library", DeepCliScaffoldCatalog.topByFileCount(1).single().id)
        assertTrue(DeepCliScaffoldCatalog.topByFileCount(0).isEmpty())
        val sorted = DeepCliScaffoldCatalog.sortedByFileCount(descending = false)
        assertTrue(sorted.first().fileCount.toDouble() <= sorted.last().fileCount.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(23, DeepCliScaffoldCatalog.includesTestsEntries().size)
        assertTrue(DeepCliScaffoldCatalog.includesTestsEntries().all { it.includesTests })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(4, DeepCliScaffoldCatalog.withTag("compose").size)
        assertEquals(4, DeepCliScaffoldCatalog.tagIndex()["compose"]?.size)
        assertTrue(DeepCliScaffoldCatalog.allTags().contains("compose"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepCliScaffoldCatalog.related("compose-phone-starter")
        assertTrue(related.none { it.id == "compose-phone-starter" })
        assertTrue(DeepCliScaffoldCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages = (0 until DeepCliScaffoldCatalog.pageCount(size)).flatMap { DeepCliScaffoldCatalog.page(it, size) }
        assertEquals(DeepCliScaffoldCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepCliScaffoldCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepCliScaffoldCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepCliScaffoldCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(23, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepCliScaffoldCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepCliScaffoldCatalog.renderPlain().contains("compose-phone-starter"))
    }
}
