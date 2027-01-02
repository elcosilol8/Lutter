package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.FilledTonalIconButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The filled tonal icon button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [FilledTonalIconButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object FilledTonalIconButtonRenderer : ComponentRenderer {
    /** The key [FilledTonalIconButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = FilledTonalIconButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        FilledTonalIconButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[FilledTonalIconButtonSpec.shape],
                    props[FilledTonalIconButtonSpec.cornerRadius],
                    IconButtonDefaults.filledTonalShape,
                ),
            colors =
                IconButtonDefaults.filledTonalIconButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[FilledTonalIconButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[FilledTonalIconButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            enabled = props[FilledTonalIconButtonSpec.enabled] ?: true,
        ) {
            scope.RenderSlot(node, FilledTonalIconButtonSpec.content.name)
        }
    }
}
