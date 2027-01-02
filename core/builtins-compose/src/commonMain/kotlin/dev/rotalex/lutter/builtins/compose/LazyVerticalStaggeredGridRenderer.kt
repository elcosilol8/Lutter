package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.LazyVerticalStaggeredGridSpec
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.schema.component.PropertySpec

/**
 * The lazy vertical staggered grid renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [LazyVerticalStaggeredGridSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object LazyVerticalStaggeredGridRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val spacing = props[LazyVerticalStaggeredGridSpec.spacing]
        LazyVerticalStaggeredGrid(
            columns =
                StaggeredGridCells.Fixed(
                    (props[LazyVerticalStaggeredGridSpec.columns] ?: 2).coerceAtLeast(1),
                ),
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[LazyVerticalStaggeredGridSpec.paddingStart],
                    props[LazyVerticalStaggeredGridSpec.paddingTop],
                    props[LazyVerticalStaggeredGridSpec.paddingEnd],
                    props[LazyVerticalStaggeredGridSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            reverseLayout = props[LazyVerticalStaggeredGridSpec.reverseLayout] ?: false,
            userScrollEnabled = props[LazyVerticalStaggeredGridSpec.userScrollEnabled] ?: true,
            verticalItemSpacing = spacing?.dp ?: 0.dp,
            horizontalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Start,
        ) {
            staggeredItemScope(
                node,
                scope,
                LazyVerticalStaggeredGridSpec.items,
                LazyVerticalStaggeredGridSpec.children.name,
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
        scope.withItem(LazyVerticalStaggeredGridSpec.iteration.itemName, Value.Str(element)) {
            RenderSlot(node, children)
        }
    }
}
