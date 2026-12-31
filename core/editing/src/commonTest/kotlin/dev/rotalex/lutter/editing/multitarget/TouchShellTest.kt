package dev.rotalex.lutter.editing.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TouchShellTest {
    private fun rect(
        l: Float,
        t: Float,
        r: Float,
        b: Float,
    ) = TouchRect(l, t, r, b)

    @Test
    fun pointMath() {
        val a = TouchPoint(1f, 2f)
        val b = TouchPoint(4f, 6f)
        assertEquals(TouchPoint(5f, 8f), a + b)
        assertEquals(TouchPoint(3f, 4f), b - a)
        assertEquals(5f, a.distanceTo(b))
        assertEquals(TouchPoint(2.5f, 4f), a.lerp(b, 0.5f))
    }

    @Test
    fun rectContainsAndOverlaps() {
        val outer = rect(0f, 0f, 100f, 100f)
        assertTrue(outer.contains(TouchPoint(50f, 50f)))
        assertFalse(outer.contains(TouchPoint(101f, 50f)))
        assertTrue(outer.contains(rect(10f, 10f, 20f, 20f)))
        assertTrue(outer.overlaps(rect(90f, 90f, 120f, 120f)))
        assertFalse(outer.overlaps(rect(100f, 0f, 120f, 50f)))
    }

    @Test
    fun rectIntersectAndUnion() {
        val a = rect(0f, 0f, 60f, 60f)
        val b = rect(40f, 40f, 100f, 100f)
        assertEquals(rect(40f, 40f, 60f, 60f), a.intersect(b))
        assertEquals(rect(0f, 0f, 100f, 100f), a.union(b))
        assertNull(a.intersect(rect(200f, 200f, 300f, 300f)))
    }

    @Test
    fun rectInflateDeflateClamp() {
        val r = rect(10f, 10f, 50f, 50f)
        assertEquals(rect(0f, 0f, 60f, 60f), r.inflate(10f))
        assertEquals(rect(20f, 20f, 40f, 40f), r.deflate(10f))
        val clamped = rect(-20f, 90f, 30f, 140f).clampedInside(rect(0f, 0f, 100f, 100f))
        assertEquals(rect(0f, 50f, 50f, 100f), clamped)
    }

    @Test
    fun rectDistance() {
        val r = rect(10f, 10f, 20f, 20f)
        assertEquals(0f, r.distanceTo(TouchPoint(15f, 15f)))
        assertEquals(10f, r.distanceTo(TouchPoint(30f, 15f)))
    }

    @Test
    fun insetsApplyAndMax() {
        val insets = TouchInsets(left = 10f, top = 20f, right = 10f, bottom = 30f)
        assertEquals(rect(10f, 20f, 90f, 70f), insets.applyTo(rect(0f, 0f, 100f, 100f)))
        val merged = insets.maxWith(TouchInsets(left = 4f, top = 44f))
        assertEquals(10f, merged.left)
        assertEquals(44f, merged.top)
    }

    @Test
    fun gripsForLargeSelection() {
        val handles = GripLayout.handles(rect(0f, 0f, 200f, 200f))
        assertEquals(10, handles.size)
        assertTrue(handles.any { it.kind == GripKind.ROTATE })
        assertTrue(handles.any { it.kind == GripKind.RESIZE_E })
        assertTrue(handles.all { it.touchRadius >= 22f })
    }

    @Test
    fun gripsForSmallSelectionDropEdges() {
        val handles = GripLayout.handles(rect(0f, 0f, 40f, 40f))
        assertFalse(handles.any { it.kind == GripKind.RESIZE_E })
        assertTrue(handles.any { it.kind == GripKind.RESIZE_SE })
    }

    @Test
    fun gripHitTestPrioritizesCorners() {
        val handles = GripLayout.handles(rect(0f, 0f, 200f, 200f))
        val hit = GripLayout.hitTest(handles, TouchPoint(2f, 2f))
        assertEquals(GripKind.RESIZE_NW, hit?.kind)
        assertNull(GripLayout.hitTest(handles, TouchPoint(500f, 500f)))
        val center = GripLayout.hitTest(handles, TouchPoint(100f, 100f))
        assertEquals(GripKind.MOVE, center?.kind)
    }

    @Test
    fun gripDragMoveWithSnap() {
        val moved =
            GripLayout.applyDrag(
                rect(13f, 13f, 63f, 63f),
                GripKind.MOVE,
                TouchPoint(10f, 10f),
                snapStep = 8f,
            )
        assertEquals(24f, moved.left)
        assertEquals(24f, moved.top)
        assertEquals(50f, moved.width)
    }

    @Test
    fun gripDragResizeSouthEast() {
        val resized =
            GripLayout.applyDrag(
                rect(0f, 0f, 100f, 80f),
                GripKind.RESIZE_SE,
                TouchPoint(20f, 10f),
            )
        assertEquals(rect(0f, 0f, 120f, 90f), resized)
    }

    @Test
    fun gripDragResizeNorthWestKeepsOppositeCorner() {
        val resized =
            GripLayout.applyDrag(
                rect(50f, 50f, 150f, 150f),
                GripKind.RESIZE_NW,
                TouchPoint(-10f, -20f),
            )
        assertEquals(rect(40f, 30f, 150f, 150f), resized)
    }

    @Test
    fun gripDragRespectsMinSize() {
        val resized =
            GripLayout.applyDrag(
                rect(0f, 0f, 100f, 100f),
                GripKind.RESIZE_E,
                TouchPoint(-95f, 0f),
                minSize = 24f,
            )
        assertEquals(24f, resized.width)
        val fromWest =
            GripLayout.applyDrag(
                rect(0f, 0f, 100f, 100f),
                GripKind.RESIZE_W,
                TouchPoint(95f, 0f),
                minSize = 24f,
            )
        assertEquals(24f, fromWest.width)
        assertEquals(100f, fromWest.right)
    }

    @Test
    fun gripDragLockAspect() {
        val resized =
            GripLayout.applyDrag(
                rect(0f, 0f, 100f, 50f),
                GripKind.RESIZE_SE,
                TouchPoint(100f, 0f),
                lockAspect = true,
            )
        assertEquals(200f, resized.width)
        assertEquals(100f, resized.height)
    }

    @Test
    fun rotationSnapsToDetents() {
        val center = TouchPoint(100f, 100f)
        val start = TouchPoint(100f, 0f)
        val nearQuarter = TouchPoint(200f, 102f)
        val degrees = GripLayout.rotationDegrees(center, start, nearQuarter)
        assertEquals(90f, degrees)
    }

    @Test
    fun sheetGeometryAndScrim() {
        val config = SheetConfig()
        val top = SheetPhysics.topOffsetFor(config.detents[1], 800f, 800f)
        val geometry = SheetPhysics.geometry(top, 800f, config = config)
        assertEquals("half", geometry.detent?.name)
        assertTrue(geometry.scrimAlpha > 0f)
        assertTrue(geometry.scrimAlpha < config.scrimMaxAlpha)
    }

    @Test
    fun sheetReleaseDismissesOnFastFling() {
        val result = SheetPhysics.release(500f, 1400f, 800f, 800f)
        assertEquals(SheetRelease.Dismiss, result)
    }

    @Test
    fun sheetReleaseSettlesNearestDetent() {
        val config = SheetConfig()
        val top = SheetPhysics.topOffsetFor(config.detents[2], 800f, 800f) + 30f
        val result = SheetPhysics.release(top, 0f, 800f, 800f, config)
        assertTrue(result is SheetRelease.Settle)
        assertEquals("full", (result as SheetRelease.Settle).detent.name)
    }

    @Test
    fun sheetReleaseUpwardFlingExpands() {
        val result = SheetPhysics.release(500f, -2400f, 800f, 800f)
        assertTrue(result is SheetRelease.Settle)
        assertEquals("full", (result as SheetRelease.Settle).detent.name)
    }

    @Test
    fun sheetNonDismissibleNeverDismisses() {
        val config = SheetConfig(dismissible = false)
        val result = SheetPhysics.release(760f, 2000f, 800f, 800f, config)
        assertTrue(result is SheetRelease.Settle)
    }

    @Test
    fun sheetRubberBandBeyondFull() {
        val config = SheetConfig()
        val minOffset = SheetPhysics.topOffsetFor(config.detents[2], 800f, 800f)
        val dragged = SheetPhysics.draggedOffset(minOffset, -100f, 800f, 800f, config)
        assertTrue(dragged < minOffset)
        assertTrue(dragged > minOffset - 100f)
    }

    @Test
    fun sheetExpandCollapseTargets() {
        val config = SheetConfig()
        assertEquals("half", SheetPhysics.expandTarget(config.detents[0], config)?.name)
        assertNull(SheetPhysics.expandTarget(config.detents[2], config))
        assertEquals("half", SheetPhysics.collapseTarget(config.detents[2], config)?.name)
        assertNull(SheetPhysics.collapseTarget(config.detents[0], config))
    }

    @Test
    fun sheetSettleFramesEndAtTarget() {
        val frames = SheetPhysics.settleFrames(600f, 200f)
        assertEquals(200f, frames.last())
        assertTrue(frames.zipWithNext().all { (a, b) -> b <= a })
        assertTrue(frames.size > 5)
    }

    @Test
    fun sheetDragOwnerNestedScroll() {
        assertEquals(
            SheetDragOwner.CONTENT,
            SheetPhysics.dragOwner(20f, contentScrollOffset = 100f, sheetAtFullDetent = true),
        )
        assertEquals(
            SheetDragOwner.SHEET,
            SheetPhysics.dragOwner(20f, contentScrollOffset = 0f, sheetAtFullDetent = true),
        )
        assertEquals(
            SheetDragOwner.SHEET,
            SheetPhysics.dragOwner(-20f, contentScrollOffset = 0f, sheetAtFullDetent = false),
        )
        assertEquals(
            SheetDragOwner.CONTENT,
            SheetPhysics.dragOwner(-20f, contentScrollOffset = 0f, sheetAtFullDetent = true),
        )
    }

    @Test
    fun sheetHeightWithKeyboard() {
        val height = SheetPhysics.sheetHeight(800f, keyboardHeight = 300f)
        assertEquals(500f, height)
        val tiny = SheetPhysics.sheetHeight(800f, keyboardHeight = 780f)
        assertTrue(tiny >= 120f)
    }

    @Test
    fun hapticCatalogCoversAllEvents() {
        assertTrue(HapticCatalog.uncoveredEvents().isEmpty())
        assertNotNull(HapticCatalog.byName("errorDouble"))
        assertTrue(HapticCatalog.forEvent(HapticEvent.SNAP).isNotEmpty())
    }

    @Test
    fun hapticWaveformArraysAlign() {
        val pattern = HapticCatalog.byName("successRise")!!
        assertEquals(pattern.waveformTimings().size, pattern.waveformAmplitudes().size)
        assertEquals(6, pattern.waveformTimings().size)
        assertTrue(pattern.totalMs > 0L)
        assertEquals(210, pattern.peakAmplitude)
    }

    @Test
    fun hapticScaling() {
        val pattern = HapticCatalog.byName("errorBuzz")!!
        val half = pattern.scaled(0.5f)
        assertEquals(127, half.peakAmplitude)
        assertEquals(0, pattern.scaled(0f).peakAmplitude)
        assertEquals(255, pattern.scaled(2f).peakAmplitude)
    }

    @Test
    fun hapticPlannerPlaysAndThrottles() {
        val planner = HapticPlanner(HapticSettings(minIntervalMs = 100L))
        assertTrue(planner.plan(HapticEvent.SNAP, 0L) is HapticDecision.Play)
        assertTrue(planner.plan(HapticEvent.SNAP, 50L) is HapticDecision.Skip)
        assertTrue(planner.plan(HapticEvent.SNAP, 150L) is HapticDecision.Play)
    }

    @Test
    fun hapticPlannerCriticalBypassesThrottle() {
        val planner = HapticPlanner(HapticSettings(minIntervalMs = 1000L))
        planner.plan(HapticEvent.ERROR, 0L)
        assertTrue(planner.plan(HapticEvent.ERROR, 10L) is HapticDecision.Play)
    }

    @Test
    fun hapticPlannerMutedAndDisabled() {
        val muted = HapticPlanner(HapticSettings(mutedEvents = setOf(HapticEvent.SNAP)))
        assertTrue(muted.plan(HapticEvent.SNAP, 0L) is HapticDecision.Skip)
        val disabled = HapticPlanner(HapticSettings(enabled = false))
        assertTrue(disabled.plan(HapticEvent.SELECT, 0L) is HapticDecision.Skip)
    }

    @Test
    fun hapticPlannerReducedMotionCapsAmplitude() {
        val planner = HapticPlanner(HapticSettings(reducedMotion = true))
        val decision = planner.plan(HapticEvent.SUCCESS, 0L, patternName = "successRise")
        assertTrue(decision is HapticDecision.Play)
        val pattern = (decision as HapticDecision.Play).pattern
        assertEquals(1, pattern.pulses.size)
        assertTrue(pattern.peakAmplitude <= 80)
    }

    private fun samples(vararg points: Triple<Float, Float, Long>): List<PointerSample> =
        points.map { PointerSample(0, TouchPoint(it.first, it.second), it.third) }

    @Test
    fun gestureTap() {
        val gesture =
            GestureClassifier.classify(
                samples(Triple(10f, 10f, 0L), Triple(12f, 11f, 120L)),
            )
        assertTrue(gesture is TouchGesture.Tap)
    }

    @Test
    fun gestureLongPress() {
        val gesture =
            GestureClassifier.classify(
                samples(Triple(10f, 10f, 0L), Triple(11f, 10f, 600L)),
            )
        assertTrue(gesture is TouchGesture.LongPress)
        assertEquals(600L, (gesture as TouchGesture.LongPress).durationMs)
    }

    @Test
    fun gestureDragSlow() {
        val gesture =
            GestureClassifier.classify(
                samples(
                    Triple(0f, 0f, 0L),
                    Triple(30f, 0f, 200L),
                    Triple(60f, 0f, 400L),
                    Triple(90f, 0f, 600L),
                ),
            )
        assertTrue(gesture is TouchGesture.Drag)
        assertEquals(90f, (gesture as TouchGesture.Drag).totalDelta.x)
    }

    @Test
    fun gestureSwipeFast() {
        val gesture =
            GestureClassifier.classify(
                samples(Triple(0f, 100f, 0L), Triple(80f, 100f, 50L), Triple(160f, 100f, 90L)),
            )
        assertTrue(gesture is TouchGesture.Swipe)
        assertEquals(TouchEdge.RIGHT, (gesture as TouchGesture.Swipe).edge)
    }

    @Test
    fun gestureDoubleTapWindow() {
        assertTrue(
            GestureClassifier.isDoubleTap(TouchPoint(10f, 10f), 0L, TouchPoint(14f, 12f), 200L),
        )
        assertFalse(
            GestureClassifier.isDoubleTap(TouchPoint(10f, 10f), 0L, TouchPoint(14f, 12f), 500L),
        )
        assertFalse(
            GestureClassifier.isDoubleTap(TouchPoint(10f, 10f), 0L, TouchPoint(200f, 12f), 200L),
        )
    }

    @Test
    fun gesturePinchScaleAndRotation() {
        val pinch =
            GestureClassifier.pinch(
                TouchPoint(0f, 0f),
                TouchPoint(100f, 0f),
                TouchPoint(0f, 0f),
                TouchPoint(0f, 200f),
            )
        assertEquals(2f, pinch.scaleFactor)
        assertEquals(90f, pinch.rotationDegrees)
        assertEquals(TouchPoint(0f, 100f), pinch.focal)
    }

    @Test
    fun gestureStartingEdge() {
        val bounds = rect(0f, 0f, 400f, 800f)
        assertEquals(TouchEdge.LEFT, GestureClassifier.startingEdge(TouchPoint(5f, 400f), bounds))
        assertEquals(TouchEdge.BOTTOM, GestureClassifier.startingEdge(TouchPoint(200f, 795f), bounds))
        assertNull(GestureClassifier.startingEdge(TouchPoint(200f, 400f), bounds))
    }

    @Test
    fun gestureAxisLock() {
        assertEquals(TouchPoint(100f, 0f), GestureClassifier.axisLocked(TouchPoint(100f, 10f)))
        assertEquals(TouchPoint(0f, 100f), GestureClassifier.axisLocked(TouchPoint(10f, 100f)))
        assertEquals(TouchPoint(100f, 90f), GestureClassifier.axisLocked(TouchPoint(100f, 90f)))
    }

    @Test
    fun viewportRoundTrip() {
        val transform = ViewportTransform(scale = 2f, offsetX = 10f, offsetY = 20f)
        val canvas = TouchPoint(50f, 60f)
        assertEquals(canvas, transform.toCanvas(transform.toScreen(canvas)))
    }

    @Test
    fun viewportZoomKeepsFocalAnchored() {
        val transform = ViewportTransform(scale = 1f)
        val focal = TouchPoint(200f, 200f)
        val zoomed = transform.zoomed(2f, focal)
        assertEquals(2f, zoomed.scale)
        assertEquals(focal, zoomed.toScreen(transform.toCanvas(focal)))
    }

    @Test
    fun viewportZoomClampsScale() {
        val transform = ViewportTransform(scale = 4f)
        assertEquals(8f, transform.zoomed(10f, TouchPoint.Zero).scale)
        assertEquals(0.1f, transform.zoomed(0.001f, TouchPoint.Zero).scale)
    }

    @Test
    fun viewportFit() {
        val transform =
            ViewportTransform.fit(
                rect(0f, 0f, 200f, 100f),
                rect(0f, 0f, 400f, 400f),
                padding = 0f,
            )
        assertEquals(2f, transform.scale)
        val screen = transform.toScreen(rect(0f, 0f, 200f, 100f))
        assertEquals(400f, screen.width)
    }

    @Test
    fun snapToSiblingEdge() {
        val moving = rect(103f, 10f, 153f, 60f)
        val sibling = MtId("a") to rect(0f, 0f, 100f, 50f)
        val result = SnapEngine.snap(moving, listOf(sibling), threshold = 6f)
        assertTrue(result.snappedX)
        assertEquals(100f, result.rect.left)
        assertTrue(result.guides.any { it.vertical && it.position == 100f })
    }

    @Test
    fun snapToGridWhenNoSibling() {
        val moving = rect(13f, 27f, 63f, 77f)
        val result = SnapEngine.snap(moving, emptyList(), threshold = 6f, gridStep = 8f)
        assertEquals(16f, result.rect.left)
        assertEquals(24f, result.rect.top)
    }

    @Test
    fun snapBeyondThresholdDoesNothing() {
        val moving = rect(120f, 10f, 170f, 60f)
        val sibling = MtId("a") to rect(0f, 0f, 100f, 50f)
        val result = SnapEngine.snap(moving, listOf(sibling), threshold = 6f)
        assertFalse(result.snappedX)
        assertEquals(moving, result.rect)
    }

    @Test
    fun touchTargetAuditFindsSmallAndUnlabeled() {
        val targets =
            listOf(
                TouchTarget(MtId("a"), rect(0f, 0f, 30f, 30f), label = ""),
                TouchTarget(MtId("b"), rect(100f, 100f, 160f, 160f), label = "Save"),
            )
        val issues = TouchTargetAudit.audit(targets)
        assertTrue(issues.any { it.code == "touch.tooSmall" })
        assertTrue(issues.any { it.code == "touch.noLabel" })
        assertFalse(issues.any { it.targetId == MtId("b") })
    }

    @Test
    fun touchTargetAuditFindsOverlap() {
        val targets =
            listOf(
                TouchTarget(MtId("a"), rect(0f, 0f, 60f, 60f), label = "A"),
                TouchTarget(MtId("b"), rect(30f, 30f, 90f, 90f), label = "B"),
            )
        assertTrue(TouchTargetAudit.audit(targets).any { it.code == "touch.overlap" })
    }

    @Test
    fun touchTargetExpandedToMinimum() {
        val expanded = TouchTargetAudit.expandedToMinimum(rect(10f, 10f, 30f, 30f))
        assertEquals(48f, expanded.width)
        assertEquals(48f, expanded.height)
        assertEquals(TouchPoint(20f, 20f), expanded.center)
    }

    @Test
    fun explorationOrderRows() {
        val targets =
            listOf(
                TouchTarget(MtId("b"), rect(100f, 0f, 160f, 60f), "B"),
                TouchTarget(MtId("a"), rect(0f, 4f, 60f, 64f), "A"),
                TouchTarget(MtId("c"), rect(0f, 100f, 60f, 160f), "C"),
            )
        val order = TouchTargetAudit.explorationOrder(targets).map { it.id.value }
        assertEquals(listOf("a", "b", "c"), order)
    }

    @Test
    fun reachabilityBottomRightScoresHigh() {
        val bounds = rect(0f, 0f, 400f, 800f)
        val near = TouchTargetAudit.reachability(rect(300f, 680f, 380f, 760f), bounds)
        val far = TouchTargetAudit.reachability(rect(0f, 0f, 80f, 80f), bounds)
        assertTrue(near > far)
        assertTrue(near > 70)
    }

    @Test
    fun dragSessionLifecycle() {
        val session =
            DragSession(
                MtId("node"),
                "Button",
                TouchPoint(0f, 0f),
                TouchSize(80f, 40f),
            )
        val target = DropTarget(MtId("col"), rect(100f, 100f, 300f, 300f), setOf("Button"))
        assertEquals(DragPhase.ARMED, session.moveTo(TouchPoint(5f, 5f), listOf(target)))
        assertEquals(DragPhase.DRAGGING, session.moveTo(TouchPoint(150f, 150f), listOf(target)))
        assertEquals(target, session.hoveredTarget)
        assertEquals(target, session.drop())
        assertEquals(DragPhase.DROPPED, session.phase)
    }

    @Test
    fun dragSessionRejectsWrongKind() {
        val session =
            DragSession(
                MtId("node"),
                "Image",
                TouchPoint(0f, 0f),
                TouchSize(80f, 40f),
            )
        val target = DropTarget(MtId("col"), rect(0f, 0f, 300f, 300f), setOf("Button"))
        session.moveTo(TouchPoint(150f, 150f), listOf(target))
        assertNull(session.hoveredTarget)
        assertNull(session.drop())
        assertEquals(DragPhase.CANCELLED, session.phase)
    }

    @Test
    fun dragAutoScrollSpeed() {
        val bounds = rect(0f, 0f, 400f, 800f)
        val center = DragSession.autoScrollSpeed(TouchPoint(200f, 400f), bounds)
        assertEquals(TouchPoint.Zero, center)
        val bottom = DragSession.autoScrollSpeed(TouchPoint(200f, 795f), bounds)
        assertTrue(bottom.y > 0f)
        val top = DragSession.autoScrollSpeed(TouchPoint(200f, 5f), bounds)
        assertTrue(top.y < 0f)
    }

    @Test
    fun dragReorderIndex() {
        val items =
            listOf(
                rect(0f, 0f, 100f, 50f),
                rect(0f, 50f, 100f, 100f),
                rect(0f, 100f, 100f, 150f),
            )
        assertEquals(0, DragSession.reorderIndex(items, 10f, draggedIndex = 2))
        assertEquals(2, DragSession.reorderIndex(items, 140f, draggedIndex = 0))
        assertEquals(1, DragSession.reorderIndex(items, 80f, draggedIndex = 0))
    }

    @Test
    fun shellLayoutKeyboardReveal() {
        val visible =
            TouchShellLayout.visibleRect(
                rect(0f, 0f, 400f, 800f),
                TouchInsets(top = 24f),
                keyboardHeight = 300f,
            )
        assertEquals(500f, visible.bottom)
        val offset =
            TouchShellLayout.scrollOffsetToReveal(
                rect(0f, 520f, 400f, 580f),
                visible,
            )
        assertTrue(offset > 0f)
        assertEquals(
            0f,
            TouchShellLayout.scrollOffsetToReveal(rect(0f, 100f, 400f, 160f), visible),
        )
    }

    @Test
    fun shellLayoutContextMenuFlips() {
        val bounds = rect(0f, 0f, 400f, 800f)
        val menu =
            TouchShellLayout.contextMenuRect(
                TouchPoint(200f, 30f),
                TouchSize(200f, 160f),
                bounds,
            )
        assertTrue(menu.top >= 42f)
        assertTrue(bounds.contains(menu))
    }

    @Test
    fun shellLayoutPreferences() {
        assertTrue(TouchShellLayout.preferBottomSheet(400f, 800f))
        assertFalse(TouchShellLayout.preferBottomSheet(1280f, 800f))
        assertEquals(4, TouchShellLayout.paletteColumns(360f))
        assertTrue(TouchShellLayout.paletteColumns(200f) >= 2)
    }
}

class TouchShellExtensionTest {
    @Test
    fun stylusPressureStrokeWidth() {
        val light = StylusSample(TouchPoint.Zero, pressure = 0f)
        val heavy = StylusSample(TouchPoint.Zero, pressure = 1f)
        assertTrue(heavy.strokeWidth(10f) > light.strokeWidth(10f))
        assertEquals(10f, heavy.strokeWidth(10f))
        assertTrue(StylusSample(TouchPoint.Zero, 0f, hovering = true).showsHoverPreview())
    }

    @Test
    fun palmRejectionRules() {
        assertTrue(PalmRejection.shouldRejectTouch(true, 100f, millisSinceStylus = 100L))
        assertFalse(PalmRejection.shouldRejectTouch(true, 100f, millisSinceStylus = 5000L))
        assertTrue(PalmRejection.shouldRejectTouch(false, 2000f, millisSinceStylus = 99999L))
        assertTrue(PalmRejection.looksLikePalm(60f, 60f, 0.2f))
        assertFalse(PalmRejection.looksLikePalm(10f, 10f, 0.8f))
    }

    @Test
    fun velocityTrackerFling() {
        val tracker = VelocityTracker()
        tracker.add(PointerSample(0, TouchPoint(0f, 0f), 0L))
        tracker.add(PointerSample(0, TouchPoint(100f, 0f), 100L))
        assertEquals(1000f, tracker.speed())
        assertTrue(tracker.isFlinging())
        tracker.reset()
        assertEquals(0f, tracker.speed())
    }

    @Test
    fun transformGestureDetectorUpdates() {
        val detector = TransformGestureDetector()
        assertFalse(detector.isActive)
        detector.begin(TouchPoint(0f, 0f), TouchPoint(100f, 0f))
        assertTrue(detector.isActive)
        val update = detector.update(TouchPoint(0f, 0f), TouchPoint(200f, 0f))
        assertEquals(2f, update?.totalScale)
        detector.end()
        assertNull(detector.update(TouchPoint(0f, 0f), TouchPoint(200f, 0f)))
    }

    @Test
    fun gripKeyboardNudgeAndResize() {
        assertEquals(TouchPoint(-10f, 0f), GripKeyboard.nudgeDelta("ArrowLeft", shift = true))
        assertEquals(TouchPoint(0f, 1f), GripKeyboard.nudgeDelta("ArrowDown", shift = false))
        val resized =
            GripKeyboard.resizeByKeyboard(
                TouchRect(0f, 0f, 100f, 100f),
                "ArrowRight",
                shift = true,
            )
        assertEquals(110f, resized.width)
        assertTrue(GripKeyboard.accessibilityActions(true).contains("Paste style"))
    }

    @Test
    fun oneHandedRegion() {
        val bounds = TouchRect(0f, 0f, 400f, 800f)
        val mode = OneHandedMode(enabled = true, rightHanded = true, scale = 0.5f)
        val region = mode.region(bounds)
        assertEquals(TouchRect(200f, 400f, 400f, 800f), region)
        assertTrue(mode.isReachable(TouchPoint(300f, 700f), bounds))
        assertFalse(mode.isReachable(TouchPoint(50f, 100f), bounds))
        assertEquals(bounds, OneHandedMode().region(bounds))
    }

    @Test
    fun doubleTapZoomCycles() {
        assertEquals(2f, DoubleTapZoom.nextScale(1f))
        assertEquals(4f, DoubleTapZoom.nextScale(2f))
        assertEquals(1f, DoubleTapZoom.nextScale(4f))
        val zoomed = DoubleTapZoom.apply(ViewportTransform(1f), TouchPoint(100f, 100f))
        assertEquals(2f, zoomed.scale)
    }

    @Test
    fun edgePanelState() {
        val closed = EdgePanelState(openFraction = 0f, panelWidth = 300f)
        assertTrue(closed.isClosed)
        assertEquals(-300f, closed.leftOffset())
        val dragged = closed.dragged(0f, 150f)
        assertEquals(0.5f, dragged.openFraction)
        assertEquals(1f, dragged.releaseTarget(0f))
        assertEquals(0f, EdgePanelState(0.2f).releaseTarget(-900f))
        assertTrue(EdgePanelState(1f).scrimAlpha() > 0f)
    }
}
