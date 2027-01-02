package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.HorizontalCenteredHeroCarouselSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The centered hero carousel renderer: the hero item seeded from the document's count.
 *
 * The state seed and the repeated content slot read as
 * [HorizontalMultiBrowseCarouselRenderer]'s do: the same `rememberCarouselState` in both
 * backends, the item index not exposed to the slot yet.
 */
internal object HorizontalCenteredHeroCarouselRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val itemCount = props[HorizontalCenteredHeroCarouselSpec.itemCount] ?: 1
        HorizontalCenteredHeroCarousel(
            state = rememberCarouselState { itemCount },
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[HorizontalCenteredHeroCarouselSpec.paddingStart],
                    props[HorizontalCenteredHeroCarouselSpec.paddingTop],
                    props[HorizontalCenteredHeroCarouselSpec.paddingEnd],
                    props[HorizontalCenteredHeroCarouselSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            itemSpacing = (props[HorizontalCenteredHeroCarouselSpec.itemSpacing] ?: 8f).dp,
        ) {
            scope.RenderSlot(node, HorizontalCenteredHeroCarouselSpec.content.name)
        }
    }
}
