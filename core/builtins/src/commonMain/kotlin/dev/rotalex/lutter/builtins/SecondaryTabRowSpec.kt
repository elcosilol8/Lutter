package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.SecondaryTabRow` spec: the secondary strip of tabs under a primary one, tabs sharing the width.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object SecondaryTabRowSpec {
    /** Position of the selected tab, counting from zero. */
    public val selectedTabIndex: PropertySpec<Int> =
        prop(
            "selectedTabIndex",
            TypeRef.Int32,
            default = Value.Int32(0),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    step = 1.0,
                    hardRange = true,
                ),
        )

    /** The content area, receiverless as Compose declares it. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SecondaryTabRow"), version = 1) {
            metadata(
                displayName = "Secondary tab row",
                category = Category.Layout,
                description = "The secondary strip of tabs under a primary one, tabs sharing the width.",
                keywords = listOf("tabs", "secondary", "tab strip", "sections"),
            )
            property(selectedTabIndex)
            property(containerColor)
            property(contentColor)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "SecondaryTabRow")) {
                param("selectedTabIndex", from = selectedTabIndex, omitWhenDefault = false)
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                slot("content", LambdaTarget.Trailing)
            }
        }
}
