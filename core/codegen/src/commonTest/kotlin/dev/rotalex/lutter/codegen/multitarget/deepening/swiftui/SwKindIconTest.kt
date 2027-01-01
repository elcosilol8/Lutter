package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Icon emitter. */
class SwKindIconTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("icon-1"),
            "Icon",
            listOf(
                MtProp("icon", MtValue.Text("home")),
                MtProp("contentDescription", MtValue.Text("Home")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Icon", SwKindIcon.spec.kind)
        assertEquals("Image", SwKindIcon.spec.view)
        assertEquals("content", SwKindIcon.spec.category)
        assertTrue(SwKindIcon.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindIcon.render(fixture(), SwContext(), 0)
        assertContains(source, "Image(systemName:")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindIcon.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindIcon.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindIcon.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindIcon.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Icon" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindIcon.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Icon")
        assertEquals(SwKindIcon.spec.variants.first(), SwKindIcon.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Image(systemName:")
        assertTrue("Icon" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindIcon.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Icon")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindIcon.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindIcon.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
