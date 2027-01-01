package dev.rotalex.lutter.codegen.multitarget.swiftui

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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** State derivation, theme palette, components and accessibility. */
class SwiftStateThemeTest {
    private fun sources(
        root: MtNode,
        theme: MtTheme = MtTheme("default"),
    ): String {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "State",
                screens = listOf(MtScreen(MtId("home"), "Home", root, route = "home")),
                theme = theme,
            )
        return SwiftUiBackend()
            .generate(document)
            .files
            .joinToString("\n") { it.content }
    }

    /** Stateful controls create typed model properties with defaults. */
    @Test
    fun controlStateFields() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("name"),
                            "TextField",
                            listOf(
                                MtProp("label", MtValue.Text("Name")),
                                MtProp("value", MtValue.Text("Ada")),
                            ),
                        ),
                        MtNode(
                            MtId("notify"),
                            "Switch",
                            listOf(
                                MtProp("label", MtValue.Text("Notifications")),
                                MtProp("checked", MtValue.Bool(true)),
                            ),
                        ),
                        MtNode(
                            MtId("volume"),
                            "Slider",
                            listOf(
                                MtProp("label", MtValue.Text("Volume")),
                                MtProp("value", MtValue.Number(40.0)),
                            ),
                        ),
                    ),
            )
        val all = sources(root)
        assertContains(all, "var nameText: String = \"Ada\"")
        assertContains(all, "var notificationsOn: Bool = true")
        assertContains(all, "var volumeValue: Double = 40")
        assertContains(all, "TextField(\"Name\", text: \$model.nameText)")
        assertContains(all, "Toggle(isOn: \$model.notificationsOn)")
        assertContains(all, "Slider(value: \$model.volumeValue, in: 0...100)")
    }

    /** Shared bindings share one model property. */
    @Test
    fun sharedBindingField() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("a"),
                            "TextField",
                            listOf(
                                MtProp("label", MtValue.Text("Email")),
                                MtProp("value", MtValue.Binding("user.email")),
                            ),
                        ),
                        MtNode(
                            MtId("b"),
                            "Text",
                            listOf(MtProp("text", MtValue.Binding("user.email"))),
                        ),
                    ),
            )
        val all = sources(root)
        assertEquals(1, all.split("var userEmail").size - 1)
        assertContains(all, "Text(model.userEmail)")
    }

    /** Theme palette carries light and dark token values. */
    @Test
    fun themePaletteGolden() {
        val theme =
            MtTheme(
                "brand",
                tokens =
                    mapOf(
                        "color-primary" to MtValue.Color(0xFF00696DL),
                        "dark-color-primary" to MtValue.Color(0xFF4FD8E8L),
                        "spacing-md" to MtValue.Number(20.0),
                    ),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Themed",
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtNode(MtId("r"), "Text", listOf(MtProp("text", MtValue.Text("Hi")))),
                            route = "home",
                        ),
                    ),
                theme = theme,
            )
        val themeFile =
            SwiftUiBackend()
                .generate(document)
                .files
                .first { it.path == "Theme.swift" }
                .content
        assertContains(themeFile, "struct ThemePalette")
        assertContains(themeFile, "var primary: Color")
        assertContains(themeFile, "static let light = ThemePalette")
        assertContains(themeFile, "static let dark = ThemePalette")
        assertContains(themeFile, "primary: Color(red: 0, green: 0.4118, blue: 0.4275, opacity: 1)")
        assertContains(themeFile, "static let spacingMd: CGFloat = 20")
        assertContains(themeFile, "var mtTheme: ThemePalette")
    }

    /** Token references read the environment palette. */
    @Test
    fun tokenReference() {
        val root =
            MtNode(
                MtId("box"),
                "Box",
                listOf(MtProp("background", MtValue.TokenRef("color-primary"))),
                listOf(MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))),
            )
        assertContains(sources(root), "background(theme.primary)")
    }

    /** Components become structs with typed parameters and previews. */
    @Test
    fun componentStruct() {
        val component =
            MtComponent(
                id = MtId("card"),
                name = "ProfileCard",
                root =
                    MtNode(
                        MtId("root"),
                        "Column",
                        children =
                            listOf(
                                MtNode(
                                    MtId("title"),
                                    "Text",
                                    listOf(MtProp("text", MtValue.Binding("title"))),
                                ),
                                MtNode(
                                    MtId("toggle"),
                                    "Switch",
                                    listOf(
                                        MtProp("label", MtValue.Text("Follow")),
                                        MtProp("checked", MtValue.Binding("following")),
                                    ),
                                ),
                            ),
                    ),
                params =
                    listOf(
                        MtParam("title", "String", required = true),
                        MtParam("following", "Bool", default = MtValue.Bool(false)),
                        MtParam("rating", "Double", default = MtValue.Number(4.5)),
                    ),
            )
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "Components",
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtNode(
                                MtId("inst"),
                                "ComponentInstance",
                                listOf(
                                    MtProp("component", MtValue.Text("ProfileCard")),
                                    MtProp("title", MtValue.Text("Ada")),
                                    MtProp("following", MtValue.Binding("user.following")),
                                ),
                            ),
                            route = "home",
                        ),
                    ),
                components = listOf(component),
            )
        val result = SwiftUiBackend().generate(document)
        val components = result.files.first { it.path == "Components.swift" }.content
        assertContains(components, "struct ProfileCard: View")
        assertContains(components, "let title: String")
        assertContains(components, "@Binding var following: Bool")
        assertContains(components, "var rating: Double = 4.5")
        assertContains(components, "Text(title)")
        assertContains(components, "Toggle(isOn: \$following)")
        val view = result.files.first { it.path == "HomeView.swift" }.content
        assertContains(view, "ProfileCard(title: \"Ada\", following: model.userFollowing)")
    }

    /** Text styles map to Dynamic Type fonts. */
    @Test
    fun dynamicTypeFonts() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("h"),
                            "Text",
                            listOf(
                                MtProp("text", MtValue.Text("Headline")),
                                MtProp("style", MtValue.Text("headline")),
                            ),
                        ),
                        MtNode(
                            MtId("c"),
                            "Text",
                            listOf(
                                MtProp("text", MtValue.Text("Caption")),
                                MtProp("style", MtValue.Text("caption")),
                            ),
                        ),
                    ),
            )
        val all = sources(root)
        assertContains(all, ".font(.title)")
        assertContains(all, ".font(.caption)")
    }

    /** Accessibility labels, hints and traits are emitted. */
    @Test
    fun accessibilityModifiers() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("icon"),
                            "Icon",
                            listOf(
                                MtProp("icon", MtValue.Text("heart")),
                                MtProp("contentDescription", MtValue.Text("Favourite")),
                            ),
                        ),
                        MtNode(
                            MtId("btn"),
                            "Button",
                            listOf(
                                MtProp("text", MtValue.Text("Save")),
                                MtProp("onClick", MtValue.Text("save")),
                                MtProp("accessibilityHint", MtValue.Text("Saves your changes")),
                                MtProp("testTag", MtValue.Text("save-button")),
                            ),
                        ),
                    ),
            )
        val all = sources(root)
        assertContains(all, "accessibilityLabel(\"Favourite\")")
        assertContains(all, "accessibilityHint(\"Saves your changes\")")
        assertContains(all, "accessibilityIdentifier(\"save-button\")")
    }

    /** Tabs create selection state and badge modifiers. */
    @Test
    fun tabsStateAndBadge() {
        val root =
            MtNode(
                MtId("tabs"),
                "Tabs",
                listOf(MtProp("selectedIndex", MtValue.Number(1.0))),
                listOf(
                    MtNode(
                        MtId("t1"),
                        "Box",
                        listOf(
                            MtProp("label", MtValue.Text("Home")),
                            MtProp("icon", MtValue.Text("home")),
                            MtProp("badge", MtValue.Number(2.0)),
                        ),
                        listOf(MtNode(MtId("x"), "Text", listOf(MtProp("text", MtValue.Text("Home panel"))))),
                    ),
                    MtNode(
                        MtId("t2"),
                        "Box",
                        listOf(
                            MtProp("label", MtValue.Text("Settings")),
                            MtProp("icon", MtValue.Text("settings")),
                        ),
                        listOf(MtNode(MtId("y"), "Text", listOf(MtProp("text", MtValue.Text("Settings panel"))))),
                    ),
                ),
            )
        val all = sources(root)
        assertContains(all, "TabView(selection: \$model.")
        assertContains(all, ".badge(2)")
        assertContains(all, "Label(\"Home\", systemImage: \"house\")")
        assertContains(all, "var ")
        assertContains(all, ": Int = 1")
    }

    /** Dialog presents as a sheet with detents and close action. */
    @Test
    fun dialogSheet() {
        val root =
            MtNode(
                MtId("dlg"),
                "Dialog",
                listOf(
                    MtProp("title", MtValue.Text("Confirm")),
                    MtProp("text", MtValue.Text("Are you sure?")),
                    MtProp("triggerLabel", MtValue.Text("Open")),
                    MtProp("detent", MtValue.Text("medium")),
                ),
            )
        val all = sources(root)
        assertContains(all, "sheet(isPresented: \$model.")
        assertContains(all, ".presentationDetents([.medium])")
        assertContains(all, ".navigationTitle(\"Confirm\")")
        assertContains(all, "Button(\"Open\")")
    }

    /** Conditional and repeat use model state. */
    @Test
    fun conditionalAndRepeat() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("cond"),
                            "Conditional",
                            listOf(MtProp("condition", MtValue.Binding("user.isAdmin"))),
                            listOf(
                                MtNode(MtId("a"), "Text", listOf(MtProp("text", MtValue.Text("Admin")))),
                                MtNode(
                                    MtId("b"),
                                    "Text",
                                    listOf(MtProp("text", MtValue.Text("Guest"))),
                                    slot = "else",
                                ),
                            ),
                        ),
                        MtNode(
                            MtId("rep"),
                            "Repeat",
                            listOf(
                                MtProp("items", MtValue.Binding("products")),
                                MtProp("itemVar", MtValue.Text("product")),
                            ),
                            listOf(
                                MtNode(
                                    MtId("row"),
                                    "Text",
                                    listOf(MtProp("text", MtValue.Binding("product"))),
                                ),
                            ),
                        ),
                    ),
            )
        val all = sources(root)
        assertContains(all, "if model.userIsAdmin")
        assertContains(all, "else {")
        assertContains(all, "ForEach(model.products, id: \\.self)")
        assertContains(all, "product in")
        assertContains(all, "Text(product)")
        assertContains(all, "var products: [String] = []")
    }

    /** Secure fields and keyboard types are configured. */
    @Test
    fun secureFieldAndKeyboard() {
        val root =
            MtNode(
                MtId("col"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("pw"),
                            "TextField",
                            listOf(
                                MtProp("label", MtValue.Text("Password")),
                                MtProp("inputType", MtValue.Text("password")),
                            ),
                        ),
                        MtNode(
                            MtId("mail"),
                            "TextField",
                            listOf(
                                MtProp("label", MtValue.Text("Email")),
                                MtProp("inputType", MtValue.Text("email")),
                            ),
                        ),
                    ),
            )
        val all = sources(root)
        assertContains(all, "SecureField(")
        assertContains(all, ".keyboardType(.emailAddress)")
        assertContains(all, ".textContentType(.emailAddress)")
        assertContains(all, ".textContentType(.password)")
    }

    /** Names convert to Swift conventions and escape keywords. */
    @Test
    fun nameConversion() {
        assertEquals("HomeScreen", SwiftNames.pascal("home screen"))
        assertEquals("homeScreen", SwiftNames.camel("HomeScreen"))
        assertEquals("HomeView", SwiftNames.screenViewName("Home"))
        assertEquals("HomeView", SwiftNames.screenViewName("Home View"))
        assertEquals("`class`", SwiftNames.identifier("class"))
        assertEquals("userEmail", SwiftNames.camel("user.email"))
        assertFalse(SwiftNames.pascal("123 go").first().isDigit())
    }

    /** String literals escape quotes, backslashes and newlines. */
    @Test
    fun stringLiteralEscaping() {
        assertEquals("\"a\\\"b\"", SwiftNames.stringLiteral("a\"b"))
        assertEquals("\"a\\\\b\"", SwiftNames.stringLiteral("a\\b"))
        assertEquals("\"a\\nb\"", SwiftNames.stringLiteral("a\nb"))
    }

    /** SF Symbol mapping covers aliases and dotted names. */
    @Test
    fun symbolMapping() {
        assertEquals("house", SwiftSymbols.resolve("home"))
        assertEquals("plus", SwiftSymbols.resolve("add"))
        assertEquals("chevron.left", SwiftSymbols.resolve("chevron-left"))
        assertEquals("person.crop.circle", SwiftSymbols.resolve("person.crop.circle"))
        assertEquals(null, SwiftSymbols.resolve("definitely-not-an-icon"))
        assertTrue(SwiftSymbols.names().size >= 100)
    }
}
