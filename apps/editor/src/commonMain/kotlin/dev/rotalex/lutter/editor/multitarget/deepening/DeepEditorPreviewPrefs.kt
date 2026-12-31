package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Editor preview and panel preference parsing.
 *
 * Preview zoom, device, panel sizes and history limits are typed preferences with layered
 * merging, so workspace, project and session settings compose predictably.
 *
 * Kind of value a editor preference key accepts.
 */
public enum class DeepEditorPrefsValueKind {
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

/** Declarative description of one editor preference key. */
public data class DeepEditorPrefsKeySpec(
    /** Key name, dotted when sections are used. */
    val name: String,
    /** Value kind. */
    val kind: DeepEditorPrefsValueKind,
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
public data class DeepEditorPrefsParseError(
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

/** Result of parsing one editor preference text. */
public data class DeepEditorPrefsParseResult(
    /** Values explicitly present, in text form. */
    val values: Map<String, String>,
    /** Problems that make the result invalid. */
    val errors: List<DeepEditorPrefsParseError>,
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
public data class DeepEditorPrefsDiffEntry(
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
 * Editor preference keys, parser and typed accessors.
 */
public object DeepEditorPrefsConfig {
    /** Delimiter between key and value. */
    public const val DELIMITER: String = "="

    /** Comment marker; lines starting with it are ignored. */
    public const val COMMENT: String = "#"

    /** True when bracketed section headers are supported. */
    public const val SUPPORTS_SECTIONS: Boolean = true

    /** Environment variable prefix for overrides. */
    public const val ENV_PREFIX: String = "LUTTER_EDITOR_"

    /** Every known key, in declaration order. */
    public val keys: List<DeepEditorPrefsKeySpec> =
        listOf(
            DeepEditorPrefsKeySpec(
                name = "preview.zoom",
                kind = DeepEditorPrefsValueKind.PERCENT,
                defaultValue = "100",
                description = "Preview zoom percent.",
                choices = emptyList(),
                minValue = 10.0,
                maxValue = 400.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.showGrid",
                kind = DeepEditorPrefsValueKind.BOOLEAN,
                defaultValue = "false",
                description = "Show the alignment grid.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.gridSize",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "8",
                description = "Alignment grid size in pixels.",
                choices = emptyList(),
                minValue = 2.0,
                maxValue = 64.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.device",
                kind = DeepEditorPrefsValueKind.STRING,
                defaultValue = "phone-standard",
                description = "Preview device identifier.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.orientation",
                kind = DeepEditorPrefsValueKind.ENUM,
                defaultValue = "portrait",
                description = "Preview device orientation.",
                choices = listOf("portrait", "landscape"),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.refreshDelay",
                kind = DeepEditorPrefsValueKind.DURATION,
                defaultValue = "120ms",
                description = "Delay before preview re-render.",
                choices = emptyList(),
                minValue = 0.0,
                maxValue = 5000.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "preview.showLossBadges",
                kind = DeepEditorPrefsValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Show fidelity loss badges.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "panels.leftWidth",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "280",
                description = "Left panel width in pixels.",
                choices = emptyList(),
                minValue = 160.0,
                maxValue = 640.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "panels.rightWidth",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "320",
                description = "Right panel width in pixels.",
                choices = emptyList(),
                minValue = 160.0,
                maxValue = 720.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "panels.bottomHeight",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "200",
                description = "Bottom panel height in pixels.",
                choices = emptyList(),
                minValue = 80.0,
                maxValue = 600.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "history.maxEntries",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "500",
                description = "Maximum history entries retained.",
                choices = emptyList(),
                minValue = 50.0,
                maxValue = 5000.0,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "history.autoCompact",
                kind = DeepEditorPrefsValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Compact routine history automatically.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "export.defaultTargets",
                kind = DeepEditorPrefsValueKind.STRING_LIST,
                defaultValue = "flutter, html-css",
                description = "Default export targets.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "export.openAfter",
                kind = DeepEditorPrefsValueKind.BOOLEAN,
                defaultValue = "false",
                description = "Open export folder after export.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "switcher.showBadges",
                kind = DeepEditorPrefsValueKind.BOOLEAN,
                defaultValue = "true",
                description = "Show badges in the target switcher.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                secret = false,
            ),
            DeepEditorPrefsKeySpec(
                name = "switcher.recentLimit",
                kind = DeepEditorPrefsValueKind.INT,
                defaultValue = "4",
                description = "Recent targets shown in the switcher.",
                choices = emptyList(),
                minValue = 0.0,
                maxValue = 12.0,
                secret = false,
            ),
        )

    /** Key specification by name, or null when unknown. */
    public fun keySpec(name: String): DeepEditorPrefsKeySpec? = keys.firstOrNull { it.name == name }

    /** Default value of every key. */
    public fun defaults(): Map<String, String> = keys.associate { it.name to it.defaultValue }

    /** Effective values: defaults overlaid with explicitly present values. */
    public fun effective(result: DeepEditorPrefsParseResult): Map<String, String> = defaults() + result.values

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
    ): DeepEditorPrefsParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepEditorPrefsParseError>()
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
                    errors += DeepEditorPrefsParseError(lineNumber, null, "Empty section header")
                }
                continue
            }
            val delimiterAt = raw.indexOf(DELIMITER)
            if (delimiterAt < 0) {
                errors += DeepEditorPrefsParseError(lineNumber, null, "Missing delimiter " + DELIMITER)
                continue
            }
            val rawKey = raw.substring(0, delimiterAt).trim()
            var rawValue = raw.substring(delimiterAt + DELIMITER.length).trim()
            if (rawKey.isEmpty()) {
                errors += DeepEditorPrefsParseError(lineNumber, null, "Empty key")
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
                    errors += DeepEditorPrefsParseError(lineNumber, key, message)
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
                errors += DeepEditorPrefsParseError(lineNumber, key, problem)
                continue
            }
            values[key] = canonical(spec, rawValue)
            provenance[key] = source
        }
        return DeepEditorPrefsParseResult(values, errors, warnings, provenance)
    }

    /** Validates a value map without line information. */
    public fun validateValues(values: Map<String, String>): List<DeepEditorPrefsParseError> {
        val errors = mutableListOf<DeepEditorPrefsParseError>()
        for ((key, value) in values) {
            val spec = keySpec(key)
            if (spec == null) {
                errors += DeepEditorPrefsParseError(0, key, "Unknown key: " + key)
            } else {
                val problem = validateValue(spec, value)
                if (problem != null) errors += DeepEditorPrefsParseError(0, key, problem)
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
    public fun mergeLayers(layers: List<Pair<String, String>>): DeepEditorPrefsParseResult {
        val values = linkedMapOf<String, String>()
        val errors = mutableListOf<DeepEditorPrefsParseError>()
        val warnings = mutableListOf<String>()
        val provenance = mutableMapOf<String, String>()
        for ((label, text) in layers) {
            val parsed = parse(text, label)
            values.putAll(parsed.values)
            provenance.putAll(parsed.provenance)
            errors += parsed.errors.map { it.copy(message = label + ": " + it.message) }
            warnings += parsed.warnings.map { label + ": " + it }
        }
        return DeepEditorPrefsParseResult(values, errors, warnings, provenance)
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
    ): List<DeepEditorPrefsDiffEntry> {
        val changes = mutableListOf<DeepEditorPrefsDiffEntry>()
        val orderedKeys =
            keys.map { it.name } +
                (before.keys + after.keys).filter { keySpec(it) == null }.distinct().sorted()
        for (key in orderedKeys) {
            val oldValue = before[key]
            val newValue = after[key]
            if (oldValue != newValue) changes += DeepEditorPrefsDiffEntry(key, oldValue, newValue)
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
        result: DeepEditorPrefsParseResult,
        key: String,
    ): String = effective(result)[key] ?: keySpec(key)?.defaultValue ?: ""

    /** Int value of a key, falling back to its default when unparsable. */
    public fun intOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Int =
        stringOf(result, key).toIntOrNull()
            ?: keySpec(key)?.defaultValue?.toIntOrNull() ?: 0

    /** Long value of a key, falling back to its default when unparsable. */
    public fun longOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Long =
        stringOf(result, key).toLongOrNull()
            ?: keySpec(key)?.defaultValue?.toLongOrNull() ?: 0L

    /** Double value of a key, falling back to its default when unparsable. */
    public fun doubleOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Double =
        stringOf(result, key).toDoubleOrNull()
            ?: keySpec(key)?.defaultValue?.toDoubleOrNull() ?: 0.0

    /** Boolean value of a key using the accepted boolean spellings. */
    public fun booleanOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Boolean =
        parseBoolean(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseBoolean(it) } ?: false

    /** List value of a key, split on commas with blanks removed. */
    public fun listOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): List<String> = stringOf(result, key).split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** Duration value of a key in milliseconds. */
    public fun durationMsOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Long =
        parseDurationMs(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseDurationMs(it) } ?: 0L

    /** Size value of a key in bytes. */
    public fun sizeBytesOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Long =
        parseSizeBytes(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parseSizeBytes(it) } ?: 0L

    /** Percent value of a key between 0 and 100. */
    public fun percentOf(
        result: DeepEditorPrefsParseResult,
        key: String,
    ): Double =
        parsePercent(stringOf(result, key))
            ?: keySpec(key)?.defaultValue?.let { parsePercent(it) } ?: 0.0

    /** Enum value of a key in its canonical choice spelling. */
    public fun enumOf(
        result: DeepEditorPrefsParseResult,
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
            if (spec.kind == DeepEditorPrefsValueKind.ENUM && spec.choices.isEmpty()) {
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
        spec: DeepEditorPrefsKeySpec,
        value: String,
    ): String? {
        val numeric: Double? =
            when (spec.kind) {
                DeepEditorPrefsValueKind.STRING -> {
                    null
                }

                DeepEditorPrefsValueKind.STRING_LIST -> {
                    null
                }

                DeepEditorPrefsValueKind.BOOLEAN -> {
                    if (parseBoolean(value) == null) return "Not a boolean: " + value
                    null
                }

                DeepEditorPrefsValueKind.ENUM -> {
                    if (spec.choices.none { it.equals(value, ignoreCase = true) }) {
                        return "Expected one of " + spec.choices.joinToString(", ") + ": " + value
                    }
                    null
                }

                DeepEditorPrefsValueKind.INT -> {
                    value.toIntOrNull()?.toDouble()
                        ?: return "Not an integer: " + value
                }

                DeepEditorPrefsValueKind.LONG -> {
                    value.toLongOrNull()?.toDouble()
                        ?: return "Not a long integer: " + value
                }

                DeepEditorPrefsValueKind.DOUBLE -> {
                    value.toDoubleOrNull()
                        ?: return "Not a number: " + value
                }

                DeepEditorPrefsValueKind.DURATION -> {
                    parseDurationMs(value)?.toDouble()
                        ?: return "Not a duration such as 250ms or 5s: " + value
                }

                DeepEditorPrefsValueKind.SIZE -> {
                    parseSizeBytes(value)?.toDouble()
                        ?: return "Not a size such as 10KB or 4MB: " + value
                }

                DeepEditorPrefsValueKind.PERCENT -> {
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
        if (spec.kind == DeepEditorPrefsValueKind.PERCENT) {
            val percent = parsePercent(value) ?: 0.0
            if (percent < 0.0 || percent > 100.0) return "Percent out of range: " + value
        }
        return null
    }

    private fun canonical(
        spec: DeepEditorPrefsKeySpec,
        value: String,
    ): String =
        when (spec.kind) {
            DeepEditorPrefsValueKind.BOOLEAN -> {
                (parseBoolean(value) ?: false).toString()
            }

            DeepEditorPrefsValueKind.ENUM -> {
                spec.choices.firstOrNull { it.equals(value, ignoreCase = true) } ?: value
            }

            DeepEditorPrefsValueKind.STRING_LIST -> {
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
            value.isEmpty() ||
                value != value.trim() ||
                value.contains(DELIMITER) ||
                value.contains(COMMENT) ||
                value.contains(' ')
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
