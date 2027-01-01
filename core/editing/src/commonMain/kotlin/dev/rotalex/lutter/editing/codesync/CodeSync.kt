package dev.rotalex.lutter.editing.codesync

/**
 * Mapping between a canvas node and the generated code that renders it.
 *
 * This is the synchronized-code seam: selecting a node highlights its range,
 * and selecting code reveals its node. Offsets are half-open character
 * ranges inside the generated file named by [path].
 *
 * @property nodeId stable document node identifier.
 * @property path generated file that contains the node.
 * @property start first offset of the node's generated code, inclusive.
 * @property end last offset of the node's generated code, exclusive.
 */
public data class CodeNodeRange(
    public val nodeId: String,
    public val path: String,
    public val start: Int,
    public val end: Int,
) {
    init {
        require(nodeId.isNotBlank()) { "nodeId must not be blank" }
        require(path.isNotBlank()) { "path must not be blank" }
        require(start >= 0) { "start must not be negative" }
        require(end > start) { "end must follow start" }
    }

    /** Whether [offset] lies inside this range. */
    public fun contains(offset: Int): Boolean = offset in start until end
}

/**
 * Index of [CodeNodeRange] values for one generated document set.
 *
 * Lookups return the innermost range when ranges nest, matching how a
 * canvas selection prefers the deepest node under the pointer.
 */
public class CodeSyncIndex(
    ranges: List<CodeNodeRange>,
) {
    private val ranges: List<CodeNodeRange> = ranges.toList()

    /** Range for [nodeId], or null when the node generated no code. */
    public fun rangeForNode(nodeId: String): CodeNodeRange? = ranges.firstOrNull { it.nodeId == nodeId }

    /** Innermost node whose generated code covers [offset] in [path]. */
    public fun nodeAt(
        path: String,
        offset: Int,
    ): CodeNodeRange? =
        ranges
            .filter { it.path == path && it.contains(offset) }
            .minByOrNull { it.end - it.start }
}
