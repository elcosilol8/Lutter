package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

public class DpStateDeepTest {
    @Test
    public fun cellWriteNotifies() {
        val scope = DpReactiveScope("t")
        val cell = DpCell(1, scope = scope)
        var seen = 0
        cell.subscribe { _, new -> seen = new }
        cell.value = 2
        assertEquals(2, seen)
        assertEquals(1L, cell.version)
    }

    @Test
    public fun cellStructuralEqualitySkips() {
        val cell = DpCell(1, scope = DpReactiveScope("t"))
        var calls = 0
        cell.subscribe { _, _ -> calls += 1 }
        cell.value = 1
        assertEquals(0, calls)
    }

    @Test
    public fun cellNeverEqualPolicy() {
        val cell = DpCell(1, policy = DpEqualityPolicy.NeverEqual, scope = DpReactiveScope("t"))
        var calls = 0
        cell.subscribe { _, _ -> calls += 1 }
        cell.value = 1
        assertEquals(1, calls)
    }

    @Test
    public fun computedLazyAndCached() {
        val scope = DpReactiveScope("t")
        val a = DpCell(2, scope = scope)
        val doubled = DpComputed(scope = scope) { a.value * 2 }
        assertEquals(0, doubled.evaluationCount)
        assertEquals(4, doubled.value)
        assertEquals(4, doubled.value)
        assertEquals(1, doubled.evaluationCount)
        a.value = 3
        assertEquals(6, doubled.value)
        assertEquals(2, doubled.evaluationCount)
    }

    @Test
    public fun computedDynamicDependencies() {
        val scope = DpReactiveScope("t")
        val flag = DpCell(true, scope = scope)
        val a = DpCell(1, scope = scope)
        val b = DpCell(10, scope = scope)
        val picked = DpComputed(scope = scope) { if (flag.value) a.value else b.value }
        assertEquals(1, picked.value)
        b.value = 20
        assertEquals(1, picked.evaluationCount)
        flag.value = false
        assertEquals(20, picked.value)
    }

    @Test
    public fun effectRunsAndReruns() {
        val scope = DpReactiveScope("t")
        val a = DpCell(1, scope = scope)
        val seen = mutableListOf<Int>()
        val effect = DpEffect(scope = scope) { seen += a.value }
        a.value = 2
        a.value = 3
        assertEquals(listOf(1, 2, 3), seen)
        effect.dispose()
        a.value = 4
        assertEquals(3, seen.size)
    }

    @Test
    public fun effectCleanupOrder() {
        val scope = DpReactiveScope("t")
        val a = DpCell(0, scope = scope)
        val events = mutableListOf<String>()
        DpEffect(scope = scope) {
            val v = a.value
            events += "run" + v
            onCleanup { events += "cleanup" + v }
        }
        a.value = 1
        assertEquals(listOf("run0", "cleanup0", "run1"), events)
    }

    @Test
    public fun batchCoalescesEffects() {
        val scope = DpReactiveScope("t")
        val a = DpCell(0, scope = scope)
        val b = DpCell(0, scope = scope)
        var runs = 0
        var sum = 0
        DpEffect(scope = scope) {
            runs += 1
            sum = a.value + b.value
        }
        scope.batch {
            a.value = 1
            b.value = 2
        }
        assertEquals(2, runs)
        assertEquals(3, sum)
    }

    @Test
    public fun glitchFreeDiamond() {
        val scope = DpReactiveScope("t")
        val a = DpCell(1, scope = scope)
        val plusOne = DpComputed(scope = scope) { a.value + 1 }
        val timesTen = DpComputed(scope = scope) { a.value * 10 }
        val pairs = mutableListOf<Pair<Int, Int>>()
        DpEffect(scope = scope) { pairs += plusOne.value to timesTen.value }
        a.value = 2
        assertEquals(listOf(2 to 10, 3 to 20), pairs)
    }

    @Test
    public fun computedChain() {
        val scope = DpReactiveScope("t")
        val a = DpCell(1, scope = scope)
        val b = DpComputed(scope = scope) { a.value + 1 }
        val c = DpComputed(scope = scope) { b.value * 10 }
        assertEquals(20, c.value)
        a.value = 5
        assertEquals(60, c.value)
    }

    @Test
    public fun effectPriorityOrder() {
        val scope = DpReactiveScope("t")
        val a = DpCell(0, scope = scope)
        val order = mutableListOf<String>()
        DpEffect(scope = scope, priority = 5) {
            a.value
            order += "low"
        }
        DpEffect(scope = scope, priority = 1) {
            a.value
            order += "high"
        }
        order.clear()
        a.value = 1
        assertEquals(listOf("high", "low"), order)
    }

    @Test
    public fun derivedCombine() {
        val scope = DpReactiveScope("t")
        val a = DpCell(2.0, scope = scope)
        val b = DpCell(3.0, scope = scope)
        val sum = DpDerived.sum(listOf(a, b))
        assertEquals(5.0, sum.value)
        a.value = 10.0
        assertEquals(13.0, sum.value)
    }

    @Test
    public fun untrackedRead() {
        val scope = DpReactiveScope("t")
        val a = DpCell(1, scope = scope)
        var runs = 0
        DpEffect(scope = scope) {
            runs += 1
            scope.untracked { a.value }
        }
        a.value = 2
        assertEquals(1, runs)
    }

    @Test
    public fun bindingTwoWayText() {
        val scope = DpReactiveScope("t")
        val model = DpCell(42, scope = scope)
        val view = DpCell("", scope = scope)
        val binding = DpBinding(model, view, DpConverters.intToText)
        binding.attach()
        assertEquals("42", view.value)
        view.value = "7"
        assertEquals(7, model.value)
        model.value = 9
        assertEquals("9", view.value)
    }

    @Test
    public fun bindingConversionErrorKeepsSource() {
        val scope = DpReactiveScope("t")
        val model = DpCell(42, scope = scope)
        val view = DpCell("", scope = scope)
        val binding = DpBinding(model, view, DpConverters.intToText)
        binding.attach()
        view.value = "abc"
        assertEquals(42, model.value)
        assertTrue(binding.error != null)
    }

    @Test
    public fun bindingValidationBlocks() {
        val scope = DpReactiveScope("t")
        val model = DpCell("hi", scope = scope)
        val view = DpCell("", scope = scope)
        val binding =
            DpBinding(
                model,
                view,
                DpLambdaConverter(
                    { DpConversion.Ok(it) },
                    { DpConversion.Ok(it) },
                ),
                validators = listOf(DpValidators.minLength3),
            )
        binding.attach()
        view.value = "x"
        assertEquals("hi", model.value)
        assertTrue(binding.error != null)
    }

    @Test
    public fun bindingCommitTrigger() {
        val scope = DpReactiveScope("t")
        val model = DpCell(1, scope = scope)
        val view = DpCell("", scope = scope)
        val binding = DpBinding(model, view, DpConverters.intToText, trigger = DpUpdateTrigger.OnCommit)
        binding.attach()
        view.value = "5"
        assertEquals(1, model.value)
        assertTrue(binding.hasPendingEdit)
        binding.commit()
        assertEquals(5, model.value)
    }

    @Test
    public fun bindingOneWayIgnoresTarget() {
        val scope = DpReactiveScope("t")
        val model = DpCell(1, scope = scope)
        val view = DpCell("", scope = scope)
        val binding = DpBinding(model, view, DpConverters.intToText, mode = DpBindingMode.OneWay)
        binding.attach()
        view.value = "5"
        assertEquals(1, model.value)
    }

    @Test
    public fun chainedConverter() {
        val converter = DpChainedConverter(DpConverters.celsiusToFahrenheit, DpConverters.doubleToText)
        assertEquals("212", converter.forward(100.0).valueOrNull())
        assertEquals(100.0, converter.backward("212").valueOrNull()!!, 0.001)
    }

    @Test
    public fun converterPercent() {
        assertEquals("25%", DpConverters.percentToText.forward(0.25).valueOrNull())
        assertEquals(0.5, DpConverters.percentToText.backward("50%").valueOrNull())
    }

    @Test
    public fun converterDuration() {
        assertEquals("1:05", DpConverters.durationText.forward(65000L).valueOrNull())
        assertEquals(65000L, DpConverters.durationText.backward("1:05").valueOrNull())
    }

    @Test
    public fun converterFileSize() {
        assertEquals("1 KB", DpConverters.fileSizeText.forward(1024L).valueOrNull())
        assertEquals(1536L, DpConverters.fileSizeText.backward("1.5 KB").valueOrNull())
    }

    @Test
    public fun converterHexColor() {
        val color = DpConverters.hexColorText.backward("#FF0000").valueOrNull()!!
        assertEquals(255, color.red)
        assertEquals("#FFFF0000", DpConverters.hexColorText.forward(color).valueOrNull())
    }

    @Test
    public fun converterCommaList() {
        assertEquals("a, b", DpConverters.commaList.forward(listOf("a", "b")).valueOrNull())
        assertEquals(listOf("a", "b"), DpConverters.commaList.backward("a, b").valueOrNull())
    }

    @Test
    public fun validatorsBasic() {
        assertTrue(DpValidators.emailLike.validate("nope") != null)
        assertNull(DpValidators.emailLike.validate("a@b.co"))
        assertTrue(DpValidators.inRange(0.0, 10.0).validate(11.0) != null)
    }

    @Test
    public fun pathStoreReadWrite() {
        val store = DpPathStore()
        store.write("user.name", MtValue.Text("Ana"))
        store.write("user.age", MtValue.Number(30.0))
        assertEquals(MtValue.Text("Ana"), store.read("user.name"))
        assertTrue(store.exists("user.age"))
        assertFalse(store.exists("user.missing"))
    }

    @Test
    public fun pathStoreListIndex() {
        val store = DpPathStore()
        store.write("items[0]", MtValue.Text("a"))
        store.write("items[2]", MtValue.Text("c"))
        assertEquals(MtValue.Text("c"), store.read("items[2]"))
        assertEquals(MtValue.Null, store.read("items[1]"))
    }

    @Test
    public fun pathStoreSubscribePrefix() {
        val store = DpPathStore()
        val seen = mutableListOf<String>()
        store.subscribe("user") { path, _, _ -> seen += path }
        store.write("user.name", MtValue.Text("Ana"))
        store.write("settings.theme", MtValue.Text("dark"))
        assertEquals(listOf("user.name"), seen)
    }

    @Test
    public fun pathStoreCellTwoWay() {
        val store = DpPathStore()
        store.write("count", MtValue.Number(1.0))
        val cell = store.cellAt("count", DpReactiveScope("t"))
        assertEquals(MtValue.Number(1.0), cell.value)
        cell.value = MtValue.Number(5.0)
        assertEquals(MtValue.Number(5.0), store.read("count"))
        store.write("count", MtValue.Number(9.0))
        assertEquals(MtValue.Number(9.0), cell.value)
    }

    @Test
    public fun pathStoreRemoveAndLeaves() {
        val store = DpPathStore()
        store.write("a.b", MtValue.Number(1.0))
        store.write("a.c", MtValue.Number(2.0))
        assertEquals(listOf("a.b", "a.c"), store.leafPaths())
        assertTrue(store.remove("a.b"))
        assertEquals(listOf("a.c"), store.leafPaths())
    }

    @Test
    public fun pathsOverlap() {
        assertTrue(DpPathStore.pathsOverlap("user", "user.name"))
        assertFalse(DpPathStore.pathsOverlap("user", "username"))
    }

    @Test
    public fun eventCaptureTargetBubble() {
        val order = mutableListOf<String>()
        val child = DpEventNode("child", MtRect(0.0, 0.0, 50.0, 50.0))
        val root = DpEventNode("root", MtRect(0.0, 0.0, 100.0, 100.0), listOf(child))
        root.addEventListener("click", DpListenerOptions(capture = true)) { order += "capture-root" }
        child.addEventListener("click") { order += "target" }
        root.addEventListener("click") { order += "bubble-root" }
        DpEventDispatcher.dispatch(root, DpEvent("click", "child"))
        assertEquals(listOf("capture-root", "target", "bubble-root"), order)
    }

    @Test
    public fun eventStopPropagation() {
        val order = mutableListOf<String>()
        val child = DpEventNode("child")
        val root = DpEventNode("root", children = listOf(child))
        child.addEventListener("click") {
            it.stopPropagation()
            order += "child"
        }
        root.addEventListener("click") { order += "root" }
        DpEventDispatcher.dispatch(root, DpEvent("click", "child"))
        assertEquals(listOf("child"), order)
    }

    @Test
    public fun eventOnceListener() {
        val node = DpEventNode("a")
        var calls = 0
        node.addEventListener("click", DpListenerOptions(once = true)) { calls += 1 }
        DpEventDispatcher.dispatch(node, DpEvent("click", "a"))
        DpEventDispatcher.dispatch(node, DpEvent("click", "a"))
        assertEquals(1, calls)
    }

    @Test
    public fun eventNonBubblingFocus() {
        val order = mutableListOf<String>()
        val child = DpEventNode("child")
        val root = DpEventNode("root", children = listOf(child))
        child.addEventListener("focus") { order += "child" }
        root.addEventListener("focus") { order += "root" }
        DpEventDispatcher.dispatch(root, DpEvent("focus", "child"))
        assertEquals(listOf("child"), order)
    }

    @Test
    public fun hitTestDeepest() {
        val child = DpEventNode("child", MtRect(10.0, 10.0, 60.0, 60.0))
        val root = DpEventNode("root", MtRect(0.0, 0.0, 100.0, 100.0), listOf(child))
        assertEquals("child", root.hitTest(MtOffset(20.0, 20.0))!!.id)
        assertEquals("root", root.hitTest(MtOffset(80.0, 80.0))!!.id)
        assertNull(root.hitTest(MtOffset(200.0, 200.0)))
    }

    @Test
    public fun hitTestClipping() {
        val child = DpEventNode("child", MtRect(50.0, 50.0, 150.0, 150.0))
        val root = DpEventNode("root", MtRect(0.0, 0.0, 100.0, 100.0), listOf(child), clipsChildren = true)
        assertNull(root.hitTest(MtOffset(120.0, 120.0)))
    }

    @Test
    public fun delegationMatches() {
        val item = DpEventNode("item-1")
        val root = DpEventNode("list", children = listOf(item))
        val seen = mutableListOf<String>()
        val delegation = DpDelegation(root, "click", { it.startsWith("item") }) { _, id -> seen += id }
        delegation.attach()
        DpEventDispatcher.dispatch(root, DpEvent("click", "item-1"))
        assertEquals(listOf("item-1"), seen)
    }

    @Test
    public fun tapRecognizerSuccess() {
        val tap = DpTapRecognizer()
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        tap.onSample(DpPointerSample(0, MtOffset(2.0, 2.0), 100L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Ended, tap.state)
    }

    @Test
    public fun tapRecognizerSlopFails() {
        val tap = DpTapRecognizer()
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        tap.onSample(DpPointerSample(0, MtOffset(50.0, 0.0), 50L, DpPointerPhase.Move))
        assertEquals(DpGestureState.Failed, tap.state)
    }

    @Test
    public fun doubleTapRecognizer() {
        val tap = DpTapRecognizer(requiredTaps = 2)
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 80L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Possible, tap.state)
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 200L, DpPointerPhase.Down))
        tap.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 280L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Ended, tap.state)
    }

    @Test
    public fun longPressRecognizer() {
        val press = DpLongPressRecognizer(minDurationMs = 500L)
        press.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        press.onTick(400L)
        assertEquals(DpGestureState.Possible, press.state)
        press.onTick(500L)
        assertEquals(DpGestureState.Began, press.state)
        press.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 600L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Ended, press.state)
    }

    @Test
    public fun dragRecognizerTranslation() {
        val drag = DpDragRecognizer(slop = 10.0)
        drag.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        drag.onSample(DpPointerSample(0, MtOffset(30.0, 5.0), 50L, DpPointerPhase.Move))
        assertEquals(DpGestureState.Began, drag.state)
        assertEquals(30.0, drag.translation.x)
        drag.onSample(DpPointerSample(0, MtOffset(30.0, 5.0), 80L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Ended, drag.state)
    }

    @Test
    public fun dragAxisLockRejectsCross() {
        val drag = DpDragRecognizer(slop = 10.0, axisLock = dev.rotalex.lutter.runtime.multitarget.MtAxis.Horizontal)
        drag.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        drag.onSample(DpPointerSample(0, MtOffset(5.0, 40.0), 50L, DpPointerPhase.Move))
        assertEquals(DpGestureState.Failed, drag.state)
    }

    @Test
    public fun velocityTrackerLinear() {
        val tracker = DpVelocityTracker()
        for (i in 0..5) {
            tracker.add(DpPointerSample(0, MtOffset(i * 10.0, 0.0), i * 16L, DpPointerPhase.Move))
        }
        assertEquals(625.0, tracker.velocity().x, 30.0)
    }

    @Test
    public fun pinchRecognizerScale() {
        val pinch = DpPinchRecognizer()
        pinch.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        pinch.onSample(DpPointerSample(1, MtOffset(100.0, 0.0), 0L, DpPointerPhase.Down))
        pinch.onSample(DpPointerSample(1, MtOffset(200.0, 0.0), 50L, DpPointerPhase.Move))
        assertEquals(2.0, pinch.scale, 0.001)
        assertEquals(DpGestureState.Began, pinch.state)
    }

    @Test
    public fun swipeRecognizerDirection() {
        val swipe = DpSwipeRecognizer()
        swipe.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        swipe.onSample(DpPointerSample(0, MtOffset(60.0, 2.0), 50L, DpPointerPhase.Move))
        swipe.onSample(DpPointerSample(0, MtOffset(120.0, 4.0), 90L, DpPointerPhase.Move))
        swipe.onSample(DpPointerSample(0, MtOffset(140.0, 5.0), 110L, DpPointerPhase.Up))
        assertEquals(DpGestureState.Ended, swipe.state)
        assertEquals(DpSwipeDirection.Right, swipe.direction)
    }

    @Test
    public fun gestureArenaDragBeatsTap() {
        val arena = DpGestureArena()
        val tap = DpTapRecognizer()
        val drag = DpDragRecognizer(slop = 10.0)
        arena.add(tap)
        arena.add(drag)
        arena.onSample(DpPointerSample(0, MtOffset(0.0, 0.0), 0L, DpPointerPhase.Down))
        arena.onSample(DpPointerSample(0, MtOffset(40.0, 0.0), 50L, DpPointerPhase.Move))
        assertEquals("drag", arena.winner)
    }

    @Test
    public fun flingPhysicsDistance() {
        val fling = DpFlingPhysics(friction = 2.0)
        assertEquals(500.0, fling.totalDistance(1000.0))
        assertTrue(fling.distanceAt(1000.0, 10.0) <= 500.0)
        assertTrue(fling.isResting(1000.0, 5.0))
    }

    @Test
    public fun flingSnapTarget() {
        val fling = DpFlingPhysics(friction = 2.0)
        assertEquals(400.0, fling.snapTarget(0.0, 700.0, listOf(0.0, 200.0, 400.0, 600.0)))
    }

    @Test
    public fun rubberBandResists() {
        val resisted = DpRubberBand.apply(200.0, 400.0)
        assertTrue(resisted < 200.0)
        assertEquals(200.0, DpRubberBand.invert(resisted, 400.0), 0.5)
    }
}
