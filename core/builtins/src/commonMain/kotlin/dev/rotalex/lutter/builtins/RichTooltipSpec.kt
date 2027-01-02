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
 * The `m3.RichTooltip` spec: a tooltip with a title, a body and an optional action.
 *
 * Material spells the title and action as nullable lambdas, so those slots are
 * [Cardinality.ZeroOrOne] and an empty one passes no lambda at all — the same absence
 * [AlertDialogSpec]'s optional slots spell. The text is the one part a rich tooltip cannot
 * do without. Colours and caret stay Material's defaults; the callee is experimental, so
 * the binding declares the opt-in.
 */
public object RichTooltipSpec {
    /** The heading, when the document writes one; no receiver. */
    public val title: SlotSpec = SlotSpec(SlotName("title"), Cardinality.ZeroOrOne)

    /** The body. Required in spirit: a rich tooltip without text explains nothing. */
    public val text: SlotSpec = SlotSpec(SlotName("text"), Cardinality.Many)

    /** The action row, when the document writes one; no receiver. */
    public val action: SlotSpec = SlotSpec(SlotName("action"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.RichTooltip"), version = 1) {
            metadata(
                displayName = "Rich tooltip",
                category = Category.Layout,
                description = "A tooltip with a title, explanatory text and an optional action.",
                keywords = listOf("tooltip", "rich", "hint", "action"),
            )
            slot(title)
            slot(text)
            slot(action)
            composeCall(KotlinSymbol("androidx.compose.material3", "RichTooltip")) {
                slot("title", LambdaTarget.NamedParam("title"))
                slot("text", LambdaTarget.NamedParam("text"))
                slot("action", LambdaTarget.NamedParam("action"))
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
