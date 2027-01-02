package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.CardSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The card renderer: a themed surface around the body.
 *
 * The body reads through `withScope`, because `Card`'s lambda is a `ColumnScope` and the align
 * projections inside it answer to the column's axis, both at render time and in generated code.
 */
internal object CardRenderer : ComponentRenderer {
    private val ON_CLICK: EventKey = CardSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        Card(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = scope.props(node)[CardSpec.enabled] ?: true,
            shape =
                shapeOf(
                    scope.props(node)[CardSpec.shape],
                    scope.props(node)[CardSpec.cornerRadius],
                    CardDefaults.shape,
                ),
            colors =
                CardDefaults.cardColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[CardSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            scope.props(node)[CardSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            elevation =
                scope.props(node)[CardSpec.elevation]?.let {
                    CardDefaults.cardElevation(defaultElevation = it.dp)
                } ?: CardDefaults.cardElevation(),
            border = borderOf(scope.props(node)[CardSpec.borderWidth], scope.props(node)[CardSpec.borderColor]),
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, CardSpec.content.name) }
        }
    }
}
