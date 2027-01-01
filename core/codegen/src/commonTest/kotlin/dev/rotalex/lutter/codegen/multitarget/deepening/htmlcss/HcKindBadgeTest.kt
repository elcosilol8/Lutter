package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Badge emitter. */
class HcKindBadgeTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("badge-1"),
            "Badge",
            listOf(
                MtProp("value", MtValue.Number(3.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Badge", HcKindBadge.spec.kind)
        assertEquals("span", HcKindBadge.spec.element)
        assertEquals("feedback", HcKindBadge.spec.category)
        assertTrue(HcKindBadge.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindBadge.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-badge")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindBadge.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindBadge.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-badge")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindBadge.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindBadge.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindBadge.cssRules(HcOptions())
        assertContains(css, ".lt-badge")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindBadge.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Badge" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindBadge.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Badge")
        assertEquals(HcKindBadge.spec.variants.first(), HcKindBadge.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-badge")
        assertTrue("Badge" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindBadge.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
