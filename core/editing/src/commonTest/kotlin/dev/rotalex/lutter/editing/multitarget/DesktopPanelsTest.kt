package dev.rotalex.lutter.editing.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopPanelsTest {
    private fun leaf(id: String) = LayoutNode.Leaf(id)

    private fun sample(): LayoutNode =
        LayoutNode.Split(
            SplitOrientation.HORIZONTAL,
            leaf("layers"),
            LayoutNode.Split(
                SplitOrientation.VERTICAL,
                leaf("canvas"),
                LayoutNode.Tabs(listOf("problems", "console"), 0),
                0.8,
            ),
            0.2,
        )

    @Test
    fun catalogHasPanelsPerSide() {
        assertTrue(PanelCatalog.panels.size >= 36)
        assertTrue(PanelCatalog.bySide(DockSide.LEFT).isNotEmpty())
        assertTrue(PanelCatalog.bySide(DockSide.RIGHT).isNotEmpty())
        assertTrue(PanelCatalog.bySide(DockSide.BOTTOM).isNotEmpty())
        assertEquals("Inspector", PanelCatalog.byId("inspector")?.title)
        assertNull(PanelCatalog.byId("nope"))
    }

    @Test
    fun catalogSearch() {
        assertTrue(PanelCatalog.search("inspector").any { it.id == "inspector" })
        assertTrue(PanelCatalog.search("generated code").any { it.id == "code" })
        assertEquals(PanelCatalog.panels.size, PanelCatalog.search("").size)
    }

    @Test
    fun panelIdsTraversal() {
        assertEquals(
            listOf("layers", "canvas", "problems", "console"),
            DockLayout.panelIds(sample()),
        )
        assertTrue(DockLayout.contains(sample(), "console"))
        assertFalse(DockLayout.contains(sample(), "inspector"))
    }

    @Test
    fun visiblePanelsUseActiveTab() {
        assertEquals(
            listOf("layers", "canvas", "problems"),
            DockLayout.visiblePanels(sample()),
        )
        val activated = DockLayout.activateTab(sample(), "console")
        assertEquals(
            listOf("layers", "canvas", "console"),
            DockLayout.visiblePanels(activated),
        )
    }

    @Test
    fun removeCollapsesSplits() {
        val removed = DockLayout.remove(sample(), "layers")
        assertNotNull(removed)
        assertEquals(listOf("canvas", "problems", "console"), DockLayout.panelIds(removed))
        val removedTab = DockLayout.remove(sample(), "problems")
        assertEquals(
            listOf("layers", "canvas", "console"),
            DockLayout.panelIds(removedTab!!),
        )
        assertNull(DockLayout.remove(leaf("canvas"), "canvas"))
    }

    @Test
    fun splitRightAndLeft() {
        val right = DockLayout.split(leaf("canvas"), "canvas", "inspector", DockSide.RIGHT)
        assertEquals(listOf("canvas", "inspector"), DockLayout.panelIds(right))
        val left = DockLayout.split(leaf("canvas"), "canvas", "layers", DockSide.LEFT)
        assertEquals(listOf("layers", "canvas"), DockLayout.panelIds(left))
        val bottom = DockLayout.split(leaf("canvas"), "canvas", "console", DockSide.BOTTOM)
        assertTrue(bottom is LayoutNode.Split)
        assertEquals(SplitOrientation.VERTICAL, (bottom as LayoutNode.Split).orientation)
    }

    @Test
    fun addTabConvertsLeaf() {
        val tabbed = DockLayout.addTab(leaf("canvas"), "canvas", "preview")
        assertTrue(tabbed is LayoutNode.Tabs)
        assertEquals("preview", (tabbed as LayoutNode.Tabs).activePanel())
        val more = DockLayout.addTab(tabbed, "canvas", "diff")
        assertEquals(listOf("canvas", "preview", "diff"), DockLayout.panelIds(more))
    }

    @Test
    fun movePanelBetweenRegions() {
        val moved = DockLayout.movePanel(sample(), "console", "layers", DockSide.BOTTOM)
        assertEquals(4, DockLayout.panelIds(moved).size)
        assertEquals(DockLayout.panelIds(moved).distinct().size, 4)
        val tabbed = DockLayout.movePanel(sample(), "console", "canvas", DockSide.CENTER)
        assertTrue(DockLayout.visiblePanels(tabbed).contains("console"))
    }

    @Test
    fun movePanelNoOps() {
        val layout = sample()
        assertEquals(layout, DockLayout.movePanel(layout, "canvas", "canvas", DockSide.LEFT))
        assertEquals(layout, DockLayout.movePanel(layout, "missing", "canvas", DockSide.LEFT))
    }

    @Test
    fun auditFindsDuplicatesAndUnknown() {
        val bad =
            LayoutNode.Split(
                SplitOrientation.HORIZONTAL,
                leaf("canvas"),
                LayoutNode.Tabs(listOf("canvas", "mystery"), 0),
                0.5,
            )
        val issues = DockLayout.audit(bad)
        assertTrue(issues.any { it.contains("more than once") })
        assertTrue(issues.any { it.contains("unknown panel mystery") })
        assertTrue(DockLayout.audit(sample()).isEmpty())
    }

    @Test
    fun auditFindsBadFraction() {
        val bad = LayoutNode.Split(SplitOrientation.HORIZONTAL, leaf("a"), leaf("b"), 0.01)
        assertTrue(DockLayout.audit(bad).any { it.contains("fraction") })
        val fixed = DockLayout.normalized(bad) as LayoutNode.Split
        assertEquals(0.05, fixed.fraction)
    }

    @Test
    fun resizeFractionHonorsMinimums() {
        val fraction =
            DockLayout.resizeFraction(
                requestedFraction = 0.05,
                totalSize = 1000.0,
                firstMin = 200.0,
                secondMin = 300.0,
            )
        assertEquals(0.2, fraction)
        val maxed = DockLayout.resizeFraction(0.99, 1000.0, 200.0, 300.0)
        assertEquals(0.7, maxed)
        assertEquals(0.5, DockLayout.resizeFraction(0.5, 0.0, 10.0, 10.0))
    }

    @Test
    fun childSizesSplitAvailableSpace() {
        val (first, second) = DockLayout.childSizes(0.25, 1006.0, divider = 6.0)
        assertEquals(250.0, first)
        assertEquals(750.0, second)
    }

    @Test
    fun codecRoundTrip() {
        val layout = sample()
        val encoded = LayoutCodec.encode(layout)
        assertTrue(encoded.startsWith("v2:"))
        assertEquals(layout, LayoutCodec.decode(encoded))
    }

    @Test
    fun codecRoundTripPresets() {
        for (preset in LayoutPresets.presets) {
            val decoded = LayoutCodec.decode(LayoutCodec.encode(preset.layout))
            assertEquals(
                DockLayout.panelIds(preset.layout),
                DockLayout.panelIds(decoded!!),
                preset.id,
            )
            assertTrue(DockLayout.audit(preset.layout).isEmpty(), preset.id)
        }
    }

    @Test
    fun codecRejectsMalformed() {
        assertNull(LayoutCodec.decode(""))
        assertNull(LayoutCodec.decode("v2:h(0.5,canvas"))
        assertNull(LayoutCodec.decode("v2:t(@0)"))
        assertNull(LayoutCodec.decode("v2:canvas)extra"))
    }

    @Test
    fun codecMigratesV1() {
        val migrated = LayoutCodec.decode("v1:layers,canvas,inspector")
        assertNotNull(migrated)
        assertEquals(
            listOf("layers", "canvas", "inspector"),
            DockLayout.panelIds(migrated),
        )
    }

    @Test
    fun workspaceStateEncodeDecode() {
        val state =
            DesktopWorkspaceState(
                layout = sample(),
                panels =
                    mapOf(
                        "layers" to PanelState("layers", visible = true, pinned = true, width = 300.0),
                        "console" to PanelState("console", visible = false, floating = true),
                    ),
                activePanelId = "canvas",
                presetId = "code",
                leftCollapsed = true,
                bottomCollapsed = true,
            )
        val decoded = DesktopWorkspaceState.decode(state.encode())
        assertEquals("code", decoded.presetId)
        assertEquals("canvas", decoded.activePanelId)
        assertTrue(decoded.leftCollapsed)
        assertFalse(decoded.rightCollapsed)
        assertTrue(decoded.bottomCollapsed)
        assertTrue(decoded.stateOf("layers").pinned)
        assertFalse(decoded.stateOf("console").visible)
        assertTrue(decoded.stateOf("console").floating)
        assertEquals(DockLayout.panelIds(sample()), DockLayout.panelIds(decoded.layout))
    }

    @Test
    fun workspaceStateDecodeCorruptFallsBack() {
        val decoded = DesktopWorkspaceState.decode("garbage(((")
        assertEquals("design", decoded.presetId)
        assertTrue(DockLayout.panelIds(decoded.layout).isNotEmpty())
    }

    @Test
    fun workspaceStateVisibilityAndCollapse() {
        val state = DesktopWorkspaceState(sample())
        val hidden = state.withVisibility("layers", false)
        assertFalse(hidden.stateOf("layers").visible)
        assertTrue(state.stateOf("layers").visible)
        val collapsed = state.withSideCollapsed(DockSide.RIGHT, true)
        assertTrue(collapsed.isSideCollapsed(DockSide.RIGHT))
        assertFalse(collapsed.isSideCollapsed(DockSide.LEFT))
    }

    @Test
    fun dockDropZones() {
        assertEquals(DockDropZone.LEFT, DockDragPreview.zoneAt(10.0, 200.0, 400.0, 400.0))
        assertEquals(DockDropZone.RIGHT, DockDragPreview.zoneAt(390.0, 200.0, 400.0, 400.0))
        assertEquals(DockDropZone.TOP, DockDragPreview.zoneAt(200.0, 10.0, 400.0, 400.0))
        assertEquals(DockDropZone.BOTTOM, DockDragPreview.zoneAt(200.0, 390.0, 400.0, 400.0))
        assertEquals(DockDropZone.CENTER_TAB, DockDragPreview.zoneAt(200.0, 200.0, 400.0, 400.0))
        assertEquals(DockDropZone.NONE, DockDragPreview.zoneAt(-5.0, 200.0, 400.0, 400.0))
    }

    @Test
    fun dockDropPreviewFractions() {
        assertEquals(listOf(0.0, 0.0, 0.5, 1.0), DockDragPreview.previewFractions(DockDropZone.LEFT))
        assertEquals(listOf(0.5, 0.0, 0.5, 1.0), DockDragPreview.previewFractions(DockDropZone.RIGHT))
        assertEquals(listOf(0.0, 0.0, 1.0, 1.0), DockDragPreview.previewFractions(DockDropZone.CENTER_TAB))
    }

    @Test
    fun dockDropAppliesMove() {
        val dropped = DockDragPreview.applyDrop(sample(), "console", "layers", DockDropZone.BOTTOM)
        assertEquals(4, DockLayout.panelIds(dropped).distinct().size)
        val unchanged = DockDragPreview.applyDrop(sample(), "console", "layers", DockDropZone.NONE)
        assertEquals(sample(), unchanged)
    }

    @Test
    fun panelFocusTraversal() {
        val state = DesktopWorkspaceState(sample())
        assertEquals(listOf("layers", "canvas", "problems"), PanelFocus.order(sample(), state))
        assertEquals("canvas", PanelFocus.next(sample(), state, "layers"))
        assertEquals("layers", PanelFocus.next(sample(), state, "problems"))
        assertEquals("problems", PanelFocus.previous(sample(), state, "layers"))
    }

    @Test
    fun panelFocusSkipsHidden() {
        val state = DesktopWorkspaceState(sample()).withVisibility("canvas", false)
        assertEquals(listOf("layers", "problems"), PanelFocus.order(sample(), state))
        assertEquals("problems", PanelFocus.next(sample(), state, "layers"))
    }

    @Test
    fun windowRestoreClampsToMonitor() {
        val monitors = listOf(MonitorBounds(0.0, 0.0, 1920.0, 1080.0, primary = true))
        val restored =
            WindowPlacementPolicy.restore(
                WindowPlacement(1800.0, 900.0, 1200.0, 800.0),
                monitors,
            )
        assertTrue(restored.x + restored.width <= 1920.0)
        assertTrue(restored.y + restored.height <= 1080.0)
    }

    @Test
    fun windowRestoreOffscreenCentersOnPrimary() {
        val monitors =
            listOf(
                MonitorBounds(0.0, 0.0, 1920.0, 1080.0, primary = true),
                MonitorBounds(1920.0, 0.0, 1920.0, 1080.0),
            )
        val restored =
            WindowPlacementPolicy.restore(
                WindowPlacement(9000.0, 9000.0, 1000.0, 700.0),
                monitors,
            )
        assertTrue(restored.x >= 0.0 && restored.x < 1920.0)
        assertTrue(restored.y >= 0.0 && restored.y < 1080.0)
    }

    @Test
    fun windowRestorePicksOverlappingMonitor() {
        val monitors =
            listOf(
                MonitorBounds(0.0, 0.0, 1920.0, 1080.0, primary = true),
                MonitorBounds(1920.0, 0.0, 2560.0, 1440.0),
            )
        val restored =
            WindowPlacementPolicy.restore(
                WindowPlacement(3000.0, 200.0, 1200.0, 900.0),
                monitors,
            )
        assertEquals(3000.0, restored.x)
        assertEquals(1200.0, restored.width)
    }

    @Test
    fun windowSnapToEdges() {
        val monitor = MonitorBounds(0.0, 0.0, 1920.0, 1080.0)
        val snapped =
            WindowPlacementPolicy.snapped(
                WindowPlacement(8.0, 12.0, 1000.0, 700.0),
                monitor,
            )
        assertEquals(0.0, snapped.x)
        assertEquals(0.0, snapped.y)
        val right =
            WindowPlacementPolicy.snapped(
                WindowPlacement(915.0, 100.0, 1000.0, 700.0),
                monitor,
            )
        assertEquals(920.0, right.x)
    }

    @Test
    fun windowTileHalves() {
        val monitor = MonitorBounds(100.0, 0.0, 1920.0, 1080.0)
        val left = WindowPlacementPolicy.tile(monitor, DockSide.LEFT)
        assertEquals(100.0, left.x)
        assertEquals(960.0, left.width)
        val right = WindowPlacementPolicy.tile(monitor, DockSide.RIGHT)
        assertEquals(1060.0, right.x)
        assertEquals(960.0, right.width)
    }

    @Test
    fun responsiveAutoHide() {
        val layout = LayoutPresets.design.layout
        assertTrue(PanelResponsive.autoHide(1600.0, layout).isEmpty())
        val narrow = PanelResponsive.autoHide(700.0, layout)
        assertFalse(narrow.contains("canvas"))
        assertTrue(narrow.isNotEmpty())
        assertTrue(PanelResponsive.bottomOverlays(500.0))
        assertFalse(PanelResponsive.bottomOverlays(900.0))
    }

    @Test
    fun responsiveWidthsClamp() {
        assertEquals(200.0, PanelResponsive.leftWidth(600.0))
        assertEquals(360.0, PanelResponsive.leftWidth(3000.0))
        assertEquals(240.0, PanelResponsive.rightWidth(600.0))
        assertEquals(420.0, PanelResponsive.rightWidth(3000.0))
    }

    @Test
    fun presetsAreDistinctAndValid() {
        assertEquals(5, LayoutPresets.presets.size)
        assertEquals(
            LayoutPresets.presets.size,
            LayoutPresets.presets
                .map { it.id }
                .distinct()
                .size,
        )
        for (preset in LayoutPresets.presets) {
            assertTrue(DockLayout.depth(preset.layout) >= 1)
            assertTrue(preset.description.isNotBlank())
        }
        assertNotNull(LayoutPresets.byId("focus"))
        assertNull(LayoutPresets.byId("missing"))
    }
}

class DesktopPanelsExtensionTest {
    @Test
    fun layoutDiffDetectsChanges() {
        val before =
            LayoutNode.Split(
                SplitOrientation.HORIZONTAL,
                LayoutNode.Leaf("layers"),
                LayoutNode.Leaf("canvas"),
                0.2,
            )
        val after =
            LayoutNode.Split(
                SplitOrientation.HORIZONTAL,
                LayoutNode.Leaf("canvas"),
                LayoutNode.Leaf("inspector"),
                0.7,
            )
        val diff = LayoutOperations.diff(before, after)
        assertEquals(listOf("inspector"), diff.addedPanels)
        assertEquals(listOf("layers"), diff.removedPanels)
        assertTrue(LayoutOperations.diff(before, before).isEmpty)
    }

    @Test
    fun togglePanelAddsAndRemoves() {
        val layout = LayoutNode.Leaf("canvas")
        val added = LayoutOperations.togglePanel(layout, "inspector", "canvas")
        assertTrue(DockLayout.contains(added, "inspector"))
        val removed = LayoutOperations.togglePanel(added, "inspector", "canvas")
        assertFalse(DockLayout.contains(removed, "inspector"))
        assertTrue(DockLayout.contains(removed, "canvas"))
    }

    @Test
    fun mergePresetUpdateAddsNewPanels() {
        val user = LayoutNode.Leaf("canvas")
        val oldPreset = LayoutNode.Leaf("canvas")
        val newPreset =
            LayoutNode.Split(
                SplitOrientation.HORIZONTAL,
                LayoutNode.Leaf("canvas"),
                LayoutNode.Leaf("targets"),
                0.7,
            )
        val merged = LayoutOperations.mergePresetUpdate(user, oldPreset, newPreset)
        assertTrue(DockLayout.contains(merged, "targets"))
    }

    @Test
    fun dividerDragFractionAndSnap() {
        val drag = DividerDrag(SplitOrientation.HORIZONTAL, 0.5, totalSize = 1000.0)
        assertEquals(0.6, drag.fractionAfter(100.0))
        assertTrue(drag.hitsLimit(-600.0))
        assertFalse(drag.hitsLimit(10.0))
        assertEquals(0.5, drag.snappedFraction(5.0))
    }

    @Test
    fun tabOverflowKeepsActiveVisible() {
        val ids = listOf("a", "b", "c", "d", "e")
        assertEquals(5, TabOverflow.visibleCount(5, 100.0, 600.0))
        val overflow = TabOverflow.overflowTabs(ids, "e", 100.0, 320.0)
        assertFalse(overflow.contains("e"))
        assertTrue(overflow.isNotEmpty())
        assertEquals(80.0, TabOverflow.shrunkTabWidth(5, 400.0, 120.0))
    }

    @Test
    fun floatingPanelsStacking() {
        val floating = FloatingPanels()
        floating.float("inspector")
        floating.float("code")
        assertEquals("code", floating.topmost())
        floating.bringToFront("inspector")
        assertEquals("inspector", floating.topmost())
        assertEquals(1, floating.zIndex("inspector"))
        floating.dock("inspector")
        assertEquals(-1, floating.zIndex("inspector"))
    }

    @Test
    fun panelActionsAndCloseGuard() {
        val layout = LayoutNode.Leaf("canvas")
        assertFalse(PanelActions.canClose(layout, "canvas"))
        val two = DockLayout.split(layout, "canvas", "inspector", DockSide.RIGHT)
        assertTrue(PanelActions.canClose(two, "inspector"))
        assertTrue(PanelActions.actionsFor("inspector", floating = false).contains("float"))
        assertTrue(PanelActions.actionsFor("inspector", floating = true).contains("dock"))
    }
}
