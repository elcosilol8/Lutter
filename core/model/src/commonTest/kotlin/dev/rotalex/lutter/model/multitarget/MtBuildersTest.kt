package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MtBuildersTest {
    @Test
    fun builderColumn() {
        val node = MtBuilders.column("n", gap = 8.0)
        assertEquals("Column", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderRow() {
        val node = MtBuilders.row("n", gap = 8.0)
        assertEquals("Row", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderBox() {
        val node = MtBuilders.box("n", padding = 8.0)
        assertEquals("Box", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderText() {
        val node = MtBuilders.text("n", "Hello")
        assertEquals("Text", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderButton() {
        val node = MtBuilders.button("n", "Save", onClick = "submit")
        assertEquals("Button", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderImage() {
        val node = MtBuilders.image("n", "a.png", contentDescription = "A")
        assertEquals("Image", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderIcon() {
        val node = MtBuilders.icon("n", "add")
        assertEquals("Icon", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderTextField() {
        val node = MtBuilders.textField("n", label = "Name")
        assertEquals("TextField", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderSwitch() {
        val node = MtBuilders.switch("n", checked = MtValue.Bool(true))
        assertEquals("Switch", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderCheckbox() {
        val node = MtBuilders.checkbox("n", checked = MtValue.Bool(false))
        assertEquals("Checkbox", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderSlider() {
        val node = MtBuilders.slider("n", value = MtValue.Number(5.0), min = 0.0, max = 10.0)
        assertEquals("Slider", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderCard() {
        val node = MtBuilders.card("n", padding = 16.0)
        assertEquals("Card", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderList() {
        val node = MtBuilders.list("n")
        assertEquals("List", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderListItem() {
        val node = MtBuilders.listItem("n", label = "Row")
        assertEquals("ListItem", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderTopBar() {
        val node = MtBuilders.topBar("n", "Title")
        assertEquals("TopBar", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderBottomBar() {
        val node = MtBuilders.bottomBar("n")
        assertEquals("BottomBar", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderTabs() {
        val node = MtBuilders.tabs("n")
        assertEquals("Tabs", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderChip() {
        val node = MtBuilders.chip("n", "Chip")
        assertEquals("Chip", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderFab() {
        val node = MtBuilders.fab("n", icon = "add", contentDescription = "Add")
        assertEquals("Fab", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderDialog() {
        val node = MtBuilders.dialog("n", label = "Confirm")
        assertEquals("Dialog", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderSpacer() {
        val node = MtBuilders.spacer("n", height = 16.0)
        assertEquals("Spacer", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderDivider() {
        val node = MtBuilders.divider("n")
        assertEquals("Divider", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderProgress() {
        val node = MtBuilders.progress("n", value = MtValue.Number(0.5))
        assertEquals("Progress", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderAvatar() {
        val node = MtBuilders.avatar("n", label = "Ana")
        assertEquals("Avatar", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderBadge() {
        val node = MtBuilders.badge("n", "3")
        assertEquals("Badge", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderScaffold() {
        val node = MtBuilders.scaffold("n")
        assertEquals("Scaffold", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderScroll() {
        val node = MtBuilders.scroll("n", children = listOf(MtBuilders.text("c", "x")))
        assertEquals("Scroll", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderGrid() {
        val node = MtBuilders.grid("n", columns = 3.0)
        assertEquals("Grid", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderComponentInstance() {
        val node = MtBuilders.componentInstance("n", component = "Card")
        assertEquals("ComponentInstance", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderConditional() {
        val node = MtBuilders.conditional("n", condition = "ready")
        assertEquals("Conditional", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderRepeat() {
        val node = MtBuilders.repeat("n", items = "items")
        assertEquals("Repeat", node.kind)
        assertEquals("n", node.id.value)
        assertTrue(MtNodeKinds.isKnown(node.kind))
    }

    @Test
    fun builderExtraPropsAndSlot() {
        val node =
            MtBuilders.button(
                "save",
                "Save",
                extraProps = listOf(MtProp("testTag", MtValue.Text("save-button"))),
                slot = "actions",
            )
        assertEquals("save-button", node.textProp("testTag"))
        assertEquals("actions", node.slot)
        assertEquals("Save", node.textProp("label"))
    }

    @Test
    fun genericNodeAndPropsOf() {
        val node =
            MtBuilders.node(
                "x",
                "CustomKind",
                props =
                    MtBuilders.propsOf(
                        "a" to MtValue.Text("1"),
                        "b" to null,
                    ),
            )
        assertEquals(1, node.props.size)
        assertEquals("CustomKind", node.kind)
    }

    @Test
    fun documentBuilderUsesCurrentSchema() {
        val document = MtBuilders.document("doc", "Doc")
        assertEquals(MtSchema.CURRENT_VERSION, document.schemaVersion)
        val instance =
            MtBuilders.instance(
                "i",
                "StatBlock",
                mapOf("value" to MtValue.Text("3")),
            )
        assertEquals("StatBlock", instance.textProp("component"))
        assertEquals("3", instance.textProp("value"))
    }

    @Test
    fun nodeScopeDsl() {
        val root =
            mtNode("root", "Column") {
                number("gap", 12.0)
                child("title", "Text") {
                    text("text", "Hello")
                    token("color", "color.primary")
                }
                child("field", "TextField") {
                    text("label", "Email")
                    binding("value", "form.email")
                }
            }
        assertEquals(12.0, root.numberProp("gap"))
        assertEquals(2, root.children.size)
        assertEquals(MtValue.TokenRef("color.primary"), root.children[0].prop("color"))
        assertEquals(MtValue.Binding("form.email"), root.children[1].prop("value"))
    }

    @Test
    fun documentScopeDsl() {
        val document =
            mtDocument("app", "App") {
                theme(MtTokens.defaultLight())
                screen("home", "Home", "/") {
                    MtBuilders.text("t", "Hi")
                }
                resource("r", "string", "app_name", "App")
            }
        assertEquals(1, document.screens.size)
        assertEquals("/", document.screens[0].route)
        assertEquals(1, document.resources.size)
        assertTrue(document.theme.tokens.isNotEmpty())
    }

    @Test
    fun samplesAreWellFormed() {
        for ((name, document) in MtSamples.all()) {
            assertTrue(document.screens.isNotEmpty(), name)
            assertTrue(MtDocumentOps.allNodes(document).isNotEmpty(), name)
            assertTrue(MtDocumentOps.duplicateNodeIds(document).isEmpty(), name)
        }
        assertEquals(6, MtSamples.all().size)
    }
}
