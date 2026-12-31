package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Dialog emitter. */
class SwKindDialogTest {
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
            MtId("dialog-1"),
            "Dialog",
            listOf(
                MtProp("title", MtValue.Text("Confirm")),
                MtProp("text", MtValue.Text("Are you sure?")),
                MtProp("triggerLabel", MtValue.Text("Open")),
                MtProp("confirmLabel", MtValue.Text("Yes")),
                MtProp("dismissLabel", MtValue.Text("No")),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Dialog", SwKindDialog.spec.kind)
        assertEquals("VStack", SwKindDialog.spec.view)
        assertEquals("overlay", SwKindDialog.spec.category)
        assertTrue(SwKindDialog.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindDialog.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindDialog.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindDialog.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindDialog.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindDialog.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Dialog" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindDialog.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Dialog")
        assertEquals(SwKindDialog.spec.variants.first(), SwKindDialog.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "Button(")
        assertTrue("Dialog" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindDialog.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Dialog")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindDialog.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindDialog.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
