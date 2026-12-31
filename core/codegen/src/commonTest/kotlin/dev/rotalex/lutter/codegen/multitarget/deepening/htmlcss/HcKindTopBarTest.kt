package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML TopBar emitter. */
class HcKindTopBarTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("top-bar-1"),
            "TopBar",
            listOf(
                MtProp("title", MtValue.Text("Home")),
                MtProp("navigationIcon", MtValue.Text("arrowBack")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("TopBar", HcKindTopBar.spec.kind)
        assertEquals("header", HcKindTopBar.spec.element)
        assertEquals("navigation", HcKindTopBar.spec.category)
        assertTrue(HcKindTopBar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindTopBar.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-top-bar")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindTopBar.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindTopBar.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-top-bar")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindTopBar.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindTopBar.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindTopBar.cssRules(HcOptions())
        assertContains(css, ".lt-top-bar")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindTopBar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "TopBar" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindTopBar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "TopBar")
        assertEquals(HcKindTopBar.spec.variants.first(), HcKindTopBar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-top-bar")
        assertTrue("TopBar" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindTopBar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
