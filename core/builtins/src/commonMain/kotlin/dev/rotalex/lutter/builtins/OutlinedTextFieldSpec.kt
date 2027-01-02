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
import dev.rotalex.lutter.schema.component.EventArgSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.OutlinedTextField` spec: a text field with an outline, for typing a value the page remembers.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object OutlinedTextFieldSpec {
    /** The text. Required, because a field with nothing in it has nothing to render. */
    public val value: PropertySpec<String> =
        prop("value", TypeRef.Str, required = true, editor = EditorHints.Text())

    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop("enabled", TypeRef.Bool, default = Value.Bool(true), editor = EditorHints.Toggle)

    /** Whether the text can be read but not edited. */
    public val readOnly: PropertySpec<Boolean> =
        prop("readOnly", TypeRef.Bool, default = Value.Bool(false), editor = EditorHints.Toggle)

    /** Whether the field stays on one line. */
    public val singleLine: PropertySpec<Boolean> =
        prop("singleLine", TypeRef.Bool, default = Value.Bool(false), editor = EditorHints.Toggle)

    /** The change, carrying its new value as its one handler argument. */
    public val onValueChange: EventSpec =
        EventSpec(EventKey("onValueChange"), listOf(EventArgSpec("value", TypeRef.Str)))

    /** The label area, receiverless as Compose declares it. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ZeroOrOne)

    /** The placeholder area, receiverless as Compose declares it. */
    public val placeholder: SlotSpec = SlotSpec(SlotName("placeholder"), Cardinality.ZeroOrOne)

    /** The leadingIcon area, receiverless as Compose declares it. */
    public val leadingIcon: SlotSpec = SlotSpec(SlotName("leadingIcon"), Cardinality.ZeroOrOne)

    /** The trailingIcon area, receiverless as Compose declares it. */
    public val trailingIcon: SlotSpec = SlotSpec(SlotName("trailingIcon"), Cardinality.ZeroOrOne)

    /** The supportingText area, receiverless as Compose declares it. */
    public val supportingText: SlotSpec = SlotSpec(SlotName("supportingText"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.OutlinedTextField"), version = 1) {
            metadata(
                displayName = "Outlined text field",
                category = Category.Input,
                description = "A text field with an outline, for typing a value the page remembers.",
                keywords = listOf("text field", "input", "outline", "typing"),
            )
            property(value)
            property(enabled)
            property(readOnly)
            property(singleLine)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onValueChange)
            slot(label)
            slot(placeholder)
            slot(leadingIcon)
            slot(trailingIcon)
            slot(supportingText)
            composeCall(KotlinSymbol("androidx.compose.material3", "OutlinedTextField")) {
                param("value", from = value)
                param("enabled", from = enabled)
                param("readOnly", from = readOnly)
                param("singleLine", from = singleLine)
                event(onValueChange, param = "onValueChange", lambdaParams = listOf("value"))
                slot("label", LambdaTarget.NamedParam("label"))
                slot("placeholder", LambdaTarget.NamedParam("placeholder"))
                slot("leadingIcon", LambdaTarget.NamedParam("leadingIcon"))
                slot("trailingIcon", LambdaTarget.NamedParam("trailingIcon"))
                slot("supportingText", LambdaTarget.NamedParam("supportingText"))
            }
        }
}
