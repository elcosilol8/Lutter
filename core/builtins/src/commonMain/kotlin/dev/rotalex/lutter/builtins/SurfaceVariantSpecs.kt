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
 * The pressable `Surface` overloads, one spec per overload.
 *
 * Compose spells clickable, selectable and toggleable surfaces as three calls
 * with different required parameters, so one document type cannot emit all
 * three through a single binding. Each variant is its own placeable with a
 * friendly name, sharing the plain surface's colour, shape and elevation fields.
 */
public object ClickableSurfaceSpec {
    /** Whether the surface answers presses. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** The container colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The tonal elevation. */
    public val tonalElevation: PropertySpec<Float?> = dpProp("tonalElevation", max = 24.0)

    /** The shadow elevation. */
    public val shadowElevation: PropertySpec<Float?> = dpProp("shadowElevation", max = 24.0)

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** The content, one child deep. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The press. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ClickableSurface"), version = 1) {
            metadata(displayName = "Clickable surface", category = Category.Layout)
            property(enabled)
            property(color)
            property(contentColor)
            property(shape)
            property(cornerRadius)
            property(tonalElevation)
            property(shadowElevation)
            property(borderWidth)
            property(borderColor)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "Surface")) {
                event(onClick, "onClick")
                param("enabled", from = enabled)
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("color", from = color)
                param("contentColor", from = contentColor)
                param("tonalElevation", from = tonalElevation)
                param("shadowElevation", from = shadowElevation)
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}

/** The selectable `Surface` overload: a surface that is the chosen one or not. */
public object SelectableSurfaceSpec {
    /** Whether this surface is the selected one. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the surface answers presses. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** The container colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The tonal elevation. */
    public val tonalElevation: PropertySpec<Float?> = dpProp("tonalElevation", max = 24.0)

    /** The shadow elevation. */
    public val shadowElevation: PropertySpec<Float?> = dpProp("shadowElevation", max = 24.0)

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** The content, one child deep. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The press. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SelectableSurface"), version = 1) {
            metadata(displayName = "Selectable surface", category = Category.Layout)
            property(selected)
            property(enabled)
            property(color)
            property(contentColor)
            property(shape)
            property(cornerRadius)
            property(tonalElevation)
            property(shadowElevation)
            property(borderWidth)
            property(borderColor)
            event(onClick)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "Surface")) {
                param("selected", from = selected)
                event(onClick, "onClick")
                param("enabled", from = enabled)
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("color", from = color)
                param("contentColor", from = contentColor)
                param("tonalElevation", from = tonalElevation)
                param("shadowElevation", from = shadowElevation)
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}

/** The toggleable `Surface` overload: a surface that is on or off. */
public object ToggleableSurfaceSpec {
    /** Whether the surface is on. */
    public val checked: PropertySpec<Boolean> =
        prop("checked", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the surface answers presses. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** The container colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The tonal elevation. */
    public val tonalElevation: PropertySpec<Float?> = dpProp("tonalElevation", max = 24.0)

    /** The shadow elevation. */
    public val shadowElevation: PropertySpec<Float?> = dpProp("shadowElevation", max = 24.0)

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** The content, one child deep. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.ExactlyOne)

    /** The press, carrying the new checked state. */
    public val onCheckedChange: EventSpec =
        EventSpec(
            EventKey("onCheckedChange"),
            listOf(
                dev.rotalex.lutter.schema.component
                    .EventArgSpec("checked", TypeRef.Bool),
            ),
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.ToggleableSurface"), version = 1) {
            metadata(displayName = "Toggleable surface", category = Category.Layout)
            property(checked)
            property(enabled)
            property(color)
            property(contentColor)
            property(shape)
            property(cornerRadius)
            property(tonalElevation)
            property(shadowElevation)
            property(borderWidth)
            property(borderColor)
            event(onCheckedChange)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "Surface")) {
                param("checked", from = checked)
                event(onCheckedChange, param = "onCheckedChange", lambdaParams = listOf("checked"))
                param("enabled", from = enabled)
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("color", from = color)
                param("contentColor", from = contentColor)
                param("tonalElevation", from = tonalElevation)
                param("shadowElevation", from = shadowElevation)
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                slot("content", LambdaTarget.Trailing)
            }
        }
}
