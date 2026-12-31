package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Golden and structural tests for the HTML backend file set. */
class HtmlBackendTest {
    private fun sampleDocument(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Shop",
            screens =
                listOf(
                    MtScreen(
                        MtId("home"),
                        "Home",
                        MtNode(
                            MtId("root"),
                            "Scaffold",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("bar"),
                                        "TopBar",
                                        listOf(MtProp("title", MtValue.Text("Shop"))),
                                        slot = "topBar",
                                    ),
                                    MtNode(
                                        MtId("body"),
                                        "Column",
                                        listOf(MtProp("gap", MtValue.Number(16.0))),
                                        listOf(
                                            MtNode(
                                                MtId("headline"),
                                                "Text",
                                                listOf(
                                                    MtProp("text", MtValue.Text("Welcome")),
                                                    MtProp("style", MtValue.Text("headline")),
                                                ),
                                            ),
                                            MtNode(
                                                MtId("buy"),
                                                "Button",
                                                listOf(
                                                    MtProp("text", MtValue.Text("Buy")),
                                                    MtProp("onClick", MtValue.Text("buy")),
                                                    MtProp("route", MtValue.Text("detail")),
                                                ),
                                            ),
                                        ),
                                        slot = "content",
                                    ),
                                    MtNode(MtId("bottom"), "BottomBar", slot = "bottomBar"),
                                ),
                        ),
                        route = "home",
                    ),
                    MtScreen(
                        MtId("detail"),
                        "Detail",
                        MtNode(
                            MtId("detail-root"),
                            "Column",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("detail-text"),
                                        "Text",
                                        listOf(MtProp("text", MtValue.Text("Details"))),
                                    ),
                                ),
                        ),
                        route = "detail",
                    ),
                ),
            theme =
                MtTheme(
                    "brand",
                    tokens =
                        mapOf(
                            "color-primary" to MtValue.Color(0xFF00696DL),
                            "dark-color-primary" to MtValue.Color(0xFF4FD8E8L),
                            "spacing-md" to MtValue.Number(20.0),
                        ),
                ),
        )

    /** The backend reports the HTML_CSS target. */
    @Test
    fun targetIsHtmlCss() {
        assertEquals(MtTarget.HTML_CSS, HtmlCssBackend().target)
        assertEquals(MtTarget.HTML_CSS, HtmlCssBackend().generate(sampleDocument()).target)
    }

    /** The file set is deterministic and complete. */
    @Test
    fun fileSetGolden() {
        val result = HtmlCssBackend().generate(sampleDocument())
        assertEquals(
            listOf(
                "theme.css",
                "styles.css",
                "app.js",
                "home.html",
                "detail.html",
                "index.html",
                "sitemap.xml",
                "robots.txt",
                "README.md",
                "manifest.json",
            ),
            result.files.map { it.path },
        )
    }

    /** Screen page carries doctype, head metadata and landmarks. */
    @Test
    fun pageStructureGolden() {
        val result = HtmlCssBackend().generate(sampleDocument())
        val page = result.files.first { it.path == "home.html" }.content
        assertTrue(page.startsWith("<!DOCTYPE html>"))
        assertContains(page, "<html lang=\"en\">")
        assertContains(page, "<meta charset=\"utf-8\">")
        assertContains(page, "width=device-width, initial-scale=1, viewport-fit=cover")
        assertContains(page, "<title>Home</title>")
        assertContains(page, "<link rel=\"stylesheet\" href=\"theme.css\">")
        assertContains(page, "<link rel=\"stylesheet\" href=\"styles.css\">")
        assertContains(page, "class=\"mt-skip-link\" href=\"#main\"")
        assertContains(page, "<header")
        assertContains(page, "<main class=\"mt-scaffold__content\" id=\"main\">")
        assertContains(page, "<nav")
        assertContains(page, "<script src=\"app.js\" defer></script>")
        assertTrue(page.trimEnd().endsWith("</html>"))
    }

    /** Headline text becomes an h2 and routed buttons become links. */
    @Test
    fun semanticElementsGolden() {
        val result = HtmlCssBackend().generate(sampleDocument())
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "<h2")
        assertContains(page, "Welcome")
        assertContains(page, "href=\"detail.html\"")
        assertContains(page, "data-action=\"buy\"")
    }

    /** Index page links every screen. */
    @Test
    fun indexLinksScreens() {
        val result = HtmlCssBackend().generate(sampleDocument())
        val index = result.files.first { it.path == "index.html" }.content
        assertContains(index, "href=\"home.html\"")
        assertContains(index, "href=\"detail.html\"")
        assertContains(index, "data-theme-toggle")
    }

    /** Manifest describes files, screens, actions and losses as JSON. */
    @Test
    fun manifestGolden() {
        val result = HtmlCssBackend().generate(sampleDocument())
        val manifest = result.files.first { it.path == "manifest.json" }.content
        assertContains(manifest, "\"target\": \"HTML_CSS\"")
        assertContains(manifest, "\"document\": \"Shop\"")
        assertContains(manifest, "\"file\": \"home.html\"")
        assertContains(manifest, "\"buy\"")
        assertContains(manifest, "\"losses\"")
    }

    /** Script wires actions, tabs, dialogs and bindings. */
    @Test
    fun scriptGolden() {
        val result = HtmlCssBackend().generate(sampleDocument())
        val script = result.files.first { it.path == "app.js" }.content
        assertContains(script, "window.__MT_ACTIONS__ = ['buy']")
        assertContains(script, "data-action")
        assertContains(script, "showModal")
        assertContains(script, "role='tablist'")
        assertContains(script, "data-condition")
        assertContains(script, "data-repeat")
    }

    /** Options can drop the script and manifest. */
    @Test
    fun optionsDropScriptAndManifest() {
        val options = HtmlOptions(includeScript = false, includeManifest = false)
        val result = HtmlCssBackend(options).generate(sampleDocument())
        assertFalse(result.files.any { it.path == "app.js" })
        assertFalse(result.files.any { it.path == "manifest.json" })
        val page = result.files.first { it.path == "home.html" }.content
        assertFalse(page.contains("<script"))
    }

    /** Language and base path options reach the page. */
    @Test
    fun languageAndBasePathOptions() {
        val options = HtmlOptions(lang = "es", basePath = "static/")
        val result = HtmlCssBackend(options).generate(sampleDocument())
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "<html lang=\"es\">")
        assertContains(page, "href=\"static/theme.css\"")
        assertContains(page, "href=\"static/detail.html\"")
    }

    /** Generation is deterministic across runs. */
    @Test
    fun deterministicOutput() {
        val first = HtmlCssBackend().generate(sampleDocument())
        val second = HtmlCssBackend().generate(sampleDocument())
        assertEquals(first.files, second.files)
        assertEquals(first.losses, second.losses)
    }

    /** Losses are declared for actions and navigation. */
    @Test
    fun lossesDeclared() {
        val result = HtmlCssBackend().generate(sampleDocument())
        assertTrue(HtmlLosses.ACTION_NAME_ONLY in result.losses)
        assertTrue(HtmlLosses.NAVIGATION_STACK in result.losses)
        assertTrue(result.losses.all { it in HtmlLosses.catalogue })
    }

    /** Empty documents report an error but still emit shell files. */
    @Test
    fun emptyDocumentDiagnostics() {
        val document = MtDocument(id = MtId("empty"), name = "Empty")
        val result = HtmlCssBackend().generate(document)
        assertTrue(result.diagnostics.any { it.code == "html.no-screens" })
        assertTrue(result.files.any { it.path == "index.html" })
    }

    /** Duplicate routes produce distinct files and an error. */
    @Test
    fun duplicateRoutes() {
        val screen =
            MtScreen(
                MtId("a"),
                "A",
                MtNode(MtId("r"), "Text", listOf(MtProp("text", MtValue.Text("A")))),
                route = "same",
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Dup",
                screens = listOf(screen, screen.copy(id = MtId("b"), name = "B")),
            )
        val result = HtmlCssBackend().generate(document)
        assertTrue(result.diagnostics.any { it.code == "html.duplicate-route" })
        val pages = result.files.map { it.path }.filter { it.endsWith(".html") }
        assertEquals(pages.size, pages.distinct().size)
    }
}
