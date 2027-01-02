package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.LargeTopAppBarSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The large top app bar renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [LargeTopAppBarSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object LargeTopAppBarRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        LargeTopAppBar(
            title = { scope.RenderSlot(node, LargeTopAppBarSpec.title.name) },
            modifier = scope.modifierFor(node),
            colors =
                TopAppBarDefaults.topAppBarColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[LargeTopAppBarSpec.containerColor]?.toCompose() ?: base.containerColor,
                        titleContentColor =
                            scope.props(node)[LargeTopAppBarSpec.contentColor]?.toCompose() ?: base.titleContentColor,
                    )
                },
            navigationIcon = { scope.RenderSlot(node, LargeTopAppBarSpec.navigationIcon.name) },
            actions = {
                scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, LargeTopAppBarSpec.actions.name) }
            },
        )
    }
}
