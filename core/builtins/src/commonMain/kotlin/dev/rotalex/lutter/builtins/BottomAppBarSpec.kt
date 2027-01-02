package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.BottomAppBar` spec: the bar across the bottom of a screen, holding actions and an optional floating button.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object BottomAppBarSpec {
    /** The content area; the scope it provides is the receiver Compose opens there. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Row),
        )

    /** The floatingActionButton area, receiverless as Compose declares it. */
    public val floatingActionButton: SlotSpec = SlotSpec(SlotName("floatingActionButton"), Cardinality.ZeroOrOne)

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.BottomAppBar"), version = 1) {
            metadata(
                displayName = "Bottom app bar",
                category = Category.Layout,
                description = "The bar across the bottom of a screen, holding actions and an optional floating button.",
                keywords = listOf("bottom", "app bar", "toolbar", "actions"),
            )
            property(containerColor)
            property(contentColor)
            slot(content)
            slot(floatingActionButton)
            composeCall(KotlinSymbol("androidx.compose.material3", "BottomAppBar")) {
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                slot("floatingActionButton", LambdaTarget.NamedParam("floatingActionButton"))
                slot("content", LambdaTarget.NamedParam("actions"))
            }
        }
}
