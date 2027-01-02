package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.PlainTooltipSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/** The plain tooltip renderer: the label body on Material's tooltip surface. */
internal object PlainTooltipRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        PlainTooltip(modifier = scope.modifierFor(node)) {
            scope.RenderSlot(node, PlainTooltipSpec.content.name)
        }
    }
}
