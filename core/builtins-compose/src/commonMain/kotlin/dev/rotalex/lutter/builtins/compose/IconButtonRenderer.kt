package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.IconButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The icon button renderer: a press that runs whatever handler the document wrote.
 *
 * The enabled state is read from the document and falls back to true, Compose's own
 * default, so an untouched button answers taps and one the document turned off greys out
 * and stops dispatching — the same call the generated code spells. The content is a bare
 * lambda, so no scope opens around it. Colours stay Material's defaults through
 * `MaterialTheme`, because the spec declares no property that could override them, and
 * `IconButton` is a stable Material 3 API so there is no opt-in to spell.
 */
internal object IconButtonRenderer : ComponentRenderer {
    /** The key [IconButtonSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = IconButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        IconButton(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[IconButtonSpec.shape],
                    props[IconButtonSpec.cornerRadius],
                    IconButtonDefaults.standardShape,
                ),
            colors =
                IconButtonDefaults.iconButtonColors().let { base ->
                    base.copy(
                        containerColor =
                            props[IconButtonSpec.containerColor]?.toCompose() ?: base.containerColor,
                        contentColor =
                            props[IconButtonSpec.contentColor]?.toCompose() ?: base.contentColor,
                    )
                },
            enabled = props[IconButtonSpec.enabled] ?: true,
        ) {
            scope.RenderSlot(node, IconButtonSpec.content.name)
        }
    }
}
