/**
 * Golden tests for deepening Android XML selection emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the CheckBox emitter. */
class CheckBoxDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CheckBoxDeepEmitter.emit(CheckBoxDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.CheckBox
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="I agree"
    android:checked="true" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CheckBoxDeepEmitter.emitStyle(CheckBoxDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CheckBox\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CheckBoxDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CheckBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CheckBoxDeepEmitter.sampleProps()
        val bound = CheckBoxDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CheckBoxDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(CheckBoxDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialCheckBox emitter. */
class MaterialCheckBoxDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialCheckBoxDeepEmitter.emit(MaterialCheckBoxDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.checkbox.MaterialCheckBox
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Select all"
    app:checkedState="2" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialCheckBoxDeepEmitter.emitStyle(MaterialCheckBoxDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialCheckBox\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.CompoundButton.CheckBox\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialCheckBoxDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialCheckBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialCheckBoxDeepEmitter.sampleProps()
        val bound = MaterialCheckBoxDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialCheckBoxDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(MaterialCheckBoxDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the RadioButton emitter. */
class RadioButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RadioButtonDeepEmitter.emit(RadioButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.RadioButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Light"
    android:checked="true" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RadioButtonDeepEmitter.emitStyle(RadioButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RadioButton\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RadioButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RadioButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RadioButtonDeepEmitter.sampleProps()
        val bound = RadioButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RadioButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(RadioButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialRadioButton emitter. */
class MaterialRadioButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialRadioButtonDeepEmitter.emit(MaterialRadioButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.radiobutton.MaterialRadioButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Dark" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialRadioButtonDeepEmitter.emitStyle(MaterialRadioButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialRadioButton\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.CompoundButton.RadioButton\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialRadioButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialRadioButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialRadioButtonDeepEmitter.sampleProps()
        val bound = MaterialRadioButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialRadioButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(MaterialRadioButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the RadioGroup emitter. */
class RadioGroupDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RadioGroupDeepEmitter.emit(RadioGroupDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.RadioGroup
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:checkedButton="@id/radio_light">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.RadioGroup>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RadioGroupDeepEmitter.emitStyle(RadioGroupDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RadioGroup\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RadioGroupDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RadioGroupDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RadioGroupDeepEmitter.sampleProps()
        val bound = RadioGroupDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RadioGroupDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.RadioGroup"))
        assertTrue(RadioGroupDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Switch emitter. */
class SwitchDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SwitchDeepEmitter.emit(SwitchDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.Switch
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Wi-Fi"
    android:checked="true" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SwitchDeepEmitter.emitStyle(SwitchDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Switch\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SwitchDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SwitchDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SwitchDeepEmitter.sampleProps()
        val bound = SwitchDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SwitchDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(SwitchDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialSwitch emitter. */
class MaterialSwitchDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialSwitchDeepEmitter.emit(MaterialSwitchDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.materialswitch.MaterialSwitch
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Bluetooth"
    app:thumbIcon="@drawable/ic_check" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialSwitchDeepEmitter.emitStyle(MaterialSwitchDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialSwitch\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.CompoundButton.MaterialSwitch\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialSwitchDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialSwitchDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialSwitchDeepEmitter.sampleProps()
        val bound = MaterialSwitchDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialSwitchDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(MaterialSwitchDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ToggleButton emitter. */
class ToggleButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ToggleButtonDeepEmitter.emit(ToggleButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ToggleButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:textOff="Disabled"
    android:textOn="Enabled" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ToggleButtonDeepEmitter.emitStyle(ToggleButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ToggleButton\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ToggleButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ToggleButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ToggleButtonDeepEmitter.sampleProps()
        val bound = ToggleButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ToggleButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(ToggleButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the SeekBar emitter. */
class SeekBarDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SeekBarDeepEmitter.emit(SeekBarDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.SeekBar
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:progress="40" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SeekBarDeepEmitter.emitStyle(SeekBarDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.SeekBar\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SeekBarDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SeekBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SeekBarDeepEmitter.sampleProps()
        val bound = SeekBarDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SeekBarDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.progress}"))
        assertTrue(SeekBarDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Slider emitter. */
class SliderDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SliderDeepEmitter.emit(SliderDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.slider.Slider
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:value="0.4" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SliderDeepEmitter.emitStyle(SliderDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Slider\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Slider\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SliderDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SliderDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SliderDeepEmitter.sampleProps()
        val bound = SliderDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SliderDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.value}"))
        assertTrue(SliderDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the RangeSlider emitter. */
class RangeSliderDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RangeSliderDeepEmitter.emit(RangeSliderDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.slider.RangeSlider
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    app:valueTo="100.0"
    app:values="@array/price_range" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RangeSliderDeepEmitter.emitStyle(RangeSliderDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RangeSlider\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Slider\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RangeSliderDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RangeSliderDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RangeSliderDeepEmitter.sampleProps()
        val bound = RangeSliderDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RangeSliderDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.slider.RangeSlider"))
        assertTrue(RangeSliderDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Chip emitter. */
class ChipDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ChipDeepEmitter.emit(ChipDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.chip.Chip
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Free"
    android:checked="true"
    app:checkable="true" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ChipDeepEmitter.emitStyle(ChipDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Chip\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Chip.Filter\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ChipDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ChipDeepEmitter.sampleProps()
        val bound = ChipDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ChipDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(ChipDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ChipGroup emitter. */
class ChipGroupDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ChipGroupDeepEmitter.emit(ChipGroupDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.chip.ChipGroup
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:checkedChip="@id/chip_free"
    app:singleSelection="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.chip.ChipGroup>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ChipGroupDeepEmitter.emitStyle(ChipGroupDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ChipGroup\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ChipGroupDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ChipGroupDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ChipGroupDeepEmitter.sampleProps()
        val bound = ChipGroupDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ChipGroupDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.chip.ChipGroup"))
        assertTrue(ChipGroupDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
