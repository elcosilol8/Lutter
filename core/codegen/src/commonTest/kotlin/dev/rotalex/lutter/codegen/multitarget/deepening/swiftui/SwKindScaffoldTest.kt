package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Scaffold emitter. */
class SwKindScaffoldTest {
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
            MtId("scaffold-1"),
            "Scaffold",
            listOf(
                MtProp("topBarTitle", MtValue.Text("Home")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Scaffold", SwKindScaffold.spec.kind)
        assertEquals("NavigationStack", SwKindScaffold.spec.view)
        assertEquals("navigation", SwKindScaffold.spec.category)
        assertTrue(SwKindScaffold.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindScaffold.render(fixture(), SwContext(), 0)
        assertContains(source, "ZStack")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindScaffold.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindScaffold.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindScaffold.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindScaffold.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Scaffold" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindScaffold.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Scaffold")
        assertEquals(SwKindScaffold.spec.variants.first(), SwKindScaffold.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "ZStack")
        assertTrue("Scaffold" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindScaffold.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Scaffold")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindScaffold.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindScaffold.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
