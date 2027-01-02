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
 * The `core.VerticalPager` spec: [HorizontalPagerSpec] turned upright.
 *
 * The state rule is the horizontal pager's: the document owns [pageCount] and
 * [initialPage], both backends seed `rememberPagerState` from them, the count is
 * spelled inside its non-composable lambda so [pageCount] is not bindable, and the
 * content slot repeats on every page without the page index exposed to it yet.
 */
public object VerticalPagerSpec {
    /**
     * How many pages the pager holds. Required: a pager without a count has no pages.
     *
     * Not bindable: the count is structural, and codegen spells it inside
     * `rememberPagerState`'s count lambda, a plain `() -> Int` that is not composable.
     * A computed count reading state would spell the `@Composable`
     * `LocalAppState.current` in there, and the generated code would not compile.
     */
    public val pageCount: PropertySpec<Int> =
        prop(
            "pageCount",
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
            doc = "How many pages the pager holds.",
        )

    /** The page shown first. The first page unless the document says otherwise. */
    public val initialPage: PropertySpec<Int> =
        prop(
            "initialPage",
            TypeRef.Int32,
            default = Value.Int32(0),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 100.0,
                    step = 1.0,
                    slider = true,
                    hardRange = true,
                ),
            doc = "The page shown first.",
        )

    /** Whether swipes turn pages. On unless the document turns it off. */
    public val userScrollEnabled: PropertySpec<Boolean> =
        prop(
            "userScrollEnabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the user can swipe between pages.",
        )

    /** Whether pages run bottom to top. Off unless the document turns it on. */
    public val reverseLayout: PropertySpec<Boolean> =
        prop(
            "reverseLayout",
            TypeRef.Bool,
            default = Value.Bool(false),
            editor = EditorHints.Toggle,
            doc = "Whether pages run in reverse order.",
        )

    /** The page body, repeated on every page; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** Content padding at the start. */
    public val paddingStart: PropertySpec<Float?> = TransversalProps.paddingStart()

    /** Content padding at the top. */
    public val paddingTop: PropertySpec<Float?> = TransversalProps.paddingTop()

    /** Content padding at the end. */
    public val paddingEnd: PropertySpec<Float?> = TransversalProps.paddingEnd()

    /** Content padding at the bottom. */
    public val paddingBottom: PropertySpec<Float?> = TransversalProps.paddingBottom()

    /** The gap between pages. */
    public val pageSpacing: PropertySpec<Float?> = dpProp("pageSpacing", max = 64.0)

    /** Pages kept composed beyond the viewport. */
    public val beyondViewportPageCount: PropertySpec<Int?> = intProp("beyondViewportPageCount", max = 10.0)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.VerticalPager"), version = 1) {
            metadata(
                displayName = "Vertical pager",
                category = Category.Layout,
                description = "Pages the user swipes up and down through.",
                keywords = listOf("pager", "pages", "swipe", "vertical"),
            )
            property(pageCount)
            property(paddingStart)
            property(paddingTop)
            property(paddingEnd)
            property(paddingBottom)
            property(pageSpacing)
            property(beyondViewportPageCount)
            property(initialPage)
            property(userScrollEnabled)
            property(reverseLayout)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.foundation.pager", "VerticalPager")) {
                param(
                    "state",
                    from = listOf(pageCount.key, initialPage.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(pageCount.key, initialPage.key),
                                    "rememberPagerState(initialPage = {initialPage}) " +
                                        "{{ {pageCount} }}",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.foundation.pager",
                                            "rememberPagerState",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("userScrollEnabled", from = userScrollEnabled)
                param("reverseLayout", from = reverseLayout)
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
                param("pageSpacing", from = pageSpacing)
                param("beyondViewportPageCount", from = beyondViewportPageCount)
                slot("content", LambdaTarget.Trailing)
            }
        }
}
