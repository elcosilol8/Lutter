/**
 * Golden tests for deepening Compose layout emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the Column emitter. */
class ColumnDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ColumnDeepEmitter.emit(ColumnDeepEmitter.sampleProps())
        assertEquals(
            """
Column(
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth().padding(16.dp),
) {
    Text("First")
    Text("Second")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Arrangement",
                "androidx.compose.foundation.layout.Column",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ColumnDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Column\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ColumnDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ColumnDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ColumnDeepEmitter.sampleProps()
        assertEquals(ColumnDeepEmitter.emit(sample).code, ColumnDeepEmitter.emit(sample).code)
        assertEquals("", ColumnDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ColumnDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Row emitter. */
class RowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = RowDeepEmitter.emit(RowDeepEmitter.sampleProps())
        assertEquals(
            """
Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth(),
) {
    Text("Left")
    Text("Right")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Arrangement",
                "androidx.compose.foundation.layout.Row",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = RowDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Row\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = RowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = RowDeepEmitter.sampleProps()
        assertEquals(RowDeepEmitter.emit(sample).code, RowDeepEmitter.emit(sample).code)
        assertEquals("", RowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(RowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Box emitter. */
class BoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = BoxDeepEmitter.emit(BoxDeepEmitter.sampleProps())
        assertEquals(
            """
Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
    Text("Centered")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Box",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Alignment",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = BoxDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Box\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = BoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = BoxDeepEmitter.sampleProps()
        assertEquals(BoxDeepEmitter.emit(sample).code, BoxDeepEmitter.emit(sample).code)
        assertEquals("", BoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(BoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the BoxWithConstraints emitter. */
class BoxWithConstraintsDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = BoxWithConstraintsDeepEmitter.emit(BoxWithConstraintsDeepEmitter.sampleProps())
        assertEquals(
            """
BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    if (maxWidth > 600.dp) Text("Wide") else Text("Narrow")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.BoxWithConstraints",
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = BoxWithConstraintsDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"BoxWithConstraints\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BoxWithConstraintsDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = BoxWithConstraintsDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = BoxWithConstraintsDeepEmitter.sampleProps()
        assertEquals(BoxWithConstraintsDeepEmitter.emit(sample).code, BoxWithConstraintsDeepEmitter.emit(sample).code)
        assertEquals("", BoxWithConstraintsDeepEmitter.semanticsSpec(sample).role)
        assertTrue(BoxWithConstraintsDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FlowRow emitter. */
class FlowRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FlowRowDeepEmitter.emit(FlowRowDeepEmitter.sampleProps())
        assertEquals(
            """
FlowRow(maxItemsInEachRow = 3, modifier = Modifier.fillMaxWidth()) {
    Text("Tag")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.FlowRow",
                "androidx.compose.foundation.layout.fillMaxWidth",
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
        val preview = FlowRowDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FlowRow\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FlowRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FlowRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FlowRowDeepEmitter.sampleProps()
        assertEquals(FlowRowDeepEmitter.emit(sample).code, FlowRowDeepEmitter.emit(sample).code)
        assertEquals("", FlowRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FlowRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the FlowColumn emitter. */
class FlowColumnDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = FlowColumnDeepEmitter.emit(FlowColumnDeepEmitter.sampleProps())
        assertEquals(
            """
FlowColumn(maxItemsInEachColumn = 4) {
    Text("Item")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.foundation.layout.FlowColumn", "androidx.compose.material3.Text"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = FlowColumnDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"FlowColumn\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FlowColumnDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = FlowColumnDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = FlowColumnDeepEmitter.sampleProps()
        assertEquals(FlowColumnDeepEmitter.emit(sample).code, FlowColumnDeepEmitter.emit(sample).code)
        assertEquals("", FlowColumnDeepEmitter.semanticsSpec(sample).role)
        assertTrue(FlowColumnDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ConstraintLayout emitter. */
class ConstraintLayoutDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ConstraintLayoutDeepEmitter.emit(ConstraintLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
ConstraintLayout(modifier = Modifier.fillMaxSize()) {
    val title = createRef()
    Text("Title", Modifier.constrainAs(title) { top.linkTo(parent.top) })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.constraintlayout.compose.ConstraintLayout",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ConstraintLayoutDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ConstraintLayout\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ConstraintLayoutDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ConstraintLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ConstraintLayoutDeepEmitter.sampleProps()
        assertEquals(ConstraintLayoutDeepEmitter.emit(sample).code, ConstraintLayoutDeepEmitter.emit(sample).code)
        assertEquals("", ConstraintLayoutDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ConstraintLayoutDeepEmitter.propNames.isNotEmpty())
    }
}
