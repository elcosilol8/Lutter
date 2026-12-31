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

/** Shared node factory for the per-kind SwiftUI tests. */
object SwiftKindFixtures {
    /** Node of the given kind with representative props and children. */
    fun node(kind: String): MtNode {
        val text = MtNode(MtId("label"), "Text", listOf(MtProp("text", MtValue.Text("Hello"))))
        val props =
            when (kind) {
                "Text" -> {
                    listOf(MtProp("text", MtValue.Text("Hello")))
                }

                "Button" -> {
                    listOf(
                        MtProp("text", MtValue.Text("Save")),
                        MtProp("onClick", MtValue.Text("save")),
                    )
                }

                "Image" -> {
                    listOf(
                        MtProp("src", MtValue.Text("https:example.com/a.png")),
                        MtProp("alt", MtValue.Text("A picture")),
                    )
                }

                "Icon" -> {
                    listOf(
                        MtProp("icon", MtValue.Text("home")),
                        MtProp("contentDescription", MtValue.Text("Home")),
                    )
                }

                "TextField" -> {
                    listOf(
                        MtProp("label", MtValue.Text("Email")),
                        MtProp("placeholder", MtValue.Text("you@example.com")),
                        MtProp("inputType", MtValue.Text("email")),
                    )
                }

                "Switch", "Checkbox" -> {
                    listOf(
                        MtProp("label", MtValue.Text("Notifications")),
                        MtProp("checked", MtValue.Bool(true)),
                    )
                }

                "Slider" -> {
                    listOf(
                        MtProp("label", MtValue.Text("Volume")),
                        MtProp("value", MtValue.Number(40.0)),
                        MtProp("min", MtValue.Number(0.0)),
                        MtProp("max", MtValue.Number(100.0)),
                    )
                }

                "ListItem" -> {
                    listOf(
                        MtProp("text", MtValue.Text("Row title")),
                        MtProp("supportingText", MtValue.Text("Row detail")),
                        MtProp("route", MtValue.Text("home")),
                    )
                }

                "TopBar" -> {
                    listOf(MtProp("title", MtValue.Text("Home")))
                }

                "Chip" -> {
                    listOf(
                        MtProp("label", MtValue.Text("Filter")),
                        MtProp("selected", MtValue.Bool(true)),
                        MtProp("onClick", MtValue.Text("toggleFilter")),
                    )
                }

                "Fab" -> {
                    listOf(
                        MtProp("icon", MtValue.Text("plus")),
                        MtProp("label", MtValue.Text("Create")),
                        MtProp("onClick", MtValue.Text("create")),
                    )
                }

                "Dialog" -> {
                    listOf(
                        MtProp("title", MtValue.Text("Confirm")),
                        MtProp("text", MtValue.Text("Are you sure?")),
                        MtProp("triggerLabel", MtValue.Text("Open")),
                    )
                }

                "Progress" -> {
                    listOf(
                        MtProp("value", MtValue.Number(0.5)),
                        MtProp("label", MtValue.Text("Loading")),
                    )
                }

                "Avatar" -> {
                    listOf(MtProp("label", MtValue.Text("Ada Lovelace")))
                }

                "Badge" -> {
                    listOf(MtProp("value", MtValue.Number(3.0)))
                }

                "Grid" -> {
                    listOf(MtProp("columns", MtValue.Number(2.0)))
                }

                "ComponentInstance" -> {
                    listOf(
                        MtProp("component", MtValue.Text("GreetingCard")),
                        MtProp("title", MtValue.Text("Hello")),
                    )
                }

                "Conditional" -> {
                    listOf(
                        MtProp("condition", MtValue.Binding("user.isAdmin")),
                    )
                }

                "Repeat" -> {
                    listOf(
                        MtProp("items", MtValue.Binding("items")),
                        MtProp("itemVar", MtValue.Text("item")),
                    )
                }

                "Column", "Row" -> {
                    listOf(MtProp("gap", MtValue.Number(8.0)))
                }

                else -> {
                    emptyList()
                }
            }
        val children =
            when (kind) {
                "Column", "Row", "Box", "Card", "Scroll", "Grid", "Conditional", "Repeat" -> {
                    listOf(text)
                }

                "List" -> {
                    listOf(node("ListItem"))
                }

                "Tabs" -> {
                    listOf(
                        MtNode(
                            MtId("tab-home"),
                            "Box",
                            listOf(
                                MtProp("label", MtValue.Text("Home")),
                                MtProp("icon", MtValue.Text("home")),
                            ),
                            listOf(text),
                        ),
                        MtNode(
                            MtId("tab-settings"),
                            "Box",
                            listOf(
                                MtProp("label", MtValue.Text("Settings")),
                                MtProp("icon", MtValue.Text("settings")),
                            ),
                            listOf(text),
                        ),
                    )
                }

                "BottomBar" -> {
                    listOf(
                        MtNode(
                            MtId("nav-home"),
                            "Button",
                            listOf(
                                MtProp("label", MtValue.Text("Home")),
                                MtProp("icon", MtValue.Text("home")),
                                MtProp("route", MtValue.Text("home")),
                            ),
                        ),
                    )
                }

                "Scaffold" -> {
                    listOf(
                        MtNode(MtId("bar"), "TopBar", listOf(MtProp("title", MtValue.Text("Home"))), slot = "topBar"),
                        text.copy(slot = "content"),
                        MtNode(MtId("bottom"), "BottomBar", slot = "bottomBar"),
                        MtNode(
                            MtId("fab"),
                            "Fab",
                            listOf(MtProp("icon", MtValue.Text("plus")), MtProp("onClick", MtValue.Text("create"))),
                            slot = "fab",
                        ),
                    )
                }

                "Dialog" -> {
                    listOf(
                        MtNode(
                            MtId("confirm"),
                            "Button",
                            listOf(
                                MtProp("text", MtValue.Text("Confirm")),
                                MtProp("onClick", MtValue.Text("confirm")),
                            ),
                            slot = "actions",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        return MtNode(MtId("node-" + kind.lowercase()), kind, props, children)
    }

    /** Document wrapping one node in a home screen with a greeting component. */
    fun document(kind: String): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Kinds",
            screens = listOf(MtScreen(MtId("home"), "Home", node(kind), route = "home")),
            theme = MtTheme("default"),
            components =
                listOf(
                    MtComponent(
                        id = MtId("greeting"),
                        name = "GreetingCard",
                        root =
                            MtNode(
                                MtId("greeting-root"),
                                "Card",
                                children =
                                    listOf(
                                        MtNode(
                                            MtId("greeting-title"),
                                            "Text",
                                            listOf(MtProp("text", MtValue.Binding("title"))),
                                        ),
                                    ),
                            ),
                        params = listOf(MtParam("title", "String", required = true)),
                    ),
                ),
        )

    /** All generated Swift sources concatenated for a kind. */
    fun sources(kind: String): String {
        val result = SwiftUiBackend().generate(document(kind))
        return result.files.joinToString("\n") { it.content }
    }

    /** Generated home view source for a kind. */
    fun homeView(kind: String): String {
        val result = SwiftUiBackend().generate(document(kind))
        return result.files.first { it.path == "HomeView.swift" }.content
    }
}

/** One rendering test per node kind for the SwiftUI backend. */
class SwiftKindsTest {
    /** Column renders its SwiftUI marker. */
    @Test
    fun columnRenders() {
        val sources = SwiftKindFixtures.sources("Column")
        assertContains(sources, "VStack")
    }

    /** Row renders its SwiftUI marker. */
    @Test
    fun rowRenders() {
        val sources = SwiftKindFixtures.sources("Row")
        assertContains(sources, "HStack")
    }

    /** Box renders its SwiftUI marker. */
    @Test
    fun boxRenders() {
        val sources = SwiftKindFixtures.sources("Box")
        assertContains(sources, "ZStack")
    }

    /** Text renders its SwiftUI marker. */
    @Test
    fun textRenders() {
        val sources = SwiftKindFixtures.sources("Text")
        assertContains(sources, "Text(\"Hello\")")
    }

    /** Button renders its SwiftUI marker. */
    @Test
    fun buttonRenders() {
        val sources = SwiftKindFixtures.sources("Button")
        assertContains(sources, "model.save()")
    }

    /** Image renders its SwiftUI marker. */
    @Test
    fun imageRenders() {
        val sources = SwiftKindFixtures.sources("Image")
        assertContains(sources, "AsyncImage")
    }

    /** Icon renders its SwiftUI marker. */
    @Test
    fun iconRenders() {
        val sources = SwiftKindFixtures.sources("Icon")
        assertContains(sources, "Image(systemName: \"house\")")
    }

    /** TextField renders its SwiftUI marker. */
    @Test
    fun textFieldRenders() {
        val sources = SwiftKindFixtures.sources("TextField")
        assertContains(sources, "TextField(")
    }

    /** Switch renders its SwiftUI marker. */
    @Test
    fun switchRenders() {
        val sources = SwiftKindFixtures.sources("Switch")
        assertContains(sources, "Toggle(isOn:")
    }

    /** Checkbox renders its SwiftUI marker. */
    @Test
    fun checkboxRenders() {
        val sources = SwiftKindFixtures.sources("Checkbox")
        assertContains(sources, "checkmark.square.fill")
    }

    /** Slider renders its SwiftUI marker. */
    @Test
    fun sliderRenders() {
        val sources = SwiftKindFixtures.sources("Slider")
        assertContains(sources, "Slider(value:")
    }

    /** Card renders its SwiftUI marker. */
    @Test
    fun cardRenders() {
        val sources = SwiftKindFixtures.sources("Card")
        assertContains(sources, "VStack(alignment: .leading)")
    }

    /** List renders its SwiftUI marker. */
    @Test
    fun listRenders() {
        val sources = SwiftKindFixtures.sources("List")
        assertContains(sources, "List {")
    }

    /** ListItem renders its SwiftUI marker. */
    @Test
    fun listItemRenders() {
        val sources = SwiftKindFixtures.sources("ListItem")
        assertContains(sources, "HStack(spacing: Theme.spacingMd)")
    }

    /** TopBar renders its SwiftUI marker. */
    @Test
    fun topBarRenders() {
        val sources = SwiftKindFixtures.sources("TopBar")
        assertContains(sources, "HStack(spacing: Theme.spacingMd)")
    }

    /** BottomBar renders its SwiftUI marker. */
    @Test
    fun bottomBarRenders() {
        val sources = SwiftKindFixtures.sources("BottomBar")
        assertContains(sources, "HStack(spacing: 0)")
    }

    /** Tabs renders its SwiftUI marker. */
    @Test
    fun tabsRenders() {
        val sources = SwiftKindFixtures.sources("Tabs")
        assertContains(sources, "TabView(selection:")
    }

    /** Chip renders its SwiftUI marker. */
    @Test
    fun chipRenders() {
        val sources = SwiftKindFixtures.sources("Chip")
        assertContains(sources, "Capsule()")
    }

    /** Fab renders its SwiftUI marker. */
    @Test
    fun fabRenders() {
        val sources = SwiftKindFixtures.sources("Fab")
        assertContains(sources, "Theme.fabSize")
    }

    /** Dialog renders its SwiftUI marker. */
    @Test
    fun dialogRenders() {
        val sources = SwiftKindFixtures.sources("Dialog")
        assertContains(sources, "sheet(isPresented:")
    }

    /** Spacer renders its SwiftUI marker. */
    @Test
    fun spacerRenders() {
        val sources = SwiftKindFixtures.sources("Spacer")
        assertContains(sources, "Spacer()")
    }

    /** Divider renders its SwiftUI marker. */
    @Test
    fun dividerRenders() {
        val sources = SwiftKindFixtures.sources("Divider")
        assertContains(sources, "Divider()")
    }

    /** Progress renders its SwiftUI marker. */
    @Test
    fun progressRenders() {
        val sources = SwiftKindFixtures.sources("Progress")
        assertContains(sources, "ProgressView(value:")
    }

    /** Avatar renders its SwiftUI marker. */
    @Test
    fun avatarRenders() {
        val sources = SwiftKindFixtures.sources("Avatar")
        assertContains(sources, "clipShape(Circle())")
    }

    /** Badge renders its SwiftUI marker. */
    @Test
    fun badgeRenders() {
        val sources = SwiftKindFixtures.sources("Badge")
        assertContains(sources, "Capsule()")
    }

    /** Scaffold renders its SwiftUI marker. */
    @Test
    fun scaffoldRenders() {
        val sources = SwiftKindFixtures.sources("Scaffold")
        assertContains(sources, "safeAreaInset")
    }

    /** Scroll renders its SwiftUI marker. */
    @Test
    fun scrollRenders() {
        val sources = SwiftKindFixtures.sources("Scroll")
        assertContains(sources, "ScrollView(.vertical")
    }

    /** Grid renders its SwiftUI marker. */
    @Test
    fun gridRenders() {
        val sources = SwiftKindFixtures.sources("Grid")
        assertContains(sources, "LazyVGrid")
    }

    /** ComponentInstance renders its SwiftUI marker. */
    @Test
    fun componentInstanceRenders() {
        val sources = SwiftKindFixtures.sources("ComponentInstance")
        assertContains(sources, "GreetingCard(title:")
    }

    /** Conditional renders its SwiftUI marker. */
    @Test
    fun conditionalRenders() {
        val sources = SwiftKindFixtures.sources("Conditional")
        assertContains(sources, "if model.userIsAdmin")
    }

    /** Repeat renders its SwiftUI marker. */
    @Test
    fun repeatRenders() {
        val sources = SwiftKindFixtures.sources("Repeat")
        assertContains(sources, "ForEach(model.items")
    }
}
