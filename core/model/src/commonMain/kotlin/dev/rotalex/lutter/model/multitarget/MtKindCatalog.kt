package dev.rotalex.lutter.model.multitarget

/**
 * Category a node kind belongs to, for palettes and grouping.
 */
public enum class MtKindCategory {
    LAYOUT,
    CONTENT,
    INPUT,
    SURFACE,
    COLLECTION,
    NAVIGATION,
    OVERLAY,
    FEEDBACK,
    COMPOSITION,
    LOGIC,
}

/**
 * Static description of one node kind: arity, props, slots and semantics.
 */
public data class MtKindSpec(
    val kind: String,
    val category: MtKindCategory,
    val isContainer: Boolean,
    val minChildren: Int,
    val maxChildren: Int,
    val requiredProps: List<String>,
    val recommendedProps: List<String>,
    val slots: List<String>,
    val interactive: Boolean,
    val accessibilityRole: String,
    val description: String,
    val defaultWidth: Double,
    val defaultHeight: Double,
) {
    /**
     * True when this kind accepts any number of children.
     */
    val unboundedChildren: Boolean get() = maxChildren < 0

    /**
     * True when the given child count satisfies the arity contract.
     */
    public fun acceptsChildCount(count: Int): Boolean =
        count >= minChildren && (maxChildren < 0 || count <= maxChildren)

    /**
     * True when the slot name is declared for this kind; null always fits.
     */
    public fun acceptsSlot(slot: String?): Boolean = slot == null || slot in slots

    /**
     * Required props missing from a node of this kind.
     */
    public fun missingRequiredProps(node: MtNode): List<String> = requiredProps.filter { !node.hasProp(it) }
}

/**
 * Catalog of every canonical node kind.
 */
public object MtKindCatalog {
    /**
     * All kind specifications in catalog order.
     */
    public val specs: List<MtKindSpec> =
        listOf(
            MtKindSpec(
                kind = "Column",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("gap", "padding", "alignment", "arrangement"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "group",
                description = "Stacks children vertically in order.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            MtKindSpec(
                kind = "Row",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("gap", "padding", "alignment", "arrangement"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "group",
                description = "Stacks children horizontally in order.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            MtKindSpec(
                kind = "Box",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("padding", "background", "alignment"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "group",
                description = "Overlaps children with alignment control.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            MtKindSpec(
                kind = "Text",
                category = MtKindCategory.CONTENT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("text"),
                recommendedProps = listOf("fontSize", "fontWeight", "color", "alignment"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "text",
                description = "Displays a run of text.",
                defaultWidth = 0.0,
                defaultHeight = 24.0,
            ),
            MtKindSpec(
                kind = "Button",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("label"),
                recommendedProps = listOf("onClick", "enabled", "background", "color", "cornerRadius"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "button",
                description = "Primary tappable action with a label.",
                defaultWidth = 120.0,
                defaultHeight = 48.0,
            ),
            MtKindSpec(
                kind = "Image",
                category = MtKindCategory.CONTENT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("src"),
                recommendedProps = listOf("width", "height", "contentDescription", "cornerRadius"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "image",
                description = "Displays a raster or vector image resource.",
                defaultWidth = 160.0,
                defaultHeight = 120.0,
            ),
            MtKindSpec(
                kind = "Icon",
                category = MtKindCategory.CONTENT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("icon"),
                recommendedProps = listOf("color", "width", "height", "contentDescription"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "image",
                description = "Displays a named glyph from the icon set.",
                defaultWidth = 24.0,
                defaultHeight = 24.0,
            ),
            MtKindSpec(
                kind = "TextField",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("label"),
                recommendedProps = listOf("placeholder", "value", "enabled", "onClick"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "textbox",
                description = "Editable single or multi line text input.",
                defaultWidth = 240.0,
                defaultHeight = 56.0,
            ),
            MtKindSpec(
                kind = "Switch",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("checked"),
                recommendedProps = listOf("label", "enabled", "onClick"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "switch",
                description = "Binary on and off toggle.",
                defaultWidth = 52.0,
                defaultHeight = 32.0,
            ),
            MtKindSpec(
                kind = "Checkbox",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("checked"),
                recommendedProps = listOf("label", "enabled", "onClick"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "checkbox",
                description = "Binary check state with an optional label.",
                defaultWidth = 24.0,
                defaultHeight = 24.0,
            ),
            MtKindSpec(
                kind = "Slider",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("value"),
                recommendedProps = listOf("min", "max", "enabled", "label"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "slider",
                description = "Selects a number inside a range by dragging.",
                defaultWidth = 240.0,
                defaultHeight = 48.0,
            ),
            MtKindSpec(
                kind = "Card",
                category = MtKindCategory.SURFACE,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("padding", "cornerRadius", "elevation", "background", "onClick"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "group",
                description = "Elevated surface grouping related content.",
                defaultWidth = 320.0,
                defaultHeight = 160.0,
            ),
            MtKindSpec(
                kind = "List",
                category = MtKindCategory.COLLECTION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("gap", "padding"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "list",
                description = "Scrollable or static sequence of items.",
                defaultWidth = 360.0,
                defaultHeight = 480.0,
            ),
            MtKindSpec(
                kind = "ListItem",
                category = MtKindCategory.COLLECTION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = listOf("label"),
                recommendedProps = listOf("text", "icon", "onClick", "enabled"),
                slots = listOf("leading", "trailing"),
                interactive = true,
                accessibilityRole = "listitem",
                description = "One row inside a list with optional slots.",
                defaultWidth = 360.0,
                defaultHeight = 64.0,
            ),
            MtKindSpec(
                kind = "TopBar",
                category = MtKindCategory.NAVIGATION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = listOf("label"),
                recommendedProps = listOf("background", "color", "elevation"),
                slots = listOf("leading", "actions"),
                interactive = false,
                accessibilityRole = "banner",
                description = "Application bar pinned to the top of a screen.",
                defaultWidth = 360.0,
                defaultHeight = 64.0,
            ),
            MtKindSpec(
                kind = "BottomBar",
                category = MtKindCategory.NAVIGATION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("background", "color"),
                slots = listOf("items"),
                interactive = true,
                accessibilityRole = "navigation",
                description = "Navigation bar pinned to the bottom of a screen.",
                defaultWidth = 360.0,
                defaultHeight = 80.0,
            ),
            MtKindSpec(
                kind = "Tabs",
                category = MtKindCategory.NAVIGATION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("value", "background", "color"),
                slots = listOf("tab"),
                interactive = true,
                accessibilityRole = "tablist",
                description = "Switches between peer sections.",
                defaultWidth = 360.0,
                defaultHeight = 48.0,
            ),
            MtKindSpec(
                kind = "Chip",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("label"),
                recommendedProps = listOf("icon", "checked", "enabled", "onClick"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "button",
                description = "Compact selectable or actionable token.",
                defaultWidth = 96.0,
                defaultHeight = 36.0,
            ),
            MtKindSpec(
                kind = "Fab",
                category = MtKindCategory.INPUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("icon"),
                recommendedProps = listOf("label", "onClick", "background", "color", "contentDescription"),
                slots = emptyList(),
                interactive = true,
                accessibilityRole = "button",
                description = "Floating action button for the primary action.",
                defaultWidth = 56.0,
                defaultHeight = 56.0,
            ),
            MtKindSpec(
                kind = "Dialog",
                category = MtKindCategory.OVERLAY,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = listOf("label"),
                recommendedProps = listOf("text"),
                slots = listOf("actions", "content"),
                interactive = true,
                accessibilityRole = "dialog",
                description = "Modal surface requiring a decision.",
                defaultWidth = 320.0,
                defaultHeight = 240.0,
            ),
            MtKindSpec(
                kind = "Spacer",
                category = MtKindCategory.LAYOUT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = emptyList(),
                recommendedProps = listOf("width", "height"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "none",
                description = "Fixed empty space between siblings.",
                defaultWidth = 16.0,
                defaultHeight = 16.0,
            ),
            MtKindSpec(
                kind = "Divider",
                category = MtKindCategory.CONTENT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = emptyList(),
                recommendedProps = listOf("color", "margin"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "separator",
                description = "Thin rule separating content groups.",
                defaultWidth = 360.0,
                defaultHeight = 1.0,
            ),
            MtKindSpec(
                kind = "Progress",
                category = MtKindCategory.FEEDBACK,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = emptyList(),
                recommendedProps = listOf("value", "min", "max", "color", "label"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "progressbar",
                description = "Determinate or indeterminate progress indicator.",
                defaultWidth = 240.0,
                defaultHeight = 8.0,
            ),
            MtKindSpec(
                kind = "Avatar",
                category = MtKindCategory.CONTENT,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = emptyList(),
                recommendedProps = listOf("src", "label", "width", "height", "background"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "image",
                description = "Circular identity image or initials.",
                defaultWidth = 48.0,
                defaultHeight = 48.0,
            ),
            MtKindSpec(
                kind = "Badge",
                category = MtKindCategory.FEEDBACK,
                isContainer = false,
                minChildren = 0,
                maxChildren = 0,
                requiredProps = listOf("text"),
                recommendedProps = listOf("background", "color"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "status",
                description = "Small count or status marker.",
                defaultWidth = 24.0,
                defaultHeight = 20.0,
            ),
            MtKindSpec(
                kind = "Scaffold",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("background"),
                slots = listOf("topBar", "bottomBar", "fab", "content"),
                interactive = false,
                accessibilityRole = "group",
                description = "Screen frame with bar, fab and content slots.",
                defaultWidth = 360.0,
                defaultHeight = 640.0,
            ),
            MtKindSpec(
                kind = "Scroll",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 1,
                maxChildren = 1,
                requiredProps = emptyList(),
                recommendedProps = listOf("padding", "gap"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "group",
                description = "Makes its single child scrollable.",
                defaultWidth = 360.0,
                defaultHeight = 640.0,
            ),
            MtKindSpec(
                kind = "Grid",
                category = MtKindCategory.LAYOUT,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = emptyList(),
                recommendedProps = listOf("gap", "padding", "value"),
                slots = emptyList(),
                interactive = false,
                accessibilityRole = "grid",
                description = "Arranges children in columns of equal width.",
                defaultWidth = 360.0,
                defaultHeight = 480.0,
            ),
            MtKindSpec(
                kind = "ComponentInstance",
                category = MtKindCategory.COMPOSITION,
                isContainer = true,
                minChildren = 0,
                maxChildren = -1,
                requiredProps = listOf("component"),
                recommendedProps = emptyList(),
                slots = listOf("content"),
                interactive = false,
                accessibilityRole = "group",
                description = "Instantiates a declared component with arguments.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            MtKindSpec(
                kind = "Conditional",
                category = MtKindCategory.LOGIC,
                isContainer = true,
                minChildren = 1,
                maxChildren = -1,
                requiredProps = listOf("condition"),
                recommendedProps = emptyList(),
                slots = listOf("then", "else"),
                interactive = false,
                accessibilityRole = "group",
                description = "Renders then or else children by a condition.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            MtKindSpec(
                kind = "Repeat",
                category = MtKindCategory.LOGIC,
                isContainer = true,
                minChildren = 1,
                maxChildren = 1,
                requiredProps = listOf("items"),
                recommendedProps = emptyList(),
                slots = listOf("item", "empty"),
                interactive = false,
                accessibilityRole = "group",
                description = "Repeats its template child for each item.",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
        )

    private val byKind: Map<String, MtKindSpec> = specs.associateBy { it.kind }

    /**
     * Specification for a kind, or null for unknown kinds.
     */
    public fun spec(kind: String): MtKindSpec? = byKind[kind]

    /**
     * Specification for a kind, throwing for unknown kinds.
     */
    public fun requireSpec(kind: String): MtKindSpec =
        spec(kind) ?: throw IllegalArgumentException("Unknown node kind: " + kind)

    /**
     * Kinds in one category, in catalog order.
     */
    public fun byCategory(category: MtKindCategory): List<MtKindSpec> = specs.filter { it.category == category }

    /**
     * Kinds that can contain children.
     */
    public fun containers(): List<MtKindSpec> = specs.filter { it.isContainer }

    /**
     * Kinds that cannot contain children.
     */
    public fun leaves(): List<MtKindSpec> = specs.filter { !it.isContainer }

    /**
     * Kinds the user can interact with directly.
     */
    public fun interactiveKinds(): List<MtKindSpec> = specs.filter { it.interactive }

    /**
     * Kinds declaring at least one named slot.
     */
    public fun slottedKinds(): List<MtKindSpec> = specs.filter { it.slots.isNotEmpty() }

    /**
     * Every slot name used by any kind.
     */
    public fun allSlots(): Set<String> = specs.flatMap { it.slots }.toSet()

    /**
     * Every prop required by at least one kind.
     */
    public fun allRequiredProps(): Set<String> = specs.flatMap { it.requiredProps }.toSet()

    /**
     * Kinds whose description or name contains the query, case insensitive.
     */
    public fun search(query: String): List<MtKindSpec> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return specs
        return specs.filter {
            it.kind.lowercase().contains(needle) || it.description.lowercase().contains(needle)
        }
    }

    /**
     * True when a node of the parent kind may contain a node of the child kind.
     */
    public fun mayContain(
        parentKind: String,
        childKind: String,
    ): Boolean {
        val parent = spec(parentKind) ?: return false
        if (!parent.isContainer) return false
        return when (parentKind) {
            MtNodeKinds.BOTTOM_BAR, MtNodeKinds.TABS -> {
                childKind in listOf(MtNodeKinds.BUTTON, MtNodeKinds.CHIP, MtNodeKinds.ICON, MtNodeKinds.TEXT)
            }

            MtNodeKinds.LIST -> {
                childKind in
                    listOf(
                        MtNodeKinds.LIST_ITEM,
                        MtNodeKinds.DIVIDER,
                        MtNodeKinds.COMPONENT_INSTANCE,
                        MtNodeKinds.CONDITIONAL,
                        MtNodeKinds.REPEAT,
                    )
            }

            MtNodeKinds.SCAFFOLD -> {
                childKind !in listOf(MtNodeKinds.SCAFFOLD, MtNodeKinds.DIALOG)
            }

            else -> {
                true
            }
        }
    }

    /**
     * Suggested parent kinds for a child kind, best first.
     */
    public fun suggestedParents(childKind: String): List<String> =
        when (childKind) {
            MtNodeKinds.LIST_ITEM -> {
                listOf(MtNodeKinds.LIST, MtNodeKinds.COLUMN)
            }

            MtNodeKinds.TOP_BAR, MtNodeKinds.BOTTOM_BAR, MtNodeKinds.FAB -> {
                listOf(MtNodeKinds.SCAFFOLD, MtNodeKinds.COLUMN)
            }

            MtNodeKinds.DIALOG -> {
                listOf(MtNodeKinds.BOX, MtNodeKinds.SCAFFOLD)
            }

            else -> {
                listOf(MtNodeKinds.COLUMN, MtNodeKinds.ROW, MtNodeKinds.BOX, MtNodeKinds.CARD)
            }
        }
}
