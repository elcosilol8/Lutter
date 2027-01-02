package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.SecondaryTabRow
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SecondaryTabRowSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The secondary tab row renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [SecondaryTabRowSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object SecondaryTabRowRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        SecondaryTabRow(
            selectedTabIndex = props[SecondaryTabRowSpec.selectedTabIndex] ?: 0,
            modifier = scope.modifierFor(node),
            containerColor =
                props[SecondaryTabRowSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor =
                props[SecondaryTabRowSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        ) {
            scope.RenderSlot(node, SecondaryTabRowSpec.content.name)
        }
    }
}
