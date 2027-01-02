package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec

/**
 * The `m3.TopAppBar` spec: the bar across the top of a screen, three slots and no property.
 *
 * The title is exactly one because a top bar without a title names nothing; the navigation
 * icon is optional, the one thing a top-level screen leaves off, and the actions are many,
 * drawn left to right in the row scope Compose's `actions` lambda carries, so that slot
 * provides [LayoutScopes.Row] exactly as [NavigationBarSpec]'s content does. Title and
 * navigation icon are receiverless lambdas and provide no scope. Colour, window insets and
 * the scroll behaviour stay with `MaterialTheme` and the enclosing scaffold: the document
 * model has no value for a colour set, an inset set or a scroll state, so those parameters
 * are omitted rather than faked, and the generated call takes Material's defaults.
 * `TopAppBar` is still an experimental Material 3 API in the pinned version, so the binding
 * declares the opt-in the generated function composes behind, as [BottomSheetSpec] does.
 */
public object TopAppBarSpec {
    /** The screen's title, exactly one; usually a text. */
    public val title: SlotSpec = SlotSpec(SlotName("title"), Cardinality.ExactlyOne)

    /** The leading icon, optional; usually an icon button that goes back or opens a menu. */
    public val navigationIcon: SlotSpec = SlotSpec(SlotName("navigationIcon"), Cardinality.ZeroOrOne)

    /** The trailing actions, drawn left to right; the row scope is what their aligns read. */
    public val actions: SlotSpec =
        SlotSpec(
            SlotName("actions"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Row),
        )

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The subtitle area under the title. */
    public val subtitle: SlotSpec = SlotSpec(SlotName("subtitle"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.TopAppBar"), version = 1) {
            metadata(
                displayName = "Top app bar",
                category = Category.Layout,
                description =
                    "The bar across the top of the screen. Put the screen's title in it, " +
                        "and optionally a back or menu button on the left and action " +
                        "buttons on the right.",
                keywords = listOf("header", "title", "toolbar", "app bar", "top"),
            )
            property(AccessibilitySpecs.label)
            property(containerColor)
            property(contentColor)
            property(AccessibilitySpecs.role(null))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            slot(subtitle)
            slot(title)
            slot(navigationIcon)
            slot(actions)
            composeCall(KotlinSymbol("androidx.compose.material3", "TopAppBar")) {
                param(
                    "colors",
                    from = listOf(containerColor.key, contentColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "TopAppBarDefaults.topAppBarColors"),
                            listOf(
                                containerColor to "containerColor",
                                contentColor to "titleContentColor",
                            ),
                        ),
                )
                slot("title", LambdaTarget.NamedParam("title"))
                slot("subtitle", LambdaTarget.NamedParam("subtitle"))
                slot("navigationIcon", LambdaTarget.NamedParam("navigationIcon"))
                slot("actions", LambdaTarget.NamedParam("actions"))
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3ExpressiveApi"))
            }
        }
}
