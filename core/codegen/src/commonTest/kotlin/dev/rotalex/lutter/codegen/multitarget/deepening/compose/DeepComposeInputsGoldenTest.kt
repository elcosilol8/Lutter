
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Compose inputs emitters.
 *
 * Golden and validation tests for the TextField emitter.
 */
class TextFieldDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TextFieldDeepEmitter.emit(TextFieldDeepEmitter.sampleProps())
        assertEquals(
            """
TextField(
    value = "jessica@example.com",
    onValueChange = onEmailChange,
    label = { Text("Email") },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.text.KeyboardOptions",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TextField",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.text.input.KeyboardType",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = TextFieldDeepEmitter.emitHoisted(TextFieldDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var value by rememberSaveable { mutableStateOf(\"jessica@exam"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextFieldDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TextFieldDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TextFieldDeepEmitter.sampleProps()
        assertEquals(TextFieldDeepEmitter.emit(sample).code, TextFieldDeepEmitter.emit(sample).code)
        assertEquals("", TextFieldDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TextFieldDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the OutlinedTextField emitter. */
class OutlinedTextFieldDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = OutlinedTextFieldDeepEmitter.emit(OutlinedTextFieldDeepEmitter.sampleProps())
        assertEquals(
            """
OutlinedTextField(
    value = "Kotlin",
    onValueChange = onNameChange,
    label = { Text("Name") },
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.OutlinedTextField",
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
        val hoisted = OutlinedTextFieldDeepEmitter.emitHoisted(OutlinedTextFieldDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var value by rememberSaveable { mutableStateOf(\"Kotlin\") }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = OutlinedTextFieldDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = OutlinedTextFieldDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = OutlinedTextFieldDeepEmitter.sampleProps()
        assertEquals(OutlinedTextFieldDeepEmitter.emit(sample).code, OutlinedTextFieldDeepEmitter.emit(sample).code)
        assertEquals("", OutlinedTextFieldDeepEmitter.semanticsSpec(sample).role)
        assertTrue(OutlinedTextFieldDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SearchBar emitter. */
class SearchBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SearchBarDeepEmitter.emit(SearchBarDeepEmitter.sampleProps())
        assertEquals(
            """
SearchBar(
    query = "compose",
    onQueryChange = onQueryChange,
    onSearch = onSearch,
    active = true,
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.SearchBar",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = SearchBarDeepEmitter.emitHoisted(SearchBarDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var query by rememberSaveable { mutableStateOf(\"compose\") }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SearchBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SearchBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SearchBarDeepEmitter.sampleProps()
        assertEquals(SearchBarDeepEmitter.emit(sample).code, SearchBarDeepEmitter.emit(sample).code)
        assertEquals("", SearchBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SearchBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the DockedSearchBar emitter. */
class DockedSearchBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DockedSearchBarDeepEmitter.emit(DockedSearchBarDeepEmitter.sampleProps())
        assertEquals(
            """
DockedSearchBar(
    query = "slider",
    onQueryChange = onQueryChange,
    onSearch = onSearch,
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.DockedSearchBar",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = DockedSearchBarDeepEmitter.emitHoisted(DockedSearchBarDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var query by rememberSaveable { mutableStateOf(\"slider\") }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DockedSearchBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DockedSearchBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DockedSearchBarDeepEmitter.sampleProps()
        assertEquals(DockedSearchBarDeepEmitter.emit(sample).code, DockedSearchBarDeepEmitter.emit(sample).code)
        assertEquals("", DockedSearchBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DockedSearchBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ExposedDropdownMenuBox emitter. */
class ExposedDropdownMenuBoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ExposedDropdownMenuBoxDeepEmitter.emit(ExposedDropdownMenuBoxDeepEmitter.sampleProps())
        assertEquals(
            """
ExposedDropdownMenuBox(modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
        value = "Kotlin",
        onValueChange = {},
        label = { Text("Language") },
        readOnly = true,
        modifier = Modifier.menuAnchor().fillMaxWidth(),
    )
    ExposedDropdownMenu(expanded = false, onDismissRequest = { onExpandedChange(false) }) {
        DropdownMenuItem(text = { Text("Kotlin") }, onClick = { onLanguageSelected(0) })
        DropdownMenuItem(text = { Text("Java") }, onClick = { onLanguageSelected(1) })
        DropdownMenuItem(text = { Text("Dart") }, onClick = { onLanguageSelected(2) })
    }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.DropdownMenuItem",
                "androidx.compose.material3.ExposedDropdownMenu",
                "androidx.compose.material3.ExposedDropdownMenuBox",
                "androidx.compose.material3.OutlinedTextField",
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
        val hoisted = ExposedDropdownMenuBoxDeepEmitter.emitHoisted(ExposedDropdownMenuBoxDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var expanded by rememberSaveable { mutableStateOf(false) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ExposedDropdownMenuBoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ExposedDropdownMenuBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ExposedDropdownMenuBoxDeepEmitter.sampleProps()
        assertEquals(
            ExposedDropdownMenuBoxDeepEmitter.emit(sample).code,
            ExposedDropdownMenuBoxDeepEmitter.emit(sample).code,
        )
        assertEquals("", ExposedDropdownMenuBoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ExposedDropdownMenuBoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the DropdownMenu emitter. */
class DropdownMenuDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DropdownMenuDeepEmitter.emit(DropdownMenuDeepEmitter.sampleProps())
        assertEquals(
            """
DropdownMenu(expanded = true, onDismissRequest = onMenuDismiss) {
    DropdownMenuItem(text = { Text("Edit") }, onClick = { onMenuOptionSelected(0) })
    DropdownMenuItem(text = { Text("Duplicate") }, onClick = { onMenuOptionSelected(1) })
    DropdownMenuItem(text = { Text("Delete") }, onClick = { onMenuOptionSelected(2) })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.DropdownMenu",
                "androidx.compose.material3.DropdownMenuItem",
                "androidx.compose.material3.Text",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = DropdownMenuDeepEmitter.emitHoisted(DropdownMenuDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var expanded by remember { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DropdownMenuDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DropdownMenuDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DropdownMenuDeepEmitter.sampleProps()
        assertEquals(DropdownMenuDeepEmitter.emit(sample).code, DropdownMenuDeepEmitter.emit(sample).code)
        assertEquals("", DropdownMenuDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DropdownMenuDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the DropdownMenuItem emitter. */
class DropdownMenuItemDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = DropdownMenuItemDeepEmitter.emit(DropdownMenuItemDeepEmitter.sampleProps())
        assertEquals(
            """
DropdownMenuItem(
    text = { Text("Delete") },
    onClick = onDeleteClick,
    leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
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
                "androidx.compose.material.icons.filled.Delete",
                "androidx.compose.material3.DropdownMenuItem",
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
        val preview = DropdownMenuItemDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"DropdownMenuItem\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DropdownMenuItemDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = DropdownMenuItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = DropdownMenuItemDeepEmitter.sampleProps()
        assertEquals(DropdownMenuItemDeepEmitter.emit(sample).code, DropdownMenuItemDeepEmitter.emit(sample).code)
        assertEquals("button", DropdownMenuItemDeepEmitter.semanticsSpec(sample).role)
        assertTrue(DropdownMenuItemDeepEmitter.propNames.isNotEmpty())
    }
}
