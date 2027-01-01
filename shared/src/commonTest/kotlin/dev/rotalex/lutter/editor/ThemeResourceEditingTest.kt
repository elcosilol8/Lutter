package dev.rotalex.lutter.editor

import dev.rotalex.lutter.model.doc.ColorRole
import dev.rotalex.lutter.model.doc.ColorSpec
import dev.rotalex.lutter.model.doc.PluralCategory
import dev.rotalex.lutter.model.doc.Qualifier
import dev.rotalex.lutter.model.doc.ResourceDecl
import dev.rotalex.lutter.model.doc.ResourceKind
import dev.rotalex.lutter.model.doc.ResourceSource
import dev.rotalex.lutter.model.doc.ResourceVariant
import dev.rotalex.lutter.model.doc.ThemeDecl
import dev.rotalex.lutter.model.ids.ResourceId
import dev.rotalex.lutter.model.ids.ThemeId
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ThemeResourceEditingTest {
    @Test
    fun `contrast black on white is 21 to 1`() {
        val ratio =
            ThemeResourceEditing.contrastRatio(
                ColorArgb(0xFF000000.toInt()),
                ColorArgb(0xFFFFFFFF.toInt()),
            )
        assertTrue(ratio > 20.9 && ratio < 21.1, "ratio was $ratio")
        assertEquals(
            1.0,
            ThemeResourceEditing.contrastRatio(
                ColorArgb(0xFF808080.toInt()),
                ColorArgb(0xFF808080.toInt()),
            ),
            0.001,
        )
    }

    @Test
    fun `seed derivation is deterministic and covers every role`() {
        val seed = ColorArgb(0xFF3F51B5.toInt())
        val first = ThemeResourceEditing.seedRoles(seed)
        val second = ThemeResourceEditing.seedRoles(seed)
        assertEquals(first, second)
        assertEquals(
            ThemeResourceEditing.COLOR_ROLES.toSet(),
            first.keys.map { it.value }.toSet(),
        )
        assertTrue(first.values.all { it.dark != null })
    }

    @Test
    fun `hex parsing accepts short and long forms and rejects junk`() {
        assertEquals(ColorArgb(0xFFFF0000.toInt()), ThemeResourceEditing.parseHex("#F00"))
        assertEquals(ColorArgb(0xFF3F51B5.toInt()), ThemeResourceEditing.parseHex("#3F51B5"))
        assertNull(ThemeResourceEditing.parseHex("#GGGGGG"))
        assertNull(ThemeResourceEditing.parseHex("blue"))
        assertNull(ThemeResourceEditing.parseHex("#12345"))
    }

    @Test
    fun `theme create select delete blocked and undo are one step each`() {
        val session = session()
        val theme = ThemeDecl(ThemeId("brand"), "Brand")
        assertTrue(session.putTheme(theme))
        assertTrue(session.selectTheme(theme.id))
        assertFalse(session.removeTheme(theme.id), "selected theme cannot be deleted")
        assertTrue(session.selectTheme(null))
        assertTrue(session.removeTheme(theme.id))
        assertTrue(session.document.themes.isEmpty())
        assertTrue(session.undo())
        assertEquals(theme, session.document.themes[theme.id])
    }

    @Test
    fun `no-op theme edit writes nothing`() {
        val session = session()
        val theme = ThemeDecl(ThemeId("brand"), "Brand")
        assertTrue(session.putTheme(theme))
        val revision = session.controller.state.value.revision
        assertFalse(session.putTheme(theme))
        assertEquals(revision, session.controller.state.value.revision)
    }

    @Test
    fun `component defaults survive a colour edit`() {
        val session = session()
        val theme =
            ThemeDecl(
                id = ThemeId("brand"),
                name = "Brand",
                colors = mapOf(ColorRole("primary") to ColorSpec(ColorArgb(0xFF000000.toInt()))),
                custom =
                    mapOf(
                        dev.rotalex.lutter.model.doc
                            .TokenName("brand.gap") to Value.Dp(8f),
                    ),
            )
        assertTrue(session.putTheme(theme))
        val edited =
            theme.copy(
                colors = theme.colors + (ColorRole("onPrimary") to ColorSpec(ColorArgb(0xFFFFFFFF.toInt()))),
            )
        assertTrue(session.putTheme(edited))
        assertEquals(
            theme.custom,
            session.document.themes
                .getValue(theme.id)
                .custom,
        )
        assertEquals(
            theme.componentDefaults,
            session.document.themes
                .getValue(theme.id)
                .componentDefaults,
        )
    }

    @Test
    fun `resource validation rejects traversal duplicate locale and missing other`() {
        assertNotNull(ThemeResourceEditing.bundledPathError("../secret.txt"))
        assertNotNull(ThemeResourceEditing.bundledPathError("/etc/passwd"))
        assertNull(ThemeResourceEditing.bundledPathError("images/logo.png"))
        assertNotNull(ThemeResourceEditing.remoteUrlError("ftp://example.com/a.png"))
        assertNull(ThemeResourceEditing.remoteUrlError("https://example.com/a.png"))

        val duplicateLocale =
            ResourceDecl(
                ResourceId("hello"),
                "Hello",
                ResourceKind.String,
                listOf(
                    ResourceVariant(setOf(Qualifier.Locale("es")), ResourceSource.Text("Hola")),
                    ResourceVariant(setOf(Qualifier.Locale("ES")), ResourceSource.Text("Hola")),
                ),
            )
        assertNotNull(ThemeResourceEditing.resourceError(duplicateLocale))

        val plural =
            ResourceDecl(
                ResourceId("items"),
                "Items",
                ResourceKind.Plural,
                listOf(
                    ResourceVariant(
                        emptySet(),
                        ResourceSource.Text(""),
                        mapOf(PluralCategory.One to "one item"),
                    ),
                ),
            )
        assertNotNull(ThemeResourceEditing.resourceError(plural))
    }

    @Test
    fun `resource create rename keeps id and undo restores`() {
        val session = session()
        val decl =
            ResourceDecl(
                ResourceId("hello"),
                "Hello",
                ResourceKind.String,
                listOf(ResourceVariant(emptySet(), ResourceSource.Text("Hello"))),
            )
        assertTrue(session.putResource(decl))
        assertTrue(session.putResource(decl.copy(name = "Greeting")))
        assertEquals(
            "Greeting",
            session.document.resources
                .getValue(decl.id)
                .name,
        )
        assertTrue(session.undo())
        assertEquals(
            "Hello",
            session.document.resources
                .getValue(decl.id)
                .name,
        )
        assertTrue(session.removeResource(decl.id))
        assertTrue(session.document.resources.isEmpty())
    }
}
