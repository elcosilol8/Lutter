package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Switch emitter. */
class SwKindSwitchTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("switch-1"),
            "Switch",
            listOf(
                MtProp("label", MtValue.Text("Notifications")),
                MtProp("checked", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Switch", SwKindSwitch.spec.kind)
        assertEquals("Toggle", SwKindSwitch.spec.view)
        assertEquals("input", SwKindSwitch.spec.category)
        assertTrue(SwKindSwitch.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindSwitch.render(fixture(), SwContext(), 0)
        assertContains(source, "Toggle(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindSwitch.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindSwitch.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindSwitch.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindSwitch.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Switch" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindSwitch.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Switch")
        assertEquals(SwKindSwitch.spec.variants.first(), SwKindSwitch.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Toggle(")
        assertTrue("Switch" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindSwitch.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Switch")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindSwitch.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindSwitch.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
