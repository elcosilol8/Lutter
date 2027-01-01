package dev.rotalex.lutter.codegen.multitarget.swiftui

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

/** Resource handling and README generation for the SwiftUI backend. */
class SwiftResourcesTest {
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
                ),
        )

    /** String resources resolve into rendered text. */
    @Test
    fun stringResourceResolves() {
        val result = SwiftUiBackend().generate(document())
        val view = result.files.first { it.path == "HomeView.swift" }.content
        assertContains(view, "Text(\"Welcome home\")")
    }

    /** String catalogue carries keys and source values. */
    @Test
    fun stringCatalog() {
        val result = SwiftUiBackend().generate(document())
        val catalog = result.files.first { it.path == "Localizable.xcstrings" }.content
        assertContains(catalog, "\"app.title\"")
        assertContains(catalog, "\"Welcome home\"")
        assertContains(catalog, "\"sourceLanguage\" : \"en\"")
    }

    /** Typed accessors cover strings, colours and images. */
    @Test
    fun resourceAccessors() {
        val result = SwiftUiBackend().generate(document())
        val accessors = result.files.first { it.path == "Resources.swift" }.content
        assertContains(accessors, "enum AppResources")
        assertContains(accessors, "static let appTitle = LocalizedStringKey(\"app.title\")")
        assertContains(accessors, "static let brand = Color(red:")
        assertContains(accessors, "static let logo = \"logo\"")
    }

    /** README documents files, state contract and losses. */
    @Test
    fun readmeGolden() {
        val result = SwiftUiBackend().generate(document())
        val readme = result.files.first { it.path == "README.md" }.content
        assertContains(readme, "# Resourced (SwiftUI)")
        assertContains(readme, "## State and actions")
        assertContains(readme, "@Observable model")
        assertContains(readme, "## Declared losses")
        assertContains(readme, "Theme.swift")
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
        val codes = SwiftUiBackend().generate(bad).diagnostics.map { it.code }
        assertTrue("swiftui.invalid-resource-color" in codes)
        assertTrue("swiftui.unknown-resource-kind" in codes)
        assertTrue("swiftui.duplicate-resource" in codes)
    }
}
