package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TimePickerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The time picker renderer: Material's dial seeded from the document.
 *
 * The seed is the same three values the generator spells into `rememberTimePickerState`,
 * so both backends open on the document's hour; the picked time itself stays in the state
 * until a document spelling for it exists.
 */
internal object TimePickerRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        TimePicker(
            state =
                rememberTimePickerState(
                    initialHour = props[TimePickerSpec.initialHour] ?: 12,
                    initialMinute = props[TimePickerSpec.initialMinute] ?: 0,
                    is24Hour = props[TimePickerSpec.is24Hour] ?: true,
                ),
            modifier = scope.modifierFor(node),
        )
    }
}
