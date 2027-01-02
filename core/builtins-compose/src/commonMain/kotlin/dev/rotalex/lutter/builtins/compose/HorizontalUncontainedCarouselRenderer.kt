package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.HorizontalUncontainedCarouselSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The uncontained carousel renderer: fixed-width items seeded from the document's count.
 *
 * The state seed and the repeated content slot read as
 * [HorizontalMultiBrowseCarouselRenderer]'s do: the same `rememberCarouselState` in both
 * backends, the item index not exposed to the slot yet.
 */
internal object HorizontalUncontainedCarouselRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val itemCount = props[HorizontalUncontainedCarouselSpec.itemCount] ?: 1
        HorizontalUncontainedCarousel(
            state = rememberCarouselState { itemCount },
            itemWidth = (props[HorizontalUncontainedCarouselSpec.itemWidth] ?: 0f).dp,
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[HorizontalUncontainedCarouselSpec.paddingStart],
                    props[HorizontalUncontainedCarouselSpec.paddingTop],
                    props[HorizontalUncontainedCarouselSpec.paddingEnd],
                    props[HorizontalUncontainedCarouselSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            itemSpacing = (props[HorizontalUncontainedCarouselSpec.itemSpacing] ?: 8f).dp,
        ) {
            scope.RenderSlot(node, HorizontalUncontainedCarouselSpec.content.name)
        }
    }
}
