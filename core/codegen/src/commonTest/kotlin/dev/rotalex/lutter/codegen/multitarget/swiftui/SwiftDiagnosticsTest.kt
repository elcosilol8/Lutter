package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Defect-injected diagnostics and layout modifier tests. */
class SwiftDiagnosticsTest {
    private fun codes(root: MtNode): List<String> {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Diag",
                screens = listOf(MtScreen(MtId("home"), "Home", root, route = "home")),
            )
        return SwiftUiBackend().generate(document).diagnostics.map { it.code }
    }

    private fun sources(root: MtNode): String {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Diag",
                screens = listOf(MtScreen(MtId("home"), "Home", root, route = "home")),
            )
        return SwiftUiBackend()
            .generate(document)
            .files
            .joinToString("\n") { it.content }
    }

    /** Unknown kinds warn and render a safe fallback. */
    @Test
    fun unknownKind() {
        val node =
            MtNode(
                MtId("x"),
                "Banana",
                listOf(MtProp("text", MtValue.Text("Fruit"))),
            )
        assertTrue("swiftui.unknown-kind" in codes(node))
        assertContains(sources(node), "Text(\"Fruit\")")
    }

    /** Missing labels and symbols are diagnosed. */
    @Test
    fun missingLabelsAndIcons() {
        val column =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(MtId("img"), "Image", listOf(MtProp("src", MtValue.Text("cat")))),
                        MtNode(MtId("ic"), "Icon", listOf(MtProp("icon", MtValue.Text("nope-icon")))),
                        MtNode(MtId("btn"), "Button", listOf(MtProp("onClick", MtValue.Text("go")))),
                        MtNode(MtId("field"), "TextField"),
                    ),
            )
        val found = codes(column)
        assertTrue("swiftui.image-missing-label" in found)
        assertTrue("swiftui.icon-unknown" in found)
        assertTrue("swiftui.missing-accessible-name" in found)
        assertTrue("swiftui.textfield-unlabelled" in found)
    }

    /** Broken slider ranges are errors and get repaired. */
    @Test
    fun sliderRangeDefect() {
        val node =
            MtNode(
                MtId("sl"),
                "Slider",
                listOf(
                    MtProp("label", MtValue.Text("Level")),
                    MtProp("min", MtValue.Number(10.0)),
                    MtProp("max", MtValue.Number(5.0)),
                    MtProp("value", MtValue.Number(99.0)),
                ),
            )
        val found = codes(node)
        assertTrue("swiftui.slider-range" in found)
        assertTrue("swiftui.slider-value-out-of-range" in found)
        assertContains(sources(node), "in: 10...11")
    }

    /** Invalid bindings and colours are diagnosed. */
    @Test
    fun invalidBindingAndColor() {
        val node =
            MtNode(
                MtId("t"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Binding("not a path!")),
                    MtProp("color", MtValue.Text("chartreuse-ish")),
                ),
            )
        val found = codes(node)
        assertTrue("swiftui.invalid-binding" in found)
        assertTrue("swiftui.invalid-color" in found)
    }

    /** Unknown components and missing params are errors. */
    @Test
    fun componentDefects() {
        val unknown =
            MtNode(
                MtId("inst"),
                "ComponentInstance",
                listOf(MtProp("component", MtValue.Text("Nope"))),
            )
        assertTrue("swiftui.component-unknown" in codes(unknown))
        val component =
            MtComponent(
                id = MtId("card"),
                name = "Card",
                root = MtNode(MtId("r"), "Text", listOf(MtProp("text", MtValue.Binding("title")))),
                params = listOf(MtParam("title", "String", required = true)),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Diag",
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtNode(
                                MtId("inst2"),
                                "ComponentInstance",
                                listOf(MtProp("component", MtValue.Text("Card"))),
                            ),
                            route = "home",
                        ),
                    ),
                components = listOf(component),
            )
        val found = SwiftUiBackend().generate(document).diagnostics.map { it.code }
        assertTrue("swiftui.component-missing-param" in found)
    }

    /** Duplicate screen names collide on view struct names. */
    @Test
    fun duplicateViewNames() {
        val screen =
            MtScreen(
                MtId("a"),
                "Home",
                MtNode(MtId("r"), "Text", listOf(MtProp("text", MtValue.Text("A")))),
                route = "a",
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Dup",
                screens = listOf(screen, screen.copy(id = MtId("b"), route = "b")),
            )
        val found = SwiftUiBackend().generate(document).diagnostics.map { it.code }
        assertTrue("swiftui.duplicate-view-name" in found)
    }

    /** Layout props become modifiers in stable order. */
    @Test
    fun layoutModifiers() {
        val node =
            MtNode(
                MtId("card"),
                "Card",
                listOf(
                    MtProp("padding", MtValue.Number(20.0)),
                    MtProp("fillMaxWidth", MtValue.Bool(true)),
                    MtProp("cornerRadius", MtValue.Number(16.0)),
                    MtProp("elevation", MtValue.Number(4.0)),
                    MtProp("background", MtValue.Color(0xFFFFFFFFL)),
                ),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))),
            )
        val all = sources(node)
        assertContains(all, ".padding(20)")
        assertContains(all, ".frame(maxWidth: .infinity)")
        assertContains(all, "RoundedRectangle(cornerRadius: 16)")
        assertContains(all, ".shadow(color: Color.black.opacity(0.18), radius: 6, x: 0, y: 2)")
    }

    /** Grid columns shape LazyVGrid definitions. */
    @Test
    fun gridColumns() {
        val fixed =
            MtNode(
                MtId("g"),
                "Grid",
                listOf(MtProp("columns", MtValue.Number(3.0))),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Cell"))))),
            )
        assertContains(sources(fixed), "Array(repeating: GridItem(.flexible()")
        assertContains(sources(fixed), "count: 3")
        val adaptive =
            MtNode(
                MtId("g2"),
                "Grid",
                listOf(MtProp("minItemWidth", MtValue.Number(200.0))),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Cell"))))),
            )
        assertContains(sources(adaptive), "GridItem(.adaptive(minimum: 200)")
    }

    /** List rows route, swipe and search. */
    @Test
    fun listFeatures() {
        val node =
            MtNode(
                MtId("list"),
                "List",
                listOf(
                    MtProp("searchable", MtValue.Bool(true)),
                    MtProp("refreshable", MtValue.Bool(true)),
                ),
                listOf(
                    MtNode(
                        MtId("row"),
                        "ListItem",
                        listOf(
                            MtProp("text", MtValue.Text("Apple")),
                            MtProp("supportingText", MtValue.Text("Fruit")),
                            MtProp("route", MtValue.Text("home")),
                            MtProp("deletable", MtValue.Bool(true)),
                        ),
                    ),
                ),
            )
        val all = sources(node)
        assertContains(all, "NavigationLink(value: .home)")
        assertContains(all, ".searchable(text: \$model.searchText")
        assertContains(all, "refreshable")
        assertContains(all, "swipeActions(edge: .trailing)")
        assertContains(all, "Label(\"Delete\", systemImage: \"trash\")")
    }

    /** Colour conversion produces component literals. */
    @Test
    fun colorConversion() {
        assertEquals(
            "Color(red: 0.4039, green: 0.3137, blue: 0.6431, opacity: 1)",
            SwiftValues.argbExpr(0xFF6750A4L),
        )
        assertEquals("Color.red", SwiftValues.colorExpr(MtValue.Text("red")))
        assertEquals("theme.primary", SwiftValues.colorExpr(MtValue.TokenRef("color-primary")))
        assertEquals(null, SwiftValues.colorExpr(MtValue.Text("chartreuse-ish")))
    }

    /** Interpolated text placeholders resolve to model members. */
    @Test
    fun interpolatedText() {
        val node =
            MtNode(
                MtId("t"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Hello {user.name}, welcome"))),
            )
        assertContains(sources(node), "Text(\"Hello \\(model.userName), welcome\")")
    }

    /** Styles file carries flow layout and button styles. */
    @Test
    fun stylesFile() {
        assertContains(SwiftStyles.stylesFile, "struct FlowLayout: Layout")
        assertContains(SwiftStyles.stylesFile, "struct MtCardModifier: ViewModifier")
        assertContains(SwiftStyles.stylesFile, "struct MtChipButtonStyle: ButtonStyle")
        assertContains(SwiftStyles.stylesFile, "func mtCard(")
    }

    /** Wrapping rows use the generated flow layout. */
    @Test
    fun wrappingRow() {
        val node =
            MtNode(
                MtId("row"),
                "Row",
                listOf(
                    MtProp("wrap", MtValue.Bool(true)),
                    MtProp("gap", MtValue.Number(12.0)),
                ),
                listOf(
                    MtNode(
                        MtId("chip"),
                        "Chip",
                        listOf(
                            MtProp("label", MtValue.Text("One")),
                            MtProp("onClick", MtValue.Text("pick")),
                        ),
                    ),
                ),
            )
        assertContains(sources(node), "FlowLayout(spacing: 12)")
    }
}
