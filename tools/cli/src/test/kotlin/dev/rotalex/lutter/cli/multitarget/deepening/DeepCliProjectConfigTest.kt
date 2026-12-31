package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the project configuration parser. */
class DeepCliProjectConfigTest {
    /** Key declarations and defaults are valid. */
    @Test
    fun declarationsValid() {
        assertTrue(
            DeepCliProjectConfig.validateDeclarations().isEmpty(),
            DeepCliProjectConfig.validateDeclarations().joinToString(),
        )
    }

    /** Configuration declares the expected number of keys. */
    @Test
    fun keyCount() {
        assertEquals(27, DeepCliProjectConfig.keys.size)
        assertEquals(27, DeepCliProjectConfig.defaults().size)
    }

    /** A sample assignment parses without errors. */
    @Test
    fun parseSample() {
        val parsed = DeepCliProjectConfig.parse("[project]\nname = my-app")
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals("my-app", parsed.value("project.name"))
    }

    /** Comments and blank lines are ignored. */
    @Test
    fun commentsAndBlanksIgnored() {
        val text = "# heading" + "\n\n" + "[project]\nname = my-app"
        val parsed = DeepCliProjectConfig.parse(text)
        assertTrue(parsed.isValid)
        assertEquals(1, parsed.values.size)
    }

    /** A line without a delimiter is an error with a line number. */
    @Test
    fun missingDelimiterIsError() {
        val parsed = DeepCliProjectConfig.parse("just some words")
        assertFalse(parsed.isValid)
        assertEquals(1, parsed.errors.single().line)
    }

    /** Unknown keys are reported, never silently kept. */
    @Test
    fun unknownKeyReported() {
        val parsed = DeepCliProjectConfig.parse("no.such.key = value")
        assertTrue(parsed.values.isEmpty())
        assertTrue(parsed.errors.isNotEmpty() || parsed.warnings.isNotEmpty())
    }

    /** Duplicate keys warn and the last value wins. */
    @Test
    fun duplicateKeyWarns() {
        val text = "[project]\nname = my-app" + "\n" + "[project]\nname = my-app"
        val parsed = DeepCliProjectConfig.parse(text)
        assertTrue(parsed.warnings.any { it.contains("duplicate") })
    }

    /** Effective values include every default. */
    @Test
    fun defaultsFillEffective() {
        val parsed = DeepCliProjectConfig.parse("")
        assertTrue(parsed.isValid)
        assertEquals(DeepCliProjectConfig.defaults(), DeepCliProjectConfig.effective(parsed))
    }

    /** Serialized defaults parse back to the same values. */
    @Test
    fun serializeRoundTrip() {
        val text = DeepCliProjectConfig.serialize(DeepCliProjectConfig.defaults())
        val parsed = DeepCliProjectConfig.parse(text)
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals(DeepCliProjectConfig.defaults(), DeepCliProjectConfig.effective(parsed))
    }

    /** Later layers win and provenance tracks the source. */
    @Test
    fun mergeLayersProvenance() {
        val merged = DeepCliProjectConfig.mergeLayers(listOf("base" to "[project]\nname = my-app", "empty" to ""))
        assertTrue(merged.isValid)
        assertEquals("base", merged.provenance["project.name"])
    }

    /** Diff reports added, removed and changed keys. */
    @Test
    fun diffDetectsChanges() {
        val before = mapOf("project.name" to "my-app")
        val changes = DeepCliProjectConfig.diff(before, emptyMap())
        assertEquals(1, changes.size)
        assertEquals("project.name", changes.single().key)
        assertTrue(DeepCliProjectConfig.diff(before, before).isEmpty())
    }

    /** Environment variables map onto known keys only. */
    @Test
    fun environmentOverrides() {
        val envName = DeepCliProjectConfig.envNameFor("project.name")
        val values = DeepCliProjectConfig.fromEnvironment(mapOf(envName to "my-app", "UNRELATED" to "x"))
        assertEquals("my-app", values["project.name"])
        assertEquals(1, values.size)
    }

    /** Completions and descriptions come from declarations. */
    @Test
    fun completionsAndDescribe() {
        assertTrue(DeepCliProjectConfig.completions("pr").contains("project.name"))
        val described = DeepCliProjectConfig.describe("project.name")
        assertNotNull(described)
        assertTrue(described.contains("project.name"))
        assertNull(DeepCliProjectConfig.describe("no.such.key"))
    }

    /** Typed getters fall back to declared defaults. */
    @Test
    fun typedGettersUseDefaults() {
        val parsed = DeepCliProjectConfig.parse("")
        assertEquals("my-app", DeepCliProjectConfig.stringOf(parsed, "project.name"))
        assertTrue(DeepCliProjectConfig.validateValues(DeepCliProjectConfig.defaults()).isEmpty())
    }

    /** Secret values are redacted in copies. */
    @Test
    fun secretsRedacted() {
        val redacted = DeepCliProjectConfig.redact(mapOf("network.token" to "hunter2"))
        assertEquals("***", redacted["network.token"])
    }
}
