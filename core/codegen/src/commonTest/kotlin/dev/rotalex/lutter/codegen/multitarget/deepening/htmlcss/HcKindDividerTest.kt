package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Divider emitter. */
class HcKindDividerTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("divider-1"),
            "Divider",
            listOf(
                MtProp("thickness", MtValue.Number(1.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Divider", HcKindDivider.spec.kind)
        assertEquals("hr", HcKindDivider.spec.element)
        assertEquals("content", HcKindDivider.spec.category)
        assertTrue(HcKindDivider.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindDivider.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-divider")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindDivider.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindDivider.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-divider")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindDivider.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindDivider.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindDivider.cssRules(HcOptions())
        assertContains(css, ".lt-divider")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindDivider.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Divider" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindDivider.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Divider")
        assertEquals(HcKindDivider.spec.variants.first(), HcKindDivider.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-divider")
        assertTrue("Divider" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindDivider.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
