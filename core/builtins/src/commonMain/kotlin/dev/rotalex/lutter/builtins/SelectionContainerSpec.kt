package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `core.SelectionContainer` spec: text inside it can be selected and copied.
 *
 * Foundation's container, so the `core.` prefix the layout family carries. No property:
 * selection is the behaviour, and the selection colours stay with the theme's
 * `LocalTextSelectionColors` rather than becoming document data.
 */
public object SelectionContainerSpec {
    /** The selectable body; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.SelectionContainer"), version = 1) {
            metadata(
                displayName = "Selection container",
                category = Category.Layout,
                description = "Makes the text inside it selectable and copyable.",
                keywords = listOf("selection", "text", "copy", "selectable"),
            )
            slot(content)
            composeCall(
                KotlinSymbol("androidx.compose.foundation.text.selection", "SelectionContainer"),
            ) {
                slot("content", LambdaTarget.Trailing)
            }
        }
}
