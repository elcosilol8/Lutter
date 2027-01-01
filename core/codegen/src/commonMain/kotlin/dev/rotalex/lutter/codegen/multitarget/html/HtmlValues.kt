package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round

/**
 * Conversion from IR values to CSS values and typed prop accessors shared by
 * every HTML renderer. Lengths are CSS pixels unless a text value already
 * carries a unit; colours accept ARGB longs, token references and bindings.
 */
public object HtmlValues {
    /** Text prop or [default] when absent or not text. */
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

    /** Numeric prop, accepting numeric text as a fallback. */
    public fun number(
        node: MtNode,
        name: String,
    ): Double? =
        when (val value = node.prop(name)) {
            is MtValue.Number -> value.value
            is MtValue.Text -> value.value.toDoubleOrNull()
            else -> null
        }

    /** Boolean prop, accepting the text forms true and false. */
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

    /** True when the node declares the prop at all. */
    public fun has(
        node: MtNode,
        name: String,
    ): Boolean = node.prop(name) != null

    /** Binding path stored in a prop, or null. */
    public fun binding(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.Binding)?.path

    /** Token name stored in a prop, or null. */
    public fun token(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.TokenRef)?.name

    /** Formats a number without a trailing fractional part when integral. */
    public fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val rounded = round(value * 1000.0) / 1000.0
        return if (abs(rounded - round(rounded)) < 0.0005) {
            round(rounded).toLong().toString()
        } else {
            var text = rounded.toString()
            if (text.contains('.')) {
                text = text.trimEnd('0').trimEnd('.')
            }
            text
        }
    }

    /** CSS pixel length for a numeric value. */
    public fun px(value: Double): String = if (value == 0.0) "0" else formatNumber(value) + "px"

    /** CSS length for any IR value: number, unit text, token or binding. */
    public fun lengthCss(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> null
            is MtValue.Number -> px(value.value)
            is MtValue.Text -> sanitiseLengthText(value.value)
            is MtValue.TokenRef -> tokenVar(value.name)
            is MtValue.Binding -> "var(--mt-binding-" + HtmlEscaping.kebab(value.path.substringAfterLast('.')) + ")"
            else -> null
        }

    /** Accepts a length text only when it matches a strict CSS length shape. */
    public fun sanitiseLengthText(text: String): String? {
        val trimmed = text.trim()
        if (trimmed == "auto" || trimmed == "0") return trimmed
        val match = LENGTH_REGEX.matchEntire(trimmed) ?: return null
        return match.value
    }

    private val LENGTH_REGEX = Regex("-?\\d+(\\.\\d+)?(px|rem|em|%|vw|vh|vmin|vmax|ch|ex|svw|svh|dvw|dvh)")

    /** CSS custom property reference for a theme token name. */
    public fun tokenVar(name: String): String = "var(--" + HtmlEscaping.cssIdentifier(HtmlEscaping.kebab(name)) + ")"

    /** Custom property name declared for a theme token. */
    public fun tokenProperty(name: String): String = "--" + HtmlEscaping.cssIdentifier(HtmlEscaping.kebab(name))

    /** Converts an ARGB long to a CSS colour, using rgba when translucent. */
    public fun argbToCss(argb: Long): String {
        val alpha = ((argb shr 24) and 0xFF).toInt()
        val red = ((argb shr 16) and 0xFF).toInt()
        val green = ((argb shr 8) and 0xFF).toInt()
        val blue = (argb and 0xFF).toInt()
        return if (alpha == 0xFF) {
            "#" + hex2(red) + hex2(green) + hex2(blue)
        } else {
            "rgba($red, $green, $blue, " + formatNumber(alpha / 255.0) + ")"
        }
    }

    private fun hex2(value: Int): String = value.toString(16).padStart(2, '0')

    /** Parses a CSS hex colour text into ARGB, or null when malformed. */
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

    /** CSS colour for any IR value, or null when it cannot be a colour. */
    public fun colorCss(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> {
                null
            }

            is MtValue.Color -> {
                argbToCss(value.argb)
            }

            is MtValue.TokenRef -> {
                tokenVar(value.name)
            }

            is MtValue.Text -> {
                val parsed = parseHexColor(value.value)
                when {
                    parsed != null -> argbToCss(parsed)
                    value.value in NAMED_COLORS -> value.value
                    value.value == "transparent" || value.value == "currentColor" -> value.value
                    else -> null
                }
            }

            is MtValue.Binding -> {
                "var(--mt-binding-" + HtmlEscaping.kebab(value.path.substringAfterLast('.')) + ")"
            }

            else -> {
                null
            }
        }

    /** Named CSS colours accepted verbatim from text props. */
    public val NAMED_COLORS: Set<String> =
        setOf(
            "black",
            "white",
            "red",
            "green",
            "blue",
            "yellow",
            "orange",
            "purple",
            "pink",
            "brown",
            "gray",
            "grey",
            "cyan",
            "magenta",
            "lime",
            "navy",
            "teal",
            "olive",
            "maroon",
            "aqua",
            "fuchsia",
            "silver",
            "gold",
            "indigo",
            "violet",
            "coral",
            "salmon",
            "khaki",
            "beige",
            "ivory",
            "turquoise",
        )

    /**
     * CSS box insets for padding or margin values. A number applies to all
     * sides, a two item list is vertical then horizontal, a four item list is
     * top right bottom left, and a map may carry per-side entries.
     */
    public fun insetsCss(value: MtValue?): String? =
        when (value) {
            null, MtValue.Null -> {
                null
            }

            is MtValue.Number -> {
                px(value.value)
            }

            is MtValue.Text -> {
                sanitiseLengthText(value.value)
            }

            is MtValue.TokenRef -> {
                tokenVar(value.name)
            }

            is MtValue.ListValue -> {
                val parts = value.items.mapNotNull { lengthCss(it) }
                when (parts.size) {
                    1 -> parts[0]
                    2, 3, 4 -> parts.joinToString(" ")
                    else -> null
                }
            }

            is MtValue.MapValue -> {
                val top = lengthCss(value.entries["top"]) ?: "0"
                val right = lengthCss(value.entries["right"] ?: value.entries["end"]) ?: "0"
                val bottom = lengthCss(value.entries["bottom"]) ?: "0"
                val left = lengthCss(value.entries["left"] ?: value.entries["start"]) ?: "0"
                "$top $right $bottom $left"
            }

            else -> {
                null
            }
        }

    /** Per-side inset declarations with logical properties for RTL safety. */
    public fun insetDeclarations(
        prefix: String,
        value: MtValue?,
    ): List<Pair<String, String>> {
        if (value is MtValue.MapValue) {
            val out = mutableListOf<Pair<String, String>>()
            lengthCss(value.entries["top"])?.let { out += "$prefix-top" to it }
            lengthCss(value.entries["bottom"])?.let { out += "$prefix-bottom" to it }
            lengthCss(value.entries["start"] ?: value.entries["left"])?.let {
                out += "$prefix-inline-start" to it
            }
            lengthCss(value.entries["end"] ?: value.entries["right"])?.let {
                out += "$prefix-inline-end" to it
            }
            lengthCss(value.entries["horizontal"])?.let {
                out += "$prefix-inline" to it
            }
            lengthCss(value.entries["vertical"])?.let {
                out += "$prefix-block" to it
            }
            if (out.isNotEmpty()) return out
        }
        val shorthand = insetsCss(value) ?: return emptyList()
        return listOf(prefix to shorthand)
    }

    /** CSS font-weight for numeric or named weights. */
    public fun fontWeightCss(node: MtNode): String? {
        number(node, "fontWeight")?.let {
            val clamped = it.toInt().coerceIn(100, 900)
            return (clamped / 100 * 100).toString()
        }
        return when (string(node, "fontWeight").lowercase()) {
            "thin" -> "100"
            "extralight", "extra-light" -> "200"
            "light" -> "300"
            "normal", "regular" -> "400"
            "medium" -> "500"
            "semibold", "semi-bold" -> "600"
            "bold" -> "700"
            "extrabold", "extra-bold" -> "800"
            "black" -> "900"
            else -> null
        }
    }

    /** CSS font-size from a numeric prop, a token or a named scale step. */
    public fun fontSizeCss(node: MtNode): String? {
        lengthCss(node.prop("fontSize"))?.let { return it }
        return when (string(node, "fontSize").lowercase()) {
            "caption", "xs" -> "0.75rem"
            "small", "sm" -> "0.875rem"
            "body", "md", "base" -> "1rem"
            "large", "lg" -> "1.125rem"
            "title", "xl" -> "1.25rem"
            "headline", "2xl" -> "1.5rem"
            "display", "3xl" -> "2rem"
            else -> null
        }
    }

    /** Maps cross-axis alignment names to flexbox and grid values. */
    public fun alignItemsCss(raw: String): String? =
        when (raw.lowercase().replace("_", "").replace("-", "")) {
            "start", "top", "left", "flexstart" -> "flex-start"
            "center", "middle" -> "center"
            "end", "bottom", "right", "flexend" -> "flex-end"
            "stretch", "fill" -> "stretch"
            "baseline" -> "baseline"
            else -> null
        }

    /** Maps main-axis arrangement names to justify-content values. */
    public fun justifyCss(raw: String): String? =
        when (raw.lowercase().replace("_", "").replace("-", "")) {
            "start", "top", "left", "flexstart" -> "flex-start"
            "center", "middle" -> "center"
            "end", "bottom", "right", "flexend" -> "flex-end"
            "spacebetween", "between" -> "space-between"
            "spacearound", "around" -> "space-around"
            "spaceevenly", "evenly" -> "space-evenly"
            "stretch" -> "stretch"
            else -> null
        }

    /** Maps text alignment names to CSS text-align values. */
    public fun textAlignCss(raw: String): String? =
        when (raw.lowercase()) {
            "start", "left" -> "start"
            "center", "middle" -> "center"
            "end", "right" -> "end"
            "justify" -> "justify"
            else -> null
        }

    /** Box shadow approximating a material elevation level in density pixels. */
    public fun elevationShadow(elevation: Double): String? {
        if (elevation <= 0.0) return null
        val level = elevation.coerceAtMost(24.0)
        val y1 = formatNumber(level * 0.5)
        val blur1 = formatNumber(level * 1.5)
        val y2 = formatNumber(level)
        val blur2 = formatNumber(level * 3.0)
        return "0 ${y1}px ${blur1}px rgba(0, 0, 0, 0.14), 0 ${y2}px ${blur2}px rgba(0, 0, 0, 0.12)"
    }

    /** Relative luminance of an ARGB colour per WCAG 2.x. */
    public fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val raw = ((argb shr shift) and 0xFF).toDouble() / 255.0
            return if (raw <= 0.03928) raw / 12.92 else ((raw + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /** WCAG contrast ratio between two ARGB colours, from 1 to 21. */
    public fun contrastRatio(
        first: Long,
        second: Long,
    ): Double {
        val l1 = luminance(first)
        val l2 = luminance(second)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /** Picks black or white text for a background colour by contrast. */
    public fun readableOn(argb: Long): Long {
        val white = 0xFFFFFFFFL
        val black = 0xFF000000L
        return if (contrastRatio(argb, white) >= contrastRatio(argb, black)) white else black
    }

    /** Plain text carried by a value, for labels and initial control values. */
    public fun plainText(value: MtValue?): String =
        when (value) {
            null, MtValue.Null -> ""
            is MtValue.Text -> value.value
            is MtValue.Number -> formatNumber(value.value)
            is MtValue.Bool -> value.value.toString()
            is MtValue.Binding -> ""
            is MtValue.TokenRef -> ""
            is MtValue.Color -> argbToCss(value.argb)
            is MtValue.ListValue -> value.items.joinToString(", ") { plainText(it) }
            is MtValue.MapValue -> value.entries.entries.joinToString(", ") { plainText(it.value) }
        }

    /** True when a binding path is a well-formed dotted identifier chain. */
    public fun isValidBindingPath(path: String): Boolean {
        if (path.isBlank()) return false
        return path.split('.').all { segment ->
            segment.isNotEmpty() &&
                (segment.first().isLetter() || segment.first() == '_') &&
                segment.all { it.isLetterOrDigit() || it == '_' }
        }
    }
}
