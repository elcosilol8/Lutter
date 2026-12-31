package dev.rotalex.lutter.mcp.multitarget

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue
import java.io.File

/** One document known to the store. */
public data class McpStoredDocument(
    /** Stable id clients use to reference the document. */
    val id: String,
    /** Path or logical location, shown in listings. */
    val path: String,
    /** Raw JSON text of the document. */
    val text: String,
)

/**
 * Source of documents for the MCP server.
 *
 * Implementations decide where documents live; the server only lists and
 * reads through this interface, which keeps every tool read-only.
 */
public interface McpDocumentStore {
    /** Lists stored documents without decoding them. */
    public fun list(): List<McpStoredDocument>

    /** Reads one document by id or path, or null when absent. */
    public fun read(idOrPath: String): McpStoredDocument?
}

/** In-memory document store for tests and embedded use. */
public class InMemoryMcpDocumentStore(
    documents: List<McpStoredDocument> = emptyList(),
) : McpDocumentStore {
    private val byId = LinkedHashMap<String, McpStoredDocument>()

    init {
        for (document in documents) put(document)
    }

    /** Adds or replaces a document. */
    public fun put(document: McpStoredDocument) {
        byId[document.id] = document
    }

    /** Adds a document object under an id, encoding it to JSON text. */
    public fun putDocument(
        id: String,
        document: MtDocument,
        path: String = "$id.json",
    ) {
        put(McpStoredDocument(id, path, McpDocumentCodec.encodeText(document)))
    }

    override fun list(): List<McpStoredDocument> = byId.values.sortedBy { it.id }

    override fun read(idOrPath: String): McpStoredDocument? =
        byId[idOrPath] ?: byId.values.firstOrNull { it.path == idOrPath }
}

/**
 * File-backed document store rooted at one directory.
 *
 * Only .json files directly under the root are listed, ids are file stems,
 * and reads must stay inside the root after normalization.
 */
public class FileMcpDocumentStore(
    /** Root directory containing document JSON files. */
    public val root: String,
) : McpDocumentStore {
    override fun list(): List<McpStoredDocument> {
        val directory = File(root)
        if (!directory.isDirectory) return emptyList()
        return directory
            .listFiles()
            ?.filter { it.isFile && it.extension.lowercase() == "json" }
            ?.sortedBy { it.name }
            ?.map { file ->
                McpStoredDocument(
                    id = file.nameWithoutExtension,
                    path = file.name,
                    text = file.readText(Charsets.UTF_8),
                )
            }
            ?: emptyList()
    }

    override fun read(idOrPath: String): McpStoredDocument? {
        val candidates = listOf(idOrPath, "$idOrPath.json")
        for (candidate in candidates) {
            if (!McpPaths.isSafeRelative(candidate)) continue
            val file = File(root, McpPaths.normalize(candidate))
            val rootCanonical = File(root).canonicalPath
            if (!file.canonicalPath.startsWith(rootCanonical)) continue
            if (file.isFile) {
                return McpStoredDocument(
                    id = file.nameWithoutExtension,
                    path = McpPaths.normalize(candidate),
                    text = file.readText(Charsets.UTF_8),
                )
            }
        }
        return null
    }
}

/** Registry of backends injected into the MCP server. */
public class McpBackendRegistry(
    backends: List<MtBackend> = emptyList(),
) {
    private val byTarget = LinkedHashMap<MtTarget, MtBackend>()

    init {
        for (backend in backends) register(backend)
    }

    /** Registers a backend, replacing any previous one for its target. */
    public fun register(backend: MtBackend) {
        byTarget[backend.target] = backend
    }

    /** Backend for a target, or null. */
    public fun backendOrNull(target: MtTarget): MtBackend? = byTarget[target]

    /** Backend for a target, or a typed backend-unavailable error. */
    public fun require(target: MtTarget): MtBackend =
        byTarget[target] ?: throw McpException(
            McpErrorKind.BACKEND_UNAVAILABLE,
            "No backend registered for target ${McpTargets.idOf(target)}",
            mcpJsonObj(
                "target" to McpTargets.idOf(target).toMcpJson(),
                "registered" to mcpJsonStrings(registered().map { McpTargets.idOf(it) }),
            ),
        )

    /** Targets with a registered backend. */
    public fun registered(): List<MtTarget> = MtTarget.entries.filter { byTarget.containsKey(it) }

    /** Targets without a registered backend. */
    public fun missing(): List<MtTarget> = MtTarget.entries.filter { !byTarget.containsKey(it) }
}

/** Explanation of one diagnostic code for explain_diagnostic. */
public data class McpDiagnosticInfo(
    /** Code such as MT1003. */
    val code: String,
    /** Default severity. */
    val severity: String,
    /** Short title. */
    val title: String,
    /** Remediation. */
    val remediation: String,
) {
    /** JSON form. */
    public fun toJson(): McpJson =
        mcpJsonObj(
            "code" to code.toMcpJson(),
            "severity" to severity.toMcpJson(),
            "title" to title.toMcpJson(),
            "remediation" to remediation.toMcpJson(),
        )
}

/** Diagnostic explanations known to the MCP server. */
public object McpDiagnosticCatalog {
    /** Every explanation, keyed by code in [byCode]. */
    public val all: List<McpDiagnosticInfo> =
        listOf(
            McpDiagnosticInfo("MT1001", "error", "Unknown node kind", "Use a kind from list_kinds."),
            McpDiagnosticInfo(
                "MT1003",
                "error",
                "Missing required prop",
                "Add the prop with a literal, token or binding.",
            ),
            McpDiagnosticInfo(
                "MT1004",
                "error",
                "Leaf kind has children",
                "Move children to a container kind.",
            ),
            McpDiagnosticInfo(
                "MT1007",
                "warning",
                "Empty container",
                "Add children or delete the node.",
            ),
            McpDiagnosticInfo(
                "MT1009",
                "warning",
                "Interactive node without label",
                "Add a label or contentDescription.",
            ),
            McpDiagnosticInfo("MT1011", "error", "Min greater than max", "Fix the numeric range."),
            McpDiagnosticInfo("MT1012", "error", "Value outside range", "Clamp the value into range."),
            McpDiagnosticInfo("MT2001", "error", "Duplicate prop", "Keep one occurrence."),
            McpDiagnosticInfo("MT2002", "warning", "Unknown prop", "Check the common prop names."),
            McpDiagnosticInfo(
                "MT2004",
                "error",
                "Blank token or binding",
                "Name the token or binding path.",
            ),
            McpDiagnosticInfo(
                "MT2006",
                "error",
                "Action name is not an identifier",
                "Rename such as onSaveTap.",
            ),
            McpDiagnosticInfo(
                "MT2007",
                "error",
                "Malformed route",
                "Routes start with / and contain no spaces.",
            ),
            McpDiagnosticInfo("MT2010", "error", "Non-finite number", "Use a finite number."),
            McpDiagnosticInfo("MT2011", "error", "Number below minimum", "Raise the value into range."),
            McpDiagnosticInfo(
                "MT2013",
                "error",
                "Color outside ARGB range",
                "Use a 32-bit ARGB value.",
            ),
            McpDiagnosticInfo("MT3001", "error", "Duplicate screen id", "Rename one screen id."),
            McpDiagnosticInfo("MT3003", "error", "Malformed screen route", "Fix the route."),
            McpDiagnosticInfo("MT3004", "error", "Duplicate route", "Give each screen its own route."),
            McpDiagnosticInfo("MT3010", "error", "Blank document id", "Set the document id."),
            McpDiagnosticInfo("MT3011", "error", "Blank document name", "Set the document name."),
            McpDiagnosticInfo("MT3013", "error", "No screens", "Add at least one screen."),
            McpDiagnosticInfo("MT3041", "error", "Duplicate component name", "Rename one component."),
            McpDiagnosticInfo("MT3050", "error", "Tree too deep", "Flatten the tree."),
            McpDiagnosticInfo("MT3051", "error", "Blank node id", "Give the node an id."),
            McpDiagnosticInfo("MT3052", "error", "Duplicate node id", "Rename one node id."),
            McpDiagnosticInfo(
                "MT3053",
                "error",
                "Unknown component reference",
                "Declare the component or fix the name.",
            ),
            McpDiagnosticInfo(
                "MT3060",
                "error",
                "Unknown token reference",
                "Define the token in the theme.",
            ),
            McpDiagnosticInfo("MT3061", "error", "Malformed binding path", "Use dotted identifiers."),
            McpDiagnosticInfo(
                "MT3070",
                "warning",
                "Target fidelity loss",
                "Accept the loss or restructure the screen.",
            ),
        )

    private val byCode: Map<String, McpDiagnosticInfo> = all.associateBy { it.code }

    /** Explanation for a code, or null. */
    public fun infoOf(code: String): McpDiagnosticInfo? = byCode[code.uppercase()]
}

/**
 * Thin MCP server over the multi-target document model.
 *
 * Implements initialize, ping, tools/list, tools/call, resources/list,
 * resources/read, resources/templates/list, prompts/list, prompts/get and
 * logging/setLevel with a hand-written JSON-RPC layer. Tools are safe:
 * list, read, validate, generate and diagnose only, gated by [allowlist].
 * [handle] takes one message text and returns the response text, or null
 * for notifications. Batch arrays are supported.
 */
public class MtMcpServer(
    /** Document source. */
    public val store: McpDocumentStore = InMemoryMcpDocumentStore(),
    /** Injected generation backends. */
    public val backends: McpBackendRegistry = McpBackendRegistry(),
    /** Allowlist policy. */
    public val allowlist: McpAllowlist = McpAllowlist(),
    /** Server identity. */
    public val info: McpServerInfo = McpServerInfo(),
    /** Session state for this connection. */
    public val session: McpSession = McpSession(info),
) {
    /** Methods implemented by this server. */
    public val methods: List<String> =
        listOf(
            "initialize",
            "ping",
            "tools/list",
            "tools/call",
            "resources/list",
            "resources/read",
            "resources/templates/list",
            "prompts/list",
            "prompts/get",
            "logging/setLevel",
        )

    /**
     * Handles one message (single request, notification or batch array).
     * Returns the response text, or null when nothing must be sent back.
     */
    public fun handle(text: String): String? {
        return try {
            allowlist.checkRequestSize(text)
            val json =
                try {
                    McpJsonParser.parse(text)
                } catch (error: McpJsonException) {
                    val failure =
                        McpException(
                            McpErrorKind.PARSE_ERROR,
                            "Parse error: ${error.message}",
                        )
                    return McpJsonWriter.write(McpJsonRpc.error(null, failure))
                }
            if (json is McpJson.Arr) {
                if (json.items.isEmpty()) {
                    val failure =
                        McpException(
                            McpErrorKind.INVALID_REQUEST,
                            "Batch request must not be empty",
                        )
                    return McpJsonWriter.write(McpJsonRpc.error(null, failure))
                }
                val responses = json.items.mapNotNull { handleOne(it) }
                if (responses.isEmpty()) {
                    null
                } else {
                    McpJsonWriter.write(McpJson.Arr(responses))
                }
            } else {
                handleOne(json)?.let { McpJsonWriter.write(it) }
            }
        } catch (error: McpException) {
            McpJsonWriter.write(McpJsonRpc.error(null, error))
        }
    }

    private fun handleOne(json: McpJson): McpJson? {
        val request =
            try {
                McpJsonRpc.parseRequest(json)
            } catch (error: McpException) {
                return McpJsonRpc.error(json.field("id"), error)
            }
        if (request.isNotification) {
            handleNotification(request)
            return null
        }
        session.countRequest()
        return try {
            if (!allowlist.allowsMethod(request.method)) {
                throw McpException(
                    McpErrorKind.METHOD_NOT_FOUND,
                    "Method '${request.method}' is not allowlisted",
                    mcpJsonObj("method" to request.method.toMcpJson()),
                )
            }
            if (!session.initialized && request.method != "initialize" && request.method != "ping") {
                throw McpException(
                    McpErrorKind.NOT_INITIALIZED,
                    "Server not initialized; call initialize first",
                )
            }
            val result = dispatch(request)
            McpJsonRpc.success(request.id, result)
        } catch (error: McpException) {
            McpJsonRpc.error(request.id, error)
        } catch (error: Exception) {
            McpJsonRpc.error(
                request.id,
                McpException(
                    McpErrorKind.INTERNAL_ERROR,
                    "Internal error: ${error.message ?: error::class.simpleName}",
                ),
            )
        }
    }

    private fun handleNotification(request: McpRequest) {
        when (request.method) {
            "notifications/cancelled" -> {
                val id = request.params.field("requestId")
                val key =
                    when (id) {
                        is McpJson.Str -> "s:${id.value}"
                        is McpJson.Num -> "n:${id.raw}"
                        else -> "null"
                    }
                session.cancel(key)
            }

            else -> {
                Unit
            }
        }
    }

    private fun dispatch(request: McpRequest): McpJson =
        when (request.method) {
            "initialize" -> initialize(request.params)

            "ping" -> mcpJsonObj()

            "tools/list" -> toolsList(request.params)

            "tools/call" -> toolsCall(request.params)

            "resources/list" -> resourcesList(request.params)

            "resources/read" -> resourcesRead(request.params)

            "resources/templates/list" -> resourceTemplates()

            "prompts/list" -> promptsList()

            "prompts/get" -> promptsGet(request.params)

            "logging/setLevel" -> setLogLevel(request.params)

            else -> throw McpException(
                McpErrorKind.METHOD_NOT_FOUND,
                "Unknown method '${request.method}'",
                mcpJsonObj(
                    "method" to request.method.toMcpJson(),
                    "knownMethods" to mcpJsonStrings(methods),
                ),
            )
        }

    private fun initialize(params: McpJson.Obj): McpJson {
        val clientVersion = params.field("protocolVersion")?.asStringOrNull()
        val clientInfo = params.field("clientInfo")
        session.markInitialized(
            clientVersion = clientVersion,
            name = clientInfo?.field("name")?.asStringOrNull(),
            version = clientInfo?.field("version")?.asStringOrNull(),
        )
        return mcpJsonObj(
            "protocolVersion" to session.protocolVersion.toMcpJson(),
            "capabilities" to
                mcpJsonObj(
                    "tools" to mcpJsonObj("listChanged" to false.toMcpJson()),
                    "resources" to
                        mcpJsonObj(
                            "subscribe" to false.toMcpJson(),
                            "listChanged" to false.toMcpJson(),
                        ),
                    "prompts" to mcpJsonObj("listChanged" to false.toMcpJson()),
                    "logging" to mcpJsonObj(),
                ),
            "serverInfo" to
                mcpJsonObj(
                    "name" to info.name.toMcpJson(),
                    "version" to info.version.toMcpJson(),
                ),
            "instructions" to
                (
                    "Safe multi-target document tools: list_documents, read_document, " +
                        "validate_document, generate_code and diagnose_document. " +
                        "Generation returns files inline and writes nothing to disk."
                ).toMcpJson(),
        )
    }

    private fun setLogLevel(params: McpJson.Obj): McpJson {
        val level =
            params.field("level")?.asStringOrNull()
                ?: throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "logging/setLevel requires a level string",
                )
        session.setLogLevel(level)
        return mcpJsonObj()
    }

    private fun visibleTools(): List<McpToolSpec> = McpToolCatalog.all.filter { allowlist.allowsTool(it.name) }

    private fun toolsList(params: McpJson.Obj): McpJson {
        val cursor = params.field("cursor")?.asStringOrNull()
        val (page, next) = McpCursor.page(visibleTools(), cursor, allowlist.pageSize)
        return mcpJsonObj(
            "tools" to McpJson.Arr(page.map { it.toJson() }),
            "nextCursor" to next?.toMcpJson(),
        )
    }

    private fun toolsCall(params: McpJson.Obj): McpJson {
        val name =
            params.field("name")?.asStringOrNull()
                ?: throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "tools/call requires a tool name",
                )
        val spec =
            McpToolCatalog.find(name) ?: throw McpException(
                McpErrorKind.TOOL_NOT_FOUND,
                "Unknown tool '$name'",
                mcpJsonObj("knownTools" to mcpJsonStrings(McpToolCatalog.names())),
            )
        if (!allowlist.allowsTool(name)) {
            throw McpException(
                McpErrorKind.TOOL_NOT_FOUND,
                "Tool '$name' is not allowlisted",
                mcpJsonObj("tool" to name.toMcpJson()),
            )
        }
        val arguments =
            when (val raw = params.field("arguments")) {
                null, McpJson.Null -> McpJson.Obj(emptyMap())

                is McpJson.Obj -> raw

                else -> throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "Tool arguments must be an object but found ${raw.typeName()}",
                )
            }
        val args = McpArgs.validate(spec, arguments)
        val structured =
            try {
                runTool(spec.name, args)
            } catch (error: McpException) {
                return toolErrorResult(error)
            }
        return mcpJsonObj(
            "content" to
                McpJson.Arr(
                    listOf(
                        mcpJsonObj(
                            "type" to "text".toMcpJson(),
                            "text" to McpJsonWriter.write(structured, pretty = true).toMcpJson(),
                        ),
                    ),
                ),
            "structuredContent" to structured,
            "isError" to false.toMcpJson(),
        )
    }

    private fun toolErrorResult(error: McpException): McpJson =
        mcpJsonObj(
            "content" to
                McpJson.Arr(
                    listOf(
                        mcpJsonObj(
                            "type" to "text".toMcpJson(),
                            "text" to (error.message ?: error.kind.label()).toMcpJson(),
                        ),
                    ),
                ),
            "structuredContent" to
                mcpJsonObj(
                    "error" to
                        mcpJsonObj(
                            "kind" to error.kind.label().toMcpJson(),
                            "code" to error.kind.rpcCode.toMcpJson(),
                            "message" to (error.message ?: "").toMcpJson(),
                            "detail" to error.data,
                        ),
                ),
            "isError" to true.toMcpJson(),
        )

    private fun runTool(
        name: String,
        args: McpArgs,
    ): McpJson =
        when (name) {
            "list_documents" -> toolListDocuments(args)
            "read_document" -> toolReadDocument(args)
            "validate_document" -> toolValidate(args)
            "generate_code" -> toolGenerate(args)
            "diagnose_document" -> toolDiagnose(args)
            "list_targets" -> toolListTargets()
            "describe_target" -> toolDescribeTarget(args)
            "document_stats" -> toolStats(args)
            "list_screens" -> toolListScreens(args)
            "search_nodes" -> toolSearchNodes(args)
            "list_kinds" -> toolListKinds(args)
            "explain_diagnostic" -> toolExplainDiagnostic(args)
            else -> throw McpException(McpErrorKind.TOOL_NOT_FOUND, "Unknown tool '$name'")
        }

    /** Loads and decodes a document by id or path with typed errors. */
    public fun loadDocument(idOrPath: String): Pair<McpStoredDocument, MtDocument> {
        if (!allowlist.allowsPath(idOrPath)) {
            throw McpException(
                McpErrorKind.PATH_NOT_ALLOWED,
                "Document path '$idOrPath' is outside the allowlisted roots",
                mcpJsonObj("path" to idOrPath.toMcpJson()),
            )
        }
        val stored =
            store.read(idOrPath) ?: throw McpException(
                McpErrorKind.DOCUMENT_NOT_FOUND,
                "Document not found: $idOrPath",
                mcpJsonObj(
                    "document" to idOrPath.toMcpJson(),
                    "known" to mcpJsonStrings(store.list().map { it.id }),
                ),
            )
        allowlist.checkDocumentSize(stored.text, stored.id)
        val document =
            try {
                McpDocumentCodec.decodeText(stored.text)
            } catch (error: Exception) {
                throw McpException(
                    McpErrorKind.DOCUMENT_INVALID,
                    "Document '${stored.id}' cannot be decoded: ${error.message}",
                    mcpJsonObj("document" to stored.id.toMcpJson()),
                )
            }
        return stored to document
    }

    private fun toolListDocuments(args: McpArgs): McpJson {
        val stored = store.list()
        val (page, next) = McpCursor.page(stored, args.string("cursor"), allowlist.pageSize)
        val entries =
            page.map { entry ->
                val decoded =
                    try {
                        McpDocumentCodec.decodeText(entry.text)
                    } catch (error: Exception) {
                        null
                    }
                if (decoded == null) {
                    mcpJsonObj(
                        "id" to entry.id.toMcpJson(),
                        "path" to entry.path.toMcpJson(),
                        "valid" to false.toMcpJson(),
                    )
                } else {
                    mcpJsonObj(
                        "id" to entry.id.toMcpJson(),
                        "path" to entry.path.toMcpJson(),
                        "valid" to true.toMcpJson(),
                        "name" to decoded.name.toMcpJson(),
                        "screens" to decoded.screens.size.toMcpJson(),
                        "nodes" to
                            decoded.screens
                                .sumOf {
                                    McpDocumentStats.countNodes(it.root)
                                }.toMcpJson(),
                    )
                }
            }
        return mcpJsonObj(
            "documents" to McpJson.Arr(entries),
            "nextCursor" to next?.toMcpJson(),
            "total" to stored.size.toMcpJson(),
        )
    }

    private fun toolReadDocument(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        return mcpJsonObj(
            "id" to stored.id.toMcpJson(),
            "path" to stored.path.toMcpJson(),
            "document" to McpDocumentCodec.encode(document),
            "stats" to McpDocumentStats.of(document),
        )
    }

    private fun toolValidate(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        val target = args.string("target")?.let { McpTargets.parse(it) }
        val strict = args.bool("strict")
        val report = McpValidator.validate(document, target)
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "target" to target?.let { McpTargets.idOf(it).toMcpJson() },
            "strict" to strict.toMcpJson(),
            "valid" to report.passes(strict).toMcpJson(),
            "summary" to report.summaryJson(),
            "diagnostics" to McpJson.Arr(report.diagnostics.map { it.toJson() }),
        )
    }

    private fun toolGenerate(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        val target = McpTargets.parse(args.requiredString("target"))
        val includeContent = args.bool("includeContent", default = true)
        val backend = backends.require(target)
        val result = backend.generate(document)
        if (result.files.size > allowlist.maxGeneratedFiles) {
            throw McpException(
                McpErrorKind.LIMIT_EXCEEDED,
                "Generation produced ${result.files.size} files, over limit " +
                    allowlist.maxGeneratedFiles.toString(),
            )
        }
        val totalChars = result.files.sumOf { it.content.length }
        if (totalChars > allowlist.maxGeneratedChars) {
            throw McpException(
                McpErrorKind.LIMIT_EXCEEDED,
                "Generation produced $totalChars characters, over limit " +
                    allowlist.maxGeneratedChars.toString(),
            )
        }
        for (file in result.files) {
            if (!McpPaths.isSafeRelative(file.path)) {
                throw McpException(
                    McpErrorKind.BACKEND_UNAVAILABLE,
                    "Backend emitted unsafe path '${file.path}'",
                )
            }
        }
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "target" to McpTargets.idOf(target).toMcpJson(),
            "files" to
                McpJson.Arr(
                    result.files.map { file ->
                        mcpJsonObj(
                            "path" to file.path.toMcpJson(),
                            "bytes" to
                                file.content
                                    .toByteArray(Charsets.UTF_8)
                                    .size
                                    .toMcpJson(),
                            "checksum" to McpChecksum.ofText(file.content).toMcpJson(),
                            "content" to if (includeContent) file.content.toMcpJson() else null,
                        )
                    },
                ),
            "diagnostics" to
                McpJson.Arr(
                    result.diagnostics.map { diagnostic ->
                        mcpJsonObj(
                            "code" to diagnostic.code.toMcpJson(),
                            "severity" to diagnostic.severity.toMcpJson(),
                            "message" to diagnostic.message.toMcpJson(),
                            "nodeId" to diagnostic.nodeId?.value?.toMcpJson(),
                        )
                    },
                ),
            "losses" to mcpJsonStrings(result.losses),
        )
    }

    private fun toolDiagnose(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        val report = McpValidator.validate(document)
        val usedKinds = mutableSetOf<String>()
        var interactive = 0
        var unlabeled = 0

        fun visit(node: MtNode) {
            usedKinds += node.kind
            val info = McpValidator.kinds.firstOrNull { it.kind == node.kind }
            if (info != null && info.category in setOf("action", "input")) {
                interactive++
                if (node.textProp("label").isBlank() &&
                    node.textProp("contentDescription").isBlank()
                ) {
                    unlabeled++
                }
            }
            node.children.forEach { visit(it) }
        }
        document.screens.forEach { visit(it.root) }
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "name" to document.name.toMcpJson(),
            "valid" to report.passes(strict = false).toMcpJson(),
            "summary" to report.summaryJson(),
            "diagnostics" to McpJson.Arr(report.diagnostics.map { it.toJson() }),
            "stats" to McpDocumentStats.of(document),
            "accessibility" to
                mcpJsonObj(
                    "interactive" to interactive.toMcpJson(),
                    "unlabeled" to unlabeled.toMcpJson(),
                ),
            "targets" to
                McpJson.Arr(
                    McpTargets.all.map { info ->
                        mcpJsonObj(
                            "target" to info.id.toMcpJson(),
                            "backendRegistered" to
                                (backends.backendOrNull(info.target) != null).toMcpJson(),
                            "losses" to
                                mcpJsonStrings(
                                    McpTargets.lossesFor(info.target, usedKinds),
                                ),
                        )
                    },
                ),
            "session" to session.toJson(),
        )
    }

    private fun toolListTargets(): McpJson =
        mcpJsonObj(
            "targets" to
                McpJson.Arr(
                    McpTargets.all.map { info ->
                        info.toJson(backends.backendOrNull(info.target) != null)
                    },
                ),
        )

    private fun toolDescribeTarget(args: McpArgs): McpJson {
        val target = McpTargets.parse(args.requiredString("target"))
        return McpTargets
            .infoOf(target)
            .toJson(backends.backendOrNull(target) != null)
    }

    private fun toolStats(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "stats" to McpDocumentStats.of(document),
        )
    }

    private fun toolListScreens(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "screens" to
                McpJson.Arr(
                    document.screens.map { screen ->
                        mcpJsonObj(
                            "id" to screen.id.value.toMcpJson(),
                            "name" to screen.name.toMcpJson(),
                            "route" to screen.route.toMcpJson(),
                            "nodes" to McpDocumentStats.countNodes(screen.root).toMcpJson(),
                            "rootKind" to screen.root.kind.toMcpJson(),
                        )
                    },
                ),
        )
    }

    private fun toolSearchNodes(args: McpArgs): McpJson {
        val (stored, document) = loadDocument(args.requiredString("document"))
        val kind = args.string("kind")
        val text = args.string("text")?.lowercase()
        val prop = args.string("prop")
        val limit = args.int("limit", default = 50)
        if (kind == null && text == null && prop == null) {
            throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "search_nodes requires at least one of kind, text or prop",
            )
        }
        val matches = mutableListOf<McpJson>()
        var total = 0

        fun visit(
            node: MtNode,
            screenName: String,
            path: String,
        ) {
            val kindOk = kind == null || node.kind.equals(kind, ignoreCase = true)
            val textOk =
                text == null ||
                    node.textProp("text").lowercase().contains(text) ||
                    node.textProp("label").lowercase().contains(text)
            val propOk = prop == null || node.prop(prop) != null
            if (kindOk && textOk && propOk) {
                total++
                if (matches.size < limit) {
                    matches +=
                        mcpJsonObj(
                            "id" to node.id.value.toMcpJson(),
                            "kind" to node.kind.toMcpJson(),
                            "screen" to screenName.toMcpJson(),
                            "path" to path.toMcpJson(),
                            "text" to node.textProp("text").takeIf { it.isNotEmpty() }?.toMcpJson(),
                            "label" to node.textProp("label").takeIf { it.isNotEmpty() }?.toMcpJson(),
                            "props" to mcpJsonStrings(node.props.map { it.name }),
                        )
                }
            }
            node.children.forEachIndexed { index, child ->
                visit(child, screenName, "$path.children[$index]")
            }
        }
        for (screen in document.screens) {
            visit(screen.root, screen.name, "screens.${screen.id.value}.root")
        }
        return mcpJsonObj(
            "document" to stored.id.toMcpJson(),
            "total" to total.toMcpJson(),
            "matches" to McpJson.Arr(matches),
            "truncated" to (total > matches.size).toMcpJson(),
        )
    }

    private fun toolListKinds(args: McpArgs): McpJson {
        val category = args.string("category")
        val kinds =
            if (category == null) {
                McpValidator.kinds
            } else {
                McpValidator.kinds.filter { it.category == category }.ifEmpty {
                    throw McpException(
                        McpErrorKind.INVALID_PARAMS,
                        "Unknown category '$category'",
                        mcpJsonObj(
                            "categories" to
                                mcpJsonStrings(
                                    McpValidator.kinds
                                        .map { it.category }
                                        .distinct()
                                        .sorted(),
                                ),
                        ),
                    )
                }
            }
        return mcpJsonObj("kinds" to McpJson.Arr(kinds.map { it.toJson() }))
    }

    private fun toolExplainDiagnostic(args: McpArgs): McpJson {
        val code = args.requiredString("code")
        val info =
            McpDiagnosticCatalog.infoOf(code) ?: throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "Unknown diagnostic code '$code'",
                mcpJsonObj(
                    "knownCodes" to mcpJsonStrings(McpDiagnosticCatalog.all.map { it.code }),
                ),
            )
        return info.toJson()
    }

    private fun resourcesList(params: McpJson.Obj): McpJson {
        val cursor = params.field("cursor")?.asStringOrNull()
        val stored = store.list()
        val (page, next) = McpCursor.page(stored, cursor, allowlist.pageSize)
        return mcpJsonObj(
            "resources" to
                McpJson.Arr(
                    page.map { entry ->
                        mcpJsonObj(
                            "uri" to "lutter://documents/${entry.id}".toMcpJson(),
                            "name" to entry.id.toMcpJson(),
                            "title" to entry.path.toMcpJson(),
                            "mimeType" to "application/json".toMcpJson(),
                        )
                    },
                ),
            "nextCursor" to next?.toMcpJson(),
        )
    }

    private fun resourcesRead(params: McpJson.Obj): McpJson {
        val uri =
            params.field("uri")?.asStringOrNull()
                ?: throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "resources/read requires a uri",
                )
        val prefix = "lutter://documents/"
        if (!uri.startsWith(prefix)) {
            throw McpException(
                McpErrorKind.RESOURCE_NOT_FOUND,
                "Unknown resource uri '$uri'",
                mcpJsonObj("uri" to uri.toMcpJson()),
            )
        }
        val id = uri.removePrefix(prefix)
        val (stored, document) =
            try {
                loadDocument(id)
            } catch (error: McpException) {
                if (error.kind == McpErrorKind.DOCUMENT_NOT_FOUND) {
                    throw McpException(
                        McpErrorKind.RESOURCE_NOT_FOUND,
                        "Resource not found: $uri",
                        mcpJsonObj("uri" to uri.toMcpJson()),
                    )
                }
                throw error
            }
        return mcpJsonObj(
            "contents" to
                McpJson.Arr(
                    listOf(
                        mcpJsonObj(
                            "uri" to uri.toMcpJson(),
                            "mimeType" to "application/json".toMcpJson(),
                            "text" to McpDocumentCodec.encodeText(document).toMcpJson(),
                            "documentId" to stored.id.toMcpJson(),
                        ),
                    ),
                ),
        )
    }

    private fun resourceTemplates(): McpJson =
        mcpJsonObj(
            "resourceTemplates" to
                McpJson.Arr(
                    listOf(
                        mcpJsonObj(
                            "uriTemplate" to "lutter://documents/{id}".toMcpJson(),
                            "name" to "document".toMcpJson(),
                            "title" to "Multi-target document".toMcpJson(),
                            "description" to "One document from the store by id".toMcpJson(),
                            "mimeType" to "application/json".toMcpJson(),
                        ),
                    ),
                ),
        )

    private fun promptsList(): McpJson =
        mcpJsonObj(
            "prompts" to
                McpJson.Arr(
                    McpPrompts.all.map { prompt ->
                        mcpJsonObj(
                            "name" to prompt.name.toMcpJson(),
                            "title" to prompt.title.toMcpJson(),
                            "description" to prompt.description.toMcpJson(),
                            "arguments" to
                                McpJson.Arr(
                                    prompt.arguments.map { argument ->
                                        mcpJsonObj(
                                            "name" to argument.first.toMcpJson(),
                                            "description" to argument.second.toMcpJson(),
                                            "required" to argument.third.toMcpJson(),
                                        )
                                    },
                                ),
                        )
                    },
                ),
        )

    private fun promptsGet(params: McpJson.Obj): McpJson {
        val name =
            params.field("name")?.asStringOrNull()
                ?: throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "prompts/get requires a name",
                )
        val prompt =
            McpPrompts.find(name) ?: throw McpException(
                McpErrorKind.INVALID_PARAMS,
                "Unknown prompt '$name'",
                mcpJsonObj("knownPrompts" to mcpJsonStrings(McpPrompts.all.map { it.name })),
            )
        val arguments = params.field("arguments")?.asObjectOrEmpty() ?: emptyMap()
        for ((argumentName, _, required) in prompt.arguments) {
            if (required && arguments[argumentName]?.asStringOrNull().isNullOrBlank()) {
                throw McpException(
                    McpErrorKind.INVALID_PARAMS,
                    "Prompt '$name' requires argument '$argumentName'",
                )
            }
        }
        val values = arguments.mapValues { it.value.asStringOrNull() ?: "" }
        return mcpJsonObj(
            "description" to prompt.description.toMcpJson(),
            "messages" to
                McpJson.Arr(
                    listOf(
                        mcpJsonObj(
                            "role" to "user".toMcpJson(),
                            "content" to
                                mcpJsonObj(
                                    "type" to "text".toMcpJson(),
                                    "text" to prompt.render(values).toMcpJson(),
                                ),
                        ),
                    ),
                ),
        )
    }
}

/** One prompt template exposed by the server. */
public data class McpPrompt(
    /** Prompt name. */
    val name: String,
    /** Title. */
    val title: String,
    /** Description. */
    val description: String,
    /** Arguments as name, description, required triples. */
    val arguments: List<Triple<String, String, Boolean>>,
    /** Template with {name} placeholders. */
    val template: String,
) {
    /** Renders the template with argument values. */
    public fun render(values: Map<String, String>): String {
        var rendered = template
        for ((name, _, _) in arguments) {
            rendered = rendered.replace("{$name}", values[name] ?: "")
        }
        return rendered
    }
}

/** Prompt templates guiding agents through safe tool use. */
public object McpPrompts {
    /** Every prompt template. */
    public val all: List<McpPrompt> =
        listOf(
            McpPrompt(
                name = "validate_and_generate",
                title = "Validate then generate",
                description = "Validate a document for a target, fix errors, then generate code.",
                arguments =
                    listOf(
                        Triple("document", "Document id", true),
                        Triple("target", "Target id such as flutter", true),
                    ),
                template =
                    "Call validate_document for document {document} with target {target}. " +
                        "If it reports errors, explain each diagnostic code with explain_diagnostic " +
                        "and propose document fixes. When validation passes, call generate_code " +
                        "for {document} and {target} and summarize the generated files and losses.",
            ),
            McpPrompt(
                name = "diagnose_document",
                title = "Diagnose document health",
                description = "Run diagnose_document and explain the findings.",
                arguments =
                    listOf(
                        Triple("document", "Document id", true),
                    ),
                template =
                    "Call diagnose_document for {document}. Summarize validation, " +
                        "accessibility label coverage, backend availability and per-target losses. " +
                        "Recommend the smallest document changes that remove errors first.",
            ),
            McpPrompt(
                name = "compare_targets",
                title = "Compare generation targets",
                description = "Compare backend availability and losses across targets.",
                arguments =
                    listOf(
                        Triple("document", "Document id", true),
                    ),
                template =
                    "Call list_targets and diagnose_document for {document}. " +
                        "Compare which targets have registered backends and which kinds lose " +
                        "fidelity on each target, then recommend a target order.",
            ),
        )

    /** Finds a prompt by name, or null. */
    public fun find(name: String): McpPrompt? = all.firstOrNull { it.name == name }
}

/** FNV-1a checksum for generated files, matching the CLI manifest format. */
public object McpChecksum {
    /** Checksum of text as 16 lowercase hex digits. */
    public fun ofText(text: String): String {
        var hash = -3750763034362895579L
        for (byte in text.toByteArray(Charsets.UTF_8)) {
            hash = hash xor (byte.toLong() and 0xFF)
            hash *= 1099511628211L
        }
        return hash.toULong().toString(16).padStart(16, '0')
    }
}

/**
 * Newline-delimited stdio transport.
 *
 * Reads one JSON-RPC message per line, writes one response per line and
 * flushes after each. Blank lines are ignored. The reader and writer are
 * injected so tests can drive the transport without real stdio.
 */
public class McpStdioTransport(
    /** Server handling each message. */
    public val server: MtMcpServer,
    /** Reads the next line, or null at end of input. */
    public val readLine: () -> String?,
    /** Writes one response line without a trailing newline. */
    public val writeLine: (String) -> Unit,
) {
    /** Serves until input ends; returns the number of messages handled. */
    public fun serve(): Int {
        var handled = 0
        while (true) {
            val line = readLine() ?: break
            if (line.isBlank()) continue
            handled++
            val response = server.handle(line)
            if (response != null) writeLine(response)
        }
        return handled
    }
}

/**
 * Content-Length framed transport parser for clients that frame messages
 * with headers instead of newlines. Feed chunks with [feed]; complete
 * message bodies are returned in order.
 */
public class McpFramedTransport {
    private var buffer: String = ""

    /** Feeds a chunk and returns every complete message body now available. */
    public fun feed(chunk: String): List<String> {
        buffer += chunk
        val messages = mutableListOf<String>()
        while (true) {
            val headerEnd = buffer.indexOf("\r\n\r\n")
            if (headerEnd < 0) break
            val headers = buffer.substring(0, headerEnd)
            val length =
                parseContentLength(headers)
                    ?: throw McpException(
                        McpErrorKind.PARSE_ERROR,
                        "Missing Content-Length header in framed message",
                    )
            val bodyStart = headerEnd + 4
            if (buffer.length < bodyStart + length) break
            messages += buffer.substring(bodyStart, bodyStart + length)
            buffer = buffer.substring(bodyStart + length)
        }
        return messages
    }

    /** Bytes still buffered awaiting a complete message. */
    public fun pendingChars(): Int = buffer.length

    private fun parseContentLength(headers: String): Int? {
        for (line in headers.split("\r\n")) {
            val parts = line.split(":", limit = 2)
            if (parts.size == 2 && parts[0].trim().equals("Content-Length", ignoreCase = true)) {
                return parts[1].trim().toIntOrNull()
            }
        }
        return null
    }

    /** Frames one message body with a Content-Length header. */
    public companion object {
        /** Returns the framed form of a message body. */
        public fun frame(body: String): String = "Content-Length: ${body.toByteArray(Charsets.UTF_8).size}\r\n\r\n$body"
    }
}

/**
 * Process entry point serving MCP over stdio with an empty in-memory store.
 * Hosts embedding concrete backends construct [MtMcpServer] themselves;
 * an optional first argument names a document directory to serve.
 */
public fun main(args: Array<String>) {
    val store: McpDocumentStore =
        if (args.isNotEmpty()) {
            FileMcpDocumentStore(args[0])
        } else {
            InMemoryMcpDocumentStore()
        }
    val server = MtMcpServer(store = store)
    val reader = System.`in`.bufferedReader(Charsets.UTF_8)
    val transport =
        McpStdioTransport(
            server = server,
            readLine = { reader.readLine() },
            writeLine = { line ->
                println(line)
                System.out.flush()
            },
        )
    transport.serve()
}
