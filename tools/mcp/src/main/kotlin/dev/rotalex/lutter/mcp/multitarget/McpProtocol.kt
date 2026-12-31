package dev.rotalex.lutter.mcp.multitarget

/**
 * Typed error kinds for the multi-target MCP server.
 *
 * Every failure crossing the protocol boundary carries one of these kinds
 * plus a JSON-RPC error code, so clients can react without parsing text.
 */
public enum class McpErrorKind(
    /** JSON-RPC error code for this kind. */
    public val rpcCode: Int,
) {
    /** Malformed JSON input. */
    PARSE_ERROR(-32700),

    /** Request object is not a valid JSON-RPC request. */
    INVALID_REQUEST(-32600),

    /** Method is not implemented or not allowlisted. */
    METHOD_NOT_FOUND(-32601),

    /** Parameters fail schema validation. */
    INVALID_PARAMS(-32602),

    /** Unexpected server failure. */
    INTERNAL_ERROR(-32603),

    /** Tool name is unknown or not allowlisted. */
    TOOL_NOT_FOUND(-32001),

    /** Document id or path does not exist in the store. */
    DOCUMENT_NOT_FOUND(-32002),

    /** Document exists but cannot be decoded. */
    DOCUMENT_INVALID(-32003),

    /** Path escapes the allowlisted roots. */
    PATH_NOT_ALLOWED(-32004),

    /** No backend registered for the requested target. */
    BACKEND_UNAVAILABLE(-32005),

    /** Request exceeds a configured size limit. */
    LIMIT_EXCEEDED(-32006),

    /** Server used before initialize completed. */
    NOT_INITIALIZED(-32007),

    /** Resource uri is unknown. */
    RESOURCE_NOT_FOUND(-32008),
    ;

    /** Lowercase hyphenated label used in error data. */
    public fun label(): String = name.lowercase().replace('_', '-')
}

/** Protocol failure carrying a typed kind and optional structured data. */
public class McpException(
    /** Typed error kind. */
    public val kind: McpErrorKind,
    message: String,
    /** Optional structured detail attached to the JSON-RPC error. */
    public val data: McpJson? = null,
) : Exception(message) {
    /** JSON-RPC error object for this failure. */
    public fun toErrorJson(): McpJson =
        mcpJsonObj(
            "code" to kind.rpcCode.toMcpJson(),
            "message" to (message ?: kind.label()).toMcpJson(),
            "data" to
                mcpJsonObj(
                    "kind" to kind.label().toMcpJson(),
                    "detail" to data,
                ),
        )
}

/** One parsed JSON-RPC request or notification. */
public data class McpRequest(
    /** Request id; null for notifications. */
    val id: McpJson?,
    /** Method name. */
    val method: String,
    /** Parameters object, empty when absent. */
    val params: McpJson.Obj,
    /** True when the message had no id and expects no response. */
    val isNotification: Boolean,
) {
    /** String form of the id for cancellation bookkeeping. */
    public fun idKey(): String =
        when (val value = id) {
            is McpJson.Str -> "s:${value.value}"
            is McpJson.Num -> "n:${value.raw}"
            else -> "null"
        }
}

/** JSON-RPC envelope construction and parsing. */
public object McpJsonRpc {
    /** Protocol version string placed in every envelope. */
    public const val VERSION: String = "2.0"

    /** Parses one message, throwing a typed [McpException] on bad shape. */
    public fun parseRequest(json: McpJson): McpRequest {
        if (json !is McpJson.Obj) {
            throw McpException(
                McpErrorKind.INVALID_REQUEST,
                "Request must be a JSON object but found ${json.typeName()}",
            )
        }
        val version = json.field("jsonrpc")?.asStringOrNull()
        if (version != VERSION) {
            throw McpException(
                McpErrorKind.INVALID_REQUEST,
                "jsonrpc must be \"$VERSION\" but found ${version ?: "missing"}",
            )
        }
        val method =
            json.field("method")?.asStringOrNull()
                ?: throw McpException(
                    McpErrorKind.INVALID_REQUEST,
                    "Request method must be a string",
                )
        if (method.isBlank()) {
            throw McpException(McpErrorKind.INVALID_REQUEST, "Request method must not be blank")
        }
        val params =
            when (val raw = json.field("params")) {
                null, McpJson.Null -> McpJson.Obj(emptyMap())

                is McpJson.Obj -> raw

                else -> throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "params must be an object but found ${raw.typeName()}",
                )
            }
        val hasId = json.entries.containsKey("id")
        val id = json.field("id")
        if (hasId && id !is McpJson.Str && id !is McpJson.Num && id != McpJson.Null) {
            throw McpException(
                McpErrorKind.INVALID_REQUEST,
                "Request id must be a string, number or null",
            )
        }
        return McpRequest(
            id = if (hasId) id else null,
            method = method,
            params = params,
            isNotification = !hasId,
        )
    }

    /** Success envelope for a request id. */
    public fun success(
        id: McpJson?,
        result: McpJson,
    ): McpJson =
        mcpJsonObj(
            "jsonrpc" to VERSION.toMcpJson(),
            "id" to (id ?: McpJson.Null),
            "result" to result,
        )

    /** Error envelope for a request id. */
    public fun error(
        id: McpJson?,
        error: McpException,
    ): McpJson =
        mcpJsonObj(
            "jsonrpc" to VERSION.toMcpJson(),
            "id" to (id ?: McpJson.Null),
            "error" to error.toErrorJson(),
        )

    /** Notification envelope sent by the server. */
    public fun notification(
        method: String,
        params: McpJson,
    ): McpJson =
        mcpJsonObj(
            "jsonrpc" to VERSION.toMcpJson(),
            "method" to method.toMcpJson(),
            "params" to params,
        )
}

/**
 * Allowlist policy for the MCP server.
 *
 * The server is read-and-generate only: no tool writes to disk, deletes
 * anything or runs commands. On top of that, methods and tools can be
 * narrowed, document paths must stay under [allowedRoots], and payload
 * sizes are bounded.
 */
public data class McpAllowlist(
    /** Methods the client may call; empty means every implemented method. */
    val allowedMethods: Set<String> = emptySet(),
    /** Tools the client may call; empty means every defined tool. */
    val allowedTools: Set<String> = emptySet(),
    /** Path prefixes documents may be read from; empty allows the store root. */
    val allowedRoots: List<String> = emptyList(),
    /** Maximum request size in characters. */
    val maxRequestChars: Int = 1_000_000,
    /** Maximum document size in characters. */
    val maxDocumentChars: Int = 2_000_000,
    /** Maximum generated files returned by one call. */
    val maxGeneratedFiles: Int = 200,
    /** Maximum total generated content characters returned by one call. */
    val maxGeneratedChars: Int = 2_000_000,
    /** Page size for list operations. */
    val pageSize: Int = 50,
) {
    /** True when [method] may be called. */
    public fun allowsMethod(method: String): Boolean =
        allowedMethods.isEmpty() || method in allowedMethods ||
            method.startsWith("notifications/")

    /** True when [tool] may be called. */
    public fun allowsTool(tool: String): Boolean = allowedTools.isEmpty() || tool in allowedTools

    /** True when [path] stays under an allowed root after normalization. */
    public fun allowsPath(path: String): Boolean {
        val normalized = McpPaths.normalize(path)
        if (normalized.startsWith("../") || normalized == "..") return false
        if (allowedRoots.isEmpty()) return true
        return allowedRoots.any { root ->
            val normalizedRoot = McpPaths.normalize(root).trimEnd('/')
            normalized == normalizedRoot || normalized.startsWith("$normalizedRoot/")
        }
    }

    /** Throws a typed error when a request exceeds the size limit. */
    public fun checkRequestSize(text: String) {
        if (text.length > maxRequestChars) {
            throw McpException(
                McpErrorKind.LIMIT_EXCEEDED,
                "Request of ${text.length} characters exceeds limit $maxRequestChars",
            )
        }
    }

    /** Throws a typed error when a document exceeds the size limit. */
    public fun checkDocumentSize(
        text: String,
        label: String,
    ) {
        if (text.length > maxDocumentChars) {
            throw McpException(
                McpErrorKind.LIMIT_EXCEEDED,
                "Document $label of ${text.length} characters exceeds limit $maxDocumentChars",
            )
        }
    }
}

/** Path helpers for allowlist checks; forward slashes only. */
public object McpPaths {
    /** Normalizes separators, "." and ".." segments. */
    public fun normalize(path: String): String {
        val replaced = path.replace('\\', '/')
        val absolute = replaced.startsWith("/")
        val parts = mutableListOf<String>()
        for (segment in replaced.split('/')) {
            when (segment) {
                "", "." -> {
                    Unit
                }

                ".." -> {
                    if (parts.isNotEmpty() && parts.last() != "..") {
                        parts.removeAt(parts.lastIndex)
                    } else if (!absolute) {
                        parts += segment
                    }
                }

                else -> {
                    parts += segment
                }
            }
        }
        val joined = parts.joinToString("/")
        return when {
            absolute -> "/$joined"
            joined.isEmpty() -> "."
            else -> joined
        }
    }

    /** Joins segments and normalizes. */
    public fun join(vararg segments: String): String = normalize(segments.filter { it.isNotEmpty() }.joinToString("/"))

    /** Parent directory or null. */
    public fun parent(path: String): String? {
        val normalized = normalize(path).trimEnd('/')
        val index = normalized.lastIndexOf('/')
        return when {
            index < 0 -> null
            index == 0 -> "/"
            else -> normalized.substring(0, index)
        }
    }

    /** Final path segment. */
    public fun name(path: String): String = normalize(path).trimEnd('/').substringAfterLast('/')

    /** True when a relative path cannot escape its base. */
    public fun isSafeRelative(path: String): Boolean {
        if (path.isBlank()) return false
        val replaced = path.replace('\\', '/')
        if (replaced.startsWith("/") || replaced.contains(':')) return false
        val normalized = normalize(replaced)
        return normalized != "." && !normalized.startsWith("../") && normalized != ".."
    }
}

/** One argument in a tool input schema. */
public data class McpArgSpec(
    /** Argument name. */
    val name: String,
    /** JSON schema type: string, integer, number, boolean, array or object. */
    val type: String,
    /** Description shown to clients. */
    val description: String,
    /** Whether the argument must be present. */
    val required: Boolean = false,
    /** Allowed string values for enum arguments. */
    val enumValues: List<String> = emptyList(),
    /** Minimum numeric value. */
    val minimum: Double? = null,
    /** Maximum numeric value. */
    val maximum: Double? = null,
    /** Default applied when absent, as JSON. */
    val default: McpJson? = null,
    /** Item type for array arguments. */
    val itemType: String? = null,
) {
    /** JSON schema fragment for this argument. */
    public fun toSchema(): McpJson =
        mcpJsonObj(
            "type" to type.toMcpJson(),
            "description" to description.toMcpJson(),
            "enum" to enumValues.takeIf { it.isNotEmpty() }?.let { mcpJsonStrings(it) },
            "minimum" to minimum?.toMcpJson(),
            "maximum" to maximum?.toMcpJson(),
            "default" to default,
            "items" to itemType?.let { mcpJsonObj("type" to it.toMcpJson()) },
        )
}

/** Definition of one MCP tool exposed by the server. */
public data class McpToolSpec(
    /** Tool name in snake_case. */
    val name: String,
    /** Title shown to users. */
    val title: String,
    /** Description explaining when to use the tool. */
    val description: String,
    /** Arguments accepted by the tool. */
    val args: List<McpArgSpec> = emptyList(),
    /** True when the tool never mutates anything; every tool here is safe. */
    val readOnly: Boolean = true,
) {
    /** JSON form for tools/list. */
    public fun toJson(): McpJson =
        mcpJsonObj(
            "name" to name.toMcpJson(),
            "title" to title.toMcpJson(),
            "description" to description.toMcpJson(),
            "inputSchema" to inputSchema(),
            "annotations" to
                mcpJsonObj(
                    "readOnlyHint" to readOnly.toMcpJson(),
                    "destructiveHint" to false.toMcpJson(),
                    "idempotentHint" to true.toMcpJson(),
                    "openWorldHint" to false.toMcpJson(),
                ),
        )

    /** JSON schema object describing the tool arguments. */
    public fun inputSchema(): McpJson =
        mcpJsonObj(
            "type" to "object".toMcpJson(),
            "properties" to McpJson.Obj(args.associate { it.name to it.toSchema() }),
            "required" to mcpJsonStrings(args.filter { it.required }.map { it.name }),
            "additionalProperties" to false.toMcpJson(),
        )
}

/**
 * Validates tool arguments against a [McpToolSpec] and provides typed
 * accessors. Unknown arguments are rejected, defaults are applied, and
 * every failure is a typed invalid-params error naming the argument.
 */
public class McpArgs(
    /** Tool specification the arguments were validated against. */
    public val spec: McpToolSpec,
    private val values: Map<String, McpJson>,
) {
    /** Raw JSON value of an argument, or null. */
    public fun raw(name: String): McpJson? = values[name]

    /** True when the argument is present after defaults. */
    public fun has(name: String): Boolean = values.containsKey(name)

    /** String argument or null. */
    public fun string(name: String): String? = values[name]?.asStringOrNull()

    /** Required string argument; validation guarantees presence. */
    public fun requiredString(name: String): String =
        string(name)
            ?: throw McpException(McpErrorKind.INVALID_PARAMS, "Argument '$name' must be a string")

    /** Boolean argument with a fallback. */
    public fun bool(
        name: String,
        default: Boolean = false,
    ): Boolean = values[name]?.asBoolOrNull() ?: default

    /** Integer argument with a fallback. */
    public fun int(
        name: String,
        default: Int = 0,
    ): Int = values[name]?.asIntOrNull() ?: default

    /** String list argument, empty when absent. */
    public fun stringList(name: String): List<String> =
        values[name]?.asArrayOrEmpty()?.mapNotNull { it.asStringOrNull() } ?: emptyList()

    /** Validates raw arguments against a tool specification. */
    public companion object {
        /** Validates [arguments] for [spec], applying defaults. */
        public fun validate(
            spec: McpToolSpec,
            arguments: McpJson.Obj,
        ): McpArgs {
            val known = spec.args.associateBy { it.name }
            for (key in arguments.entries.keys) {
                if (key !in known) {
                    throw McpException(
                        McpErrorKind.INVALID_PARAMS,
                        "Unknown argument '$key' for tool ${spec.name}",
                        mcpJsonObj(
                            "argument" to key.toMcpJson(),
                            "known" to mcpJsonStrings(known.keys.sorted()),
                        ),
                    )
                }
            }
            val values = LinkedHashMap<String, McpJson>()
            for (arg in spec.args) {
                val value = arguments.entries[arg.name]
                if (value == null || value == McpJson.Null) {
                    when {
                        arg.required -> throw McpException(
                            McpErrorKind.INVALID_PARAMS,
                            "Missing required argument '${arg.name}' for tool ${spec.name}",
                            mcpJsonObj("argument" to arg.name.toMcpJson()),
                        )

                        arg.default != null -> values[arg.name] = arg.default
                    }
                    continue
                }
                checkType(spec, arg, value)
                values[arg.name] = value
            }
            return McpArgs(spec, values)
        }

        private fun checkType(
            spec: McpToolSpec,
            arg: McpArgSpec,
            value: McpJson,
        ) {
            val typeOk =
                when (arg.type) {
                    "string" -> value is McpJson.Str
                    "integer" -> value.asIntOrNull() != null
                    "number" -> value is McpJson.Num
                    "boolean" -> value is McpJson.Bool
                    "array" -> value is McpJson.Arr
                    "object" -> value is McpJson.Obj
                    else -> true
                }
            if (!typeOk) {
                throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "Argument '${arg.name}' for tool ${spec.name} must be ${arg.type} " +
                        "but found ${value.typeName()}",
                    mcpJsonObj("argument" to arg.name.toMcpJson()),
                )
            }
            if (arg.enumValues.isNotEmpty()) {
                val text = value.asStringOrNull()
                if (text !in arg.enumValues) {
                    throw McpException(
                        McpErrorKind.INVALID_PARAMS,
                        "Argument '${arg.name}' must be one of " +
                            arg.enumValues.joinToString(", ") + " but found '$text'",
                        mcpJsonObj(
                            "argument" to arg.name.toMcpJson(),
                            "allowed" to mcpJsonStrings(arg.enumValues),
                        ),
                    )
                }
            }
            val number = value.asDoubleOrNull()
            if (number != null) {
                if (arg.minimum != null && number < arg.minimum) {
                    throw McpException(
                        McpErrorKind.INVALID_PARAMS,
                        "Argument '${arg.name}' value $number is below minimum ${arg.minimum}",
                    )
                }
                if (arg.maximum != null && number > arg.maximum) {
                    throw McpException(
                        McpErrorKind.INVALID_PARAMS,
                        "Argument '${arg.name}' value $number exceeds maximum ${arg.maximum}",
                    )
                }
            }
            if (arg.type == "array" && arg.itemType != null && value is McpJson.Arr) {
                for (item in value.items) {
                    val itemOk =
                        when (arg.itemType) {
                            "string" -> item is McpJson.Str
                            "integer" -> item.asIntOrNull() != null
                            "number" -> item is McpJson.Num
                            "boolean" -> item is McpJson.Bool
                            else -> true
                        }
                    if (!itemOk) {
                        throw McpException(
                            McpErrorKind.INVALID_PARAMS,
                            "Argument '${arg.name}' items must be ${arg.itemType} " +
                                "but found ${item.typeName()}",
                        )
                    }
                }
            }
        }
    }
}

/** Server identity and negotiated protocol state for one session. */
public data class McpServerInfo(
    /** Server name reported in initialize. */
    val name: String = "lutter-multitarget",
    /** Server version reported in initialize. */
    val version: String = "1.0.0",
    /** Protocol versions this server can speak, newest first. */
    val protocolVersions: List<String> = listOf("2025-03-26", "2024-11-05"),
) {
    /** Picks the client version when supported, else the newest server one. */
    public fun negotiate(clientVersion: String?): String =
        if (clientVersion != null && clientVersion in protocolVersions) {
            clientVersion
        } else {
            protocolVersions.first()
        }
}

/** Mutable per-connection session state. */
public class McpSession(
    /** Server identity for this session. */
    public val info: McpServerInfo = McpServerInfo(),
) {
    /** True after a successful initialize request. */
    public var initialized: Boolean = false
        private set

    /** Negotiated protocol version. */
    public var protocolVersion: String = info.protocolVersions.first()
        private set

    /** Client name from initialize, when given. */
    public var clientName: String? = null
        private set

    /** Client version from initialize, when given. */
    public var clientVersion: String? = null
        private set

    /** Current log level set by logging/setLevel. */
    public var logLevel: String = "info"
        private set

    /** Number of requests handled in this session. */
    public var requestCount: Int = 0
        private set

    private val cancelled = mutableSetOf<String>()

    /** Records a successful initialize handshake. */
    public fun markInitialized(
        clientVersion: String?,
        name: String?,
        version: String?,
    ) {
        initialized = true
        protocolVersion = info.negotiate(clientVersion)
        clientName = name
        this.clientVersion = version
    }

    /** Sets the log level after validating it. */
    public fun setLogLevel(level: String) {
        val allowed =
            listOf(
                "debug",
                "info",
                "notice",
                "warning",
                "error",
                "critical",
                "alert",
                "emergency",
            )
        if (level !in allowed) {
            throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "Unknown log level '$level'",
                mcpJsonObj("allowed" to mcpJsonStrings(allowed)),
            )
        }
        logLevel = level
    }

    /** Counts one handled request. */
    public fun countRequest() {
        requestCount++
    }

    /** Marks a request id as cancelled by the client. */
    public fun cancel(idKey: String) {
        cancelled += idKey
    }

    /** True when the request id was cancelled. */
    public fun isCancelled(idKey: String): Boolean = idKey in cancelled

    /** JSON summary of the session for diagnostics. */
    public fun toJson(): McpJson =
        mcpJsonObj(
            "initialized" to initialized.toMcpJson(),
            "protocolVersion" to protocolVersion.toMcpJson(),
            "clientName" to clientName?.toMcpJson(),
            "clientVersion" to clientVersion?.toMcpJson(),
            "logLevel" to logLevel.toMcpJson(),
            "requestCount" to requestCount.toMcpJson(),
        )
}

/** Opaque pagination cursors encoding a list offset. */
public object McpCursor {
    /** Encodes an offset as a cursor string. */
    public fun encode(offset: Int): String = "offset:$offset"

    /** Decodes a cursor, failing with invalid-params on bad input. */
    public fun decode(cursor: String?): Int {
        if (cursor == null) return 0
        val offset = cursor.removePrefix("offset:").toIntOrNull()
        if (!cursor.startsWith("offset:") || offset == null || offset < 0) {
            throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "Invalid pagination cursor '$cursor'",
            )
        }
        return offset
    }

    /** One page of a list plus the next cursor, when more remain. */
    public fun <T> page(
        items: List<T>,
        cursor: String?,
        pageSize: Int,
    ): Pair<List<T>, String?> {
        val offset = decode(cursor)
        if (offset > items.size) {
            throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "Pagination cursor offset $offset exceeds ${items.size} items",
            )
        }
        val slice = items.drop(offset).take(pageSize)
        val next =
            if (offset + slice.size < items.size) {
                encode(offset + slice.size)
            } else {
                null
            }
        return slice to next
    }
}
