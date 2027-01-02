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
 * The `m3.AlertDialog` spec: a window that asks one question and offers a confirming and a dismissing answer.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object AlertDialogSpec {
    /** Whether the dialog is open. Required: a window without a state is an unconditional window. */
    public val visible: PropertySpec<Boolean> =
        prop("visible", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** The press or dismissal, which a document names in the node's events. */
    public val onDismiss: EventSpec = EventSpec(EventKey("onDismiss"))

    /** The title area, receiverless as Compose declares it. */
    public val title: SlotSpec = SlotSpec(SlotName("title"), Cardinality.ZeroOrOne)

    /** The text area, receiverless as Compose declares it. */
    public val text: SlotSpec = SlotSpec(SlotName("text"), Cardinality.ZeroOrOne)

    /** The icon area, receiverless as Compose declares it. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ZeroOrOne)

    /** The confirmButton area, receiverless as Compose declares it. */
    public val confirmButton: SlotSpec = SlotSpec(SlotName("confirmButton"), Cardinality.ExactlyOne)

    /** The dismissButton area, receiverless as Compose declares it. */
    public val dismissButton: SlotSpec = SlotSpec(SlotName("dismissButton"), Cardinality.ZeroOrOne)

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
        componentSpec(ComponentType("m3.AlertDialog"), version = 1) {
            metadata(
                displayName = "Alert dialog",
                category = Category.Layout,
                description = "A window that asks one question and offers a confirming and a dismissing answer.",
                keywords = listOf("dialog", "alert", "confirm", "popup", "window"),
            )
            property(visible)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            event(onDismiss)
            slot(title)
            slot(text)
            slot(icon)
            slot(confirmButton)
            slot(dismissButton)
            composeCall(KotlinSymbol("androidx.compose.material3", "AlertDialog")) {
                event(onDismiss, "onDismissRequest")
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("textContentColor", from = contentColor)
                slot("title", LambdaTarget.NamedParam("title"))
                slot("text", LambdaTarget.NamedParam("text"))
                slot("icon", LambdaTarget.NamedParam("icon"))
                slot("confirmButton", LambdaTarget.NamedParam("confirmButton"))
                slot("dismissButton", LambdaTarget.NamedParam("dismissButton"))
                guard(visible.key)
            }
        }
}
