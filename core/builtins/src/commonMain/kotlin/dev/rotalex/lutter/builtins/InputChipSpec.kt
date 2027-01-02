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
 * The `m3.InputChip` spec: a small pill standing for one thing the person already entered.
 *
 * The state follows [FilterChipSpec]'s shape — a required `selected` Bool and a press with no
 * argument — and the surface is one slot wider: Material gives this chip an `avatar` beside
 * the leading icon, for the little picture of the person or thing the chip names, and a
 * trailing icon that usually carries the remove cross. Shape, colours and border stay with
 * the theme; Material's `interactionSource` is not document data and is left unbound. The
 * optional slots are receiverless, as Compose declares them: the renderer passes nothing at
 * all for an empty one, while generated code still spells an empty lambda there, which
 * reserves that slot's padding — a generator limit this spec cannot express away, recorded
 * here rather than faked around.
 */
public object InputChipSpec {
    /** Whether this entry is the one picked out. Required: a chip without a state renders nothing meaningful. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the chip answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
        )

    /** The press. No argument: what tapping the entry does is the handler's decision. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The chip's words. Exactly one: a chip without a label says nothing. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ExactlyOne)

    /** An optional icon before the label. */
    public val leadingIcon: SlotSpec = SlotSpec(SlotName("leadingIcon"), Cardinality.ZeroOrOne)

    /** An optional little picture of whoever or whatever the chip names. */
    public val avatar: SlotSpec = SlotSpec(SlotName("avatar"), Cardinality.ZeroOrOne)

    /** An optional icon after the label, usually the cross that removes the entry. */
    public val trailingIcon: SlotSpec = SlotSpec(SlotName("trailingIcon"), Cardinality.ZeroOrOne)

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.InputChip"), version = 1) {
            metadata(
                displayName = "Input chip",
                category = Category.Input,
                description =
                    "A small pill for one thing already entered, like a person added " +
                        "to a message. It can carry a little picture and a remove cross.",
                keywords = listOf("chip", "pill", "tag", "entry", "token"),
            )
            property(selected)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(borderWidth)
            property(borderColor)
            property(enabled)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(label)
            slot(leadingIcon)
            slot(avatar)
            slot(trailingIcon)
            composeCall(KotlinSymbol("androidx.compose.material3", "InputChip")) {
                param("selected", from = selected)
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
                            KotlinSymbol("androidx.compose.material3", "InputChipDefaults.inputChipColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "labelColor",
                            ),
                        ),
                )
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                slot("leadingIcon", LambdaTarget.NamedParam("leadingIcon"))
                slot("avatar", LambdaTarget.NamedParam("avatar"))
                slot("trailingIcon", LambdaTarget.NamedParam("trailingIcon"))
            }
        }
}
