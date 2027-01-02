package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Chip emitter. */
class HcKindChipTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("chip-1"),
            "Chip",
            listOf(
                MtProp("label", MtValue.Text("Filter")),
                MtProp("selected", MtValue.Bool(true)),
                MtProp("onClick", MtValue.Text("toggleFilter")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Chip", HcKindChip.spec.kind)
        assertEquals("button", HcKindChip.spec.element)
        assertEquals("input", HcKindChip.spec.category)
        assertTrue(HcKindChip.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindChip.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-chip")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindChip.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindChip.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-chip")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindChip.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindChip.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindChip.cssRules(HcOptions())
        assertContains(css, ".lt-chip")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindChip.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Chip" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindChip.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Chip")
        assertEquals(HcKindChip.spec.variants.first(), HcKindChip.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-chip")
        assertTrue("Chip" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindChip.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
