package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.builtins.enums.ToggleableStateSpec
import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.TriStateCheckbox` spec: [CheckboxSpec]'s three-state sibling.
 *
 * Material spells the state as a `ToggleableState` rather than a boolean, so the document
 * carries the [ToggleableStateSpec] enum and the press is a bare event: unlike
 * `Checkbox.onCheckedChange`, `TriStateCheckbox.onClick` hands back no value, because the
 * next state is the document's decision, not a toggle Compose computes.
 */
public object TriStateCheckboxSpec {
    /** Whether the box is on, off, or indeterminate. Required, as [CheckboxSpec.checked] is. */
    public val state: PropertySpec<String> =
        prop(
            "state",
            ToggleableStateSpec.Type,
            required = true,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the control answers taps.",
        )

    /** The press. No argument: Material's `onClick` carries none. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"), emptyList())

    /** Colour when checked. */
    public val checkedColor: PropertySpec<ColorArgb?> = colorProp("checkedColor")

    /** Colour when unchecked. */
    public val uncheckedColor: PropertySpec<ColorArgb?> = colorProp("uncheckedColor")

    /** Colour of the check mark. */
    public val checkmarkColor: PropertySpec<ColorArgb?> = colorProp("checkmarkColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.TriStateCheckbox"), version = 1) {
            metadata(
                displayName = "Tri-state checkbox",
                category = Category.Input,
                description = "A checkbox with an indeterminate middle state, for a parent of partly checked children.",
                keywords = listOf("checkbox", "tri-state", "indeterminate", "selection"),
            )
            property(state)
            property(checkedColor)
            property(uncheckedColor)
            property(checkmarkColor)
            property(enabled)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Checkbox"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            composeCall(KotlinSymbol("androidx.compose.material3", "TriStateCheckbox")) {
                param("state", from = state)
                param("enabled", from = enabled)
                param(
                    "colors",
                    from = listOf(checkedColor.key, uncheckedColor.key, checkmarkColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "CheckboxDefaults.colors"),
                            listOf(
                                checkedColor to "checkedBoxColor",
                                uncheckedColor to "uncheckedBoxColor",
                                checkmarkColor to "checkedCheckmarkColor",
                            ),
                        ),
                )
                event(onClick, param = "onClick")
            }
        }
}
