package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.SegmentedButtonRowSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle

/**
 * The segmented button row renderer: Material's single-choice row of joined segments.
 *
 * The segments read through `withScope`, because the row's content lambda is a `RowScope`
 * and `SegmentedButton` is a `RowScope` extension: the handle is what a segment renderer
 * calls `with` against, and what a segment's weight applies through, both at render time
 * and in generated code — the same shape [NavigationBarRenderer] opens for its bar. Which
 * segment is on stays each segment's own `selected`, because the row declares no property
 * that could override it.
 */
internal object SegmentedButtonRowRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        SingleChoiceSegmentedButtonRow(modifier = scope.modifierFor(node)) {
            scope.withScope(ScopeHandle.SegmentedRow(this)) {
                RenderSlot(node, SegmentedButtonRowSpec.content.name)
            }
        }
    }
}
