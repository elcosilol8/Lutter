package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DropdownMenuItemSpec
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The dropdown menu item renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [DropdownMenuItemSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object DropdownMenuItemRenderer : ComponentRenderer {
    /** The key [DropdownMenuItemSpec] binds; read from the spec rather than repeated here. */
    private val ON_CLICK: EventKey = DropdownMenuItemSpec.onClick.key

    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        DropdownMenuItem(
            text = { scope.RenderSlot(node, DropdownMenuItemSpec.text.name) },
            onClick = { scope.Dispatch(node, ON_CLICK) },
            modifier = scope.modifierFor(node),
            leadingIcon = optionalSlot(node, scope, DropdownMenuItemSpec.leadingIcon.name),
            trailingIcon = optionalSlot(node, scope, DropdownMenuItemSpec.trailingIcon.name),
            enabled = props[DropdownMenuItemSpec.enabled] ?: true,
            shape =
                shapeOf(
                    props[DropdownMenuItemSpec.shape],
                    props[DropdownMenuItemSpec.cornerRadius],
                    androidx.compose.material3.MaterialTheme.shapes.extraSmall,
                ),
            colors =
                MenuDefaults.itemColors().let { base ->
                    base.copy(
                        textColor =
                            props[DropdownMenuItemSpec.textColor]?.toCompose() ?: base.textColor,
                        leadingIconColor =
                            props[DropdownMenuItemSpec.leadingIconColor]?.toCompose() ?: base.leadingIconColor,
                    )
                },
            contentPadding =
                paddingOf(
                    props[DropdownMenuItemSpec.paddingStart],
                    props[DropdownMenuItemSpec.paddingTop],
                    props[DropdownMenuItemSpec.paddingEnd],
                    props[DropdownMenuItemSpec.paddingBottom],
                ) ?: MenuDefaults.DropdownMenuItemContentPadding,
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
