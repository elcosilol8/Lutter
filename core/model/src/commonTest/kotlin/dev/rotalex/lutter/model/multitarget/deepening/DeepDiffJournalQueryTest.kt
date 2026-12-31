package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeepDiffPatchTest {
    @Test
    fun diffDetectsPropChanges() {
        val before = DeepFixtures.sampleDocument()
        val after =
            DeepTree.mapDocument(before) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("Hello")) else it
            }
        val diff = DeepDiffer.diff(before, after)
        assertFalse(diff.isEmpty)
        val modified = diff.ofKind(DeepChangeKind.MODIFIED)
        assertTrue(modified.any { it.nodeId == MtId("title") })
        val propChange = modified.first { it.nodeId == MtId("title") }.propChanges.first()
        assertEquals("text", propChange.name)
        assertTrue(diff.summary().isNotEmpty())
    }

    @Test
    fun diffOfIdenticalIsEmpty() {
        val doc = DeepFixtures.sampleDocument()
        assertTrue(DeepDiffer.diff(doc, doc.copy()).isEmpty)
        assertEquals(1.0, DeepDiffer.similarity(doc, doc.copy()))
    }

    @Test
    fun diffDetectsAddedRemovedMoved() {
        val before =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node("a", "Text"),
                            DeepFixtures.node("b", "Text"),
                        ),
                ),
            )
        val after =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node("b", "Text"),
                            DeepFixtures.node("c", "Text"),
                        ),
                ),
            )
        val diff = DeepDiffer.diff(before, after)
        assertTrue(diff.ofKind(DeepChangeKind.ADDED).any { it.nodeId == MtId("c") })
        assertTrue(diff.ofKind(DeepChangeKind.REMOVED).any { it.nodeId == MtId("a") })
        assertTrue(DeepDiffer.similarity(before, after) < 1.0)
    }

    @Test
    fun patchRoundTrip() {
        val before = DeepFixtures.sampleDocument()
        val after =
            DeepTree
                .mapDocument(before) { node ->
                    when (node.id) {
                        MtId("title") -> node.withProp("text", DeepFixtures.text("Changed"))
                        MtId("submit") -> node.withProp("label", DeepFixtures.text("Send"))
                        else -> node
                    }
                }.copy(name = "Renamed")
        val patch = DeepPatcher.build(before, after)
        val applied = DeepPatcher.apply(before, patch)
        assertTrue(DeepCanonical.canonicallyEqual(applied, after))
        val inverse = DeepPatcher.invert(before, patch)
        val reverted = DeepPatcher.apply(applied, inverse)
        assertTrue(DeepCanonical.canonicallyEqual(reverted, before))
    }

    @Test
    fun patchInsertAndRemoveNodes() {
        val before =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node("a", "Text", "text" to DeepFixtures.text("A")),
                        ),
                ),
            )
        val after =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Column",
                    children =
                        listOf(
                            DeepFixtures.node("a", "Text", "text" to DeepFixtures.text("A")),
                            DeepFixtures.node("b", "Button", "label" to DeepFixtures.text("B")),
                        ),
                ),
            )
        val patch = DeepPatcher.build(before, after)
        val applied = DeepPatcher.apply(before, patch)
        assertTrue(DeepCanonical.canonicallyEqual(applied, after))
        val backPatch = DeepPatcher.build(after, before)
        assertTrue(DeepCanonical.canonicallyEqual(DeepPatcher.apply(after, backPatch), before))
    }

    @Test
    fun patchCompactionDropsOverwritten() {
        val patch =
            DeepPatch(
                listOf(
                    DeepPatchOp.SetProp(MtId("a"), "text", DeepFixtures.text("one")),
                    DeepPatchOp.SetProp(MtId("a"), "text", DeepFixtures.text("two")),
                    DeepPatchOp.RenameDocument("X"),
                    DeepPatchOp.RenameDocument("Y"),
                ),
            )
        val compacted = DeepPatcher.compact(patch)
        assertEquals(2, compacted.ops.size)
    }

    @Test
    fun levenshteinAndClosestName() {
        assertEquals(0, DeepDiffer.levenshtein("abc", "abc"))
        assertEquals(3, DeepDiffer.levenshtein("", "abc"))
        assertEquals(1, DeepDiffer.levenshtein("cat", "bat"))
        assertEquals("Button", DeepDiffer.closestName("Buton", listOf("Button", "Text", "Card")))
        assertNull(DeepDiffer.closestName("zzzzzz", listOf("Button")))
    }

    @Test
    fun childLcsAndReorderMoves() {
        val before = listOf(MtId("a"), MtId("b"), MtId("c"), MtId("d"))
        val after = listOf(MtId("b"), MtId("a"), MtId("c"), MtId("d"))
        assertEquals(3, DeepDiffer.childLcs(before, after).size)
        assertEquals(1, DeepDiffer.reorderMoves(before, after).size)
        assertTrue(DeepDiffer.reorderMoves(before, before).isEmpty())
    }

    @Test
    fun threeWayMergeClean() {
        val base = DeepFixtures.sampleDocument()
        val ours =
            DeepTree.mapDocument(base) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("Ours")) else it
            }
        val theirs =
            DeepTree.mapDocument(base) {
                if (it.id == MtId("submit")) it.withProp("label", DeepFixtures.text("Theirs")) else it
            }
        val outcome = DeepMerger.merged(base, ours, theirs)
        assertTrue(outcome.clean)
        val contexts = DeepTree.documentContexts(outcome.document).associateBy { it.node.id }
        assertEquals("Ours", contexts.getValue(MtId("title")).node.textProp("text"))
        assertEquals("Theirs", contexts.getValue(MtId("submit")).node.textProp("label"))
    }

    @Test
    fun threeWayMergeConflict() {
        val base = DeepFixtures.sampleDocument()
        val ours =
            DeepTree.mapDocument(base) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("Ours")) else it
            }
        val theirs =
            DeepTree.mapDocument(base) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("Theirs")) else it
            }
        val outcome = DeepMerger.merged(base, ours, theirs)
        assertFalse(outcome.clean)
        assertEquals(1, outcome.conflicts.size)
        assertEquals("text", outcome.conflicts.first().propName)
        val preferTheirs = DeepMerger.merged(base, ours, theirs, DeepMergeStrategy.PREFER_THEIRS)
        val title =
            DeepTree
                .documentContexts(preferTheirs.document)
                .first { it.node.id == MtId("title") }
                .node
        assertEquals("Theirs", title.textProp("text"))
    }

    @Test
    fun mergeTokenChanges() {
        val base = DeepFixtures.sampleDocument()
        val ours = base.copy(theme = base.theme.withToken("spacing.md", DeepFixtures.num(20.0)))
        val theirs = base.copy(theme = base.theme.withToken("spacing.lg", DeepFixtures.num(24.0)))
        val outcome = DeepMerger.merged(base, ours, theirs)
        assertTrue(outcome.clean)
        assertEquals(DeepFixtures.num(20.0), outcome.document.theme.token("spacing.md"))
        assertEquals(DeepFixtures.num(24.0), outcome.document.theme.token("spacing.lg"))
    }
}

class DeepJournalTest {
    @Test
    fun executeUndoRedo() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.transact("Rename title") { doc ->
            DeepTree.mapDocument(doc) {
                if (it.id == MtId("title")) it.withProp("text", DeepFixtures.text("New")) else it
            }
        }
        assertTrue(journal.canUndo)
        assertEquals(listOf("Rename title"), journal.undoLabels())
        assertEquals("Rename title", journal.undo())
        val title =
            DeepTree
                .documentContexts(journal.document)
                .first { it.node.id == MtId("title") }
                .node
        assertEquals("Welcome back", title.textProp("text"))
        assertTrue(journal.canRedo)
        assertEquals("Rename title", journal.redo())
        val titleAfter =
            DeepTree
                .documentContexts(journal.document)
                .first { it.node.id == MtId("title") }
                .node
        assertEquals("New", titleAfter.textProp("text"))
    }

    @Test
    fun newEditClearsRedo() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.transact("One") { it.copy(name = "One") }
        journal.undo()
        assertTrue(journal.canRedo)
        journal.transact("Two") { it.copy(name = "Two") }
        assertFalse(journal.canRedo)
        assertEquals("Two", journal.document.name)
    }

    @Test
    fun groupingCompactsIntoOneStep() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.beginGroup("typing")
        journal.transact("Type") { it.copy(name = "A") }
        journal.transact("Type") { it.copy(name = "AB") }
        journal.transact("Type") { it.copy(name = "ABC") }
        journal.endGroup("Typing name")
        assertEquals(1, journal.undoDepth)
        journal.undo()
        assertEquals("Sample", journal.document.name)
        journal.redo()
        assertEquals("ABC", journal.document.name)
    }

    @Test
    fun checkpointsRestore() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.checkpoint("start")
        journal.transact("Change") { it.copy(name = "Changed") }
        assertTrue(journal.differsFromCheckpoint("start"))
        assertTrue(journal.restoreCheckpoint("start"))
        assertEquals("Sample", journal.document.name)
        assertFalse(journal.restoreCheckpoint("missing"))
        assertEquals(setOf("start"), journal.checkpointNames())
    }

    @Test
    fun capacityTrimsOldest() {
        val journal = DeepJournal(DeepFixtures.sampleDocument(), capacity = 3)
        repeat(5) { i -> journal.transact("Edit " + i) { it.copy(name = "N" + i) } }
        assertEquals(3, journal.undoDepth)
        assertEquals(3, journal.undoAll())
        assertEquals(3, journal.redoAll())
    }

    @Test
    fun undoUntilLabel() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.transact("First") { it.copy(name = "1") }
        journal.transact("Second") { it.copy(name = "2") }
        journal.transact("Third") { it.copy(name = "3") }
        assertEquals(2, journal.undoUntil("Second"))
        assertEquals("1", journal.document.name)
    }

    @Test
    fun compactSameLabels() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        journal.transact("Edit") { it.copy(name = "A") }
        journal.transact("Edit") { it.copy(name = "B") }
        journal.transact("Other") { it.copy(name = "C") }
        assertEquals(1, journal.compactSameLabels())
        assertEquals(2, journal.undoDepth)
        assertTrue(journal.describe().contains("journal:"))
        assertTrue(journal.retainedOps() > 0)
    }

    @Test
    fun branchingHistory() {
        val history = DeepBranchingHistory(DeepFixtures.sampleDocument())
        assertTrue(history.fork("experiment"))
        assertEquals("experiment", history.activeBranch)
        history.journal.transact("Change") { it.copy(name = "Experiment") }
        assertTrue(history.switch("main"))
        assertEquals("Sample", history.document.name)
        assertNotNull(history.diffAgainst("experiment"))
        assertFalse(history.deleteBranch("main"))
        assertTrue(history.deleteBranch("experiment"))
        assertFalse(history.switch("experiment"))
    }

    @Test
    fun editCoalescerMergesRapidEdits() {
        val journal = DeepJournal(DeepFixtures.sampleDocument())
        var now = 0L
        val coalescer = DeepEditCoalescer(journal, windowMillis = 500) { now }
        coalescer.editProp("Typing", MtId("title"), "text", DeepFixtures.text("H"))
        now = 100
        coalescer.editProp("Typing", MtId("title"), "text", DeepFixtures.text("He"))
        now = 200
        coalescer.editProp("Typing", MtId("title"), "text", DeepFixtures.text("Hel"))
        assertTrue(coalescer.hasPending)
        assertTrue(coalescer.flush())
        assertEquals(1, journal.undoDepth)
        val title =
            DeepTree
                .documentContexts(journal.document)
                .first { it.node.id == MtId("title") }
                .node
        assertEquals("Hel", title.textProp("text"))
        coalescer.discard()
        assertFalse(coalescer.hasPending)
    }
}

class DeepQueryTest {
    private val document = DeepFixtures.sampleDocument()

    @Test
    fun kindSelector() {
        assertEquals(2, DeepQueryEngine.count(document, "TextField"))
        assertEquals(2, DeepQueryEngine.count(document, "textfield"))
        assertTrue(DeepQueryEngine.exists(document, "Button"))
        assertFalse(DeepQueryEngine.exists(document, "Dialog"))
    }

    @Test
    fun idSelector() {
        val found = DeepQueryEngine.query(document, "#submit")
        assertEquals(1, found.size)
        assertEquals("Button", found.first().node.kind)
        assertEquals(1, DeepQueryEngine.count(document, "#sub*"))
    }

    @Test
    fun childAndDescendantCombinators() {
        assertTrue(DeepQueryEngine.count(document, "Column Button") >= 2)
        assertEquals(0, DeepQueryEngine.count(document, "Scaffold > Button"))
        assertTrue(DeepQueryEngine.count(document, "Scaffold > Column") >= 1)
    }

    @Test
    fun attributeSelectors() {
        assertEquals(1, DeepQueryEngine.count(document, "Button[label=Sign in]"))
        assertEquals(1, DeepQueryEngine.count(document, "Text[fontSize>=20]"))
        assertEquals(0, DeepQueryEngine.count(document, "Text[fontSize>100]"))
        assertTrue(DeepQueryEngine.count(document, "Button[onClick]") >= 2)
        assertTrue(DeepQueryEngine.count(document, "Text[!onClick]") >= 1)
        assertEquals(1, DeepQueryEngine.count(document, "Button[label*=Forgot]"))
        assertEquals(1, DeepQueryEngine.count(document, "Button[label^=Forgot]"))
    }

    @Test
    fun pseudoClasses() {
        assertTrue(DeepQueryEngine.count(document, "Text:leaf") >= 1)
        assertEquals(1, DeepQueryEngine.count(document, "Scaffold:root"))
        assertTrue(DeepQueryEngine.count(document, "*:empty") >= 1)
    }

    @Test
    fun parseErrorsCarryOffset() {
        assertFailsWith<DeepQueryParseException> { DeepQueryEngine.parse("") }
        assertFailsWith<DeepQueryParseException> { DeepQueryEngine.parse("Button[label") }
        assertFailsWith<DeepQueryParseException> { DeepQueryEngine.parse("Button:bogus") }
        assertFailsWith<DeepQueryParseException> { DeepQueryEngine.parse("Button, Text") }
    }

    @Test
    fun siblingCombinator() {
        val doc =
            DeepFixtures.document(
                DeepFixtures.node(
                    "r",
                    "Row",
                    children =
                        listOf(
                            DeepFixtures.node("a", "Text"),
                            DeepFixtures.node("b", "Button"),
                        ),
                ),
            )
        assertEquals(1, DeepQueryEngine.count(doc, "Text + Button"))
        assertEquals(0, DeepQueryEngine.count(doc, "Button + Text"))
    }

    @Test
    fun predicateAlgebra() {
        val predicate =
            DeepPredicate.And(
                listOf(
                    DeepPredicate.KindIn(setOf("Button", "Chip")),
                    DeepPredicate.PropCompare("label", DeepCompareOp.CONTAINS, DeepFixtures.text("sign")),
                ),
            )
        val matches = DeepTree.documentContexts(document).filter { predicate.test(it) }
        assertEquals(1, matches.size)
        val negated = DeepPredicate.Not(DeepPredicate.IsLeaf)
        assertTrue(DeepTree.documentContexts(document).any { negated.test(it) })
        val or = DeepPredicate.Or(listOf(DeepPredicate.KindIs("Switch"), DeepPredicate.KindIs("Slider")))
        assertEquals(1, DeepTree.documentContexts(document).count { or.test(it) })
    }

    @Test
    fun queryBuilder() {
        val results =
            DeepQueryBuilder()
                .kinds("Button")
                .hasProp("onClick")
                .inside("Column")
                .execute(document)
        assertEquals(2, results.size)
        val large =
            DeepQueryBuilder()
                .kind("Text")
                .propNumber("fontSize", DeepCompareOp.GTE, 20.0)
                .execute(document)
        assertEquals(1, large.size)
    }

    @Test
    fun namedPredicates() {
        assertTrue(DeepPredicates.run(document, "isButton").size >= 2)
        assertTrue(DeepPredicates.run(document, "isInteractive").isNotEmpty())
        assertTrue(DeepPredicates.run(document, "missing").isEmpty())
        val census = DeepPredicates.census(document)
        assertEquals(DeepPredicates.byName.size, census.size)
        assertTrue(census.getValue("isText") >= 1)
    }

    @Test
    fun wildcardMatching() {
        assertTrue(DeepQueryEngine.wildcardMatch("sub*", "submit"))
        assertTrue(DeepQueryEngine.wildcardMatch("*mit", "submit"))
        assertTrue(DeepQueryEngine.wildcardMatch("s*m*t", "submit"))
        assertFalse(DeepQueryEngine.wildcardMatch("xyz*", "submit"))
    }
}
