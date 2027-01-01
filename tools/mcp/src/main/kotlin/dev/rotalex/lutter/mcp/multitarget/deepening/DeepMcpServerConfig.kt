package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * MCP server configuration parsing and validation.
 *
 * Colon delimited configuration with strict unknown keys, typed limits, environment
 * overrides and secret redaction for tokens that must never appear in logs.
 *
 * Kind of value a MCP server key accepts.
 */
public enum class DeepMcpServerValueKind {
    /** Free text. */
    STRING,

    /** Whole number in Int range. */
    INT,

    /** Whole number in Long range. */
    LONG,

    /** Decimal number. */
    DOUBLE,

    /** Boolean accepting true, false, yes, no, on, off, 1 and 0. */
    BOOLEAN,

    /** One of a fixed set of choices, matched ignoring case. */
    ENUM,

    /** Comma separated list of strings. */
    STRING_LIST,

    /** Duration such as 250ms, 5s, 2m or 1h, stored as text. */
    DURATION,

    /** Byte size such as 512B, 10KB, 4MB or 1GB, stored as text. */
    SIZE,

    /** Percentage between 0 and 100, with optional percent sign. */
    PERCENT,
}

/** Declarative description of one MCP server key. */
public data class DeepMcpServerKeySpec(
    /** Key name, dotted when sections are used. */
    val name: String,
    /** Value kind. */
    val kind: DeepMcpServerValueKind,
    /** Default value in text form. */
    val defaultValue: String,
    /** What the key controls. */
    val description: String,
    /** Allowed values for enum keys. */
    val choices: List<String>,
    /** Smallest allowed numeric value in base units. */
    val minValue: Double?,
    /** Largest allowed numeric value in base units. */
    val maxValue: Double?,
    /** True when the value must be redacted in output. */
    val secret: Boolean,
) {
    /** Section part of the key name, or empty for flat keys. */
    val section: String get() = name.substringBefore('.', "")

    /** Leaf part of the key name after the last dot. */
    val leaf: String get() = name.substringAfterLast('.')
}

/** One problem found while parsing or validating. */
public data class DeepMcpServerParseError(
    /** One based line number, or 0 when not tied to a line. */
    val line: Int,
    /** Key involved, or null for structural problems. */
    val key: String?,
    /** Human readable explanation. */
    val message: String,
) {
    /** Single line rendering with location when known. */
    public fun render(): String =
        when {
            line > 0 && key != null -> "line " + line + " (" + key + "): " + message
            line > 0 -> "line " + line + ": " + message
            key != null -> key + ": " + message
            else -> message
        }
}

/** Result of parsing one MCP server text. */
public data class DeepMcpServerParseResult(
    /** Values explicitly present, in text form. */
    val values: Map<String, String>,
    /** Problems that make the result invalid. */
    val errors: List<DeepMcpServerParseError>,
    /** Non fatal observations. */
    val warnings: List<String>,
    /** Source label per key for merged layers. */
    val provenance: Map<String, String>,
) {
    /** True when no errors were found. */
    val isValid: Boolean get() = errors.isEmpty()

    /** Raw value for a key, or null when absent. */
    public fun value(key: String): String? = values[key]
}

/** One key whose value differs between two configurations. */
public data class DeepMcpServerDiffEntry(
    /** Key that changed. */
    val key: String,
    /** Value before, or null when added. */
    val before: String?,
    /** Value after, or null when removed. */
    val after: String?,
) {
    /** Single line rendering of the change. */
    public fun render(): String = key + ": " + (before ?: "<absent>") + " -> " + (after ?: "<absent>")
}

/**
 * MCP server configuration keys, parser and typed accessors.
 */
public object DeepMcpServerConfig {
    /** Delimiter between key and value. */
    public const val DELIMITER: String = ":"

    /** Comment marker; lines starting with it are ignored. */
    public const val COMMENT: String = ";"

    /** True when bracketed section headers are supported. */
    public const val SUPPORTS_SECTIONS: Boolean = false

    /** Environment variable prefix for overrides. */
    public const val ENV_PREFIX: String = "MCP_LUTTER_"

    /** Every known key, in declaration order. */
    public val keys: List<DeepMcpServerKeySpec> =
        listOf(
            DeepMcpServerKeySpec(
                name = "server.name",
                kind = DeepMcpServerValueKind.STRING,
                defaultValue = "lutter-mcp",
                description = "Server display name.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "server.transport",
                kind = DeepMcpServerValueKind.ENUM,
                defaultValue = "stdio",
                description = "Transport the server listens on.",
                choices = listOf("stdio", "http"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "limits.maxRequestSize",
                kind = DeepMcpServerValueKind.SIZE,
                defaultValue = "1MB",
                description = "Largest accepted request size.",
                choices = emptyList(),
                minValue = 1024.0,
                maxValue = 67108864.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "limits.maxResponseTokens",
                kind = DeepMcpServerValueKind.INT,
                defaultValue = "6000",
                description = "Token budget per tool response.",
                choices = emptyList(),
                minValue = 100.0,
                maxValue = 100000.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "limits.timeout",
                kind = DeepMcpServerValueKind.DURATION,
                defaultValue = "30s",
                description = "Per call timeout.",
                choices = emptyList(),
                minValue = 1000.0,
                maxValue = 600000.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "security.allowlist",
                kind = DeepMcpServerValueKind.STRING_LIST,
                defaultValue = "documents, exports",
                description = "Allowed document roots.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "security.token",
                kind = DeepMcpServerValueKind.STRING,
                defaultValue = "",
                description = "Optional shared access token.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = true,
            ),
            DeepMcpServerKeySpec(
                name = "tools.enabled",
                kind = DeepMcpServerValueKind.STRING_LIST,
                defaultValue = "read, validate, generate",
                description = "Enabled tool groups.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "tools.readOnly",
                kind = DeepMcpServerValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Restrict the server to read only tools.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "logging.level",
                kind = DeepMcpServerValueKind.ENUM,
                defaultValue = "info",
                description = "Lowest log level emitted.",
                choices = listOf("error", "warning", "info", "debug"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "logging.redact",
                kind = DeepMcpServerValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Redact secrets from log output.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "cache.enabled",
                kind = DeepMcpServerValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Cache document decodings.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "cache.ttl",
                kind = DeepMcpServerValueKind.DURATION,
                defaultValue = "5m",
                description = "Cache entry time to live.",
                choices = emptyList(),
                minValue = 1000.0,
                maxValue = 3600000.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "pagination.defaultPageSize",
                kind = DeepMcpServerValueKind.INT,
                defaultValue = "25",
                description = "Default list page size.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 200.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "pagination.maxPageSize",
                kind = DeepMcpServerValueKind.INT,
                defaultValue = "200",
                description = "Maximum list page size.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 1000.0,
                secret = false,
            ),
            DeepMcpServerKeySpec(
                name = "budget.sessionTokens",
                kind = DeepMcpServerValueKind.INT,
                defaultValue = "60000",
                description = "Token budget per session.",
                choices = emptyList(),
                minValue = 1000.0,
                maxValue = 10000000.0,
                secret = false,
            ),
        )

    /** Key specification by name, or null when unknown. */
    public fun keySpec(name: String): DeepMcpServerKeySpec? = keys.firstOrNull { it.name == name }

    /** Default value of every key. */
    public fun defaults(): Map<String, String> = keys.associate { it.name to it.defaultValue }

    /** Effective values: defaults overlaid with explicitly present values. */
    public fun effective(result: DeepMcpServerParseResult): Map<String, String> = defaults() + result.values

    /**
     * Parses configuration text, accumulating every problem found.
     *
     * Blank lines and comment lines are ignored. Values may be double
     * quoted to preserve spaces and comment markers. Duplicate keys keep
     * the last value and produce a warning. Unknown keys are reported
     * according to the strictness declared for this configuration.
     */
    public fun parse(
        text: String,
        source: String = "inline",
    ): DeepMcpServerParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepMcpServerParseError>()
        val warnings = mutableListOf<String>()
        val provenance = mutableMapOf<String, String>()
        var section = ""
        val lines = text.lines()
        for (index in lines.indices) {
            val lineNumber = index + 1
            val raw = lines[index]
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith(COMMENT)) continue
            if (SUPPORTS_SECTIONS && trimmed.startsWith("[") && trimmed.endsWith("]")) {
                section = trimmed.substring(1, trimmed.length - 1).trim()
                if (section.isEmpty()) {
                    errors += DeepMcpServerParseError(lineNumber, null, "Empty section header")
                }
                continue
            }
            val delimiterAt = raw.indexOf(DELIMITER)
            if (delimiterAt < 0) {
                errors += DeepMcpServerParseError(lineNumber, null, "Missing delimiter " + DELIMITER)
                continue
            }
            val rawKey = raw.substring(0, delimiterAt).trim()
            var rawValue = raw.substring(delimiterAt + DELIMITER.length).trim()
            if (rawKey.isEmpty()) {
                errors += DeepMcpServerParseError(lineNumber, null, "Empty key")
                continue
            }
            val key =
                if (SUPPORTS_SECTIONS && section.isNotEmpty() && '.' !in rawKey) {
                    section + "." + rawKey
                } else {
                    rawKey
                }
            if (rawValue.length >= 2 && rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
                rawValue =
                    rawValue
                        .substring(1, rawValue.length - 1)
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\")
            } else {
                val commentAt = rawValue.indexOf(" " + COMMENT)
                if (commentAt >= 0) rawValue = rawValue.substring(0, commentAt).trim()
            }
            val spec = keySpec(key)
            if (spec == null) {
                val message = "Unknown key: " + key
                if (true) {
                    errors += DeepMcpServerParseError(lineNumber, key, message)
                } else {
                    warnings += "line " + lineNumber + ": " + message
                }
                continue
            }
            if (key in values) {
                warnings += "line " + lineNumber + ": duplicate key " + key + ", last value wins"
            }
            val problem = validateValue(spec, rawValue)
            if (problem != null) {
                errors += DeepMcpServerParseError(lineNumber, key, problem)
                continue
            }
            values[key] = canonical(spec, rawValue)
            provenance[key] = source
        }
        return DeepMcpServerParseResult(values, errors, warnings, provenance)
    }

    /** Validates a value map without line information. */
    public fun validateValues(values: Map<String, String>): List<DeepMcpServerParseError> {
        val errors = mutableListOf<DeepMcpServerParseError>()
        for ((key, value) in values) {
            val spec = keySpec(key)
            if (spec == null) {
                errors += DeepMcpServerParseError(0, key, "Unknown key: " + key)
            } else {
                val problem = validateValue(spec, value)
                if (problem != null) errors += DeepMcpServerParseError(0, key, problem)
            }
        }
        return errors
    }

    /**
     * Merges layered configuration texts; later layers win.
     *
     * Provenance records which layer supplied each surviving value and
     * errors from every layer are kept with their layer label.
     */
    public fun mergeLayers(layers: List<Pair<String, String>>): DeepMcpServerParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepMcpServerParseError>()
        val warnings = mutableListOf<String>()
        val provenance = mutableMapOf<String, String>()
        for ((label, text) in layers) {
            val parsed = parse(text, label)
            values.putAll(parsed.values)
            provenance.putAll(parsed.provenance)
            errors += parsed.errors.map { it.copy(message = label + ": " + it.message) }
            warnings += parsed.warnings.map { label + ": " + it }
        }
        return DeepMcpServerParseResult(values, errors, warnings, provenance)
    }

    /**
     * Serializes values back to canonical configuration text.
     *
     * Keys follow declaration order, sections are emitted when supported,
     * and values that need protection are double quoted. Parsing the
     * output reproduces the same effective values.
     */
    public fun serialize(
        values: Map<String, String>,
        includeDefaults: Boolean = false,
    ): String {
        val effective = if (includeDefaults) defaults() + values else values
        val lines = mutableListOf<String>()
        var currentSection: String? = null
        for (spec in keys) {
            val value = effective[spec.name] ?: continue
            if (SUPPORTS_SECTIONS && spec.section.isNotEmpty() && spec.section != currentSection) {
                if (lines.isNotEmpty()) lines += ""
                lines += "[" + spec.section + "]"
                currentSection = spec.section
            }
            val shownKey = if (SUPPORTS_SECTIONS && spec.section.isNotEmpty()) spec.leaf else spec.name
            lines += shownKey + " " + DELIMITER + " " + quoteIfNeeded(value)
        }
        return lines.joinToString("\n")
    }

    /** Differences between two value maps, in key declaration order. */
    public fun diff(
        before: Map<String, String>,
        after: Map<String, String>,
    ): List<DeepMcpServerDiffEntry> {
        val changes = mutableListOf<DeepMcpServerDiffEntry>()
        val orderedKeys =
            keys.map { it.name } +
                (before.keys + after.keys).filter { keySpec(it) == null }.distinct().sorted()
        for (key in orderedKeys) {
            val oldValue = before[key]
            val newValue = after[key]
            if (oldValue != newValue) changes += DeepMcpServerDiffEntry(key, oldValue, newValue)
        }
        return changes
    }

    /** Copy of the values with secret values replaced by a marker. */
    public fun redact(values: Map<String, String>): Map<String, String> =
        values.mapValues { (key, value) ->
            if (keySpec(key)?.secret == true && value.isNotEmpty()) "***" else value
        }

    /** Environment variable name that overrides the given key. */
    public fun envNameFor(key: String): String = ENV_PREFIX + key.uppercase().replace('.', '_').replace('-', '_')

    /**
     * Values supplied through environment variables.
     *
     * Only variables matching known keys are returned, keyed by config key;
     * invalid values are dropped so a stray variable cannot break parsing.
     */
    public fun fromEnvironment(env: Map<String, String>): Map<String, String> {
        val values = linkedMapOf<String, String>()
        for (spec in keys) {
            val raw = env[envNameFor(spec.name)] ?: continue
            if (validateValue(spec, raw.trim()) == null) {
                values[spec.name] = canonical(spec, raw.trim())
            }
        }
        return values
    }

    /** Key name completions for a typed prefix, in declaration order. */
    public fun completions(prefix: String): List<String> = keys.map { it.name }.filter { it.startsWith(prefix) }

    /** Human readable description of one key, or null when unknown. */
    public fun describe(key: String): String? {
        val spec = keySpec(key) ?: return null
        val parts = mutableListOf<String>()
        parts += spec.name + " (" + spec.kind.name.lowercase() + ")"
        parts += spec.description
        parts += "default: " + spec.defaultValue
        if (spec.choices.isNotEmpty()) parts += "choices: " + spec.choices.joinToString(", ")
        if (spec.minValue != null || spec.maxValue != null) {
            parts += "range: " + (spec.minValue?.toString() ?: "-inf") +
                " .. " + (spec.maxValue?.toString() ?: "inf")
        }
        if (spec.secret) parts += "secret: redacted in output"
        parts += "env: " + envNameFor(spec.name)
        return parts.joinToString("\n")
    }

    /** String value of a key from effective values. */
    public fun stringOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): String = effective(result)[key] ?: keySpec(key)?.defaultValue ?: ""

    /** Int value of a key, falling back to its default when unparsable. */
    public fun intOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Int =
        stringOf(result, key).toIntOrNull()
            ?: keySpec(key)?.defaultValue?.toIntOrNull() ?: 0

    /** Long value of a key, falling back to its default when unparsable. */
    public fun longOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Long =
        stringOf(result, key).toLongOrNull()
            ?: keySpec(key)?.defaultValue?.toLongOrNull() ?: 0L

    /** Double value of a key, falling back to its default when unparsable. */
    public fun doubleOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Double =
        stringOf(result, key).toDoubleOrNull()
            ?: keySpec(key)?.defaultValue?.toDoubleOrNull() ?: 0.0

    /** Boolean value of a key using the accepted boolean spellings. */
    public fun booleanOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Boolean =
        parseBoolean(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseBoolean(it) } ?: false

    /** List value of a key, split on commas with blanks removed. */
    public fun listOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): List<String> = stringOf(result, key).split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** Duration value of a key in milliseconds. */
    public fun durationMsOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Long =
        parseDurationMs(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseDurationMs(it) } ?: 0L

    /** Size value of a key in bytes. */
    public fun sizeBytesOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Long =
        parseSizeBytes(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseSizeBytes(it) } ?: 0L

    /** Percent value of a key between 0 and 100. */
    public fun percentOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): Double =
        parsePercent(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parsePercent(it) } ?: 0.0

    /** Enum value of a key in its canonical choice spelling. */
    public fun enumOf(
        result: DeepMcpServerParseResult,
        key: String,
    ): String {
        val spec = keySpec(key) ?: return stringOf(result, key)
        val raw = stringOf(result, key)
        return spec.choices.firstOrNull { it.equals(raw, ignoreCase = true) } ?: raw
    }

    /** Problems in the key declarations themselves, including bad defaults. */
    public fun validateDeclarations(): List<String> {
        val problems = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (spec in keys) {
            if (!seen.add(spec.name)) problems += "Duplicate key: " + spec.name
            if (spec.description.isBlank()) problems += "Key without description: " + spec.name
            if (spec.kind == DeepMcpServerValueKind.ENUM && spec.choices.isEmpty()) {
                problems += "Enum key without choices: " + spec.name
            }
            if (spec.minValue != null && spec.maxValue != null && spec.minValue > spec.maxValue) {
                problems += "Inverted range: " + spec.name
            }
            val problem = validateValue(spec, spec.defaultValue)
            if (problem != null) problems += "Bad default for " + spec.name + ": " + problem
        }
        return problems
    }

    private fun validateValue(
        spec: DeepMcpServerKeySpec,
        value: String,
    ): String? {
        val numeric: Double? =
            when (spec.kind) {
                DeepMcpServerValueKind.STRING -> {
                    null
                }

                DeepMcpServerValueKind.STRING_LIST -> {
                    null
                }

                DeepMcpServerValueKind.BOOLEAN -> {
                    if (parseBoolean(value) == null) return "Not a boolean: " + value
                    null
                }

                DeepMcpServerValueKind.ENUM -> {
                    if (spec.choices.none { it.equals(value, ignoreCase = true) }) {
                        return "Expected one of " + spec.choices.joinToString(", ") + ": " + value
                    }
                    null
                }

                DeepMcpServerValueKind.INT -> {
                    value.toIntOrNull()?.toDouble()
                        ?: return "Not an integer: " + value
                }

                DeepMcpServerValueKind.LONG -> {
                    value.toLongOrNull()?.toDouble()
                        ?: return "Not a long integer: " + value
                }

                DeepMcpServerValueKind.DOUBLE -> {
                    value.toDoubleOrNull()
                        ?: return "Not a number: " + value
                }

                DeepMcpServerValueKind.DURATION -> {
                    parseDurationMs(value)?.toDouble()
                        ?: return "Not a duration such as 250ms or 5s: " + value
                }

                DeepMcpServerValueKind.SIZE -> {
                    parseSizeBytes(value)?.toDouble()
                        ?: return "Not a size such as 10KB or 4MB: " + value
                }

                DeepMcpServerValueKind.PERCENT -> {
                    parsePercent(value)
                        ?: return "Not a percent between 0 and 100: " + value
                }
            }
        if (numeric != null) {
            val min = spec.minValue
            val max = spec.maxValue
            if (min != null && numeric < min) return "Below minimum " + min + ": " + value
            if (max != null && numeric > max) return "Above maximum " + max + ": " + value
        }
        if (spec.kind == DeepMcpServerValueKind.PERCENT) {
            val percent = parsePercent(value) ?: 0.0
            if (percent < 0.0 || percent > 100.0) return "Percent out of range: " + value
        }
        return null
    }

    private fun canonical(
        spec: DeepMcpServerKeySpec,
        value: String,
    ): String =
        when (spec.kind) {
            DeepMcpServerValueKind.BOOLEAN -> {
                (parseBoolean(value) ?: false).toString()
            }

            DeepMcpServerValueKind.ENUM -> {
                spec.choices.firstOrNull { it.equals(value, ignoreCase = true) } ?: value
            }

            DeepMcpServerValueKind.STRING_LIST -> {
                value
                    .split(',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .joinToString(", ")
            }

            else -> {
                value.trim()
            }
        }

    private fun quoteIfNeeded(value: String): String {
        val needsQuote =
            value.isEmpty() || value != value.trim() ||
                value.contains(DELIMITER) || value.contains(COMMENT) || value.contains(' ')
        if (!needsQuote) return value
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    }

    private fun parseBoolean(value: String): Boolean? =
        when (value.trim().lowercase()) {
            "true", "yes", "on", "1" -> true
            "false", "no", "off", "0" -> false
            else -> null
        }

    private fun parseDurationMs(value: String): Long? {
        val match =
            Regex("^([0-9]+(?:\\.[0-9]+)?)(ms|s|m|h|d)$")
                .matchEntire(value.trim().lowercase()) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        val factor =
            when (match.groupValues[2]) {
                "ms" -> 1.0
                "s" -> 1000.0
                "m" -> 60000.0
                "h" -> 3600000.0
                else -> 86400000.0
            }
        return (amount * factor).toLong()
    }

    private fun parseSizeBytes(value: String): Long? {
        val match =
            Regex("^([0-9]+(?:\\.[0-9]+)?)(b|kb|mb|gb|tb)$")
                .matchEntire(value.trim().lowercase()) ?: return null
        val amount = match.groupValues[1].toDoubleOrNull() ?: return null
        val factor =
            when (match.groupValues[2]) {
                "b" -> 1.0
                "kb" -> 1024.0
                "mb" -> 1024.0 * 1024.0
                "gb" -> 1024.0 * 1024.0 * 1024.0
                else -> 1024.0 * 1024.0 * 1024.0 * 1024.0
            }
        return (amount * factor).toLong()
    }

    private fun parsePercent(value: String): Double? {
        val cleaned = value.trim().removeSuffix("%").trim()
        return cleaned.toDoubleOrNull()
    }
}
