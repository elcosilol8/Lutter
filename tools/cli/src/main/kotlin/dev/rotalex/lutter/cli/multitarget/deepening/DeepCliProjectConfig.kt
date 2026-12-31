package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Project configuration parsing and validation for the CLI.
 *
 * Sectioned key value configuration with typed values, layered merging with provenance,
 * environment overrides and redaction of secret values in every rendered form.
 *
 * Kind of value a project key accepts.
 */
public enum class DeepCliProjectValueKind {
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

/** Declarative description of one project key. */
public data class DeepCliProjectKeySpec(
    /** Key name, dotted when sections are used. */
    val name: String,
    /** Value kind. */
    val kind: DeepCliProjectValueKind,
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
public data class DeepCliProjectParseError(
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

/** Result of parsing one project text. */
public data class DeepCliProjectParseResult(
    /** Values explicitly present, in text form. */
    val values: Map<String, String>,
    /** Problems that make the result invalid. */
    val errors: List<DeepCliProjectParseError>,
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
public data class DeepCliProjectDiffEntry(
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
 * Project configuration keys, parser and typed accessors.
 */
public object DeepCliProjectConfig {
    /** Delimiter between key and value. */
    public const val DELIMITER: String = "="

    /** Comment marker; lines starting with it are ignored. */
    public const val COMMENT: String = "#"

    /** True when bracketed section headers are supported. */
    public const val SUPPORTS_SECTIONS: Boolean = true

    /** Environment variable prefix for overrides. */
    public const val ENV_PREFIX: String = "LUTTER_"

    /** Every known key, in declaration order. */
    public val keys: List<DeepCliProjectKeySpec> =
        listOf(
            DeepCliProjectKeySpec(
                name = "project.name",
                kind = DeepCliProjectValueKind.STRING,
                defaultValue = "my-app",
                description = "Project display name.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "project.document",
                kind = DeepCliProjectValueKind.STRING,
                defaultValue = "documents/home.json",
                description = "Default document path.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "project.outputDir",
                kind = DeepCliProjectValueKind.STRING,
                defaultValue = "build/generated",
                description = "Generated output directory.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "project.targets",
                kind = DeepCliProjectValueKind.STRING_LIST,
                defaultValue = "flutter, html-css",
                description = "Default generation targets.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "generate.strict",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "false",
                description = "Treat warnings as errors.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "generate.format",
                kind = DeepCliProjectValueKind.ENUM,
                defaultValue = "pretty",
                description = "Output formatting style.",
                choices = listOf("pretty", "compact"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "generate.parallelism",
                kind = DeepCliProjectValueKind.INT,
                defaultValue = "4",
                description = "Parallel generation workers.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 32.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "generate.timeout",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "60s",
                description = "Generation timeout.",
                choices = emptyList(),
                minValue = 1000.0,
                maxValue = 3600000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "generate.maxFileSize",
                kind = DeepCliProjectValueKind.SIZE,
                defaultValue = "2MB",
                description = "Largest generated file allowed.",
                choices = emptyList(),
                minValue = 1024.0,
                maxValue = 104857600.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "watch.debounce",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "250ms",
                description = "Watch debounce quiet period.",
                choices = emptyList(),
                minValue = 0.0,
                maxValue = 10000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "watch.maxWait",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "2s",
                description = "Watch maximum wait before rebuilding.",
                choices = emptyList(),
                minValue = 250.0,
                maxValue = 60000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "watch.pollInterval",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "1s",
                description = "Fallback polling interval for watch mode.",
                choices = emptyList(),
                minValue = 100.0,
                maxValue = 60000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "export.bundle",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Bundle exports into an archive.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "export.archiveFormat",
                kind = DeepCliProjectValueKind.ENUM,
                defaultValue = "zip",
                description = "Export archive format.",
                choices = listOf("zip", "tar", "none"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "export.includeManifest",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Include the export manifest.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "export.compression",
                kind = DeepCliProjectValueKind.PERCENT,
                defaultValue = "80",
                description = "Archive compression level percent.",
                choices = emptyList(),
                minValue = 0.0,
                maxValue = 100.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "diagnostics.level",
                kind = DeepCliProjectValueKind.ENUM,
                defaultValue = "warning",
                description = "Lowest diagnostic level shown.",
                choices = listOf("error", "warning", "info"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "diagnostics.maxCount",
                kind = DeepCliProjectValueKind.INT,
                defaultValue = "100",
                description = "Maximum diagnostics printed.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 10000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "diagnostics.failOnWarning",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "false",
                description = "Fail commands on warnings.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "cache.enabled",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Enable the generation cache.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "cache.maxSize",
                kind = DeepCliProjectValueKind.SIZE,
                defaultValue = "256MB",
                description = "Maximum cache size on disk.",
                choices = emptyList(),
                minValue = 1048576.0,
                maxValue = 10737418240.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "cache.ttl",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "24h",
                description = "Cache entry time to live.",
                choices = emptyList(),
                minValue = 60000.0,
                maxValue = 604800000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "network.registry",
                kind = DeepCliProjectValueKind.STRING,
                defaultValue = "",
                description = "Artifact registry base name.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "network.token",
                kind = DeepCliProjectValueKind.STRING,
                defaultValue = "",
                description = "Registry access token.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = true,
            ),
            DeepCliProjectKeySpec(
                name = "network.timeout",
                kind = DeepCliProjectValueKind.DURATION,
                defaultValue = "10s",
                description = "Network operation timeout.",
                choices = emptyList(),
                minValue = 1000.0,
                maxValue = 300000.0,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "ci.failFast",
                kind = DeepCliProjectValueKind.BOOLEAN,
                defaultValue = "false",
                description = "Stop CI generation at the first failure.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepCliProjectKeySpec(
                name = "ci.reportFormat",
                kind = DeepCliProjectValueKind.ENUM,
                defaultValue = "text",
                description = "CI report format.",
                choices = listOf("text", "json", "junit", "sarif"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
        )

    /** Key specification by name, or null when unknown. */
    public fun keySpec(name: String): DeepCliProjectKeySpec? = keys.firstOrNull { it.name == name }

    /** Default value of every key. */
    public fun defaults(): Map<String, String> = keys.associate { it.name to it.defaultValue }

    /** Effective values: defaults overlaid with explicitly present values. */
    public fun effective(result: DeepCliProjectParseResult): Map<String, String> = defaults() + result.values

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
    ): DeepCliProjectParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepCliProjectParseError>()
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
                    errors += DeepCliProjectParseError(lineNumber, null, "Empty section header")
                }
                continue
            }
            val delimiterAt = raw.indexOf(DELIMITER)
            if (delimiterAt < 0) {
                errors += DeepCliProjectParseError(lineNumber, null, "Missing delimiter " + DELIMITER)
                continue
            }
            val rawKey = raw.substring(0, delimiterAt).trim()
            var rawValue = raw.substring(delimiterAt + DELIMITER.length).trim()
            if (rawKey.isEmpty()) {
                errors += DeepCliProjectParseError(lineNumber, null, "Empty key")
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
                if (false) {
                    errors += DeepCliProjectParseError(lineNumber, key, message)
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
                errors += DeepCliProjectParseError(lineNumber, key, problem)
                continue
            }
            values[key] = canonical(spec, rawValue)
            provenance[key] = source
        }
        return DeepCliProjectParseResult(values, errors, warnings, provenance)
    }

    /** Validates a value map without line information. */
    public fun validateValues(values: Map<String, String>): List<DeepCliProjectParseError> {
        val errors = mutableListOf<DeepCliProjectParseError>()
        for ((key, value) in values) {
            val spec = keySpec(key)
            if (spec == null) {
                errors += DeepCliProjectParseError(0, key, "Unknown key: " + key)
            } else {
                val problem = validateValue(spec, value)
                if (problem != null) errors += DeepCliProjectParseError(0, key, problem)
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
    public fun mergeLayers(layers: List<Pair<String, String>>): DeepCliProjectParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepCliProjectParseError>()
        val warnings = mutableListOf<String>()
        val provenance = mutableMapOf<String, String>()
        for ((label, text) in layers) {
            val parsed = parse(text, label)
            values.putAll(parsed.values)
            provenance.putAll(parsed.provenance)
            errors += parsed.errors.map { it.copy(message = label + ": " + it.message) }
            warnings += parsed.warnings.map { label + ": " + it }
        }
        return DeepCliProjectParseResult(values, errors, warnings, provenance)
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
    ): List<DeepCliProjectDiffEntry> {
        val changes = mutableListOf<DeepCliProjectDiffEntry>()
        val orderedKeys =
            keys.map { it.name } +
                (before.keys + after.keys).filter { keySpec(it) == null }.distinct().sorted()
        for (key in orderedKeys) {
            val oldValue = before[key]
            val newValue = after[key]
            if (oldValue != newValue) changes += DeepCliProjectDiffEntry(key, oldValue, newValue)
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
        result: DeepCliProjectParseResult,
        key: String,
    ): String = effective(result)[key] ?: keySpec(key)?.defaultValue ?: ""

    /** Int value of a key, falling back to its default when unparsable. */
    public fun intOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Int =
        stringOf(result, key).toIntOrNull()
            ?: keySpec(key)?.defaultValue?.toIntOrNull() ?: 0

    /** Long value of a key, falling back to its default when unparsable. */
    public fun longOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Long =
        stringOf(result, key).toLongOrNull()
            ?: keySpec(key)?.defaultValue?.toLongOrNull() ?: 0L

    /** Double value of a key, falling back to its default when unparsable. */
    public fun doubleOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Double =
        stringOf(result, key).toDoubleOrNull()
            ?: keySpec(key)?.defaultValue?.toDoubleOrNull() ?: 0.0

    /** Boolean value of a key using the accepted boolean spellings. */
    public fun booleanOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Boolean =
        parseBoolean(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseBoolean(it) } ?: false

    /** List value of a key, split on commas with blanks removed. */
    public fun listOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): List<String> = stringOf(result, key).split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** Duration value of a key in milliseconds. */
    public fun durationMsOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Long =
        parseDurationMs(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseDurationMs(it) } ?: 0L

    /** Size value of a key in bytes. */
    public fun sizeBytesOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Long =
        parseSizeBytes(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseSizeBytes(it) } ?: 0L

    /** Percent value of a key between 0 and 100. */
    public fun percentOf(
        result: DeepCliProjectParseResult,
        key: String,
    ): Double =
        parsePercent(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parsePercent(it) } ?: 0.0

    /** Enum value of a key in its canonical choice spelling. */
    public fun enumOf(
        result: DeepCliProjectParseResult,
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
            if (spec.kind == DeepCliProjectValueKind.ENUM && spec.choices.isEmpty()) {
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
        spec: DeepCliProjectKeySpec,
        value: String,
    ): String? {
        val numeric: Double? =
            when (spec.kind) {
                DeepCliProjectValueKind.STRING -> {
                    null
                }

                DeepCliProjectValueKind.STRING_LIST -> {
                    null
                }

                DeepCliProjectValueKind.BOOLEAN -> {
                    if (parseBoolean(value) == null) return "Not a boolean: " + value
                    null
                }

                DeepCliProjectValueKind.ENUM -> {
                    if (spec.choices.none { it.equals(value, ignoreCase = true) }) {
                        return "Expected one of " + spec.choices.joinToString(", ") + ": " + value
                    }
                    null
                }

                DeepCliProjectValueKind.INT -> {
                    value.toIntOrNull()?.toDouble()
                        ?: return "Not an integer: " + value
                }

                DeepCliProjectValueKind.LONG -> {
                    value.toLongOrNull()?.toDouble()
                        ?: return "Not a long integer: " + value
                }

                DeepCliProjectValueKind.DOUBLE -> {
                    value.toDoubleOrNull()
                        ?: return "Not a number: " + value
                }

                DeepCliProjectValueKind.DURATION -> {
                    parseDurationMs(value)?.toDouble()
                        ?: return "Not a duration such as 250ms or 5s: " + value
                }

                DeepCliProjectValueKind.SIZE -> {
                    parseSizeBytes(value)?.toDouble()
                        ?: return "Not a size such as 10KB or 4MB: " + value
                }

                DeepCliProjectValueKind.PERCENT -> {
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
        if (spec.kind == DeepCliProjectValueKind.PERCENT) {
            val percent = parsePercent(value) ?: 0.0
            if (percent < 0.0 || percent > 100.0) return "Percent out of range: " + value
        }
        return null
    }

    private fun canonical(
        spec: DeepCliProjectKeySpec,
        value: String,
    ): String =
        when (spec.kind) {
            DeepCliProjectValueKind.BOOLEAN -> {
                (parseBoolean(value) ?: false).toString()
            }

            DeepCliProjectValueKind.ENUM -> {
                spec.choices.firstOrNull { it.equals(value, ignoreCase = true) } ?: value
            }

            DeepCliProjectValueKind.STRING_LIST -> {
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
