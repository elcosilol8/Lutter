package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.FloatingActionButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The floating action button renderer: a press that runs whatever handler the document wrote.
 *
 * The content is a bare lambda, so no scope opens around it, which is the same shape the
 * generated call spells with its trailing lambda. Shape, colours and elevation stay
 * Material's defaults through `MaterialTheme`, because the spec declares no property that
 * could override them, and `FloatingActionButton` is a stable Material 3 API so there is
 * no opt-in to spell.
 */
internal object FloatingActionButtonRenderer : ComponentRenderer {
    /** The key [FloatingActionButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = FloatingActionButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        FloatingActionButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    scope.props(node)[FloatingActionButtonSpec.shape],
                    scope.props(node)[FloatingActionButtonSpec.cornerRadius],
                    FloatingActionButtonDefaults.shape,
                ),
            containerColor =
                scope.props(node)[FloatingActionButtonSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
            contentColor =
                scope.props(node)[FloatingActionButtonSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
            elevation =
                scope.props(node)[FloatingActionButtonSpec.elevation]?.let {
                    FloatingActionButtonDefaults.elevation(defaultElevation = it.dp)
                } ?: FloatingActionButtonDefaults.elevation(),
        ) {
            scope.RenderSlot(node, FloatingActionButtonSpec.content.name)
        }
    }
}
