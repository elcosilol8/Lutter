package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.InputChipSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The input chip renderer: the document's selection drawn, the press dispatched bare.
 *
 * Material hands the press no argument, so the dispatch is [ButtonRenderer]'s shape exactly:
 * event key, no args. An empty optional slot passes nothing at all rather than an empty
 * lambda, because Material reserves that slot's padding for any lambda it is handed, empty
 * or not — an entry with no avatar keeps the padding of an entry with no avatar. No slot
 * opens a handle: `label`, the icons and the avatar are receiverless lambdas, so there is
 * no scope to read.
 */
internal object InputChipRenderer : ComponentRenderer {
    /** The key [InputChipSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = InputChipSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        InputChip(
            selected = props[InputChipSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            label = { scope.RenderSlot(node, InputChipSpec.label.name) },
            modifier = scope.modifierFor(node),
            enabled = props[InputChipSpec.enabled] ?: true,
            shape = shapeOf(props[InputChipSpec.shape], props[InputChipSpec.cornerRadius], InputChipDefaults.shape),
            colors =
                InputChipDefaults.inputChipColors().let { base ->
                    base.copy(
                        containerColor =
                            props[InputChipSpec.containerColor]?.toCompose() ?: base.containerColor,
                        labelColor =
                            props[InputChipSpec.contentColor]?.toCompose() ?: base.labelColor,
                    )
                },
            border =
                borderOf(
                    props[InputChipSpec.borderWidth],
                    props[InputChipSpec.borderColor],
                    InputChipDefaults.inputChipBorder(
                        enabled = props[InputChipSpec.enabled] ?: true,
                        selected = props[InputChipSpec.selected] ?: false,
                    ),
                ),
            leadingIcon =
                if (node.slots[InputChipSpec.leadingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, InputChipSpec.leadingIcon.name) }
                },
            avatar =
                if (node.slots[InputChipSpec.avatar.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, InputChipSpec.avatar.name) }
                },
            trailingIcon =
                if (node.slots[InputChipSpec.trailingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, InputChipSpec.trailingIcon.name) }
                },
        )
    }
}
