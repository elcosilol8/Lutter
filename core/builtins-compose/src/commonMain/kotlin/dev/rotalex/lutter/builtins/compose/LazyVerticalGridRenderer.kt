package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.LazyVerticalGridSpec
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * Compose's virtualizing grid, with the document's list as the iteration source.
 *
 * The column count the document chose becomes `GridCells.Fixed`, clamped to at least one
 * column, because `Fixed` refuses a count below one and a document mid-edit should draw a
 * grid rather than crash the preview. The one spacing gap is read on both axes, the spec's
 * shorthand spelled out; absent, each axis keeps Compose's own arrangement. The slot is
 * the iteration frame's children, drawn `items(elements)` in the grid scope and bound one
 * element at a time, the same frame the lazy column renderer opens on its axis.
 *
 * No scope handle: a lazy slot provides none, so the cells render exactly as a column's
 * children do and `layout.weight` inside one is a missing-scope modifier that the analysis
 * has already refused as non-applicable.
 */
internal object LazyVerticalGridRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val spacing = props[LazyVerticalGridSpec.spacing]
        LazyVerticalGrid(
            columns = GridCells.Fixed((props[LazyVerticalGridSpec.columns] ?: 2).coerceAtLeast(1)),
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[LazyVerticalGridSpec.paddingStart],
                    props[LazyVerticalGridSpec.paddingTop],
                    props[LazyVerticalGridSpec.paddingEnd],
                    props[LazyVerticalGridSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            reverseLayout = props[LazyVerticalGridSpec.reverseLayout] ?: false,
            userScrollEnabled = props[LazyVerticalGridSpec.userScrollEnabled] ?: true,
            verticalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Top,
            horizontalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Start,
        ) {
            gridItemScope(node, scope)
        }
    }
}

/**
 * The list drives the frame loop: one element, one binding, the slot's children.
 *
 * The elements arrive as strings ([LazyVerticalGridSpec.items] carries a `List<String>`),
 * so the bound value re-wraps the text as `Value.Str`, the exact value the analysis checked
 * the list for and the read the item variable answers inside the frame.
 */
private fun LazyGridScope.gridItemScope(
    node: ResolvedNode,
    scope: RenderScope,
) {
    val elements: List<String> = scope.props(node)[LazyVerticalGridSpec.items] ?: emptyList()
    items(elements) { element ->
        scope.withItem(LazyVerticalGridSpec.iteration.itemName, Value.Str(element)) {
            RenderSlot(node, LazyVerticalGridSpec.children.name)
        }
    }
}
