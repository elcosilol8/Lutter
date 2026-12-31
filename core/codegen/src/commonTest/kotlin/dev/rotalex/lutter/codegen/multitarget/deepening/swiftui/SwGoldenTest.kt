package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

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

/** Golden tests for SwiftUI view, modifier and state generation. */
class SwGoldenTest {
    private fun node(
        kind: String,
        vararg props: Pair<String, MtValue>,
    ): MtNode = MtNode(MtId(kind.lowercase() + "-golden"), kind, props.map { MtProp(it.first, it.second) })

    @Test
    fun textTitleUsesTitleFont() {
        val source =
            SwBackendDeep.renderNode(
                node("Text", "text" to MtValue.Text("Hello"), "style" to MtValue.Text("title")),
            )
        assertContains(source, "Text(\"Hello\")")
        assertContains(source, ".font(.title)")
    }

    @Test
    fun buttonFilledUsesProminentStyle() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Save"),
                    "onClick" to MtValue.Text("save"),
                    "variant" to MtValue.Text("filled"),
                ),
            )
        assertContains(source, "Button(")
        assertContains(source, ".buttonStyle(.borderedProminent)")
    }

    @Test
    fun buttonWithRouteBecomesNavigationLink() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Open"),
                    "route" to MtValue.Text("settings"),
                ),
            )
        assertContains(source, "NavigationLink(value: LutterRoute.settings)")
    }

    @Test
    fun destructiveButtonHasRole() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Button",
                    "text" to MtValue.Text("Delete"),
                    "destructive" to MtValue.Bool(true),
                ),
            )
        assertContains(source, "role: .destructive")
    }

    @Test
    fun textFieldEmailKeyboard() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "TextField",
                    "label" to MtValue.Text("Email"),
                    "inputType" to MtValue.Text("email"),
                ),
            )
        assertContains(source, "TextField(")
        assertContains(source, ".keyboardType(.emailAddress)")
        assertContains(source, ".textInputAutocapitalization(.never)")
    }

    @Test
    fun passwordFieldIsSecure() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "TextField",
                    "label" to MtValue.Text("Password"),
                    "inputType" to MtValue.Text("password"),
                ),
            )
        assertContains(source, "SecureField(")
    }

    @Test
    fun switchToggleWithStateBinding() {
        val ctx = SwContext()
        val source =
            SwDispatch.render(
                node(
                    "Switch",
                    "label" to MtValue.Text("Wifi"),
                    "checked" to MtValue.Bool(true),
                ),
                ctx,
                0,
            )
        assertContains(source, "Toggle(\"Wifi\", isOn: $")
        assertTrue(ctx.stateDecls.isNotEmpty())
        assertEquals("Bool", ctx.stateDecls.first().type)
    }

    @Test
    fun sliderRangeAndStep() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Slider",
                    "label" to MtValue.Text("Volume"),
                    "value" to MtValue.Number(40.0),
                    "min" to MtValue.Number(0.0),
                    "max" to MtValue.Number(100.0),
                    "step" to MtValue.Number(5.0),
                ),
            )
        assertContains(source, "Slider(value: $")
        assertContains(source, "in: 0...100")
        assertContains(source, "step: 5")
    }

    @Test
    fun columnStackAlignmentAndSpacing() {
        val column =
            MtNode(
                MtId("col"),
                "Column",
                listOf(
                    MtProp("alignment", MtValue.Text("center")),
                    MtProp("gap", MtValue.Number(16.0)),
                ),
                listOf(node("Text", "text" to MtValue.Text("A"))),
            )
        val source = SwBackendDeep.renderNode(column)
        assertContains(source, "VStack(alignment: .center, spacing: 16)")
    }

    @Test
    fun gridColumnsGenerated() {
        val grid =
            MtNode(
                MtId("grid"),
                "Grid",
                listOf(MtProp("columns", MtValue.Number(3.0))),
                listOf(node("Text", "text" to MtValue.Text("Cell"))),
            )
        val source = SwBackendDeep.renderNode(grid)
        assertContains(source, "LazyVGrid(columns:")
        assertContains(source, "count: 3")
    }

    @Test
    fun listWithSectionHeader() {
        val list =
            MtNode(
                MtId("list"),
                "List",
                listOf(
                    MtProp("header", MtValue.Text("Items")),
                    MtProp("variant", MtValue.Text("insetGrouped")),
                ),
                listOf(node("ListItem", "text" to MtValue.Text("One"))),
            )
        val source = SwBackendDeep.renderNode(list)
        assertContains(source, "List {")
        assertContains(source, "Section(header:")
        assertContains(source, ".listStyle(.insetGrouped)")
    }

    @Test
    fun tabsRenderTabItems() {
        val tabs =
            MtNode(
                MtId("tabs"),
                "Tabs",
                emptyList(),
                listOf(
                    MtNode(
                        MtId("tab-a"),
                        "Column",
                        listOf(
                            MtProp("label", MtValue.Text("Home")),
                            MtProp("icon", MtValue.Text("home")),
                        ),
                        listOf(node("Text", "text" to MtValue.Text("A"))),
                    ),
                ),
            )
        val source = SwBackendDeep.renderNode(tabs)
        assertContains(source, "TabView(selection: $")
        assertContains(source, ".tabItem")
        assertContains(source, "systemImage: \"house\"")
        assertContains(source, ".tag(0)")
    }

    @Test
    fun dialogSheetPresentation() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Dialog",
                    "title" to MtValue.Text("Confirm"),
                    "triggerLabel" to MtValue.Text("Open"),
                ),
            )
        assertContains(source, ".sheet(isPresented: $")
        assertContains(source, "presentationDetents")
    }

    @Test
    fun alertDialogPresentation() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Dialog",
                    "title" to MtValue.Text("Confirm"),
                    "triggerLabel" to MtValue.Text("Open"),
                    "variant" to MtValue.Text("alert"),
                    "confirmLabel" to MtValue.Text("Yes"),
                ),
            )
        assertContains(source, ".alert(isPresented: $")
    }

    @Test
    fun conditionalRendersIfElse() {
        val conditional =
            MtNode(
                MtId("cond"),
                "Conditional",
                listOf(MtProp("condition", MtValue.Text("user.isAdmin"))),
                listOf(
                    node("Text", "text" to MtValue.Text("Admin")),
                    MtNode(
                        MtId("guest"),
                        "Text",
                        listOf(MtProp("text", MtValue.Text("Guest"))),
                        slot = "else",
                    ),
                ),
            )
        val source = SwBackendDeep.renderNode(conditional)
        assertContains(source, "if ")
        assertContains(source, "} else {")
    }

    @Test
    fun repeatRendersForEach() {
        val repeat =
            MtNode(
                MtId("rep"),
                "Repeat",
                listOf(MtProp("items", MtValue.Text("users"))),
                listOf(node("Text", "text" to MtValue.Text("Row"))),
            )
        val source = SwBackendDeep.renderNode(repeat)
        assertContains(source, "ForEach(users")
    }

    @Test
    fun avatarInitialsAndBadge() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Avatar",
                    "label" to MtValue.Text("Ada Lovelace"),
                    "badge" to MtValue.Text("3"),
                ),
            )
        assertContains(source, "ZStack")
        assertContains(source, "\"AL\"")
        assertContains(source, "Capsule()")
    }

    @Test
    fun badgeOverflowCap() {
        val source =
            SwBackendDeep.renderNode(
                node(
                    "Badge",
                    "value" to MtValue.Number(150.0),
                    "maxCount" to MtValue.Number(99.0),
                ),
            )
        assertContains(source, "Text(\"99+\")")
    }

    @Test
    fun validationRulesFromField() {
        val field =
            node(
                "TextField",
                "label" to MtValue.Text("Email"),
                "inputType" to MtValue.Text("email"),
                "required" to MtValue.Bool(true),
                "minLength" to MtValue.Number(5.0),
            )
        val rules = SwValidation.rulesFor(field)
        assertEquals(3, rules.size)
        assertTrue(rules.any { it.kind == "required" })
        assertTrue(rules.any { it.kind == "email" })
        val source = SwValidation.validationSource(field)
        assertContains(source, "validateErrors")
        assertContains(source, "isFormValid")
    }

    @Test
    fun chartSourceFromData() {
        val chart =
            MtNode(
                MtId("chart"),
                "Grid",
                listOf(
                    MtProp("chartKind", MtValue.Text("bar")),
                    MtProp(
                        "data",
                        MtValue.ListValue(
                            listOf(MtValue.Number(3.0), MtValue.Number(7.0)),
                        ),
                    ),
                ),
            )
        assertTrue(SwCharts.hasChart(chart))
        val source = SwCharts.chartSource(chart, "")
        assertContains(source, "Chart {")
        assertContains(source, "BarMark")
        assertContains(source, "chartYAxisLabel")
    }

    @Test
    fun gaugeSourceFromProgress() {
        val progress =
            node(
                "Progress",
                "value" to MtValue.Number(0.5),
                "label" to MtValue.Text("Loading"),
            )
        val source = SwCharts.gaugeSource(progress, "")
        assertContains(source, "Gauge(value: 0.5")
        assertContains(source, "gaugeStyle")
    }

    @Test
    fun documentFilesAreDeterministic() {
        val doc =
            MtDocument(
                MtId("doc"),
                "Demo",
                screens = listOf(MtScreen(MtId("home"), "Home", node("Column"), "home")),
            )
        val first = SwBackendDeep.generate(doc)
        val second = SwBackendDeep.generate(doc)
        assertEquals(first.files.keys, second.files.keys)
        assertEquals(first.files["LutterTheme.swift"], second.files["LutterTheme.swift"])
        assertFalse(first.files.isEmpty())
    }

    @Test
    fun modifierChainOrdersFrameBeforeBackground() {
        val card =
            MtNode(
                MtId("card"),
                "Card",
                listOf(
                    MtProp("width", MtValue.Number(200.0)),
                    MtProp("padding", MtValue.Number(16.0)),
                ),
                listOf(node("Text", "text" to MtValue.Text("Hi"))),
            )
        val modifiers = SwKindCard.modifiers(card, SwContext())
        val names = modifiers.map { it.name }
        assertTrue(names.indexOf("frame") < names.indexOf("background"))
    }
}
