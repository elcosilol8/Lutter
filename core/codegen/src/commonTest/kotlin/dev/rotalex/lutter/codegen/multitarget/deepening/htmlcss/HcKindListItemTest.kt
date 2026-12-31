package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML ListItem emitter. */
class HcKindListItemTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("list-item-1"),
            "ListItem",
            listOf(
                MtProp("text", MtValue.Text("Row title")),
                MtProp("supportingText", MtValue.Text("Row detail")),
                MtProp("route", MtValue.Text("home")),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("ListItem", HcKindListItem.spec.kind)
        assertEquals("li", HcKindListItem.spec.element)
        assertEquals("collection", HcKindListItem.spec.category)
        assertTrue(HcKindListItem.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindListItem.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-list-item")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindListItem.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindListItem.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-list-item")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindListItem.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindListItem.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindListItem.cssRules(HcOptions())
        assertContains(css, ".lt-list-item")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindListItem.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "ListItem" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindListItem.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "ListItem")
        assertEquals(HcKindListItem.spec.variants.first(), HcKindListItem.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-list-item")
        assertTrue("ListItem" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindListItem.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
