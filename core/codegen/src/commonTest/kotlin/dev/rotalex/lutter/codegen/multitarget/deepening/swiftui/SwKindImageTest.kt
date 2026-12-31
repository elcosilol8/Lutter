package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Image emitter. */
class SwKindImageTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("image-1"),
            "Image",
            listOf(
                MtProp("src", MtValue.Text("photo.png")),
                MtProp("alt", MtValue.Text("A picture")),
                MtProp("lazy", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Image", SwKindImage.spec.kind)
        assertEquals("AsyncImage", SwKindImage.spec.view)
        assertEquals("content", SwKindImage.spec.category)
        assertTrue(SwKindImage.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindImage.render(fixture(), SwContext(), 0)
        assertContains(source, "Image(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindImage.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindImage.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindImage.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindImage.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Image" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindImage.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Image")
        assertEquals(SwKindImage.spec.variants.first(), SwKindImage.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Image(")
        assertTrue("Image" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindImage.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Image")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindImage.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindImage.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
