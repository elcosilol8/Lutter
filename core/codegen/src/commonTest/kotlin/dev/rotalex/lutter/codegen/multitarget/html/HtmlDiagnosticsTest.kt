package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Defect-injected diagnostics and escaping safety tests. */
class HtmlDiagnosticsTest {
    private fun codes(root: MtNode): List<String> {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Diag",
                screens = listOf(MtScreen(MtId("home"), "Home", root, route = "home")),
            )
        return HtmlCssBackend().generate(document).diagnostics.map { it.code }
    }

    /** Unknown kinds warn and render a generic container. */
    @Test
    fun unknownKind() {
        val node =
            MtNode(
                MtId("x"),
                "Banana",
                listOf(MtProp("text", MtValue.Text("Fruit"))),
            )
        assertTrue("html.unknown-kind" in codes(node))
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Diag",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val page =
            HtmlCssBackend()
                .generate(document)
                .files
                .first { it.path == "home.html" }
                .content
        assertContains(page, "mt-unknown")
        assertContains(page, "Fruit")
    }

    /** Missing alt, label and accessible names are diagnosed. */
    @Test
    fun missingLabels() {
        val column =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(MtId("img"), "Image", listOf(MtProp("src", MtValue.Text("a.png")))),
                        MtNode(MtId("btn"), "Button", listOf(MtProp("onClick", MtValue.Text("go")))),
                        MtNode(MtId("field"), "TextField"),
                        MtNode(MtId("sw"), "Switch"),
                    ),
            )
        val found = codes(column)
        assertTrue("html.image-missing-alt" in found)
        assertTrue("html.missing-accessible-name" in found)
        assertTrue("html.textfield-unlabelled" in found)
        assertTrue("html.toggle-unlabelled" in found)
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
        assertTrue("html.slider-range" in found)
        assertTrue("html.slider-value-out-of-range" in found)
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
        assertTrue("html.invalid-binding" in found)
        assertTrue("html.invalid-color" in found)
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
        assertTrue("html.component-unknown" in codes(unknown))
        val missingParam =
            MtNode(
                MtId("inst2"),
                "ComponentInstance",
                listOf(MtProp("component", MtValue.Text("GreetingCard"))),
            )
        val document =
            HtmlKindFixtures.document("Column").copy(
                screens = listOf(MtScreen(MtId("home"), "Home", missingParam, route = "home")),
            )
        val found = HtmlCssBackend().generate(document).diagnostics.map { it.code }
        assertTrue("html.component-missing-param" in found)
    }

    /** Recursive components stop expanding instead of looping. */
    @Test
    fun componentCycle() {
        val recursive =
            dev.rotalex.lutter.model.multitarget.MtComponent(
                id = MtId("loop"),
                name = "Loop",
                root =
                    MtNode(
                        MtId("loop-root"),
                        "ComponentInstance",
                        listOf(MtProp("component", MtValue.Text("Loop"))),
                    ),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Cycle",
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtNode(
                                MtId("inst"),
                                "ComponentInstance",
                                listOf(MtProp("component", MtValue.Text("Loop"))),
                            ),
                            route = "home",
                        ),
                    ),
                components = listOf(recursive),
            )
        val result = HtmlCssBackend().generate(document)
        assertTrue(result.diagnostics.any { it.code == "html.component-cycle" })
    }

    /** Text content is escaped against markup injection. */
    @Test
    fun textEscaping() {
        val node =
            MtNode(
                MtId("t"),
                "Text",
                listOf(MtProp("text", MtValue.Text("<script>alert(1)</script>"))),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Xss",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val page =
            HtmlCssBackend()
                .generate(document)
                .files
                .first { it.path == "home.html" }
                .content
        assertFalse(page.contains("<script>alert"))
        assertContains(page, "&lt;script&gt;alert(1)&lt;/script&gt;")
    }

    /** Attribute values escape quotes and angle brackets. */
    @Test
    fun attrEscaping() {
        assertEquals(
            "a&quot;b&lt;c&gt;&amp;d&#39;e",
            HtmlEscaping.attr("a\"b<c>&d'e"),
        )
        assertEquals("&lt;b&gt;&amp;", HtmlEscaping.text("<b>&"))
    }

    /** Dangerous URL schemes are rejected, safe ones pass. */
    @Test
    fun urlSafety() {
        assertEquals(null, HtmlEscaping.safeUrl("javascript:alert(1)"))
        assertEquals(null, HtmlEscaping.safeUrl("vbscript:msgbox"))
        assertEquals(null, HtmlEscaping.safeUrl("data:text/html;base64,PHNjcmlwdD4="))
        assertTrue(HtmlEscaping.isSafeUrl("https:example.com/a.png"))
        assertTrue(HtmlEscaping.isSafeUrl("images/a.png"))
        assertTrue(HtmlEscaping.isSafeUrl("#section"))
        assertTrue(HtmlEscaping.isSafeUrl("mailto:hi@example.com"))
        assertTrue(HtmlEscaping.isSafeUrl("data:image/png;base64,iVBORw0KGgo="))
    }

    /** Slugs fold accents and collapse separators. */
    @Test
    fun slugFolding() {
        assertEquals("configuracion", HtmlEscaping.slug("Configuración"))
        assertEquals("home-screen", HtmlEscaping.slug("Home  Screen!"))
        assertEquals("screen", HtmlEscaping.slug("!!!"))
        assertEquals("mt-123", HtmlEscaping.idFrom("123"))
    }

    /** Duplicate node ids get unique generated ids. */
    @Test
    fun duplicateIdsSuffixed() {
        val child =
            MtNode(
                MtId("same"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Hi"))),
            )
        val column = MtNode(MtId("col"), "Column", children = listOf(child, child))
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Ids",
                screens = listOf(MtScreen(MtId("home"), "Home", column, route = "home")),
            )
        val page =
            HtmlCssBackend()
                .generate(document)
                .files
                .first { it.path == "home.html" }
                .content
        assertContains(page, "id=\"same\"")
        assertContains(page, "id=\"same-2\"")
    }

    /** Icon aliases resolve and unknown icons fall back. */
    @Test
    fun iconResolution() {
        assertEquals("plus", HtmlIcons.resolve("add"))
        assertEquals("arrow-left", HtmlIcons.resolve("ArrowLeft"))
        assertEquals("home", HtmlIcons.resolve("home"))
        assertEquals(null, HtmlIcons.resolve("definitely-not-an-icon"))
        assertContains(HtmlIcons.svg("definitely-not-an-icon"), "<svg")
        assertTrue(HtmlIcons.names().size >= 60)
    }

    /** Layout props become inline declarations in stable order. */
    @Test
    fun layoutDeclarations() {
        val node =
            MtNode(
                MtId("box"),
                "Column",
                listOf(
                    MtProp("padding", MtValue.Number(16.0)),
                    MtProp("gap", MtValue.Number(8.0)),
                    MtProp("fillMaxWidth", MtValue.Bool(true)),
                    MtProp("cornerRadius", MtValue.Number(12.0)),
                    MtProp("elevation", MtValue.Number(4.0)),
                    MtProp("alignment", MtValue.Text("center")),
                ),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Layout",
                screens = listOf(MtScreen(MtId("home"), "Home", node, route = "home")),
            )
        val result = HtmlCssBackend().generate(document)
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "padding: 16px")
        assertContains(page, "gap: 8px")
        assertContains(page, "width: 100%")
        assertContains(page, "border-radius: 12px")
        assertContains(page, "box-shadow:")
        assertContains(page, "align-items: center")
        assertTrue(HtmlLosses.ELEVATION_APPROXIMATED in result.losses)
    }

    /** Grid columns and min item width shape the template. */
    @Test
    fun gridTemplates() {
        val fixed =
            MtNode(
                MtId("g"),
                "Grid",
                listOf(MtProp("columns", MtValue.Number(3.0))),
            )
        assertEquals(
            "repeat(3, minmax(0, 1fr))",
            HtmlLayout.gridTemplateColumns(fixed),
        )
        val adaptive =
            MtNode(
                MtId("g2"),
                "Grid",
                listOf(MtProp("minItemWidth", MtValue.Number(200.0))),
            )
        assertContains(HtmlLayout.gridTemplateColumns(adaptive), "auto-fill")
        assertContains(HtmlLayout.gridTemplateColumns(adaptive), "200px")
    }
}
