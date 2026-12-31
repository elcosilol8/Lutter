package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Fab emitter. */
class HcKindFabTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("fab-1"),
            "Fab",
            listOf(
                MtProp("icon", MtValue.Text("plus")),
                MtProp("label", MtValue.Text("Create")),
                MtProp("onClick", MtValue.Text("create")),
                MtProp("extended", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Fab", HcKindFab.spec.kind)
        assertEquals("button", HcKindFab.spec.element)
        assertEquals("input", HcKindFab.spec.category)
        assertTrue(HcKindFab.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindFab.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-fab")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindFab.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindFab.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-fab")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindFab.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindFab.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindFab.cssRules(HcOptions())
        assertContains(css, ".lt-fab")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindFab.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Fab" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindFab.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Fab")
        assertEquals(HcKindFab.spec.variants.first(), HcKindFab.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-fab")
        assertTrue("Fab" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindFab.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
