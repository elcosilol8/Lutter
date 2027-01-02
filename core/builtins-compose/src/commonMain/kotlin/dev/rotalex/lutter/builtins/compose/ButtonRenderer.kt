package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The button renderer: a press that runs whatever handler the document wrote.
 *
 * The label is read under the row scope its slot declares, because that is the receiver
 * Compose's `Button` introduces and the one a gated modifier on the label resolves against.
 */
internal object ButtonRenderer : ComponentRenderer {
    /** The key [ButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = ButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        Button(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape = shapeOf(props[ButtonSpec.shape], props[ButtonSpec.cornerRadius], ButtonDefaults.shape),
            colors =
                ButtonDefaults.buttonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[ButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[ButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                props[ButtonSpec.elevation]?.let {
                    ButtonDefaults.buttonElevation(defaultElevation = it.dp)
                } ?: ButtonDefaults.buttonElevation(),
            border = borderOf(props[ButtonSpec.borderWidth], props[ButtonSpec.borderColor]),
            contentPadding =
                paddingOf(
                    props[ButtonSpec.paddingStart],
                    props[ButtonSpec.paddingTop],
                    props[ButtonSpec.paddingEnd],
                    props[ButtonSpec.paddingBottom],
                ) ?: ButtonDefaults.ContentPadding,
            enabled = props[ButtonSpec.enabled] ?: true,
        ) {
            scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, ButtonSpec.content.name) }
        }
    }
}
