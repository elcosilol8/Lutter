package dev.rotalex.lutter.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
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
 *
 * The document text is exposed as semantics text: the editor paints on a
 * canvas, so without it the code is invisible to accessibility services and
 * to UI tests alike, and a screen whose whole job is showing generated code
 * would announce nothing.
 *
 * Host navigation is [gotoLine] plus [gotoNonce]: the nonce is what makes
 * picking the same outline entry twice jump twice, because a line that did
 * not change is not an event a composition can observe. Each new nonce
 * forwards to `SweetEditorState.requestGoto`, which the view consumes on
 * its next frame, moving the caret and scrolling the line into view. A null
 * [gotoLine] or a zero nonce requests nothing, so opening a file never
 * jumps on its own. The nonce must only grow: each value is consumed once,
 * so regenerating the document under the same nonce does not jump again.
 */
@Composable
public fun CodeEditorView(
    document: CodeDocument,
    onSelectionChange: (CodeRange?) -> Unit,
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 14f,
    gotoLine: Int? = null,
    gotoNonce: Int = 0,
) {
    val state: SweetEditorState =
        remember(document.path, document.text) {
            SweetEditorState(
                EditorDocument(text = document.text, languageId = "kotlin"),
            ).apply { readOnly = true }
        }
    var consumedNonce by remember { mutableIntStateOf(0) }
    LaunchedEffect(state, gotoNonce) {
        if (gotoLine != null && gotoNonce > consumedNonce) {
            consumedNonce = gotoNonce
            state.requestGoto(gotoLine)
        }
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
        modifier = modifier.semantics { text = AnnotatedString(document.text) },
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
