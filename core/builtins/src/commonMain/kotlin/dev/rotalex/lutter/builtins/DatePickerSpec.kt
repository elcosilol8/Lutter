package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.DatePicker` spec: Material's calendar, placed where the document puts it.
 *
 * The selection lives in Material's `DatePickerState`, which has no document spelling yet:
 * both backends build `rememberDatePickerState()` — the renderer by calling it, the
 * generator through the state parameter's catch-all emission case — so the picker works
 * and the chosen date stays inside it, the same state limit [NavigationDrawerSpec]
 * declares for its drawer. What the document does own is [showModeToggle] and the optional
 * title and headline slots, which pass no lambda when empty. The callee is experimental,
 * so the binding declares the opt-in.
 */
public object DatePickerSpec {
    /** Whether the calendar/input mode switch shows. On unless the document turns it off. */
    public val showModeToggle: PropertySpec<Boolean> =
        prop(
            "showModeToggle",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the mode switch between calendar and text input shows.",
        )

    /** The title above the headline, when the document writes one; no receiver. */
    public val title: SlotSpec = SlotSpec(SlotName("title"), Cardinality.ZeroOrOne)

    /** The headline naming the selection, when the document writes one; no receiver. */
    public val headline: SlotSpec = SlotSpec(SlotName("headline"), Cardinality.ZeroOrOne)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.DatePicker"), version = 1) {
            metadata(
                displayName = "Date picker",
                category = Category.Input,
                description = "Material's calendar for picking one date.",
                keywords = listOf("date", "picker", "calendar", "input"),
            )
            property(showModeToggle)
            slot(title)
            slot(headline)
            composeCall(KotlinSymbol("androidx.compose.material3", "DatePicker")) {
                param(
                    "state",
                    from = emptyList(),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    emptySet(),
                                    "rememberDatePickerState()",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "rememberDatePickerState",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                param("showModeToggle", from = showModeToggle)
                slot("title", LambdaTarget.NamedParam("title"))
                slot("headline", LambdaTarget.NamedParam("headline"))
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
