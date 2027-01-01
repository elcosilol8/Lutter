package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Hook state planning for generated React Native components.
 *
 * Interactive nodes become useState variables, actions become handler
 * functions forwarding to callback props, and conditional or repeat
 * nodes read their expressions from props or local state.
 */
internal data class RnStateVar(
    val name: String,
    val setter: String,
    val initialExpr: String,
    val typeAnnotation: String,
    val nodeId: String,
    val kind: String,
)

internal class RnStatePlan(
    private val params: Set<String> = emptySet(),
) {
    private val varsByNode: MutableMap<String, RnStateVar> = mutableMapOf()
    private val names: RnNameRegistry = RnNameRegistry(params + setOf("props", "theme", "styles"))
    private val handlersByAction: MutableMap<String, String> = mutableMapOf()
    val losses: MutableList<String> = mutableListOf()

    /** All planned state variables in node discovery order. */
    fun vars(): List<RnStateVar> = varsByNode.values.toList()

    /** State variable planned for a node, when any. */
    fun varFor(node: MtNode): RnStateVar? = varsByNode[node.id.value]

    /** Handler function name for an action, planning it on first use. */
    fun handlerFor(action: String): String {
        val trimmed = action.trim()
        return handlersByAction.getOrPut(trimmed) {
            names.claim(RnNames.handlerName(trimmed))
        }
    }

    /** All planned actions sorted for stable output. */
    fun actions(): List<String> = handlersByAction.keys.sorted()

    /** Scans a tree and plans state and handlers for every node. */
    fun scan(root: MtNode) {
        for (node in RnImports.walk(root)) {
            planNode(node)
            for (action in RnImports.referencedActions(node)) {
                handlerFor(action)
            }
        }
    }

    /** Plans state for one node when its kind is interactive. */
    fun planNode(node: MtNode) {
        when (node.kind) {
            "TextField" -> planTextField(node)
            "Switch", "Checkbox" -> planToggle(node)
            "Slider" -> planSlider(node)
            "Tabs" -> planTabs(node)
            "Dialog" -> planDialog(node)
            "Chip" -> if (node.prop("selected") != null) planToggle(node)
            "BottomBar" -> planTabs(node)
        }
    }

    /** Claims a unique state variable for a node. */
    private fun claimVar(
        node: MtNode,
        preferred: String,
        initialExpr: String,
        initialValue: MtValue?,
    ): RnStateVar {
        val existing = varsByNode[node.id.value]
        if (existing != null) return existing
        val name = names.claim(RnNames.avoidReserved(preferred))
        val variable =
            RnStateVar(
                name = name,
                setter = RnNames.setterName(name),
                initialExpr = initialExpr,
                typeAnnotation = RnTypes.stateTypeAnnotation(initialValue),
                nodeId = node.id.value,
                kind = node.kind,
            )
        varsByNode[node.id.value] = variable
        return variable
    }

    /** Preferred state name from a binding prop or the node id. */
    private fun preferredName(
        node: MtNode,
        vararg propNames: String,
    ): String {
        for (propName in propNames) {
            val binding = node.prop(propName) as? MtValue.Binding
            if (binding != null) return RnNames.stateName(binding.path, node.kind)
        }
        return RnNames.stateName(node.id.value, node.kind)
    }

    /** Notes the two-way binding loss once per node and prop. */
    private fun noteBindingLoss(
        node: MtNode,
        propName: String,
    ) {
        val binding = node.prop(propName) as? MtValue.Binding ?: return
        losses += "Two-way binding '${binding.path}' on ${node.kind} ${node.id.value} " +
            "becomes local useState initialized from props; the parent is " +
            "notified only through callback props."
    }

    /** Plans a text field value variable. */
    fun planTextField(node: MtNode): RnStateVar {
        noteBindingLoss(node, "value")
        val value = RnValue.firstProp(node, "value", "text")
        val initial =
            when (value) {
                is MtValue.Text -> RnFormat.stringLiteral(value.value)
                is MtValue.Binding -> RnValue.bindingExpr(value.path, params) + " ?? ''"
                is MtValue.Number -> RnFormat.stringLiteral(RnFormat.number(value.value))
                else -> "''"
            }
        val preferred = preferredName(node, "value")
        val named =
            if (preferred.endsWith("Text") || preferred.contains("value", true)) {
                preferred
            } else {
                preferred + "Text"
            }
        return claimVar(node, named, initial, MtValue.Text(""))
    }

    /** Plans a boolean toggle variable for switch-like nodes. */
    fun planToggle(node: MtNode): RnStateVar {
        noteBindingLoss(node, "checked")
        val value = RnValue.firstProp(node, "checked", "selected", "value")
        val initial =
            when (value) {
                is MtValue.Bool -> value.value.toString()
                is MtValue.Binding -> RnValue.bindingExpr(value.path, params) + " ?? false"
                else -> "false"
            }
        return claimVar(node, preferredName(node, "checked", "selected"), initial, MtValue.Bool(false))
    }

    /** Plans a numeric slider variable clamped to its range. */
    fun planSlider(node: MtNode): RnStateVar {
        noteBindingLoss(node, "value")
        val min = RnValue.nodeNumber(node, "min", 0.0)
        val max = RnValue.nodeNumber(node, "max", 100.0)
        val value = RnValue.firstProp(node, "value")
        val initial =
            when (value) {
                is MtValue.Number -> {
                    RnFormat.number(value.value.coerceIn(min, max))
                }

                is MtValue.Binding -> {
                    RnValue.bindingExpr(value.path, params) +
                        " ?? " + RnFormat.number(min)
                }

                else -> {
                    RnFormat.number(min)
                }
            }
        return claimVar(node, preferredName(node, "value"), initial, MtValue.Number(min))
    }

    /** Plans the selected index variable for tabs and bottom bars. */
    fun planTabs(node: MtNode): RnStateVar {
        val value = RnValue.firstProp(node, "selectedIndex", "value", "selected")
        val initial =
            when (value) {
                is MtValue.Number -> {
                    RnFormat.number(
                        value.value
                            .toInt()
                            .coerceAtLeast(0)
                            .toDouble(),
                    )
                }

                is MtValue.Binding -> {
                    RnValue.bindingExpr(value.path, params) + " ?? 0"
                }

                else -> {
                    "0"
                }
            }
        val preferred = RnNames.camel(node.id.value + " selectedIndex", "selectedIndex")
        return claimVar(node, preferred, initial, MtValue.Number(0.0))
    }

    /** Plans the visibility variable for a dialog. */
    fun planDialog(node: MtNode): RnStateVar {
        val value = RnValue.firstProp(node, "visible", "open")
        val initial =
            when (value) {
                is MtValue.Bool -> value.value.toString()
                is MtValue.Binding -> RnValue.bindingExpr(value.path, params) + " ?? false"
                else -> "true"
            }
        val preferred = RnNames.camel(node.id.value + " visible", "dialogVisible")
        return claimVar(node, preferred, initial, MtValue.Bool(true))
    }

    /** useState declaration lines for every planned variable. */
    fun hookLines(): List<String> =
        vars().map { variable ->
            "const [${variable.name}, ${variable.setter}] = " +
                "useState${variable.typeAnnotation}(${variable.initialExpr});"
        }

    /** True when any hook is planned. */
    fun usesHooks(): Boolean = varsByNode.isNotEmpty()

    /**
     * Handler function declarations forwarding to callback props.
     *
     * A handler with no matching callback prop still compiles because the
     * callback is optional in the generated props interface.
     */
    fun handlerLines(): List<String> {
        val lines = mutableListOf<String>()
        for (action in actions()) {
            val handler = handlersByAction.getValue(action)
            val callback = RnNames.callbackProp(action)
            lines += "const $handler = () => {"
            lines += "  props.$callback?.();"
            lines += "};"
        }
        return lines
    }

    /** Press handler expression for a node's onClick-like prop. */
    fun pressExpr(
        node: MtNode,
        propName: String = "onClick",
    ): String? {
        val value = RnValue.firstProp(node, propName, "onPress") ?: return null
        return when (value) {
            is MtValue.Text -> handlerFor(value.value)
            is MtValue.Binding -> RnValue.bindingExpr(value.path, params)
            else -> null
        }
    }

    /** Condition expression for a Conditional node. */
    fun conditionExpr(node: MtNode): String {
        val value = RnValue.firstProp(node, "condition", "visible", "value")
        return RnValue.conditionExpr(value, params)
    }

    /** Items expression for a Repeat or data-driven List node. */
    fun itemsExpr(node: MtNode): String {
        val value = RnValue.firstProp(node, "items", "data", "value")
        return when (value) {
            is MtValue.Binding -> RnValue.bindingExpr(value.path, params) + " ?? []"
            is MtValue.ListValue -> RnValue.listExpr(value, params)
            is MtValue.Text -> RnValue.bindingExpr(value.value, params) + " ?? []"
            else -> "[]"
        }
    }

    /** Item variable name for a Repeat node. */
    fun itemName(node: MtNode): String {
        val explicit = RnValue.nodeText(node, "itemName", "item")
        return if (explicit.isNotEmpty()) RnNames.identifier(explicit) else "item"
    }

    /** Key expression inside a repeat map callback. */
    fun keyExpr(node: MtNode): String {
        val keyProp = RnValue.nodeText(node, "key", "keyProp")
        val item = itemName(node)
        return when {
            keyProp.isEmpty() -> "String(index)"
            keyProp == "index" -> "String(index)"
            else -> "String($item." + RnNames.identifier(keyProp) + " ?? index)"
        }
    }
}

/**
 * Emission context shared by every React Native emitter.
 *
 * One context exists per generated component or screen file and carries
 * imports, styles, state, diagnostics and declared losses.
 */
internal class RnContext(
    val document: MtDocument,
    val options: RnOptions,
    val ownerName: String,
    val params: Set<String> = emptySet(),
    val isScreen: Boolean = false,
) {
    val imports: RnImportSet = RnImportSet()
    val styles: RnStyleRegistry = RnStyleRegistry()
    val state: RnStatePlan = RnStatePlan(params)
    val diagnostics: MutableList<dev.rotalex.lutter.model.multitarget.MtDiagnostic> =
        mutableListOf()
    val losses: MutableList<String> = mutableListOf()
    var usesTheme: Boolean = false

    /** Records a diagnostic for this file. */
    fun diagnostic(
        code: String,
        severity: String,
        message: String,
        node: MtNode? = null,
    ) {
        diagnostics +=
            dev.rotalex.lutter.model.multitarget.MtDiagnostic(
                code = code,
                severity = severity,
                message = message,
                nodeId = node?.id,
            )
    }

    /** Records a declared fidelity loss once. */
    fun loss(message: String) {
        if (message !in losses) losses += message
    }

    /** Registers a node style and returns the styles expression. */
    fun styleExpr(node: MtNode): String? {
        val key = styles.register(node, params)
        if (key != null) {
            imports.add("react-native", "StyleSheet")
            val entries = RnStyle.entriesFor(node, params)
            if (entries.any { it.expression.contains("theme.") }) usesTheme = true
        }
        return styles.expr(key)
    }

    /** Registers an auxiliary style and returns its expression. */
    fun auxStyleExpr(
        node: MtNode,
        suffix: String,
        entries: List<RnStyleEntry>,
    ): String? {
        val key = styles.registerAux(node, suffix, entries)
        if (key != null) {
            imports.add("react-native", "StyleSheet")
            if (entries.any { it.expression.contains("theme.") }) usesTheme = true
        }
        return styles.expr(key)
    }

    /** Label style expression for a control node. */
    fun labelStyleExpr(node: MtNode): String? = auxStyleExpr(node, "Label", RnStyle.labelEntries(node, params))

    /** Prepares imports and state for a root node before emission. */
    fun prepare(root: MtNode) {
        imports.addForTree(root, options.iconSet)
        state.scan(root)
        losses += state.losses
        if (state.usesHooks()) imports.add("react", "useState")
        if (RnImports.usesTokens(root)) usesTheme = true
        for (component in RnImports.referencedComponents(root)) {
            if (component != RnNames.pascal(ownerName)) {
                imports.addDefault("../components/$component", component)
            }
        }
    }
}
