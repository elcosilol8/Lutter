package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ListItemSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The list item renderer: the headline drawn, the optional lines and ends around it.
 *
 * Material's `ListItem` takes no press, so the renderer dispatches nothing; a document makes
 * the row tappable through the clickable modifier, which the modifier fold already carries.
 * An empty optional slot passes nothing at all rather than an empty lambda, because Material
 * lays the row out around any lambda it is handed, empty or not — a headline-only row keeps
 * a headline-only row's height. No slot opens a handle: every content lambda is
 * receiverless, so there is no scope to read.
 */
internal object ListItemRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        ListItem(
            headlineContent = { scope.RenderSlot(node, ListItemSpec.headlineContent.name) },
            colors =
                ListItemDefaults.colors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[ListItemSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            scope.props(node)[ListItemSpec.headlineColor]?.toCompose() ?: base.contentColor,
                        supportingContentColor =
                            scope.props(node)[ListItemSpec.supportingColor]?.toCompose() ?: base.supportingContentColor,
                    )
                },
            tonalElevation = scope.props(node)[ListItemSpec.tonalElevation]?.dp ?: 0.dp,
            shadowElevation = scope.props(node)[ListItemSpec.shadowElevation]?.dp ?: 0.dp,
            modifier = scope.modifierFor(node),
            overlineContent =
                if (node.slots[ListItemSpec.overlineContent.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, ListItemSpec.overlineContent.name) }
                },
            supportingContent =
                if (node.slots[ListItemSpec.supportingContent.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, ListItemSpec.supportingContent.name) }
                },
            leadingContent =
                if (node.slots[ListItemSpec.leadingContent.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, ListItemSpec.leadingContent.name) }
                },
            trailingContent =
                if (node.slots[ListItemSpec.trailingContent.name].isNullOrEmpty()) {
                    null
                } else {
                    { scope.RenderSlot(node, ListItemSpec.trailingContent.name) }
                },
        )
    }
}
