package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Rendering of intermediate representation values as Dart literal
 * expressions.
 *
 * String escaping follows Dart rules: single quoted strings, `$` escaped so
 * document text can never inject string interpolation, and control
 * characters written as unicode escapes. Numbers are rendered without
 * scientific notation for the ranges layout values actually use.
 */
public object DartLiteral {
    /**
     * Escapes [value] as a single quoted Dart string literal including the
     * surrounding quotes.
     */
    public fun string(value: String): String {
        val out = StringBuilder()
        out.append('\'')
        for (ch in value) {
            when (ch) {
                '\'' -> {
                    out.append("\\'")
                }

                '\\' -> {
                    out.append("\\\\")
                }

                '$' -> {
                    out.append("\\$")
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

                '\b' -> {
                    out.append("\\b")
                }

                '\u000C' -> {
                    out.append("\\f")
                }

                else -> {
                    if (ch.code < 0x20 || ch.code == 0x7F) {
                        out.append("\\u{")
                        out.append(ch.code.toString(16))
                        out.append('}')
                    } else {
                        out.append(ch)
                    }
                }
            }
        }
        out.append('\'')
        return out.toString()
    }

    /**
     * Renders a double as a Dart numeric literal. Whole values keep a
     * trailing `.0` when [forceDouble] is set because many Flutter APIs
     * require a double and reject an int literal in const contexts.
     */
    public fun number(
        value: Double,
        forceDouble: Boolean = true,
    ): String {
        if (value.isNaN()) return "double.nan"
        if (value.isInfinite()) return if (value > 0) "double.infinity" else "double.negativeInfinity"
        val whole = value == value.toLong().toDouble() && value >= -9.0e15 && value <= 9.0e15
        if (whole) {
            val asLong = value.toLong()
            return if (forceDouble) "$asLong.0" else asLong.toString()
        }
        var rendered = value.toString()
        if (rendered.contains('E') || rendered.contains('e')) {
            rendered = expandScientific(value)
        }
        if (!rendered.contains('.')) rendered += ".0"
        return rendered
    }

    /**
     * Expands scientific notation into a plain decimal literal so generated
     * code stays readable and diff stable across platforms.
     */
    public fun expandScientific(value: Double): String {
        val raw = value.toString().lowercase()
        val parts = raw.split('e')
        if (parts.size != 2) return raw
        val exponent = parts[1].toIntOrNull() ?: return raw
        val mantissa = parts[0]
        val negative = mantissa.startsWith("-")
        val unsigned = mantissa.removePrefix("-")
        val digits = unsigned.replace(".", "")
        val pointIndex = unsigned.indexOf('.').let { if (it < 0) unsigned.length else it }
        val newPoint = pointIndex + exponent
        val body =
            when {
                newPoint <= 0 -> "0." + "0".repeat(-newPoint) + digits
                newPoint >= digits.length -> digits + "0".repeat(newPoint - digits.length) + ".0"
                else -> digits.substring(0, newPoint) + "." + digits.substring(newPoint)
            }
        val trimmed =
            if (body.contains('.')) {
                body.trimEnd('0').let { if (it.endsWith('.')) it + "0" else it }
            } else {
                body
            }
        return if (negative) "-$trimmed" else trimmed
    }

    /**
     * Renders an ARGB colour as a Dart `Color` constructor call with an
     * eight digit hex literal.
     */
    public fun color(argb: Long): String {
        val masked = argb and 0xFFFFFFFFL
        val hex = masked.toString(16).uppercase().padStart(8, '0')
        return "Color(0x$hex)"
    }

    /**
     * Renders a boolean literal.
     */
    public fun bool(value: Boolean): String = if (value) "true" else "false"

    /**
     * Renders [value] as a Dart expression. Token references and bindings
     * need context that only the emitter has, so they are delegated to
     * [resolveReference]; every other value is a self contained literal.
     */
    public fun value(
        value: MtValue,
        resolveReference: (MtValue) -> String,
    ): String =
        when (value) {
            is MtValue.Text -> string(value.value)
            is MtValue.Number -> number(value.value)
            is MtValue.Bool -> bool(value.value)
            is MtValue.Color -> color(value.argb)
            is MtValue.ListValue -> list(value.items, resolveReference = resolveReference)
            is MtValue.MapValue -> map(value.entries, resolveReference)
            is MtValue.TokenRef -> resolveReference(value)
            is MtValue.Binding -> resolveReference(value)
            MtValue.Null -> "null"
        }

    /**
     * Renders a Dart list literal, one element per line when the list is
     * long enough that a single line would exceed [lineLength].
     */
    public fun list(
        items: List<MtValue>,
        lineLength: Int = 80,
        resolveReference: (MtValue) -> String,
    ): String {
        if (items.isEmpty()) return "const []"
        val rendered = items.map { value(it, resolveReference) }
        val singleLine = "[" + rendered.joinToString(", ") + "]"
        if (singleLine.length <= lineLength && rendered.none { it.contains('\n') }) {
            return singleLine
        }
        return "[\n" + rendered.joinToString(",\n") { "  $it" } + ",\n]"
    }

    /**
     * Renders a Dart map literal with string keys in sorted order so the
     * output does not depend on map iteration order of the source document.
     */
    public fun map(
        entries: Map<String, MtValue>,
        resolveReference: (MtValue) -> String,
    ): String {
        if (entries.isEmpty()) return "const {}"
        val rendered =
            entries.entries.sortedBy { it.key }.map { (key, entryValue) ->
                "${string(key)}: ${value(entryValue, resolveReference)}"
            }
        val singleLine = "{" + rendered.joinToString(", ") + "}"
        if (singleLine.length <= 80 && rendered.none { it.contains('\n') }) return singleLine
        return "{\n" + rendered.joinToString(",\n") { "  $it" } + ",\n}"
    }

    /**
     * True when [value] can appear inside a Dart `const` expression without
     * any runtime lookup.
     */
    public fun isConst(value: MtValue): Boolean =
        when (value) {
            is MtValue.Text, is MtValue.Number, is MtValue.Bool, is MtValue.Color -> true
            is MtValue.ListValue -> value.items.all { isConst(it) }
            is MtValue.MapValue -> value.entries.values.all { isConst(it) }
            is MtValue.TokenRef, is MtValue.Binding -> false
            MtValue.Null -> true
        }

    /**
     * Parses a CSS style hex colour (`#RGB`, `#RRGGBB`, `#AARRGGBB`) into an
     * ARGB long, or returns null when the text is not a hex colour.
     */
    public fun parseHexColor(text: String): Long? {
        val trimmed = text.trim().removePrefix("#")
        if (trimmed.isEmpty() || !trimmed.all { it in "0123456789abcdefABCDEF" }) return null
        return when (trimmed.length) {
            3 -> {
                val r = trimmed[0].digitToInt(16)
                val g = trimmed[1].digitToInt(16)
                val b = trimmed[2].digitToInt(16)
                0xFF000000L or ((r * 17).toLong() shl 16) or
                    ((g * 17).toLong() shl 8) or (b * 17).toLong()
            }

            6 -> {
                0xFF000000L or trimmed.toLong(16)
            }

            8 -> {
                trimmed.toLong(16)
            }

            else -> {
                null
            }
        }
    }

    /**
     * Formats an ARGB colour back to `#AARRGGBB` text for diagnostics and
     * generated documentation.
     */
    public fun hexColor(argb: Long): String = "#" + (argb and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')
}
