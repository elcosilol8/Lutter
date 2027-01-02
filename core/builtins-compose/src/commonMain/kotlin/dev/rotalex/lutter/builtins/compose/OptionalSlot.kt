package dev.rotalex.lutter.builtins.compose

import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The slot's lambda, or null when the document left it empty.
 *
 * Material spells optional parts as nullable lambdas and sizes and pads by which lambdas
 * it was handed, so an absent part stays absent rather than becoming an empty lambda —
 * the rule [AlertDialogRenderer]'s own helper spells for its dialog.
 */
internal fun optionalSlotOrNull(
    node: ResolvedNode,
    scope: RenderScope,
    name: SlotName,
): (@Composable () -> Unit)? =
    if (node.slots[name].isNullOrEmpty()) {
        null
    } else {
        { scope.RenderSlot(node, name) }
    }
