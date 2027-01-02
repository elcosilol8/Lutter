package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.IterationSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `core.LazyVerticalStaggeredGrid` spec: a scrolling staggered grid that only draws the cells on screen, columns
 * of uneven heights.
 *
 * The shape follows the specs beside it: state the document owns is a typed property, a press
 * or change Material hands back is an event, and colours, shapes and elevations the theme owns
 * stay unbound rather than becoming a second path to one decision. The binding names the
 * Compose call and wires exactly the properties, events and slots declared here, so the
 * renderer and the generated code read the same surface.
 */
public object LazyVerticalStaggeredGridSpec {
    /** The list the children iterate: one cell per element, in order, each a string. */
    public val items: PropertySpec<List<String>> =
        prop("items", TypeRef.ListOf(TypeRef.Str), required = true, editor = EditorHints.StringList)

    /** How many columns the grid has. */
    public val columns: PropertySpec<Int> =
        prop(
            "columns",
            TypeRef.Int32,
            default = Value.Int32(2),
            editor =
                EditorHints.Numeric(
                    min = 1.0,
                    max = 12.0,
                    step = 1.0,
                    slider = true,
                    hardRange = true,
                ),
        )

    /** Gap between cells, on both axes. */
    public val spacing: PropertySpec<Float?> =
        prop(
            "spacing",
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

    /** The whole frame: the loop variable, the element type [items] carries, and its source. */
    public val iteration: IterationSpec =
        IterationSpec(
            "item",
            TypeRef.Str,
            items.key,
            KotlinSymbol("androidx.compose.foundation.lazy.staggeredgrid", "items"),
        )

    /** The children, one cell per element of [items], each able to read [iteration]'s variable. */
    public val children: SlotSpec =
        SlotSpec(SlotName("children"), Cardinality.Many, iteration = iteration)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.LazyVerticalStaggeredGrid"), version = 1) {
            metadata(
                displayName = "Lazy vertical staggered grid",
                category = Category.Layout,
                description =
                    "A scrolling staggered grid that only draws the cells on screen, " +
                        "columns of uneven heights.",
                keywords = listOf("grid", "staggered", "masonry", "gallery", "scrolling list"),
            )
            property(items)
            property(columns)
            property(spacing)
            slot(children)
            composeCall(KotlinSymbol("androidx.compose.foundation.lazy.staggeredgrid", "LazyVerticalStaggeredGrid")) {
                param(
                    "columns",
                    from = listOf(columns.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(columns.key),
                                    "StaggeredGridCells.Fixed({columns})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.lazy.staggeredgrid",
                                            "StaggeredGridCells",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    emptySet(),
                                    "StaggeredGridCells.Fixed(2)",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.lazy.staggeredgrid",
                                            "StaggeredGridCells",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("verticalItemSpacing", from = spacing)
                param(
                    "horizontalArrangement",
                    from = listOf(spacing.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(spacing.key),
                                    "Arrangement.spacedBy({spacing})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.layout",
                                            "Arrangement",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                )
                slot("children", LambdaTarget.Trailing)
            }
        }
}
