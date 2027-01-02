package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.AssistChipSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The assist chip renderer: the label drawn, the press dispatched with no argument.
 *
 * An empty icon slot passes no icon at all rather than an empty lambda, because Material
 * reserves the icon's padding for any lambda it is handed, empty or not; the chip a document
 * wrote without icons keeps the padding of a chip without icons. Neither slot opens a handle:
 * `label` and the icons are receiverless lambdas, so there is no scope to read.
 */
internal object AssistChipRenderer : ComponentRenderer {
    /** The key [AssistChipSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = AssistChipSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        AssistChip(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            label = { scope.RenderSlot(node, AssistChipSpec.label.name) },
            modifier = scope.modifierFor(node),
            enabled = props[AssistChipSpec.enabled] ?: true,
            shape = shapeOf(props[AssistChipSpec.shape], props[AssistChipSpec.cornerRadius], AssistChipDefaults.shape),
            colors =
                AssistChipDefaults.assistChipColors().let { base ->
                    base.copy(
                        containerColor =
                            props[AssistChipSpec.containerColor]?.toCompose() ?: base.containerColor,
                        labelColor =
                            props[AssistChipSpec.contentColor]?.toCompose() ?: base.labelColor,
                    )
                },
            elevation =
                props[AssistChipSpec.elevation]?.let {
                    AssistChipDefaults.assistChipElevation(elevation = it.dp)
                } ?: AssistChipDefaults.assistChipElevation(),
            border =
                borderOf(
                    props[AssistChipSpec.borderWidth],
                    props[AssistChipSpec.borderColor],
                    AssistChipDefaults.assistChipBorder(
                        enabled = props[AssistChipSpec.enabled] ?: true,
                    ),
                ),
            leadingIcon =
                if (node.slots[AssistChipSpec.leadingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, AssistChipSpec.leadingIcon.name) }
                },
            trailingIcon =
                if (node.slots[AssistChipSpec.trailingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, AssistChipSpec.trailingIcon.name) }
                },
        )
    }
}
