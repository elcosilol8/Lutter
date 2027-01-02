package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.prop
import dev.rotalex.lutter.schema.modifier.ModifierEmit
import dev.rotalex.lutter.schema.modifier.ModifierMetadata
import dev.rotalex.lutter.schema.modifier.ModifierSpec

/**
 * `interaction.clickable`: the press affordance — ripple, semantics and hit region.
 *
 * The handler is an empty lambda because actions arrive with events; what a
 * document can already ask for is the affordance, which is what makes a node tappable.
 *
 * The emission is a pattern rather than the bare function for one reason: Compose has two
 * `clickable` overloads, and the argument-less one is ill-formed — `interactionSource` and
 * `indication` have no defaults on the long overload, and the short one wants its handler as
 * a lambda, not as an absent argument. `ClickableApplier` writes `modifier.clickable { }`,
 * the trailing empty lambda being the inert handler both backends share, so the pattern here
 * is that call spelled the way the printer splices patterns: no case keys, so nothing fills
 * a placeholder and the snippet carries the one symbol the import lives by. The lambda's
 * braces are doubled — a pattern's single ones name placeholder keys — so the emitted text
 * ends with the literal `{ }`.
 */
public object ClickableModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.clickable"),
            metadata = ModifierMetadata("Clickable", "Takes presses; the handler arrives with events"),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "clickable"),
                    listOf(EmitCase(emptySet(), "clickable {{ }}")),
                ),
        )
}

/**
 * `interaction.selectable`: the selection affordance — ripple, semantics and hit region.
 *
 * The handler is the empty lambda `interaction.clickable` spells, for the same reason: what a
 * document can already ask for is the affordance and the selected state it draws, and the
 * press that would change that state arrives with events.
 */
public object SelectableModifier {
    /** Whether the node is the selected one. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.selectable"),
            metadata = ModifierMetadata("Selectable", "Takes presses as a selection"),
            params = listOf(selected),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.selection", "selectable"),
                    listOf(EmitCase(setOf(selected.key), "selectable(selected = {selected}) {{ }}")),
                ),
        )
}

/**
 * `interaction.toggleable`: the toggle affordance — ripple, semantics and hit region.
 *
 * The empty handler is [SelectableModifier]'s shape on the toggle axis: the value draws, the
 * change that would flip it arrives with events.
 */
public object ToggleableModifier {
    /** Whether the node is on. */
    public val value: PropertySpec<Boolean> =
        prop("value", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.toggleable"),
            metadata = ModifierMetadata("Toggleable", "Takes presses as a toggle"),
            params = listOf(value),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.selection", "toggleable"),
                    listOf(EmitCase(setOf(value.key), "toggleable(value = {value}) {{ }}")),
                ),
        )
}

/** `interaction.focusable`: the node can take focus, for keyboard and remote traversal. */
public object FocusableModifier {
    /** Whether focus may land here. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop("enabled", TypeRef.Bool, default = Value.Bool(true), editor = EditorHints.Toggle)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.focusable"),
            metadata = ModifierMetadata("Focusable", "Can take focus"),
            params = listOf(enabled),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation", "focusable")),
        )
}

/** `interaction.testTag`: a name tests and tooling can find the node by. */
public object TestTagModifier {
    /** The tag. Required: an unnamed tag names nothing. */
    public val tag: PropertySpec<String> =
        prop("tag", TypeRef.Str, required = true, editor = EditorHints.Text())

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.testTag"),
            metadata = ModifierMetadata("Test tag", "A name tests can find the node by"),
            params = listOf(tag),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.platform", "testTag")),
        )
}


/**
 * `interaction.selectableGroup`: the selectable children below form one group, so
 * accessibility and keyboard traversal treat them as a single choice. No arguments.
 */
public object SelectableGroupModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.selectableGroup"),
            metadata =
                ModifierMetadata(
                    "Selectable group",
                    "Groups the selectable children into one choice",
                ),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.selection", "selectableGroup"),
                ),
        )
}

/** The interaction family, in registration order. */
public object InteractionModifiers {
    public val all: List<ModifierSpec> =
        listOf(
            ClickableModifier.spec,
            SelectableModifier.spec,
            ToggleableModifier.spec,
            FocusableModifier.spec,
            TestTagModifier.spec,
            SelectableGroupModifier.spec,
        )
}
