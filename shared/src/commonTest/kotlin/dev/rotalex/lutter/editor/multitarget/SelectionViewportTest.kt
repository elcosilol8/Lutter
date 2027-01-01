package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun hit(
    id: String,
    kind: String,
    rect: MtRect,
    depth: Int,
    order: Int,
    parent: String? = null,
): MtHitNode =
    MtHitNode(
        id = MtId(id),
        kind = kind,
        bounds = rect,
        depth = depth,
        paintOrder = order,
        parentId = parent?.let { MtId(it) },
    )

private fun sampleTree(): List<MtHitNode> =
    listOf(
        hit("root", "Column", MtRect(0.0, 0.0, 360.0, 640.0), 0, 0),
        hit("card", "Card", MtRect(16.0, 16.0, 328.0, 200.0), 1, 1, "root"),
        hit("title", "Text", MtRect(32.0, 32.0, 200.0, 24.0), 2, 2, "card"),
        hit("button", "Button", MtRect(32.0, 120.0, 120.0, 48.0), 2, 3, "card"),
        hit("label", "Text", MtRect(48.0, 132.0, 80.0, 24.0), 3, 4, "button"),
        hit("footer", "Text", MtRect(16.0, 600.0, 200.0, 20.0), 1, 5, "root"),
    )

class SelectionTest {
    @Test
    fun pickChoosesDeepestNode() {
        val result = MtPicker.pick(sampleTree(), MtPoint(60.0, 140.0))
        assertEquals(MtId("label"), result.chosen?.id)
        assertEquals(4, result.candidateCount)
        assertFalse(result.ambiguous)
    }

    @Test
    fun pickEmptyAreaReturnsNoHit() {
        val result = MtPicker.pick(sampleTree(), MtPoint(1000.0, 1000.0))
        assertFalse(result.hasHit)
        assertNull(result.chosen)
    }

    @Test
    fun pickStrategiesDiffer() {
        val nodes = sampleTree()
        val point = MtPoint(60.0, 140.0)
        assertEquals(
            MtId("label"),
            MtPicker.pick(nodes, point, MtPickStrategy.SMALLEST).chosen?.id,
        )
        assertEquals(
            MtId("label"),
            MtPicker.pick(nodes, point, MtPickStrategy.TOPMOST).chosen?.id,
        )
        val cardPoint = MtPoint(300.0, 200.0)
        assertEquals(
            MtId("card"),
            MtPicker.pick(nodes, cardPoint, MtPickStrategy.DEEPEST).chosen?.id,
        )
    }

    @Test
    fun ambiguousSiblingsAreReported() {
        val nodes =
            listOf(
                hit("root", "Box", MtRect(0.0, 0.0, 200.0, 200.0), 0, 0),
                hit("a", "Box", MtRect(0.0, 0.0, 100.0, 100.0), 1, 1, "root"),
                hit("b", "Box", MtRect(2.0, 2.0, 100.0, 100.0), 1, 2, "root"),
            )
        val result = MtPicker.pick(nodes, MtPoint(50.0, 50.0))
        assertTrue(result.ambiguous)
        assertEquals(2, result.alternatives.size)
    }

    @Test
    fun cycleThroughStackWraps() {
        val nodes = sampleTree()
        val point = MtPoint(60.0, 140.0)
        var current = MtPicker.cycleAt(nodes, point, null)
        assertEquals(MtId("label"), current?.id)
        current = MtPicker.cycleAt(nodes, point, current?.id)
        assertEquals(MtId("button"), current?.id)
        current = MtPicker.cycleAt(nodes, point, current?.id)
        assertEquals(MtId("card"), current?.id)
        current = MtPicker.cycleAt(nodes, point, current?.id)
        assertEquals(MtId("root"), current?.id)
        current = MtPicker.cycleAt(nodes, point, current?.id)
        assertEquals(MtId("label"), current?.id)
    }

    @Test
    fun lockedAndHiddenNodesAreNotSelectable() {
        val nodes =
            sampleTree().map {
                if (it.id == MtId("label")) it.copy(locked = true) else it
            }
        val result = MtPicker.pick(nodes, MtPoint(60.0, 140.0))
        assertEquals(MtId("button"), result.chosen?.id)
    }

    @Test
    fun ancestryAndBreadcrumbs() {
        val nodes = sampleTree()
        val chain = MtPicker.ancestry(nodes, MtId("label"))
        assertEquals(
            listOf("root", "card", "button", "label"),
            chain.map { it.id.value },
        )
        val crumbs = mtBreadcrumbs(nodes, MtId("label"))
        assertEquals(4, crumbs.size)
        assertTrue(crumbs.last().isCurrent)
        assertFalse(crumbs.first().isCurrent)
    }

    @Test
    fun siblingNavigationWraps() {
        val nodes = sampleTree()
        assertEquals(
            MtId("button"),
            MtPicker.siblingStep(nodes, MtId("title"), 1)?.id,
        )
        assertEquals(
            MtId("title"),
            MtPicker.siblingStep(nodes, MtId("button"), 1)?.id,
        )
        assertEquals(MtId("card"), MtPicker.parentOf(nodes, MtId("title"))?.id)
        assertEquals(MtId("title"), MtPicker.firstChildOf(nodes, MtId("card"))?.id)
    }

    @Test
    fun marqueeExcludesContainingRoot() {
        val nodes = sampleTree()
        val selected = MtPicker.marquee(nodes, MtRect(0.0, 0.0, 200.0, 250.0))
        val ids = selected.map { it.id.value }
        assertTrue("card" in ids)
        assertTrue("title" in ids)
        assertFalse("root" in ids)
        val contained =
            MtPicker
                .marquee(
                    nodes,
                    MtRect(0.0, 0.0, 200.0, 250.0),
                    fullyContained = true,
                ).map { it.id.value }
        assertFalse("card" in contained)
        assertTrue("button" in contained)
    }

    @Test
    fun pruneDescendantsKeepsRootsOnly() {
        val nodes = sampleTree()
        val pruned =
            MtPicker.pruneDescendants(
                nodes,
                setOf(MtId("card"), MtId("title"), MtId("footer")),
            )
        assertEquals(setOf(MtId("card"), MtId("footer")), pruned)
        assertTrue(MtPicker.isAncestor(nodes, MtId("card"), MtId("label")))
        assertFalse(MtPicker.isAncestor(nodes, MtId("label"), MtId("card")))
    }

    @Test
    fun selectionModesCombine() {
        var state = MtSelectionState.EMPTY.select(MtId("a"))
        state = state.add(MtId("b"))
        assertEquals(listOf(MtId("a"), MtId("b")), state.selected)
        state = state.toggle(MtId("a"))
        assertEquals(listOf(MtId("b")), state.selected)
        state = state.toggle(MtId("c"))
        assertEquals(listOf(MtId("b"), MtId("c")), state.selected)
        state = state.deselect(MtId("b"))
        assertEquals(listOf(MtId("c")), state.selected)
        assertEquals(MtId("c"), state.primary)
    }

    @Test
    fun selectionHistoryUndoRedo() {
        var state =
            MtSelectionState.EMPTY
                .select(MtId("a"))
                .select(MtId("b"))
                .select(MtId("c"))
        assertTrue(state.canUndoSelection)
        state = state.undoSelection()
        assertEquals(MtId("b"), state.primary)
        state = state.undoSelection()
        assertEquals(MtId("a"), state.primary)
        state = state.redoSelection()
        assertEquals(MtId("b"), state.primary)
        state = state.select(MtId("z"))
        assertFalse(state.canRedoSelection)
    }

    @Test
    fun pickRecordingEnablesStackCycling() {
        val nodes = sampleTree()
        val result = MtPicker.pick(nodes, MtPoint(60.0, 140.0))
        val state = MtSelectionState.EMPTY.withPick(result)
        assertEquals(MtId("label"), state.primary)
        assertTrue(state.shouldCycle(MtPoint(61.0, 141.0)))
        assertFalse(state.shouldCycle(MtPoint(200.0, 200.0)))
        assertEquals(MtId("button"), state.nextInStack())
    }

    @Test
    fun retainExistingDropsDeletedNodes() {
        val state =
            MtSelectionState.EMPTY
                .selectAll(listOf(MtId("a"), MtId("b"), MtId("c")))
                .retainExisting(setOf(MtId("a"), MtId("c")))
        assertEquals(listOf(MtId("a"), MtId("c")), state.selected)
    }

    @Test
    fun selectionQueries() {
        val nodes = sampleTree()
        assertEquals(3, MtSelectionQueries.sameKind(nodes, "Text").size)
        assertEquals(
            3,
            MtSelectionQueries.sameKindAs(nodes, MtId("title")).size,
        )
        val inverted = MtSelectionQueries.invert(nodes, setOf(MtId("root")))
        assertEquals(5, inverted.size)
        assertEquals(
            listOf(MtId("card")),
            MtSelectionQueries.expandToParents(nodes, setOf(MtId("title"))),
        )
        val description =
            MtSelectionQueries.describe(
                nodes,
                setOf(MtId("title"), MtId("footer"), MtId("button")),
            )
        assertTrue(description.contains("3 selected"))
        assertTrue(description.contains("2 Text"))
    }

    @Test
    fun hoverOutlineOnlyWhenNotSelected() {
        val nodes = sampleTree()
        val hover = MtHoverState().update(nodes, MtPoint(60.0, 40.0))
        assertEquals(MtId("title"), hover.hoveredId)
        assertTrue(hover.shouldOutline(MtSelectionState.EMPTY))
        assertFalse(
            hover.shouldOutline(MtSelectionState.EMPTY.select(MtId("title"))),
        )
    }
}

class ViewportTest {
    @Test
    fun coordinateRoundTrip() {
        val viewport = MtViewport(2.0, 100.0, 50.0)
        val canvas = MtPoint(30.0, 40.0)
        val screen = viewport.canvasToScreen(canvas)
        assertEquals(MtPoint(160.0, 130.0), screen)
        assertEquals(canvas, viewport.screenToCanvas(screen))
    }

    @Test
    fun zoomKeepsAnchorFixed() {
        val viewport = MtViewport(1.0, 0.0, 0.0)
        val anchor = MtPoint(200.0, 150.0)
        val zoomed = viewport.zoomTo(2.0, anchor)
        val anchorCanvasBefore = viewport.screenToCanvas(anchor)
        val anchorCanvasAfter = zoomed.screenToCanvas(anchor)
        assertTrue(abs(anchorCanvasBefore.x - anchorCanvasAfter.x) < 0.001)
        assertTrue(abs(anchorCanvasBefore.y - anchorCanvasAfter.y) < 0.001)
    }

    @Test
    fun zoomClampsToRange() {
        val viewport = MtViewport.IDENTITY
        assertEquals(
            MtViewport.MAX_SCALE,
            viewport.zoomTo(1000.0, MtPoint.ZERO).scale,
        )
        assertEquals(
            MtViewport.MIN_SCALE,
            viewport.zoomTo(0.0001, MtPoint.ZERO).scale,
        )
        assertTrue(viewport.zoomTo(16.0, MtPoint.ZERO).isAtMaxZoom)
    }

    @Test
    fun presetZoomSteps() {
        var viewport = MtViewport.IDENTITY
        viewport = viewport.zoomToNextPreset(MtPoint.ZERO)
        assertEquals(1.5, viewport.scale)
        viewport = viewport.zoomToNextPreset(MtPoint.ZERO)
        assertEquals(2.0, viewport.scale)
        viewport = viewport.zoomToPreviousPreset(MtPoint.ZERO)
        assertEquals(1.5, viewport.scale)
    }

    @Test
    fun zoomToFitCentersContent() {
        val content = MtRect(0.0, 0.0, 360.0, 640.0)
        val viewport =
            MtViewport.IDENTITY.zoomToFit(
                content,
                MtSize(800.0, 600.0),
                padding = 20.0,
            )
        val screen = viewport.canvasToScreen(content)
        assertTrue(screen.width <= 760.0)
        assertTrue(screen.height <= 560.0)
        assertTrue(abs(screen.centerX - 400.0) < 0.5)
        assertTrue(abs(screen.centerY - 300.0) < 0.5)
        assertTrue(viewport.scale <= 1.0)
    }

    @Test
    fun ensureVisiblePansMinimum() {
        val viewport = MtViewport.IDENTITY
        val content = MtRect(900.0, 100.0, 100.0, 100.0)
        val adjusted = viewport.ensureVisible(content, MtSize(800.0, 600.0))
        val screen = adjusted.canvasToScreen(content)
        assertTrue(screen.right <= 800.0 - 24.0 + 0.5)
        val already = MtRect(100.0, 100.0, 100.0, 100.0)
        assertEquals(viewport, viewport.ensureVisible(already, MtSize(800.0, 600.0)))
    }

    @Test
    fun clampPanKeepsContentReachable() {
        val viewport = MtViewport(1.0, -5000.0, 0.0)
        val content = MtRect(0.0, 0.0, 360.0, 640.0)
        val clamped = viewport.clampPan(content, MtSize(800.0, 600.0))
        val screen = clamped.canvasToScreen(content)
        assertTrue(screen.right >= 80.0 - 0.5)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val viewport = MtViewport(1.5, 12.25, -40.5)
        val decoded = MtViewport.decode(viewport.encode())
        assertEquals(1.5, decoded.scale)
        assertEquals(12.25, decoded.offsetX)
        assertEquals(MtViewport.IDENTITY, MtViewport.decode("junk"))
    }

    @Test
    fun pinchZoomScalesAroundCentroid() {
        val start = MtViewport.IDENTITY
        var gesture =
            MtPinchGesture().begin(
                start,
                listOf(MtPoint(100.0, 100.0), MtPoint(200.0, 100.0)),
            )
        val (next, viewport) =
            gesture.update(
                start,
                listOf(MtPoint(50.0, 100.0), MtPoint(250.0, 100.0)),
            )
        gesture = next
        assertEquals(2.0, viewport.scale, 0.001)
        assertEquals(2.0, gesture.scaleChange, 0.001)
        assertTrue(gesture.suppressesClick)
    }

    @Test
    fun pinchPanMovesWithCentroid() {
        val start = MtViewport.IDENTITY
        val gesture =
            MtPinchGesture().begin(
                start,
                listOf(MtPoint(100.0, 100.0), MtPoint(200.0, 100.0)),
            )
        val (_, viewport) =
            gesture.update(
                start,
                listOf(MtPoint(130.0, 120.0), MtPoint(230.0, 120.0)),
            )
        assertEquals(1.0, viewport.scale, 0.001)
        assertEquals(30.0, viewport.offsetX, 0.001)
        assertEquals(20.0, viewport.offsetY, 0.001)
    }

    @Test
    fun singlePointerPanAndPointerCountChange() {
        val start = MtViewport.IDENTITY
        var gesture = MtPinchGesture().begin(start, listOf(MtPoint(10.0, 10.0)))
        val (moved, viewport) = gesture.update(start, listOf(MtPoint(40.0, 25.0)))
        gesture = moved
        assertEquals(30.0, viewport.offsetX, 0.001)
        val (reanchored, same) =
            gesture.update(
                viewport,
                listOf(MtPoint(40.0, 25.0), MtPoint(90.0, 25.0)),
            )
        assertEquals(viewport, same)
        assertEquals(2, reanchored.pointerCount)
    }

    @Test
    fun wheelZoomAndPan() {
        val viewport = MtViewport.IDENTITY
        val zoomed =
            MtWheelZoom.apply(
                viewport,
                MtPoint(100.0, 100.0),
                deltaX = 0.0,
                deltaY = -120.0,
                zoomModifier = true,
            )
        assertTrue(zoomed.scale > 1.0)
        val panned =
            MtWheelZoom.apply(
                viewport,
                MtPoint.ZERO,
                deltaX = 10.0,
                deltaY = 20.0,
                zoomModifier = false,
            )
        assertEquals(-10.0, panned.offsetX)
        assertEquals(-20.0, panned.offsetY)
        val horizontal =
            MtWheelZoom.apply(
                viewport,
                MtPoint.ZERO,
                deltaX = 0.0,
                deltaY = 30.0,
                zoomModifier = false,
                horizontalModifier = true,
            )
        assertEquals(-30.0, horizontal.offsetX)
    }

    @Test
    fun doubleTapZoomToggles() {
        var toggle = MtDoubleTapZoom()
        val start = MtViewport.IDENTITY
        val (afterFirst, zoomed) = toggle.toggle(start, MtPoint(100.0, 100.0))
        toggle = afterFirst
        assertEquals(2.0, zoomed.scale)
        val (_, restored) = toggle.toggle(zoomed, MtPoint(100.0, 100.0))
        assertEquals(start, restored)
    }

    @Test
    fun inertiaDecaysAndStops() {
        var inertia = MtPanInertia(velocityX = 600.0, velocityY = 0.0)
        var total = 0.0
        var frames = 0
        while (inertia.isMoving && frames < 600) {
            val (next, delta) = inertia.step(1.0 / 60.0)
            inertia = next
            total += delta.x
            frames++
        }
        assertFalse(inertia.isMoving)
        assertTrue(total > 50.0)
        assertTrue(frames < 600)
    }

    @Test
    fun gestureClassifierTapDoubleTapLongPress() {
        var classifier = MtGestureClassifier()

        fun feed(event: MtPointerEvent): MtGestureKind {
            val (next, kind) = classifier.onEvent(event)
            classifier = next
            return kind
        }
        assertEquals(
            MtGestureKind.NONE,
            feed(MtPointerEvent(1, MtPointerEventKind.DOWN, MtPoint(10.0, 10.0), 0L)),
        )
        assertEquals(
            MtGestureKind.TAP,
            feed(MtPointerEvent(1, MtPointerEventKind.UP, MtPoint(11.0, 10.0), 100L)),
        )
        feed(MtPointerEvent(1, MtPointerEventKind.DOWN, MtPoint(10.0, 10.0), 200L))
        assertEquals(
            MtGestureKind.DOUBLE_TAP,
            feed(MtPointerEvent(1, MtPointerEventKind.UP, MtPoint(10.0, 10.0), 300L)),
        )
        feed(MtPointerEvent(1, MtPointerEventKind.DOWN, MtPoint(50.0, 50.0), 1000L))
        val (afterLong, kind) = classifier.checkLongPress(1600L)
        classifier = afterLong
        assertEquals(MtGestureKind.LONG_PRESS, kind)
        assertEquals(
            MtGestureKind.NONE,
            feed(MtPointerEvent(1, MtPointerEventKind.UP, MtPoint(50.0, 50.0), 1700L)),
        )
    }

    @Test
    fun gestureClassifierDragSuppressesTap() {
        var classifier = MtGestureClassifier()

        fun feed(event: MtPointerEvent): MtGestureKind {
            val (next, kind) = classifier.onEvent(event)
            classifier = next
            return kind
        }
        feed(MtPointerEvent(1, MtPointerEventKind.DOWN, MtPoint(0.0, 0.0), 0L))
        assertEquals(
            MtGestureKind.DRAG,
            feed(MtPointerEvent(1, MtPointerEventKind.MOVE, MtPoint(40.0, 0.0), 50L)),
        )
        assertTrue(classifier.isDragging)
        assertEquals(
            MtGestureKind.DRAG,
            feed(MtPointerEvent(1, MtPointerEventKind.UP, MtPoint(40.0, 0.0), 100L)),
        )
    }
}

class GridSnapTest {
    @Test
    fun gridSnapRoundsToMinorSpacing() {
        val grid = MtGridConfig(spacing = 8.0, subdivisions = 2)
        assertEquals(4.0, grid.minorSpacing)
        assertEquals(12.0, grid.snap(13.0, 0.0))
        assertEquals(8.0, grid.snap(9.0, 0.0))
        val off = grid.copy(snapEnabled = false)
        assertEquals(13.0, off.snap(13.0, 0.0))
    }

    @Test
    fun drawnSpacingAdaptsToZoom() {
        val grid = MtGridConfig(spacing = 8.0)
        assertTrue(grid.drawnSpacing(0.1) > 8.0)
        assertEquals(8.0, grid.drawnSpacing(2.0))
        val lines = grid.verticalLines(MtRect(0.0, 0.0, 80.0, 80.0), 1.0)
        assertTrue(lines.size in 5..20)
    }

    @Test
    fun rulerTicksHaveMajorLabels() {
        val ticks = MtRuler.ticks(scale = 1.0, offset = 0.0, viewLength = 800.0)
        val majors = ticks.filter { it.major }
        assertTrue(majors.isNotEmpty())
        assertTrue(majors.all { it.label.isNotEmpty() })
        assertTrue(ticks.filter { !it.major }.all { it.label.isEmpty() })
        val zoomedOut = MtRuler.majorInterval(0.1)
        val zoomedIn = MtRuler.majorInterval(4.0)
        assertTrue(zoomedOut > zoomedIn)
    }

    @Test
    fun guideSetOperations() {
        var guides =
            MtGuideSet()
                .add(MtGuide("g1", MtAxis.VERTICAL, 100.0))
                .add(MtGuide("g2", MtAxis.HORIZONTAL, 50.0))
        assertEquals(2, guides.guides.size)
        guides = guides.move("g1", 120.0)
        assertEquals(120.0, guides.guides.first { it.id == "g1" }.position)
        guides = guides.toggleLock("g1").move("g1", 200.0)
        assertEquals(120.0, guides.guides.first { it.id == "g1" }.position)
        assertEquals("g1", guides.nearest(MtAxis.VERTICAL, 118.0, 5.0)?.id)
        assertNull(guides.nearest(MtAxis.VERTICAL, 300.0, 5.0))
        guides = guides.clear(MtAxis.VERTICAL)
        assertEquals(1, guides.guides.size)
    }

    @Test
    fun guidePresetsGenerateExpectedCounts() {
        val canvas = MtRect(0.0, 0.0, 360.0, 640.0)
        assertEquals(4, MtGuidePresets.margins(canvas, 16.0).size)
        assertEquals(2, MtGuidePresets.centers(canvas).size)
        val columns = MtGuidePresets.columns(canvas, 4, 16.0, 16.0)
        assertEquals(8, columns.size)
        val width = MtGuidePresets.columnWidth(canvas, 4, 16.0, 16.0)
        assertEquals(70.0, width, 0.001)
        assertTrue(MtGuidePresets.baselines(canvas, 8.0).size > 50)
    }

    @Test
    fun snapToSiblingEdge() {
        val sibling = MtRect(100.0, 100.0, 80.0, 40.0)
        val lines = MtSnapEngine.linesFromRects(listOf("sib" to sibling))
        val moving = MtRect(183.0, 300.0, 60.0, 40.0)
        val result = MtSnapEngine.snapRect(moving, lines, null, 6.0)
        assertTrue(result.snappedX)
        assertEquals(180.0, result.rect.left, 0.001)
    }

    @Test
    fun snapToCenterAndGuidePriority() {
        val lines =
            listOf(
                MtSnapLine(MtAxis.VERTICAL, 200.0, MtSnapKind.CENTER, "sib"),
                MtSnapLine(MtAxis.VERTICAL, 200.0, MtSnapKind.GUIDE, "guide"),
            )
        val moving = MtRect(170.0, 0.0, 56.0, 40.0)
        val result = MtSnapEngine.snapRect(moving, lines, null, 6.0)
        assertEquals(172.0, result.rect.left, 0.001)
        assertEquals(
            MtSnapKind.GUIDE,
            result.snaps
                .first()
                .line.kind,
        )
    }

    @Test
    fun snapFallsBackToGrid() {
        val grid = MtGridConfig(spacing = 8.0)
        val moving = MtRect(13.0, 21.0, 40.0, 40.0)
        val result = MtSnapEngine.snapRect(moving, emptyList(), grid, 6.0)
        assertEquals(16.0, result.rect.left, 0.001)
        assertEquals(24.0, result.rect.top, 0.001)
        assertTrue(result.snaps.all { it.line.kind == MtSnapKind.GRID })
    }

    @Test
    fun noSnapBeyondThreshold() {
        val lines =
            MtSnapEngine.linesFromRects(
                listOf("sib" to MtRect(100.0, 100.0, 80.0, 40.0)),
            )
        val moving = MtRect(300.0, 300.0, 60.0, 40.0)
        val result = MtSnapEngine.snapRect(moving, lines, null, 6.0)
        assertFalse(result.didSnap)
        assertEquals(moving, result.rect)
    }

    @Test
    fun spacingLinesOfferEqualGaps() {
        val siblings =
            listOf(
                MtRect(0.0, 0.0, 50.0, 40.0),
                MtRect(66.0, 0.0, 50.0, 40.0),
            )
        val moving = MtRect(130.0, 0.0, 50.0, 40.0)
        val lines = MtSnapEngine.spacingLines(moving, siblings)
        assertTrue(lines.any { abs(it.position - 132.0) < 0.001 })
        val result = MtSnapEngine.snapRect(moving, lines, null, 6.0)
        assertEquals(132.0, result.rect.left, 0.001)
    }

    @Test
    fun spacingLabelsMeasureGaps() {
        val moving = MtRect(100.0, 100.0, 50.0, 50.0)
        val siblings =
            listOf(
                MtRect(20.0, 100.0, 60.0, 50.0),
                MtRect(100.0, 180.0, 50.0, 50.0),
            )
        val labels = mtSpacingLabels(moving, siblings)
        assertEquals(2, labels.size)
        assertTrue(labels.any { it.gap == 20.0 })
        assertTrue(labels.any { it.gap == 30.0 })
    }

    @Test
    fun snapEdgeForResize() {
        val lines =
            listOf(
                MtSnapLine(MtAxis.VERTICAL, 200.0, MtSnapKind.EDGE, "sib"),
            )
        val (snapped, snap) =
            MtSnapEngine.snapEdge(
                196.0,
                MtAxis.VERTICAL,
                lines,
                null,
                6.0,
            )
        assertEquals(200.0, snapped)
        assertNotNull(snap)
        val (unsnapped, noSnap) =
            MtSnapEngine.snapEdge(
                150.0,
                MtAxis.VERTICAL,
                lines,
                null,
                6.0,
            )
        assertEquals(150.0, unsnapped)
        assertNull(noSnap)
    }
}
