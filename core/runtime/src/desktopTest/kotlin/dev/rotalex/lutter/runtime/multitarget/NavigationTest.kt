package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

public class NavigationTest {
    @Test
    public fun navigateAndBack() {
        val navigator = MtNavigator(sampleDocument())
        assertEquals("home", navigator.currentScreenIdForTest())
        val result = navigator.navigate("detail/42")
        assertTrue(result.success)
        assertEquals("detail", navigator.current?.screenId)
        assertEquals(MtValue.Number(42.0), navigator.current?.args?.get("id"))
        assertTrue(navigator.canGoBack)
        assertTrue(navigator.back().success)
        assertEquals("home", navigator.current?.screenId)
        assertFalse(navigator.back().success)
    }

    @Test
    public fun unknownRouteFails() {
        val navigator = MtNavigator(sampleDocument())
        assertFalse(navigator.navigate("nowhere").success)
        assertFalse(navigator.canNavigateTo("nowhere"))
        assertTrue(navigator.canNavigateTo("detail/7"))
    }

    @Test
    public fun singleTopAndReplace() {
        val navigator = MtNavigator(sampleDocument())
        navigator.navigate("detail/1")
        navigator.navigate("detail/2", options = MtNavOptions(singleTop = true))
        assertEquals(2, navigator.depth)
        assertEquals(MtValue.Number(2.0), navigator.current?.args?.get("id"))
        navigator.navigate("home", options = MtNavOptions(replace = true))
        assertEquals(2, navigator.depth)
        assertEquals("home", navigator.current?.screenId)
    }

    @Test
    public fun popUpToAndRoot() {
        val navigator = MtNavigator(sampleDocument())
        navigator.navigate("detail/1")
        navigator.navigate("detail/2")
        assertEquals(3, navigator.depth)
        assertEquals(2, navigator.popToRoot())
        assertEquals(1, navigator.depth)
    }

    @Test
    public fun deepLinkParsing() {
        val link = MtDeepLink.parse("myapp://detail/9?tab=info&flag")
        assertEquals("detail/9", link.path)
        assertEquals(MtValue.Text("info"), link.query["tab"])
        val navigator = MtNavigator(sampleDocument())
        assertTrue(navigator.handleDeepLink("myapp://detail/9?tab=info").success)
        assertEquals(MtValue.Text("info"), navigator.current?.args?.get("tab"))
    }

    @Test
    public fun routePatternBuildMatch() {
        val pattern = MtRoutePattern("user/{id}/posts/{slug}")
        val matched = pattern.match("user/7/posts/hello-world")
        assertEquals(MtValue.Number(7.0), matched?.get("id"))
        assertEquals(MtValue.Text("hello-world"), matched?.get("slug"))
        assertEquals(
            "user/7/posts/hello",
            pattern.build(mapOf("id" to num(7.0), "slug" to txt("hello"))),
        )
        assertEquals(null, pattern.match("user/7"))
    }

    @Test
    public fun guardRedirect() {
        val store = MtStateStore(mapOf("loggedIn" to bool(false)))
        val navigator = MtNavigator(sampleDocument(), store)
        navigator.requireState("detail", "loggedIn", "home")
        val blocked = navigator.navigate("detail/1")
        assertTrue(blocked.success)
        assertEquals("home", navigator.current?.screenId)
        store.set("loggedIn", bool(true))
        assertTrue(navigator.navigate("detail/1").success)
        assertEquals("detail", navigator.current?.screenId)
    }

    @Test
    public fun saveRestoreStack() {
        val navigator = MtNavigator(sampleDocument())
        navigator.navigate("detail/5")
        val saved = navigator.saveStack()
        val restored = MtNavigator(sampleDocument())
        assertTrue(restored.restoreStack(saved))
        assertEquals("detail", restored.current?.screenId)
        assertEquals(2, restored.depth)
    }

    @Test
    public fun tabStacksPreserved() {
        val navigator = MtNavigator(sampleDocument())
        navigator.selectTab("home")
        navigator.navigate("detail/3")
        navigator.selectTab("detail/9")
        assertEquals("detail", navigator.current?.screenId)
        navigator.selectTab("home")
        assertEquals("detail", navigator.current?.screenId)
        assertEquals(MtValue.Number(3.0), navigator.current?.args?.get("id"))
    }

    @Test
    public fun uriCodecRoundTrip() {
        val encoded = encodeMtUriComponent("a b/c?d")
        assertEquals("a b/c?d", decodeMtUriComponent(encoded))
        assertFalse(encoded.contains(' '))
    }
}

/**
 * Test helper reading the current screen id.
 */
private fun MtNavigator.currentScreenIdForTest(): String = current?.screenId ?: ""

public class ActionsTest {
    @Test
    public fun parseAction() {
        val action = MtAction.parse("navigate:detail/42")
        assertEquals("navigate", action.verb)
        assertEquals("detail/42", action.arg(0))
        val chain = MtAction.parseChain("set:a:1; toast:done")
        assertEquals(2, chain.size)
    }

    @Test
    public fun stateVerbs() {
        val store = MtStateStore()
        val executor = MtActionExecutor()
        val context = MtActionContext(store)
        executor.execute("set:name:Ana", context)
        executor.execute("increment:count:5", context)
        executor.execute("toggle:flag", context)
        executor.execute("append:items:first", context)
        assertEquals(MtValue.Text("Ana"), store.get("name"))
        assertEquals(MtValue.Number(5.0), store.get("count"))
        assertEquals(MtValue.Bool(true), store.get("flag"))
        assertEquals(MtValue.Text("first"), store.get("items[0]"))
    }

    @Test
    public fun expressionArgument() {
        val store = MtStateStore(mapOf("price" to num(10.0)))
        val context = MtActionContext(store)
        MtActionExecutor().execute("set:total:=price * 2", context)
        assertEquals(MtValue.Number(20.0), store.get("total"))
    }

    @Test
    public fun navigationVerb() {
        val navigator = MtNavigator(sampleDocument())
        val context = MtActionContext(MtStateStore(), navigator)
        assertTrue(MtActionExecutor().execute("navigate:detail/8", context))
        assertEquals("detail", navigator.current?.screenId)
        assertTrue(MtActionExecutor().execute("back", context))
        assertEquals("home", navigator.current?.screenId)
    }

    @Test
    public fun effectsCollected() {
        val effects = mutableListOf<MtEffect>()
        val context = MtActionContext(MtStateStore(), effects = effects)
        MtActionExecutor().execute("toast:Saved; haptic:medium", context)
        assertEquals(2, effects.size)
        assertTrue(effects[0] is MtEffect.Toast)
    }

    @Test
    public fun unknownVerbBecomesCustomEffect() {
        val effects = mutableListOf<MtEffect>()
        val context = MtActionContext(MtStateStore(), effects = effects)
        assertFalse(MtActionExecutor().execute("frobnicate:x", context))
        assertTrue(effects.single() is MtEffect.Custom)
    }

    @Test
    public fun customHandler() {
        val executor = MtActionExecutor()
        var seen = ""
        executor.register("greet") { action, _ ->
            seen = action.arg(0)
            true
        }
        assertTrue(executor.execute("greet:Ana", MtActionContext(MtStateStore())))
        assertEquals("Ana", seen)
        assertTrue(executor.isKnown("greet"))
        assertTrue(executor.isKnown("navigate"))
    }

    @Test
    public fun clearByType() {
        val store =
            MtStateStore(
                mapOf("name" to txt("Ana"), "count" to num(3.0)),
            )
        val context = MtActionContext(store)
        MtActionExecutor().execute("clear:name; clear:count", context)
        assertEquals(MtValue.Text(""), store.get("name"))
        assertEquals(MtValue.Number(0.0), store.get("count"))
    }
}

public class EventsTest {
    @Test
    public fun tapRecognition() {
        val recognizer = MtGestureRecognizer()
        recognizer.onPointer(MtPointerEvent(MtPointerPhase.Down, MtOffset(10.0, 10.0), timeMs = 0))
        val events =
            recognizer.onPointer(
                MtPointerEvent(MtPointerPhase.Up, MtOffset(12.0, 11.0), timeMs = 120),
            )
        assertEquals(1, events.size)
        assertTrue(events[0] is MtTapEvent)
    }

    @Test
    public fun doubleTap() {
        val recognizer = MtGestureRecognizer()

        fun tapAt(time: Long): List<MtEvent> {
            recognizer.onPointer(MtPointerEvent(MtPointerPhase.Down, MtOffset(10.0, 10.0), timeMs = time))
            return recognizer.onPointer(
                MtPointerEvent(MtPointerPhase.Up, MtOffset(10.0, 10.0), timeMs = time + 80),
            )
        }
        tapAt(0)
        val second = tapAt(200)
        assertEquals(2, (second[0] as MtTapEvent).count)
    }

    @Test
    public fun dragAndSwipe() {
        val recognizer = MtGestureRecognizer()
        recognizer.onPointer(MtPointerEvent(MtPointerPhase.Down, MtOffset(0.0, 100.0), timeMs = 0))
        val drag =
            recognizer.onPointer(
                MtPointerEvent(MtPointerPhase.Move, MtOffset(0.0, 40.0), timeMs = 50),
            )
        assertTrue(drag.any { it is MtDragEvent })
        val up =
            recognizer.onPointer(
                MtPointerEvent(MtPointerPhase.Up, MtOffset(0.0, 0.0), timeMs = 100),
            )
        val swipe = up.filterIsInstance<MtSwipeEvent>().single()
        assertEquals(MtSwipeDirection.Up, swipe.direction)
    }

    @Test
    public fun longPressCheck() {
        val recognizer = MtGestureRecognizer()
        recognizer.onPointer(MtPointerEvent(MtPointerPhase.Down, MtOffset(5.0, 5.0), timeMs = 0))
        assertEquals(null, recognizer.checkLongPress(200))
        assertTrue(recognizer.checkLongPress(600) != null)
        assertEquals(null, recognizer.checkLongPress(700))
    }

    @Test
    public fun pinchScale() {
        val recognizer = MtGestureRecognizer()
        recognizer.onPointer(
            MtPointerEvent(MtPointerPhase.Down, MtOffset(0.0, 0.0), pointerId = 0, timeMs = 0),
        )
        recognizer.onPointer(
            MtPointerEvent(MtPointerPhase.Down, MtOffset(100.0, 0.0), pointerId = 1, timeMs = 10),
        )
        val events =
            recognizer.onPointer(
                MtPointerEvent(MtPointerPhase.Move, MtOffset(200.0, 0.0), pointerId = 1, timeMs = 50),
            )
        val pinch = events.filterIsInstance<MtPinchEvent>().single()
        assertNear(2.0, pinch.scale, 0.01)
    }
}

public class ThemingTest {
    @Test
    public fun colorParseAndHex() {
        assertEquals("#FF0000", MtColor.parse("#FF0000")?.toHex())
        assertEquals("#FF0000", MtColor.parse("red")?.toHex())
        assertEquals("#FF0000", MtColor.parse("#F00")?.toHex())
        assertEquals("#FF0000", MtColor.parse("rgb(255, 0, 0)")?.toHex())
        assertEquals(null, MtColor.parse("not-a-color"))
    }

    @Test
    public fun contrastBlackWhite() {
        assertNear(21.0, MtColor.Black.contrastRatio(MtColor.White), 0.1)
        assertNear(1.0, MtColor.White.contrastRatio(MtColor.White), 0.01)
        assertTrue(MtColor.Black.isDark)
        assertFalse(MtColor.White.isDark)
        assertEquals(MtColor.White, MtColor.Black.contentColor())
    }

    @Test
    public fun blendLightenDarken() {
        val gray = MtColor.Black.blend(MtColor.White, 0.5)
        assertEquals(128, gray.red)
        assertTrue(MtColor.Black.lighten(0.5).red > 0)
        assertTrue(MtColor.White.darken(0.5).red < 255)
    }

    @Test
    public fun hslRoundTrip() {
        val color = MtColor.fromHsl(120.0, 1.0, 0.5)
        assertEquals("#00FF00", color.toHex())
        assertNear(120.0, color.hue(), 1.0)
        val rotated = color.rotateHue(120.0)
        assertEquals("#0000FF", rotated.toHex())
    }

    @Test
    public fun tokenResolutionChain() {
        val theme =
            MtTheme(
                "custom",
                mapOf(
                    "color.brand" to MtValue.Color(0xFF112233L),
                    "color.primary" to MtValue.TokenRef("color.brand"),
                ),
            )
        val resolver = MtThemeResolver(theme)
        assertEquals("#112233", resolver.tokenColor("color.primary", MtColor.Black).toHex())
        assertEquals(
            "#FEF7FF",
            resolver.tokenColor("color.background", MtColor.Black).toHex(),
        )
    }

    @Test
    public fun tokenCycleDiagnostic() {
        val theme =
            MtTheme(
                "cycle",
                mapOf(
                    "a" to MtValue.TokenRef("b"),
                    "b" to MtValue.TokenRef("a"),
                ),
            )
        val resolver = MtThemeResolver(theme)
        assertEquals(null, resolver.resolveToken("a"))
        assertTrue(resolver.diagnostics.any { it.contains("cycle") })
    }

    @Test
    public fun seedThemeContrast() {
        val theme = MtThemeFactory.fromSeed("seed", MtColor.parse("#2E7D32")!!, dark = false)
        val resolver = MtThemeResolver(theme)
        assertTrue(resolver.contrastProblems().isEmpty(), resolver.contrastProblems().toString())
        val dark = MtThemeFactory.flipped(theme)
        assertTrue(dark.dark)
    }

    @Test
    public fun namedColorsExist() {
        assertTrue(MtNamedColors.names().size > 100)
        assertEquals("#663399", MtNamedColors.byName("rebeccapurple")?.toHex())
    }

    @Test
    public fun defaultTokensComplete() {
        val resolver = MtThemeResolver.light()
        assertTrue(resolver.tokenNames().contains("color.primary"))
        assertTrue(resolver.tokenNames().contains("space.md"))
        assertEquals(16.0, resolver.tokenNumber("space.md", 0.0))
        assertTrue(resolver.contrastProblems().isEmpty())
    }
}

public class AccessibilityTest {
    @Test
    public fun rolesAndLabels() {
        val runtime = MtRuntime(sampleDocument())
        val frame = runtime.frame()
        val nodes = frame.accessibility.flatten()
        assertTrue(nodes.any { it.role == MtA11yRole.Button && it.label == "Increment" })
        assertTrue(nodes.any { it.role == MtA11yRole.Switch && it.label == "Notifications" })
        assertTrue(nodes.any { it.label.contains("Hello") })
    }

    @Test
    public fun focusOrderAndTraversal() {
        val runtime = MtRuntime(sampleDocument())
        val order = runtime.frame().accessibility.focusOrder()
        assertTrue(order.isNotEmpty())
        val traversal = MtA11yFocusTraversal(runtime.frame().accessibility)
        val first = traversal.next()
        val second = traversal.next()
        assertTrue(first != null && second != null && first.id != second.id)
    }

    @Test
    public fun checkerFindsProblems() {
        val root =
            resolved(
                "root",
                "Column",
                children =
                    listOf(
                        resolved("img", "Image", mapOf("src" to txt("a.png"))),
                        resolved("btn", "Button", mapOf("width" to num(20.0), "height" to num(20.0))),
                    ),
            )
        val placed = MtLayoutEngine().layoutIn(root, MtSize(200.0, 200.0)).root
        val problems = MtA11yChecker.check(placed)
        assertTrue(problems.any { it.code == "unlabeled-image" })
        assertTrue(problems.any { it.code == "small-touch-target" })
        assertTrue(problems.any { it.code == "missing-label" })
    }

    @Test
    public fun spokenDescription() {
        val node =
            MtA11yNode(
                id =
                    dev.rotalex.lutter.model.multitarget
                        .MtId("x"),
                role = MtA11yRole.Switch,
                label = "Wi-Fi",
                state = MtA11yState(checked = true),
            )
        val spoken = node.spokenDescription()
        assertTrue(spoken.contains("Wi-Fi"))
        assertTrue(spoken.contains("checked"))
    }

    @Test
    public fun announcerQueue() {
        val announcer = MtAnnouncer()
        announcer.announce("first")
        announcer.announce("urgent", assertive = true)
        assertEquals("urgent", announcer.next())
        assertEquals(listOf("first"), announcer.drain())
        assertEquals(0, announcer.pending)
    }
}
