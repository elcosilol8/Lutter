package dev.rotalex.lutter.analysis.multitarget.deepening

/**
 * Static profile of one canonical node kind, used by every deep analyzer.
 *
 * Costs are relative units calibrated for ranking, not milliseconds: paint
 * cost grows with layers, shadows and bitmap work, layout cost with the
 * number of measure passes a kind typically forces on its subtree.
 */
public data class DeepKindProfile(
    val kind: String,
    val category: String,
    val isContainer: Boolean,
    val isInteractive: Boolean,
    val isLeaf: Boolean,
    val bearsText: Boolean,
    val isFocusable: Boolean,
    val supportsVirtualization: Boolean,
    val paintCost: Int,
    val layoutCost: Int,
    val semanticRole: String,
    val minTouchWidth: Double,
    val minTouchHeight: Double,
) {
    /**
     * Combined relative rendering cost of one node of this kind.
     */
    val totalCost: Int get() = paintCost + layoutCost

    /**
     * True when the kind needs an accessible name to be understandable.
     */
    val needsAccessibleName: Boolean
        get() = isInteractive || semanticRole == "img" || semanticRole == "dialog"

    /**
     * True when the kind paints its own background layer by default.
     */
    val paintsBackground: Boolean
        get() =
            category == "SURFACE" ||
                kind == "Button" ||
                kind == "Chip" ||
                kind == "TopBar" ||
                kind == "BottomBar" ||
                kind == "Fab" ||
                kind == "Dialog"
}

/**
 * Catalog of kind profiles plus classification queries shared by analyzers.
 */
public object DeepKindProfiles {
    /**
     * Every canonical kind profile, in catalog order.
     */
    public val all: List<DeepKindProfile> =
        listOf(
            DeepKindProfile(
                kind = "Column",
                category = "LAYOUT",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 1,
                layoutCost = 3,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Row",
                category = "LAYOUT",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 1,
                layoutCost = 3,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Box",
                category = "LAYOUT",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 2,
                layoutCost = 2,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Text",
                category = "CONTENT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = true,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 2,
                layoutCost = 2,
                semanticRole = "text",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Button",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 2,
                semanticRole = "button",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Image",
                category = "CONTENT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 6,
                layoutCost = 1,
                semanticRole = "img",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Icon",
                category = "CONTENT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 1,
                semanticRole = "img",
                minTouchWidth = 24.0,
                minTouchHeight = 24.0,
            ),
            DeepKindProfile(
                kind = "TextField",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 2,
                semanticRole = "textbox",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Switch",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = false,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 1,
                semanticRole = "switch",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Checkbox",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = false,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 1,
                semanticRole = "checkbox",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Slider",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = false,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 2,
                semanticRole = "slider",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Card",
                category = "SURFACE",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 5,
                layoutCost = 2,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "List",
                category = "COLLECTION",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = true,
                paintCost = 2,
                layoutCost = 5,
                semanticRole = "list",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "ListItem",
                category = "COLLECTION",
                isContainer = true,
                isInteractive = true,
                isLeaf = false,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 2,
                semanticRole = "listitem",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "TopBar",
                category = "NAVIGATION",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = true,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 2,
                semanticRole = "banner",
                minTouchWidth = 0.0,
                minTouchHeight = 56.0,
            ),
            DeepKindProfile(
                kind = "BottomBar",
                category = "NAVIGATION",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 2,
                semanticRole = "navigation",
                minTouchWidth = 0.0,
                minTouchHeight = 56.0,
            ),
            DeepKindProfile(
                kind = "Tabs",
                category = "NAVIGATION",
                isContainer = true,
                isInteractive = true,
                isLeaf = false,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 3,
                semanticRole = "tablist",
                minTouchWidth = 48.0,
                minTouchHeight = 48.0,
            ),
            DeepKindProfile(
                kind = "Chip",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 1,
                semanticRole = "button",
                minTouchWidth = 48.0,
                minTouchHeight = 32.0,
            ),
            DeepKindProfile(
                kind = "Fab",
                category = "INPUT",
                isContainer = false,
                isInteractive = true,
                isLeaf = true,
                bearsText = false,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 5,
                layoutCost = 1,
                semanticRole = "button",
                minTouchWidth = 56.0,
                minTouchHeight = 56.0,
            ),
            DeepKindProfile(
                kind = "Dialog",
                category = "OVERLAY",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = true,
                isFocusable = true,
                supportsVirtualization = false,
                paintCost = 7,
                layoutCost = 3,
                semanticRole = "dialog",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Spacer",
                category = "LAYOUT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 0,
                layoutCost = 1,
                semanticRole = "none",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Divider",
                category = "CONTENT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 1,
                layoutCost = 1,
                semanticRole = "separator",
                minTouchWidth = 0.0,
                minTouchHeight = 1.0,
            ),
            DeepKindProfile(
                kind = "Progress",
                category = "FEEDBACK",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 1,
                semanticRole = "progressbar",
                minTouchWidth = 0.0,
                minTouchHeight = 4.0,
            ),
            DeepKindProfile(
                kind = "Avatar",
                category = "CONTENT",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 4,
                layoutCost = 1,
                semanticRole = "img",
                minTouchWidth = 24.0,
                minTouchHeight = 24.0,
            ),
            DeepKindProfile(
                kind = "Badge",
                category = "FEEDBACK",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = true,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 2,
                layoutCost = 1,
                semanticRole = "status",
                minTouchWidth = 16.0,
                minTouchHeight = 16.0,
            ),
            DeepKindProfile(
                kind = "Scaffold",
                category = "SURFACE",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 3,
                layoutCost = 4,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Scroll",
                category = "COLLECTION",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = true,
                paintCost = 2,
                layoutCost = 5,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Grid",
                category = "COLLECTION",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = true,
                paintCost = 2,
                layoutCost = 5,
                semanticRole = "grid",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "ComponentInstance",
                category = "COMPOSITION",
                isContainer = false,
                isInteractive = false,
                isLeaf = true,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 2,
                layoutCost = 2,
                semanticRole = "group",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Conditional",
                category = "LOGIC",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = false,
                paintCost = 0,
                layoutCost = 1,
                semanticRole = "none",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
            DeepKindProfile(
                kind = "Repeat",
                category = "LOGIC",
                isContainer = true,
                isInteractive = false,
                isLeaf = false,
                bearsText = false,
                isFocusable = false,
                supportsVirtualization = true,
                paintCost = 1,
                layoutCost = 4,
                semanticRole = "list",
                minTouchWidth = 0.0,
                minTouchHeight = 0.0,
            ),
        )

    private val byKind: Map<String, DeepKindProfile> = all.associateBy { it.kind }

    /**
     * Profile for [kind], or a conservative unknown-kind profile.
     *
     * Unknown kinds are treated as containers with mid-range cost so that
     * analyzers neither crash nor silently ignore extension nodes.
     */
    public fun profile(kind: String): DeepKindProfile =
        byKind[kind] ?: DeepKindProfile(
            kind = kind,
            category = "UNKNOWN",
            isContainer = true,
            isInteractive = false,
            isLeaf = false,
            bearsText = false,
            isFocusable = false,
            supportsVirtualization = false,
            paintCost = 3,
            layoutCost = 3,
            semanticRole = "group",
            minTouchWidth = 0.0,
            minTouchHeight = 0.0,
        )

    /**
     * True when [kind] is one of the canonical kinds.
     */
    public fun isKnown(kind: String): Boolean = kind in byKind

    /**
     * Profiles of one category, in catalog order.
     */
    public fun ofCategory(category: String): List<DeepKindProfile> = all.filter { it.category == category }

    /**
     * Distinct categories present in the catalog, in first-use order.
     */
    public fun categories(): List<String> = all.map { it.category }.distinct()

    /**
     * Kinds that accept user input and therefore need labels and targets.
     */
    public fun interactiveKinds(): List<String> = all.filter { it.isInteractive }.map { it.kind }

    /**
     * Kinds that can host children.
     */
    public fun containerKinds(): List<String> = all.filter { it.isContainer }.map { it.kind }

    /**
     * Kinds whose children can be windowed instead of fully composed.
     */
    public fun virtualizableKinds(): List<String> = all.filter { it.supportsVirtualization }.map { it.kind }

    /**
     * Most expensive kinds by combined cost, descending, ties by name.
     */
    public fun rankedByCost(): List<DeepKindProfile> =
        all.sortedWith(compareByDescending<DeepKindProfile> { it.totalCost }.thenBy { it.kind })

    /**
     * Mean combined cost across the catalog; a normalization baseline.
     */
    public fun meanCost(): Double = all.sumOf { it.totalCost }.toDouble() / all.size

    /**
     * True when [kind] is a logic wrapper that renders no pixels itself.
     */
    public fun isLogic(kind: String): Boolean = profile(kind).category == "LOGIC"

    /**
     * True when nesting [child] inside [parent] is structurally suspicious:
     * interactive inside interactive, or a scrollable inside a same-axis
     * scrollable, both of which break gesture and focus handling.
     */
    public fun isSuspiciousNesting(
        parent: String,
        child: String,
    ): Boolean {
        val parentProfile = profile(parent)
        val childProfile = profile(child)
        if (parentProfile.isInteractive && childProfile.isInteractive) return true
        if (parent == "Scroll" && child == "Scroll") return true
        if (parent == "List" && child == "List") return true
        if (parent == "Button" && childProfile.isContainer) return true
        if (parentProfile.isLeaf && child != "Conditional") return true
        return false
    }
}
