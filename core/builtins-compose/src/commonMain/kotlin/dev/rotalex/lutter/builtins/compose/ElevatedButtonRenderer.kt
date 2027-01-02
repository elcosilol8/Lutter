package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ElevatedButton
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ElevatedButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle

/**
 * The elevated button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [ElevatedButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object ElevatedButtonRenderer : ComponentRenderer {
    /** The key [ElevatedButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = ElevatedButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        ElevatedButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = props[ElevatedButtonSpec.enabled] ?: true,
        ) {
            scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, ElevatedButtonSpec.content.name) }
        }
    }
}
