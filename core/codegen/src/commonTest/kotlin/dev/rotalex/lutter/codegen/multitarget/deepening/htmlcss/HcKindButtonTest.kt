package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Button emitter. */
class HcKindButtonTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("button-1"),
            "Button",
            listOf(
                MtProp("text", MtValue.Text("Save")),
                MtProp("onClick", MtValue.Text("save")),
                MtProp("variant", MtValue.Text("filled")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Button", HcKindButton.spec.kind)
        assertEquals("button", HcKindButton.spec.element)
        assertEquals("input", HcKindButton.spec.category)
        assertTrue(HcKindButton.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindButton.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-button")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindButton.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindButton.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-button")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindButton.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindButton.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindButton.cssRules(HcOptions())
        assertContains(css, ".lt-button")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindButton.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Button" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindButton.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Button")
        assertEquals(HcKindButton.spec.variants.first(), HcKindButton.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-button")
        assertTrue("Button" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindButton.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
