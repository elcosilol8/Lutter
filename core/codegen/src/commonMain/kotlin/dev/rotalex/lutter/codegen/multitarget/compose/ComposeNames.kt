
package dev.rotalex.lutter.codegen.multitarget.compose

/**
 * Identifier, literal and binding path formatting for generated Compose code.
 *
 * Kotlin words that cannot be used as plain generated identifiers.
 */
internal val composeReservedWords: Set<String> =
    setOf(
        "as",
        "break",
        "class",
        "continue",
        "do",
        "else",
        "false",
        "for",
        "fun",
        "if",
        "in",
        "interface",
        "is",
        "null",
        "object",
        "package",
        "return",
        "super",
        "this",
        "throw",
        "true",
        "try",
        "typealias",
        "typeof",
        "val",
        "var",
        "when",
        "while",
        "data",
        "sealed",
        "inner",
        "where",
        "by",
        "constructor",
        "delegate",
        "dynamic",
        "field",
        "file",
        "finally",
        "get",
        "import",
        "init",
        "param",
        "property",
        "receiver",
        "set",
        "setparam",
        "actual",
        "abstract",
        "annotation",
        "companion",
        "const",
        "crossinline",
        "enum",
        "expect",
        "external",
        "final",
        "infix",
        "inline",
        "internal",
        "lateinit",
        "noinline",
        "open",
        "operator",
        "out",
        "override",
        "private",
        "protected",
        "public",
        "reified",
        "suspend",
        "tailrec",
        "vararg",
        "yield",
    )

/** Splits a free form name into alphanumeric words. */
internal fun composeNameWords(raw: String): List<String> {
    val words = mutableListOf<String>()
    val current = StringBuilder()
    var previousLower = false
    for (char in raw) {
        when {
            char.isLetterOrDigit() -> {
                if (char.isUpperCase() && previousLower && current.isNotEmpty()) {
                    words.add(current.toString())
                    current.clear()
                }
                current.append(char)
                previousLower = char.isLowerCase() || char.isDigit()
            }

            else -> {
                if (current.isNotEmpty()) words.add(current.toString())
                current.clear()
                previousLower = false
            }
        }
    }
    if (current.isNotEmpty()) words.add(current.toString())
    return words
}

/** Converts a free form name to PascalCase. */
internal fun composePascalCase(
    raw: String,
    fallback: String = "Generated",
): String {
    val joined =
        composeNameWords(raw).joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercase() }
        }
    val safe = if (joined.isEmpty()) fallback else joined
    return if (safe.first().isDigit()) "N$safe" else safe
}

/** Converts a free form name to camelCase. */
internal fun composeCamelCase(
    raw: String,
    fallback: String = "generated",
): String {
    val pascal = composePascalCase(raw, fallback.replaceFirstChar { it.uppercase() })
    val camel = pascal.replaceFirstChar { it.lowercase() }
    return if (camel in composeReservedWords) camel + "Value" else camel
}

/** Converts a free form name to snake_case. */
internal fun composeSnakeCase(
    raw: String,
    fallback: String = "generated",
): String {
    val joined = composeNameWords(raw).joinToString("_") { it.lowercase() }
    return joined.ifBlank { fallback }
}

/** Converts a free form name to UPPER_SNAKE_CASE. */
internal fun composeUpperSnakeCase(
    raw: String,
    fallback: String = "GENERATED",
): String = composeSnakeCase(raw, fallback.lowercase()).uppercase()

/** Makes a raw identifier safe for generated Kotlin, escaping reserved words. */
internal fun composeSafeIdentifier(
    raw: String,
    fallback: String = "value",
): String {
    val camel = composeCamelCase(raw, fallback)
    return if (camel in composeReservedWords) "`$camel`" else camel
}

/** Function name for a screen composable. */
internal fun composeScreenFunctionName(screenName: String): String = composePascalCase(screenName, "Screen") + "Screen"

/** Function name for a component composable. */
internal fun composeComponentFunctionName(componentName: String): String = composePascalCase(componentName, "Component")

/** Type name for the immutable UI state of a screen. */
internal fun composeStateTypeName(screenName: String): String = composePascalCase(screenName, "Screen") + "UiState"

/** Type name for the callback contract of a screen. */
internal fun composeCallbacksTypeName(screenName: String): String =
    composePascalCase(screenName, "Screen") + "Callbacks"

/** Type name for the mutable state holder of a screen. */
internal fun composeHolderTypeName(screenName: String): String = composePascalCase(screenName, "Screen") + "StateHolder"

/** Property name for a theme token inside the generated token object. */
internal fun composeTokenPropertyName(tokenName: String): String {
    val leaf = tokenName.substringAfterLast('.').substringAfterLast('/')
    return composeCamelCase(leaf, "token")
}

/** Constant name for a navigation route. */
internal fun composeRouteConstantName(screenName: String): String = composeUpperSnakeCase(screenName, "screen")

/** Local variable name derived from a node identifier. */
internal fun composeNodeVariableName(
    nodeId: String,
    suffix: String,
): String = composeCamelCase(nodeId, "node") + composePascalCase(suffix, "State")

/** Escapes a string for inclusion inside a Kotlin string literal. */
internal fun composeEscapeKotlinString(raw: String): String {
    val builder = StringBuilder()
    for (char in raw) {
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
                if (char.code < 0x20) {
                    builder.append("\\u")
                    builder.append(char.code.toString(16).padStart(4, '0'))
                } else {
                    builder.append(char)
                }
            }
        }
    }
    return builder.toString()
}

/** Renders a Kotlin string literal including quotes. */
internal fun composeKotlinStringLiteral(raw: String): String = "\"" + composeEscapeKotlinString(raw) + "\""

/** Formats a double without a trailing decimal part when it is integral. */
internal fun composeFormatNumber(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val rounded = kotlin.math.round(value)
    return if (kotlin.math.abs(value - rounded) < 0.0000001 && kotlin.math.abs(value) < 1e15) {
        rounded.toLong().toString()
    } else {
        var text = value.toString()
        if (text.contains('E') || text.contains('e')) text = formatPlainDecimal(value)
        text.trimEnd('0').trimEnd('.')
    }
}

private fun formatPlainDecimal(value: Double): String {
    val scaled = kotlin.math.round(value * 1000000.0).toLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = kotlin.math.abs(scaled)
    val whole = absolute / 1000000L
    val fraction = (absolute % 1000000L).toString().padStart(6, '0')
    return sign + whole.toString() + "." + fraction
}

/** Formats a float literal for generated Kotlin. */
internal fun composeFloatLiteral(value: Double): String = composeFormatNumber(value) + "f"

/** Formats an ARGB value as a Compose Color constructor expression. */
internal fun composeColorLiteral(argb: Long): String {
    val masked = argb and 0xFFFFFFFFL
    return "Color(0x" + masked.toString(16).uppercase().padStart(8, '0') + ")"
}

/** Returns the alpha channel of an ARGB value in the range 0 to 255. */
internal fun composeArgbAlpha(argb: Long): Long = (argb shr 24) and 0xFFL

/** Parses a hex color text such as a hash followed by RRGGBB or AARRGGBB. */
internal fun composeParseHexColor(raw: String): Long? {
    val text = raw.trim().removePrefix("#")
    if (text.length != 6 && text.length != 8) return null
    val parsed = text.toLongOrNull(16) ?: return null
    return if (text.length == 6) parsed or 0xFF000000L else parsed
}

/** Returns whether a binding path is a dotted chain of identifiers. */
internal fun composeIsValidBindingPath(path: String): Boolean {
    if (path.isBlank()) return false
    return path.split('.').all { segment ->
        segment.isNotEmpty() &&
            (segment.first().isLetter() || segment.first() == '_') &&
            segment.all { it.isLetterOrDigit() || it == '_' }
    }
}

/** Segments of a binding path, ignoring empty parts. */
internal fun composeBindingSegments(path: String): List<String> =
    path.split('.').map { it.trim() }.filter { it.isNotEmpty() }

/** Leaf segment of a binding path. */
internal fun composeBindingLeaf(path: String): String = composeBindingSegments(path).lastOrNull() ?: "value"

/** State field name for a binding path. */
internal fun composeBindingFieldName(path: String): String {
    val segments = composeBindingSegments(path).dropWhile { it == "state" || it == "uiState" }
    if (segments.isEmpty()) return "value"
    return segments
        .mapIndexed { index, segment ->
            if (index == 0) composeCamelCase(segment, "value") else composePascalCase(segment, "Value")
        }.joinToString("")
}

/** Allocates unique names inside one generated file or declaration. */
internal class ComposeNameAllocator {
    private val used = mutableSetOf<String>()

    /** Claims a name, suffixing a counter when it was already taken. */
    fun claim(base: String): String {
        if (used.add(base)) return base
        var counter = 2
        while (true) {
            val candidate = base + counter
            if (used.add(candidate)) return candidate
            counter++
        }
    }

    /** Returns whether a name was already claimed. */
    fun isClaimed(name: String): Boolean = name in used

    /** Number of claimed names. */
    fun size(): Int = used.size
}
