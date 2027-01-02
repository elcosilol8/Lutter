package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.PullToRefreshBoxSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The pull-to-refresh renderer: the document's refreshing flag drawn, the pull dispatched.
 *
 * Material's `PullToRefreshState` stays its default, which only animates the indicator;
 * whether a refresh is running is the document's property, so neither backend keeps a
 * second answer. An unbound handler dispatches into nothing, the inert move
 * [ButtonRenderer] makes.
 */
internal object PullToRefreshBoxRenderer : ComponentRenderer {
    /** The key [PullToRefreshBoxSpec] binds; read from the spec rather than repeated here. */
    private val ON_REFRESH: EventKey = PullToRefreshBoxSpec.onRefresh.key

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        PullToRefreshBox(
            isRefreshing = props[PullToRefreshBoxSpec.isRefreshing] ?: false,
            onRefresh = { scope.Dispatch(node, ON_REFRESH) },
            modifier = scope.modifierFor(node),
            contentAlignment =
                props[PullToRefreshBoxSpec.contentAlignment]?.let { AlignmentMaps.box(it) }
                    ?: androidx.compose.ui.Alignment.TopCenter,
        ) {
            scope.RenderSlot(node, PullToRefreshBoxSpec.content.name)
        }
    }
}
