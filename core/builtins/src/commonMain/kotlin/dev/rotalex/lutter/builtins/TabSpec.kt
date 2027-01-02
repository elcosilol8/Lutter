package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.Tab` spec: one entry in a [TabRowSpec]'s strip, a selection, a press, words
 * and/or an icon.
 *
 * The state follows [NavigationItemSpec]'s `selected` idiom: a required Bool the document
 * binds to its own state, and a press with no argument, because which tab is selected is
 * the document's decision, not the press's — the handler moves the state and the row's
 * `selectedTabIndex` with it. Both slots are optional and receiverless, as Compose declares
 * them: a tab may be words alone, an icon alone, or both stacked, and the renderer passes
 * no lambda at all for an empty slot, because Material sizes the tab by which lambdas it
 * was handed. Generated code still spells an empty lambda for an empty slot, which sizes
 * the tab as if that part were present — a generator limit this spec cannot express away,
 * recorded here rather than faked around. Colours and the interaction source stay with the
 * theme and Material; neither is document data.
 */
public object TabSpec {
    /** Whether this tab is the selected one. Required: a tab without a state renders nothing meaningful. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the tab answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
        )

    /** The press. No argument: the selected tab is the document's decision, not the press's. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The tab's words, optional; a tab may be an icon alone. */
    public val text: SlotSpec = SlotSpec(SlotName("text"), Cardinality.ZeroOrOne)

    /** The tab's icon, optional; a tab may be words alone. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ZeroOrOne)

    /** Colour when selected. */
    public val selectedContentColor: PropertySpec<ColorArgb?> = colorProp("selectedContentColor")

    /** Colour when unselected. */
    public val unselectedContentColor: PropertySpec<ColorArgb?> = colorProp("unselectedContentColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Tab"), version = 1) {
            metadata(
                displayName = "Tab",
                category = Category.Basic,
                description =
                    "One tab in a tab row. Give it words, an icon, or both, and say " +
                        "what happens when it is tapped.",
                keywords = listOf("tab", "section", "page", "select", "navigation"),
            )
            property(selected)
            property(enabled)
            property(selectedContentColor)
            property(unselectedContentColor)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Tab"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(text)
            slot(icon)
            composeCall(KotlinSymbol("androidx.compose.material3", "Tab")) {
                param("selected", from = selected)
                event(onClick, "onClick")
                param("enabled", from = enabled)
                param("selectedContentColor", from = selectedContentColor)
                param("unselectedContentColor", from = unselectedContentColor)
                slot("text", LambdaTarget.NamedParam("text"))
                slot("icon", LambdaTarget.NamedParam("icon"))
            }
        }
}
