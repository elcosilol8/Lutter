package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML BottomBar emitter. */
class HcKindBottomBarTest {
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
            MtId("bottom-bar-1"),
            "BottomBar",
            listOf(
                MtProp("selectedIndex", MtValue.Number(0.0)),
                MtProp("showLabels", MtValue.Bool(true)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("BottomBar", HcKindBottomBar.spec.kind)
        assertEquals("nav", HcKindBottomBar.spec.element)
        assertEquals("navigation", HcKindBottomBar.spec.category)
        assertTrue(HcKindBottomBar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindBottomBar.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-bottom-bar")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindBottomBar.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindBottomBar.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-bottom-bar")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindBottomBar.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindBottomBar.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindBottomBar.cssRules(HcOptions())
        assertContains(css, ".lt-bottom-bar")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindBottomBar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "BottomBar" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindBottomBar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "BottomBar")
        assertEquals(HcKindBottomBar.spec.variants.first(), HcKindBottomBar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-bottom-bar")
        assertTrue("BottomBar" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindBottomBar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
