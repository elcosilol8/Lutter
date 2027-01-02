package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.OutlinedCardSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The outlined card renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [OutlinedCardSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object OutlinedCardRenderer : ComponentRenderer {
    private val ON_CLICK: EventKey = OutlinedCardSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        OutlinedCard(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = scope.props(node)[OutlinedCardSpec.enabled] ?: true,
            shape =
                shapeOf(
                    scope.props(node)[OutlinedCardSpec.shape],
                    scope.props(node)[OutlinedCardSpec.cornerRadius],
                    CardDefaults.outlinedShape,
                ),
            colors =
                CardDefaults.outlinedCardColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[OutlinedCardSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            scope.props(node)[OutlinedCardSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                scope.props(node)[OutlinedCardSpec.elevation]?.let {
                    CardDefaults.outlinedCardElevation(defaultElevation = it.dp)
                } ?: CardDefaults.outlinedCardElevation(),
            border =
                borderOf(
                    scope.props(node)[OutlinedCardSpec.borderWidth],
                    scope.props(node)[OutlinedCardSpec.borderColor],
                ) ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, OutlinedCardSpec.content.name) }
        }
    }
}
