/**
 * Golden tests for deepening Compose buttons emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the Button emitter. */
class ButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ButtonDeepEmitter.emit(ButtonDeepEmitter.sampleProps())
        assertEquals(
            """
Button(
    onClick = onSaveClick,
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
) {
    Text("Save")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.Button",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = ButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Button\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ButtonDeepEmitter.sampleProps()
        assertEquals(ButtonDeepEmitter.emit(sample).code, ButtonDeepEmitter.emit(sample).code)
        assertEquals("button", ButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the OutlinedButton emitter. */
class OutlinedButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = OutlinedButtonDeepEmitter.emit(OutlinedButtonDeepEmitter.sampleProps())
        assertEquals(
            """
OutlinedButton(
    onClick = onCancelClick,
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
) {
    Text("Cancel")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.OutlinedButton",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = OutlinedButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"OutlinedButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = OutlinedButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = OutlinedButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = OutlinedButtonDeepEmitter.sampleProps()
        assertEquals(OutlinedButtonDeepEmitter.emit(sample).code, OutlinedButtonDeepEmitter.emit(sample).code)
        assertEquals("button", OutlinedButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(OutlinedButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TextButton emitter. */
class TextButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TextButtonDeepEmitter.emit(TextButtonDeepEmitter.sampleProps())
        assertEquals(
            """
TextButton(
    onClick = onLearnMoreClick,
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
) {
    Text("Learn more")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TextButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = TextButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TextButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TextButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TextButtonDeepEmitter.sampleProps()
        assertEquals(TextButtonDeepEmitter.emit(sample).code, TextButtonDeepEmitter.emit(sample).code)
        assertEquals("button", TextButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TextButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ElevatedButton emitter. */
class ElevatedButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ElevatedButtonDeepEmitter.emit(ElevatedButtonDeepEmitter.sampleProps())
        assertEquals(
            """
ElevatedButton(
    onClick = onOpenClick,
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
) {
    Text("Open")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.ElevatedButton",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = ElevatedButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ElevatedButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ElevatedButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ElevatedButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ElevatedButtonDeepEmitter.sampleProps()
        assertEquals(ElevatedButtonDeepEmitter.emit(sample).code, ElevatedButtonDeepEmitter.emit(sample).code)
        assertEquals("button", ElevatedButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ElevatedButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FilledTonalButton emitter. */
class FilledTonalButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FilledTonalButtonDeepEmitter.emit(FilledTonalButtonDeepEmitter.sampleProps())
        assertEquals(
            """
FilledTonalButton(
    onClick = onShareClick,
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
        },
) {
    Text("Share")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.FilledTonalButton",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = FilledTonalButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FilledTonalButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FilledTonalButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FilledTonalButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FilledTonalButtonDeepEmitter.sampleProps()
        assertEquals(FilledTonalButtonDeepEmitter.emit(sample).code, FilledTonalButtonDeepEmitter.emit(sample).code)
        assertEquals("button", FilledTonalButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FilledTonalButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the IconButton emitter. */
class IconButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = IconButtonDeepEmitter.emit(IconButtonDeepEmitter.sampleProps())
        assertEquals(
            """
IconButton(
    onClick = onCloseClick,
    modifier = Modifier
        .size(48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Close"
        },
) {
    Icon(Icons.Filled.Close, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Close",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = IconButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"IconButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = IconButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = IconButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = IconButtonDeepEmitter.sampleProps()
        assertEquals(IconButtonDeepEmitter.emit(sample).code, IconButtonDeepEmitter.emit(sample).code)
        assertEquals("button", IconButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(IconButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FilledIconButton emitter. */
class FilledIconButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FilledIconButtonDeepEmitter.emit(FilledIconButtonDeepEmitter.sampleProps())
        assertEquals(
            """
FilledIconButton(
    onClick = onPlayClick,
    modifier = Modifier
        .size(48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Play"
        },
) {
    Icon(Icons.Filled.PlayArrow, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.PlayArrow",
                "androidx.compose.material3.FilledIconButton",
                "androidx.compose.material3.Icon",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = FilledIconButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FilledIconButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FilledIconButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FilledIconButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FilledIconButtonDeepEmitter.sampleProps()
        assertEquals(FilledIconButtonDeepEmitter.emit(sample).code, FilledIconButtonDeepEmitter.emit(sample).code)
        assertEquals("button", FilledIconButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FilledIconButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FilledTonalIconButton emitter. */
class FilledTonalIconButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FilledTonalIconButtonDeepEmitter.emit(FilledTonalIconButtonDeepEmitter.sampleProps())
        assertEquals(
            """
FilledTonalIconButton(
    onClick = onEditClick,
    modifier = Modifier
        .size(48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Edit"
        },
) {
    Icon(Icons.Filled.Edit, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Edit",
                "androidx.compose.material3.FilledTonalIconButton",
                "androidx.compose.material3.Icon",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = FilledTonalIconButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FilledTonalIconButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FilledTonalIconButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FilledTonalIconButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FilledTonalIconButtonDeepEmitter.sampleProps()
        assertEquals(
            FilledTonalIconButtonDeepEmitter.emit(sample).code,
            FilledTonalIconButtonDeepEmitter.emit(sample).code,
        )
        assertEquals("button", FilledTonalIconButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FilledTonalIconButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the OutlinedIconButton emitter. */
class OutlinedIconButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = OutlinedIconButtonDeepEmitter.emit(OutlinedIconButtonDeepEmitter.sampleProps())
        assertEquals(
            """
OutlinedIconButton(
    onClick = onFavoriteClick,
    modifier = Modifier
        .size(48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Favorite"
        },
) {
    Icon(Icons.Filled.FavoriteBorder, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.FavoriteBorder",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.OutlinedIconButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = OutlinedIconButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"OutlinedIconButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = OutlinedIconButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = OutlinedIconButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = OutlinedIconButtonDeepEmitter.sampleProps()
        assertEquals(OutlinedIconButtonDeepEmitter.emit(sample).code, OutlinedIconButtonDeepEmitter.emit(sample).code)
        assertEquals("button", OutlinedIconButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(OutlinedIconButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FloatingActionButton emitter. */
class FloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FloatingActionButtonDeepEmitter.emit(FloatingActionButtonDeepEmitter.sampleProps())
        assertEquals(
            """
FloatingActionButton(
    onClick = onCreateClick,
    modifier = Modifier
        .size(56.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Create"
        },
) {
    Icon(Icons.Filled.Add, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Add",
                "androidx.compose.material3.FloatingActionButton",
                "androidx.compose.material3.Icon",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = FloatingActionButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FloatingActionButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FloatingActionButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FloatingActionButtonDeepEmitter.sampleProps()
        assertEquals(
            FloatingActionButtonDeepEmitter.emit(sample).code,
            FloatingActionButtonDeepEmitter.emit(sample).code,
        )
        assertEquals("button", FloatingActionButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FloatingActionButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ExtendedFloatingActionButton emitter. */
class ExtendedFloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted =
            ExtendedFloatingActionButtonDeepEmitter.emit(
                ExtendedFloatingActionButtonDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
ExtendedFloatingActionButton(
    onClick = onComposeClick,
    text = { Text("Compose") },
    icon = { Icon(Icons.Filled.Edit, contentDescription = null) },
    modifier = Modifier
        .sizeIn(minHeight = 56.dp)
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
                "androidx.compose.material.icons.filled.Edit",
                "androidx.compose.material3.ExtendedFloatingActionButton",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = ExtendedFloatingActionButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ExtendedFloatingActionButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ExtendedFloatingActionButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ExtendedFloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ExtendedFloatingActionButtonDeepEmitter.sampleProps()
        assertEquals(
            ExtendedFloatingActionButtonDeepEmitter.emit(sample).code,
            ExtendedFloatingActionButtonDeepEmitter.emit(sample).code,
        )
        assertEquals("button", ExtendedFloatingActionButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ExtendedFloatingActionButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SmallFloatingActionButton emitter. */
class SmallFloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SmallFloatingActionButtonDeepEmitter.emit(SmallFloatingActionButtonDeepEmitter.sampleProps())
        assertEquals(
            """
SmallFloatingActionButton(
    onClick = onAddClick,
    modifier = Modifier
        .size(40.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Add"
        },
) {
    Icon(Icons.Filled.Add, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Add",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.SmallFloatingActionButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = SmallFloatingActionButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"SmallFloatingActionButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SmallFloatingActionButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SmallFloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SmallFloatingActionButtonDeepEmitter.sampleProps()
        assertEquals(
            SmallFloatingActionButtonDeepEmitter.emit(sample).code,
            SmallFloatingActionButtonDeepEmitter.emit(sample).code,
        )
        assertEquals("button", SmallFloatingActionButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SmallFloatingActionButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LargeFloatingActionButton emitter. */
class LargeFloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LargeFloatingActionButtonDeepEmitter.emit(LargeFloatingActionButtonDeepEmitter.sampleProps())
        assertEquals(
            """
LargeFloatingActionButton(
    onClick = onCameraClick,
    modifier = Modifier
        .size(96.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            contentDescription = "Take photo"
        },
) {
    Icon(Icons.Filled.CameraAlt, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.CameraAlt",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.LargeFloatingActionButton",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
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
        val preview = LargeFloatingActionButtonDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LargeFloatingActionButton\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LargeFloatingActionButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LargeFloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LargeFloatingActionButtonDeepEmitter.sampleProps()
        assertEquals(
            LargeFloatingActionButtonDeepEmitter.emit(sample).code,
            LargeFloatingActionButtonDeepEmitter.emit(sample).code,
        )
        assertEquals("button", LargeFloatingActionButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LargeFloatingActionButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SegmentedButton emitter. */
class SegmentedButtonDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SegmentedButtonDeepEmitter.emit(SegmentedButtonDeepEmitter.sampleProps())
        assertEquals(
            """
SegmentedButton(
    selected = true,
    onClick = onDayClick,
    label = { Text("Day") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Button
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.SegmentedButton",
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
        val hoisted = SegmentedButtonDeepEmitter.emitHoisted(SegmentedButtonDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SegmentedButtonDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SegmentedButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SegmentedButtonDeepEmitter.sampleProps()
        assertEquals(SegmentedButtonDeepEmitter.emit(sample).code, SegmentedButtonDeepEmitter.emit(sample).code)
        assertEquals("button", SegmentedButtonDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SegmentedButtonDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SingleChoiceSegmentedButtonRow emitter. */
class SingleChoiceSegmentedButtonRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted =
            SingleChoiceSegmentedButtonRowDeepEmitter.emit(
                SingleChoiceSegmentedButtonRowDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
    SegmentedButton(selected = 0 == 1, onClick = { onRangeSelected(0) }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3), label = { Text("Day") })
    SegmentedButton(selected = 1 == 1, onClick = { onRangeSelected(1) }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3), label = { Text("Week") })
    SegmentedButton(selected = 2 == 1, onClick = { onRangeSelected(2) }, shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3), label = { Text("Month") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.SegmentedButton",
                "androidx.compose.material3.SegmentedButtonDefaults",
                "androidx.compose.material3.SingleChoiceSegmentedButtonRow",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted =
            SingleChoiceSegmentedButtonRowDeepEmitter
                .emitHoisted(SingleChoiceSegmentedButtonRowDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedIndex by rememberSaveable { mutableIntStateOf(1)"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SingleChoiceSegmentedButtonRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SingleChoiceSegmentedButtonRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SingleChoiceSegmentedButtonRowDeepEmitter.sampleProps()
        assertEquals(
            SingleChoiceSegmentedButtonRowDeepEmitter.emit(sample).code,
            SingleChoiceSegmentedButtonRowDeepEmitter.emit(sample).code,
        )
        assertEquals("", SingleChoiceSegmentedButtonRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SingleChoiceSegmentedButtonRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the MultiChoiceSegmentedButtonRow emitter. */
class MultiChoiceSegmentedButtonRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted =
            MultiChoiceSegmentedButtonRowDeepEmitter.emit(
                MultiChoiceSegmentedButtonRowDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
MultiChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
    SegmentedButton(checked = true, onCheckedChange = { onFormatToggled(0) }, shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3), label = { Text("Bold") })
    SegmentedButton(checked = false, onCheckedChange = { onFormatToggled(1) }, shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3), label = { Text("Italic") })
    SegmentedButton(checked = true, onCheckedChange = { onFormatToggled(2) }, shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3), label = { Text("Underline") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.MultiChoiceSegmentedButtonRow",
                "androidx.compose.material3.SegmentedButton",
                "androidx.compose.material3.SegmentedButtonDefaults",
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
        val preview = MultiChoiceSegmentedButtonRowDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"MultiChoiceSegmentedButtonRow\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MultiChoiceSegmentedButtonRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = MultiChoiceSegmentedButtonRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = MultiChoiceSegmentedButtonRowDeepEmitter.sampleProps()
        assertEquals(
            MultiChoiceSegmentedButtonRowDeepEmitter.emit(sample).code,
            MultiChoiceSegmentedButtonRowDeepEmitter.emit(sample).code,
        )
        assertEquals("", MultiChoiceSegmentedButtonRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(MultiChoiceSegmentedButtonRowDeepEmitter.propNames.isNotEmpty())
    }
}
