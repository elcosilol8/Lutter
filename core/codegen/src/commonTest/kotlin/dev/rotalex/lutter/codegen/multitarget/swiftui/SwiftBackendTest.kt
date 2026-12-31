package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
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

/** Golden and structural tests for the SwiftUI backend file set. */
class SwiftBackendTest {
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
                                                MtId("email"),
                                                "TextField",
                                                listOf(
                                                    MtProp("label", MtValue.Text("Email")),
                                                    MtProp("inputType", MtValue.Text("email")),
                                                    MtProp("value", MtValue.Binding("user.email")),
                                                ),
                                            ),
                                            MtNode(
                                                MtId("buy"),
                                                "Button",
                                                listOf(
                                                    MtProp("text", MtValue.Text("Buy")),
                                                    MtProp("onClick", MtValue.Text("buy")),
                                                ),
                                            ),
                                            MtNode(
                                                MtId("open-detail"),
                                                "Button",
                                                listOf(
                                                    MtProp("text", MtValue.Text("Open detail")),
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
                        ),
                ),
            components =
                listOf(
                    MtComponent(
                        id = MtId("price"),
                        name = "PriceTag",
                        root =
                            MtNode(
                                MtId("price-root"),
                                "Text",
                                listOf(MtProp("text", MtValue.Binding("amount"))),
                            ),
                        params = listOf(MtParam("amount", "String", required = true)),
                    ),
                ),
        )

    /** The backend reports the SWIFTUI target. */
    @Test
    fun targetIsSwiftUi() {
        assertEquals(MtTarget.SWIFTUI, SwiftUiBackend().target)
        assertEquals(MtTarget.SWIFTUI, SwiftUiBackend().generate(sampleDocument()).target)
    }

    /** The file set is deterministic and complete. */
    @Test
    fun fileSetGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        assertEquals(
            listOf(
                "ShopApp.swift",
                "Theme.swift",
                "Styles.swift",
                "Navigation.swift",
                "Components.swift",
                "HomeView.swift",
                "HomeModel.swift",
                "DetailView.swift",
                "DetailModel.swift",
                "Previews.swift",
                "README.md",
                "manifest.json",
            ),
            result.files.map { it.path },
        )
    }

    /** App file has the entry point and theme environment. */
    @Test
    fun appFileGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val app = result.files.first { it.path == "ShopApp.swift" }.content
        assertContains(app, "@main")
        assertContains(app, "struct ShopApp: App")
        assertContains(app, "WindowGroup")
        assertContains(app, "struct ContentView: View")
        assertContains(app, "TabView")
        assertContains(app, ".environment(\\.mtTheme, colorScheme == .dark ? .dark : .light)")
        assertContains(app, "#Preview")
    }

    /** Screen view wraps content in a NavigationStack with destinations. */
    @Test
    fun screenViewGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val view = result.files.first { it.path == "HomeView.swift" }.content
        assertContains(view, "struct HomeView: View")
        assertContains(view, "@Environment(\\.mtTheme) private var theme")
        assertContains(view, "@State private var model = HomeModel()")
        assertContains(view, "NavigationStack(path: \$model.path)")
        assertContains(view, ".navigationTitle(\"Home\")")
        assertContains(view, "navigationDestination(for: Route.self)")
        assertContains(view, "RouteDestination(route: route)")
    }

    /** Navigation file declares route cases and destinations. */
    @Test
    fun navigationGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val navigation = result.files.first { it.path == "Navigation.swift" }.content
        assertContains(navigation, "enum Route: Hashable")
        assertContains(navigation, "case home")
        assertContains(navigation, "case detail")
        assertContains(navigation, "case .home: HomeView()")
        assertContains(navigation, "case .detail: DetailView()")
    }

    /** Model holds binding state, path and action stubs. */
    @Test
    fun modelGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val model = result.files.first { it.path == "HomeModel.swift" }.content
        assertContains(model, "import Observation")
        assertContains(model, "@Observable final class HomeModel")
        assertContains(model, "var userEmail: String")
        assertContains(model, "var path: [Route] = []")
        assertContains(model, "func navigate(to route: Route)")
        assertContains(model, "func buy()")
    }

    /** Routed buttons navigate through NavigationLink values. */
    @Test
    fun routedButtonGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val view = result.files.first { it.path == "HomeView.swift" }.content
        assertContains(view, "NavigationLink(value: .detail)")
    }

    /** Manifest describes the SwiftUI output. */
    @Test
    fun manifestGolden() {
        val result = SwiftUiBackend().generate(sampleDocument())
        val manifest = result.files.first { it.path == "manifest.json" }.content
        assertContains(manifest, "\"target\": \"SWIFTUI\"")
        assertContains(manifest, "\"view\": \"HomeView\"")
        assertContains(manifest, "\"observableModel\": true")
        assertContains(manifest, "\"losses\"")
    }

    /** View-local state mode drops model files and uses @State. */
    @Test
    fun stateOnlyMode() {
        val options = SwiftUiOptions(useObservableModel = false)
        val result = SwiftUiBackend(options).generate(sampleDocument())
        assertFalse(result.files.any { it.path.endsWith("Model.swift") })
        val view = result.files.first { it.path == "HomeView.swift" }.content
        assertContains(view, "@State private var userEmail: String")
        assertContains(view, "@State private var path: [Route] = []")
        assertContains(view, "private func buy()")
        assertFalse(view.contains("model."))
    }

    /** Previews can be disabled. */
    @Test
    fun previewsOption() {
        val options = SwiftUiOptions(includePreviews = false)
        val result = SwiftUiBackend(options).generate(sampleDocument())
        assertFalse(result.files.any { it.content.contains("#Preview") })
    }

    /** Generation is deterministic. */
    @Test
    fun deterministicOutput() {
        val first = SwiftUiBackend().generate(sampleDocument())
        val second = SwiftUiBackend().generate(sampleDocument())
        assertEquals(first.files, second.files)
        assertEquals(first.losses, second.losses)
    }

    /** Losses are declared from the catalogue. */
    @Test
    fun lossesDeclared() {
        val result = SwiftUiBackend().generate(sampleDocument())
        assertTrue(SwiftLosses.ACTION_STUB in result.losses)
        assertTrue(SwiftLosses.BINDING_MODEL in result.losses)
        assertTrue(result.losses.all { it in SwiftLosses.catalogue })
    }

    /** Empty documents report an error but still emit the app shell. */
    @Test
    fun emptyDocumentDiagnostics() {
        val document = MtDocument(id = MtId("empty"), name = "Empty")
        val result = SwiftUiBackend().generate(document)
        assertTrue(result.diagnostics.any { it.code == "swiftui.no-screens" })
        assertTrue(result.files.any { it.path == "EmptyApp.swift" })
    }

    /** Braces balance in every generated Swift file. */
    @Test
    fun bracesBalance() {
        val result = SwiftUiBackend().generate(sampleDocument())
        for (file in result.files.filter { it.path.endsWith(".swift") }) {
            val opens = file.content.count { it == '{' }
            val closes = file.content.count { it == '}' }
            assertEquals(opens, closes, "Unbalanced braces in " + file.path)
        }
    }
}
