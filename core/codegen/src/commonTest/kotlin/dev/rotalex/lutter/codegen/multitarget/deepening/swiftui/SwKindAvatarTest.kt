package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Avatar emitter. */
class SwKindAvatarTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("avatar-1"),
            "Avatar",
            listOf(
                MtProp("label", MtValue.Text("Ada Lovelace")),
                MtProp("size", MtValue.Number(48.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Avatar", SwKindAvatar.spec.kind)
        assertEquals("ZStack", SwKindAvatar.spec.view)
        assertEquals("content", SwKindAvatar.spec.category)
        assertTrue(SwKindAvatar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindAvatar.render(fixture(), SwContext(), 0)
        assertContains(source, "ZStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindAvatar.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindAvatar.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindAvatar.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindAvatar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Avatar" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindAvatar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Avatar")
        assertEquals(SwKindAvatar.spec.variants.first(), SwKindAvatar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "ZStack")
        assertTrue("Avatar" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindAvatar.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Avatar")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindAvatar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindAvatar.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
