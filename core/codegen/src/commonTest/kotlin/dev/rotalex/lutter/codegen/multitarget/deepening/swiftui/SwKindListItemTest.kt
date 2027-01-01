package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI ListItem emitter. */
class SwKindListItemTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("list-item-1"),
            "ListItem",
            listOf(
                MtProp("text", MtValue.Text("Row title")),
                MtProp("supportingText", MtValue.Text("Row detail")),
                MtProp("route", MtValue.Text("home")),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("ListItem", SwKindListItem.spec.kind)
        assertEquals("HStack", SwKindListItem.spec.view)
        assertEquals("collection", SwKindListItem.spec.category)
        assertTrue(SwKindListItem.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindListItem.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindListItem.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindListItem.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindListItem.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindListItem.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "ListItem" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindListItem.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "ListItem")
        assertEquals(SwKindListItem.spec.variants.first(), SwKindListItem.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
        assertTrue("ListItem" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindListItem.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "ListItem")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindListItem.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindListItem.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
