package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.HorizontalMultiBrowseCarouselSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The multi-browse carousel renderer: items seeded from the document's count.
 *
 * The state seed is the same `rememberCarouselState` the generator spells. The content
 * slot repeats per item; the item index and the carousel item scope are not exposed to it
 * yet, so items differ only by the state they read.
 */
internal object HorizontalMultiBrowseCarouselRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val itemCount = props[HorizontalMultiBrowseCarouselSpec.itemCount] ?: 1
        HorizontalMultiBrowseCarousel(
            state = rememberCarouselState { itemCount },
            preferredItemWidth =
                (props[HorizontalMultiBrowseCarouselSpec.preferredItemWidth] ?: 0f).dp,
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[HorizontalMultiBrowseCarouselSpec.paddingStart],
                    props[HorizontalMultiBrowseCarouselSpec.paddingTop],
                    props[HorizontalMultiBrowseCarouselSpec.paddingEnd],
                    props[HorizontalMultiBrowseCarouselSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            itemSpacing = (props[HorizontalMultiBrowseCarouselSpec.itemSpacing] ?: 8f).dp,
        ) {
            scope.RenderSlot(node, HorizontalMultiBrowseCarouselSpec.content.name)
        }
    }
}
