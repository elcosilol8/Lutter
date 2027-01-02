package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TabSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The tab renderer: the document's selection drawn, the press dispatched with no argument,
 * and two bare slots.
 *
 * Material's tab press hands its handler nothing — which tab is selected is the document's
 * decision — so the dispatch is [NavigationItemRenderer]'s shape exactly: event key, no
 * args, and moving the row's index is the handler's job. An empty slot passes no lambda at
 * all rather than an empty one, because Material sizes the tab by which lambdas it was
 * handed: words and icon stacked stand taller than either alone. Neither slot opens a
 * handle: `text` and `icon` are receiverless lambdas, so there is no scope to read.
 * Unwritten content colours keep [LocalContentColor], Material's own default for both
 * states, so the row decides: a primary row tints both tabs with its content colour and
 * a secondary row tints both with its own, exactly as generated code omitting the
 * parameters draws.
 */
internal object TabRenderer : ComponentRenderer {
    /** The key [TabSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = TabSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        Tab(
            selected = props[TabSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = props[TabSpec.enabled] ?: true,
            selectedContentColor =
                props[TabSpec.selectedContentColor]?.toCompose()
                    ?: LocalContentColor.current,
            unselectedContentColor =
                props[TabSpec.unselectedContentColor]?.toCompose()
                    ?: LocalContentColor.current,
            text =
                if (node.slots[TabSpec.text.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, TabSpec.text.name) }
                },
            icon =
                if (node.slots[TabSpec.icon.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, TabSpec.icon.name) }
                },
        )
    }
}
