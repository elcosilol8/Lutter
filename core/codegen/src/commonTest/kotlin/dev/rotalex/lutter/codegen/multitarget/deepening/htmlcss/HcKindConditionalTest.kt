package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Conditional emitter. */
class HcKindConditionalTest {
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
            MtId("conditional-1"),
            "Conditional",
            listOf(
                MtProp("condition", MtValue.Text("user.isAdmin")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Conditional", HcKindConditional.spec.kind)
        assertEquals("div", HcKindConditional.spec.element)
        assertEquals("logic", HcKindConditional.spec.category)
        assertTrue(HcKindConditional.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindConditional.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-conditional")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindConditional.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindConditional.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-conditional")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindConditional.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindConditional.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindConditional.cssRules(HcOptions())
        assertContains(css, ".lt-conditional")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindConditional.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Conditional" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindConditional.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Conditional")
        assertEquals(HcKindConditional.spec.variants.first(), HcKindConditional.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-conditional")
        assertTrue("Conditional" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindConditional.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
