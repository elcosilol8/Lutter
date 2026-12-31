package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Divider emitter. */
class SwKindDividerTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("divider-1"),
            "Divider",
            listOf(
                MtProp("thickness", MtValue.Number(1.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Divider", SwKindDivider.spec.kind)
        assertEquals("Divider", SwKindDivider.spec.view)
        assertEquals("content", SwKindDivider.spec.category)
        assertTrue(SwKindDivider.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindDivider.render(fixture(), SwContext(), 0)
        assertContains(source, "Divider()")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindDivider.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindDivider.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindDivider.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindDivider.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Divider" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindDivider.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Divider")
        assertEquals(SwKindDivider.spec.variants.first(), SwKindDivider.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Divider()")
        assertTrue("Divider" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindDivider.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Divider")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindDivider.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindDivider.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
