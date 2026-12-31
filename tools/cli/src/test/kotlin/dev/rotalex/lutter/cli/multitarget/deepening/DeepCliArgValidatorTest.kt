package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the command argument validator. */
class DeepCliArgValidatorTest {
    /** Field declarations are internally consistent. */
    @Test
    fun declarationsValid() {
        assertTrue(
            DeepCliArgValidator.validateDeclarations().isEmpty(),
            DeepCliArgValidator.validateDeclarations().joinToString(),
        )
    }

    /** Validator declares the expected fields. */
    @Test
    fun fieldCount() {
        assertEquals(18, DeepCliArgValidator.fields.size)
        assertEquals(6, DeepCliArgValidator.knownGroups().size)
    }

    /** The generated example validates cleanly. */
    @Test
    fun exampleValidates() {
        val result = DeepCliArgValidator.validate(DeepCliArgValidator.example())
        assertTrue(result.isValid, result.issues.joinToString { it.render() })
    }

    /** Example also satisfies group requirements. */
    @Test
    fun exampleValidatesForGroup() {
        val result = DeepCliArgValidator.validate(DeepCliArgValidator.example(), group = "generate")
        assertTrue(result.isValid, result.issues.joinToString { it.render() })
    }

    /** Unknown fields are errors in strict mode. */
    @Test
    fun unknownFieldStrict() {
        val input = DeepCliArgValidator.example() + ("mystery" to "x")
        val strict = DeepCliArgValidator.validate(input)
        assertFalse(strict.isValid)
        assertTrue(strict.errors().any { it.code == "unknown-field" })
        val lenient = DeepCliArgValidator.validate(input, strictUnknown = false)
        assertTrue(lenient.isValid)
        assertTrue(lenient.warnings().any { it.code == "unknown-field" })
    }

    /** Missing required fields are reported by name. */
    @Test
    fun missingRequired() {
        val missing = DeepCliArgValidator.missingRequired(emptyMap())
        val result = DeepCliArgValidator.validate(emptyMap())
        for (name in missing) {
            assertTrue(result.errors().any { it.field == name })
        }
    }

    /** Unknown groups are rejected with a typed issue. */
    @Test
    fun unknownGroup() {
        val result = DeepCliArgValidator.validate(DeepCliArgValidator.example(), group = "no-such-group")
        assertFalse(result.isValid)
        assertTrue(result.errors().any { it.code.startsWith("unknown-") })
    }

    /** Group requirements include global requirements. */
    @Test
    fun requiredFieldsForGroup() {
        val required = DeepCliArgValidator.requiredFieldsFor("generate")
        for (name in DeepCliArgValidator.fields.filter { it.required }.map { it.name }) {
            assertTrue(name in required)
        }
    }

    /** Defaults are applied for absent fields. */
    @Test
    fun defaultsApplied() {
        val result = DeepCliArgValidator.validate(DeepCliArgValidator.example())
        for (spec in DeepCliArgValidator.fields) {
            if (spec.defaultValue != null) {
                assertNotNull(result.value(spec.name))
            }
        }
    }

    /** Description table covers every field. */
    @Test
    fun describeCoversFields() {
        val text = DeepCliArgValidator.describe()
        assertEquals(20, text.lines().size)
        assertTrue(text.contains("document"))
    }

    /** Canonical forms normalize booleans, enums and lists. */
    @Test
    fun canonicalization() {
        for (spec in DeepCliArgValidator.fields) {
            when (spec.kind) {
                DeepCliArgFieldKind.BOOLEAN -> {
                    assertEquals("true", DeepCliArgValidator.canonical(spec, "yes"))
                }

                DeepCliArgFieldKind.STRING_LIST -> {
                    assertEquals("a, b", DeepCliArgValidator.canonical(spec, "a, b, a"))
                }

                DeepCliArgFieldKind.ENUM -> {
                    val choice = spec.choices.first()
                    assertEquals(choice, DeepCliArgValidator.canonical(spec, choice.uppercase()))
                }

                else -> {
                    Unit
                }
            }
        }
    }

    /** Clearly bad values produce field errors. */
    @Test
    fun badValuesRejected() {
        for (spec in DeepCliArgValidator.fields) {
            val bad =
                when (spec.kind) {
                    DeepCliArgFieldKind.INT, DeepCliArgFieldKind.DOUBLE -> "not-a-number"
                    DeepCliArgFieldKind.BOOLEAN -> "maybe"
                    DeepCliArgFieldKind.ENUM -> "not-a-choice-zzz"
                    DeepCliArgFieldKind.IDENTIFIER -> "Not Valid!"
                    DeepCliArgFieldKind.PATH -> "../escape"
                    else -> null
                }
            if (bad != null) {
                assertTrue(
                    DeepCliArgValidator
                        .validateField(spec, bad)
                        .any { it.severity == DeepCliArgSeverity.ERROR },
                )
            }
        }
    }
}
