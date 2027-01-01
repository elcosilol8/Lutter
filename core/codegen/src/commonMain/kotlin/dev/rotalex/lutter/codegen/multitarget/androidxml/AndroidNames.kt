
package dev.rotalex.lutter.codegen.multitarget.androidxml

/**
 * Identifier and resource naming for generated Android code.
 *
 * Kotlin words that cannot be used as plain generated identifiers.
 */
internal val androidReservedWords: Set<String> =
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
        "value",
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
internal fun androidNameWords(raw: String): List<String> {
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
internal fun androidPascalCase(
    raw: String,
    fallback: String = "Generated",
): String {
    val joined =
        androidNameWords(raw).joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercase() }
        }
    val safe = if (joined.isEmpty()) fallback else joined
    return if (safe.first().isDigit()) "N$safe" else safe
}

/** Converts a free form name to camelCase. */
internal fun androidCamelCase(
    raw: String,
    fallback: String = "generated",
): String {
    val pascal = androidPascalCase(raw, fallback.replaceFirstChar { it.uppercase() })
    val camel = pascal.replaceFirstChar { it.lowercase() }
    return if (camel in androidReservedWords) camel + "Value" else camel
}

/** Converts a free form name to a valid Android resource name. */
internal fun androidResourceName(
    raw: String,
    fallback: String = "generated",
): String {
    val joined =
        androidNameWords(raw)
            .joinToString("_") { it.lowercase() }
            .filter { it.isLetterOrDigit() || it == '_' }
    val safe = joined.ifBlank { fallback }
    return if (safe.first().isDigit()) "n_$safe" else safe
}

/** Layout file base name for a screen. */
internal fun androidScreenLayoutName(screenName: String): String = "screen_" + androidResourceName(screenName, "screen")

/** Layout file base name for a component. */
internal fun androidComponentLayoutName(componentName: String): String =
    "component_" + androidResourceName(componentName, "component")

/** Fragment class name for a screen. */
internal fun androidFragmentName(screenName: String): String = androidPascalCase(screenName, "Screen") + "Fragment"

/** Activity class name for a screen. */
internal fun androidActivityName(screenName: String): String = androidPascalCase(screenName, "Screen") + "Activity"

/** Binding class name for a screen or component. */
internal fun androidBindingName(ownerName: String): String = androidPascalCase(ownerName, "Screen") + "Binding"

/** State class name for a screen. */
internal fun androidStateName(screenName: String): String = androidPascalCase(screenName, "Screen") + "UiState"

/** Listener interface name for a screen. */
internal fun androidListenerName(screenName: String): String = androidPascalCase(screenName, "Screen") + "Listener"

/** Escapes a string for inclusion inside a Kotlin string literal. */
internal fun androidEscapeKotlinString(raw: String): String {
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
internal fun androidKotlinStringLiteral(raw: String): String = "\"" + androidEscapeKotlinString(raw) + "\""

/** Formats a double without a trailing decimal part when integral. */
internal fun androidFormatNumber(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val rounded = kotlin.math.round(value)
    return if (kotlin.math.abs(value - rounded) < 0.0000001 && kotlin.math.abs(value) < 1e15) {
        rounded.toLong().toString()
    } else {
        value.toString().trimEnd('0').trimEnd('.')
    }
}

/** Formats an ARGB value as an Android hex color. */
internal fun androidHexColor(argb: Long): String {
    val masked = argb and 0xFFFFFFFFL
    return "#" + masked.toString(16).uppercase().padStart(8, '0')
}

/** Parses a hex color text with an optional leading hash. */
internal fun androidParseHexColor(raw: String): Long? {
    val text = raw.trim().removePrefix("#")
    if (text.length != 6 && text.length != 8) return null
    val parsed = text.toLongOrNull(16) ?: return null
    return if (text.length == 6) parsed or 0xFF000000L else parsed
}

/** Returns whether a binding path is a dotted chain of identifiers. */
internal fun androidIsValidBindingPath(path: String): Boolean {
    if (path.isBlank()) return false
    return path.split('.').all { segment ->
        segment.isNotEmpty() &&
            (segment.first().isLetter() || segment.first() == '_') &&
            segment.all { it.isLetterOrDigit() || it == '_' }
    }
}

/** Segments of a binding path, ignoring empty parts. */
internal fun androidBindingSegments(path: String): List<String> =
    path.split('.').map { it.trim() }.filter { it.isNotEmpty() }

/** Leaf segment of a binding path. */
internal fun androidBindingLeaf(path: String): String = androidBindingSegments(path).lastOrNull() ?: "value"

/** State field name for a binding path. */
internal fun androidBindingFieldName(path: String): String {
    val segments = androidBindingSegments(path).dropWhile { it == "state" || it == "uiState" }
    if (segments.isEmpty()) return "value"
    return segments
        .mapIndexed { index, segment ->
            if (index == 0) androidCamelCase(segment, "value") else androidPascalCase(segment, "Value")
        }.joinToString("")
}

/** Allocates unique names inside one generated file or layout. */
internal class AndroidNameAllocator {
    private val used = mutableSetOf<String>()

    /** Claims a name, suffixing a counter when it was already taken. */
    fun claim(base: String): String {
        if (used.add(base)) return base
        var counter = 2
        while (true) {
            val candidate = base + "_" + counter
            if (used.add(candidate)) return candidate
            counter++
        }
    }

    /** Returns whether a name was already claimed. */
    fun isClaimed(name: String): Boolean = name in used

    /** Number of claimed names. */
    fun size(): Int = used.size
}
