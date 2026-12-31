package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Slider emitter. */
class SwKindSliderTest {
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
    fun specDeclaresKindAndView() {
        assertEquals("Slider", SwKindSlider.spec.kind)
        assertEquals("Slider", SwKindSlider.spec.view)
        assertEquals("input", SwKindSlider.spec.category)
        assertTrue(SwKindSlider.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindSlider.render(fixture(), SwContext(), 0)
        assertContains(source, "Slider(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindSlider.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindSlider.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindSlider.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindSlider.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Slider" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindSlider.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Slider")
        assertEquals(SwKindSlider.spec.variants.first(), SwKindSlider.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Slider(")
        assertTrue("Slider" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindSlider.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Slider")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindSlider.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindSlider.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
