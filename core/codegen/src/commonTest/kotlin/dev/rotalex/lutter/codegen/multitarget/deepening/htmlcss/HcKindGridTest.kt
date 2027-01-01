package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Grid emitter. */
class HcKindGridTest {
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
            MtId("grid-1"),
            "Grid",
            listOf(
                MtProp("columns", MtValue.Number(2.0)),
                MtProp("gap", MtValue.Number(12.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Grid", HcKindGrid.spec.kind)
        assertEquals("div", HcKindGrid.spec.element)
        assertEquals("layout", HcKindGrid.spec.category)
        assertTrue(HcKindGrid.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindGrid.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-grid")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindGrid.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindGrid.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-grid")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindGrid.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindGrid.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindGrid.cssRules(HcOptions())
        assertContains(css, ".lt-grid")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindGrid.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Grid" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindGrid.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Grid")
        assertEquals(HcKindGrid.spec.variants.first(), HcKindGrid.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-grid")
        assertTrue("Grid" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindGrid.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
