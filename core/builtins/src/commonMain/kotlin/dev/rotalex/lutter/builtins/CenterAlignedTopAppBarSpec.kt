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
 * The `m3.CenterAlignedTopAppBar` spec: the bar across the top of a screen with its title centred.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object CenterAlignedTopAppBarSpec {
    /** The title area, receiverless as Compose declares it. */
    public val title: SlotSpec = SlotSpec(SlotName("title"), Cardinality.ExactlyOne)

    /** The navigationIcon area, receiverless as Compose declares it. */
    public val navigationIcon: SlotSpec = SlotSpec(SlotName("navigationIcon"), Cardinality.ZeroOrOne)

    /** The actions area; the scope it provides is the receiver Compose opens there. */
    public val actions: SlotSpec =
        SlotSpec(
            SlotName("actions"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Row),
        )

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.CenterAlignedTopAppBar"), version = 1) {
            metadata(
                displayName = "Center aligned top app bar",
                category = Category.Layout,
                description = "The bar across the top of a screen with its title centred.",
                keywords = listOf("header", "title", "toolbar", "app bar", "top"),
            )
            property(AccessibilitySpecs.label)
            property(containerColor)
            property(contentColor)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            slot(title)
            slot(navigationIcon)
            slot(actions)
            composeCall(KotlinSymbol("androidx.compose.material3", "CenterAlignedTopAppBar")) {
                param(
                    "colors",
                    from = listOf(containerColor.key, contentColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "TopAppBarDefaults.topAppBarColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "titleContentColor",
                            ),
                        ),
                )
                slot("title", LambdaTarget.NamedParam("title"))
                slot("navigationIcon", LambdaTarget.NamedParam("navigationIcon"))
                slot("actions", LambdaTarget.NamedParam("actions"))
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
