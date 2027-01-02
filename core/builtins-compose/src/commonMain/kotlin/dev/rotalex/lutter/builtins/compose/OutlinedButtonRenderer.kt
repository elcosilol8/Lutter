package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.OutlinedButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The outlined button renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [OutlinedButtonSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object OutlinedButtonRenderer : ComponentRenderer {
    /** The key [OutlinedButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = OutlinedButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        OutlinedButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[OutlinedButtonSpec.shape],
                    props[OutlinedButtonSpec.cornerRadius],
                    ButtonDefaults.shape,
                ),
            colors =
                ButtonDefaults.outlinedButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[OutlinedButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[OutlinedButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                props[OutlinedButtonSpec.elevation]?.let {
                    ButtonDefaults.buttonElevation(defaultElevation = it.dp)
                } ?: ButtonDefaults.buttonElevation(),
            border =
                borderOf(
                    props[OutlinedButtonSpec.borderWidth],
                    props[OutlinedButtonSpec.borderColor],
                    ButtonDefaults.outlinedButtonBorder(
                        enabled = props[OutlinedButtonSpec.enabled] ?: true,
                    ),
                ),
            contentPadding =
                paddingOf(
                    props[OutlinedButtonSpec.paddingStart],
                    props[OutlinedButtonSpec.paddingTop],
                    props[OutlinedButtonSpec.paddingEnd],
                    props[OutlinedButtonSpec.paddingBottom],
                ) ?: ButtonDefaults.ContentPadding,
            enabled = props[OutlinedButtonSpec.enabled] ?: true,
        ) {
            scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, OutlinedButtonSpec.content.name) }
        }
    }
}
