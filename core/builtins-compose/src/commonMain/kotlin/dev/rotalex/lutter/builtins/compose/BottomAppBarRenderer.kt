package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.BottomAppBar
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.BottomAppBarSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The bottom app bar renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [BottomAppBarSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object BottomAppBarRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        BottomAppBar(
            actions = {
                scope.withScope(ScopeHandle.Row(this)) {
                    RenderSlot(node, BottomAppBarSpec.content.name)
                }
            },
            modifier = scope.modifierFor(node),
            containerColor =
                scope.props(node)[BottomAppBarSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer,
            contentColor =
                scope.props(node)[BottomAppBarSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            floatingActionButton = optionalSlot(node, scope, BottomAppBarSpec.floatingActionButton.name),
        )
    }
}

/**
 * The slot's lambda, or null when the document left it empty.
 *
 * Passing an empty lambda instead would reserve the padding and size Material gives a present
 * part, so an absent part stays absent in both backends as far as the binding can spell it.
 */
private fun optionalSlot(
    node: ResolvedNode,
    scope: RenderScope,
    name: dev.rotalex.lutter.model.ids.SlotName,
): (@Composable () -> Unit)? =
    if (node.slots[name].isNullOrEmpty()) {
        null
    } else {
        { scope.RenderSlot(node, name) }
    }
