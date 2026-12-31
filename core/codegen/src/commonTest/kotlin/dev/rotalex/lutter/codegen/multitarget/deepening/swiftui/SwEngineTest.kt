package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Engine tests for types, expressions, state, navigation and backend. */
class SwEngineTest {
    private fun document(): MtDocument {
        val root =
            MtNode(
                MtId("root"),
                "Scaffold",
                listOf(MtProp("topBarTitle", MtValue.Text("Home"))),
                listOf(
                    MtNode(
                        MtId("title"),
                        "Text",
                        listOf(
                            MtProp("text", MtValue.Text("Welcome")),
                            MtProp("style", MtValue.Text("title")),
                        ),
                        slot = "content",
                    ),
                    MtNode(
                        MtId("email"),
                        "TextField",
                        listOf(
                            MtProp("label", MtValue.Text("Email")),
                            MtProp("inputType", MtValue.Text("email")),
                        ),
                        slot = "content",
                    ),
                    MtNode(
                        MtId("save"),
                        "Button",
                        listOf(
                            MtProp("text", MtValue.Text("Save")),
                            MtProp("onClick", MtValue.Text("save")),
                            MtProp("route", MtValue.Text("settings")),
                        ),
                        slot = "content",
                    ),
                ),
            )
        val settings =
            MtNode(
                MtId("settings-root"),
                "Column",
                emptyList(),
                listOf(
                    MtNode(
                        MtId("wifi"),
                        "Switch",
                        listOf(
                            MtProp("label", MtValue.Text("Wifi")),
                            MtProp("checked", MtValue.Bool(true)),
                        ),
                    ),
                ),
            )
        return MtDocument(
            id = MtId("doc"),
            name = "Demo",
            screens =
                listOf(
                    MtScreen(MtId("home"), "Home", root, "home"),
                    MtScreen(MtId("settings"), "Settings", settings, "settings"),
                ),
            theme =
                MtTheme(
                    "brand",
                    mapOf(
                        "color.primary" to MtValue.Color(0xFF00695C),
                        "dark.color.primary" to MtValue.Color(0xFF80CBC4),
                    ),
                ),
            components =
                listOf(
                    MtComponent(
                        MtId("card"),
                        "GreetingCard",
                        MtNode(MtId("card-root"), "Card"),
                        listOf(
                            MtParam("title", "String", MtValue.Text("Hi")),
                            MtParam("count", "Int", MtValue.Number(1.0)),
                            MtParam("onTap", "() -> Unit"),
                        ),
                    ),
                ),
        )
    }

    @Test
    fun typeMappingScalars() {
        assertEquals("String", SwTypeMap.swiftType("String"))
        assertEquals("Int", SwTypeMap.swiftType("Long"))
        assertEquals("Double", SwTypeMap.swiftType("Float"))
        assertEquals("Bool", SwTypeMap.swiftType("Boolean"))
        assertEquals("Color", SwTypeMap.swiftType("Color"))
        assertEquals("CGFloat", SwTypeMap.swiftType("Dp"))
    }

    @Test
    fun typeMappingCollectionsAndOptionals() {
        assertEquals("[String]", SwTypeMap.swiftType("List<String>"))
        assertEquals("[String: Int]", SwTypeMap.swiftType("Map<String, Int>"))
        assertEquals("String?", SwTypeMap.swiftType("String?"))
        assertEquals("Set<Int>", SwTypeMap.swiftType("Set<Int>"))
        assertEquals("[[Int]]", SwTypeMap.swiftType("List<List<Int>>"))
    }

    @Test
    fun defaultValues() {
        assertEquals("\"\"", SwTypeMap.defaultValue("String"))
        assertEquals("0", SwTypeMap.defaultValue("Int"))
        assertEquals("false", SwTypeMap.defaultValue("Boolean"))
        assertEquals("nil", SwTypeMap.defaultValue("String?"))
        assertEquals("[]", SwTypeMap.defaultValue("List<String>"))
    }

    @Test
    fun expressionTranspilation() {
        val swift = SwExpr.transpile("user.age >= 18 && user.active")
        assertTrue(swift != null)
        assertContains(swift!!, "user.age")
        assertContains(swift, "&&")
    }

    @Test
    fun expressionFunctions() {
        val swift = SwExpr.transpile("upper(name)")
        assertTrue(swift != null)
        assertContains(swift!!, "uppercased()")
        assertEquals(null, SwExpr.transpile("((("))
        val coalesce = SwExpr.transpile("coalesce(nickname, name)")
        assertContains(coalesce!!, "??")
    }

    @Test
    fun stateDeclForTextField() {
        val node =
            MtNode(
                MtId("email"),
                "TextField",
                listOf(MtProp("label", MtValue.Text("Email"))),
            )
        val decl = SwState.declFor(node)
        assertTrue(decl != null)
        assertEquals("State", decl!!.wrapper)
        assertEquals("String", decl.type)
        assertContains(decl.render(), "@State")
        assertContains(decl.binding(), "$")
    }

    @Test
    fun stateDeclForSwitchAndSlider() {
        val switch = MtNode(MtId("wifi"), "Switch")
        assertEquals("Bool", SwState.declFor(switch)!!.type)
        val slider =
            MtNode(
                MtId("volume"),
                "Slider",
                listOf(MtProp("value", MtValue.Number(40.0))),
            )
        assertEquals("Double", SwState.declFor(slider)!!.type)
    }

    @Test
    fun boundControlNeedsNoState() {
        val node =
            MtNode(
                MtId("wifi"),
                "Switch",
                listOf(MtProp("checked", MtValue.Binding("settings.wifi"))),
            )
        assertEquals(null, SwState.declFor(node))
    }

    @Test
    fun modifierOrderingSemantics() {
        val modifiers =
            listOf(
                SwModifier("accessibilityLabel", "\"x\"", SwModifiers.Rank.ACCESSIBILITY),
                SwModifier("background", "Color.red", SwModifiers.Rank.PAINT),
                SwModifier("frame", "width: 10", SwModifiers.Rank.FRAME),
                SwModifier("padding", "8", SwModifiers.Rank.PADDING),
            )
        val ordered = SwModifiers.ordered(modifiers).map { it.name }
        assertEquals(listOf("frame", "padding", "background", "accessibilityLabel"), ordered)
    }

    @Test
    fun navigationStackRoot() {
        val source = SwNavigation.rootView(document(), SwOptions())
        assertContains(source, "NavigationStack")
        assertContains(source, "enum LutterRoute")
        assertContains(source, "case home")
        assertContains(source, "case settings")
        assertContains(source, "navigationDestination")
    }

    @Test
    fun tabRootWhenStackDisabled() {
        val source = SwNavigation.rootView(document(), SwOptions(useNavigationStack = false))
        assertContains(source, "TabView")
        assertContains(source, "tabItem")
    }

    @Test
    fun danglingRoutesDetected() {
        val doc = document()
        assertTrue(SwNavigation.danglingRoutes(doc).isEmpty())
    }

    @Test
    fun previewsIncludeDarkAndDynamicType() {
        val screen = document().screens.first()
        val preview = SwPreviews.screenPreview(screen, SwOptions())
        assertContains(preview, "#Preview")
        assertContains(preview, "preferredColorScheme(.dark)")
        assertContains(preview, "dynamicTypeSize(.accessibility3)")
        assertContains(preview, "previewDevice")
    }

    @Test
    fun componentPreviewHasArguments() {
        val component = document().components.first()
        val preview = SwPreviews.componentPreview(component, SwOptions())
        assertContains(preview, "GreetingCard(")
        assertContains(preview, "title:")
    }

    @Test
    fun themeSourceHasLightAndDark() {
        val source = SwTheme.themeSource(document())
        assertContains(source, "enum LutterTheme")
        assertContains(source, "enum LutterThemeDark")
        assertContains(source, "colorPrimary")
    }

    @Test
    fun observableModelGenerated() {
        val source = SwState.observableModel(document(), SwOptions())
        assertContains(source, "@Observable")
        assertContains(source, "LutterAppState")
    }

    @Test
    fun backendGeneratesSourceSet() {
        val result = SwBackendDeep.generate(document())
        assertTrue("LutterTheme.swift" in result.files)
        assertTrue("LutterRootView.swift" in result.files)
        assertTrue("HomeView.swift" in result.files)
        assertTrue("SettingsView.swift" in result.files)
        assertTrue("GreetingCard.swift" in result.files)
        assertTrue(result.totalLines > 100)
        assertTrue(result.losses.isNotEmpty())
    }

    @Test
    fun screenSourceHasStateAndBody() {
        val doc = document()
        val source = SwDocument.screenSource(doc.screens.first(), doc, SwOptions())
        assertContains(source, "struct HomeView: View")
        assertContains(source, "var body: some View")
        assertContains(source, "@State")
        assertContains(source, "#Preview")
    }

    @Test
    fun componentSourceHasParameters() {
        val doc = document()
        val source = SwDocument.componentSource(doc.components.first(), doc, SwOptions())
        assertContains(source, "struct GreetingCard: View")
        assertContains(source, "var title: String")
    }

    @Test
    fun symbolMapping() {
        assertEquals("house", SwNames.symbolName("home"))
        assertEquals("magnifyingglass", SwNames.symbolName("search"))
        assertEquals(null, SwNames.symbolName("noSuchIcon"))
        assertTrue(SwSymbols.isMapped("settings"))
    }

    @Test
    fun nameConversion() {
        assertEquals("HomeView", SwNames.screenName("home"))
        assertEquals("userName", SwNames.valueName("user name"))
        assertEquals("`class`", SwNames.valueName("class"))
        assertEquals("\"a\\\"b\"", SwNames.stringLiteral("a\"b"))
    }

    @Test
    fun colorConversion() {
        assertContains(SwValues.color(0xFF6750A4), "Color(red:")
        assertContains(SwValues.color(0x806750A4), "opacity")
    }

    @Test
    fun accessibilityAuditFlagsUnnamedButton() {
        val node = MtNode(MtId("b"), "Button")
        val findings = SwA11y.audit(node)
        assertTrue(findings.any { it.contains("accessibility label") })
    }

    @Test
    fun listAndFormHelpers() {
        assertEquals(".insetGrouped", SwListForm.listStyle("insetGrouped"))
        val grid =
            MtNode(
                MtId("g"),
                "Grid",
                listOf(MtProp("columns", MtValue.Number(3.0))),
            )
        assertContains(SwListForm.gridColumns(grid), "count: 3")
    }

    @Test
    fun gestureAnimationExpressions() {
        assertContains(SwGestures.animation("spring", 400.0), ".spring")
        assertContains(SwGestures.animation("linear", 200.0), ".linear")
        val node =
            MtNode(
                MtId("c"),
                "Card",
                listOf(MtProp("onLongPress", MtValue.Text("openMenu"))),
            )
        assertTrue(SwGestures.gestureModifiers(node).isNotEmpty())
    }

    @Test
    fun adaptiveSplitView() {
        val source = SwAdaptive.splitView(document(), SwOptions())
        assertContains(source, "NavigationSplitView")
        assertContains(source, "ContentUnavailableView")
    }

    @Test
    fun lossReportMarkdown() {
        val losses = SwLosses.forDocument(document())
        val report = SwLosses.markdownReport(losses)
        assertContains(report, "Declared losses")
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownKindFallback() {
        val node =
            MtNode(
                MtId("x"),
                "Mystery",
                listOf(MtProp("text", MtValue.Text("Hi"))),
            )
        val source = SwDispatch.render(node, SwContext(), 0)
        assertContains(source, "Text(\"Hi\")")
    }

    @Test
    fun parameterDeclBinding() {
        val param = MtParam("value", "String")
        assertContains(SwTypeMap.parameterDecl(param, binding = true), "@Binding")
        assertTrue(SwTypeMap.isTwoWay(param))
    }
}
