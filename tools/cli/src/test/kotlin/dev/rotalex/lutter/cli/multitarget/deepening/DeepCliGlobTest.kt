package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for glob matching. */
class DeepCliGlobTest {
    /** Path normalization collapses dot segments. */
    @Test
    fun normalizePath() {
        assertEquals("a/c", DeepCliGlob.normalizePath("a/b/../c"))
        assertEquals("a/b", DeepCliGlob.normalizePath("./a\\b"))
        assertEquals("/a", DeepCliGlob.normalizePath("/x/../a"))
    }

    /** Star and question mark match within segments. */
    @Test
    fun starAndQuestion() {
        assertTrue(DeepCliGlob.matches("*.kt", "src/Main.kt"))
        assertFalse(DeepCliGlob.matches("*.kt", "src/Main.java"))
        assertTrue(DeepCliGlob.matches("src/?.kt", "src/A.kt"))
        assertFalse(DeepCliGlob.matches("src/?.kt", "src/AB.kt"))
        assertFalse(DeepCliGlob.matches("src/*.kt", "src/deep/A.kt"))
    }

    /** Double star crosses segment boundaries. */
    @Test
    fun doubleStar() {
        assertTrue(DeepCliGlob.matches("src/**/*.kt", "src/A.kt"))
        assertTrue(DeepCliGlob.matches("src/**/*.kt", "src/a/b/C.kt"))
        assertFalse(DeepCliGlob.matches("src/**/*.kt", "lib/A.kt"))
        assertTrue(DeepCliGlob.matches("**/*.json", "a/b/c.json"))
    }

    /** Character classes support ranges and negation. */
    @Test
    fun characterClasses() {
        assertTrue(DeepCliGlob.matches("[a-c].kt", "b.kt"))
        assertFalse(DeepCliGlob.matches("[a-c].kt", "z.kt"))
        assertTrue(DeepCliGlob.matches("[!a-c].kt", "z.kt"))
        assertFalse(DeepCliGlob.matches("[^0-9].kt", "7.kt"))
    }

    /** Braces expand alternatives including nesting. */
    @Test
    fun braceExpansion() {
        assertEquals(
            listOf("a.kt", "a.java"),
            DeepCliGlob.expandBraces("a.{kt,java}"),
        )
        assertTrue(DeepCliGlob.matches("src/{main,test}/**/*.kt", "src/test/A.kt"))
        assertEquals(listOf("plain"), DeepCliGlob.expandBraces("plain"))
    }

    /** Ignore pattern parsing reads markers. */
    @Test
    fun parsePattern() {
        val negated = DeepCliGlob.parsePattern("!keep.log")
        assertNotNull(negated)
        assertTrue(negated.negated)
        assertEquals("keep.log", negated.pattern)
        val directory = DeepCliGlob.parsePattern("/build/")
        assertNotNull(directory)
        assertTrue(directory.directoryOnly)
        assertTrue(directory.anchored)
        assertNull(DeepCliGlob.parsePattern("# comment"))
        assertNull(DeepCliGlob.parsePattern("  "))
    }

    /** Ignore rules apply last match wins with negation. */
    @Test
    fun ignoreRules() {
        val rules = listOf("*.log", "!keep.log", "build/")
        assertTrue(DeepCliGlob.isIgnored(rules, "app.log", false))
        assertFalse(DeepCliGlob.isIgnored(rules, "keep.log", false))
        assertTrue(DeepCliGlob.isIgnored(rules, "build/output.bin", false))
        assertFalse(DeepCliGlob.isIgnored(rules, "src/Main.kt", false))
    }

    /** Filtering keeps surviving paths in order. */
    @Test
    fun filterIgnored() {
        val kept =
            DeepCliGlob.filterIgnored(
                listOf("*.tmp"),
                listOf("a.kt", "b.tmp", "c.kt"),
            )
        assertEquals(listOf("a.kt", "c.kt"), kept)
    }

    /** Static prefix stops at the first magic segment. */
    @Test
    fun staticPrefix() {
        assertEquals("src/main", DeepCliGlob.staticPrefix("src/main/**/*.kt"))
        assertEquals("", DeepCliGlob.staticPrefix("*.kt"))
        assertEquals("docs", DeepCliGlob.staticPrefix("docs/readme.md"))
    }

    /** Literal patterns outrank wildcard patterns. */
    @Test
    fun specificity() {
        assertTrue(
            DeepCliGlob.specificity("src/Main.kt") >
                DeepCliGlob.specificity("src/*.kt"),
        )
        assertEquals(
            "src/Main.kt",
            DeepCliGlob.sortBySpecificity(listOf("**/*.kt", "src/Main.kt")).first(),
        )
    }

    /** Invalid patterns are reported. */
    @Test
    fun validatePatterns() {
        assertTrue(DeepCliGlob.validate("src/**/*.kt").isEmpty())
        assertTrue(DeepCliGlob.validate("[abc").isNotEmpty())
        assertTrue(DeepCliGlob.validate("{only}").isNotEmpty())
        assertTrue(DeepCliGlob.validate("").isNotEmpty())
    }

    /** Escaped magic characters match literally. */
    @Test
    fun escapedMagic() {
        assertTrue(DeepCliGlob.matches("a\\*.kt", "a*.kt"))
        assertFalse(DeepCliGlob.matches("a\\*.kt", "abc.kt"))
    }
}
