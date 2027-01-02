package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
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
 * The `m3.TabRow` spec: the strip of tabs across the top of a section, with the indicator
 * under the selected one.
 *
 * Unlike [NavigationBarSpec], whose bar carries no property of its own, Material's `TabRow`
 * takes `selectedTabIndex` with no default, because the indicator's position is the row's
 * fact, not any one tab's. So the index is a property here — bindable to state, which is how
 * a press on a [TabSpec] moves the indicator — and each tab still declares its own
 * `selected`, the same split Compose itself makes: the row positions the indicator, the tab
 * dresses itself selected or not, and keeping the two in agreement is the document's handler,
 * exactly as a navigation bar's items keep theirs. The property defaults to the first tab
 * and its parameter is never omitted in generated code, because the callee has no default to
 * fall back to. The tabs lambda is receiverless in Compose, so the slot provides no scope:
 * a tab is not a row child and `layout.weight` has nothing to answer to inside the strip.
 * Colour, indicator and divider stay with `MaterialTheme`, the same no-second-path rule
 * [NavigationBarSpec] follows.
 */
public object TabRowSpec {
    /** Which tab the indicator sits under, counting from zero. The first tab unless moved. */
    public val selectedTabIndex: PropertySpec<Int> =
        prop(
            "selectedTabIndex",
            TypeRef.Int32,
            default = Value.Int32(0),
            editor = EditorHints.Numeric(min = 0.0, step = 1.0, hardRange = true),
            doc = "Position of the selected tab, counting from zero.",
        )

    /** The tabs, drawn left to right; each one is a [TabSpec] in the usual document. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.TabRow"), version = 1) {
            metadata(
                displayName = "Tab row",
                category = Category.Layout,
                description =
                    "A strip of tabs across the top of a section. Put tabs inside it " +
                        "and say which one is selected; the line underneath moves to it.",
                keywords = listOf("tabs", "tab strip", "sections", "pages", "navigation"),
            )
            property(selectedTabIndex)
            slot(content)
            composeCall(KotlinSymbol("androidx.compose.material3", "PrimaryTabRow")) {
                param("selectedTabIndex", from = selectedTabIndex, omitWhenDefault = false)
                slot("content", LambdaTarget.Trailing)
            }
        }
}
