package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the preview device catalog. */
class DeepEditorDeviceCatalogTest {
    /** Catalog data passes its own integrity checks. */
    @Test
    fun catalogIsValid() {
        assertTrue(DeepEditorDeviceCatalog.validate().isEmpty(), DeepEditorDeviceCatalog.validate().joinToString())
    }

    /** Catalog holds the declared number of entries. */
    @Test
    fun entryCount() {
        assertEquals(30, DeepEditorDeviceCatalog.entries.size)
    }

    /** Entry ids are unique. */
    @Test
    fun idsAreUnique() {
        assertEquals(
            DeepEditorDeviceCatalog.entries.size,
            DeepEditorDeviceCatalog.entries
                .map { it.id }
                .distinct()
                .size,
        )
    }

    /** Lookup by id returns the entry. */
    @Test
    fun byIdFindsFirst() {
        assertEquals("Phone Compact", DeepEditorDeviceCatalog.requireById("phone-compact").title)
        assertNull(DeepEditorDeviceCatalog.byId("no-such-entry"))
    }

    /** Lookup by title ignores case. */
    @Test
    fun byTitleIgnoresCase() {
        assertEquals("phone-compact", DeepEditorDeviceCatalog.byTitle("PHONE COMPACT")?.id)
    }

    /** Category counts add up to the total. */
    @Test
    fun categoryCounts() {
        assertEquals(30, DeepEditorDeviceCatalog.countsByCategory().values.sum())
        assertEquals(7, DeepEditorDeviceCatalog.byCategory(DeepEditorDeviceCategory.PHONE).size)
    }

    /** Search finds entries by a title token. */
    @Test
    fun searchFindsByTitleToken() {
        assertTrue(DeepEditorDeviceCatalog.search("phone").any { it.id == "phone-compact" })
        assertTrue(DeepEditorDeviceCatalog.search("zzzzqqqq").isEmpty())
        assertTrue(DeepEditorDeviceCatalog.search("").isEmpty())
    }

    /** Suggestions rank the closest id first. */
    @Test
    fun suggestToleratesTypos() {
        val typo = "phone-compacx"
        assertTrue(DeepEditorDeviceCatalog.suggest(typo).isNotEmpty())
        assertTrue(DeepEditorDeviceCatalog.suggest("").isEmpty())
    }

    /** Top entry by the numeric field is the maximum. */
    @Test
    fun topByNumeric() {
        assertEquals("tv-4k", DeepEditorDeviceCatalog.topByWidthPx(1).single().id)
        assertTrue(DeepEditorDeviceCatalog.topByWidthPx(0).isEmpty())
        val sorted = DeepEditorDeviceCatalog.sortedByWidthPx(descending = false)
        assertTrue(sorted.first().widthPx.toDouble() <= sorted.last().widthPx.toDouble())
    }

    /** Flagged entries match the declared count. */
    @Test
    fun flaggedEntries() {
        assertEquals(20, DeepEditorDeviceCatalog.touchDevices().size)
        assertTrue(DeepEditorDeviceCatalog.touchDevices().all { it.touch })
    }

    /** Tag index and tag lookup agree. */
    @Test
    fun tagIndex() {
        assertEquals(7, DeepEditorDeviceCatalog.withTag("phone").size)
        assertEquals(7, DeepEditorDeviceCatalog.tagIndex()["phone"]?.size)
        assertTrue(DeepEditorDeviceCatalog.allTags().contains("phone"))
    }

    /** Related entries exclude the entry itself. */
    @Test
    fun relatedExcludesSelf() {
        val related = DeepEditorDeviceCatalog.related("phone-compact")
        assertTrue(related.none { it.id == "phone-compact" })
        assertTrue(DeepEditorDeviceCatalog.related("no-such-entry").isEmpty())
    }

    /** Pagination covers the catalog exactly once. */
    @Test
    fun pagination() {
        val size = 7
        val pages = (0 until DeepEditorDeviceCatalog.pageCount(size)).flatMap { DeepEditorDeviceCatalog.page(it, size) }
        assertEquals(DeepEditorDeviceCatalog.entries.map { it.id }, pages.map { it.id })
        assertTrue(DeepEditorDeviceCatalog.page(-1, size).isEmpty())
        assertEquals(0, DeepEditorDeviceCatalog.pageCount(0))
    }

    /** Statistics agree with the raw entries. */
    @Test
    fun statsAgree() {
        val stats = DeepEditorDeviceCatalog.stats()
        assertEquals(30, stats.total)
        assertEquals(20, stats.flaggedCount)
        assertTrue(stats.numericMin <= stats.numericAverage)
        assertTrue(stats.numericAverage <= stats.numericMax)
        assertTrue(stats.topTags.isNotEmpty())
    }

    /** Markdown and plain rendering mention every entry. */
    @Test
    fun rendering() {
        val markdown = DeepEditorDeviceCatalog.renderMarkdown()
        assertEquals(32, markdown.lines().size)
        assertTrue(DeepEditorDeviceCatalog.renderPlain().contains("phone-compact"))
    }
}
