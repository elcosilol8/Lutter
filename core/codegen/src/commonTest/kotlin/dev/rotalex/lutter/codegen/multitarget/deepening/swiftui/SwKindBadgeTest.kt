package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Badge emitter. */
class SwKindBadgeTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("badge-1"),
            "Badge",
            listOf(
                MtProp("value", MtValue.Number(3.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Badge", SwKindBadge.spec.kind)
        assertEquals("Text", SwKindBadge.spec.view)
        assertEquals("feedback", SwKindBadge.spec.category)
        assertTrue(SwKindBadge.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindBadge.render(fixture(), SwContext(), 0)
        assertContains(source, "Text(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindBadge.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindBadge.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindBadge.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindBadge.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Badge" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindBadge.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Badge")
        assertEquals(SwKindBadge.spec.variants.first(), SwKindBadge.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Text(")
        assertTrue("Badge" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindBadge.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Badge")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindBadge.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindBadge.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
