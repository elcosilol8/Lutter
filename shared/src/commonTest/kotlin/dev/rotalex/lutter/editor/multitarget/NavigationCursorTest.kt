package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private fun screen(
    id: String,
    name: String,
    routes: List<String>,
): MtScreen =
    MtScreen(
        id = MtId(id),
        name = name,
        root =
            MtNode(
                MtId(id + "-root"),
                "Column",
                children =
                    routes.mapIndexed { index, route ->
                        MtNode(
                            MtId(id + "-btn" + index),
                            "Button",
                            listOf(
                                MtProp("label", MtValue.Text("Go")),
                                MtProp("route", MtValue.Text(route)),
                            ),
                        )
                    },
            ),
        route = MtNaming.routeFor(name),
    )

class NavigationGraphTest {
    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "App",
            screens =
                listOf(
                    screen("home", "Home", listOf("details", "settings")),
                    screen("details", "Details", listOf("home")),
                    screen("settings", "Settings", emptyList()),
                    screen("orphan", "Orphan", listOf("nowhere")),
                ),
        )

    @Test
    fun reachabilityAndMissingDestinations() {
        val graph = MtNavigationGraph.fromDocument(document())
        assertEquals(
            setOf(MtId("home"), MtId("details"), MtId("settings")),
            graph.reachable(),
        )
        assertEquals(listOf(MtId("orphan")), graph.unreachable())
        assertEquals(listOf("nowhere"), graph.missingDestinations())
        assertEquals(listOf(MtId("settings")), graph.deadEnds())
        assertTrue(graph.hasCycle())
    }

    @Test
    fun shortestPath() {
        val graph = MtNavigationGraph.fromDocument(document())
        assertEquals(
            listOf(MtId("home"), MtId("details")),
            graph.pathTo(MtId("details")),
        )
        assertEquals(listOf(MtId("home")), graph.pathTo(MtId("home")))
        assertTrue(graph.pathTo(MtId("orphan")).isEmpty())
    }

    @Test
    fun diagnosticsForGraphProblems() {
        val graph = MtNavigationGraph.fromDocument(document())
        val diagnostics = graph.diagnostics(MtTarget.FLUTTER)
        assertTrue(diagnostics.any { it.code == "MT025" })
        assertTrue(diagnostics.any { it.code == "MT026" })
    }

    @Test
    fun componentVariantsVaryBooleansFully() {
        val variants =
            MtComponentVariants.build(
                mapOf(
                    "enabled" to listOf("true", "false"),
                    "checked" to listOf("true", "false"),
                    "label" to listOf("Short", "A much longer label"),
                ),
            )
        assertEquals(5, variants.size)
        assertTrue(variants.any { it.values["enabled"] == "false" })
        assertTrue(variants.any { it.label().contains("longer") })
        assertEquals(
            1,
            MtComponentVariants.build(emptyMap()).size,
        )
    }

    @Test
    fun assetVariantsPerTarget() {
        val android = MtAssetVariants.variantsFor(MtTarget.ANDROID_XML, "hero.png")
        assertEquals(5, android.size)
        assertTrue(android.any { it.startsWith("drawable-xxhdpi/") })
        val flutter = MtAssetVariants.variantsFor(MtTarget.FLUTTER, "hero.png")
        assertEquals(listOf("hero.png", "2x/hero.png", "3x/hero.png"), flutter)
        val ios = MtAssetVariants.variantsFor(MtTarget.SWIFTUI, "hero.png")
        assertTrue("hero@3x.png" in ios)
        assertEquals(
            MtSize(300.0, 150.0),
            MtAssetVariants.pixelSize(MtSize(100.0, 50.0), 3.0),
        )
    }
}

class CursorGuideTest {
    @Test
    fun cursorPriority() {
        assertEquals(
            MtCursor.GRABBING,
            MtCursorLogic.resolve(
                MtTool.SELECT,
                dragging = false,
                panning = true,
                handle = MtHandle.EAST,
                overRotation = false,
                guideAxis = null,
                hoveredKind = "Button",
            ),
        )
        assertEquals(
            MtCursor.EW_RESIZE,
            MtCursorLogic.resolve(
                MtTool.SELECT,
                dragging = false,
                panning = false,
                handle = MtHandle.EAST,
                overRotation = false,
                guideAxis = MtAxis.VERTICAL,
                hoveredKind = "Button",
            ),
        )
        assertEquals(
            MtCursor.COLUMN_RESIZE,
            MtCursorLogic.resolve(
                MtTool.SELECT,
                dragging = false,
                panning = false,
                handle = null,
                overRotation = false,
                guideAxis = MtAxis.VERTICAL,
                hoveredKind = "Button",
            ),
        )
        assertEquals(
            MtCursor.POINTER,
            MtCursorLogic.resolve(
                MtTool.SELECT,
                dragging = false,
                panning = false,
                handle = null,
                overRotation = false,
                guideAxis = null,
                hoveredKind = "Button",
            ),
        )
        assertEquals(
            MtCursor.CROSSHAIR,
            MtCursorLogic.resolve(
                MtTool.FRAME,
                dragging = false,
                panning = false,
                handle = null,
                overRotation = false,
                guideAxis = null,
                hoveredKind = null,
            ),
        )
    }

    @Test
    fun guideDragCreateMoveDelete() {
        var guides = MtGuideSet()
        val drag =
            MtGuideDrag(MtAxis.VERTICAL, 100.0, fromRuler = true)
                .update(MtPoint(120.0, 300.0))
        guides = drag.finish(guides, MtPoint(120.0, 300.0), "g1")
        assertEquals(1, guides.guides.size)
        assertEquals(120.0, guides.guides.first().position)
        val move =
            MtGuideDrag(MtAxis.VERTICAL, 120.0, false, existingId = "g1")
                .update(MtPoint(200.0, 300.0))
        guides = move.finish(guides, MtPoint(200.0, 300.0), "unused")
        assertEquals(200.0, guides.guides.first().position)
        val delete = MtGuideDrag(MtAxis.VERTICAL, 200.0, false, existingId = "g1")
        guides = delete.finish(guides, MtPoint(200.0, 5.0), "unused")
        assertTrue(guides.guides.isEmpty())
    }

    @Test
    fun guideDragSnapsToGrid() {
        val grid = MtGridConfig(spacing = 8.0)
        val drag =
            MtGuideDrag(MtAxis.HORIZONTAL, 0.0, fromRuler = true)
                .update(
                    MtPoint(50.0, 13.0),
                    grid = grid,
                    snapThresholdCanvas = 6.0,
                )
        assertEquals(16.0, drag.position)
    }

    @Test
    fun zoomMarqueeFitsRegion() {
        val viewport = MtViewport.IDENTITY
        val zoomed =
            MtZoomMarquee.applyDrag(
                viewport,
                MtPoint(100.0, 100.0),
                MtPoint(300.0, 200.0),
                MtSize(800.0, 600.0),
            )
        assertTrue(zoomed.scale > 1.0)
        val center = zoomed.canvasToScreen(MtPoint(200.0, 150.0))
        assertEquals(400.0, center.x, 1.0)
        assertEquals(300.0, center.y, 1.0)
        val clicked =
            MtZoomMarquee.applyClick(
                viewport,
                MtPoint(400.0, 300.0),
                zoomOut = false,
            )
        assertTrue(clicked.scale > 1.0)
    }

    @Test
    fun scrollbarGeometry() {
        val hidden =
            MtScrollbar.compute(
                MtAxis.VERTICAL,
                contentStart = 0.0,
                contentLength = 400.0,
                offset = 0.0,
                scale = 1.0,
                viewLength = 600.0,
            )
        assertFalse(hidden.visible)
        val shown =
            MtScrollbar.compute(
                MtAxis.VERTICAL,
                contentStart = 0.0,
                contentLength = 2000.0,
                offset = 0.0,
                scale = 1.0,
                viewLength = 600.0,
            )
        assertTrue(shown.visible)
        assertEquals(0.0, shown.thumbStart)
        assertTrue(shown.thumbLength >= MtScrollbar.MIN_THUMB)
        val scrolled =
            MtScrollbar.compute(
                MtAxis.VERTICAL,
                contentStart = 0.0,
                contentLength = 2000.0,
                offset = -1400.0,
                scale = 1.0,
                viewLength = 600.0,
            )
        assertEquals(
            600.0 - scrolled.thumbLength,
            scrolled.thumbStart,
            0.5,
        )
    }

    @Test
    fun alignOpsDeltas() {
        val nodes =
            listOf(
                MtHitNode(MtId("a"), "Box", MtRect(10.0, 0.0, 50.0, 50.0), 1, 0),
                MtHitNode(MtId("b"), "Box", MtRect(100.0, 20.0, 50.0, 50.0), 1, 1),
            )
        val deltas = MtAlignOps.alignDeltas(nodes, MtAlignH.START)
        assertEquals(0.0, deltas[MtId("a")]?.x)
        assertEquals(-90.0, deltas[MtId("b")]?.x)
        val keyDeltas = MtAlignOps.alignDeltas(nodes, MtAlignH.START, MtId("b"))
        assertEquals(90.0, keyDeltas[MtId("a")]?.x)
        assertTrue(MtAlignOps.maxDelta(deltas) >= 90.0)
    }
}
