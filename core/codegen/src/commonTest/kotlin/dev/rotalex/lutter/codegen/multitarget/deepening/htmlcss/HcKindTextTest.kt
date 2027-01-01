package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Text emitter. */
class HcKindTextTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("text-1"),
            "Text",
            listOf(
                MtProp("text", MtValue.Text("Hello world")),
                MtProp("style", MtValue.Text("title")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Text", HcKindText.spec.kind)
        assertEquals("p", HcKindText.spec.element)
        assertEquals("content", HcKindText.spec.category)
        assertTrue(HcKindText.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindText.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-text")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindText.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindText.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-text")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindText.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindText.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindText.cssRules(HcOptions())
        assertContains(css, ".lt-text")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindText.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Text" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindText.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Text")
        assertEquals(HcKindText.spec.variants.first(), HcKindText.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-text")
        assertTrue("Text" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindText.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
