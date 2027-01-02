package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DocumentValidationTest {
    private fun documentWith(root: MtNode): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Doc",
            screens = listOf(MtScreen(MtId("s"), "Home", root)),
            theme = MtTheme("default", mapOf("primary" to MtValue.Color(0xFF000000))),
        )

    @Test
    fun structuralProblemsAreFound() {
        val root =
            MtNode(
                MtId("root"),
                "Column",
                children =
                    listOf(
                        MtNode(MtId("empty"), "Card"),
                        MtNode(MtId("dup"), "Text", listOf(MtProp("text", MtValue.Text("a")))),
                        MtNode(MtId("dup"), "Text", listOf(MtProp("text", MtValue.Text("b")))),
                        MtNode(MtId("img"), "Image"),
                        MtNode(
                            MtId("slider"),
                            "Slider",
                            listOf(
                                MtProp("min", MtValue.Number(10.0)),
                                MtProp("max", MtValue.Number(1.0)),
                            ),
                        ),
                        MtNode(
                            MtId("cond"),
                            "Conditional",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("x"),
                                        "Text",
                                        listOf(MtProp("text", MtValue.Text("x"))),
                                    ),
                                ),
                        ),
                    ),
            )
        val diagnostics =
            MtDocumentValidation.validateStructure(
                documentWith(root),
                MtTarget.COMPOSE_MP,
            )
        val codes = diagnostics.map { it.code }.toSet()
        assertTrue("MT007" in codes)
        assertTrue("MT006" in codes)
        assertTrue("MT012" in codes)
        assertTrue("MT030" in codes)
        assertTrue("MT044" in codes)
    }

    @Test
    fun unknownTokenAndHardcodedColorWarn() {
        val root =
            MtNode(
                MtId("root"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("t"),
                            "Text",
                            listOf(
                                MtProp("text", MtValue.Text("Hi")),
                                MtProp("color", MtValue.TokenRef("nope")),
                                MtProp("background", MtValue.Color(0xFFFF0000)),
                            ),
                        ),
                    ),
            )
        val codes =
            MtDocumentValidation
                .validateStructure(
                    documentWith(root),
                    MtTarget.FLUTTER,
                ).map { it.code }
                .toSet()
        assertTrue("MT015" in codes)
        assertTrue("MT016" in codes)
    }

    @Test
    fun targetValidationMatchesCapabilityMatrix() {
        val root =
            MtNode(
                MtId("root"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("cond"),
                            "Conditional",
                            props = listOf(MtProp("condition", MtValue.Binding("flag"))),
                            children =
                                listOf(
                                    MtNode(
                                        MtId("t"),
                                        "Text",
                                        listOf(MtProp("text", MtValue.Text("x"))),
                                    ),
                                ),
                        ),
                    ),
            )
        val xml =
            MtDocumentValidation.validateForTarget(
                documentWith(root),
                MtTarget.ANDROID_XML,
            )
        assertTrue(xml.any { it.code == "MT001" && it.isError })
        val compose =
            MtDocumentValidation.validateForTarget(
                documentWith(root),
                MtTarget.COMPOSE_MP,
            )
        assertTrue(compose.none { it.isError })
    }

    @Test
    fun factoryTemplatesCoverAllKinds() {
        assertEquals(
            MtCapabilityMatrix.kinds.toSet(),
            MtNodeFactory.templates.map { it.kind }.toSet(),
        )
        val button = MtNodeFactory.createUnique("Button", setOf(MtId("button")))
        assertEquals(MtId("button-2"), button.id)
        assertTrue(button.props.any { it.name == "label" })
        assertTrue(MtNodeFactory.nativeOn(MtTarget.COMPOSE_MP).isNotEmpty())
        assertTrue(
            MtNodeFactory.lossyOn(MtTarget.ANDROID_XML).size >
                MtNodeFactory.lossyOn(MtTarget.COMPOSE_MP).size,
        )
    }

    @Test
    fun keyboardEscapeUnwindsLayers() {
        val escape = MtKeyEvent("Escape")
        assertEquals(
            MtKeyIntent.CANCEL_DRAG,
            MtKeyboard.intent(
                escape,
                dragging = true,
                marqueeActive = true,
                hasSelection = true,
                editingText = false,
            ),
        )
        assertEquals(
            MtKeyIntent.CLEAR_MARQUEE,
            MtKeyboard.intent(
                escape,
                dragging = false,
                marqueeActive = true,
                hasSelection = true,
                editingText = false,
            ),
        )
        assertEquals(
            MtKeyIntent.SELECT_PARENT,
            MtKeyboard.intent(
                escape,
                dragging = false,
                marqueeActive = false,
                hasSelection = true,
                editingText = false,
            ),
        )
        assertEquals(
            MtKeyIntent.NONE,
            MtKeyboard.intent(
                MtKeyEvent("Delete"),
                dragging = false,
                marqueeActive = false,
                hasSelection = true,
                editingText = true,
            ),
        )
        val nudge = MtKeyboard.nudgeFor(MtKeyEvent("ArrowRight", shift = true))
        assertNotNull(nudge)
        assertEquals(MtDirection.EAST, nudge.first)
        assertEquals(10.0, nudge.second)
    }

    @Test
    fun canvasOverlayOutlinesFollowViewport() {
        val nodes =
            listOf(
                MtHitNode(MtId("a"), "Card", MtRect(10.0, 10.0, 100.0, 50.0), 1, 0),
                MtHitNode(MtId("b"), "Text", MtRect(20.0, 20.0, 40.0, 20.0), 2, 1, MtId("a")),
            )
        val selection =
            MtSelectionState.EMPTY
                .selectAll(listOf(MtId("a"), MtId("b")))
        val viewport = MtViewport(2.0, 0.0, 0.0)
        val outlines = MtCanvasOverlay.selectionOutlines(nodes, selection, viewport)
        assertEquals(2, outlines.size)
        assertTrue(outlines.first().primary)
        assertEquals(200.0, outlines.first().rect.width)
        val group = MtCanvasOverlay.groupOutline(nodes, selection, viewport)
        assertNotNull(group)
        assertTrue(group.dashed)
    }
}

/**
 * Defect-injected and property-style tests: random inputs must keep the
 * invariants the editor relies on, and known-bad inputs must be rejected
 * or reported instead of producing silent corruption.
 */
class DefectAndPropertyTest {
    @Test
    fun viewportRoundTripForRandomTransforms() {
        val random = Random(42)
        repeat(200) {
            val viewport =
                MtViewport(
                    scale = 0.05 + random.nextDouble() * 8.0,
                    offsetX = random.nextDouble() * 1000.0 - 500.0,
                    offsetY = random.nextDouble() * 1000.0 - 500.0,
                )
            val point =
                MtPoint(
                    random.nextDouble() * 1000.0,
                    random.nextDouble() * 1000.0,
                )
            val back = viewport.screenToCanvas(viewport.canvasToScreen(point))
            assertTrue(abs(back.x - point.x) < 0.001)
            assertTrue(abs(back.y - point.y) < 0.001)
        }
    }

    @Test
    fun zoomAnchorInvariantForRandomAnchors() {
        val random = Random(7)
        repeat(100) {
            val viewport =
                MtViewport(
                    scale = 0.25 + random.nextDouble() * 4.0,
                    offsetX = random.nextDouble() * 200.0,
                    offsetY = random.nextDouble() * 200.0,
                )
            val anchor =
                MtPoint(
                    random.nextDouble() * 800.0,
                    random.nextDouble() * 600.0,
                )
            val zoomed = viewport.zoomBy(1.7, anchor)
            val before = viewport.screenToCanvas(anchor)
            val after = zoomed.screenToCanvas(anchor)
            assertTrue(abs(before.x - after.x) < 0.001)
            assertTrue(abs(before.y - after.y) < 0.001)
        }
    }

    @Test
    fun selectorNeverLosesPrimary() {
        val random = Random(3)
        var state = MtTargetSelectorState.DEFAULT
        repeat(300) {
            val target = MtTarget.entries[random.nextInt(MtTarget.entries.size)]
            state =
                when (random.nextInt(5)) {
                    0 -> state.selectPrimary(target)
                    1 -> state.enable(target)
                    2 -> state.disable(target)
                    3 -> state.toggle(target)
                    else -> state.cyclePrimary(if (random.nextBoolean()) 1 else -1)
                }
            assertTrue(state.primary in state.enabled)
            assertTrue(state.enabled.isNotEmpty())
            val decoded = MtTargetSelectorState.decode(state.encode())
            assertEquals(state.primary, decoded.primary)
            assertEquals(state.enabled, decoded.enabled)
        }
    }

    @Test
    fun solverNeverPlacesOutsideRootForFittingContent() {
        val random = Random(11)
        repeat(50) {
            val children =
                (1..6).map { index ->
                    MtLayoutNode(
                        id = MtId("c" + index),
                        kind = "Box",
                        widthSizing = MtAxisSizing.fixed(40.0 + random.nextDouble() * 80.0),
                        heightSizing = MtAxisSizing.fixed(20.0 + random.nextDouble() * 40.0),
                    )
                }
            val root =
                MtLayoutNode(
                    id = MtId("root"),
                    kind = "Column",
                    layout =
                        MtAutoLayout(
                            direction = MtLayoutDirection.VERTICAL,
                            gap = 8.0,
                            padding = MtInsets.all(16.0),
                        ),
                    widthSizing = MtAxisSizing.fill(),
                    heightSizing = MtAxisSizing.fill(),
                    children = children,
                )
            val result = MtAutoLayoutSolver.solve(root, MtSize(360.0, 800.0))
            for (placed in result.placed) {
                assertTrue(placed.rect.left >= 0.0)
                assertTrue(placed.rect.top >= 0.0)
                assertTrue(placed.rect.right <= 360.5)
            }
            val tops = result.placed.drop(1).map { it.rect.top }
            assertEquals(tops.sorted(), tops)
        }
    }

    @Test
    fun snapNeverMovesFurtherThanThreshold() {
        val random = Random(5)
        val lines =
            MtSnapEngine.linesFromRects(
                listOf("sib" to MtRect(100.0, 100.0, 80.0, 40.0)),
            )
        val grid = MtGridConfig(spacing = 8.0)
        repeat(200) {
            val moving =
                MtRect(
                    random.nextDouble() * 400.0,
                    random.nextDouble() * 400.0,
                    60.0,
                    40.0,
                )
            val result = MtSnapEngine.snapRect(moving, lines, grid, 6.0)
            assertTrue(abs(result.rect.left - moving.left) <= 6.001)
            assertTrue(abs(result.rect.top - moving.top) <= 6.001)
        }
    }

    @Test
    fun resizeNeverBelowMinOrNegative() {
        val random = Random(9)
        val start = MtRect(100.0, 100.0, 120.0, 80.0)
        val constraints =
            MtResizeConstraints(
                minSize = MtSize(24.0, 24.0),
                maxSize = MtSize(400.0, 400.0),
            )
        repeat(200) {
            val handle = MtHandle.entries[random.nextInt(MtHandle.entries.size)]
            val delta =
                MtPoint(
                    random.nextDouble() * 600.0 - 300.0,
                    random.nextDouble() * 600.0 - 300.0,
                )
            val result = MtHandles.drag(start, handle, delta, constraints)
            assertTrue(result.width >= 24.0 - 0.001)
            assertTrue(result.height >= 24.0 - 0.001)
            assertTrue(result.width <= 400.0 + 0.001)
            assertTrue(result.height <= 400.0 + 0.001)
        }
    }

    @Test
    fun clipboardRoundTripForRandomTrees() {
        val random = Random(13)

        fun randomNode(
            depth: Int,
            id: String,
        ): MtNode {
            val kinds = listOf("Column", "Row", "Text", "Button", "Card")
            val kind = kinds[random.nextInt(kinds.size)]
            val children =
                if (depth >= 3) {
                    emptyList()
                } else {
                    (0 until random.nextInt(3)).map { index ->
                        randomNode(depth + 1, id + "-" + index)
                    }
                }
            return MtNode(
                id = MtId(id),
                kind = kind,
                props =
                    listOf(
                        MtProp("text", MtValue.Text("value " + random.nextInt(100))),
                        MtProp("gap", MtValue.Number(random.nextInt(24).toDouble())),
                    ),
                children = children,
            )
        }
        repeat(30) { iteration ->
            val root = randomNode(0, "root" + iteration)
            val parsed = MtClipboard.parse(MtClipboard.serialize(listOf(root)))
            assertTrue(parsed.isClean, parsed.problems.toString())
            assertEquals(root, parsed.nodes.first())
        }
    }

    @Test
    fun invalidInputsAreRejected() {
        var threw = false
        try {
            MtSize(-1.0, 10.0)
        } catch (expected: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
        threw = false
        try {
            MtViewport(scale = 0.0)
        } catch (expected: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
        threw = false
        try {
            MtPreviewConfig(
                MtTarget.FLUTTER,
                "pixel-8",
                0.0,
                800.0,
            )
        } catch (expected: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
    }

    @Test
    fun matrixBudgetNeverExceeded() {
        val matrix =
            MtPreviewMatrix.build(
                targets = MtTarget.entries,
                devices = MtDevicePresets.all,
                orientations = MtOrientation.entries,
                darkThemes = listOf(false, true),
                locales = listOf("en", "es", "de", "ar"),
                textScales = listOf(1.0, 1.3, 2.0),
                budget = 1000,
            )
        assertTrue(matrix.size <= MtPreviewMatrix.MAX_BUDGET)
        assertTrue(matrix.wasTruncated)
        assertEquals(
            matrix.configs.size,
            matrix.configs
                .map { it.id }
                .distinct()
                .size,
        )
    }

    @Test
    fun undoHistoryRespectsCap() {
        var history = MtUndoHistory.of(0)
        repeat(250) { index ->
            history = history.push("edit", index + 1)
        }
        assertTrue(history.depth <= 100)
        assertEquals(250, history.present)
    }
}
