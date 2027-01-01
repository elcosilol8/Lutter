package dev.rotalex.lutter.model.multitarget

/**
 * Neutral JSON tree, independent from any serialization library.
 */
public sealed interface MtJson {
    /**
     * JSON object preserving insertion order.
     */
    public data class Obj(
        val entries: Map<String, MtJson>,
    ) : MtJson {
        /**
         * Member lookup returning null when absent.
         */
        public operator fun get(key: String): MtJson? = entries[key]

        /**
         * String member or null.
         */
        public fun string(key: String): String? = (entries[key] as? Str)?.value

        /**
         * Number member or null.
         */
        public fun number(key: String): Double? = (entries[key] as? Num)?.value

        /**
         * Boolean member or null.
         */
        public fun bool(key: String): Boolean? = (entries[key] as? Bool)?.value

        /**
         * Array member or empty list.
         */
        public fun array(key: String): List<MtJson> = (entries[key] as? Arr)?.items ?: emptyList()

        /**
         * Object member or null.
         */
        public fun obj(key: String): Obj? = entries[key] as? Obj

        /**
         * Copy with one member set.
         */
        public fun with(
            key: String,
            value: MtJson,
        ): Obj = Obj(entries + (key to value))

        /**
         * Copy with one member removed.
         */
        public fun without(key: String): Obj = Obj(entries - key)
    }

    /**
     * JSON array.
     */
    public data class Arr(
        val items: List<MtJson>,
    ) : MtJson

    /**
     * JSON string.
     */
    public data class Str(
        val value: String,
    ) : MtJson

    /**
     * JSON number.
     */
    public data class Num(
        val value: Double,
    ) : MtJson

    /**
     * JSON boolean.
     */
    public data class Bool(
        val value: Boolean,
    ) : MtJson

    /**
     * JSON null.
     */
    public data object Null : MtJson

    /**
     * Type tag for diagnostics.
     */
    public fun typeName(): String =
        when (this) {
            is Obj -> "object"
            is Arr -> "array"
            is Str -> "string"
            is Num -> "number"
            is Bool -> "boolean"
            Null -> "null"
        }
}

/**
 * Builders for JSON trees without manual nesting pain.
 */
public object MtJsonBuilder {
    /**
     * Object from pairs, dropping null values.
     */
    public fun obj(vararg pairs: Pair<String, MtJson?>): MtJson.Obj {
        val entries = LinkedHashMap<String, MtJson>()
        for ((key, value) in pairs) if (value != null) entries[key] = value
        return MtJson.Obj(entries)
    }

    /**
     * Array from values.
     */
    public fun arr(items: List<MtJson>): MtJson.Arr = MtJson.Arr(items)

    /**
     * Array from values.
     */
    public fun arr(vararg items: MtJson): MtJson.Arr = MtJson.Arr(items.toList())

    public fun str(value: String): MtJson = MtJson.Str(value)

    public fun num(value: Double): MtJson = MtJson.Num(value)

    public fun num(value: Int): MtJson = MtJson.Num(value.toDouble())

    public fun bool(value: Boolean): MtJson = MtJson.Bool(value)

    /**
     * Converts plain Kotlin values into a JSON tree.
     */
    public fun of(raw: Any?): MtJson =
        when (raw) {
            null -> MtJson.Null
            is MtJson -> raw
            is String -> MtJson.Str(raw)
            is Boolean -> MtJson.Bool(raw)
            is Int -> MtJson.Num(raw.toDouble())
            is Long -> MtJson.Num(raw.toDouble())
            is Double -> MtJson.Num(raw)
            is Float -> MtJson.Num(raw.toDouble())
            is List<*> -> MtJson.Arr(raw.map { of(it) })
            is Map<*, *> -> MtJson.Obj(raw.entries.associate { it.key.toString() to of(it.value) })
            else -> MtJson.Str(raw.toString())
        }
}

/**
 * JSON writer with compact, pretty and canonical modes.
 */
public object MtJsonWriter {
    /**
     * Writes compact JSON with no insignificant whitespace.
     */
    public fun writeCompact(json: MtJson): String {
        val builder = StringBuilder()
        write(json, builder, indent = -1, level = 0, sortKeys = false)
        return builder.toString()
    }

    /**
     * Writes indented JSON.
     */
    public fun writePretty(
        json: MtJson,
        indent: Int = 2,
    ): String {
        val builder = StringBuilder()
        write(json, builder, indent = indent, level = 0, sortKeys = false)
        return builder.toString()
    }

    /**
     * Writes canonical JSON: sorted keys, compact, stable numbers.
     */
    public fun writeCanonical(json: MtJson): String {
        val builder = StringBuilder()
        write(json, builder, indent = -1, level = 0, sortKeys = true)
        return builder.toString()
    }

    private fun write(
        json: MtJson,
        builder: StringBuilder,
        indent: Int,
        level: Int,
        sortKeys: Boolean,
    ) {
        when (json) {
            is MtJson.Obj -> {
                if (json.entries.isEmpty()) {
                    builder.append("{}")
                    return
                }
                val entries =
                    if (sortKeys) {
                        json.entries.entries.sortedBy { it.key }
                    } else {
                        json.entries.entries.toList()
                    }
                builder.append('{')
                entries.forEachIndexed { index, (key, value) ->
                    if (index > 0) builder.append(',')
                    newline(builder, indent, level + 1)
                    writeString(key, builder)
                    builder.append(':')
                    if (indent >= 0) builder.append(' ')
                    write(value, builder, indent, level + 1, sortKeys)
                }
                newline(builder, indent, level)
                builder.append('}')
            }

            is MtJson.Arr -> {
                if (json.items.isEmpty()) {
                    builder.append("[]")
                    return
                }
                builder.append('[')
                json.items.forEachIndexed { index, item ->
                    if (index > 0) builder.append(',')
                    newline(builder, indent, level + 1)
                    write(item, builder, indent, level + 1, sortKeys)
                }
                newline(builder, indent, level)
                builder.append(']')
            }

            is MtJson.Str -> {
                writeString(json.value, builder)
            }

            is MtJson.Num -> {
                builder.append(formatNumber(json.value))
            }

            is MtJson.Bool -> {
                builder.append(json.value.toString())
            }

            MtJson.Null -> {
                builder.append("null")
            }
        }
    }

    private fun newline(
        builder: StringBuilder,
        indent: Int,
        level: Int,
    ) {
        if (indent < 0) return
        builder.append('\n')
        repeat(indent * level) { builder.append(' ') }
    }

    /**
     * Escapes and quotes a string following RFC 8259.
     */
    public fun writeString(
        value: String,
        builder: StringBuilder,
    ) {
        builder.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> {
                    builder.append("\\\"")
                }

                '\\' -> {
                    builder.append("\\\\")
                }

                '\n' -> {
                    builder.append("\\n")
                }

                '\r' -> {
                    builder.append("\\r")
                }

                '\t' -> {
                    builder.append("\\t")
                }

                '\b' -> {
                    builder.append("\\b")
                }

                '\u000C' -> {
                    builder.append("\\f")
                }

                else -> {
                    if (ch.code < 0x20) {
                        builder.append("\\u")
                        builder.append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        builder.append(ch)
                    }
                }
            }
        }
        builder.append('"')
    }

    /**
     * Quoted escaped form of a string.
     */
    public fun quote(value: String): String {
        val builder = StringBuilder()
        writeString(value, builder)
        return builder.toString()
    }

    /**
     * JSON number form; non finite values become null per RFC guidance.
     */
    public fun formatNumber(value: Double): String =
        when {
            value.isNaN() || value.isInfinite() -> {
                "null"
            }

            value == kotlin.math.floor(value) && kotlin.math.abs(value) < 1e15 -> {
                value.toLong().toString()
            }

            else -> {
                MtNumbers.format(value)
            }
        }
}

/**
 * JSON parse failure with one based line and column.
 */
public class MtJsonParseException(
    message: String,
    public val line: Int,
    public val column: Int,
    public val offset: Int,
) : IllegalArgumentException(message + " at line " + line + ", column " + column)

/**
 * Options for the JSON parser.
 */
public data class MtJsonParseOptions(
    val allowTrailingCommas: Boolean = false,
    val allowComments: Boolean = false,
    val rejectDuplicateKeys: Boolean = false,
    val maxDepth: Int = 512,
)

/**
 * Recursive descent JSON parser with precise error positions.
 */
public class MtJsonParser(
    private val source: String,
    private val options: MtJsonParseOptions = MtJsonParseOptions(),
) {
    private var position: Int = 0

    /**
     * Parses the whole input, rejecting trailing content.
     */
    public fun parse(): MtJson {
        val value = parseValue(0)
        skipWhitespace()
        if (position < source.length) fail("Trailing content after JSON value")
        return value
    }

    private fun fail(message: String): Nothing {
        var line = 1
        var column = 1
        var index = 0
        while (index < position && index < source.length) {
            if (source[index] == '\n') {
                line++
                column = 1
            } else {
                column++
            }
            index++
        }
        throw MtJsonParseException(message, line, column, position)
    }

    private fun peek(): Char? = source.getOrNull(position)

    private fun skipWhitespace() {
        while (position < source.length) {
            val ch = source[position]
            when {
                ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' -> {
                    position++
                }

                options.allowComments &&
                    ch == '/' &&
                    position + 1 < source.length &&
                    source[position + 1] == '/' -> {
                    while (position < source.length && source[position] != '\n') position++
                }

                options.allowComments &&
                    ch == '/' &&
                    position + 1 < source.length &&
                    source[position + 1] == '*' -> {
                    val end = source.indexOf("*/", position + 2)
                    if (end < 0) fail("Unterminated block comment")
                    position = end + 2
                }

                else -> {
                    return
                }
            }
        }
    }

    private fun expect(ch: Char) {
        skipWhitespace()
        if (peek() != ch) fail("Expected '" + ch + "'")
        position++
    }

    private fun parseValue(depth: Int): MtJson {
        if (depth > options.maxDepth) fail("JSON nested too deeply")
        skipWhitespace()
        return when (val ch = peek() ?: fail("Unexpected end of input")) {
            '{' -> {
                parseObject(depth)
            }

            '[' -> {
                parseArray(depth)
            }

            '"' -> {
                MtJson.Str(parseString())
            }

            't' -> {
                parseLiteral("true", MtJson.Bool(true))
            }

            'f' -> {
                parseLiteral("false", MtJson.Bool(false))
            }

            'n' -> {
                parseLiteral("null", MtJson.Null)
            }

            else -> {
                if (ch == '-' || ch.isDigit()) {
                    parseNumber()
                } else {
                    fail("Unexpected character '" + ch + "'")
                }
            }
        }
    }

    private fun parseLiteral(
        word: String,
        value: MtJson,
    ): MtJson {
        if (!source.startsWith(word, position)) fail("Invalid literal, expected " + word)
        position += word.length
        return value
    }

    private fun parseObject(depth: Int): MtJson {
        expect('{')
        val entries = LinkedHashMap<String, MtJson>()
        skipWhitespace()
        if (peek() == '}') {
            position++
            return MtJson.Obj(entries)
        }
        while (true) {
            skipWhitespace()
            if (peek() != '"') fail("Expected object key string")
            val key = parseString()
            if (options.rejectDuplicateKeys && key in entries) {
                fail("Duplicate object key " + key)
            }
            expect(':')
            entries[key] = parseValue(depth + 1)
            skipWhitespace()
            when (peek()) {
                ',' -> {
                    position++
                    skipWhitespace()
                    if (options.allowTrailingCommas && peek() == '}') {
                        position++
                        return MtJson.Obj(entries)
                    }
                }

                '}' -> {
                    position++
                    return MtJson.Obj(entries)
                }

                else -> {
                    fail("Expected ',' or '}' in object")
                }
            }
        }
    }

    private fun parseArray(depth: Int): MtJson {
        expect('[')
        val items = mutableListOf<MtJson>()
        skipWhitespace()
        if (peek() == ']') {
            position++
            return MtJson.Arr(items)
        }
        while (true) {
            items.add(parseValue(depth + 1))
            skipWhitespace()
            when (peek()) {
                ',' -> {
                    position++
                    skipWhitespace()
                    if (options.allowTrailingCommas && peek() == ']') {
                        position++
                        return MtJson.Arr(items)
                    }
                }

                ']' -> {
                    position++
                    return MtJson.Arr(items)
                }

                else -> {
                    fail("Expected ',' or ']' in array")
                }
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val builder = StringBuilder()
        while (true) {
            val ch = peek() ?: fail("Unterminated string")
            when (ch) {
                '"' -> {
                    position++
                    return builder.toString()
                }

                '\\' -> {
                    position++
                    val escape = peek() ?: fail("Unterminated escape")
                    position++
                    when (escape) {
                        '"' -> builder.append('"')
                        '\\' -> builder.append('\\')
                        '/' -> builder.append('/')
                        'b' -> builder.append('\b')
                        'f' -> builder.append('\u000C')
                        'n' -> builder.append('\n')
                        'r' -> builder.append('\r')
                        't' -> builder.append('\t')
                        'u' -> builder.append(parseUnicodeEscape())
                        else -> fail("Invalid escape \\" + escape)
                    }
                }

                else -> {
                    if (ch.code < 0x20) fail("Control character in string")
                    builder.append(ch)
                    position++
                }
            }
        }
    }

    private fun parseUnicodeEscape(): String {
        val first = readHex4()
        if (first in 0xD800..0xDBFF &&
            position + 1 < source.length &&
            source[position] == '\\' &&
            source[position + 1] == 'u'
        ) {
            position += 2
            val second = readHex4()
            if (second in 0xDC00..0xDFFF) {
                val codePoint = 0x10000 + ((first - 0xD800) shl 10) + (second - 0xDC00)
                return codePointToString(codePoint)
            }
            return first.toChar().toString() + second.toChar().toString()
        }
        return first.toChar().toString()
    }

    private fun codePointToString(codePoint: Int): String {
        val high = 0xD800 + ((codePoint - 0x10000) shr 10)
        val low = 0xDC00 + ((codePoint - 0x10000) and 0x3FF)
        return high.toChar().toString() + low.toChar().toString()
    }

    private fun readHex4(): Int {
        if (position + 4 > source.length) fail("Truncated unicode escape")
        var value = 0
        repeat(4) {
            val digit =
                source[position].digitToIntOrNull(16)
                    ?: fail("Invalid hex digit in unicode escape")
            value = value * 16 + digit
            position++
        }
        return value
    }

    private fun parseNumber(): MtJson {
        val start = position
        if (peek() == '-') position++
        when {
            peek() == '0' -> {
                position++
            }

            peek()?.isDigit() == true -> {
                while (peek()?.isDigit() == true) position++
            }

            else -> {
                fail("Invalid number")
            }
        }
        if (peek() == '.') {
            position++
            if (peek()?.isDigit() != true) fail("Expected digit after decimal point")
            while (peek()?.isDigit() == true) position++
        }
        if (peek() == 'e' || peek() == 'E') {
            position++
            if (peek() == '+' || peek() == '-') position++
            if (peek()?.isDigit() != true) fail("Expected digit in exponent")
            while (peek()?.isDigit() == true) position++
        }
        val text = source.substring(start, position)
        val value = text.toDoubleOrNull() ?: fail("Invalid number " + text)
        return MtJson.Num(value)
    }

    public companion object {
        /**
         * Parses JSON text with default strict options.
         */
        public fun parse(
            source: String,
            options: MtJsonParseOptions = MtJsonParseOptions(),
        ): MtJson = MtJsonParser(source, options).parse()

        /**
         * Parses JSON text or returns null on failure.
         */
        public fun parseOrNull(source: String): MtJson? =
            try {
                parse(source)
            } catch (failure: MtJsonParseException) {
                null
            }
    }
}

/**
 * Path queries over JSON trees using dotted keys and bracket indexes.
 */
public object MtJsonQuery {
    /**
     * Looks up a path such as screens[0].root.kind.
     */
    public fun lookup(
        json: MtJson,
        path: String,
    ): MtJson? {
        val segments = MtBindings.parsePath(path) ?: return null
        var current: MtJson = json
        for (segment in segments) {
            current =
                when (segment) {
                    is MtPathSegment.Field -> {
                        (current as? MtJson.Obj)?.entries?.get(segment.name)
                            ?: return null
                    }

                    is MtPathSegment.Index -> {
                        (current as? MtJson.Arr)?.items?.getOrNull(segment.index)
                            ?: return null
                    }
                }
        }
        return current
    }

    /**
     * Every scalar leaf path and value in the tree.
     */
    public fun leaves(
        json: MtJson,
        prefix: String = "",
    ): List<Pair<String, MtJson>> =
        when (json) {
            is MtJson.Obj -> {
                json.entries.flatMap { (key, value) ->
                    leaves(value, if (prefix.isEmpty()) key else prefix + "." + key)
                }
            }

            is MtJson.Arr -> {
                json.items.flatMapIndexed { index, item ->
                    leaves(item, prefix + "[" + index + "]")
                }
            }

            else -> {
                listOf(prefix to json)
            }
        }

    /**
     * Structural equality ignoring object member order.
     */
    public fun equivalent(
        a: MtJson,
        b: MtJson,
    ): Boolean = MtJsonWriter.writeCanonical(a) == MtJsonWriter.writeCanonical(b)
}
