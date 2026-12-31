package dev.rotalex.lutter.cli.multitarget.deepening

/**
 * Typed argument validation for deepening CLI commands.
 *
 * Options arrive as text from the shell, config files and environment variables. One
 * schema validates and canonicalizes them per command so every entry point agrees.
 *
 * Kind of value a command argument field accepts.
 */
public enum class DeepCliArgFieldKind {
    /** Free text with optional length and pattern limits. */
    STRING,

    /** Whole number, optionally written with a trailing .0. */
    INT,

    /** Decimal number. */
    DOUBLE,

    /** Boolean accepting true, false, yes, no, on, off, 1 and 0. */
    BOOLEAN,

    /** One of a fixed set of choices, matched ignoring case. */
    ENUM,

    /** Comma separated list, deduplicated in order. */
    STRING_LIST,

    /** Lowercase identifier with digits, dashes and underscores. */
    IDENTIFIER,

    /** Relative path without parent traversal segments. */
    PATH,
}

/** Severity of a validation issue. */
public enum class DeepCliArgSeverity {
    /** Input must be rejected. */
    ERROR,

    /** Input is accepted but worth flagging. */
    WARNING,
}

/** Declarative description of one command argument field. */
public data class DeepCliArgFieldSpec(
    /** Field name as sent by callers. */
    val name: String,
    /** Value kind. */
    val kind: DeepCliArgFieldKind,
    /** True when every input must provide it. */
    val required: Boolean,
    /** What the field means. */
    val description: String,
    /** Allowed values for enum fields. */
    val choices: List<String>,
    /** Smallest allowed numeric value. */
    val minValue: Double?,
    /** Largest allowed numeric value. */
    val maxValue: Double?,
    /** Smallest allowed text length. */
    val minLength: Int,
    /** Largest allowed text length; 0 means unbounded. */
    val maxLength: Int,
    /** Optional regular expression the value must match. */
    val pattern: String?,
    /** Value applied when the field is absent. */
    val defaultValue: String?,
)

/** One validation issue tied to a field. */
public data class DeepCliArgIssue(
    /** Field the issue belongs to. */
    val field: String,
    /** Stable machine readable issue code. */
    val code: String,
    /** Human readable explanation. */
    val message: String,
    /** Issue severity. */
    val severity: DeepCliArgSeverity,
) {
    /** Single line rendering of the issue. */
    public fun render(): String = severity.name.lowercase() + " " + field + " [" + code + "]: " + message
}

/**
 * Outcome of validating one command argument input.
 *
 * Values are canonicalized: booleans and enums use their canonical spelling, lists are
 * deduplicated and defaults are applied for absent fields.
 */
public data class DeepCliArgValidationResult(
    /** Canonical values including defaults. */
    val values: Map<String, String>,
    /** Every issue found, in field order. */
    val issues: List<DeepCliArgIssue>,
) {
    /** True when no error severity issue exists. */
    val isValid: Boolean get() = issues.none { it.severity == DeepCliArgSeverity.ERROR }

    /** Error severity issues only. */
    public fun errors(): List<DeepCliArgIssue> = issues.filter { it.severity == DeepCliArgSeverity.ERROR }

    /** Warning severity issues only. */
    public fun warnings(): List<DeepCliArgIssue> = issues.filter { it.severity == DeepCliArgSeverity.WARNING }

    /** Canonical value for a field, or null when absent. */
    public fun value(field: String): String? = values[field]

    /** Int value for a field, or null when absent or unparsable. */
    public fun intValue(field: String): Int? = values[field]?.toIntOrNull()

    /** Boolean value for a field, or null when absent. */
    public fun booleanValue(field: String): Boolean? = values[field]?.let { it == "true" }

    /** List value for a field, split on commas. */
    public fun listValue(field: String): List<String> =
        values[field]
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() } ?: emptyList()
}

/**
 * Schema validator for command option maps.
 */
public object DeepCliArgValidator {
    /** Every known field, in declaration order. */
    public val fields: List<DeepCliArgFieldSpec> =
        listOf(
            DeepCliArgFieldSpec(
                name = "document",
                kind = DeepCliArgFieldKind.PATH,
                required = false,
                description = "Document path to operate on.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "documents/home.json",
            ),
            DeepCliArgFieldSpec(
                name = "baseline",
                kind = DeepCliArgFieldKind.PATH,
                required = false,
                description = "Baseline document path for diffs.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "documents/baseline.json",
            ),
            DeepCliArgFieldSpec(
                name = "target",
                kind = DeepCliArgFieldKind.ENUM,
                required = false,
                description = "Single generation target.",
                choices =
                    listOf(
                        "compose-mp",
                        "flutter",
                        "react-native",
                        "react-web",
                        "html-css",
                        "swiftui",
                        "android-xml",
                    ),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepCliArgFieldSpec(
                name = "targets",
                kind = DeepCliArgFieldKind.STRING_LIST,
                required = false,
                description = "Generation targets list.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "flutter, html-css",
            ),
            DeepCliArgFieldSpec(
                name = "output",
                kind = DeepCliArgFieldKind.PATH,
                required = false,
                description = "Output directory or file.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "build/generated",
            ),
            DeepCliArgFieldSpec(
                name = "format",
                kind = DeepCliArgFieldKind.ENUM,
                required = false,
                description = "Output format.",
                choices = listOf("text", "json", "sarif", "junit"),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "text",
            ),
            DeepCliArgFieldSpec(
                name = "strict",
                kind = DeepCliArgFieldKind.BOOLEAN,
                required = false,
                description = "Treat warnings as errors.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "false",
            ),
            DeepCliArgFieldSpec(
                name = "parallel",
                kind = DeepCliArgFieldKind.INT,
                required = false,
                description = "Parallel workers.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 32.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "4",
            ),
            DeepCliArgFieldSpec(
                name = "timeoutSeconds",
                kind = DeepCliArgFieldKind.INT,
                required = false,
                description = "Operation timeout in seconds.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 3600.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "60",
            ),
            DeepCliArgFieldSpec(
                name = "limit",
                kind = DeepCliArgFieldKind.INT,
                required = false,
                description = "Maximum items to print.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 10000.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "100",
            ),
            DeepCliArgFieldSpec(
                name = "cursor",
                kind = DeepCliArgFieldKind.STRING,
                required = false,
                description = "Pagination cursor.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 128,
                pattern = "^[A-Za-z0-9._-]+\$",
                defaultValue = null,
            ),
            DeepCliArgFieldSpec(
                name = "name",
                kind = DeepCliArgFieldKind.IDENTIFIER,
                required = false,
                description = "Project or screen identifier.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepCliArgFieldSpec(
                name = "level",
                kind = DeepCliArgFieldKind.ENUM,
                required = false,
                description = "Lowest diagnostic level shown.",
                choices = listOf("error", "warning", "info"),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "warning",
            ),
            DeepCliArgFieldSpec(
                name = "includeContent",
                kind = DeepCliArgFieldKind.BOOLEAN,
                required = false,
                description = "Include file contents in output.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "true",
            ),
            DeepCliArgFieldSpec(
                name = "watch",
                kind = DeepCliArgFieldKind.BOOLEAN,
                required = false,
                description = "Keep running and regenerate on changes.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "false",
            ),
            DeepCliArgFieldSpec(
                name = "debounceMs",
                kind = DeepCliArgFieldKind.INT,
                required = false,
                description = "Watch debounce in milliseconds.",
                choices = emptyList(),
                minValue = 0.0,
                maxValue = 10000.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "250",
            ),
            DeepCliArgFieldSpec(
                name = "screen",
                kind = DeepCliArgFieldKind.IDENTIFIER,
                required = false,
                description = "Single screen identifier.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepCliArgFieldSpec(
                name = "shell",
                kind = DeepCliArgFieldKind.ENUM,
                required = false,
                description = "Shell for completion output.",
                choices = listOf("bash", "zsh", "fish", "powershell"),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "bash",
            ),
        )

    /** Extra required fields per command, beyond global requirements. */
    public val requiredByGroup: Map<String, List<String>> =
        mapOf(
            "generate" to listOf("document", "target"),
            "export" to listOf("document", "targets", "output"),
            "validate" to listOf("document"),
            "watch" to listOf("document"),
            "doctor" to emptyList(),
            "diff" to listOf("document", "baseline"),
        )

    /** Field specification by name, or null when unknown. */
    public fun fieldSpec(name: String): DeepCliArgFieldSpec? = fields.firstOrNull { it.name == name }

    /** Known command names, sorted. */
    public fun knownGroups(): List<String> = requiredByGroup.keys.sorted()

    /** Fields required for one command, global requirements included. */
    public fun requiredFieldsFor(group: String): List<String> {
        val global = fields.filter { it.required }.map { it.name }
        val extra = requiredByGroup[group] ?: emptyList()
        return (global + extra).distinct()
    }

    /** Required fields missing from the input, in declaration order. */
    public fun missingRequired(
        input: Map<String, String>,
        group: String? = null,
    ): List<String> {
        val required =
            if (group == null) {
                fields.filter { it.required }.map { it.name }
            } else {
                requiredFieldsFor(group)
            }
        return required.filter { input[it].isNullOrBlank() }
    }

    /** Input keys that are not known fields, sorted. */
    public fun unknownFields(input: Map<String, String>): List<String> =
        input.keys.filter { fieldSpec(it) == null }.sorted()

    /**
     * Validates and canonicalizes one input map.
     *
     * Every problem is collected instead of failing on the first one, so
     * callers can fix all issues in one round trip. Unknown fields are
     * errors in strict mode and warnings otherwise. Defaults are applied
     * for absent fields before required checks for group fields run.
     */
    public fun validate(
        input: Map<String, String>,
        group: String? = null,
        strictUnknown: Boolean = true,
    ): DeepCliArgValidationResult {
        val issues = mutableListOf<DeepCliArgIssue>()
        val values = linkedMapOf<String, String>()
        for (name in unknownFields(input)) {
            issues +=
                DeepCliArgIssue(
                    field = name,
                    code = "unknown-field",
                    message = "Unknown field: " + name,
                    severity = if (strictUnknown) DeepCliArgSeverity.ERROR else DeepCliArgSeverity.WARNING,
                )
        }
        if (group != null && group !in requiredByGroup) {
            issues +=
                DeepCliArgIssue(
                    field = "command",
                    code = "unknown-command",
                    message = "Unknown command: " + group,
                    severity = DeepCliArgSeverity.ERROR,
                )
        }
        for (spec in fields) {
            val raw = input[spec.name]?.trim()
            if (raw.isNullOrEmpty()) {
                val fallback = spec.defaultValue
                if (fallback != null) {
                    values[spec.name] = canonical(spec, fallback)
                } else if (spec.required) {
                    issues +=
                        DeepCliArgIssue(
                            field = spec.name,
                            code = "missing-required",
                            message = "Missing required field: " + spec.name,
                            severity = DeepCliArgSeverity.ERROR,
                        )
                }
                continue
            }
            val fieldIssues = validateField(spec, raw)
            issues += fieldIssues
            if (fieldIssues.none { it.severity == DeepCliArgSeverity.ERROR }) {
                values[spec.name] = canonical(spec, raw)
            }
        }
        if (group != null) {
            for (name in requiredByGroup[group] ?: emptyList()) {
                if (input[name].isNullOrBlank() && name !in values) {
                    if (issues.none { it.field == name && it.code == "missing-required" }) {
                        issues +=
                            DeepCliArgIssue(
                                field = name,
                                code = "missing-required",
                                message =
                                    "Field " + name + " is required for " +
                                        "command" + " " + group,
                                severity = DeepCliArgSeverity.ERROR,
                            )
                    }
                }
            }
        }
        return DeepCliArgValidationResult(values, issues)
    }

    /** Issues for a single field value; empty when the value is acceptable. */
    public fun validateField(
        spec: DeepCliArgFieldSpec,
        rawValue: String,
    ): List<DeepCliArgIssue> {
        val value = rawValue.trim()
        val issues = mutableListOf<DeepCliArgIssue>()

        fun error(
            code: String,
            message: String,
        ) {
            issues += DeepCliArgIssue(spec.name, code, message, DeepCliArgSeverity.ERROR)
        }
        if (value.length < spec.minLength) {
            error("too-short", "Shorter than " + spec.minLength + " characters")
        }
        if (spec.maxLength > 0 && value.length > spec.maxLength) {
            error("too-long", "Longer than " + spec.maxLength + " characters")
        }
        val pattern = spec.pattern
        if (pattern != null && !Regex(pattern).matches(value)) {
            error("pattern-mismatch", "Does not match pattern " + pattern)
        }
        when (spec.kind) {
            DeepCliArgFieldKind.STRING -> {
                Unit
            }

            DeepCliArgFieldKind.INT -> {
                val parsed = parseInt(value)
                if (parsed == null) {
                    error("not-an-integer", "Not an integer: " + value)
                } else {
                    checkRange(spec, parsed.toDouble())?.let { error("out-of-range", it) }
                }
            }

            DeepCliArgFieldKind.DOUBLE -> {
                val parsed = value.toDoubleOrNull()
                if (parsed == null) {
                    error("not-a-number", "Not a number: " + value)
                } else {
                    checkRange(spec, parsed)?.let { error("out-of-range", it) }
                }
            }

            DeepCliArgFieldKind.BOOLEAN -> {
                if (parseBoolean(value) == null) {
                    error("not-a-boolean", "Not a boolean: " + value)
                }
            }

            DeepCliArgFieldKind.ENUM -> {
                if (spec.choices.none { it.equals(value, ignoreCase = true) }) {
                    error(
                        "bad-choice",
                        "Expected one of " + spec.choices.joinToString(", ") + ": " + value,
                    )
                }
            }

            DeepCliArgFieldKind.STRING_LIST -> {
                val items = value.split(',').map { it.trim() }
                if (items.any { it.isEmpty() }) {
                    error("empty-list-item", "List contains an empty item")
                }
                if (items.size != items.distinct().size) {
                    issues +=
                        DeepCliArgIssue(
                            spec.name,
                            "duplicate-list-item",
                            "List contains duplicates; they will be removed",
                            DeepCliArgSeverity.WARNING,
                        )
                }
            }

            DeepCliArgFieldKind.IDENTIFIER -> {
                if (!Regex("^[a-z][a-z0-9_-]*$").matches(value)) {
                    error("bad-identifier", "Not a lowercase identifier: " + value)
                }
            }

            DeepCliArgFieldKind.PATH -> {
                val segments = value.split('/')
                if (value.startsWith("/") || segments.any { it == ".." }) {
                    error("unsafe-path", "Path must be relative without parent segments: " + value)
                }
                if (value.contains('\\')) {
                    error("unsafe-path", "Path must use forward slashes: " + value)
                }
            }
        }
        return issues
    }

    /** Canonical form of a value that already passed validation. */
    public fun canonical(
        spec: DeepCliArgFieldSpec,
        rawValue: String,
    ): String {
        val value = rawValue.trim()
        return when (spec.kind) {
            DeepCliArgFieldKind.BOOLEAN -> {
                (parseBoolean(value) ?: false).toString()
            }

            DeepCliArgFieldKind.ENUM -> {
                spec.choices.firstOrNull { it.equals(value, ignoreCase = true) } ?: value
            }

            DeepCliArgFieldKind.INT -> {
                (parseInt(value) ?: 0).toString()
            }

            DeepCliArgFieldKind.STRING_LIST -> {
                value
                    .split(',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .joinToString(", ")
            }

            DeepCliArgFieldKind.PATH -> {
                value.removePrefix("./").trimEnd('/')
            }

            else -> {
                value
            }
        }
    }

    /** Example input that validates cleanly, built from defaults and choices. */
    public fun example(): Map<String, String> {
        val values = linkedMapOf<String, String>()
        for (spec in fields) {
            val fallback = spec.defaultValue
            values[spec.name] =
                when {
                    fallback != null -> fallback
                    spec.choices.isNotEmpty() -> spec.choices.first()
                    spec.kind == DeepCliArgFieldKind.INT -> "1"
                    spec.kind == DeepCliArgFieldKind.DOUBLE -> "1.5"
                    spec.kind == DeepCliArgFieldKind.BOOLEAN -> "true"
                    spec.kind == DeepCliArgFieldKind.IDENTIFIER -> "example-id"
                    spec.kind == DeepCliArgFieldKind.PATH -> "docs/example.json"
                    spec.kind == DeepCliArgFieldKind.STRING_LIST -> "alpha, beta"
                    else -> "example"
                }
        }
        return values
    }

    /** Markdown table describing every field, for documentation surfaces. */
    public fun describe(): String {
        val lines = mutableListOf<String>()
        lines += "| Field | Kind | Required | Default | Description |"
        lines += "| --- | --- | --- | --- | --- |"
        for (spec in fields) {
            lines += "| " + spec.name + " | " + spec.kind.name.lowercase() + " | " +
                (if (spec.required) "yes" else "no") + " | " +
                (spec.defaultValue ?: "-") + " | " + spec.description + " |"
        }
        return lines.joinToString("\n")
    }

    /** Problems in the field declarations themselves. */
    public fun validateDeclarations(): List<String> {
        val problems = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (spec in fields) {
            if (!seen.add(spec.name)) problems += "Duplicate field: " + spec.name
            if (spec.description.isBlank()) {
                problems += "Field without description: " + spec.name
            }
            if (spec.kind == DeepCliArgFieldKind.ENUM && spec.choices.isEmpty()) {
                problems += "Enum field without choices: " + spec.name
            }
            if (spec.minValue != null &&
                spec.maxValue != null &&
                spec.minValue > spec.maxValue
            ) {
                problems += "Inverted range: " + spec.name
            }
            val fallback = spec.defaultValue
            if (fallback != null &&
                validateField(spec, fallback)
                    .any { it.severity == DeepCliArgSeverity.ERROR }
            ) {
                problems += "Default does not validate: " + spec.name
            }
        }
        for ((group, required) in requiredByGroup) {
            for (name in required) {
                if (fieldSpec(name) == null) {
                    problems += "Group " + group + " requires unknown field " + name
                }
            }
        }
        return problems
    }

    private fun checkRange(
        spec: DeepCliArgFieldSpec,
        value: Double,
    ): String? {
        val min = spec.minValue
        val max = spec.maxValue
        if (min != null && value < min) return "Below minimum " + min + ": " + value
        if (max != null && value > max) return "Above maximum " + max + ": " + value
        return null
    }

    private fun parseInt(value: String): Int? {
        value.toIntOrNull()?.let { return it }
        val asDouble = value.toDoubleOrNull() ?: return null
        if (asDouble % 1.0 != 0.0) return null
        if (asDouble < Int.MIN_VALUE.toDouble() || asDouble > Int.MAX_VALUE.toDouble()) {
            return null
        }
        return asDouble.toInt()
    }

    private fun parseBoolean(value: String): Boolean? =
        when (value.trim().lowercase()) {
            "true", "yes", "on", "1" -> true
            "false", "no", "off", "0" -> false
            else -> null
        }
}
