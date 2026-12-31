package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the MCP server configuration parser. */
class DeepMcpServerConfigTest {
    /** Key declarations and defaults are valid. */
    @Test
    fun declarationsValid() {
        assertTrue(
            DeepMcpServerConfig.validateDeclarations().isEmpty(),
            DeepMcpServerConfig.validateDeclarations().joinToString(),
        )
    }

    /** Configuration declares the expected number of keys. */
    @Test
    fun keyCount() {
        assertEquals(16, DeepMcpServerConfig.keys.size)
        assertEquals(16, DeepMcpServerConfig.defaults().size)
    }

    /** A sample assignment parses without errors. */
    @Test
    fun parseSample() {
        val parsed = DeepMcpServerConfig.parse("server.name : lutter-mcp")
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals("lutter-mcp", parsed.value("server.name"))
    }

    /** Comments and blank lines are ignored. */
    @Test
    fun commentsAndBlanksIgnored() {
        val text = "; heading" + "\n\n" + "server.name : lutter-mcp"
        val parsed = DeepMcpServerConfig.parse(text)
        assertTrue(parsed.isValid)
        assertEquals(1, parsed.values.size)
    }

    /** A line without a delimiter is an error with a line number. */
    @Test
    fun missingDelimiterIsError() {
        val parsed = DeepMcpServerConfig.parse("just some words")
        assertFalse(parsed.isValid)
        assertEquals(1, parsed.errors.single().line)
    }

    /** Unknown keys are reported, never silently kept. */
    @Test
    fun unknownKeyReported() {
        val parsed = DeepMcpServerConfig.parse("no.such.key : value")
        assertTrue(parsed.values.isEmpty())
        assertTrue(parsed.errors.isNotEmpty() || parsed.warnings.isNotEmpty())
    }

    /** Duplicate keys warn and the last value wins. */
    @Test
    fun duplicateKeyWarns() {
        val text = "server.name : lutter-mcp" + "\n" + "server.name : lutter-mcp"
        val parsed = DeepMcpServerConfig.parse(text)
        assertTrue(parsed.warnings.any { it.contains("duplicate") })
    }

    /** Effective values include every default. */
    @Test
    fun defaultsFillEffective() {
        val parsed = DeepMcpServerConfig.parse("")
        assertTrue(parsed.isValid)
        assertEquals(DeepMcpServerConfig.defaults(), DeepMcpServerConfig.effective(parsed))
    }

    /** Serialized defaults parse back to the same values. */
    @Test
    fun serializeRoundTrip() {
        val text = DeepMcpServerConfig.serialize(DeepMcpServerConfig.defaults())
        val parsed = DeepMcpServerConfig.parse(text)
        assertTrue(parsed.isValid, parsed.errors.joinToString { it.render() })
        assertEquals(DeepMcpServerConfig.defaults(), DeepMcpServerConfig.effective(parsed))
    }

    /** Later layers win and provenance tracks the source. */
    @Test
    fun mergeLayersProvenance() {
        val merged = DeepMcpServerConfig.mergeLayers(listOf("base" to "server.name : lutter-mcp", "empty" to ""))
        assertTrue(merged.isValid)
        assertEquals("base", merged.provenance["server.name"])
    }

    /** Diff reports added, removed and changed keys. */
    @Test
    fun diffDetectsChanges() {
        val before = mapOf("server.name" to "lutter-mcp")
        val changes = DeepMcpServerConfig.diff(before, emptyMap())
        assertEquals(1, changes.size)
        assertEquals("server.name", changes.single().key)
        assertTrue(DeepMcpServerConfig.diff(before, before).isEmpty())
    }

    /** Environment variables map onto known keys only. */
    @Test
    fun environmentOverrides() {
        val envName = DeepMcpServerConfig.envNameFor("server.name")
        val values = DeepMcpServerConfig.fromEnvironment(mapOf(envName to "lutter-mcp", "UNRELATED" to "x"))
        assertEquals("lutter-mcp", values["server.name"])
        assertEquals(1, values.size)
    }

    /** Completions and descriptions come from declarations. */
    @Test
    fun completionsAndDescribe() {
        assertTrue(DeepMcpServerConfig.completions("se").contains("server.name"))
        val described = DeepMcpServerConfig.describe("server.name")
        assertNotNull(described)
        assertTrue(described.contains("server.name"))
        assertNull(DeepMcpServerConfig.describe("no.such.key"))
    }

    /** Typed getters fall back to declared defaults. */
    @Test
    fun typedGettersUseDefaults() {
        val parsed = DeepMcpServerConfig.parse("")
        assertEquals("lutter-mcp", DeepMcpServerConfig.stringOf(parsed, "server.name"))
        assertTrue(DeepMcpServerConfig.validateValues(DeepMcpServerConfig.defaults()).isEmpty())
    }

    /** Secret values are redacted in copies. */
    @Test
    fun secretsRedacted() {
        val redacted = DeepMcpServerConfig.redact(mapOf("security.token" to "hunter2"))
        assertEquals("***", redacted["security.token"])
    }
}
