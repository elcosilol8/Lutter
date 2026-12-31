package dev.rotalex.lutter.mcp.multitarget.deepening

/**
 * Response shaping for multi-target MCP tools.
 *
 * Tool results compete for a finite model context. This module shapes text, file payloads,
 * lists and tables into bounded content blocks with explicit truncation markers,
 * pagination cursors and token accounting, so nothing is silently dropped.
 *
 * Kind of one shaped content block.
 */
public enum class DeepMcpContentKind {
    /** Plain text block. */
    TEXT,

    /** JSON text block. */
    JSON,

    /** Markdown block. */
    MARKDOWN,

    /** Source code block with a language tag. */
    CODE,
}

/** One bounded block of a shaped tool response. */
public data class DeepMcpContentBlock(
    /** Block kind. */
    val kind: DeepMcpContentKind,
    /** Block text, already truncated when needed. */
    val text: String,
    /** Language tag for code blocks. */
    val language: String? = null,
    /** True when the original text was truncated. */
    val truncated: Boolean = false,
) {
    /** Estimated tokens of this block. */
    public fun estimatedTokens(): Int = DeepMcpText.estimateTokens(text)

    /** Markdown rendering with a fenced code block when applicable. */
    public fun renderMarkdown(): String =
        when (kind) {
            DeepMcpContentKind.CODE -> {
                "```" + (language ?: "") + "\n" + text + "\n```"
            }

            DeepMcpContentKind.JSON -> {
                "```json\n" + text + "\n```"
            }

            else -> {
                text
            }
        }
}

/** Shaped response with token accounting and pagination state. */
public data class DeepMcpShapedResponse(
    /** Content blocks in presentation order. */
    val blocks: List<DeepMcpContentBlock>,
    /** Estimated tokens across all blocks. */
    val totalTokens: Int,
    /** True when any content was truncated or omitted. */
    val truncated: Boolean,
    /** Items omitted entirely, for list and file shaping. */
    val omittedItems: Int,
    /** Cursor for the next page, or null when exhausted. */
    val nextCursor: String?,
) {
    /** All blocks rendered as one markdown document. */
    public fun renderMarkdown(): String = blocks.joinToString("\n\n") { it.renderMarkdown() }

    /** True when the response fits the given token budget. */
    public fun fitsBudget(budgetTokens: Int): Boolean = totalTokens <= budgetTokens
}

/** One generated file offered for response shaping. */
public data class DeepMcpFilePayload(
    /** Project relative file path. */
    val path: String,
    /** File content. */
    val content: String,
    /** Language tag derived from the backend. */
    val language: String,
) {
    /** Content size in characters. */
    val sizeChars: Int get() = content.length

    /** Estimated tokens of the content. */
    public fun estimatedTokens(): Int = DeepMcpText.estimateTokens(content)
}

/** Shapes tool output into bounded, explicitly truncated responses. */
public object DeepMcpResponseShaper {
    /** Default token budget for one tool response. */
    public const val DEFAULT_BUDGET_TOKENS: Int = 6000

    /** Characters budgeted per token when truncating by estimate. */
    private const val CHARS_PER_TOKEN: Int = 4

    /**
     * Shapes one text payload into a single block within budget.
     *
     * Truncation keeps head and tail with an omission marker, which
     * preserves both the opening context and closing summary of long
     * diagnostics or generated files.
     */
    public fun shapeText(
        text: String,
        budgetTokens: Int = DEFAULT_BUDGET_TOKENS,
        kind: DeepMcpContentKind = DeepMcpContentKind.TEXT,
        language: String? = null,
    ): DeepMcpShapedResponse {
        val maxChars = (budgetTokens * CHARS_PER_TOKEN).coerceAtLeast(0)
        val truncated = text.length > maxChars
        val shaped =
            if (truncated) {
                DeepMcpText.truncateMiddle(text, maxChars)
            } else {
                text
            }
        val block = DeepMcpContentBlock(kind, shaped, language, truncated)
        return DeepMcpShapedResponse(
            blocks = listOf(block),
            totalTokens = block.estimatedTokens(),
            truncated = truncated,
            omittedItems = 0,
            nextCursor = null,
        )
    }

    /**
     * Shapes generated files within a shared token budget.
     *
     * Files are presented in path order. While budget remains, files
     * are included whole; a file that only partially fits is truncated
     * in the middle; remaining files are listed by path and size in a
     * summary block instead of being silently dropped. With content
     * excluded, every file becomes one summary line.
     */
    public fun shapeFiles(
        files: List<DeepMcpFilePayload>,
        budgetTokens: Int = DEFAULT_BUDGET_TOKENS,
        includeContent: Boolean = true,
    ): DeepMcpShapedResponse {
        val ordered = files.sortedBy { it.path }
        if (!includeContent) {
            val lines =
                ordered.map { file ->
                    file.path + " (" + DeepMcpText.humanBytes(file.sizeChars.toLong()) +
                        ", " + file.language + ")"
                }
            val block =
                DeepMcpContentBlock(
                    DeepMcpContentKind.TEXT,
                    lines.joinToString("\n"),
                )
            return DeepMcpShapedResponse(
                blocks = listOf(block),
                totalTokens = block.estimatedTokens(),
                truncated = false,
                omittedItems = 0,
                nextCursor = null,
            )
        }
        val blocks = mutableListOf<DeepMcpContentBlock>()
        val omitted = mutableListOf<DeepMcpFilePayload>()
        var remaining = budgetTokens
        var truncated = false
        for (file in ordered) {
            val cost = file.estimatedTokens() + 8
            when {
                cost <= remaining -> {
                    blocks +=
                        DeepMcpContentBlock(
                            kind = DeepMcpContentKind.CODE,
                            text = "File: " + file.path + "\n" + file.content,
                            language = file.language,
                        )
                    remaining -= cost
                }

                remaining >= 64 && omitted.isEmpty() -> {
                    val maxChars = (remaining - 8) * CHARS_PER_TOKEN
                    val header = "File: " + file.path + "\n"
                    val body =
                        DeepMcpText.truncateMiddle(
                            file.content,
                            (maxChars - header.length).coerceAtLeast(0),
                        )
                    blocks +=
                        DeepMcpContentBlock(
                            kind = DeepMcpContentKind.CODE,
                            text = header + body,
                            language = file.language,
                            truncated = true,
                        )
                    truncated = true
                    remaining = 0
                }

                else -> {
                    omitted += file
                }
            }
        }
        if (omitted.isNotEmpty()) {
            truncated = true
            val lines = mutableListOf<String>()
            lines += "Omitted " + DeepMcpText.pluralizeFiles(omitted.size) +
                " to stay within the response budget:"
            for (file in omitted) {
                lines += "- " + file.path + " (" +
                    DeepMcpText.humanBytes(file.sizeChars.toLong()) + ")"
            }
            blocks +=
                DeepMcpContentBlock(
                    DeepMcpContentKind.TEXT,
                    lines.joinToString("\n"),
                )
        }
        return DeepMcpShapedResponse(
            blocks = blocks,
            totalTokens = blocks.sumOf { it.estimatedTokens() },
            truncated = truncated,
            omittedItems = omitted.size,
            nextCursor = null,
        )
    }

    /**
     * Shapes one page of a list with an opaque continuation cursor.
     *
     * Invalid cursors restart from the beginning and are flagged in a
     * leading note block, so a stale cursor never fails the call.
     */
    public fun shapeList(
        items: List<String>,
        pageSize: Int,
        cursor: String? = null,
        title: String? = null,
    ): DeepMcpShapedResponse {
        val safePageSize = pageSize.coerceAtLeast(1)
        var offset = 0
        var cursorInvalid = false
        if (cursor != null) {
            val decoded = DeepMcpText.cursorDecode(cursor)
            if (decoded == null || decoded > items.size) {
                cursorInvalid = true
            } else {
                offset = decoded
            }
        }
        val page = items.drop(offset).take(safePageSize)
        val nextOffset = offset + page.size
        val nextCursor =
            if (nextOffset < items.size) {
                DeepMcpText.cursorEncode(nextOffset)
            } else {
                null
            }
        val blocks = mutableListOf<DeepMcpContentBlock>()
        if (cursorInvalid) {
            blocks +=
                DeepMcpContentBlock(
                    DeepMcpContentKind.TEXT,
                    "Note: the supplied cursor was invalid; showing the first page.",
                )
        }
        val lines = mutableListOf<String>()
        if (title != null) lines += title
        lines += "Showing " + page.size + " of " + items.size +
            " items (offset " + offset + ")"
        lines += page.map { "- " + it }
        if (nextCursor != null) lines += "Next cursor: " + nextCursor
        blocks += DeepMcpContentBlock(DeepMcpContentKind.TEXT, lines.joinToString("\n"))
        return DeepMcpShapedResponse(
            blocks = blocks,
            totalTokens = blocks.sumOf { it.estimatedTokens() },
            truncated = nextCursor != null,
            omittedItems = items.size - nextOffset,
            nextCursor = nextCursor,
        )
    }

    /** Shapes rows as a markdown table capped at a row limit. */
    public fun shapeTable(
        headers: List<String>,
        rows: List<List<String>>,
        maxRows: Int,
    ): DeepMcpShapedResponse {
        val safeMax = maxRows.coerceAtLeast(0)
        val shown = rows.take(safeMax)
        val lines = mutableListOf<String>()
        lines += "| " + headers.joinToString(" | ") { escapeCell(it) } + " |"
        lines += "| " + headers.joinToString(" | ") { "---" } + " |"
        for (row in shown) {
            val cells =
                headers.indices.map { index ->
                    escapeCell(row.getOrElse(index) { "" })
                }
            lines += "| " + cells.joinToString(" | ") + " |"
        }
        val omitted = rows.size - shown.size
        if (omitted > 0) {
            lines += ""
            lines += "Omitted " + omitted + " more rows."
        }
        val block =
            DeepMcpContentBlock(
                DeepMcpContentKind.MARKDOWN,
                lines.joinToString("\n"),
            )
        return DeepMcpShapedResponse(
            blocks = listOf(block),
            totalTokens = block.estimatedTokens(),
            truncated = omitted > 0,
            omittedItems = omitted,
            nextCursor = null,
        )
    }

    /** Shapes a key value map as sorted aligned lines with redaction. */
    public fun shapeMap(
        values: Map<String, String>,
        title: String? = null,
    ): DeepMcpShapedResponse {
        val pairs =
            values.entries
                .sortedBy { it.key }
                .map { it.key to DeepMcpText.redactSecrets(it.value) }
        val text =
            buildString {
                if (title != null) append(title).append("\n")
                append(DeepMcpText.keyValues(pairs))
            }
        val block = DeepMcpContentBlock(DeepMcpContentKind.TEXT, text)
        return DeepMcpShapedResponse(
            blocks = listOf(block),
            totalTokens = block.estimatedTokens(),
            truncated = false,
            omittedItems = 0,
            nextCursor = null,
        )
    }

    /** Shapes an error with a stable code and an actionable hint. */
    public fun shapeError(
        code: String,
        message: String,
        hint: String?,
    ): DeepMcpShapedResponse {
        val lines = mutableListOf<String>()
        lines += "Error [" + code + "]: " + DeepMcpText.redactSecrets(message)
        if (!hint.isNullOrBlank()) lines += "Hint: " + hint
        val block = DeepMcpContentBlock(DeepMcpContentKind.TEXT, lines.joinToString("\n"))
        return DeepMcpShapedResponse(
            blocks = listOf(block),
            totalTokens = block.estimatedTokens(),
            truncated = false,
            omittedItems = 0,
            nextCursor = null,
        )
    }

    private fun escapeCell(text: String): String = text.replace("|", "\\|").replace("\n", " ")
}

/** File count phrase used in omission summaries. */
public fun DeepMcpText.pluralizeFiles(count: Int): String = count.toString() + if (count == 1) " file" else " files"

/**
 * Tracks token consumption across a sequence of tool responses.
 *
 * Recording returns false once the budget would be exceeded, letting
 * callers switch to summary shaping before context runs out.
 */
public class DeepMcpBudgetTracker(
    /** Total token budget for the tracked sequence. */
    public val limitTokens: Int,
) {
    /** Tokens recorded so far. */
    public var usedTokens: Int = 0
        private set

    /** Responses recorded so far. */
    public var responseCount: Int = 0
        private set

    /** Tokens still available. */
    public fun remainingTokens(): Int = (limitTokens - usedTokens).coerceAtLeast(0)

    /** Fraction of the budget consumed, between 0.0 and 1.0. */
    public fun fractionUsed(): Double =
        if (limitTokens <= 0) {
            1.0
        } else {
            (usedTokens.toDouble() / limitTokens.toDouble()).coerceIn(0.0, 1.0)
        }

    /** True when recording the text would exceed the budget. */
    public fun wouldExceed(text: String): Boolean = usedTokens + DeepMcpText.estimateTokens(text) > limitTokens

    /** Records one response; false when it exceeds the budget. */
    public fun record(response: DeepMcpShapedResponse): Boolean {
        if (usedTokens + response.totalTokens > limitTokens) return false
        usedTokens += response.totalTokens
        responseCount++
        return true
    }

    /** Records raw text; false when it exceeds the budget. */
    public fun recordText(text: String): Boolean {
        val cost = DeepMcpText.estimateTokens(text)
        if (usedTokens + cost > limitTokens) return false
        usedTokens += cost
        responseCount++
        return true
    }

    /** Resets consumption to zero. */
    public fun reset() {
        usedTokens = 0
        responseCount = 0
    }
}
