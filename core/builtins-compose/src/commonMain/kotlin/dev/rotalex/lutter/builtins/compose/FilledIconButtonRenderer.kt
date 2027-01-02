package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.FilledIconButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The filled icon button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [FilledIconButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object FilledIconButtonRenderer : ComponentRenderer {
    /** The key [FilledIconButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = FilledIconButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        FilledIconButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[FilledIconButtonSpec.shape],
                    props[FilledIconButtonSpec.cornerRadius],
                    IconButtonDefaults.filledShape,
                ),
            colors =
                IconButtonDefaults.filledIconButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[FilledIconButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[FilledIconButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            enabled = props[FilledIconButtonSpec.enabled] ?: true,
        ) {
            scope.RenderSlot(node, FilledIconButtonSpec.content.name)
        }
    }
}
