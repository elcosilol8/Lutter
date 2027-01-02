package dev.rotalex.lutter.editing.choice

import dev.rotalex.lutter.editing.command.Command
import dev.rotalex.lutter.model.action.ActionSequence
import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.doc.Node
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.index.DocumentIndex
import dev.rotalex.lutter.model.index.NodeOwner
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.SchemaView
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.schema.action.ArgShape
import dev.rotalex.lutter.schema.component.CodegenBinding
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.presentation.label
import dev.rotalex.lutter.schema.types.TypeSpec

/**
 * Dialog and sheet nodes as friendly show, dismiss and toggle choices.
 *
 * A declarative window — a dialog, a bottom sheet — is an ordinary node whose whole call
 * renders behind a guard property: it shows while that property holds. Editing what is
 * inside it is ordinary node editing. What was missing is the link a person actually wants
 * to make: this button shows that dialog, and tapping outside dismisses it. Spelled by
 * hand that link is a remembered on/off value, a binding on the guard, a state write in
 * the button's handler and another in the window's dismissal handler — four facts in three
 * places, none of them saying "dialog".
 *
 * This file derives the link from the schema instead of naming any component. A window is
 * any node whose component spec declares a guard; its dismissal event is the declared
 * event whose key says dismiss; the steps are built from whichever registered actions
 * declare the state-writing argument shapes, with the argument keys read from those
 * actions' own rules. No new action id and no new document field appear: showing a dialog
 * writes the same state-write step a person could have written by hand, so the JSON stays
 * the source of truth and preview and generated code keep meaning the same thing.
 *
 * A window whose guard is not yet bound to a remembered value is not a dead end:
 * [bindWindowCommands] plans the whole link — declare the value, bind the guard, wire the
 * dismissal — as ordinary commands the caller dispatches in one transaction, so one user
 * action stays one undo step.

 *
 What one window choice does when its handler runs. */
public enum class WindowAction {
    /** Show the window. */
    Show,

    /** Dismiss the window. */
    Dismiss,

    /** Flip the window between shown and dismissed. */
    Toggle,
}

/**
 * One declarative window in the document: the node, the guard that shows it, and how that
 * guard is currently driven.
 */
public class WindowChoice(
    /** The window node; its children are edited as ordinary nodes. */
    public val node: NodeId,
    /** The plain-words label: the node's own name, or its component's label. */
    public val label: String,
    /** The guard property the whole call renders behind. */
    public val guardKey: PropertyKey,
    /** The remembered value driving the guard, when it is bound to one. */
    public val boundState: StateId?,
    /** The literal the guard currently holds, when it is written as one. */
    public val literalShown: Boolean?,
    /** The declared dismissal event, when the component declares one. */
    public val dismissEvent: EventKey?,
    /** Whether a dismissal handler is already written on the node. */
    public val dismissWired: Boolean,
    /** The page that owns the window, when a page owns it; binding declares state there. */
    public val page: PageId?,
) {
    /** Whether show, dismiss and toggle steps can be built for this window today. */
    public val linked: Boolean get() = boundState != null
}

/**
 * One friendly window action a handler can take: the words to show, and the exact step a
 * commit inserts. The step is an ordinary state write, identical to the hand-written one.
 */
public class WindowActionChoice(
    /** The window the action drives. */
    public val window: WindowChoice,
    /** What the action does. */
    public val action: WindowAction,
    /** The plain-words label, such as `Show dialog` or `Dismiss Delete account`. */
    public val label: String,
    /** The exact step inserting this choice writes. */
    public val step: ActionStep,
)

/**
 * Every declarative window in [document], in node order: each node whose component spec
 * declares a guard property. A document with no window answers an empty list, which is
 * the surface's cue to offer creating one rather than linking one.
 */
public fun <F : Any> windowChoices(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
): List<WindowChoice> {
    val index: DocumentIndex = DocumentIndex(document)
    return document.nodes
        .ids()
        .mapNotNull { id: NodeId ->
            val node: Node = document.nodes[id] ?: return@mapNotNull null
            val spec: ComponentSpec = schema.components[node.type] ?: return@mapNotNull null
            val guard: PropertyKey =
                (spec.codegen as? CodegenBinding.ComposeCall)?.guard ?: return@mapNotNull null
            val current: PropertyValue? = node.props[guard]
            val dismissEvent: EventKey? =
                spec.events
                    .firstOrNull { it.key.value.contains("dismiss", ignoreCase = true) }
                    ?.key
            WindowChoice(
                node = id,
                label = node.name?.takeIf { it.isNotBlank() } ?: spec.label,
                guardKey = guard,
                boundState = boundStateOf(current),
                literalShown =
                    (current as? PropertyValue.Const)
                        ?.let { (it.value as? Value.Bool)?.v },
                dismissEvent = dismissEvent,
                dismissWired = dismissEvent != null && dismissEvent in node.events,
                page = (index.ownerOf(id) as? NodeOwner.Page)?.id,
            )
        }.toList()
}

/**
 * The show, dismiss and toggle choices for every linked window, in window order. An
 * unlinked window contributes none until [bindWindowCommands] has run; a schema that
 * registers no state-writing action contributes none at all, rather than steps analysis
 * would refuse.
 */
public fun <F : Any> windowActionChoices(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
): List<WindowActionChoice> =
    windowChoices(document, schema).flatMap { window: WindowChoice ->
        WindowAction.entries.mapNotNull { action: WindowAction ->
            windowStep(schema, window, action)?.let { step: ActionStep ->
                WindowActionChoice(
                    window = window,
                    action = action,
                    label =
                        when (action) {
                            WindowAction.Show -> "Show " + window.label.lowercaseFirst()
                            WindowAction.Dismiss -> "Dismiss " + window.label.lowercaseFirst()
                            WindowAction.Toggle -> "Show or dismiss " + window.label.lowercaseFirst()
                        },
                    step = step,
                )
            }
        }
    }

/**
 * The exact step that shows, dismisses or toggles [window], or null when the window is
 * unlinked or the schema registers no action declaring the needed argument shapes.
 *
 * The action and its argument keys are read from the registry: a write is the registered
 * action declaring a state reference beside a target value, a toggle the one declaring a
 * state reference alone. A plugin action declaring the same shapes is used the same way.
 */
public fun <F : Any> windowStep(
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
    window: WindowChoice,
    action: WindowAction,
): ActionStep? {
    val state: StateId = window.boundState ?: return null
    val reference: PropertyValue =
        PropertyValue.Computed(Expr.Ref(RefTarget.State(state)))
    return when (action) {
        WindowAction.Show, WindowAction.Dismiss -> {
            val spec: ActionSpec =
                schema.actions.all().firstOrNull { candidate: ActionSpec ->
                    candidate.argRules.any { it.shape == ArgShape.StateRef } &&
                        candidate.argRules.any { it.shape == ArgShape.TargetValue }
                } ?: return null
            val targetKey: PropertyKey =
                spec.argRules.first { it.shape == ArgShape.StateRef }.key
            val valueKey: PropertyKey =
                spec.argRules.first { it.shape == ArgShape.TargetValue }.key
            ActionStep(
                action = spec.id,
                args =
                    mapOf(
                        targetKey to reference,
                        valueKey to
                            PropertyValue.Const(
                                Value.Bool(action == WindowAction.Show),
                            ),
                    ),
            )
        }

        WindowAction.Toggle -> {
            val spec: ActionSpec =
                schema.actions.all().firstOrNull { candidate: ActionSpec ->
                    candidate.argRules.size == 1 &&
                        candidate.argRules.single().shape == ArgShape.StateRef
                } ?: return null
            ActionStep(
                action = spec.id,
                args = mapOf(spec.argRules.single().key to reference),
            )
        }
    }
}

/**
 * The commands that link an unlinked [window]: declare a remembered on/off value on its
 * page, bind the guard to it, and wire the dismissal handler when the component declares
 * one and none is written yet. Empty when the window is already linked, when no page owns
 * it, or when the schema registers no state-writing action to dismiss with.
 *
 * The declaration name and id derive from the window's label and are suffixed until free,
 * so linking two dialogs never collides and never replaces an existing declaration. The
 * caller dispatches the list in one transaction: one link, one undo step.
 */
public fun <F : Any> bindWindowCommands(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
    window: WindowChoice,
): List<Command> {
    if (window.linked) return emptyList()
    val pageId: PageId = window.page ?: return emptyList()
    val page = document.pages[pageId] ?: return emptyList()
    val takenIds: Set<String> =
        (document.appState + page.state).map { it.id.value }.toSet()
    val takenNames: Set<String> = page.state.map { it.name }.toSet()
    val stem: String = identifierStem(window.label) + "Shown"
    var name: String = stem
    var suffix: Int = 2
    while (name in takenNames || "s_" + name in takenIds) {
        name = stem + suffix
        suffix += 1
    }
    val stateId: StateId = StateId("s_" + name)
    val linked: WindowChoice =
        WindowChoice(
            node = window.node,
            label = window.label,
            guardKey = window.guardKey,
            boundState = stateId,
            literalShown = window.literalShown,
            dismissEvent = window.dismissEvent,
            dismissWired = window.dismissWired,
            page = window.page,
        )
    val commands: MutableList<Command> =
        mutableListOf(
            Command.PutState(
                page = pageId,
                state =
                    StateDecl(
                        id = stateId,
                        name = name,
                        type = TypeRef.Bool,
                        initial = Value.Bool(window.literalShown ?: false),
                    ),
            ),
            Command.SetProperty(
                node = window.node,
                key = window.guardKey,
                value = PropertyValue.Computed(Expr.Ref(RefTarget.State(stateId))),
            ),
        )
    val dismissEvent: EventKey? = window.dismissEvent
    if (dismissEvent != null && !window.dismissWired) {
        windowStep(schema, linked, WindowAction.Dismiss)?.let { step: ActionStep ->
            commands +=
                Command.SetEventHandler(
                    node = window.node,
                    event = dismissEvent,
                    actions = ActionSequence(listOf(step)),
                )
        }
    }
    return commands
}

private fun boundStateOf(current: PropertyValue?): StateId? =
    ((current as? PropertyValue.Computed)?.expr as? Expr.Ref)
        ?.let { (it.target as? RefTarget.State)?.id }

private fun identifierStem(label: String): String {
    val words: List<String> = label.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "window"
    val stem: String =
        words
            .mapIndexed { index: Int, word: String ->
                if (index == 0) {
                    word.replaceFirstChar { it.lowercaseChar() }
                } else {
                    word.replaceFirstChar { it.uppercaseChar() }
                }
            }.joinToString("")
    return if (stem.first().isDigit()) {
        "window" + stem.replaceFirstChar { it.uppercaseChar() }
    } else {
        stem
    }
}

private fun String.lowercaseFirst(): String = replaceFirstChar { it.lowercaseChar() }
