package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.NavigationDrawerItemSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The navigation drawer item renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [NavigationDrawerItemSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object NavigationDrawerItemRenderer : ComponentRenderer {
    /** The key [NavigationDrawerItemSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = NavigationDrawerItemSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        NavigationDrawerItem(
            label = { scope.RenderSlot(node, NavigationDrawerItemSpec.label.name) },
            selected = props[NavigationDrawerItemSpec.selected] ?: false,
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            shape =
                shapeOf(
                    props[NavigationDrawerItemSpec.shape],
                    props[NavigationDrawerItemSpec.cornerRadius],
                    androidx.compose.material3.MaterialTheme.shapes.extraLarge,
                ),
            colors =
                when {
                    props[NavigationDrawerItemSpec.containerColor] != null &&
                        props[NavigationDrawerItemSpec.contentColor] != null -> {
                        NavigationDrawerItemDefaults.colors(
                            selectedContainerColor =
                                props[NavigationDrawerItemSpec.containerColor]!!.toCompose(),
                            selectedTextColor =
                                props[NavigationDrawerItemSpec.contentColor]!!.toCompose(),
                        )
                    }

                    props[NavigationDrawerItemSpec.containerColor] != null -> {
                        NavigationDrawerItemDefaults.colors(
                            selectedContainerColor =
                                props[NavigationDrawerItemSpec.containerColor]!!.toCompose(),
                        )
                    }

                    props[NavigationDrawerItemSpec.contentColor] != null -> {
                        NavigationDrawerItemDefaults.colors(
                            selectedTextColor =
                                props[NavigationDrawerItemSpec.contentColor]!!.toCompose(),
                        )
                    }

                    else -> {
                        NavigationDrawerItemDefaults.colors()
                    }
                },
            icon = optionalSlot(node, scope, NavigationDrawerItemSpec.icon.name),
            badge = optionalSlot(node, scope, NavigationDrawerItemSpec.badge.name),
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
