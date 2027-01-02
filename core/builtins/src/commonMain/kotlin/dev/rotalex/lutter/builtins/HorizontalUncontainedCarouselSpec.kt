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
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.HorizontalUncontainedCarousel` spec: fixed-width items scrolling freely, cut off
 * at the edge.
 *
 * The state rule is [HorizontalMultiBrowseCarouselSpec]'s: the document owns [itemCount]
 * and the item width, both backends seed `rememberCarouselState` from the count, the
 * count is spelled inside its non-composable lambda so [itemCount] is not bindable,
 * and the content slot repeats per item without the item index exposed to it yet. The
 * callee is experimental, so the binding declares the opt-in.
 */
public object HorizontalUncontainedCarouselSpec {
    /**
     * How many items the carousel holds. Required: without a count there is nothing to scroll.
     *
     * Not bindable: the count is structural, and codegen spells it inside
     * `rememberCarouselState`'s count lambda, a plain `() -> Int` that is not
     * composable. A computed count reading state would spell the `@Composable`
     * `LocalAppState.current` in there, and the generated code would not compile.
     */
    public val itemCount: PropertySpec<Int> =
        prop(
            "itemCount",
            TypeRef.Int32,
            required = true,
            bindable = false,
            editor =
                EditorHints.Numeric(
                    min = 1.0,
                    max = 100.0,
                    step = 1.0,
                    slider = true,
                    hardRange = true,
                ),
            doc = "How many items the carousel holds.",
        )

    /** The fixed width every item takes. Required by Material's signature. */
    public val itemWidth: PropertySpec<Float> =
        prop(
            "itemWidth",
            TypeRef.Dp,
            required = true,
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 1024.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
            doc = "The fixed width every item takes.",
        )

    /** The gap between items. Material's eight dp unless the document says otherwise. */
    public val itemSpacing: PropertySpec<Float> =
        prop(
            "itemSpacing",
            TypeRef.Dp,
            default = Value.Dp(8f),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 128.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Dp,
                    hardRange = true,
                ),
            doc = "The gap between items.",
        )

    /** The item body, repeated per item; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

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
        componentSpec(ComponentType("m3.HorizontalUncontainedCarousel"), version = 1) {
            metadata(
                displayName = "Uncontained carousel",
                category = Category.Layout,
                description = "Fixed-width items scrolling freely, cut off at the edge.",
                keywords = listOf("carousel", "uncontained", "items", "horizontal", "scroll"),
            )
            property(itemCount)
            property(paddingStart)
            property(paddingTop)
            property(paddingEnd)
            property(paddingBottom)
            property(itemWidth)
            property(itemSpacing)
            slot(content)
            composeCall(
                KotlinSymbol(
                    "androidx.compose.material3.carousel",
                    "HorizontalUncontainedCarousel",
                ),
            ) {
                param(
                    "state",
                    from = listOf(itemCount.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(itemCount.key),
                                    "rememberCarouselState {{ {itemCount} }}",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3.carousel",
                                            "rememberCarouselState",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("itemWidth", from = itemWidth)
                param("itemSpacing", from = itemSpacing)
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
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
