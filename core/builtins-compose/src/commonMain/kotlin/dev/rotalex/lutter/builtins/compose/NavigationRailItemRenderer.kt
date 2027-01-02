package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.NavigationRailItemSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The navigation rail item renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [NavigationRailItemSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object NavigationRailItemRenderer : ComponentRenderer {
    /** The key [NavigationRailItemSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = NavigationRailItemSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        NavigationRailItem(
            selected = props[NavigationRailItemSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            icon = { scope.RenderSlot(node, NavigationRailItemSpec.icon.name) },
            modifier = scope.modifierFor(node),
            enabled = props[NavigationRailItemSpec.enabled] ?: true,
            alwaysShowLabel = props[NavigationRailItemSpec.alwaysShowLabel] ?: true,
            colors =
                NavigationRailItemDefaults.colors().let { base ->
                    base.copy(
                        selectedIndicatorColor =
                            props[NavigationRailItemSpec.containerColor]?.toCompose() ?: base.selectedIndicatorColor,
                        selectedIconColor =
                            props[NavigationRailItemSpec.contentColor]?.toCompose() ?: base.selectedIconColor,
                    )
                },
            label = optionalSlot(node, scope, NavigationRailItemSpec.label.name),
        )
    }
}

/**
 * The slot's lambda, or null when the document left it empty.
 *
 * Passing an empty lambda instead would reserve the padding and size Material gives a present
 * part, so an absent part stays absent in both backends as far as the binding can spell it.
 */
private fun optionalSlot(
    node: ResolvedNode,
    scope: RenderScope,
    name: dev.rotalex.lutter.model.ids.SlotName,
): (@Composable () -> Unit)? =
    if (node.slots[name].isNullOrEmpty()) {
        null
    } else {
        { scope.RenderSlot(node, name) }
    }
