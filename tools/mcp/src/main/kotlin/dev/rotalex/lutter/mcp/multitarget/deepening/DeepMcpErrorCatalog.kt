package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Error taxonomy for deepening MCP tools.
 *
 * Each error carries a JSON-RPC code, an HTTP equivalent and whether retrying can help, so
 * clients react programmatically instead of parsing message text.
 *
 * Category of a error definition.
 */
public enum class DeepMcpErrorCategory(
    /** Human readable category label. */
    public val label: String,
) {
    /** Malformed requests and unknown methods. */
    PROTOCOL("Protocol"),

    /** Arguments that fail schema checks. */
    VALIDATION("Validation"),

    /** Missing or undecodable documents. */
    DOCUMENT("Document"),

    /** Unavailable generation backends. */
    BACKEND("Backend"),

    /** Size, rate and budget limits. */
    LIMITS("Limits"),

    ;

    /** Lowercase hyphenated category identifier. */
    public fun slug(): String = name.lowercase().replace('_', '-')
}

/**
 * One MCP error definition.
 */
public data class DeepMcpErrorEntry(
    /** Stable kebab-case identifier. */
    val id: String,
    /** Display title. */
    val title: String,
    /** Category this entry belongs to. */
    val category: DeepMcpErrorCategory,
    /** One sentence summary. */
    val summary: String,
    /** Searchable tags. */
    val tags: List<String>,
    /** JSON-RPC error code. */
    val rpcCode: Int,
    /** True when retrying may succeed. */
    val retryable: Boolean,
    /** Equivalent HTTP status for HTTP transport. */
    val httpStatus: Int,
    /** Recommended client reaction. */
    val clientAction: String,
) {
    /** Searchable lowercase text built from every text field. */
    public fun searchText(): String =
        (
            id + " " + title + " " + summary + " " + tags.joinToString(" ") +
                " " + category.label
        ).lowercase()

    /** True when the entry carries the given tag, ignoring case. */
    public fun hasTag(tag: String): Boolean = tags.any { it.equals(tag, ignoreCase = true) }
}

/**
 * Aggregate statistics over error definitions.
 */
public data class DeepMcpErrorStats(
    /** Total number of entries. */
    val total: Int,
    /** Entries per category. */
    val categoryCounts: Map<DeepMcpErrorCategory, Int>,
    /** Sum of rpcCode over every entry. */
    val numericTotal: Double,
    /** Average of rpcCode. */
    val numericAverage: Double,
    /** Smallest rpcCode value. */
    val numericMin: Double,
    /** Largest rpcCode value. */
    val numericMax: Double,
    /** Entries where retryable is true. */
    val flaggedCount: Int,
    /** Number of distinct tags. */
    val distinctTags: Int,
    /** Most frequent tags with counts. */
    val topTags: List<Pair<String, Int>>,
)

/**
 * Catalog of MCP errors with retry metadata.
 */
public object DeepMcpErrorCatalog {
    /** Every error definition entry, in catalog order. */
    public val entries: List<DeepMcpErrorEntry> =
        listOf(
            DeepMcpErrorEntry(
                id = "parse-error",
                title = "Parse Error",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Request body is not valid JSON and cannot be processed.",
                tags = listOf("json", "parse", "malformed"),
                rpcCode = -32700,
                retryable = false,
                httpStatus = 400,
                clientAction = "fix-request",
            ),
            DeepMcpErrorEntry(
                id = "invalid-request",
                title = "Invalid Request",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Request object misses required JSON-RPC members.",
                tags = listOf("request", "shape", "protocol"),
                rpcCode = -32600,
                retryable = false,
                httpStatus = 400,
                clientAction = "fix-request",
            ),
            DeepMcpErrorEntry(
                id = "method-not-found",
                title = "Method Not Found",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Method is unknown or not allowlisted on this server.",
                tags = listOf("method", "unknown", "allowlist"),
                rpcCode = -32601,
                retryable = false,
                httpStatus = 404,
                clientAction = "list-tools",
            ),
            DeepMcpErrorEntry(
                id = "invalid-params",
                title = "Invalid Params",
                category = DeepMcpErrorCategory.VALIDATION,
                summary = "Parameters fail the declared tool schema validation.",
                tags = listOf("params", "schema", "validation"),
                rpcCode = -32602,
                retryable = false,
                httpStatus = 422,
                clientAction = "fix-arguments",
            ),
            DeepMcpErrorEntry(
                id = "internal-error",
                title = "Internal Error",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Unexpected server failure while handling the request.",
                tags = listOf("internal", "server", "failure"),
                rpcCode = -32603,
                retryable = true,
                httpStatus = 500,
                clientAction = "retry",
            ),
            DeepMcpErrorEntry(
                id = "tool-not-found",
                title = "Tool Not Found",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Tool name is unknown or not allowlisted for this session.",
                tags = listOf("tool", "unknown", "allowlist"),
                rpcCode = -32001,
                retryable = false,
                httpStatus = 404,
                clientAction = "list-tools",
            ),
            DeepMcpErrorEntry(
                id = "document-not-found",
                title = "Document Not Found",
                category = DeepMcpErrorCategory.DOCUMENT,
                summary = "Document id or path does not exist in the store.",
                tags = listOf("document", "missing", "store"),
                rpcCode = -32002,
                retryable = false,
                httpStatus = 404,
                clientAction = "list-documents",
            ),
            DeepMcpErrorEntry(
                id = "document-invalid",
                title = "Document Invalid",
                category = DeepMcpErrorCategory.DOCUMENT,
                summary = "Document exists but cannot be decoded into the model.",
                tags = listOf("document", "decode", "invalid"),
                rpcCode = -32003,
                retryable = false,
                httpStatus = 422,
                clientAction = "validate-document",
            ),
            DeepMcpErrorEntry(
                id = "path-not-allowed",
                title = "Path Not Allowed",
                category = DeepMcpErrorCategory.DOCUMENT,
                summary = "Path escapes the allowlisted document roots.",
                tags = listOf("path", "allowlist", "security"),
                rpcCode = -32004,
                retryable = false,
                httpStatus = 403,
                clientAction = "use-allowed-path",
            ),
            DeepMcpErrorEntry(
                id = "backend-unavailable",
                title = "Backend Unavailable",
                category = DeepMcpErrorCategory.BACKEND,
                summary = "No backend is registered for the requested target.",
                tags = listOf("backend", "target", "missing"),
                rpcCode = -32005,
                retryable = false,
                httpStatus = 503,
                clientAction = "list-targets",
            ),
            DeepMcpErrorEntry(
                id = "limit-exceeded",
                title = "Limit Exceeded",
                category = DeepMcpErrorCategory.LIMITS,
                summary = "Request exceeds a configured size or count limit.",
                tags = listOf("limit", "size", "count"),
                rpcCode = -32006,
                retryable = false,
                httpStatus = 413,
                clientAction = "reduce-request",
            ),
            DeepMcpErrorEntry(
                id = "not-initialized",
                title = "Not Initialized",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Server used before the initialize handshake completed.",
                tags = listOf("initialize", "handshake", "session"),
                rpcCode = -32007,
                retryable = true,
                httpStatus = 409,
                clientAction = "initialize",
            ),
            DeepMcpErrorEntry(
                id = "resource-not-found",
                title = "Resource Not Found",
                category = DeepMcpErrorCategory.DOCUMENT,
                summary = "Resource uri is unknown to this server.",
                tags = listOf("resource", "uri", "missing"),
                rpcCode = -32008,
                retryable = false,
                httpStatus = 404,
                clientAction = "list-resources",
            ),
            DeepMcpErrorEntry(
                id = "unknown-target",
                title = "Unknown Target",
                category = DeepMcpErrorCategory.VALIDATION,
                summary = "Target slug is not one of the known generation targets.",
                tags = listOf("target", "slug", "unknown"),
                rpcCode = -32009,
                retryable = false,
                httpStatus = 422,
                clientAction = "list-targets",
            ),
            DeepMcpErrorEntry(
                id = "unknown-screen",
                title = "Unknown Screen",
                category = DeepMcpErrorCategory.DOCUMENT,
                summary = "Screen id does not exist in the requested document.",
                tags = listOf("screen", "missing", "document"),
                rpcCode = -32010,
                retryable = false,
                httpStatus = 404,
                clientAction = "list-screens",
            ),
            DeepMcpErrorEntry(
                id = "unknown-diagnostic",
                title = "Unknown Diagnostic",
                category = DeepMcpErrorCategory.VALIDATION,
                summary = "Diagnostic code is not present in the catalog.",
                tags = listOf("diagnostic", "code", "unknown"),
                rpcCode = -32011,
                retryable = false,
                httpStatus = 422,
                clientAction = "list-diagnostics",
            ),
            DeepMcpErrorEntry(
                id = "rate-limited",
                title = "Rate Limited",
                category = DeepMcpErrorCategory.LIMITS,
                summary = "Tool call rate exceeded the sliding window budget.",
                tags = listOf("rate", "window", "budget"),
                rpcCode = -32012,
                retryable = true,
                httpStatus = 429,
                clientAction = "wait-and-retry",
            ),
            DeepMcpErrorEntry(
                id = "budget-exhausted",
                title = "Budget Exhausted",
                category = DeepMcpErrorCategory.LIMITS,
                summary = "Session token budget is exhausted for further calls.",
                tags = listOf("budget", "tokens", "session"),
                rpcCode = -32013,
                retryable = false,
                httpStatus = 429,
                clientAction = "start-new-session",
            ),
            DeepMcpErrorEntry(
                id = "response-too-large",
                title = "Response Too Large",
                category = DeepMcpErrorCategory.LIMITS,
                summary = "Shaped response still exceeds the maximum response size.",
                tags = listOf("response", "size", "truncation"),
                rpcCode = -32014,
                retryable = false,
                httpStatus = 413,
                clientAction = "request-summary",
            ),
            DeepMcpErrorEntry(
                id = "cursor-invalid",
                title = "Cursor Invalid",
                category = DeepMcpErrorCategory.VALIDATION,
                summary = "Pagination cursor is malformed or stale.",
                tags = listOf("cursor", "pagination", "stale"),
                rpcCode = -32015,
                retryable = false,
                httpStatus = 422,
                clientAction = "restart-pagination",
            ),
            DeepMcpErrorEntry(
                id = "generation-failed",
                title = "Generation Failed",
                category = DeepMcpErrorCategory.BACKEND,
                summary = "Backend generation failed for the document and target.",
                tags = listOf("generation", "backend", "failure"),
                rpcCode = -32016,
                retryable = true,
                httpStatus = 500,
                clientAction = "validate-document",
            ),
            DeepMcpErrorEntry(
                id = "validation-failed",
                title = "Validation Failed",
                category = DeepMcpErrorCategory.VALIDATION,
                summary = "Document validation produced errors that block generation.",
                tags = listOf("validation", "errors", "blocked"),
                rpcCode = -32017,
                retryable = false,
                httpStatus = 422,
                clientAction = "fix-document",
            ),
            DeepMcpErrorEntry(
                id = "timeout",
                title = "Operation Timeout",
                category = DeepMcpErrorCategory.BACKEND,
                summary = "Operation exceeded its configured timeout budget.",
                tags = listOf("timeout", "deadline", "slow"),
                rpcCode = -32018,
                retryable = true,
                httpStatus = 504,
                clientAction = "retry-smaller",
            ),
            DeepMcpErrorEntry(
                id = "session-closed",
                title = "Session Closed",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Session was closed and no longer accepts calls.",
                tags = listOf("session", "closed", "lifecycle"),
                rpcCode = -32019,
                retryable = false,
                httpStatus = 409,
                clientAction = "reconnect",
            ),
            DeepMcpErrorEntry(
                id = "conflict",
                title = "State Conflict",
                category = DeepMcpErrorCategory.BACKEND,
                summary = "Operation conflicts with current server state.",
                tags = listOf("conflict", "state", "concurrent"),
                rpcCode = -32020,
                retryable = true,
                httpStatus = 409,
                clientAction = "refresh-state",
            ),
            DeepMcpErrorEntry(
                id = "unsupported-version",
                title = "Unsupported Version",
                category = DeepMcpErrorCategory.PROTOCOL,
                summary = "Protocol version requested is not supported by this server.",
                tags = listOf("version", "protocol", "negotiation"),
                rpcCode = -32021,
                retryable = false,
                httpStatus = 400,
                clientAction = "negotiate-version",
            ),
        )

    /** Entry with the given id, or null when unknown. */
    public fun byId(id: String): DeepMcpErrorEntry? = entries.firstOrNull { it.id == id }

    /** Entry with the given id; throws when unknown. */
    public fun requireById(id: String): DeepMcpErrorEntry =
        byId(id) ?: throw IllegalArgumentException("Unknown error definition id: " + id)

    /** Entry whose title matches exactly, ignoring case, or null. */
    public fun byTitle(title: String): DeepMcpErrorEntry? =
        entries.firstOrNull { it.title.equals(title.trim(), ignoreCase = true) }

    /** Entries in one category, in catalog order. */
    public fun byCategory(category: DeepMcpErrorCategory): List<DeepMcpErrorEntry> =
        entries.filter { it.category == category }

    /** Number of entries per category, including empty categories. */
    public fun countsByCategory(): Map<DeepMcpErrorCategory, Int> =
        DeepMcpErrorCategory.entries.associateWith { category -> entries.count { it.category == category } }

    /** Entries carrying the given tag, ignoring case. */
    public fun withTag(tag: String): List<DeepMcpErrorEntry> = entries.filter { it.hasTag(tag) }

    /** Every distinct tag, sorted alphabetically. */
    public fun allTags(): List<String> = entries.flatMap { it.tags }.distinct().sorted()

    /** Tag to entry ids index, with ids in catalog order. */
    public fun tagIndex(): Map<String, List<String>> {
        val index = mutableMapOf<String, MutableList<String>>()
        for (entry in entries) {
            for (tag in entry.tags) {
                index.getOrPut(tag) { mutableListOf() } += entry.id
            }
        }
        return index.mapValues { it.value.toList() }
    }

    /**
     * Ranked full text search over id, title, summary, tags and category.
     *
     * Every query token must match somewhere; title hits weigh most, then
     * id, tags, category and summary. Ties break by title for determinism.
     */
    public fun search(
        query: String,
        limit: Int = 20,
    ): List<DeepMcpErrorEntry> {
        val tokens = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty() || limit <= 0) return emptyList()
        val scored = mutableListOf<Pair<DeepMcpErrorEntry, Int>>()
        for (entry in entries) {
            var score = 0
            var matched = true
            for (token in tokens) {
                val tokenScore =
                    when {
                        entry.title.lowercase().contains(token) -> 5

                        entry.id.contains(token) -> 4

                        entry.tags.any { it.contains(token) } -> 3

                        entry.category.label
                            .lowercase()
                            .contains(token) -> 2

                        entry.summary.lowercase().contains(token) -> 1

                        else -> 0
                    }
                if (tokenScore == 0) {
                    matched = false
                    break
                }
                score += tokenScore
            }
            if (matched) {
                if (entry.title.equals(query.trim(), ignoreCase = true)) score += 10
                scored += entry to score
            }
        }
        return scored
            .sortedWith(compareByDescending<Pair<DeepMcpErrorEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Closest entries to a possibly mistyped id or title, by edit distance. */
    public fun suggest(
        text: String,
        limit: Int = 5,
    ): List<DeepMcpErrorEntry> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty() || limit <= 0) return emptyList()
        return entries
            .map { entry ->
                val distance =
                    minOf(
                        DeepMcpText.levenshtein(needle, entry.id),
                        DeepMcpText.levenshtein(needle, entry.title.lowercase()),
                    )
                entry to distance
            }.sortedWith(compareBy<Pair<DeepMcpErrorEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** Entries sorted by title, ignoring case. */
    public fun sortedByTitle(): List<DeepMcpErrorEntry> = entries.sortedBy { it.title.lowercase() }

    /** Entries sorted by rpcCode; descending by default. */
    public fun sortedByRpcCode(descending: Boolean = true): List<DeepMcpErrorEntry> =
        if (descending) {
            entries.sortedWith(compareByDescending<DeepMcpErrorEntry> { it.rpcCode }.thenBy { it.title })
        } else {
            entries.sortedWith(compareBy<DeepMcpErrorEntry> { it.rpcCode }.thenBy { it.title })
        }

    /** Highest rpcCode entries, at most limit of them. */
    public fun topByRpcCode(limit: Int): List<DeepMcpErrorEntry> =
        if (limit <= 0) emptyList() else sortedByRpcCode().take(limit)

    /** Entries where retryable is true. */
    public fun retryableErrors(): List<DeepMcpErrorEntry> = entries.filter { it.retryable }

    /**
     * Entries related to the given one through shared tags and category.
     *
     * Shared tags weigh two points each and a shared category three; the
     * entry itself and unrelated entries are excluded.
     */
    public fun related(
        id: String,
        limit: Int = 5,
    ): List<DeepMcpErrorEntry> {
        val base = byId(id) ?: return emptyList()
        if (limit <= 0) return emptyList()
        return entries
            .filter { it.id != base.id }
            .map { other ->
                val shared = other.tags.count { tag -> base.tags.any { it.equals(tag, ignoreCase = true) } }
                val score = shared * 2 + if (other.category == base.category) 3 else 0
                other to score
            }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<DeepMcpErrorEntry, Int>> { it.second }.thenBy { it.first.title })
            .take(limit)
            .map { it.first }
    }

    /** One page of entries in catalog order; empty when out of range. */
    public fun page(
        pageIndex: Int,
        pageSize: Int,
    ): List<DeepMcpErrorEntry> {
        if (pageIndex < 0 || pageSize <= 0) return emptyList()
        val from = pageIndex * pageSize
        if (from >= entries.size) return emptyList()
        return entries.subList(from, minOf(entries.size, from + pageSize))
    }

    /** Number of pages needed for the given page size. */
    public fun pageCount(pageSize: Int): Int = if (pageSize <= 0) 0 else (entries.size + pageSize - 1) / pageSize

    /** Aggregate statistics over the whole catalog. */
    public fun stats(): DeepMcpErrorStats {
        val values = entries.map { it.rpcCode.toDouble() }
        val tagCounts = entries.flatMap { it.tags }.groupingBy { it }.eachCount()
        return DeepMcpErrorStats(
            total = entries.size,
            categoryCounts = countsByCategory(),
            numericTotal = values.sum(),
            numericAverage = if (values.isEmpty()) 0.0 else values.average(),
            numericMin = values.minOrNull() ?: 0.0,
            numericMax = values.maxOrNull() ?: 0.0,
            flaggedCount = entries.count { it.retryable },
            distinctTags = tagCounts.size,
            topTags =
                tagCounts.entries
                    .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                    .take(8)
                    .map { it.key to it.value },
        )
    }

    /**
     * Integrity problems in the catalog data itself.
     *
     * Checks blank and duplicate ids and titles, id shape, tag hygiene,
     * summary length and the declared rpcCode range.
     */
    public fun validate(): List<String> {
        val problems = mutableListOf<String>()
        val idPattern = Regex("^[a-z0-9][a-z0-9-]*$")
        val seenIds = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        for (entry in entries) {
            if (!idPattern.matches(entry.id)) problems += "Bad id shape: " + entry.id
            if (!seenIds.add(entry.id)) problems += "Duplicate id: " + entry.id
            if (!seenTitles.add(entry.title.lowercase())) {
                problems += "Duplicate title: " + entry.title
            }
            if (entry.summary.length < 24) problems += "Summary too short: " + entry.id
            if (entry.tags.isEmpty()) problems += "No tags: " + entry.id
            if (entry.tags.size != entry.tags.distinct().size) {
                problems += "Duplicate tags: " + entry.id
            }
            if (entry.tags.any { it.isBlank() || it != it.lowercase() }) {
                problems += "Tags must be lowercase and non-blank: " + entry.id
            }
            val value = entry.rpcCode.toDouble()
            if (value < -33000.0 || value > -31000.0) {
                problems += "rpcCode out of range for " + entry.id + ": " + value
            }
        }
        for (category in DeepMcpErrorCategory.entries) {
            if (entries.none { it.category == category }) {
                problems += "Empty category: " + category.label
            }
        }
        return problems
    }

    /** Markdown table of every entry, one row per entry. */
    public fun renderMarkdown(): String {
        val lines = mutableListOf<String>()
        lines += "| Id | Title | Category | RpcCode | Tags |"
        lines += "| --- | --- | --- | --- | --- |"
        for (entry in entries) {
            lines += "| " + entry.id + " | " + escapeCell(entry.title) + " | " +
                entry.category.label + " | " + entry.rpcCode + " | " +
                entry.tags.joinToString(", ") + " |"
        }
        return lines.joinToString("\n")
    }

    /** Plain text listing grouped by category, for terminal output. */
    public fun renderPlain(): String {
        val lines = mutableListOf<String>()
        for (category in DeepMcpErrorCategory.entries) {
            val inCategory = byCategory(category)
            if (inCategory.isEmpty()) continue
            lines += category.label + " (" + inCategory.size + ")"
            for (entry in inCategory) {
                val marker = if (entry.retryable) " *" else ""
                lines += "  " + entry.id + " - " + entry.title + marker
                lines += "      " + entry.summary
            }
        }
        return lines.joinToString("\n")
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}
