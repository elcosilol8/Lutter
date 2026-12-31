package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Checkbox emitter. */
class SwKindCheckboxTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("checkbox-1"),
            "Checkbox",
            listOf(
                MtProp("label", MtValue.Text("Accept terms")),
                MtProp("checked", MtValue.Bool(false)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Checkbox", SwKindCheckbox.spec.kind)
        assertEquals("Toggle", SwKindCheckbox.spec.view)
        assertEquals("input", SwKindCheckbox.spec.category)
        assertTrue(SwKindCheckbox.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindCheckbox.render(fixture(), SwContext(), 0)
        assertContains(source, "Toggle(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindCheckbox.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindCheckbox.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindCheckbox.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindCheckbox.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Checkbox" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindCheckbox.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Checkbox")
        assertEquals(SwKindCheckbox.spec.variants.first(), SwKindCheckbox.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Toggle(")
        assertTrue("Checkbox" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindCheckbox.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Checkbox")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindCheckbox.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindCheckbox.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
