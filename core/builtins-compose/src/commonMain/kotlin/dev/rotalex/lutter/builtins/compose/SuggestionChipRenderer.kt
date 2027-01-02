package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SuggestionChipSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The suggestion chip renderer: the label drawn, the press dispatched with no argument.
 *
 * Material spells this chip's one optional icon `icon`, and the renderer reads the slot the
 * spec declared under that same name. An empty icon slot passes no icon at all rather than
 * an empty lambda, because Material reserves the icon's padding for any lambda it is handed,
 * empty or not. Neither slot opens a handle: `label` and `icon` are receiverless lambdas, so
 * there is no scope to read.
 */
internal object SuggestionChipRenderer : ComponentRenderer {
    /** The key [SuggestionChipSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = SuggestionChipSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        SuggestionChip(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            label = { scope.RenderSlot(node, SuggestionChipSpec.label.name) },
            modifier = scope.modifierFor(node),
            enabled = props[SuggestionChipSpec.enabled] ?: true,
            shape =
                shapeOf(
                    props[SuggestionChipSpec.shape],
                    props[SuggestionChipSpec.cornerRadius],
                    SuggestionChipDefaults.shape,
                ),
            colors =
                SuggestionChipDefaults.suggestionChipColors().let { base ->
                    base.copy(
                        containerColor =
                            props[SuggestionChipSpec.containerColor]?.toCompose() ?: base.containerColor,
                        labelColor =
                            props[SuggestionChipSpec.contentColor]?.toCompose() ?: base.labelColor,
                    )
                },
            elevation =
                props[SuggestionChipSpec.elevation]?.let {
                    SuggestionChipDefaults.suggestionChipElevation(elevation = it.dp)
                } ?: SuggestionChipDefaults.suggestionChipElevation(),
            border =
                borderOf(
                    props[SuggestionChipSpec.borderWidth],
                    props[SuggestionChipSpec.borderColor],
                    SuggestionChipDefaults.suggestionChipBorder(
                        enabled = props[SuggestionChipSpec.enabled] ?: true,
                    ),
                ),
            icon =
                if (node.slots[SuggestionChipSpec.icon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, SuggestionChipSpec.icon.name) }
                },
        )
    }
}
