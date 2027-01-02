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
 * The `m3.Snackbar` spec: a short message bar with an optional action, usually shown briefly at the bottom.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object SnackbarSpec {
    /** Whether the action sits on its own line under the message. */
    public val actionOnNewLine: PropertySpec<Boolean> =
        prop("actionOnNewLine", TypeRef.Bool, default = Value.Bool(false), editor = EditorHints.Toggle)

    /** The content area, receiverless as Compose declares it. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The action area, receiverless as Compose declares it. */
    public val action: SlotSpec = SlotSpec(SlotName("action"), Cardinality.ZeroOrOne)

    /** The dismissAction area, receiverless as Compose declares it. */
    public val dismissAction: SlotSpec = SlotSpec(SlotName("dismissAction"), Cardinality.ZeroOrOne)

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** Action colour. */
    public val actionColor: PropertySpec<ColorArgb?> = colorProp("actionColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Snackbar"), version = 1) {
            metadata(
                displayName = "Snackbar",
                category = Category.Basic,
                description = "A short message bar with an optional action, usually shown briefly at the bottom.",
                keywords = listOf("snackbar", "message", "toast", "action"),
            )
            property(actionOnNewLine)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(actionColor)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            slot(content)
            slot(action)
            slot(dismissAction)
            composeCall(KotlinSymbol("androidx.compose.material3", "Snackbar")) {
                param("actionOnNewLine", from = actionOnNewLine)
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                param("actionContentColor", from = actionColor)
                slot("action", LambdaTarget.NamedParam("action"))
                slot("dismissAction", LambdaTarget.NamedParam("dismissAction"))
                slot("content", LambdaTarget.Trailing)
            }
        }
}
