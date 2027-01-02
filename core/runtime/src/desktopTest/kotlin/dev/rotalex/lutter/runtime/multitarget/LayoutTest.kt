package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class LayoutTest {
    @Test
    public fun columnStacksWithGapAndPadding() {
        val root =
            resolved(
                "root",
                "Column",
                mapOf("padding" to num(10.0), "gap" to num(5.0)),
                listOf(
                    resolved("a", "Box", mapOf("width" to num(50.0), "height" to num(20.0))),
                    resolved("b", "Box", mapOf("width" to num(30.0), "height" to num(10.0))),
                ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(200.0, 200.0))
        val a = result.root.findById(MtId("a"))!!
        val b = result.root.findById(MtId("b"))!!
        assertEquals(10.0, a.rect.left)
        assertEquals(10.0, a.rect.top)
        assertEquals(35.0, b.rect.top)
        assertEquals(55.0, result.root.rect.height)
    }

    @Test
    public fun rowFlexWeights() {
        val root =
            resolved(
                "root",
                "Row",
                mapOf("fillMaxWidth" to bool(true)),
                listOf(
                    resolved("fixed", "Box", mapOf("width" to num(100.0), "height" to num(10.0))),
                    resolved("flex", "Box", mapOf("weight" to num(1.0), "height" to num(10.0))),
                    resolved("flex2", "Box", mapOf("weight" to num(2.0), "height" to num(10.0))),
                ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(400.0, 100.0))
        assertEquals(
            100.0,
            result.root
                .findById(MtId("flex"))!!
                .rect.width,
        )
        assertEquals(
            200.0,
            result.root
                .findById(MtId("flex2"))!!
                .rect.width,
        )
        assertEquals(
            200.0,
            result.root
                .findById(MtId("flex2"))!!
                .rect.left,
        )
    }

    @Test
    public fun arrangementSpaceBetween() {
        val root =
            resolved(
                "root",
                "Row",
                mapOf("arrangement" to txt("SpaceBetween")),
                listOf(
                    resolved("a", "Box", mapOf("width" to num(50.0), "height" to num(10.0))),
                    resolved("b", "Box", mapOf("width" to num(50.0), "height" to num(10.0))),
                ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(300.0, 100.0))
        assertEquals(
            0.0,
            result.root
                .findById(MtId("a"))!!
                .rect.left,
        )
        assertEquals(
            250.0,
            result.root
                .findById(MtId("b"))!!
                .rect.left,
        )
    }

    @Test
    public fun boxAlignment() {
        val root =
            resolved(
                "root",
                "Box",
                mapOf("width" to num(200.0), "height" to num(100.0), "alignment" to txt("Center")),
                listOf(resolved("child", "Box", mapOf("width" to num(40.0), "height" to num(20.0)))),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(300.0, 200.0))
        val child = result.root.findById(MtId("child"))!!
        assertEquals(80.0, child.rect.left)
        assertEquals(40.0, child.rect.top)
    }

    @Test
    public fun gridColumnsAndSpan() {
        val cells =
            (0 until 5).map { index ->
                resolved("cell" + index, "Box", mapOf("height" to num(30.0)))
            }
        val root =
            resolved(
                "root",
                "Grid",
                mapOf("columns" to num(2.0), "gap" to num(10.0)),
                cells,
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(210.0, 500.0))
        assertEquals(
            100.0,
            result.root
                .findById(MtId("cell0"))!!
                .rect.width,
        )
        assertEquals(
            110.0,
            result.root
                .findById(MtId("cell1"))!!
                .rect.left,
        )
        assertEquals(
            40.0,
            result.root
                .findById(MtId("cell2"))!!
                .rect.top,
        )
        assertEquals(
            80.0,
            result.root
                .findById(MtId("cell4"))!!
                .rect.top,
        )
    }

    @Test
    public fun gridAdaptiveColumns() {
        val cells =
            (0 until 8).map { index ->
                resolved("cell" + index, "Box", mapOf("height" to num(20.0)))
            }
        val root =
            resolved(
                "root",
                "Grid",
                mapOf("minCellWidth" to num(100.0), "gap" to num(0.0)),
                cells,
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(350.0, 500.0))
        assertEquals(
            0.0,
            result.root
                .findById(MtId("cell3"))!!
                .rect.left,
        )
        assertEquals(
            20.0,
            result.root
                .findById(MtId("cell3"))!!
                .rect.top,
        )
    }

    @Test
    public fun scrollViewportAndOffset() {
        val content =
            resolved(
                "content",
                "Column",
                children =
                    (0 until 10).map { index ->
                        resolved("row" + index, "Box", mapOf("width" to num(100.0), "height" to num(50.0)))
                    },
            )
        val root =
            resolved(
                "root",
                "Scroll",
                mapOf("scrollY" to num(120.0)),
                listOf(content),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(200.0, 200.0))
        assertEquals(200.0, result.root.rect.height)
        assertEquals(500.0, result.root.contentSize.height)
        assertEquals(120.0, result.root.scrollOffset.y)
        assertTrue(result.root.canScrollDown)
        assertEquals(
            -120.0,
            result.root
                .findById(MtId("row0"))!!
                .rect.top,
        )
    }

    @Test
    public fun scaffoldSlots() {
        val root =
            resolved(
                "root",
                "Scaffold",
                children =
                    listOf(
                        resolved("bar", "TopBar", mapOf("text" to txt("Title")), slot = "topBar"),
                        resolved("body", "Box", slot = "content"),
                        resolved("bottom", "BottomBar", slot = "bottomBar"),
                        resolved("fab", "Fab", mapOf("icon" to txt("add")), slot = "fab"),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(390.0, 844.0))
        assertEquals(
            64.0,
            result.root
                .findById(MtId("bar"))!!
                .rect.height,
        )
        assertEquals(
            64.0,
            result.root
                .findById(MtId("body"))!!
                .rect.top,
        )
        assertEquals(
            780.0,
            result.root
                .findById(MtId("bottom"))!!
                .rect.top,
        )
        val fab = result.root.findById(MtId("fab"))!!
        assertTrue(fab.rect.right <= 390.0 - 16.0 + 0.01)
        assertTrue(fab.rect.bottom <= 780.0 - 16.0 + 0.01)
    }

    @Test
    public fun textWrapping() {
        val root =
            resolved(
                "root",
                "Text",
                mapOf(
                    "text" to txt("one two three four five six seven eight"),
                    "fontSize" to num(16.0),
                ),
            )
        val narrow = MtLayoutEngine().layoutIn(root, MtSize(90.0, 500.0))
        val wide = MtLayoutEngine().layoutIn(root, MtSize(900.0, 500.0))
        assertTrue(narrow.root.rect.height > wide.root.rect.height)
        assertTrue(narrow.root.rect.width <= 90.0)
    }

    @Test
    public fun textMaxLinesEllipsis() {
        val layouter = MtTextLayouter()
        val layout =
            layouter.layout(
                "a very long sentence that keeps going and going",
                MtTextStyle(fontSize = 16.0),
                maxWidth = 100.0,
                maxLines = 2,
            )
        assertEquals(2, layout.lines.size)
        assertTrue(layout.truncated)
        assertTrue(layout.lines[1].ellipsized)
    }

    @Test
    public fun leafIntrinsics() {
        val engine = MtLayoutEngine()
        assertEquals(
            MtSize(52.0, 32.0),
            engine.leafIntrinsic(resolved("s", "Switch"), MtConstraints.Unbounded),
        )
        assertEquals(
            MtSize(24.0, 24.0),
            engine.leafIntrinsic(resolved("c", "Checkbox"), MtConstraints.Unbounded),
        )
        val icon =
            engine.leafIntrinsic(
                resolved("i", "Icon", mapOf("size" to num(32.0))),
                MtConstraints.Unbounded,
            )
        assertEquals(MtSize(32.0, 32.0), icon)
    }

    @Test
    public fun fillAndExplicitSize() {
        val root =
            resolved(
                "root",
                "Column",
                children =
                    listOf(
                        resolved("a", "Box", mapOf("fillMaxWidth" to bool(true), "height" to num(10.0))),
                        resolved("b", "Box", mapOf("width" to num(50.0), "height" to num(10.0))),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(320.0, 200.0))
        assertEquals(
            320.0,
            result.root
                .findById(MtId("a"))!!
                .rect.width,
        )
        assertEquals(
            50.0,
            result.root
                .findById(MtId("b"))!!
                .rect.width,
        )
    }

    @Test
    public fun aspectRatio() {
        val root =
            resolved(
                "root",
                "Box",
                mapOf("width" to num(160.0), "aspectRatio" to num(2.0)),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(400.0, 400.0))
        assertEquals(80.0, result.root.rect.height)
    }

    @Test
    public fun hiddenChildTakesNoSpace() {
        val root =
            resolved(
                "root",
                "Column",
                children =
                    listOf(
                        resolved("a", "Box", mapOf("height" to num(10.0), "width" to num(10.0))),
                        resolved(
                            "b",
                            "Box",
                            mapOf("height" to num(50.0), "width" to num(10.0), "visible" to bool(false)),
                        ),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(100.0, 100.0))
        assertEquals(10.0, result.root.rect.height)
    }

    @Test
    public fun marginOffsets() {
        val root =
            resolved(
                "root",
                "Column",
                children =
                    listOf(
                        resolved(
                            "a",
                            "Box",
                            mapOf(
                                "width" to num(10.0),
                                "height" to num(10.0),
                                "marginLeft" to num(7.0),
                                "marginTop" to num(3.0),
                            ),
                        ),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(100.0, 100.0))
        val a = result.root.findById(MtId("a"))!!
        assertEquals(7.0, a.rect.left)
        assertEquals(3.0, a.rect.top)
    }

    @Test
    public fun rowWrapFlow() {
        val root =
            resolved(
                "root",
                "Row",
                mapOf("wrap" to bool(true), "gap" to num(10.0)),
                (0 until 4).map { index ->
                    resolved("chip" + index, "Box", mapOf("width" to num(60.0), "height" to num(20.0)))
                },
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(150.0, 200.0))
        assertEquals(
            30.0,
            result.root
                .findById(MtId("chip2"))!!
                .rect.top,
        )
    }

    @Test
    public fun rtlRowMirroring() {
        val root =
            resolved(
                "root",
                "Row",
                mapOf("fillMaxWidth" to bool(true)),
                listOf(
                    resolved("a", "Box", mapOf("width" to num(50.0), "height" to num(10.0))),
                    resolved("b", "Box", mapOf("width" to num(50.0), "height" to num(10.0))),
                ),
            )
        val result =
            MtLayoutEngine().layout(
                root,
                MtConstraints.atMost(MtSize(200.0, 100.0)),
                MtLayoutDirection.Rtl,
            )
        assertTrue(
            result.root
                .findById(MtId("a"))!!
                .rect.left >
                result.root
                    .findById(MtId("b"))!!
                    .rect.left,
        )
    }

    @Test
    public fun hitTestDeepest() {
        val root =
            resolved(
                "root",
                "Box",
                mapOf("width" to num(200.0), "height" to num(200.0)),
                listOf(
                    resolved(
                        "inner",
                        "Button",
                        mapOf("text" to txt("Go"), "width" to num(80.0), "height" to num(40.0)),
                    ),
                ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(200.0, 200.0))
        val hit = result.root.hitTest(MtOffset(10.0, 10.0))
        assertEquals("inner", hit?.id?.value)
        assertNull(result.root.hitTest(MtOffset(500.0, 500.0)))
        val path = result.root.hitPath(MtOffset(10.0, 10.0))
        assertEquals(listOf("inner", "root"), path.map { it.id.value })
    }

    @Test
    public fun layoutDiff() {
        fun tree(height: Double): MtPlacedNode {
            val root =
                resolved(
                    "root",
                    "Column",
                    children =
                        listOf(
                            resolved("a", "Box", mapOf("width" to num(10.0), "height" to num(height))),
                        ),
                )
            return MtLayoutEngine().layoutIn(root, MtSize(100.0, 100.0)).root
        }
        val changes = diffPlacedTrees(tree(10.0), tree(30.0))
        assertTrue(changes.any { it.id.value == "a" && it.resized })
    }

    @Test
    public fun overflowDiagnostic() {
        val root =
            resolved(
                "root",
                "Row",
                children =
                    listOf(
                        resolved("a", "Box", mapOf("width" to num(500.0), "height" to num(10.0))),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(200.0, 100.0))
        assertTrue(result.hasOverflow || result.diagnostics.isNotEmpty())
    }

    @Test
    public fun dumpGoldenShape() {
        val root =
            resolved(
                "root",
                "Column",
                children = listOf(resolved("a", "Text", mapOf("text" to txt("Hi")))),
            )
        val dump = MtLayoutEngine().layoutIn(root, MtSize(200.0, 100.0)).root.dump()
        assertTrue(dump.contains("Column #root"))
        assertTrue(dump.contains("Text #a"))
    }

    @Test
    public fun listItemHeight() {
        val root =
            resolved(
                "root",
                "List",
                children =
                    (0 until 3).map { index ->
                        resolved("item" + index, "ListItem", mapOf("text" to txt("Row " + index)))
                    },
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(320.0, 500.0))
        assertEquals(
            56.0,
            result.root
                .findById(MtId("item0"))!!
                .rect.height,
        )
        assertEquals(
            112.0,
            result.root
                .findById(MtId("item2"))!!
                .rect.top,
        )
    }

    @Test
    public fun cardPaddingDefault() {
        val root =
            resolved(
                "root",
                "Card",
                children =
                    listOf(
                        resolved("a", "Box", mapOf("width" to num(10.0), "height" to num(10.0))),
                    ),
            )
        val result = MtLayoutEngine().layoutIn(root, MtSize(300.0, 300.0))
        assertEquals(
            16.0,
            result.root
                .findById(MtId("a"))!!
                .rect.left,
        )
        assertEquals(42.0, result.root.rect.height)
    }
}

public class TextLayoutTest {
    @Test
    public fun measurerOrdering() {
        val measurer = MtDeterministicTextMeasurer()
        val style = MtTextStyle(fontSize = 16.0)
        assertTrue(measurer.measureWidth("WWWW", style) > measurer.measureWidth("iiii", style))
        assertTrue(measurer.measureWidth("hello world", style) > measurer.measureWidth("hello", style))
        assertEquals(0.0, measurer.measureWidth("", style))
    }

    @Test
    public fun boldIsWider() {
        val measurer = MtDeterministicTextMeasurer()
        val regular = measurer.measureWidth("hello", MtTextStyle(16.0, MtFontWeight.Regular))
        val bold = measurer.measureWidth("hello", MtTextStyle(16.0, MtFontWeight.Bold))
        assertTrue(bold > regular)
    }

    @Test
    public fun explicitNewlines() {
        val layout = MtTextLayouter().layout("one\ntwo", MtTextStyle(16.0))
        assertEquals(2, layout.lines.size)
        assertEquals("two", layout.lines[1].text)
    }

    @Test
    public fun longWordHardBreak() {
        val layout =
            MtTextLayouter().layout(
                "supercalifragilistic",
                MtTextStyle(16.0),
                maxWidth = 50.0,
            )
        assertTrue(layout.lines.size > 1)
        assertTrue(layout.lines.all { it.width <= 50.0 + 0.01 })
    }

    @Test
    public fun caretIndexRoundTrip() {
        val layouter = MtTextLayouter()
        val style = MtTextStyle(16.0)
        val layout = layouter.layout("hello world", style)
        val line = layout.lines[0]
        val x = layouter.xAtIndex(line, style, 5)
        assertEquals(5, layouter.indexAtX(line, style, x))
    }

    @Test
    public fun selectionRects() {
        val layouter = MtTextLayouter()
        val layout = layouter.layout("hello world", MtTextStyle(16.0))
        val rects = layouter.selectionRects(layout, 0, 5, MtOffset.Zero, layout.width)
        assertEquals(1, rects.size)
        assertTrue(rects[0].width > 0.0)
    }

    @Test
    public fun intrinsicWidths() {
        val layouter = MtTextLayouter()
        val style = MtTextStyle(16.0)
        assertTrue(
            layouter.maxIntrinsicWidth("hello world", style) >
                layouter.minIntrinsicWidth("hello world", style),
        )
    }
}
