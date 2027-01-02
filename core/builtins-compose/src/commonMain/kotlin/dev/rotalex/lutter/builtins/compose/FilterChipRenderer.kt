package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.FilterChipSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The filter chip renderer: the document's selection drawn, the press dispatched bare.
 *
 * Material hands the press no argument, so the dispatch is [ButtonRenderer]'s shape exactly:
 * event key, no args, and flipping the bound state is the handler's job. An empty icon slot
 * passes no icon at all rather than an empty lambda, because Material reserves the icon's
 * padding for any lambda it is handed, empty or not. Neither slot opens a handle: `label`
 * and the icons are receiverless lambdas, so there is no scope to read.
 */
internal object FilterChipRenderer : ComponentRenderer {
    /** The key [FilterChipSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = FilterChipSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        FilterChip(
            selected = props[FilterChipSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            label = { scope.RenderSlot(node, FilterChipSpec.label.name) },
            modifier = scope.modifierFor(node),
            enabled = props[FilterChipSpec.enabled] ?: true,
            shape = shapeOf(props[FilterChipSpec.shape], props[FilterChipSpec.cornerRadius], FilterChipDefaults.shape),
            colors =
                FilterChipDefaults.filterChipColors().let { base ->
                    base.copy(
                        containerColor =
                            props[FilterChipSpec.containerColor]?.toCompose() ?: base.containerColor,
                        labelColor =
                            props[FilterChipSpec.contentColor]?.toCompose() ?: base.labelColor,
                    )
                },
            elevation =
                props[FilterChipSpec.elevation]?.let {
                    FilterChipDefaults.filterChipElevation(elevation = it.dp)
                } ?: FilterChipDefaults.filterChipElevation(),
            border =
                borderOf(
                    props[FilterChipSpec.borderWidth],
                    props[FilterChipSpec.borderColor],
                    FilterChipDefaults.filterChipBorder(
                        enabled = props[FilterChipSpec.enabled] ?: true,
                        selected = props[FilterChipSpec.selected] ?: false,
                    ),
                ),
            leadingIcon =
                if (node.slots[FilterChipSpec.leadingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, FilterChipSpec.leadingIcon.name) }
                },
            trailingIcon =
                if (node.slots[FilterChipSpec.trailingIcon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, FilterChipSpec.trailingIcon.name) }
                },
        )
    }
}
