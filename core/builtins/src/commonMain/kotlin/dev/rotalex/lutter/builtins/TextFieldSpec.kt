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
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.EventArgSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.TextField` spec, read-only scope: `value` renders, the edit does not.
 *
 * The edit is an event rather than a property because puts a handler in `Node.events` as
 * an `ActionSequence` and keeps lambdas out of `TypeRef`; a property spelling would need a
 * value kind the closed union does not have.
 */
public object TextFieldSpec {
    /** The text. Required, because a field with nothing in it has nothing to render. */
    public val value: PropertySpec<String> = prop("value", TypeRef.Str, required = true, editor = EditorHints.Text())

    /** The edit, carrying the new text as its one handler argument. */
    public val onValueChange: EventSpec =
        EventSpec(
            EventKey("onValueChange"),
            listOf(EventArgSpec("value", TypeRef.Str)),
        )

    /** Most lines before scrolling. */
    public val maxLines: PropertySpec<Int?> = intProp("maxLines", max = 20.0)

    /** Fewest lines the field reserves. */
    public val minLines: PropertySpec<Int?> = intProp("minLines", max = 20.0)

    /** Whether the field shows its error state. */
    public val isError: PropertySpec<Boolean> = boolProp("isError", default = false)

    /** Which keyboard the field asks for. */
    public val keyboardType: PropertySpec<String> = choiceProp("keyboardType", KeyboardTypeSpec.Type)

    /** Whether the field answers taps. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** Whether the text can be read but not edited. */
    public val readOnly: PropertySpec<Boolean> = boolProp("readOnly", default = false)

    /** Whether the field stays on one line. */
    public val singleLine: PropertySpec<Boolean> = boolProp("singleLine", default = false)

    /** The label area. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ZeroOrOne)

    /** The placeholder area. */
    public val placeholder: SlotSpec = SlotSpec(SlotName("placeholder"), Cardinality.ZeroOrOne)

    /** The leading icon area. */
    public val leadingIcon: SlotSpec = SlotSpec(SlotName("leadingIcon"), Cardinality.ZeroOrOne)

    /** The trailing icon area. */
    public val trailingIcon: SlotSpec = SlotSpec(SlotName("trailingIcon"), Cardinality.ZeroOrOne)

    /** The supporting text area. */
    public val supportingText: SlotSpec =
        SlotSpec(SlotName("supportingText"), Cardinality.ZeroOrOne)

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
        componentSpec(ComponentType("m3.TextField"), version = 1) {
            metadata(displayName = "TextField", category = Category.Input)
            property(value)
            property(enabled)
            property(readOnly)
            property(singleLine)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(maxLines)
            property(minLines)
            property(isError)
            property(keyboardType)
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
            composeCall(KotlinSymbol("androidx.compose.material3", "TextField")) {
                param("value", from = value)
                param("enabled", from = enabled)
                param("readOnly", from = readOnly)
                param("singleLine", from = singleLine)
                param("maxLines", from = maxLines)
                param("minLines", from = minLines)
                param("isError", from = isError)
                param(
                    "keyboardOptions",
                    from = listOf(keyboardType.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(keyboardType.key),
                                    "KeyboardOptions(keyboardType = {keyboardType})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.text",
                                            "KeyboardOptions",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                )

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
                            KotlinSymbol("androidx.compose.material3", "TextFieldDefaults.colors"),
                            listOf(
                                containerColor to "focusedContainerColor",
                                contentColor to "focusedTextColor",
                            ),
                        ),
                )
                event(onValueChange, param = "onValueChange", lambdaParams = listOf("value"))
                slot("label", LambdaTarget.NamedParam("label"))
                slot("placeholder", LambdaTarget.NamedParam("placeholder"))
                slot("leadingIcon", LambdaTarget.NamedParam("leadingIcon"))
                slot("trailingIcon", LambdaTarget.NamedParam("trailingIcon"))
                slot("supportingText", LambdaTarget.NamedParam("supportingText"))
            }
        }
}
