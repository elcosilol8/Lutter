package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

/** Resource handling and README generation for the HTML backend. */
class HtmlResourcesTest {
    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Resourced",
            screens =
                listOf(
                    MtScreen(
                        MtId("home"),
                        "Home",
                        MtNode(
                            MtId("root"),
                            "Column",
                            children =
                                listOf(
                                    MtNode(
                                        MtId("title"),
                                        "Text",
                                        listOf(MtProp("text", MtValue.Text("@string/app_title"))),
                                    ),
                                    MtNode(
                                        MtId("logo"),
                                        "Image",
                                        listOf(
                                            MtProp("src", MtValue.Text("logo")),
                                            MtProp("alt", MtValue.Text("Logo")),
                                        ),
                                    ),
                                ),
                        ),
                        route = "home",
                    ),
                ),
            resources =
                listOf(
                    MtResource(MtId("r1"), "string", "app_title", "Welcome home"),
                    MtResource(MtId("r2"), "color", "brand", "#00696d"),
                    MtResource(MtId("r3"), "image", "logo", "images/logo.png"),
                    MtResource(MtId("r4"), "font", "Inter Bold", "fonts/inter-bold.woff2"),
                    MtResource(MtId("r5"), "dimension", "gutter", "24dp"),
                ),
        )

    /** String resources resolve into rendered text. */
    @Test
    fun stringResourceResolves() {
        val result = HtmlCssBackend().generate(document())
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "Welcome home")
    }

    /** Image resources resolve to their declared URL. */
    @Test
    fun imageResourceResolves() {
        val result = HtmlCssBackend().generate(document())
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "src=\"images/logo.png\"")
    }

    /** Colour and dimension resources become custom properties. */
    @Test
    fun resourceVariables() {
        val result = HtmlCssBackend().generate(document())
        val theme = result.files.first { it.path == "theme.css" }.content
        assertContains(theme, "--color-brand: #00696d;")
        assertContains(theme, "--gutter: 24px;")
    }

    /** Font resources become font-face rules with weight. */
    @Test
    fun fontFaceRule() {
        val result = HtmlCssBackend().generate(document())
        val theme = result.files.first { it.path == "theme.css" }.content
        assertContains(theme, "@font-face")
        assertContains(theme, "font-family: \"Inter Bold\"")
        assertContains(theme, "font-weight: 700")
        assertContains(theme, "font-display: swap")
    }

    /** Resources are inventoried in resources.json. */
    @Test
    fun resourcesJson() {
        val result = HtmlCssBackend().generate(document())
        val json = result.files.first { it.path == "resources.json" }.content
        assertContains(json, "\"kind\": \"string\"")
        assertContains(json, "\"name\": \"app_title\"")
    }

    /** README documents files, host contract and losses. */
    @Test
    fun readmeGolden() {
        val result = HtmlCssBackend().generate(document())
        val readme = result.files.first { it.path == "README.md" }.content
        assertContains(readme, "# Resourced (HTML and CSS)")
        assertContains(readme, "## Host contract")
        assertContains(readme, "window.__MT_HANDLERS__")
        assertContains(readme, "## Declared losses")
        assertContains(readme, "theme.css")
    }

    /** Malformed resources are diagnosed. */
    @Test
    fun resourceDiagnostics() {
        val bad =
            document().copy(
                resources =
                    listOf(
                        MtResource(MtId("b1"), "color", "brand", "not-a-color"),
                        MtResource(MtId("b2"), "mystery", "thing", "value"),
                        MtResource(MtId("b3"), "string", "dup", "one"),
                        MtResource(MtId("b4"), "string", "dup", "two"),
                    ),
            )
        val codes = HtmlCssBackend().generate(bad).diagnostics.map { it.code }
        assertTrue("html.invalid-resource-color" in codes)
        assertTrue("html.unknown-resource-kind" in codes)
        assertTrue("html.duplicate-resource" in codes)
    }
}
