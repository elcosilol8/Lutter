
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * One data binding variable declaration.
 *
 * @property name variable name used in binding expressions.
 * @property type fully qualified type of the variable.
 * @property defaultValue optional default expression for previews.
 */
public data class DeepXmlBindingVariable(
    val name: String,
    val type: String,
    val defaultValue: String = "",
)

/**
 * Data binding layout wrapper, expression and binding adapter emission.
 *
 * Sanitizes a binding variable name, avoiding Java and Kotlin keywords.
 */
public fun deepXmlSanitizeBindingName(
    raw: String,
    fallback: String = "viewModel",
): String {
    var candidate = deepXmlToCamelCase(raw)
    if (candidate.isEmpty()) candidate = fallback
    if (candidate.first().isDigit()) candidate = "v$candidate"
    if (deepXmlIsReservedBindingName(candidate)) candidate += "_"
    return candidate
}

/** Builds a one way binding expression such as `@{viewModel.title}`. */
public fun deepXmlBindingExpression(expression: String): String = "@{" + expression.trim() + "}"

/** Builds a two way binding expression such as `@={viewModel.checked}`. */
public fun deepXmlTwoWayBindingExpression(expression: String): String = "@={" + expression.trim() + "}"

/** Builds a binding expression reading a property path from a variable. */
public fun deepXmlPropertyBinding(
    variable: String,
    propertyPath: String,
    twoWay: Boolean = false,
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val path =
        propertyPath
            .split('.')
            .map { segment -> deepXmlSanitizeBindingName(segment, "value") }
            .joinToString(".")
    val expression = "$safeVariable.$path"
    return if (twoWay) {
        deepXmlTwoWayBindingExpression(expression)
    } else {
        deepXmlBindingExpression(expression)
    }
}

/** Builds a null coalescing binding expression with a fallback literal. */
public fun deepXmlNullCoalescingBinding(
    variable: String,
    property: String,
    fallback: String,
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val safeProperty = deepXmlSanitizeBindingName(property, "value")
    return deepXmlBindingExpression("$safeVariable.$safeProperty ?? $fallback")
}

/** Builds a ternary binding expression choosing between two literals. */
public fun deepXmlTernaryBinding(
    variable: String,
    property: String,
    whenTrue: String,
    whenFalse: String,
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val safeProperty = deepXmlSanitizeBindingName(property, "value")
    return deepXmlBindingExpression("$safeVariable.$safeProperty ? $whenTrue : $whenFalse")
}

/** Builds a visibility binding expression from a boolean property. */
public fun deepXmlVisibilityBinding(
    variable: String,
    property: String,
    goneWhenFalse: Boolean = true,
): String {
    val hidden = if (goneWhenFalse) "View.GONE" else "View.INVISIBLE"
    return deepXmlTernaryBinding(variable, property, "View.VISIBLE", hidden)
}

/** Builds a string concatenation binding expression with a literal suffix. */
public fun deepXmlConcatBinding(
    variable: String,
    property: String,
    suffix: String,
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val safeProperty = deepXmlSanitizeBindingName(property, "value")
    val escapedSuffix = suffix.replace("`", "\\`")
    return deepXmlBindingExpression("$safeVariable.$safeProperty + `$escapedSuffix`")
}

/** Builds a method reference binding expression for click handlers. */
public fun deepXmlMethodBinding(
    variable: String,
    method: String,
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val safeMethod = deepXmlSanitizeBindingName(method, "onClick")
    return deepXmlBindingExpression("$safeVariable::$safeMethod")
}

/** Builds a lambda binding expression passing the view to a handler. */
public fun deepXmlLambdaBinding(
    variable: String,
    method: String,
    argument: String = "",
): String {
    val safeVariable = deepXmlSanitizeBindingName(variable)
    val safeMethod = deepXmlSanitizeBindingName(method, "onClick")
    val call =
        if (argument.isEmpty()) {
            "$safeVariable.$safeMethod()"
        } else {
            "$safeVariable.$safeMethod($argument)"
        }
    return deepXmlBindingExpression("() -> $call")
}

/**
 * Wraps a layout root element in a data binding `<layout>` document.
 *
 * Variables and imports are sorted by name so the generated document is deterministic.
 */
public fun deepXmlEmitBindingLayout(
    rootElement: String,
    variables: List<DeepXmlBindingVariable>,
    imports: List<String> = emptyList(),
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val seen = mutableSetOf<String>()
    for (variable in variables) {
        val safeName = deepXmlSanitizeBindingName(variable.name)
        if (!seen.add(safeName)) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "binding.variable.duplicate",
                    message = "Duplicate binding variable: $safeName",
                    prop = variable.name,
                )
        }
        if (variable.type.isBlank()) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "binding.variable.noType",
                    message = "Binding variable $safeName has no type",
                    prop = variable.name,
                )
        }
    }
    val indent = " ".repeat(options.indentWidth)
    val builder = StringBuilder()
    if (options.includeXmlDeclaration) {
        builder.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
    }
    builder.append("<layout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
    builder
        .append(indent)
        .append("xmlns:app=\"http://schemas.android.com/apk/res-auto\">\n\n")
    builder.append(indent).append("<data>\n")
    for (import in imports.distinct().sorted()) {
        builder
            .append(indent)
            .append(indent)
            .append("<import type=\"")
            .append(deepXmlEscapeAttribute(import))
            .append("\" />\n")
    }
    for (variable in variables.sortedBy { deepXmlSanitizeBindingName(it.name) }) {
        builder
            .append(indent)
            .append(indent)
            .append("<variable\n")
        builder
            .append(indent)
            .append(indent)
            .append(indent)
            .append("name=\"")
            .append(deepXmlSanitizeBindingName(variable.name))
            .append("\"\n")
        builder
            .append(indent)
            .append(indent)
            .append(indent)
            .append("type=\"")
            .append(deepXmlEscapeAttribute(variable.type))
            .append("\"")
        if (variable.defaultValue.isNotEmpty()) {
            builder
                .append("\n")
                .append(indent)
                .append(indent)
                .append(indent)
                .append("default=\"")
                .append(deepXmlEscapeAttribute(variable.defaultValue))
                .append("\"")
        }
        builder.append(" />\n")
    }
    builder.append(indent).append("</data>\n\n")
    builder.append(deepXmlIndentLines(rootElement.trim('\n'), options.indentWidth))
    builder.append("\n</layout>\n")
    return DeepXmlSnippet(builder.toString(), diagnostics)
}

/** True when an attribute value is a data binding expression. */
public fun deepXmlIsBindingExpression(value: String): Boolean =
    value.trim().startsWith("@{") || value.trim().startsWith("@={")

/** True when an attribute value is a two way data binding expression. */
public fun deepXmlIsTwoWayBindingExpression(value: String): Boolean = value.trim().startsWith("@={")

/** Extracts the inner expression from a binding attribute value. */
public fun deepXmlBindingInnerExpression(value: String): String {
    val text = value.trim()
    return when {
        text.startsWith("@={") && text.endsWith("}") -> {
            text.substring(3, text.length - 1).trim()
        }

        text.startsWith("@{") && text.endsWith("}") -> {
            text.substring(2, text.length - 1).trim()
        }

        else -> {
            text
        }
    }
}

/** Collects binding variables referenced by expressions in a layout document. */
public fun deepXmlCollectBindingVariables(source: String): List<String> {
    val root = deepXmlParse(source) ?: return emptyList()
    val variables = mutableSetOf<String>()

    fun visit(element: DeepXmlElement) {
        for ((_, value) in element.attrs) {
            if (deepXmlIsBindingExpression(value)) {
                val inner = deepXmlBindingInnerExpression(value)
                val first = inner.takeWhile { it.isLetterOrDigit() || it == '_' }
                if (first.isNotEmpty()) variables += first
            }
        }
        for (child in element.children) visit(child)
    }
    visit(root)
    return variables.sorted()
}

/**
 * Emits a Kotlin binding adapter stub for a custom attribute.
 *
 * The adapter is emitted as text for the host project; this module never compiles it.
 */
public fun deepXmlEmitBindingAdapter(
    attribute: String,
    viewType: String,
    valueType: String,
    body: String,
): String {
    val functionName = "bind" + deepXmlToPascalCase(attribute.removePrefix("app:"))
    val safeViewType = viewType.substringAfterLast('.')
    return buildString {
        append("@BindingAdapter(")
            .append("\"")
            .append(attribute)
            .append("\")\n")
        append("fun ").append(functionName).append("(view: ").append(safeViewType)
        append(", value: ").append(valueType).append(") {\n")
        append(deepXmlIndentLines(body.trim('\n'), 4)).append("\n")
        append("}")
    }
}

/** Emits a Kotlin inverse binding adapter stub for two way attributes. */
public fun deepXmlEmitInverseBindingAdapter(
    attribute: String,
    viewType: String,
    valueType: String,
    getterBody: String,
    eventAttribute: String,
): String {
    val baseName = deepXmlToPascalCase(attribute.removePrefix("app:"))
    val safeViewType = viewType.substringAfterLast('.')
    return buildString {
        append("@InverseBindingAdapter(attribute = \"").append(attribute)
        append("\", event = \"").append(eventAttribute).append("\")\n")
        append("fun get").append(baseName).append("(view: ").append(safeViewType)
        append("): ").append(valueType).append(" {\n")
        append(deepXmlIndentLines(getterBody.trim('\n'), 4)).append("\n")
        append("}")
    }
}

/** Validates binding expressions in a layout against declared variables. */
public fun deepXmlValidateBindingVariables(
    source: String,
    declaredVariables: List<String>,
): List<DeepXmlDiagnostic> {
    val declared = declaredVariables.map { deepXmlSanitizeBindingName(it) }.toSet()
    val used = deepXmlCollectBindingVariables(source)
    return used
        .filter { it !in declared && it != "View" }
        .map { variable ->
            DeepXmlDiagnostic(
                code = "binding.variable.undeclared",
                message = "Binding variable '$variable' is used but not declared",
                prop = variable,
            )
        }
}
