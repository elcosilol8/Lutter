package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DisableSelectionSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The disable-selection renderer: the body drawn outside selection.
 *
 * No modifier is applied because Compose's `DisableSelection` takes none, the same shape
 * [DialogRenderer] carries; the spec refuses modifiers so neither backend invents one.
 */
internal object DisableSelectionRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        DisableSelection {
            scope.RenderSlot(node, DisableSelectionSpec.content.name)
        }
    }
}
