package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Boundary conditions across the editor logic: empty inputs, single
 * items, extreme zoom, zero sizes and degenerate geometry must behave
 * predictably instead of crashing the canvas.
 */
class EdgeCasesTest {
    @Test
    fun emptySelectionOperationsAreSafe() {
        val state = MtSelectionState.EMPTY
        assertNull(state.primary)
        assertNull(state.bounds(emptyList()))
        assertEquals(state, state.clear())
        assertEquals(state, state.undoSelection())
        assertEquals(state, state.redoSelection())
        assertNull(state.nextInStack())
    }

    @Test
    fun emptyTreeQueriesAreSafe() {
        assertTrue(MtPicker.candidatesAt(emptyList(), MtPoint.ZERO).isEmpty())
        assertNull(MtPicker.cycleAt(emptyList(), MtPoint.ZERO, null))
        assertTrue(MtPicker.ancestry(emptyList(), MtId("x")).isEmpty())
        assertTrue(MtPicker.marquee(emptyList(), MtRect(0.0, 0.0, 10.0, 10.0)).isEmpty())
        assertTrue(MtSelectionQueries.invert(emptyList(), emptySet()).isEmpty())
    }

    @Test
    fun viewportExtremesStayFinite() {
        var viewport = MtViewport.IDENTITY
        repeat(50) { viewport = viewport.zoomStep(1, MtPoint(400.0, 300.0)) }
        assertEquals(MtViewport.MAX_SCALE, viewport.scale)
        assertTrue(viewport.offsetX.isFinite())
        repeat(100) { viewport = viewport.zoomStep(-1, MtPoint(400.0, 300.0)) }
        assertEquals(MtViewport.MIN_SCALE, viewport.scale)
        assertTrue(viewport.offsetY.isFinite())
    }

    @Test
    fun zoomToFitDegenerateContent() {
        val viewport = MtViewport.IDENTITY
        assertEquals(
            viewport,
            viewport.zoomToFit(MtRect(0.0, 0.0, 0.0, 0.0), MtSize(800.0, 600.0)),
        )
        assertEquals(
            viewport,
            viewport.zoomToFit(MtRect(0.0, 0.0, 100.0, 100.0), MtSize.ZERO),
        )
    }

    @Test
    fun gridWithOriginOffset() {
        val grid = MtGridConfig(spacing = 10.0, originX = 5.0, originY = 5.0)
        assertEquals(15.0, grid.snap(16.0, grid.originX))
        assertEquals(5.0, grid.snap(7.0, grid.originX))
        val lines = grid.verticalLines(MtRect(0.0, 0.0, 50.0, 50.0), 1.0)
        assertTrue(lines.all { (it - 5.0) % 10.0 == 0.0 || it < 5.0 })
    }

    @Test
    fun rulerAtExtremeZoom() {
        val zoomedIn = MtRuler.ticks(scale = 16.0, offset = 0.0, viewLength = 800.0)
        assertTrue(zoomedIn.isNotEmpty())
        assertTrue(zoomedIn.size < 2000)
        val zoomedOut = MtRuler.ticks(scale = 0.05, offset = 0.0, viewLength = 800.0)
        assertTrue(zoomedOut.isNotEmpty())
        assertTrue(zoomedOut.filter { it.major }.size >= 2)
    }

    @Test
    fun singleChildArrangements() {
        for (arrangement in MtArrangement.entries) {
            val spacing =
                MtAutoLayoutSolver.arrangementSpacing(
                    arrangement,
                    free = 100.0,
                    count = 1,
                    gap = 8.0,
                )
            assertTrue(spacing.leading >= 0.0, arrangement.name)
            assertTrue(spacing.between >= 8.0, arrangement.name)
        }
        val empty =
            MtAutoLayoutSolver.arrangementSpacing(
                MtArrangement.CENTER,
                free = 100.0,
                count = 0,
                gap = 8.0,
            )
        assertEquals(0.0, empty.leading)
    }

    @Test
    fun solverWithNoChildren() {
        val root =
            MtLayoutNode(
                id = MtId("root"),
                kind = "Column",
                layout = MtAutoLayout(direction = MtLayoutDirection.VERTICAL),
                widthSizing = MtAxisSizing.fill(),
                heightSizing = MtAxisSizing.fill(),
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 640.0))
        assertEquals(1, result.placed.size)
        assertFalse(result.hasOverflow)
    }

    @Test
    fun solverWithZeroAvailableSize() {
        val root = MtLayoutPresets.login()
        val result = MtAutoLayoutSolver.solve(root, MtSize(0.0, 0.0))
        assertTrue(result.placed.isNotEmpty())
        for (placed in result.placed) {
            assertTrue(placed.rect.width >= 0.0)
            assertTrue(placed.rect.height >= 0.0)
        }
    }

    @Test
    fun textMeasureEmptyAndNewlines() {
        assertEquals(listOf(""), MtTextMeasure.wrap("", 14.0, 100.0))
        val lines = MtTextMeasure.wrap("one\ntwo\nthree", 14.0, 500.0)
        assertEquals(3, lines.size)
        assertEquals(0.0, MtTextMeasure.textWidth("", 14.0))
        assertEquals("…", MtTextMeasure.ellipsize("hello", 14.0, 1.0))
    }

    @Test
    fun handleDragZeroDelta() {
        val rect = MtRect(0.0, 0.0, 100.0, 80.0)
        for (handle in MtHandle.entries) {
            assertEquals(rect, MtHandles.drag(rect, handle, MtPoint.ZERO))
        }
    }

    @Test
    fun snapWithNoLinesAndNoGrid() {
        val moving = MtRect(13.0, 17.0, 50.0, 50.0)
        val result = MtSnapEngine.snapRect(moving, emptyList(), null, 6.0)
        assertEquals(moving, result.rect)
        assertFalse(result.didSnap)
    }

    @Test
    fun previewMatrixSingleConfig() {
        val matrix =
            MtPreviewMatrix.build(
                targets = listOf(MtTarget.FLUTTER),
                devices = listOf(MtDevicePresets.byId("pixel-8")!!),
                budget = 1,
            )
        assertEquals(1, matrix.size)
        assertFalse(matrix.wasTruncated)
        assertEquals("1 configurations", matrix.summary())
    }

    @Test
    fun diagnosticBoardEmptyState() {
        val board = MtDiagnosticBoard()
        assertEquals("No diagnostics", board.statusLine())
        assertFalse(board.blocksExport)
        assertTrue(board.visible.isEmpty())
        assertNull(board.worstFor(MtTarget.FLUTTER))
    }

    @Test
    fun lossBoardEmptyState() {
        val board = MtLossBoard()
        assertTrue(board.isLossless(MtTarget.FLUTTER))
        assertEquals(
            "Flutter: lossless",
            board.summaryLine(MtTarget.FLUTTER),
        )
        assertEquals(1.0, board.fidelity(MtTarget.FLUTTER, 0))
    }

    @Test
    fun fuzzyEmptyQueryMatchesEverything() {
        assertEquals(0, MtFuzzy.score("", "anything"))
        assertTrue(MtFuzzy.matches("", "anything"))
        assertNull(MtFuzzy.score("z", ""))
        val ranked = MtFuzzy.rank("", listOf("b", "a")) { it }
        assertEquals(listOf("b", "a"), ranked)
    }

    @Test
    fun colorMathBoundaries() {
        assertEquals(0xFF000000L, MtColorMath.parseHex("#000"))
        assertEquals(0xFFFFFFFFL, MtColorMath.parseHex("#FFFFFF"))
        assertTrue(MtColorMath.isDark(0xFF000000L))
        assertFalse(MtColorMath.isDark(0xFFFFFFFFL))
        val adjusted = MtColorMath.adjustLightness(0xFF808080L, 1.0)
        assertEquals(0xFFFFFFFFL, adjusted)
        val darkened = MtColorMath.adjustLightness(0xFF808080L, -1.0)
        assertEquals(0xFF000000L, darkened)
    }

    @Test
    fun rectDegenerateCases() {
        val point = MtRect(10.0, 10.0, 0.0, 0.0)
        assertTrue(point.isEmpty)
        assertEquals(0.0, point.area)
        assertNull(point.intersection(MtRect(20.0, 20.0, 10.0, 10.0)))
        assertEquals(
            MtRect(10.0, 10.0, 20.0, 20.0),
            point.union(MtRect(20.0, 20.0, 10.0, 10.0)),
        )
        assertTrue(abs(point.distanceTo(MtPoint(13.0, 14.0)) - 5.0) < 0.001)
    }

    @Test
    fun gestureClassifierCancelResets() {
        var classifier = MtGestureClassifier()
        val (down, _) =
            classifier.onEvent(
                MtPointerEvent(1, MtPointerEventKind.DOWN, MtPoint(0.0, 0.0), 0L),
            )
        classifier = down
        assertTrue(classifier.isTracking)
        val (cancelled, kind) =
            classifier.onEvent(
                MtPointerEvent(1, MtPointerEventKind.CANCEL, MtPoint(0.0, 0.0), 50L),
            )
        assertFalse(cancelled.isTracking)
        assertEquals(MtGestureKind.NONE, kind)
    }

    @Test
    fun undoHistoryEmptyUndoRedo() {
        val history = MtUndoHistory.of("x")
        assertEquals(history, history.undo())
        assertEquals(history, history.redo())
        assertNull(history.undoLabel)
    }

    @Test
    fun clipboardEmptyAndGarbage() {
        assertFalse(MtClipboard.isClipboardText(""))
        assertFalse(MtClipboard.isClipboardText("hello"))
        val parsed = MtClipboard.parse(MtClipboard.HEADER + "\n  orphan")
        assertTrue(parsed.nodes.isNotEmpty() || parsed.problems.isNotEmpty())
    }

    @Test
    fun workspaceLayoutExtremeWindow() {
        val layout = MtWorkspaceLayout()
        val tiny = layout.canvasRect(MtSize(100.0, 100.0))
        assertTrue(tiny.width >= MtWorkspaceLayout.MIN_CANVAS_WIDTH)
        assertTrue(tiny.height >= MtWorkspaceLayout.MIN_CANVAS_HEIGHT)
    }
}
