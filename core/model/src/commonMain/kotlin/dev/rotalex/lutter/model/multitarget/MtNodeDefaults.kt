package dev.rotalex.lutter.model.multitarget

/**
 * Default node factory used by palettes and drag and drop.
 * Every default node validates cleanly on its own.
 */
public object MtNodeDefaults {
    /**
     * Creates a default node of the given kind.
     */
    public fun create(
        kind: String,
        id: String,
    ): MtNode {
        val props = defaultProps(kind)
        val children = defaultChildren(kind, id)
        return MtNode(MtId(id), kind, props, children)
    }

    /**
     * Default props for a kind, satisfying its required props.
     */
    public fun defaultProps(kind: String): List<MtProp> =
        when (kind) {
            "Column" -> {
                listOf(MtProp("gap", MtValue.Number(8.0)), MtProp("padding", MtValue.Number(16.0)))
            }

            "Row" -> {
                listOf(MtProp("gap", MtValue.Number(8.0)), MtProp("alignment", MtValue.Text("center")))
            }

            "Box" -> {
                listOf(MtProp("alignment", MtValue.Text("center")))
            }

            "Text" -> {
                listOf(MtProp("text", MtValue.Text("Text")), MtProp("fontSize", MtValue.Number(16.0)))
            }

            "Button" -> {
                listOf(MtProp("label", MtValue.Text("Button")), MtProp("onClick", MtValue.Text("emit:clicked")))
            }

            "Image" -> {
                listOf(
                    MtProp("src", MtValue.Text("image.png")),
                    MtProp("contentDescription", MtValue.Text("Image")),
                )
            }

            "Icon" -> {
                listOf(MtProp("icon", MtValue.Text("star")), MtProp("contentDescription", MtValue.Text("Star")))
            }

            "TextField" -> {
                listOf(
                    MtProp("label", MtValue.Text("Label")),
                    MtProp("placeholder", MtValue.Text("Type here")),
                )
            }

            "Switch" -> {
                listOf(MtProp("checked", MtValue.Bool(false)), MtProp("label", MtValue.Text("Switch")))
            }

            "Checkbox" -> {
                listOf(MtProp("checked", MtValue.Bool(false)), MtProp("label", MtValue.Text("Checkbox")))
            }

            "Slider" -> {
                listOf(
                    MtProp("value", MtValue.Number(50.0)),
                    MtProp("min", MtValue.Number(0.0)),
                    MtProp("max", MtValue.Number(100.0)),
                    MtProp("label", MtValue.Text("Slider")),
                )
            }

            "Card" -> {
                listOf(
                    MtProp("padding", MtValue.Number(16.0)),
                    MtProp("cornerRadius", MtValue.Number(12.0)),
                    MtProp("elevation", MtValue.Number(2.0)),
                )
            }

            "List" -> {
                listOf(MtProp("gap", MtValue.Number(8.0)))
            }

            "ListItem" -> {
                listOf(MtProp("label", MtValue.Text("Item")), MtProp("subtitle", MtValue.Text("Details")))
            }

            "TopBar" -> {
                listOf(MtProp("label", MtValue.Text("Title")))
            }

            "BottomBar" -> {
                emptyList()
            }

            "Tabs" -> {
                listOf(MtProp("value", MtValue.Number(0.0)))
            }

            "Chip" -> {
                listOf(MtProp("label", MtValue.Text("Chip")))
            }

            "Fab" -> {
                listOf(MtProp("icon", MtValue.Text("add")), MtProp("contentDescription", MtValue.Text("Add")))
            }

            "Dialog" -> {
                listOf(MtProp("label", MtValue.Text("Dialog")), MtProp("text", MtValue.Text("Message")))
            }

            "Spacer" -> {
                listOf(MtProp("height", MtValue.Number(16.0)))
            }

            "Divider" -> {
                emptyList()
            }

            "Progress" -> {
                listOf(
                    MtProp("value", MtValue.Number(0.5)),
                    MtProp("min", MtValue.Number(0.0)),
                    MtProp("max", MtValue.Number(1.0)),
                    MtProp("label", MtValue.Text("Progress")),
                )
            }

            "Avatar" -> {
                listOf(MtProp("label", MtValue.Text("User")))
            }

            "Badge" -> {
                listOf(MtProp("text", MtValue.Text("1")))
            }

            "Scaffold" -> {
                emptyList()
            }

            "Scroll" -> {
                listOf(MtProp("orientation", MtValue.Text("vertical")))
            }

            "Grid" -> {
                listOf(MtProp("columns", MtValue.Number(2.0)), MtProp("gap", MtValue.Number(8.0)))
            }

            "ComponentInstance" -> {
                listOf(MtProp("component", MtValue.Text("Component")))
            }

            "Conditional" -> {
                listOf(MtProp("condition", MtValue.Text("ready")))
            }

            "Repeat" -> {
                listOf(MtProp("items", MtValue.Text("items")))
            }

            else -> {
                emptyList()
            }
        }

    /**
     * Starter children for container kinds.
     */
    public fun defaultChildren(
        kind: String,
        id: String,
    ): List<MtNode> =
        when (kind) {
            "Column" -> listOf(MtBuilders.text(id + "-text", "Text"))
            "Row" -> listOf(MtBuilders.text(id + "-text", "Text"))
            "Box" -> listOf(MtBuilders.text(id + "-text", "Text"))
            "Card" -> listOf(MtBuilders.text(id + "-text", "Card content"))
            "List" -> listOf(MtBuilders.listItem(id + "-item", label = "Item"))
            "Scaffold" -> listOf(MtBuilders.column(id + "-content", slot = "content"))
            "Scroll" -> listOf(MtBuilders.column(id + "-content"))
            "Conditional" -> listOf(MtBuilders.text(id + "-then", "Yes", slot = "then"))
            "Repeat" -> listOf(MtBuilders.text(id + "-item", "Item", slot = "item"))
            "Dialog" -> listOf(MtBuilders.button(id + "-ok", "OK", onClick = "close:dialog", slot = "actions"))
            "BottomBar" -> listOf(MtBuilders.button(id + "-home", "Home", onClick = "navigate:/", variant = "text"))
            "Tabs" -> listOf(MtBuilders.chip(id + "-tab", "Tab"))
            "Grid" -> listOf(MtBuilders.card(id + "-cell", padding = 12.0))
            else -> emptyList()
        }

    /**
     * Palette entries grouped by category, in catalog order.
     */
    public fun palette(): Map<MtKindCategory, List<MtKindSpec>> =
        MtKindCategory.entries
            .associateWith { MtKindCatalog.byCategory(it) }
            .filterValues { it.isNotEmpty() }

    /**
     * True when the default node of a kind passes tree validation.
     */
    public fun defaultValidates(kind: String): Boolean =
        MtValidator.validateTree(create(kind, "default-" + MtId.slug(kind).value)).isValid
}
