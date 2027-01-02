package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.CenterAlignedTopAppBarSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The center aligned top app bar renderer: the document's state drawn, its events dispatched.
 *
 * It reads exactly the properties [CenterAlignedTopAppBarSpec] declares and falls back to Material's own
 * defaults where the document wrote nothing, which is the same call the generated code spells.
 * An optional slot that is empty passes no lambda at all, because Material sizes and pads by
 * which lambdas it was handed; an unbound event dispatches into nothing.
 */
internal object CenterAlignedTopAppBarRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        CenterAlignedTopAppBar(
            title = { scope.RenderSlot(node, CenterAlignedTopAppBarSpec.title.name) },
            modifier = scope.modifierFor(node),
            colors =
                TopAppBarDefaults.topAppBarColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[CenterAlignedTopAppBarSpec.containerColor]?.toCompose()
                                ?: base.containerColor,
                        titleContentColor =
                            scope.props(node)[CenterAlignedTopAppBarSpec.contentColor]?.toCompose()
                                ?: base.titleContentColor,
                    )
                },
            navigationIcon = { scope.RenderSlot(node, CenterAlignedTopAppBarSpec.navigationIcon.name) },
            actions = {
                scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, CenterAlignedTopAppBarSpec.actions.name) }
            },
        )
    }
}
