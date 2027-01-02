package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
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
 * The `m3.NavigationRailItem` spec: one destination in a navigation rail: an icon, an optional label and a selection.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object NavigationRailItemSpec {
    /** Whether this entry is the selected one. Required: an entry without a state renders nothing meaningful. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop("enabled", TypeRef.Bool, default = Value.Bool(true), editor = EditorHints.Toggle)

    /** The press or dismissal, which a document names in the node's events. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The icon area, receiverless as Compose declares it. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ExactlyOne)

    /** The label area, receiverless as Compose declares it. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ZeroOrOne)

    /** Whether the label always shows, or only when selected. */
    public val alwaysShowLabel: PropertySpec<Boolean> = boolProp("alwaysShowLabel", default = true)

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.NavigationRailItem"), version = 1) {
            metadata(
                displayName = "Navigation rail item",
                category = Category.Basic,
                description = "One destination in a navigation rail: an icon, an optional label and a selection.",
                keywords = listOf("navigation", "rail", "item", "destination"),
            )
            property(selected)
            property(containerColor)
            property(contentColor)
            property(enabled)
            property(alwaysShowLabel)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Tab"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(icon)
            slot(label)
            composeCall(KotlinSymbol("androidx.compose.material3", "NavigationRailItem")) {
                param("selected", from = selected)
                param("enabled", from = enabled)
                param("alwaysShowLabel", from = alwaysShowLabel)
                event(onClick, "onClick")
                param(
                    "colors",
                    from = listOf(containerColor.key, contentColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "NavigationRailItemDefaults.colors"),
                            listOf(
                                containerColor to "selectedIndicatorColor",
                                contentColor to "selectedIconColor",
                            ),
                        ),
                )
                slot("icon", LambdaTarget.NamedParam("icon"))
                slot("label", LambdaTarget.NamedParam("label"))
            }
        }
}
