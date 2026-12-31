package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Spacer emitter. */
class SwKindSpacerTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("spacer-1"),
            "Spacer",
            listOf(
                MtProp("size", MtValue.Number(16.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Spacer", SwKindSpacer.spec.kind)
        assertEquals("Spacer", SwKindSpacer.spec.view)
        assertEquals("layout", SwKindSpacer.spec.category)
        assertTrue(SwKindSpacer.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindSpacer.render(fixture(), SwContext(), 0)
        assertContains(source, "Spacer")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindSpacer.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindSpacer.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindSpacer.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindSpacer.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Spacer" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindSpacer.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Spacer")
        assertEquals(SwKindSpacer.spec.variants.first(), SwKindSpacer.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Spacer")
        assertTrue("Spacer" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindSpacer.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Spacer")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindSpacer.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindSpacer.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
