package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Conversion from IR values to TypeScript expressions and CSS values.
 *
 * Token references become CSS custom properties in stylesheets and
 * var() expressions inline, while bindings become sanitized member
 * expressions rooted at props or local state.
 */
internal object RwValue {
    /** True when a string is a CSS hex color. */
    fun isHexColor(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("#")) return false
        val hex = trimmed.substring(1)
        return hex.length in setOf(3, 4, 6, 8) &&
            hex.all {
                it.isDigit() || it.lowercaseChar() in 'a'..'f'
            }
    }

    /** Normalizes a hex color to six or eight digits. */
    fun normalizeHexColor(raw: String): String {
        val hex = raw.trim().removePrefix("#").uppercase()
        return when (hex.length) {
            3, 4 -> "#" + hex.map { "$it$it" }.joinToString("")
            6, 8 -> "#$hex"
            else -> "#000000"
        }
    }

    /** CSS color string for an ARGB long. */
    fun colorString(argb: Long): String {
        val alpha = ((argb shr 24) and 0xFF).toInt()
        val red = ((argb shr 16) and 0xFF).toInt()
        val green = ((argb shr 8) and 0xFF).toInt()
        val blue = (argb and 0xFF).toInt()
        return if (alpha == 255) {
            "#" +
                listOf(red, green, blue).joinToString("") {
                    it.toString(16).uppercase().padStart(2, '0')
                }
        } else {
            "rgb($red $green $blue / " + RwFormat.number(alpha / 255.0) + ")"
        }
    }

    /** Alpha channel in the range zero to one. */
    fun colorAlpha(argb: Long): Double = ((argb shr 24) and 0xFF).toInt() / 255.0

    /** CSS var() expression for a theme token. */
    fun tokenCss(name: String): String = "var(" + RwNames.cssVariable(name) + ")"

    /** True when a binding path is a plain dotted member path. */
    fun isSimpleBinding(path: String): Boolean {
        if (path.isBlank()) return false
        return path.split('.').all { segment ->
            val cleaned = segment.removeSuffix("?")
            RwNames.isIdentifier(cleaned) ||
                (cleaned.isNotEmpty() && cleaned.all { it.isDigit() })
        }
    }

    /** Sanitizes a binding path into a member expression. */
    fun bindingExpr(
        path: String,
        params: Set<String> = emptySet(),
    ): String {
        val trimmed = path.trim().removePrefix("this.")
        if (trimmed.isEmpty()) return "undefined"
        val segments = trimmed.split('.').map { it.trim() }.filter { it.isNotEmpty() }
        if (segments.isEmpty()) return "undefined"
        val first = segments.first()
        val root =
            when {
                first in setOf("props", "item", "index", "event") -> {
                    first
                }

                segments.size == 1 && first in params -> {
                    return "props." + RwNames.identifier(first)
                }

                first in params -> {
                    "props." + RwNames.identifier(first)
                }

                else -> {
                    RwNames.identifier(first)
                }
            }
        val builder = StringBuilder(root)
        for (segment in segments.drop(1)) {
            val optional = segment.endsWith("?")
            val cleaned = segment.removeSuffix("?")
            when {
                cleaned.isNotEmpty() && cleaned.all { it.isDigit() } -> {
                    builder.append("[").append(cleaned).append("]")
                }

                RwNames.isIdentifier(cleaned) -> {
                    if (optional) builder.append("?")
                    builder.append(".").append(RwNames.avoidReserved(cleaned))
                }

                else -> {
                    builder.append(".").append(RwNames.camel(cleaned))
                }
            }
        }
        return builder.toString()
    }

    /** TypeScript expression for any IR value. */
    fun expr(
        value: MtValue,
        params: Set<String> = emptySet(),
    ): String =
        when (value) {
            is MtValue.Text -> RwFormat.stringLiteral(value.value)
            is MtValue.Number -> RwFormat.number(value.value)
            is MtValue.Bool -> if (value.value) "true" else "false"
            is MtValue.Color -> RwFormat.stringLiteral(colorString(value.argb))
            is MtValue.TokenRef -> RwFormat.stringLiteral(tokenCss(value.name))
            is MtValue.Binding -> bindingExpr(value.path, params)
            is MtValue.ListValue -> listExpr(value, params)
            is MtValue.MapValue -> mapExpr(value, params)
            MtValue.Null -> "null"
        }

    /** TypeScript array literal. */
    fun listExpr(
        value: MtValue.ListValue,
        params: Set<String> = emptySet(),
    ): String {
        if (value.items.isEmpty()) return "[]"
        return "[" + value.items.joinToString(", ") { expr(it, params) } + "]"
    }

    /** TypeScript object literal with sorted keys. */
    fun mapExpr(
        value: MtValue.MapValue,
        params: Set<String> = emptySet(),
    ): String {
        if (value.entries.isEmpty()) return "{}"
        val inner =
            value.entries.keys.sorted().joinToString(", ") { key ->
                val renderedKey =
                    if (RwNames.isIdentifier(key)) {
                        key
                    } else {
                        RwFormat.stringLiteral(key)
                    }
                renderedKey + ": " + expr(value.entries.getValue(key), params)
            }
        return "{ $inner }"
    }

    /** Numeric value of a prop, accepting unit-suffixed text. */
    fun numberOrNull(value: MtValue?): Double? =
        when (value) {
            is MtValue.Number -> {
                value.value
            }

            is MtValue.Text -> {
                value.value
                    .trim()
                    .removeSuffix("px")
                    .removeSuffix("dp")
                    .removeSuffix("rem")
                    .toDoubleOrNull()
            }

            else -> {
                null
            }
        }

    /** Boolean value of a prop. */
    fun boolOrNull(value: MtValue?): Boolean? =
        when (value) {
            is MtValue.Bool -> {
                value.value
            }

            is MtValue.Text -> {
                when (value.value.trim().lowercase()) {
                    "true", "yes", "1" -> true
                    "false", "no", "0" -> false
                    else -> null
                }
            }

            is MtValue.Number -> {
                value.value != 0.0
            }

            else -> {
                null
            }
        }

    /** Literal text of a prop. */
    fun textOrNull(value: MtValue?): String? = (value as? MtValue.Text)?.value

    /** CSS color value for a prop, or null. */
    fun colorCss(value: MtValue?): String? =
        when (value) {
            is MtValue.Color -> {
                colorString(value.argb)
            }

            is MtValue.TokenRef -> {
                tokenCss(value.name)
            }

            is MtValue.Text -> {
                if (isHexColor(value.value)) {
                    normalizeHexColor(value.value)
                } else {
                    value.value.trim().takeIf { it.isNotEmpty() }
                }
            }

            else -> {
                null
            }
        }

    /** CSS length value for a dimension prop, or null. */
    fun dimensionCss(value: MtValue?): String? =
        when (value) {
            is MtValue.Number -> {
                RwFormat.px(value.value)
            }

            is MtValue.Text -> {
                val trimmed = value.value.trim()
                when {
                    trimmed.endsWith("%") ||
                        trimmed.endsWith("px") ||
                        trimmed.endsWith("rem") ||
                        trimmed.endsWith("em") ||
                        trimmed.endsWith("vw") ||
                        trimmed.endsWith("vh") -> trimmed

                    trimmed == "auto" || trimmed == "wrap" -> "auto"

                    trimmed == "fill" || trimmed == "max" -> "100%"

                    trimmed == "min" -> "min-content"

                    else -> numberOrNull(value)?.let { RwFormat.px(it) }
                }
            }

            is MtValue.TokenRef -> {
                tokenCss(value.name)
            }

            else -> {
                null
            }
        }

    /** Inline style expression when a value is bound at runtime. */
    fun boundStyleExpr(
        value: MtValue?,
        params: Set<String>,
    ): String? = (value as? MtValue.Binding)?.let { bindingExpr(it.path, params) }

    /** JSX inner content for a text-like prop. */
    fun jsxText(
        value: MtValue?,
        params: Set<String> = emptySet(),
    ): String =
        when (value) {
            is MtValue.Text -> RwFormat.escapeJsxText(value.value)
            is MtValue.Number -> RwFormat.number(value.value)
            is MtValue.Bool -> if (value.value) "true" else "false"
            null, MtValue.Null -> ""
            else -> "{" + expr(value, params) + "}"
        }

    /** Condition expression for Conditional nodes. */
    fun conditionExpr(
        value: MtValue?,
        params: Set<String> = emptySet(),
    ): String =
        when (value) {
            is MtValue.Bool -> {
                if (value.value) "true" else "false"
            }

            is MtValue.Text -> {
                val trimmed = value.value.trim()
                when {
                    trimmed == "true" || trimmed == "false" -> {
                        trimmed
                    }

                    trimmed.startsWith("!") -> {
                        "!" + bindingExpr(trimmed.removePrefix("!"), params)
                    }

                    trimmed.contains("==") ||
                        trimmed.contains("!=") ||
                        trimmed.contains(">=") ||
                        trimmed.contains("<=") -> {
                        sanitizeComparison(trimmed, params)
                    }

                    else -> {
                        bindingExpr(trimmed, params)
                    }
                }
            }

            is MtValue.Binding -> {
                bindingExpr(value.path, params)
            }

            null, MtValue.Null -> {
                "true"
            }

            else -> {
                expr(value, params)
            }
        }

    /** Sanitizes a simple comparison written as text. */
    fun sanitizeComparison(
        raw: String,
        params: Set<String>,
    ): String {
        for (operator in listOf("==", "!=", ">=", "<=", ">", "<")) {
            val index = raw.indexOf(operator)
            if (index > 0) {
                val left = raw.substring(0, index).trim()
                val right = raw.substring(index + operator.length).trim()
                val leftExpr =
                    if (left.toDoubleOrNull() != null) {
                        left
                    } else {
                        bindingExpr(left, params)
                    }
                val rightExpr =
                    when {
                        right.toDoubleOrNull() != null -> {
                            right
                        }

                        right == "true" || right == "false" || right == "null" -> {
                            right
                        }

                        right.startsWith("'") || right.startsWith("\"") -> {
                            RwFormat.stringLiteral(right.trim('\'', '"'))
                        }

                        else -> {
                            bindingExpr(right, params)
                        }
                    }
                val jsOperator =
                    when (operator) {
                        "==" -> "==="
                        "!=" -> "!=="
                        else -> operator
                    }
                return "$leftExpr $jsOperator $rightExpr"
            }
        }
        return bindingExpr(raw, params)
    }

    /** Default literal for a declared parameter type. */
    fun defaultForType(type: String): String {
        val typeName = type.trim().lowercase()
        return when (typeName) {
            "string", "text" -> "''"
            "int", "integer", "long", "double", "float", "number" -> "0"
            "bool", "boolean" -> "false"
            "color" -> "'#000000'"
            "list", "array" -> "[]"
            "map", "object" -> "{}"
            else -> "undefined"
        }
    }

    /** Numeric node prop with a default. */
    fun nodeNumber(
        node: MtNode,
        name: String,
        default: Double,
    ): Double = numberOrNull(node.prop(name)) ?: default

    /** Boolean node prop with a default. */
    fun nodeBool(
        node: MtNode,
        name: String,
        default: Boolean,
    ): Boolean = boolOrNull(node.prop(name)) ?: default

    /** First non-empty text prop among names. */
    fun nodeText(
        node: MtNode,
        vararg names: String,
    ): String {
        for (name in names) {
            val value = textOrNull(node.prop(name))
            if (!value.isNullOrEmpty()) return value
        }
        return ""
    }

    /** First present prop value among names. */
    fun firstProp(
        node: MtNode,
        vararg names: String,
    ): MtValue? {
        for (name in names) {
            val value = node.prop(name)
            if (value != null && value != MtValue.Null) return value
        }
        return null
    }
}
