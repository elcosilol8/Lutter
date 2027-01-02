package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.PermanentNavigationDrawer` spec: the drawer that never closes, for wide windows.
 *
 * No property and no state: the drawer column and the body sit side by side, which is the
 * whole of what the document decides. Colours stay with `MaterialTheme`, as
 * [NavigationDrawerSpec]'s no-property rule reads.
 */
public object PermanentNavigationDrawerSpec {
    /** The drawer's entries, drawn top to bottom; no receiver. */
    public val drawerContent: SlotSpec = SlotSpec(SlotName("drawerContent"), Cardinality.Many)

    /** The body beside the drawer; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.PermanentNavigationDrawer"), version = 1) {
            metadata(
                displayName = "Permanent navigation drawer",
                category = Category.Layout,
                description = "A navigation drawer that stays open beside the body, for wide windows.",
                keywords = listOf("drawer", "navigation", "permanent", "menu", "wide"),
            )
            slot(drawerContent)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "PermanentNavigationDrawer")) {
                slot("drawerContent", LambdaTarget.NamedParam("drawerContent"))
                slot("content", LambdaTarget.Trailing)
            }
        }
}
