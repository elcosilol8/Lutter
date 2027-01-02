package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.ClickableSurfaceSpec
import dev.rotalex.lutter.builtins.SelectableSurfaceSpec
import dev.rotalex.lutter.builtins.ToggleableSurfaceSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/** The clickable surface renderer: the plain surface plus a press. */
internal object ClickableSurfaceRenderer : ComponentRenderer {
    private val ON_CLICK: EventKey = ClickableSurfaceSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val color =
            props[ClickableSurfaceSpec.color]?.toCompose() ?: MaterialTheme.colorScheme.surface
        Surface(
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = props[ClickableSurfaceSpec.enabled] ?: true,
            shape = shapeOf(props[ClickableSurfaceSpec.shape], props[ClickableSurfaceSpec.cornerRadius]),
            color = color,
            contentColor =
                props[ClickableSurfaceSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.contentColorFor(color),
            tonalElevation = props[ClickableSurfaceSpec.tonalElevation]?.dp ?: 0.dp,
            shadowElevation = props[ClickableSurfaceSpec.shadowElevation]?.dp ?: 0.dp,
            border =
                borderOf(
                    props[ClickableSurfaceSpec.borderWidth],
                    props[ClickableSurfaceSpec.borderColor],
                ),
        ) {
            scope.RenderSlot(node, ClickableSurfaceSpec.content.name)
        }
    }
}

/** The selectable surface renderer: the chosen surface among its siblings. */
internal object SelectableSurfaceRenderer : ComponentRenderer {
    private val ON_CLICK: EventKey = SelectableSurfaceSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val color =
            props[SelectableSurfaceSpec.color]?.toCompose() ?: MaterialTheme.colorScheme.surface
        Surface(
            selected = props[SelectableSurfaceSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            enabled = props[SelectableSurfaceSpec.enabled] ?: true,
            shape =
                shapeOf(
                    props[SelectableSurfaceSpec.shape],
                    props[SelectableSurfaceSpec.cornerRadius],
                ),
            color = color,
            contentColor =
                props[SelectableSurfaceSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.contentColorFor(color),
            tonalElevation = props[SelectableSurfaceSpec.tonalElevation]?.dp ?: 0.dp,
            shadowElevation = props[SelectableSurfaceSpec.shadowElevation]?.dp ?: 0.dp,
            border =
                borderOf(
                    props[SelectableSurfaceSpec.borderWidth],
                    props[SelectableSurfaceSpec.borderColor],
                ),
        ) {
            scope.RenderSlot(node, SelectableSurfaceSpec.content.name)
        }
    }
}

/** The toggleable surface renderer: a surface that is on or off. */
internal object ToggleableSurfaceRenderer : ComponentRenderer {
    private val ON_CHECKED: EventKey = ToggleableSurfaceSpec.onCheckedChange.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        val color =
            props[ToggleableSurfaceSpec.color]?.toCompose() ?: MaterialTheme.colorScheme.surface
        Surface(
            checked = props[ToggleableSurfaceSpec.checked] ?: false,
            onCheckedChange = { checked ->
                scope.Dispatch(node, ON_CHECKED, mapOf("checked" to Value.Bool(checked)))
            },
            modifier = scope.modifierFor(node),
            enabled = props[ToggleableSurfaceSpec.enabled] ?: true,
            shape =
                shapeOf(
                    props[ToggleableSurfaceSpec.shape],
                    props[ToggleableSurfaceSpec.cornerRadius],
                ),
            color = color,
            contentColor =
                props[ToggleableSurfaceSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.contentColorFor(color),
            tonalElevation = props[ToggleableSurfaceSpec.tonalElevation]?.dp ?: 0.dp,
            shadowElevation = props[ToggleableSurfaceSpec.shadowElevation]?.dp ?: 0.dp,
            border =
                borderOf(
                    props[ToggleableSurfaceSpec.borderWidth],
                    props[ToggleableSurfaceSpec.borderColor],
                ),
        ) {
            scope.RenderSlot(node, ToggleableSurfaceSpec.content.name)
        }
    }
}
