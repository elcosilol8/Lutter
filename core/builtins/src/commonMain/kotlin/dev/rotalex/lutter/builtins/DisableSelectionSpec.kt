package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.ModifierPolicy
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `core.DisableSelection` spec: the opt-out inside a [SelectionContainerSpec].
 *
 * Compose's `DisableSelection` takes no modifier parameter, so the binding spells
 * `modifierParam = null` and the spec refuses modifiers, the same shape [DialogSpec]
 * carries for the same reason.
 */
public object DisableSelectionSpec {
    /** The body selection skips; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.DisableSelection"), version = 1) {
            metadata(
                displayName = "Disable selection",
                category = Category.Layout,
                description = "Keeps the text inside it out of an enclosing selection container.",
                keywords = listOf("selection", "text", "disable", "copy"),
            )
            modifiers(ModifierPolicy.None)
            slot(content)
            composeCall(
                KotlinSymbol("androidx.compose.foundation.text.selection", "DisableSelection"),
                modifierParam = null,
            ) {
                slot("content", LambdaTarget.Trailing)
            }
        }
}
