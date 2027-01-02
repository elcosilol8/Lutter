package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.VerticalPagerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The vertical pager renderer: [HorizontalPagerRenderer] turned upright.
 *
 * The state seed and the repeated content slot read the same way: the document's count and
 * first page in both backends, the page index not exposed to the slot yet.
 */
internal object VerticalPagerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val pageCount = props[VerticalPagerSpec.pageCount] ?: 1
        VerticalPager(
            state =
                rememberPagerState(
                    initialPage = props[VerticalPagerSpec.initialPage] ?: 0,
                ) { pageCount },
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[VerticalPagerSpec.paddingStart],
                    props[VerticalPagerSpec.paddingTop],
                    props[VerticalPagerSpec.paddingEnd],
                    props[VerticalPagerSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            pageSpacing = props[VerticalPagerSpec.pageSpacing]?.dp ?: 0.dp,
            beyondViewportPageCount = props[VerticalPagerSpec.beyondViewportPageCount] ?: 0,
            reverseLayout = props[VerticalPagerSpec.reverseLayout] ?: false,
            userScrollEnabled = props[VerticalPagerSpec.userScrollEnabled] ?: true,
        ) {
            scope.RenderSlot(node, VerticalPagerSpec.content.name)
        }
    }
}
