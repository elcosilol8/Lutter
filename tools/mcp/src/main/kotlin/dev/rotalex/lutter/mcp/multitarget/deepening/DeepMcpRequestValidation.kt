package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Request argument validation for deepening MCP tools.
 *
 * Tool arguments arrive as untyped maps from JSON-RPC. One schema per argument validates
 * types, ranges, choices and per tool requirements, returning every issue at once.
 *
 * Kind of value a tool request field accepts.
 */
public enum class DeepMcpRequestFieldKind {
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
public enum class DeepMcpRequestSeverity {
    /** Input must be rejected. */
    ERROR,

    /** Input is accepted but worth flagging. */
    WARNING,
}

/** Declarative description of one tool request field. */
public data class DeepMcpRequestFieldSpec(
    /** Field name as sent by callers. */
    val name: String,
    /** Value kind. */
    val kind: DeepMcpRequestFieldKind,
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
public data class DeepMcpRequestIssue(
    /** Field the issue belongs to. */
    val field: String,
    /** Stable machine readable issue code. */
    val code: String,
    /** Human readable explanation. */
    val message: String,
    /** Issue severity. */
    val severity: DeepMcpRequestSeverity,
) {
    /** Single line rendering of the issue. */
    public fun render(): String = severity.name.lowercase() + " " + field + " [" + code + "]: " + message
}

/**
 * Outcome of validating one tool request input.
 *
 * Values are canonicalized: booleans and enums use their canonical spelling, lists are
 * deduplicated and defaults are applied for absent fields.
 */
public data class DeepMcpRequestValidationResult(
    /** Canonical values including defaults. */
    val values: Map<String, String>,
    /** Every issue found, in field order. */
    val issues: List<DeepMcpRequestIssue>,
) {
    /** True when no error severity issue exists. */
    val isValid: Boolean get() = issues.none { it.severity == DeepMcpRequestSeverity.ERROR }

    /** Error severity issues only. */
    public fun errors(): List<DeepMcpRequestIssue> = issues.filter { it.severity == DeepMcpRequestSeverity.ERROR }

    /** Warning severity issues only. */
    public fun warnings(): List<DeepMcpRequestIssue> = issues.filter { it.severity == DeepMcpRequestSeverity.WARNING }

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
 * Schema validator for tool argument maps.
 */
public object DeepMcpRequestValidator {
    /** Every known field, in declaration order. */
    public val fields: List<DeepMcpRequestFieldSpec> =
        listOf(
            DeepMcpRequestFieldSpec(
                name = "tool",
                kind = DeepMcpRequestFieldKind.IDENTIFIER,
                required = false,
                description = "Tool name being called.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepMcpRequestFieldSpec(
                name = "document",
                kind = DeepMcpRequestFieldKind.STRING,
                required = false,
                description = "Document id or path in the store.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 1,
                maxLength = 256,
                pattern = null,
                defaultValue = "home",
            ),
            DeepMcpRequestFieldSpec(
                name = "target",
                kind = DeepMcpRequestFieldKind.ENUM,
                required = false,
                description = "Generation target slug.",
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
            DeepMcpRequestFieldSpec(
                name = "targets",
                kind = DeepMcpRequestFieldKind.STRING_LIST,
                required = false,
                description = "Generation target slugs.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "flutter, html-css",
            ),
            DeepMcpRequestFieldSpec(
                name = "strict",
                kind = DeepMcpRequestFieldKind.BOOLEAN,
                required = false,
                description = "Treat warnings as failures.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "false",
            ),
            DeepMcpRequestFieldSpec(
                name = "includeContent",
                kind = DeepMcpRequestFieldKind.BOOLEAN,
                required = false,
                description = "Include file contents in results.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "true",
            ),
            DeepMcpRequestFieldSpec(
                name = "limit",
                kind = DeepMcpRequestFieldKind.INT,
                required = false,
                description = "Maximum items to return.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 500.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "50",
            ),
            DeepMcpRequestFieldSpec(
                name = "cursor",
                kind = DeepMcpRequestFieldKind.STRING,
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
            DeepMcpRequestFieldSpec(
                name = "code",
                kind = DeepMcpRequestFieldKind.STRING,
                required = false,
                description = "Diagnostic code.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 16,
                pattern = "^MT-D[0-9]{3}\$",
                defaultValue = "MT-D201",
            ),
            DeepMcpRequestFieldSpec(
                name = "format",
                kind = DeepMcpRequestFieldKind.ENUM,
                required = false,
                description = "Result format.",
                choices = listOf("text", "json", "markdown"),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "text",
            ),
            DeepMcpRequestFieldSpec(
                name = "category",
                kind = DeepMcpRequestFieldKind.IDENTIFIER,
                required = false,
                description = "Catalog category filter.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepMcpRequestFieldSpec(
                name = "query",
                kind = DeepMcpRequestFieldKind.STRING,
                required = false,
                description = "Search query text.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 256,
                pattern = null,
                defaultValue = null,
            ),
            DeepMcpRequestFieldSpec(
                name = "kind",
                kind = DeepMcpRequestFieldKind.IDENTIFIER,
                required = false,
                description = "Node kind filter.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepMcpRequestFieldSpec(
                name = "screen",
                kind = DeepMcpRequestFieldKind.IDENTIFIER,
                required = false,
                description = "Screen identifier filter.",
                choices = emptyList(),
                minValue = null,
                maxValue = null,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = null,
            ),
            DeepMcpRequestFieldSpec(
                name = "maxTokens",
                kind = DeepMcpRequestFieldKind.INT,
                required = false,
                description = "Response token budget.",
                choices = emptyList(),
                minValue = 100.0,
                maxValue = 50000.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "6000",
            ),
            DeepMcpRequestFieldSpec(
                name = "pageSize",
                kind = DeepMcpRequestFieldKind.INT,
                required = false,
                description = "List page size.",
                choices = emptyList(),
                minValue = 1.0,
                maxValue = 200.0,
                minLength = 0,
                maxLength = 0,
                pattern = null,
                defaultValue = "25",
            ),
        )

    /** Extra required fields per tool, beyond global requirements. */
    public val requiredByGroup: Map<String, List<String>> =
        mapOf(
            "generate_code" to listOf("document", "target"),
            "read_document" to listOf("document"),
            "list_documents" to emptyList(),
            "validate_document" to listOf("document"),
            "search_nodes" to listOf("document"),
            "describe_target" to listOf("target"),
            "explain_diagnostic" to listOf("code"),
            "export_bundle" to listOf("document", "targets"),
            "compare_targets" to listOf("document"),
        )

    /** Field specification by name, or null when unknown. */
    public fun fieldSpec(name: String): DeepMcpRequestFieldSpec? = fields.firstOrNull { it.name == name }

    /** Known tool names, sorted. */
    public fun knownGroups(): List<String> = requiredByGroup.keys.sorted()

    /** Fields required for one tool, global requirements included. */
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
    ): DeepMcpRequestValidationResult {
        val issues = mutableListOf<DeepMcpRequestIssue>()
        val values = linkedMapOf<String, String>()
        for (name in unknownFields(input)) {
            issues +=
                DeepMcpRequestIssue(
                    field = name,
                    code = "unknown-field",
                    message = "Unknown field: " + name,
                    severity = if (strictUnknown) DeepMcpRequestSeverity.ERROR else DeepMcpRequestSeverity.WARNING,
                )
        }
        if (group != null && group !in requiredByGroup) {
            issues +=
                DeepMcpRequestIssue(
                    field = "tool",
                    code = "unknown-tool",
                    message = "Unknown tool: " + group,
                    severity = DeepMcpRequestSeverity.ERROR,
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
                        DeepMcpRequestIssue(
                            field = spec.name,
                            code = "missing-required",
                            message = "Missing required field: " + spec.name,
                            severity = DeepMcpRequestSeverity.ERROR,
                        )
                }
                continue
            }
            val fieldIssues = validateField(spec, raw)
            issues += fieldIssues
            if (fieldIssues.none { it.severity == DeepMcpRequestSeverity.ERROR }) {
                values[spec.name] = canonical(spec, raw)
            }
        }
        if (group != null) {
            for (name in requiredByGroup[group] ?: emptyList()) {
                if (input[name].isNullOrBlank() && name !in values) {
                    if (issues.none { it.field == name && it.code == "missing-required" }) {
                        issues +=
                            DeepMcpRequestIssue(
                                field = name,
                                code = "missing-required",
                                message =
                                    "Field " + name + " is required for " +
                                        "tool" + " " + group,
                                severity = DeepMcpRequestSeverity.ERROR,
                            )
                    }
                }
            }
        }
        return DeepMcpRequestValidationResult(values, issues)
    }

    /** Issues for a single field value; empty when the value is acceptable. */
    public fun validateField(
        spec: DeepMcpRequestFieldSpec,
        rawValue: String,
    ): List<DeepMcpRequestIssue> {
        val value = rawValue.trim()
        val issues = mutableListOf<DeepMcpRequestIssue>()

        fun error(
            code: String,
            message: String,
        ) {
            issues += DeepMcpRequestIssue(spec.name, code, message, DeepMcpRequestSeverity.ERROR)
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
            DeepMcpRequestFieldKind.STRING -> {
                Unit
            }

            DeepMcpRequestFieldKind.INT -> {
                val parsed = parseInt(value)
                if (parsed == null) {
                    error("not-an-integer", "Not an integer: " + value)
                } else {
                    checkRange(spec, parsed.toDouble())?.let { error("out-of-range", it) }
                }
            }

            DeepMcpRequestFieldKind.DOUBLE -> {
                val parsed = value.toDoubleOrNull()
                if (parsed == null) {
                    error("not-a-number", "Not a number: " + value)
                } else {
                    checkRange(spec, parsed)?.let { error("out-of-range", it) }
                }
            }

            DeepMcpRequestFieldKind.BOOLEAN -> {
                if (parseBoolean(value) == null) {
                    error("not-a-boolean", "Not a boolean: " + value)
                }
            }

            DeepMcpRequestFieldKind.ENUM -> {
                if (spec.choices.none { it.equals(value, ignoreCase = true) }) {
                    error(
                        "bad-choice",
                        "Expected one of " + spec.choices.joinToString(", ") + ": " + value,
                    )
                }
            }

            DeepMcpRequestFieldKind.STRING_LIST -> {
                val items = value.split(',').map { it.trim() }
                if (items.any { it.isEmpty() }) {
                    error("empty-list-item", "List contains an empty item")
                }
                if (items.size != items.distinct().size) {
                    issues +=
                        DeepMcpRequestIssue(
                            spec.name,
                            "duplicate-list-item",
                            "List contains duplicates; they will be removed",
                            DeepMcpRequestSeverity.WARNING,
                        )
                }
            }

            DeepMcpRequestFieldKind.IDENTIFIER -> {
                if (!Regex("^[a-z][a-z0-9_-]*$").matches(value)) {
                    error("bad-identifier", "Not a lowercase identifier: " + value)
                }
            }

            DeepMcpRequestFieldKind.PATH -> {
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
        spec: DeepMcpRequestFieldSpec,
        rawValue: String,
    ): String {
        val value = rawValue.trim()
        return when (spec.kind) {
            DeepMcpRequestFieldKind.BOOLEAN -> {
                (parseBoolean(value) ?: false).toString()
            }

            DeepMcpRequestFieldKind.ENUM -> {
                spec.choices.firstOrNull { it.equals(value, ignoreCase = true) } ?: value
            }

            DeepMcpRequestFieldKind.INT -> {
                (parseInt(value) ?: 0).toString()
            }

            DeepMcpRequestFieldKind.STRING_LIST -> {
                value
                    .split(',')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .joinToString(", ")
            }

            DeepMcpRequestFieldKind.PATH -> {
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
                    spec.kind == DeepMcpRequestFieldKind.INT -> "1"
                    spec.kind == DeepMcpRequestFieldKind.DOUBLE -> "1.5"
                    spec.kind == DeepMcpRequestFieldKind.BOOLEAN -> "true"
                    spec.kind == DeepMcpRequestFieldKind.IDENTIFIER -> "example-id"
                    spec.kind == DeepMcpRequestFieldKind.PATH -> "docs/example.json"
                    spec.kind == DeepMcpRequestFieldKind.STRING_LIST -> "alpha, beta"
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
            if (spec.kind == DeepMcpRequestFieldKind.ENUM && spec.choices.isEmpty()) {
                problems += "Enum field without choices: " + spec.name
            }
            if (spec.minValue != null && spec.maxValue != null &&
                spec.minValue > spec.maxValue
            ) {
                problems += "Inverted range: " + spec.name
            }
            val fallback = spec.defaultValue
            if (fallback != null &&
                validateField(spec, fallback)
                    .any { it.severity == DeepMcpRequestSeverity.ERROR }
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
        spec: DeepMcpRequestFieldSpec,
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
