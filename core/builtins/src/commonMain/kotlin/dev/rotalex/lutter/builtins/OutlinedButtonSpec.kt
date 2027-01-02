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

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The resting elevation. */
    public val elevation: PropertySpec<Float?> = TransversalProps.elevation()

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** Content padding at the start. */
    public val paddingStart: PropertySpec<Float?> = TransversalProps.paddingStart()

    /** Content padding at the top. */
    public val paddingTop: PropertySpec<Float?> = TransversalProps.paddingTop()

    /** Content padding at the end. */
    public val paddingEnd: PropertySpec<Float?> = TransversalProps.paddingEnd()

    /** Content padding at the bottom. */
    public val paddingBottom: PropertySpec<Float?> = TransversalProps.paddingBottom()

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
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(elevation)
            property(borderWidth)
            property(borderColor)
            property(paddingStart)
            property(paddingTop)
            property(paddingEnd)
            property(paddingBottom)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "OutlinedButton")) {
                param("enabled", from = enabled)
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
                            KotlinSymbol("androidx.compose.material3", "ButtonDefaults.outlinedButtonColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "contentColor",
                            ),
                        ),
                )
                param(
                    "elevation",
                    from = listOf(elevation.key),
                    emit =
                        elevationEmit(
                            KotlinSymbol("androidx.compose.material3", "ButtonDefaults.outlinedButtonElevation"),
                            elevation,
                        ),
                )
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                param(
                    "contentPadding",
                    from =
                        listOf(
                            paddingStart.key,
                            paddingTop.key,
                            paddingEnd.key,
                            paddingBottom.key,
                        ),
                    emit =
                        contentPaddingEmit(
                            paddingStart,
                            paddingTop,
                            paddingEnd,
                            paddingBottom,
                        ),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}
