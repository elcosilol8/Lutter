package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DropdownMenuSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle

/**
 * The dropdown menu renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [DropdownMenuSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object DropdownMenuRenderer : ComponentRenderer {
    /** The key [DropdownMenuSpec] binds; read from the spec rather than repeated here. */
    private val ON_DISMISS: EventKey = DropdownMenuSpec.onDismiss.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        DropdownMenu(
            expanded = props[DropdownMenuSpec.expanded] ?: false,
            onDismissRequest = { scope.Dispatch(node, ON_DISMISS) },
            modifier = scope.modifierFor(node),
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, DropdownMenuSpec.content.name) }
        }
    }
}
