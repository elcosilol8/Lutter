package dev.rotalex.lutter.editing.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Pure desktop panel layout models: dock tree with splits and tab groups,
 * persistent layout encoding, presets, resize constraints, drag-dock
 * previews, focus traversal and multi-monitor window placement.
 *
 * Dock side a panel belongs to.
 */
public enum class DockSide { LEFT, RIGHT, TOP, BOTTOM, CENTER, FLOATING }

/**
 * Split orientation.
 */
public enum class SplitOrientation { HORIZONTAL, VERTICAL }

/**
 * Definition of a dockable editor panel.
 */
public data class PanelDef(
    val id: String,
    val title: String,
    val homeSide: DockSide,
    val description: String = "",
    val defaultWidth: Double = 280.0,
    val defaultHeight: Double = 200.0,
    val minWidth: Double = 160.0,
    val minHeight: Double = 100.0,
    val closable: Boolean = true,
    val floatable: Boolean = true,
)

/**
 * Built-in panel catalog.
 */
public object PanelCatalog {
    /**
     * All panel definitions.
     */
    public val panels: List<PanelDef> =
        listOf(
            PanelDef(
                id = "layers",
                title = "Layers",
                homeSide = DockSide.LEFT,
                description = "document tree of screens and nodes",
                defaultWidth = 260.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "components",
                title = "Components",
                homeSide = DockSide.LEFT,
                description = "component catalog palette",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "assets",
                title = "Assets",
                homeSide = DockSide.LEFT,
                description = "images icons and resources",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "pages",
                title = "Pages",
                homeSide = DockSide.LEFT,
                description = "screen list and routes",
                defaultWidth = 240.0,
                defaultHeight = 160.0,
            ),
            PanelDef(
                id = "inspector",
                title = "Inspector",
                homeSide = DockSide.RIGHT,
                description = "props of the selected node",
                defaultWidth = 320.0,
                defaultHeight = 220.0,
            ),
            PanelDef(
                id = "styles",
                title = "Styles",
                homeSide = DockSide.RIGHT,
                description = "theme tokens and typography",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "data",
                title = "Data",
                homeSide = DockSide.RIGHT,
                description = "bindings variables and state",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "interactions",
                title = "Interactions",
                homeSide = DockSide.RIGHT,
                description = "actions navigation and events",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "code",
                title = "Code",
                homeSide = DockSide.BOTTOM,
                description = "generated code preview",
                defaultWidth = 0.0,
                defaultHeight = 240.0,
            ),
            PanelDef(
                id = "problems",
                title = "Problems",
                homeSide = DockSide.BOTTOM,
                description = "diagnostics and losses",
                defaultWidth = 0.0,
                defaultHeight = 160.0,
            ),
            PanelDef(
                id = "console",
                title = "Console",
                homeSide = DockSide.BOTTOM,
                description = "generation log output",
                defaultWidth = 0.0,
                defaultHeight = 160.0,
            ),
            PanelDef(
                id = "preview",
                title = "Preview",
                homeSide = DockSide.CENTER,
                description = "live multi-target preview",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            PanelDef(
                id = "canvas",
                title = "Canvas",
                homeSide = DockSide.CENTER,
                description = "design surface",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            PanelDef(
                id = "history",
                title = "History",
                homeSide = DockSide.RIGHT,
                description = "undo snapshots and versions",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "comments",
                title = "Comments",
                homeSide = DockSide.RIGHT,
                description = "review threads",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "search",
                title = "Search",
                homeSide = DockSide.LEFT,
                description = "find nodes text and commands",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "outline",
                title = "Outline",
                homeSide = DockSide.LEFT,
                description = "node outline with kinds",
                defaultWidth = 260.0,
                defaultHeight = 160.0,
            ),
            PanelDef(
                id = "tokens",
                title = "Tokens",
                homeSide = DockSide.RIGHT,
                description = "design token table",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "targets",
                title = "Targets",
                homeSide = DockSide.RIGHT,
                description = "per-target support and losses",
                defaultWidth = 320.0,
                defaultHeight = 220.0,
            ),
            PanelDef(
                id = "export",
                title = "Export",
                homeSide = DockSide.RIGHT,
                description = "export options per target",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "prototype",
                title = "Prototype",
                homeSide = DockSide.CENTER,
                description = "interactive prototype player",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            PanelDef(
                id = "breakpoints",
                title = "Breakpoints",
                homeSide = DockSide.BOTTOM,
                description = "responsive breakpoint editor",
                defaultWidth = 0.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "a11y",
                title = "Accessibility",
                homeSide = DockSide.BOTTOM,
                description = "touch targets labels and contrast",
                defaultWidth = 0.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "performance",
                title = "Performance",
                homeSide = DockSide.BOTTOM,
                description = "node counts and render cost",
                defaultWidth = 0.0,
                defaultHeight = 160.0,
            ),
            PanelDef(
                id = "git",
                title = "Source Control",
                homeSide = DockSide.LEFT,
                description = "changes branches and commits",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "plugins",
                title = "Plugins",
                homeSide = DockSide.LEFT,
                description = "installed editor plugins",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "settings",
                title = "Settings",
                homeSide = DockSide.RIGHT,
                description = "editor preferences",
                defaultWidth = 320.0,
                defaultHeight = 220.0,
            ),
            PanelDef(
                id = "shortcuts",
                title = "Shortcuts",
                homeSide = DockSide.RIGHT,
                description = "keymap reference",
                defaultWidth = 320.0,
                defaultHeight = 220.0,
            ),
            PanelDef(
                id = "library",
                title = "Library",
                homeSide = DockSide.LEFT,
                description = "documents and templates",
                defaultWidth = 300.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "variables",
                title = "Variables",
                homeSide = DockSide.RIGHT,
                description = "document variables",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "animations",
                title = "Animations",
                homeSide = DockSide.BOTTOM,
                description = "timeline and easing",
                defaultWidth = 0.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "grid",
                title = "Grid Settings",
                homeSide = DockSide.RIGHT,
                description = "layout grid and guides",
                defaultWidth = 260.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "fonts",
                title = "Fonts",
                homeSide = DockSide.RIGHT,
                description = "font families and weights",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "colors",
                title = "Colors",
                homeSide = DockSide.RIGHT,
                description = "color styles and palettes",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "icons",
                title = "Icons",
                homeSide = DockSide.LEFT,
                description = "icon browser",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "snippets",
                title = "Snippets",
                homeSide = DockSide.LEFT,
                description = "reusable node snippets",
                defaultWidth = 280.0,
                defaultHeight = 180.0,
            ),
            PanelDef(
                id = "terminal",
                title = "Terminal",
                homeSide = DockSide.BOTTOM,
                description = "embedded shell",
                defaultWidth = 0.0,
                defaultHeight = 200.0,
            ),
            PanelDef(
                id = "tasks",
                title = "Tasks",
                homeSide = DockSide.BOTTOM,
                description = "background jobs",
                defaultWidth = 0.0,
                defaultHeight = 140.0,
            ),
            PanelDef(
                id = "diff",
                title = "Diff",
                homeSide = DockSide.CENTER,
                description = "version comparison",
                defaultWidth = 0.0,
                defaultHeight = 0.0,
            ),
            PanelDef(
                id = "help",
                title = "Help",
                homeSide = DockSide.RIGHT,
                description = "documentation and tips",
                defaultWidth = 320.0,
                defaultHeight = 220.0,
            ),
        )

    private val byIdMap: Map<String, PanelDef> = panels.associateBy { it.id }

    /**
     * Panel definition by [id], or null.
     */
    public fun byId(id: String): PanelDef? = byIdMap[id]

    /**
     * Panels whose home is [side].
     */
    public fun bySide(side: DockSide): List<PanelDef> = panels.filter { it.homeSide == side }

    /**
     * Search panels by title, id or description.
     */
    public fun search(query: String): List<PanelDef> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return panels
        return panels.filter { panel ->
            needle in panel.title.lowercase() ||
                needle in panel.id ||
                needle in panel.description.lowercase()
        }
    }
}

/**
 * Dock layout tree node.
 */
public sealed interface LayoutNode {
    /**
     * Single panel leaf.
     */
    public data class Leaf(
        val panelId: String,
    ) : LayoutNode

    /**
     * Tab group; [activeIndex] selects the visible tab.
     */
    public data class Tabs(
        val panelIds: List<String>,
        val activeIndex: Int = 0,
    ) : LayoutNode {
        /**
         * Active panel id, clamped into range.
         */
        public fun activePanel(): String? = panelIds.getOrNull(activeIndex.coerceIn(0, max(0, panelIds.size - 1)))
    }

    /**
     * Split of two children; [fraction] is the first child's share 0..1.
     */
    public data class Split(
        val orientation: SplitOrientation,
        val first: LayoutNode,
        val second: LayoutNode,
        val fraction: Double = 0.5,
    ) : LayoutNode
}

/**
 * Operations over dock layout trees. All operations return new trees.
 */
public object DockLayout {
    /**
     * Every panel id in the tree, in traversal order.
     */
    public fun panelIds(node: LayoutNode): List<String> =
        when (node) {
            is LayoutNode.Leaf -> listOf(node.panelId)
            is LayoutNode.Tabs -> node.panelIds
            is LayoutNode.Split -> panelIds(node.first) + panelIds(node.second)
        }

    /**
     * Whether [panelId] exists in the tree.
     */
    public fun contains(
        node: LayoutNode,
        panelId: String,
    ): Boolean = panelId in panelIds(node)

    /**
     * Remove [panelId]; empty groups collapse, single-tab groups become leaves.
     * Returns null when the tree becomes empty.
     */
    public fun remove(
        node: LayoutNode,
        panelId: String,
    ): LayoutNode? =
        when (node) {
            is LayoutNode.Leaf -> {
                if (node.panelId == panelId) null else node
            }

            is LayoutNode.Tabs -> {
                val remaining = node.panelIds - panelId
                when {
                    remaining.isEmpty() -> {
                        null
                    }

                    remaining.size == 1 -> {
                        LayoutNode.Leaf(remaining.first())
                    }

                    else -> {
                        LayoutNode.Tabs(
                            remaining,
                            node.activeIndex.coerceIn(0, remaining.size - 1),
                        )
                    }
                }
            }

            is LayoutNode.Split -> {
                val first = remove(node.first, panelId)
                val second = remove(node.second, panelId)
                when {
                    first == null -> second
                    second == null -> first
                    else -> node.copy(first = first, second = second)
                }
            }
        }

    /**
     * Split [targetPanelId] with [newPanelId] on [side] of it.
     */
    public fun split(
        node: LayoutNode,
        targetPanelId: String,
        newPanelId: String,
        side: DockSide,
        fraction: Double = 0.5,
    ): LayoutNode {
        val orientation =
            when (side) {
                DockSide.LEFT, DockSide.RIGHT -> SplitOrientation.HORIZONTAL
                else -> SplitOrientation.VERTICAL
            }
        val newFirst = side == DockSide.LEFT || side == DockSide.TOP

        fun rebuild(current: LayoutNode): LayoutNode =
            when (current) {
                is LayoutNode.Leaf -> {
                    if (current.panelId == targetPanelId) {
                        val leaf = LayoutNode.Leaf(newPanelId)
                        if (newFirst) {
                            LayoutNode.Split(orientation, leaf, current, fraction)
                        } else {
                            LayoutNode.Split(orientation, current, leaf, 1.0 - fraction)
                        }
                    } else {
                        current
                    }
                }

                is LayoutNode.Tabs -> {
                    if (targetPanelId in current.panelIds) {
                        val leaf = LayoutNode.Leaf(newPanelId)
                        if (newFirst) {
                            LayoutNode.Split(orientation, leaf, current, fraction)
                        } else {
                            LayoutNode.Split(orientation, current, leaf, 1.0 - fraction)
                        }
                    } else {
                        current
                    }
                }

                is LayoutNode.Split -> {
                    current.copy(
                        first = rebuild(current.first),
                        second = rebuild(current.second),
                    )
                }
            }
        return rebuild(node)
    }

    /**
     * Add [panelId] as a tab next to [targetPanelId], converting leaves to tab groups.
     */
    public fun addTab(
        node: LayoutNode,
        targetPanelId: String,
        panelId: String,
    ): LayoutNode {
        fun rebuild(current: LayoutNode): LayoutNode =
            when (current) {
                is LayoutNode.Leaf -> {
                    if (current.panelId == targetPanelId) {
                        LayoutNode.Tabs(listOf(current.panelId, panelId), activeIndex = 1)
                    } else {
                        current
                    }
                }

                is LayoutNode.Tabs -> {
                    if (targetPanelId in current.panelIds && panelId !in current.panelIds) {
                        current.copy(
                            panelIds = current.panelIds + panelId,
                            activeIndex = current.panelIds.size,
                        )
                    } else {
                        current
                    }
                }

                is LayoutNode.Split -> {
                    current.copy(
                        first = rebuild(current.first),
                        second = rebuild(current.second),
                    )
                }
            }
        return rebuild(node)
    }

    /**
     * Activate [panelId] in its tab group.
     */
    public fun activateTab(
        node: LayoutNode,
        panelId: String,
    ): LayoutNode =
        when (node) {
            is LayoutNode.Leaf -> {
                node
            }

            is LayoutNode.Tabs -> {
                val index = node.panelIds.indexOf(panelId)
                if (index >= 0) node.copy(activeIndex = index) else node
            }

            is LayoutNode.Split -> {
                node.copy(
                    first = activateTab(node.first, panelId),
                    second = activateTab(node.second, panelId),
                )
            }
        }

    /**
     * Visible panels: leaves and active tabs only.
     */
    public fun visiblePanels(node: LayoutNode): List<String> =
        when (node) {
            is LayoutNode.Leaf -> listOf(node.panelId)
            is LayoutNode.Tabs -> listOfNotNull(node.activePanel())
            is LayoutNode.Split -> visiblePanels(node.first) + visiblePanels(node.second)
        }

    /**
     * Depth of the tree; a leaf has depth 1.
     */
    public fun depth(node: LayoutNode): Int =
        when (node) {
            is LayoutNode.Leaf, is LayoutNode.Tabs -> 1
            is LayoutNode.Split -> 1 + max(depth(node.first), depth(node.second))
        }

    /**
     * Audit a layout: duplicates, unknown panels, empty groups, bad fractions.
     */
    public fun audit(node: LayoutNode): List<String> {
        val issues = mutableListOf<String>()
        val ids = panelIds(node)
        val duplicates = ids.groupBy { it }.filterValues { it.size > 1 }.keys
        for (duplicate in duplicates) issues += "panel $duplicate appears more than once"
        for (id in ids.distinct()) {
            if (PanelCatalog.byId(id) == null) issues += "unknown panel $id"
        }

        fun walk(current: LayoutNode) {
            when (current) {
                is LayoutNode.Leaf -> {
                    Unit
                }

                is LayoutNode.Tabs -> {
                    if (current.panelIds.isEmpty()) issues += "empty tab group"
                    if (current.activeIndex !in current.panelIds.indices && current.panelIds.isNotEmpty()) {
                        issues += "tab active index out of range"
                    }
                }

                is LayoutNode.Split -> {
                    if (current.fraction !in 0.05..0.95) {
                        issues += "split fraction " + current.fraction + " outside 0.05..0.95"
                    }
                    walk(current.first)
                    walk(current.second)
                }
            }
        }
        walk(node)
        return issues
    }

    /**
     * Clamp every split fraction into a usable range.
     */
    public fun normalized(node: LayoutNode): LayoutNode =
        when (node) {
            is LayoutNode.Leaf -> {
                node
            }

            is LayoutNode.Tabs -> {
                node.copy(
                    activeIndex = node.activeIndex.coerceIn(0, max(0, node.panelIds.size - 1)),
                )
            }

            is LayoutNode.Split -> {
                node.copy(
                    first = normalized(node.first),
                    second = normalized(node.second),
                    fraction = node.fraction.coerceIn(0.05, 0.95),
                )
            }
        }

    /**
     * Resize the split containing [panelId] so its side gets [fraction] of [totalSize],
     * honoring minimum sizes of both children.
     */
    public fun resizeFraction(
        requestedFraction: Double,
        totalSize: Double,
        firstMin: Double,
        secondMin: Double,
    ): Double {
        if (totalSize <= 0.0) return 0.5
        val minFraction = firstMin / totalSize
        val maxFraction = 1.0 - secondMin / totalSize
        if (minFraction > maxFraction) return 0.5
        return requestedFraction.coerceIn(minFraction, maxFraction)
    }

    /**
     * Pixel sizes of a split's children for [totalSize] and divider thickness.
     */
    public fun childSizes(
        fraction: Double,
        totalSize: Double,
        divider: Double = 6.0,
    ): Pair<Double, Double> {
        val available = max(0.0, totalSize - divider)
        val first = available * fraction.coerceIn(0.0, 1.0)
        return first to (available - first)
    }

    /**
     * Move [panelId] next to [targetPanelId] on [side]; no-op when either is missing.
     */
    public fun movePanel(
        node: LayoutNode,
        panelId: String,
        targetPanelId: String,
        side: DockSide,
    ): LayoutNode {
        if (panelId == targetPanelId) return node
        if (!contains(node, panelId)) return node
        val without = remove(node, panelId) ?: return node
        if (!contains(without, targetPanelId)) return node
        return if (side == DockSide.CENTER) {
            addTab(without, targetPanelId, panelId)
        } else {
            split(without, targetPanelId, panelId, side)
        }
    }
}

/**
 * Persistent encoding of a dock layout as a compact string.
 * Grammar: leaf = panelId, tabs = t(id,id@active), split = h(frac,first,second)
 * or v(frac,first,second). Panel ids must not contain commas or parentheses.
 */
public object LayoutCodec {
    /**
     * Current encoding version prefix.
     */
    public const val VERSION_PREFIX: String = "v2:"

    /**
     * Encode [node] with the version prefix.
     */
    public fun encode(node: LayoutNode): String = VERSION_PREFIX + encodeNode(node)

    private fun encodeNode(node: LayoutNode): String =
        when (node) {
            is LayoutNode.Leaf -> {
                node.panelId
            }

            is LayoutNode.Tabs -> {
                "t(" + node.panelIds.joinToString(",") + "@" + node.activeIndex + ")"
            }

            is LayoutNode.Split -> {
                val letter = if (node.orientation == SplitOrientation.HORIZONTAL) "h" else "v"
                letter + "(" + formatFraction(node.fraction) + "," +
                    encodeNode(node.first) + "," + encodeNode(node.second) + ")"
            }
        }

    private fun formatFraction(fraction: Double): String {
        val scaled = (fraction * 1000.0).toLong()
        val whole = scaled / 1000L
        val rest = (scaled % 1000L).toString().padStart(3, '0').trimEnd('0')
        return if (rest.isEmpty()) whole.toString() else whole.toString() + "." + rest
    }

    /**
     * Decode an encoded layout; null when malformed. Accepts v1 flat lists
     * of comma separated panel ids, migrated to a horizontal chain.
     */
    public fun decode(text: String): LayoutNode? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("v1:")) {
            val ids =
                trimmed
                    .substring(3)
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            if (ids.isEmpty()) return null
            return ids.drop(1).fold(LayoutNode.Leaf(ids.first()) as LayoutNode) { acc, id ->
                LayoutNode.Split(SplitOrientation.HORIZONTAL, acc, LayoutNode.Leaf(id), 0.7)
            }
        }
        val body =
            if (trimmed.startsWith(VERSION_PREFIX)) {
                trimmed.substring(VERSION_PREFIX.length)
            } else {
                trimmed
            }
        val parser = Parser(body)
        val node = parser.parseNode() ?: return null
        return if (parser.atEnd()) node else null
    }

    private class Parser(
        private val text: String,
    ) {
        private var index: Int = 0

        fun atEnd(): Boolean = index >= text.length

        fun parseNode(): LayoutNode? {
            if (index >= text.length) return null
            return when {
                text.startsWith("t(", index) -> parseTabs()
                text.startsWith("h(", index) -> parseSplit(SplitOrientation.HORIZONTAL)
                text.startsWith("v(", index) -> parseSplit(SplitOrientation.VERTICAL)
                else -> parseLeaf()
            }
        }

        private fun parseLeaf(): LayoutNode? {
            val start = index
            while (index < text.length && text[index] !in ",()@") index++
            if (index == start) return null
            return LayoutNode.Leaf(text.substring(start, index))
        }

        private fun parseTabs(): LayoutNode? {
            index += 2
            val close = text.indexOf(')', index)
            if (close < 0) return null
            val inside = text.substring(index, close)
            index = close + 1
            val parts = inside.split("@")
            val ids = parts[0].split(",").filter { it.isNotEmpty() }
            if (ids.isEmpty()) return null
            val active = parts.getOrNull(1)?.toIntOrNull() ?: 0
            return LayoutNode.Tabs(ids, active.coerceIn(0, ids.size - 1))
        }

        private fun parseSplit(orientation: SplitOrientation): LayoutNode? {
            index += 2
            val comma = text.indexOf(',', index)
            if (comma < 0) return null
            val fraction = text.substring(index, comma).toDoubleOrNull() ?: return null
            index = comma + 1
            val first = parseNode() ?: return null
            if (index >= text.length || text[index] != ',') return null
            index++
            val second = parseNode() ?: return null
            if (index >= text.length || text[index] != ')') return null
            index++
            return LayoutNode.Split(orientation, first, second, fraction.coerceIn(0.05, 0.95))
        }
    }
}

/**
 * Named layout preset.
 */
public data class LayoutPreset(
    val id: String,
    val title: String,
    val description: String,
    val layout: LayoutNode,
)

/**
 * Built-in desktop layout presets.
 */
public object LayoutPresets {
    private fun leaf(id: String): LayoutNode = LayoutNode.Leaf(id)

    private fun h(
        first: LayoutNode,
        second: LayoutNode,
        fraction: Double,
    ): LayoutNode = LayoutNode.Split(SplitOrientation.HORIZONTAL, first, second, fraction)

    private fun v(
        first: LayoutNode,
        second: LayoutNode,
        fraction: Double,
    ): LayoutNode = LayoutNode.Split(SplitOrientation.VERTICAL, first, second, fraction)

    /**
     * Design preset: layers and components left, canvas center, inspector right.
     */
    public val design: LayoutPreset =
        LayoutPreset(
            id = "design",
            title = "Design",
            description = "Layers, canvas and inspector",
            layout =
                h(
                    LayoutNode.Tabs(listOf("layers", "components", "assets"), 0),
                    h(
                        v(leaf("canvas"), LayoutNode.Tabs(listOf("problems", "console"), 0), 0.78),
                        LayoutNode.Tabs(listOf("inspector", "styles", "data"), 0),
                        0.72,
                    ),
                    0.2,
                ),
        )

    /**
     * Code preset: canvas above generated code, targets on the right.
     */
    public val code: LayoutPreset =
        LayoutPreset(
            id = "code",
            title = "Code",
            description = "Preview with generated code and target losses",
            layout =
                h(
                    leaf("pages"),
                    h(
                        v(leaf("preview"), leaf("code"), 0.55),
                        LayoutNode.Tabs(listOf("targets", "export", "problems"), 0),
                        0.68,
                    ),
                    0.16,
                ),
        )

    /**
     * Focus preset: canvas only with a slim outline.
     */
    public val focus: LayoutPreset =
        LayoutPreset(
            id = "focus",
            title = "Focus",
            description = "Canvas with minimal chrome",
            layout = h(leaf("outline"), leaf("canvas"), 0.14),
        )

    /**
     * Review preset: diff center, comments and history right.
     */
    public val review: LayoutPreset =
        LayoutPreset(
            id = "review",
            title = "Review",
            description = "Diff, comments and history",
            layout =
                h(
                    leaf("library"),
                    h(
                        leaf("diff"),
                        LayoutNode.Tabs(listOf("comments", "history", "a11y"), 0),
                        0.7,
                    ),
                    0.18,
                ),
        )

    /**
     * Prototype preset: player center, interactions right, breakpoints below.
     */
    public val prototype: LayoutPreset =
        LayoutPreset(
            id = "prototype",
            title = "Prototype",
            description = "Player, interactions and breakpoints",
            layout =
                v(
                    h(leaf("prototype"), LayoutNode.Tabs(listOf("interactions", "data"), 0), 0.74),
                    leaf("breakpoints"),
                    0.8,
                ),
        )

    /**
     * All presets.
     */
    public val presets: List<LayoutPreset> = listOf(design, code, focus, review, prototype)

    /**
     * Preset by [id], or null.
     */
    public fun byId(id: String): LayoutPreset? = presets.firstOrNull { it.id == id }
}

/**
 * Per-panel runtime state persisted beside the layout.
 */
public data class PanelState(
    val panelId: String,
    val visible: Boolean = true,
    val pinned: Boolean = false,
    val collapsed: Boolean = false,
    val width: Double = 280.0,
    val height: Double = 200.0,
    val floatingX: Double = 0.0,
    val floatingY: Double = 0.0,
    val floating: Boolean = false,
)

/**
 * Whole persisted desktop workspace state.
 */
public data class DesktopWorkspaceState(
    val layout: LayoutNode,
    val panels: Map<String, PanelState> = emptyMap(),
    val activePanelId: String? = null,
    val presetId: String = "design",
    val leftCollapsed: Boolean = false,
    val rightCollapsed: Boolean = false,
    val bottomCollapsed: Boolean = false,
) {
    /**
     * State of [panelId], defaulting from the catalog definition.
     */
    public fun stateOf(panelId: String): PanelState =
        panels[panelId] ?: PanelState(
            panelId = panelId,
            width = PanelCatalog.byId(panelId)?.defaultWidth ?: 280.0,
            height = PanelCatalog.byId(panelId)?.defaultHeight ?: 200.0,
        )

    /**
     * Copy with [panelId] shown or hidden.
     */
    public fun withVisibility(
        panelId: String,
        visible: Boolean,
    ): DesktopWorkspaceState {
        val updated = stateOf(panelId).copy(visible = visible)
        return copy(panels = panels + (panelId to updated))
    }

    /**
     * Copy with a side collapsed or expanded.
     */
    public fun withSideCollapsed(
        side: DockSide,
        collapsed: Boolean,
    ): DesktopWorkspaceState =
        when (side) {
            DockSide.LEFT -> copy(leftCollapsed = collapsed)
            DockSide.RIGHT -> copy(rightCollapsed = collapsed)
            DockSide.BOTTOM -> copy(bottomCollapsed = collapsed)
            else -> this
        }

    /**
     * Whether [side] is collapsed.
     */
    public fun isSideCollapsed(side: DockSide): Boolean =
        when (side) {
            DockSide.LEFT -> leftCollapsed
            DockSide.RIGHT -> rightCollapsed
            DockSide.BOTTOM -> bottomCollapsed
            else -> false
        }

    /**
     * Encode layout plus panel flags into a persistable string.
     */
    public fun encode(): String {
        val builder = StringBuilder()
        builder.append(LayoutCodec.encode(layout))
        builder.append("|preset=").append(presetId)
        builder.append("|active=").append(activePanelId ?: "")
        builder.append("|collapsed=")
        builder.append(if (leftCollapsed) "L" else "")
        builder.append(if (rightCollapsed) "R" else "")
        builder.append(if (bottomCollapsed) "B" else "")
        for ((id, state) in panels.entries.sortedBy { it.key }) {
            builder.append("|panel=").append(id)
            builder.append(":").append(if (state.visible) "1" else "0")
            builder.append(":").append(if (state.pinned) "1" else "0")
            builder.append(":").append(state.width.toInt())
            builder.append(":").append(state.height.toInt())
            builder.append(":").append(if (state.floating) "1" else "0")
        }
        return builder.toString()
    }

    public companion object {
        /**
         * Decode a persisted state; falls back to the design preset on corruption.
         */
        public fun decode(text: String): DesktopWorkspaceState {
            val parts = text.split("|")
            val layout =
                LayoutCodec.decode(parts.firstOrNull() ?: "")
                    ?: return DesktopWorkspaceState(LayoutPresets.design.layout)
            var presetId = "design"
            var active: String? = null
            var left = false
            var right = false
            var bottom = false
            val panels = mutableMapOf<String, PanelState>()
            for (part in parts.drop(1)) {
                when {
                    part.startsWith("preset=") -> {
                        presetId = part.substring(7)
                    }

                    part.startsWith("active=") -> {
                        active = part.substring(7).ifEmpty { null }
                    }

                    part.startsWith("collapsed=") -> {
                        val flags = part.substring(10)
                        left = 'L' in flags
                        right = 'R' in flags
                        bottom = 'B' in flags
                    }

                    part.startsWith("panel=") -> {
                        val fields = part.substring(6).split(":")
                        if (fields.size >= 6) {
                            panels[fields[0]] =
                                PanelState(
                                    panelId = fields[0],
                                    visible = fields[1] == "1",
                                    pinned = fields[2] == "1",
                                    width = fields[3].toDoubleOrNull() ?: 280.0,
                                    height = fields[4].toDoubleOrNull() ?: 200.0,
                                    floating = fields[5] == "1",
                                )
                        }
                    }
                }
            }
            return DesktopWorkspaceState(
                layout = layout,
                panels = panels,
                activePanelId = active,
                presetId = presetId,
                leftCollapsed = left,
                rightCollapsed = right,
                bottomCollapsed = bottom,
            )
        }
    }
}

/**
 * Drop zone preview while dragging a panel over a region.
 */
public enum class DockDropZone { LEFT, RIGHT, TOP, BOTTOM, CENTER_TAB, NONE }

/**
 * Computes dock drop zones from pointer position inside a region.
 */
public object DockDragPreview {
    /**
     * Zone for [pointerX], [pointerY] inside a region of [width] by [height].
     * Edge bands take a quarter of the smaller dimension; center tabs the panel.
     */
    public fun zoneAt(
        pointerX: Double,
        pointerY: Double,
        width: Double,
        height: Double,
    ): DockDropZone {
        if (pointerX < 0.0 || pointerY < 0.0 || pointerX > width || pointerY > height) {
            return DockDropZone.NONE
        }
        val bandX = width * 0.25
        val bandY = height * 0.25
        val distances =
            listOf(
                DockDropZone.LEFT to pointerX,
                DockDropZone.RIGHT to (width - pointerX),
                DockDropZone.TOP to pointerY,
                DockDropZone.BOTTOM to (height - pointerY),
            )
        val nearest = distances.minByOrNull { it.second } ?: return DockDropZone.CENTER_TAB
        val inBand =
            when (nearest.first) {
                DockDropZone.LEFT, DockDropZone.RIGHT -> nearest.second <= bandX
                else -> nearest.second <= bandY
            }
        return if (inBand) nearest.first else DockDropZone.CENTER_TAB
    }

    /**
     * Preview rect fractions for a zone: left, top, width, height in 0..1.
     */
    public fun previewFractions(zone: DockDropZone): List<Double> =
        when (zone) {
            DockDropZone.LEFT -> listOf(0.0, 0.0, 0.5, 1.0)
            DockDropZone.RIGHT -> listOf(0.5, 0.0, 0.5, 1.0)
            DockDropZone.TOP -> listOf(0.0, 0.0, 1.0, 0.5)
            DockDropZone.BOTTOM -> listOf(0.0, 0.5, 1.0, 0.5)
            DockDropZone.CENTER_TAB -> listOf(0.0, 0.0, 1.0, 1.0)
            DockDropZone.NONE -> listOf(0.0, 0.0, 0.0, 0.0)
        }

    /**
     * Apply a drop of [panelId] onto [targetPanelId] in [zone].
     */
    public fun applyDrop(
        layout: LayoutNode,
        panelId: String,
        targetPanelId: String,
        zone: DockDropZone,
    ): LayoutNode =
        when (zone) {
            DockDropZone.NONE -> {
                layout
            }

            DockDropZone.CENTER_TAB -> {
                DockLayout.movePanel(layout, panelId, targetPanelId, DockSide.CENTER)
            }

            DockDropZone.LEFT -> {
                DockLayout.movePanel(layout, panelId, targetPanelId, DockSide.LEFT)
            }

            DockDropZone.RIGHT -> {
                DockLayout.movePanel(layout, panelId, targetPanelId, DockSide.RIGHT)
            }

            DockDropZone.TOP -> {
                DockLayout.movePanel(layout, panelId, targetPanelId, DockSide.TOP)
            }

            DockDropZone.BOTTOM -> {
                DockLayout.movePanel(layout, panelId, targetPanelId, DockSide.BOTTOM)
            }
        }
}

/**
 * Focus traversal across visible panels.
 */
public object PanelFocus {
    /**
     * Focus order: visible panels in layout traversal order.
     */
    public fun order(
        layout: LayoutNode,
        state: DesktopWorkspaceState,
    ): List<String> = DockLayout.visiblePanels(layout).filter { state.stateOf(it).visible }

    /**
     * Next panel to focus after [current], cyclically.
     */
    public fun next(
        layout: LayoutNode,
        state: DesktopWorkspaceState,
        current: String?,
    ): String? {
        val order = order(layout, state)
        if (order.isEmpty()) return null
        val index = order.indexOf(current)
        return order[(index + 1).mod(order.size)]
    }

    /**
     * Previous panel to focus before [current], cyclically.
     */
    public fun previous(
        layout: LayoutNode,
        state: DesktopWorkspaceState,
        current: String?,
    ): String? {
        val order = order(layout, state)
        if (order.isEmpty()) return null
        val index = order.indexOf(current)
        return order[(index - 1).mod(order.size)]
    }
}

/**
 * Monitor bounds in virtual desktop coordinates.
 */
public data class MonitorBounds(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val scaleFactor: Double = 1.0,
    val primary: Boolean = false,
) {
    /**
     * Right edge.
     */
    val right: Double get() = x + width

    /**
     * Bottom edge.
     */
    val bottom: Double get() = y + height

    /**
     * Whether a point lies on this monitor.
     */
    public fun contains(
        px: Double,
        py: Double,
    ): Boolean = px >= x && px <= right && py >= y && py <= bottom

    /**
     * Overlap area with a window rect.
     */
    public fun overlapArea(
        wx: Double,
        wy: Double,
        ww: Double,
        wh: Double,
    ): Double {
        val overlapWidth = min(right, wx + ww) - max(x, wx)
        val overlapHeight = min(bottom, wy + wh) - max(y, wy)
        return if (overlapWidth > 0.0 && overlapHeight > 0.0) {
            overlapWidth * overlapHeight
        } else {
            0.0
        }
    }
}

/**
 * Persisted window placement.
 */
public data class WindowPlacement(
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val maximized: Boolean = false,
)

/**
 * Restores window placement safely across monitor changes.
 */
public object WindowPlacementPolicy {
    /**
     * Clamp [placement] onto the monitor it overlaps most; when it overlaps
     * none, center it on the primary monitor at a sane size.
     */
    public fun restore(
        placement: WindowPlacement,
        monitors: List<MonitorBounds>,
    ): WindowPlacement {
        if (monitors.isEmpty()) return placement
        val best =
            monitors.maxByOrNull {
                it.overlapArea(placement.x, placement.y, placement.width, placement.height)
            }
        val primary = monitors.firstOrNull { it.primary } ?: monitors.first()
        if (best == null ||
            best.overlapArea(placement.x, placement.y, placement.width, placement.height) <= 0.0
        ) {
            val width = min(placement.width, primary.width * 0.9).coerceAtLeast(640.0)
            val height = min(placement.height, primary.height * 0.9).coerceAtLeast(480.0)
            return WindowPlacement(
                x = primary.x + (primary.width - width) / 2.0,
                y = primary.y + (primary.height - height) / 2.0,
                width = width,
                height = height,
                maximized = placement.maximized,
            )
        }
        val width = min(placement.width, best.width).coerceAtLeast(640.0)
        val height = min(placement.height, best.height).coerceAtLeast(480.0)
        return WindowPlacement(
            x = placement.x.coerceIn(best.x, max(best.x, best.right - width)),
            y = placement.y.coerceIn(best.y, max(best.y, best.bottom - height)),
            width = width,
            height = height,
            maximized = placement.maximized,
        )
    }

    /**
     * Snap a window edge to monitor edges within [threshold].
     */
    public fun snapped(
        placement: WindowPlacement,
        monitor: MonitorBounds,
        threshold: Double = 16.0,
    ): WindowPlacement {
        var x = placement.x
        var y = placement.y
        if (kotlin.math.abs(x - monitor.x) <= threshold) x = monitor.x
        if (kotlin.math.abs(x + placement.width - monitor.right) <= threshold) {
            x = monitor.right - placement.width
        }
        if (kotlin.math.abs(y - monitor.y) <= threshold) y = monitor.y
        if (kotlin.math.abs(y + placement.height - monitor.bottom) <= threshold) {
            y = monitor.bottom - placement.height
        }
        return placement.copy(x = x, y = y)
    }

    /**
     * Half-screen tile placement on [monitor].
     */
    public fun tile(
        monitor: MonitorBounds,
        side: DockSide,
    ): WindowPlacement =
        when (side) {
            DockSide.LEFT -> {
                WindowPlacement(
                    monitor.x,
                    monitor.y,
                    monitor.width / 2.0,
                    monitor.height,
                )
            }

            DockSide.RIGHT -> {
                WindowPlacement(
                    monitor.x + monitor.width / 2.0,
                    monitor.y,
                    monitor.width / 2.0,
                    monitor.height,
                )
            }

            else -> {
                WindowPlacement(monitor.x, monitor.y, monitor.width, monitor.height, maximized = true)
            }
        }
}

/**
 * Responsive rules deciding which panels survive narrow windows.
 */
public object PanelResponsive {
    /**
     * Panels to auto-hide at [windowWidth], least essential first.
     */
    public fun autoHide(
        windowWidth: Double,
        layout: LayoutNode,
    ): List<String> {
        val visible = DockLayout.visiblePanels(layout)
        val essential = setOf("canvas", "preview", "inspector", "layers")
        return when {
            windowWidth >= 1400.0 -> emptyList()
            windowWidth >= 1100.0 -> visible.filter { it in setOf("console", "problems", "history") }
            windowWidth >= 800.0 -> visible.filter { it !in essential }
            else -> visible.filter { it != "canvas" && it != "preview" }
        }
    }

    /**
     * Whether the bottom panel area should overlay instead of split.
     */
    public fun bottomOverlays(windowHeight: Double): Boolean = windowHeight < 640.0

    /**
     * Suggested left panel width for [windowWidth].
     */
    public fun leftWidth(windowWidth: Double): Double = (windowWidth * 0.2).coerceIn(200.0, 360.0)

    /**
     * Suggested right panel width for [windowWidth].
     */
    public fun rightWidth(windowWidth: Double): Double = (windowWidth * 0.24).coerceIn(240.0, 420.0)
}

/**
 * Difference between two dock layouts.
 */
public data class LayoutDiff(
    val addedPanels: List<String>,
    val removedPanels: List<String>,
    val movedPanels: List<String>,
) {
    /**
     * Whether the layouts place the same panels in the same order.
     */
    val isEmpty: Boolean
        get() = addedPanels.isEmpty() && removedPanels.isEmpty() && movedPanels.isEmpty()
}

/**
 * Layout comparison, toggling and preset update merging.
 */
public object LayoutOperations {
    /**
     * Diff [before] against [after] by panel presence and traversal order.
     */
    public fun diff(
        before: LayoutNode,
        after: LayoutNode,
    ): LayoutDiff {
        val beforeIds = DockLayout.panelIds(before)
        val afterIds = DockLayout.panelIds(after)
        val added = afterIds.filter { it !in beforeIds }
        val removed = beforeIds.filter { it !in afterIds }
        val commonBefore = beforeIds.filter { it in afterIds }
        val commonAfter = afterIds.filter { it in beforeIds }
        val moved =
            commonAfter.filterIndexed { index, id ->
                commonBefore.getOrNull(index) != id
            }
        return LayoutDiff(added, removed, moved.distinct())
    }

    /**
     * Toggle [panelId]: remove it when present, otherwise dock it beside
     * [anchorPanelId] on its home side, or tab it when no anchor exists.
     */
    public fun togglePanel(
        layout: LayoutNode,
        panelId: String,
        anchorPanelId: String?,
    ): LayoutNode {
        if (DockLayout.contains(layout, panelId)) {
            return DockLayout.remove(layout, panelId) ?: layout
        }
        val home = PanelCatalog.byId(panelId)?.homeSide ?: DockSide.RIGHT
        val anchor =
            anchorPanelId?.takeIf { DockLayout.contains(layout, it) }
                ?: DockLayout.panelIds(layout).firstOrNull()
                ?: return LayoutNode.Leaf(panelId)
        return if (home == DockSide.CENTER || home == DockSide.FLOATING) {
            DockLayout.addTab(layout, anchor, panelId)
        } else {
            DockLayout.split(layout, anchor, panelId, home, fraction = 0.25)
        }
    }

    /**
     * Merge a preset update into a user layout: panels the preset added are
     * tabbed next to the first panel; user removals stay removed.
     */
    public fun mergePresetUpdate(
        userLayout: LayoutNode,
        oldPreset: LayoutNode,
        newPreset: LayoutNode,
    ): LayoutNode {
        val oldIds = DockLayout.panelIds(oldPreset).toSet()
        val newIds = DockLayout.panelIds(newPreset)
        var result = userLayout
        for (id in newIds) {
            if (id in oldIds) continue
            if (DockLayout.contains(result, id)) continue
            val anchor = DockLayout.panelIds(result).firstOrNull() ?: continue
            result = DockLayout.addTab(result, anchor, id)
        }
        return result
    }

    /**
     * Panels of [layout] grouped by their home side.
     */
    public fun panelsByHomeSide(layout: LayoutNode): Map<DockSide, List<String>> =
        DockLayout.panelIds(layout).groupBy { id ->
            PanelCatalog.byId(id)?.homeSide ?: DockSide.CENTER
        }
}

/**
 * Divider drag model for split resizing.
 */
public data class DividerDrag(
    val orientation: SplitOrientation,
    val startFraction: Double,
    val totalSize: Double,
    val firstMin: Double = 160.0,
    val secondMin: Double = 160.0,
) {
    /**
     * Fraction after dragging the divider by [delta] pixels.
     */
    public fun fractionAfter(delta: Double): Double {
        if (totalSize <= 0.0) return startFraction
        val requested = startFraction + delta / totalSize
        return DockLayout.resizeFraction(requested, totalSize, firstMin, secondMin)
    }

    /**
     * Whether dragging by [delta] hits a minimum size limit.
     */
    public fun hitsLimit(delta: Double): Boolean {
        if (totalSize <= 0.0) return false
        val requested = startFraction + delta / totalSize
        return requested < firstMin / totalSize ||
            requested > 1.0 - secondMin / totalSize
    }

    /**
     * Snap the fraction to common stops when close.
     */
    public fun snappedFraction(
        delta: Double,
        stops: List<Double> = listOf(0.25, 0.5, 0.75),
    ): Double {
        val fraction = fractionAfter(delta)
        val stop = stops.minByOrNull { kotlin.math.abs(it - fraction) }
        return if (stop != null && kotlin.math.abs(stop - fraction) <= 0.02) {
            stop
        } else {
            fraction
        }
    }
}

/**
 * Tab strip overflow calculation.
 */
public object TabOverflow {
    /**
     * How many tabs of [tabWidth] fit in [availableWidth], reserving room
     * for an overflow button when not all fit.
     */
    public fun visibleCount(
        tabCount: Int,
        tabWidth: Double,
        availableWidth: Double,
        overflowButtonWidth: Double = 36.0,
    ): Int {
        if (tabCount == 0 || tabWidth <= 0.0) return 0
        val allFit = tabCount * tabWidth <= availableWidth
        if (allFit) return tabCount
        val usable = max(0.0, availableWidth - overflowButtonWidth)
        return (usable / tabWidth).toInt().coerceIn(0, tabCount)
    }

    /**
     * Tab ids hidden in overflow, keeping the active tab visible.
     */
    public fun overflowTabs(
        panelIds: List<String>,
        activeId: String?,
        tabWidth: Double,
        availableWidth: Double,
    ): List<String> {
        val visible = visibleCount(panelIds.size, tabWidth, availableWidth)
        if (visible >= panelIds.size) return emptyList()
        val head = panelIds.take(visible).toMutableList()
        if (activeId != null && activeId in panelIds && activeId !in head) {
            if (head.isNotEmpty()) head[head.lastIndex] = activeId
        }
        return panelIds.filter { it !in head }
    }

    /**
     * Shrunk tab width so all tabs fit, floored at [minTabWidth].
     */
    public fun shrunkTabWidth(
        tabCount: Int,
        availableWidth: Double,
        preferredWidth: Double,
        minTabWidth: Double = 72.0,
    ): Double {
        if (tabCount == 0) return preferredWidth
        val fitted = availableWidth / tabCount
        return min(preferredWidth, max(minTabWidth, fitted))
    }
}

/**
 * Floating panel stacking order.
 */
public class FloatingPanels {
    private val order = mutableListOf<String>()

    /**
     * Floating panel ids back to front.
     */
    public fun stackingOrder(): List<String> = order.toList()

    /**
     * Float [panelId] on top of the stack.
     */
    public fun float(panelId: String) {
        order.remove(panelId)
        order += panelId
    }

    /**
     * Bring [panelId] to the front.
     */
    public fun bringToFront(panelId: String) {
        if (panelId in order) float(panelId)
    }

    /**
     * Dock [panelId] back, removing it from the floating stack.
     */
    public fun dock(panelId: String) {
        order.remove(panelId)
    }

    /**
     * Topmost floating panel, or null.
     */
    public fun topmost(): String? = order.lastOrNull()

    /**
     * Z index of [panelId], or -1 when docked.
     */
    public fun zIndex(panelId: String): Int = order.indexOf(panelId)
}

/**
 * Panel header actions available for a panel in a layout.
 */
public object PanelActions {
    /**
     * Action ids for [panelId] given its definition and placement.
     */
    public fun actionsFor(
        panelId: String,
        floating: Boolean,
    ): List<String> {
        val def = PanelCatalog.byId(panelId)
        val actions = mutableListOf<String>()
        if (def?.floatable == true && !floating) actions += "float"
        if (floating) actions += "dock"
        actions += "moveToLeft"
        actions += "moveToRight"
        actions += "moveToBottom"
        if (def?.closable == true) actions += "close"
        return actions
    }

    /**
     * Whether [panelId] can be closed without leaving an empty layout.
     */
    public fun canClose(
        layout: LayoutNode,
        panelId: String,
    ): Boolean {
        val def = PanelCatalog.byId(panelId) ?: return false
        if (!def.closable) return false
        return DockLayout.panelIds(layout).size > 1
    }
}
