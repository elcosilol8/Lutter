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
 * The `m3.FilterChip` spec: a small pill that turns one filter on or off.
 *
 * The state follows [NavigationItemSpec]'s `selected` idiom — a required Bool the document
 * binds to its own state — and the press carries no argument, because Material hands the
 * handler nothing: flipping the state is the handler's job, the same split the navigation
 * item makes. An optional icon sits on either side of the label and `enabled` turns the chip
 * off without hiding it. Shape, colours and border stay with the theme; Material's
 * `interactionSource` is not document data and is left unbound. The icon slots are
 * receiverless, as Compose declares them, and optional: the renderer passes no icon at all
 * for an empty slot, while generated code still spells an empty lambda there, which reserves
 * the icon's padding — a generator limit this spec cannot express away, recorded here rather
 * than faked around.
 */
public object FilterChipSpec {
    /** Whether this filter is on. Required: a filter chip without a state renders nothing meaningful. */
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

    /** The press. No argument: the handler flips the state the document bound. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The chip's words. Exactly one: a chip without a label says nothing. */
    public val label: SlotSpec = SlotSpec(SlotName("label"), Cardinality.ExactlyOne)

    /** An optional icon before the label, often a check mark while selected. */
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
        componentSpec(ComponentType("m3.FilterChip"), version = 1) {
            metadata(
                displayName = "Filter chip",
                category = Category.Input,
                description =
                    "A small pill that turns one filter on or off, like showing only " +
                        "favourites. It stays highlighted while it is on.",
                keywords = listOf("chip", "pill", "filter", "toggle", "select"),
            )
            property(selected)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(elevation)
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
            slot(trailingIcon)
            composeCall(KotlinSymbol("androidx.compose.material3", "FilterChip")) {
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
                            KotlinSymbol("androidx.compose.material3", "FilterChipDefaults.filterChipColors"),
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
                            KotlinSymbol("androidx.compose.material3", "FilterChipDefaults.filterChipElevation"),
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
