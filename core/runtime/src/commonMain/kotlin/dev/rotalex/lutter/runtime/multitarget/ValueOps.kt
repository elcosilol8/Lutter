package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

/**
 * Operations over IR values shared by binding, expressions,
 * actions and theming. Coercion rules are deliberately small and total:
 * every operation returns a value instead of throwing, so a broken
 * binding degrades the preview instead of crashing the runtime.
 *
 * Type name of a value, used in diagnostics and expression errors.
 */
public fun MtValue.typeName(): String =
    when (this) {
        is MtValue.Text -> "text"
        is MtValue.Number -> "number"
        is MtValue.Bool -> "bool"
        is MtValue.Color -> "color"
        is MtValue.TokenRef -> "token"
        is MtValue.Binding -> "binding"
        is MtValue.ListValue -> "list"
        is MtValue.MapValue -> "map"
        MtValue.Null -> "null"
    }

/**
 * Truthiness for conditions: null, false, zero, empty text,
 * empty list and empty map are false; everything else is true.
 */
public fun MtValue.isTruthy(): Boolean =
    when (this) {
        MtValue.Null -> false
        is MtValue.Bool -> value
        is MtValue.Number -> value != 0.0 && !value.isNaN()
        is MtValue.Text -> value.isNotEmpty() && value != "false"
        is MtValue.ListValue -> items.isNotEmpty()
        is MtValue.MapValue -> entries.isNotEmpty()
        is MtValue.Color -> true
        is MtValue.TokenRef -> name.isNotEmpty()
        is MtValue.Binding -> path.isNotEmpty()
    }

/**
 * Numeric coercion. Text parses as a double when possible,
 * bool becomes one or zero, list length is used, null is zero.
 */
public fun MtValue.asDouble(default: Double = 0.0): Double =
    when (this) {
        is MtValue.Number -> value
        is MtValue.Text -> value.trim().toDoubleOrNull() ?: default
        is MtValue.Bool -> if (value) 1.0 else 0.0
        is MtValue.ListValue -> items.size.toDouble()
        is MtValue.Color -> argb.toDouble()
        else -> default
    }

/**
 * Boolean coercion following [isTruthy], with text true and yes accepted.
 */
public fun MtValue.asBool(default: Boolean = false): Boolean =
    when (this) {
        is MtValue.Bool -> {
            value
        }

        is MtValue.Text -> {
            when (value.trim().lowercase()) {
                "true", "yes", "1", "on" -> true
                "false", "no", "0", "off", "" -> false
                else -> default
            }
        }

        MtValue.Null -> {
            default
        }

        else -> {
            isTruthy()
        }
    }

/**
 * Display text for a value. Whole numbers print without a
 * decimal part so counters and prices read naturally.
 */
public fun MtValue.asDisplayText(): String =
    when (this) {
        MtValue.Null -> ""
        is MtValue.Text -> value
        is MtValue.Bool -> if (value) "true" else "false"
        is MtValue.Number -> formatMtNumber(value)
        is MtValue.Color -> "#" + argb.toString(16).padStart(8, '0').uppercase()
        is MtValue.TokenRef -> name
        is MtValue.Binding -> path
        is MtValue.ListValue -> items.joinToString(", ") { it.asDisplayText() }
        is MtValue.MapValue -> entries.entries.joinToString(", ") { it.key + ": " + it.value.asDisplayText() }
    }

/**
 * Formats a double for display: integers without decimals,
 * otherwise up to four decimal places with trailing zeros trimmed.
 */
public fun formatMtNumber(value: Double): String {
    if (value.isNaN()) return "NaN"
    if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
    if (value == floor(value) && abs(value) < 1.0e15) return value.toLong().toString()
    val scaled = round(value * 10000.0) / 10000.0
    var text = scaled.toString()
    if (text.contains('.')) {
        text = text.trimEnd('0').trimEnd('.')
    }
    return text
}

/**
 * Formats a number with a fixed count of decimal places,
 * rounding half away from zero.
 */
public fun formatMtNumberFixed(
    value: Double,
    decimals: Int,
): String {
    val places = decimals.coerceIn(0, 10)
    var factor = 1.0
    repeat(places) { factor *= 10.0 }
    val rounded = round(value * factor) / factor
    if (places == 0) return round(rounded).toLong().toString()
    val negative = rounded < 0.0
    val absolute = abs(rounded)
    val whole = floor(absolute).toLong()
    var fraction = round((absolute - whole) * factor).toLong()
    var wholeAdjusted = whole
    if (fraction >= factor.toLong()) {
        wholeAdjusted += 1
        fraction = 0
    }
    val sign = if (negative) "-" else ""
    return sign + wholeAdjusted.toString() + "." + fraction.toString().padStart(places, '0')
}

/**
 * Structural equality with numeric tolerance, so a computed
 * 0.1 plus 0.2 still equals a stored 0.3 in conditions.
 */
public fun mtValuesEqual(
    left: MtValue,
    right: MtValue,
    tolerance: Double = 1.0e-9,
): Boolean {
    if (left is MtValue.Number && right is MtValue.Number) {
        return abs(left.value - right.value) <= tolerance
    }
    if (left is MtValue.ListValue && right is MtValue.ListValue) {
        if (left.items.size != right.items.size) return false
        return left.items.indices.all { mtValuesEqual(left.items[it], right.items[it], tolerance) }
    }
    if (left is MtValue.MapValue && right is MtValue.MapValue) {
        if (left.entries.keys != right.entries.keys) return false
        return left.entries.all { (key, value) ->
            val other = right.entries[key]
            other != null && mtValuesEqual(value, other, tolerance)
        }
    }
    return left == right
}

/**
 * Ordering for comparisons. Numbers compare numerically, text
 * lexicographically, bool false before true; mixed types order by
 * type name so sorting never throws.
 */
public fun mtCompare(
    left: MtValue,
    right: MtValue,
): Int {
    if (left is MtValue.Number && right is MtValue.Number) return left.value.compareTo(right.value)
    if (left is MtValue.Text && right is MtValue.Text) return left.value.compareTo(right.value)
    if (left is MtValue.Bool && right is MtValue.Bool) return left.value.compareTo(right.value)
    if (left == MtValue.Null && right == MtValue.Null) return 0
    if (left == MtValue.Null) return -1
    if (right == MtValue.Null) return 1
    val byType = left.typeName().compareTo(right.typeName())
    if (byType != 0) return byType
    return left.asDisplayText().compareTo(right.asDisplayText())
}

/**
 * Addition. Text on either side concatenates display text; lists concatenate.
 */
public fun mtAdd(
    left: MtValue,
    right: MtValue,
): MtValue {
    if (left is MtValue.Text || right is MtValue.Text) {
        return MtValue.Text(left.asDisplayText() + right.asDisplayText())
    }
    if (left is MtValue.ListValue && right is MtValue.ListValue) {
        return MtValue.ListValue(left.items + right.items)
    }
    if (left is MtValue.ListValue) return MtValue.ListValue(left.items + right)
    if (right is MtValue.ListValue) return MtValue.ListValue(listOf(left) + right.items)
    return MtValue.Number(left.asDouble() + right.asDouble())
}

/**
 * Subtraction with numeric coercion.
 */
public fun mtSubtract(
    left: MtValue,
    right: MtValue,
): MtValue = MtValue.Number(left.asDouble() - right.asDouble())

/**
 * Multiplication with numeric coercion; text repeated by a whole count.
 */
public fun mtMultiply(
    left: MtValue,
    right: MtValue,
): MtValue {
    if (left is MtValue.Text && right is MtValue.Number) {
        val count = right.value.toInt().coerceIn(0, 1000)
        return MtValue.Text(left.value.repeat(count))
    }
    return MtValue.Number(left.asDouble() * right.asDouble())
}

/**
 * Division; division by zero yields null instead of infinity.
 */
public fun mtDivide(
    left: MtValue,
    right: MtValue,
): MtValue {
    val divisor = right.asDouble()
    if (divisor == 0.0) return MtValue.Null
    return MtValue.Number(left.asDouble() / divisor)
}

/**
 * Remainder; modulo by zero yields null.
 */
public fun mtModulo(
    left: MtValue,
    right: MtValue,
): MtValue {
    val divisor = right.asDouble()
    if (divisor == 0.0) return MtValue.Null
    return MtValue.Number(left.asDouble() % divisor)
}

/**
 * Parses a literal written by a user or an action argument:
 * quoted text, true, false, null, numbers, hex colors, else raw text.
 */
public fun parseMtLiteral(raw: String): MtValue {
    val text = raw.trim()
    if (text.isEmpty()) return MtValue.Text("")
    if (text.length >= 2 && text.first() == '"' && text.last() == '"') {
        return MtValue.Text(unescapeMtText(text.substring(1, text.length - 1)))
    }
    if (text.length >= 2 && text.first() == '\'' && text.last() == '\'') {
        return MtValue.Text(text.substring(1, text.length - 1))
    }
    return when (text.lowercase()) {
        "true" -> {
            MtValue.Bool(true)
        }

        "false" -> {
            MtValue.Bool(false)
        }

        "null", "none" -> {
            MtValue.Null
        }

        else -> {
            val number = text.toDoubleOrNull()
            when {
                number != null -> {
                    MtValue.Number(number)
                }

                text.startsWith("#") && text.length in 4..9 -> {
                    val hex = text.substring(1).toLongOrNull(16)
                    if (hex == null) MtValue.Text(text) else MtValue.Color(normalizeArgb(hex, text.length - 1))
                }

                else -> {
                    MtValue.Text(text)
                }
            }
        }
    }
}

/**
 * Expands the small escape set supported in quoted literals.
 */
public fun unescapeMtText(text: String): String {
    if (!text.contains('\\')) return text
    val out = StringBuilder()
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c == '\\' && i + 1 < text.length) {
            when (text[i + 1]) {
                'n' -> out.append('\n')
                't' -> out.append('\t')
                'r' -> out.append('\r')
                else -> out.append(text[i + 1])
            }
            i += 2
        } else {
            out.append(c)
            i++
        }
    }
    return out.toString()
}

/**
 * Escapes text for inclusion in a quoted literal or snapshot line.
 */
public fun escapeMtText(text: String): String {
    val out = StringBuilder()
    for (c in text) {
        when (c) {
            '\\' -> out.append("\\\\")
            '"' -> out.append("\\\"")
            '\n' -> out.append("\\n")
            '\t' -> out.append("\\t")
            '\r' -> out.append("\\r")
            else -> out.append(c)
        }
    }
    return out.toString()
}

/**
 * Expands a parsed hex color of 3, 6 or 8 digits to a full
 * alpha-red-green-blue long with opaque alpha when absent.
 */
public fun normalizeArgb(
    hex: Long,
    digits: Int,
): Long =
    when (digits) {
        3 -> {
            val r = (hex shr 8) and 0xF
            val g = (hex shr 4) and 0xF
            val b = hex and 0xF
            0xFF000000L or (r * 17 shl 16) or (g * 17 shl 8) or (b * 17)
        }

        6 -> {
            0xFF000000L or (hex and 0xFFFFFFL)
        }

        else -> {
            hex and 0xFFFFFFFFL
        }
    }

/**
 * One segment of a state path: a map key or a list index.
 */
public sealed interface MtPathSegment {
    /**
     * Map key segment.
     */
    public data class Key(
        public val name: String,
    ) : MtPathSegment

    /**
     * List index segment.
     */
    public data class Index(
        public val index: Int,
    ) : MtPathSegment
}

/**
 * Parses a dotted state path such as user.address.city or
 * items[2].title into segments. Empty path yields an empty list.
 */
public fun parseMtPath(path: String): List<MtPathSegment> {
    val segments = mutableListOf<MtPathSegment>()
    var i = 0
    val text = path.trim()
    while (i < text.length) {
        val c = text[i]
        when {
            c == '.' -> {
                i++
            }

            c == '[' -> {
                val close = text.indexOf(']', i)
                if (close < 0) {
                    i = text.length
                } else {
                    val inside = text.substring(i + 1, close).trim()
                    val index = inside.toIntOrNull()
                    if (index != null) {
                        segments += MtPathSegment.Index(index)
                    } else {
                        segments += MtPathSegment.Key(inside.trim('"', '\''))
                    }
                    i = close + 1
                }
            }

            c.isLetter() || c == '_' || c == '$' -> {
                var j = i
                while (j < text.length && (text[j].isLetterOrDigit() || text[j] == '_' || text[j] == '$')) j++
                segments += MtPathSegment.Key(text.substring(i, j))
                i = j
            }

            c.isDigit() -> {
                var j = i
                while (j < text.length && text[j].isDigit()) j++
                segments += MtPathSegment.Index(text.substring(i, j).toInt())
                i = j
            }

            else -> {
                i++
            }
        }
    }
    return segments
}

/**
 * Renders path segments back to canonical dotted form.
 */
public fun renderMtPath(segments: List<MtPathSegment>): String {
    val out = StringBuilder()
    for (segment in segments) {
        when (segment) {
            is MtPathSegment.Key -> {
                if (out.isNotEmpty()) out.append('.')
                out.append(segment.name)
            }

            is MtPathSegment.Index -> {
                out.append('[').append(segment.index).append(']')
            }
        }
    }
    return out.toString()
}

/**
 * Reads [path] from a nested value tree. Missing keys and
 * out-of-range indexes yield null; the pseudo keys length and size
 * work on lists, maps and text.
 */
public fun MtValue.readPath(path: String): MtValue {
    var current: MtValue = this
    for (segment in parseMtPath(path)) {
        current =
            when (segment) {
                is MtPathSegment.Key -> {
                    when (val node = current) {
                        is MtValue.MapValue -> {
                            node.entries[segment.name] ?: MtValue.Null
                        }

                        is MtValue.ListValue -> {
                            when (segment.name) {
                                "length", "size", "count" -> MtValue.Number(node.items.size.toDouble())
                                "first" -> node.items.firstOrNull() ?: MtValue.Null
                                "last" -> node.items.lastOrNull() ?: MtValue.Null
                                "isEmpty" -> MtValue.Bool(node.items.isEmpty())
                                else -> MtValue.Null
                            }
                        }

                        is MtValue.Text -> {
                            when (segment.name) {
                                "length", "size" -> MtValue.Number(node.value.length.toDouble())
                                "isEmpty" -> MtValue.Bool(node.value.isEmpty())
                                else -> MtValue.Null
                            }
                        }

                        else -> {
                            MtValue.Null
                        }
                    }
                }

                is MtPathSegment.Index -> {
                    when (val node = current) {
                        is MtValue.ListValue -> {
                            node.items.getOrNull(segment.index) ?: MtValue.Null
                        }

                        is MtValue.Text -> {
                            node.value
                                .getOrNull(segment.index)
                                ?.let { MtValue.Text(it.toString()) } ?: MtValue.Null
                        }

                        else -> {
                            MtValue.Null
                        }
                    }
                }
            }
        if (current == MtValue.Null) return MtValue.Null
    }
    return current
}

/**
 * Returns a copy of this tree with [path] set to [value],
 * creating intermediate maps and growing lists with nulls as needed.
 * An empty path replaces the whole tree.
 */
public fun MtValue.writePath(
    path: String,
    value: MtValue,
): MtValue {
    val segments = parseMtPath(path)
    if (segments.isEmpty()) return value
    return writeSegments(segments, 0, value)
}

/**
 * Recursive worker for [writePath].
 */
private fun MtValue.writeSegments(
    segments: List<MtPathSegment>,
    depth: Int,
    value: MtValue,
): MtValue {
    if (depth == segments.size) return value
    return when (val segment = segments[depth]) {
        is MtPathSegment.Key -> {
            val entries = (this as? MtValue.MapValue)?.entries?.toMutableMap() ?: mutableMapOf()
            val child = entries[segment.name] ?: MtValue.Null
            entries[segment.name] = child.writeSegments(segments, depth + 1, value)
            MtValue.MapValue(entries)
        }

        is MtPathSegment.Index -> {
            val items = (this as? MtValue.ListValue)?.items?.toMutableList() ?: mutableListOf()
            while (items.size <= segment.index) items += MtValue.Null
            items[segment.index] = items[segment.index].writeSegments(segments, depth + 1, value)
            MtValue.ListValue(items)
        }
    }
}

/**
 * Returns a copy of this tree with [path] removed. Map keys
 * are dropped; list elements are removed and later indexes shift.
 */
public fun MtValue.removePath(path: String): MtValue {
    val segments = parseMtPath(path)
    if (segments.isEmpty()) return MtValue.Null
    return removeSegments(segments, 0)
}

/**
 * Recursive worker for [removePath].
 */
private fun MtValue.removeSegments(
    segments: List<MtPathSegment>,
    depth: Int,
): MtValue {
    val last = depth == segments.size - 1
    return when (val segment = segments[depth]) {
        is MtPathSegment.Key -> {
            val entries = (this as? MtValue.MapValue)?.entries?.toMutableMap() ?: return this
            if (last) {
                entries.remove(segment.name)
            } else {
                val child = entries[segment.name] ?: return this
                entries[segment.name] = child.removeSegments(segments, depth + 1)
            }
            MtValue.MapValue(entries)
        }

        is MtPathSegment.Index -> {
            val items = (this as? MtValue.ListValue)?.items?.toMutableList() ?: return this
            if (segment.index !in items.indices) return this
            if (last) {
                items.removeAt(segment.index)
            } else {
                items[segment.index] = items[segment.index].removeSegments(segments, depth + 1)
            }
            MtValue.ListValue(items)
        }
    }
}

/**
 * Deep copy of a value tree. Values are immutable data, so
 * this mainly detaches list and map containers from shared edits.
 */
public fun MtValue.deepCopy(): MtValue =
    when (this) {
        is MtValue.ListValue -> MtValue.ListValue(items.map { it.deepCopy() })
        is MtValue.MapValue -> MtValue.MapValue(entries.mapValues { it.value.deepCopy() })
        else -> this
    }

/**
 * All leaf paths of a value tree in canonical form, used by
 * diagnostics and snapshot encoding.
 */
public fun MtValue.leafPaths(prefix: String = ""): List<String> =
    when (this) {
        is MtValue.MapValue -> {
            entries.flatMap { (key, value) ->
                value.leafPaths(if (prefix.isEmpty()) key else prefix + "." + key)
            }
        }

        is MtValue.ListValue -> {
            items.flatMapIndexed { index, value ->
                value.leafPaths(prefix + "[" + index + "]")
            }
        }

        else -> {
            listOf(prefix)
        }
    }

/**
 * Converts plain Kotlin values from host code into IR values.
 * Maps and lists convert recursively; unknown types become text.
 */
public fun mtValueOf(raw: Any?): MtValue =
    when (raw) {
        null -> MtValue.Null
        is MtValue -> raw
        is String -> MtValue.Text(raw)
        is Boolean -> MtValue.Bool(raw)
        is Number -> MtValue.Number(raw.toDouble())
        is List<*> -> MtValue.ListValue(raw.map { mtValueOf(it) })
        is Map<*, *> -> MtValue.MapValue(raw.entries.associate { it.key.toString() to mtValueOf(it.value) })
        else -> MtValue.Text(raw.toString())
    }
