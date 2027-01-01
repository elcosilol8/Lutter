package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private fun leaf(
    id: String,
    kind: String = "Box",
    width: Double = 100.0,
    height: Double = 40.0,
): MtLayoutNode =
    MtLayoutNode(
        id = MtId(id),
        kind = kind,
        widthSizing = MtAxisSizing.fixed(width),
        heightSizing = MtAxisSizing.fixed(height),
    )

private fun column(
    id: String,
    children: List<MtLayoutNode>,
    gap: Double = 0.0,
    padding: MtInsets = MtInsets.ZERO,
    alignH: MtAlignH = MtAlignH.START,
    arrangement: MtArrangement = MtArrangement.START,
): MtLayoutNode =
    MtLayoutNode(
        id = MtId(id),
        kind = "Column",
        layout =
            MtAutoLayout(
                direction = MtLayoutDirection.VERTICAL,
                gap = gap,
                padding = padding,
                alignH = alignH,
                arrangement = arrangement,
            ),
        widthSizing = MtAxisSizing.fill(),
        heightSizing = MtAxisSizing.fill(),
        children = children,
    )

private fun row(
    id: String,
    children: List<MtLayoutNode>,
    gap: Double = 0.0,
    padding: MtInsets = MtInsets.ZERO,
    alignV: MtAlignV = MtAlignV.TOP,
    arrangement: MtArrangement = MtArrangement.START,
    wrap: Boolean = false,
): MtLayoutNode =
    MtLayoutNode(
        id = MtId(id),
        kind = "Row",
        layout =
            MtAutoLayout(
                direction = MtLayoutDirection.HORIZONTAL,
                gap = gap,
                padding = padding,
                alignV = alignV,
                arrangement = arrangement,
                wrap = wrap,
            ),
        widthSizing = MtAxisSizing.fill(),
        heightSizing = MtAxisSizing.fill(),
        children = children,
    )

class AutoLayoutSolverTest {
    @Test
    fun columnStacksWithGapAndPadding() {
        val root =
            column(
                "root",
                listOf(leaf("a"), leaf("b"), leaf("c")),
                gap = 10.0,
                padding = MtInsets.all(16.0),
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 640.0))
        assertEquals(16.0, result.rectOf(MtId("a"))?.top)
        assertEquals(66.0, result.rectOf(MtId("b"))?.top)
        assertEquals(116.0, result.rectOf(MtId("c"))?.top)
        assertEquals(16.0, result.rectOf(MtId("a"))?.left)
        assertFalse(result.hasOverflow)
    }

    @Test
    fun rowFillSharesRemainingSpaceByWeight() {
        val fillOne = leaf("a").copy(widthSizing = MtAxisSizing.fill(1.0))
        val fillTwo = leaf("b").copy(widthSizing = MtAxisSizing.fill(2.0))
        val fixed = leaf("c", width = 60.0)
        val root = row("root", listOf(fillOne, fillTwo, fixed), gap = 0.0)
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 100.0))
        val aWidth = result.rectOf(MtId("a"))?.width ?: 0.0
        val bWidth = result.rectOf(MtId("b"))?.width ?: 0.0
        assertEquals(360.0, aWidth + bWidth + 60.0, 0.5)
        assertEquals(2.0, bWidth / aWidth, 0.05)
    }

    @Test
    fun arrangementSpaceBetweenPushesEnds() {
        val root =
            row(
                "root",
                listOf(leaf("a", width = 50.0), leaf("b", width = 50.0)),
                arrangement = MtArrangement.SPACE_BETWEEN,
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(300.0, 100.0))
        assertEquals(0.0, result.rectOf(MtId("a"))?.left)
        assertEquals(250.0, result.rectOf(MtId("b"))?.left)
    }

    @Test
    fun arrangementCenterAndEnd() {
        val centered =
            MtAutoLayoutSolver.solve(
                column(
                    "root",
                    listOf(leaf("a", height = 100.0)),
                    arrangement = MtArrangement.CENTER,
                ),
                MtSize(360.0, 400.0),
            )
        assertEquals(150.0, centered.rectOf(MtId("a"))?.top)
        val ended =
            MtAutoLayoutSolver.solve(
                column(
                    "root",
                    listOf(leaf("a", height = 100.0)),
                    arrangement = MtArrangement.END,
                ),
                MtSize(360.0, 400.0),
            )
        assertEquals(300.0, ended.rectOf(MtId("a"))?.top)
    }

    @Test
    fun crossAlignmentCentersAndStretches() {
        val centered =
            MtAutoLayoutSolver.solve(
                column(
                    "root",
                    listOf(leaf("a", width = 100.0)),
                    alignH = MtAlignH.CENTER,
                ),
                MtSize(360.0, 400.0),
            )
        assertEquals(130.0, centered.rectOf(MtId("a"))?.left)
        val stretched =
            MtAutoLayoutSolver.solve(
                column(
                    "root",
                    listOf(leaf("a", width = 100.0)),
                    alignH = MtAlignH.STRETCH,
                ),
                MtSize(360.0, 400.0),
            )
        assertEquals(360.0, stretched.rectOf(MtId("a"))?.width)
    }

    @Test
    fun overflowIsReportedNotClippedSilently() {
        val root =
            column(
                "root",
                listOf(leaf("a", height = 300.0), leaf("b", height = 300.0)),
                gap = 20.0,
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        assertTrue(result.hasOverflow)
        assertTrue(result.totalOverflow > 200.0)
        assertTrue(result.issues.any { it.code == "MT008" })
    }

    @Test
    fun marginsOffsetChildren() {
        val child = leaf("a").copy(margin = MtInsets(left = 24.0, top = 12.0))
        val root = column("root", listOf(child))
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        assertEquals(24.0, result.rectOf(MtId("a"))?.left)
        assertEquals(12.0, result.rectOf(MtId("a"))?.top)
    }

    @Test
    fun hiddenChildrenAreSkipped() {
        val root =
            column(
                "root",
                listOf(
                    leaf("a"),
                    leaf("b").copy(visible = false),
                    leaf("c"),
                ),
                gap = 10.0,
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        assertEquals(null, result.rectOf(MtId("b")))
        assertEquals(50.0, result.rectOf(MtId("c"))?.top)
    }

    @Test
    fun wrapRowBreaksIntoLines() {
        val children = (1..5).map { leaf("c" + it, width = 100.0, height = 40.0) }
        val root = row("root", children, gap = 10.0, wrap = true)
        val result = MtAutoLayoutSolver.solve(root, MtSize(320.0, 400.0))
        assertEquals(0.0, result.rectOf(MtId("c1"))?.top)
        assertEquals(50.0, result.rectOf(MtId("c4"))?.top)
        assertEquals(0.0, result.rectOf(MtId("c4"))?.left)
    }

    @Test
    fun gridPlacesEqualCells() {
        val children = (1..6).map { leaf("c" + it, width = 50.0, height = 50.0) }
        val root =
            MtLayoutNode(
                id = MtId("grid"),
                kind = "Grid",
                layout =
                    MtAutoLayout(
                        direction = MtLayoutDirection.GRID,
                        gap = 10.0,
                        gridColumns = 3,
                    ),
                widthSizing = MtAxisSizing.fill(),
                heightSizing = MtAxisSizing.fill(),
                children = children,
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(320.0, 220.0))
        val first = result.rectOf(MtId("c1"))
        val second = result.rectOf(MtId("c2"))
        val fourth = result.rectOf(MtId("c4"))
        assertNotNull(first)
        assertNotNull(second)
        assertNotNull(fourth)
        assertTrue(second.left > first.left)
        assertTrue(fourth.top > first.top)
        assertEquals(first.left, fourth.left)
    }

    @Test
    fun stackAlignsChildren() {
        val root =
            MtLayoutNode(
                id = MtId("box"),
                kind = "Box",
                layout =
                    MtAutoLayout(
                        direction = MtLayoutDirection.STACK,
                        alignH = MtAlignH.CENTER,
                        alignV = MtAlignV.CENTER,
                    ),
                widthSizing = MtAxisSizing.fill(),
                heightSizing = MtAxisSizing.fill(),
                children = listOf(leaf("a", width = 100.0, height = 100.0)),
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        assertEquals(130.0, result.rectOf(MtId("a"))?.left)
        assertEquals(150.0, result.rectOf(MtId("a"))?.top)
    }

    @Test
    fun nestedContainersSolveRecursively() {
        val inner =
            row(
                "inner",
                listOf(leaf("x", width = 50.0), leaf("y", width = 50.0)),
                gap = 8.0,
            ).copy(
                widthSizing = MtAxisSizing.hug(),
                heightSizing = MtAxisSizing.hug(),
            )
        val root = column("root", listOf(leaf("title"), inner), gap = 16.0)
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 640.0))
        assertEquals(56.0, result.rectOf(MtId("inner"))?.top)
        assertEquals(58.0, result.rectOf(MtId("y"))?.left)
        assertEquals(5, result.placed.size)
    }

    @Test
    fun textLeafMeasuresAndWraps() {
        val text =
            MtLayoutNode(
                id = MtId("t"),
                kind = "Text",
                text = "Hello world this is a longer sentence for wrapping",
                fontSize = 14.0,
            )
        val root = column("root", listOf(text), padding = MtInsets.all(16.0))
        val result = MtAutoLayoutSolver.solve(root, MtSize(200.0, 400.0))
        val rect = result.rectOf(MtId("t"))
        assertNotNull(rect)
        assertTrue(rect.width <= 168.0)
        assertTrue(rect.height > MtTextMeasure.lineHeight(14.0))
    }

    @Test
    fun touchTargetIssueForSmallButton() {
        val root =
            column(
                "root",
                listOf(leaf("btn", kind = "Button", width = 32.0, height = 32.0)),
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        assertTrue(result.issues.any { it.code == "MT010" })
    }

    @Test
    fun fillInScrollIsFlagged() {
        val scroll =
            MtLayoutNode(
                id = MtId("scroll"),
                kind = "Scroll",
                layout = MtAutoLayout(direction = MtLayoutDirection.VERTICAL),
                children =
                    listOf(
                        leaf("a").copy(heightSizing = MtAxisSizing.fill()),
                    ),
            )
        val issues = MtAutoLayoutSolver.fillInScrollIssues(scroll)
        assertEquals(1, issues.size)
        assertEquals("MT033", issues.first().code)
    }

    @Test
    fun minMaxClampsApply() {
        val sizing =
            MtAxisSizing(
                mode = MtSizeMode.FIXED,
                fixed = 500.0,
                min = 50.0,
                max = 200.0,
            )
        assertEquals(200.0, sizing.baseSize(0.0))
        val hug = MtAxisSizing.hug(min = 80.0)
        assertEquals(80.0, hug.baseSize(30.0))
    }

    @Test
    fun arrangementSpacingMath() {
        val between =
            MtAutoLayoutSolver.arrangementSpacing(
                MtArrangement.SPACE_BETWEEN,
                free = 100.0,
                count = 3,
                gap = 10.0,
            )
        assertEquals(0.0, between.leading)
        assertEquals(60.0, between.between)
        val evenly =
            MtAutoLayoutSolver.arrangementSpacing(
                MtArrangement.SPACE_EVENLY,
                free = 120.0,
                count = 2,
                gap = 0.0,
            )
        assertEquals(40.0, evenly.leading)
        assertEquals(40.0, evenly.between)
        val around =
            MtAutoLayoutSolver.arrangementSpacing(
                MtArrangement.SPACE_AROUND,
                free = 100.0,
                count = 2,
                gap = 0.0,
            )
        assertEquals(25.0, around.leading)
        assertEquals(50.0, around.between)
    }
}

class TextMeasureTest {
    @Test
    fun widthGrowsWithTextAndFontSize() {
        val small = MtTextMeasure.textWidth("Hello", 14.0)
        val big = MtTextMeasure.textWidth("Hello", 28.0)
        assertTrue(big > small)
        assertEquals(2.0, big / small, 0.01)
        assertTrue(
            MtTextMeasure.textWidth("WWWW", 14.0) >
                MtTextMeasure.textWidth("iiii", 14.0),
        )
    }

    @Test
    fun wrapBreaksOnWords() {
        val lines =
            MtTextMeasure.wrap(
                "one two three four five six",
                14.0,
                maxWidth = 60.0,
            )
        assertTrue(lines.size > 1)
        assertTrue(
            lines.all {
                MtTextMeasure.textWidth(it, 14.0) <= 60.0 + 14.0
            },
        )
    }

    @Test
    fun wrapHardBreaksLongWords() {
        val lines = MtTextMeasure.wrap("abcdefghijklmnop", 14.0, maxWidth = 40.0)
        assertTrue(lines.size > 1)
        assertEquals("abcdefghijklmnop", lines.joinToString(""))
    }

    @Test
    fun ellipsizeFitsBudget() {
        val result =
            MtTextMeasure.ellipsize(
                "A very long label that will not fit",
                14.0,
                maxWidth = 80.0,
            )
        assertTrue(result.endsWith("…"))
        assertTrue(MtTextMeasure.textWidth(result, 14.0) <= 80.0 + 1.0)
        assertEquals("Short", MtTextMeasure.ellipsize("Short", 14.0, 200.0))
    }
}

class LayoutConversionTest {
    @Test
    fun irTreeConvertsWithProps() {
        val node =
            MtNode(
                id = MtId("root"),
                kind = "Column",
                props =
                    listOf(
                        MtProp("padding", MtValue.Number(16.0)),
                        MtProp("gap", MtValue.Number(8.0)),
                        MtProp("fillMaxWidth", MtValue.Bool(true)),
                    ),
                children =
                    listOf(
                        MtNode(
                            id = MtId("btn"),
                            kind = "Button",
                            props =
                                listOf(
                                    MtProp("label", MtValue.Text("Save")),
                                    MtProp("width", MtValue.Number(120.0)),
                                ),
                        ),
                    ),
            )
        val layout = mtLayoutTree(node)
        assertEquals(MtLayoutDirection.VERTICAL, layout.layout?.direction)
        assertEquals(8.0, layout.layout?.gap)
        assertEquals(16.0, layout.layout?.padding?.left)
        assertEquals(MtSizeMode.FILL, layout.widthSizing.mode)
        val button = layout.children.first()
        assertEquals("Save", button.text)
        assertEquals(MtSizeMode.FIXED, button.widthSizing.mode)
        assertEquals(120.0, button.widthSizing.fixed)
    }

    @Test
    fun inferenceDetectsColumnAndGap() {
        val rects =
            listOf(
                MtRect(16.0, 16.0, 100.0, 40.0),
                MtRect(16.0, 72.0, 100.0, 40.0),
                MtRect(16.0, 128.0, 100.0, 40.0),
            )
        val inferred = MtAutoLayoutInference.infer(rects)
        assertNotNull(inferred)
        assertEquals(MtLayoutDirection.VERTICAL, inferred.direction)
        assertEquals(16.0, inferred.gap)
        assertEquals(MtAlignH.START, inferred.alignH)
        val padding =
            MtAutoLayoutInference.inferPadding(
                MtRect(0.0, 0.0, 200.0, 200.0),
                rects,
            )
        assertEquals(16.0, padding.left)
        assertEquals(16.0, padding.top)
    }

    @Test
    fun inferenceDetectsRow() {
        val rects =
            listOf(
                MtRect(0.0, 10.0, 50.0, 40.0),
                MtRect(62.0, 10.0, 50.0, 40.0),
                MtRect(124.0, 10.0, 50.0, 40.0),
            )
        val inferred = MtAutoLayoutInference.infer(rects)
        assertNotNull(inferred)
        assertEquals(MtLayoutDirection.HORIZONTAL, inferred.direction)
        assertEquals(12.0, inferred.gap)
    }

    @Test
    fun scalesSnapAndStep() {
        assertEquals(16.0, MtSpacingScale.snapSpacing(15.0))
        assertEquals(15.0, MtSpacingScale.snapSpacing(15.0, tolerance = 0.5))
        assertTrue(MtSpacingScale.isOnScale(24.0))
        assertFalse(MtSpacingScale.isOnScale(18.0))
        assertEquals(24.0, MtSpacingScale.stepUp(20.0))
        assertEquals(16.0, MtSpacingScale.stepDown(20.0))
        assertEquals("space-lg", MtSpacingScale.spacingToken(16.0))
    }

    @Test
    fun typeScaleDefaults() {
        assertEquals(
            "titleLarge",
            MtTypeScale.defaultForKind("TopBar").token,
        )
        val nearest = MtTypeScale.nearest(15.0)
        assertTrue(abs(nearest.fontSize - 15.0) <= 2.0)
        val scaled = MtTypeScale.byToken("bodyMedium")?.scaled(2.0)
        assertNotNull(scaled)
        assertEquals(28.0, scaled.fontSize)
    }

    @Test
    fun layoutDiagnosticsFlagOffScaleGap() {
        val root =
            column(
                "root",
                listOf(leaf("a"), leaf("b")),
                gap = 13.0,
            )
        val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 400.0))
        val issues = MtLayoutDiagnostics.analyze(root, result)
        assertTrue(issues.any { it.code == "MT060" })
        val onScale = column("root", listOf(leaf("a"), leaf("b")), gap = 12.0)
        val cleanResult = MtAutoLayoutSolver.solve(onScale, MtSize(360.0, 400.0))
        val cleanIssues = MtLayoutDiagnostics.analyze(onScale, cleanResult)
        assertTrue(cleanIssues.none { it.code == "MT060" })
    }

    @Test
    fun responsiveRulesPerBreakpoint() {
        val phone =
            MtPreviewConfig.defaultFor(
                dev.rotalex.lutter.model.multitarget.MtTarget.COMPOSE_MP,
            )
        val rule = MtResponsiveRules.forConfig(phone)
        assertEquals(4, rule.columns)
        val desktop =
            MtPreviewConfig.defaultFor(
                dev.rotalex.lutter.model.multitarget.MtTarget.REACT_WEB,
            )
        assertTrue(MtResponsiveRules.forConfig(desktop).columns >= 12)
        assertTrue(MtResponsiveRules.contentWidth(desktop) <= 1600.0)
        assertTrue(MtResponsiveRules.columnWidth(phone) > 0.0)
    }
}
