package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Row emitter. */
class SwKindRowTest {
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
            MtId("row-1"),
            "Row",
            emptyList(),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Row", SwKindRow.spec.kind)
        assertEquals("HStack", SwKindRow.spec.view)
        assertEquals("layout", SwKindRow.spec.category)
        assertTrue(SwKindRow.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindRow.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindRow.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindRow.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindRow.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindRow.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Row" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindRow.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Row")
        assertEquals(SwKindRow.spec.variants.first(), SwKindRow.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
        assertTrue("Row" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindRow.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Row")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindRow.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindRow.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
