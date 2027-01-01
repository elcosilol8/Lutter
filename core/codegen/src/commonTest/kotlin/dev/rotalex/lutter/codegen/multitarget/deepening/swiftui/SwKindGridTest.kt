package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Grid emitter. */
class SwKindGridTest {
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
            MtId("grid-1"),
            "Grid",
            listOf(
                MtProp("columns", MtValue.Number(2.0)),
                MtProp("gap", MtValue.Number(12.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Grid", SwKindGrid.spec.kind)
        assertEquals("LazyVGrid", SwKindGrid.spec.view)
        assertEquals("layout", SwKindGrid.spec.category)
        assertTrue(SwKindGrid.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindGrid.render(fixture(), SwContext(), 0)
        assertContains(source, "LazyVGrid")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindGrid.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindGrid.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindGrid.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindGrid.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Grid" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindGrid.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Grid")
        assertEquals(SwKindGrid.spec.variants.first(), SwKindGrid.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "LazyVGrid")
        assertTrue("Grid" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindGrid.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Grid")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindGrid.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindGrid.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
