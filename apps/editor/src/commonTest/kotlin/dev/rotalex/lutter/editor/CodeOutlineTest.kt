package dev.rotalex.lutter.editor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The code screen's outline model: which lines of a generated file declare something jumpable.
 *
 * The screen itself only scrolls; every decision about what an entry is — member versus local,
 * declaration versus a keyword inside a string — is made in [codeOutline], so that is what is
 * asserted here, on text shaped like the generator's output rather than on a rendered window.
 */
class CodeOutlineTest {
    @Test
    fun `top level declarations of every kind are outlined in order`() {
        val outline =
            codeOutline(
                """
                package com.example

                import androidx.compose.runtime.Composable

                val title: String = "Home"

                var counter: Int = 0

                @Composable
                fun HomeScreen() {
                }

                class HomeState

                object HomeRoutes

                interface HomeActions
                """.trimIndent(),
            )

        assertEquals(
            listOf(
                "val title",
                "var counter",
                "fun HomeScreen",
                "class HomeState",
                "object HomeRoutes",
                "interface HomeActions",
            ),
            outline.map { it.label },
        )
        assertTrue(outline.all { it.depth == 0 }, "file level declarations have depth zero")
        assertEquals(5, outline.first().lineNumber, "the first val is on the fifth line")
    }

    @Test
    fun `members are outlined and locals inside functions are not`() {
        val outline =
            codeOutline(
                """
                class Counter {
                    var count: Int = 0

                    fun increment() {
                        val step = 1
                        count += step
                    }

                    val label: String
                        get() {
                            val prefix = "count"
                            return prefix
                        }
                }
                """.trimIndent(),
            )

        assertEquals(
            listOf("class Counter", "var count", "fun increment", "val label"),
            outline.map { it.label },
        )
        assertEquals(listOf(0, 1, 1, 1), outline.map { it.depth })
    }

    @Test
    fun `nested types outline their own members at their own depth`() {
        val outline =
            codeOutline(
                """
                class Outer {
                    class Inner {
                        fun act() {
                        }
                    }

                    companion object {
                        const val TAG: String = "outer"
                    }
                }
                """.trimIndent(),
            )

        assertEquals(
            listOf("class Outer", "class Inner", "fun act", "object companion", "val TAG"),
            outline.map { it.label },
        )
        assertEquals(listOf(0, 1, 2, 1, 2), outline.map { it.depth })
    }

    @Test
    fun `primary constructor properties are members of their class`() {
        val outline =
            codeOutline(
                """
                data class User(
                    val name: String,
                    var age: Int,
                    nickname: String,
                )
                """.trimIndent(),
            )

        assertEquals(listOf("class User", "val name", "var age"), outline.map { it.label })
        assertEquals(listOf(0, 1, 1), outline.map { it.depth })
        assertEquals(listOf(1, 2, 3), outline.map { it.lineNumber })
    }

    @Test
    fun `modifiers annotations and receivers do not hide the declared name`() {
        val outline =
            codeOutline(
                """
                @Composable
                internal fun HomeScreen() {
                }

                private suspend fun loadHome() {
                }

                fun String.shout(): String = uppercase()

                val String.initial: Char
                    get() = first()

                sealed interface HomeEvent

                enum class Tab {
                    HOME,
                    SETTINGS,
                }
                """.trimIndent(),
            )

        assertEquals(
            listOf(
                "fun HomeScreen",
                "fun loadHome",
                "fun shout",
                "val initial",
                "interface HomeEvent",
                "class Tab",
            ),
            outline.map { it.label },
        )
    }

    @Test
    fun `keywords and braces inside strings and comments declare nothing`() {
        val outline =
            codeOutline(
                """
                val template: String = "fun phantom() { val ghost = 1 }"

                val brace: Char = '{'

                /*
                 * class Commented {
                 *     fun hidden() {
                 *     }
                 * }
                 */
                // fun alsoHidden() {
                fun real() {
                    val text = "}"
                }

                val after: Int = 1
                """.trimIndent(),
            )

        assertEquals(listOf("val template", "val brace", "fun real", "val after"), outline.map { it.label })
        assertTrue(outline.all { it.depth == 0 }, "a brace in a literal opens no block")
    }

    @Test
    fun `interface members and abstract declarations are outlined without bodies`() {
        val outline =
            codeOutline(
                """
                interface Repository {
                    val name: String

                    fun load(): String
                }

                abstract class Base {
                    abstract fun render()
                }
                """.trimIndent(),
            )

        assertEquals(
            listOf("interface Repository", "val name", "fun load", "class Base", "fun render"),
            outline.map { it.label },
        )
    }

    @Test
    fun `empty and declaration free files outline nothing`() {
        assertEquals(emptyList(), codeOutline(""))
        assertEquals(emptyList(), codeOutline("package com.example\n\nimport kotlin.math.max\n"))
    }

    @Test
    fun `lines drop only the final newline and empty content has no lines`() {
        assertEquals(emptyList(), codeLines(""))
        assertEquals(listOf("one"), codeLines("one\n"))
        assertEquals(listOf("one", "", "three"), codeLines("one\n\nthree\n"))
    }

    @Test
    fun `the short name of a file is its last path segment`() {
        assertEquals("HomeScreen.kt", codeFileShortName("screens/HomeScreen.kt"))
        assertEquals("App.kt", codeFileShortName("App.kt"))
    }

    @Test
    fun `search matches whole lines ignoring case and a blank query matches nothing`() {
        val lines = listOf("fun HomeScreen() {", "    Text(\"home\")", "}", "val other = 1")

        assertEquals(listOf(0, 1), codeSearchMatches(lines, "HOME"))
        assertEquals(emptyList(), codeSearchMatches(lines, "missing"))
        assertEquals(emptyList(), codeSearchMatches(lines, "  "))
    }

    @Test
    fun `next and previous matches wrap around the ends`() {
        val matches = listOf(2, 5, 9)

        assertEquals(2, nextCodeMatch(matches, -1))
        assertEquals(5, nextCodeMatch(matches, 2))
        assertEquals(2, nextCodeMatch(matches, 9), "past the last match wraps to the first")
        assertEquals(9, previousCodeMatch(matches, 10))
        assertEquals(5, previousCodeMatch(matches, 9))
        assertEquals(9, previousCodeMatch(matches, 2), "before the first match wraps to the last")
        assertNull(nextCodeMatch(emptyList(), -1))
        assertNull(previousCodeMatch(emptyList(), 0))
    }
}
