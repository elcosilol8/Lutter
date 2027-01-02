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
 * The `m3.PlainTooltip` spec: the small label a tooltip shows.
 *
 * The tooltip's own surface, not the box that anchors it: a document places this where a
 * tooltip body belongs and the content is usually one text. Caret shape, width and colours
 * stay Material's defaults, and the callee is experimental, so the binding declares the
 * opt-in.
 */
public object PlainTooltipSpec {
    /** The label body; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.PlainTooltip"), version = 1) {
            metadata(
                displayName = "Plain tooltip",
                category = Category.Layout,
                description = "The small label surface a tooltip shows.",
                keywords = listOf("tooltip", "label", "hint", "plain"),
            )
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "PlainTooltip")) {
                slot("content", LambdaTarget.Trailing)
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
