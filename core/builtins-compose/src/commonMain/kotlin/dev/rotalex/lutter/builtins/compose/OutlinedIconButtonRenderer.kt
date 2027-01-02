package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.OutlinedIconButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The outlined icon button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [OutlinedIconButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object OutlinedIconButtonRenderer : ComponentRenderer {
    /** The key [OutlinedIconButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = OutlinedIconButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        OutlinedIconButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = props[OutlinedIconButtonSpec.enabled] ?: true,
        ) {
            scope.RenderSlot(node, OutlinedIconButtonSpec.content.name)
        }
    }
}
