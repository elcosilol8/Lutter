package dev.rotalex.lutter.editor

import dev.rotalex.lutter.editing.choice.BindingChoice
import dev.rotalex.lutter.editing.choice.BindingSource
import dev.rotalex.lutter.editing.choice.StateScope
import dev.rotalex.lutter.editing.choice.WindowChoice

/**
 * Plain-words labels for the core choice model, shared by every surface that offers a link.
 *
 * The core (`core:editing` choice package) resolves *what* may be linked — which remembered
 * values fit a property, which dialogs exist, which actions a handler may take — and carries
 * the exact value a pick writes. What it deliberately does not carry is editor copy: where a
 * value lives is a scope enum there, and "page scope" is jargon here. These functions are the
 * one translation, so the inspector, the action pane and any later surface name the same link
 * the same way. No label here names a document field or an action id; the JSON stays the
 * source of truth and these words are only how a person is asked.
 *
 * This first label says where a binding's value lives, in the words the picker shows.
 */
internal fun bindingWhereLabel(choice: BindingChoice): String =
    when (choice.source) {
        BindingSource.State -> {
            when (choice.scope) {
                StateScope.App -> "Remembered by the whole app"
                StateScope.Page -> "Remembered by this page"
                StateScope.Component -> "Remembered by this component"
                null -> "Remembered value"
            }
        }

        BindingSource.Input -> {
            "Given to this page or component"
        }

        BindingSource.FromApp -> {
            "Supplied by the app"
        }
    }

/**
 * The supporting line under one binding choice: where it lives, what kind of value it is,
 * and whether an action may write it back. Writability is said out loud because a read-only
 * value that looks writable is a link a person will try to change from the wrong side.
 */
internal fun bindingSupportingLabel(choice: BindingChoice): String =
    bindingWhereLabel(choice) +
        " · " +
        choice.typeLabel +
        if (choice.writable) " · actions can change it" else " · read-only"

/**
 * The binding [currentText] already spells, when it spells one of [bindings] exactly.
 *
 * Matching is by canonical text, the same spelling the expression field shows, so a binding
 * written by hand and the same binding picked from the list are recognised as one link.
 * Anything else — a longer expression that merely mentions the value — matches nothing,
 * because calling it "reading from X" would claim a link the document does not hold.
 */
internal fun boundChoice(
    bindings: List<BindingChoice>,
    currentText: String?,
): BindingChoice? =
    currentText?.let { text ->
        bindings.firstOrNull { choice -> PropertyText.of(choice.value) == text }
    }

/**
 * One window's link state in plain words: ready to show and dismiss, not linked yet, or
 * not linkable from the surface asking (a window no page owns declares its remembered
 * value somewhere this pane cannot write).
 */
internal fun windowStatusLabel(window: WindowChoice): String =
    when {
        window.linked -> "Linked: actions can show and dismiss it"
        window.page != null -> "Not linked yet: link it once, then actions can show it"
        else -> "Lives inside a component: link it from the page that uses it"
    }
