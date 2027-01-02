package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Style delivery strategy chosen for generated components.
 */
public enum class DrwStyleStrategy {
    CSS_MODULE,
    INLINE,
    GLOBAL_CSS,
}

/**
 * Severity of a declared loss recorded while emitting one component.
 */
public enum class DrwLossSeverity {
    DECLARED,
    APPROXIMATED,
    DROPPED,
    REQUIRES_PACKAGE,
    REQUIRES_WRAPPER,
}

/**
 * One declared loss: a property or behaviour the target cannot express
 * directly, together with the workaround the generated code relies on.
 */
public data class DrwLoss(
    val code: String,
    val component: String,
    val property: String,
    val severity: DrwLossSeverity,
    val reason: String,
    val workaround: String,
) {
    /**
     * One line rendering used in loss reports and generated comments.
     */
    public fun render(): String =
        code + " [" + severity.name.lowercase() + "] " + component + "." + property +
            ": " + reason + " Workaround: " + workaround
}

/**
 * Options controlling deepening emission for this target.
 */
public data class DrwOptions(
    val strategy: DrwStyleStrategy = DrwStyleStrategy.CSS_MODULE,
    val semantic: Boolean = true,
    val serverRender: Boolean = false,
    val useKeys: Boolean = true,
    val accessibility: Boolean = true,
    val strictLosses: Boolean = false,
) {
    /**
     * Copy with accessibility emission toggled.
     */
    public fun withAccessibility(enabled: Boolean): DrwOptions = copy(accessibility = enabled)

    /**
     * Copy with key emission toggled.
     */
    public fun withKeys(enabled: Boolean): DrwOptions = copy(useKeys = enabled)
}

/**
 * Result of emitting one component: source text plus every loss, import
 * and structural decision the emitter made.
 */
public data class DrwResult(
    val code: String,
    val styleCode: String = "",
    val losses: List<DrwLoss> = emptyList(),
    val imports: Set<String> = emptySet(),
    val isConst: Boolean = false,
    val needsState: Boolean = false,
    val key: String? = null,
    val widgetName: String = "",
) {
    /**
     * True when any loss was declared for this component.
     */
    val hasLosses: Boolean get() = losses.isNotEmpty()

    /**
     * Losses grouped by severity, preserving first use order.
     */
    public fun lossesBySeverity(): Map<DrwLossSeverity, List<DrwLoss>> = losses.groupBy { it.severity }

    /**
     * Human readable loss report, one loss per line.
     */
    public fun lossReport(): String =
        if (losses.isEmpty()) {
            "no declared losses"
        } else {
            losses.joinToString("\n") { it.render() }
        }

    /**
     * Copy with additional code appended after the component code.
     */
    public fun appendCode(extra: String): DrwResult = copy(code = if (extra.isEmpty()) code else code + "\n" + extra)
}

/**
 * Mutable emission context shared across one generated file. Emitters
 * record imports and losses here so file level generators can assemble
 * headers, manifests and reports without rewalking the tree.
 */
public class DrwContext(
    public val options: DrwOptions = DrwOptions(),
) {
    private val recordedLosses = mutableListOf<DrwLoss>()
    private val recordedImports = linkedSetOf<String>()
    private val usedKeys = linkedSetOf<String>()

    /**
     * Every loss recorded so far, in emission order.
     */
    public val losses: List<DrwLoss> get() = recordedLosses.toList()

    /**
     * Every import recorded so far, in first use order.
     */
    public val imports: Set<String> get() = recordedImports.toSet()

    /**
     * Keys already emitted in this file, for duplicate detection.
     */
    public val keys: Set<String> get() = usedKeys.toSet()

    /**
     * Records the outcome of one emitter call.
     */
    public fun record(result: DrwResult) {
        recordedLosses += result.losses
        recordedImports += result.imports
        result.key?.let { usedKeys += it }
    }

    /**
     * Records one loss directly.
     */
    public fun loss(loss: DrwLoss) {
        recordedLosses += loss
    }

    /**
     * Records one import directly.
     */
    public fun useImport(import: String) {
        if (import.isNotBlank()) recordedImports += import
    }

    /**
     * Claims a key, returning false when it was already used in this file.
     */
    public fun claimKey(key: String): Boolean = usedKeys.add(key)

    /**
     * True when strict mode is on and at least one loss was recorded.
     */
    public fun strictFailure(): Boolean = options.strictLosses && recordedLosses.isNotEmpty()

    /**
     * Loss report for everything recorded in this context.
     */
    public fun lossReport(): String =
        if (recordedLosses.isEmpty()) {
            "no declared losses"
        } else {
            recordedLosses.joinToString("\n") { it.render() }
        }

    /**
     * Distinct loss codes recorded, sorted for stable reports.
     */
    public fun lossCodes(): List<String> = recordedLosses.map { it.code }.distinct().sorted()
}

/**
 * Key management: stable keys are derived from the node id so list
 * reconciliation survives reordering, while explicit key properties win.
 */
public object DrwKeys {
    /**
     * Raw key text for a node, or null when keys are disabled or absent.
     */
    public fun rawKey(
        node: MtNode,
        options: DrwOptions,
    ): String? {
        if (!options.useKeys) return null
        val explicit =
            (node.prop("key") as? MtValue.Text)?.value
                ?: (node.prop("keyValue") as? MtValue.Text)?.value
        if (!explicit.isNullOrBlank()) return explicit
        val id = node.id.value
        return if (id.isBlank()) null else id
    }

    /**
     * True when the node carries an explicit key property.
     */
    public fun hasExplicitKey(node: MtNode): Boolean = node.hasProp("key") || node.hasProp("keyValue")

    /**
     * Deduplicates a key against keys already used in the file by
     * appending a numeric suffix, recording nothing.
     */
    public fun deduplicate(
        key: String,
        used: Set<String>,
    ): String {
        if (key !in used) return key
        var suffix = 2
        while ((key + "-" + suffix) in used) suffix++
        return key + "-" + suffix
    }

    /**
     * Key for a repeated item: the key field when declared, otherwise the
     * index, which is reported by callers as a reconciliation risk.
     */
    public fun repeatKeyExpression(
        keyField: String?,
        itemName: String,
    ): String = if (keyField.isNullOrBlank()) "index" else itemName + "." + keyField
}

/**
 * State decision: whether a component must be stateful (or use hooks)
 * based on its kind, bindings and interactive descendants.
 */
public object DrwState {
    private val statefulKinds =
        setOf(
            "Switch",
            "Checkbox",
            "Slider",
            "TextField",
            "Tabs",
            "BottomBar",
            "Dialog",
        )

    private val controllerKinds = setOf("TextField", "Tabs", "Scroll", "List", "Grid")

    /**
     * True when the subtree contains any runtime binding.
     */
    public fun hasBinding(node: MtNode): Boolean =
        node.props.any { containsBinding(it.value) } || node.children.any { hasBinding(it) }

    private fun containsBinding(value: MtValue): Boolean =
        when (value) {
            is MtValue.Binding -> true
            is MtValue.ListValue -> value.items.any { containsBinding(it) }
            is MtValue.MapValue -> value.entries.values.any { containsBinding(it) }
            else -> false
        }

    /**
     * True when the subtree contains an interactive kind that owns state.
     */
    public fun hasStatefulDescendant(node: MtNode): Boolean =
        node.kind in statefulKinds || node.children.any { hasStatefulDescendant(it) }

    /**
     * True when the node itself is an interactive kind owning state.
     */
    public fun isStatefulKind(kind: String): Boolean = kind in statefulKinds

    /**
     * True when the kind typically needs a controller or ref object.
     */
    public fun needsController(kind: String): Boolean = kind in controllerKinds

    /**
     * Overall decision for one component root.
     */
    public fun needsState(node: MtNode): Boolean =
        isStatefulKind(node.kind) || (hasBinding(node) && hasStatefulDescendant(node))

    /**
     * Explanation of the decision, for generated comments and reports.
     */
    public fun decision(node: MtNode): String =
        when {
            isStatefulKind(node.kind) -> {
                "stateful: " + node.kind + " owns interactive state"
            }

            hasBinding(node) && hasStatefulDescendant(node) -> {
                "stateful: bindings feed interactive descendants"
            }

            hasBinding(node) -> {
                "stateless with props: bindings arrive from the parent"
            }

            else -> {
                "stateless: no bindings and no interactive descendants"
            }
        }

    /**
     * Binding paths referenced by the subtree, sorted and distinct.
     */
    public fun bindingPaths(node: MtNode): List<String> {
        val found = linkedSetOf<String>()

        fun visit(current: MtNode) {
            for (prop in current.props) collect(prop.value, found)
            current.children.forEach { visit(it) }
        }
        visit(node)
        return found.sorted()
    }

    private fun collect(
        value: MtValue,
        into: MutableSet<String>,
    ) {
        when (value) {
            is MtValue.Binding -> into += value.path
            is MtValue.ListValue -> value.items.forEach { collect(it, into) }
            is MtValue.MapValue -> value.entries.values.forEach { collect(it, into) }
            else -> Unit
        }
    }
}

/**
 * Const eligibility analysis shared by emitters.
 */
public object DrwConst {
    /**
     * True when a value can appear in a constant expression.
     */
    public fun isConstValue(value: MtValue): Boolean =
        when (value) {
            is MtValue.Text, is MtValue.Number, is MtValue.Bool, is MtValue.Color -> true
            is MtValue.ListValue -> value.items.all { isConstValue(it) }
            is MtValue.MapValue -> value.entries.values.all { isConstValue(it) }
            is MtValue.TokenRef, is MtValue.Binding, MtValue.Null -> false
        }

    /**
     * True when every property and child of the node is constant.
     */
    public fun isConstNode(node: MtNode): Boolean =
        node.props.all { isConstValue(it.value) } &&
            node.children.all { isConstNode(it) } &&
            !DrwState.isStatefulKind(node.kind)

    /**
     * Reasons a node is not constant, for diagnostics.
     */
    public fun blockers(node: MtNode): List<String> {
        val reasons = mutableListOf<String>()
        if (DrwState.isStatefulKind(node.kind)) reasons += node.kind + " owns state"
        for (prop in node.props) {
            if (!isConstValue(prop.value)) reasons += "property " + prop.name + " is not constant"
        }
        for (child in node.children) {
            if (!isConstNode(child)) reasons += "child " + child.kind + " is not constant"
        }
        return reasons
    }
}
