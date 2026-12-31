
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * State field and listener extraction plus state generation.
 *
 * One immutable UI state field inferred from bindings in a screen.
 */
internal data class AndroidStateField(
    val name: String,
    val path: String,
    val type: String,
    val defaultExpr: String,
    val origin: String,
)

/** One listener method inferred from actions and value changes. */
internal data class AndroidListenerMethod(
    val name: String,
    val parameters: String,
    val origin: String,
)

/** Builds a complete Kotlin file from a package, imports and body lines. */
internal fun androidKotlinFile(
    packageName: String,
    imports: Set<String>,
    body: List<String>,
    fileDoc: String,
): String {
    val lines = mutableListOf<String>()
    lines.add("/**")
    for (line in fileDoc.lines()) lines.add(" * $line")
    lines.add(" */")
    lines.add("package $packageName")
    lines.add("")
    for (import in imports.filter { it.isNotBlank() }.sorted()) {
        lines.add("import $import")
    }
    if (imports.isNotEmpty()) lines.add("")
    lines.addAll(body.dropWhile { it.isEmpty() }.dropLastWhile { it.isEmpty() })
    return lines.joinToString("\n") + "\n"
}

/** Infers a Kotlin type for a binding from the property that uses it. */
internal fun androidInferBindingType(
    nodeKind: String,
    propName: String,
    leaf: String,
): String {
    val key = androidCatalogKey(leaf)
    return when {
        propName in setOf("checked", "selected", "visible", "enabled", "condition") -> "Boolean"
        nodeKind in setOf("Switch", "Checkbox", "Chip") -> "Boolean"
        nodeKind == "TextField" && propName in setOf("value", "text") -> "String"
        nodeKind == "Slider" && propName == "value" -> "Float"
        nodeKind == "Progress" && propName == "value" -> "Float"
        propName == "items" -> "List<String>"
        propName in setOf("value", "min", "max", "fontSize", "padding", "gap", "width", "height") -> "Double"
        key.startsWith("is") || key.startsWith("has") || key.startsWith("show") -> "Boolean"
        key.endsWith("count") || key.endsWith("index") || key.endsWith("total") -> "Int"
        key.endsWith("items") || key.endsWith("list") || key.endsWith("entries") -> "List<String>"
        else -> "String"
    }
}

/** Default expression for an inferred state field type. */
internal fun androidStateDefault(
    type: String,
    node: MtNode,
    propName: String,
): String {
    val sibling =
        when (propName) {
            "checked", "selected" -> node.androidBoolProp("checked") ?: node.androidBoolProp("selected")
            "visible" -> node.androidBoolProp("visible")
            "enabled" -> node.androidBoolProp("enabled")
            else -> null
        }
    val typeName = type
    return when (typeName) {
        "Boolean" -> {
            (sibling ?: false).toString()
        }

        "Float" -> {
            androidFormatNumber(node.androidNumberProp("value") ?: 0.0) + "f"
        }

        "Double" -> {
            androidFormatNumber(node.androidNumberProp(propName) ?: 0.0) + ".0"
        }

        "Int" -> {
            androidFormatNumber(node.androidNumberProp(propName) ?: 0.0)
        }

        "List<String>" -> {
            "emptyList()"
        }

        else -> {
            val text = node.androidFirstText("text", "label", "value")
            if (text != null && propName in setOf("text", "label", "value")) {
                androidKotlinStringLiteral(text)
            } else {
                "\"\""
            }
        }
    }
}

/** Collects state fields from every binding inside a node tree. */
internal fun collectAndroidStateFields(root: MtNode): List<AndroidStateField> {
    val fields = linkedMapOf<String, AndroidStateField>()

    fun register(
        node: MtNode,
        propName: String,
        path: String,
    ) {
        if (!androidIsValidBindingPath(path)) return
        val segments = androidBindingSegments(path)
        if (segments.firstOrNull() in setOf("item", "theme", "route")) return
        val name = androidBindingFieldName(path)
        if (name in fields) return
        val type = androidInferBindingType(node.kind, propName, androidBindingLeaf(path))
        fields[name] =
            AndroidStateField(
                name = name,
                path = path,
                type = type,
                defaultExpr = androidStateDefault(type, node, propName),
                origin = node.id.value + "." + propName,
            )
    }

    fun visit(node: MtNode) {
        for (prop in node.props) {
            val value = prop.value
            if (value is MtValue.Binding) register(node, prop.name, value.path)
            if (prop.name == "condition" &&
                value is MtValue.Text &&
                androidIsValidBindingPath(value.value)
            ) {
                register(node, prop.name, value.value)
            }
        }
        for (child in node.children) visit(child)
    }
    visit(root)
    return fields.values.sortedBy { it.name }
}

/** Change listener name for an editable node. */
internal fun androidChangeListenerName(
    node: MtNode,
    suffix: String,
): String {
    val binding = node.props.firstOrNull { it.value is MtValue.Binding }?.value as? MtValue.Binding
    val field =
        binding?.let { androidBindingFieldName(it.path) }
            ?: androidCamelCase(node.id.value, "field") + androidPascalCase(suffix, "Value")
    return "on" + androidPascalCase(field, "Value") + "Change"
}

/** Collects listener methods from actions, routes and editable controls. */
internal fun collectAndroidListenerMethods(root: MtNode): List<AndroidListenerMethod> {
    val methods = linkedMapOf<String, AndroidListenerMethod>()

    fun add(
        name: String,
        parameters: String,
        origin: String,
    ) {
        val safe = if (name in androidReservedWords) name + "Action" else androidCamelCase(name, "onAction")
        methods.getOrPut(safe) { AndroidListenerMethod(safe, parameters, origin) }
    }

    fun visit(node: MtNode) {
        val action = node.androidFirstText("onClick", "action")
        if (action != null) add(action, "", node.id.value + ".onClick")
        if (node.androidFirstText("route") != null) {
            add("onNavigate", "route: String", node.id.value + ".route")
        }
        when (node.kind) {
            "TextField" -> {
                add(
                    androidChangeListenerName(node, "text"),
                    "value: String",
                    node.id.value,
                )
            }

            "Switch", "Checkbox", "Chip" -> {
                add(
                    androidChangeListenerName(node, "checked"),
                    "checked: Boolean",
                    node.id.value,
                )
            }

            "Slider" -> {
                add(
                    androidChangeListenerName(node, "value"),
                    "value: Float",
                    node.id.value,
                )
            }

            "Tabs", "BottomBar" -> {
                add(
                    "on" + androidPascalCase(node.id.value, "Selection") + "Selected",
                    "index: Int",
                    node.id.value,
                )
            }

            "Dialog" -> {
                val dismiss = node.androidFirstText("onDismiss")
                if (dismiss != null) add(dismiss, "", node.id.value + ".onDismiss")
            }

            else -> {
            }
        }
        for (child in node.children) visit(child)
    }
    visit(root)
    return methods.values.sortedBy { it.name }
}

/** Generates the immutable UI state file for one screen. */
internal fun generateAndroidStateFile(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val fields = collectAndroidStateFields(screen.root)
    val type = androidStateName(screen.name)
    val body = mutableListOf<String>()
    body.add("/** Immutable UI state for the " + screen.name + " screen. */")
    body.add("data class $type(")
    if (fields.isEmpty()) {
        body.add("    /** Placeholder kept so screens always receive a state value. */")
        body.add("    val isLoading: Boolean = false,")
    }
    for (field in fields) {
        body.add("    /** Bound from " + field.path + " at " + field.origin + ". */")
        body.add("    val " + field.name + ": " + field.type + " = " + field.defaultExpr + ",")
    }
    body.add(")")
    val content =
        androidKotlinFile(
            options.subPackage("state"),
            emptySet(),
            body,
            "Generated state for the " + screen.name + " screen. Regenerate instead of editing.",
        )
    return MtGeneratedFile(
        options.kotlinFilePath("state", androidPascalCase(screen.name, "Screen") + "State.kt"),
        content,
    )
}
