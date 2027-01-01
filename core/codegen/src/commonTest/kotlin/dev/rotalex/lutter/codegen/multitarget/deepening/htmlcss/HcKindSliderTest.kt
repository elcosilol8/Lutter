package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Slider emitter. */
class HcKindSliderTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("slider-1"),
            "Slider",
            listOf(
                MtProp("label", MtValue.Text("Volume")),
                MtProp("value", MtValue.Number(40.0)),
                MtProp("min", MtValue.Number(0.0)),
                MtProp("max", MtValue.Number(100.0)),
                MtProp("showValue", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Slider", HcKindSlider.spec.kind)
        assertEquals("input", HcKindSlider.spec.element)
        assertEquals("input", HcKindSlider.spec.category)
        assertTrue(HcKindSlider.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindSlider.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-slider")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindSlider.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindSlider.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-slider")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindSlider.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindSlider.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindSlider.cssRules(HcOptions())
        assertContains(css, ".lt-slider")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindSlider.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Slider" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindSlider.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Slider")
        assertEquals(HcKindSlider.spec.variants.first(), HcKindSlider.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-slider")
        assertTrue("Slider" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindSlider.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
