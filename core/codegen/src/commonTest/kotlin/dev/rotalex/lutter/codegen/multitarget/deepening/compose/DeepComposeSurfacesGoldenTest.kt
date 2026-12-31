/**
 * Golden tests for deepening Compose surfaces emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the Card emitter. */
class CardDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = CardDeepEmitter.emit(CardDeepEmitter.sampleProps())
        assertEquals(
            """
Card(modifier = Modifier.fillMaxWidth()) {
    Text("Card body", Modifier.padding(16.dp))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.Card",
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
        val preview = CardDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Card\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CardDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = CardDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = CardDeepEmitter.sampleProps()
        assertEquals(CardDeepEmitter.emit(sample).code, CardDeepEmitter.emit(sample).code)
        assertEquals("", CardDeepEmitter.semanticsSpec(sample).role)
        assertTrue(CardDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ElevatedCard emitter. */
class ElevatedCardDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ElevatedCardDeepEmitter.emit(ElevatedCardDeepEmitter.sampleProps())
        assertEquals(
            """
ElevatedCard(onClick = onCardClick, modifier = Modifier.fillMaxWidth()) {
    Text("Elevated", Modifier.padding(16.dp))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.ElevatedCard",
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
        val preview = ElevatedCardDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ElevatedCard\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ElevatedCardDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ElevatedCardDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ElevatedCardDeepEmitter.sampleProps()
        assertEquals(ElevatedCardDeepEmitter.emit(sample).code, ElevatedCardDeepEmitter.emit(sample).code)
        assertEquals("", ElevatedCardDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ElevatedCardDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the OutlinedCard emitter. */
class OutlinedCardDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = OutlinedCardDeepEmitter.emit(OutlinedCardDeepEmitter.sampleProps())
        assertEquals(
            """
OutlinedCard(modifier = Modifier.fillMaxWidth()) {
    Text("Outlined", Modifier.padding(16.dp))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.OutlinedCard",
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
        val preview = OutlinedCardDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"OutlinedCard\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = OutlinedCardDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = OutlinedCardDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = OutlinedCardDeepEmitter.sampleProps()
        assertEquals(OutlinedCardDeepEmitter.emit(sample).code, OutlinedCardDeepEmitter.emit(sample).code)
        assertEquals("", OutlinedCardDeepEmitter.semanticsSpec(sample).role)
        assertTrue(OutlinedCardDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Surface emitter. */
class SurfaceDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SurfaceDeepEmitter.emit(SurfaceDeepEmitter.sampleProps())
        assertEquals(
            """
Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
    Text("Surface", Modifier.padding(16.dp))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.Surface",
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
        val preview = SurfaceDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Surface\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SurfaceDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SurfaceDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SurfaceDeepEmitter.sampleProps()
        assertEquals(SurfaceDeepEmitter.emit(sample).code, SurfaceDeepEmitter.emit(sample).code)
        assertEquals("", SurfaceDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SurfaceDeepEmitter.propNames.isNotEmpty())
    }
}
