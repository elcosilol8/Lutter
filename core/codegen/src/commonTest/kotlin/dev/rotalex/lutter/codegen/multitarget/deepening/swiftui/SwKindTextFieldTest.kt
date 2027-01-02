package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI TextField emitter. */
class SwKindTextFieldTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("text-field-1"),
            "TextField",
            listOf(
                MtProp("label", MtValue.Text("Email")),
                MtProp("placeholder", MtValue.Text("you@example.com")),
                MtProp("inputType", MtValue.Text("email")),
                MtProp("required", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("TextField", SwKindTextField.spec.kind)
        assertEquals("TextField", SwKindTextField.spec.view)
        assertEquals("input", SwKindTextField.spec.category)
        assertTrue(SwKindTextField.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindTextField.render(fixture(), SwContext(), 0)
        assertContains(source, "TextField(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindTextField.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindTextField.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindTextField.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindTextField.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "TextField" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindTextField.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "TextField")
        assertEquals(SwKindTextField.spec.variants.first(), SwKindTextField.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "TextField(")
        assertTrue("TextField" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindTextField.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "TextField")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindTextField.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindTextField.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
