package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SnackbarSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The snackbar renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [SnackbarSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object SnackbarRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        Snackbar(
            modifier = scope.modifierFor(node),
            action = optionalSlot(node, scope, SnackbarSpec.action.name),
            dismissAction = optionalSlot(node, scope, SnackbarSpec.dismissAction.name),
            actionOnNewLine = props[SnackbarSpec.actionOnNewLine] ?: false,
            shape = shapeOf(props[SnackbarSpec.shape], props[SnackbarSpec.cornerRadius], SnackbarDefaults.shape),
            containerColor =
                props[SnackbarSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.inverseSurface,
            contentColor =
                props[SnackbarSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.inverseOnSurface,
            actionContentColor =
                props[SnackbarSpec.actionColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.inversePrimary,
        ) {
            scope.RenderSlot(node, SnackbarSpec.content.name)
        }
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
