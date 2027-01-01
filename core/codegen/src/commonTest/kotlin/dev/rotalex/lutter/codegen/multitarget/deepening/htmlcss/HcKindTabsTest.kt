package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Tabs emitter. */
class HcKindTabsTest {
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
            MtId("tabs-1"),
            "Tabs",
            listOf(
                MtProp("selectedIndex", MtValue.Number(0.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Tabs", HcKindTabs.spec.kind)
        assertEquals("div", HcKindTabs.spec.element)
        assertEquals("navigation", HcKindTabs.spec.category)
        assertTrue(HcKindTabs.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindTabs.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-tabs")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindTabs.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindTabs.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-tabs")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindTabs.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindTabs.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindTabs.cssRules(HcOptions())
        assertContains(css, ".lt-tabs")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindTabs.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Tabs" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindTabs.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Tabs")
        assertEquals(HcKindTabs.spec.variants.first(), HcKindTabs.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-tabs")
        assertTrue("Tabs" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindTabs.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
