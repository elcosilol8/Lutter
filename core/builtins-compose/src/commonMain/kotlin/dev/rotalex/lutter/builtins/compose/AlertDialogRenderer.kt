package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.AlertDialogSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The alert dialog renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [AlertDialogSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object AlertDialogRenderer : ComponentRenderer {
    /** The key [AlertDialogSpec] binds; read from the spec rather than repeated here. */
    private val ON_DISMISS: EventKey = AlertDialogSpec.onDismiss.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        if (props[AlertDialogSpec.visible] != true) return
        AlertDialog(
            onDismissRequest = { scope.Dispatch(node, ON_DISMISS) },
            confirmButton = { scope.RenderSlot(node, AlertDialogSpec.confirmButton.name) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[AlertDialogSpec.shape],
                    props[AlertDialogSpec.cornerRadius],
                    AlertDialogDefaults.shape,
                ),
            containerColor =
                props[AlertDialogSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
            textContentColor =
                props[AlertDialogSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            dismissButton = optionalSlot(node, scope, AlertDialogSpec.dismissButton.name),
            icon = optionalSlot(node, scope, AlertDialogSpec.icon.name),
            title = optionalSlot(node, scope, AlertDialogSpec.title.name),
            text = optionalSlot(node, scope, AlertDialogSpec.text.name),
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
