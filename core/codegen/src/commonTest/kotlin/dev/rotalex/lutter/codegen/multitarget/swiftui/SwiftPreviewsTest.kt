package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

/** Preview variant generation. */
class SwiftPreviewsTest {
    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Shop",
            screens =
                listOf(
                    MtScreen(
                        MtId("home"),
                        "Home",
                        MtNode(MtId("r"), "Text", listOf(MtProp("text", MtValue.Text("Hi")))),
                        route = "home",
                    ),
                ),
        )

    /** Every variant is emitted per screen. */
    @Test
    fun previewVariants() {
        val result = SwiftUiBackend().generate(document())
        val previews = result.files.first { it.path == "Previews.swift" }.content
        assertContains(previews, "#Preview(\"Home - Light\")")
        assertContains(previews, "#Preview(\"Home - Dark\")")
        assertContains(previews, "#Preview(\"Home - Accessibility Type\")")
        assertContains(previews, "#Preview(\"Home - Right to Left\")")
        assertContains(previews, ".dynamicTypeSize(.accessibility3)")
        assertContains(previews, ".environment(\\.layoutDirection, .rightToLeft)")
        assertContains(previews, ".preferredColorScheme(.dark)")
    }

    /** Disabling previews drops the file and inline previews. */
    @Test
    fun previewsDisabled() {
        val result =
            SwiftUiBackend(SwiftUiOptions(includePreviews = false))
                .generate(document())
        assertFalse(result.files.any { it.path == "Previews.swift" })
        assertFalse(result.files.any { it.content.contains("#Preview") })
    }
}
