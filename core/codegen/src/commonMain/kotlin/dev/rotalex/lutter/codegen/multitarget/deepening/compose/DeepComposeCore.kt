
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Core value types and literal emitters shared by the deepening Compose emitters.
 *
 * Severity of a diagnostic produced while emitting Compose code.
 */
public enum class DeepSeverity {
    INFO,
    WARNING,
    ERROR,
}

/**
 * One problem found while validating component properties before emission.
 *
 * @property code stable machine readable diagnostic code.
 * @property message human readable explanation of the problem.
 * @property severity how serious the problem is.
 * @property prop name of the offending property, empty when not property specific.
 */
public data class DeepDiagnostic(
    val code: String,
    val message: String,
    val severity: DeepSeverity = DeepSeverity.ERROR,
    val prop: String = "",
)

/**
 * A fragment of generated Compose code with everything needed to splice it into a file.
 *
 * @property code the emitted Kotlin source fragment.
 * @property imports fully qualified imports the fragment requires.
 * @property diagnostics problems found while producing the fragment.
 */
public data class DeepSnippet(
    val code: String,
    val imports: Set<String> = emptySet(),
    val diagnostics: List<DeepDiagnostic> = emptyList(),
) {
    /** True when no error severity diagnostic was produced. */
    val isValid: Boolean
        get() = diagnostics.none { it.severity == DeepSeverity.ERROR }

    /** Returns a copy whose code is indented by [spaces] spaces on every line. */
    public fun indented(spaces: Int): DeepSnippet = copy(code = deepIndentLines(code, spaces))

    /** Merges this snippet with [other], unioning imports and concatenating diagnostics. */
    public fun mergedWith(
        other: DeepSnippet,
        separator: String = "\n",
    ): DeepSnippet =
        DeepSnippet(
            code = listOf(code, other.code).filter { it.isNotEmpty() }.joinToString(separator),
            imports = imports + other.imports,
            diagnostics = diagnostics + other.diagnostics,
        )
}

/**
 * Options controlling how Compose fragments are laid out.
 *
 * @property indentWidth spaces per indentation level.
 * @property maxLineWidth columns after which argument lists wrap one argument per line.
 * @property trailingComma whether wrapped argument lists end with a trailing comma.
 * @property namedArguments whether arguments are always emitted with their parameter name.
 */
public data class DeepEmitOptions(
    val indentWidth: Int = 4,
    val maxLineWidth: Int = 100,
    val trailingComma: Boolean = true,
    val namedArguments: Boolean = true,
) {
    init {
        require(indentWidth in 1..8) { "indentWidth must be between 1 and 8" }
        require(maxLineWidth >= 40) { "maxLineWidth must be at least 40" }
    }
}

/** Escapes [value] as a double quoted Kotlin string literal, including the quotes. */
public fun deepStringLiteral(value: String): String {
    val builder = StringBuilder(value.length + 2)
    builder.append('"')
    for (char in value) {
        when (char) {
            '"' -> {
                builder.append("\\\"")
            }

            '\\' -> {
                builder.append("\\\\")
            }

            '\n' -> {
                builder.append("\\n")
            }

            '\r' -> {
                builder.append("\\r")
            }

            '\t' -> {
                builder.append("\\t")
            }

            '$' -> {
                builder.append("\\$")
            }

            else -> {
                if (char.code < 0x20 || char.code == 0x7f) {
                    builder.append("\\u")
                    builder.append(char.code.toString(16).padStart(4, '0'))
                } else {
                    builder.append(char)
                }
            }
        }
    }
    builder.append('"')
    return builder.toString()
}

/** Formats [value] as a Kotlin Float literal without scientific notation surprises. */
public fun deepFloatLiteral(value: Float): String {
    if (value.isNaN()) return "Float.NaN"
    if (value.isInfinite()) return if (value > 0f) "Float.POSITIVE_INFINITY" else "Float.NEGATIVE_INFINITY"
    if (value == value.toLong().toFloat() && value in -1_000_000f..1_000_000f) {
        return value.toLong().toString() + "f"
    }
    var text = value.toString()
    if ('E' in text || 'e' in text) {
        text = deepExpandScientific(text)
    }
    if ('.' !in text) text += ".0"
    return text + "f"
}

/** Formats [value] as a Kotlin Double literal. */
public fun deepDoubleLiteral(value: Double): String {
    if (value.isNaN()) return "Double.NaN"
    if (value.isInfinite()) return if (value > 0.0) "Double.POSITIVE_INFINITY" else "Double.NEGATIVE_INFINITY"
    if (value == value.toLong().toDouble() && value in -1_000_000.0..1_000_000.0) {
        return value.toLong().toString() + ".0"
    }
    var text = value.toString()
    if ('E' in text || 'e' in text) text = deepExpandScientific(text)
    if ('.' !in text) text += ".0"
    return text
}

internal fun deepExpandScientific(text: String): String {
    val parts = text.split('E', 'e')
    if (parts.size != 2) return text
    val exponent = parts[1].toIntOrNull() ?: return text
    val mantissa = parts[0]
    val negative = mantissa.startsWith("-")
    val digits = mantissa.removePrefix("-").replace(".", "")
    val pointIndex = mantissa.removePrefix("-").indexOf('.').let { if (it < 0) digits.length else it }
    val shifted = pointIndex + exponent
    val body =
        when {
            shifted <= 0 -> "0." + "0".repeat(-shifted) + digits
            shifted >= digits.length -> digits + "0".repeat(shifted - digits.length)
            else -> digits.substring(0, shifted) + "." + digits.substring(shifted)
        }
    val trimmed = if ('.' in body) body.trimEnd('0').trimEnd('.') else body
    return (if (negative) "-" else "") + trimmed.ifEmpty { "0" }
}

/** Formats a density independent pixel amount as a Compose `dp` literal. */
public fun deepDpLiteral(value: Float): String {
    val number =
        if (value == value.toLong().toFloat()) {
            value.toLong().toString()
        } else {
            deepFloatLiteral(value).removeSuffix("f")
        }
    return number + ".dp"
}

/** Formats a scalable pixel amount as a Compose `sp` literal. */
public fun deepSpLiteral(value: Float): String {
    val number =
        if (value == value.toLong().toFloat()) {
            value.toLong().toString()
        } else {
            deepFloatLiteral(value).removeSuffix("f")
        }
    return number + ".sp"
}

/** Parses a `#RGB`, `#RRGGBB` or `#AARRGGBB` hex color into a Compose `Color` expression. */
public fun deepColorLiteral(hex: String): String {
    val cleaned = hex.trim().removePrefix("#")
    val expanded =
        when (cleaned.length) {
            3 -> cleaned.map { "$it$it" }.joinToString("") { it }.let { "FF$it" }
            4 -> cleaned.map { "$it$it" }.joinToString("") { it }
            6 -> "FF$cleaned"
            8 -> cleaned
            else -> return "Color.Unspecified"
        }
    if (expanded.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) {
        return "Color.Unspecified"
    }
    return "Color(0x" + expanded.uppercase() + ")"
}

/** Indents every non blank line of [code] by [spaces] spaces. */
public fun deepIndentLines(
    code: String,
    spaces: Int,
): String {
    if (spaces <= 0 || code.isEmpty()) return code
    val prefix = " ".repeat(spaces)
    return code.lines().joinToString("\n") { line ->
        if (line.isBlank()) line else prefix + line
    }
}

/** Removes the common leading indentation shared by all non blank lines of [code]. */
public fun deepDedentLines(code: String): String {
    val lines = code.lines()
    val common =
        lines
            .filter { it.isNotBlank() }
            .minOfOrNull { line -> line.takeWhile { it == ' ' }.length } ?: 0
    if (common == 0) return code
    return lines.joinToString("\n") { line ->
        if (line.isBlank()) "" else line.drop(common)
    }
}

/**
 * Formats a composable call, wrapping one argument per line when it exceeds the width budget.
 *
 * @param name composable function name.
 * @param args already formatted named arguments in emission order.
 * @param trailingLambda body of the trailing content lambda, empty when the call has none.
 * @param options layout options.
 */
public fun deepFormatCall(
    name: String,
    args: List<String>,
    trailingLambda: String = "",
    options: DeepEmitOptions = DeepEmitOptions(),
    trailingParameter: String = "",
): String {
    val indent = " ".repeat(options.indentWidth)
    if (args.isEmpty() && trailingLambda.isEmpty()) return "$name()"
    val singleLine = name + "(" + args.joinToString(", ") + ")"
    val fits = singleLine.length <= options.maxLineWidth && args.none { '\n' in it }
    val head =
        when {
            args.isEmpty() -> {
                "$name("
            }

            fits -> {
                singleLine.removeSuffix(")") + if (trailingLambda.isEmpty()) ")" else ")"
            }

            else -> {
                buildString {
                    append(name).append("(\n")
                    args.forEachIndexed { index, arg ->
                        append(deepIndentLines(arg, options.indentWidth))
                        if (index < args.lastIndex || options.trailingComma) append(",")
                        append("\n")
                    }
                    append(")")
                }
            }
        }
    if (trailingLambda.isEmpty()) return head
    val body = deepIndentLines(trailingLambda.trim('\n'), options.indentWidth)
    val parameter = if (trailingParameter.isEmpty()) "" else " $trailingParameter ->"
    return head + " {" + parameter + "\n" + body + "\n}"
}

/** Joins modifier expressions into one chain rooted at `Modifier`, dropping blanks and duplicates. */
public fun deepModifierChain(parts: List<String>): String {
    val cleaned = parts.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    if (cleaned.isEmpty()) return ""
    return cleaned.joinToString(separator = "\n    .", prefix = "Modifier\n    .")
}

/** Builds a semantics modifier expression from its parts, or empty when there is nothing to say. */
public fun deepSemanticsModifier(
    mergeDescendants: Boolean,
    role: String = "",
    contentDescription: String = "",
    stateDescription: String = "",
    heading: Boolean = false,
    liveRegion: String = "",
): String {
    val lines = mutableListOf<String>()
    if (role.isNotEmpty()) lines += "role = Role.$role"
    if (contentDescription.isNotEmpty()) {
        lines += "contentDescription = " + deepStringLiteral(contentDescription)
    }
    if (stateDescription.isNotEmpty()) {
        lines += "stateDescription = " + deepStringLiteral(stateDescription)
    }
    if (heading) lines += "heading()"
    if (liveRegion.isNotEmpty()) lines += "liveRegion = LiveRegionMode.$liveRegion"
    if (lines.isEmpty() && !mergeDescendants) return ""
    val mergeArg = if (mergeDescendants) "mergeDescendants = true" else ""
    val body = lines.joinToString("\n") { "    $it" }
    return if (body.isEmpty()) {
        "semantics($mergeArg) { }"
    } else {
        "semantics($mergeArg) {\n$body\n}"
    }
}

/** Returns the imports implied by a semantics modifier built with the same arguments. */
public fun deepSemanticsImports(
    role: String = "",
    heading: Boolean = false,
    liveRegion: String = "",
): Set<String> {
    val imports = mutableSetOf("androidx.compose.ui.semantics.semantics")
    if (role.isNotEmpty()) imports += "androidx.compose.ui.semantics.Role"
    imports += "androidx.compose.ui.semantics.contentDescription"
    if (heading) imports += "androidx.compose.ui.semantics.heading"
    if (liveRegion.isNotEmpty()) imports += "androidx.compose.ui.semantics.LiveRegionMode"
    imports += "androidx.compose.ui.semantics.stateDescription"
    return imports
}
