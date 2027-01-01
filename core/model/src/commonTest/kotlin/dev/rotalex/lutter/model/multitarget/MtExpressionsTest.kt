package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtExpressionsTest {
    private val context: Map<String, MtValue> =
        mapOf(
            "cart" to
                MtValue.MapValue(
                    mapOf(
                        "total" to MtValue.Number(120.0),
                        "discount" to MtValue.Number(10.0),
                        "items" to MtValue.ListValue(listOf(MtValue.Text("a"), MtValue.Text("b"))),
                    ),
                ),
            "user" to
                MtValue.MapValue(
                    mapOf(
                        "name" to MtValue.Text("Ana"),
                        "admin" to MtValue.Bool(true),
                    ),
                ),
            "ready" to MtValue.Bool(true),
        )

    @Test
    fun arithmeticAndPrecedence() {
        assertEquals(MtValue.Number(7.0), MtExpressions.evaluate("1 + 2 * 3"))
        assertEquals(MtValue.Number(9.0), MtExpressions.evaluate("(1 + 2) * 3"))
        assertEquals(MtValue.Number(1.0), MtExpressions.evaluate("10 % 3"))
        assertEquals(MtValue.Number(-5.0), MtExpressions.evaluate("-5"))
        assertEquals(
            MtValue.Number(110.0),
            MtExpressions.evaluate("cart.total - cart.discount", context),
        )
    }

    @Test
    fun comparisonsAndLogic() {
        assertTrue(MtExpressions.evaluateCondition("cart.total > 100", context))
        assertFalse(MtExpressions.evaluateCondition("cart.discount == 0", context))
        assertTrue(MtExpressions.evaluateCondition("ready && user.admin", context))
        assertTrue(MtExpressions.evaluateCondition("!ready || user.admin", context))
        assertFalse(MtExpressions.evaluateCondition("!(cart.total >= 120)", context))
        assertTrue(MtExpressions.evaluateCondition("user.name == 'Ana'", context))
        assertTrue(MtExpressions.evaluateCondition("user.name != 'Bob'", context))
    }

    @Test
    fun stringOperations() {
        assertEquals(
            MtValue.Text("Hello Ana"),
            MtExpressions.evaluate("'Hello ' + user.name", context),
        )
        assertEquals(MtValue.Number(3.0), MtExpressions.evaluate("len(user.name)", context))
        assertEquals(MtValue.Text("ANA"), MtExpressions.evaluate("upper(user.name)", context))
        assertEquals(
            MtValue.Bool(true),
            MtExpressions.evaluate("contains(user.name, 'n')", context),
        )
        assertEquals(
            MtValue.Bool(true),
            MtExpressions.evaluate("startsWith(user.name, 'A')", context),
        )
    }

    @Test
    fun functions() {
        assertEquals(MtValue.Number(2.0), MtExpressions.evaluate("len(cart.items)", context))
        assertEquals(MtValue.Number(5.0), MtExpressions.evaluate("abs(-5)"))
        assertEquals(MtValue.Number(2.0), MtExpressions.evaluate("min(4, 2, 9)"))
        assertEquals(MtValue.Number(9.0), MtExpressions.evaluate("max(4, 2, 9)"))
        assertEquals(MtValue.Number(3.0), MtExpressions.evaluate("round(2.6)"))
        assertEquals(MtValue.Bool(true), MtExpressions.evaluate("empty('')"))
        assertEquals(
            MtValue.Text("fallback"),
            MtExpressions.evaluate("coalesce(missing.path, 'fallback')", context),
        )
        assertEquals(MtValue.Null, MtExpressions.evaluate("unknownFunction(1)"))
    }

    @Test
    fun referencesAndRendering() {
        val expr = MtExpressions.parse("cart.total > 0 && ready")
        assertEquals(setOf("cart.total", "ready"), MtExpressions.references(expr))
        val call = MtExpressions.parse("len(cart.items) + max(1, 2)")
        assertEquals(setOf("len", "max"), MtExpressions.calledFunctions(call))
        val rendered = MtExpressions.render(expr)
        assertTrue(rendered.contains("cart.total"))
        assertEquals(
            MtExpressions.evaluate(expr, context),
            MtExpressions.evaluate(rendered, context),
        )
    }

    @Test
    fun parseFailures() {
        assertNull(MtExpressions.parseOrNull(""))
        assertNull(MtExpressions.parseOrNull("1 +"))
        assertNull(MtExpressions.parseOrNull("(1"))
        assertNull(MtExpressions.parseOrNull("a b"))
        assertFailsWith<MtExpressionException> { MtExpressions.parse("1 + * 2") }
        assertNotNull(MtExpressions.parseOrNull("a.b[0] > 1"))
    }

    @Test
    fun divisionByZeroIsNaN() {
        val result = MtExpressions.evaluate("1 / 0") as MtValue.Number
        assertTrue(result.value.isNaN())
    }
}
