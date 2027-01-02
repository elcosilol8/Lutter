package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventArgSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.Switch` spec, the wave-2 selection shape: `checked` renders, the change is an event.
 *
 * The same split [CheckboxSpec] makes — a typechecked property plus an event carrying the new
 * state — because Material's `Switch` has the identical signature: `checked: Boolean` and the
 * nullable `onCheckedChange: ((Boolean) -> Unit)?` whose absence renders the disabled track.
 */
public object SwitchSpec {
    /** Whether the switch is on. Required: a switch without a state renders nothing meaningful. */
    public val checked: PropertySpec<Boolean> =
        prop("checked", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** Whether the control answers taps. On unless the document turns it off. */
    public val enabled: PropertySpec<Boolean> =
        prop(
            "enabled",
            TypeRef.Bool,
            default = Value.Bool(true),
            editor = EditorHints.Toggle,
            doc = "Whether the control answers taps.",
        )

    /** The change, carrying the new state as its one handler argument. */
    public val onCheckedChange: EventSpec =
        EventSpec(
            EventKey("onCheckedChange"),
            listOf(EventArgSpec("checked", TypeRef.Bool)),
        )

    /** Thumb colour when on. */
    public val checkedThumbColor: PropertySpec<ColorArgb?> = colorProp("checkedThumbColor")

    /** Track colour when on. */
    public val checkedTrackColor: PropertySpec<ColorArgb?> = colorProp("checkedTrackColor")

    /** Thumb colour when off. */
    public val uncheckedThumbColor: PropertySpec<ColorArgb?> = colorProp("uncheckedThumbColor")

    /** Track colour when off. */
    public val uncheckedTrackColor: PropertySpec<ColorArgb?> = colorProp("uncheckedTrackColor")

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Switch"), version = 1) {
            metadata(displayName = "Switch", category = Category.Input)
            property(checked)
            property(checkedThumbColor)
            property(checkedTrackColor)
            property(uncheckedThumbColor)
            property(uncheckedTrackColor)
            property(enabled)
            property(AccessibilitySpecs.label)
            property(AccessibilitySpecs.role("Switch"))
            property(AccessibilitySpecs.hidden)
            property(AccessibilitySpecs.focusOrder)

            event(onCheckedChange)
            composeCall(KotlinSymbol("androidx.compose.material3", "Switch")) {
                param("checked", from = checked)
                param("enabled", from = enabled)
                param(
                    "colors",
                    from =
                        listOf(
                            checkedThumbColor.key,
                            checkedTrackColor.key,
                            uncheckedThumbColor.key,
                            uncheckedTrackColor.key,
                        ),
                    emit =
                        colorsEmit(
                            KotlinSymbol("androidx.compose.material3", "SwitchDefaults.colors"),
                            listOf(
                                checkedThumbColor to "checkedThumbColor",
                                checkedTrackColor to "checkedTrackColor",
                                uncheckedThumbColor to "uncheckedThumbColor",
                                uncheckedTrackColor to "uncheckedTrackColor",
                            ),
                        ),
                )
                event(onCheckedChange, param = "onCheckedChange", lambdaParams = listOf("checked"))
            }
        }
}
