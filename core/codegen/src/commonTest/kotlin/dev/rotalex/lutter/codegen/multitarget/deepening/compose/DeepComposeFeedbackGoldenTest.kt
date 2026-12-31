/**
 * Golden tests for deepening Compose feedback emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the AlertDialog emitter. */
class AlertDialogDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = AlertDialogDeepEmitter.emit(AlertDialogDeepEmitter.sampleProps())
        assertEquals(
            """
AlertDialog(
    onDismissRequest = onDialogDismiss,
    confirmButton = { TextButton(onClick = onDeleteConfirm) { Text("Delete") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    title = { Text("Delete file?") },
    text = { Text("This cannot be undone.") },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.AlertDialog",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TextButton",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = AlertDialogDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"AlertDialog\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AlertDialogDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = AlertDialogDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = AlertDialogDeepEmitter.sampleProps()
        assertEquals(AlertDialogDeepEmitter.emit(sample).code, AlertDialogDeepEmitter.emit(sample).code)
        assertEquals("", AlertDialogDeepEmitter.semanticsSpec(sample).role)
        assertTrue(AlertDialogDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Dialog emitter. */
class DialogDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DialogDeepEmitter.emit(DialogDeepEmitter.sampleProps())
        assertEquals(
            """
Dialog(onDismissRequest = onDialogDismiss) {
    Surface { Text("Custom dialog") }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.Text", "androidx.compose.ui.window.Dialog"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = DialogDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Dialog\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DialogDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DialogDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DialogDeepEmitter.sampleProps()
        assertEquals(DialogDeepEmitter.emit(sample).code, DialogDeepEmitter.emit(sample).code)
        assertEquals("", DialogDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DialogDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ModalBottomSheet emitter. */
class ModalBottomSheetDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ModalBottomSheetDeepEmitter.emit(ModalBottomSheetDeepEmitter.sampleProps())
        assertEquals(
            """
ModalBottomSheet(onDismissRequest = onSheetDismiss, modifier = Modifier.fillMaxWidth()) {
    Text("Sheet content")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.ModalBottomSheet",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ModalBottomSheetDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ModalBottomSheet\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ModalBottomSheetDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ModalBottomSheetDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ModalBottomSheetDeepEmitter.sampleProps()
        assertEquals(ModalBottomSheetDeepEmitter.emit(sample).code, ModalBottomSheetDeepEmitter.emit(sample).code)
        assertEquals("", ModalBottomSheetDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ModalBottomSheetDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Snackbar emitter. */
class SnackbarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SnackbarDeepEmitter.emit(SnackbarDeepEmitter.sampleProps())
        assertEquals(
            """
Snackbar(
    action = { TextButton(onClick = onUndoClick) { Text("Undo") } },
    dismissAction = { IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Dismiss") } },
    modifier = Modifier.padding(12.dp).semantics(mergeDescendants = true) { },
) {
    Text("Message sent")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.Snackbar",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TextButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = SnackbarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Snackbar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SnackbarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SnackbarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SnackbarDeepEmitter.sampleProps()
        assertEquals(SnackbarDeepEmitter.emit(sample).code, SnackbarDeepEmitter.emit(sample).code)
        assertEquals("", SnackbarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SnackbarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SnackbarHost emitter. */
class SnackbarHostDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SnackbarHostDeepEmitter.emit(SnackbarHostDeepEmitter.sampleProps())
        assertEquals(
            """
SnackbarHost()
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.SnackbarHost"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = SnackbarHostDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"SnackbarHost\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SnackbarHostDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SnackbarHostDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SnackbarHostDeepEmitter.sampleProps()
        assertEquals(SnackbarHostDeepEmitter.emit(sample).code, SnackbarHostDeepEmitter.emit(sample).code)
        assertEquals("", SnackbarHostDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SnackbarHostDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LinearProgressIndicator emitter. */
class LinearProgressIndicatorDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LinearProgressIndicatorDeepEmitter.emit(LinearProgressIndicatorDeepEmitter.sampleProps())
        assertEquals(
            """
LinearProgressIndicator(
    progress = { 0.65f },
    modifier = Modifier
        .fillMaxWidth()
        .semantics() {
            stateDescription = "65 percent"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.LinearProgressIndicator",
                "androidx.compose.ui.Modifier",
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
        val preview = LinearProgressIndicatorDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LinearProgressIndicator\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LinearProgressIndicatorDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LinearProgressIndicatorDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LinearProgressIndicatorDeepEmitter.sampleProps()
        assertEquals(
            LinearProgressIndicatorDeepEmitter.emit(sample).code,
            LinearProgressIndicatorDeepEmitter.emit(sample).code,
        )
        assertEquals("", LinearProgressIndicatorDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LinearProgressIndicatorDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the CircularProgressIndicator emitter. */
class CircularProgressIndicatorDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = CircularProgressIndicatorDeepEmitter.emit(CircularProgressIndicatorDeepEmitter.sampleProps())
        assertEquals(
            """
CircularProgressIndicator(
    progress = { 0.3f },
    modifier = Modifier
        .size(48.dp)
        .semantics() {
            stateDescription = "30 percent"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material3.CircularProgressIndicator",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = CircularProgressIndicatorDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"CircularProgressIndicator\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CircularProgressIndicatorDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = CircularProgressIndicatorDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = CircularProgressIndicatorDeepEmitter.sampleProps()
        assertEquals(
            CircularProgressIndicatorDeepEmitter.emit(sample).code,
            CircularProgressIndicatorDeepEmitter.emit(sample).code,
        )
        assertEquals("", CircularProgressIndicatorDeepEmitter.semanticsSpec(sample).role)
        assertTrue(CircularProgressIndicatorDeepEmitter.propNames.isNotEmpty())
    }
}
