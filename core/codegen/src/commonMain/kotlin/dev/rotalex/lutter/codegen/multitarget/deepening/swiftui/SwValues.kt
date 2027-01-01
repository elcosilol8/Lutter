package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.roundToLong

/** Conversion of IR values to Swift literal and expression text. */
public object SwValues {
    /** Formats a number as a Swift floating point literal. */
    public fun number(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val rounded = value.roundToLong()
        if (abs(value - rounded) < 0.0000001) return rounded.toString()
        return value.toString().trimEnd('0').trimEnd('.')
    }

    /** CGFloat literal text. */
    public fun cgFloat(value: Double): String = number(value)

    /** Swift Color expression for a packed ARGB value. */
    public fun color(argb: Long): String {
        val alpha = ((argb shr 24) and 0xFF).toInt() / 255.0
        val red = ((argb shr 16) and 0xFF).toInt() / 255.0
        val green = ((argb shr 8) and 0xFF).toInt() / 255.0
        val blue = (argb and 0xFF).toInt() / 255.0
        val base =
            "Color(red: " + number(red) + ", green: " + number(green) +
                ", blue: " + number(blue) + ")"
        return if (alpha >= 0.999) base else base + ".opacity(" + number(alpha) + ")"
    }

    /** Swift expression for any IR value. */
    public fun expr(value: MtValue): String =
        when (value) {
            is MtValue.Text -> {
                SwNames.stringLiteral(value.value)
            }

            is MtValue.Number -> {
                number(value.value)
            }

            is MtValue.Bool -> {
                value.value.toString()
            }

            is MtValue.Color -> {
                color(value.argb)
            }

            is MtValue.TokenRef -> {
                "LutterTheme." + SwNames.tokenName(value.name)
            }

            is MtValue.Binding -> {
                SwExpr.reference(value.path)
            }

            is MtValue.ListValue -> {
                "[" + value.items.joinToString(", ") { expr(it) } + "]"
            }

            is MtValue.MapValue -> {
                "[" +
                    value.entries.entries.joinToString(", ") { (key, entry) ->
                        SwNames.stringLiteral(key) + ": " + expr(entry)
                    } + "]"
            }

            MtValue.Null -> {
                "nil"
            }
        }

    /** Font weight expression for a text value. */
    public fun fontWeight(raw: String): String =
        when (raw.trim().lowercase()) {
            "thin" -> {
                ".thin"
            }

            "extralight" -> {
                ".ultraLight"
            }

            "light" -> {
                ".light"
            }

            "medium" -> {
                ".medium"
            }

            "semibold" -> {
                ".semibold"
            }

            "bold" -> {
                ".bold"
            }

            "extrabold" -> {
                ".heavy"
            }

            "black" -> {
                ".black"
            }

            else -> {
                val numeric = raw.trim().toIntOrNull()
                when {
                    numeric == null -> ".regular"
                    numeric <= 100 -> ".thin"
                    numeric <= 200 -> ".ultraLight"
                    numeric <= 300 -> ".light"
                    numeric <= 400 -> ".regular"
                    numeric <= 500 -> ".medium"
                    numeric <= 600 -> ".semibold"
                    numeric <= 700 -> ".bold"
                    numeric <= 800 -> ".heavy"
                    else -> ".black"
                }
            }
        }

    /** Text style expression for a style prop value. */
    public fun textStyle(raw: String): String =
        when (raw) {
            "display" -> ".largeTitle"
            "title" -> ".title"
            "headline" -> ".headline"
            "subtitle" -> ".title3"
            "label" -> ".subheadline"
            "caption" -> ".caption"
            "mono" -> ".body.monospaced()"
            "quote" -> ".body.italic()"
            else -> ".body"
        }

    /** Alignment expression for an alignment prop value. */
    public fun alignment(raw: String): String =
        when (raw) {
            "center" -> ".center"
            "topStart", "topLeading" -> ".topLeading"
            "topCenter" -> ".top"
            "topEnd", "topTrailing" -> ".topTrailing"
            "centerStart", "centerLeading" -> ".leading"
            "centerEnd", "centerTrailing" -> ".trailing"
            "bottomStart", "bottomLeading" -> ".bottomLeading"
            "bottomCenter" -> ".bottom"
            "bottomEnd", "bottomTrailing" -> ".bottomTrailing"
            "leading", "start" -> ".leading"
            "trailing", "end" -> ".trailing"
            else -> ".center"
        }

    /** Horizontal alignment for a column alignment prop. */
    public fun horizontalAlignment(raw: String): String =
        when (raw) {
            "center" -> ".center"
            "end", "trailing" -> ".trailing"
            else -> ".leading"
        }

    /** Vertical alignment for a row alignment prop. */
    public fun verticalAlignment(raw: String): String =
        when (raw) {
            "center" -> ".center"
            "bottom", "end" -> ".bottom"
            "baseline" -> ".firstTextBaseline"
            "lastBaseline" -> ".lastTextBaseline"
            else -> ".top"
        }

    /** Content mode expression for an image scale prop. */
    public fun contentMode(raw: String): String =
        when (raw) {
            "contain", "fit", "inside" -> ".fit"
            else -> ".fill"
        }

    /** Keyboard type expression for an input type prop. */
    public fun keyboardType(raw: String): String =
        when (raw.lowercase()) {
            "email" -> ".emailAddress"
            "number" -> ".numberPad"
            "decimal" -> ".decimalPad"
            "phone", "tel" -> ".phonePad"
            "url" -> ".URL"
            "search" -> ".webSearch"
            else -> ".default"
        }

    /** Autocapitalization expression for a hint prop. */
    public fun autocapitalization(raw: String): String =
        when (raw.lowercase()) {
            "none", "never" -> ".never"
            "words" -> ".words"
            "characters", "all" -> ".characters"
            else -> ".sentences"
        }

    /** Text content type expression for an autocomplete hint. */
    public fun textContentType(raw: String): String? =
        when (raw.lowercase()) {
            "email" -> ".emailAddress"
            "password", "current-password" -> ".password"
            "new-password" -> ".newPassword"
            "username" -> ".username"
            "name" -> ".name"
            "tel", "phone" -> ".telephoneNumber"
            "street-address", "address" -> ".streetAddressLine1"
            "postal-code" -> ".postalCode"
            "country-name" -> ".countryName"
            "one-time-code" -> ".oneTimeCode"
            else -> null
        }
}

/** Typed access to node properties with SwiftUI-oriented defaults. */
public object SwProps {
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

    /** Swift Color expression for a color or token property, or null. */
    public fun colorExpr(
        node: MtNode,
        name: String,
    ): String? =
        when (val value = node.prop(name)) {
            is MtValue.Color -> SwValues.color(value.argb)
            is MtValue.TokenRef -> "LutterTheme." + SwNames.tokenName(value.name)
            is MtValue.Text -> semanticColor(value.value)
            else -> null
        }

    /** Semantic SwiftUI color for a named color text value. */
    public fun semanticColor(raw: String): String? =
        when (raw.trim().lowercase()) {
            "primary" -> "Color.accentColor"
            "secondary" -> "Color.secondary"
            "background" -> "Color(.systemBackground)"
            "surface" -> "Color(.secondarySystemBackground)"
            "error", "destructive" -> "Color.red"
            "success" -> "Color.green"
            "warning" -> "Color.orange"
            "white" -> "Color.white"
            "black" -> "Color.black"
            "clear", "transparent" -> "Color.clear"
            else -> null
        }

    /** Binding path for a property bound to runtime state, or null. */
    public fun bindingPath(
        node: MtNode,
        name: String,
    ): String? = (node.prop(name) as? MtValue.Binding)?.path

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
