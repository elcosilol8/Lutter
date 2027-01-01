package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HandlesTest {
    private val rect = MtRect(100.0, 100.0, 200.0, 100.0)

    @Test
    fun anchorsSitOnEdgesAndCorners() {
        assertEquals(MtPoint(100.0, 100.0), MtHandle.NORTH_WEST.anchor(rect))
        assertEquals(MtPoint(300.0, 200.0), MtHandle.SOUTH_EAST.anchor(rect))
        assertEquals(MtPoint(200.0, 100.0), MtHandle.NORTH.anchor(rect))
        assertEquals(MtPoint(300.0, 150.0), MtHandle.EAST.anchor(rect))
        assertEquals(8, MtHandles.anchors(rect).size)
    }

    @Test
    fun hitTestFindsCornerBeforeEdge() {
        val hit = MtHandles.hitTest(rect, MtPoint(300.0, 200.0), scale = 1.0)
        assertEquals(MtHandle.SOUTH_EAST, hit)
        assertNull(MtHandles.hitTest(rect, MtPoint(200.0, 150.0), scale = 1.0))
    }

    @Test
    fun smallRectHidesEdgeHandles() {
        val tiny = MtRect(0.0, 0.0, 20.0, 20.0)
        val visible = MtHandles.visibleHandles(tiny, scale = 1.0)
        assertEquals(4, visible.size)
        assertTrue(visible.all { it.isCorner })
        val big = MtHandles.visibleHandles(rect, scale = 1.0)
        assertEquals(8, big.size)
    }

    @Test
    fun dragEastGrowsWidthKeepingLeftFixed() {
        val result = MtHandles.drag(rect, MtHandle.EAST, MtPoint(50.0, 0.0))
        assertEquals(MtRect(100.0, 100.0, 250.0, 100.0), result)
    }

    @Test
    fun dragWestMovesLeftKeepingRightFixed() {
        val result = MtHandles.drag(rect, MtHandle.WEST, MtPoint(-30.0, 0.0))
        assertEquals(70.0, result.left)
        assertEquals(300.0, result.right)
        assertEquals(230.0, result.width)
    }

    @Test
    fun dragClampsToMinSize() {
        val constraints = MtResizeConstraints(minSize = MtSize(40.0, 40.0))
        val result =
            MtHandles.drag(
                rect,
                MtHandle.EAST,
                MtPoint(-180.0, 0.0),
                constraints,
            )
        assertEquals(40.0, result.width)
        assertEquals(100.0, result.left)
    }

    @Test
    fun aspectLockKeepsRatio() {
        val constraints = MtResizeConstraints(lockAspectRatio = true)
        val result =
            MtHandles.drag(
                rect,
                MtHandle.SOUTH_EAST,
                MtPoint(100.0, 10.0),
                constraints,
            )
        assertEquals(300.0, result.width, 0.5)
        assertEquals(150.0, result.height, 0.5)
        assertEquals(2.0, result.width / result.height, 0.01)
    }

    @Test
    fun resizeFromCenterIsSymmetric() {
        val constraints = MtResizeConstraints(fromCenter = true)
        val result =
            MtHandles.drag(
                rect,
                MtHandle.EAST,
                MtPoint(25.0, 0.0),
                constraints,
            )
        assertEquals(rect.centerX, result.centerX, 0.001)
        assertEquals(250.0, result.width, 0.001)
    }

    @Test
    fun resizeSessionSnapsMovingEdge() {
        val session =
            MtResizeSession(
                startRect = rect,
                handle = MtHandle.EAST,
                startPointer = MtPoint(300.0, 150.0),
            )
        val lines =
            listOf(
                MtSnapLine(MtAxis.VERTICAL, 360.0, MtSnapKind.EDGE, "sib"),
            )
        val updated =
            session.update(
                MtPoint(357.0, 150.0),
                snapLines = lines,
                snapThresholdCanvas = 6.0,
            )
        assertEquals(360.0, updated.currentRect.right, 0.001)
        assertEquals(1, updated.activeSnaps.size)
        assertTrue(updated.hasChanged)
        assertEquals("260 x 100", updated.dimensionLabel())
    }

    @Test
    fun groupScalePreservesRelativePositions() {
        val rects =
            listOf(
                MtRect(0.0, 0.0, 50.0, 50.0),
                MtRect(100.0, 0.0, 50.0, 50.0),
            )
        val bounds = MtRect.boundingOf(rects)
        assertNotNull(bounds)
        val scaled =
            MtGroupTransform.scaleRects(
                rects,
                bounds,
                MtRect(0.0, 0.0, 300.0, 100.0),
            )
        assertEquals(100.0, scaled[0].width, 0.001)
        assertEquals(200.0, scaled[1].left, 0.001)
    }

    @Test
    fun alignAndDistribute() {
        val rects =
            listOf(
                MtRect(10.0, 0.0, 40.0, 40.0),
                MtRect(100.0, 20.0, 40.0, 40.0),
                MtRect(200.0, 5.0, 40.0, 40.0),
            )
        val aligned = MtGroupTransform.alignVertical(rects, MtAlignV.TOP)
        assertTrue(aligned.all { it.top == 0.0 })
        val distributed = MtGroupTransform.distribute(rects, MtAxis.HORIZONTAL)
        val sorted = distributed.sortedBy { it.left }
        val gap1 = sorted[1].left - sorted[0].right
        val gap2 = sorted[2].left - sorted[1].right
        assertEquals(gap1, gap2, 0.001)
        assertEquals(10.0, sorted[0].left, 0.001)
        assertEquals(240.0, sorted[2].right, 0.001)
    }

    @Test
    fun rotationMath() {
        val center = MtPoint(100.0, 100.0)
        assertEquals(0.0, MtRotation.angleOf(center, MtPoint(100.0, 50.0)), 0.001)
        assertEquals(90.0, MtRotation.angleOf(center, MtPoint(150.0, 100.0)), 0.001)
        assertEquals(45.0, MtRotation.snapAngle(43.0), 0.001)
        assertEquals(43.0, MtRotation.snapAngle(43.0, tolerance = 1.0), 0.001)
        val rotated = MtRotation.rotate(MtPoint(150.0, 100.0), center, 90.0)
        assertEquals(100.0, rotated.x, 0.001)
        assertEquals(150.0, rotated.y, 0.001)
        val bounds = MtRotation.rotatedBounds(rect, 90.0)
        assertEquals(100.0, bounds.width, 0.5)
        assertEquals(200.0, bounds.height, 0.5)
    }

    @Test
    fun radiusAndPaddingHandles() {
        assertEquals(50.0, MtRadiusHandle.clampRadius(80.0, rect))
        assertEquals(16.0, MtRadiusHandle.snapRadius(15.0))
        val padding = MtInsets.all(16.0)
        val dragged =
            MtPaddingHandles.drag(
                rect,
                padding,
                MtPaddingEdge.LEFT,
                MtPoint(8.0, 0.0),
                symmetric = true,
            )
        assertEquals(24.0, dragged.left)
        assertEquals(24.0, dragged.right)
        val all =
            MtPaddingHandles.drag(
                rect,
                padding,
                MtPaddingEdge.ALL,
                MtPoint(4.0, 0.0),
            )
        assertEquals(MtInsets.all(20.0), all)
    }

    @Test
    fun clampInsideAndResolveOverlap() {
        val moved = mtClampInside(MtRect(500.0, 500.0, 100.0, 100.0), rect)
        assertEquals(200.0, moved.left)
        assertEquals(100.0, moved.top)
        val overlapping = MtRect(150.0, 120.0, 100.0, 100.0)
        val resolved = mtResolveOverlap(overlapping, listOf(rect))
        assertFalse(resolved.intersects(rect))
    }

    @Test
    fun moveSessionAxisLockAndSnap() {
        val session =
            MtMoveSession(
                startBounds = MtRect(0.0, 0.0, 50.0, 50.0),
                startPointer = MtPoint(25.0, 25.0),
            )
        val locked = session.update(MtPoint(80.0, 40.0), lockAxis = true)
        assertEquals(MtAxis.HORIZONTAL, locked.axisLocked)
        assertEquals(0.0, locked.currentBounds.top)
        val grid = MtGridConfig(spacing = 8.0)
        val snapped =
            session.update(
                MtPoint(38.0, 25.0),
                grid = grid,
                snapThresholdCanvas = 6.0,
            )
        assertEquals(16.0, snapped.currentBounds.left, 0.001)
    }

    @Test
    fun marqueeSessionDirectionMeansContainment() {
        val forward = MtMarqueeSession(MtPoint(0.0, 0.0), MtPoint(100.0, 100.0))
        assertFalse(forward.fullyContained)
        val backward = MtMarqueeSession(MtPoint(100.0, 100.0), MtPoint(0.0, 0.0))
        assertTrue(backward.fullyContained)
        assertTrue(MtMarqueeSession(MtPoint(5.0, 5.0), MtPoint(6.0, 6.0)).isClick)
    }
}

class ContextActionsTest {
    @Test
    fun catalogIdsAreUnique() {
        val ids = MtActionCatalog.all.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertTrue(ids.size >= 50)
    }

    @Test
    fun resolveRespectsSelectionRequirements() {
        val empty = MtActionContext(selectionCount = 0)
        val delete = MtActionCatalog.byId("delete")
        assertNotNull(delete)
        val resolved = MtContextActions.resolve(delete, empty)
        assertFalse(resolved.enabled)
        assertTrue(resolved.disabledReason.isNotEmpty())
        val single = MtActionContext(selectionCount = 1, primaryKind = "Text")
        assertTrue(MtContextActions.resolve(delete, single).enabled)
        val group = MtActionCatalog.byId("group")
        assertNotNull(group)
        assertFalse(MtContextActions.resolve(group, single).enabled)
        val multi = MtActionContext(selectionCount = 3)
        assertTrue(MtContextActions.resolve(group, multi).enabled)
    }

    @Test
    fun pasteNeedsClipboard() {
        val paste = MtActionCatalog.byId("paste")
        assertNotNull(paste)
        assertFalse(
            MtContextActions.resolve(paste, MtActionContext()).enabled,
        )
        assertTrue(
            MtContextActions
                .resolve(
                    paste,
                    MtActionContext(hasClipboard = true),
                ).enabled,
        )
    }

    @Test
    fun nodeMenuGroupsAndDestructiveLast() {
        val context =
            MtActionContext(
                selectionCount = 1,
                primaryKind = "Button",
                primaryHasText = true,
            )
        val menu = MtContextActions.nodeMenu(context)
        assertTrue(menu.isNotEmpty())
        val flat = menu.flatten()
        assertTrue(flat.any { it.action.id == "edit-text" })
        assertTrue(flat.none { it.action.id == "group" })
        val editGroup =
            menu.first { group ->
                group.any { it.action.group == MtActionGroup.EDIT }
            }
        assertEquals("delete", editGroup.last().action.id)
    }

    @Test
    fun canvasMenuHasNoNodeActions() {
        val menu = MtContextActions.canvasMenu(MtActionContext())
        val ids = menu.flatten().map { it.action.id }
        assertTrue("zoom-fit" in ids)
        assertFalse("delete" in ids)
    }

    @Test
    fun toolbarStaysShortAndContextual() {
        val multi =
            MtContextActions.toolbarActions(
                MtActionContext(selectionCount = 3),
            )
        assertTrue(multi.size <= 6)
        assertEquals("group", multi.first().action.id)
        val text =
            MtContextActions.toolbarActions(
                MtActionContext(selectionCount = 1, primaryKind = "Text"),
            )
        assertEquals("edit-text", text.first().action.id)
        val empty = MtContextActions.toolbarActions(MtActionContext())
        assertTrue(empty.any { it.action.id == "zoom-fit" })
    }

    @Test
    fun overflowExcludesToolbarActions() {
        val context = MtActionContext(selectionCount = 1, primaryKind = "Card")
        val toolbarIds =
            MtContextActions
                .toolbarActions(context)
                .map { it.action.id }
                .toSet()
        val overflow = MtContextActions.overflowActions(context)
        assertTrue(overflow.none { it.action.id in toolbarIds })
        assertTrue(overflow.isNotEmpty())
    }

    @Test
    fun targetSubmenuListsEnabledTargets() {
        val context =
            MtActionContext(
                enabledTargets = listOf(MtTarget.FLUTTER, MtTarget.HTML_CSS),
            )
        val submenu = MtContextActions.targetSubmenu(context, "export-target")
        assertEquals(2, submenu.size)
        assertEquals(MtTarget.FLUTTER, submenu[0].first)
    }

    @Test
    fun shortcutDispatchAndNormalization() {
        assertEquals("Ctrl+Shift+G", MtShortcuts.normalize("shift+ctrl+g"))
        assertEquals(
            "duplicate",
            MtShortcuts.dispatch("ctrl+d", editingText = false)?.id,
        )
        assertNull(MtShortcuts.dispatch("enter", editingText = true))
        assertEquals(
            "edit-text",
            MtShortcuts.dispatch("enter", editingText = false)?.id,
        )
        assertTrue(MtShortcuts.conflicts().isEmpty())
    }

    @Test
    fun fuzzyMatchingRanksWordStarts() {
        assertNotNull(MtFuzzy.score("exp", "Export target"))
        assertNull(MtFuzzy.score("xyz", "Export target"))
        val ranked =
            MtFuzzy.rank(
                "al",
                listOf("Apply auto-layout", "Align left", "Delete"),
            ) { it }
        assertEquals("Align left", ranked.first())
    }

    @Test
    fun commandPaletteRecentsAndHighlight() {
        val context = MtActionContext(selectionCount = 1, primaryKind = "Text")
        var palette = MtCommandPalette().recordUse("duplicate")
        assertEquals(
            "duplicate",
            palette
                .entries(context)
                .first()
                .action.id,
        )
        palette = palette.withQuery("del")
        val entries = palette.entries(context)
        assertTrue(entries.any { it.action.id == "delete" })
        palette = palette.moveHighlight(1, entries.size)
        assertNotNull(palette.highlightedEntry(context))
        palette = palette.moveHighlight(-1, entries.size)
        assertEquals(0, palette.highlighted)
    }
}

class GeoTest {
    @Test
    fun rectGeometry() {
        val a = MtRect(0.0, 0.0, 100.0, 100.0)
        val b = MtRect(50.0, 50.0, 100.0, 100.0)
        assertTrue(a.intersects(b))
        assertEquals(2500.0, a.overlapArea(b))
        assertEquals(MtRect(0.0, 0.0, 150.0, 150.0), a.union(b))
        assertTrue(a.contains(MtPoint(50.0, 50.0)))
        assertFalse(a.contains(MtPoint(150.0, 50.0)))
        assertEquals(50.0, a.distanceTo(MtPoint(150.0, 50.0)), 0.001)
    }

    @Test
    fun sizeAndInsetsMath() {
        val size = MtSize(100.0, 50.0)
        assertEquals(2.0, size.aspectRatio)
        assertEquals(MtSize(84.0, 34.0), size.insetBy(MtInsets.all(8.0)))
        assertEquals(0.5, size.scaleToFit(MtSize(50.0, 50.0)))
        assertTrue(abs(size.diagonal - 111.8) < 0.1)
    }

    @Test
    fun numberFormatting() {
        assertEquals("16", mtFormatNumber(16.0))
        assertEquals("16.5", mtFormatNumber(16.5))
        assertEquals("360 x 640", mtFormatSize(MtSize(360.0, 640.0)))
        assertEquals("150%", mtFormatZoom(1.5))
    }

    @Test
    fun directionHelpers() {
        assertEquals(MtDirection.SOUTH, MtDirection.NORTH.opposite())
        assertEquals(MtDirection.NORTH_EAST, MtDirection.NORTH.clockwise())
        assertTrue(MtDirection.NORTH_EAST.isDiagonal)
        assertEquals(MtPoint(10.0, -10.0), MtDirection.NORTH_EAST.toPoint(10.0))
    }
}
