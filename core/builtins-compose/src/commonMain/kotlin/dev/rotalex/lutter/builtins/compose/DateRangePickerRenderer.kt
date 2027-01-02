package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DateRangePickerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The date range picker renderer: [DatePickerRenderer]'s two-date sibling.
 *
 * The state rule is the single picker's: `rememberDateRangePickerState()` here and in the
 * generated code, the range kept inside the picker, and an empty title or headline passing
 * no lambda at all.
 */
internal object DateRangePickerRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        DateRangePicker(
            state = rememberDateRangePickerState(),
            modifier = scope.modifierFor(node),
            title = optionalSlotOrNull(node, scope, DateRangePickerSpec.title.name),
            headline = optionalSlotOrNull(node, scope, DateRangePickerSpec.headline.name),
            showModeToggle = props[DateRangePickerSpec.showModeToggle] ?: true,
        )
    }
}
