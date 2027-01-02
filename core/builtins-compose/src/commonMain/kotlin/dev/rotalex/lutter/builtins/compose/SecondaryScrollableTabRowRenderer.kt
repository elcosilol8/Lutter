package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SecondaryScrollableTabRowSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The secondary scrollable tab row renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [SecondaryScrollableTabRowSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object SecondaryScrollableTabRowRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        SecondaryScrollableTabRow(
            selectedTabIndex = props[SecondaryScrollableTabRowSpec.selectedTabIndex] ?: 0,
            modifier = scope.modifierFor(node),
            edgePadding = props[SecondaryScrollableTabRowSpec.edgePadding]?.dp ?: 52.dp,
            containerColor =
                props[SecondaryScrollableTabRowSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor =
                props[SecondaryScrollableTabRowSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        ) {
            scope.RenderSlot(node, SecondaryScrollableTabRowSpec.content.name)
        }
    }
}
