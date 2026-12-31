package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtDiffUndoTest {
    private fun baseTree(): MtNode =
        MtBuilders.column(
            "root",
            children =
                listOf(
                    MtBuilders.text("title", "Title"),
                    MtBuilders.button("save", "Save", onClick = "submit"),
                ),
        )

    @Test
    fun identicalTreesHaveEmptyDiff() {
        val diff = MtDiffer.diffTrees(baseTree(), baseTree())
        assertTrue(diff.isEmpty)
        assertEquals(0, diff.changeCount)
        assertEquals(1.0, MtDiffer.similarity(baseTree(), baseTree()), 0.001)
    }

    @Test
    fun propAndKindChanges() {
        val changed = MtTree.setProp(baseTree(), MtId("title"), "text", MtValue.Text("New"))
        val diff = MtDiffer.diffTrees(baseTree(), changed)
        assertEquals(1, diff.propChanges.size)
        assertEquals("changed", diff.propChanges[0].kind)
        assertTrue(diff.describe().any { it.contains("title") })
        val kindChanged = MtTree.update(baseTree(), MtId("title")) { it.copy(kind = "Chip") }
        assertEquals(1, MtDiffer.diffTrees(baseTree(), kindChanged).kindChanges.size)
    }

    @Test
    fun addedRemovedMoved() {
        val added = MtTree.insert(baseTree(), MtId("root"), MtBuilders.chip("chip", "Chip"))
        assertEquals(1, MtDiffer.diffTrees(baseTree(), added).addedNodes.size)
        val removed = MtTree.remove(baseTree(), MtId("save"))!!
        assertEquals(1, MtDiffer.diffTrees(baseTree(), removed).removedNodes.size)
        val nested =
            MtBuilders.column(
                "root",
                children =
                    listOf(
                        MtBuilders.row("row", children = listOf(MtBuilders.text("title", "Title"))),
                        MtBuilders.button("save", "Save", onClick = "submit"),
                    ),
            )
        val movedDiff = MtDiffer.diffTrees(baseTree(), nested)
        assertTrue(movedDiff.movedNodes.any { it.first == MtId("title") })
        assertTrue(MtDiffer.similarity(baseTree(), nested) < 1.0)
    }

    @Test
    fun documentDiff() {
        val a = MtSamples.login()
        val b = MtDocumentOps.renameScreen(a, MtId("login"), "Sign in")
        val diff = MtDiffer.diffDocuments(a, b)
        assertEquals(listOf(MtId("login")), diff.changedScreens)
        val c = MtDocumentOps.removeScreen(a, MtId("recover"))
        assertEquals(listOf(MtId("recover")), MtDiffer.diffDocuments(a, c).removedScreens)
    }

    @Test
    fun patchRoundTrip() {
        val old = baseTree()
        var new = MtTree.setProp(old, MtId("title"), "text", MtValue.Text("Changed"))
        new = MtTree.insert(new, MtId("root"), MtBuilders.chip("chip", "Chip"))
        new = MtTree.remove(new, MtId("save"))!!
        val patch = MtPatcher.fromDiff(old, new)
        assertFalse(patch.isEmpty)
        val applied = MtPatcher.apply(old, patch)
        assertEquals(
            MtTree.preorder(new).map { it.id }.toSet(),
            MtTree.preorder(applied).map { it.id }.toSet(),
        )
        assertEquals("Changed", MtTree.find(applied, MtId("title"))!!.textProp("text"))
        val inverse = MtPatcher.invert(old, patch)
        val restored = MtPatcher.apply(applied, inverse)
        assertEquals("Title", MtTree.find(restored, MtId("title"))!!.textProp("text"))
        assertNotNull(MtTree.find(restored, MtId("save")))
        assertNull(MtTree.find(restored, MtId("chip")))
    }

    @Test
    fun historyUndoRedo() {
        val history = MtHistory("a")
        history.push("b", "to b")
        history.push("c", "to c")
        assertEquals("c", history.current)
        assertTrue(history.canUndo())
        assertEquals("b", history.undo())
        assertEquals("a", history.undo())
        assertNull(history.undo())
        assertEquals("b", history.redo())
        history.push("d", "to d")
        assertFalse(history.canRedo())
        assertEquals(listOf("initial", "to b"), history.undoLabels())
    }

    @Test
    fun historyCoalescingAndCapacity() {
        val history = MtHistory("", capacity = 3)
        history.push("h", "type", coalesceKey = "typing")
        history.push("he", "type", coalesceKey = "typing")
        history.push("hel", "type", coalesceKey = "typing")
        assertEquals(1, history.undoDepth())
        assertEquals("", history.undo())
        val bounded = MtHistory(0, capacity = 2)
        for (i in 1..5) bounded.push(i, "step " + i)
        assertEquals(2, bounded.undoDepth())
        assertEquals(5, bounded.current)
    }

    @Test
    fun historyTransactions() {
        val history = MtHistory(0)
        history.transaction("batch") {
            history.push(1, "one")
            history.push(2, "two")
        }
        assertEquals(2, history.current)
        assertEquals(1, history.undoDepth())
        assertEquals(0, history.undo())
        assertFailsWith<IllegalStateException> {
            history.transaction("fail") {
                history.push(99, "bad")
                throw IllegalStateException("boom")
            }
        }
        assertEquals(0, history.current)
    }

    @Test
    fun documentEditorCommands() {
        val editor = MtDocumentEditor(MtSamples.hello())
        editor.execute(
            MtCommand.SetProp(MtId("title"), "text", MtValue.Text("Edited")),
        )
        assertEquals(
            "Edited",
            MtDocumentOps.findNode(editor.document, MtId("title"))!!.textProp("text"),
        )
        assertTrue(editor.canUndo())
        editor.undo()
        assertEquals(
            "Hello",
            MtDocumentOps.findNode(editor.document, MtId("title"))!!.textProp("text"),
        )
        editor.redo()
        assertEquals(
            "Edited",
            MtDocumentOps.findNode(editor.document, MtId("title"))!!.textProp("text"),
        )
        editor.transaction("two edits") {
            execute(MtCommand.RenameScreen(MtId("home"), "Start"))
            execute(MtCommand.SetToken("color.primary", MtValue.Color(0xFF000000L)))
        }
        assertEquals("Start", editor.document.screens[0].name)
        editor.undo()
        assertEquals("Home", editor.document.screens[0].name)
    }

    @Test
    fun batchAndScreenCommands() {
        val editor = MtDocumentEditor(MtSamples.hello())
        editor.execute(
            MtCommand.Batch(
                listOf(
                    MtCommand.AddScreen(
                        MtBuilders.screen(
                            "about",
                            "About",
                            "/about",
                            MtBuilders.text("about-text", "About"),
                        ),
                    ),
                    MtCommand.InsertNode(
                        MtId("home"),
                        MtId("root"),
                        MtBuilders.chip("chip", "New"),
                    ),
                ),
                label = "batch",
            ),
        )
        assertEquals(2, editor.document.screens.size)
        assertNotNull(MtDocumentOps.findNode(editor.document, MtId("chip")))
        editor.execute(MtCommand.RemoveNode(MtId("chip")))
        assertNull(MtDocumentOps.findNode(editor.document, MtId("chip")))
        editor.execute(MtCommand.RemoveScreen(MtId("about")))
        assertEquals(1, editor.document.screens.size)
        assertTrue(editor.undoLabels().isNotEmpty())
    }
}
