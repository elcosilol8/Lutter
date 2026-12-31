package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.roundToLong

/** Conversion of IR values to CSS and HTML value text. */
public object HcValues {
    /** Formats a number without a trailing fractional part when integral. */
    public fun number(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val rounded = value.roundToLong()
        if (abs(value - rounded) < 0.0000001) return rounded.toString()
        var text = value.toString()
        if (text.contains('E') || text.contains('e')) text = trimScientific(value)
        return text.trimEnd('0').trimEnd('.')
    }

    private fun trimScientific(value: Double): String {
        val scaled = (value * 10000).roundToLong() / 10000.0
        return scaled.toString()
    }

    /** Pixel length for a density-independent IR number. */
    public fun px(value: Double): String = number(value) + "px"

    /** Rem length assuming a sixteen pixel root size. */
    public fun rem(value: Double): String = number(value / 16.0) + "rem"

    /** Percentage text for a fraction between zero and one. */
    public fun percent(fraction: Double): String = number(fraction.coerceIn(0.0, 1.0) * 100.0) + "%"

    /** CSS color for a packed ARGB value. */
    public fun color(argb: Long): String {
        val alpha = ((argb shr 24) and 0xFF).toInt()
        val red = ((argb shr 16) and 0xFF).toInt()
        val green = ((argb shr 8) and 0xFF).toInt()
        val blue = (argb and 0xFF).toInt()
        if (alpha == 255) {
            return "#" + hex2(red) + hex2(green) + hex2(blue)
        }
        return "rgb(" + red + " " + green + " " + blue + " / " + number(alpha / 255.0) + ")"
    }

    private fun hex2(value: Int): String = value.toString(16).padStart(2, '0')

    /** Relative luminance of a packed ARGB color, for contrast checks. */
    public fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val raw = ((argb shr shift) and 0xFF).toInt() / 255.0
            return if (raw <= 0.03928) raw / 12.92 else Math.pow((raw + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /** WCAG contrast ratio between two packed ARGB colors. */
    public fun contrastRatio(
        first: Long,
        second: Long,
    ): Double {
        val a = luminance(first)
        val b = luminance(second)
        val lighter = maxOf(a, b)
        val darker = minOf(a, b)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /** CSS value text for any IR value, or null when not representable. */
    public fun cssValue(value: MtValue): String? =
        when (value) {
            is MtValue.Text -> value.value
            is MtValue.Number -> number(value.value)
            is MtValue.Bool -> if (value.value) "true" else "false"
            is MtValue.Color -> color(value.argb)
            is MtValue.TokenRef -> HcNames.tokenRef(value.name)
            is MtValue.Binding -> null
            is MtValue.ListValue -> value.items.mapNotNull { cssValue(it) }.joinToString(" ")
            is MtValue.MapValue -> null
            MtValue.Null -> null
        }

    /** Length value honoring token references and plain numbers. */
    public fun lengthValue(value: MtValue): String? =
        when (value) {
            is MtValue.Number -> px(value.value)
            is MtValue.TokenRef -> HcNames.tokenRef(value.name)
            is MtValue.Text -> value.value.takeIf { it.isNotBlank() }
            else -> null
        }

    /** Font weight keyword or numeric weight for a text value. */
    public fun fontWeight(raw: String): String =
        when (raw.trim().lowercase()) {
            "thin" -> {
                "100"
            }

            "extralight", "extraLight" -> {
                "200"
            }

            "light" -> {
                "300"
            }

            "normal", "regular", "" -> {
                "400"
            }

            "medium" -> {
                "500"
            }

            "semibold", "semiBold" -> {
                "600"
            }

            "bold" -> {
                "700"
            }

            "extrabold", "extraBold" -> {
                "800"
            }

            "black" -> {
                "900"
            }

            else -> {
                raw
                    .trim()
                    .toIntOrNull()
                    ?.coerceIn(100, 900)
                    ?.toString() ?: "400"
            }
        }

    /** Box shadow declaration for an elevation in density-independent pixels. */
    public fun shadow(elevation: Double): String {
        if (elevation <= 0.0) return "none"
        val y = number(elevation * 0.5)
        val blur = number(elevation * 1.5)
        val alpha = number((0.08 + elevation * 0.01).coerceAtMost(0.32))
        return "0 " + y + "px " + blur + "px rgb(0 0 0 / " + alpha + ")"
    }

    /** Duration text for milliseconds. */
    public fun duration(millis: Double): String =
        if (millis >= 1000.0) number(millis / 1000.0) + "s" else number(millis) + "ms"

    /** Clamp expression for fluid sizing between two pixel bounds. */
    public fun fluidClamp(
        minPx: Double,
        maxPx: Double,
        minVw: Int = 360,
        maxVw: Int = 1200,
    ): String {
        val slope = (maxPx - minPx) / (maxVw - minVw) * 100.0
        val intercept = minPx - slope * minVw / 100.0
        return "clamp(" + px(minPx) + ", " + number(intercept) + "px + " + number(slope) + "vw, " + px(maxPx) + ")"
    }
}

/** Typed access to node properties with HTML-oriented defaults. */
public object HcProps {
    /** Text property or the default. */
    public fun text(
        node: MtNode,
        name: String,
        default: String = "",
    ): String = (node.prop(name) as? MtValue.Text)?.value ?: default

    /** Number property or the default. */
    public fun num(
        node: MtNode,
        name: String,
        default: Double = 0.0,
    ): Double = (node.prop(name) as? MtValue.Number)?.value ?: default

    /** Boolean property or the default. */
    public fun bool(
        node: MtNode,
        name: String,
        default: Boolean = false,
    ): Boolean = (node.prop(name) as? MtValue.Bool)?.value ?: default

    /** True when the property is present with a non-null value. */
    public fun has(
        node: MtNode,
        name: String,
    ): Boolean {
        val value = node.prop(name) ?: return false
        return value != MtValue.Null
    }

    /** CSS color for a color or token property, or null. */
    public fun colorCss(
        node: MtNode,
        name: String,
    ): String? =
        when (val value = node.prop(name)) {
            is MtValue.Color -> HcValues.color(value.argb)
            is MtValue.TokenRef -> HcNames.tokenRef(value.name)
            is MtValue.Text -> value.value.takeIf { it.isNotBlank() }
            else -> null
        }

    /** CSS length for a numeric or token property, or null. */
    public fun lengthCss(
        node: MtNode,
        name: String,
    ): String? = node.prop(name)?.let { HcValues.lengthValue(it) }

    /** Binding path for a property bound to runtime state, or null. */
    public fun bindingPath(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.Binding)?.path

    /** Token name for a token reference property, or null. */
    public fun tokenName(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.TokenRef)?.name

    /** First non-blank text among the named properties. */
    public fun firstText(
        node: MtNode,
        vararg names: String,
    ): String {
        for (name in names) {
            val value = text(node, name)
            if (value.isNotBlank()) return value
        }
        return ""
    }

    /** Integer property rounded from its numeric value. */
    public fun int(
        node: MtNode,
        name: String,
        default: Int = 0,
    ): Int = num(node, name, default.toDouble()).roundToLong().toInt()
}
