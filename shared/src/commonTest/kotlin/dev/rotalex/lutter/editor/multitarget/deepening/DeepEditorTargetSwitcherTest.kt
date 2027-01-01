package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tests for the editor target switcher model. */
class DeepEditorTargetSwitcherTest {
    /** Defaults cover the seven targets. */
    @Test
    fun defaultOptions() {
        val switcher = DeepEditorTargetDefaults.switcher()
        assertEquals(7, switcher.orderedOptions().size)
        assertEquals("compose-mp", switcher.activeSlug)
        assertEquals("Compose Multiplatform", switcher.activeOption()?.label)
    }

    /** Selecting updates active target and order. */
    @Test
    fun selectUpdatesRecency() {
        val switcher = DeepEditorTargetDefaults.switcher()
        assertTrue(switcher.select("flutter", 1000))
        assertEquals("flutter", switcher.activeSlug)
        assertEquals("flutter", switcher.orderedOptions().first().slug)
        assertTrue(switcher.select("swiftui", 2000))
        assertEquals(listOf("flutter"), switcher.recents(5).map { it.slug })
    }

    /** Unavailable and unknown targets cannot be selected. */
    @Test
    fun unavailableCannotSelect() {
        val switcher = DeepEditorTargetDefaults.switcher()
        switcher.setAvailability("flutter", false)
        assertFalse(switcher.canSelect("flutter"))
        assertFalse(switcher.select("flutter", 1000))
        assertFalse(switcher.select("cobol", 1000))
        assertEquals("compose-mp", switcher.activeSlug)
        assertEquals(
            DeepEditorTargetBadge.UNAVAILABLE,
            switcher.badgeFor("flutter"),
        )
    }

    /** Pinned targets sort before recents. */
    @Test
    fun pinsComeFirst() {
        val switcher = DeepEditorTargetDefaults.switcher()
        switcher.select("flutter", 5000)
        assertTrue(switcher.togglePin("swiftui"))
        assertEquals("swiftui", switcher.orderedOptions().first().slug)
        assertEquals(listOf("swiftui"), switcher.pinned().map { it.slug })
        assertTrue(switcher.togglePin("swiftui"))
        assertTrue(switcher.pinned().isEmpty())
        assertFalse(switcher.togglePin("cobol"))
    }

    /** Badges derive from loss and warning counts. */
    @Test
    fun badgesFromCounts() {
        val switcher = DeepEditorTargetDefaults.switcher()
        switcher.recordCounts("flutter", lossCount = 2, warningCount = 1)
        switcher.recordCounts("swiftui", lossCount = 0, warningCount = 3)
        assertEquals(DeepEditorTargetBadge.LOSSES, switcher.badgeFor("flutter"))
        assertEquals(DeepEditorTargetBadge.WARNINGS, switcher.badgeFor("swiftui"))
        assertEquals(DeepEditorTargetBadge.READY, switcher.badgeFor("html-css"))
        val counts = switcher.badgeCounts()
        assertEquals(1, counts[DeepEditorTargetBadge.LOSSES])
        assertTrue(switcher.option("flutter")!!.describe().contains("2 losses"))
    }

    /** Fuzzy search finds targets by label and language. */
    @Test
    fun searchFindsTargets() {
        val switcher = DeepEditorTargetDefaults.switcher()
        assertEquals("flutter", switcher.search("flut").first().slug)
        assertTrue(switcher.search("typescript").isNotEmpty())
        assertEquals(7, switcher.search("").size)
        assertTrue(switcher.search("zzzz").isEmpty())
    }

    /** Keyboard focus wraps and skips unavailable. */
    @Test
    fun keyboardFocusSkipsUnavailable() {
        val switcher =
            DeepEditorTargetSwitcher(
                listOf(
                    DeepEditorTargetOption("a", "Alpha", "Kotlin"),
                    DeepEditorTargetOption("b", "Beta", "Dart", available = false),
                    DeepEditorTargetOption("c", "Gamma", "Swift"),
                ),
                activeSlug = "a",
            )
        assertEquals("c", switcher.moveFocus(1)?.slug)
        assertEquals("a", switcher.moveFocus(1)?.slug)
        assertEquals("c", switcher.moveFocus(-1)?.slug)
        assertTrue(switcher.selectFocused(1000))
        assertEquals("c", switcher.activeSlug)
    }

    /** Snapshot restores active, pins and recency. */
    @Test
    fun snapshotRoundTrip() {
        val switcher = DeepEditorTargetDefaults.switcher()
        switcher.select("flutter", 1000)
        switcher.select("swiftui", 2000)
        switcher.togglePin("html-css")
        val snapshot = switcher.snapshot()
        val restored = DeepEditorTargetDefaults.switcher()
        assertTrue(restored.restore(snapshot))
        assertEquals("swiftui", restored.activeSlug)
        assertEquals(listOf("html-css"), restored.pinned().map { it.slug })
        assertEquals(listOf("flutter"), restored.recents(5).map { it.slug })
        assertFalse(restored.restore("bogus"))
    }

    /** Summary names the active target and availability. */
    @Test
    fun summaryText() {
        val switcher = DeepEditorTargetDefaults.switcher()
        switcher.setAvailability("flutter", false)
        val summary = switcher.summary()
        assertTrue(summary.contains("Compose Multiplatform"))
        assertTrue(summary.contains("6 of 7"))
    }
}
