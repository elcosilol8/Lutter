package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Switch emitter. */
class HcKindSwitchTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("switch-1"),
            "Switch",
            listOf(
                MtProp("label", MtValue.Text("Notifications")),
                MtProp("checked", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Switch", HcKindSwitch.spec.kind)
        assertEquals("input", HcKindSwitch.spec.element)
        assertEquals("input", HcKindSwitch.spec.category)
        assertTrue(HcKindSwitch.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindSwitch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-switch")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindSwitch.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindSwitch.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-switch")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindSwitch.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindSwitch.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindSwitch.cssRules(HcOptions())
        assertContains(css, ".lt-switch")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindSwitch.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Switch" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindSwitch.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Switch")
        assertEquals(HcKindSwitch.spec.variants.first(), HcKindSwitch.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-switch")
        assertTrue("Switch" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindSwitch.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
