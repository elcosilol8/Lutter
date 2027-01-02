package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.TimePicker` spec: Material's clock dial, seeded by the document.
 *
 * The picked time lives in Material's `TimePickerState`, but its seed is plain data, so
 * the document owns [initialHour], [initialMinute] and [is24Hour]: the renderer hands them
 * to `rememberTimePickerState` and the generator spells the same call through the state
 * parameter's emission case. The case reads constants, so a computed seed renders
 * faithfully and the generator refuses it rather than emitting a wrong clock — the rule
 * [LazyVerticalGridSpec] declares for its column count. The callee is experimental, so the
 * binding declares the opt-in.
 */
public object TimePickerSpec {
    /** The hour the dial starts on, in 24-hour terms. Noon unless the document says otherwise. */
    public val initialHour: PropertySpec<Int> =
        prop(
            "initialHour",
            TypeRef.Int32,
            default = Value.Int32(12),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 23.0,
                    step = 1.0,
                    slider = true,
                    hardRange = true,
                ),
            doc = "The hour the picker starts on.",
        )

    /** The minute the dial starts on. Zero unless the document says otherwise. */
    public val initialMinute: PropertySpec<Int> =
        prop(
            "initialMinute",
            TypeRef.Int32,
            default = Value.Int32(0),
            editor =
                EditorHints.Numeric(
                    min = 0.0,
                    max = 59.0,
                    step = 1.0,
                    slider = true,
                    hardRange = true,
                ),
            doc = "The minute the picker starts on.",
        )

    /** Whether the dial reads 24 hours. On unless the document turns it off. */
    public val is24Hour: PropertySpec<Boolean> =
        prop(
            "is24Hour",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the picker reads 24 hours instead of AM/PM.",
        )

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.TimePicker"), version = 1) {
            metadata(
                displayName = "Time picker",
                category = Category.Input,
                description = "Material's clock dial for picking a time of day.",
                keywords = listOf("time", "picker", "clock", "input"),
            )
            property(initialHour)
            property(initialMinute)
            property(is24Hour)
            composeCall(KotlinSymbol("androidx.compose.material3", "TimePicker")) {
                param(
                    "state",
                    from = listOf(initialHour.key, initialMinute.key, is24Hour.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(initialHour.key, initialMinute.key, is24Hour.key),
                                    "rememberTimePickerState(initialHour = {initialHour}, " +
                                        "initialMinute = {initialMinute}, is24Hour = {is24Hour})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "rememberTimePickerState",
                                        ),
                                    ),
                                ),
                                EmitCase(
                                    emptySet(),
                                    "rememberTimePickerState()",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.material3",
                                            "rememberTimePickerState",
                                        ),
                                    ),
                                ),
                            ),
                        ),
                    omitWhenDefault = false,
                )
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
