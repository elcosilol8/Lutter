package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtCoreTest {
    @Test
    fun targetSlugsAndParsing() {
        assertEquals("compose-mp", MtTarget.COMPOSE_MP.slug)
        assertEquals("html-css", MtTarget.HTML_CSS.slug)
        assertEquals(MtTarget.FLUTTER, MtTarget.parse("flutter"))
        assertEquals(MtTarget.REACT_NATIVE, MtTarget.parse("react-native"))
        assertEquals(MtTarget.SWIFTUI, MtTarget.parse(" SwiftUI "))
        assertNull(MtTarget.parse("cobol"))
        assertFailsWith<IllegalArgumentException> { MtTarget.require("cobol") }
        assertEquals(7, MtTarget.entries.size)
    }

    @Test
    fun targetMetadata() {
        assertTrue(MtTarget.FLUTTER.isNativeMobile)
        assertTrue(MtTarget.REACT_WEB.isWeb)
        assertFalse(MtTarget.COMPOSE_MP.isWeb)
        assertEquals("kt", MtTarget.COMPOSE_MP.primaryExtension)
        assertEquals("dart", MtTarget.FLUTTER.primaryExtension)
        assertEquals("xml", MtTarget.ANDROID_XML.primaryExtension)
        assertTrue(MtTarget.SWIFTUI.label.isNotBlank())
    }

    @Test
    fun idSlugAndValidation() {
        assertEquals("hello-world", MtId.slug("Hello, World!").value)
        assertEquals("node", MtId.slug("!!!").value)
        assertEquals("a-b-c", MtId.slug("a  b--c").value)
        assertTrue(MtId.isValid("screen-1"))
        assertTrue(MtId.isValid("_private"))
        assertFalse(MtId.isValid("1starts-digit"))
        assertFalse(MtId.isValid("has space"))
        assertFalse(MtId.isValid(""))
        assertFailsWith<IllegalArgumentException> { MtId(" ") }
    }

    @Test
    fun nodePropHelpers() {
        val node =
            MtNode(
                MtId("n1"),
                "Text",
                listOf(MtProp("text", MtValue.Text("Hi")), MtProp("fontSize", MtValue.Number(20.0))),
            )
        assertEquals("Hi", node.textProp("text"))
        assertEquals("fallback", node.textProp("missing", "fallback"))
        assertEquals(20.0, node.numberProp("fontSize"))
        assertFalse(node.boolProp("visible"))
        assertTrue(node.boolProp("visible", true))
        assertTrue(node.hasProp("text"))
        val changed = node.withProp("text", MtValue.Text("Bye"))
        assertEquals("Bye", changed.textProp("text"))
        assertEquals(2, changed.props.size)
        assertEquals(1, node.withoutProp("text").props.size)
        assertEquals("Hi", node.textProp("text"))
    }

    @Test
    fun nodeChildrenAndSlots() {
        val parent =
            MtNode(
                MtId("s"),
                "Scaffold",
                children =
                    listOf(
                        MtNode(MtId("a"), "TopBar", slot = "topBar"),
                        MtNode(MtId("b"), "Column", slot = "content"),
                        MtNode(MtId("c"), "Column"),
                    ),
            )
        assertEquals(listOf("a"), parent.childrenInSlot("topBar").map { it.id.value })
        assertEquals(listOf("topBar", "content"), parent.childSlots())
        assertEquals(4, parent.withChild(MtNode(MtId("d"), "Text")).children.size)
    }

    @Test
    fun documentLookups() {
        val document = MtSamples.login()
        assertNotNull(document.screen(MtId("login")))
        assertNotNull(document.screenByRoute("/recover"))
        assertNull(document.screenByRoute("/nope"))
        assertFalse(document.isEmpty())
        assertTrue(MtDocument(MtId("x"), "Empty").isEmpty())
        val profile = MtSamples.profile()
        assertNotNull(profile.componentByName("StatBlock"))
        assertEquals(2, profile.componentByName("StatBlock")!!.requiredParams().size)
        val checkout = MtSamples.checkout()
        assertNotNull(checkout.resourceByName("keyboard.png"))
    }

    @Test
    fun diagnosticsAndGenerationResult() {
        val error = MtDiagnostic.error("x.y", "bad", MtId("n"))
        assertTrue(error.isError)
        assertFalse(error.isWarning)
        val result =
            MtGenerationResult(
                target = MtTarget.FLUTTER,
                files = listOf(MtGeneratedFile("lib/main.dart", "a\nb\nc")),
                diagnostics = listOf(MtDiagnostic.warning("w", "warn")),
                losses = listOf("one"),
            )
        assertTrue(result.succeeded)
        assertEquals(3, result.totalLines)
        assertEquals("main.dart", result.files[0].fileName)
        assertEquals("dart", result.files[0].extension)
        assertNotNull(result.file("lib/main.dart"))
        val failed = result.copy(diagnostics = listOf(error))
        assertFalse(failed.succeeded)
    }

    @Test
    fun kindAndPropConstantsCoverCatalog() {
        assertEquals(31, MtNodeKinds.all.size)
        assertEquals(31, MtNodeKinds.all.distinct().size)
        assertTrue(MtNodeKinds.isKnown("Column"))
        assertFalse(MtNodeKinds.isKnown("column"))
        assertEquals("Column", MtNodeKinds.canonical("column"))
        assertNull(MtNodeKinds.canonical("Banana"))
        assertEquals(29, MtProps.all.size)
        assertTrue(MtProps.isCommon("onClick"))
        assertFalse(MtProps.isCommon("component"))
    }

    @Test
    fun themeHelpers() {
        val theme = MtTheme("t").withToken("a", MtValue.Number(1.0))
        assertEquals(MtValue.Number(1.0), theme.token("a"))
        assertNull(theme.withoutToken("a").token("a"))
        assertFalse(theme.dark)
    }
}
