package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the tool request validator. */
class DeepMcpRequestValidatorTest {
    /** Field declarations are internally consistent. */
    @Test
    fun declarationsValid() {
        assertTrue(
            DeepMcpRequestValidator.validateDeclarations().isEmpty(),
            DeepMcpRequestValidator.validateDeclarations().joinToString(),
        )
    }

    /** Validator declares the expected fields. */
    @Test
    fun fieldCount() {
        assertEquals(16, DeepMcpRequestValidator.fields.size)
        assertEquals(9, DeepMcpRequestValidator.knownGroups().size)
    }

    /** The generated example validates cleanly. */
    @Test
    fun exampleValidates() {
        val result = DeepMcpRequestValidator.validate(DeepMcpRequestValidator.example())
        assertTrue(result.isValid, result.issues.joinToString { it.render() })
    }

    /** Example also satisfies group requirements. */
    @Test
    fun exampleValidatesForGroup() {
        val result = DeepMcpRequestValidator.validate(DeepMcpRequestValidator.example(), group = "generate_code")
        assertTrue(result.isValid, result.issues.joinToString { it.render() })
    }

    /** Unknown fields are errors in strict mode. */
    @Test
    fun unknownFieldStrict() {
        val input = DeepMcpRequestValidator.example() + ("mystery" to "x")
        val strict = DeepMcpRequestValidator.validate(input)
        assertFalse(strict.isValid)
        assertTrue(strict.errors().any { it.code == "unknown-field" })
        val lenient = DeepMcpRequestValidator.validate(input, strictUnknown = false)
        assertTrue(lenient.isValid)
        assertTrue(lenient.warnings().any { it.code == "unknown-field" })
    }

    /** Missing required fields are reported by name. */
    @Test
    fun missingRequired() {
        val missing = DeepMcpRequestValidator.missingRequired(emptyMap())
        val result = DeepMcpRequestValidator.validate(emptyMap())
        for (name in missing) {
            assertTrue(result.errors().any { it.field == name })
        }
    }

    /** Unknown groups are rejected with a typed issue. */
    @Test
    fun unknownGroup() {
        val result = DeepMcpRequestValidator.validate(DeepMcpRequestValidator.example(), group = "no-such-group")
        assertFalse(result.isValid)
        assertTrue(result.errors().any { it.code.startsWith("unknown-") })
    }

    /** Group requirements include global requirements. */
    @Test
    fun requiredFieldsForGroup() {
        val required = DeepMcpRequestValidator.requiredFieldsFor("generate_code")
        for (name in DeepMcpRequestValidator.fields.filter { it.required }.map { it.name }) {
            assertTrue(name in required)
        }
    }

    /** Defaults are applied for absent fields. */
    @Test
    fun defaultsApplied() {
        val result = DeepMcpRequestValidator.validate(DeepMcpRequestValidator.example())
        for (spec in DeepMcpRequestValidator.fields) {
            if (spec.defaultValue != null) {
                assertNotNull(result.value(spec.name))
            }
        }
    }

    /** Description table covers every field. */
    @Test
    fun describeCoversFields() {
        val text = DeepMcpRequestValidator.describe()
        assertEquals(18, text.lines().size)
        assertTrue(text.contains("tool"))
    }

    /** Canonical forms normalize booleans, enums and lists. */
    @Test
    fun canonicalization() {
        for (spec in DeepMcpRequestValidator.fields) {
            when (spec.kind) {
                DeepMcpRequestFieldKind.BOOLEAN -> {
                    assertEquals("true", DeepMcpRequestValidator.canonical(spec, "yes"))
                }

                DeepMcpRequestFieldKind.STRING_LIST -> {
                    assertEquals("a, b", DeepMcpRequestValidator.canonical(spec, "a, b, a"))
                }

                DeepMcpRequestFieldKind.ENUM -> {
                    val choice = spec.choices.first()
                    assertEquals(choice, DeepMcpRequestValidator.canonical(spec, choice.uppercase()))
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
        for (spec in DeepMcpRequestValidator.fields) {
            val bad =
                when (spec.kind) {
                    DeepMcpRequestFieldKind.INT, DeepMcpRequestFieldKind.DOUBLE -> "not-a-number"
                    DeepMcpRequestFieldKind.BOOLEAN -> "maybe"
                    DeepMcpRequestFieldKind.ENUM -> "not-a-choice-zzz"
                    DeepMcpRequestFieldKind.IDENTIFIER -> "Not Valid!"
                    DeepMcpRequestFieldKind.PATH -> "../escape"
                    else -> null
                }
            if (bad != null) {
                assertTrue(
                    DeepMcpRequestValidator
                        .validateField(spec, bad)
                        .any { it.severity == DeepMcpRequestSeverity.ERROR },
                )
            }
        }
    }
}
