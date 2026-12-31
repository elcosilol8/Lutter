package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Evaluates an expression against a fixed state map.
 */
private fun eval(
    source: String,
    state: Map<String, MtValue> = emptyMap(),
): MtValue {
    val store = MtStateStore(state)
    val expr = MtExpressionParser.parse(source)
    return expr.evaluate(MtEvalEnv({ store.get(it) }))
}

public class ExpressionTest {
    @Test
    public fun arithmeticPrecedence() {
        assertEquals(MtValue.Number(14.0), eval("2 + 3 * 4"))
        assertEquals(MtValue.Number(20.0), eval("(2 + 3) * 4"))
        assertEquals(MtValue.Number(1.0), eval("10 % 3"))
        assertEquals(MtValue.Number(8.0), eval("2 ** 3"))
        assertEquals(MtValue.Number(-5.0), eval("-(2 + 3)"))
    }

    @Test
    public fun comparisonAndLogic() {
        assertEquals(MtValue.Bool(true), eval("3 > 2 && 1 <= 1"))
        assertEquals(MtValue.Bool(true), eval("1 == 1.0"))
        assertEquals(MtValue.Bool(false), eval("1 != 1"))
        assertEquals(MtValue.Bool(true), eval("!(2 < 1)"))
    }

    @Test
    public fun ternary() {
        assertEquals(MtValue.Text("yes"), eval("count > 0 ? \"yes\" : \"no\"", mapOf("count" to num(2.0))))
        assertEquals(MtValue.Text("no"), eval("count > 0 ? \"yes\" : \"no\"", mapOf("count" to num(0.0))))
    }

    @Test
    public fun pathsAndIndex() {
        val state =
            mapOf(
                "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                "items" to MtValue.ListValue(listOf(txt("a"), txt("b"))),
            )
        assertEquals(MtValue.Text("Ana"), eval("user.name", state))
        assertEquals(MtValue.Text("b"), eval("items[1]", state))
        assertEquals(MtValue.Number(2.0), eval("items.length", state))
        assertEquals(MtValue.Null, eval("missing.deep.path", state))
    }

    @Test
    public fun stringConcat() {
        assertEquals(
            MtValue.Text("Hello Ana"),
            eval(
                "\"Hello \" + user.name",
                mapOf("user" to MtValue.MapValue(mapOf("name" to txt("Ana")))),
            ),
        )
    }

    @Test
    public fun shortCircuit() {
        assertEquals(MtValue.Bool(false), eval("false && missing.boom"))
        assertEquals(MtValue.Bool(true), eval("true || missing.boom"))
    }

    @Test
    public fun listLiteral() {
        assertEquals(MtValue.Number(3.0), eval("len([1, 2, 3])"))
        assertEquals(MtValue.Number(6.0), eval("sum([1, 2, 3])"))
    }

    @Test
    public fun parseFailure() {
        assertNull(MtExpressionParser.parseOrNull("1 +"))
        assertNull(MtExpressionParser.parseOrNull("(1"))
        assertTrue(MtExpressionParser.parseOrNull("1 + 2") != null)
    }

    @Test
    public fun readPaths() {
        val expr = MtExpressionParser.parse("user.name + items[0].title")
        assertEquals(setOf("user.name", "items[0].title"), expr.readPaths())
        assertTrue(MtExpressionParser.parse("1 + 2").isConstant())
        assertFalse(expr.isConstant())
    }

    @Test
    public fun interpolation() {
        val store = MtStateStore(mapOf("name" to txt("Ana"), "n" to num(3.0)))
        val env = MtEvalEnv({ store.get(it) })
        assertEquals("Hi Ana, 3 items", interpolateMtText("Hi \${name}, \${n} items", env))
        assertEquals("Hi Ana", interpolateMtText("Hi {{name}}", env))
        assertEquals("plain", interpolateMtText("plain", env))
        assertEquals("6", evaluateMtText("=n * 2", env))
    }

    @Test
    public fun lenText() {
        assertEquals(MtValue.Number(5.0), eval("len(\"hello\")"))
    }

    @Test
    public fun upperFn() {
        assertEquals(MtValue.Text("ABC"), eval("upper(\"abc\")"))
    }

    @Test
    public fun lowerFn() {
        assertEquals(MtValue.Text("abc"), eval("lower(\"ABC\")"))
    }

    @Test
    public fun trimFn() {
        assertEquals(MtValue.Text("x"), eval("trim(\"  x  \")"))
    }

    @Test
    public fun absFn() {
        assertEquals(MtValue.Number(3.0), eval("abs(-3)"))
    }

    @Test
    public fun roundFn() {
        assertEquals(MtValue.Number(3.0), eval("round(2.6)"))
    }

    @Test
    public fun floorFn() {
        assertEquals(MtValue.Number(2.0), eval("floor(2.9)"))
    }

    @Test
    public fun ceilFn() {
        assertEquals(MtValue.Number(3.0), eval("ceil(2.1)"))
    }

    @Test
    public fun minFn() {
        assertEquals(MtValue.Number(2.0), eval("min(4, 2, 9)"))
    }

    @Test
    public fun maxFn() {
        assertEquals(MtValue.Number(9.0), eval("max(4, 2, 9)"))
    }

    @Test
    public fun clampFn() {
        assertEquals(MtValue.Number(10.0), eval("clamp(15, 0, 10)"))
    }

    @Test
    public fun containsFn() {
        assertEquals(MtValue.Bool(true), eval("contains(\"hello\", \"ell\")"))
    }

    @Test
    public fun startsWithFn() {
        assertEquals(MtValue.Bool(true), eval("startsWith(\"hello\", \"he\")"))
    }

    @Test
    public fun endsWithFn() {
        assertEquals(MtValue.Bool(true), eval("endsWith(\"hello\", \"lo\")"))
    }

    @Test
    public fun isEmptyFn() {
        assertEquals(MtValue.Bool(true), eval("isEmpty(\"\")"))
    }

    @Test
    public fun coalesceFn() {
        assertEquals(MtValue.Text("fallback"), eval("coalesce(null, \"\", \"fallback\")"))
    }

    @Test
    public fun joinFn() {
        assertEquals(MtValue.Text("a-b"), eval("join([\"a\", \"b\"], \"-\")"))
    }

    @Test
    public fun replaceFn() {
        assertEquals(MtValue.Text("x-b-x"), eval("replace(\"a-b-a\", \"a\", \"x\")"))
    }

    @Test
    public fun substringFn() {
        assertEquals(MtValue.Text("el"), eval("substring(\"hello\", 1, 3)"))
    }

    @Test
    public fun indexOfFn() {
        assertEquals(MtValue.Number(2.0), eval("indexOf(\"hello\", \"l\")"))
    }

    @Test
    public fun firstFn() {
        assertEquals(MtValue.Number(7.0), eval("first([7, 8])"))
    }

    @Test
    public fun lastFn() {
        assertEquals(MtValue.Number(8.0), eval("last([7, 8])"))
    }

    @Test
    public fun avgFn() {
        assertEquals(MtValue.Number(3.0), eval("avg([2, 4])"))
    }

    @Test
    public fun formatFn() {
        assertEquals(MtValue.Text("3.14"), eval("format(3.14159, 2)"))
    }

    @Test
    public fun percentFn() {
        assertEquals(MtValue.Text("42%"), eval("percent(0.42)"))
    }

    @Test
    public fun pluralFn() {
        assertEquals(MtValue.Text("item"), eval("plural(1, \"item\", \"items\")"))
    }

    @Test
    public fun reverseFn() {
        assertEquals(MtValue.Text("cba"), eval("reverse(\"abc\")"))
    }

    @Test
    public fun sortFn() {
        assertEquals(MtValue.ListValue(listOf(num(1.0), num(2.0), num(3.0))), eval("sort([3, 1, 2])"))
    }

    @Test
    public fun uniqueFn() {
        assertEquals(MtValue.ListValue(listOf(num(1.0), num(2.0))), eval("unique([1, 1, 2])"))
    }

    @Test
    public fun takeFn() {
        assertEquals(MtValue.Text("he"), eval("take(\"hello\", 2)"))
    }

    @Test
    public fun dropFn() {
        assertEquals(MtValue.Text("llo"), eval("drop(\"hello\", 2)"))
    }

    @Test
    public fun signFn() {
        assertEquals(MtValue.Number(-1.0), eval("sign(-8)"))
    }

    @Test
    public fun isEvenFn() {
        assertEquals(MtValue.Bool(true), eval("isEven(4)"))
    }

    @Test
    public fun unknownFn() {
        assertEquals(MtValue.Null, eval("nosuchfn(1)"))
    }
}

public class ValueOpsTest {
    @Test
    public fun truthiness() {
        assertFalse(MtValue.Null.isTruthy())
        assertFalse(MtValue.Number(0.0).isTruthy())
        assertFalse(MtValue.Text("").isTruthy())
        assertTrue(MtValue.Text("x").isTruthy())
        assertTrue(MtValue.ListValue(listOf(num(1.0))).isTruthy())
    }

    @Test
    public fun coercion() {
        assertEquals(3.5, MtValue.Text("3.5").asDouble())
        assertEquals(1.0, MtValue.Bool(true).asDouble())
        assertTrue(MtValue.Text("yes").asBool())
        assertFalse(MtValue.Text("off").asBool())
        assertEquals("42", MtValue.Number(42.0).asDisplayText())
        assertEquals("3.14", MtValue.Number(3.14).asDisplayText())
    }

    @Test
    public fun numberFormat() {
        assertEquals("3.14", formatMtNumberFixed(3.14159, 2))
        assertEquals("3.00", formatMtNumberFixed(3.0, 2))
        assertEquals("-1.50", formatMtNumberFixed(-1.5, 2))
        assertEquals("10", formatMtNumber(10.0))
    }

    @Test
    public fun equalityTolerance() {
        assertTrue(mtValuesEqual(num(0.1 + 0.2), num(0.3)))
        assertFalse(mtValuesEqual(num(1.0), num(2.0)))
        assertTrue(mtCompare(txt("a"), txt("b")) < 0)
        assertTrue(mtCompare(MtValue.Null, num(0.0)) < 0)
    }

    @Test
    public fun literalParsing() {
        assertEquals(MtValue.Number(42.0), parseMtLiteral("42"))
        assertEquals(MtValue.Bool(true), parseMtLiteral("true"))
        assertEquals(MtValue.Text("hi"), parseMtLiteral("\"hi\""))
        assertEquals(MtValue.Text("plain"), parseMtLiteral("plain"))
        assertTrue(parseMtLiteral("#FF0000") is MtValue.Color)
    }

    @Test
    public fun pathReadWrite() {
        var root: MtValue = MtValue.MapValue(emptyMap())
        root = root.writePath("user.address.city", txt("Rosario"))
        root = root.writePath("items[1].title", txt("second"))
        assertEquals(MtValue.Text("Rosario"), root.readPath("user.address.city"))
        assertEquals(MtValue.Text("second"), root.readPath("items[1].title"))
        assertEquals(MtValue.Null, root.readPath("items[0]"))
        root = root.removePath("user.address.city")
        assertEquals(MtValue.Null, root.readPath("user.address.city"))
    }

    @Test
    public fun pathParsing() {
        assertEquals("user.items[2].title", renderMtPath(parseMtPath("user.items[2].title")))
        assertTrue(parseMtPath("").isEmpty())
    }

    @Test
    public fun arithmeticOps() {
        assertEquals(MtValue.Text("a1"), mtAdd(txt("a"), num(1.0)))
        assertEquals(MtValue.Null, mtDivide(num(1.0), num(0.0)))
        assertEquals(MtValue.Text("abab"), mtMultiply(txt("ab"), num(2.0)))
    }
}

public class StateStoreTest {
    @Test
    public fun getSetNotify() {
        val store = MtStateStore()
        var notifications = 0
        store.subscribe("user") { notifications++ }
        store.set("user.name", txt("Ana"))
        store.set("other", num(1.0))
        assertEquals(MtValue.Text("Ana"), store.get("user.name"))
        assertEquals(1, notifications)
    }

    @Test
    public fun transactionBatching() {
        val store = MtStateStore()
        var batches = 0
        var changes = 0
        store.subscribe("") { batch ->
            batches++
            changes += batch.size
        }
        store.transaction {
            store.set("a", num(1.0))
            store.set("b", num(2.0))
        }
        assertEquals(1, batches)
        assertEquals(2, changes)
    }

    @Test
    public fun toggleIncrementAppend() {
        val store = MtStateStore()
        assertTrue(store.toggle("flag"))
        assertFalse(store.toggle("flag"))
        assertEquals(3.0, store.increment("count", 3.0))
        store.append("items", txt("a"))
        store.append("items", txt("b"))
        assertEquals(MtValue.Text("b"), store.get("items[1]"))
        assertEquals(MtValue.Text("a"), store.removeAt("items", 0))
    }

    @Test
    public fun derivedValues() {
        val store = MtStateStore(mapOf("price" to num(10.0), "qty" to num(3.0)))
        assertTrue(store.defineDerived("total", "price * qty"))
        assertEquals(MtValue.Number(30.0), store.get("total"))
        store.set("qty", num(4.0))
        assertEquals(MtValue.Number(40.0), store.get("total"))
    }

    @Test
    public fun undoRedo() {
        val store = MtStateStore()
        store.set("a", num(1.0))
        store.set("a", num(2.0))
        assertTrue(store.undo())
        assertEquals(MtValue.Number(1.0), store.get("a"))
        assertTrue(store.redo())
        assertEquals(MtValue.Number(2.0), store.get("a"))
    }

    @Test
    public fun unsubscribe() {
        val store = MtStateStore()
        var count = 0
        val sub = store.subscribe("") { count++ }
        store.set("a", num(1.0))
        sub.close()
        store.set("a", num(2.0))
        assertEquals(1, count)
        assertEquals(0, store.listenerCount())
    }

    @Test
    public fun snapshotRestore() {
        val store = MtStateStore(mapOf("a" to num(1.0)))
        val snap = store.snapshot()
        store.set("a", num(9.0))
        store.restore(snap)
        assertEquals(MtValue.Number(1.0), store.get("a"))
    }

    @Test
    public fun pathsOverlapRule() {
        assertTrue(pathsOverlap("user", "user.name"))
        assertTrue(pathsOverlap("user.name", "user"))
        assertFalse(pathsOverlap("user", "users"))
        assertTrue(pathsOverlap("", "anything"))
    }
}

public class BindingTest {
    @Test
    public fun bindingAndInterpolation() {
        val doc = sampleDocument()
        val store =
            MtStateStore(
                mapOf(
                    "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                    "counter" to num(5.0),
                    "notifications" to bool(true),
                ),
            )
        val context = MtExpansionContext.of(doc, store)
        val root = MtExpander.expandRoot(doc.screens[0].root, context)
        val title = root.findByKind("Text").first()
        assertEquals("Hello Ana", title.text("text"))
        assertTrue("counter" in context.readPaths)
        val switch = root.findByKind("Switch").first()
        assertTrue(switch.bool("checked"))
    }

    @Test
    public fun conditionalExpansion() {
        val node =
            mtNode(
                "c",
                "Conditional",
                "condition" to txt("show"),
                children = listOf(mtNode("inner", "Text", "text" to txt("visible"))),
            )
        val hidden = MtStateStore(mapOf("show" to bool(false)))
        assertTrue(MtExpander.expand(node, MtExpansionContext(hidden)).isEmpty())
        val shown = MtStateStore(mapOf("show" to bool(true)))
        assertEquals(1, MtExpander.expand(node, MtExpansionContext(shown)).size)
    }

    @Test
    public fun repeatExpansion() {
        val node =
            mtNode(
                "r",
                "Repeat",
                "items" to bind("items"),
                children = listOf(mtNode("row", "Text", "text" to txt("\${index}: \${item}"))),
            )
        val store =
            MtStateStore(
                mapOf("items" to MtValue.ListValue(listOf(txt("a"), txt("b")))),
            )
        val expanded = MtExpander.expand(node, MtExpansionContext(store))
        assertEquals(2, expanded.size)
        assertEquals("0: a", expanded[0].text("text"))
        assertEquals("1: b", expanded[1].text("text"))
        assertEquals("row#1", expanded[1].id.value)
    }

    @Test
    public fun componentInstance() {
        val doc = sampleDocument()
        val node =
            mtNode(
                "inst",
                "ComponentInstance",
                "component" to txt("Greeting"),
                "name" to txt("Luis"),
            )
        val expanded =
            MtExpander.expand(
                node,
                MtExpansionContext.of(doc, MtStateStore()),
            )
        assertEquals(1, expanded.size)
        assertEquals("Hi Luis", expanded[0].text("text"))
        assertEquals("inst", expanded[0].id.value)
    }

    @Test
    public fun missingComponentDiagnostic() {
        val node =
            mtNode(
                "inst",
                "ComponentInstance",
                "component" to txt("Nope"),
            )
        val context = MtExpansionContext(MtStateStore())
        val expanded = MtExpander.expand(node, context)
        assertEquals("Text", expanded[0].kind)
        assertTrue(context.diagnostics.any { it.contains("Nope") })
    }

    @Test
    public fun visibleWhenProp() {
        val node =
            mtNode(
                "t",
                "Text",
                "text" to txt("secret"),
                "visibleWhen" to txt("admin"),
            )
        val store = MtStateStore(mapOf("admin" to bool(false)))
        val expanded = MtExpander.expand(node, MtExpansionContext(store))
        assertFalse(expanded[0].visible)
    }

    @Test
    public fun expressionProp() {
        val node =
            mtNode(
                "t",
                "Text",
                "text" to txt("=price * qty"),
            )
        val store = MtStateStore(mapOf("price" to num(4.0), "qty" to num(2.0)))
        val expanded = MtExpander.expand(node, MtExpansionContext(store))
        assertEquals(MtValue.Number(8.0), expanded[0].prop("text"))
    }

    @Test
    public fun twoWayBinding() {
        val store = MtStateStore(mapOf("age" to num(30.0)))
        val binding = MtTwoWayBinding("age", store)
        assertEquals("30", binding.readText())
        binding.writeText("41")
        assertEquals(MtValue.Number(41.0), store.get("age"))
        binding.writeText("not a number")
        assertEquals(MtValue.Number(41.0), store.get("age"))
    }
}
