package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the editor history panel model. */
class DeepEditorHistoryPanelTest {
    /** Entries list newest first. */
    @Test
    fun entriesNewestFirst() {
        val panel = DeepEditorHistoryPanel()
        panel.add(DeepEditorHistoryEntry("a", "First", DeepEditorHistoryKind.EDIT, 100))
        panel.add(DeepEditorHistoryEntry("b", "Second", DeepEditorHistoryKind.EXPORT, 200))
        assertEquals(listOf("b", "a"), panel.entries.map { it.id })
        assertEquals(2, panel.size())
    }

    /** Eviction keeps checkpoints over routine edits. */
    @Test
    fun capacityEvictsRoutineFirst() {
        val panel = DeepEditorHistoryPanel(maxEntries = 3)
        panel.add(DeepEditorHistoryEntry("cp", "Base", DeepEditorHistoryKind.CHECKPOINT, 0))
        for (index in 1..5) {
            panel.add(
                DeepEditorHistoryEntry(
                    "e" + index,
                    "Edit " + index,
                    DeepEditorHistoryKind.EDIT,
                    index * 10L,
                ),
            )
        }
        assertEquals(3, panel.size())
        assertNotNull(panel.byId("cp"))
        assertNull(panel.byId("e1"))
    }

    /** Re-adding an id replaces the entry. */
    @Test
    fun duplicateIdReplaces() {
        val panel = DeepEditorHistoryPanel()
        panel.add(DeepEditorHistoryEntry("a", "Old", DeepEditorHistoryKind.EDIT, 100))
        panel.add(DeepEditorHistoryEntry("a", "New", DeepEditorHistoryKind.EDIT, 200))
        assertEquals(1, panel.size())
        assertEquals("New", panel.byId("a")?.title)
    }

    /** Kind and target filters select matching entries. */
    @Test
    fun filters() {
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("a", "Export flutter", DeepEditorHistoryKind.EXPORT, 300, "flutter"),
                DeepEditorHistoryEntry("b", "Edit home", DeepEditorHistoryKind.EDIT, 200),
                DeepEditorHistoryEntry("c", "Base", DeepEditorHistoryKind.CHECKPOINT, 100),
            ),
        )
        assertEquals(listOf("a"), panel.ofKind(DeepEditorHistoryKind.EXPORT).map { it.id })
        assertEquals(listOf("a"), panel.forTarget("flutter").map { it.id })
        assertEquals("c", panel.latestCheckpoint()?.id)
    }

    /** Fuzzy search finds and ranks entries. */
    @Test
    fun searchRanksMatches() {
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("a", "Export flutter bundle", DeepEditorHistoryKind.EXPORT, 300),
                DeepEditorHistoryEntry("b", "Edit home screen", DeepEditorHistoryKind.EDIT, 200),
            ),
        )
        assertEquals("a", panel.search("flutter").first().id)
        assertTrue(panel.search("zzzz").isEmpty())
        assertEquals(2, panel.search("").size)
    }

    /** Age grouping buckets entries by day distance. */
    @Test
    fun groupByAge() {
        val day = 86400000L
        val now = 100 * day
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("a", "Now", DeepEditorHistoryKind.EDIT, now - 1000),
                DeepEditorHistoryEntry("b", "Yesterday", DeepEditorHistoryKind.EDIT, now - day - 1000),
                DeepEditorHistoryEntry("c", "Old", DeepEditorHistoryKind.EDIT, now - 90 * day),
            ),
        )
        val groups = panel.groupByAge(now)
        assertEquals(listOf("Today", "Yesterday", "Older"), groups.map { it.label })
    }

    /** Branch grouping puts main first. */
    @Test
    fun groupByBranch() {
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("a", "Experiment", DeepEditorHistoryKind.EDIT, 200, branch = "spike"),
                DeepEditorHistoryEntry("b", "Main work", DeepEditorHistoryKind.EDIT, 100),
            ),
        )
        assertEquals(listOf("main", "spike"), panel.groupByBranch().map { it.label })
    }

    /** Restore distance counts entries after a checkpoint. */
    @Test
    fun restoreDistance() {
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("cp", "Base", DeepEditorHistoryKind.CHECKPOINT, 100),
                DeepEditorHistoryEntry("a", "Edit", DeepEditorHistoryKind.EDIT, 200),
                DeepEditorHistoryEntry("b", "Export", DeepEditorHistoryKind.EXPORT, 300),
            ),
        )
        assertEquals(2, panel.restoreDistance("cp"))
        assertEquals(0, panel.restoreDistance("missing"))
        assertEquals(2, panel.stats().entriesSinceCheckpoint)
    }

    /** Compaction drops old routine edits only. */
    @Test
    fun compactKeepsImportant() {
        val panel = DeepEditorHistoryPanel()
        panel.add(DeepEditorHistoryEntry("cp", "Base", DeepEditorHistoryKind.CHECKPOINT, 0))
        for (index in 1..6) {
            panel.add(
                DeepEditorHistoryEntry(
                    "e" + index,
                    "Edit " + index,
                    DeepEditorHistoryKind.EDIT,
                    index * 10L,
                ),
            )
        }
        panel.add(DeepEditorHistoryEntry("x", "Export", DeepEditorHistoryKind.EXPORT, 100))
        val removed = panel.compact(keepRoutineEdits = 2)
        assertEquals(4, removed)
        assertNotNull(panel.byId("cp"))
        assertNotNull(panel.byId("x"))
        assertNotNull(panel.byId("e6"))
        assertNull(panel.byId("e1"))
    }

    /** Statistics and text export describe the timeline. */
    @Test
    fun statsAndExport() {
        val panel = DeepEditorHistoryPanel()
        panel.addAll(
            listOf(
                DeepEditorHistoryEntry("a", "Export", DeepEditorHistoryKind.EXPORT, 200, "flutter"),
                DeepEditorHistoryEntry("b", "Edit", DeepEditorHistoryKind.EDIT, 100),
            ),
        )
        val stats = panel.stats()
        assertEquals(2, stats.total)
        assertEquals(1, stats.countsByKind[DeepEditorHistoryKind.EXPORT])
        assertEquals(100L, stats.oldestMs)
        val text = panel.exportText(300)
        assertTrue(text.contains("Today"))
        assertTrue(text.contains("[flutter]"))
        panel.clear()
        assertEquals(0, panel.size())
    }
}
