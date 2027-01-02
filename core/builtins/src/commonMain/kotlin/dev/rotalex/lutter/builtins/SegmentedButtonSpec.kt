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
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.SegmentedButton` spec: one segment of a [SegmentedButtonRowSpec], a selection,
 * a press, a label, and the position its corners are cut from.
 *
 * The state follows [NavigationItemSpec]'s `selected` idiom: a required Bool the document
 * binds to its own state, and a press with no argument. The one hard parameter is `shape`:
 * Material requires it with no default, and the faithful value is
 * `SegmentedButtonDefaults.itemShape(index, count)` — rounded on the row's outer ends,
 * square where segments join — which depends on where this segment sits and how many
 * siblings it has, facts a node cannot read from its parent. So [index] and [count] are
 * properties of the segment, defaulting to a lone segment, and the binding spells the
 * `itemShape` call from them through emission cases, the same transform `Arrangement`
 * spacing uses; the catch-all case keeps the parameter present even when both sit at their
 * defaults, because the callee has no default to fall back to. The values are structural,
 * so generated code reads them as constants: binding either to state renders correctly but
 * the generator refuses a computed pattern value rather than emitting a wrong shape. The
 * label lambda is a `RowScope` in Compose, so the label slot provides [LayoutScopes.Row];
 * the icon is receiverless and optional, and an empty icon slot keeps Material's own
 * default — the check mark on the selected segment — in the renderer, while generated code
 * spells an empty lambda there and so draws no check: a generator limit recorded here
 * rather than faked around. The segment composes inside the row scope its row provides —
 * `SegmentedButton` is a `RowScope` extension — and a segment rendered outside a row
 * reports and draws nothing. Colours, border and the interaction source stay with the
 * theme and Material; none is document data.
 */
public object SegmentedButtonSpec {
    /** Whether this segment is the one on. Required: a segment without a state renders nothing meaningful. */
    public val selected: PropertySpec<Boolean> =
        prop("selected", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the segment answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
        )

    /** This segment's position in its row, counting from zero; it cuts the outer corners. */
    public val index: PropertySpec<Int> =
        prop(
            "index",
            TypeRef.Int32,
            default = Value.Int32(0),
            editor = EditorHints.Numeric(min = 0.0, step = 1.0, hardRange = true),
            doc = "Position of this segment in its row, counting from zero.",
        )

    /** How many segments the row holds, this one included; it cuts the outer corners. */
    public val count: PropertySpec<Int> =
        prop(
            "count",
            TypeRef.Int32,
            default = Value.Int32(1),
            editor = EditorHints.Numeric(min = 1.0, step = 1.0, hardRange = true),
            doc = "How many segments the row holds in total.",
        )

    /** The press. No argument: which segment is on is the document's decision, not the press's. */
    public val onClick: EventSpec = EventSpec(EventKey("onClick"))

    /** The segment's words. Exactly one: a segment without a label says nothing. */
    public val label: SlotSpec =
        SlotSpec(
            SlotName("label"),
            Cardinality.ExactlyOne,
            provides = setOf(LayoutScopes.Row),
        )

    /** An optional icon before the label; empty keeps Material's check mark when selected. */
    public val icon: SlotSpec = SlotSpec(SlotName("icon"), Cardinality.ZeroOrOne)

    /** The container colour. */
    public val containerColor: PropertySpec<ColorArgb?> = TransversalProps.containerColor()

    /** The content colour. */
    public val contentColor: PropertySpec<ColorArgb?> = TransversalProps.contentColor()

    /** The border width. */
    public val borderWidth: PropertySpec<Float?> = TransversalProps.borderWidth()

    /** The border colour. */
    public val borderColor: PropertySpec<ColorArgb?> = TransversalProps.borderColor()

    /** Content padding at the start. */
    public val paddingStart: PropertySpec<Float?> = TransversalProps.paddingStart()

    /** Content padding at the top. */
    public val paddingTop: PropertySpec<Float?> = TransversalProps.paddingTop()

    /** Content padding at the end. */
    public val paddingEnd: PropertySpec<Float?> = TransversalProps.paddingEnd()

    /** Content padding at the bottom. */
    public val paddingBottom: PropertySpec<Float?> = TransversalProps.paddingBottom()

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.SegmentedButton"), version = 1) {
            metadata(
                displayName = "Segmented button",
                category = Category.Basic,
                description =
                    "One choice inside a segmented button row. Give it a label and " +
                        "say what happens when it is tapped.",
                keywords = listOf("segment", "choice", "option", "select", "toggle"),
            )
            property(selected)
            property(containerColor)
            property(contentColor)
            property(borderWidth)
            property(borderColor)
            property(paddingStart)
            property(paddingTop)
            property(paddingEnd)
            property(paddingBottom)
            property(enabled)
            property(index)
            property(count)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Tab"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)
            event(onClick)
            slot(label)
            slot(icon)
            composeCall(KotlinSymbol("androidx.compose.material3", "SegmentedButton")) {
                param("selected", from = selected)
                event(onClick, "onClick")
                param(
                    "shape",
                    from = listOf(index.key, count.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(index.key, count.key),
                                    "SegmentedButtonDefaults.itemShape(" +
                                        "index = {index}, count = {count})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "SegmentedButtonDefaults",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    setOf(index.key),
                                    "SegmentedButtonDefaults.itemShape(index = {index}, count = 1)",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "SegmentedButtonDefaults",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    setOf(count.key),
                                    "SegmentedButtonDefaults.itemShape(index = 0, count = {count})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "SegmentedButtonDefaults",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    emptySet(),
                                    "SegmentedButtonDefaults.itemShape(index = 0, count = 1)",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "SegmentedButtonDefaults",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("enabled", from = enabled)
                param(
                    "colors",
                    from = listOf(containerColor.key, contentColor.key),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "SegmentedButtonDefaults.colors"),
                            listOf(
                                containerColor to "activeContainerColor",
                                contentColor to "activeContentColor",
                            ),
                        ),
                )
                param(
                    "border",
                    from = listOf(borderWidth.key, borderColor.key),
                    emit = borderEmit(borderWidth, borderColor),
                )
                param(
                    "contentPadding",
                    from =
                        listOf(
                            paddingStart.key,
                            paddingTop.key,
                            paddingEnd.key,
                            paddingBottom.key,
                        ),
                    emit =
                        contentPaddingEmit(
                            paddingStart,
                            paddingTop,
                            paddingEnd,
                            paddingBottom,
                        ),
                )
                slot("icon", LambdaTarget.NamedParam("icon"))
                slot("label", LambdaTarget.Trailing)
            }
        }
}
