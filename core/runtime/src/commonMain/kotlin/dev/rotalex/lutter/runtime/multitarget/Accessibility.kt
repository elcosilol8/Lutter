package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtId

/**
 * Semantic accessibility tree derived from the placed tree.
 * Hosts map roles, labels, values and actions onto platform
 * accessibility APIs. Decorative nodes are pruned, interactive
 * containers merge descendant text into one label, and traversal
 * order follows reading order.
 *
 * Accessibility roles, named after the web and platform vocabularies.
 */
public enum class MtA11yRole {
    None,
    Text,
    Button,
    Link,
    Image,
    TextBox,
    Switch,
    Checkbox,
    Radio,
    Slider,
    ProgressBar,
    List,
    ListItem,
    Tab,
    TabList,
    Toolbar,
    Dialog,
    Heading,
    Separator,
    Grid,
    Group,
    Status,
    Alert,
    Menu,
    MenuItem,
}

/**
 * Actions an accessibility node advertises to assistive tech.
 */
public enum class MtA11yAction {
    Click,
    LongClick,
    Focus,
    ScrollForward,
    ScrollBackward,
    Increment,
    Decrement,
    Expand,
    Collapse,
    Dismiss,
    SetText,
}

/**
 * State flags carried by an accessibility node.
 */
public data class MtA11yState(
    public val enabled: Boolean = true,
    public val checked: Boolean? = null,
    public val selected: Boolean = false,
    public val expanded: Boolean? = null,
    public val focused: Boolean = false,
    public val heading: Boolean = false,
    public val liveRegion: Boolean = false,
)

/**
 * One node of the semantic tree.
 */
public data class MtA11yNode(
    public val id: MtId,
    public val role: MtA11yRole,
    public val label: String,
    public val hint: String = "",
    public val value: String = "",
    public val state: MtA11yState = MtA11yState(),
    public val rect: MtRect = MtRect.Zero,
    public val actions: List<MtA11yAction> = emptyList(),
    public val children: List<MtA11yNode> = emptyList(),
) {
    /**
     * True when assistive tech should stop on this node.
     */
    public val isFocusable: Boolean
        get() =
            role != MtA11yRole.None &&
                role != MtA11yRole.Group &&
                (label.isNotEmpty() || value.isNotEmpty() || actions.isNotEmpty())

    /**
     * Spoken description: label, value, role and state.
     */
    public fun spokenDescription(): String {
        val parts = mutableListOf<String>()
        if (label.isNotEmpty()) parts += label
        if (value.isNotEmpty()) parts += value
        if (state.checked != null) parts += if (state.checked) "checked" else "not checked"
        if (state.selected) parts += "selected"
        if (!state.enabled) parts += "disabled"
        parts += role.name.lowercase()
        if (hint.isNotEmpty()) parts += hint
        return parts.joinToString(", ")
    }

    /**
     * Depth-first walk including this node.
     */
    public fun walk(visit: (MtA11yNode) -> Unit) {
        visit(this)
        for (child in children) child.walk(visit)
    }

    /**
     * All semantic nodes depth-first.
     */
    public fun flatten(): List<MtA11yNode> {
        val out = mutableListOf<MtA11yNode>()
        walk { out += it }
        return out
    }

    /**
     * Focusable nodes in traversal order.
     */
    public fun focusOrder(): List<MtA11yNode> = flatten().filter { it.isFocusable }

    /**
     * Text dump for golden tests and debugging.
     */
    public fun dump(): String {
        val out = StringBuilder()

        fun render(
            node: MtA11yNode,
            depth: Int,
        ) {
            repeat(depth) { out.append("  ") }
            out.append(node.role.name)
            if (node.label.isNotEmpty()) out.append(" \"").append(node.label).append("\"")
            if (node.value.isNotEmpty()) out.append(" = ").append(node.value)
            if (node.actions.isNotEmpty()) {
                out.append(" [").append(node.actions.joinToString(",") { it.name }).append("]")
            }
            out.append('\n')
            for (child in node.children) render(child, depth + 1)
        }
        render(this, 0)
        return out.toString().trimEnd()
    }
}

/**
 * Builds the semantic tree from a placed tree. Focus and
 * pressed state come from the runtime interaction state.
 */
public class MtA11yBuilder(
    public val focusedId: MtId? = null,
) {
    /**
     * Role for a node kind, refined by props.
     */
    public fun roleFor(node: MtResolvedNode): MtA11yRole {
        node.text("role").takeIf { it.isNotEmpty() }?.let { explicit ->
            MtA11yRole.entries
                .firstOrNull {
                    it.name.equals(explicit, ignoreCase = true)
                }?.let { return it }
        }
        if (node.kind == "Text" && node.bool("heading")) return MtA11yRole.Heading
        if (node.kind == "Button" && node.hasProp("route")) return MtA11yRole.Link
        if (node.kind == "Chip" && node.hasProp("selected")) return MtA11yRole.Tab
        if (node.kind == "Checkbox" && node.text("variant") == "radio") return MtA11yRole.Radio
        return when (node.kind) {
            "Column" -> MtA11yRole.Group
            "Row" -> MtA11yRole.Group
            "Box" -> MtA11yRole.Group
            "Text" -> MtA11yRole.Text
            "Button" -> MtA11yRole.Button
            "Image" -> MtA11yRole.Image
            "Icon" -> MtA11yRole.Image
            "TextField" -> MtA11yRole.TextBox
            "Switch" -> MtA11yRole.Switch
            "Checkbox" -> MtA11yRole.Checkbox
            "Slider" -> MtA11yRole.Slider
            "Card" -> MtA11yRole.Group
            "List" -> MtA11yRole.List
            "ListItem" -> MtA11yRole.ListItem
            "TopBar" -> MtA11yRole.Toolbar
            "BottomBar" -> MtA11yRole.TabList
            "Tabs" -> MtA11yRole.TabList
            "Chip" -> MtA11yRole.Button
            "Fab" -> MtA11yRole.Button
            "Dialog" -> MtA11yRole.Dialog
            "Spacer" -> MtA11yRole.None
            "Divider" -> MtA11yRole.Separator
            "Progress" -> MtA11yRole.ProgressBar
            "Avatar" -> MtA11yRole.Image
            "Badge" -> MtA11yRole.Status
            "Scaffold" -> MtA11yRole.Group
            "Scroll" -> MtA11yRole.Group
            "Grid" -> MtA11yRole.Grid
            "ComponentInstance" -> MtA11yRole.Group
            "Conditional" -> MtA11yRole.Group
            "Repeat" -> MtA11yRole.Group
            else -> MtA11yRole.Group
        }
    }

    /**
     * Label for a node: explicit content description wins,
     *     then the kind label prop, then merged descendant text for
     *     interactive containers.
     */
    public fun labelFor(placed: MtPlacedNode): String {
        val node = placed.node
        val explicit = node.text("contentDescription")
        if (explicit.isNotEmpty()) return explicit
        val labelProp = node.spec.labelProp
        if (labelProp.isNotEmpty()) {
            val fromProp = node.text(labelProp)
            if (fromProp.isNotEmpty()) return fromProp
        }
        if (node.text("label").isNotEmpty()) return node.text("label")
        if (node.spec.interactive || node.kind == "Card" || node.kind == "ListItem") {
            val merged = mergedText(placed)
            if (merged.isNotEmpty()) return merged
        }
        return ""
    }

    private fun mergedText(placed: MtPlacedNode): String {
        val parts = mutableListOf<String>()

        fun collect(current: MtPlacedNode) {
            for (child in current.children) {
                if (child.kind == "Text") {
                    val text = child.node.text("text")
                    if (text.isNotEmpty()) parts += text
                } else if (!child.node.spec.interactive) {
                    collect(child)
                }
            }
        }
        collect(placed)
        return parts.joinToString(", ")
    }

    /**
     * Value description for ranged and toggle controls.
     */
    public fun valueFor(node: MtResolvedNode): String =
        when (node.kind) {
            "Slider", "Progress" -> {
                val min = node.number("min", 0.0)
                val max = node.number("max", 1.0)
                val value = node.number("value", 0.0)
                val fraction = if (max > min) (value - min) / (max - min) else 0.0
                formatMtNumber(kotlin.math.round(fraction * 100.0)) + "%"
            }

            "TextField" -> {
                node.text("value")
            }

            "Badge" -> {
                node.text("text")
            }

            "Tabs", "BottomBar" -> {
                val selected = node.number("selectedIndex", 0.0).toInt()
                "tab " + (selected + 1) + " of " + node.visibleChildren().size
            }

            else -> {
                ""
            }
        }

    /**
     * Actions advertised for a node.
     */
    public fun actionsFor(placed: MtPlacedNode): List<MtA11yAction> {
        val node = placed.node
        if (!node.enabled) return emptyList()
        val actions = mutableListOf<MtA11yAction>()
        if (node.spec.interactive || node.onClick.isNotEmpty()) {
            actions += MtA11yAction.Click
            actions += MtA11yAction.Focus
        }
        if (node.hasProp("onLongPress")) actions += MtA11yAction.LongClick
        when (node.kind) {
            "Slider" -> {
                actions += MtA11yAction.Increment
                actions += MtA11yAction.Decrement
            }

            "TextField" -> {
                actions += MtA11yAction.SetText
            }

            "Scroll", "List", "Grid" -> {
                if (placed.canScrollDown || placed.canScrollRight) {
                    actions += MtA11yAction.ScrollForward
                }
                if (placed.scrollOffset.x > 0.0 || placed.scrollOffset.y > 0.0) {
                    actions += MtA11yAction.ScrollBackward
                }
            }

            "Dialog" -> {
                actions += MtA11yAction.Dismiss
            }
        }
        if (node.hasProp("expanded")) {
            actions += if (node.bool("expanded")) MtA11yAction.Collapse else MtA11yAction.Expand
        }
        return actions
    }

    /**
     * Builds the semantic tree. Returns null for decorative
     *     subtrees so parents can prune them.
     */
    public fun build(placed: MtPlacedNode): MtA11yNode? {
        val node = placed.node
        if (!node.visible) return null
        if (node.bool("decorative")) return null
        val role = roleFor(node)
        if (role == MtA11yRole.None) return null
        val label = labelFor(placed)
        val mergeChildren =
            (node.spec.interactive || node.kind == "ListItem") &&
                label.isNotEmpty()
        val children =
            if (mergeChildren) {
                placed.children
                    .filter { it.node.spec.interactive }
                    .mapNotNull { build(it) }
            } else {
                placed.children.mapNotNull { build(it) }
            }
        val isGroup = role == MtA11yRole.Group
        if (isGroup && label.isEmpty() && children.size == 1) {
            return children[0]
        }
        if (isGroup && label.isEmpty() && children.isEmpty()) return null
        return MtA11yNode(
            id = placed.id,
            role = role,
            label = label,
            hint = node.text("hint"),
            value = valueFor(node),
            state =
                MtA11yState(
                    enabled = node.enabled,
                    checked =
                        when (node.kind) {
                            "Switch", "Checkbox" -> node.bool("checked")
                            else -> null
                        },
                    selected = node.bool("selected"),
                    expanded = if (node.hasProp("expanded")) node.bool("expanded") else null,
                    focused = focusedId == placed.id,
                    heading = role == MtA11yRole.Heading,
                    liveRegion = node.bool("liveRegion") || node.kind == "Badge",
                ),
            rect = placed.rect,
            actions = actionsFor(placed),
            children = children,
        )
    }

    /**
     * Builds or returns an empty group for a decorative root.
     */
    public fun buildOrEmpty(placed: MtPlacedNode): MtA11yNode =
        build(placed) ?: MtA11yNode(placed.id, MtA11yRole.Group, "", rect = placed.rect)
}

/**
 * One accessibility problem found by [MtA11yChecker].
 */
public data class MtA11yProblem(
    public val code: String,
    public val nodeId: MtId,
    public val message: String,
)

/**
 * Static accessibility checks over a placed tree: missing
 * labels, small touch targets, duplicate labels and unlabeled
 * images. Contrast is checked at the theme level.
 */
public object MtA11yChecker {
    /**
     * Runs every check and returns problems in tree order.
     */
    public fun check(root: MtPlacedNode): List<MtA11yProblem> {
        val problems = mutableListOf<MtA11yProblem>()
        val builder = MtA11yBuilder()
        val labels = mutableMapOf<String, MtId>()
        for (placed in root.flatten()) {
            val node = placed.node
            if (!node.visible || node.bool("decorative")) continue
            val label = builder.labelFor(placed)
            if (node.spec.interactive && label.isEmpty()) {
                problems +=
                    MtA11yProblem(
                        "missing-label",
                        placed.id,
                        node.kind + " has no accessibility label",
                    )
            }
            if ((node.kind == "Image" || node.kind == "Icon" || node.kind == "Avatar") &&
                label.isEmpty()
            ) {
                problems +=
                    MtA11yProblem(
                        "unlabeled-image",
                        placed.id,
                        node.kind + " needs a content description or decorative flag",
                    )
            }
            val minTarget = node.spec.minTouchTarget
            if (minTarget > 0.0 &&
                (placed.rect.width < minTarget || placed.rect.height < minTarget)
            ) {
                problems +=
                    MtA11yProblem(
                        "small-touch-target",
                        placed.id,
                        node.kind + " target " + formatMtNumber(placed.rect.width) + "x" +
                            formatMtNumber(placed.rect.height) + " below " +
                            formatMtNumber(minTarget),
                    )
            }
            if (node.spec.interactive && label.isNotEmpty()) {
                val previous = labels[label]
                if (previous != null && previous != placed.id) {
                    problems +=
                        MtA11yProblem(
                            "duplicate-label",
                            placed.id,
                            "Label '" + label + "' also used by " + previous.value,
                        )
                } else {
                    labels[label] = placed.id
                }
            }
            if (node.kind == "TextField" &&
                node.text("label").isEmpty() &&
                node.text("placeholder").isEmpty()
            ) {
                problems +=
                    MtA11yProblem(
                        "unlabeled-field",
                        placed.id,
                        "TextField needs a label or placeholder",
                    )
            }
            if (node.kind == "Slider" && node.number("max", 1.0) <= node.number("min", 0.0)) {
                problems +=
                    MtA11yProblem(
                        "bad-range",
                        placed.id,
                        "Slider max must exceed min",
                    )
            }
        }
        return problems
    }
}

/**
 * Queue of announcements for assistive technology. Polite
 * announcements wait; assertive ones jump the queue.
 */
public class MtAnnouncer {
    private val queue = mutableListOf<Pair<String, Boolean>>()

    /**
     * Enqueues an announcement.
     */
    public fun announce(
        text: String,
        assertive: Boolean = false,
    ) {
        if (text.isBlank()) return
        if (assertive) queue.add(0, text to true) else queue += text to false
    }

    /**
     * Next announcement to speak, removing it.
     */
    public fun next(): String? = if (queue.isEmpty()) null else queue.removeAt(0).first

    /**
     * All pending announcements in speak order, clearing the queue.
     */
    public fun drain(): List<String> {
        val out = queue.map { it.first }
        queue.clear()
        return out
    }

    /**
     * Pending announcement count.
     */
    public val pending: Int get() = queue.size
}

/**
 * Focus traversal over the semantic tree with wrap-around,
 * used by keyboard and switch access navigation.
 */
public class MtA11yFocusTraversal(
    private val root: MtA11yNode,
) {
    private var index: Int = -1

    /**
     * Focusable nodes in order.
     */
    public fun order(): List<MtA11yNode> = root.focusOrder()

    /**
     * Currently focused node, or null before traversal starts.
     */
    public fun current(): MtA11yNode? = order().getOrNull(index)

    /**
     * Moves to the next focusable node, wrapping at the end.
     */
    public fun next(): MtA11yNode? {
        val nodes = order()
        if (nodes.isEmpty()) return null
        index = (index + 1) % nodes.size
        return nodes[index]
    }

    /**
     * Moves to the previous focusable node, wrapping at the start.
     */
    public fun previous(): MtA11yNode? {
        val nodes = order()
        if (nodes.isEmpty()) return null
        index = if (index <= 0) nodes.size - 1 else index - 1
        return nodes[index]
    }

    /**
     * Jumps focus to a node id when it is focusable.
     */
    public fun focus(id: MtId): Boolean {
        val found = order().indexOfFirst { it.id == id }
        if (found < 0) return false
        index = found
        return true
    }
}
