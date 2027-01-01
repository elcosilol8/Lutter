package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Button emitter. */
class SwKindButtonTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("button-1"),
            "Button",
            listOf(
                MtProp("text", MtValue.Text("Save")),
                MtProp("onClick", MtValue.Text("save")),
                MtProp("variant", MtValue.Text("filled")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Button", SwKindButton.spec.kind)
        assertEquals("Button", SwKindButton.spec.view)
        assertEquals("input", SwKindButton.spec.category)
        assertTrue(SwKindButton.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindButton.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindButton.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindButton.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindButton.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindButton.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Button" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindButton.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Button")
        assertEquals(SwKindButton.spec.variants.first(), SwKindButton.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
        assertTrue("Button" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindButton.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Button")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindButton.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindButton.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
