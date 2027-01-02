package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Text emitter. */
class SwKindTextTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("text-1"),
            "Text",
            listOf(
                MtProp("text", MtValue.Text("Hello world")),
                MtProp("style", MtValue.Text("title")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Text", SwKindText.spec.kind)
        assertEquals("Text", SwKindText.spec.view)
        assertEquals("content", SwKindText.spec.category)
        assertTrue(SwKindText.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindText.render(fixture(), SwContext(), 0)
        assertContains(source, "Text(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindText.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindText.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindText.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindText.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Text" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindText.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Text")
        assertEquals(SwKindText.spec.variants.first(), SwKindText.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Text(")
        assertTrue("Text" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindText.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Text")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindText.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindText.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
