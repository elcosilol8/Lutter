package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.DismissibleNavigationDrawerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope
import dev.rotalex.lutter.runtime.toCompose

/**
 * The dismissible drawer renderer: Material's push-aside drawer, a bare drawer column and a
 * bare body.
 *
 * Neither slot renders inside a scope, as [NavigationDrawerRenderer]'s slots read, and the
 * state stays Material's default `rememberDrawerState(DrawerValue.Closed)`: the spec
 * declares no property that could drive it, so the body is what shows and
 * `gesturesEnabled` is the one behaviour the document steers.
 */
internal object DismissibleNavigationDrawerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        val props = scope.props(node)
        DismissibleNavigationDrawer(
            drawerContent = {
                scope.RenderSlot(node, DismissibleNavigationDrawerSpec.drawerContent.name)
            },
            modifier = scope.modifierFor(node),
            gesturesEnabled = props[DismissibleNavigationDrawerSpec.gesturesEnabled] ?: true,
            scrimColor =
                props[DismissibleNavigationDrawerSpec.scrimColor]?.toCompose()
                    ?: androidx.compose.material3.MaterialTheme.colorScheme.scrim
                        .copy(alpha = 0.32f),
        ) {
            scope.RenderSlot(node, DismissibleNavigationDrawerSpec.content.name)
        }
    }
}
