package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden tests for the deepened HTML Image emitter. */
class HcKindImageTest {
    private fun fixture(): MtNode =
        MtNode(
            MtId("image-1"),
            "Image",
            listOf(
                MtProp("src", MtValue.Text("photo.png")),
                MtProp("alt", MtValue.Text("A picture")),
                MtProp("lazy", MtValue.Bool(true)),
            ),
        )

    @Test
    fun specDeclaresKindAndElement() {
        assertEquals("Image", HcKindImage.spec.kind)
        assertEquals("img", HcKindImage.spec.element)
        assertEquals("content", HcKindImage.spec.category)
        assertTrue(HcKindImage.spec.variants.isNotEmpty())
    }

    @Test
    fun renderContainsBaseClass() {
        val markup = HcKindImage.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-image")
    }

    @Test
    fun renderContainsSemanticElement() {
        val markup = HcKindImage.render(fixture(), HcContext(), 0)
        assertContains(markup, "<")
        assertTrue(markup.isNotBlank())
    }

    @Test
    fun classesIncludeVariantOrState() {
        val classes = HcKindImage.classes(fixture(), HcContext())
        assertContains(classes.joinToString(" "), "lt-image")
    }

    @Test
    fun attributesCarryNodeId() {
        val attrs = HcKindImage.attributes(fixture(), HcContext())
        assertTrue(attrs.any { it.name == "id" })
    }

    @Test
    fun declsAreWellFormed() {
        val decls = HcKindImage.decls(fixture(), HcContext())
        assertTrue(decls.all { it.property.isNotBlank() && it.value.isNotBlank() })
    }

    @Test
    fun cssRulesContainBaseSelector() {
        val css = HcKindImage.cssRules(HcOptions())
        assertContains(css, ".lt-image")
    }

    @Test
    fun lossesAreDeclared() {
        val losses = HcKindImage.losses(fixture())
        assertTrue(losses.isNotEmpty())
        assertTrue(losses.all { it.kind == "Image" })
        assertTrue(losses.all { it.code.startsWith("htmlcss.") })
    }

    @Test
    fun unknownPropDeclaresLoss() {
        val node = fixture().withProp("mysteryProp", MtValue.Text("x"))
        val losses = HcKindImage.losses(node)
        assertTrue(losses.any { it.message.contains("mysteryProp") })
    }

    @Test
    fun variantFallsBackToFirst() {
        val node = MtNode(MtId("plain"), "Image")
        assertEquals(HcKindImage.spec.variants.first(), HcKindImage.variantOf(node))
    }

    @Test
    fun dispatchRendersKind() {
        val markup = HcDispatch.render(fixture(), HcContext(), 0)
        assertContains(markup, "lt-image")
        assertTrue("Image" in HcDispatch.kinds)
    }

    @Test
    fun auditReturnsFindingsList() {
        val findings = HcKindImage.audit(fixture())
        assertTrue(findings.all { it.isNotBlank() })
    }
}
