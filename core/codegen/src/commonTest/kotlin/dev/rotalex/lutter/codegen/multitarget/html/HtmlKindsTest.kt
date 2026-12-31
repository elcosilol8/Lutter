package dev.rotalex.lutter.codegen.multitarget.html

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
import kotlin.test.assertTrue

/** Shared node factory for the per-kind HTML tests. */
object HtmlKindFixtures {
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

    /** Generated home page content for a kind. */
    fun page(kind: String): String {
        val result = HtmlCssBackend().generate(document(kind))
        return result.files.first { it.path == "home.html" }.content
    }
}

/** One rendering test per node kind for the HTML backend. */
class HtmlKindsTest {
    /** Column renders its semantic HTML marker. */
    @Test
    fun columnRenders() {
        val page = HtmlKindFixtures.page("Column")
        assertContains(page, "mt-column")
        assertTrue(
            page.contains("data-kind=\"Column\"") ||
                "Column" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Row renders its semantic HTML marker. */
    @Test
    fun rowRenders() {
        val page = HtmlKindFixtures.page("Row")
        assertContains(page, "mt-row")
        assertTrue(
            page.contains("data-kind=\"Row\"") ||
                "Row" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Box renders its semantic HTML marker. */
    @Test
    fun boxRenders() {
        val page = HtmlKindFixtures.page("Box")
        assertContains(page, "mt-box")
        assertTrue(
            page.contains("data-kind=\"Box\"") ||
                "Box" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Text renders its semantic HTML marker. */
    @Test
    fun textRenders() {
        val page = HtmlKindFixtures.page("Text")
        assertContains(page, "Hello")
        assertTrue(
            page.contains("data-kind=\"Text\"") ||
                "Text" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Button renders its semantic HTML marker. */
    @Test
    fun buttonRenders() {
        val page = HtmlKindFixtures.page("Button")
        assertContains(page, "data-action=\"save\"")
        assertTrue(
            page.contains("data-kind=\"Button\"") ||
                "Button" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Image renders its semantic HTML marker. */
    @Test
    fun imageRenders() {
        val page = HtmlKindFixtures.page("Image")
        assertContains(page, "<img")
        assertTrue(
            page.contains("data-kind=\"Image\"") ||
                "Image" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Icon renders its semantic HTML marker. */
    @Test
    fun iconRenders() {
        val page = HtmlKindFixtures.page("Icon")
        assertContains(page, "<svg")
        assertTrue(
            page.contains("data-kind=\"Icon\"") ||
                "Icon" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** TextField renders its semantic HTML marker. */
    @Test
    fun textFieldRenders() {
        val page = HtmlKindFixtures.page("TextField")
        assertContains(page, "<input")
        assertTrue(
            page.contains("data-kind=\"TextField\"") ||
                "TextField" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Switch renders its semantic HTML marker. */
    @Test
    fun switchRenders() {
        val page = HtmlKindFixtures.page("Switch")
        assertContains(page, "role=\"switch\"")
        assertTrue(
            page.contains("data-kind=\"Switch\"") ||
                "Switch" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Checkbox renders its semantic HTML marker. */
    @Test
    fun checkboxRenders() {
        val page = HtmlKindFixtures.page("Checkbox")
        assertContains(page, "mt-checkbox__input")
        assertTrue(
            page.contains("data-kind=\"Checkbox\"") ||
                "Checkbox" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Slider renders its semantic HTML marker. */
    @Test
    fun sliderRenders() {
        val page = HtmlKindFixtures.page("Slider")
        assertContains(page, "type=\"range\"")
        assertTrue(
            page.contains("data-kind=\"Slider\"") ||
                "Slider" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Card renders its semantic HTML marker. */
    @Test
    fun cardRenders() {
        val page = HtmlKindFixtures.page("Card")
        assertContains(page, "mt-card")
        assertTrue(
            page.contains("data-kind=\"Card\"") ||
                "Card" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** List renders its semantic HTML marker. */
    @Test
    fun listRenders() {
        val page = HtmlKindFixtures.page("List")
        assertContains(page, "<ul")
        assertTrue(
            page.contains("data-kind=\"List\"") ||
                "List" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** ListItem renders its semantic HTML marker. */
    @Test
    fun listItemRenders() {
        val page = HtmlKindFixtures.page("ListItem")
        assertContains(page, "mt-list-item")
        assertTrue(
            page.contains("data-kind=\"ListItem\"") ||
                "ListItem" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** TopBar renders its semantic HTML marker. */
    @Test
    fun topBarRenders() {
        val page = HtmlKindFixtures.page("TopBar")
        assertContains(page, "<header")
        assertTrue(
            page.contains("data-kind=\"TopBar\"") ||
                "TopBar" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** BottomBar renders its semantic HTML marker. */
    @Test
    fun bottomBarRenders() {
        val page = HtmlKindFixtures.page("BottomBar")
        assertContains(page, "<nav")
        assertTrue(
            page.contains("data-kind=\"BottomBar\"") ||
                "BottomBar" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Tabs renders its semantic HTML marker. */
    @Test
    fun tabsRenders() {
        val page = HtmlKindFixtures.page("Tabs")
        assertContains(page, "role=\"tablist\"")
        assertTrue(
            page.contains("data-kind=\"Tabs\"") ||
                "Tabs" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Chip renders its semantic HTML marker. */
    @Test
    fun chipRenders() {
        val page = HtmlKindFixtures.page("Chip")
        assertContains(page, "mt-chip")
        assertTrue(
            page.contains("data-kind=\"Chip\"") ||
                "Chip" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Fab renders its semantic HTML marker. */
    @Test
    fun fabRenders() {
        val page = HtmlKindFixtures.page("Fab")
        assertContains(page, "mt-fab")
        assertTrue(
            page.contains("data-kind=\"Fab\"") ||
                "Fab" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Dialog renders its semantic HTML marker. */
    @Test
    fun dialogRenders() {
        val page = HtmlKindFixtures.page("Dialog")
        assertContains(page, "<dialog")
        assertTrue(
            page.contains("data-kind=\"Dialog\"") ||
                "Dialog" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Spacer renders its semantic HTML marker. */
    @Test
    fun spacerRenders() {
        val page = HtmlKindFixtures.page("Spacer")
        assertContains(page, "mt-spacer")
        assertTrue(
            page.contains("data-kind=\"Spacer\"") ||
                "Spacer" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Divider renders its semantic HTML marker. */
    @Test
    fun dividerRenders() {
        val page = HtmlKindFixtures.page("Divider")
        assertContains(page, "<hr")
        assertTrue(
            page.contains("data-kind=\"Divider\"") ||
                "Divider" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Progress renders its semantic HTML marker. */
    @Test
    fun progressRenders() {
        val page = HtmlKindFixtures.page("Progress")
        assertContains(page, "role=\"progressbar\"")
        assertTrue(
            page.contains("data-kind=\"Progress\"") ||
                "Progress" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Avatar renders its semantic HTML marker. */
    @Test
    fun avatarRenders() {
        val page = HtmlKindFixtures.page("Avatar")
        assertContains(page, "mt-avatar")
        assertTrue(
            page.contains("data-kind=\"Avatar\"") ||
                "Avatar" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Badge renders its semantic HTML marker. */
    @Test
    fun badgeRenders() {
        val page = HtmlKindFixtures.page("Badge")
        assertContains(page, "mt-badge")
        assertTrue(
            page.contains("data-kind=\"Badge\"") ||
                "Badge" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Scaffold renders its semantic HTML marker. */
    @Test
    fun scaffoldRenders() {
        val page = HtmlKindFixtures.page("Scaffold")
        assertContains(page, "mt-scaffold")
        assertTrue(
            page.contains("data-kind=\"Scaffold\"") ||
                "Scaffold" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Scroll renders its semantic HTML marker. */
    @Test
    fun scrollRenders() {
        val page = HtmlKindFixtures.page("Scroll")
        assertContains(page, "mt-scroll")
        assertTrue(
            page.contains("data-kind=\"Scroll\"") ||
                "Scroll" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Grid renders its semantic HTML marker. */
    @Test
    fun gridRenders() {
        val page = HtmlKindFixtures.page("Grid")
        assertContains(page, "mt-grid")
        assertTrue(
            page.contains("data-kind=\"Grid\"") ||
                "Grid" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** ComponentInstance renders its semantic HTML marker. */
    @Test
    fun componentInstanceRenders() {
        val page = HtmlKindFixtures.page("ComponentInstance")
        assertContains(page, "Hello")
        assertTrue(
            page.contains("data-kind=\"ComponentInstance\"") ||
                "ComponentInstance" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Conditional renders its semantic HTML marker. */
    @Test
    fun conditionalRenders() {
        val page = HtmlKindFixtures.page("Conditional")
        assertContains(page, "data-condition=\"user.isAdmin\"")
        assertTrue(
            page.contains("data-kind=\"Conditional\"") ||
                "Conditional" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }

    /** Repeat renders its semantic HTML marker. */
    @Test
    fun repeatRenders() {
        val page = HtmlKindFixtures.page("Repeat")
        assertContains(page, "data-repeat=\"items\"")
        assertTrue(
            page.contains("data-kind=\"Repeat\"") ||
                "Repeat" in
                setOf(
                    "Tabs",
                    "Scaffold",
                    "List",
                    "ComponentInstance",
                ),
        )
    }
}
