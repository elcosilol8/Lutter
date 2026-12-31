package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtRect

/**
 * State flags on a semantics node.
 */
public data class DpSemanticsState(
    public val enabled: Boolean = true,
    public val checked: Boolean? = null,
    public val selected: Boolean = false,
    public val expanded: Boolean? = null,
    public val focused: Boolean = false,
    public val headingLevel: Int = 0,
    public val liveRegion: DpLiveRegion = DpLiveRegion.Off,
    public val valuePercent: Double? = null,
    public val valueMin: Double? = null,
    public val valueMax: Double? = null,
    public val valueNow: Double? = null,
    public val invalid: Boolean = false,
    public val required: Boolean = false,
    public val readOnly: Boolean = false,
    public val busy: Boolean = false,
)

/**
 * Live region politeness.
 */
public enum class DpLiveRegion {
    Off,
    Polite,
    Assertive,
}

/**
 * Semantics roles, mirroring platform accessibility roles.
 */
public enum class DpSemanticsRole {
    Button,
    Link,
    Text,
    Heading,
    Image,
    Checkbox,
    Radio,
    Switch,
    Slider,
    ProgressBar,
    TextField,
    Tab,
    TabList,
    List,
    ListItem,
    Menu,
    MenuItem,
    Dialog,
    Alert,
    Status,
    Toolbar,
    Grid,
    GridCell,
    Tree,
    TreeItem,
    Separator,
    Group,
    None,
    ;

    /**
     * True when the role is directly interactive.
     */
    public val isInteractive: Boolean
        get() =
            this in
                setOf(
                    Button,
                    Checkbox,
                    GridCell,
                    Link,
                    MenuItem,
                    Radio,
                    Slider,
                    Switch,
                    Tab,
                    TextField,
                    TreeItem,
                )

    /**
     * True when the role carries a checked state.
     */
    public val isCheckable: Boolean
        get() = this in setOf(Checkbox, Radio, Switch)

    /**
     * True when the role carries a numeric range.
     */
    public val isRange: Boolean
        get() = this in setOf(ProgressBar, Slider)

    /**
     * True when assistive tech should stop on this role by default.
     */
    public val isFocusableByDefault: Boolean
        get() = isInteractive || this == Heading || this == Text || this == Image
}

/**
 * Actions a semantics node can advertise.
 */
public enum class DpSemanticsAction {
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
    Select,
    Copy,
    Paste,
    Cut,
}

/**
 * One node of the semantics tree presented to assistive technology.
 */
public data class DpSemanticsNode(
    public val id: String,
    public val role: DpSemanticsRole = DpSemanticsRole.None,
    public val label: String = "",
    public val hint: String = "",
    public val value: String = "",
    public val state: DpSemanticsState = DpSemanticsState(),
    public val rect: MtRect = MtRect.Zero,
    public val actions: List<DpSemanticsAction> = emptyList(),
    public val children: List<DpSemanticsNode> = emptyList(),
    public val mergeDescendants: Boolean = false,
    public val importantForAccessibility: Boolean = true,
    public val traversalIndex: Int? = null,
) {
    /**
     * True when assistive tech should stop here.
     */
    public val isFocusable: Boolean
        get() =
            importantForAccessibility &&
                (role.isFocusableByDefault || actions.isNotEmpty()) &&
                (label.isNotEmpty() || value.isNotEmpty() || actions.isNotEmpty())

    /**
     * Spoken description: label, value, role and state combined the
     * way screen readers announce a node.
     */
    public fun spokenDescription(): String {
        val parts = mutableListOf<String>()
        if (label.isNotEmpty()) parts += label
        if (value.isNotEmpty()) parts += value
        state.valuePercent?.let {
            parts += kotlin.math
                .round(it * 100)
                .toInt()
                .toString() + "%"
        }
        if (role != DpSemanticsRole.None && role != DpSemanticsRole.Text) {
            parts += role.name.lowercase()
        }
        state.checked?.let { parts += if (it) "checked" else "not checked" }
        if (state.selected) parts += "selected"
        state.expanded?.let { parts += if (it) "expanded" else "collapsed" }
        if (!state.enabled) parts += "disabled"
        if (state.invalid) parts += "invalid"
        if (state.required) parts += "required"
        if (hint.isNotEmpty()) parts += hint
        return parts.joinToString(", ")
    }

    /**
     * Finds a descendant (or self) by id.
     */
    public fun find(id: String): DpSemanticsNode? {
        if (this.id == id) return this
        for (child in children) child.find(id)?.let { return it }
        return null
    }

    /**
     * All nodes in preorder.
     */
    public fun flatten(): List<DpSemanticsNode> = listOf(this) + children.flatMap { it.flatten() }
}

/**
 * Builder for semantics trees with merging: a node marked
 * mergeDescendants absorbs descendant labels and actions into one
 * focusable unit (the list-item pattern), and unimportant subtrees
 * are pruned.
 */
public object DpSemanticsBuilder {
    /**
     * Builds the effective tree: prunes unimportant nodes (lifting
     * their important children), merges marked subtrees, and drops
     * empty group nodes.
     */
    public fun build(root: DpSemanticsNode): DpSemanticsNode? {
        if (!root.importantForAccessibility) {
            val lifted = root.children.mapNotNull { build(it) }
            return when {
                lifted.isEmpty() -> {
                    null
                }

                lifted.size == 1 -> {
                    lifted.first()
                }

                else -> {
                    root.copy(
                        role = DpSemanticsRole.Group,
                        importantForAccessibility = true,
                        children = lifted,
                    )
                }
            }
        }
        if (root.mergeDescendants) {
            val descendants = root.children.flatMap { it.flatten() }
            val labels =
                (listOf(root.label) + descendants.map { it.label })
                    .filter { it.isNotEmpty() }
            val values = descendants.map { it.value }.filter { it.isNotEmpty() }
            val mergedActions =
                (root.actions + descendants.flatMap { it.actions })
                    .distinct()
            return root.copy(
                label = labels.joinToString(", "),
                value = if (root.value.isNotEmpty()) root.value else values.joinToString(", "),
                actions = mergedActions,
                children = emptyList(),
                mergeDescendants = false,
            )
        }
        val builtChildren = root.children.mapNotNull { build(it) }
        if (root.role == DpSemanticsRole.Group &&
            root.label.isEmpty() &&
            builtChildren.size == 1
        ) {
            return builtChildren.first()
        }
        return root.copy(children = builtChildren)
    }

    /**
     * Traversal order for screen-reader swipe navigation: explicit
     * traversalIndex first (ascending), then document order, only
     * focusable nodes.
     */
    public fun traversalOrder(root: DpSemanticsNode): List<DpSemanticsNode> {
        val focusable = root.flatten().filter { it.isFocusable }
        val indexed =
            focusable
                .filter { it.traversalIndex != null }
                .sortedBy { it.traversalIndex }
        val rest = focusable.filter { it.traversalIndex == null }
        return indexed + rest
    }

    /**
     * Reading order sorted geometrically: rows top to bottom,
     * left to right within a row band.
     */
    public fun readingOrder(
        nodes: List<DpSemanticsNode>,
        rowTolerance: Double = 12.0,
    ): List<DpSemanticsNode> {
        val sorted =
            nodes.sortedWith(
                compareBy<DpSemanticsNode> { it.rect.top }.thenBy { it.rect.left },
            )
        val rows = mutableListOf<MutableList<DpSemanticsNode>>()
        for (node in sorted) {
            val row = rows.lastOrNull()
            if (row == null ||
                kotlin.math.abs(node.rect.top - row.first().rect.top) > rowTolerance
            ) {
                rows += mutableListOf(node)
            } else {
                row += node
            }
        }
        return rows.flatMap { row -> row.sortedBy { it.rect.left } }
    }
}

/**
 * Accessibility problem found by [DpSemanticsChecker].
 */
public data class DpSemanticsProblem(
    public val code: String,
    public val nodeId: String,
    public val message: String,
    public val severity: Int,
)

/**
 * Static accessibility checks over a semantics tree.
 */
public object DpSemanticsChecker {
    /**
     * Runs every check and returns problems sorted by severity.
     */
    public fun check(
        root: DpSemanticsNode,
        minTouchTarget: Double = 48.0,
    ): List<DpSemanticsProblem> {
        val problems = mutableListOf<DpSemanticsProblem>()
        val labels = mutableMapOf<String, String>()
        var previousHeading = 0
        for (node in root.flatten()) {
            if (node.role.isInteractive && node.label.isEmpty() && node.value.isEmpty()) {
                problems +=
                    DpSemanticsProblem(
                        "missing-label",
                        node.id,
                        "Interactive element has no label",
                        3,
                    )
            }
            if (node.role == DpSemanticsRole.Image && node.label.isEmpty()) {
                problems +=
                    DpSemanticsProblem(
                        "unlabeled-image",
                        node.id,
                        "Image has no description; mark decorative or label it",
                        2,
                    )
            }
            if (node.role.isInteractive &&
                !node.rect.isEmpty &&
                (node.rect.width < minTouchTarget || node.rect.height < minTouchTarget)
            ) {
                problems +=
                    DpSemanticsProblem(
                        "small-target",
                        node.id,
                        "Touch target below " + minTouchTarget.toInt() + "dp",
                        2,
                    )
            }
            if (node.role.isCheckable && node.state.checked == null) {
                problems +=
                    DpSemanticsProblem(
                        "missing-checked",
                        node.id,
                        "Checkable element does not report checked state",
                        2,
                    )
            }
            if (node.role.isRange &&
                node.state.valuePercent == null &&
                node.state.valueNow == null
            ) {
                problems +=
                    DpSemanticsProblem(
                        "missing-range-value",
                        node.id,
                        "Range element does not report its value",
                        2,
                    )
            }
            if (node.state.headingLevel > 0) {
                if (previousHeading > 0 && node.state.headingLevel > previousHeading + 1) {
                    problems +=
                        DpSemanticsProblem(
                            "heading-skip",
                            node.id,
                            "Heading level jumps from $previousHeading to " +
                                node.state.headingLevel,
                            1,
                        )
                }
                previousHeading = node.state.headingLevel
            }
            if (node.isFocusable && node.label.isNotEmpty()) {
                val previous = labels.put(node.label, node.id)
                if (previous != null && previous != node.id) {
                    problems +=
                        DpSemanticsProblem(
                            "duplicate-label",
                            node.id,
                            "Label duplicates node $previous",
                            1,
                        )
                }
            }
            if (node.actions.contains(DpSemanticsAction.Click) &&
                !node.role.isInteractive
            ) {
                problems +=
                    DpSemanticsProblem(
                        "click-without-role",
                        node.id,
                        "Clickable element has no interactive role",
                        2,
                    )
            }
        }
        return problems.sortedByDescending { it.severity }
    }

    /**
     * Score from 0 to 100 based on problem severities.
     */
    public fun score(root: DpSemanticsNode): Int {
        val problems = check(root)
        val penalty = problems.sumOf { it.severity * 4 }
        return (100 - penalty).coerceIn(0, 100)
    }
}

/**
 * Live-region announcement queue: assertive messages preempt
 * polite ones, duplicates within a window are suppressed, and the
 * host drains messages at its own pace.
 */
public class DpAnnouncer(
    public val dedupeWindowMs: Long = 1000L,
    public val maxQueue: Int = 8,
) {
    private data class Message(
        val text: String,
        val politeness: DpLiveRegion,
        val timestampMs: Long,
    )

    private val queue = mutableListOf<Message>()
    private var lastText: String? = null
    private var lastTimestampMs = Long.MIN_VALUE

    /**
     * Queues an announcement; returns false when suppressed as a
     * duplicate or when politeness is Off.
     */
    public fun announce(
        text: String,
        politeness: DpLiveRegion = DpLiveRegion.Polite,
        timestampMs: Long = 0L,
    ): Boolean {
        if (politeness == DpLiveRegion.Off || text.isBlank()) return false
        if (text == lastText && timestampMs - lastTimestampMs < dedupeWindowMs) {
            return false
        }
        lastText = text
        lastTimestampMs = timestampMs
        if (politeness == DpLiveRegion.Assertive) {
            queue.removeAll { it.politeness == DpLiveRegion.Polite }
            queue.add(0, Message(text, politeness, timestampMs))
        } else {
            queue += Message(text, politeness, timestampMs)
        }
        while (queue.size > maxQueue) queue.removeAt(queue.size - 1)
        return true
    }

    /**
     * Next message to speak, or null.
     */
    public fun next(): String? = if (queue.isEmpty()) null else queue.removeAt(0).text

    /**
     * All queued messages in order, clearing the queue.
     */
    public fun drain(): List<String> {
        val result = queue.map { it.text }
        queue.clear()
        return result
    }

    /**
     * Queued message count.
     */
    public val pendingCount: Int get() = queue.size

    /**
     * Clears the queue and dedupe memory.
     */
    public fun clear() {
        queue.clear()
        lastText = null
    }
}
