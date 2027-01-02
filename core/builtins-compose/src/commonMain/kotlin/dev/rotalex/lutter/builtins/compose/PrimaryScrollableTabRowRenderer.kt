package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.PrimaryScrollableTabRowSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The primary scrollable tab row renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [PrimaryScrollableTabRowSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object PrimaryScrollableTabRowRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        PrimaryScrollableTabRow(
            selectedTabIndex = props[PrimaryScrollableTabRowSpec.selectedTabIndex] ?: 0,
            modifier = scope.modifierFor(node),
            edgePadding = props[PrimaryScrollableTabRowSpec.edgePadding]?.dp ?: 52.dp,
            containerColor =
                props[PrimaryScrollableTabRowSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor =
                props[PrimaryScrollableTabRowSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.primary,
        ) {
            scope.RenderSlot(node, PrimaryScrollableTabRowSpec.content.name)
        }
    }
}
