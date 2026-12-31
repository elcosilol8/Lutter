package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.TabRow
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TabRowSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The tab row renderer: Material's strip of tabs with the indicator under the selected one.
 *
 * The index is read from the document and handed to Material as written, because the
 * indicator's position is the row's fact: a press on a tab moves the document's state and
 * this read follows it. The tabs lambda is receiverless in Compose, so no handle opens for
 * the slot — a tab is not a row child and there is no scope for a gated modifier inside the
 * strip to answer to. Colour, indicator and divider stay Material's defaults through
 * `MaterialTheme`, because the spec declares no property that could override them.
 * `TabRow` is deprecated in current Material 3 in favour of `PrimaryTabRow`, which carries
 * the same parameters; the spec binds the name the document vocabulary chose, so the
 * deprecation is suppressed here rather than letting the renderer drift from the spec.
 */
internal object TabRowRenderer : ComponentRenderer {
    @Suppress("DEPRECATION")
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        TabRow(
            selectedTabIndex = props[TabRowSpec.selectedTabIndex] ?: 0,
            modifier = scope.modifierFor(node),
        ) {
            scope.RenderSlot(node, TabRowSpec.content.name)
        }
    }
}
