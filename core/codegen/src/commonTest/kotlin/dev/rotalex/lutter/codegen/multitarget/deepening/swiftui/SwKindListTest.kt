package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI List emitter. */
class SwKindListTest {
    private fun fixture(): MtNode {
        val child =
            MtNode(
                MtId("child-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Child"))),
            )
        val second =
            MtNode(
                MtId("second-label"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Second"))),
            )
        return MtNode(
            MtId("list-1"),
            "List",
            listOf(
                MtProp("variant", MtValue.Text("inset")),
                MtProp("header", MtValue.Text("Items")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("List", SwKindList.spec.kind)
        assertEquals("List", SwKindList.spec.view)
        assertEquals("collection", SwKindList.spec.category)
        assertTrue(SwKindList.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindList.render(fixture(), SwContext(), 0)
        assertContains(source, "List {")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindList.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindList.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindList.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindList.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "List" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindList.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "List")
        assertEquals(SwKindList.spec.variants.first(), SwKindList.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "List {")
        assertTrue("List" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindList.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "List")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindList.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindList.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
