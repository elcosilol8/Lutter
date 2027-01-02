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
 * The `m3.ExtendedFloatingActionButton` spec: the floating button that also says its action.
 *
 * This binds Material's text-and-icon overload, so the two slots are the parameters that
 * overload declares with no default and both are exactly one: the words and the icon beside
 * them. `expanded` is the one state that overload spells as a parameter; it defaults to
 * true, matching Compose's own default, so a document that never touches it generates a
 * call with no `expanded` argument and one that turns it off collapses the button to its
 * icon. `onClick` is bound because Compose declares it with no default. Neither slot
 * carries a receiver, so neither provides a scope. Shape, container and content colours
 * and elevation stay with `MaterialTheme`: the document model has no value for a shape or
 * a colour set in this position, so those parameters are omitted rather than faked, and
 * the generated call takes Material's defaults. `ExtendedFloatingActionButton` is a stable
 * Material 3 API, so there is no opt-in to spell.
 */
public object ExtendedFloatingActionButtonSpec {
    /** Whether the words show beside the icon. On unless the document turns it off. */
    public val expanded: PropertySpec<Boolean> =
        prop(
            "expanded",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the words show beside the icon.",
        )

    /** The words naming the action, exactly one; usually a text. */
    public val text: SlotSpec = SlotSpec(SlotName("text"), Cardinality.ExactlyOne)

    /** The icon beside the words, exactly one. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ExactlyOne)

    /** The press, which a document names in the node's events and the binding receives. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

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

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ExtendedFloatingActionButton"), version = 1) {
            metadata(
                displayName = "Extended floating action button",
                category = Category.Basic,
                description =
                    "The wide floating button in the corner that shows an icon and words " +
                        "for the one main action, like adding something new. Give it " +
                        "something to do in Actions.",
                keywords = listOf("fab", "floating", "extended", "add", "create", "main action"),
            )
            property(expanded)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(elevation)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(text)
            slot(icon)
            composeCall(KotlinSymbol("androidx.compose.material3", "ExtendedFloatingActionButton")) {
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                param(
                    "elevation",
                    from = listOf(elevation.key),
                    emit =
                        elevationEmit(
                            KotlinSymbol("androidx.compose.material3", "FloatingActionButtonDefaults.elevation"),
                            elevation,
                        ),
                )
                slot("text", LambdaTarget.NamedParam("text"))
                slot("icon", LambdaTarget.NamedParam("icon"))
                event(onClick, "onClick")
                param("expanded", from = expanded)
            }
        }
}
