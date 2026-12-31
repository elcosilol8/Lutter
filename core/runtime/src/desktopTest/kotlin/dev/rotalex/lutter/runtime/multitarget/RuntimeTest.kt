package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

public class AnimationTest {
    @Test
    public fun easingLinearEndpoints() {
        assertNear(0.0, MtEasing.Linear.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.Linear.transform(1.0), 0.001)
    }

    @Test
    public fun easingQuadInEndpoints() {
        assertNear(0.0, MtEasing.QuadIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.QuadIn.transform(1.0), 0.001)
    }

    @Test
    public fun easingQuadOutEndpoints() {
        assertNear(0.0, MtEasing.QuadOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.QuadOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingQuadInOutEndpoints() {
        assertNear(0.0, MtEasing.QuadInOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.QuadInOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingCubicInEndpoints() {
        assertNear(0.0, MtEasing.CubicIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.CubicIn.transform(1.0), 0.001)
    }

    @Test
    public fun easingCubicOutEndpoints() {
        assertNear(0.0, MtEasing.CubicOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.CubicOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingCubicInOutEndpoints() {
        assertNear(0.0, MtEasing.CubicInOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.CubicInOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingQuartInEndpoints() {
        assertNear(0.0, MtEasing.QuartIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.QuartIn.transform(1.0), 0.001)
    }

    @Test
    public fun easingQuartOutEndpoints() {
        assertNear(0.0, MtEasing.QuartOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.QuartOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingSineInEndpoints() {
        assertNear(0.0, MtEasing.SineIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.SineIn.transform(1.0), 0.001)
    }

    @Test
    public fun easingSineOutEndpoints() {
        assertNear(0.0, MtEasing.SineOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.SineOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingSineInOutEndpoints() {
        assertNear(0.0, MtEasing.SineInOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.SineInOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingExpoOutEndpoints() {
        assertNear(0.0, MtEasing.ExpoOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.ExpoOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingCircOutEndpoints() {
        assertNear(0.0, MtEasing.CircOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.CircOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingBackOutEndpoints() {
        assertNear(0.0, MtEasing.BackOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.BackOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingElasticOutEndpoints() {
        assertNear(0.0, MtEasing.ElasticOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.ElasticOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingBounceOutEndpoints() {
        assertNear(0.0, MtEasing.BounceOut.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.BounceOut.transform(1.0), 0.001)
    }

    @Test
    public fun easingFastOutSlowInEndpoints() {
        assertNear(0.0, MtEasing.FastOutSlowIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.FastOutSlowIn.transform(1.0), 0.001)
    }

    @Test
    public fun easingLinearOutSlowInEndpoints() {
        assertNear(0.0, MtEasing.LinearOutSlowIn.transform(0.0), 0.001)
        assertNear(1.0, MtEasing.LinearOutSlowIn.transform(1.0), 0.001)
    }

    @Test
    public fun tweenProgress() {
        val tween = MtTween(0.0, 100.0, durationMs = 200, easing = MtEasing.Linear)
        assertEquals(0.0, tween.valueAt(0))
        assertEquals(50.0, tween.valueAt(100))
        assertEquals(100.0, tween.valueAt(500))
        assertTrue(tween.isFinished(200))
    }

    @Test
    public fun tweenReverseRepeat() {
        val tween =
            MtTween(
                0.0,
                10.0,
                durationMs = 100,
                easing = MtEasing.Linear,
                repeatMode = MtRepeatMode.Reverse,
                repeatCount = 2,
            )
        assertNear(5.0, tween.valueAt(50))
        assertNear(5.0, tween.valueAt(150))
        assertNear(0.0, tween.valueAt(200))
    }

    @Test
    public fun springSettles() {
        val spring = MtSpring(0.0, 100.0, stiffness = 200.0, dampingRatio = 1.0)
        repeat(240) { spring.advance(16) }
        assertTrue(spring.isSettled)
        assertNear(100.0, spring.value, 0.01)
    }

    @Test
    public fun springOvershootsWhenUnderdamped() {
        val spring = MtSpring.bouncy(0.0, 100.0)
        var maxSeen = 0.0
        repeat(120) {
            spring.advance(16)
            if (spring.value > maxSeen) maxSeen = spring.value
        }
        assertTrue(maxSeen > 100.0)
    }

    @Test
    public fun keyframeTrack() {
        val track =
            MtKeyframeTrack(
                listOf(
                    MtKeyframe(0, 0.0),
                    MtKeyframe(100, 50.0),
                    MtKeyframe(200, 50.0),
                ),
            )
        assertEquals(25.0, track.valueAt(50))
        assertEquals(50.0, track.valueAt(150))
        assertEquals(50.0, track.valueAt(999))
    }

    @Test
    public fun animatorClock() {
        val animator = MtAnimator()
        animator.start("fade", MtTween(0.0, 1.0, durationMs = 100, easing = MtEasing.Linear))
        animator.advance(50)
        assertNear(0.5, animator.value("fade") ?: -1.0)
        assertTrue(animator.isAnimating)
        animator.advance(60)
        assertFalse(animator.isAnimating)
    }

    @Test
    public fun animatedValueRetarget() {
        val value = MtAnimatedValue(0.0, durationMs = 100, easing = MtEasing.Linear)
        value.animateTo(100.0, 0)
        assertNear(50.0, value.valueAt(50))
        value.animateTo(0.0, 50)
        assertNear(25.0, value.valueAt(100))
        assertNear(0.0, value.valueAt(150))
    }

    @Test
    public fun cubicBezierEndpoints() {
        assertEquals(0.0, cubicBezier(0.0, 0.4, 0.0, 0.2, 1.0))
        assertEquals(1.0, cubicBezier(1.0, 0.4, 0.0, 0.2, 1.0))
        val mid = cubicBezier(0.5, 0.4, 0.0, 0.2, 1.0)
        assertTrue(mid in 0.5..0.9)
    }
}

public class ScrollTest {
    @Test
    public fun clampAndConsume() {
        val state = MtScrollState(viewportSize = 100.0, contentSize = 300.0)
        assertEquals(200.0, state.maxOffset)
        assertEquals(50.0, state.scrollBy(50.0))
        assertEquals(150.0, state.scrollBy(500.0))
        assertTrue(state.atEnd)
        assertEquals(-200.0, state.scrollBy(-500.0))
        assertTrue(state.atStart)
    }

    @Test
    public fun flingDecaysAndStopsAtEdge() {
        val state = MtScrollState(viewportSize = 100.0, contentSize = 1000.0)
        val fling = MtFling(state, initialVelocity = 2000.0)
        var steps = 0
        while (fling.advance(16) && steps < 600) steps++
        assertTrue(state.offset > 0.0)
        assertFalse(fling.isActive)
    }

    @Test
    public fun snapPoints() {
        val points = MtSnap.pagePoints(contentSize = 1000.0, pageSize = 300.0)
        assertEquals(listOf(0.0, 300.0, 600.0, 700.0), points)
        assertEquals(300.0, MtSnap.nearest(260.0, points))
    }

    @Test
    public fun scrollbarThumb() {
        val state = MtScrollState(viewportSize = 100.0, contentSize = 400.0)
        state.scrollTo(150.0)
        val thumb = MtScrollbar.thumb(state, trackLength = 200.0)
        assertTrue(thumb.visible)
        assertNear(50.0, thumb.length)
        assertNear(75.0, thumb.start)
    }

    @Test
    public fun lazyWindowUniform() {
        val range =
            MtLazyWindow.uniform(
                itemCount = 100,
                itemExtent = 50.0,
                gap = 0.0,
                offset = 500.0,
                viewportSize = 200.0,
                prefetch = 2,
            )
        assertEquals(8, range.firstIndex)
        assertEquals(16, range.lastIndex)
        assertEquals(5000.0, MtLazyWindow.uniformContentSize(100, 50.0, 0.0))
    }

    @Test
    public fun lazyWindowVariable() {
        val range =
            MtLazyWindow.variable(
                extents = listOf(10.0, 20.0, 30.0, 40.0),
                gap = 0.0,
                offset = 15.0,
                viewportSize = 30.0,
                prefetch = 0,
            )
        assertEquals(1, range.firstIndex)
        assertEquals(2, range.lastIndex)
    }

    @Test
    public fun nestedScrollDistribution() {
        val child = MtScrollState(viewportSize = 100.0, contentSize = 150.0)
        val parent = MtScrollState(viewportSize = 100.0, contentSize = 500.0)
        val nested = MtNestedScroll(child, parent)
        val remaining = nested.consume(100.0)
        assertEquals(50.0, child.offset)
        assertEquals(50.0, parent.offset)
        assertEquals(0.0, remaining)
    }

    @Test
    public fun pullToRefresh() {
        val pull = MtPullToRefresh(threshold = 72.0)
        assertFalse(pull.onPull(40.0))
        assertTrue(pull.onPull(80.0))
        assertTrue(pull.onRelease())
        assertTrue(pull.refreshing)
        pull.finish()
        assertFalse(pull.refreshing)
    }

    @Test
    public fun overscrollResistance() {
        val state = MtScrollState(viewportSize = 100.0, contentSize = 300.0)
        val small = kotlin.math.abs(state.overscrollFor(-50.0))
        val large = kotlin.math.abs(state.overscrollFor(-500.0))
        assertTrue(small > 0.0)
        assertTrue(large < 500.0)
        assertTrue(large > small)
    }
}

public class InputTest {
    @Test
    public fun typingAndBackspace() {
        val field = MtTextFieldModel()
        field.insert("hello")
        assertEquals("hello", field.text)
        field.backspace()
        assertEquals("hell", field.text)
        field.moveCaret(-2)
        field.insert("X")
        assertEquals("heXll", field.text)
    }

    @Test
    public fun selectionReplace() {
        val field = MtTextFieldModel("hello world")
        field.selectAll()
        field.insert("bye")
        assertEquals("bye", field.text)
    }

    @Test
    public fun wordOperations() {
        val field = MtTextFieldModel("one two three")
        field.deleteWordBack()
        assertEquals("one two ", field.text)
        field.moveWordBack()
        assertEquals(4, field.selection.end)
    }

    @Test
    public fun undoRedoEdits() {
        val field = MtTextFieldModel()
        field.insert("a")
        field.insert("b")
        assertTrue(field.undo())
        assertEquals("a", field.text)
        assertTrue(field.redo())
        assertEquals("ab", field.text)
    }

    @Test
    public fun maxLengthAndSingleLine() {
        val field = MtTextFieldModel(maxLength = 5)
        field.insert("123456789")
        assertEquals("12345", field.text)
        val line = MtTextFieldModel()
        line.insert("a\nb")
        assertEquals("a b", line.text)
    }

    @Test
    public fun keyHandling() {
        val field = MtTextFieldModel()
        assertTrue(field.onKey(MtKeyEvent("a")))
        assertTrue(field.onKey(MtKeyEvent("b")))
        assertEquals("ab", field.text)
        assertTrue(field.onKey(MtKeyEvent("Backspace")))
        assertEquals("a", field.text)
        assertTrue(field.onKey(MtKeyEvent("a", modifiers = MtModifiers(control = true))))
        assertEquals("a", field.selectedText)
    }

    @Test
    public fun validationRules() {
        val rules = MtValidationRule.parseAll("required,email")
        assertTrue(MtValidator.validate(txt("ana@example.com"), rules).valid)
        assertFalse(MtValidator.validate(txt("nope"), rules).valid)
        assertFalse(MtValidator.validate(txt(""), rules).valid)
        val length = MtValidationRule.parseAll("minLength:8")
        assertFalse(MtValidator.validate(txt("short"), length).valid)
        assertTrue(MtValidator.validate(txt("longenough"), length).valid)
    }

    @Test
    public fun validationPatternAndEquals() {
        assertTrue(MtValidator.matchesSimplePattern("abc123", "abc*"))
        assertFalse(MtValidator.matchesSimplePattern("abd123", "abc*"))
        val rules = MtValidationRule.parseAll("equalsField:password")
        val result =
            MtValidator.validate(
                txt("secret"),
                rules,
                mapOf("password" to txt("secret")),
            )
        assertTrue(result.valid)
    }

    @Test
    public fun formStateFlow() {
        val store = MtStateStore()
        val form = MtFormState(store)
        form.registerField("email", MtValidationRule.parseAll("required,email"))
        form.setValue("email", txt("bad"))
        assertFalse(form.isValid)
        assertFalse(form.submit())
        form.setValue("email", txt("ana@example.com"))
        assertTrue(form.isValid)
        assertTrue(form.submit())
    }

    @Test
    public fun focusTraversalAndSpatial() {
        val root =
            resolved(
                "root",
                "Column",
                children =
                    listOf(
                        resolved("a", "Button", mapOf("text" to txt("A"))),
                        resolved("b", "Button", mapOf("text" to txt("B"))),
                        resolved("c", "Button", mapOf("text" to txt("C"))),
                    ),
            )
        val placed = MtLayoutEngine().layoutIn(root, MtSize(300.0, 300.0)).root
        val focus = MtFocusManager()
        assertEquals("a", focus.move(placed, MtFocusDirection.Next)?.id?.value)
        assertEquals("b", focus.move(placed, MtFocusDirection.Next)?.id?.value)
        assertEquals("c", focus.move(placed, MtFocusDirection.Down)?.id?.value)
        assertEquals("b", focus.move(placed, MtFocusDirection.Up)?.id?.value)
    }

    @Test
    public fun shortcuts() {
        val registry = MtShortcutRegistry()
        registry.register("ctrl+s", "submit")
        val event = MtKeyEvent("s", modifiers = MtModifiers(control = true))
        assertEquals("submit", registry.actionFor(event))
        assertEquals(null, registry.actionFor(MtKeyEvent("s")))
    }
}

public class RuntimeTest {
    @Test
    public fun frameBuildsAndCaches() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState =
                    mapOf(
                        "user" to MtValue.MapValue(mapOf("name" to txt("Ana"))),
                        "counter" to num(0.0),
                    ),
            )
        val first = runtime.frame()
        assertEquals("home", first.screenId)
        assertTrue(first.displayList.commands.isNotEmpty())
        val second = runtime.frame()
        assertEquals(first.frameNumber, second.frameNumber)
        runtime.state.set("counter", num(1.0))
        val third = runtime.frame()
        assertTrue(third.frameNumber > first.frameNumber)
    }

    @Test
    public fun tapIncrementButton() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState = mapOf("counter" to num(0.0)),
            )
        val frame = runtime.frame()
        val button = frame.layout.root.findById(MtId("inc"))!!
        runtime.tap(button.rect.center)
        assertEquals(MtValue.Number(1.0), runtime.state.get("counter"))
    }

    @Test
    public fun tapNavigateAndBack() {
        val runtime = MtRuntime(sampleDocument())
        val frame = runtime.frame()
        val button = frame.layout.root.findById(MtId("go"))!!
        runtime.tap(button.rect.center)
        assertEquals("detail", runtime.currentScreenId)
        val detailFrame = runtime.frame()
        assertTrue(
            detailFrame.resolved.flatten().any { it.text("text") == "Item 42" },
        )
        runtime.back()
        assertEquals("home", runtime.currentScreenId)
    }

    @Test
    public fun switchToggleWritesBinding() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState = mapOf("notifications" to bool(false)),
            )
        val frame = runtime.frame()
        val switch = frame.layout.root.findById(MtId("sw"))!!
        runtime.tap(switch.rect.center)
        assertEquals(MtValue.Bool(true), runtime.state.get("notifications"))
    }

    @Test
    public fun themeSwitchRepaints() {
        val runtime = MtRuntime(sampleDocument())
        val before = runtime.frame().displayList.dump()
        runtime.toggleDarkMode()
        val after = runtime.frame().displayList.dump()
        assertTrue(runtime.theme.dark)
        assertFalse(before == after)
    }

    @Test
    public fun resizeRelayouts() {
        val runtime = MtRuntime(sampleDocument())
        runtime.frame()
        runtime.resize(MtSize(800.0, 600.0))
        val frame = runtime.frame()
        assertEquals(800.0, frame.layout.viewport.width)
    }

    @Test
    public fun keyboardActivation() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState = mapOf("counter" to num(0.0)),
            )
        runtime.frame()
        assertTrue(runtime.onKey(MtKeyEvent("Tab")))
        var guard = 0
        while (runtime.focus.focusedId?.value != "inc" && guard < 10) {
            runtime.onKey(MtKeyEvent("Tab"))
            guard++
        }
        assertEquals("inc", runtime.focus.focusedId?.value)
        assertTrue(runtime.onKey(MtKeyEvent("Enter")))
        assertEquals(MtValue.Number(1.0), runtime.state.get("counter"))
    }

    @Test
    public fun snapshotRoundTrip() {
        val runtime =
            MtRuntime(
                sampleDocument(),
                initialState = mapOf("counter" to num(7.0)),
            )
        runtime.navigate("detail/3")
        val encoded = MtSnapshotCodec.encode(runtime)
        val restored = MtRuntime(sampleDocument())
        assertTrue(MtSnapshotCodec.decode(encoded, restored))
        assertEquals(MtValue.Number(7.0), restored.state.get("counter"))
        assertEquals("detail", restored.currentScreenId)
    }

    @Test
    public fun diagnosticsFindDeadControls() {
        val doc = sampleDocument()
        val runtime = MtRuntime(doc)
        val frame = runtime.frame()
        val problems =
            MtRuntimeDiagnostics.check(
                frame.resolved,
                doc,
                MtThemeResolver(runtime.theme),
            )
        assertTrue(problems.none { it.severity == "error" }, problems.toString())
    }

    @Test
    public fun svgAndAsciiPreview() {
        val runtime = MtRuntime(sampleDocument())
        val frame = runtime.frame()
        val svg = MtSvgExporter.export(frame.displayList)
        assertTrue(svg.startsWith("<svg"))
        assertTrue(svg.contains("Increment"))
        val ascii = MtAsciiRenderer(columns = 40, rows = 12).render(frame.layout.root)
        assertTrue(ascii.contains("Column"))
    }

    @Test
    public fun adaptiveHelpers() {
        assertEquals("bottomBar", MtAdaptive.navigationPattern(390.0))
        assertEquals("drawer", MtAdaptive.navigationPattern(1600.0))
        assertEquals(16.0, MtAdaptive.pagePadding(390.0))
        val node =
            resolved(
                "root",
                "Column",
                mapOf("padding" to num(8.0), "padding@expanded" to num(32.0)),
            )
        val wide = MtAdaptive.applyBreakpointProps(node, 1000.0)
        assertEquals(32.0, wide.number("padding"))
        val narrow = MtAdaptive.applyBreakpointProps(node, 390.0)
        assertEquals(8.0, narrow.number("padding"))
    }

    @Test
    public fun displayListPaintsControls() {
        val root =
            resolved(
                "root",
                "Column",
                mapOf("padding" to num(16.0), "gap" to num(8.0)),
                listOf(
                    resolved("btn", "Button", mapOf("text" to txt("Save"))),
                    resolved("sw", "Switch", mapOf("checked" to bool(true), "label" to txt("On"))),
                    resolved("slider", "Slider", mapOf("value" to num(0.5))),
                    resolved("prog", "Progress", mapOf("value" to num(0.25))),
                ),
            )
        val placed = MtLayoutEngine().layoutIn(root, MtSize(320.0, 400.0)).root
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        val dump = display.dump()
        assertTrue(dump.contains("Save"))
        assertTrue(display.commands.any { it is MtPaintCommand.FillCircle })
        assertTrue(display.stats().isNotEmpty())
    }
}
