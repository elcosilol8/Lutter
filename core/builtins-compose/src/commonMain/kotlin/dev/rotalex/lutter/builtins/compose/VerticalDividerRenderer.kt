package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.VerticalDividerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The vertical divider renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [VerticalDividerSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object VerticalDividerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        VerticalDivider(
            modifier = scope.modifierFor(node),
            thickness = props[VerticalDividerSpec.thickness]?.dp ?: DividerDefaults.Thickness,
            color = props[VerticalDividerSpec.color]?.toCompose() ?: DividerDefaults.color,
        )
    }
}
