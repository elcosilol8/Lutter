package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.round

/**
 * Conversion from IR values to Swift expressions and typed prop accessors.
 * Colours become Color initialisers or theme palette members, token
 * references resolve against the generated Theme, bindings resolve against
 * the screen model, and text becomes escaped string literals.
 */
public object SwiftValues {
    /** Text prop or [default]. */
    public fun string(
        node: MtNode,
        name: String,
        default: String = "",
    ): String = (node.prop(name) as? MtValue.Text)?.value ?: default

    /** First non-empty text prop among [names]. */
    public fun firstString(
        node: MtNode,
        vararg names: String,
    ): String {
        for (name in names) {
            val value = string(node, name)
            if (value.isNotEmpty()) return value
        }
        return ""
    }

    /** Numeric prop, accepting numeric text. */
    public fun number(
        node: MtNode,
        name: String,
    ): Double? =
        when (val value = node.prop(name)) {
            is MtValue.Number -> value.value
            is MtValue.Text -> value.value.toDoubleOrNull()
            else -> null
        }

    /** Boolean prop, accepting text forms. */
    public fun bool(
        node: MtNode,
        name: String,
        default: Boolean = false,
    ): Boolean =
        when (val value = node.prop(name)) {
            is MtValue.Bool -> value.value
            is MtValue.Text -> value.value.equals("true", ignoreCase = true)
            else -> default
        }

    /** True when the prop is declared. */
    public fun has(
        node: MtNode,
        name: String,
    ): Boolean = node.prop(name) != null

    /** Binding path in a prop, or null. */
    public fun binding(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.Binding)?.path

    /** Formats a Double as a Swift literal, keeping a decimal point. */
    public fun doubleLiteral(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val rounded = round(value * 10000.0) / 10000.0
        return if (abs(rounded - round(rounded)) < 0.00005) {
            round(rounded).toLong().toString()
        } else {
            var text = rounded.toString()
            if (text.contains('.')) text = text.trimEnd('0').trimEnd('.')
            text
        }
    }

    /** CGFloat literal for a length value. */
    public fun lengthExpr(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> {
                null
            }

            is MtValue.Number -> {
                doubleLiteral(value.value)
            }

            is MtValue.Text -> {
                value.value
                    .trim()
                    .removeSuffix("px")
                    .removeSuffix("pt")
                    .toDoubleOrNull()
                    ?.let { doubleLiteral(it) }
            }

            is MtValue.TokenRef -> {
                tokenExpr(value.name)
            }

            else -> {
                null
            }
        }

    /** EdgeInsets expression for padding or margin values. */
    public fun insetsExpr(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> {
                null
            }

            is MtValue.Number -> {
                val side = doubleLiteral(value.value)
                "EdgeInsets(top: $side, leading: $side, bottom: $side, trailing: $side)"
            }

            is MtValue.ListValue -> {
                val parts = value.items.mapNotNull { lengthExpr(it) }
                when (parts.size) {
                    1 -> {
                        "EdgeInsets(top: ${parts[0]}, leading: ${parts[0]}, bottom: ${parts[0]}, trailing: " +
                            "${parts[0]})"
                    }

                    2 -> {
                        "EdgeInsets(top: ${parts[0]}, leading: ${parts[1]}, bottom: ${parts[0]}, trailing: " +
                            "${parts[1]})"
                    }

                    4 -> {
                        "EdgeInsets(top: ${parts[0]}, leading: ${parts[3]}, bottom: ${parts[2]}, trailing: " +
                            "${parts[1]})"
                    }

                    else -> {
                        null
                    }
                }
            }

            is MtValue.MapValue -> {
                val top = lengthExpr(value.entries["top"]) ?: "0"
                val bottom = lengthExpr(value.entries["bottom"]) ?: "0"
                val leading = lengthExpr(value.entries["start"] ?: value.entries["left"]) ?: "0"
                val trailing = lengthExpr(value.entries["end"] ?: value.entries["right"]) ?: "0"
                "EdgeInsets(top: $top, leading: $leading, bottom: $bottom, trailing: $trailing)"
            }

            is MtValue.TokenRef -> {
                tokenExpr(value.name)
            }

            else -> {
                null
            }
        }

    /** Color expression for an ARGB long. */
    public fun argbExpr(argb: Long): String {
        val alpha = ((argb shr 24) and 0xFF).toDouble() / 255.0
        val red = ((argb shr 16) and 0xFF).toDouble() / 255.0
        val green = ((argb shr 8) and 0xFF).toDouble() / 255.0
        val blue = (argb and 0xFF).toDouble() / 255.0
        return "Color(red: " + doubleLiteral(red) +
            ", green: " + doubleLiteral(green) +
            ", blue: " + doubleLiteral(blue) +
            ", opacity: " + doubleLiteral(alpha) + ")"
    }

    /** Parses a hex colour text into ARGB. */
    public fun parseHexColor(text: String): Long? {
        val hex = text.trim().removePrefix("#")
        return when (hex.length) {
            3 -> {
                val r = hex[0].digitToIntOrNull(16) ?: return null
                val g = hex[1].digitToIntOrNull(16) ?: return null
                val b = hex[2].digitToIntOrNull(16) ?: return null
                0xFF000000L or ((r * 17).toLong() shl 16) or ((g * 17).toLong() shl 8) or (b * 17).toLong()
            }

            6 -> {
                hex.toLongOrNull(16)?.let { 0xFF000000L or it }
            }

            8 -> {
                hex.toLongOrNull(16)
            }

            else -> {
                null
            }
        }
    }

    /** System colour names accepted from text props. */
    public val systemColors: Map<String, String> =
        mapOf(
            "primary" to "Color.primary",
            "secondary" to "Color.secondary",
            "accent" to "Color.accentColor",
            "red" to "Color.red",
            "orange" to "Color.orange",
            "yellow" to "Color.yellow",
            "green" to "Color.green",
            "mint" to "Color.mint",
            "teal" to "Color.teal",
            "cyan" to "Color.cyan",
            "blue" to "Color.blue",
            "indigo" to "Color.indigo",
            "purple" to "Color.purple",
            "pink" to "Color.pink",
            "brown" to "Color.brown",
            "black" to "Color.black",
            "white" to "Color.white",
            "gray" to "Color.gray",
            "grey" to "Color.gray",
            "clear" to "Color.clear",
            "transparent" to "Color.clear",
        )

    /** Color expression for any IR value, or null. */
    public fun colorExpr(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> {
                null
            }

            is MtValue.Color -> {
                argbExpr(value.argb)
            }

            is MtValue.TokenRef -> {
                tokenExpr(value.name)
            }

            is MtValue.Text -> {
                val parsed = parseHexColor(value.value)
                when {
                    parsed != null -> argbExpr(parsed)
                    value.value.lowercase() in systemColors -> systemColors[value.value.lowercase()]
                    else -> null
                }
            }

            else -> {
                null
            }
        }

    /**
     * Theme member expression for a token reference. Colour tokens read the
     * environment palette, spacing and radius tokens read Theme constants,
     * and font tokens read Theme fonts.
     */
    public fun tokenExpr(name: String): String {
        val lower = name.lowercase()
        val stripped = name.removePrefix("color-").removePrefix("color.").removePrefix("color")
        val member =
            SwiftNames.identifier(
                SwiftNames.camel(if (stripped.isEmpty()) name else stripped, "primary"),
            )
        return when {
            lower.contains("spacing") ||
                lower.contains("radius") ||
                lower.contains("corner") ||
                (lower.contains("size") && !lower.contains("font")) -> "Theme." + member

            lower.contains("font") -> "Theme." + member

            else -> "theme." + member
        }
    }

    /** Font expression from size, weight and style props. */
    public fun fontExpr(node: MtNode): String? {
        val style = string(node, "style").lowercase()
        val variant = string(node, "variant").lowercase()
        val textStyle =
            when {
                style.startsWith("display") || variant == "display" -> ".largeTitle"
                style.startsWith("headline") || variant == "headline" -> ".title"
                style.startsWith("title") || variant == "title" -> ".title3"
                style.startsWith("label") || variant == "label" -> ".subheadline"
                style.startsWith("caption") || variant == "caption" -> ".caption"
                style.startsWith("body") || variant == "body" -> ".body"
                else -> null
            }
        val size = number(node, "fontSize")
        val weight = fontWeightExpr(node)
        val design =
            when (string(node, "fontFamily").lowercase()) {
                "mono", "monospace" -> ".monospaced"
                "serif" -> ".serif"
                "rounded" -> ".rounded"
                else -> null
            }
        return when {
            size != null -> {
                val args = mutableListOf("size: " + doubleLiteral(size))
                if (weight != null) args += "weight: $weight"
                if (design != null) args += "design: $design"
                ".system(" + args.joinToString(", ") + ")"
            }

            textStyle != null && weight != null -> {
                textStyle + ".weight($weight)"
            }

            textStyle != null -> {
                textStyle
            }

            weight != null -> {
                ".body.weight($weight)"
            }

            else -> {
                null
            }
        }
    }

    /** Font.Weight expression from a weight prop. */
    public fun fontWeightExpr(node: MtNode): String? {
        number(node, "fontWeight")?.let {
            return when {
                it <= 150 -> ".ultraLight"
                it <= 250 -> ".thin"
                it <= 350 -> ".light"
                it <= 450 -> ".regular"
                it <= 550 -> ".medium"
                it <= 650 -> ".semibold"
                it <= 750 -> ".bold"
                it <= 850 -> ".heavy"
                else -> ".black"
            }
        }
        return when (string(node, "fontWeight").lowercase()) {
            "thin" -> ".thin"
            "light" -> ".light"
            "normal", "regular" -> ".regular"
            "medium" -> ".medium"
            "semibold", "semi-bold" -> ".semibold"
            "bold" -> ".bold"
            "extrabold", "extra-bold", "heavy" -> ".heavy"
            "black" -> ".black"
            else -> null
        }
    }

    /** HorizontalAlignment expression for stack alignment names. */
    public fun horizontalAlignmentExpr(raw: String): String? =
        when (raw.lowercase()) {
            "start", "left", "leading" -> ".leading"
            "center", "middle" -> ".center"
            "end", "right", "trailing" -> ".trailing"
            else -> null
        }

    /** VerticalAlignment expression for row alignment names. */
    public fun verticalAlignmentExpr(raw: String): String? =
        when (raw.lowercase()) {
            "top", "start" -> ".top"
            "center", "middle" -> ".center"
            "bottom", "end" -> ".bottom"
            "baseline", "firstbaseline" -> ".firstTextBaseline"
            else -> null
        }

    /** Alignment expression for box and grid alignment names. */
    public fun alignmentExpr(raw: String): String? =
        when (raw.lowercase().replace("_", "").replace("-", "")) {
            "topleft", "topstart" -> ".topLeading"
            "top", "topcenter" -> ".top"
            "topright", "topend" -> ".topTrailing"
            "left", "start", "centerleft" -> ".leading"
            "center", "middle" -> ".center"
            "right", "end", "centerright" -> ".trailing"
            "bottomleft", "bottomstart" -> ".bottomLeading"
            "bottom", "bottomcenter" -> ".bottom"
            "bottomright", "bottomend" -> ".bottomTrailing"
            else -> null
        }

    /** TextAlignment expression. */
    public fun textAlignmentExpr(raw: String): String? =
        when (raw.lowercase()) {
            "start", "left", "leading" -> ".leading"
            "center", "middle" -> ".center"
            "end", "right", "trailing" -> ".trailing"
            else -> null
        }

    /** Plain text carried by a value. */
    public fun plainText(value: MtValue?): String =
        when (value) {
            null, MtValue.Null -> ""
            is MtValue.Text -> value.value
            is MtValue.Number -> doubleLiteral(value.value)
            is MtValue.Bool -> value.value.toString()
            is MtValue.ListValue -> value.items.joinToString(", ") { plainText(it) }
            is MtValue.MapValue -> value.entries.values.joinToString(", ") { plainText(it) }
            else -> ""
        }

    /** True when a binding path is a dotted identifier chain. */
    public fun isValidBindingPath(path: String): Boolean {
        if (path.isBlank()) return false
        return path.split('.').all { segment ->
            segment.isNotEmpty() &&
                (segment.first().isLetter() || segment.first() == '_') &&
                segment.all { it.isLetterOrDigit() || it == '_' }
        }
    }

    /** Swift type for a component parameter type name. */
    public fun swiftType(typeName: String): String =
        when (typeName.lowercase()) {
            "string", "text" -> "String"
            "int", "integer", "long" -> "Int"
            "double", "float", "number", "cgfloat" -> "Double"
            "bool", "boolean" -> "Bool"
            "color" -> "Color"
            "url" -> "URL?"
            "date" -> "Date"
            "list<string>", "strings", "[string]" -> "[String]"
            "list<int>", "[int]" -> "[Int]"
            "list<double>", "[double]" -> "[Double]"
            "void", "action", "callback", "unit" -> "() -> Void"
            else -> SwiftNames.pascal(typeName, "String")
        }

    /** Default value expression for a parameter type. */
    public fun defaultExpr(
        typeName: String,
        value: MtValue?,
    ): String? {
        if (value != null) {
            return when (value) {
                is MtValue.Text -> {
                    SwiftNames.stringLiteral(value.value)
                }

                is MtValue.Number -> {
                    doubleLiteral(value.value)
                }

                is MtValue.Bool -> {
                    value.value.toString()
                }

                is MtValue.Color -> {
                    argbExpr(value.argb)
                }

                is MtValue.ListValue -> {
                    "[" +
                        value.items.joinToString(", ") {
                            defaultExpr(typeName, it) ?: SwiftNames.stringLiteral(plainText(it))
                        } + "]"
                }

                else -> {
                    null
                }
            }
        }
        return when (swiftType(typeName)) {
            "String" -> "\"\""
            "Int" -> "0"
            "Double" -> "0"
            "Bool" -> "false"
            "Color" -> "Color.primary"
            "[String]", "[Int]", "[Double]" -> "[]"
            "() -> Void" -> "{}"
            else -> null
        }
    }
}
