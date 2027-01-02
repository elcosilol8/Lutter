package dev.rotalex.lutter.builtins.compose

import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.runtime.Composable
import dev.rotalex.lutter.analysis.resolved.ResolvedNode
import dev.rotalex.lutter.builtins.PermanentNavigationDrawerSpec
import dev.rotalex.lutter.runtime.ComponentRenderer
import dev.rotalex.lutter.runtime.RenderScope

/**
 * The permanent drawer renderer: the drawer column and the body side by side.
 *
 * Neither slot renders inside a scope, as [NavigationDrawerRenderer]'s slots read, and
 * there is no state to keep: a permanent drawer is always open, which is the whole of its
 * behaviour.
 */
internal object PermanentNavigationDrawerRenderer : ComponentRenderer {
    @Composable
    override fun Render(
        node: ResolvedNode,
        scope: RenderScope,
    ) {
        PermanentNavigationDrawer(
            drawerContent = {
                scope.RenderSlot(node, PermanentNavigationDrawerSpec.drawerContent.name)
            },
            modifier = scope.modifierFor(node),
        ) {
            scope.RenderSlot(node, PermanentNavigationDrawerSpec.content.name)
        }
    }
}
