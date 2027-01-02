package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.TopAppBarSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.ScopeHandle
import dev.rotalex.lutter.runtime.toCompose

/**
 * The top app bar renderer: Material's bar around its title, navigation icon and actions.
 *
 * Only the actions render inside a scope, because only Compose's `actions` lambda carries a
 * `RowScope` receiver; title and navigation icon are bare lambdas and open no handle, which
 * is the same shape the generated call spells with three named arguments. Colour, window
 * insets and scroll behaviour stay Material's defaults through `MaterialTheme`, because the
 * spec declares no property that could override them. `TopAppBar` is still experimental in
 * the pinned Material 3 version, so the opt-in is spelled here as the binding declares it
 * for generated code.
 */
internal object TopAppBarRenderer : ComponentRenderer {
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        TopAppBar(
            title = { scope.RenderSlot(node, TopAppBarSpec.title.name) },
            subtitle = { scope.RenderSlot(node, TopAppBarSpec.subtitle.name) },
            modifier = scope.modifierFor(node),
            colors =
                TopAppBarDefaults.topAppBarColors().let { base ->
                    base.copy(
                        containerColor =
                            scope.props(node)[TopAppBarSpec.containerColor]?.toCompose() ?: base.containerColor,
                        titleContentColor =
                            scope.props(node)[TopAppBarSpec.contentColor]?.toCompose() ?: base.titleContentColor,
                    )
                },
            navigationIcon = { scope.RenderSlot(node, TopAppBarSpec.navigationIcon.name) },
            actions = {
                scope.withScope(ScopeHandle.Row(this)) { RenderSlot(node, TopAppBarSpec.actions.name) }
            },
        )
    }
}
