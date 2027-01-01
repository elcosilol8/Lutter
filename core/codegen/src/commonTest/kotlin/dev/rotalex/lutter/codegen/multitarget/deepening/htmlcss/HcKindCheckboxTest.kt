package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Checkbox emitter. */
class HcKindCheckboxTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("checkbox-1"),
            "Checkbox",
            listOf(
                MtProp("label", MtValue.Text("Accept terms")),
                MtProp("checked", MtValue.Bool(false)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Checkbox", HcKindCheckbox.spec.kind)
        assertEquals("input", HcKindCheckbox.spec.element)
        assertEquals("input", HcKindCheckbox.spec.category)
        assertTrue(HcKindCheckbox.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindCheckbox.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-checkbox")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindCheckbox.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindCheckbox.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-checkbox")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindCheckbox.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindCheckbox.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindCheckbox.cssRules(HcOptions())
        assertContains(css, ".lt-checkbox")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindCheckbox.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Checkbox" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindCheckbox.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Checkbox")
        assertEquals(HcKindCheckbox.spec.variants.first(), HcKindCheckbox.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-checkbox")
        assertTrue("Checkbox" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindCheckbox.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
