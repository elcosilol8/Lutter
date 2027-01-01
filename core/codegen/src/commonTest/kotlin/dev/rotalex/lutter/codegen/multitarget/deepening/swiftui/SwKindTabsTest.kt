package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Tabs emitter. */
class SwKindTabsTest {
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
            MtId("tabs-1"),
            "Tabs",
            listOf(
                MtProp("selectedIndex", MtValue.Number(0.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Tabs", SwKindTabs.spec.kind)
        assertEquals("TabView", SwKindTabs.spec.view)
        assertEquals("navigation", SwKindTabs.spec.category)
        assertTrue(SwKindTabs.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindTabs.render(fixture(), SwContext(), 0)
        assertContains(source, "TabView")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindTabs.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindTabs.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindTabs.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindTabs.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Tabs" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindTabs.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Tabs")
        assertEquals(SwKindTabs.spec.variants.first(), SwKindTabs.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "TabView")
        assertTrue("Tabs" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindTabs.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Tabs")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindTabs.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindTabs.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
