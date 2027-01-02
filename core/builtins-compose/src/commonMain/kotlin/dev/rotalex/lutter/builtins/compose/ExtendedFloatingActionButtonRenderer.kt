package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ExtendedFloatingActionButtonSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The extended floating action button renderer: words and icon beside one declared press.
 *
 * This calls Material's text-and-icon overload, the one the spec binds, so the two slots
 * land in the named `text` and `icon` arguments the generated call also spells, and neither
 * opens a scope because neither lambda carries a receiver. The expanded state is read from
 * the document and falls back to true, Compose's own default, so an untouched button shows
 * its words and one the document collapsed shows only its icon. Shape, colours and
 * elevation stay Material's defaults through `MaterialTheme`, because the spec declares no
 * property that could override them, and `ExtendedFloatingActionButton` is a stable
 * Material 3 API so there is no opt-in to spell.
 */
internal object ExtendedFloatingActionButtonRenderer : ComponentRenderer {
    /** The key [ExtendedFloatingActionButtonSpec] binds; read from the spec, not repeated. */
    private val ON_CLICK: EventKey = ExtendedFloatingActionButtonSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        ExtendedFloatingActionButton(
            text = { scope.RenderSlot(node, ExtendedFloatingActionButtonSpec.text.name) },
            icon = { scope.RenderSlot(node, ExtendedFloatingActionButtonSpec.icon.name) },
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[ExtendedFloatingActionButtonSpec.shape],
                    props[ExtendedFloatingActionButtonSpec.cornerRadius],
                    FloatingActionButtonDefaults.extendedFabShape,
                ),
            containerColor =
                props[ExtendedFloatingActionButtonSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
            contentColor =
                props[ExtendedFloatingActionButtonSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
            elevation =
                props[ExtendedFloatingActionButtonSpec.elevation]?.let {
                    FloatingActionButtonDefaults.elevation(defaultElevation = it.dp)
                } ?: FloatingActionButtonDefaults.elevation(),
            expanded = props[ExtendedFloatingActionButtonSpec.expanded] ?: true,
        )
    }
}
