package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtTokensBindingsTest {
    @Test
    fun tokenResolutionChains() {
        val theme =
            MtTheme(
                "t",
                mapOf(
                    "color.brand" to MtValue.Color(0xFF112233L),
                    "color.primary" to MtValue.TokenRef("color.brand"),
                    "button.background" to MtValue.TokenRef("color.primary"),
                ),
            )
        val resolution = MtTokens.resolve(theme, "button.background")
        assertTrue(resolution is MtTokenResolution.Resolved)
        assertEquals(
            listOf("button.background", "color.primary", "color.brand"),
            (resolution as MtTokenResolution.Resolved).chain,
        )
        assertEquals(MtValue.Color(0xFF112233L), MtTokens.resolveOrNull(theme, "color.primary"))
    }

    @Test
    fun tokenMissingAndCycle() {
        val theme =
            MtTheme(
                "t",
                mapOf(
                    "a" to MtValue.TokenRef("b"),
                    "b" to MtValue.TokenRef("a"),
                    "c" to MtValue.TokenRef("nope"),
                ),
            )
        assertTrue(MtTokens.resolve(theme, "a") is MtTokenResolution.Cycle)
        assertTrue(MtTokens.resolve(theme, "c") is MtTokenResolution.Missing)
        assertNull(MtTokens.resolveOrNull(theme, "a"))
        assertEquals(setOf("a", "b", "c"), MtTokens.brokenTokens(theme).keys)
    }

    @Test
    fun defaultThemesAreComplete() {
        val light = MtTokens.defaultLight()
        assertTrue(MtTokens.missingStandardTokens(light).isEmpty())
        assertTrue(MtTokens.brokenTokens(light).isEmpty())
        val dark = MtTokens.defaultDark()
        assertTrue(dark.dark)
        assertTrue(MtTokens.missingStandardTokens(dark).isEmpty())
        val derived = MtTokens.deriveDark(light)
        assertTrue(derived.dark)
        assertTrue(derived.name.endsWith("-dark"))
    }

    @Test
    fun tokenMergeRenameFilter() {
        val merged =
            MtTokens.merge(
                "merged",
                listOf(
                    MtTheme("a", mapOf("x" to MtValue.Number(1.0))),
                    MtTheme("b", mapOf("x" to MtValue.Number(2.0), "y" to MtValue.Number(3.0))),
                ),
            )
        assertEquals(MtValue.Number(2.0), merged.token("x"))
        assertEquals(MtValue.Number(3.0), merged.token("y"))
        val renamed =
            MtTokens.renameTokens(
                MtTheme(
                    "t",
                    mapOf(
                        "primary" to MtValue.Color(1L),
                        "button" to MtValue.TokenRef("primary"),
                    ),
                ),
                mapOf("primary" to "color.primary"),
            )
        assertNotNull(renamed.token("color.primary"))
        assertEquals(MtValue.TokenRef("color.primary"), renamed.token("button"))
        val filtered = MtTokens.filterByPrefix(MtTokens.defaultLight(), "color.")
        assertTrue(filtered.tokens.keys.all { it.startsWith("color.") })
        assertTrue(filtered.tokens.isNotEmpty())
    }

    @Test
    fun tokenContrastChecks() {
        val light = MtTokens.defaultLight()
        val ratio = MtTokens.tokenContrast(light, "color.onBackground", "color.background")
        assertNotNull(ratio)
        assertTrue(ratio > 4.5)
        assertTrue(MtTokens.lowContrastPairs(light).isEmpty())
        val bad = light.withToken("color.onBackground", light.token("color.background")!!)
        assertTrue(MtTokens.lowContrastPairs(bad).isNotEmpty())
    }

    @Test
    fun resolveNodeTokens() {
        val node =
            MtBuilders.text(
                "t",
                "Hi",
                extraProps = listOf(MtProp("color", MtValue.TokenRef("color.primary"))),
            )
        val resolved = MtTokens.resolveNode(MtTokens.defaultLight(), node)
        assertTrue(resolved.prop("color") is MtValue.Color)
    }

    @Test
    fun bindingPathParsing() {
        assertNotNull(MtBindings.parsePath("user.name"))
        assertNotNull(MtBindings.parsePath("items[0].title"))
        assertNull(MtBindings.parsePath(""))
        assertNull(MtBindings.parsePath("user..name"))
        assertNull(MtBindings.parsePath("items[-1]"))
        assertNull(MtBindings.parsePath("9lives"))
        assertTrue(MtBindings.isValidPath("form.email"))
        assertEquals("form", MtBindings.rootOf("form.email"))
    }

    @Test
    fun bindingResolutionAndAssign() {
        val context =
            mapOf(
                "user" to MtValue.MapValue(mapOf("name" to MtValue.Text("Ana"))),
                "items" to MtValue.ListValue(listOf(MtValue.Text("first"))),
            )
        assertEquals(MtValue.Text("Ana"), MtBindings.resolve("user.name", context))
        assertEquals(MtValue.Text("first"), MtBindings.resolve("items[0]", context))
        assertNull(MtBindings.resolve("user.age", context))
        assertNull(MtBindings.resolve("items[5]", context))
        val assigned = MtBindings.assign(context, "user.age", MtValue.Number(30.0))
        assertEquals(MtValue.Number(30.0), MtBindings.resolve("user.age", assigned))
        val nested = MtBindings.assign(emptyMap(), "a.b[1].c", MtValue.Bool(true))
        assertEquals(MtValue.Bool(true), MtBindings.resolve("a.b[1].c", nested))
    }

    @Test
    fun interpolation() {
        val context =
            mapOf(
                "user" to MtValue.MapValue(mapOf("name" to MtValue.Text("Ana"))),
            )
        val template = "Hello $" + "{user.name}, welcome"
        assertEquals("Hello Ana, welcome", MtBindings.interpolate(template, context))
        assertEquals(listOf("user.name"), MtBindings.placeholders(template))
        assertEquals(
            "Hello , welcome",
            MtBindings.interpolate(template, emptyMap()),
        )
    }

    @Test
    fun actionParsing() {
        val navigate = MtActions.parse("navigate:/login")
        assertNotNull(navigate)
        assertTrue(navigate.isNavigation)
        assertEquals("/login", navigate.argument)
        val emit = MtActions.parse("saveClicked")
        assertEquals("emit", emit?.verb)
        assertNull(MtActions.parse("  "))
        assertTrue(MtActions.isValid("toggle:form.remember"))
        assertTrue(MtActions.isValid("back"))
        assertFalse(MtActions.isValid("explode:now"))
        assertFalse(MtActions.isValid("navigate:"))
        assertTrue(MtActions.navigationTargets(MtSamples.login()).contains("/recover"))
        assertTrue(MtActions.mutatedPaths(MtSamples.login()).contains("form.remember"))
    }
}
