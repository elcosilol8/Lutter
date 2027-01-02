package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TriStateCheckboxSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The tri-state checkbox renderer: the document's state drawn, the press dispatched.
 *
 * The entry name resolves through [ToggleableStateMaps], the closed map the coverage gate
 * reads; an unknown entry draws off, the same fall-through the other enum maps spell. The
 * press carries no argument because Material's `onClick` hands back none.
 */
internal object TriStateCheckboxRenderer : ComponentRenderer {
    /** The key [TriStateCheckboxSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = TriStateCheckboxSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        TriStateCheckbox(
            state = ToggleableStateMaps.of(props[TriStateCheckboxSpec.state]),
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            colors =
                CheckboxDefaults.colors().let { base ->
                    base.copy(
                        checkedBoxColor =
                            props[TriStateCheckboxSpec.checkedColor]?.toCompose() ?: base.checkedBoxColor,
                        uncheckedBoxColor =
                            props[TriStateCheckboxSpec.uncheckedColor]?.toCompose() ?: base.uncheckedBoxColor,
                        checkedCheckmarkColor =
                            props[TriStateCheckboxSpec.checkmarkColor]?.toCompose() ?: base.checkedCheckmarkColor,
                    )
                },
            enabled = props[TriStateCheckboxSpec.enabled] ?: true,
        )
    }
}
