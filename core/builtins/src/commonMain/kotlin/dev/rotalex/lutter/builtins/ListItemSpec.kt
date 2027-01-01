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
 * The `m3.ListItem` spec: one row of a list, with its headline and room around it.
 *
 * Material declares five receiverless slots and no press of its own: a list item is not
 * tappable until a clickable modifier makes it so, so this spec binds no event rather than
 * inventing a parameter Compose does not have — the document adds the press through the
 * modifier set, where both backends already spell it. The headline is the one slot a document
 * may not leave off; the small line above it, the supporting line below it and the content at
 * either end are optional, and the renderer passes nothing at all for an empty one, while
 * generated code still spells an empty lambda there, which reserves that slot's space — a
 * generator limit this spec cannot express away, recorded here rather than faked around.
 * Colours and elevation stay with the theme, the same call [CardSpec] makes.
 */
public object ListItemSpec {
    /** The row's main words. Exactly one: a row without a headline says nothing. */
    public val headlineContent: SlotSpec =
        SlotSpec(SlotName("headlineContent"), Cardinality.ExactlyOne)

    /** An optional small line above the headline. */
    public val overlineContent: SlotSpec =
        SlotSpec(SlotName("overlineContent"), Cardinality.ZeroOrOne)

    /** An optional line under the headline with the extra detail. */
    public val supportingContent: SlotSpec =
        SlotSpec(SlotName("supportingContent"), Cardinality.ZeroOrOne)

    /** Optional content at the start of the row, often an icon or picture. */
    public val leadingContent: SlotSpec =
        SlotSpec(SlotName("leadingContent"), Cardinality.ZeroOrOne)

    /** Optional content at the end of the row, often a value or a switch. */
    public val trailingContent: SlotSpec =
        SlotSpec(SlotName("trailingContent"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ListItem"), version = 1) {
            metadata(
                displayName = "List item",
                category = Category.Basic,
                description =
                    "One row of a list: a headline, room for a line above and below " +
                        "it, and space at both ends for an icon or a value.",
                keywords = listOf("list", "row", "item", "entry"),
            )
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            slot(headlineContent)
            slot(overlineContent)
            slot(supportingContent)
            slot(leadingContent)
            slot(trailingContent)
            composeCall(KotlinSymbol("androidx.compose.material3", "ListItem")) {
                slot("headlineContent", LambdaTarget.NamedParam("headlineContent"))
                slot("overlineContent", LambdaTarget.NamedParam("overlineContent"))
                slot("supportingContent", LambdaTarget.NamedParam("supportingContent"))
                slot("leadingContent", LambdaTarget.NamedParam("leadingContent"))
                slot("trailingContent", LambdaTarget.NamedParam("trailingContent"))
            }
        }
}
