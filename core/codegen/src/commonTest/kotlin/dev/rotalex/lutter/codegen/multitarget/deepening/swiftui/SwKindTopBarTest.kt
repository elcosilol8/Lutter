package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI TopBar emitter. */
class SwKindTopBarTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("top-bar-1"),
            "TopBar",
            listOf(
                MtProp("title", MtValue.Text("Home")),
                MtProp("navigationIcon", MtValue.Text("arrowBack")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("TopBar", SwKindTopBar.spec.kind)
        assertEquals("HStack", SwKindTopBar.spec.view)
        assertEquals("navigation", SwKindTopBar.spec.category)
        assertTrue(SwKindTopBar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindTopBar.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindTopBar.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindTopBar.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindTopBar.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindTopBar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "TopBar" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindTopBar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "TopBar")
        assertEquals(SwKindTopBar.spec.variants.first(), SwKindTopBar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
        assertTrue("TopBar" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindTopBar.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "TopBar")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindTopBar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindTopBar.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
