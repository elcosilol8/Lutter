package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.LazyHorizontalStaggeredGridSpec
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.schema.component.PropertySpec

/**
 * The lazy horizontal staggered grid renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [LazyHorizontalStaggeredGridSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object LazyHorizontalStaggeredGridRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val spacing = props[LazyHorizontalStaggeredGridSpec.spacing]
        LazyHorizontalStaggeredGrid(
            rows =
                StaggeredGridCells.Fixed(
                    (props[LazyHorizontalStaggeredGridSpec.rows] ?: 2).coerceAtLeast(1),
                ),
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[LazyHorizontalStaggeredGridSpec.paddingStart],
                    props[LazyHorizontalStaggeredGridSpec.paddingTop],
                    props[LazyHorizontalStaggeredGridSpec.paddingEnd],
                    props[LazyHorizontalStaggeredGridSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            reverseLayout = props[LazyHorizontalStaggeredGridSpec.reverseLayout] ?: false,
            userScrollEnabled = props[LazyHorizontalStaggeredGridSpec.userScrollEnabled] ?: true,
            horizontalItemSpacing = spacing?.dp ?: 0.dp,
            verticalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Top,
        ) {
            staggeredItemScope(
                node,
                scope,
                LazyHorizontalStaggeredGridSpec.items,
                LazyHorizontalStaggeredGridSpec.children.name,
            )
        }
    }
}

/** The list drives the frame loop: one element, one binding, the slot's children. */
private fun LazyStaggeredGridScope.staggeredItemScope(
    node: ResolvedNode,
    scope: RenderScope,
    items: PropertySpec<List<String>>,
    children: SlotName,
) {
    val elements: List<String> = scope.props(node)[items] ?: emptyList()
    items(elements) { element ->
        scope.withItem(LazyHorizontalStaggeredGridSpec.iteration.itemName, Value.Str(element)) {
            RenderSlot(node, children)
        }
    }
}
