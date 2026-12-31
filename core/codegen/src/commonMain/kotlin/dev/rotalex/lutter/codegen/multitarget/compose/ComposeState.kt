
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * State field, action and callback extraction plus state holder generation.
 *
 * One immutable UI state field inferred from bindings in a screen.
 */
internal data class ComposeStateField(
    val name: String,
    val path: String,
    val type: String,
    val defaultExpr: String,
    val origin: String,
)

/** One callback method inferred from actions and value changes. */
internal data class ComposeCallbackMethod(
    val name: String,
    val parameters: String,
    val origin: String,
)

/** Infers a Kotlin type for a binding from the property that uses it. */
internal fun composeInferBindingType(
    nodeKind: String,
    propName: String,
    leaf: String,
): String {
    val key = composeCatalogKey(leaf)
    return when {
        propName in setOf("checked", "selected", "visible", "enabled", "condition") -> "Boolean"
        nodeKind == "Switch" || nodeKind == "Checkbox" -> "Boolean"
        nodeKind == "TextField" && propName in setOf("value", "text") -> "String"
        nodeKind == "Slider" && propName == "value" -> "Float"
        nodeKind == "Progress" && propName == "value" -> "Float"
        propName in setOf("value", "min", "max", "fontSize", "padding", "gap", "width", "height") -> "Double"
        propName == "items" -> "List<String>"
        key.startsWith("is") || key.startsWith("has") || key.startsWith("show") -> "Boolean"
        key.endsWith("count") || key.endsWith("index") || key.endsWith("total") -> "Int"
        key.endsWith("items") || key.endsWith("list") || key.endsWith("entries") -> "List<String>"
        else -> "String"
    }
}

/** Default expression for an inferred state field type. */
internal fun composeStateDefault(
    type: String,
    node: MtNode,
    propName: String,
): String {
    val sibling =
        when (propName) {
            "checked", "selected" -> node.composeBoolProp("checked") ?: node.composeBoolProp("selected")
            "visible" -> node.composeBoolProp("visible")
            "enabled" -> node.composeBoolProp("enabled")
            else -> null
        }
    val typeName = type
    return when (typeName) {
        "Boolean" -> {
            (sibling ?: false).toString()
        }

        "Float" -> {
            composeFloatLiteral(node.composeNumberProp("value") ?: 0.0)
        }

        "Double" -> {
            composeFormatNumber(node.composeNumberProp(propName) ?: 0.0) + ".0"
        }

        "Int" -> {
            composeFormatNumber(node.composeNumberProp(propName) ?: 0.0)
        }

        "List<String>" -> {
            "emptyList()"
        }

        else -> {
            val text = node.composeFirstText("text", "label", "value")
            if (text != null && propName in setOf("text", "label", "value")) {
                composeKotlinStringLiteral(text)
            } else {
                "\"\""
            }
        }
    }
}

/** Collects state fields from every binding inside a node tree. */
internal fun collectComposeStateFields(root: MtNode): List<ComposeStateField> {
    val fields = linkedMapOf<String, ComposeStateField>()

    fun register(
        node: MtNode,
        propName: String,
        path: String,
    ) {
        if (!composeIsValidBindingPath(path)) return
        val segments = composeBindingSegments(path)
        if (segments.firstOrNull() in setOf("item", "theme", "route")) return
        val name = composeBindingFieldName(path)
        if (name in fields) return
        val type = composeInferBindingType(node.kind, propName, composeBindingLeaf(path))
        fields[name] =
            ComposeStateField(
                name = name,
                path = path,
                type = type,
                defaultExpr = composeStateDefault(type, node, propName),
                origin = node.id.value + "." + propName,
            )
    }

    fun visit(node: MtNode) {
        for (prop in node.props) {
            val value = prop.value
            if (value is MtValue.Binding) register(node, prop.name, value.path)
            if (prop.name == "condition" && value is MtValue.Text && composeIsValidBindingPath(value.value)) {
                register(node, prop.name, value.value)
            }
        }
        for (child in node.children) visit(child)
    }
    visit(root)
    return fields.values.sortedBy { it.name }
}

/** Collects callback methods from actions and editable controls. */
internal fun collectComposeCallbacks(root: MtNode): List<ComposeCallbackMethod> {
    val methods = linkedMapOf<String, ComposeCallbackMethod>()

    fun add(
        name: String,
        parameters: String,
        origin: String,
    ) {
        val safe = composeSafeIdentifier(name, "onAction")
        methods.getOrPut(safe) { ComposeCallbackMethod(safe, parameters, origin) }
    }

    fun visit(node: MtNode) {
        val action = node.composeFirstText("onClick", "action")
        if (action != null) add(action, "", node.id.value + ".onClick")
        when (node.kind) {
            "TextField" -> {
                val binding =
                    node.prop("value") as? MtValue.Binding
                        ?: node.prop("text") as? MtValue.Binding
                val field =
                    binding?.let { composeBindingFieldName(it.path) }
                        ?: composeNodeVariableName(node.id.value, "text")
                add("on" + composePascalCase(field, "Text") + "Change", "value: String", node.id.value)
            }

            "Switch", "Checkbox", "Chip" -> {
                val binding =
                    node.prop("checked") as? MtValue.Binding
                        ?: node.prop("selected") as? MtValue.Binding
                val field =
                    binding?.let { composeBindingFieldName(it.path) }
                        ?: composeNodeVariableName(node.id.value, "checked")
                add("on" + composePascalCase(field, "Checked") + "Change", "checked: Boolean", node.id.value)
            }

            "Slider" -> {
                val binding = node.prop("value") as? MtValue.Binding
                val field =
                    binding?.let { composeBindingFieldName(it.path) }
                        ?: composeNodeVariableName(node.id.value, "value")
                add("on" + composePascalCase(field, "Value") + "Change", "value: Float", node.id.value)
            }

            "Tabs", "BottomBar" -> {
                add(
                    "on" + composePascalCase(node.id.value, "Selection") + "Selected",
                    "index: Int",
                    node.id.value,
                )
            }

            else -> {
            }
        }
        for (child in node.children) visit(child)
    }
    visit(root)
    return methods.values.sortedBy { it.name }
}

/** Change callback name for an editable node, matching collection rules. */
internal fun composeChangeCallbackName(
    node: MtNode,
    suffix: String,
): String {
    val binding = node.props.firstOrNull { it.value is MtValue.Binding }?.value as? MtValue.Binding
    val field =
        binding?.let { composeBindingFieldName(it.path) }
            ?: composeNodeVariableName(node.id.value, suffix)
    return "on" + composePascalCase(field, "Value") + "Change"
}

/**
 * Generates the state file for one screen: immutable UI state, the callback
 * contract, a no-op implementation and a Compose state holder.
 */
internal fun generateComposeStateFile(
    document: MtDocument,
    screen: MtScreen,
    options: ComposeBackendOptions,
): MtGeneratedFile {
    val ctx = ComposeEmitContext(document, options, screen)
    val fields = collectComposeStateFields(screen.root)
    val callbacks = collectComposeCallbacks(screen.root)
    val body = mutableListOf<String>()
    body.addAll(composeUiStateLines(screen, fields))
    body.add("")
    body.addAll(composeCallbacksLines(screen, callbacks))
    body.add("")
    body.addAll(composeNoOpCallbacksLines(screen, callbacks))
    body.add("")
    body.addAll(composeStateHolderLines(screen, fields, ctx))
    val content =
        composeKotlinFile(
            options.subPackage("state"),
            ctx.imports,
            body,
            "Generated state for the " + screen.name + " screen. Regenerate instead of editing.",
        )
    val fileName = composePascalCase(screen.name, "Screen") + "State.kt"
    return MtGeneratedFile(options.filePath("state", fileName), content)
}

/** Immutable UI state declaration lines. */
internal fun composeUiStateLines(
    screen: MtScreen,
    fields: List<ComposeStateField>,
): List<String> {
    val type = composeStateTypeName(screen.name)
    val lines = mutableListOf<String>()
    lines.add("/** Immutable UI state for the " + screen.name + " screen. */")
    if (fields.isEmpty()) {
        lines.add("data class $type(")
        lines.add("    /** Placeholder kept so screens always receive a state value. */")
        lines.add("    val isLoading: Boolean = false,")
        lines.add(")")
        return lines
    }
    lines.add("data class $type(")
    for (field in fields) {
        lines.add("    /** Bound from " + field.path + " at " + field.origin + ". */")
        lines.add("    val " + field.name + ": " + field.type + " = " + field.defaultExpr + ",")
    }
    lines.add(")")
    return lines
}

/** Callback contract declaration lines. */
internal fun composeCallbacksLines(
    screen: MtScreen,
    callbacks: List<ComposeCallbackMethod>,
): List<String> {
    val type = composeCallbacksTypeName(screen.name)
    val lines = mutableListOf<String>()
    lines.add("/** User actions emitted by the " + screen.name + " screen. */")
    lines.add("interface $type {")
    if (callbacks.isEmpty()) {
        lines.add("    /** Placeholder action for screens without interactions. */")
        lines.add("    fun onAction()")
    }
    for (callback in callbacks) {
        lines.add("    /** Action from " + callback.origin + ". */")
        lines.add("    fun " + callback.name + "(" + callback.parameters + ")")
    }
    lines.add("}")
    return lines
}

/** No-op callback implementation lines. */
internal fun composeNoOpCallbacksLines(
    screen: MtScreen,
    callbacks: List<ComposeCallbackMethod>,
): List<String> {
    val type = composeCallbacksTypeName(screen.name)
    val lines = mutableListOf<String>()
    lines.add("/** No-op callbacks used by previews and tests. */")
    lines.add("object NoOp$type : $type {")
    if (callbacks.isEmpty()) {
        lines.add("    override fun onAction() = Unit")
    }
    for (callback in callbacks) {
        val parameterNames =
            callback.parameters
                .split(',')
                .map { it.substringBefore(':').trim() }
                .filter { it.isNotEmpty() }
        val signature =
            if (parameterNames.isEmpty()) {
                callback.name + "()"
            } else {
                callback.name + "(" + callback.parameters + ")"
            }
        lines.add("    override fun $signature = Unit")
    }
    lines.add("}")
    return lines
}

/** Mutable Compose state holder declaration lines. */
internal fun composeStateHolderLines(
    screen: MtScreen,
    fields: List<ComposeStateField>,
    ctx: ComposeEmitContext,
): List<String> {
    ctx.imports.add("androidx.compose.runtime.Composable")
    ctx.imports.add("androidx.compose.runtime.getValue")
    ctx.imports.add("androidx.compose.runtime.mutableStateOf")
    ctx.imports.add("androidx.compose.runtime.remember")
    ctx.imports.add("androidx.compose.runtime.setValue")
    val holder = composeHolderTypeName(screen.name)
    val stateType = composeStateTypeName(screen.name)
    val lines = mutableListOf<String>()
    lines.add("/** Mutable holder mirroring " + stateType + " for local screen state. */")
    lines.add("class $holder(initial: $stateType = $stateType()) {")
    if (fields.isEmpty()) {
        lines.add("    /** Placeholder loading flag. */")
        lines.add("    var isLoading: Boolean by mutableStateOf(initial.isLoading)")
    }
    for (field in fields) {
        lines.add("    /** Mutable value bound from " + field.path + ". */")
        lines.add(
            "    var " + field.name + ": " + field.type +
                " by mutableStateOf(initial." + field.name + ")",
        )
    }
    lines.add("")
    lines.add("    /** Snapshots the holder into immutable UI state. */")
    lines.add("    fun toUiState(): $stateType = $stateType(")
    if (fields.isEmpty()) {
        lines.add("        isLoading = isLoading,")
    }
    for (field in fields) {
        lines.add("        " + field.name + " = " + field.name + ",")
    }
    lines.add("    )")
    lines.add("")
    lines.add("    /** Replaces every field from immutable UI state. */")
    lines.add("    fun update(state: $stateType) {")
    if (fields.isEmpty()) {
        lines.add("        isLoading = state.isLoading")
    }
    for (field in fields) {
        lines.add("        " + field.name + " = state." + field.name)
    }
    lines.add("    }")
    lines.add("}")
    lines.add("")
    lines.add("/** Remembers a state holder for the " + screen.name + " screen. */")
    lines.add("@Composable")
    lines.add(
        "fun remember" + holder + "(initial: $stateType = $stateType()): $holder =",
    )
    lines.add("    remember(initial) { $holder(initial) }")
    return lines
}
