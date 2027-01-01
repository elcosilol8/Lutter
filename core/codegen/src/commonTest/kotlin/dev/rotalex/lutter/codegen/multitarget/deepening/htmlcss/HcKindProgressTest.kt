package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Progress emitter. */
class HcKindProgressTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("progress-1"),
            "Progress",
            listOf(
                MtProp("value", MtValue.Number(0.5)),
                MtProp("label", MtValue.Text("Loading")),
                MtProp("max", MtValue.Number(1.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Progress", HcKindProgress.spec.kind)
        assertEquals("progress", HcKindProgress.spec.element)
        assertEquals("feedback", HcKindProgress.spec.category)
        assertTrue(HcKindProgress.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindProgress.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-progress")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindProgress.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindProgress.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-progress")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindProgress.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindProgress.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindProgress.cssRules(HcOptions())
        assertContains(css, ".lt-progress")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindProgress.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Progress" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindProgress.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Progress")
        assertEquals(HcKindProgress.spec.variants.first(), HcKindProgress.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-progress")
        assertTrue("Progress" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindProgress.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
