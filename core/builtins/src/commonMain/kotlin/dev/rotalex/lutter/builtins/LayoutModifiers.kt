package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ScopeId
import dev.rotalex.lutter.schema.component.prop
import dev.rotalex.lutter.schema.modifier.ModifierEmit
import dev.rotalex.lutter.schema.modifier.ModifierMetadata
import dev.rotalex.lutter.schema.modifier.ModifierSpec

/** `layout.fillMaxSize`: both axes take the space the parent offers, or a fraction of it. */
public object FillMaxSizeModifier {
    /** The fraction of the offered space taken. Absent takes all of it. */
    public val fraction: PropertySpec<Float> =
        prop(
            "fraction",
            TypeRef.Float32,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Percent,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.fillMaxSize"),
            metadata = ModifierMetadata("Fill max size", "Takes all the space the parent offers"),
            params = listOf(fraction),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "fillMaxSize"),
                    listOf(
                        EmitCase(setOf(fraction.key), "fillMaxSize(fraction = {fraction})"),
                        EmitCase(emptySet(), "fillMaxSize()"),
                    ),
                ),
        )
}

/** `layout.fillMaxWidth`: the horizontal axis only, or a fraction of it. */
public object FillMaxWidthModifier {
    /** The fraction of the offered space taken. Absent takes all of it. */
    public val fraction: PropertySpec<Float> =
        prop(
            "fraction",
            TypeRef.Float32,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Percent,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.fillMaxWidth"),
            metadata = ModifierMetadata("Fill max width", "Takes the width the parent offers"),
            params = listOf(fraction),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "fillMaxWidth"),
                    listOf(
                        EmitCase(setOf(fraction.key), "fillMaxWidth(fraction = {fraction})"),
                        EmitCase(emptySet(), "fillMaxWidth()"),
                    ),
                ),
        )
}

/** `layout.fillMaxHeight`: the vertical axis only, or a fraction of it. */
public object FillMaxHeightModifier {
    /** The fraction of the offered space taken. Absent takes all of it. */
    public val fraction: PropertySpec<Float> =
        prop(
            "fraction",
            TypeRef.Float32,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Percent,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.fillMaxHeight"),
            metadata = ModifierMetadata("Fill max height", "Takes the height the parent offers"),
            params = listOf(fraction),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "fillMaxHeight"),
                    listOf(
                        EmitCase(setOf(fraction.key), "fillMaxHeight(fraction = {fraction})"),
                        EmitCase(emptySet(), "fillMaxHeight()"),
                    ),
                ),
        )
}

/**
 * `layout.padding`: one inset for every edge, or one per axis.
 *
 * The four cases are D7's shape on a modifier: which arguments are present picks the call, so
 * a document setting a single axis does not have to write the other as zero. The generator
 * refuses modifier cases until W4 teaches it to read them, so this is the one spec here
 * whose emission is declared ahead of its codegen.
 */
public object PaddingModifier {
    /** The same inset on all four edges. Wins when both shapes are present. */
    public val all: PropertySpec<Float?> =
        prop(
            "all",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The inset on the two horizontal edges. */
    public val horizontal: PropertySpec<Float?> =
        prop(
            "horizontal",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The inset on the two vertical edges. */
    public val vertical: PropertySpec<Float?> =
        prop(
            "vertical",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The inset on the start edge, for the four-sides spelling. */
    public val start: PropertySpec<Float?> = dpProp("start", max = 128.0)

    /** The inset on the top edge, for the four-sides spelling. */
    public val top: PropertySpec<Float?> = dpProp("top", max = 128.0)

    /** The inset on the end edge, for the four-sides spelling. */
    public val end: PropertySpec<Float?> = dpProp("end", max = 128.0)

    /** The inset on the bottom edge, for the four-sides spelling. */
    public val bottom: PropertySpec<Float?> = dpProp("bottom", max = 128.0)

    /** Spell the four sides as one padding-values argument instead of four. */
    public val asPaddingValues: PropertySpec<Boolean> = boolProp("asPaddingValues", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.padding"),
            metadata = ModifierMetadata("Padding", "Insets the content inside its bounds"),
            params = listOf(all, horizontal, vertical, start, top, end, bottom, asPaddingValues),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "padding"),
                    listOf(
                        EmitCase(
                            setOf(start.key, top.key, end.key, bottom.key, asPaddingValues.key),
                            "padding(PaddingValues(start = {start}, top = {top}, " +
                                "end = {end}, bottom = {bottom}))",
                            listOf(
                                KotlinSymbol(
                                    "androidx.compose.foundation.layout",
                                    "PaddingValues",
                                ),
                            ),
                        ),
                        EmitCase(
                            setOf(start.key, top.key, end.key, bottom.key),
                            "padding(start = {start}, top = {top}, end = {end}, bottom = {bottom})",
                        ),
                        EmitCase(setOf(all.key), "padding({all})"),
                        EmitCase(
                            setOf(horizontal.key, vertical.key),
                            "padding(horizontal = {horizontal}, vertical = {vertical})",
                        ),
                        EmitCase(setOf(horizontal.key), "padding(horizontal = {horizontal})"),
                        EmitCase(setOf(vertical.key), "padding(vertical = {vertical})"),
                    ),
                ),
        )
}

/** `layout.size`: an exact width and height, one square size, or a size value. */
public object SizeModifier {
    public val width: PropertySpec<Float?> =
        prop(
            "width",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val height: PropertySpec<Float?> =
        prop(
            "height",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** One square size for both axes. */
    public val size: PropertySpec<Float?> = dpProp("size")

    /** Spell width and height as one size value instead of two arguments. */
    public val asDpSize: PropertySpec<Boolean> = boolProp("asDpSize", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.size"),
            metadata = ModifierMetadata("Size", "An exact width and height"),
            params = listOf(width, height, size, asDpSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "size"),
                    listOf(
                        EmitCase(
                            setOf(width.key, height.key, asDpSize.key),
                            "size(size = DpSize(width = {width}, height = {height}))",
                            listOf(KotlinSymbol("androidx.compose.ui.unit", "DpSize")),
                        ),
                        EmitCase(
                            setOf(width.key, height.key),
                            "size(width = {width}, height = {height})",
                        ),
                        EmitCase(setOf(size.key), "size(size = {size})"),
                    ),
                ),
        )
}

/** `layout.width`: an exact width; the height is left to the content. */
public object WidthModifier {
    public val value: PropertySpec<Float?> =
        prop(
            "width",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** Size to the content's smallest or largest intrinsic measure instead. */
    public val intrinsicSize: PropertySpec<String> =
        choiceProp("intrinsicSize", IntrinsicSizeSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.width"),
            metadata = ModifierMetadata("Width", "An exact width"),
            params = listOf(value, intrinsicSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "width"),
                    listOf(
                        EmitCase(
                            setOf(intrinsicSize.key),
                            "width(intrinsicSize = {intrinsicSize})",
                        ),
                        EmitCase(setOf(value.key), "width(width = {width})"),
                    ),
                ),
        )
}

/** `layout.height`: an exact height; the width is left to the content. */
public object HeightModifier {
    public val value: PropertySpec<Float?> =
        prop(
            "height",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** Size to the content's smallest or largest intrinsic measure instead. */
    public val intrinsicSize: PropertySpec<String> =
        choiceProp("intrinsicSize", IntrinsicSizeSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.height"),
            metadata = ModifierMetadata("Height", "An exact height"),
            params = listOf(value, intrinsicSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "height"),
                    listOf(
                        EmitCase(
                            setOf(intrinsicSize.key),
                            "height(intrinsicSize = {intrinsicSize})",
                        ),
                        EmitCase(setOf(value.key), "height(height = {height})"),
                    ),
                ),
        )
}

/**
 * `layout.weight`: the share of the row's free space this node takes.
 *
 * Gated on the row scope, which is D6's whole point: outside a row it is `scope_missing`
 * rather than generated code that does not compile. The name is `RowScope`'s member, so it
 * carries no import and resolves through the receiver `Row`'s content lambda opens.
 */
public object WeightModifier {
    /** The share against its siblings. One when a document says nothing. */
    public val weight: PropertySpec<Float> =
        prop(
            "weight",
            TypeRef.Float32,
            default = Value.Float32(1f),
            editor =
                EditorHints.Numeric(
                    min = 0.1,
                    max = 10.0,
                    step = 0.1,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = true,
                ),
        )

    /** Whether the node fills the share it was given. Compose's own default fills. */
    public val fill: PropertySpec<Boolean> =
        prop("fill", TypeRef.Bool, default = Value.Bool(true), editor = EditorHints.Toggle)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.weight"),
            metadata = ModifierMetadata("Weight", "The share of the row's free space"),
            params = listOf(weight, fill),
            requiresScope = setOf(LayoutScopes.Row, LayoutScopes.Column),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "weight"),
                    listOf(
                        EmitCase(
                            setOf(weight.key, fill.key),
                            "weight(weight = {weight}, fill = {fill})",
                        ),
                        EmitCase(setOf(weight.key), "weight(weight = {weight})"),
                        EmitCase(emptySet(), "weight(1f)"),
                    ),
                    scopeMember = true,
                ),
        )
}

/**
 * `layout.offset`: absolute placement inside whatever box holds the node.
 *
 * Both axes are required, for the reason `layout.size` requires both: a position is a pair, and a
 * document that writes one axis has not said where the node goes. Compose's own `offset` fills the
 * missing axis with zero, which is the guess this refuses — an editor drag writes both, and a
 * hand-written document says what it means.
 */
public object OffsetModifier {
    public val x: PropertySpec<Float> =
        prop(
            "x",
            TypeRef.Dp,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = -512.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = false,
                ),
        )

    public val y: PropertySpec<Float> =
        prop(
            "y",
            TypeRef.Dp,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = -512.0,
                    max = 512.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = false,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.offset"),
            metadata = ModifierMetadata("Offset", "Places the node at a distance from its box's origin"),
            params = listOf(x, y),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "offset")),
        )
}

/**
 * `layout.align`: where the node sits inside the axis its parent aligns.
 *
 * Ungated, because the axis belongs to the open scope rather than to the modifier: a row
 * aligns its children vertically, a column horizontally and a box on both. One entry names
 * a position on both, so each scope reads the projection it needs.
 *
 * The three tables below must agree with `AlignmentMaps` in `:core:builtins-compose`: the
 * runtime applies the same projections, and conformance compares the two against each other.
 */
public object AlignModifier {
    /** One of the entries of `Alignment`. */
    public val alignment: PropertySpec<String> =
        prop(
            "alignment",
            AlignmentSpec.Type,
            required = true,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    /**
     * A row moves its children vertically, so it reads the band the entry names and ignores
     * the side. Written out because Compose splits its own vocabulary in two, and which half a
     * scope reads is a fact about Compose rather than a rule this module may compute.
     */
    private val vertical: Map<String, KotlinSymbol> =
        mapOf(
            "TopLeft" to bias("Top"),
            "TopCenter" to bias("Top"),
            "TopRight" to bias("Top"),
            "CenterLeft" to bias("CenterVertically"),
            "Center" to bias("CenterVertically"),
            "CenterRight" to bias("CenterVertically"),
            "BottomLeft" to bias("Bottom"),
            "BottomCenter" to bias("Bottom"),
            "BottomRight" to bias("Bottom"),
        )

    /** A column's counterpart: the side, and the centre of the horizontal axis. */
    private val horizontal: Map<String, KotlinSymbol> =
        mapOf(
            "TopLeft" to absolute("Left"),
            "TopCenter" to bias("CenterHorizontally"),
            "TopRight" to absolute("Right"),
            "CenterLeft" to absolute("Left"),
            "Center" to bias("CenterHorizontally"),
            "CenterRight" to absolute("Right"),
            "BottomLeft" to absolute("Left"),
            "BottomCenter" to bias("CenterHorizontally"),
            "BottomRight" to absolute("Right"),
        )

    /** The box reading: both axes, every entry under its own `Alignment` name. */
    private val box: Map<String, KotlinSymbol> =
        AlignmentSpec.entries.associate { it.name to it.kotlin }

    /**
     * Each entry under each scope, which is the axis that scope's `align` takes.
     *
     * `BoxWithConstraints` reads the box table: its scope holds an `align(Alignment)` of its
     * own, distinct from `BoxScope`'s, so without this entry codegen walked past the box
     * scope to an outer column and spelled a `ColumnScope.align` where no column receiver
     * exists — the shape the fuzz batch produced inside a `BoxWithConstraints`.
     */
    public val scopeEntries: Map<ScopeId, Map<String, KotlinSymbol>> =
        mapOf(
            LayoutScopes.Row to vertical,
            LayoutScopes.Column to horizontal,
            LayoutScopes.Box to box,
            LayoutScopes.BoxWithConstraints to box,
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.align"),
            metadata = ModifierMetadata("Align", "Where the node sits inside its parent"),
            params = listOf(alignment),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "align"),
                    listOf(EmitCase(setOf(alignment.key), "align({alignment})")),
                    scopeMember = true,
                    scopeEntries = scopeEntries,
                ),
        )

    private fun bias(entry: String): KotlinSymbol = KotlinSymbol("androidx.compose.ui", "Alignment.$entry")

    private fun absolute(entry: String): KotlinSymbol = KotlinSymbol("androidx.compose.ui", "AbsoluteAlignment.$entry")
}

/** `layout.aspectRatio`: keeps width and height in a fixed proportion, like a photo frame. */
public object AspectRatioModifier {
    /** Width divided by height. One is square, 1.78 is widescreen. */
    public val ratio: PropertySpec<Float> =
        prop(
            "ratio",
            TypeRef.Float32,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = 0.1,
                    max = 10.0,
                    step = 0.01,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = true,
                ),
        )

    /** Whether the height constraint wins when both axes are bounded. */
    public val matchHeightConstraintsFirst: PropertySpec<Boolean> =
        prop(
            "matchHeightConstraintsFirst",
            TypeRef.Bool,
            default = Value.Bool(false),
            editor = EditorHints.Toggle,
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.aspectRatio"),
            metadata = ModifierMetadata("Aspect ratio", "Keeps width and height in proportion"),
            params = listOf(ratio, matchHeightConstraintsFirst),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "aspectRatio"),
                    listOf(
                        EmitCase(
                            setOf(ratio.key, matchHeightConstraintsFirst.key),
                            "aspectRatio(" +
                                "ratio = {ratio}, " +
                                "matchHeightConstraintsFirst = {matchHeightConstraintsFirst})",
                        ),
                        EmitCase(setOf(ratio.key), "aspectRatio(ratio = {ratio})"),
                    ),
                ),
        )
}

/** `layout.widthIn`: the width may grow and shrink, but only between two bounds. */
public object WidthInModifier {
    /** The narrowest the node may become. */
    public val min: PropertySpec<Float?> =
        prop(
            "min",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The widest the node may become. */
    public val max: PropertySpec<Float?> =
        prop(
            "max",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.widthIn"),
            metadata = ModifierMetadata("Width between", "Bounds how narrow or wide the node may be"),
            params = listOf(min, max),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "widthIn"),
                    listOf(
                        EmitCase(setOf(min.key, max.key), "widthIn(min = {min}, max = {max})"),
                        EmitCase(setOf(min.key), "widthIn(min = {min})"),
                        EmitCase(setOf(max.key), "widthIn(max = {max})"),
                    ),
                ),
        )
}

/** `layout.heightIn`: the height may grow and shrink, but only between two bounds. */
public object HeightInModifier {
    /** The shortest the node may become. */
    public val min: PropertySpec<Float?> =
        prop(
            "min",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** The tallest the node may become. */
    public val max: PropertySpec<Float?> =
        prop(
            "max",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.heightIn"),
            metadata = ModifierMetadata("Height between", "Bounds how short or tall the node may be"),
            params = listOf(min, max),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "heightIn"),
                    listOf(
                        EmitCase(setOf(min.key, max.key), "heightIn(min = {min}, max = {max})"),
                        EmitCase(setOf(min.key), "heightIn(min = {min})"),
                        EmitCase(setOf(max.key), "heightIn(max = {max})"),
                    ),
                ),
        )
}

/** `layout.wrapContentSize`: the node hugs its content instead of stretching. */
public object WrapContentSizeModifier {
    /** Where the content sits inside the wrapped space. */
    public val align: PropertySpec<String> =
        prop(
            "align",
            AlignmentSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    /** Whether the content may measure beyond the incoming bounds. */
    public val unbounded: PropertySpec<Boolean> = boolProp("unbounded", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.wrapContentSize"),
            metadata = ModifierMetadata("Wrap content", "Hugs the content on both axes"),
            params = listOf(align, unbounded),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "wrapContentSize"),
                    listOf(
                        EmitCase(
                            setOf(align.key, unbounded.key),
                            "wrapContentSize(align = {align}, unbounded = {unbounded})",
                        ),
                        EmitCase(setOf(align.key), "wrapContentSize(align = {align})"),
                        EmitCase(
                            setOf(unbounded.key),
                            "wrapContentSize(unbounded = {unbounded})",
                        ),
                        EmitCase(emptySet(), "wrapContentSize()"),
                    ),
                ),
        )
}

/** `layout.wrapContentWidth`: the width hugs its content. */
public object WrapContentWidthModifier {
    /** Where the content sits inside the wrapped space. */
    public val align: PropertySpec<String> =
        prop(
            "align",
            HorizontalAlignmentSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    /** Whether the content may measure beyond the incoming bounds. */
    public val unbounded: PropertySpec<Boolean> = boolProp("unbounded", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.wrapContentWidth"),
            metadata = ModifierMetadata("Wrap width", "The width hugs the content"),
            params = listOf(align, unbounded),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "wrapContentWidth"),
                    listOf(
                        EmitCase(
                            setOf(align.key, unbounded.key),
                            "wrapContentWidth(align = {align}, unbounded = {unbounded})",
                        ),
                        EmitCase(setOf(align.key), "wrapContentWidth(align = {align})"),
                        EmitCase(
                            setOf(unbounded.key),
                            "wrapContentWidth(unbounded = {unbounded})",
                        ),
                        EmitCase(emptySet(), "wrapContentWidth()"),
                    ),
                ),
        )
}

/** `layout.wrapContentHeight`: the height hugs its content. */
public object WrapContentHeightModifier {
    /** Where the content sits inside the wrapped space. */
    public val align: PropertySpec<String> =
        prop(
            "align",
            VerticalAlignmentSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    /** Whether the content may measure beyond the incoming bounds. */
    public val unbounded: PropertySpec<Boolean> = boolProp("unbounded", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.wrapContentHeight"),
            metadata = ModifierMetadata("Wrap height", "The height hugs the content"),
            params = listOf(align, unbounded),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "wrapContentHeight"),
                    listOf(
                        EmitCase(
                            setOf(align.key, unbounded.key),
                            "wrapContentHeight(align = {align}, unbounded = {unbounded})",
                        ),
                        EmitCase(setOf(align.key), "wrapContentHeight(align = {align})"),
                        EmitCase(
                            setOf(unbounded.key),
                            "wrapContentHeight(unbounded = {unbounded})",
                        ),
                        EmitCase(emptySet(), "wrapContentHeight()"),
                    ),
                ),
        )
}

/** `layout.zIndex`: which sibling draws on top when they overlap. Higher wins. */
public object ZIndexModifier {
    /** The stacking order against siblings. */
    public val zIndex: PropertySpec<Float> =
        prop(
            "zIndex",
            TypeRef.Float32,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = -100.0,
                    max = 100.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Plain,
                    hardRange = false,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.zIndex"),
            metadata = ModifierMetadata("Stacking order", "Which sibling draws on top"),
            params = listOf(zIndex),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui", "zIndex")),
        )
}

/** `layout.requiredWidth`: an exact width the parent may not shrink or stretch. */
public object RequiredWidthModifier {
    public val width: PropertySpec<Float?> =
        prop(
            "width",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** Size to the content's intrinsic measure, whatever the parent offers. */
    public val intrinsicSize: PropertySpec<String> =
        choiceProp("intrinsicSize", IntrinsicSizeSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredWidth"),
            metadata = ModifierMetadata("Required width", "An exact width, whatever the parent offers"),
            params = listOf(width, intrinsicSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredWidth"),
                    listOf(
                        EmitCase(
                            setOf(intrinsicSize.key),
                            "requiredWidth(intrinsicSize = {intrinsicSize})",
                        ),
                        EmitCase(setOf(width.key), "requiredWidth(width = {width})"),
                    ),
                ),
        )
}

/** `layout.requiredHeight`: an exact height the parent may not shrink or stretch. */
public object RequiredHeightModifier {
    public val height: PropertySpec<Float?> =
        prop(
            "height",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** Size to the content's intrinsic measure, whatever the parent offers. */
    public val intrinsicSize: PropertySpec<String> =
        choiceProp("intrinsicSize", IntrinsicSizeSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredHeight"),
            metadata = ModifierMetadata("Required height", "An exact height, whatever the parent offers"),
            params = listOf(height, intrinsicSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredHeight"),
                    listOf(
                        EmitCase(
                            setOf(intrinsicSize.key),
                            "requiredHeight(intrinsicSize = {intrinsicSize})",
                        ),
                        EmitCase(setOf(height.key), "requiredHeight(height = {height})"),
                    ),
                ),
        )
}

/** `layout.requiredSize`: an exact width and height the parent may not override. */
public object RequiredSizeModifier {
    public val width: PropertySpec<Float?> =
        prop(
            "width",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val height: PropertySpec<Float?> =
        prop(
            "height",
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    /** One square size for both axes. */
    public val size: PropertySpec<Float?> = dpProp("size", max = 1024.0)

    /** Spell width and height as one size value instead of two arguments. */
    public val asDpSize: PropertySpec<Boolean> = boolProp("asDpSize", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredSize"),
            metadata = ModifierMetadata("Required size", "An exact size, whatever the parent offers"),
            params = listOf(width, height, size, asDpSize),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredSize"),
                    listOf(
                        EmitCase(
                            setOf(width.key, height.key, asDpSize.key),
                            "requiredSize(size = DpSize(width = {width}, height = {height}))",
                            listOf(KotlinSymbol("androidx.compose.ui.unit", "DpSize")),
                        ),
                        EmitCase(
                            setOf(width.key, height.key),
                            "requiredSize(width = {width}, height = {height})",
                        ),
                        EmitCase(setOf(size.key), "requiredSize(size = {size})"),
                    ),
                ),
        )
}

/**
 * `layout.sizeIn`: both axes bounded, each bound optional on its own.
 *
 * The cases are derived from the parameter list rather than written out: every non-empty
 * subset of the four bounds is one call shape, largest first so the first case whose keys are
 * all present is the exact shape the document wrote, and no subset a document can write falls
 * through to a dropped modifier in one backend and an applied one in the other.
 */
public object SizeInModifier {
    /** The narrowest the node may become. */
    public val minWidth: PropertySpec<Float?> = bound("minWidth")

    /** The widest the node may become. */
    public val maxWidth: PropertySpec<Float?> = bound("maxWidth")

    /** The shortest the node may become. */
    public val minHeight: PropertySpec<Float?> = bound("minHeight")

    /** The tallest the node may become. */
    public val maxHeight: PropertySpec<Float?> = bound("maxHeight")

    private fun bound(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.sizeIn"),
            metadata = ModifierMetadata("Size between", "Bounds how small or large the node may be"),
            params = listOf(minWidth, maxWidth, minHeight, maxHeight),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "sizeIn"),
                    subsetCases("sizeIn", listOf(minWidth, maxWidth, minHeight, maxHeight)),
                ),
        )
}

/** `layout.defaultMinSize`: a floor under each axis, used only when nothing else sizes it. */
public object DefaultMinSizeModifier {
    /** The narrowest the node is by default. */
    public val minWidth: PropertySpec<Float?> = bound("minWidth")

    /** The shortest the node is by default. */
    public val minHeight: PropertySpec<Float?> = bound("minHeight")

    private fun bound(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.defaultMinSize"),
            metadata = ModifierMetadata("Default minimum size", "A floor under each axis"),
            params = listOf(minWidth, minHeight),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "defaultMinSize"),
                    subsetCases("defaultMinSize", listOf(minWidth, minHeight)),
                ),
        )
}

/**
 * One emission case per non-empty subset of [params], largest first.
 *
 * Derived from the declared parameters so the case table can never disagree with the spec:
 * adding a bound adds its shapes, and the pattern names exactly the keys its case requires.
 */
internal fun subsetCases(
    function: String,
    params: List<PropertySpec<*>>,
): List<EmitCase> {
    val subsets: List<List<PropertySpec<*>>> =
        (1 until (1 shl params.size))
            .map { mask -> params.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
            .sortedByDescending { it.size }
    return subsets.map { subset ->
        EmitCase(
            subset.map { it.key }.toSet(),
            function + "(" + subset.joinToString(", ") { "${it.key.value} = {${it.key.value}}" } + ")",
        )
    }
}

/**
 * `layout.matchParentSize`: the node takes the box's size without influencing it.
 *
 * Gated on the box scope for the reason `layout.weight` is gated on the row: `matchParentSize`
 * is a `BoxScope` member, so outside a box it is `scope_missing` rather than generated code
 * that does not compile.
 */
public object MatchParentSizeModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.matchParentSize"),
            metadata = ModifierMetadata("Match parent size", "Takes the box's size without sizing it"),
            params = emptyList(),
            requiresScope = setOf(LayoutScopes.Box),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "matchParentSize"),
                    scopeMember = true,
                ),
        )
}

/** `layout.statusBarsPadding`: insets the node below the status bar. No arguments. */
public object StatusBarsPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.statusBarsPadding"),
            metadata = ModifierMetadata("Status bar padding", "Insets below the status bar"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "statusBarsPadding")),
        )
}

/** `layout.navigationBarsPadding`: insets the node above the navigation bar. No arguments. */
public object NavigationBarsPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.navigationBarsPadding"),
            metadata = ModifierMetadata("Navigation bar padding", "Insets above the navigation bar"),
            params = emptyList(),
            emit =
                ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "navigationBarsPadding")),
        )
}

/** `layout.imePadding`: insets the node above the on-screen keyboard. No arguments. */
public object ImePaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.imePadding"),
            metadata = ModifierMetadata("Keyboard padding", "Insets above the on-screen keyboard"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "imePadding")),
        )
}

/** `layout.systemBarsPadding`: insets the node inside both system bars. No arguments. */
public object SystemBarsPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.systemBarsPadding"),
            metadata = ModifierMetadata("System bars padding", "Insets inside both system bars"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "systemBarsPadding")),
        )
}

/** `layout.safeDrawingPadding`: insets the node inside every safe-drawing inset. No arguments. */
public object SafeDrawingPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.safeDrawingPadding"),
            metadata = ModifierMetadata("Safe drawing padding", "Insets inside the safe drawing area"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "safeDrawingPadding")),
        )
}

/** `layout.animateContentSize`: size changes animate instead of jumping. No arguments. */
public object AnimateContentSizeModifier {
    /** The corner or centre the size grows from. */
    public val alignment: PropertySpec<String> =
        prop(
            "alignment",
            AlignmentSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.animateContentSize"),
            metadata = ModifierMetadata("Animate size", "Size changes animate instead of jumping"),
            params = listOf(alignment),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.animation", "animateContentSize"),
                    listOf(
                        EmitCase(
                            setOf(alignment.key),
                            "animateContentSize(alignment = {alignment})",
                        ),
                        EmitCase(emptySet(), "animateContentSize()"),
                    ),
                ),
        )
}

/**
 * `layout.requiredWidthIn`: [WidthInModifier]'s bounds the parent may not override.
 *
 * The required family ignores the incoming constraints, so the node measures between the
 * bounds whatever space it was offered; the emission cases derive from the declared
 * bounds, as [SizeInModifier]'s do.
 */
public object RequiredWidthInModifier {
    /** The narrowest the node may become, whatever the parent offers. */
    public val min: PropertySpec<Float?> = bound("min")

    /** The widest the node may become, whatever the parent offers. */
    public val max: PropertySpec<Float?> = bound("max")

    private fun bound(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredWidthIn"),
            metadata =
                ModifierMetadata(
                    "Required width between",
                    "Bounds the width whatever the parent offers",
                ),
            params = listOf(min, max),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredWidthIn"),
                    subsetCases("requiredWidthIn", listOf(min, max)),
                ),
        )
}

/** `layout.requiredHeightIn`: [RequiredWidthInModifier] on the vertical axis. */
public object RequiredHeightInModifier {
    /** The shortest the node may become, whatever the parent offers. */
    public val min: PropertySpec<Float?> = bound("min")

    /** The tallest the node may become, whatever the parent offers. */
    public val max: PropertySpec<Float?> = bound("max")

    private fun bound(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredHeightIn"),
            metadata =
                ModifierMetadata(
                    "Required height between",
                    "Bounds the height whatever the parent offers",
                ),
            params = listOf(min, max),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredHeightIn"),
                    subsetCases("requiredHeightIn", listOf(min, max)),
                ),
        )
}

/** `layout.requiredSizeIn`: [SizeInModifier]'s four bounds the parent may not override. */
public object RequiredSizeInModifier {
    /** The narrowest the node may become, whatever the parent offers. */
    public val minWidth: PropertySpec<Float?> = bound("minWidth")

    /** The widest the node may become, whatever the parent offers. */
    public val maxWidth: PropertySpec<Float?> = bound("maxWidth")

    /** The shortest the node may become, whatever the parent offers. */
    public val minHeight: PropertySpec<Float?> = bound("minHeight")

    /** The tallest the node may become, whatever the parent offers. */
    public val maxHeight: PropertySpec<Float?> = bound("maxHeight")

    private fun bound(key: String): PropertySpec<Float?> =
        prop(
            key,
            TypeRef.Nullable(TypeRef.Dp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.requiredSizeIn"),
            metadata =
                ModifierMetadata(
                    "Required size between",
                    "Bounds the size whatever the parent offers",
                ),
            params = listOf(minWidth, maxWidth, minHeight, maxHeight),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "requiredSizeIn"),
                    subsetCases(
                        "requiredSizeIn",
                        listOf(minWidth, maxWidth, minHeight, maxHeight),
                    ),
                ),
        )
}

/** `layout.displayCutoutPadding`: insets the node clear of the display cutout. No arguments. */
public object DisplayCutoutPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.displayCutoutPadding"),
            metadata = ModifierMetadata("Cutout padding", "Insets clear of the display cutout"),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "displayCutoutPadding"),
                ),
        )
}

/** `layout.safeContentPadding`: insets the node inside every safe-content inset. No arguments. */
public object SafeContentPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.safeContentPadding"),
            metadata = ModifierMetadata("Safe content padding", "Insets inside the safe content area"),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "safeContentPadding"),
                ),
        )
}

/** `layout.safeGesturesPadding`: insets the node clear of the safe gesture areas. No arguments. */
public object SafeGesturesPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.safeGesturesPadding"),
            metadata = ModifierMetadata("Safe gestures padding", "Insets clear of the safe gesture areas"),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "safeGesturesPadding"),
                ),
        )
}

/** `layout.systemGesturesPadding`: insets the node clear of the system gesture areas. No arguments. */
public object SystemGesturesPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.systemGesturesPadding"),
            metadata =
                ModifierMetadata(
                    "System gestures padding",
                    "Insets clear of the system gesture areas",
                ),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "systemGesturesPadding"),
                ),
        )
}

/**
 * `layout.mandatorySystemGesturesPadding`: insets the node clear of the gesture areas the
 * system will not yield. No arguments.
 */
public object MandatorySystemGesturesPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.mandatorySystemGesturesPadding"),
            metadata =
                ModifierMetadata(
                    "Mandatory gestures padding",
                    "Insets clear of the mandatory system gesture areas",
                ),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol(
                        "androidx.compose.foundation.layout",
                        "mandatorySystemGesturesPadding",
                    ),
                ),
        )
}

/**
 * The layout family, in the order the schema registers it.
 *
 * Named after the objects above rather than beside them: a registry is a list of what the
 * module declares, so it reads last.
 *
 * `layout.imeNestedScroll` is deliberately absent: `imeNestedScroll` does not resolve in
 * Compose Multiplatform `commonMain` (unresolved on desktop and Android in CI), so neither
 * the applier nor the generated call can name it from shared code. It returns only with a
 * common API or a platform-split design both backends can emit.
 */
public object LayoutModifiers {
    public val all: List<ModifierSpec> =
        listOf(
            FillMaxSizeModifier.spec,
            FillMaxWidthModifier.spec,
            FillMaxHeightModifier.spec,
            PaddingModifier.spec,
            SizeModifier.spec,
            WidthModifier.spec,
            HeightModifier.spec,
            OffsetModifier.spec,
            WeightModifier.spec,
            AlignModifier.spec,
            AspectRatioModifier.spec,
            WidthInModifier.spec,
            HeightInModifier.spec,
            WrapContentSizeModifier.spec,
            WrapContentWidthModifier.spec,
            WrapContentHeightModifier.spec,
            ZIndexModifier.spec,
            RequiredWidthModifier.spec,
            RequiredHeightModifier.spec,
            RequiredSizeModifier.spec,
            SizeInModifier.spec,
            DefaultMinSizeModifier.spec,
            MatchParentSizeModifier.spec,
            StatusBarsPaddingModifier.spec,
            NavigationBarsPaddingModifier.spec,
            ImePaddingModifier.spec,
            SystemBarsPaddingModifier.spec,
            SafeDrawingPaddingModifier.spec,
            AnimateContentSizeModifier.spec,
            RequiredWidthInModifier.spec,
            RequiredHeightInModifier.spec,
            RequiredSizeInModifier.spec,
            DisplayCutoutPaddingModifier.spec,
            SafeContentPaddingModifier.spec,
            SafeGesturesPaddingModifier.spec,
            SystemGesturesPaddingModifier.spec,
            MandatorySystemGesturesPaddingModifier.spec,
        )
}
