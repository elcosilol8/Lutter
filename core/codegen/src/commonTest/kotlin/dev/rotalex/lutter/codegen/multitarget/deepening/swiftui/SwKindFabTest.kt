package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Fab emitter. */
class SwKindFabTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("fab-1"),
            "Fab",
            listOf(
                MtProp("icon", MtValue.Text("plus")),
                MtProp("label", MtValue.Text("Create")),
                MtProp("onClick", MtValue.Text("create")),
                MtProp("extended", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Fab", SwKindFab.spec.kind)
        assertEquals("Button", SwKindFab.spec.view)
        assertEquals("input", SwKindFab.spec.category)
        assertTrue(SwKindFab.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindFab.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindFab.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindFab.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindFab.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindFab.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Fab" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindFab.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Fab")
        assertEquals(SwKindFab.spec.variants.first(), SwKindFab.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
        assertTrue("Fab" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindFab.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Fab")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindFab.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindFab.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
