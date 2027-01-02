package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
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
 * The `m3.OutlinedButton` spec: a button with an outline and no fill, for the secondary action beside a filled button.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object OutlinedButtonSpec {
    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop("enabled", TypeRef.Bool, default = Value.Bool(true), editor = EditorHints.Toggle)

    /** The press or dismissal, which a document names in the node's events. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The content area; the scope it provides is the receiver Compose opens there. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.ExactlyOne,
            provides = setOf(LayoutScopes.Row),
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.OutlinedButton"), version = 1) {
            metadata(
                displayName = "Outlined button",
                category = Category.Basic,
                description = "A button with an outline and no fill, for the secondary action beside a filled button.",
                keywords = listOf("button", "outline", "secondary", "tap"),
            )
            property(enabled)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "OutlinedButton")) {
                param("enabled", from = enabled)
                event(onClick, "onClick")
                slot("content", LambdaTarget.Trailing)
            }
        }
}
