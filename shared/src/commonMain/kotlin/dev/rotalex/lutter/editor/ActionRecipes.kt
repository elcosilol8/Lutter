package dev.rotalex.lutter.editor

import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.ActionId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value

/**
 * The ready-made actions the pane offers in plain words, and the step each one becomes.
 *
 * ### A recipe is a spelling, not a new action
 *
 * Every recipe builds an ordinary [ActionStep] naming an action the schema already declares,
 * with its arguments already filled in, and the pane inserts it through the same
 * `Command.InsertStep` a hand-picked step uses. Nothing here mutates a document, knows a
 * session, or invents an argument key: the keys below are the ones the builtin specs declare
 * (`title`/`message` for the dialog and sheet, `message` for the snackbar, `page` for
 * navigation, `target`/`value` for a write, `target` alone for a flip), so a step a recipe
 * adds is indistinguishable from one filled in by hand and stays editable in the arguments
 * section afterwards.
 *
 * ### Why the catalog is filtered by what the schema declares
 *
 * A recipe whose action is not installed would insert a step the engine cannot run, so
 * [availableRecipes] takes the installed action ids and drops the rest. The catalog can
 * therefore name the builtin actions without assuming a document was opened against the
 * builtin schema.
 */
internal enum class RecipeKind {
    ShowDialog,
    ShowBottomSheet,
    ShowMessage,
    GoToPage,
    GoBack,
    ChangeValue,
    FlipOnOff,
}

/**
 * One recipe as the pane lists it: what a person reads, and the action it spells.
 *
 * [title] and [description] are written for someone who does not program — "Flip on/off",
 * never the action id — because the id is exactly the vocabulary this section exists to
 * spare them. The id is still carried, for the availability filter and for the step.
 */
internal data class ActionRecipe(
    val kind: RecipeKind,
    val title: String,
    val description: String,
    val action: ActionId,
)

/** Every recipe, in the order the pane offers them: show something, move, then change a value. */
internal val actionRecipes: List<ActionRecipe> =
    listOf(
        ActionRecipe(
            kind = RecipeKind.ShowDialog,
            title = "Show a dialog",
            description = "A pop-up box with a heading and a message.",
            action = ActionId("ui.showDialog"),
        ),
        ActionRecipe(
            kind = RecipeKind.ShowBottomSheet,
            title = "Show a sheet from below",
            description = "A panel that slides up from the bottom of the screen.",
            action = ActionId("ui.showBottomSheet"),
        ),
        ActionRecipe(
            kind = RecipeKind.ShowMessage,
            title = "Show a message",
            description = "A short note that appears at the bottom and goes away on its own.",
            action = ActionId("ui.showSnackbar"),
        ),
        ActionRecipe(
            kind = RecipeKind.GoToPage,
            title = "Go to page",
            description = "Open another page of this app.",
            action = ActionId("nav.navigate"),
        ),
        ActionRecipe(
            kind = RecipeKind.GoBack,
            title = "Go back",
            description = "Return to the page that was open before this one.",
            action = ActionId("nav.back"),
        ),
        ActionRecipe(
            kind = RecipeKind.ChangeValue,
            title = "Change a value",
            description = "Set one of this page's values to something new.",
            action = ActionId("state.set"),
        ),
        ActionRecipe(
            kind = RecipeKind.FlipOnOff,
            title = "Flip on/off",
            description = "Turn an on/off value to the opposite of what it is now.",
            action = ActionId("state.toggle"),
        ),
    )

/** The recipes whose action [installed] declares, in catalog order. */
internal fun availableRecipes(installed: Set<ActionId>): List<ActionRecipe> =
    actionRecipes.filter { it.action in installed }

/**
 * What a person has filled in for one recipe, before it becomes a step.
 *
 * One draft shape for every recipe, with the fields a recipe does not use left at their
 * defaults: the pane keeps a single draft while a person switches between recipes, so a
 * heading typed for a dialog is still there if they look at the sheet and come back.
 * [valueText] is the new value as typed — plain words or a plain number, never an
 * expression — and [buildRecipeStep] reads it against the chosen value's declared type.
 */
internal data class RecipeDraft(
    val kind: RecipeKind,
    val title: String = "",
    val message: String = "",
    val page: PageId? = null,
    val state: StateId? = null,
    val valueText: String = "",
)

/**
 * The outcome of turning a draft into a step: the step, or why there is none yet.
 *
 * [Invalid.message] is written for the person filling the recipe in — what to do next, in
 * the same plain words as the recipe itself — because it is shown where they are typing,
 * not in a diagnostics list.
 */
internal sealed interface RecipeResult {
    /** The step to insert, and the one-line summary the pane reports as the edit's label. */
    data class Ready(
        val step: ActionStep,
        val summary: String,
    ) : RecipeResult

    /** No step yet: [message] says what is missing or does not fit. */
    data class Invalid(
        val message: String,
    ) : RecipeResult
}

/**
 * The values a recipe may offer, out of the [states] in scope for the node.
 *
 * A value a recipe writes must be writable: one that is worked out from other values
 * (`derived`) or arrives from the host (`external`) has nowhere for a write to land, and
 * the analysis refuses a step that names it, so offering it would build a broken step.
 * [RecipeKind.FlipOnOff] narrows further to on/off values, the only kind a flip means
 * anything for. Every other recipe offers no values and gets an empty list.
 */
internal fun recipeStates(
    kind: RecipeKind,
    states: List<StateDecl>,
): List<StateDecl> {
    val writable = states.filter { it.derived == null && it.external == null }
    return when (kind) {
        RecipeKind.ChangeValue -> writable
        RecipeKind.FlipOnOff -> writable.filter { it.type == TypeRef.Bool }
        else -> emptyList()
    }
}

/**
 * How the pane says an event in plain words, for the heading above the recipes.
 *
 * The events a component declares are programmer names (`onClick`), and the heading is the
 * first thing a person reads in this section, so the common ones are translated and the
 * rest fall back to the declared name rather than to a guess.
 */
internal fun recipeEventLabel(event: String): String =
    when (event) {
        "onClick" -> "this is tapped"
        "onLongClick" -> "this is pressed and held"
        "onValueChange" -> "the value changes"
        "onCheckedChange" -> "this is switched on or off"
        "onDismiss" -> "this is dismissed"
        else -> event
    }

/**
 * What to type as the new value for [state], in plain words.
 *
 * Shown beside the field so a person knows whether words, a number or on/off is expected
 * before they type, instead of learning it from a refusal after they tap Add.
 */
internal fun recipeValueHint(state: StateDecl): String =
    when (val type = state.type) {
        TypeRef.Str, TypeRef.Url -> "Type the new words."
        TypeRef.Bool -> "Type on or off."
        TypeRef.Int32, TypeRef.Int64 -> "Type a whole number, like 3."
        TypeRef.Float32, TypeRef.Float64 -> "Type a number, like 2.5."
        TypeRef.Dp, TypeRef.Sp -> "Type a size, like 16."
        is TypeRef.Nullable -> recipeValueHint(state.copy(type = type.inner))
        else -> "This kind of value cannot be set from here yet."
    }

/**
 * The step [draft] spells, checked against the [pages] it may open and the [states] in scope.
 *
 * Validation is the recipe's own, in plain words, and it is deliberately narrower than what
 * the document allows: a heading must say something, a page that needs extra information
 * to open is refused here rather than inserted incomplete, and a new value must fit the
 * chosen value's declared type. Anything a recipe cannot spell — an expression, a list, a
 * colour — stays reachable by adding the step by hand below, which is why refusing here
 * loses nothing.
 */
internal fun buildRecipeStep(
    draft: RecipeDraft,
    pages: List<Page>,
    states: List<StateDecl>,
): RecipeResult =
    when (draft.kind) {
        RecipeKind.ShowDialog -> titledStep(draft, ActionId("ui.showDialog"), "Show a dialog")
        RecipeKind.ShowBottomSheet -> titledStep(draft, ActionId("ui.showBottomSheet"), "Show a sheet from below")
        RecipeKind.ShowMessage -> messageStep(draft)
        RecipeKind.GoToPage -> pageStep(draft, pages)
        RecipeKind.GoBack -> RecipeResult.Ready(ActionStep(ActionId("nav.back")), "Go back")
        RecipeKind.ChangeValue -> changeStep(draft, states)
        RecipeKind.FlipOnOff -> flipStep(draft, states)
    }

/** A dialog or sheet step: both spell a heading and a message, and both need the two. */
private fun titledStep(
    draft: RecipeDraft,
    action: ActionId,
    summary: String,
): RecipeResult {
    val title = draft.title.trim()
    val message = draft.message.trim()
    if (title.isEmpty()) return RecipeResult.Invalid("Type a heading for it first.")
    if (message.isEmpty()) return RecipeResult.Invalid("Type the message it should show first.")
    val step =
        ActionStep(
            action = action,
            args =
                mapOf(
                    PropertyKey("title") to PropertyValue.Const(Value.Str(title)),
                    PropertyKey("message") to PropertyValue.Const(Value.Str(message)),
                ),
        )
    return RecipeResult.Ready(step, summary)
}

/** A message step: the one line it shows, which must say something. */
private fun messageStep(draft: RecipeDraft): RecipeResult {
    val message = draft.message.trim()
    if (message.isEmpty()) return RecipeResult.Invalid("Type the message it should show first.")
    val step =
        ActionStep(
            action = ActionId("ui.showSnackbar"),
            args = mapOf(PropertyKey("message") to PropertyValue.Const(Value.Str(message))),
        )
    return RecipeResult.Ready(step, "Show a message")
}

/**
 * A go-to-page step: a reference to the chosen page, and nothing else.
 *
 * A page that declares inputs it cannot open without is refused, because this recipe has
 * nowhere to ask for them and inserting the step anyway would leave a handler the analysis
 * reports as incomplete. The refusal names the page so the person can pick another, or add
 * the step by hand and fill the inputs in below.
 */
private fun pageStep(
    draft: RecipeDraft,
    pages: List<Page>,
): RecipeResult {
    val chosen = draft.page ?: return RecipeResult.Invalid("Choose the page it should open first.")
    val page =
        pages.firstOrNull { it.id == chosen }
            ?: return RecipeResult.Invalid("That page is no longer in this app. Choose another one.")
    if (page.params.any { it.required }) {
        return RecipeResult.Invalid(
            "'${page.name}' needs extra information to open, which this shortcut cannot ask for. " +
                "Choose another page, or add the step by hand below.",
        )
    }
    val step =
        ActionStep(
            action = ActionId("nav.navigate"),
            args = mapOf(PropertyKey("page") to PropertyValue.Const(Value.Ref(RefKind.Page, page.id.value))),
        )
    return RecipeResult.Ready(step, "Go to ${page.name}")
}

/** A change-a-value step: the chosen value by reference, and its new contents as a literal. */
private fun changeStep(
    draft: RecipeDraft,
    states: List<StateDecl>,
): RecipeResult {
    val chosen = draft.state ?: return RecipeResult.Invalid("Choose which value it should change first.")
    val state =
        recipeStates(RecipeKind.ChangeValue, states).firstOrNull { it.id == chosen }
            ?: return RecipeResult.Invalid("That value cannot be changed from here. Choose another one.")
    val value =
        recipeValue(state.type, draft.valueText)
            ?: return RecipeResult.Invalid(valueRefusal(state))
    val step =
        ActionStep(
            action = ActionId("state.set"),
            args =
                mapOf(
                    PropertyKey("target") to stateReference(state.id),
                    PropertyKey("value") to PropertyValue.Const(value),
                ),
        )
    return RecipeResult.Ready(step, "Change ${state.name}")
}

/** A flip step: the chosen on/off value by reference, and nothing else to fill in. */
private fun flipStep(
    draft: RecipeDraft,
    states: List<StateDecl>,
): RecipeResult {
    val chosen = draft.state ?: return RecipeResult.Invalid("Choose which on/off value it should flip first.")
    val state =
        recipeStates(RecipeKind.FlipOnOff, states).firstOrNull { it.id == chosen }
            ?: return RecipeResult.Invalid("That value is not an on/off value that can be flipped. Choose another one.")
    val step =
        ActionStep(
            action = ActionId("state.toggle"),
            args = mapOf(PropertyKey("target") to stateReference(state.id)),
        )
    return RecipeResult.Ready(step, "Flip ${state.name}")
}

/** Why [state]'s new value was refused, saying what would fit instead. */
private fun valueRefusal(state: StateDecl): String =
    when (val type = state.type) {
        TypeRef.Str, TypeRef.Url -> "Type the new words for '${state.name}' first."
        TypeRef.Bool -> "'${state.name}' is on or off. Type on or off."
        TypeRef.Int32, TypeRef.Int64 -> "'${state.name}' holds a whole number. Type one, like 3."
        TypeRef.Float32, TypeRef.Float64 -> "'${state.name}' holds a number. Type one, like 2.5."
        TypeRef.Dp, TypeRef.Sp -> "'${state.name}' holds a size. Type one, like 16."
        is TypeRef.Nullable -> valueRefusal(state.copy(type = type.inner))
        else -> "'${state.name}' cannot be set from here yet. Add the step by hand below instead."
    }

/**
 * The literal [text] spells for a value declared as [type], or null when it spells none.
 *
 * The text is what a person typed, not an expression: words are taken as they are, without
 * quotes, and on/off is accepted beside true/false. Kinds with no plain spelling a person
 * would type — a list, a colour, a reference — return null, and the refusal above says so
 * rather than guessing at a syntax.
 */
private fun recipeValue(
    type: TypeRef,
    text: String,
): Value? {
    val trimmed = text.trim()
    return when (type) {
        TypeRef.Str -> {
            trimmed.takeIf { it.isNotEmpty() }?.let { Value.Str(it) }
        }

        TypeRef.Url -> {
            trimmed.takeIf { it.isNotEmpty() }?.let { Value.Url(it) }
        }

        TypeRef.Bool -> {
            when (trimmed.lowercase()) {
                "true", "on", "yes" -> Value.Bool(true)
                "false", "off", "no" -> Value.Bool(false)
                else -> null
            }
        }

        TypeRef.Int32 -> {
            trimmed.toIntOrNull()?.let { Value.Int32(it) }
        }

        TypeRef.Int64 -> {
            trimmed.toLongOrNull()?.let { Value.Int64(it) }
        }

        TypeRef.Float32 -> {
            trimmed.toFloatOrNull()?.takeIf { it.isFinite() }?.let { Value.Float32(it) }
        }

        TypeRef.Float64 -> {
            trimmed.toDoubleOrNull()?.takeIf { it.isFinite() }?.let { Value.Float64(it) }
        }

        TypeRef.Dp -> {
            trimmed.toFloatOrNull()?.takeIf { it.isFinite() }?.let { Value.Dp(it) }
        }

        TypeRef.Sp -> {
            trimmed.toFloatOrNull()?.takeIf { it.isFinite() }?.let { Value.Sp(it) }
        }

        is TypeRef.Nullable -> {
            recipeValue(type.inner, text)
        }

        else -> {
            null
        }
    }
}
