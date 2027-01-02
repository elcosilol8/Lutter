package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SelectionContainerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/** The selection container renderer: the body drawn selectable, nothing else to steer. */
internal object SelectionContainerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        SelectionContainer(modifier = scope.modifierFor(node)) {
            scope.RenderSlot(node, SelectionContainerSpec.content.name)
        }
    }
}
