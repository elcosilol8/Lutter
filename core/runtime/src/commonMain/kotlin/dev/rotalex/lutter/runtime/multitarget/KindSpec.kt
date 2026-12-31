package dev.rotalex.lutter.runtime.multitarget

/**
 * Static facts about every node kind the runtime understands:
 * category, intrinsic size, interactivity, accessibility role and
 * touch target floor. Layout, painting and accessibility all read
 * this table instead of hard-coding kind names in several places.
 */

/**
 * Facts about one node kind.
 */
public data class MtKindSpec(
    public val kind: String,
    public val category: String,
    public val intrinsicWidth: Double,
    public val intrinsicHeight: Double,
    public val interactive: Boolean,
    public val container: Boolean,
    public val role: String,
    public val labelProp: String,
    public val defaultFontSize: Double,
    public val minTouchTarget: Double,
) {
    /**
     * True for layout containers that arrange children.
     */
    public val isLayout: Boolean get() = category == "layout"

    /**
     * True for meta kinds removed during expansion.
     */
    public val isMeta: Boolean get() = category == "meta"
}

/**
 * Registry of known node kinds and their specs.
 */
public object MtKinds {
/**
     * Every known kind name, in contract order.
     */
    public val all: List<String> =
        listOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

/**
     * Spec per kind name.
     */
    public val specs: Map<String, MtKindSpec> =
        mapOf(
            "Column" to MtKindSpec("Column", "layout", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Row" to MtKindSpec("Row", "layout", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Box" to MtKindSpec("Box", "layout", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Text" to MtKindSpec("Text", "content", 0.0, 20.0, false, false, "text", "text", 16.0, 0.0),
            "Button" to MtKindSpec("Button", "input", 88.0, 40.0, true, true, "button", "text", 14.0, 48.0),
            "Image" to
                MtKindSpec("Image", "content", 120.0, 90.0, false, false, "image", "contentDescription", 0.0, 0.0),
            "Icon" to MtKindSpec("Icon", "content", 24.0, 24.0, false, false, "image", "contentDescription", 0.0, 0.0),
            "TextField" to MtKindSpec("TextField", "input", 200.0, 56.0, true, false, "textbox", "label", 16.0, 48.0),
            "Switch" to MtKindSpec("Switch", "input", 52.0, 32.0, true, false, "switch", "label", 0.0, 48.0),
            "Checkbox" to MtKindSpec("Checkbox", "input", 24.0, 24.0, true, false, "checkbox", "label", 0.0, 48.0),
            "Slider" to MtKindSpec("Slider", "input", 200.0, 40.0, true, false, "slider", "label", 0.0, 48.0),
            "Card" to MtKindSpec("Card", "container", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "List" to MtKindSpec("List", "container", 0.0, 0.0, false, true, "list", "", 0.0, 0.0),
            "ListItem" to MtKindSpec("ListItem", "input", 0.0, 56.0, true, true, "listitem", "text", 16.0, 48.0),
            "TopBar" to MtKindSpec("TopBar", "chrome", 0.0, 64.0, false, true, "toolbar", "text", 20.0, 0.0),
            "BottomBar" to MtKindSpec("BottomBar", "chrome", 0.0, 64.0, false, true, "tablist", "", 0.0, 0.0),
            "Tabs" to MtKindSpec("Tabs", "chrome", 0.0, 48.0, true, true, "tablist", "", 14.0, 48.0),
            "Chip" to MtKindSpec("Chip", "input", 64.0, 32.0, true, true, "button", "text", 14.0, 40.0),
            "Fab" to MtKindSpec("Fab", "input", 56.0, 56.0, true, true, "button", "contentDescription", 0.0, 56.0),
            "Dialog" to MtKindSpec("Dialog", "overlay", 320.0, 200.0, false, true, "dialog", "text", 16.0, 0.0),
            "Spacer" to MtKindSpec("Spacer", "layout", 8.0, 8.0, false, false, "none", "", 0.0, 0.0),
            "Divider" to MtKindSpec("Divider", "content", 0.0, 1.0, false, false, "separator", "", 0.0, 0.0),
            "Progress" to MtKindSpec("Progress", "content", 200.0, 4.0, false, false, "progressbar", "label", 0.0, 0.0),
            "Avatar" to
                MtKindSpec("Avatar", "content", 40.0, 40.0, false, false, "image", "contentDescription", 16.0, 0.0),
            "Badge" to MtKindSpec("Badge", "content", 18.0, 18.0, false, true, "status", "text", 11.0, 0.0),
            "Scaffold" to MtKindSpec("Scaffold", "chrome", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Scroll" to MtKindSpec("Scroll", "container", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Grid" to MtKindSpec("Grid", "layout", 0.0, 0.0, false, true, "grid", "", 0.0, 0.0),
            "ComponentInstance" to
                MtKindSpec(
                    "ComponentInstance",
                    "meta",
                    0.0,
                    0.0,
                    false,
                    true,
                    "group",
                    "",
                    0.0,
                    0.0,
                ),
            "Conditional" to MtKindSpec("Conditional", "meta", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
            "Repeat" to MtKindSpec("Repeat", "meta", 0.0, 0.0, false, true, "group", "", 0.0, 0.0),
        )

/**
     * Spec for [kind], or a permissive fallback for unknown kinds.
     */
    public fun spec(kind: String): MtKindSpec =
        specs[kind] ?: MtKindSpec(
            kind = kind,
            category = "unknown",
            intrinsicWidth = 0.0,
            intrinsicHeight = 0.0,
            interactive = false,
            container = true,
            role = "group",
            labelProp = "",
            defaultFontSize = 0.0,
            minTouchTarget = 0.0,
        )

/**
     * True when [kind] is one of the contract kinds.
     */
    public fun isKnown(kind: String): Boolean = kind in specs

/**
     * Kinds in one category, for editor palettes and checks.
     */
    public fun inCategory(category: String): List<String> =
        specs.values
            .filter {
                it.category == category
            }.map { it.kind }

/**
     * Kinds that accept pointer and keyboard activation.
     */
    public fun interactiveKinds(): List<String> = specs.values.filter { it.interactive }.map { it.kind }

/**
     * Kinds that may contain children.
     */
    public fun containerKinds(): List<String> = specs.values.filter { it.container }.map { it.kind }
}

/**
 * Facts about one common prop.
 */
public data class MtPropSpec(
    public val name: String,
    public val type: String,
    public val description: String,
)

/**
 * Registry of common props understood by the runtime.
 */
public object MtProps {
/**
     * Every common prop spec.
     */
    public val all: List<MtPropSpec> =
        listOf(
            MtPropSpec("text", "text", "Visible text content."),
            MtPropSpec("label", "text", "Label for inputs and controls."),
            MtPropSpec("placeholder", "text", "Hint shown while a field is empty."),
            MtPropSpec("color", "color", "Foreground color or token."),
            MtPropSpec("background", "color", "Background color or token."),
            MtPropSpec("fontSize", "number", "Text size in scaled units."),
            MtPropSpec("fontWeight", "number", "Font weight from 100 to 900."),
            MtPropSpec("padding", "number", "Inner padding on all sides."),
            MtPropSpec("margin", "number", "Outer margin on all sides."),
            MtPropSpec("gap", "number", "Space between children."),
            MtPropSpec("width", "number", "Fixed width."),
            MtPropSpec("height", "number", "Fixed height."),
            MtPropSpec("fillMaxWidth", "bool", "Stretch to the maximum offered width."),
            MtPropSpec("fillMaxHeight", "bool", "Stretch to the maximum offered height."),
            MtPropSpec("alignment", "text", "Child alignment inside the parent."),
            MtPropSpec("arrangement", "text", "Main-axis distribution of children."),
            MtPropSpec("cornerRadius", "number", "Corner radius for backgrounds and clips."),
            MtPropSpec("elevation", "number", "Shadow elevation level."),
            MtPropSpec("enabled", "bool", "Whether the node accepts interaction."),
            MtPropSpec("visible", "bool", "Whether the node is shown and takes space."),
            MtPropSpec("contentDescription", "text", "Accessibility label override."),
            MtPropSpec("onClick", "text", "Action name run on activation."),
            MtPropSpec("route", "text", "Navigation route for links and tabs."),
            MtPropSpec("src", "text", "Image or media source."),
            MtPropSpec("icon", "text", "Icon name."),
            MtPropSpec("checked", "bool", "Checked state for switch and checkbox."),
            MtPropSpec("value", "any", "Current value for slider, progress and fields."),
            MtPropSpec("min", "number", "Minimum value for ranged controls."),
            MtPropSpec("max", "number", "Maximum value for ranged controls."),
            MtPropSpec("weight", "number", "Flex weight inside a row or column."),
            MtPropSpec("columns", "number", "Column count for grids."),
            MtPropSpec("span", "number", "Grid column span."),
            MtPropSpec("opacity", "number", "Opacity from zero to one."),
            MtPropSpec("maxLines", "number", "Maximum text lines before ellipsis."),
            MtPropSpec("axis", "text", "Scroll or layout axis."),
            MtPropSpec("condition", "text", "Expression guarding a conditional node."),
            MtPropSpec("items", "any", "Collection a repeat node iterates."),
            MtPropSpec("component", "text", "Component name for an instance node."),
            MtPropSpec("selected", "bool", "Selected state for tabs and chips."),
            MtPropSpec("expanded", "bool", "Expanded state for disclosure nodes."),
            MtPropSpec("aspectRatio", "number", "Width to height ratio to preserve."),
            MtPropSpec("minWidth", "number", "Minimum width constraint."),
            MtPropSpec("maxWidth", "number", "Maximum width constraint."),
            MtPropSpec("minHeight", "number", "Minimum height constraint."),
            MtPropSpec("maxHeight", "number", "Maximum height constraint."),
            MtPropSpec("borderWidth", "number", "Border stroke width."),
            MtPropSpec("borderColor", "color", "Border color or token."),
            MtPropSpec("letterSpacing", "number", "Extra space between characters."),
            MtPropSpec("lineHeight", "number", "Text line height multiplier."),
            MtPropSpec("textAlign", "text", "Text line alignment."),
        )

/**
     * Prop names as a set.
     */
    public val names: Set<String> = all.map { it.name }.toSet()

/**
     * Spec for [name], or null for custom props.
     */
    public fun spec(name: String): MtPropSpec? = all.firstOrNull { it.name == name }

/**
     * True when [name] is a common prop.
     */
    public fun isCommon(name: String): Boolean = name in names

/**
     * True when changing [name] can alter layout, as opposed to
     *     paint-only props like color and opacity. Drives invalidation.
     */
    public fun affectsLayout(name: String): Boolean = name !in PAINT_ONLY

    private val PAINT_ONLY: Set<String> =
        setOf(
            "color",
            "background",
            "borderColor",
            "opacity",
            "elevation",
            "contentDescription",
            "onClick",
            "route",
            "icon",
        )
}
