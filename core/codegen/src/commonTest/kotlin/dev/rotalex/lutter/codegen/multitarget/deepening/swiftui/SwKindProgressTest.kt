package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Progress emitter. */
class SwKindProgressTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("progress-1"),
            "Progress",
            listOf(
                MtProp("value", MtValue.Number(0.5)),
                MtProp("label", MtValue.Text("Loading")),
                MtProp("max", MtValue.Number(1.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Progress", SwKindProgress.spec.kind)
        assertEquals("ProgressView", SwKindProgress.spec.view)
        assertEquals("feedback", SwKindProgress.spec.category)
        assertTrue(SwKindProgress.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindProgress.render(fixture(), SwContext(), 0)
        assertContains(source, "ProgressView")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindProgress.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindProgress.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindProgress.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindProgress.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Progress" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindProgress.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Progress")
        assertEquals(SwKindProgress.spec.variants.first(), SwKindProgress.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "ProgressView")
        assertTrue("Progress" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindProgress.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Progress")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindProgress.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindProgress.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
