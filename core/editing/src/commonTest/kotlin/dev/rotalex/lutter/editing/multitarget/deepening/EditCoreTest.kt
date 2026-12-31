package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for the editing algebra, selection, clipboard, snapping,
 * alignment, surgery, history and layout estimation.
 */
class EditCoreTest {
    private fun text(
        id: String,
        value: String,
    ): MtNode = MtNode(MtId(id), "Text", listOf(MtProp("text", MtValue.Text(value))))

    private fun tree(): MtNode =
        MtNode(
            MtId("root"),
            "Column",
            listOf(MtProp("gap", MtValue.Number(8.0))),
            children =
                listOf(
                    text("title", "Hello"),
                    MtNode(
                        MtId("row"),
                        "Row",
                        children =
                            listOf(
                                MtNode(
                                    MtId("ok"),
                                    "Button",
                                    listOf(MtProp("label", MtValue.Text("OK"))),
                                ),
                                MtNode(
                                    MtId("cancel"),
                                    "Button",
                                    listOf(MtProp("label", MtValue.Text("Cancel"))),
                                ),
                            ),
                    ),
                    text("footer", "Bye"),
                ),
        )

    private fun applied(result: EdOpResult): MtNode {
        assertTrue(result is EdOpResult.Applied)
        return (result as EdOpResult.Applied).tree
    }

    @Test
    fun geometryPointRectBasics() {
        val rect = EdRect(10.0, 20.0, 100.0, 50.0)
        assertEquals(110.0, rect.right)
        assertEquals(60.0, rect.centerX)
        assertTrue(rect.contains(EdPoint(10.0, 20.0)))
        assertFalse(rect.contains(EdPoint(200.0, 20.0)))
        assertEquals(5000.0, rect.area)
        assertEquals(
            EdRect(0.0, 0.0, 110.0, 70.0),
            rect.union(EdRect(0.0, 0.0, 10.0, 10.0)),
        )
    }

    @Test
    fun geometryIntersectionAndIou() {
        val first = EdRect(0.0, 0.0, 100.0, 100.0)
        val second = EdRect(50.0, 50.0, 100.0, 100.0)
        assertEquals(2500.0, first.intersection(second)!!.area)
        assertTrue(first.iou(second) > 0.14 && first.iou(second) < 0.15)
        assertNull(first.intersection(EdRect(200.0, 200.0, 10.0, 10.0)))
    }

    @Test
    fun transformComposeInverse() {
        val transform =
            EdTransform.translation(10.0, 5.0) *
                EdTransform.scale(2.0)
        val point = transform.apply(EdPoint(3.0, 4.0))
        assertEquals(EdPoint(16.0, 13.0), point)
        val inverse = transform.inverse()!!
        val back = inverse.apply(point)
        assertTrue(abs(back.x - 3.0) < 1e-9)
        assertTrue(abs(back.y - 4.0) < 1e-9)
    }

    @Test
    fun insertAndInvertRestores() {
        val original = tree()
        val op =
            EdOps.capture(
                original,
                EdOp.InsertNode(MtId("root"), 1, text("new", "New")),
            )
        val inserted = applied(EdOps.apply(original, op))
        assertEquals(4, inserted.children.size)
        val restored = applied(EdOps.apply(inserted, EdOps.invert(op)))
        assertEquals(original, restored)
    }

    @Test
    fun removeAndInvertRestores() {
        val original = tree()
        val op = EdOps.capture(original, EdOp.RemoveNode(MtId("row")))
        val removed = applied(EdOps.apply(original, op))
        assertEquals(2, removed.children.size)
        val restored = applied(EdOps.apply(removed, EdOps.invert(op)))
        assertEquals(original, restored)
    }

    @Test
    fun moveAndInvertRestores() {
        val original = tree()
        val op =
            EdOps.capture(
                original,
                EdOp.MoveNode(MtId("footer"), MtId("row"), 0),
            )
        val moved = applied(EdOps.apply(original, op))
        assertEquals(MtId("footer"), moved.children[1].children[0].id)
        val restored = applied(EdOps.apply(moved, EdOps.invert(op)))
        assertEquals(original, restored)
    }

    @Test
    fun setPropAndInvertRestores() {
        val original = tree()
        val op =
            EdOps.capture(
                original,
                EdOps.setText(MtId("title"), "text", "Changed"),
            )
        val changed = applied(EdOps.apply(original, op))
        assertEquals("Changed", changed.children[0].textProp("text"))
        val restored = applied(EdOps.apply(changed, EdOps.invert(op)))
        assertEquals(original, restored)
    }

    @Test
    fun setPropRemoveAndInvert() {
        val original = tree()
        val op =
            EdOps.capture(
                original,
                EdOp.SetProp(MtId("title"), "text", null),
            )
        val changed = applied(EdOps.apply(original, op))
        assertFalse(changed.children[0].hasProp("text"))
        val restored = applied(EdOps.apply(changed, EdOps.invert(op)))
        assertEquals(original, restored)
    }

    @Test
    fun invalidOpsRejected() {
        val original = tree()
        assertTrue(
            EdOps.apply(original, EdOp.RemoveNode(MtId("root")))
                is EdOpResult.Rejected,
        )
        assertTrue(
            EdOps.apply(
                original,
                EdOp.MoveNode(MtId("row"), MtId("ok"), 0),
            ) is EdOpResult.Rejected,
        )
        assertTrue(
            EdOps.apply(
                original,
                EdOp.InsertNode(MtId("root"), 0, text("title", "dup")),
            ) is EdOpResult.Rejected,
        )
        assertTrue(
            EdOps.apply(original, EdOp.RemoveNode(MtId("ghost")))
                is EdOpResult.Rejected,
        )
    }

    @Test
    fun composeSimplifies() {
        val first = EdOps.setText(MtId("title"), "text", "A")
        val second = EdOps.setText(MtId("title"), "text", "B")
        val composed = EdOps.compose(first, second)
        assertTrue(composed is EdOp.SetProp)
        assertEquals(
            MtValue.Text("B"),
            (composed as EdOp.SetProp).value,
        )
        assertEquals(EdOp.NoOp, EdOps.compose(EdOp.NoOp, EdOp.NoOp))
        assertTrue(EdOps.commutes(first, EdOps.setText(MtId("footer"), "text", "x")))
        assertFalse(EdOps.commutes(first, second))
    }

    @Test
    fun batchAtomicOnFailure() {
        val original = tree()
        val batch =
            EdOp.Batch(
                listOf(
                    EdOps.setText(MtId("title"), "text", "A"),
                    EdOp.RemoveNode(MtId("ghost")),
                ),
            )
        assertTrue(EdOps.apply(original, batch) is EdOpResult.Rejected)
    }

    @Test
    fun historyUndoRedo() {
        val history = EdHistory(tree())
        history.apply(EdOps.setText(MtId("title"), "text", "A"))
        history.apply(EdOps.setText(MtId("title"), "text", "B"))
        assertEquals("B", history.current.children[0].textProp("text"))
        assertNotNull(history.undo())
        assertEquals("A", history.current.children[0].textProp("text"))
        assertNotNull(history.undo())
        assertEquals("Hello", history.current.children[0].textProp("text"))
        assertTrue(history.canRedo)
        assertNotNull(history.redo())
        assertEquals("A", history.current.children[0].textProp("text"))
        history.apply(EdOps.setText(MtId("footer"), "text", "C"))
        assertFalse(history.canRedo)
    }

    @Test
    fun selectionModesAndToggle() {
        val selection = EdSelection(setOf(MtId("a"), MtId("b")))
        assertEquals(
            setOf(MtId("a")),
            selection.combined(setOf(MtId("b")), EdSelectionMode.TOGGLE).ids,
        )
        assertEquals(
            setOf(MtId("a"), MtId("b"), MtId("c")),
            selection.combined(setOf(MtId("c")), EdSelectionMode.ADD).ids,
        )
        assertEquals(
            setOf(MtId("c")),
            selection.combined(setOf(MtId("c")), EdSelectionMode.REPLACE).ids,
        )
        assertTrue(selection.toggled(MtId("a")).ids == setOf(MtId("b")))
    }

    @Test
    fun selectionExpansionAndRange() {
        val tree = tree()
        val selection = EdSelection().selectOnly(MtId("ok"))
        val siblings = EdSelectionOps.selectSiblings(tree, selection)
        assertEquals(setOf(MtId("ok"), MtId("cancel")), siblings.ids)
        val parents = EdSelectionOps.expandToParents(tree, selection)
        assertEquals(setOf(MtId("row")), parents.ids)
        val sameKind = EdSelectionOps.selectSameKind(tree, selection)
        assertEquals(setOf(MtId("ok"), MtId("cancel")), sameKind.ids)
        val range =
            EdSelectionOps.selectRange(
                tree,
                EdSelection(setOf(MtId("title")), MtId("title"), MtId("title")),
                MtId("cancel"),
            )
        assertTrue(MtId("row") in range.ids)
        assertTrue(MtId("ok") in range.ids)
    }

    @Test
    fun selectionTopLevelAndPrune() {
        val tree = tree()
        val selection = EdSelection(setOf(MtId("row"), MtId("ok")))
        assertEquals(
            listOf(MtId("row")),
            selection.topLevelIn(tree).map { it.id },
        )
        val pruned =
            EdSelection(setOf(MtId("row"), MtId("ghost")))
                .prunedTo(tree)
        assertEquals(setOf(MtId("row")), pruned.ids)
        assertEquals(
            MtId("row"),
            EdSelectionOps.commonAncestor(tree, selection)?.id,
        )
    }

    @Test
    fun clipboardRoundTrip() {
        val payload =
            EdClipboardOps.copy(
                tree(),
                EdSelection(setOf(MtId("row"))),
                sourceDocument = "doc",
                nowMs = 42L,
            )
        val encoded = EdClipboardCodec.encode(payload)
        val decoded = EdClipboardCodec.decode(encoded)
        assertTrue(decoded is EdClipboardResult.Ok)
        val restored = (decoded as EdClipboardResult.Ok).payload
        assertEquals(payload.nodes, restored.nodes)
        assertEquals("doc", restored.sourceDocument)
    }

    @Test
    fun clipboardEscapesAndValues() {
        val node =
            MtNode(
                MtId("n"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Text("a b=c,d[e]")),
                    MtProp("color", MtValue.Color(0xFF112233L)),
                    MtProp("fontSize", MtValue.Number(16.5)),
                    MtProp("visible", MtValue.Bool(true)),
                    MtProp("background", MtValue.TokenRef("primary")),
                ),
            )
        val payload = EdClipboardPayload(listOf(node))
        val decoded = EdClipboardCodec.decode(EdClipboardCodec.encode(payload))
        assertTrue(decoded is EdClipboardResult.Ok)
        assertEquals(
            listOf(node),
            (decoded as EdClipboardResult.Ok).payload.nodes,
        )
    }

    @Test
    fun clipboardRejectsCorruption() {
        val encoded =
            EdClipboardCodec.encode(
                EdClipboardPayload(listOf(text("a", "x"))),
            )
        val corrupted = encoded.replace("Text", "Boxx")
        assertTrue(
            EdClipboardCodec.decode(corrupted) is EdClipboardResult.Failed,
        )
        assertTrue(
            EdClipboardCodec.decode("hello") is EdClipboardResult.Failed,
        )
    }

    @Test
    fun pasteRemapsIds() {
        val tree = tree()
        val payload =
            EdClipboardOps.copy(
                tree,
                EdSelection(setOf(MtId("row"))),
            )
        val (op, newIds) =
            EdClipboardOps.paste(
                tree,
                payload,
                MtId("root"),
                3,
            )
        val pasted = applied(EdOps.apply(tree, EdOps.capture(tree, op)))
        assertEquals(4, pasted.children.size)
        assertTrue(newIds.first() != MtId("row"))
        val allIds = EdTree.preorder(pasted).map { it.id }
        assertEquals(allIds.size, allIds.distinct().size)
    }

    @Test
    fun duplicateSelection() {
        val tree = tree()
        val op =
            EdClipboardOps.duplicate(
                tree,
                EdSelection(setOf(MtId("title"))),
            )
        val result = applied(EdOps.apply(tree, EdOps.capture(tree, op)))
        assertEquals(4, result.children.size)
        assertEquals("Text", result.children[1].kind)
        assertTrue(result.children[1].id != MtId("title"))
    }

    @Test
    fun snappingToEdgeAndCenter() {
        val stationary = mapOf("a" to EdRect(100.0, 100.0, 50.0, 50.0))
        val moving = EdRect(153.0, 300.0, 40.0, 40.0)
        val result = EdSnapping.snapDrag(moving, stationary, null)
        assertTrue(result.snapped)
        assertEquals(150.0, result.rect.left)
    }

    @Test
    fun snappingToGrid() {
        val moving = EdRect(13.0, 27.0, 40.0, 40.0)
        val result =
            EdSnapping.snap(
                moving,
                emptyList(),
                EdSnapConfig(gridSize = 8.0),
            )
        assertEquals(16.0, result.rect.left)
        assertEquals(24.0, result.rect.top)
    }

    @Test
    fun snapAngleAndConstrain() {
        assertEquals(45.0, EdSnapping.snapAngle(43.0))
        assertEquals(30.0, EdSnapping.snapAngle(30.0))
        assertEquals(
            EdPoint(10.0, 0.0),
            EdSnapping.constrainDelta(EdPoint(10.0, 2.0)),
        )
        assertEquals(
            EdPoint(0.0, 10.0),
            EdSnapping.constrainDelta(EdPoint(2.0, 10.0)),
        )
    }

    @Test
    fun resizeWithConstraints() {
        val original = EdRect(0.0, 0.0, 100.0, 50.0)
        val resized =
            EdResizing.resize(
                original,
                EdResizeHandle.RIGHT,
                EdPoint(20.0, 0.0),
            )
        assertEquals(120.0, resized.width)
        val locked =
            EdResizing.resize(
                original,
                EdResizeHandle.BOTTOM_RIGHT,
                EdPoint(20.0, 0.0),
                EdResizeConstraints(lockAspect = true),
            )
        assertEquals(120.0, locked.width)
        assertEquals(60.0, locked.height)
        val minimum =
            EdResizing.resize(
                original,
                EdResizeHandle.LEFT,
                EdPoint(200.0, 0.0),
                EdResizeConstraints(minSize = EdSize(10.0, 10.0)),
            )
        assertEquals(10.0, minimum.width)
        assertEquals(100.0, minimum.right)
    }

    @Test
    fun alignAndDistribute() {
        val rects =
            mapOf(
                MtId("a") to EdRect(0.0, 0.0, 50.0, 20.0),
                MtId("b") to EdRect(100.0, 30.0, 50.0, 20.0),
                MtId("c") to EdRect(300.0, 60.0, 50.0, 20.0),
            )
        val aligned = EdAlignDistribute.align(rects, EdAlign.LEFT)
        assertTrue(aligned.values.all { it.left == 0.0 })
        val distributed = EdAlignDistribute.distributeHorizontal(rects)
        val gaps = EdAlignDistribute.horizontalGaps(distributed)
        assertTrue(abs(gaps[0] - gaps[1]) < 1e-9)
        assertTrue(
            EdAlignDistribute.isEvenlyDistributedHorizontal(distributed),
        )
        val equalized =
            EdAlignDistribute.equalizeWidths(
                mapOf(
                    MtId("a") to EdRect(0.0, 0.0, 10.0, 10.0),
                    MtId("b") to EdRect(0.0, 0.0, 30.0, 10.0),
                ),
            )
        assertTrue(equalized.values.all { it.width == 30.0 })
    }

    @Test
    fun arrangeGridAndPack() {
        val rects =
            (1..6).associate {
                MtId("n" + it) to EdRect(it * 100.0, 0.0, 40.0, 40.0)
            }
        val grid = EdAlignDistribute.arrangeGrid(rects, 3, 10.0)
        assertEquals(
            3,
            grid.values
                .map { it.left }
                .distinct()
                .size,
        )
        assertEquals(
            2,
            grid.values
                .map { it.top }
                .distinct()
                .size,
        )
        val packed = EdAlignDistribute.packRows(rects, 100.0, 10.0)
        assertTrue(
            packed.values
                .map { it.top }
                .distinct()
                .size > 1,
        )
    }

    @Test
    fun zOrderOperations() {
        val order = listOf(MtId("a"), MtId("b"), MtId("c"))
        assertEquals(
            listOf(MtId("a"), MtId("c"), MtId("b")),
            EdZOrder.bringForward(order, MtId("b")),
        )
        assertEquals(
            listOf(MtId("b"), MtId("c"), MtId("a")),
            EdZOrder.bringToFront(order, MtId("a")),
        )
        assertEquals(
            listOf(MtId("c"), MtId("a"), MtId("b")),
            EdZOrder.sendToBack(order, MtId("c")),
        )
    }

    @Test
    fun wrapUnwrapGroup() {
        val tree = tree()
        val wrapOp =
            EdTreeSurgery.wrap(
                tree,
                MtId("title"),
                "Card",
                MtId("card1"),
            )!!
        val wrapped = applied(EdOps.apply(tree, EdOps.capture(tree, wrapOp)))
        assertEquals("Card", wrapped.children[0].kind)
        assertEquals(MtId("title"), wrapped.children[0].children[0].id)
        val unwrapOp = EdTreeSurgery.unwrap(wrapped, MtId("card1"))!!
        val unwrapped =
            applied(
                EdOps.apply(wrapped, EdOps.capture(wrapped, unwrapOp)),
            )
        assertEquals(tree, unwrapped)
    }

    @Test
    fun promoteDemoteReorder() {
        val tree = tree()
        val promoteOp = EdTreeSurgery.promote(tree, MtId("ok"))!!
        val promoted =
            applied(
                EdOps.apply(tree, EdOps.capture(tree, promoteOp)),
            )
        assertTrue(promoted.children.any { it.id == MtId("ok") })
        val laterOp = EdTreeSurgery.moveLater(tree, MtId("title"))!!
        val reordered =
            applied(
                EdOps.apply(tree, EdOps.capture(tree, laterOp)),
            )
        assertEquals(MtId("row"), reordered.children[0].id)
        assertNull(EdTreeSurgery.moveEarlier(tree, MtId("title")))
    }

    @Test
    fun findReplaceAndBatchEdits() {
        val tree = tree()
        assertEquals(1, EdFindReplace.findText(tree, "hello").size)
        assertEquals(2, EdFindReplace.findKind(tree, "Button").size)
        val (op, count) =
            EdTreeSurgery.replaceTextEverywhere(
                tree,
                "Hello",
                "Hola",
            )
        assertEquals(1, count)
        val replaced = applied(EdOps.apply(tree, EdOps.capture(tree, op)))
        assertEquals("Hola", replaced.children[0].textProp("text"))
    }

    @Test
    fun vectorClockCausality() {
        val first = EdVectorClock().tick("a")
        val second = first.tick("b")
        assertTrue(first.happensBeforeOrEqual(second))
        val concurrent = EdVectorClock().tick("b")
        assertTrue(first.isConcurrentWith(concurrent))
        val merged = first.merge(concurrent)
        assertEquals(1L, merged.get("a"))
        assertEquals(1L, merged.get("b"))
        assertEquals(merged, EdVectorClock.parse(merged.serialize()))
    }

    @Test
    fun transformInsertInsertShift() {
        val base = tree()
        val alice = EdCollabSession("alice", base)
        val bob = EdCollabSession("bob", base)
        val aliceOp =
            alice.applyLocal(
                EdOp.InsertNode(MtId("root"), 0, text("aliceNode", "A")),
            )!!
        val bobOp =
            bob.applyLocal(
                EdOp.InsertNode(MtId("root"), 0, text("bobNode", "B")),
            )!!
        alice.applyRemote(bobOp)
        bob.applyRemote(aliceOp)
        assertEquals(
            alice.current.children.map { it.id },
            bob.current.children.map { it.id },
        )
        assertEquals(5, alice.current.children.size)
    }

    @Test
    fun transformConcurrentWriteConverges() {
        val base = tree()
        val alice = EdCollabSession("alice", base)
        val bob = EdCollabSession("bob", base)
        val aliceOp =
            alice.applyLocal(
                EdOps.setText(MtId("title"), "text", "Alice"),
            )!!
        val bobOp =
            bob.applyLocal(
                EdOps.setText(MtId("title"), "text", "Bob"),
            )!!
        alice.applyRemote(bobOp)
        bob.applyRemote(aliceOp)
        assertEquals(
            alice.current.children[0].textProp("text"),
            bob.current.children[0].textProp("text"),
        )
    }

    @Test
    fun transformRemoveWinsOverEdit() {
        val base = tree()
        val alice = EdCollabSession("alice", base)
        val bob = EdCollabSession("bob", base)
        val removeOp = alice.applyLocal(EdOp.RemoveNode(MtId("row")))!!
        val editOp =
            bob.applyLocal(
                EdOps.setText(MtId("ok"), "label", "Sure"),
            )!!
        alice.applyRemote(editOp)
        bob.applyRemote(removeOp)
        assertFalse(
            EdTree.preorder(alice.current).any { it.id == MtId("row") },
        )
        assertFalse(
            EdTree.preorder(bob.current).any { it.id == MtId("row") },
        )
    }

    @Test
    fun presenceRegistry() {
        val registry = EdPresenceRegistry()
        registry.update(
            EdPresence("alice", setOf(MtId("title")), updatedAtMs = 1000L),
        )
        assertTrue(registry.hasSelectionConflict(MtId("title"), "bob"))
        assertFalse(registry.hasSelectionConflict(MtId("title"), "alice"))
        assertEquals(1, registry.live(2000L).size)
        assertEquals(0, registry.live(100000L).size)
        assertEquals(registry.colorFor("alice"), registry.colorFor("alice"))
    }

    @Test
    fun branchingHistoryForks() {
        val history = EdBranchingHistory(tree())
        history.apply(EdOps.setText(MtId("title"), "text", "A"))
        history.apply(EdOps.setText(MtId("title"), "text", "B"))
        assertTrue(history.undo())
        history.apply(EdOps.setText(MtId("title"), "text", "C"))
        assertEquals("C", history.current.children[0].textProp("text"))
        assertEquals(2, history.branchTips().size)
        val tipB =
            history
                .branchTips()
                .first { it.label.contains("B") || it.id != history.currentNodeId }
        assertTrue(history.moveTo(tipB.id))
        assertEquals("B", history.current.children[0].textProp("text"))
    }

    @Test
    fun coalescingTyping() {
        val stream =
            listOf(
                EdOps.setText(MtId("title"), "text", "H") to 0L,
                EdOps.setText(MtId("title"), "text", "He") to 100L,
                EdOps.setText(MtId("title"), "text", "Hel") to 200L,
                EdOps.setText(MtId("footer"), "text", "x") to 300L,
            )
        val coalesced = EdCoalescing.coalesceStream(stream)
        assertEquals(2, coalesced.size)
    }

    @Test
    fun propEditorParseFormat() {
        assertEquals(
            MtValue.Number(16.0),
            EdPropValueCodec.parse("padding", "16dp"),
        )
        assertEquals(
            MtValue.Number(0.5),
            EdPropValueCodec.parse("opacity", "50%"),
        )
        assertEquals(
            MtValue.Color(0xFFFF0000L),
            EdPropValueCodec.parse("color", "#F00"),
        )
        assertEquals(
            MtValue.TokenRef("primary"),
            EdPropValueCodec.parse("color", "@primary"),
        )
        assertEquals(
            MtValue.Binding("user.name"),
            EdPropValueCodec.parse("text", "{user.name}"),
        )
        assertEquals(
            "#FF0000",
            EdPropValueCodec.format("color", MtValue.Color(0xFFFF0000L)),
        )
        assertEquals(
            "16dp",
            EdPropValueCodec.format("padding", MtValue.Number(16.0)),
        )
    }

    @Test
    fun propEditorValidationAndStep() {
        val spec = EdPropEditors.spec("opacity")
        assertNotNull(spec.validate(MtValue.Number(2.0)))
        assertNull(spec.validate(MtValue.Number(0.5)))
        assertEquals(
            MtValue.Number(0.55),
            EdPropValueCodec.stepped("opacity", MtValue.Number(0.5), 1),
        )
        assertEquals(
            MtValue.Text("center"),
            EdPropValueCodec.cycledChoice(
                "alignment",
                MtValue.Text("start"),
                1,
            ),
        )
    }

    @Test
    fun multiEditMixed() {
        val state =
            EdMultiEditState.of(
                tree(),
                EdSelection(setOf(MtId("ok"), MtId("cancel"))),
                "label",
            )
        assertFalse(state.isUniform)
        assertEquals("Mixed", state.displayText())
    }

    @Test
    fun layoutEstimatorPlacesChildren() {
        val rects =
            EdLayoutEstimator.layout(
                tree(),
                EdRect(0.0, 0.0, 400.0, 800.0),
            )
        assertEquals(6, rects.size)
        assertTrue(rects.getValue(MtId("title")).top < rects.getValue(MtId("row")).top)
        assertTrue(
            rects.getValue(MtId("ok")).left <
                rects.getValue(MtId("cancel")).left,
        )
    }

    @Test
    fun textMeasureWrapEllipsize() {
        val lines =
            EdTextMeasure.wrap(
                "the quick brown fox jumps over",
                16.0,
                80.0,
            )
        assertTrue(lines.size > 1)
        assertTrue(lines.all { EdTextMeasure.measureWidth(it, 16.0) <= 90.0 })
        val short = EdTextMeasure.ellipsize("a very long sentence here", 16.0, 60.0)
        assertTrue(short.endsWith("…"))
        assertTrue(EdTextMeasure.measureWidth(short, 16.0) <= 60.0)
    }

    @Test
    fun flexMathDistributeAndArrange() {
        val sizes =
            EdFlexMath.distribute(
                300.0,
                listOf(50.0, 0.0, 0.0),
                listOf(0.0, 1.0, 2.0),
                10.0,
            )
        assertEquals(50.0, sizes[0])
        assertTrue(abs(sizes.sum() + 20.0 - 300.0) < 1e-9)
        val offsets =
            EdFlexMath.arrangementOffsets(
                300.0,
                listOf(50.0, 50.0),
                "spaceBetween",
            )
        assertEquals(listOf(0.0, 250.0), offsets)
        assertEquals(3, EdFlexMath.adaptiveColumns(320.0, 100.0, 10.0))
    }

    @Test
    fun viewportZoomFitConvert() {
        val viewport = EdViewport(panX = 10.0, panY = 20.0, zoom = 2.0)
        val canvas = viewport.toCanvas(EdPoint(110.0, 120.0))
        assertEquals(EdPoint(50.0, 50.0), canvas)
        assertEquals(EdPoint(110.0, 120.0), viewport.toScreen(canvas))
        val zoomed = viewport.zoomedAt(4.0, EdPoint(110.0, 120.0))
        assertEquals(canvas, zoomed.toCanvas(EdPoint(110.0, 120.0)))
        val fitted =
            EdViewport.IDENTITY.fit(
                EdRect(0.0, 0.0, 400.0, 800.0),
                EdSize(400.0, 800.0),
                0.0,
            )
        assertEquals(1.0, fitted.zoom)
    }

    @Test
    fun templatesSearchInstantiate() {
        assertTrue(EdNodeTemplates.search("button").isNotEmpty())
        assertTrue(EdNodeTemplates.categories().isNotEmpty())
        val template = EdNodeTemplates.template("card-basic")!!
        val node =
            EdNodeTemplates.instantiate(
                template,
                "card",
                setOf(MtId("card")),
            )
        assertTrue(node.id != MtId("card"))
        assertEquals("Card", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun commandsEnablementAndShortcuts() {
        val copy = EdCommands.command("copy")!!
        assertFalse(EdCommands.isEnabled(copy, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                copy,
                EdCommandContext(selectionSize = 1),
            ),
        )
        assertEquals(
            "copy",
            EdCommands.byShortcut("ctrl + c")?.id,
        )
        assertTrue(EdCommands.shortcutConflicts().isEmpty())
        assertTrue(EdCommands.search("align left").isNotEmpty())
    }

    @Test
    fun validationFindsProblems() {
        val bad =
            MtNode(
                MtId("root"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("dup"),
                            "Slider",
                            listOf(
                                MtProp("min", MtValue.Number(10.0)),
                                MtProp("max", MtValue.Number(5.0)),
                            ),
                        ),
                        text("dup", "again"),
                    ),
            )
        val problems = EdValidation.validate(bad)
        assertTrue(problems.any { it.code == "duplicate-id" })
        assertTrue(problems.any { it.code == "slider-range" })
        assertFalse(EdValidation.isValid(bad))
        assertTrue(EdValidation.isValid(tree()))
    }

    @Test
    fun namingSlugUnique() {
        assertEquals("hello-world", EdNaming.slugify("Hello World!"))
        assertTrue(EdNaming.isConventional("my-node-2"))
        assertFalse(EdNaming.isConventional("MyNode"))
        assertEquals(
            MtId("title-2"),
            EdNaming.unique("title", setOf(MtId("title"))),
        )
        assertEquals(
            listOf("Column", "Row", "OK"),
            EdNaming.breadcrumb(tree(), MtId("ok")),
        )
    }

    @Test
    fun layersStateRowsAndDrop() {
        val tree = tree()
        val state = EdLayersState()
        state.expandAll(tree)
        val rows = state.rows(tree, EdSelection(setOf(MtId("ok"))))
        assertEquals(6, rows.size)
        assertTrue(rows.first { it.node.id == MtId("ok") }.selected)
        assertTrue(EdLayerDragDrop.canDrop(tree, MtId("footer"), MtId("row")))
        assertFalse(EdLayerDragDrop.canDrop(tree, MtId("row"), MtId("ok")))
        val op =
            EdLayerDragDrop.dropOp(
                tree,
                MtId("footer"),
                MtId("row"),
                EdLayerDragDrop.DropPosition.INSIDE,
            )!!
        val moved = applied(EdOps.apply(tree, EdOps.capture(tree, op)))
        assertTrue(
            moved.children[1].children.any { it.id == MtId("footer") },
        )
    }

    @Test
    fun gesturesRecognize() {
        val tap =
            EdGestureRecognizer.recognizeSingle(
                listOf(
                    EdPointerSample(0, EdPoint(10.0, 10.0), 0L),
                    EdPointerSample(0, EdPoint(11.0, 10.0), 100L),
                ),
            )!!
        assertEquals(EdGestureKind.TAP, tap.kind)
        val pinch =
            EdGestureRecognizer.recognizeTwoPointer(
                EdPoint(0.0, 0.0),
                EdPoint(100.0, 0.0),
                EdPoint(0.0, 0.0),
                EdPoint(200.0, 0.0),
                200L,
            )
        assertEquals(EdGestureKind.PINCH, pinch.kind)
        assertEquals(2.0, pinch.scale)
        val simplified =
            EdGestureRecognizer.simplifyPath(
                listOf(
                    EdPoint(0.0, 0.0),
                    EdPoint(50.0, 1.0),
                    EdPoint(100.0, 0.0),
                ),
                2.0,
            )
        assertEquals(2, simplified.size)
    }

    @Test
    fun transactionValidation() {
        val transaction =
            EdTransaction(tree())
                .add(EdOps.setText(MtId("title"), "text", "A"))
                .add(EdOp.RemoveNode(MtId("ghost")))
        assertNotNull(transaction.validate())
        assertNull(transaction.build())
        val good =
            EdTransaction(tree())
                .add(EdOps.setText(MtId("title"), "text", "A"))
        assertNotNull(good.build())
    }
}
