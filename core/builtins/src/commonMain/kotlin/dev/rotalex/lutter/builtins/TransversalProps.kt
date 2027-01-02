package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.prop

/**
 * Shared parameter spellings for the visual facts many components carry.
 *
 * A colour pair, a shape with a corner radius, a border, a content padding and an
 * elevation mean the same thing on a button, a card and a chip, so they are declared
 * once here and each spec binds them to its own defaults factory. The inspector
 * edits friendly fields; the emission cases spell the factory call Compose wants,
 * one case per written subset so an unwritten field keeps the theme's answer.
 */
public object TransversalProps {
    /** A container colour field. */
    public fun containerColor(): PropertySpec<ColorArgb?> =
        colorProp("containerColor", doc = "The colour behind the content. Unwritten keeps the theme colour.")

    /** A content colour field. */
    public fun contentColor(): PropertySpec<ColorArgb?> =
        colorProp("contentColor", doc = "The colour of the content itself. Unwritten keeps the theme colour.")

    /** A shape choice field. */
    public fun shape(): PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
            doc = "The outline shape. Unwritten keeps the usual shape for this kind of element.",
        )

    /** A corner radius; written, it spells a rounded shape on its own. */
    public fun cornerRadius(): PropertySpec<Float?> =
        dpProp("cornerRadius", max = 64.0, doc = "How rounded the corners are. Unwritten keeps the usual shape.")

    /** A border width field. */
    public fun borderWidth(): PropertySpec<Float?> =
        dpProp(
            "borderWidth",
            max = 8.0,
            doc = "How thick the outline is. It shows once a border colour is also written.",
        )

    /** A border colour field. */
    public fun borderColor(): PropertySpec<ColorArgb?> =
        colorProp("borderColor", doc = "The outline colour. It shows once a border width is also written.")

    /** A resting elevation field. */
    public fun elevation(): PropertySpec<Float?> =
        dpProp(
            "elevation",
            max = 24.0,
            doc = "How far it floats above what is behind it. Unwritten keeps the usual height.",
        )

    /** Content padding on the start edge. */
    public fun paddingStart(): PropertySpec<Float?> =
        dpProp(
            "paddingStart",
            max = 64.0,
            doc = "Space inside the start edge. Writing any edge sets the others to none.",
        )

    /** Content padding on the top edge. */
    public fun paddingTop(): PropertySpec<Float?> =
        dpProp("paddingTop", max = 64.0, doc = "Space inside the top edge. Writing any edge sets the others to none.")

    /** Content padding on the end edge. */
    public fun paddingEnd(): PropertySpec<Float?> =
        dpProp("paddingEnd", max = 64.0, doc = "Space inside the end edge. Writing any edge sets the others to none.")

    /** Content padding on the bottom edge. */
    public fun paddingBottom(): PropertySpec<Float?> =
        dpProp(
            "paddingBottom",
            max = 64.0,
            doc = "Space inside the bottom edge. Writing any edge sets the others to none.",
        )
}

/**
 * Emission for a `colors` parameter fed by colour fields through a defaults factory.
 *
 * [fields] pairs each property with the factory parameter it feeds; every non-empty
 * subset is one case, largest first, so the written fields are exactly the spelled
 * arguments and the rest keep the factory's themed defaults.
 */
internal fun colorsEmit(
    factory: KotlinSymbol,
    fields: List<Pair<PropertySpec<ColorArgb?>, String>>,
): ValueEmit {
    val subsets =
        (1 until (1 shl fields.size))
            .map { mask -> fields.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
            .sortedByDescending { it.size }
    return ValueEmit.Cases(
        subsets.map { subset ->
            val args =
                subset.joinToString(", ") { (prop, param) ->
                    "$param = {${prop.key.value}}"
                }
            EmitCase(
                subset.map { it.first.key }.toSet(),
                "${factory.name}($args)",
                listOf(ownerImport(factory)),
            )
        },
    )
}

/** Emission for a `shape` parameter: a corner radius spells the rounded shape. */
internal fun shapeEmit(
    shape: PropertySpec<String>,
    cornerRadius: PropertySpec<Float?>,
): ValueEmit =
    ValueEmit.Cases(
        listOf(
            EmitCase(
                setOf(cornerRadius.key),
                "RoundedCornerShape({cornerRadius})",
                listOf(KotlinSymbol("androidx.compose.foundation.shape", "RoundedCornerShape")),
            ),
            EmitCase(setOf(shape.key), "{shape}"),
        ),
    )

/** Emission for a `border` parameter fed by a width and a colour. */
internal fun borderEmit(
    width: PropertySpec<Float?>,
    color: PropertySpec<ColorArgb?>,
): ValueEmit =
    ValueEmit.Cases(
        listOf(
            EmitCase(
                setOf(width.key, color.key),
                "BorderStroke(width = {borderWidth}, color = {borderColor})",
                listOf(KotlinSymbol("androidx.compose.foundation", "BorderStroke")),
            ),
        ),
    )

/**
 * Emission for a `contentPadding` parameter fed by four edge fields.
 *
 * Every non-empty subset is one case, largest first; an unwritten edge spells
 * zero, so writing one edge means exactly that edge, in codegen and renderer
 * alike. Writing none omits the parameter and keeps the component default.
 */
internal fun contentPaddingEmit(
    start: PropertySpec<Float?>,
    top: PropertySpec<Float?>,
    end: PropertySpec<Float?>,
    bottom: PropertySpec<Float?>,
): ValueEmit {
    val edges =
        listOf(
            start to "start",
            top to "top",
            end to "end",
            bottom to "bottom",
        )
    val subsets =
        (1 until (1 shl edges.size))
            .map { mask -> edges.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
            .sortedByDescending { it.size }
    return ValueEmit.Cases(
        subsets.map { subset ->
            val args =
                edges.joinToString(", ") { (prop, param) ->
                    if (subset.any { it.first.key == prop.key }) {
                        "$param = {${prop.key.value}}"
                    } else {
                        "$param = 0.dp"
                    }
                }
            EmitCase(
                subset.map { it.first.key }.toSet(),
                "PaddingValues($args)",
                listOf(
                    KotlinSymbol("androidx.compose.foundation.layout", "PaddingValues"),
                    KotlinSymbol("androidx.compose.ui.unit", "dp"),
                ),
            )
        },
    )
}

/** Emission for an elevation parameter fed by one resting-elevation field. */
internal fun elevationEmit(
    factory: KotlinSymbol,
    elevation: PropertySpec<Float?>,
    param: String = "defaultElevation",
): ValueEmit =
    ValueEmit.Cases(
        listOf(
            EmitCase(
                setOf(elevation.key),
                "${factory.name}($param = {elevation})",
                listOf(ownerImport(factory)),
            ),
        ),
    )

/**
 * The import a factory pattern needs: the owning defaults object.
 *
 * A factory symbol names `CardDefaults.cardColors`, and the pattern spells
 * that whole path, so the import is `CardDefaults` itself. Importing the
 * member path instead leaves the owner unresolved in generated code.
 */
internal fun ownerImport(factory: KotlinSymbol): KotlinSymbol =
    KotlinSymbol(factory.packageName, factory.name.substringBefore('.'))
