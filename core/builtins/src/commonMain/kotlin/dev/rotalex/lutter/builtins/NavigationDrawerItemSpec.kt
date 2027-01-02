package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.NavigationDrawerItem` spec: one destination in a navigation drawer: a label, an optional icon and badge, and
 * a selection.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object NavigationDrawerItemSpec {
    /** Whether this entry is the selected one. Required: an entry without a state renders nothing meaningful. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** The press or dismissal, which a document names in the node's events. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The label area, receiverless as Compose declares it. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ExactlyOne)

    /** The icon area, receiverless as Compose declares it. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ZeroOrOne)

    /** The badge area, receiverless as Compose declares it. */
    public val badge: SlotSpec = SlotSpec(SlotName("badge"), Cardinality.ZeroOrOne)

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.NavigationDrawerItem"), version = 1) {
            metadata(
                displayName = "Navigation drawer item",
                category = Category.Basic,
                description =
                    "One destination in a navigation drawer: a label, an optional icon and " +
                        "badge, and a selection.",
                keywords = listOf("navigation", "drawer", "item", "destination"),
            )
            property(selected)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Tab"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(label)
            slot(icon)
            slot(badge)
            composeCall(KotlinSymbol("androidx.compose.material3", "NavigationDrawerItem")) {
                param("selected", from = selected)
                event(onClick, "onClick")
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param(
                    "colors",
                    from = listOf(containerColor.key, contentColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "NavigationDrawerItemDefaults.colors"),
                            listOf(
                                containerColor to "selectedContainerColor",
                                contentColor to "selectedTextColor",
                            ),
                        ),
                )
                slot("label", LambdaTarget.NamedParam("label"))
                slot("icon", LambdaTarget.NamedParam("icon"))
                slot("badge", LambdaTarget.NamedParam("badge"))
            }
        }
}
