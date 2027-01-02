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
 * The `m3.IconButton` spec: a tappable icon with no label of its own.
 *
 * The [ButtonSpec] shape plus the one state Material spells as a parameter: `enabled`
 * defaults to true, matching Compose's own default, so a document that never touches it
 * generates a call with no `enabled` argument and one that turns it off greys the icon and
 * stops the press. `onClick` is bound because Compose declares it with no default. The
 * content is exactly one, usually an icon, and receiverless, so it provides no scope.
 * Colours stay with `MaterialTheme`: the document model has no value for a colour set in
 * this position, so that parameter is omitted rather than faked. `IconButton` is a stable
 * Material 3 API, so there is no opt-in to spell.
 */
public object IconButtonSpec {
    /** Whether the button answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the button answers taps.",
        )

    /** What the button shows, exactly one; usually an icon. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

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

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.IconButton"), version = 1) {
            metadata(
                displayName = "Icon button",
                category = Category.Basic,
                description =
                    "A tappable icon, like the back arrow or search icon in a top bar. " +
                        "Give it something to do in Actions, and a spoken label so " +
                        "accessibility services can name it.",
                keywords = listOf("icon", "tap", "click", "action", "toolbar"),
            )
            property(enabled)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Button"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "IconButton")) {
                event(onClick, "onClick")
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
                            KotlinSymbol("androidx.compose.material3", "IconButtonDefaults.iconButtonColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "contentColor",
                            ),
                        ),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}
