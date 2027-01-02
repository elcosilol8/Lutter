package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.prop
import dev.rotalex.lutter.schema.modifier.ModifierEmit
import dev.rotalex.lutter.schema.modifier.ModifierMetadata
import dev.rotalex.lutter.schema.modifier.ModifierSpec

/**
 * Sibling-overload modifiers: the variants of families the catalog already carries.
 *
 * Each spec is one document spelling whose emission cases pick the Compose overload
 * the written arguments name, the same shape `layout.padding` established. A variant
 * that needs a receiver no slot opens, or a lambda the document cannot spell, is not
 * declared here; the denominator table records it as excluded with its reason.
 */
internal fun dpProp(
    key: String,
    max: Double = 512.0,
    min: Double = 0.0,
    doc: String = "",
): PropertySpec<Float?> =
    prop(
        key,
        TypeRef.Nullable(TypeRef.Dp),
        editor =
            EditorHints.Numeric(
                min = min,
                max = max,
                step = 1.0,
                slider = true,
                unit = EditorHints.Numeric.Unit.Dp,
                hardRange = false,
            ),
        doc = doc,
    )

/** A plain number field, for the pixel-measured facts Compose spells as floats. */
internal fun floatProp(
    key: String,
    max: Double = 512.0,
    min: Double = 0.0,
): PropertySpec<Float?> =
    prop(
        key,
        TypeRef.Nullable(TypeRef.Float32),
        editor =
            EditorHints.Numeric(
                min = min,
                max = max,
                step = 1.0,
                slider = true,
                hardRange = false,
            ),
    )

internal fun intProp(
    key: String,
    max: Double = 100.0,
): PropertySpec<Int?> =
    prop(
        key,
        TypeRef.Nullable(TypeRef.Int32),
        editor =
            EditorHints.Numeric(
                min = 0.0,
                max = max,
                step = 1.0,
                slider = false,
                hardRange = false,
            ),
    )

internal fun boolProp(
    key: String,
    default: Boolean? = null,
): PropertySpec<Boolean> =
    prop(
        key,
        TypeRef.Bool,
        default = default?.let { Value.Bool(it) },
        editor = EditorHints.Toggle,
    )

internal fun choiceProp(
    key: String,
    type: TypeRef,
): PropertySpec<String> = prop(key, type, editor = EditorHints.Choice())

internal fun colorProp(
    key: String,
    doc: String = "",
): PropertySpec<ColorArgb?> = prop(key, TypeRef.Nullable(TypeRef.Color), editor = EditorHints.Color(), doc = doc)

internal fun textProp(key: String): PropertySpec<String> =
    prop(key, TypeRef.Nullable(TypeRef.Str), editor = EditorHints.Text())

/** `layout.absoluteOffset`: placement from the left edge, ignoring layout direction. */
public object AbsoluteOffsetModifier {
    /** Distance from the left edge. */
    public val x: PropertySpec<Float?> = dpProp("x", min = -512.0)

    /** Distance from the top edge. */
    public val y: PropertySpec<Float?> = dpProp("y", min = -512.0)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.absoluteOffset"),
            metadata = ModifierMetadata("Absolute offset", "Places the node from the left edge"),
            params = listOf(x, y),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "absoluteOffset"),
                    subsetCases("absoluteOffset", listOf(x, y)),
                ),
        )
}

/** `layout.absolutePadding`: insets named by physical side, ignoring layout direction. */
public object AbsolutePaddingModifier {
    /** The left inset. */
    public val left: PropertySpec<Float?> = dpProp("left", max = 128.0)

    /** The top inset. */
    public val top: PropertySpec<Float?> = dpProp("top", max = 128.0)

    /** The right inset. */
    public val right: PropertySpec<Float?> = dpProp("right", max = 128.0)

    /** The bottom inset. */
    public val bottom: PropertySpec<Float?> = dpProp("bottom", max = 128.0)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.absolutePadding"),
            metadata = ModifierMetadata("Absolute padding", "Insets by physical side"),
            params = listOf(left, top, right, bottom),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "absolutePadding"),
                    subsetCases("absolutePadding", listOf(left, top, right, bottom)),
                ),
        )
}

/** `layout.alignByBaseline`: the node's baseline lines up with its row siblings. */
public object AlignByBaselineModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.alignByBaseline"),
            metadata = ModifierMetadata("Align by baseline", "Lines the text baseline up in a row"),
            params = emptyList(),
            requiresScope = setOf(LayoutScopes.Row),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "alignByBaseline"),
                    scopeMember = true,
                ),
        )
}

/** `layout.captionBarPadding`: insets below the caption bar where one exists. */
public object CaptionBarPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.captionBarPadding"),
            metadata = ModifierMetadata("Caption bar padding", "Insets below the caption bar"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "captionBarPadding")),
        )
}

/** `layout.waterfallPadding`: insets inside a waterfall display's curved edges. */
public object WaterfallPaddingModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.waterfallPadding"),
            metadata = ModifierMetadata("Waterfall padding", "Insets inside curved display edges"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation.layout", "waterfallPadding")),
        )
}

/** `decoration.clipToBounds`: nothing the node draws escapes its bounds. */
public object ClipToBoundsModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.clipToBounds"),
            metadata = ModifierMetadata("Clip to bounds", "Cuts drawing at the node's bounds"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.draw", "clipToBounds")),
        )
}

/** `layout.clipScrollableContainer`: a scrolling container clips along its axis. */
public object ClipScrollableContainerModifier {
    /** The axis the container scrolls along. */
    public val orientation: PropertySpec<String> = choiceProp("orientation", OrientationSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.clipScrollableContainer"),
            metadata = ModifierMetadata("Clip scrollable", "Clips a scrolling container to its axis"),
            params = listOf(orientation),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "clipScrollableContainer"),
                    listOf(
                        EmitCase(
                            setOf(orientation.key),
                            "clipScrollableContainer(orientation = {orientation})",
                        ),
                    ),
                ),
        )
}

/** `interaction.focusGroup`: the children below form one focus stop. */
public object FocusGroupModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.focusGroup"),
            metadata = ModifierMetadata("Focus group", "Children share one focus stop"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.foundation", "focusGroup")),
        )
}

/** `interaction.focusTarget`: the node itself can hold focus without a press affordance. */
public object FocusTargetModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.focusTarget"),
            metadata = ModifierMetadata("Focus target", "Can hold focus"),
            params = emptyList(),
            emit = ModifierEmit(KotlinSymbol("androidx.compose.ui.focus", "focusTarget")),
        )
}

/** `layout.visible`: the node keeps its space but stops drawing, or draws again. */
public object VisibleModifier {
    /** Whether the node draws. Its space stays either way. */
    public val visible: PropertySpec<Boolean> = boolProp("visible", default = true)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.visible"),
            metadata = ModifierMetadata("Visible", "Keeps its space, draws or not"),
            params = listOf(visible),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "visible"),
                    listOf(EmitCase(setOf(visible.key), "visible(visible = {visible})")),
                ),
        )
}

/** `layout.layoutId`: a name a parent layout can find this node by. */
public object LayoutIdModifier {
    /** The name the parent layout looks up. */
    public val layoutId: PropertySpec<String> =
        prop("layoutId", TypeRef.Str, required = true, editor = EditorHints.Text())

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.layoutId"),
            metadata = ModifierMetadata("Layout id", "A name a parent layout can find"),
            params = listOf(layoutId),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.layout", "layoutId"),
                    listOf(EmitCase(setOf(layoutId.key), "layoutId(layoutId = {layoutId})")),
                ),
        )
}

/** `m3.minimumInteractiveComponentSize`: the touch target never shrinks below the minimum. */
public object MinimumInteractiveComponentSizeModifier {
    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("m3.minimumInteractiveComponentSize"),
            metadata =
                ModifierMetadata(
                    "Minimum touch size",
                    "Keeps the touch target at the accessible minimum",
                ),
            params = emptyList(),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.material3", "minimumInteractiveComponentSize"),
                ),
        )
}

/** `interaction.pointerHoverIcon`: the pointer a hovering mouse shows. */
public object PointerHoverIconModifier {
    /** Which pointer shows. */
    public val icon: PropertySpec<String> = choiceProp("icon", PointerIconKindSpec.Type)

    /** Whether this pointer wins over the children's own. */
    public val overrideDescendants: PropertySpec<Boolean> = boolProp("overrideDescendants", default = false)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.pointerHoverIcon"),
            metadata = ModifierMetadata("Hover pointer", "The pointer a hovering mouse shows"),
            params = listOf(icon, overrideDescendants),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.input.pointer", "pointerHoverIcon"),
                    listOf(
                        EmitCase(
                            setOf(icon.key, overrideDescendants.key),
                            "pointerHoverIcon(icon = {icon}, overrideDescendants = {overrideDescendants})",
                        ),
                        EmitCase(setOf(icon.key), "pointerHoverIcon(icon = {icon})"),
                    ),
                ),
        )
}

/**
 * `interaction.combinedClickable`: tap, long press and double tap on one node.
 *
 * The handlers stay empty for the reason `interaction.clickable` spells: what the
 * document asks for is the affordance and its labels; the press itself arrives
 * with events.
 */
public object CombinedClickableModifier {
    /** Whether the node answers presses. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** What a screen reader calls the tap. */
    public val onClickLabel: PropertySpec<String> = textProp("onClickLabel")

    /** What a screen reader calls the long press. */
    public val onLongClickLabel: PropertySpec<String> = textProp("onLongClickLabel")

    /** The role the node announces. */
    public val role: PropertySpec<String> = choiceProp("role", RoleSpec.Type)

    /** Whether a long press buzzes. */
    public val hapticFeedbackEnabled: PropertySpec<Boolean> =
        boolProp("hapticFeedbackEnabled", default = true)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.combinedClickable"),
            metadata = ModifierMetadata("Combined clickable", "Tap, long press and double tap"),
            params = listOf(enabled, onClickLabel, onLongClickLabel, role, hapticFeedbackEnabled),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "combinedClickable"),
                    combinedCases(),
                ),
        )

    private fun combinedCases(): List<EmitCase> {
        val params = listOf(enabled, onClickLabel, onLongClickLabel, role, hapticFeedbackEnabled)
        val subsets =
            (0 until (1 shl params.size))
                .map { mask -> params.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
                .sortedByDescending { it.size }
        return subsets.map { subset ->
            val args =
                subset.joinToString(", ") { "${it.key.value} = {${it.key.value}}" }
            val call =
                if (args.isEmpty()) {
                    "combinedClickable(onLongClick = {{ }}, onDoubleClick = {{ }}) {{ }}"
                } else {
                    "combinedClickable($args, onLongClick = {{ }}, onDoubleClick = {{ }}) {{ }}"
                }
            EmitCase(subset.map { it.key }.toSet(), call)
        }
    }
}

/** `interaction.triStateToggleable`: the three-state toggle affordance. */
public object TriStateToggleableModifier {
    /** On, off, or neither yet. */
    public val state: PropertySpec<String> =
        prop(
            "state",
            ToggleableStateSpecType,
            required = true,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** Whether the node answers presses. */
    public val enabled: PropertySpec<Boolean> = boolProp("enabled", default = true)

    /** The role the node announces. */
    public val role: PropertySpec<String> = choiceProp("role", RoleSpec.Type)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.triStateToggleable"),
            metadata = ModifierMetadata("Three-state toggle", "On, off, or neither yet"),
            params = listOf(state, enabled, role),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.selection", "triStateToggleable"),
                    listOf(
                        EmitCase(
                            setOf(state.key, enabled.key, role.key),
                            "triStateToggleable(state = {state}, enabled = {enabled}, role = {role}) {{ }}",
                        ),
                        EmitCase(
                            setOf(state.key, enabled.key),
                            "triStateToggleable(state = {state}, enabled = {enabled}) {{ }}",
                        ),
                        EmitCase(
                            setOf(state.key, role.key),
                            "triStateToggleable(state = {state}, role = {role}) {{ }}",
                        ),
                        EmitCase(
                            setOf(state.key),
                            "triStateToggleable(state = {state}) {{ }}",
                        ),
                    ),
                ),
        )
}

/** The toggleable-state enum type, named once for the specs that read it. */
public val ToggleableStateSpecType: TypeRef =
    dev.rotalex.lutter.builtins.enums.ToggleableStateSpec.Type

/**
 * `decoration.dropShadow`: a shadow cast below the node's shape.
 *
 * The shadow's own facts — colour, offset, blur — are the parameters Compose's
 * `Shadow` carries, spelled as fields so the inspector edits numbers and a
 * colour rather than a constructor.
 */
public object DropShadowModifier {
    /** The shape casting the shadow. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** The shadow colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** How far right the shadow falls, in pixels. */
    public val offsetX: PropertySpec<Float?> = floatProp("offsetX", max = 256.0, min = -256.0)

    /** How far down the shadow falls, in pixels. */
    public val offsetY: PropertySpec<Float?> = floatProp("offsetY", max = 256.0, min = -256.0)

    /** How soft the shadow edge is, in pixels. */
    public val blurRadius: PropertySpec<Float?> = floatProp("blurRadius", max = 256.0)

    /** How far the shadow grows before it softens, in pixels. */
    public val spread: PropertySpec<Float?> = floatProp("spread", max = 256.0)

    /** How strong the shadow is, from none to full. */
    public val alpha: PropertySpec<Float?> =
        prop(
            "alpha",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.05,
                    slider = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.dropShadow"),
            metadata = ModifierMetadata("Drop shadow", "A shadow cast below the shape"),
            params = listOf(shape, color, offsetX, offsetY, blurRadius, spread, alpha),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.draw", "dropShadow"),
                    shadowCases("dropShadow", shape, color, offsetX, offsetY, blurRadius, spread, alpha),
                ),
        )
}

/** `decoration.innerShadow`: a shadow falling inside the node's shape. */
public object InnerShadowModifier {
    /** The shape holding the shadow. */
    public val shape: PropertySpec<String> =
        prop(
            "shape",
            ShapeSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.Segmented),
        )

    /** The shadow colour. */
    public val color: PropertySpec<ColorArgb?> = colorProp("color")

    /** How far right the shadow falls, in pixels. */
    public val offsetX: PropertySpec<Float?> = floatProp("offsetX", max = 256.0, min = -256.0)

    /** How far down the shadow falls, in pixels. */
    public val offsetY: PropertySpec<Float?> = floatProp("offsetY", max = 256.0, min = -256.0)

    /** How soft the shadow edge is, in pixels. */
    public val blurRadius: PropertySpec<Float?> = floatProp("blurRadius", max = 256.0)

    /** How far the shadow grows before it softens, in pixels. */
    public val spread: PropertySpec<Float?> = floatProp("spread", max = 256.0)

    /** How strong the shadow is, from none to full. */
    public val alpha: PropertySpec<Float?> =
        prop(
            "alpha",
            TypeRef.Nullable(TypeRef.Float32),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1.0,
                    step = 0.05,
                    slider = true,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.innerShadow"),
            metadata = ModifierMetadata("Inner shadow", "A shadow inside the shape"),
            params = listOf(shape, color, offsetX, offsetY, blurRadius, spread, alpha),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.ui.draw", "innerShadow"),
                    shadowCases("innerShadow", shape, color, offsetX, offsetY, blurRadius, spread, alpha),
                ),
        )
}

/**
 * Emission for a shadow modifier.
 *
 * Compose's `Shadow` value has an internal constructor, so the value overload
 * cannot be spelled from generated code; the block overload is the public
 * spelling and the one both backends use. Each case assigns exactly the
 * written fields inside the block, so an unwritten field keeps the scope's
 * own default in preview and generated code alike. Brush and blend mode have
 * no document spelling yet and stay at the scope defaults.
 */
internal fun shadowCases(
    function: String,
    shape: PropertySpec<String>,
    color: PropertySpec<ColorArgb?>,
    offsetX: PropertySpec<Float?>,
    offsetY: PropertySpec<Float?>,
    blurRadius: PropertySpec<Float?>,
    spread: PropertySpec<Float?>,
    alpha: PropertySpec<Float?>,
): List<EmitCase> {
    val shadowParams = listOf(color, offsetX, offsetY, blurRadius, spread, alpha)
    val subsets =
        (0 until (1 shl shadowParams.size))
            .map { mask -> shadowParams.filterIndexed { index, _ -> mask and (1 shl index) != 0 } }
            .sortedByDescending { it.size }
    val imports =
        listOf(
            KotlinSymbol("androidx.compose.ui.geometry", "Offset"),
            KotlinSymbol("androidx.compose.ui.graphics", "RectangleShape"),
        )

    fun block(subset: List<PropertySpec<*>>): String {
        fun written(key: String): Boolean = subset.any { it.key.value == key }
        val assignments = mutableListOf<String>()
        if (written("blurRadius")) assignments += "radius = {blurRadius}"
        if (written("spread")) assignments += "spread = {spread}"
        if (written("offsetX") || written("offsetY")) {
            val x = if (written("offsetX")) "{offsetX}" else "0f"
            val y = if (written("offsetY")) "{offsetY}" else "0f"
            assignments += "offset = Offset(x = $x, y = $y)"
        }
        if (written("color")) assignments += "color = {color}"
        if (written("alpha")) assignments += "alpha = {alpha}"
        return "{{ " + assignments.joinToString("; ") + " }}"
    }
    return subsets.map { subset ->
        EmitCase(
            subset.map { it.key }.toSet() + shape.key,
            "$function(shape = {shape}) ${block(subset)}",
            imports,
        )
    } +
        subsets.map { subset ->
            EmitCase(
                subset.map { it.key }.toSet(),
                "$function(shape = RectangleShape) ${block(subset)}",
                imports,
            )
        }
}

/** `layout.paddingFromBaseline`: space measured from the text baseline, in dp. */
public object PaddingFromBaselineModifier {
    /** Space above the baseline. */
    public val top: PropertySpec<Float?> = dpProp("top", max = 128.0)

    /** Space below the baseline. */
    public val bottom: PropertySpec<Float?> = dpProp("bottom", max = 128.0)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.paddingFromBaseline"),
            metadata = ModifierMetadata("Baseline padding", "Space measured from the text baseline"),
            params = listOf(top, bottom),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "paddingFromBaseline"),
                    subsetCases("paddingFromBaseline", listOf(top, bottom)),
                ),
        )
}

/** `layout.paddingFromBaselineSp`: the baseline spacing spelled in sp, scaling with text. */
public object PaddingFromBaselineSpModifier {
    /** Space above the baseline, in sp. */
    public val top: PropertySpec<Float?> =
        prop(
            "top",
            TypeRef.Nullable(TypeRef.Sp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Sp,
                ),
        )

    /** Space below the baseline, in sp. */
    public val bottom: PropertySpec<Float?> =
        prop(
            "bottom",
            TypeRef.Nullable(TypeRef.Sp),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Sp,
                ),
        )

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.paddingFromBaselineSp"),
            metadata =
                ModifierMetadata(
                    "Baseline padding (sp)",
                    "Baseline spacing that scales with text size",
                ),
            params = listOf(top, bottom),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "paddingFromBaseline"),
                    subsetCases("paddingFromBaseline", listOf(top, bottom)),
                ),
        )
}

/**
 * `interaction.progressSemantics`: announces progress to accessibility services.
 *
 * With no value written it is the indeterminate announcement; with one, the value,
 * its range and its steps are the determinate reading.
 */
public object ProgressSemanticsModifier {
    /** How far along, inside the range below. */
    public val value: PropertySpec<Float?> =
        prop(
            "value",
            TypeRef.Nullable(TypeRef.Float32),
            editor = EditorHints.Numeric(min = 0.0, max = 1.0, step = 0.01, slider = true),
        )

    /** The bottom of the range. */
    public val rangeMin: PropertySpec<Float?> =
        prop(
            "rangeMin",
            TypeRef.Nullable(TypeRef.Float32),
            editor = EditorHints.Numeric(min = 0.0, max = 100.0, step = 1.0),
        )

    /** The top of the range. */
    public val rangeMax: PropertySpec<Float?> =
        prop(
            "rangeMax",
            TypeRef.Nullable(TypeRef.Float32),
            editor = EditorHints.Numeric(min = 0.0, max = 100.0, step = 1.0),
        )

    /** Discrete steps inside the range; zero is continuous. */
    public val steps: PropertySpec<Int?> = intProp("steps")

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("interaction.progressSemantics"),
            metadata = ModifierMetadata("Progress semantics", "Announces progress to accessibility"),
            params = listOf(value, rangeMin, rangeMax, steps),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "progressSemantics"),
                    listOf(
                        EmitCase(
                            setOf(value.key, rangeMin.key, rangeMax.key, steps.key),
                            "progressSemantics(value = {value}, " +
                                "valueRange = {rangeMin}..{rangeMax}, steps = {steps})",
                        ),
                        EmitCase(
                            setOf(value.key, rangeMin.key, rangeMax.key),
                            "progressSemantics(value = {value}, valueRange = {rangeMin}..{rangeMax})",
                        ),
                        EmitCase(
                            setOf(value.key, steps.key),
                            "progressSemantics(value = {value}, steps = {steps})",
                        ),
                        EmitCase(setOf(value.key), "progressSemantics(value = {value})"),
                        EmitCase(emptySet(), "progressSemantics()"),
                    ),
                ),
        )
}

/**
 * `decoration.basicMarquee`: content too wide for its box scrolls sideways.
 *
 * The spacing and velocity stay at Compose's defaults until a document needs
 * them; iterations, mode and delays are the choices that change what a reader
 * sees first.
 */
public object BasicMarqueeModifier {
    /** How many passes before it rests. */
    public val iterations: PropertySpec<Int?> = intProp("iterations", max = 20.0)

    /** When it starts moving. */
    public val animationMode: PropertySpec<String> =
        choiceProp("animationMode", MarqueeAnimationModeSpec.Type)

    /** Rest between passes, in milliseconds. */
    public val repeatDelayMillis: PropertySpec<Int?> = intProp("repeatDelayMillis", max = 10000.0)

    /** Wait before the first pass, in milliseconds. */
    public val initialDelayMillis: PropertySpec<Int?> = intProp("initialDelayMillis", max = 10000.0)

    /** Scroll speed, in dp per second. */
    public val velocity: PropertySpec<Float?> = dpProp("velocity", max = 200.0)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("decoration.basicMarquee"),
            metadata = ModifierMetadata("Marquee", "Wide content scrolls sideways"),
            params = listOf(iterations, animationMode, repeatDelayMillis, initialDelayMillis, velocity),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation", "basicMarquee"),
                    subsetCases(
                        "basicMarquee",
                        listOf(iterations, animationMode, repeatDelayMillis, initialDelayMillis, velocity),
                    ) + EmitCase(emptySet(), "basicMarquee()"),
                ),
        )
}

/** One window-insets modifier: a named inset source applied on one reading. */
public class WindowInsetsModifierSpec internal constructor(
    /** The spec renderers, validation and codegen share. */
    public val spec: ModifierSpec,
    /** Which inset source it reads. */
    public val insets: PropertySpec<String>,
)

internal fun windowInsetsModifier(
    type: String,
    displayName: String,
    description: String,
    function: String,
): WindowInsetsModifierSpec {
    val insets = choiceProp("insets", WindowInsetsKindSpec.Type)
    return WindowInsetsModifierSpec(
        spec =
            ModifierSpec(
                type = ModifierType(type),
                metadata = ModifierMetadata(displayName, description),
                params = listOf(insets),
                emit =
                    ModifierEmit(
                        KotlinSymbol("androidx.compose.foundation.layout", function),
                        listOf(EmitCase(setOf(insets.key), "$function(insets = {insets})")),
                    ),
            ),
        insets = insets,
    )
}

/** `layout.windowInsetsPadding`: pads by the named system insets. */
public object WindowInsetsPaddingModifier {
    private val delegate: WindowInsetsModifierSpec =
        windowInsetsModifier(
            "layout.windowInsetsPadding",
            "Window insets padding",
            "Pads by the named system insets",
            "windowInsetsPadding",
        )

    /** Which inset source it reads. */
    public val insets: PropertySpec<String> = delegate.insets

    public val spec: ModifierSpec = delegate.spec
}

/** `layout.windowInsetsTopHeight`: the top inset as a height. */
public object WindowInsetsTopHeightModifier {
    private val delegate: WindowInsetsModifierSpec =
        windowInsetsModifier(
            "layout.windowInsetsTopHeight",
            "Top inset height",
            "The top system inset as a height",
            "windowInsetsTopHeight",
        )

    /** Which inset source it reads. */
    public val insets: PropertySpec<String> = delegate.insets

    public val spec: ModifierSpec = delegate.spec
}

/** `layout.windowInsetsBottomHeight`: the bottom inset as a height. */
public object WindowInsetsBottomHeightModifier {
    private val delegate: WindowInsetsModifierSpec =
        windowInsetsModifier(
            "layout.windowInsetsBottomHeight",
            "Bottom inset height",
            "The bottom system inset as a height",
            "windowInsetsBottomHeight",
        )

    /** Which inset source it reads. */
    public val insets: PropertySpec<String> = delegate.insets

    public val spec: ModifierSpec = delegate.spec
}

/** `layout.windowInsetsStartWidth`: the start inset as a width. */
public object WindowInsetsStartWidthModifier {
    private val delegate: WindowInsetsModifierSpec =
        windowInsetsModifier(
            "layout.windowInsetsStartWidth",
            "Start inset width",
            "The start system inset as a width",
            "windowInsetsStartWidth",
        )

    /** Which inset source it reads. */
    public val insets: PropertySpec<String> = delegate.insets

    public val spec: ModifierSpec = delegate.spec
}

/** `layout.windowInsetsEndWidth`: the end inset as a width. */
public object WindowInsetsEndWidthModifier {
    private val delegate: WindowInsetsModifierSpec =
        windowInsetsModifier(
            "layout.windowInsetsEndWidth",
            "End inset width",
            "The end system inset as a width",
            "windowInsetsEndWidth",
        )

    /** Which inset source it reads. */
    public val insets: PropertySpec<String> = delegate.insets

    public val spec: ModifierSpec = delegate.spec
}

/**
 * `layout.consumeWindowInsets`: children below stop seeing the named insets.
 *
 * Two spellings share the spec: a named inset source, or four padding values a
 * parent already applied. Which one a document wrote picks the overload.
 */
public object ConsumeWindowInsetsModifier {
    /** Which inset source to consume. */
    public val insets: PropertySpec<String> = choiceProp("insets", WindowInsetsKindSpec.Type)

    /** Already-applied start padding to consume. */
    public val start: PropertySpec<Float?> = dpProp("start", max = 128.0)

    /** Already-applied top padding to consume. */
    public val top: PropertySpec<Float?> = dpProp("top", max = 128.0)

    /** Already-applied end padding to consume. */
    public val end: PropertySpec<Float?> = dpProp("end", max = 128.0)

    /** Already-applied bottom padding to consume. */
    public val bottom: PropertySpec<Float?> = dpProp("bottom", max = 128.0)

    public val spec: ModifierSpec =
        ModifierSpec(
            type = ModifierType("layout.consumeWindowInsets"),
            metadata =
                ModifierMetadata(
                    "Consume window insets",
                    "Children below stop seeing these insets",
                ),
            params = listOf(insets, start, top, end, bottom),
            emit =
                ModifierEmit(
                    KotlinSymbol("androidx.compose.foundation.layout", "consumeWindowInsets"),
                    listOf(
                        EmitCase(
                            setOf(start.key, top.key, end.key, bottom.key),
                            "consumeWindowInsets(PaddingValues(start = {start}, top = {top}, " +
                                "end = {end}, bottom = {bottom}))",
                            listOf(KotlinSymbol("androidx.compose.foundation.layout", "PaddingValues")),
                        ),
                        EmitCase(
                            setOf(insets.key),
                            "consumeWindowInsets(insets = {insets})",
                        ),
                    ),
                ),
        )
}

/** The sibling-overload family, in registration order. */
public object VariantModifiers {
    public val all: List<ModifierSpec> =
        listOf(
            AbsoluteOffsetModifier.spec,
            AbsolutePaddingModifier.spec,
            AlignByBaselineModifier.spec,
            CaptionBarPaddingModifier.spec,
            WaterfallPaddingModifier.spec,
            ClipToBoundsModifier.spec,
            ClipScrollableContainerModifier.spec,
            FocusGroupModifier.spec,
            FocusTargetModifier.spec,
            VisibleModifier.spec,
            LayoutIdModifier.spec,
            MinimumInteractiveComponentSizeModifier.spec,
            PointerHoverIconModifier.spec,
            CombinedClickableModifier.spec,
            TriStateToggleableModifier.spec,
            DropShadowModifier.spec,
            InnerShadowModifier.spec,
            PaddingFromBaselineModifier.spec,
            PaddingFromBaselineSpModifier.spec,
            ProgressSemanticsModifier.spec,
            BasicMarqueeModifier.spec,
            WindowInsetsPaddingModifier.spec,
            WindowInsetsTopHeightModifier.spec,
            WindowInsetsBottomHeightModifier.spec,
            WindowInsetsStartWidthModifier.spec,
            WindowInsetsEndWidthModifier.spec,
            ConsumeWindowInsetsModifier.spec,
        )
}
