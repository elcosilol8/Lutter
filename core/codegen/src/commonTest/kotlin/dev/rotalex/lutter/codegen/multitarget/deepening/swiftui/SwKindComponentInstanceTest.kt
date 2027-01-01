package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI ComponentInstance emitter. */
class SwKindComponentInstanceTest {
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
            MtId("component-instance-1"),
            "ComponentInstance",
            listOf(
                MtProp("component", MtValue.Text("GreetingCard")),
                MtProp("title", MtValue.Text("Hello")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("ComponentInstance", SwKindComponentInstance.spec.kind)
        assertEquals("VStack", SwKindComponentInstance.spec.view)
        assertEquals("composition", SwKindComponentInstance.spec.category)
        assertTrue(SwKindComponentInstance.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindComponentInstance.render(fixture(), SwContext(), 0)
        assertContains(source, "GreetingCard(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindComponentInstance.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindComponentInstance.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindComponentInstance.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindComponentInstance.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "ComponentInstance" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindComponentInstance.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "ComponentInstance")
        assertEquals(SwKindComponentInstance.spec.variants.first(), SwKindComponentInstance.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "GreetingCard(")
        assertTrue("ComponentInstance" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindComponentInstance.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "ComponentInstance")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindComponentInstance.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindComponentInstance.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
