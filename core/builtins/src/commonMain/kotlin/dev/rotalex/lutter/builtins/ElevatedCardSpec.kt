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
 * The `m3.ElevatedCard` spec: a card lifted on a shadow, grouping related content above the page.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object ElevatedCardSpec {
    /** The content area; the scope it provides is the receiver Compose opens there. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Column),
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ElevatedCard"), version = 1) {
            metadata(
                displayName = "Elevated card",
                category = Category.Basic,
                description = "A card lifted on a shadow, grouping related content above the page.",
                keywords = listOf("card", "elevated", "shadow", "surface"),
            )
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "ElevatedCard")) {
                slot("content", LambdaTarget.Trailing)
            }
        }
}
