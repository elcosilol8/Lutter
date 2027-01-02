package dev.rotalex.lutter.ui

/**
 * Framework whose generated code is shown in the code surface.
 *
 * Only [Compose] exists today. Future frameworks reuse this same surface
 * instead of growing a second code viewer.
 */
public enum class CodeFramework {
    Compose,
}

/**
 * One generated file shown read-only in the code surface.
 *
 * @property path project-relative file path, used as the tab identity.
 * @property framework framework that generated [text].
 * @property text generated source, never edited in place.
 */
public data class CodeDocument(
    public val path: String,
    public val framework: CodeFramework,
    public val text: String,
)

/**
 * A half-open character range inside a [CodeDocument].
 *
 * @property start first selected offset, inclusive.
 * @property end last selected offset, exclusive.
 */
public data class CodeRange(
    public val start: Int,
    public val end: Int,
) {
    init {
        require(start >= 0) { "start must not be negative" }
        require(end >= start) { "end must not precede start" }
    }

    /** Number of characters covered by this range. */
    public val length: Int get() = end - start

    /** Whether this range covers no characters. */
    public val isEmpty: Boolean get() = start == end
}

/**
 * Read-only code surface backed by the project's own editor library.
 *
 * [CodeEditorView] is the implementation, over SweetEditor consumed as a
 * composite build from the pinned submodule. Implementations render
 * [document] with syntax highlighting, folding and selection, and report
 * selection changes through [onSelectionChange]. There is deliberately no
 * completion or editing API: the generated code is a projection, never a
 * source to edit.
 */
public interface CodeEditorSurface {
    /** Document currently shown, one per tab. */
    public val document: CodeDocument

    /** Current selection, or null when nothing is selected. */
    public val selection: CodeRange?

    /** Called whenever the user changes the selection. */
    public val onSelectionChange: (CodeRange?) -> Unit

    /** Text covered by [selection], or an empty string when there is none. */
    public fun selectedText(): String {
        val range = selection ?: return ""
        val from = range.start.coerceAtMost(document.text.length)
        val to = range.end.coerceAtMost(document.text.length)
        return document.text.substring(from, to)
    }
}
