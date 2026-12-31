package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Conversion from multi-target IR values to TypeScript expressions.
 *
 * Colors become hex or rgba strings, token references resolve against the
 * generated theme object, and bindings become sanitized member expressions
 * rooted at props, state variables or repeat item variables.
 */
internal object RnValue {
    /** Theme groups a token reference can resolve into. */
    enum class TokenGroup { COLORS, SPACING, TYPOGRAPHY, RADII, ELEVATION, OTHER }

    /** Classifies a token by its name and value shape. */
    fun tokenGroup(
        name: String,
        value: MtValue?,
    ): TokenGroup {
        val lower = name.lowercase()
        return when {
            value is MtValue.Color -> {
                TokenGroup.COLORS
            }

            lower.startsWith("color") ||
                lower.contains("surface") ||
                lower.contains("primary") ||
                lower.contains("secondary") ||
                lower.contains("background") ||
                (lower.contains("on") && lower.length > 2 && lower[2].isUpperCase()) -> {
                TokenGroup.COLORS
            }

            lower.startsWith("spacing") ||
                lower.startsWith("space") ||
                lower.startsWith("gap") ||
                lower.startsWith("padding") ||
                lower.startsWith("margin") -> {
                TokenGroup.SPACING
            }

            lower.startsWith("font") ||
                lower.startsWith("text") ||
                lower.startsWith("type") ||
                (lower.contains("size") && lower.contains("font")) -> {
                TokenGroup.TYPOGRAPHY
            }

            lower.startsWith("radius") ||
                lower.startsWith("corner") ||
                lower.startsWith("shape") -> {
                TokenGroup.RADII
            }

            lower.startsWith("elevation") || lower.startsWith("shadow") -> {
                TokenGroup.ELEVATION
            }

            value is MtValue.Text && isHexColor(value.value) -> {
                TokenGroup.COLORS
            }

            else -> {
                TokenGroup.OTHER
            }
        }
    }

    /** Property name of a token group inside the generated theme object. */
    fun tokenGroupProperty(group: TokenGroup): String =
        when (group) {
            TokenGroup.COLORS -> "colors"
            TokenGroup.SPACING -> "spacing"
            TokenGroup.TYPOGRAPHY -> "typography"
            TokenGroup.RADII -> "radii"
            TokenGroup.ELEVATION -> "elevation"
            TokenGroup.OTHER -> "tokens"
        }

    /** Theme expression for a token reference. */
    fun tokenExpr(
        name: String,
        value: MtValue? = null,
    ): String {
        val group = tokenGroupProperty(tokenGroup(name, value))
        return "theme.$group." + RnNames.tokenKey(name)
    }

    /** True when a string looks like a CSS hex color. */
    fun isHexColor(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("#")) return false
        val hex = trimmed.substring(1)
        return hex.length in setOf(3, 4, 6, 8) &&
            hex.all {
                it.isDigit() || it.lowercaseChar() in 'a'..'f'
            }
    }

    /** Normalizes a hex color to six or eight uppercase digits. */
    fun normalizeHexColor(raw: String): String {
        val hex = raw.trim().removePrefix("#").uppercase()
        return when (hex.length) {
            3 -> "#" + hex.map { "$it$it" }.joinToString("")
            4 -> "#" + hex.map { "$it$it" }.joinToString("")
            6, 8 -> "#$hex"
            else -> "#000000"
        }
    }

    /** Converts an ARGB long to a React Native color string. */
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
            val opacity = RnFormat.number(alpha / 255.0)
            "rgba($red, $green, $blue, $opacity)"
        }
    }

    /** Alpha channel of an ARGB long in the range zero to one. */
    fun colorAlpha(argb: Long): Double = ((argb shr 24) and 0xFF).toInt() / 255.0

    /** True when a binding path is a plain dotted member path. */
    fun isSimpleBinding(path: String): Boolean {
        if (path.isBlank()) return false
        return path.split('.').all { segment ->
            val cleaned = segment.removeSuffix("?")
            RnNames.isIdentifier(cleaned) ||
                (cleaned.isNotEmpty() && cleaned.all { it.isDigit() })
        }
    }

    /**
     * Sanitizes a binding path into a TypeScript member expression.
     *
     * A single identifier matching a declared parameter reads from props.
     * Numeric segments become index access. Anything else is camel-cased
     * segment by segment so generation never emits invalid syntax.
     */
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
                first in setOf("props", "item", "index", "event", "route", "navigation") -> first
                segments.size == 1 && first in params -> return "props." + RnNames.identifier(first)
                first in params -> "props." + RnNames.identifier(first)
                else -> RnNames.identifier(first)
            }
        val builder = StringBuilder(root)
        for (segment in segments.drop(1)) {
            val optional = segment.endsWith("?")
            val cleaned = segment.removeSuffix("?")
            when {
                cleaned.isNotEmpty() && cleaned.all { it.isDigit() } -> {
                    builder.append("[").append(cleaned).append("]")
                }

                RnNames.isIdentifier(cleaned) -> {
                    if (optional) builder.append("?")
                    builder.append(".").append(RnNames.avoidReserved(cleaned))
                }

                else -> {
                    builder.append(".").append(RnNames.camel(cleaned))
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
            is MtValue.Text -> RnFormat.stringLiteral(value.value)
            is MtValue.Number -> RnFormat.number(value.value)
            is MtValue.Bool -> if (value.value) "true" else "false"
            is MtValue.Color -> RnFormat.stringLiteral(colorString(value.argb))
            is MtValue.TokenRef -> tokenExpr(value.name)
            is MtValue.Binding -> bindingExpr(value.path, params)
            is MtValue.ListValue -> listExpr(value, params)
            is MtValue.MapValue -> mapExpr(value, params)
            MtValue.Null -> "null"
        }

    /** TypeScript array literal for a list value. */
    fun listExpr(
        value: MtValue.ListValue,
        params: Set<String> = emptySet(),
    ): String {
        if (value.items.isEmpty()) return "[]"
        return "[" + value.items.joinToString(", ") { expr(it, params) } + "]"
    }

    /** TypeScript object literal for a map value, keys sorted. */
    fun mapExpr(
        value: MtValue.MapValue,
        params: Set<String> = emptySet(),
    ): String {
        if (value.entries.isEmpty()) return "{}"
        val inner =
            value.entries.keys.sorted().joinToString(", ") { key ->
                val renderedKey =
                    if (RnNames.isIdentifier(key)) {
                        key
                    } else {
                        RnFormat.stringLiteral(key)
                    }
                renderedKey + ": " + expr(value.entries.getValue(key), params)
            }
        return "{ $inner }"
    }

    /** Numeric value of a prop, accepting numeric text as a fallback. */
    fun numberOrNull(value: MtValue?): Double? =
        when (value) {
            is MtValue.Number -> {
                value.value
            }

            is MtValue.Text -> {
                value.value
                    .trim()
                    .removeSuffix("dp")
                    .removeSuffix("px")
                    .toDoubleOrNull()
            }

            else -> {
                null
            }
        }

    /** Boolean value of a prop, accepting common text forms. */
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

    /** Text value of a prop when it is a literal string. */
    fun textOrNull(value: MtValue?): String? = (value as? MtValue.Text)?.value

    /** Color expression of a prop, resolving tokens and hex text. */
    fun colorExpr(
        value: MtValue?,
        params: Set<String> = emptySet(),
    ): String? =
        when (value) {
            is MtValue.Color -> {
                RnFormat.stringLiteral(colorString(value.argb))
            }

            is MtValue.TokenRef -> {
                tokenExpr(value.name)
            }

            is MtValue.Text -> {
                if (isHexColor(value.value)) {
                    RnFormat.stringLiteral(normalizeHexColor(value.value))
                } else {
                    RnFormat.stringLiteral(value.value)
                }
            }

            is MtValue.Binding -> {
                bindingExpr(value.path, params)
            }

            else -> {
                null
            }
        }

    /** Dimension expression: number, percent text, token or binding. */
    fun dimensionExpr(
        value: MtValue?,
        params: Set<String> = emptySet(),
    ): String? =
        when (value) {
            is MtValue.Number -> {
                RnFormat.number(value.value)
            }

            is MtValue.Text -> {
                val trimmed = value.value.trim()
                when {
                    trimmed.endsWith("%") -> RnFormat.stringLiteral(trimmed)
                    trimmed == "auto" || trimmed == "wrap" -> RnFormat.stringLiteral("auto")
                    trimmed == "fill" || trimmed == "max" -> RnFormat.stringLiteral("100%")
                    else -> numberOrNull(value)?.let { RnFormat.number(it) }
                }
            }

            is MtValue.TokenRef -> {
                tokenExpr(value.name)
            }

            is MtValue.Binding -> {
                bindingExpr(value.path, params)
            }

            else -> {
                null
            }
        }

    /** JSX inner content for a text-like prop. */
    fun jsxText(
        value: MtValue?,
        params: Set<String> = emptySet(),
    ): String =
        when (value) {
            is MtValue.Text -> RnFormat.escapeJsxText(value.value)
            is MtValue.Number -> RnFormat.number(value.value)
            is MtValue.Bool -> if (value.value) "true" else "false"
            null, MtValue.Null -> ""
            else -> "{" + expr(value, params) + "}"
        }

    /** Condition expression for Conditional nodes and visibility. */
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
        val operators = listOf("==", "!=", ">=", "<=", ">", "<")
        for (operator in operators) {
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
                            RnFormat.stringLiteral(right.trim('\'', '"'))
                        }

                        else -> {
                            bindingExpr(right, params)
                        }
                    }
                val jsOperator =
                    if (operator == "==") {
                        "==="
                    } else if (operator == "!=") {
                        "!=="
                    } else {
                        operator
                    }
                return "$leftExpr $jsOperator $rightExpr"
            }
        }
        return bindingExpr(raw, params)
    }

    /** Default TypeScript literal for a declared parameter type. */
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

    /** Reads a numeric prop from a node with a default. */
    fun nodeNumber(
        node: MtNode,
        name: String,
        default: Double,
    ): Double = numberOrNull(node.prop(name)) ?: default

    /** Reads a boolean prop from a node with a default. */
    fun nodeBool(
        node: MtNode,
        name: String,
        default: Boolean,
    ): Boolean = boolOrNull(node.prop(name)) ?: default

    /** Reads a text prop from a node, trying several names in order. */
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

    /** First present prop value among several names. */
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
