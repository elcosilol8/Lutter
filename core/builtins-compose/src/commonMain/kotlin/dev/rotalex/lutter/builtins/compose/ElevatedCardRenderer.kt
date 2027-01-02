package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ElevatedCardSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The elevated card renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [ElevatedCardSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object ElevatedCardRenderer : ComponentRenderer {
    private val ON_CLICK: EventKey = ElevatedCardSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        ElevatedCard(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = scope.props(node)[ElevatedCardSpec.enabled] ?: true,
            shape =
                shapeOf(
                    scope.props(node)[ElevatedCardSpec.shape],
                    scope.props(node)[ElevatedCardSpec.cornerRadius],
                    CardDefaults.elevatedShape,
                ),
            colors =
                CardDefaults.elevatedCardColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[ElevatedCardSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            scope.props(node)[ElevatedCardSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                scope.props(node)[ElevatedCardSpec.elevation]?.let {
                    CardDefaults.elevatedCardElevation(defaultElevation = it.dp)
                } ?: CardDefaults.elevatedCardElevation(),
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, ElevatedCardSpec.content.name) }
        }
    }
}
