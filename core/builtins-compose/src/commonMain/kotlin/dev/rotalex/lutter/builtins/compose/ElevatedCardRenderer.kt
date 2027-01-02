package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ElevatedCardSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle

/**
 * The elevated card renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [ElevatedCardSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object ElevatedCardRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        ElevatedCard(modifier = scope.modifierFor(node)) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, ElevatedCardSpec.content.name) }
        }
    }
}
