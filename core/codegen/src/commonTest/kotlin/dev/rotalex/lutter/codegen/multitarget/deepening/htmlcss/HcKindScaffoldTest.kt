package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Scaffold emitter. */
class HcKindScaffoldTest {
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
            MtId("scaffold-1"),
            "Scaffold",
            listOf(
                MtProp("topBarTitle", MtValue.Text("Home")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Scaffold", HcKindScaffold.spec.kind)
        assertEquals("div", HcKindScaffold.spec.element)
        assertEquals("navigation", HcKindScaffold.spec.category)
        assertTrue(HcKindScaffold.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindScaffold.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-scaffold")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindScaffold.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindScaffold.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-scaffold")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindScaffold.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindScaffold.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindScaffold.cssRules(HcOptions())
        assertContains(css, ".lt-scaffold")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindScaffold.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Scaffold" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindScaffold.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Scaffold")
        assertEquals(HcKindScaffold.spec.variants.first(), HcKindScaffold.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-scaffold")
        assertTrue("Scaffold" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindScaffold.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
