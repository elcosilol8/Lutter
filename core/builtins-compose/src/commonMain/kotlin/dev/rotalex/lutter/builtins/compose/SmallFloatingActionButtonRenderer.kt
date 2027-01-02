package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SmallFloatingActionButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The small floating action button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [SmallFloatingActionButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object SmallFloatingActionButtonRenderer : ComponentRenderer {
    /** The key [SmallFloatingActionButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = SmallFloatingActionButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        SmallFloatingActionButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    scope.props(node)[SmallFloatingActionButtonSpec.shape],
                    scope.props(node)[SmallFloatingActionButtonSpec.cornerRadius],
                    FloatingActionButtonDefaults.smallShape,
                ),
            containerColor =
                scope.props(node)[SmallFloatingActionButtonSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
            contentColor =
                scope.props(node)[SmallFloatingActionButtonSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
            elevation =
                scope.props(node)[SmallFloatingActionButtonSpec.elevation]?.let {
                    FloatingActionButtonDefaults.elevation(defaultElevation = it.dp)
                } ?: FloatingActionButtonDefaults.elevation(),
        ) {
            scope.RenderSlot(node, SmallFloatingActionButtonSpec.content.name)
        }
    }
}
