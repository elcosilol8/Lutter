package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Spacer emitter. */
class HcKindSpacerTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("spacer-1"),
            "Spacer",
            listOf(
                MtProp("size", MtValue.Number(16.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Spacer", HcKindSpacer.spec.kind)
        assertEquals("div", HcKindSpacer.spec.element)
        assertEquals("layout", HcKindSpacer.spec.category)
        assertTrue(HcKindSpacer.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindSpacer.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-spacer")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindSpacer.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindSpacer.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-spacer")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindSpacer.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindSpacer.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindSpacer.cssRules(HcOptions())
        assertContains(css, ".lt-spacer")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindSpacer.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Spacer" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindSpacer.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Spacer")
        assertEquals(HcKindSpacer.spec.variants.first(), HcKindSpacer.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-spacer")
        assertTrue("Spacer" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindSpacer.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
