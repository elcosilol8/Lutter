package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Scroll emitter. */
class HcKindScrollTest {
    private fun fixture(): MtNode {
        val child =
            MtNode(
                MtId("child-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Child"))),
            )
        val second =
            MtNode(
                MtId("second-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Second"))),
            )
        return MtNode(
            MtId("scroll-1"),
            "Scroll",
            listOf(
                MtProp("axis", MtValue.Text("vertical")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Scroll", HcKindScroll.spec.kind)
        assertEquals("div", HcKindScroll.spec.element)
        assertEquals("layout", HcKindScroll.spec.category)
        assertTrue(HcKindScroll.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindScroll.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-scroll")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindScroll.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindScroll.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-scroll")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindScroll.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindScroll.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindScroll.cssRules(HcOptions())
        assertContains(css, ".lt-scroll")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindScroll.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Scroll" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindScroll.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Scroll")
        assertEquals(HcKindScroll.spec.variants.first(), HcKindScroll.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-scroll")
        assertTrue("Scroll" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindScroll.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
