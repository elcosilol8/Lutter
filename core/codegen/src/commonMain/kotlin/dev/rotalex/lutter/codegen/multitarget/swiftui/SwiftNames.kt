package dev.rotalex.lutter.codegen.multitarget.swiftui

/**
 * Identifier derivation for generated Swift: PascalCase type names,
 * camelCase properties and route cases, reserved-word escaping with
 * backticks, and SF Symbol name normalisation.
 */
public object SwiftNames {
    /** Swift keywords that must be escaped when used as identifiers. */
    public val reservedWords: Set<String> =
        setOf(
            "associatedtype",
            "class",
            "deinit",
            "enum",
            "extension",
            "fileprivate",
            "func",
            "import",
            "init",
            "inout",
            "internal",
            "let",
            "open",
            "operator",
            "private",
            "precedencegroup",
            "protocol",
            "public",
            "rethrows",
            "static",
            "struct",
            "subscript",
            "typealias",
            "var",
            "break",
            "case",
            "continue",
            "default",
            "defer",
            "do",
            "else",
            "fallthrough",
            "for",
            "guard",
            "if",
            "in",
            "repeat",
            "return",
            "switch",
            "where",
            "while",
            "as",
            "Any",
            "catch",
            "false",
            "is",
            "nil",
            "super",
            "self",
            "Self",
            "throw",
            "throws",
            "true",
            "try",
            "Type",
            "Protocol",
        )

    /** Splits a display name into alphanumeric words. */
    public fun words(value: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var previousLower = false
        for (ch in value) {
            when {
                ch.isLetterOrDigit() -> {
                    if (ch.isUpperCase() && previousLower && current.isNotEmpty()) {
                        out += current.toString()
                        current.clear()
                    }
                    current.append(ch)
                    previousLower = ch.isLowerCase()
                }

                else -> {
                    if (current.isNotEmpty()) {
                        out += current.toString()
                        current.clear()
                    }
                    previousLower = false
                }
            }
        }
        if (current.isNotEmpty()) out += current.toString()
        return out
    }

    /** PascalCase type name, never starting with a digit. */
    public fun pascal(
        value: String,
        fallback: String = "Screen",
    ): String {
        val parts = words(value)
        if (parts.isEmpty()) return fallback
        val joined =
            parts.joinToString("") { part ->
                part.lowercase().replaceFirstChar { it.uppercaseChar() }
            }
        return if (joined.first().isDigit()) fallback + joined else joined
    }

    /** camelCase property name, never starting with a digit. */
    public fun camel(
        value: String,
        fallback: String = "value",
    ): String {
        val pascal = pascal(value, "")
        if (pascal.isEmpty()) return fallback
        val result = pascal.replaceFirstChar { it.lowercaseChar() }
        return if (result.first().isDigit()) fallback + pascal else result
    }

    /** Escapes a reserved word with backticks for use as an identifier. */
    public fun identifier(value: String): String = if (value in reservedWords) "`$value`" else value

    /** View struct name for a screen. */
    public fun screenViewName(screenName: String): String {
        val base = pascal(screenName)
        return if (base.endsWith("View")) base else base + "View"
    }

    /** Observable model class name for a screen. */
    public fun screenModelName(screenName: String): String = pascal(screenName) + "Model"

    /** Component view struct name. */
    public fun componentName(componentName: String): String = pascal(componentName, "Component")

    /** Route enum case name for a route string or screen name. */
    public fun routeCase(
        route: String,
        screenName: String,
    ): String {
        val source = route.trim('/').substringAfterLast('/').ifEmpty { screenName }
        return identifier(camel(source, "home"))
    }

    /** App struct name for a document. */
    public fun appName(documentName: String): String {
        val base = pascal(documentName, "App")
        return if (base.endsWith("App")) base else base + "App"
    }

    /** Property name derived from a node id, label and kind. */
    public fun propertyName(
        id: String,
        label: String,
        kind: String,
    ): String {
        val fromLabel = camel(label, "")
        if (fromLabel.isNotEmpty() && label.isNotBlank()) {
            return identifier(fromLabel + kindSuffix(kind))
        }
        val fromId = camel(id, "")
        if (fromId.isNotEmpty()) return identifier(fromId)
        return identifier(camel(kind, "value") + "Value")
    }

    private fun kindSuffix(kind: String): String =
        when (kind) {
            "TextField" -> "Text"
            "Switch", "Checkbox" -> "On"
            "Slider" -> "Value"
            "Tabs" -> "Tab"
            "Dialog" -> "Presented"
            else -> ""
        }

    /** Binding path converted to a Swift member access chain. */
    public fun memberAccess(path: String): String =
        path
            .split('.')
            .filter { it.isNotEmpty() }
            .joinToString(".") { identifier(camel(it, "value")) }

    /** Escapes a string for a Swift double-quoted literal. */
    public fun stringLiteral(value: String): String {
        val out = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '"' -> {
                    out.append("\\\"")
                }

                '\\' -> {
                    out.append("\\\\")
                }

                '\n' -> {
                    out.append("\\n")
                }

                '\r' -> {
                    out.append("\\r")
                }

                '\t' -> {
                    out.append("\\t")
                }

                else -> {
                    if (ch.code < 0x20) {
                        out.append("\\u{").append(ch.code.toString(16)).append('}')
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        return "\"" + out.toString() + "\""
    }

    /**
     * Swift string literal with interpolation for binding placeholders of
     * the form {path} when a resolver supplies the expression.
     */
    public fun interpolatedLiteral(
        value: String,
        resolve: (String) -> String?,
    ): String {
        val out = StringBuilder()
        var index = 0
        while (index < value.length) {
            val open = value.indexOf('{', index)
            if (open < 0) {
                out.append(escapeLiteralPart(value.substring(index)))
                break
            }
            val close = value.indexOf('}', open)
            if (close < 0) {
                out.append(escapeLiteralPart(value.substring(index)))
                break
            }
            val path = value.substring(open + 1, close)
            val expression = resolve(path)
            if (expression == null) {
                out.append(escapeLiteralPart(value.substring(index, close + 1)))
            } else {
                out.append(escapeLiteralPart(value.substring(index, open)))
                out.append("\\(").append(expression).append(')')
            }
            index = close + 1
        }
        return "\"" + out.toString() + "\""
    }

    private fun escapeLiteralPart(part: String): String =
        part
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")

    /** File name for a generated Swift source file. */
    public fun fileName(base: String): String = pascal(base) + ".swift"
}
