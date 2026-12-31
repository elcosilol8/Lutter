package dev.rotalex.lutter.cli.multitarget

/**
 * Minimal JSON value model used by the multi-target CLI.
 *
 * The CLI has no third-party dependencies, so configuration files, document
 * files, machine-readable output and export manifests all share this model.
 * Numbers keep their raw spelling so integers round-trip without a decimal
 * point while still being readable as [Double] or [Long].
 */
public sealed interface CliJson {
    /** JSON object preserving insertion order of its entries. */
    public data class Obj(
        val entries: Map<String, CliJson>,
    ) : CliJson

    /** JSON array. */
    public data class Arr(
        val items: List<CliJson>,
    ) : CliJson

    /** JSON string. */
    public data class Str(
        val value: String,
    ) : CliJson

    /** JSON number with its original raw spelling. */
    public data class Num(
        val value: Double,
        val raw: String,
    ) : CliJson

    /** JSON boolean. */
    public data class Bool(
        val value: Boolean,
    ) : CliJson

    /** JSON null. */
    public data object Null : CliJson
}

/** Builds a [CliJson.Obj] from key/value pairs, dropping null values. */
public fun cliJsonObj(vararg pairs: Pair<String, CliJson?>): CliJson.Obj {
    val map = LinkedHashMap<String, CliJson>()
    for ((key, value) in pairs) {
        if (value != null) map[key] = value
    }
    return CliJson.Obj(map)
}

/** Converts a string to JSON. */
public fun String.toCliJson(): CliJson = CliJson.Str(this)

/** Converts an integer to JSON. */
public fun Int.toCliJson(): CliJson = CliJson.Num(toDouble(), toString())

/** Converts a long to JSON. */
public fun Long.toCliJson(): CliJson = CliJson.Num(toDouble(), toString())

/** Converts a double to JSON, rejecting non-finite values. */
public fun Double.toCliJson(): CliJson {
    require(isFinite()) { "JSON cannot represent non-finite number $this" }
    val raw =
        if (this == toLong().toDouble() && kotlin.math.abs(this) < 1e15) {
            toLong().toString()
        } else {
            toString()
        }
    return CliJson.Num(this, raw)
}

/** Converts a boolean to JSON. */
public fun Boolean.toCliJson(): CliJson = CliJson.Bool(this)

/** Converts a list of JSON values to a JSON array. */
public fun List<CliJson>.toCliJson(): CliJson = CliJson.Arr(this)

/** Converts a list of strings to a JSON array of strings. */
public fun cliJsonStrings(values: List<String>): CliJson = CliJson.Arr(values.map { CliJson.Str(it) })

/** Returns the object entry [name], or null when absent or not an object. */
public fun CliJson.field(name: String): CliJson? = (this as? CliJson.Obj)?.entries?.get(name)

/** Returns this value as a string, or null when it is not a JSON string. */
public fun CliJson.asStringOrNull(): String? = (this as? CliJson.Str)?.value

/** Returns this value as a boolean, or null when it is not a JSON boolean. */
public fun CliJson.asBoolOrNull(): Boolean? = (this as? CliJson.Bool)?.value

/** Returns this value as a double, or null when it is not a JSON number. */
public fun CliJson.asDoubleOrNull(): Double? = (this as? CliJson.Num)?.value

/** Returns this value as a long, or null when it is not an integral JSON number. */
public fun CliJson.asLongOrNull(): Long? {
    val num = this as? CliJson.Num ?: return null
    return num.raw.toLongOrNull() ?: num.value.takeIf { it == it.toLong().toDouble() }?.toLong()
}

/** Returns this value as an int, or null when it is not an integral JSON number in range. */
public fun CliJson.asIntOrNull(): Int? = asLongOrNull()?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt()

/** Returns the array items, or an empty list when this is not an array. */
public fun CliJson.asArrayOrEmpty(): List<CliJson> = (this as? CliJson.Arr)?.items ?: emptyList()

/** Returns the object entries, or an empty map when this is not an object. */
public fun CliJson.asObjectOrEmpty(): Map<String, CliJson> = (this as? CliJson.Obj)?.entries ?: emptyMap()

/** Human readable JSON type name used in error messages. */
public fun CliJson.typeName(): String =
    when (this) {
        is CliJson.Obj -> "object"
        is CliJson.Arr -> "array"
        is CliJson.Str -> "string"
        is CliJson.Num -> "number"
        is CliJson.Bool -> "boolean"
        CliJson.Null -> "null"
    }

/** Parse failure carrying the 1-based line and column of the offending character. */
public class CliJsonException(
    message: String,
    /** 1-based line where parsing failed. */
    public val line: Int,
    /** 1-based column where parsing failed. */
    public val column: Int,
    /** 0-based offset where parsing failed. */
    public val offset: Int,
) : Exception("$message at line $line, column $column")

/**
 * Strict JSON parser: no comments, no trailing commas, no duplicate keys,
 * no unescaped control characters, and a bounded nesting depth so hostile
 * input cannot overflow the stack.
 */
public object CliJsonParser {
    /** Maximum nesting depth accepted by the parser. */
    public const val MAX_DEPTH: Int = 256

    /** Parses [text] as a single JSON value, rejecting trailing content. */
    public fun parse(text: String): CliJson {
        val cursor = Cursor(text)
        cursor.skipWhitespace()
        val value = cursor.readValue(0)
        cursor.skipWhitespace()
        if (!cursor.atEnd()) cursor.fail("Unexpected trailing content")
        return value
    }

    /** Parses [text] or returns null instead of throwing. */
    public fun parseOrNull(text: String): CliJson? =
        try {
            parse(text)
        } catch (error: CliJsonException) {
            null
        }

    private class Cursor(
        private val text: String,
    ) {
        private var pos: Int = 0

        fun atEnd(): Boolean = pos >= text.length

        fun fail(message: String): Nothing {
            var line = 1
            var column = 1
            var index = 0
            while (index < pos && index < text.length) {
                if (text[index] == '\n') {
                    line++
                    column = 1
                } else {
                    column++
                }
                index++
            }
            throw CliJsonException(message, line, column, pos)
        }

        fun skipWhitespace() {
            while (pos < text.length && text[pos] in " \t\n\r") pos++
        }

        private fun peek(): Char = if (pos < text.length) text[pos] else fail("Unexpected end of input")

        private fun expect(char: Char) {
            if (peek() != char) fail("Expected '$char' but found '${peek()}'")
            pos++
        }

        fun readValue(depth: Int): CliJson {
            if (depth > MAX_DEPTH) fail("JSON nesting deeper than $MAX_DEPTH levels")
            return when (val char = peek()) {
                '{' -> readObject(depth)
                '[' -> readArray(depth)
                '"' -> CliJson.Str(readString())
                't' -> readLiteral("true", CliJson.Bool(true))
                'f' -> readLiteral("false", CliJson.Bool(false))
                'n' -> readLiteral("null", CliJson.Null)
                '-', in '0'..'9' -> readNumber()
                else -> fail("Unexpected character '$char'")
            }
        }

        private fun readLiteral(
            word: String,
            value: CliJson,
        ): CliJson {
            if (!text.startsWith(word, pos)) fail("Invalid literal, expected '$word'")
            pos += word.length
            return value
        }

        private fun readObject(depth: Int): CliJson {
            expect('{')
            val entries = LinkedHashMap<String, CliJson>()
            skipWhitespace()
            if (peek() == '}') {
                pos++
                return CliJson.Obj(entries)
            }
            while (true) {
                skipWhitespace()
                if (peek() != '"') fail("Expected object key string")
                val key = readString()
                if (entries.containsKey(key)) fail("Duplicate object key \"$key\"")
                skipWhitespace()
                expect(':')
                skipWhitespace()
                entries[key] = readValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> {
                        pos++
                    }

                    '}' -> {
                        pos++
                        return CliJson.Obj(entries)
                    }

                    else -> {
                        fail("Expected ',' or '}' in object")
                    }
                }
            }
        }

        private fun readArray(depth: Int): CliJson {
            expect('[')
            val items = mutableListOf<CliJson>()
            skipWhitespace()
            if (peek() == ']') {
                pos++
                return CliJson.Arr(items)
            }
            while (true) {
                skipWhitespace()
                items += readValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> {
                        pos++
                    }

                    ']' -> {
                        pos++
                        return CliJson.Arr(items)
                    }

                    else -> {
                        fail("Expected ',' or ']' in array")
                    }
                }
            }
        }

        private fun readString(): String {
            expect('"')
            val out = StringBuilder()
            while (true) {
                if (pos >= text.length) fail("Unterminated string")
                val char = text[pos++]
                when {
                    char == '"' -> return out.toString()
                    char == '\\' -> out.append(readEscape())
                    char < ' ' -> fail("Unescaped control character in string")
                    else -> out.append(char)
                }
            }
        }

        private fun readEscape(): String {
            if (pos >= text.length) fail("Unterminated escape sequence")
            return when (val char = text[pos++]) {
                '"' -> "\""
                '\\' -> "\\"
                '/' -> "/"
                'b' -> "\b"
                'f' -> "\u000C"
                'n' -> "\n"
                'r' -> "\r"
                't' -> "\t"
                'u' -> readUnicodeEscape()
                else -> fail("Invalid escape sequence '\\$char'")
            }
        }

        private fun readUnicodeEscape(): String {
            val first = readHex4()
            if (first in 0xD800..0xDBFF) {
                if (pos + 1 < text.length && text[pos] == '\\' && text[pos + 1] == 'u') {
                    pos += 2
                    val second = readHex4()
                    if (second !in 0xDC00..0xDFFF) fail("Invalid low surrogate in unicode escape")
                    val codePoint = 0x10000 + ((first - 0xD800) shl 10) + (second - 0xDC00)
                    return codePointToString(codePoint)
                }
                fail("Unpaired high surrogate in unicode escape")
            }
            if (first in 0xDC00..0xDFFF) fail("Unpaired low surrogate in unicode escape")
            return first.toChar().toString()
        }

        private fun readHex4(): Int {
            if (pos + 4 > text.length) fail("Truncated unicode escape")
            var value = 0
            repeat(4) {
                val digit = text[pos++].digitToIntOrNull(16) ?: fail("Invalid hex digit in unicode escape")
                value = value * 16 + digit
            }
            return value
        }

        private fun codePointToString(codePoint: Int): String {
            val high = (0xD800 + ((codePoint - 0x10000) shr 10)).toChar()
            val low = (0xDC00 + ((codePoint - 0x10000) and 0x3FF)).toChar()
            return charArrayOf(high, low).concatToString()
        }

        private fun readNumber(): CliJson {
            val start = pos
            if (peek() == '-') pos++
            if (pos >= text.length) fail("Truncated number")
            when {
                text[pos] == '0' -> pos++
                text[pos] in '1'..'9' -> while (pos < text.length && text[pos].isDigit()) pos++
                else -> fail("Invalid number")
            }
            if (pos < text.length && text[pos] == '.') {
                pos++
                if (pos >= text.length || !text[pos].isDigit()) fail("Expected digit after decimal point")
                while (pos < text.length && text[pos].isDigit()) pos++
            }
            if (pos < text.length && (text[pos] == 'e' || text[pos] == 'E')) {
                pos++
                if (pos < text.length && (text[pos] == '+' || text[pos] == '-')) pos++
                if (pos >= text.length || !text[pos].isDigit()) fail("Expected digit in exponent")
                while (pos < text.length && text[pos].isDigit()) pos++
            }
            val raw = text.substring(start, pos)
            val value = raw.toDoubleOrNull() ?: fail("Invalid number '$raw'")
            if (!value.isFinite()) fail("Number out of range '$raw'")
            return CliJson.Num(value, raw)
        }
    }
}

/** Deterministic JSON writer with optional pretty printing and sorted keys. */
public object CliJsonWriter {
    /** Writes [value]; [pretty] indents with two spaces, [sortKeys] sorts object keys. */
    public fun write(
        value: CliJson,
        pretty: Boolean = false,
        sortKeys: Boolean = false,
    ): String {
        val out = StringBuilder()
        writeValue(out, value, pretty, sortKeys, 0)
        return out.toString()
    }

    private fun writeValue(
        out: StringBuilder,
        value: CliJson,
        pretty: Boolean,
        sortKeys: Boolean,
        depth: Int,
    ) {
        when (value) {
            is CliJson.Obj -> writeObject(out, value, pretty, sortKeys, depth)
            is CliJson.Arr -> writeArray(out, value, pretty, sortKeys, depth)
            is CliJson.Str -> writeString(out, value.value)
            is CliJson.Num -> out.append(value.raw)
            is CliJson.Bool -> out.append(if (value.value) "true" else "false")
            CliJson.Null -> out.append("null")
        }
    }

    private fun writeObject(
        out: StringBuilder,
        value: CliJson.Obj,
        pretty: Boolean,
        sortKeys: Boolean,
        depth: Int,
    ) {
        if (value.entries.isEmpty()) {
            out.append("{}")
            return
        }
        val entries = if (sortKeys) value.entries.entries.sortedBy { it.key } else value.entries.entries.toList()
        out.append('{')
        entries.forEachIndexed { index, (key, entry) ->
            if (index > 0) out.append(',')
            if (pretty) {
                out.append('\n')
                indent(out, depth + 1)
            }
            writeString(out, key)
            out.append(':')
            if (pretty) out.append(' ')
            writeValue(out, entry, pretty, sortKeys, depth + 1)
        }
        if (pretty) {
            out.append('\n')
            indent(out, depth)
        }
        out.append('}')
    }

    private fun writeArray(
        out: StringBuilder,
        value: CliJson.Arr,
        pretty: Boolean,
        sortKeys: Boolean,
        depth: Int,
    ) {
        if (value.items.isEmpty()) {
            out.append("[]")
            return
        }
        out.append('[')
        value.items.forEachIndexed { index, item ->
            if (index > 0) out.append(',')
            if (pretty) {
                out.append('\n')
                indent(out, depth + 1)
            }
            writeValue(out, item, pretty, sortKeys, depth + 1)
        }
        if (pretty) {
            out.append('\n')
            indent(out, depth)
        }
        out.append(']')
    }

    private fun indent(
        out: StringBuilder,
        depth: Int,
    ) {
        repeat(depth * 2) { out.append(' ') }
    }

    /** Writes [value] as a quoted, escaped JSON string into [out]. */
    public fun writeString(
        out: StringBuilder,
        value: String,
    ) {
        out.append('"')
        for (char in value) {
            when (char) {
                '"' -> {
                    out.append("\\\"")
                }

                '\\' -> {
                    out.append("\\\\")
                }

                '\b' -> {
                    out.append("\\b")
                }

                '\u000C' -> {
                    out.append("\\f")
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
                    if (char < ' ') {
                        out.append("\\u")
                        out.append(char.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(char)
                    }
                }
            }
        }
        out.append('"')
    }

    /** Returns [value] as a quoted, escaped JSON string. */
    public fun quote(value: String): String {
        val out = StringBuilder()
        writeString(out, value)
        return out.toString()
    }
}

/** Deep structural equality helper that treats numbers by value. */
public fun CliJson.deepEquals(other: CliJson): Boolean =
    when {
        this is CliJson.Obj && other is CliJson.Obj -> {
            entries.keys == other.entries.keys &&
                entries.all { (key, value) -> value.deepEquals(other.entries.getValue(key)) }
        }

        this is CliJson.Arr && other is CliJson.Arr -> {
            items.size == other.items.size &&
                items.zip(other.items).all { (left, right) -> left.deepEquals(right) }
        }

        this is CliJson.Num && other is CliJson.Num -> {
            value == other.value
        }

        else -> {
            this == other
        }
    }

/** Returns a copy with object keys sorted recursively, for stable comparisons. */
public fun CliJson.canonical(): CliJson =
    when (this) {
        is CliJson.Obj -> {
            CliJson.Obj(
                entries.entries.sortedBy { it.key }.associate { (key, value) -> key to value.canonical() },
            )
        }

        is CliJson.Arr -> {
            CliJson.Arr(items.map { it.canonical() })
        }

        else -> {
            this
        }
    }
