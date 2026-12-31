package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI BottomBar emitter. */
class SwKindBottomBarTest {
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
            MtId("bottom-bar-1"),
            "BottomBar",
            listOf(
                MtProp("selectedIndex", MtValue.Number(0.0)),
                MtProp("showLabels", MtValue.Bool(true)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("BottomBar", SwKindBottomBar.spec.kind)
        assertEquals("HStack", SwKindBottomBar.spec.view)
        assertEquals("navigation", SwKindBottomBar.spec.category)
        assertTrue(SwKindBottomBar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindBottomBar.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindBottomBar.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindBottomBar.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindBottomBar.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindBottomBar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "BottomBar" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindBottomBar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "BottomBar")
        assertEquals(SwKindBottomBar.spec.variants.first(), SwKindBottomBar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "HStack")
        assertTrue("BottomBar" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindBottomBar.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "BottomBar")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindBottomBar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindBottomBar.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
