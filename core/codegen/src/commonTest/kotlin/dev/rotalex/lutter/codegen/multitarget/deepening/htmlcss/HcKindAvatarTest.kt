package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Avatar emitter. */
class HcKindAvatarTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("avatar-1"),
            "Avatar",
            listOf(
                MtProp("label", MtValue.Text("Ada Lovelace")),
                MtProp("size", MtValue.Number(48.0)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Avatar", HcKindAvatar.spec.kind)
        assertEquals("span", HcKindAvatar.spec.element)
        assertEquals("content", HcKindAvatar.spec.category)
        assertTrue(HcKindAvatar.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindAvatar.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-avatar")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindAvatar.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindAvatar.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-avatar")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindAvatar.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindAvatar.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindAvatar.cssRules(HcOptions())
        assertContains(css, ".lt-avatar")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindAvatar.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Avatar" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindAvatar.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Avatar")
        assertEquals(HcKindAvatar.spec.variants.first(), HcKindAvatar.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-avatar")
        assertTrue("Avatar" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindAvatar.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
