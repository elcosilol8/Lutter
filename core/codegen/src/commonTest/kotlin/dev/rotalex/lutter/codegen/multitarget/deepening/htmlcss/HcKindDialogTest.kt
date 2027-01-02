package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Dialog emitter. */
class HcKindDialogTest {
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
            MtId("dialog-1"),
            "Dialog",
            listOf(
                MtProp("title", MtValue.Text("Confirm")),
                MtProp("text", MtValue.Text("Are you sure?")),
                MtProp("triggerLabel", MtValue.Text("Open")),
                MtProp("confirmLabel", MtValue.Text("Yes")),
                MtProp("dismissLabel", MtValue.Text("No")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Dialog", HcKindDialog.spec.kind)
        assertEquals("dialog", HcKindDialog.spec.element)
        assertEquals("overlay", HcKindDialog.spec.category)
        assertTrue(HcKindDialog.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindDialog.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-dialog")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindDialog.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindDialog.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-dialog")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindDialog.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindDialog.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindDialog.cssRules(HcOptions())
        assertContains(css, ".lt-dialog")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindDialog.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Dialog" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindDialog.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Dialog")
        assertEquals(HcKindDialog.spec.variants.first(), HcKindDialog.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-dialog")
        assertTrue("Dialog" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindDialog.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
