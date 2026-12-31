
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Compose pickers emitters.
 *
 * Golden and validation tests for the DatePicker emitter.
 */
class DatePickerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DatePickerDeepEmitter.emit(DatePickerDeepEmitter.sampleProps())
        assertEquals(
            """
DatePicker(
    state = rememberDatePickerState(initialSelectedDateMillis = null),
    title = { Text("Select date") },
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.DatePicker",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.rememberDatePickerState",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = DatePickerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"DatePicker\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DatePickerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DatePickerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DatePickerDeepEmitter.sampleProps()
        assertEquals(DatePickerDeepEmitter.emit(sample).code, DatePickerDeepEmitter.emit(sample).code)
        assertEquals("", DatePickerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DatePickerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the DatePickerDialog emitter. */
class DatePickerDialogDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DatePickerDialogDeepEmitter.emit(DatePickerDialogDeepEmitter.sampleProps())
        assertEquals(
            """
DatePickerDialog(
    onDismissRequest = onDateDismiss,
    confirmButton = { TextButton(onClick = onDateConfirm) { Text("OK") } },
    dismissButton = { TextButton(onClick = onDateDismiss) { Text("Cancel") } },
) {
    DatePicker(state = rememberDatePickerState(initialSelectedDateMillis = null))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.DatePicker",
                "androidx.compose.material3.DatePickerDialog",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TextButton",
                "androidx.compose.material3.rememberDatePickerState",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = DatePickerDialogDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"DatePickerDialog\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DatePickerDialogDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DatePickerDialogDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DatePickerDialogDeepEmitter.sampleProps()
        assertEquals(DatePickerDialogDeepEmitter.emit(sample).code, DatePickerDialogDeepEmitter.emit(sample).code)
        assertEquals("", DatePickerDialogDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DatePickerDialogDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TimePicker emitter. */
class TimePickerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TimePickerDeepEmitter.emit(TimePickerDeepEmitter.sampleProps())
        assertEquals(
            """
TimePicker(state = rememberTimePickerState(initialHour = 9, initialMinute = 41, is24Hour = true))
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.TimePicker", "androidx.compose.material3.rememberTimePickerState"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TimePickerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TimePicker\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TimePickerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TimePickerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TimePickerDeepEmitter.sampleProps()
        assertEquals(TimePickerDeepEmitter.emit(sample).code, TimePickerDeepEmitter.emit(sample).code)
        assertEquals("", TimePickerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TimePickerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TimeInput emitter. */
class TimeInputDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TimeInputDeepEmitter.emit(TimeInputDeepEmitter.sampleProps())
        assertEquals(
            """
TimeInput(state = rememberTimePickerState(initialHour = 18, initialMinute = 30, is24Hour = true))
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.TimeInput", "androidx.compose.material3.rememberTimePickerState"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TimeInputDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TimeInput\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TimeInputDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TimeInputDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TimeInputDeepEmitter.sampleProps()
        assertEquals(TimeInputDeepEmitter.emit(sample).code, TimeInputDeepEmitter.emit(sample).code)
        assertEquals("", TimeInputDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TimeInputDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TooltipBox emitter. */
class TooltipBoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TooltipBoxDeepEmitter.emit(TooltipBoxDeepEmitter.sampleProps())
        assertEquals(
            """
TooltipBox(
    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
    state = rememberTooltipState(),
    tooltip = { PlainTooltip { Text("Add to favorites") } },
) {
    IconButton(onClick = {}) { Icon(Icons.Filled.Favorite, contentDescription = null) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.PlainTooltip",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TooltipBox",
                "androidx.compose.material3.TooltipDefaults",
                "androidx.compose.material3.rememberTooltipState",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TooltipBoxDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TooltipBox\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TooltipBoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TooltipBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TooltipBoxDeepEmitter.sampleProps()
        assertEquals(TooltipBoxDeepEmitter.emit(sample).code, TooltipBoxDeepEmitter.emit(sample).code)
        assertEquals("", TooltipBoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TooltipBoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the PlainTooltip emitter. */
class PlainTooltipDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = PlainTooltipDeepEmitter.emit(PlainTooltipDeepEmitter.sampleProps())
        assertEquals(
            """
PlainTooltip( {
    Text("Favorite")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.PlainTooltip", "androidx.compose.material3.Text"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = PlainTooltipDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"PlainTooltip\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = PlainTooltipDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = PlainTooltipDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = PlainTooltipDeepEmitter.sampleProps()
        assertEquals(PlainTooltipDeepEmitter.emit(sample).code, PlainTooltipDeepEmitter.emit(sample).code)
        assertEquals("", PlainTooltipDeepEmitter.semanticsSpec(sample).role)
        assertTrue(PlainTooltipDeepEmitter.propNames.isNotEmpty())
    }
}
