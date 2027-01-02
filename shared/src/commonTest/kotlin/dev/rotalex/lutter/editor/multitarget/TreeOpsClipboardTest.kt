package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun sampleRoot(): MtNode =
    MtNode(
        id = MtId("root"),
        kind = "Column",
        children =
            listOf(
                MtNode(MtId("title"), "Text", listOf(MtProp("text", MtValue.Text("Hello world")))),
                MtNode(
                    MtId("card"),
                    "Card",
                    children =
                        listOf(
                            MtNode(MtId("btn"), "Button", listOf(MtProp("label", MtValue.Text("Go")))),
                        ),
                ),
                MtNode(MtId("footer"), "Text", listOf(MtProp("text", MtValue.Text("Bye")))),
            ),
    )

class NodeTreeOpsTest {
    @Test
    fun findParentAndIndex() {
        val root = sampleRoot()
        assertEquals("Button", MtNodeTreeOps.find(root, MtId("btn"))?.kind)
        assertEquals(MtId("card"), MtNodeTreeOps.parentOf(root, MtId("btn"))?.id)
        assertEquals(1, MtNodeTreeOps.indexOf(root, MtId("card")))
        assertEquals(2, MtNodeTreeOps.depthOf(root, MtId("btn")))
        assertNull(MtNodeTreeOps.find(root, MtId("nope")))
    }

    @Test
    fun insertAndRemove() {
        var root = sampleRoot()
        root = MtNodeTreeOps.insert(root, MtId("root"), MtNode(MtId("new"), "Chip"), 1)
        assertEquals(
            listOf("title", "new", "card", "footer"),
            root.children.map { it.id.value },
        )
        root = MtNodeTreeOps.remove(root, MtId("card"))
        assertNull(MtNodeTreeOps.find(root, MtId("btn")))
        assertEquals(3, root.children.size)
        val unchanged = MtNodeTreeOps.remove(root, MtId("root"))
        assertEquals(root, unchanged)
    }

    @Test
    fun moveRejectsOwnSubtree() {
        val root = sampleRoot()
        val rejected = MtNodeTreeOps.move(root, MtId("card"), MtId("btn"))
        assertEquals(root, rejected)
        val moved = MtNodeTreeOps.move(root, MtId("btn"), MtId("root"), 0)
        assertEquals(MtId("btn"), moved.children.first().id)
        assertTrue(MtNodeTreeOps.find(moved, MtId("card"))?.children?.isEmpty() == true)
    }

    @Test
    fun reorderAndZOrder() {
        var root = sampleRoot()
        root = MtNodeTreeOps.bringForward(root, MtId("title"))
        assertEquals(
            listOf("card", "title", "footer"),
            root.children.map { it.id.value },
        )
        root = MtNodeTreeOps.bringToFront(root, MtId("card"))
        assertEquals(
            "card",
            root.children
                .last()
                .id.value,
        )
        root = MtNodeTreeOps.sendToBack(root, MtId("card"))
        assertEquals(
            "card",
            root.children
                .first()
                .id.value,
        )
    }

    @Test
    fun duplicateRemapsIds() {
        val root = sampleRoot()
        var counter = 0
        val (next, copyId) =
            MtNodeTreeOps.duplicate(root, MtId("card")) { id ->
                counter++
                MtId(id.value + "-copy" + counter)
            }
        assertNotNull(copyId)
        assertEquals(4, next.children.size)
        val ids = MtNodeTreeOps.allIds(next)
        assertEquals(ids.size, ids.distinct().size)
        assertNotNull(MtNodeTreeOps.find(next, copyId))
    }

    @Test
    fun wrapAndUnwrap() {
        var root = sampleRoot()
        root =
            MtNodeTreeOps.wrap(
                root,
                listOf(MtId("title"), MtId("footer")),
                "Box",
                MtId("wrapper"),
            )
        val wrapper = MtNodeTreeOps.find(root, MtId("wrapper"))
        assertNotNull(wrapper)
        assertEquals(2, wrapper.children.size)
        root = MtNodeTreeOps.unwrap(root, MtId("wrapper"))
        assertNull(MtNodeTreeOps.find(root, MtId("wrapper")))
        assertNotNull(MtNodeTreeOps.find(root, MtId("title")))
        assertNotNull(MtNodeTreeOps.find(root, MtId("footer")))
    }

    @Test
    fun setPropAddsAndRemoves() {
        var root = sampleRoot()
        root =
            MtNodeTreeOps.setProp(
                root,
                MtId("title"),
                "fontSize",
                MtValue.Number(20.0),
            )
        assertEquals(
            20.0,
            (
                MtNodeTreeOps.find(root, MtId("title"))?.prop("fontSize")
                    as? MtValue.Number
            )?.value,
        )
        root = MtNodeTreeOps.setProp(root, MtId("title"), "fontSize", null)
        assertNull(MtNodeTreeOps.find(root, MtId("title"))?.prop("fontSize"))
    }
}

class UndoHistoryTest {
    @Test
    fun pushUndoRedo() {
        var history = MtUndoHistory.of("a")
        history = history.push("edit", "b").push("edit2", "c")
        assertEquals("c", history.present)
        assertTrue(history.canUndo)
        history = history.undo()
        assertEquals("b", history.present)
        assertTrue(history.canRedo)
        history = history.redo()
        assertEquals("c", history.present)
        history = history.undo().undo()
        assertEquals("a", history.present)
        assertFalse(history.canUndo)
    }

    @Test
    fun coalescingCollapsesTyping() {
        var history = MtUndoHistory.of("")
        history = history.push("type", "h", coalesceKey = "text", nowMs = 0)
        history = history.push("type", "he", coalesceKey = "text", nowMs = 200)
        history = history.push("type", "hel", coalesceKey = "text", nowMs = 400)
        assertEquals(1, history.depth)
        history = history.push("type", "hell", coalesceKey = "text", nowMs = 5000)
        assertEquals(2, history.depth)
        history = history.undo()
        assertEquals("hel", history.present)
    }

    @Test
    fun newEditClearsFuture() {
        var history = MtUndoHistory.of(1).push("a", 2).undo()
        assertTrue(history.canRedo)
        history = history.push("b", 3)
        assertFalse(history.canRedo)
        assertEquals(3, history.present)
    }
}

class ClipboardTest {
    @Test
    fun roundTripPreservesTreeAndProps() {
        val root = sampleRoot()
        val text = MtClipboard.serialize(listOf(root))
        assertTrue(MtClipboard.isClipboardText(text))
        val parsed = MtClipboard.parse(text)
        assertTrue(parsed.isClean, parsed.problems.toString())
        assertEquals(1, parsed.nodes.size)
        assertEquals(root, parsed.nodes.first())
    }

    @Test
    fun valueEncodingRoundTrip() {
        val values =
            listOf(
                MtValue.Text("hello world = test"),
                MtValue.Number(16.5),
                MtValue.Bool(true),
                MtValue.Color(0xFFFFC300),
                MtValue.TokenRef("primary"),
                MtValue.Binding("user.name"),
                MtValue.ListValue(listOf(MtValue.Number(1.0), MtValue.Text("a b"))),
                MtValue.MapValue(mapOf("k" to MtValue.Bool(false))),
                MtValue.Null,
            )
        for (value in values) {
            assertEquals(value, MtClipboard.decodeValue(MtClipboard.encodeValue(value)))
        }
    }

    @Test
    fun parseRemapsIdsAndReportsProblems() {
        val text = MtClipboard.serialize(listOf(sampleRoot()))
        var counter = 0
        val parsed =
            MtClipboard.parse(text) { id ->
                counter++
                MtId(id.value + "-" + counter)
            }
        val ids = MtNodeTreeOps.allIds(parsed.nodes.first())
        assertTrue(ids.none { it.value == "root" })
        val broken = MtClipboard.parse("not clipboard")
        assertTrue(broken.nodes.isEmpty())
        assertFalse(broken.isClean)
    }
}

class ThemeContrastTest {
    @Test
    fun tokenChainsAndCycles() {
        val theme =
            MtTheme(
                name = "t",
                tokens =
                    mapOf(
                        "primary" to MtValue.Color(0xFF6750A4),
                        "brand" to MtValue.TokenRef("primary"),
                        "accent" to MtValue.TokenRef("brand"),
                        "loop1" to MtValue.TokenRef("loop2"),
                        "loop2" to MtValue.TokenRef("loop1"),
                        "dangling" to MtValue.TokenRef("missing"),
                    ),
            )
        assertEquals(0xFF6750A4, MtThemeLogic.colorToken(theme, "accent"))
        assertNull(MtThemeLogic.resolve(theme, "loop1"))
        assertTrue(MtThemeLogic.hasCycle(theme))
        assertEquals(listOf("missing"), MtThemeLogic.missingReferences(theme))
    }

    @Test
    fun contrastRatios() {
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        assertEquals(21.0, MtColorMath.contrastRatio(black, white), 0.1)
        assertEquals(1.0, MtColorMath.contrastRatio(white, white), 0.001)
        assertTrue(MtColorMath.passesAA(black, white))
        assertFalse(MtColorMath.passesAA(0xFFAAAAAA, white))
        assertEquals(white, MtColorMath.bestOnColor(black))
        assertEquals(black, MtColorMath.bestOnColor(white))
    }

    @Test
    fun hexParsingAndFormatting() {
        assertEquals(0xFFFFC300L, MtColorMath.parseHex("#FFC300"))
        assertEquals("#FFC300", MtColorMath.toHex(0xFFFFC300))
        assertEquals(0xFFFF0000L, MtColorMath.parseHex("#F00"))
        assertNull(MtColorMath.parseHex("#XYZ"))
        assertNull(MtColorMath.parseHex("red"))
    }

    @Test
    fun contrastIssuesFlagBadPairs() {
        val theme =
            MtTheme(
                name = "bad",
                tokens =
                    mapOf(
                        "surface" to MtValue.Color(0xFFFFFFFF),
                        "onSurface" to MtValue.Color(0xFFCCCCCC),
                        "primary" to MtValue.Color(0xFF000000),
                        "onPrimary" to MtValue.Color(0xFFFFFFFF),
                    ),
            )
        val issues = mtContrastIssues(theme)
        assertEquals(1, issues.size)
        assertEquals("onSurface", issues.first().foregroundToken)
    }

    @Test
    fun readingOrderGroupsRows() {
        val placed =
            listOf(
                MtPlacedNode(MtId("b"), "Button", MtRect(200.0, 0.0, 80.0, 40.0), 1, null, 0),
                MtPlacedNode(MtId("a"), "Button", MtRect(0.0, 4.0, 80.0, 40.0), 1, null, 1),
                MtPlacedNode(MtId("c"), "Button", MtRect(0.0, 100.0, 80.0, 40.0), 1, null, 2),
            )
        val order = MtAccessibilityLogic.readingOrder(placed).map { it.id.value }
        assertEquals(listOf("a", "b", "c"), order)
        assertTrue(MtAccessibilityLogic.orderDiffers(placed))
    }
}

class DragDropAndOverridesTest {
    private fun nodes(): List<MtHitNode> =
        listOf(
            MtHitNode(MtId("root"), "Column", MtRect(0.0, 0.0, 360.0, 640.0), 0, 0),
            MtHitNode(MtId("a"), "Text", MtRect(0.0, 0.0, 360.0, 40.0), 1, 1, MtId("root")),
            MtHitNode(
                MtId("card"),
                "Card",
                MtRect(0.0, 60.0, 360.0, 200.0),
                1,
                2,
                MtId("root"),
            ),
            MtHitNode(MtId("b"), "Text", MtRect(0.0, 300.0, 360.0, 40.0), 1, 3, MtId("root")),
        )

    @Test
    fun dropBeforeAfterInside() {
        val nodes = nodes()
        val before =
            MtDragDrop.resolve(
                nodes,
                setOf(MtId("b")),
                MtPoint(100.0, 4.0),
            )
        assertNotNull(before)
        assertEquals(MtDropPosition.BEFORE, before.position)
        assertEquals(0, before.index)
        val inside =
            MtDragDrop.resolve(
                nodes,
                setOf(MtId("b")),
                MtPoint(100.0, 160.0),
            )
        assertNotNull(inside)
        assertEquals(MtDropPosition.INSIDE, inside.position)
        assertEquals(MtId("card"), inside.parentId)
        val after =
            MtDragDrop.resolve(
                nodes,
                setOf(MtId("a")),
                MtPoint(100.0, 336.0),
            )
        assertNotNull(after)
        assertEquals(MtDropPosition.AFTER, after.position)
    }

    @Test
    fun dropIntoOwnSubtreeRejected() {
        val nodes = nodes()
        assertFalse(MtDragDrop.isValidDrop(nodes, setOf(MtId("root")), MtId("card")))
        assertTrue(MtDragDrop.isValidDrop(nodes, setOf(MtId("a")), MtId("card")))
    }

    @Test
    fun breakpointOverridesCascadeUpward() {
        val overrides =
            MtNodeOverrides(MtId("nav"))
                .withOverride(
                    MtBreakpointOverride(
                        MtBreakpoint.COMPACT,
                        hidden = true,
                    ),
                ).withOverride(
                    MtBreakpointOverride(
                        MtBreakpoint.EXPANDED,
                        props = mapOf("width" to "240"),
                    ),
                )
        assertTrue(overrides.isHiddenAt(MtBreakpoint.COMPACT))
        assertTrue(overrides.isHiddenAt(MtBreakpoint.MEDIUM))
        assertFalse(overrides.isHiddenAt(MtBreakpoint.EXPANDED))
        assertEquals("240", overrides.propAt(MtBreakpoint.LARGE, "width"))
        val registry = MtOverrideRegistry().withNode(overrides)
        assertEquals(setOf(MtId("nav")), registry.hiddenAt(MtBreakpoint.COMPACT))
    }

    @Test
    fun previewPresetsBuildMatrices() {
        val targets =
            MtTargetSelectorState.DEFAULT
                .enable(MtTarget.FLUTTER)
                .enable(MtTarget.HTML_CSS)
        val matrix = MtPreviewPresets.build("targets", targets)
        assertEquals(3, matrix.size)
        val themes = MtPreviewPresets.build("themes", targets, budget = 12)
        assertEquals(6, themes.size)
        val responsive = MtPreviewPresets.build("responsive", targets)
        assertEquals(4, responsive.size)
        assertTrue(MtPreviewPresets.all.size >= 6)
    }

    @Test
    fun spacingToolsEqualizeAndSet() {
        val rects =
            listOf(
                MtRect(0.0, 0.0, 50.0, 40.0),
                MtRect(70.0, 0.0, 50.0, 40.0),
                MtRect(200.0, 0.0, 50.0, 40.0),
            )
        val equalized = MtSpacingTools.equalizeGaps(rects, MtAxis.HORIZONTAL)
        assertTrue(MtSpacingTools.gapsAreEqual(equalized, MtAxis.HORIZONTAL))
        val set = MtSpacingTools.setGap(rects, MtAxis.HORIZONTAL, 16.0)
        assertEquals(listOf(16.0, 16.0), MtSpacingTools.gaps(set, MtAxis.HORIZONTAL))
        assertEquals(0.0, set[0].left)
    }

    @Test
    fun measureOverlayDistances() {
        val selection = MtRect(100.0, 100.0, 50.0, 50.0)
        val container = MtRect(0.0, 0.0, 360.0, 640.0)
        val measurements = MtMeasureOverlay.toContainer(selection, container)
        assertEquals(4, measurements.size)
        assertTrue(measurements.any { it.label == "left" && it.distance == 100.0 })
        val neighbours =
            MtMeasureOverlay.toNeighbours(
                selection,
                listOf(MtRect(20.0, 100.0, 60.0, 50.0)),
            )
        assertEquals(1, neighbours.size)
        assertEquals(20.0, neighbours.first().distance)
    }
}

class ScreenTabsFindTest {
    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "App",
            screens =
                listOf(
                    MtScreen(MtId("home"), "Home", sampleRoot(), "home"),
                    MtScreen(
                        MtId("settings"),
                        "Settings",
                        MtNode(
                            MtId("sroot"),
                            "Column",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("stitle"),
                                        "Text",
                                        listOf(MtProp("text", MtValue.Text("Hello settings"))),
                                    ),
                                ),
                        ),
                        "settings",
                    ),
                ),
        )

    @Test
    fun tabsOpenCloseCycle() {
        var tabs = MtScreenTabs.forDocument(document())
        assertEquals(MtId("home"), tabs.activeId)
        tabs = tabs.open(MtId("settings"))
        assertEquals(2, tabs.openIds.size)
        assertEquals(MtId("settings"), tabs.activeId)
        tabs = tabs.cycle(1)
        assertEquals(MtId("home"), tabs.activeId)
        tabs = tabs.close(MtId("home"))
        assertEquals(MtId("settings"), tabs.activeId)
        assertEquals(1, tabs.openIds.size)
    }

    @Test
    fun tabsRememberViewports() {
        var tabs = MtScreenTabs.forDocument(document())
        tabs = tabs.rememberView(MtViewport(2.0, 5.0, 5.0), listOf(MtId("btn")))
        tabs = tabs.open(MtId("settings")).activate(MtId("home"))
        assertEquals(2.0, tabs.viewportFor(MtId("home")).scale)
        assertEquals(listOf(MtId("btn")), tabs.selectionFor(MtId("home")))
    }

    @Test
    fun findAcrossScreens() {
        val matches = MtFindReplace.find(document(), "hello")
        assertEquals(2, matches.size)
        assertTrue(matches.all { it.field == "text" })
        val byKind = MtFindReplace.find(document(), "button")
        assertEquals(1, byKind.size)
        assertEquals("kind", byKind.first().field)
    }

    @Test
    fun replaceAllCountsChanges() {
        val (next, changed) = MtFindReplace.replaceAll(document(), "Hello", "Hola")
        assertEquals(2, changed)
        assertEquals(0, MtFindReplace.find(next, "Hello").size)
        assertEquals(2, MtFindReplace.find(next, "Hola").size)
    }

    @Test
    fun namingValidation() {
        val doc = document()
        assertTrue(
            MtNaming.screenNameProblems("Home", doc.screens).isNotEmpty(),
        )
        assertTrue(
            MtNaming.screenNameProblems("Profile", doc.screens).isEmpty(),
        )
        assertTrue(
            MtNaming.screenNameProblems("Bad/Name", doc.screens).isNotEmpty(),
        )
        assertEquals("home-screen", MtNaming.routeFor("Home Screen"))
        assertEquals(
            MtId("node-2"),
            MtNaming.uniqueId("node", setOf(MtId("node"))),
        )
        assertTrue(MtNaming.duplicateRoutes(doc).isEmpty())
        assertTrue(MtNaming.duplicateNodeIds(doc).isEmpty())
    }
}
