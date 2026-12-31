package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Hook state planning for generated React web components.
 *
 * Form controls become controlled useState fields, dialogs sync the
 * native dialog element through a ref and effect, tabs track selection
 * with roving state, and actions forward to callback props.
 */
internal data class RwStateVar(
    val name: String,
    val setter: String,
    val initialExpr: String,
    val typeAnnotation: String,
    val nodeId: String,
    val kind: String,
)

internal class RwStatePlan(
    private val params: Set<String> = emptySet(),
) {
    private val varsByNode: MutableMap<String, RwStateVar> = mutableMapOf()
    private val names: RwNameRegistry = RwNameRegistry(params + setOf("props", "styles"))
    private val handlersByAction: MutableMap<String, String> = mutableMapOf()
    val losses: MutableList<String> = mutableListOf()

    /** Planned variables in discovery order. */
    fun vars(): List<RwStateVar> = varsByNode.values.toList()

    /** Variable planned for a node. */
    fun varFor(node: MtNode): RwStateVar? = varsByNode[node.id.value]

    /** Handler name for an action. */
    fun handlerFor(action: String): String {
        val trimmed = action.trim()
        return handlersByAction.getOrPut(trimmed) {
            names.claim(RwNames.handlerName(trimmed))
        }
    }

    /** Planned actions sorted. */
    fun actions(): List<String> = handlersByAction.keys.sorted()

    /** Scans a tree planning state and handlers. */
    fun scan(root: MtNode) {
        for (node in RwImports.walk(root)) {
            planNode(node)
            for (action in RwImports.referencedActions(node)) handlerFor(action)
        }
    }

    /** Plans state for interactive kinds. */
    fun planNode(node: MtNode) {
        when (node.kind) {
            "TextField" -> planTextField(node)
            "Switch", "Checkbox" -> planToggle(node)
            "Slider" -> planSlider(node)
            "Tabs", "BottomBar" -> planTabs(node)
            "Dialog" -> planDialog(node)
            "Chip" -> if (node.prop("selected") != null) planToggle(node)
        }
    }

    /** Claims a unique variable for a node. */
    private fun claimVar(
        node: MtNode,
        preferred: String,
        initialExpr: String,
        initialValue: MtValue?,
    ): RwStateVar {
        varsByNode[node.id.value]?.let { return it }
        val name = names.claim(RwNames.avoidReserved(preferred))
        val variable =
            RwStateVar(
                name = name,
                setter = RwNames.setterName(name),
                initialExpr = initialExpr,
                typeAnnotation = RwTypes.stateTypeAnnotation(initialValue),
                nodeId = node.id.value,
                kind = node.kind,
            )
        varsByNode[node.id.value] = variable
        return variable
    }

    /** Preferred name from a binding or node id. */
    private fun preferredName(
        node: MtNode,
        vararg propNames: String,
    ): String {
        for (propName in propNames) {
            val binding = node.prop(propName) as? MtValue.Binding
            if (binding != null) return RwNames.stateName(binding.path, node.kind)
        }
        return RwNames.stateName(node.id.value, node.kind)
    }

    /** Declares the two-way binding loss. */
    private fun noteBindingLoss(
        node: MtNode,
        propName: String,
    ) {
        val binding = node.prop(propName) as? MtValue.Binding ?: return
        losses += "Two-way binding '${binding.path}' on ${node.kind} ${node.id.value} " +
            "becomes controlled local state initialized from props; the " +
            "parent is notified only through callback props."
    }

    /** Text field value variable. */
    fun planTextField(node: MtNode): RwStateVar {
        noteBindingLoss(node, "value")
        val value = RwValue.firstProp(node, "value", "text")
        val initial =
            when (value) {
                is MtValue.Text -> RwFormat.stringLiteral(value.value)
                is MtValue.Binding -> RwValue.bindingExpr(value.path, params) + " ?? ''"
                is MtValue.Number -> RwFormat.stringLiteral(RwFormat.number(value.value))
                else -> "''"
            }
        val preferred = preferredName(node, "value")
        val named =
            if (preferred.contains("value", true) ||
                preferred.endsWith("Text")
            ) {
                preferred
            } else {
                preferred + "Text"
            }
        return claimVar(node, named, initial, MtValue.Text(""))
    }

    /** Boolean toggle variable. */
    fun planToggle(node: MtNode): RwStateVar {
        noteBindingLoss(node, "checked")
        val value = RwValue.firstProp(node, "checked", "selected", "value")
        val initial =
            when (value) {
                is MtValue.Bool -> value.value.toString()
                is MtValue.Binding -> RwValue.bindingExpr(value.path, params) + " ?? false"
                else -> "false"
            }
        return claimVar(
            node,
            preferredName(node, "checked", "selected"),
            initial,
            MtValue.Bool(false),
        )
    }

    /** Numeric slider variable clamped to range. */
    fun planSlider(node: MtNode): RwStateVar {
        noteBindingLoss(node, "value")
        val min = RwValue.nodeNumber(node, "min", 0.0)
        val max = RwValue.nodeNumber(node, "max", 100.0)
        val value = RwValue.firstProp(node, "value")
        val initial =
            when (value) {
                is MtValue.Number -> {
                    RwFormat.number(value.value.coerceIn(min, max))
                }

                is MtValue.Binding -> {
                    RwValue.bindingExpr(value.path, params) +
                        " ?? " + RwFormat.number(min)
                }

                else -> {
                    RwFormat.number(min)
                }
            }
        return claimVar(node, preferredName(node, "value"), initial, MtValue.Number(min))
    }

    /** Selected index variable for tabs and bottom bars. */
    fun planTabs(node: MtNode): RwStateVar {
        val value = RwValue.firstProp(node, "selectedIndex", "value", "selected")
        val initial =
            when (value) {
                is MtValue.Number -> {
                    RwFormat.number(
                        value.value
                            .toInt()
                            .coerceAtLeast(0)
                            .toDouble(),
                    )
                }

                is MtValue.Binding -> {
                    RwValue.bindingExpr(value.path, params) + " ?? 0"
                }

                else -> {
                    "0"
                }
            }
        val preferred = RwNames.camel(node.id.value + " selectedIndex", "selectedIndex")
        return claimVar(node, preferred, initial, MtValue.Number(0.0))
    }

    /** Dialog open variable. */
    fun planDialog(node: MtNode): RwStateVar {
        val value = RwValue.firstProp(node, "visible", "open")
        val initial =
            when (value) {
                is MtValue.Bool -> value.value.toString()
                is MtValue.Binding -> RwValue.bindingExpr(value.path, params) + " ?? false"
                else -> "true"
            }
        val preferred = RwNames.camel(node.id.value + " open", "dialogOpen")
        return claimVar(node, preferred, initial, MtValue.Bool(true))
    }

    /** Ref name paired with a dialog variable. */
    fun dialogRefName(node: MtNode): String = RwNames.camel(node.id.value + " dialogRef", "dialogRef")

    /** useState and dialog ref/effect declaration lines. */
    fun hookLines(root: MtNode): List<String> {
        val lines = mutableListOf<String>()
        for (variable in vars()) {
            lines += "const [${variable.name}, ${variable.setter}] = " +
                "useState${variable.typeAnnotation}(${variable.initialExpr});"
        }
        for (node in RwImports.walk(root)) {
            if (node.kind != "Dialog") continue
            val variable = varFor(node) ?: continue
            val ref = dialogRefName(node)
            lines += "const $ref = useRef<HTMLDialogElement>(null);"
            lines += "useEffect(() => {"
            lines += "  const dialog = $ref.current;"
            lines += "  if (!dialog) return;"
            lines += "  if (${variable.name} && !dialog.open) dialog.showModal();"
            lines += "  if (!${variable.name} && dialog.open) dialog.close();"
            lines += "}, [${variable.name}]);"
        }
        return lines
    }

    /** True when hooks are planned. */
    fun usesHooks(root: MtNode): Boolean = varsByNode.isNotEmpty() || RwImports.containsKind(root, "Dialog")

    /** True when the dialog effect needs useEffect and useRef. */
    fun usesDialogHooks(root: MtNode): Boolean = RwImports.containsKind(root, "Dialog")

    /** Handler declarations forwarding to callback props. */
    fun handlerLines(): List<String> {
        val lines = mutableListOf<String>()
        for (action in actions()) {
            val handler = handlersByAction.getValue(action)
            val callback = RwNames.callbackProp(action)
            lines += "const $handler = () => {"
            lines += "  props.$callback?.();"
            lines += "};"
        }
        return lines
    }

    /** Click handler expression for a node. */
    fun pressExpr(
        node: MtNode,
        propName: String = "onClick",
    ): String? {
        val value = RwValue.firstProp(node, propName, "onPress") ?: return null
        return when (value) {
            is MtValue.Text -> handlerFor(value.value)
            is MtValue.Binding -> RwValue.bindingExpr(value.path, params)
            else -> null
        }
    }

    /** Condition expression for a Conditional node. */
    fun conditionExpr(node: MtNode): String =
        RwValue.conditionExpr(
            RwValue.firstProp(node, "condition", "visible", "value"),
            params,
        )

    /** Items expression for Repeat and data-driven List. */
    fun itemsExpr(node: MtNode): String {
        val value = RwValue.firstProp(node, "items", "data", "value")
        return when (value) {
            is MtValue.Binding -> RwValue.bindingExpr(value.path, params) + " ?? []"
            is MtValue.ListValue -> RwValue.listExpr(value, params)
            is MtValue.Text -> RwValue.bindingExpr(value.value, params) + " ?? []"
            else -> "[]"
        }
    }

    /** Item variable name for Repeat. */
    fun itemName(node: MtNode): String {
        val explicit = RwValue.nodeText(node, "itemName", "item")
        return if (explicit.isNotEmpty()) RwNames.identifier(explicit) else "item"
    }

    /** React key expression inside a map callback. */
    fun keyExpr(node: MtNode): String {
        val keyProp = RwValue.nodeText(node, "key", "keyProp")
        val item = itemName(node)
        return when {
            keyProp.isEmpty() || keyProp == "index" -> "index"
            else -> item + "." + RwNames.identifier(keyProp) + " ?? index"
        }
    }
}

/** Emission context for one generated React web component file. */
internal class RwContext(
    val document: MtDocument,
    val options: RwOptions,
    val ownerName: String,
    val params: Set<String> = emptySet(),
    val isScreen: Boolean = false,
) {
    val imports: RwImportSet = RwImportSet()
    val css: RwCssRegistry = RwCssRegistry()
    val state: RwStatePlan = RwStatePlan(params)
    val diagnostics: MutableList<dev.rotalex.lutter.model.multitarget.MtDiagnostic> =
        mutableListOf()
    val losses: MutableList<String> = mutableListOf()

    /** Records a diagnostic. */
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

    /** Records a declared loss once. */
    fun loss(message: String) {
        if (message !in losses) losses += message
    }

    /** className expression for a node. */
    fun classExpr(node: MtNode): String = css.expr(css.register(node))

    /** className expression for an auxiliary class. */
    fun auxClassExpr(
        node: MtNode,
        suffix: String,
        decls: List<RwCssDecl>,
    ): String = css.expr(css.registerAux(node, suffix, decls))

    /** Prepares imports and state before emission. */
    fun prepare(root: MtNode) {
        state.scan(root)
        losses += state.losses
        if (state.usesHooks(root)) imports.add("react", "useState")
        if (state.usesDialogHooks(root)) {
            imports.add("react", "useEffect")
            imports.add("react", "useRef")
        }
        if (RwImports.containsKind(root, "Repeat")) {
            imports.add("react", "Fragment")
        }
        for (component in RwImports.referencedComponents(root)) {
            if (component != RwNames.pascal(ownerName)) {
                imports.addDefault("../components/$component", component)
            }
        }
        if (RwImports.usesNavigation(root)) {
            imports.add("react-router-dom", "Link")
        }
    }
}
