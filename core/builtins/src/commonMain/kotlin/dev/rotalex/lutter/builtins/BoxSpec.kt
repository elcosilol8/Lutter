package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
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
 * The `core.Box` spec: one stacking scope and nothing else.
 *
 * The box alignment places children that do not align themselves; `layout.align`
 * remains the per-child answer inside the scope this spec provides.
 */
public object BoxSpec {
    /** The children, providing the box scope the two-axis form of `layout.align` reads. */
    public val children: SlotSpec =
        SlotSpec(
            SlotName("children"),
            Cardinality.Many,
            provides = setOf(LayoutScopes.Box),
        )

    /** Where children sit inside the box. */
    public val contentAlignment: PropertySpec<String> =
        prop(
            "contentAlignment",
            AlignmentSpec.Type,
            editor = EditorHints.Choice(EditorHints.Choice.Presentation.AlignmentGrid),
        )

    /** Whether the box passes its minimum constraints to children. */
    public val propagateMinConstraints: PropertySpec<Boolean> =
        boolProp("propagateMinConstraints", default = false)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("core.Box"), version = 1) {
            metadata(displayName = "Box", category = Category.Layout)
            property(contentAlignment)
            property(propagateMinConstraints)
            slot(children)
            composeCall(KotlinSymbol("androidx.compose.foundation.layout", "Box")) {
                param("contentAlignment", from = contentAlignment)
                param("propagateMinConstraints", from = propagateMinConstraints)
                slot("children", LambdaTarget.Trailing)
            }
        }
}
