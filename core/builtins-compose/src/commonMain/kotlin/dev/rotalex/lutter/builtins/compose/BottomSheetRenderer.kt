package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.BottomSheetSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The bottom-sheet renderer: Material's modal sheet shown while the document's `visible` holds.
 *
 * The visibility is the renderer's half of the guard the codegen spells: the generated screen
 * wraps a slot-positioned call in `if (visible)`, and this renderer answers the same rule for a
 * runtime draw — a false read renders nothing, so neither backend places the sheet. The
 * dismissal is unconditionally bound: `ModalBottomSheet`'s `onDismissRequest` takes no default,
 * and an unbound event is the running no-op `Dispatch` answers — nothing happens, the sheet
 * stays. No `sheetState`: Compose's default builds a fresh one per composition, which is the
 * unconfigured sheet the document asks for. The content lambda carries a `ColumnScope`, so the
 * slot renders inside the scope opened and the spec provides.
 */
internal object BottomSheetRenderer : ComponentRenderer {
    /** The key [BottomSheetSpec] binds; read from the spec rather than repeated here. */
    private val ON_DISMISS: dev.rotalex.lutter.model.ids.EventKey = BottomSheetSpec.onDismiss.key

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        if (props[BottomSheetSpec.visible] != true) return
        ModalBottomSheet(
            onDismissRequest = { scope.Dispatch(node, ON_DISMISS) },
            sheetState =
                rememberBottomSheetState(
                    initialValue = SheetValue.Hidden,
                    enabledValues =
                        if (props[BottomSheetSpec.skipPartiallyExpanded] == true) {
                            setOf(SheetValue.Hidden, SheetValue.Expanded)
                        } else {
                            setOf(
                                SheetValue.Hidden,
                                SheetValue.PartiallyExpanded,
                                SheetValue.Expanded,
                            )
                        },
                ),
            shape =
                shapeOf(
                    props[BottomSheetSpec.shape],
                    props[BottomSheetSpec.cornerRadius],
                    BottomSheetDefaults.ExpandedShape,
                ),
            containerColor =
                props[BottomSheetSpec.containerColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor =
                props[BottomSheetSpec.contentColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
            tonalElevation = props[BottomSheetSpec.tonalElevation]?.dp ?: 0.dp,
        ) {
            scope.withScope(ScopeHandle.Column(this)) { RenderSlot(node, BottomSheetSpec.content.name) }
        }
    }
}
