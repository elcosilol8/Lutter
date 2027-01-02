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
 * The `m3.HorizontalMultiBrowseCarousel` spec: several items browsed side by side, the
 * edge ones squeezed to hint at more.
 *
 * The state rule is [HorizontalPagerSpec]'s: the document owns [itemCount], both backends
 * seed `rememberCarouselState` from it, the emission case reads a constant, and the
 * content slot repeats per item without the item index exposed to it yet. The callee is
 * experimental, so the binding declares the opt-in.
 */
public object HorizontalMultiBrowseCarouselSpec {
    /** How many items the carousel holds. Required: without a count there is nothing to browse. */
    public val itemCount: PropertySpec<Int> =
        prop(
            "itemCount",
            TypeRef.Int32,
            required = true,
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

    /** The width each item prefers before the edges squeeze. Required by Material's signature. */
    public val preferredItemWidth: PropertySpec<Float> =
        prop(
            "preferredItemWidth",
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
            doc = "The width each item prefers.",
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

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.HorizontalMultiBrowseCarousel"), version = 1) {
            metadata(
                displayName = "Multi-browse carousel",
                category = Category.Layout,
                description = "Several items browsed side by side, edges squeezed to hint at more.",
                keywords = listOf("carousel", "browse", "items", "horizontal", "scroll"),
            )
            property(itemCount)
            property(preferredItemWidth)
            property(itemSpacing)
            slot(content)
            composeCall(
                KotlinSymbol(
                    "androidx.compose.material3.carousel",
                    "HorizontalMultiBrowseCarousel",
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
                param("preferredItemWidth", from = preferredItemWidth)
                param("itemSpacing", from = itemSpacing)
                slot("content", LambdaTarget.Trailing)
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
