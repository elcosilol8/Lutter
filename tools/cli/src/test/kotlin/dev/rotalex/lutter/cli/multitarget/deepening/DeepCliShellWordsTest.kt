package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for shell word handling. */
class DeepCliShellWordsTest {
    /** POSIX tokenizing honors quotes and escapes. */
    @Test
    fun posixTokenize() {
        val words =
            DeepCliShellWords.tokenize(
                "lutter generate --name 'my app' \"two words\" plain\\ space",
                DeepCliShell.BASH,
            )
        assertEquals(
            listOf("lutter", "generate", "--name", "my app", "two words", "plain space"),
            words,
        )
    }

    /** Comments at word boundaries end the line. */
    @Test
    fun commentsEndLine() {
        assertEquals(
            listOf("lutter", "validate"),
            DeepCliShellWords.tokenize("lutter validate # strict later", DeepCliShell.ZSH),
        )
        assertEquals(
            listOf("a#b"),
            DeepCliShellWords.tokenize("a#b", DeepCliShell.BASH),
        )
    }

    /** POSIX quoting round trips awkward words. */
    @Test
    fun posixQuoteRoundTrip() {
        val words = listOf("plain", "two words", "it's", "", "a\$b", "semi;colon")
        assertTrue(DeepCliShellWords.roundTrips(words, DeepCliShell.BASH))
        assertTrue(DeepCliShellWords.roundTrips(words, DeepCliShell.ZSH))
        assertEquals("plain", DeepCliShellWords.quote("plain", DeepCliShell.BASH))
    }

    /** Fish quoting round trips awkward words. */
    @Test
    fun fishQuoteRoundTrip() {
        val words = listOf("plain", "two words", "it's", "back\\slash")
        assertTrue(DeepCliShellWords.roundTrips(words, DeepCliShell.FISH))
    }

    /** PowerShell quoting round trips awkward words. */
    @Test
    fun powershellQuoteRoundTrip() {
        val words = listOf("plain", "two words", "it's", "a\$b")
        assertTrue(DeepCliShellWords.roundTrips(words, DeepCliShell.POWERSHELL))
        assertEquals("'it''s'", DeepCliShellWords.quote("it's", DeepCliShell.POWERSHELL))
    }

    /** Cmd quoting round trips awkward words. */
    @Test
    fun cmdQuoteRoundTrip() {
        val words = listOf("plain", "two words", "a&b")
        assertTrue(DeepCliShellWords.roundTrips(words, DeepCliShell.CMD))
    }

    /** Safe words stay unquoted and specials do not. */
    @Test
    fun needsQuoting() {
        assertFalse(DeepCliShellWords.needsQuoting("--target=flutter", DeepCliShell.BASH))
        assertTrue(DeepCliShellWords.needsQuoting("two words", DeepCliShell.BASH))
        assertTrue(DeepCliShellWords.needsQuoting("", DeepCliShell.BASH))
        assertTrue(DeepCliShellWords.needsQuoting("a&b", DeepCliShell.CMD))
    }

    /** Compound lines split on top level operators only. */
    @Test
    fun splitChain() {
        val segments =
            DeepCliShellWords.splitChain(
                "lutter validate && lutter generate --name 'a && b' | tee log ; echo done",
                DeepCliShell.BASH,
            )
        assertEquals(4, segments.size)
        assertEquals("", segments[0].operatorBefore)
        assertEquals("&&", segments[1].operatorBefore)
        assertTrue(segments[1].words.contains("a && b"))
        assertEquals("|", segments[2].operatorBefore)
        assertEquals(";", segments[3].operatorBefore)
    }

    /** POSIX environment expansion supports defaults. */
    @Test
    fun expandEnvPosix() {
        val env = mapOf("HOME" to "/home/jess", "EMPTY" to "")
        assertEquals("/home/jess/app", DeepCliShellWords.expandEnv("\$HOME/app", env, DeepCliShell.BASH))
        assertEquals("fallback", DeepCliShellWords.expandEnv("\${MISSING:-fallback}", env, DeepCliShell.BASH))
        assertEquals("fallback", DeepCliShellWords.expandEnv("\${EMPTY:-fallback}", env, DeepCliShell.BASH))
        assertEquals("", DeepCliShellWords.expandEnv("\${EMPTY-fallback}", env, DeepCliShell.BASH))
        assertEquals("", DeepCliShellWords.expandEnv("\$MISSING", env, DeepCliShell.BASH))
    }

    /** PowerShell and cmd expansion forms work. */
    @Test
    fun expandEnvOtherShells() {
        val env = mapOf("HOME" to "/home/jess", "PATH" to "C:/bin")
        assertEquals("/home/jess", DeepCliShellWords.expandEnv("\$env:HOME", env, DeepCliShell.POWERSHELL))
        assertEquals("C:/bin", DeepCliShellWords.expandEnv("%PATH%", env, DeepCliShell.CMD))
    }

    /** Tilde expansion only applies at the start. */
    @Test
    fun expandTilde() {
        assertEquals("/home/jess", DeepCliShellWords.expandTilde("~", "/home/jess"))
        assertEquals("/home/jess/app", DeepCliShellWords.expandTilde("~/app", "/home/jess/"))
        assertEquals("a/~", DeepCliShellWords.expandTilde("a/~", "/home/jess"))
        assertEquals(
            listOf("/home/jess/app"),
            DeepCliShellWords.expandAll(listOf("~/app"), emptyMap(), "/home/jess", DeepCliShell.BASH),
        )
    }

    /** Completion escaping differs per shell. */
    @Test
    fun completionEscaping() {
        assertEquals("a\\:b\\ c", DeepCliShellWords.escapeForCompletion("a:b c", DeepCliShell.ZSH))
        assertEquals("a\\ b", DeepCliShellWords.escapeForCompletion("a b", DeepCliShell.BASH))
    }
}
