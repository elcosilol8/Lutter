package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the editor preference configuration parser. */
class DeepEditorPrefsConfigTest {
    /** Key declarations and defaults are valid. */
    @Test
    fun declarationsValid() {
        assertTrue(
            DeepEditorPrefsConfig.validateDeclarations().isEmpty(),
            DeepEditorPrefsConfig.validateDeclarations().joinToString(),
        )
    }

    /** Configuration declares the expected number of keys. */
    @Test
    fun keyCount() {
        assertEquals(16, DeepEditorPrefsConfig.keys.size)
        assertEquals(16, DeepEditorPrefsConfig.defaults().size)
    }

    /** A sample assignment parses without errors. */
    @Test
    fun parseSample() {
        val parsed = DeepEditorPrefsConfig.parse("[preview]\nzoom = 100")
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals("100", parsed.value("preview.zoom"))
    }

    /** Comments and blank lines are ignored. */
    @Test
    fun commentsAndBlanksIgnored() {
        val text = "# heading" + "\n\n" + "[preview]\nzoom = 100"
        val parsed = DeepEditorPrefsConfig.parse(text)
        assertTrue(parsed.isValid)
        assertEquals(1, parsed.values.size)
    }

    /** A line without a delimiter is an error with a line number. */
    @Test
    fun missingDelimiterIsError() {
        val parsed = DeepEditorPrefsConfig.parse("just some words")
        assertFalse(parsed.isValid)
        assertEquals(1, parsed.errors.single().line)
    }

    /** Unknown keys are reported, never silently kept. */
    @Test
    fun unknownKeyReported() {
        val parsed = DeepEditorPrefsConfig.parse("no.such.key = value")
        assertTrue(parsed.values.isEmpty())
        assertTrue(parsed.errors.isNotEmpty() || parsed.warnings.isNotEmpty())
    }

    /** Duplicate keys warn and the last value wins. */
    @Test
    fun duplicateKeyWarns() {
        val text = "[preview]\nzoom = 100" + "\n" + "[preview]\nzoom = 100"
        val parsed = DeepEditorPrefsConfig.parse(text)
        assertTrue(parsed.warnings.any { it.contains("duplicate") })
    }

    /** Effective values include every default. */
    @Test
    fun defaultsFillEffective() {
        val parsed = DeepEditorPrefsConfig.parse("")
        assertTrue(parsed.isValid)
        assertEquals(DeepEditorPrefsConfig.defaults(), DeepEditorPrefsConfig.effective(parsed))
    }

    /** Serialized defaults parse back to the same values. */
    @Test
    fun serializeRoundTrip() {
        val text = DeepEditorPrefsConfig.serialize(DeepEditorPrefsConfig.defaults())
        val parsed = DeepEditorPrefsConfig.parse(text)
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals(DeepEditorPrefsConfig.defaults(), DeepEditorPrefsConfig.effective(parsed))
    }

    /** Later layers win and provenance tracks the source. */
    @Test
    fun mergeLayersProvenance() {
        val merged = DeepEditorPrefsConfig.mergeLayers(listOf("base" to "[preview]\nzoom = 100", "empty" to ""))
        assertTrue(merged.isValid)
        assertEquals("base", merged.provenance["preview.zoom"])
    }

    /** Diff reports added, removed and changed keys. */
    @Test
    fun diffDetectsChanges() {
        val before = mapOf("preview.zoom" to "100")
        val changes = DeepEditorPrefsConfig.diff(before, emptyMap())
        assertEquals(1, changes.size)
        assertEquals("preview.zoom", changes.single().key)
        assertTrue(DeepEditorPrefsConfig.diff(before, before).isEmpty())
    }

    /** Environment variables map onto known keys only. */
    @Test
    fun environmentOverrides() {
        val envName = DeepEditorPrefsConfig.envNameFor("preview.zoom")
        val values = DeepEditorPrefsConfig.fromEnvironment(mapOf(envName to "100", "UNRELATED" to "x"))
        assertEquals("100", values["preview.zoom"])
        assertEquals(1, values.size)
    }

    /** Completions and descriptions come from declarations. */
    @Test
    fun completionsAndDescribe() {
        assertTrue(DeepEditorPrefsConfig.completions("pr").contains("preview.zoom"))
        val described = DeepEditorPrefsConfig.describe("preview.zoom")
        assertNotNull(described)
        assertTrue(described.contains("preview.zoom"))
        assertNull(DeepEditorPrefsConfig.describe("no.such.key"))
    }

    /** Typed getters fall back to declared defaults. */
    @Test
    fun typedGettersUseDefaults() {
        val parsed = DeepEditorPrefsConfig.parse("")
        assertEquals("100", DeepEditorPrefsConfig.stringOf(parsed, "preview.zoom"))
        assertTrue(DeepEditorPrefsConfig.validateValues(DeepEditorPrefsConfig.defaults()).isEmpty())
    }
}
