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
 * The `m3.Button` spec: one label slot and one declared press, no properties of its own.
 *
 * `onClick` is bound because Compose declares `onClick` with no default, so a button whose
 * handler the document wrote has nowhere to put it and one whose document did not has a call
 * that does not compile.
 */
public object ButtonSpec {
    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the control answers taps.",
        )

    /** The label. Exactly one, per; the row scope is what `Button` puts there. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.ExactlyOne,
            provides = setOf(LayoutScopes.Row),
        )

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
        componentSpec(ComponentType("m3.Button"), version = 1) {
            metadata(
                displayName = "Button",
                category = Category.Basic,
                description =
                    "A tappable button. Give it something to do in Actions: show a " +
                        "dialog, change a value, or go to another page.",
                keywords = listOf("tap", "click", "action"),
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
            composeCall(KotlinSymbol("androidx.compose.material3", "Button")) {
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
                            KotlinSymbol("androidx.compose.material3", "ButtonDefaults.buttonColors"),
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
                            KotlinSymbol("androidx.compose.material3", "ButtonDefaults.buttonElevation"),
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
