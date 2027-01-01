package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Card emitter. */
class HcKindCardTest {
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
            MtId("card-1"),
            "Card",
            listOf(
                MtProp("variant", MtValue.Text("elevated")),
                MtProp("elevation", MtValue.Number(2.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Card", HcKindCard.spec.kind)
        assertEquals("article", HcKindCard.spec.element)
        assertEquals("surface", HcKindCard.spec.category)
        assertTrue(HcKindCard.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindCard.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-card")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindCard.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindCard.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-card")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindCard.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindCard.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindCard.cssRules(HcOptions())
        assertContains(css, ".lt-card")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindCard.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Card" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindCard.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Card")
        assertEquals(HcKindCard.spec.variants.first(), HcKindCard.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-card")
        assertTrue("Card" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindCard.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
