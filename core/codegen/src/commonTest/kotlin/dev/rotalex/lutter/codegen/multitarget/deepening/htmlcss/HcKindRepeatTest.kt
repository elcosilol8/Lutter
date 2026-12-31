package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Repeat emitter. */
class HcKindRepeatTest {
    private fun fixture(): MtNode {
        val child =
            MtNode(
                MtId("child-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Child"))),
            )
        val second =
            MtNode(
                MtId("second-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Second"))),
            )
        return MtNode(
            MtId("repeat-1"),
            "Repeat",
            listOf(
                MtProp("items", MtValue.Text("users")),
                MtProp("itemName", MtValue.Text("user")),
                MtProp("count", MtValue.Number(2.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Repeat", HcKindRepeat.spec.kind)
        assertEquals("div", HcKindRepeat.spec.element)
        assertEquals("logic", HcKindRepeat.spec.category)
        assertTrue(HcKindRepeat.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindRepeat.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-repeat")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindRepeat.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindRepeat.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-repeat")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindRepeat.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindRepeat.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindRepeat.cssRules(HcOptions())
        assertContains(css, ".lt-repeat")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindRepeat.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Repeat" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindRepeat.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Repeat")
        assertEquals(HcKindRepeat.spec.variants.first(), HcKindRepeat.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-repeat")
        assertTrue("Repeat" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindRepeat.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
