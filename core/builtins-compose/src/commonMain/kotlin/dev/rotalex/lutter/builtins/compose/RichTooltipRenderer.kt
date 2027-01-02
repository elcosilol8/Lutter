package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RichTooltip
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.RichTooltipSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The rich tooltip renderer: title, text and action on Material's tooltip surface.
 *
 * An empty title or action passes no lambda at all, because Material pads by which parts
 * it was handed; the text always renders, empty or not, because its lambda is not
 * nullable.
 */
internal object RichTooltipRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        RichTooltip(
            title = optionalSlotOrNull(node, scope, RichTooltipSpec.title.name),
            text = { scope.RenderSlot(node, RichTooltipSpec.text.name) },
            modifier = scope.modifierFor(node),
            action = optionalSlotOrNull(node, scope, RichTooltipSpec.action.name),
        )
    }
}
