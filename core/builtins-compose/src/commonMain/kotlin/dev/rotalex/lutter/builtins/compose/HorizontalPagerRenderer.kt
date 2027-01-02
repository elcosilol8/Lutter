package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.HorizontalPagerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The horizontal pager renderer: pages seeded from the document's count.
 *
 * The state seed is the same `rememberPagerState` the generator spells, so both backends
 * open on the document's first page. The content slot repeats on every page; the page
 * index is not exposed to it yet, so pages differ only by the state they read.
 */
internal object HorizontalPagerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val pageCount = props[HorizontalPagerSpec.pageCount] ?: 1
        HorizontalPager(
            state =
                rememberPagerState(
                    initialPage = props[HorizontalPagerSpec.initialPage] ?: 0,
                ) { pageCount },
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[HorizontalPagerSpec.paddingStart],
                    props[HorizontalPagerSpec.paddingTop],
                    props[HorizontalPagerSpec.paddingEnd],
                    props[HorizontalPagerSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            pageSpacing = props[HorizontalPagerSpec.pageSpacing]?.dp ?: 0.dp,
            beyondViewportPageCount = props[HorizontalPagerSpec.beyondViewportPageCount] ?: 0,
            reverseLayout = props[HorizontalPagerSpec.reverseLayout] ?: false,
            userScrollEnabled = props[HorizontalPagerSpec.userScrollEnabled] ?: true,
        ) {
            scope.RenderSlot(node, HorizontalPagerSpec.content.name)
        }
    }
}
