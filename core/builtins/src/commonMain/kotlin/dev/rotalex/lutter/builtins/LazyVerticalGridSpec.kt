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
 * The `core.LazyVerticalGrid` spec: [LazyColumnSpec]'s virtualizing list folded into
 * columns, Foundation's grid over the same iteration frame.
 *
 * The children repeat exactly as a lazy column's do: the slot declares the loop variable
 * [IterationSpec.itemName] and the type its list [items] carries, so a cell may read one,
 * and the source list is a property for the same reason [LazyColumnSpec] makes it one. The
 * one parameter with no Compose default is `columns`, and the faithful value for a count
 * the document chose is `GridCells.Fixed(count)`, so [columns] is an Int property and the
 * binding spells the `GridCells.Fixed` call from it through emission cases, the same
 * transform `Arrangement` spacing uses; the catch-all case keeps the parameter present
 * even at the default count, because the callee has no default to fall back to. The count
 * is structural, so generated code reads it as a constant: binding it to state renders
 * correctly but the generator refuses a computed pattern value rather than emitting a
 * wrong grid. Adaptive and minimum-size cell strategies are not bound: a fixed count is
 * the shape a document can reason about, and the others would be a second property
 * spelling the same decision. [spacing] is one gap read on both axes, shorthand for
 * `Arrangement.spacedBy` vertically and horizontally, because a grid whose rows and
 * columns breathe differently is the rare document and one number is the easy one.
 *
 * No layout scope: `weight` has no `LazyGridScope` receiver to apply against, the same
 * rule [LazyColumnSpec] follows. One limit sits outside this spec: the generator spells an
 * iterating slot's frame with `androidx.compose.foundation.lazy.items`, the list scope's
 * extension, while a grid's content lambda is a `LazyGridScope` whose `items` lives in
 * `androidx.compose.foundation.lazy.grid`. Until the iteration frame carries which
 * `items` symbol it means, generated code for this component names the wrong extension
 * and does not compile, even though the renderer draws the grid faithfully. That is
 * recorded here rather than faked around with a non-iterating slot, which would generate
 * bare composable calls inside a non-composable lambda and fail the same way.
 */
public object LazyVerticalGridSpec {
    /** The list `children` iterates: one cell per element, in order, each a string. */
    public val items: PropertySpec<List<String>> =
        prop(
            "items",
            TypeRef.ListOf(TypeRef.Str),
            required = true,
            editor = EditorHints.StringList,
        )

    /** How many columns the grid folds the list into. Two unless the document says otherwise. */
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
            doc = "How many columns the grid has.",
        )

    /** Gap between cells, on both axes. Shorthand for `Arrangement.spacedBy`. */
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
            KotlinSymbol("androidx.compose.foundation.lazy.grid", "items"),
        )

    /** The children, one cell per element of [items], each able to read [iteration]'s variable. */
    public val children: SlotSpec =
        SlotSpec(
            SlotName("children"),
            Cardinality.Many,
            iteration = iteration,
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.LazyVerticalGrid"), version = 1) {
            metadata(
                displayName = "Lazy vertical grid",
                category = Category.Layout,
                description =
                    "A scrolling grid that only draws the cells on screen, for long " +
                        "lists of cards or photos. Choose how many columns it has.",
                keywords = listOf("grid", "columns", "gallery", "cards", "scrolling list"),
            )
            property(items)
            property(columns)
            property(spacing)
            slot(children)
            composeCall(
                KotlinSymbol("androidx.compose.foundation.lazy.grid", "LazyVerticalGrid"),
            ) {
                param(
                    "columns",
                    from = listOf(columns.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(columns.key),
                                    "GridCells.Fixed({columns})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.lazy.grid",
                                            "GridCells",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    emptySet(),
                                    "GridCells.Fixed(2)",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.lazy.grid",
                                            "GridCells",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param(
                    "verticalArrangement",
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
