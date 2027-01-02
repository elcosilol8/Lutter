package dev.rotalex.lutter.schema.presentation

import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.TypeId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TokenKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.prop
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Labels derive from spellings alone: no catalog of known names exists to consult, so a
 * plugin property nobody listed still reads as words, and the document spelling is untouched.
 */
class FriendlyLabelsTest {
    @Test
    fun `camel snake kebab and digit boundaries become words`() {
        assertEquals("Content description", friendlyLabel("contentDescription"))
        assertEquals("Fill max width", friendlyLabel("fillMaxWidth"))
        assertEquals("Horizontal padding", friendlyLabel("horizontal_padding"))
        assertEquals("Max lines 2", friendlyLabel("maxLines2"))
        assertEquals("URL value", friendlyLabel("URLValue"))
        assertEquals("", friendlyLabel(""))
    }

    @Test
    fun `namespaces name the owner not the thing`() {
        assertEquals("Dialog", friendlyIdLabel("m3.Dialog"))
        assertEquals("Fill max width", friendlyIdLabel("layout.fillMaxWidth"))
        assertEquals("Navigate", friendlyIdLabel("nav.navigate"))
    }

    @Test
    fun `property and event labels derive from their keys`() {
        val visible = prop<Boolean>("visible", TypeRef.Bool, editor = EditorHints.Toggle)
        assertEquals("Visible", visible.label)
        assertEquals("Click", EventSpec(EventKey("onClick")).label)
        assertEquals("Value change", EventSpec(EventKey("onValueChange")).label)
        assertEquals("Dismiss", EventSpec(EventKey("onDismiss")).label)
        assertEquals("Once", EventSpec(EventKey("once")).label)
    }

    @Test
    fun `type names compose in plain words`() {
        assertEquals("On / off", TypeRef.Bool.friendlyName)
        assertEquals("Text, may be empty", TypeRef.Nullable(TypeRef.Str).friendlyName)
        assertEquals("List of text", TypeRef.ListOf(TypeRef.Str).friendlyName)
        assertEquals(
            "Content scale",
            TypeRef.Enum(TypeId("ContentScale")).friendlyName,
        )
        assertEquals("Page reference", TypeRef.Ref(RefKind.Page).friendlyName)
        assertEquals("Color theme value", TypeRef.Token(TokenKind.Color).friendlyName)
    }
}
