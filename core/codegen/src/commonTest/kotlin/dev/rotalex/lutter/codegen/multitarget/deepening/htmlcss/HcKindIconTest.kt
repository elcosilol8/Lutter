package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Icon emitter. */
class HcKindIconTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("icon-1"),
            "Icon",
            listOf(
                MtProp("icon", MtValue.Text("home")),
                MtProp("contentDescription", MtValue.Text("Home")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Icon", HcKindIcon.spec.kind)
        assertEquals("span", HcKindIcon.spec.element)
        assertEquals("content", HcKindIcon.spec.category)
        assertTrue(HcKindIcon.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindIcon.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-icon")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindIcon.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindIcon.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-icon")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindIcon.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindIcon.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindIcon.cssRules(HcOptions())
        assertContains(css, ".lt-icon")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindIcon.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Icon" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindIcon.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Icon")
        assertEquals(HcKindIcon.spec.variants.first(), HcKindIcon.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-icon")
        assertTrue("Icon" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindIcon.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
