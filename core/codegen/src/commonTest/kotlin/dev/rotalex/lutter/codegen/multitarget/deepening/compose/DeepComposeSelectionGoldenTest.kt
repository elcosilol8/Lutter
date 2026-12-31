
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Compose selection emitters.
 *
 * Golden and validation tests for the Checkbox emitter.
 */
class CheckboxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = CheckboxDeepEmitter.emit(CheckboxDeepEmitter.sampleProps())
        assertEquals(
            """
Row(verticalAlignment = Alignment.CenterVertically) {
    Checkbox(
        checked = true,
        onCheckedChange = onAgreeChange,
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Checkbox
                stateDescription = "Checked"
            },
    )
    Text("I agree")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Row",
                "androidx.compose.material3.Checkbox",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = CheckboxDeepEmitter.emitHoisted(CheckboxDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var checked by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CheckboxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = CheckboxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = CheckboxDeepEmitter.sampleProps()
        assertEquals(CheckboxDeepEmitter.emit(sample).code, CheckboxDeepEmitter.emit(sample).code)
        assertEquals("checkbox", CheckboxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(CheckboxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TriStateCheckbox emitter. */
class TriStateCheckboxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TriStateCheckboxDeepEmitter.emit(TriStateCheckboxDeepEmitter.sampleProps())
        assertEquals(
            """
Row(verticalAlignment = Alignment.CenterVertically) {
    TriStateCheckbox(
        state = ToggleableState.Indeterminate,
        onClick = onSelectAllClick,
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Checkbox
                stateDescription = "Partially checked"
            },
    )
    Text("Select all")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Row",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TriStateCheckbox",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.state.ToggleableState",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TriStateCheckboxDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TriStateCheckbox\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TriStateCheckboxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TriStateCheckboxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TriStateCheckboxDeepEmitter.sampleProps()
        assertEquals(TriStateCheckboxDeepEmitter.emit(sample).code, TriStateCheckboxDeepEmitter.emit(sample).code)
        assertEquals("checkbox", TriStateCheckboxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TriStateCheckboxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the RadioButton emitter. */
class RadioButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = RadioButtonDeepEmitter.emit(RadioButtonDeepEmitter.sampleProps())
        assertEquals(
            """
Row(verticalAlignment = Alignment.CenterVertically) {
    RadioButton(
        selected = true,
        onClick = onLightThemeClick,
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                stateDescription = "Selected"
            },
    )
    Text("Light")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Row",
                "androidx.compose.material3.RadioButton",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = RadioButtonDeepEmitter.emitHoisted(RadioButtonDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RadioButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = RadioButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = RadioButtonDeepEmitter.sampleProps()
        assertEquals(RadioButtonDeepEmitter.emit(sample).code, RadioButtonDeepEmitter.emit(sample).code)
        assertEquals("radioButton", RadioButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(RadioButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Switch emitter. */
class SwitchDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SwitchDeepEmitter.emit(SwitchDeepEmitter.sampleProps())
        assertEquals(
            """
Row(verticalAlignment = Alignment.CenterVertically) {
    Switch(
        checked = true,
        onCheckedChange = onWifiChange,
        modifier = Modifier
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                stateDescription = "On"
            },
    )
    Text("Wi-Fi")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Row",
                "androidx.compose.material3.Switch",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = SwitchDeepEmitter.emitHoisted(SwitchDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var checked by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SwitchDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SwitchDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SwitchDeepEmitter.sampleProps()
        assertEquals(SwitchDeepEmitter.emit(sample).code, SwitchDeepEmitter.emit(sample).code)
        assertEquals("switch", SwitchDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SwitchDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Slider emitter. */
class SliderDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SliderDeepEmitter.emit(SliderDeepEmitter.sampleProps())
        assertEquals(
            """
Slider(
    value = 0.4f,
    onValueChange = onVolumeChange,
    modifier = Modifier
        .semantics() {
            role = Role.ValuePicker
            stateDescription = "0.4"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.Slider",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = SliderDeepEmitter.emitHoisted(SliderDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var value by rememberSaveable { mutableFloatStateOf(0.4f) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SliderDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SliderDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SliderDeepEmitter.sampleProps()
        assertEquals(SliderDeepEmitter.emit(sample).code, SliderDeepEmitter.emit(sample).code)
        assertEquals("valuePicker", SliderDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SliderDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the RangeSlider emitter. */
class RangeSliderDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = RangeSliderDeepEmitter.emit(RangeSliderDeepEmitter.sampleProps())
        assertEquals(
            """
RangeSlider(
    value = 0.2f..0.8f,
    onValueChange = onPriceRangeChange,
    modifier = Modifier
        .semantics() {
            role = Role.ValuePicker
            stateDescription = "0.2 to 0.8"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.RangeSlider",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = RangeSliderDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"RangeSlider\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RangeSliderDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = RangeSliderDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = RangeSliderDeepEmitter.sampleProps()
        assertEquals(RangeSliderDeepEmitter.emit(sample).code, RangeSliderDeepEmitter.emit(sample).code)
        assertEquals("valuePicker", RangeSliderDeepEmitter.semanticsSpec(sample).role)
        assertTrue(RangeSliderDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FilterChip emitter. */
class FilterChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FilterChipDeepEmitter.emit(FilterChipDeepEmitter.sampleProps())
        assertEquals(
            """
FilterChip(
    selected = true,
    onClick = onFreeFilterClick,
    label = { Text("Free") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Checkbox
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.FilterChip",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = FilterChipDeepEmitter.emitHoisted(FilterChipDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FilterChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FilterChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FilterChipDeepEmitter.sampleProps()
        assertEquals(FilterChipDeepEmitter.emit(sample).code, FilterChipDeepEmitter.emit(sample).code)
        assertEquals("checkbox", FilterChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FilterChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the AssistChip emitter. */
class AssistChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = AssistChipDeepEmitter.emit(AssistChipDeepEmitter.sampleProps())
        assertEquals(
            """
AssistChip(
    onClick = onAddToCalendarClick,
    label = { Text("Add to calendar") },
    leadingIcon = { Icon(Icons.Filled.Event, contentDescription = null) },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Event",
                "androidx.compose.material3.AssistChip",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = AssistChipDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"AssistChip\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AssistChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = AssistChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = AssistChipDeepEmitter.sampleProps()
        assertEquals(AssistChipDeepEmitter.emit(sample).code, AssistChipDeepEmitter.emit(sample).code)
        assertEquals("button", AssistChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(AssistChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the InputChip emitter. */
class InputChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = InputChipDeepEmitter.emit(InputChipDeepEmitter.sampleProps())
        assertEquals(
            """
InputChip(
    selected = false,
    onClick = onTagClick,
    label = { Text("kotlin") },
    trailingIcon = { IconButton(onClick = onRemoveTagClick) { Icon(Icons.Filled.Close, contentDescription = null) } },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
            stateDescription = "Not selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.InputChip",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = InputChipDeepEmitter.emitHoisted(InputChipDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(false) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = InputChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = InputChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = InputChipDeepEmitter.sampleProps()
        assertEquals(InputChipDeepEmitter.emit(sample).code, InputChipDeepEmitter.emit(sample).code)
        assertEquals("button", InputChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(InputChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SuggestionChip emitter. */
class SuggestionChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SuggestionChipDeepEmitter.emit(SuggestionChipDeepEmitter.sampleProps())
        assertEquals(
            """
SuggestionChip(
    onClick = onSuggestionClick,
    label = { Text("Reply with thanks") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.SuggestionChip",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = SuggestionChipDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"SuggestionChip\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SuggestionChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SuggestionChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SuggestionChipDeepEmitter.sampleProps()
        assertEquals(SuggestionChipDeepEmitter.emit(sample).code, SuggestionChipDeepEmitter.emit(sample).code)
        assertEquals("button", SuggestionChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SuggestionChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ElevatedFilterChip emitter. */
class ElevatedFilterChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ElevatedFilterChipDeepEmitter.emit(ElevatedFilterChipDeepEmitter.sampleProps())
        assertEquals(
            """
ElevatedFilterChip(
    selected = true,
    onClick = onOpenNowClick,
    label = { Text("Open now") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Checkbox
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.ElevatedFilterChip",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = ElevatedFilterChipDeepEmitter.emitHoisted(ElevatedFilterChipDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ElevatedFilterChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ElevatedFilterChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ElevatedFilterChipDeepEmitter.sampleProps()
        assertEquals(ElevatedFilterChipDeepEmitter.emit(sample).code, ElevatedFilterChipDeepEmitter.emit(sample).code)
        assertEquals("checkbox", ElevatedFilterChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ElevatedFilterChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ElevatedAssistChip emitter. */
class ElevatedAssistChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ElevatedAssistChipDeepEmitter.emit(ElevatedAssistChipDeepEmitter.sampleProps())
        assertEquals(
            """
ElevatedAssistChip(
    onClick = onDirectionsClick,
    label = { Text("Directions") },
    leadingIcon = { Icon(Icons.Filled.Directions, contentDescription = null) },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Directions",
                "androidx.compose.material3.ElevatedAssistChip",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ElevatedAssistChipDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ElevatedAssistChip\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ElevatedAssistChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ElevatedAssistChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ElevatedAssistChipDeepEmitter.sampleProps()
        assertEquals(ElevatedAssistChipDeepEmitter.emit(sample).code, ElevatedAssistChipDeepEmitter.emit(sample).code)
        assertEquals("button", ElevatedAssistChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ElevatedAssistChipDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ElevatedSuggestionChip emitter. */
class ElevatedSuggestionChipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ElevatedSuggestionChipDeepEmitter.emit(ElevatedSuggestionChipDeepEmitter.sampleProps())
        assertEquals(
            """
ElevatedSuggestionChip(
    onClick = onSuggestionClick,
    label = { Text("Sounds good") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.ElevatedSuggestionChip",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ElevatedSuggestionChipDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ElevatedSuggestionChip\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ElevatedSuggestionChipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ElevatedSuggestionChipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ElevatedSuggestionChipDeepEmitter.sampleProps()
        assertEquals(
            ElevatedSuggestionChipDeepEmitter.emit(sample).code,
            ElevatedSuggestionChipDeepEmitter.emit(sample).code,
        )
        assertEquals("button", ElevatedSuggestionChipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ElevatedSuggestionChipDeepEmitter.propNames.isNotEmpty())
    }
}
