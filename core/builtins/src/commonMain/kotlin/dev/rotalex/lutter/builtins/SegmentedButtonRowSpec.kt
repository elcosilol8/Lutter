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
 * The `m3.SegmentedButtonRow` spec: a row of joined choices where exactly one is on,
 * Material's `SingleChoiceSegmentedButtonRow`.
 *
 * The single-choice row is the one bound here because it is the shape a document means by
 * a segmented control — pick one of a few — and the multi-choice row is a different
 * component with different state, not a property of this one. Like [NavigationBarSpec] the
 * row carries no property of its own: which segment is on is each [SegmentedButtonSpec]'s
 * `selected`, bound to the document's state. Compose's content lambda is a `RowScope` and
 * `SegmentedButton` is a `RowScope` extension, so the slot provides [LayoutScopes.Row] —
 * the same rule `Row.children` follows, and the reason a segment's `layout.weight` resolves
 * against the row's axis rather than being refused, at render time and in generated code.
 */
public object SegmentedButtonRowSpec {
    /** The segments, drawn left to right; the row scope is what their weights read through. */
    public val content: SlotSpec =
        SlotSpec(
            SlotName("content"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Row),
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SegmentedButtonRow"), version = 1) {
            metadata(
                displayName = "Segmented button row",
                category = Category.Layout,
                description =
                    "A row of joined choices where only one can be on at a time, " +
                        "like Day, Week, Month. Put segmented buttons inside it.",
                keywords = listOf("segmented", "choices", "options", "pick one", "toggle group"),
            )
            slot(content)
            composeCall(
                KotlinSymbol("androidx.compose.material3", "SingleChoiceSegmentedButtonRow"),
            ) {
                slot("content", LambdaTarget.Trailing)
            }
        }
}
