package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DatePickerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The date picker renderer: Material's calendar over a state it keeps itself.
 *
 * The state is built here and spelled by the generator's emission case, the same
 * `rememberDatePickerState()` in both backends, so the selection lives inside the picker
 * until a document spelling for it exists. An empty title or headline passes no lambda,
 * because Material lays out by which parts it was handed.
 */
internal object DatePickerRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        DatePicker(
            state = rememberDatePickerState(),
            modifier = scope.modifierFor(node),
            title = optionalSlotOrNull(node, scope, DatePickerSpec.title.name),
            headline = optionalSlotOrNull(node, scope, DatePickerSpec.headline.name),
            showModeToggle = props[DatePickerSpec.showModeToggle] ?: true,
        )
    }
}
