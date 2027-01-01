package dev.rotalex.lutter.editor

import kotlin.test.Test
import kotlin.test.assertEquals

class FriendlyLabelsTest {
    @Test
    fun `known keys read in plain words`() {
        assertEquals("Shown", friendlyLabel("visible"))
        assertEquals("Inner spacing", friendlyLabel("padding"))
        assertEquals("Description for screen readers", friendlyLabel("contentDescription"))
        assertEquals("When tapped", friendlyLabel("onClick"))
    }

    @Test
    fun `unknown camel case keys split into words`() {
        assertEquals("Card corner radius", friendlyLabel("cardCornerRadius"))
        assertEquals("Max item count", friendlyLabel("maxItemCount"))
    }

    @Test
    fun `acronyms do not split letter by letter`() {
        assertEquals("Image link", friendlyLabel("imageUrl"))
        assertEquals("Html content", friendlyLabel("htmlContent"))
    }

    @Test
    fun `choice entries read in plain words and unknown ones split`() {
        assertEquals("Stretch to fill", friendlyChoiceLabel("FillBounds"))
        assertEquals("Space between", friendlyChoiceLabel("SpaceBetween"))
        assertEquals("Top start", friendlyChoiceLabel("TopStart"))
        assertEquals("Semi bold", friendlyChoiceLabel("SemiBold"))
        assertEquals("Custom entry", friendlyChoiceLabel("CustomEntry"))
    }

    @Test
    fun `separators and single words survive`() {
        assertEquals("Start padding", friendlyLabel("start_padding"))
        assertEquals("Opacity", friendlyLabel("opacity"))
        assertEquals("", friendlyLabel(""))
    }
}
