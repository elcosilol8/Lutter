package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for CLI text helpers. */
class DeepCliTextTest {
    /** Slugify normalizes case, spaces and punctuation. */
    @Test
    fun slugify() {
        assertEquals("hello-world-2", DeepCliText.slugify("  Hello, World! 2 "))
        assertEquals("", DeepCliText.slugify("!!!"))
    }

    /** Edit distance matches known values. */
    @Test
    fun levenshtein() {
        assertEquals(3, DeepCliText.levenshtein("kitten", "sitting"))
        assertEquals(0, DeepCliText.levenshtein("same", "same"))
        assertEquals(4, DeepCliText.levenshtein("", "abcd"))
        assertEquals(1.0, DeepCliText.similarity("abc", "abc"))
    }

    /** Case conversions round trip. */
    @Test
    fun caseConversion() {
        assertEquals("home-screen", DeepCliText.camelToKebab("homeScreen"))
        assertEquals("homeScreen", DeepCliText.kebabToCamel("home-screen"))
        assertEquals("Home Screen", DeepCliText.titleCase("home screen"))
    }

    /** Wrapping respects width and indent. */
    @Test
    fun wrapText() {
        val wrapped = DeepCliText.wrapText("one two three four five", 10, "  ")
        assertTrue(wrapped.lines().all { it.length <= 10 })
        assertTrue(wrapped.lines().all { it.startsWith("  ") })
        val split = DeepCliText.wrapText("abcdefghijklmno", 5)
        assertEquals(3, split.lines().size)
    }

    /** Truncation keeps length bounds. */
    @Test
    fun truncation() {
        assertEquals("abc...yz", DeepCliText.truncateMiddle("abcdefghxyz", 8))
        assertEquals("abcde...", DeepCliText.truncateEnd("abcdefghij", 8))
        assertEquals("short", DeepCliText.truncateEnd("short", 10))
        assertEquals("", DeepCliText.truncateMiddle("abc", 0))
    }

    /** ANSI sequences are stripped and measured correctly. */
    @Test
    fun ansiHandling() {
        val colored = DeepCliText.colorize("ok", 32, true)
        assertEquals("ok", DeepCliText.stripAnsi(colored))
        assertEquals(2, DeepCliText.visibleLength(colored))
        assertEquals("ok", DeepCliText.colorize("ok", 32, false))
        assertEquals(5, DeepCliText.visibleLength(DeepCliText.padVisible(colored, 5)))
    }

    /** Human readable quantities format as expected. */
    @Test
    fun humanQuantities() {
        assertEquals("512 B", DeepCliText.humanBytes(512))
        assertEquals("1 KB", DeepCliText.humanBytes(1024))
        assertEquals("1.5 MB", DeepCliText.humanBytes(1572864))
        assertEquals("250 ms", DeepCliText.humanDurationMs(250))
        assertEquals("1h 2m 3s", DeepCliText.humanDurationMs(3723000))
    }

    /** Counts and percents format compactly. */
    @Test
    fun countsAndPercents() {
        assertEquals("1 file", DeepCliText.pluralize(1, "file"))
        assertEquals("3 files", DeepCliText.pluralize(3, "file"))
        assertEquals("25.0%", DeepCliText.percentLabel(1, 4))
        assertEquals("0.0%", DeepCliText.percentLabel(1, 0))
        assertEquals("1.2k", DeepCliText.formatCount(1200))
        assertEquals("999", DeepCliText.formatCount(999))
    }

    /** Tables align columns and right align numbers. */
    @Test
    fun tableRendering() {
        val table =
            DeepCliText.table(
                listOf("Name", "Count"),
                listOf(listOf("alpha", "3"), listOf("b", "120")),
                listOf(false, true),
            )
        assertEquals(4, table.lines().size)
        assertTrue(table.lines()[2].endsWith("  3"))
        assertTrue(table.lines()[3].endsWith("120"))
    }

    /** Key values align and bullets indent. */
    @Test
    fun keyValuesAndBullets() {
        val pairs = DeepCliText.keyValues(listOf("a" to "1", "long" to "2"))
        assertTrue(pairs.lines()[0].startsWith("a   :"))
        assertEquals("  - x\n  - y", DeepCliText.bulletList(listOf("x", "y")))
    }

    /** Tree lines mark branches by depth. */
    @Test
    fun treeRendering() {
        val tree =
            DeepCliText.treeLines(
                listOf(0 to "root", 1 to "a", 1 to "b", 2 to "b1"),
            )
        assertEquals(4, tree.lines().size)
        assertEquals("root", tree.lines()[0])
        assertTrue(tree.lines()[1].contains("a"))
    }

    /** Progress bar and spinner are deterministic. */
    @Test
    fun progressAndSpinner() {
        assertTrue(DeepCliText.progressBar(0.5, 10).startsWith("[#####-----]"))
        assertTrue(DeepCliText.progressBar(2.0, 4).contains("100.0%"))
        assertEquals("|", DeepCliText.spinnerFrame(0))
        assertEquals("|", DeepCliText.spinnerFrame(4))
        assertEquals("\\", DeepCliText.spinnerFrame(-1))
    }
}
