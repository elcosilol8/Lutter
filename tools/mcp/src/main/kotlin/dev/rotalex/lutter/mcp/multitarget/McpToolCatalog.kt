package dev.rotalex.lutter.mcp.multitarget

/**
 * Catalog of safe tools exposed by the multi-target MCP server.
 *
 * Every tool is read-only or generate-only: nothing writes to disk, deletes
 * data or executes commands. Arguments are declared once here and drive
 * both the advertised JSON schema and server-side validation.
 */
public object McpToolCatalog {
    /** Specification of the list_documents tool. */
    public val LIST_DOCUMENTS: McpToolSpec =
        McpToolSpec(
            name = "list_documents",
            title = "List documents",
            description =
                "Lists documents available in the store with screen and node counts. Use before " +
                    "reading or generating when the document id is unknown.",
            args =
                listOf(
                    McpArgSpec(
                        name = "cursor",
                        type = "string",
                        description = "Pagination cursor from a previous call",
                    ),
                ),
        )

    /** Specification of the read_document tool. */
    public val READ_DOCUMENT: McpToolSpec =
        McpToolSpec(
            name = "read_document",
            title = "Read document",
            description = "Reads one document and returns its full JSON encoding plus statistics.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                ),
        )

    /** Specification of the validate_document tool. */
    public val VALIDATE_DOCUMENT: McpToolSpec =
        McpToolSpec(
            name = "validate_document",
            title = "Validate document",
            description =
                "Validates a document: unknown kinds and props, required props, duplicate ids, token " +
                    "and component references, routes and target fit. Returns typed diagnostics.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                    McpArgSpec(
                        name = "target",
                        type = "string",
                        description = "Optional target id for target-fit warnings",
                    ),
                    McpArgSpec(
                        name = "strict",
                        type = "boolean",
                        description = "Treat warnings as failures",
                        default = McpJson.Bool(false),
                    ),
                ),
        )

    /** Specification of the generate_code tool. */
    public val GENERATE_CODE: McpToolSpec =
        McpToolSpec(
            name = "generate_code",
            title = "Generate code",
            description =
                "Generates code for one target with the injected backend and returns the files " +
                    "inline. Nothing is written to disk.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                    McpArgSpec(
                        name = "target",
                        type = "string",
                        description = "Target id such as flutter or compose-mp",
                        required = true,
                    ),
                    McpArgSpec(
                        name = "includeContent",
                        type = "boolean",
                        description = "Include file contents; false returns only paths and checksums",
                        default = McpJson.Bool(true),
                    ),
                ),
        )

    /** Specification of the diagnose_document tool. */
    public val DIAGNOSE_DOCUMENT: McpToolSpec =
        McpToolSpec(
            name = "diagnose_document",
            title = "Diagnose document",
            description =
                "Explains document health: validation summary, backend availability per target, " +
                    "fidelity losses and accessibility label coverage.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                ),
        )

    /** Specification of the list_targets tool. */
    public val LIST_TARGETS: McpToolSpec =
        McpToolSpec(
            name = "list_targets",
            title = "List targets",
            description = "Lists every generation target and whether a backend is registered in this server.",
        )

    /** Specification of the describe_target tool. */
    public val DESCRIBE_TARGET: McpToolSpec =
        McpToolSpec(
            name = "describe_target",
            title = "Describe target",
            description = "Describes one target: language, extensions, capabilities and limitations.",
            args =
                listOf(
                    McpArgSpec(
                        name = "target",
                        type = "string",
                        description = "Target id such as flutter",
                        required = true,
                    ),
                ),
        )

    /** Specification of the document_stats tool. */
    public val DOCUMENT_STATS: McpToolSpec =
        McpToolSpec(
            name = "document_stats",
            title = "Document statistics",
            description = "Counts screens, nodes per kind, depth, routes, components, resources and theme tokens.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                ),
        )

    /** Specification of the list_screens tool. */
    public val LIST_SCREENS: McpToolSpec =
        McpToolSpec(
            name = "list_screens",
            title = "List screens",
            description = "Lists screens with ids, names, routes and node counts.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                ),
        )

    /** Specification of the search_nodes tool. */
    public val SEARCH_NODES: McpToolSpec =
        McpToolSpec(
            name = "search_nodes",
            title = "Search nodes",
            description = "Finds nodes by kind, text substring or prop name across every screen.",
            args =
                listOf(
                    McpArgSpec(
                        name = "document",
                        type = "string",
                        description = "Document id or path in the store",
                        required = true,
                    ),
                    McpArgSpec(
                        name = "kind",
                        type = "string",
                        description = "Only nodes of this kind",
                    ),
                    McpArgSpec(
                        name = "text",
                        type = "string",
                        description = "Substring matched against text and label props",
                    ),
                    McpArgSpec(
                        name = "prop",
                        type = "string",
                        description = "Only nodes carrying this prop",
                    ),
                    McpArgSpec(
                        name = "limit",
                        type = "integer",
                        description = "Maximum matches to return",
                        minimum = 1.0,
                        maximum = 500.0,
                        default = 50.toMcpJson(),
                    ),
                ),
        )

    /** Specification of the list_kinds tool. */
    public val LIST_KINDS: McpToolSpec =
        McpToolSpec(
            name = "list_kinds",
            title = "List node kinds",
            description = "Lists node kinds the validator understands, optionally filtered by category.",
            args =
                listOf(
                    McpArgSpec(
                        name = "category",
                        type = "string",
                        description = "Category filter such as layout, input or action",
                    ),
                ),
        )

    /** Specification of the explain_diagnostic tool. */
    public val EXPLAIN_DIAGNOSTIC: McpToolSpec =
        McpToolSpec(
            name = "explain_diagnostic",
            title = "Explain diagnostic",
            description = "Explains one diagnostic code such as MT1003 with remediation.",
            args =
                listOf(
                    McpArgSpec(
                        name = "code",
                        type = "string",
                        description = "Diagnostic code",
                        required = true,
                    ),
                ),
        )

    /** Every tool specification in declaration order. */
    public val all: List<McpToolSpec> =
        listOf(
            LIST_DOCUMENTS,
            READ_DOCUMENT,
            VALIDATE_DOCUMENT,
            GENERATE_CODE,
            DIAGNOSE_DOCUMENT,
            LIST_TARGETS,
            DESCRIBE_TARGET,
            DOCUMENT_STATS,
            LIST_SCREENS,
            SEARCH_NODES,
            LIST_KINDS,
            EXPLAIN_DIAGNOSTIC,
        )

    private val byName: Map<String, McpToolSpec> = all.associateBy { it.name }

    /** Tool specification by name, or null. */
    public fun find(name: String): McpToolSpec? = byName[name]

    /** Every tool name. */
    public fun names(): List<String> = all.map { it.name }
}
