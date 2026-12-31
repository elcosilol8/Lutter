package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Chip emitter. */
class SwKindChipTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("chip-1"),
            "Chip",
            listOf(
                MtProp("label", MtValue.Text("Filter")),
                MtProp("selected", MtValue.Bool(true)),
                MtProp("onClick", MtValue.Text("toggleFilter")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Chip", SwKindChip.spec.kind)
        assertEquals("Button", SwKindChip.spec.view)
        assertEquals("input", SwKindChip.spec.category)
        assertTrue(SwKindChip.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindChip.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindChip.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindChip.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindChip.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindChip.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Chip" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindChip.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Chip")
        assertEquals(SwKindChip.spec.variants.first(), SwKindChip.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
        assertTrue("Chip" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindChip.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Chip")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindChip.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindChip.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
