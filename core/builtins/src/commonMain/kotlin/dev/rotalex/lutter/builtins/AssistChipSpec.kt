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
 * The `m3.AssistChip` spec: a small tappable pill that offers one helpful action.
 *
 * The shape follows [ButtonSpec] — a press with no argument and one label — narrowed to the
 * chip's own surface: an optional icon on either side of the label and an `enabled` switch,
 * because a chip that cannot be turned off forces a document to hide it instead. Shape, colours
 * and border stay with the theme, the same call [CardSpec] makes; Material's `interactionSource`
 * is not document data and is left unbound. The icon slots are receiverless, as Compose declares
 * them, and optional: the renderer passes no icon at all for an empty slot, while generated code
 * still spells an empty lambda there, which reserves the icon's padding — a generator limit this
 * spec cannot express away, recorded here rather than faked around.
 */
public object AssistChipSpec {
    /** Whether the chip answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
        )

    /** The press. No argument: which action runs is the handler's own decision. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The chip's words. Exactly one: a chip without a label says nothing. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ExactlyOne)

    /** An optional icon before the label. */
    public val leadingIcon: SlotSpec = SlotSpec(SlotName("leadingIcon"), Cardinality.ZeroOrOne)

    /** An optional icon after the label. */
    public val trailingIcon: SlotSpec = SlotSpec(SlotName("trailingIcon"), Cardinality.ZeroOrOne)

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

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.AssistChip"), version = 1) {
            metadata(
                displayName = "Assist chip",
                category = Category.Basic,
                description =
                    "A small pill that offers one helpful action, like adding an event " +
                        "or opening directions. Tap it and something happens.",
                keywords = listOf("chip", "pill", "action", "shortcut"),
            )
            property(enabled)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(elevation)
            property(borderWidth)
            property(borderColor)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(label)
            slot(leadingIcon)
            slot(trailingIcon)
            composeCall(KotlinSymbol("androidx.compose.material3", "AssistChip")) {
                event(onClick, "onClick")
                slot("label", LambdaTarget.NamedParam("label"))
                param("enabled", from = enabled)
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
                            KotlinSymbol("androidx.compose.material3", "AssistChipDefaults.assistChipColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "labelColor",
                            ),
                        ),
                )
                param(
                    "elevation",
                    from = listOf(elevation.key),
                    emit =
                        elevationEmit(
                            KotlinSymbol("androidx.compose.material3", "AssistChipDefaults.assistChipElevation"),
                            elevation,
                            param = "elevation",
                        ),
                )
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                slot("leadingIcon", LambdaTarget.NamedParam("leadingIcon"))
                slot("trailingIcon", LambdaTarget.NamedParam("trailingIcon"))
            }
        }
}
