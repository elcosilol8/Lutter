package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SwipeToDismissBoxSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The swipe-to-dismiss renderer: the content swiped over its background, the settle
 * dispatched.
 *
 * The state is `rememberSwipeToDismissBoxState()` here and in the generated code. The
 * settled direction Material hands back is dropped, because no event argument spelling
 * for a Compose enum exists yet; the handler learns that a dismissal settled. An unbound
 * handler dispatches into nothing, the inert move [ButtonRenderer] makes.
 */
internal object SwipeToDismissBoxRenderer : ComponentRenderer {
    /** The key [SwipeToDismissBoxSpec] binds; read from the spec rather than repeated here. */
    private val ON_DISMISS: EventKey = SwipeToDismissBoxSpec.onDismiss.key

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        SwipeToDismissBox(
            state = rememberSwipeToDismissBoxState(),
            backgroundContent = {
                scope.RenderSlot(node, SwipeToDismissBoxSpec.backgroundContent.name)
            },
            modifier = scope.modifierFor(node),
            enableDismissFromStartToEnd =
                props[SwipeToDismissBoxSpec.enableDismissFromStartToEnd] ?: true,
            enableDismissFromEndToStart =
                props[SwipeToDismissBoxSpec.enableDismissFromEndToStart] ?: true,
            gesturesEnabled = props[SwipeToDismissBoxSpec.gesturesEnabled] ?: true,
            backgroundContentColor =
                props[SwipeToDismissBoxSpec.backgroundContentColor]?.toCompose()
                    ?: androidx.compose.ui.graphics.Color.Transparent,
            onDismiss = { scope.Dispatch(node, ON_DISMISS) },
        ) {
            scope.RenderSlot(node, SwipeToDismissBoxSpec.content.name)
        }
    }
}
