package dev.rotalex.lutter.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import io.github.rotalexdev.sweeteditor.compose.SweetEditorView
import io.github.rotalexdev.sweeteditor.core.EditorDocument
import io.github.rotalexdev.sweeteditor.core.SweetEditorState
import kotlinx.coroutines.delay

/**
 * Read-only [document] rendered by the project's own editor library
 * (SweetEditor, consumed as a composite build): syntax highlighting,
 * folding, selection and its built-in search, on Android and desktop.
 *
 * The document is a projection and is never edited here, so the editor is
 * pinned read-only and completion is not wired. A new [document] text starts
 * a fresh editor state; selection is reported as UTF-16 offsets through
 * [onSelectionChange], normalized so start never follows end.
 *
 * Selection is polled because the library exposes no selection callback yet:
 * its state is a plain snapshot mirror of the compiled core, not snapshot
 * state a composition can observe. The poll is one offset comparison per
 * interval and stops with the composition.
 */
@Composable
public fun CodeEditorView(
    document: CodeDocument,
    onSelectionChange: (CodeRange?) -> Unit,
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 14f,
) {
    val state: SweetEditorState =
        remember(document.path, document.text) {
            SweetEditorState(
                EditorDocument(text = document.text, languageId = "kotlin"),
            ).apply { readOnly = true }
        }
    val currentOnSelectionChange = rememberUpdatedState(onSelectionChange)
    LaunchedEffect(state) {
        // Baseline first: opening a file must not report a selection nobody made.
        var last: CodeRange? = codeRangeOf(state.selectionOffsets())
        while (true) {
            val offsets: Pair<Int, Int> =
                state.selectionOffsets() ?: (state.caretOffset() to state.caretOffset())
            val current: CodeRange? = codeRangeOf(offsets)
            if (current != last) {
                last = current
                currentOnSelectionChange.value(current)
            }
            delay(SELECTION_POLL_MS)
        }
    }
    SweetEditorView(
        state = state,
        modifier = modifier,
        fontSizeSp = fontSizeSp,
        editable = false,
        completionProvider = null,
    )
}

/**
 * Editor selection offsets as a normalized [CodeRange]. An empty range is a
 * caret, not an absence: a click without a drag still points at a line.
 */
internal fun codeRangeOf(offsets: Pair<Int, Int>?): CodeRange? {
    val (first, second) = offsets ?: return null
    return CodeRange(minOf(first, second), maxOf(first, second))
}

private const val SELECTION_POLL_MS: Long = 50
