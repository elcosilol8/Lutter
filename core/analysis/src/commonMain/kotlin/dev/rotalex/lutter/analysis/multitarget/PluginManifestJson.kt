package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Minimal JSON value model for manifest parsing without dependencies.
 */
public sealed interface JsonValue {
    /**
     * JSON object preserving insertion order.
     */
    public data class Obj(
        val entries: Map<String, JsonValue>,
    ) : JsonValue

    /**
     * JSON array.
     */
    public data class Arr(
        val items: List<JsonValue>,
    ) : JsonValue

    /**
     * JSON string.
     */
    public data class Str(
        val value: String,
    ) : JsonValue

    /**
     * JSON number.
     */
    public data class Num(
        val value: Double,
    ) : JsonValue

    /**
     * JSON boolean.
     */
    public data class Bool(
        val value: Boolean,
    ) : JsonValue

    /**
     * JSON null.
     */
    public data object Null : JsonValue

    /**
     * String view, empty for other kinds.
     */
    public fun asString(): String = (this as? Str)?.value ?: ""

    /**
     * Array view, empty for other kinds.
     */
    public fun asArray(): List<JsonValue> = (this as? Arr)?.items ?: emptyList()

    /**
     * Object view, empty for other kinds.
     */
    public fun asObject(): Map<String, JsonValue> = (this as? Obj)?.entries ?: emptyMap()
}

/**
 * Outcome of parsing JSON text.
 */
public data class JsonParseResult(
    val value: JsonValue? = null,
    val error: String = "",
    val errorPosition: Int = -1,
) {
    /**
     * Returns true when parsing succeeded.
     */
    public fun isOk(): Boolean = value != null
}

/**
 * Recursive descent JSON parser with position reporting.
 */
public class JsonParser(
    private val source: String,
) {
    private var position: Int = 0

    private class JsonFailure(
        message: String,
        val at: Int,
    ) : Exception(message)

    /**
     * Parses the whole document.
     */
    public fun parse(): JsonParseResult =
        try {
            val value = parseValue()
            skipSpaces()
            if (position < source.length) {
                JsonParseResult(error = "trailing input", errorPosition = position)
            } else {
                JsonParseResult(value = value)
            }
        } catch (failure: JsonFailure) {
            JsonParseResult(error = failure.message ?: "parse error", errorPosition = failure.at)
        }

    private fun fail(message: String): Nothing = throw JsonFailure(message, position)

    private fun skipSpaces() {
        while (position < source.length && source[position].isWhitespace()) position++
    }

    private fun peek(): Char? {
        skipSpaces()
        return source.getOrNull(position)
    }

    private fun expect(char: Char) {
        skipSpaces()
        if (source.getOrNull(position) != char) fail("expected " + char)
        position++
    }

    private fun parseValue(): JsonValue =
        when (val current = peek() ?: fail("unexpected end")) {
            '{' -> {
                parseObject()
            }

            '[' -> {
                parseArray()
            }

            '"' -> {
                JsonValue.Str(parseString())
            }

            't' -> {
                expectWord("true")
                JsonValue.Bool(true)
            }

            'f' -> {
                expectWord("false")
                JsonValue.Bool(false)
            }

            'n' -> {
                expectWord("null")
                JsonValue.Null
            }

            else -> {
                if (current == '-' || current.isDigit()) parseNumber() else fail("unexpected character " + current)
            }
        }

    private fun expectWord(word: String) {
        if (!source.startsWith(word, position)) fail("expected " + word)
        position += word.length
    }

    private fun parseObject(): JsonValue {
        expect('{')
        val entries = LinkedHashMap<String, JsonValue>()
        if (peek() == '}') {
            position++
            return JsonValue.Obj(entries)
        }
        while (true) {
            if (peek() != '"') fail("expected object key")
            val key = parseString()
            expect(':')
            entries[key] = parseValue()
            when (peek()) {
                ',' -> {
                    position++
                }

                '}' -> {
                    position++
                    return JsonValue.Obj(entries)
                }

                else -> {
                    fail("expected comma or closing brace")
                }
            }
        }
    }

    private fun parseArray(): JsonValue {
        expect('[')
        val items = mutableListOf<JsonValue>()
        if (peek() == ']') {
            position++
            return JsonValue.Arr(items)
        }
        while (true) {
            items += parseValue()
            when (peek()) {
                ',' -> {
                    position++
                }

                ']' -> {
                    position++
                    return JsonValue.Arr(items)
                }

                else -> {
                    fail("expected comma or closing bracket")
                }
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val builder = StringBuilder()
        while (position < source.length) {
            val current = source[position]
            position++
            when (current) {
                '"' -> {
                    return builder.toString()
                }

                '\\' -> {
                    if (position >= source.length) fail("unterminated escape")
                    val escaped = source[position]
                    position++
                    when (escaped) {
                        '"' -> {
                            builder.append('"')
                        }

                        '\\' -> {
                            builder.append('\\')
                        }

                        '/' -> {
                            builder.append('/')
                        }

                        'b' -> {
                            builder.append('\b')
                        }

                        'f' -> {
                            builder.append('\u000C')
                        }

                        'n' -> {
                            builder.append('\n')
                        }

                        'r' -> {
                            builder.append('\r')
                        }

                        't' -> {
                            builder.append('\t')
                        }

                        'u' -> {
                            if (position + 4 > source.length) fail("truncated unicode escape")
                            val hex = source.substring(position, position + 4)
                            val code = hex.toIntOrNull(16) ?: fail("invalid unicode escape")
                            builder.append(code.toChar())
                            position += 4
                        }

                        else -> {
                            fail("invalid escape")
                        }
                    }
                }

                else -> {
                    builder.append(current)
                }
            }
        }
        fail("unterminated string")
    }

    private fun parseNumber(): JsonValue {
        val start = position
        if (source.getOrNull(position) == '-') position++
        while (position < source.length && source[position].isDigit()) position++
        if (source.getOrNull(position) == '.') {
            position++
            while (position < source.length && source[position].isDigit()) position++
        }
        val exponent = source.getOrNull(position)
        if (exponent == 'e' || exponent == 'E') {
            position++
            val sign = source.getOrNull(position)
            if (sign == '+' || sign == '-') position++
            while (position < source.length && source[position].isDigit()) position++
        }
        val text = source.substring(start, position)
        return JsonValue.Num(text.toDoubleOrNull() ?: fail("invalid number"))
    }
}

/**
 * Escapes a string for JSON output.
 */
public fun jsonEscape(text: String): String {
    val builder = StringBuilder()
    for (current in text) {
        when (current) {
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

            else -> {
                if (current.code < 0x20) {
                    builder.append("\\u").append(current.code.toString(16).padStart(4, '0'))
                } else {
                    builder.append(current)
                }
            }
        }
    }
    return builder.toString()
}

/**
 * Serializes a JSON value, optionally pretty printed.
 */
public fun JsonValue.toJson(
    pretty: Boolean = false,
    indent: Int = 0,
): String =
    when (this) {
        is JsonValue.Obj -> {
            if (entries.isEmpty()) {
                "{}"
            } else if (pretty) {
                val pad = "  ".repeat(indent + 1)
                val closingPad = "  ".repeat(indent)
                entries.entries.joinToString(",\n", "{\n", "\n" + closingPad + "}") { (key, value) ->
                    pad + "\"" + jsonEscape(key) + "\": " + value.toJson(true, indent + 1)
                }
            } else {
                entries.entries.joinToString(",", "{", "}") { (key, value) ->
                    "\"" + jsonEscape(key) + "\":" + value.toJson()
                }
            }
        }

        is JsonValue.Arr -> {
            if (items.isEmpty()) {
                "[]"
            } else if (pretty) {
                val pad = "  ".repeat(indent + 1)
                val closingPad = "  ".repeat(indent)
                items.joinToString(",\n", "[\n", "\n" + closingPad + "]") { pad + it.toJson(true, indent + 1) }
            } else {
                items.joinToString(",", "[", "]") { it.toJson() }
            }
        }

        is JsonValue.Str -> {
            "\"" + jsonEscape(value) + "\""
        }

        is JsonValue.Num -> {
            MtCanonical.canonicalNumber(value)
        }

        is JsonValue.Bool -> {
            value.toString()
        }

        JsonValue.Null -> {
            "null"
        }
    }

/**
 * Outcome of reading a plugin manifest from JSON.
 */
public data class ManifestParseResult(
    val manifest: PluginManifest? = null,
    val diagnostics: List<PluginDiagnostic> = emptyList(),
) {
    /**
     * Returns true when a manifest was produced without blocking errors.
     */
    public fun isOk(): Boolean = manifest != null && diagnostics.none { it.isBlocking() }
}

/**
 * Parses a plugin manifest from JSON text.
 */
public fun parsePluginManifest(json: String): ManifestParseResult {
    val parsed = JsonParser(json).parse()
    val root =
        parsed.value
            ?: return ManifestParseResult(
                diagnostics =
                    listOf(
                        PluginDiagnostic(
                            "PLUGIN_MANIFEST_JSON",
                            ProtoSeverity.ERROR,
                            "Manifest JSON does not parse at " + parsed.errorPosition + ": " + parsed.error,
                        ),
                    ),
            )
    val fields = root.asObject()
    val diagnostics = mutableListOf<PluginDiagnostic>()

    fun stringField(name: String): String = fields[name]?.asString() ?: ""
    val version = SemVer.parse(stringField("version"))
    if (version == null) {
        diagnostics +=
            PluginDiagnostic(
                "PLUGIN_VERSION_INVALID",
                ProtoSeverity.ERROR,
                "Manifest version does not parse: " + stringField("version"),
            )
    }
    val capabilities = mutableSetOf<PluginCapability>()
    for (item in fields["capabilities"]?.asArray().orEmpty()) {
        val name = item.asString().uppercase().replace('-', '_')
        val capability = PluginCapability.entries.firstOrNull { it.name == name }
        if (capability == null) {
            diagnostics +=
                PluginDiagnostic(
                    "PLUGIN_CAPABILITY_UNKNOWN",
                    ProtoSeverity.WARNING,
                    "Unknown capability ignored: " + item.asString(),
                )
        } else {
            capabilities += capability
        }
    }
    val targets = mutableSetOf<MtTarget>()
    for (item in fields["targets"]?.asArray().orEmpty()) {
        val name = item.asString().uppercase().replace('-', '_')
        val target = MtTarget.entries.firstOrNull { it.name == name }
        if (target == null) {
            diagnostics +=
                PluginDiagnostic(
                    "PLUGIN_TARGET_UNKNOWN",
                    ProtoSeverity.WARNING,
                    "Unknown target ignored: " + item.asString(),
                )
        } else {
            targets += target
        }
    }
    val contributions =
        fields["contributions"]?.asArray().orEmpty().mapNotNull { item ->
            val entry = item.asObject()
            val kindName = entry["kind"]?.asString()?.uppercase()?.replace('-', '_') ?: ""
            val kind = ContributionKind.entries.firstOrNull { it.name == kindName }
            val id = entry["id"]?.asString() ?: ""
            if (kind == null || id.isEmpty()) {
                diagnostics +=
                    PluginDiagnostic(
                        "PLUGIN_CONTRIBUTION_INVALID",
                        ProtoSeverity.WARNING,
                        "Contribution without valid kind or id ignored",
                    )
                null
            } else {
                PluginContribution(kind, id, entry["displayName"]?.asString() ?: "")
            }
        }
    val dependencies =
        fields["dependencies"]?.asArray().orEmpty().mapNotNull { item ->
            val entry = item.asObject()
            val id = entry["id"]?.asString() ?: ""
            if (id.isEmpty()) {
                null
            } else {
                PluginDependency(
                    pluginId = id,
                    rangeText = entry["range"]?.asString()?.ifEmpty { "*" } ?: "*",
                    optional = (entry["optional"] as? JsonValue.Bool)?.value ?: false,
                )
            }
        }
    val limitsFields = fields["limits"]?.asObject().orEmpty()

    fun longLimit(
        name: String,
        fallback: Long,
    ): Long = (limitsFields[name] as? JsonValue.Num)?.value?.toLong() ?: fallback
    val defaults = PluginLimits()
    val limits =
        PluginLimits(
            maxCpuMillis = longLimit("maxCpuMillis", defaults.maxCpuMillis),
            maxMemoryBytes = longLimit("maxMemoryBytes", defaults.maxMemoryBytes),
            maxFileBytes = longLimit("maxFileBytes", defaults.maxFileBytes),
            maxNetworkBytes = longLimit("maxNetworkBytes", defaults.maxNetworkBytes),
            maxOutputFiles = longLimit("maxOutputFiles", defaults.maxOutputFiles.toLong()).toInt(),
            maxDocumentNodes = longLimit("maxDocumentNodes", defaults.maxDocumentNodes.toLong()).toInt(),
        )
    val manifest =
        PluginManifest(
            id = stringField("id"),
            name = stringField("name"),
            version = version ?: SemVer(0, 0, 0),
            publisher = stringField("publisher"),
            description = stringField("description"),
            hostApiRange = stringField("hostApi").ifEmpty { "^1.0.0" },
            capabilities = capabilities,
            contributions = contributions,
            dependencies = dependencies,
            targets = targets,
            entryPoint = stringField("entryPoint"),
            license = stringField("license"),
            homepage = stringField("homepage"),
            limits = limits,
        )
    diagnostics += validateManifest(manifest)
    return ManifestParseResult(manifest, diagnostics)
}

/**
 * Serializes a manifest to JSON.
 */
public fun PluginManifest.toJson(pretty: Boolean = true): String {
    val fields = LinkedHashMap<String, JsonValue>()
    fields["id"] = JsonValue.Str(id)
    fields["name"] = JsonValue.Str(name)
    fields["version"] = JsonValue.Str(version.toString())
    fields["publisher"] = JsonValue.Str(publisher)
    fields["description"] = JsonValue.Str(description)
    fields["hostApi"] = JsonValue.Str(hostApiRange)
    fields["entryPoint"] = JsonValue.Str(entryPoint)
    fields["license"] = JsonValue.Str(license)
    fields["homepage"] = JsonValue.Str(homepage)
    fields["capabilities"] = JsonValue.Arr(capabilities.map { it.name }.sorted().map { JsonValue.Str(it) })
    fields["targets"] = JsonValue.Arr(targets.map { it.name }.sorted().map { JsonValue.Str(it) })
    fields["contributions"] =
        JsonValue.Arr(
            contributions.map { contribution ->
                JsonValue.Obj(
                    linkedMapOf(
                        "kind" to JsonValue.Str(contribution.kind.name),
                        "id" to JsonValue.Str(contribution.id),
                        "displayName" to JsonValue.Str(contribution.displayName),
                    ),
                )
            },
        )
    fields["dependencies"] =
        JsonValue.Arr(
            dependencies.map { dependency ->
                JsonValue.Obj(
                    linkedMapOf(
                        "id" to JsonValue.Str(dependency.pluginId),
                        "range" to JsonValue.Str(dependency.rangeText),
                        "optional" to JsonValue.Bool(dependency.optional),
                    ),
                )
            },
        )
    fields["limits"] =
        JsonValue.Obj(
            linkedMapOf(
                "maxCpuMillis" to JsonValue.Num(limits.maxCpuMillis.toDouble()),
                "maxMemoryBytes" to JsonValue.Num(limits.maxMemoryBytes.toDouble()),
                "maxFileBytes" to JsonValue.Num(limits.maxFileBytes.toDouble()),
                "maxNetworkBytes" to JsonValue.Num(limits.maxNetworkBytes.toDouble()),
                "maxOutputFiles" to JsonValue.Num(limits.maxOutputFiles.toDouble()),
                "maxDocumentNodes" to JsonValue.Num(limits.maxDocumentNodes.toDouble()),
            ),
        )
    return JsonValue.Obj(fields).toJson(pretty)
}
