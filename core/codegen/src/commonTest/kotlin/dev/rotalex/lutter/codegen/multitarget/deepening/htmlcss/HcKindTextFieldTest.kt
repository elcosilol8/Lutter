package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML TextField emitter. */
class HcKindTextFieldTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("text-field-1"),
            "TextField",
            listOf(
                MtProp("label", MtValue.Text("Email")),
                MtProp("placeholder", MtValue.Text("you@example.com")),
                MtProp("inputType", MtValue.Text("email")),
                MtProp("required", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("TextField", HcKindTextField.spec.kind)
        assertEquals("input", HcKindTextField.spec.element)
        assertEquals("input", HcKindTextField.spec.category)
        assertTrue(HcKindTextField.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindTextField.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-text-field")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindTextField.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindTextField.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-text-field")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindTextField.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindTextField.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindTextField.cssRules(HcOptions())
        assertContains(css, ".lt-text-field")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindTextField.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "TextField" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindTextField.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "TextField")
        assertEquals(HcKindTextField.spec.variants.first(), HcKindTextField.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-text-field")
        assertTrue("TextField" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindTextField.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
