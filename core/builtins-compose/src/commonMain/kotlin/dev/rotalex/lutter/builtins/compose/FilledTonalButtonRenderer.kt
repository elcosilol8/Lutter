package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.FilledTonalButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The filled tonal button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [FilledTonalButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object FilledTonalButtonRenderer : ComponentRenderer {
    /** The key [FilledTonalButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = FilledTonalButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        FilledTonalButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[FilledTonalButtonSpec.shape],
                    props[FilledTonalButtonSpec.cornerRadius],
                    ButtonDefaults.shape,
                ),
            colors =
                ButtonDefaults.filledTonalButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[FilledTonalButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[FilledTonalButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                props[FilledTonalButtonSpec.elevation]?.let {
                    ButtonDefaults.filledTonalButtonElevation(defaultElevation = it.dp)
                } ?: ButtonDefaults.filledTonalButtonElevation(),
            contentPadding =
                paddingOf(
                    props[FilledTonalButtonSpec.paddingStart],
                    props[FilledTonalButtonSpec.paddingTop],
                    props[FilledTonalButtonSpec.paddingEnd],
                    props[FilledTonalButtonSpec.paddingBottom],
                ) ?: ButtonDefaults.ContentPadding,
            enabled = props[FilledTonalButtonSpec.enabled] ?: true,
        ) {
            scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, FilledTonalButtonSpec.content.name) }
        }
    }
}
