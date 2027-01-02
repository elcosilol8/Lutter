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
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.BottomSheet` spec, the wave-3 declarative window over `ModalBottomSheet`: content
 * shows while `visible` holds.
 *
 * The whole call renders behind the guard, exactly as [DialogSpec] does — Material spells the
 * visibility of a sheet as conditional composition, not as a parameter. The body differs from
 * the dialog's: `ModalBottomSheet`'s content lambda carries a `ColumnScope`, so alignments the
 * scope reads apply inside it. No `sheetState` yet: Compose's default builds a fresh one per
 * composition, which is the unconfigured sheet the document asks for.
 */
public object BottomSheetSpec {
    /** Whether the sheet is open. Required: a window without a state is an unconditional window. */
    public val visible: PropertySpec<Boolean> =
        prop("visible", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** The body. `ModalBottomSheet` puts a `ColumnScope` in that lambda, which alignments read. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Column),
        )

    /** The dismissal, drag-to-dismiss and scrim taps included; optional, unbound runs nothing. */
    public val onDismiss: EventSpec = EventSpec(EventKey("onDismiss"), emptyList())

    /** The outline shape. */
    public val shape: PropertySpec<String> = TransversalProps.shape()

    /** Corner radius; written, it rounds the shape. */
    public val cornerRadius: PropertySpec<Float?> = TransversalProps.cornerRadius()

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The tonal elevation. */
    public val tonalElevation: PropertySpec<Float?> = dpProp("tonalElevation", max = 24.0)

    /** Whether the sheet can rest half-expanded. */
    public val skipPartiallyExpanded: PropertySpec<Boolean> =
        boolProp("skipPartiallyExpanded", default = false)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.BottomSheet"), version = 1) {
            metadata(displayName = "BottomSheet", category = Category.Layout)
            property(visible)
            property(tonalElevation)
            property(skipPartiallyExpanded)
            property(shape)
            property(cornerRadius)
            property(containerColor)
            property(contentColor)
            event(onDismiss)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "ModalBottomSheet")) {
                event(onDismiss, param = "onDismissRequest")
                param(
                    "sheetState",
                    from = listOf(skipPartiallyExpanded.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(skipPartiallyExpanded.key),
                                    "rememberBottomSheetState(" +
                                        "initialValue = SheetValue.Hidden, " +
                                        "enabledValues = if ({skipPartiallyExpanded}) " +
                                        "setOf(SheetValue.Hidden, SheetValue.Expanded) else " +
                                        "setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, " +
                                        "SheetValue.Expanded))",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "rememberBottomSheetState",
                                        ),
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "SheetValue",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                )
                param(
                    "shape",
                    from = listOf(shape.key, cornerRadius.key),
                    emit = shapeEmit(shape, cornerRadius),
                )
                param("containerColor", from = containerColor)
                param("contentColor", from = contentColor)
                param("tonalElevation", from = tonalElevation)
                slot("content", LambdaTarget.Trailing)
                guard(visible.key)
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
