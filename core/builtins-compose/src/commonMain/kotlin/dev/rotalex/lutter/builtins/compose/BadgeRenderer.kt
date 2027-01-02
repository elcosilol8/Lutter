package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.Badge
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.BadgeSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The badge renderer: the count drawn, or the plain dot when the document wrote none.
 *
 * Material declares the content as a trailing lambda with an empty default, so the renderer
 * spells it trailing and an empty slot renders exactly the dot Material draws for no
 * content. The slot opens no handle: the content lambda is receiverless, so there is no
 * scope to read.
 */
internal object BadgeRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        Badge(
            modifier = scope.modifierFor(node),
            containerColor =
                scope.props(node)[BadgeSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.error,
            contentColor =
                scope.props(node)[BadgeSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onError,
        ) {
            scope.RenderSlot(node, BadgeSpec.content.name)
        }
    }
}
