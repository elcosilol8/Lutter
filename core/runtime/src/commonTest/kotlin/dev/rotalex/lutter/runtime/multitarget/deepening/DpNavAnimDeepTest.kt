package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpNavAnimDeepTest {
    @Test
    public fun navigatorPushPop() {
        val nav = DpNavigator(startRoute = "home")
        assertEquals("home", nav.current!!.route)
        nav.push("detail", mapOf("id" to "7"))
        assertEquals(2, nav.depth)
        assertEquals("7", nav.current!!.arg("id"))
        assertTrue(nav.pop().success)
        assertEquals("home", nav.current!!.route)
    }

    @Test
    public fun navigatorPopAtRootBlocked() {
        val nav = DpNavigator(startRoute = "home")
        val outcome = nav.pop()
        assertFalse(outcome.success)
        assertEquals(DpNavBlock.AtRoot, outcome.block)
    }

    @Test
    public fun navigatorUnknownRoute() {
        val nav = DpNavigator(knownRoutes = setOf("home"), startRoute = "home")
        val outcome = nav.push("nope")
        assertFalse(outcome.success)
        assertEquals(DpNavBlock.UnknownRoute, outcome.block)
    }

    @Test
    public fun navigatorGuardRedirectAuth() {
        val nav = DpNavigator(startRoute = "home")
        var authed = false
        nav.addGuard("auth", DpGuards.requireAuth(setOf("profile"), "login") { authed })
        val outcome = nav.push("profile")
        assertEquals("login", nav.current!!.route)
        assertEquals(listOf("profile"), outcome.redirectChain)
        authed = true
        nav.push("profile")
        assertEquals("profile", nav.current!!.route)
    }

    @Test
    public fun navigatorGuardBlock() {
        val nav = DpNavigator(startRoute = "edit")
        nav.addGuard("dirty", DpGuards.unsavedChanges("edit") { true })
        val outcome = nav.push("home")
        assertFalse(outcome.success)
        assertEquals("dirty", outcome.blockedBy)
    }

    @Test
    public fun navigatorRedirectLoop() {
        val nav = DpNavigator(startRoute = "home")
        nav.addGuard("loop", DpNavGuard { _, to -> DpGuardDecision.Redirect(if (to.route == "a") "b" else "a") })
        val outcome = nav.push("a")
        assertFalse(outcome.success)
        assertEquals(DpNavBlock.RedirectLoop, outcome.block)
    }

    @Test
    public fun navigatorSingleTop() {
        val nav = DpNavigator(startRoute = "home")
        nav.push("search", mapOf("q" to "a"))
        nav.push("search", mapOf("q" to "b"), DpPushOptions(singleTop = true))
        assertEquals(2, nav.depth)
        assertEquals("b", nav.current!!.arg("q"))
    }

    @Test
    public fun navigatorPopUpTo() {
        val nav = DpNavigator(startRoute = "home")
        nav.push("a")
        nav.push("b")
        nav.push("c")
        nav.popUpTo("a")
        assertEquals(listOf("home", "a"), nav.routeStack())
    }

    @Test
    public fun navigatorResultPassing() {
        val nav = DpNavigator(startRoute = "list")
        nav.push("picker")
        nav.pop(result = MtValue.Text("chosen"))
        assertEquals(MtValue.Text("chosen"), nav.consumeResult())
        assertNull(nav.consumeResult())
    }

    @Test
    public fun navigatorTabsPreserveStacks() {
        val nav = DpNavigator()
        nav.switchTab("home", "homeRoot")
        nav.push("detail")
        nav.switchTab("search", "searchRoot")
        assertEquals("searchRoot", nav.current!!.route)
        nav.switchTab("home", "homeRoot")
        assertEquals("detail", nav.current!!.route)
        assertEquals(2, nav.depth)
    }

    @Test
    public fun navigatorSerializeRestore() {
        val nav = DpNavigator(startRoute = "home")
        nav.push("detail", mapOf("id" to "a b"))
        val serialized = nav.serialize()
        val restored = DpNavigator()
        restored.restore(serialized)
        assertEquals(listOf("home", "detail"), restored.routeStack())
        assertEquals("a b", restored.current!!.arg("id"))
    }

    @Test
    public fun uriEncodeDecode() {
        assertEquals("a%20b%26c", DpUri.encodeComponent("a b&c"))
        assertEquals("a b&c", DpUri.decodeComponent("a%20b%26c"))
    }

    @Test
    public fun uriParseWebLink() {
        val parsed = DpUriParser.parse("https://example.com/user/42?tab=posts#top")
        assertEquals("https", parsed.scheme)
        assertEquals("example.com", parsed.host)
        assertEquals(listOf("user", "42"), parsed.pathSegments)
        assertEquals("posts", parsed.query["tab"])
        assertEquals("top", parsed.fragment)
    }

    @Test
    public fun routePatternTypedArgs() {
        val pattern = DpRoutePattern2("user/{id:int}")
        assertEquals(mapOf("id" to "42"), pattern.match(listOf("user", "42")))
        assertNull(pattern.match(listOf("user", "abc")))
    }

    @Test
    public fun routePatternWildcard() {
        val pattern = DpRoutePattern2("files/{path...}")
        assertEquals(mapOf("path" to "a/b/c"), pattern.match(listOf("files", "a", "b", "c")))
    }

    @Test
    public fun routePatternBuild() {
        val pattern = DpRoutePattern2("user/{id:int}/posts/{slug}")
        assertEquals("/user/7/posts/hello-world", pattern.build(mapOf("id" to "7", "slug" to "hello-world")))
    }

    @Test
    public fun deepLinkRouterSpecificity() {
        val router = DpDeepLinkRouter()
        router.register("generic", "user/{name}")
        router.register("byId", "user/{id:int}")
        assertEquals("byId", router.match("app://x/user/42")!!.route)
        assertEquals("generic", router.match("app://x/user/ana")!!.route)
    }

    @Test
    public fun deepLinkHandleSyntheticParents() {
        val router = DpDeepLinkRouter()
        router.register("detail", "item/{id:int}")
        val nav = DpNavigator(startRoute = "home")
        val match = router.handle("app://item/9", nav, syntheticParents = listOf("list"))
        assertEquals("detail", match!!.route)
        assertEquals(listOf("home", "list", "detail"), nav.routeStack())
    }

    @Test
    public fun transitionSamplerEnter() {
        val frame = DpTransitionSampler.enterFrame(DpNavTransitions.push, 0L)
        assertEquals(1.0, frame.offsetXFraction, 0.001)
        val end = DpTransitionSampler.enterFrame(DpNavTransitions.push, 300L)
        assertEquals(0.0, end.offsetXFraction, 0.001)
    }

    @Test
    public fun transitionReversed() {
        val reversed = DpNavTransitions.push.reversed()
        assertEquals(0.3, reversed.enterFromX, 0.001)
        assertEquals(-1.0, reversed.exitToX, 0.001)
    }

    @Test
    public fun sharedElementInterpolation() {
        val element = DpSharedElement("img", MtRect(0.0, 0.0, 50.0, 50.0), MtRect(100.0, 100.0, 300.0, 300.0))
        val mid = element.rectAt(0.5)
        assertEquals(50.0, mid.left)
        assertEquals(175.0, mid.right)
    }

    @Test
    public fun predictiveBackCommit() {
        val back = DpPredictiveBack()
        back.onDrag(40.0, 400.0)
        assertFalse(back.shouldCommit(0.0))
        back.onDrag(200.0, 400.0)
        assertTrue(back.shouldCommit(0.0))
    }

    @Test
    public fun tweenSampling() {
        val tween =
            DpTween(
                0.0,
                100.0,
                durationMs = 200L,
                curve = DpCurve.QuadIn,
                interpolator = DpInterpolators.double,
            )
        assertEquals(0.0, tween.valueAt(0L))
        assertEquals(25.0, tween.valueAt(100L), 0.001)
        assertEquals(100.0, tween.valueAt(200L))
        assertTrue(tween.isFinished(200L))
    }

    @Test
    public fun tweenRepeatReverse() {
        val tween =
            DpTween(
                0.0,
                10.0,
                durationMs = 100L,
                curve = DpCurve.SineInOut,
                repeatMode = DpRepeatMode.Reverse,
                repeatCount = 2,
                interpolator = DpInterpolators.double,
            )
        assertEquals(10.0, tween.valueAt(100L), 0.001)
        assertEquals(0.0, tween.valueAt(200L), 0.001)
    }

    @Test
    public fun tweenDelay() {
        val tween = DpTween(0.0, 10.0, durationMs = 100L, delayMs = 50L, interpolator = DpInterpolators.double)
        assertEquals(0.0, tween.valueAt(25L))
        assertEquals(10.0, tween.valueAt(150L), 0.001)
    }

    @Test
    public fun interpolatorsTypes() {
        assertEquals(MtOffset(5.0, 10.0), DpInterpolators.offset.interpolate(MtOffset.Zero, MtOffset(10.0, 20.0), 0.5))
        assertEquals(5, DpInterpolators.int.interpolate(0, 10, 0.5))
    }

    @Test
    public fun springSettlesAtTarget() {
        val spring = DpSpring(stiffness = 200.0, dampingRatio = 0.8)
        assertEquals(100.0, spring.positionAt(0.0, 100.0, 0.0, 3.0), 0.1)
        assertTrue(spring.isResting(0.0, 100.0, 0.0, 3.0))
    }

    @Test
    public fun springOvershootUnderdamped() {
        val spring = DpSpring(stiffness = 200.0, dampingRatio = 0.4)
        assertTrue(spring.overshootFraction() > 0.1)
        var peak = 0.0
        for (i in 0..200) {
            peak = maxOf(peak, spring.positionAt(0.0, 100.0, 0.0, i * 0.01))
        }
        assertTrue(peak > 105.0)
    }

    @Test
    public fun springCriticallyDampedNoOvershoot() {
        val spring = DpSpring(stiffness = 200.0, dampingRatio = 1.0)
        assertEquals(0.0, spring.overshootFraction())
        for (i in 0..200) {
            assertTrue(spring.positionAt(0.0, 100.0, 0.0, i * 0.01) <= 100.001)
        }
    }

    @Test
    public fun springAnimatorRetargetKeepsVelocity() {
        val animator = DpSpringAnimator(DpSpringPresets.snappy, 0.0)
        animator.animateTo(100.0, 0L)
        val velocityBefore = animator.velocityAt(100L)
        animator.animateTo(200.0, 100L)
        assertEquals(velocityBefore, animator.velocityAt(100L), 0.001)
    }

    @Test
    public fun springFromDurationBounce() {
        val spring = DpSpring.fromDurationAndBounce(400L, 0.3)
        assertTrue(spring.isUnderdamped)
        assertTrue(spring.stiffness > 0.0)
    }

    @Test
    public fun keyframeTrackSampling() {
        val track =
            DpKeyframeTrack(
                listOf(DpKeyframe(0.0, 0.0), DpKeyframe(0.5, 100.0), DpKeyframe(1.0, 40.0)),
                DpInterpolators.double,
            )
        assertEquals(100.0, track.valueAt(0.5), 0.001)
        assertTrue(track.valueAt(0.75) in 40.0..100.0)
    }

    @Test
    public fun timelineStagger() {
        val timeline = DpChoreography.listEntrance(4, itemDurationMs = 300L, staggerMs = 50L)
        assertEquals(450L, timeline.durationMs)
        assertEquals(2, timeline.activeAt(60L).size)
    }

    @Test
    public fun timelineSeekAndAdvance() {
        val timeline = DpTimeline()
        timeline.append("a", 200L)
        timeline.append("b", 200L)
        assertEquals(400L, timeline.durationMs)
        timeline.play()
        assertFalse(timeline.advance(100L))
        assertEquals(100L, timeline.playheadMs)
        assertTrue(timeline.advance(400L))
    }

    @Test
    public fun timelineEventsBetween() {
        val timeline = DpChoreography.crossfade()
        val events = timeline.eventsBetween(0L, 1000L)
        assertTrue(events.any { it.second == "in:start" })
        assertTrue(events.any { it.second == "out:end" })
    }

    @Test
    public fun timelineLabels() {
        val timeline = DpChoreography.containerTransform(400L)
        assertEquals(200L, timeline.labelTime("midpoint"))
        assertTrue(timeline.seekToLabel("midpoint"))
        assertEquals(200L, timeline.playheadMs)
    }
}
