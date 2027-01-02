package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextButtonDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TextButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The text button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [TextButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object TextButtonRenderer : ComponentRenderer {
    /** The key [TextButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = TextButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        TextButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape = shapeOf(props[TextButtonSpec.shape], props[TextButtonSpec.cornerRadius]),
            colors =
                ButtonDefaults.textButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[TextButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[TextButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            contentPadding =
                paddingOf(
                    props[TextButtonSpec.paddingStart],
                    props[TextButtonSpec.paddingTop],
                    props[TextButtonSpec.paddingEnd],
                    props[TextButtonSpec.paddingBottom],
                ) ?: TextButtonDefaults.ContentPadding,
            enabled = props[TextButtonSpec.enabled] ?: true,
        ) {
            scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, TextButtonSpec.content.name) }
        }
    }
}
