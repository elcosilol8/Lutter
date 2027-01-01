package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened SwiftUI Repeat emitter. */
class SwKindRepeatTest {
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
            MtId("repeat-1"),
            "Repeat",
            listOf(
                MtProp("items", MtValue.Text("users")),
                MtProp("itemName", MtValue.Text("user")),
                MtProp("count", MtValue.Number(2.0)),
            ),
            listOf(child, second),
        )
    }

    @Test
    fun specDeclaresKindAndView() {
        assertEquals("Repeat", SwKindRepeat.spec.kind)
        assertEquals("ForEach", SwKindRepeat.spec.view)
        assertEquals("logic", SwKindRepeat.spec.category)
        assertTrue(SwKindRepeat.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsView() {
        val source = SwKindRepeat.render(fixture(), SwContext(), 0)
        assertContains(source, "ForEach")
    }

    @Test
    fun renderIsNotBlank() {
        val source = SwKindRepeat.render(fixture(), SwContext(), 0)
        assertTrue(source.isNotBlank())
    }

    @Test
    fun modifiersAreOrdered() {
        val modifiers = SwKindRepeat.modifiers(fixture(), SwContext())
        val ranks = modifiers.map { it.rank }
        assertEquals(ranks.sorted(), ranks)
    }

    @Test
    fun modifiersIncludeAccessibilityIdentifier() {
        val modifiers = SwKindRepeat.modifiers(fixture(), SwContext())
        assertTrue(
            modifiers.any { it.name == "accessibilityIdentifier" } ||
                modifiers.any { it.name == "accessibilityHidden" },
        )
    }

    @Test
    fun lossesAreDeclared() {
        val losses = SwKindRepeat.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Repeat" })
        assertTrue(losses.all { it.code.startsWith("swiftui.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = SwKindRepeat.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Repeat")
        assertEquals(SwKindRepeat.spec.variants.first(), SwKindRepeat.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val source = SwDispatch.render(fixture(), SwContext(), 0)
        assertContains(source, "ForEach")
        assertTrue("Repeat" in SwDispatch.kinds)
    }

    @Test
    fun previewSnippetContainsPreview() {
        val preview = SwKindRepeat.previewSnippet(fixture())
        assertContains(preview, "#Preview")
        assertContains(preview, "Repeat")
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = SwKindRepeat.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }

    @Test
    fun stateDeclMatchesKind() {
        val decl = SwKindRepeat.stateDecl(fixture())
        assertTrue(decl == null || decl.wrapper == "State")
    }
}
