package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for editor text helpers. */
class DeepEditorTextTest {
    /** Slugify and edit distance behave. */
    @Test
    fun slugifyAndDistance() {
        assertEquals("home-screen", DeepEditorText.slugify("Home Screen"))
        assertEquals(3, DeepEditorText.levenshtein("kitten", "sitting"))
    }

    /** Fuzzy scoring prefers exact and prefix matches. */
    @Test
    fun fuzzyScore() {
        val exact = DeepEditorText.fuzzyScore("home", "home")
        val prefix = DeepEditorText.fuzzyScore("home", "home screen")
        val scattered = DeepEditorText.fuzzyScore("home", "h o m e")
        assertNotNull(exact)
        assertNotNull(prefix)
        assertNotNull(scattered)
        assertTrue(exact > prefix)
        assertTrue(prefix > scattered)
        assertNull(DeepEditorText.fuzzyScore("xyz", "home"))
        assertEquals(0, DeepEditorText.fuzzyScore("", "home"))
    }

    /** Fuzzy ranking orders and limits results. */
    @Test
    fun fuzzyRank() {
        val ranked =
            DeepEditorText.fuzzyRank(
                "set",
                listOf("settings", "reset password", "home", "setup"),
            )
        assertTrue(ranked.first() in listOf("settings", "setup"))
        assertTrue(ranked.contains("settings"))
        assertFalse(ranked.contains("home"))
        assertEquals(1, DeepEditorText.fuzzyRank("set", listOf("settings", "setup"), 1).size)
    }

    /** Initials take first and last word letters. */
    @Test
    fun initials() {
        assertEquals("JR", DeepEditorText.initials("Jessica Rios"))
        assertEquals("LU", DeepEditorText.initials("Luz"))
        assertEquals("?", DeepEditorText.initials("  "))
    }

    /** Relative time labels bucket ages. */
    @Test
    fun relativeTime() {
        assertEquals("just now", DeepEditorText.relativeTimeLabel(1000))
        assertEquals("30 seconds ago", DeepEditorText.relativeTimeLabel(30000))
        assertEquals("1 minute ago", DeepEditorText.relativeTimeLabel(60000))
        assertEquals("2 hours ago", DeepEditorText.relativeTimeLabel(7200000))
        assertEquals("3 days ago", DeepEditorText.relativeTimeLabel(259200000))
        assertEquals("in the future", DeepEditorText.relativeTimeLabel(-5))
    }

    /** Pixel, percent and zoom labels format cleanly. */
    @Test
    fun measures() {
        assertEquals("16 px", DeepEditorText.formatPx(16.0))
        assertEquals("16.5 px", DeepEditorText.formatPx(16.5))
        assertEquals("25.0%", DeepEditorText.formatPercent(1.0, 4.0))
        assertEquals("50%", DeepEditorText.formatZoom(0.5))
        assertEquals("100%", DeepEditorText.formatZoom(1.0))
        assertEquals("2.5x", DeepEditorText.formatZoom(2.5))
    }

    /** Clamp, lerp and snap behave at bounds. */
    @Test
    fun numericHelpers() {
        assertEquals(10.0, DeepEditorText.clamp(15.0, 0.0, 10.0))
        assertEquals(0.0, DeepEditorText.clamp(-1.0, 10.0, 0.0))
        assertEquals(15.0, DeepEditorText.lerp(10.0, 20.0, 0.5))
        assertEquals(20.0, DeepEditorText.lerp(10.0, 20.0, 2.0))
        assertEquals(16.0, DeepEditorText.snapToStep(15.0, 8.0))
        assertEquals(15.0, DeepEditorText.snapToStep(15.0, 0.0))
    }

    /** Angles normalize and ratios reduce. */
    @Test
    fun anglesAndRatios() {
        assertEquals(350.0, DeepEditorText.normalizeAngle(-10.0))
        assertEquals(10.0, DeepEditorText.normalizeAngle(370.0))
        assertEquals("16:9", DeepEditorText.aspectRatioLabel(1920, 1080))
        assertEquals("0:0", DeepEditorText.aspectRatioLabel(0, 10))
    }

    /** File sizes and truncation format cleanly. */
    @Test
    fun sizesAndTruncation() {
        assertEquals("1 KB", DeepEditorText.fileSizeLabel(1024))
        assertEquals("abc...yz", DeepEditorText.truncateMiddle("abcdefghxyz", 8))
    }

    /** Ordinals follow English suffix rules. */
    @Test
    fun ordinals() {
        assertEquals("1st", DeepEditorText.ordinal(1))
        assertEquals("2nd", DeepEditorText.ordinal(2))
        assertEquals("3rd", DeepEditorText.ordinal(3))
        assertEquals("11th", DeepEditorText.ordinal(11))
        assertEquals("23rd", DeepEditorText.ordinal(23))
        assertEquals("2 screens", DeepEditorText.pluralize(2, "screen"))
    }
}
