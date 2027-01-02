package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.DismissibleNavigationDrawer` spec: the drawer that pushes the body aside instead
 * of covering it, [NavigationDrawerSpec]'s modal sibling.
 *
 * The state rule is the modal drawer's: Material's default
 * `rememberDrawerState(DrawerValue.Closed)` stands in both backends, so a document renders
 * its drawer closed and its body is what shows. What this variant adds is
 * [gesturesEnabled], the one drawer behaviour that is a plain boolean the document can own.
 */
public object DismissibleNavigationDrawerSpec {
    /** Whether edge swipes open and close the drawer. On unless the document turns it off. */
    public val gesturesEnabled: PropertySpec<Boolean> =
        prop(
            "gesturesEnabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether swipe gestures open and close the drawer.",
        )

    /** The drawer's entries, drawn top to bottom; no receiver, as the modal drawer's slot. */
    public val drawerContent: SlotSpec = SlotSpec(SlotName("drawerContent"), Cardinality.Many)

    /** The body the drawer pushes aside; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The colour dimming the body behind the drawer. */
    public val scrimColor: PropertySpec<ColorArgb?> = colorProp("scrimColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.DismissibleNavigationDrawer"), version = 1) {
            metadata(
                displayName = "Dismissible navigation drawer",
                category = Category.Layout,
                description = "A navigation drawer that pushes the body aside and swipes away.",
                keywords = listOf("drawer", "navigation", "dismissible", "menu"),
            )
            property(gesturesEnabled)
            property(scrimColor)
            slot(drawerContent)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "DismissibleNavigationDrawer")) {
                param("gesturesEnabled", from = gesturesEnabled)
                param("scrimColor", from = scrimColor)
                slot("drawerContent", LambdaTarget.NamedParam("drawerContent"))
                slot("content", LambdaTarget.Trailing)
            }
        }
}
