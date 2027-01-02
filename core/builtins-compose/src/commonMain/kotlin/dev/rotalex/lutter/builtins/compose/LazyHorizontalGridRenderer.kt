package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.LazyHorizontalGridSpec
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.schema.component.PropertySpec

/**
 * The lazy horizontal grid renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [LazyHorizontalGridSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object LazyHorizontalGridRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val spacing = props[LazyHorizontalGridSpec.spacing]
        LazyHorizontalGrid(
            rows = GridCells.Fixed((props[LazyHorizontalGridSpec.rows] ?: 2).coerceAtLeast(1)),
            modifier = scope.modifierFor(node),
            contentPadding =
                paddingOf(
                    props[LazyHorizontalGridSpec.paddingStart],
                    props[LazyHorizontalGridSpec.paddingTop],
                    props[LazyHorizontalGridSpec.paddingEnd],
                    props[LazyHorizontalGridSpec.paddingBottom],
                ) ?: androidx.compose.foundation.layout
                    .PaddingValues(0.dp),
            reverseLayout = props[LazyHorizontalGridSpec.reverseLayout] ?: false,
            userScrollEnabled = props[LazyHorizontalGridSpec.userScrollEnabled] ?: true,
            verticalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Top,
            horizontalArrangement =
                if (spacing != null) Arrangement.spacedBy(spacing.dp) else Arrangement.Start,
        ) {
            gridItemScope(node, scope, LazyHorizontalGridSpec.items, LazyHorizontalGridSpec.children.name)
        }
    }
}

/** The list drives the frame loop: one element, one binding, the slot's children. */
private fun LazyGridScope.gridItemScope(
    node: ResolvedNode,
    scope: RenderScope,
    items: PropertySpec<List<String>>,
    children: SlotName,
) {
    val elements: List<String> = scope.props(node)[items] ?: emptyList()
    items(elements) { element ->
        scope.withItem(LazyHorizontalGridSpec.iteration.itemName, Value.Str(element)) {
            RenderSlot(node, children)
        }
    }
}
