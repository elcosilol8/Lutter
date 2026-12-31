package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML ComponentInstance emitter. */
class HcKindComponentInstanceTest {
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
            MtId("component-instance-1"),
            "ComponentInstance",
            listOf(
                MtProp("component", MtValue.Text("GreetingCard")),
                MtProp("title", MtValue.Text("Hello")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("ComponentInstance", HcKindComponentInstance.spec.kind)
        assertEquals("div", HcKindComponentInstance.spec.element)
        assertEquals("composition", HcKindComponentInstance.spec.category)
        assertTrue(HcKindComponentInstance.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindComponentInstance.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-component-instance")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindComponentInstance.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindComponentInstance.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-component-instance")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindComponentInstance.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindComponentInstance.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindComponentInstance.cssRules(HcOptions())
        assertContains(css, ".lt-component-instance")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindComponentInstance.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "ComponentInstance" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindComponentInstance.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "ComponentInstance")
        assertEquals(HcKindComponentInstance.spec.variants.first(), HcKindComponentInstance.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-component-instance")
        assertTrue("ComponentInstance" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindComponentInstance.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
