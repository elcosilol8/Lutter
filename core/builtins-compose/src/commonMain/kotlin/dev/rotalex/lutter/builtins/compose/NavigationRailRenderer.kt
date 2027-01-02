package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.NavigationRail
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.NavigationRailSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The navigation rail renderer: Material's side rail, a columned header and a column of items.
 *
 * Both slots read through a `ColumnScope` and the renderer spells each: the items read through
 * `withScope`, because `NavigationRail`'s content lambda is a `ColumnScope` and the align
 * projections inside it answer to the column's axis, both at render time and in generated code
 * — the same shape [CardRenderer] opens for `Card`'s body — and the header lambda is a
 * `ColumnScope` lambda too (`header: @Composable (ColumnScope. -> Unit)?`), so a brand inside
 * it is drawn on the rail's axis the same way, opening the same handle. Colour and indicator
 * stay Material's defaults through `MaterialTheme`, because the spec declares no property that
 * could override them, and `NavigationRail` is a stable M3 API so there is no opt-in to spell.
 */
internal object NavigationRailRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        NavigationRail(
            modifier = scope.modifierFor(node),
            containerColor =
                scope.props(node)[NavigationRailSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor =
                scope.props(node)[NavigationRailSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            header = {
                scope.withScope(ScopeHandle.Column(this)) {
                    RenderSlot(node, NavigationRailSpec.header.name)
                }
            },
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, NavigationRailSpec.content.name) }
        }
    }
}
