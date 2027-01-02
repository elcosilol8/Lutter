package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpRestDeepTest {
    @Test
    public fun scrollAxisClampAndConsume() {
        val axis = DpScrollAxis(viewportSize = 100.0, contentSize = 300.0)
        assertEquals(200.0, axis.maxOffset)
        assertEquals(50.0, axis.scrollBy(50.0))
        assertEquals(150.0, axis.scrollBy(500.0))
        assertTrue(axis.atEnd)
        assertEquals(1.0, axis.fraction)
    }

    @Test
    public fun scrollRevealMinimal() {
        val axis = DpScrollAxis(100.0, 500.0)
        axis.scrollTo(100.0)
        assertEquals(100.0, axis.offsetToReveal(120.0, 150.0))
        assertEquals(200.0, axis.offsetToReveal(250.0, 300.0))
    }

    @Test
    public fun nestedScrollChildFirst() {
        val child = DpScrollAxis(100.0, 150.0)
        val parent = DpScrollAxis(100.0, 300.0)
        val result = DpNestedScroll.childFirst(80.0, child, parent)
        assertEquals(50.0, result.childConsumed)
        assertEquals(30.0, result.parentConsumed)
        assertEquals(0.0, result.leftover)
    }

    @Test
    public fun nestedScrollParentFirstCollapsing() {
        val child = DpScrollAxis(100.0, 500.0)
        val parent = DpScrollAxis(56.0, 112.0)
        val result = DpNestedScroll.parentFirst(80.0, child, parent)
        assertEquals(56.0, result.parentConsumed)
        assertEquals(24.0, result.childConsumed)
    }

    @Test
    public fun snapTargetVelocityAdvances() {
        val points = listOf(0.0, 200.0, 400.0)
        assertEquals(200.0, DpSnapper.snapTarget(210.0, 0.0, points))
        assertEquals(400.0, DpSnapper.snapTarget(210.0, 900.0, points))
    }

    @Test
    public fun scrollbarThumbGeometry() {
        val (start, length) = DpScrollbar.thumb(200.0, 100.0, 400.0, 150.0)
        assertEquals(50.0, length)
        assertEquals(75.0, start)
        assertEquals(150.0, DpScrollbar.offsetForThumb(start, 200.0, 100.0, 400.0), 0.001)
    }

    @Test
    public fun pullToRefreshArms() {
        val pull = DpPullToRefresh(threshold = 60.0)
        pull.onPull(200.0, 600.0)
        assertTrue(pull.armed)
        assertTrue(pull.onRelease())
        assertTrue(pull.refreshing)
        pull.complete()
        assertFalse(pull.refreshing)
    }

    @Test
    public fun virtualListWindow() {
        val list = DpVirtualList(List(100) { 50.0 })
        assertEquals(5000.0, list.totalSize)
        assertEquals(10, list.indexAt(520.0))
        val window = list.window(500.0, 200.0, overscan = 2)
        assertEquals(8, window.first)
        assertEquals(16, window.last)
    }

    @Test
    public fun virtualListVariableSizes() {
        val list = DpVirtualList(listOf(10.0, 100.0, 10.0), gap = 5.0)
        assertEquals(130.0, list.totalSize)
        assertEquals(120.0, list.itemStart(2))
        assertEquals(1, list.indexAt(50.0))
    }

    @Test
    public fun stickyHeaderPush() {
        val sections = listOf(DpStickyHeaders.Section("a", 40.0, 200.0), DpStickyHeaders.Section("b", 40.0, 200.0))
        val stuck = DpStickyHeaders.stuckAt(sections, 180.0)!!
        assertEquals("a", stuck.first)
        assertEquals(-20.0, stuck.second)
        assertEquals("b", DpStickyHeaders.stuckAt(sections, 250.0)!!.first)
    }

    @Test
    public fun matrixComposeInverse() {
        val matrix = DpMatrix.translate(10.0, 20.0) * DpMatrix.scale(2.0)
        assertEquals(MtOffset(30.0, 60.0), matrix.apply(MtOffset(10.0, 20.0)))
        val inverse = matrix.inverse()!!
        assertEquals(MtOffset(10.0, 20.0), inverse.apply(MtOffset(30.0, 60.0)))
    }

    @Test
    public fun matrixRotateQuarter() {
        val rotated = DpMatrix.rotate(kotlin.math.PI / 2.0).apply(MtOffset(10.0, 0.0))
        assertEquals(0.0, rotated.x, 0.001)
        assertEquals(10.0, rotated.y, 0.001)
    }

    @Test
    public fun matrixSingularInverseNull() {
        assertNull(DpMatrix.scale(0.0).inverse())
    }

    @Test
    public fun hitTestThroughScale() {
        val child = DpHitNode("child", MtRect(0.0, 0.0, 50.0, 50.0))
        val root =
            DpHitNode(
                "root",
                MtRect(0.0, 0.0, 100.0, 100.0),
                transform = DpMatrix.scale(2.0),
                children = listOf(child),
            )
        assertEquals("child", DpHitTester.hitTest(root, MtOffset(60.0, 60.0)))
        assertEquals("root", DpHitTester.hitTest(root, MtOffset(150.0, 150.0)))
    }

    @Test
    public fun hitTestRoundedCornerRejects() {
        val node = DpHitNode("card", MtRect(0.0, 0.0, 100.0, 100.0), cornerRadius = 20.0)
        assertNull(DpHitTester.hitTest(node, MtOffset(2.0, 2.0)))
        assertEquals("card", DpHitTester.hitTest(node, MtOffset(50.0, 50.0)))
    }

    @Test
    public fun pointerTrackerHoverDiff() {
        val tracker = DpPointerTracker()
        val first = tracker.updateHover(listOf("child", "root"))
        assertEquals(setOf("child", "root"), first.first)
        val second = tracker.updateHover(listOf("root"))
        assertEquals(setOf("child"), second.second)
    }

    @Test
    public fun textGreedyWrap() {
        val metrics = DpFontMetrics(size = 10.0)
        val lines = DpTextLayouter.breakGreedy("one two three four five", metrics, 60.0)
        assertTrue(lines.size >= 2)
        for (line in lines) assertTrue(metrics.measure(line) <= 60.0 || !line.contains(" "))
    }

    @Test
    public fun textBalancedWrapEven() {
        val metrics = DpFontMetrics(size = 10.0)
        val lines = DpTextLayouter.breakBalanced("aaaa bbbb cccc dddd", metrics, 55.0)
        assertEquals(2, lines.size)
    }

    @Test
    public fun textEllipsize() {
        val metrics = DpFontMetrics(size = 10.0)
        val result = DpTextLayouter.ellipsize("a very long piece of text", metrics, 50.0)
        assertTrue(result.endsWith("…"))
        assertTrue(metrics.measure(result) <= 50.0)
    }

    @Test
    public fun textLayoutMaxLinesTruncates() {
        val metrics = DpFontMetrics(size = 10.0)
        val result = DpTextLayouter.layout("one two three four five six seven", metrics, 50.0, maxLines = 2)
        assertEquals(2, result.lineCount)
        assertTrue(result.truncated)
    }

    @Test
    public fun textAlignCenterOffset() {
        val metrics = DpFontMetrics(size = 10.0)
        val result = DpTextLayouter.layout("hi", metrics, 100.0, align = DpTextAlign.Center)
        assertTrue(result.lines[0].startOffset > 30.0)
    }

    @Test
    public fun textIntrinsics() {
        val metrics = DpFontMetrics(size = 10.0)
        val intrinsics = DpTextLayouter.intrinsics("hello world", metrics)
        assertTrue(intrinsics.maxWidth > intrinsics.minWidth)
        assertTrue(intrinsics.baseline != null)
    }

    @Test
    public fun textEditorInsertDeleteUndo() {
        val editor = DpTextEditor("hello")
        editor.insert(" world")
        assertEquals("hello world", editor.text)
        editor.deleteWordBackward()
        assertEquals("hello ", editor.text)
        editor.undo()
        assertEquals("hello world", editor.text)
    }

    @Test
    public fun textEditorSelectionReplace() {
        val editor = DpTextEditor("hello world")
        editor.selectWordAt(7)
        assertEquals("world", editor.selectedText)
        editor.insert("there")
        assertEquals("hello there", editor.text)
    }

    @Test
    public fun formFieldValidationLifecycle() {
        val scope = DpReactiveScope("t")
        val field = DpFormField("email", "", listOf(DpValidators.emailLike), scope)
        field.set("nope")
        assertNull(field.visibleError)
        field.markTouched()
        assertTrue(field.visibleError != null)
        field.set("a@b.co")
        assertTrue(field.valid)
        assertTrue(field.dirty)
    }

    @Test
    public fun formSubmitGating() {
        val scope = DpReactiveScope("t")
        val form = DpForm()
        val name = form.add(DpFormField("name", "", listOf(DpValidators.requiredText), scope))
        var submitted = false
        assertTrue(form.submit { submitted = true }.isNotEmpty())
        assertFalse(submitted)
        name.set("Ana")
        assertTrue(form.submit { submitted = true }.isEmpty())
        assertTrue(submitted)
    }

    @Test
    public fun historyUndoRedoCoalesce() {
        val history = DpHistory("a")
        history.push("ab", label = "type", timestampMs = 0L)
        history.push("abc", label = "type", timestampMs = 100L)
        assertEquals(1, history.undoDepth)
        assertEquals("a", history.undo())
        assertEquals("abc", history.redo())
    }

    @Test
    public fun historyTransactionGroups() {
        val history = DpHistory(0)
        history.transaction {
            history.push(1)
            history.push(2)
            history.push(3)
        }
        assertEquals(1, history.undoDepth)
        assertEquals(0, history.undo())
    }

    @Test
    public fun selectionRangeAndToggle() {
        val selection = DpSelectionModel()
        val ids = listOf("a", "b", "c", "d")
        selection.selectOnly("b")
        selection.selectRange("d", ids)
        assertEquals(setOf("b", "c", "d"), selection.selectedIds())
        selection.toggle("c")
        assertEquals(setOf("b", "d"), selection.selectedIds())
    }

    @Test
    public fun dragDropInsertionIndex() {
        val session = DpDragDropSession("item-1")
        session.onMove(MtOffset(10.0, 10.0))
        session.onMove(MtOffset(10.0, 75.0))
        assertTrue(session.active)
        val items =
            listOf(
                MtRect(0.0, 0.0, 100.0, 50.0),
                MtRect(0.0, 50.0, 100.0, 100.0),
                MtRect(
                    0.0,
                    100.0,
                    100.0,
                    150.0,
                ),
            )
        session.updateHover(listOf("list" to MtRect(0.0, 0.0, 100.0, 150.0)), items)
        assertEquals(1, session.insertionIndex)
        assertEquals(listOf("b", "a", "c"), session.reorder(listOf("a", "b", "c"), 0, 2))
    }

    @Test
    public fun frameSchedulerBudgetDefers() {
        val scheduler = DpFrameScheduler(budgetMs = 5.0)
        val ran = mutableListOf<String>()
        scheduler.schedule("a", priority = 0, estimatedCostMs = 4.0) { ran += "a" }
        scheduler.schedule("b", priority = 1, estimatedCostMs = 4.0) { ran += "b" }
        assertEquals(1, scheduler.runFrame(0.0))
        assertEquals(listOf("a"), ran)
        assertEquals(1, scheduler.pendingCount)
        scheduler.runFrame(16.7)
        assertEquals(listOf("a", "b"), ran)
    }

    @Test
    public fun listDiffInsertRemoveChange() {
        val old = listOf("a", "b", "c")
        val new = listOf("a", "x", "c", "d")
        val edits = DpListDiffer.diff(old, new) { it }
        assertEquals(new, DpListDiffer.apply(old, edits))
    }

    @Test
    public fun listDiffContentChange() {
        data class Row(
            val id: Int,
            val label: String,
        )
        val old = listOf(Row(1, "a"), Row(2, "b"))
        val new = listOf(Row(1, "a"), Row(2, "B"))
        val edits = DpListDiffer.diff(old, new) { it.id }
        assertEquals(1, edits.size)
        assertTrue(edits[0] is DpListEdit.Change)
        assertEquals(new, DpListDiffer.apply(old, edits))
    }

    @Test
    public fun listDiffReorderRoundTrip() {
        val old = listOf("a", "b", "c", "d")
        val new = listOf("d", "a", "c")
        val edits = DpListDiffer.diff(old, new) { it }
        assertEquals(new, DpListDiffer.apply(old, edits))
    }

    @Test
    public fun paginatorFlow() {
        val paginator = DpPaginator<String>(pageSize = 2)
        assertTrue(paginator.beginLoad())
        assertFalse(paginator.beginLoad())
        paginator.completeLoad(listOf("a", "b"))
        assertFalse(paginator.endReached)
        assertTrue(paginator.shouldPrefetch(1))
        paginator.beginLoad()
        paginator.completeLoad(listOf("c"))
        assertTrue(paginator.endReached)
        assertEquals(3, paginator.itemCount)
    }

    @Test
    public fun pagerStateSettle() {
        val pager = DpPagerState(pageCount = 5)
        pager.onScroll(260.0, 200.0)
        assertEquals(1, pager.currentPage)
        assertEquals(0.3, pager.pageOffsetFraction, 0.001)
        assertEquals(2, pager.settleTarget(900.0))
        assertEquals(1, pager.settleTarget(0.0))
    }

    @Test
    public fun diagnosticsStats() {
        val diagnostics = DpDiagnostics()
        repeat(10) { diagnostics.recordFrame(10.0) }
        diagnostics.recordFrame(50.0)
        assertEquals(1, diagnostics.jankFrames())
        assertTrue(diagnostics.fps() > 50.0)
        diagnostics.increment("layouts", 3L)
        assertEquals(3L, diagnostics.counter("layouts"))
    }

    @Test
    public fun querySearchRanking() {
        val items = listOf("banana", "apple pie", "pineapple", "apricot")
        val results = DpQuery.search(items, "ap") { it }
        assertEquals("apple pie", results.first())
        assertFalse(results.contains("banana"))
    }

    @Test
    public fun querySortMultiKey() {
        val items = listOf("b" to 2, "a" to 2, "c" to 1)
        val keys: List<Pair<(Pair<String, Int>) -> Comparable<*>, Boolean>> =
            listOf(
                {
                    p: Pair<
                        String,
                        Int,
                    >,
                    ->
                    p.second
                } to true,
                { p: Pair<String, Int> -> p.first } to true,
            )
        val sorted = DpQuery.sortByKeys(items, keys)
    }

    @Test
    public fun queryPaginate() {
        val items = (1..25).toList()
        assertEquals(3, DpQuery.pageCount(25, 10))
        assertEquals(listOf(21, 22, 23, 24, 25), DpQuery.paginate(items, 2, 10))
    }
}
