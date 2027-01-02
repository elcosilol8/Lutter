package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.PrimaryTabRow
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
 * The document type keeps its historical name, while both backends call
 * `PrimaryTabRow`, the non-deprecated Material 3 successor with the same parameters.
 */
internal object TabRowRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        PrimaryTabRow(
            selectedTabIndex = props[TabRowSpec.selectedTabIndex] ?: 0,
            modifier = scope.modifierFor(node),
        ) {
            scope.RenderSlot(node, TabRowSpec.content.name)
        }
    }
}
