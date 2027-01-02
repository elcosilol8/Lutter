package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DividerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The divider renderer: the modifier chain plus Material 3's default styling.
 *
 * Thickness and colour fall back to Material's divider defaults where the document wrote
 * nothing, which is the same call the generated code spells by omission.
 */
internal object DividerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        HorizontalDivider(
            modifier = scope.modifierFor(node),
            thickness = props[DividerSpec.thickness]?.dp ?: DividerDefaults.Thickness,
            color = props[DividerSpec.color]?.toCompose() ?: DividerDefaults.color,
        )
    }
}
