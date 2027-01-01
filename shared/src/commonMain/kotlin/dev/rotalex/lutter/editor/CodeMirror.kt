package dev.rotalex.lutter.editor

import dev.rotalex.lutter.codegen.EmitSpan
import dev.rotalex.lutter.codegen.TracedFile
import dev.rotalex.lutter.model.ids.NodeId

/**
 * What the code pane shows: one generated file, its lines, and the lines the selection owns.
 *
 * ### Why a value, and not the raw trace
 *
 * The pane's two decisions are "which file" and "which lines", and both are answers about the
 * document rather than about the screen — so they are made here, in a function with no window in
 * it, and the composable is left with a list of strings and one tinted range. A pane that looked
 * the range up while drawing would be untestable without a renderer, and the failure it would hide
 * — highlighting the wrong lines because the arithmetic drifted — is exactly the one the trace
 * exists to prevent (D43).
 *
 * ### Why the lines are pre-split
 *
 * The pane scrolls by line and a `LazyColumn` composes by index, so the split is part of the
 * answer rather than a formatting detail: `lineOf` in the generator counts newlines, and the pane
 * must count them the same way or the scroll lands one line off. Doing it once, here, is what keeps
 * the two counts from disagreeing.
 *
 * [highlight] is zero-based and inclusive because that is what a list index is; the generator's own
 * `lineOf` is one-based because that is what a person reads. Converting once, at the boundary, is
 * cheaper than remembering which of the two a given call returns.
 */
internal data class CodeMirror(
    /** The generated file these lines are, as the generator named it: `screens/HomeScreen.kt`. */
    val path: String,
    /** The file's lines, in order, without the trailing empty line a final newline would add. */
    val lines: List<String>,
    /** The lines the selected node occupies, or null when nothing is selected or nothing traced. */
    val highlight: IntRange?,
    /**
     * The node a click on each line selects, parallel to [lines]; null where no node owns the line.
     *
     * The inverse of [highlight], from the same spans: highlight answers "where is the selection",
     * this answers "what would selecting here mean", so the two directions can never disagree
     * about which lines a node owns.
     */
    val lineNodes: List<NodeId?> = emptyList(),
) {
    /**
     * Where the pane anchors: the line it scrolls to the top.
     *
     * Two lines above the range when the file has them, so the call is read in context — a
     * highlighted line pinned to the very top edge reads as if the function began there.
     */
    val anchor: Int get() = maxOf(0, (highlight?.first ?: 0) - CONTEXT_LINES)

    private companion object {
        /** How many lines of the enclosing function stay visible above the selection. */
        const val CONTEXT_LINES: Int = 2
    }
}

/**
 * The file that emits [selected], with its lines and the range that node owns.
 *
 * Three answers, in the order they matter:
 *
 * 1. **The file that holds the node.** A page is one file and a node belongs to exactly one of
 * them, so the search is over the trace and never over the text — the file whose spans name the
 * node is the file, whatever its path happens to be.
 * 2. **The first file, when the selection names no node.** A node the generator did not trace (a
 * slot outlet with no box of its own) or no selection at all still leaves something to read: the
 * trace's first file is the entry point the generator planned first, and showing it beats an
 * empty pane that looks like a failure.
 * 3. **Null only when nothing was generated.** A refused document has no files, which is a fact the
 * pane says in words rather than an empty list it draws as a blank.
 */
internal fun codeMirror(
    traces: List<TracedFile>,
    selected: NodeId?,
): CodeMirror? {
    if (traces.isEmpty()) return null
    val chosen: TracedFile =
        selected
            ?.let { node -> traces.firstOrNull { it.spanOf(node) != null } }
            ?: traces.first()
    return mirrorOf(chosen, selected)
}

/** [chosen] as a mirror, with [selected]'s range tinted and every line's node resolved. */
private fun mirrorOf(
    chosen: TracedFile,
    selected: NodeId?,
): CodeMirror {
    val span: EmitSpan? = selected?.let { chosen.spanOf(it) }
    return CodeMirror(
        path = chosen.path,
        lines = linesOf(chosen.text),
        highlight = span?.let { lineRange(chosen.text, it) },
        lineNodes = codeLineNodes(chosen),
    )
}

/**
 * The node each line of [trace] belongs to, parallel to the file's lines.
 *
 * A line belongs to the innermost span that touches it — the same answer
 * [TracedFile.nodeAt] gives for a character, widened to the line a reader clicks. Innermost is
 * what makes the inverse direction agree with the canvas: a `Text` call inside a `Column` selects
 * the text, not the column that also covers the line, while the column's own opening, argument,
 * and closing lines select the column. A line no span touches — the package, the imports, the
 * function around the calls — belongs to no node and selects nothing, rather than clearing a
 * selection the reader made on the canvas by clicking boilerplate.
 *
 * Resolved by painting each span over the lines it covers and keeping the smallest span per
 * line, so the cost is the spans' line coverage rather than lines times spans on a long file.
 */
internal fun codeLineNodes(trace: TracedFile): List<NodeId?> {
    val starts: List<Int> = lineStarts(trace.text)
    val owners: MutableList<NodeId?> = MutableList(starts.size) { null }
    val smallest: IntArray = IntArray(starts.size) { Int.MAX_VALUE }
    for (span in trace.spans) {
        if (span.end <= span.start) continue
        val first: Int = lineIndexAt(starts, span.start)
        val last: Int = lineIndexAt(starts, span.end - 1)
        for (line in first..last) {
            if (span.length < smallest[line]) {
                smallest[line] = span.length
                owners[line] = span.nodeId
            }
        }
    }
    return owners
}

/** The offset each line of [text] starts at, counted the way [linesOf] splits it. */
private fun lineStarts(text: String): List<Int> {
    val starts: MutableList<Int> = mutableListOf(0)
    for (index in text.indices) {
        if (text[index] == '\n') starts += index + 1
    }
    if (text.endsWith("\n")) starts.removeAt(starts.lastIndex)
    return starts
}

/** The zero-based line [offset] falls on, given each line's start offset. */
private fun lineIndexAt(
    starts: List<Int>,
    offset: Int,
): Int {
    val found: Int = starts.binarySearch(offset)
    return if (found >= 0) found else -found - 2
}

/** [text] split into lines, with the final newline not inventing an empty line at the end. */
private fun linesOf(text: String): List<String> = text.removeSuffix("\n").split("\n")

/** The zero-based, inclusive lines [span] covers — a call that wraps covers more than one. */
private fun lineRange(
    text: String,
    span: EmitSpan,
): IntRange {
    val first: Int = lineIndexOf(text, span.start)

    val last: Int = lineIndexOf(text, (span.end - 1).coerceAtLeast(span.start))
    return first..last
}

/** The zero-based line [offset] falls on. */
private fun lineIndexOf(
    text: String,
    offset: Int,
): Int {
    var line: Int = 0
    for (index in 0 until minOf(offset, text.length)) {
        if (text[index] == '\n') line++
    }
    return line
}

/**
 * The file at [path], with the selection's range when the node was emitted there.
 *
 * The pane's tabs offer every generated file, not only the selection's: reading a sibling
 * file must not move the selection, and returning to the selection's file must find its
 * range tinted again. An unknown [path] falls back to [codeMirror]'s choice rather than
 * to nothing, because regeneration can retire the file a tab named.
 */
internal fun codeMirrorFor(
    traces: List<TracedFile>,
    path: String?,
    selected: NodeId?,
): CodeMirror? {
    val chosen: TracedFile =
        traces.firstOrNull { it.path == path } ?: return codeMirror(traces, selected)
    return mirrorOf(chosen, selected)
}
