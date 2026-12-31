package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtColor
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpFocusThemeDeepTest {
    @Test
    public fun focusTabOrderPositiveFirst() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect.Zero))
        manager.register(DpFocusNode("b", MtRect.Zero, tabIndex = 2))
        manager.register(DpFocusNode("c", MtRect.Zero, tabIndex = 1))
        assertEquals(listOf("c", "b", "a"), manager.tabOrder().map { it.id })
    }

    @Test
    public fun focusMoveNextWraps() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect(0.0, 0.0, 50.0, 50.0)))
        manager.register(DpFocusNode("b", MtRect(60.0, 0.0, 110.0, 50.0)))
        manager.register(DpFocusNode("c", MtRect(0.0, 60.0, 50.0, 110.0)))
        manager.register(DpFocusNode("d", MtRect(60.0, 60.0, 110.0, 110.0)))
        manager.focus("d")
        assertEquals("a", manager.moveNext())
    }

    @Test
    public fun focusDirectionalRight() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect(0.0, 0.0, 50.0, 50.0)))
        manager.register(DpFocusNode("b", MtRect(60.0, 0.0, 110.0, 50.0)))
        manager.register(DpFocusNode("c", MtRect(0.0, 60.0, 50.0, 110.0)))
        manager.register(DpFocusNode("d", MtRect(60.0, 60.0, 110.0, 110.0)))
        manager.focus("a")
        assertEquals("b", manager.moveDirection(DpFocusDirection.Right))
    }

    @Test
    public fun focusDirectionalDown() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect(0.0, 0.0, 50.0, 50.0)))
        manager.register(DpFocusNode("b", MtRect(60.0, 0.0, 110.0, 50.0)))
        manager.register(DpFocusNode("c", MtRect(0.0, 60.0, 50.0, 110.0)))
        manager.register(DpFocusNode("d", MtRect(60.0, 60.0, 110.0, 110.0)))
        manager.focus("a")
        assertEquals("c", manager.moveDirection(DpFocusDirection.Down))
    }

    @Test
    public fun focusDirectionalPrefersOverlap() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect(0.0, 0.0, 50.0, 50.0)))
        manager.register(DpFocusNode("aligned", MtRect(200.0, 0.0, 250.0, 50.0)))
        manager.register(DpFocusNode("nearDiagonal", MtRect(60.0, 200.0, 110.0, 250.0)))
        manager.focus("a")
        assertEquals("aligned", manager.moveDirection(DpFocusDirection.Right))
    }

    @Test
    public fun focusTrapContainsTab() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect(0.0, 0.0, 50.0, 50.0)))
        manager.register(DpFocusNode("b", MtRect(60.0, 0.0, 110.0, 50.0)))
        manager.register(DpFocusNode("c", MtRect(0.0, 60.0, 50.0, 110.0)))
        manager.register(DpFocusNode("d", MtRect(60.0, 60.0, 110.0, 110.0)))
        manager.focus("a")
        manager.pushTrap(listOf("c", "d"))
        assertEquals("c", manager.focusedId)
        assertEquals("d", manager.moveNext())
        assertEquals("c", manager.moveNext())
        manager.popTrap()
        assertEquals(0, manager.trapDepth)
    }

    @Test
    public fun focusRovingGroup() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("t1", MtRect.Zero, group = "tabs"))
        manager.register(DpFocusNode("t2", MtRect.Zero, group = "tabs"))
        manager.register(DpFocusNode("t3", MtRect.Zero, group = "tabs"))
        assertEquals("t1", manager.rovingTabbable("tabs"))
        assertEquals("t2", manager.rovingMove("tabs", 1))
        assertEquals("t2", manager.rovingTabbable("tabs"))
    }

    @Test
    public fun focusDisabledSkipped() {
        val manager = DpFocusManager()
        manager.register(DpFocusNode("a", MtRect.Zero))
        manager.register(DpFocusNode("b", MtRect.Zero, enabled = false))
        assertEquals(listOf("a"), manager.tabOrder().map { it.id })
        assertFalse(manager.focus("b"))
    }

    @Test
    public fun shortcutNormalizeAndBind() {
        val registry = DpShortcutRegistry()
        assertEquals("ctrl+shift+k", registry.normalize("Shift+Ctrl+K"))
        assertNull(registry.bind("ctrl+k", "search"))
        assertEquals("search", registry.bind("ctrl+k", "other"))
        assertEquals("other", registry.actionFor("CTRL+K"))
    }

    @Test
    public fun semanticsMergeDescendants() {
        val node =
            DpSemanticsNode(
                "item",
                DpSemanticsRole.ListItem,
                label = "Title",
                mergeDescendants = true,
                children =
                    listOf(
                        DpSemanticsNode("sub", DpSemanticsRole.Text, label = "Subtitle"),
                        DpSemanticsNode(
                            "btn",
                            DpSemanticsRole.Button,
                            label = "Open",
                            actions = listOf(DpSemanticsAction.Click),
                        ),
                    ),
            )
        val built = DpSemanticsBuilder.build(node)!!
        assertEquals("Title, Subtitle, Open", built.label)
        assertTrue(built.children.isEmpty())
        assertTrue(DpSemanticsAction.Click in built.actions)
    }

    @Test
    public fun semanticsPruneUnimportant() {
        val node =
            DpSemanticsNode(
                "root",
                DpSemanticsRole.Group,
                children =
                    listOf(
                        DpSemanticsNode(
                            "deco",
                            DpSemanticsRole.Image,
                            importantForAccessibility = false,
                        ),
                        DpSemanticsNode(
                            "btn",
                            DpSemanticsRole.Button,
                            label = "Go",
                        ),
                    ),
            )
        val built = DpSemanticsBuilder.build(node)!!
        assertEquals("btn", built.id)
    }

    @Test
    public fun semanticsSpokenDescription() {
        val node =
            DpSemanticsNode(
                "cb",
                DpSemanticsRole.Checkbox,
                label = "Agree",
                state = DpSemanticsState(checked = true),
            )
        assertEquals("Agree, checkbox, checked", node.spokenDescription())
    }

    @Test
    public fun semanticsTraversalIndexFirst() {
        val root =
            DpSemanticsNode(
                "root",
                DpSemanticsRole.Group,
                children =
                    listOf(
                        DpSemanticsNode(
                            "a",
                            DpSemanticsRole.Button,
                            label = "A",
                        ),
                        DpSemanticsNode(
                            "b",
                            DpSemanticsRole.Button,
                            label = "B",
                            traversalIndex = 1,
                        ),
                    ),
            )
        val order = DpSemanticsBuilder.traversalOrder(root)
        assertEquals("b", order.first().id)
    }

    @Test
    public fun semanticsCheckerMissingLabel() {
        val root =
            DpSemanticsNode(
                "root",
                DpSemanticsRole.Group,
                children =
                    listOf(
                        DpSemanticsNode(
                            "btn",
                            DpSemanticsRole.Button,
                            rect = MtRect(0.0, 0.0, 20.0, 20.0),
                        ),
                    ),
            )
        val problems = DpSemanticsChecker.check(root)
        assertTrue(problems.any { it.code == "missing-label" })
        assertTrue(problems.any { it.code == "small-target" })
        assertTrue(DpSemanticsChecker.score(root) < 100)
    }

    @Test
    public fun semanticsCheckerHeadingSkip() {
        val root =
            DpSemanticsNode(
                "root",
                DpSemanticsRole.Group,
                children =
                    listOf(
                        DpSemanticsNode(
                            "h1",
                            DpSemanticsRole.Heading,
                            label = "A",
                            state = DpSemanticsState(headingLevel = 1),
                        ),
                        DpSemanticsNode(
                            "h3",
                            DpSemanticsRole.Heading,
                            label = "B",
                            state = DpSemanticsState(headingLevel = 3),
                        ),
                    ),
            )
        assertTrue(DpSemanticsChecker.check(root).any { it.code == "heading-skip" })
    }

    @Test
    public fun announcerAssertivePreempts() {
        val announcer = DpAnnouncer()
        announcer.announce("polite one", DpLiveRegion.Polite, 0L)
        announcer.announce("urgent", DpLiveRegion.Assertive, 10L)
        assertEquals("urgent", announcer.next())
        assertNull(announcer.next())
    }

    @Test
    public fun announcerDedupes() {
        val announcer = DpAnnouncer(dedupeWindowMs = 1000L)
        assertTrue(announcer.announce("saved", DpLiveRegion.Polite, 0L))
        assertFalse(announcer.announce("saved", DpLiveRegion.Polite, 100L))
        assertTrue(announcer.announce("saved", DpLiveRegion.Polite, 2000L))
    }

    @Test
    public fun themeAliasResolution() {
        val scope =
            DpThemeScope(
                "root",
                tokens =
                    mapOf(
                        "color.brand" to
                            DpToken.ColorValue(
                                MtColor(
                                    255,
                                    255,
                                    0,
                                    0,
                                ),
                            ),
                        "color.primary" to DpToken.Alias("color.brand"),
                    ),
            )
        val resolved = scope.resolve("color.primary", DpThemeVariant()) as DpToken.ColorValue
        assertEquals(255, resolved.color.red)
    }

    @Test
    public fun themeInheritanceOverride() {
        val root = DpThemeScope("root", tokens = mapOf("space.md" to DpToken.DimensionValue(12.0)))
        val child = root.child("card", tokens = mapOf("space.md" to DpToken.DimensionValue(20.0)))
        assertEquals(20.0, child.dimension("space.md", DpThemeVariant(), 0.0))
        assertEquals(12.0, root.dimension("space.md", DpThemeVariant(), 0.0))
    }

    @Test
    public fun themeDarkOverride() {
        val scope =
            DpThemeScope(
                "root",
                tokens =
                    mapOf(
                        "color.bg" to
                            DpToken.ColorValue(
                                MtColor(
                                    255,
                                    255,
                                    255,
                                    255,
                                ),
                            ),
                    ),
                darkOverrides = mapOf("color.bg" to DpToken.ColorValue(MtColor(255, 0, 0, 0))),
            )
        assertEquals(255, scope.color("color.bg", DpThemeVariant(dark = false), MtColor(255, 1, 2, 3)).red)
        assertEquals(0, scope.color("color.bg", DpThemeVariant(dark = true), MtColor(255, 1, 2, 3)).red)
    }

    @Test
    public fun themeAliasCycleDetected() {
        val scope = DpThemeScope("root", tokens = mapOf("a" to DpToken.Alias("b"), "b" to DpToken.Alias("a")))
        assertNull(scope.resolve("a", DpThemeVariant()))
        assertTrue(scope.validate(DpThemeVariant()).isNotEmpty())
    }

    @Test
    public fun themeDerivedColor() {
        val scope =
            DpThemeScope(
                "root",
                tokens =
                    mapOf(
                        "color.base" to
                            DpToken.ColorValue(
                                MtColor(
                                    255,
                                    128,
                                    128,
                                    128,
                                ),
                            ),
                        "color.light" to DpToken.DerivedColor("color.base", lighten = 0.2),
                    ),
            )
        val light = scope.color("color.light", DpThemeVariant(), MtColor(255, 0, 0, 0))
        assertTrue(light.red > 128)
    }

    @Test
    public fun themeScaledDimension() {
        val scope =
            DpThemeScope(
                "root",
                tokens =
                    mapOf(
                        "space.base" to DpToken.DimensionValue(4.0),
                        "space.lg" to DpToken.ScaledDimension("space.base", 4.0),
                    ),
            )
        assertEquals(16.0, scope.dimension("space.lg", DpThemeVariant(), 0.0))
    }

    @Test
    public fun themeDensityScaling() {
        val scope = DpTokenDefaults.rootScope()
        assertEquals(32.0, scope.dimension("space.lg", DpThemeVariant(density = 2.0), 0.0))
    }

    @Test
    public fun themeReducedMotionDuration() {
        val scope = DpTokenDefaults.rootScope()
        assertEquals(0L, scope.duration("duration.normal", DpThemeVariant(reducedMotion = true), 999L))
        assertEquals(220L, scope.duration("duration.normal", DpThemeVariant(), 999L))
    }

    @Test
    public fun themeDefaultsPresent() {
        val scope = DpTokenDefaults.rootScope()
        assertTrue(scope.tokenNames().contains("radius.md"))
        assertTrue(scope.tokenNames().contains("type.body.size"))
    }

    @Test
    public fun colorHslRoundTrip() {
        val original = MtColor(255, 200, 80, 40)
        val roundTripped = DpColorScience.fromHsl(DpColorScience.toHsl(original))
        assertTrue(kotlin.math.abs(roundTripped.red - 200) <= 1)
        assertTrue(kotlin.math.abs(roundTripped.green - 80) <= 1)
    }

    @Test
    public fun colorContrastBlackWhite() {
        val black = MtColor(255, 0, 0, 0)
        val white = MtColor(255, 255, 255, 255)
        assertEquals(21.0, DpColorScience.contrastRatio(black, white), 0.1)
        assertTrue(DpColorScience.meetsAaa(black, white))
    }

    @Test
    public fun colorBestOnColor() {
        assertEquals(MtColor(255, 255, 255, 255), DpColorScience.bestOnColor(MtColor(255, 10, 10, 10)))
        assertEquals(MtColor(255, 0, 0, 0), DpColorScience.bestOnColor(MtColor(255, 250, 250, 250)))
    }

    @Test
    public fun colorTonalPalette() {
        val palette = DpColorScience.tonalPalette(MtColor(255, 100, 150, 200))
        assertEquals(13, palette.size)
        assertEquals(MtColor(255, 0, 0, 0), palette[0])
        assertEquals(MtColor(255, 255, 255, 255), palette[100])
    }

    @Test
    public fun colorHarmonyTriadic() {
        val colors = DpColorScience.harmony(MtColor(255, 255, 0, 0), DpHarmony.Triadic)
        assertEquals(3, colors.size)
    }

    @Test
    public fun colorCompositeOver() {
        val result = DpColorScience.compositeOver(MtColor(128, 255, 0, 0), MtColor(255, 255, 255, 255))
        assertEquals(255, result.alpha)
        assertTrue(result.green in 120..135)
    }

    @Test
    public fun colorDeltaEIdenticalZero() {
        val color = MtColor(255, 10, 20, 30)
        assertEquals(0.0, DpColorScience.deltaE(color, color), 0.001)
        assertTrue(DpColorScience.deltaE(color, MtColor(255, 250, 250, 250)) > 50.0)
    }

    @Test
    public fun colorDeficiencySimulation() {
        val simulated = DpColorScience.simulateDeficiency(MtColor(255, 255, 0, 0), DpColorVision.Protanopia)
        assertTrue(simulated.red < 255)
        assertTrue(simulated.green > 0)
    }

    @Test
    public fun blendMultiplyScreen() {
        val gray = MtColor(255, 128, 128, 128)
        val multiplied = DpBlending.blend(gray, gray, DpBlendMode.Multiply)
        assertTrue(multiplied.red in 60..68)
        val screened = DpBlending.blend(gray, gray, DpBlendMode.Screen)
        assertTrue(screened.red in 188..196)
    }

    @Test
    public fun gradientSampling() {
        val stops = listOf(0.0 to MtColor(255, 0, 0, 0), 1.0 to MtColor(255, 255, 255, 255))
        val mid = DpBlending.sampleGradient(stops, 0.5)
        assertTrue(mid.red in 170..195)
        assertEquals(5, DpBlending.gradient(stops, 5).size)
    }
}
