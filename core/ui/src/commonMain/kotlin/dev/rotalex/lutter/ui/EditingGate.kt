package dev.rotalex.lutter.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag

/**
 * Editing surfaces while editing is off: visible, dimmed, and unreachable.
 *
 * Unreachable means every input path, not only the pointer: the overlay consumes pointer
 * events, the content subtree refuses focus, and any focus it already held is cleared when
 * the gate closes — otherwise a keyboard user could tab into a dimmed inspector and commit
 * an edit the run mode was supposed to forbid. The gate owns no state and dispatches
 * nothing; [editingEnabled] is the caller's one fact.
 */
@Composable
public fun EditingGate(
    editingEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    LaunchedEffect(editingEnabled) {
        if (!editingEnabled) focusManager.clearFocus(force = true)
    }
    Box(modifier) {
        Box(
            Modifier
                .fillMaxSize()
                .alpha(if (editingEnabled) 1f else 0.45f)
                .focusProperties { canFocus = editingEnabled },
        ) {
            content()
        }
        if (!editingEnabled) {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("editing-disabled-overlay")
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    },
            )
        }
    }
}
