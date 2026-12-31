package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for prototype graph, guards, state machine and transitions.
 */
class ProtoTest {
    private fun node(
        id: String,
        kind: String,
        vararg props: Pair<String, String>,
        children: List<MtNode> = emptyList(),
    ): MtNode =
        MtNode(
            id = MtId(id),
            kind = kind,
            props = props.map { MtProp(it.first, MtValue.Text(it.second)) },
            children = children,
        )

    private fun document(): MtDocument {
        val home =
            MtScreen(
                MtId("home"),
                "Home",
                node(
                    "homeRoot",
                    "Column",
                    children =
                        listOf(
                            node("toDetail", "Button", "route" to "/detail/{id}", "label" to "Open"),
                            node("toSettings", "Button", "onClick" to "navigate:settings", "label" to "Settings"),
                            node("counter", "Text", "variable" to "count"),
                        ),
                ),
                route = "/home",
            )
        val detail =
            MtScreen(
                MtId("detail"),
                "Detail",
                node(
                    "detailRoot",
                    "Column",
                    children =
                        listOf(
                            node("buy", "Button", "route" to "/checkout", "guard" to "count > 0", "label" to "Buy"),
                        ),
                ),
                route = "/detail/{id:int}",
            )
        val settings =
            MtScreen(
                MtId("settings"),
                "Settings",
                node("settingsRoot", "Column"),
                route = "/settings",
            )
        val checkout =
            MtScreen(
                MtId("checkout"),
                "Checkout",
                node("checkoutRoot", "Column"),
                route = "/checkout",
            )
        val orphan =
            MtScreen(
                MtId("orphan"),
                "Orphan",
                node("orphanRoot", "Column"),
                route = "/orphan",
            )
        return MtDocument(
            id = MtId("doc1"),
            name = "Shop",
            screens = listOf(home, detail, settings, checkout, orphan),
        )
    }

    @Test
    fun graphExtractionFindsRouteAndActionEdges() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        assertEquals(5, graph.screens.size)
        assertEquals("home", graph.entry()?.screenId)
        val targets = graph.outgoing("home").map { it.toScreenId }.toSet()
        assertEquals(setOf("detail", "settings"), targets)
        assertEquals(
            listOf("detail"),
            graph.outgoing("home").filter { it.sourceNodeId == "toDetail" }.map { it.toScreenId },
        )
        assertTrue(graph.variables.any { it.name == "count" })
    }

    @Test
    fun routeMatchingExtractsTypedParametersAndQuery() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val match = matchRoutePattern("/detail/42?ref=push&vip=true", graph.screens)
        assertNotNull(match)
        assertEquals("detail", match.screen.screenId)
        assertEquals(ProtoValue.Number(42.0), match.parameters["id"])
        assertEquals(ProtoValue.Text("push"), match.query["ref"])
        assertEquals(ProtoValue.Bool(true), match.query["vip"])
        assertNull(matchRoutePattern("/detail/abc", graph.screens))
        assertNull(matchRoutePattern("/missing", graph.screens))
    }

    @Test
    fun routeBuildingRoundTrips() {
        val built =
            buildRoute(
                "/detail/{id}",
                mapOf("id" to ProtoValue.Number(7.0)),
                mapOf("q" to ProtoValue.Text("a b")),
            )
        assertEquals("/detail/7?q=a%20b", built)
        assertEquals("a b", parseQuery("q=a%20b")["q"]?.display())
    }

    @Test
    fun graphAnalysisReportsUnreachableAndPaths() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val report = ProtoGraphAnalysis.report(graph)
        assertTrue("orphan" in report.unreachable)
        assertTrue("checkout" in report.reachable)
        assertEquals(listOf("home", "detail", "checkout"), ProtoGraphAnalysis.shortestPath(graph, "home", "checkout"))
        assertTrue(ProtoGraphAnalysis.shortestPath(graph, "checkout", "home").isEmpty())
        assertEquals(2, ProtoGraphAnalysis.depthsFromEntry(graph)["checkout"])
        assertTrue("home" in ProtoGraphAnalysis.canReach(graph, "checkout"))
    }

    @Test
    fun cyclesAndTopologicalOrder() {
        val cyclic =
            ProtoGraph(
                documentId = "d",
                name = "c",
                screens = listOf(ProtoScreenNode("a", "A"), ProtoScreenNode("b", "B"), ProtoScreenNode("c", "C")),
                edges =
                    listOf(
                        ProtoEdge("e1", "a", "b"),
                        ProtoEdge("e2", "b", "a"),
                        ProtoEdge("e3", "b", "c"),
                        ProtoEdge("e4", "c", "c"),
                    ),
                entryScreenId = "a",
            )
        val cycles = ProtoGraphAnalysis.cycles(cyclic)
        assertTrue(cycles.any { it == listOf("a", "b") })
        assertTrue(cycles.any { it == listOf("c") })
        assertNull(ProtoGraphAnalysis.topologicalOrder(cyclic))
        val acyclic = cyclic.copy(edges = listOf(ProtoEdge("e1", "a", "b"), ProtoEdge("e3", "b", "c")))
        assertEquals(listOf("a", "b", "c"), ProtoGraphAnalysis.topologicalOrder(acyclic))
        assertEquals(2, ProtoGraphAnalysis.allPaths(acyclic, "a", "c").first().size - 1)
    }

    @Test
    fun guardEvaluationCoversOperatorsAndFunctions() {
        val vars =
            mapOf(
                "count" to ProtoValue.Number(3.0),
                "name" to ProtoValue.Text("Ana"),
                "vip" to ProtoValue.Bool(true),
            )
        assertTrue(evaluateGuard("count > 0 && vip", vars))
        assertTrue(evaluateGuard("count + 1 == 4", vars))
        assertTrue(evaluateGuard("len(name) == 3", vars))
        assertTrue(evaluateGuard("startsWith(lower(name), 'a')", vars))
        assertTrue(evaluateGuard("!(count < 0) or name == 'Bob'", vars))
        assertFalse(evaluateGuard("count % 2 == 0", vars))
        assertTrue(evaluateGuard("", vars))
        assertFalse(evaluateGuard("count >>", vars))
        assertFalse(evaluateGuard("unknownFn(count)", vars))
        assertEquals(setOf("count", "vip"), guardVariables("count > 0 && vip"))
    }

    @Test
    fun guardValidationFlagsUnknownVariables() {
        val diagnostics = validateGuard("total > 0", setOf("count"), "e1")
        assertEquals(1, diagnostics.size)
        assertEquals("PROTO_GUARD_UNKNOWN_VARIABLE", diagnostics.first().code)
        assertTrue(validateGuard("count >", setOf("count")).any { it.isBlocking() })
    }

    @Test
    fun previewNavigationPushBackAndGuardBlocking() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val preview = ProtoPreview(graph)
        var state = preview.initialState()
        assertEquals("home", state.currentScreenId())
        var result = preview.step(state, ProtoEvent.ActivateNode("toDetail"))
        state = result.state
        assertEquals("detail", state.currentScreenId())
        assertEquals(2, state.depth())
        result = preview.step(state, ProtoEvent.ActivateNode("buy"))
        assertTrue(result.effects.any { it is ProtoEffect.GuardBlocked })
        assertEquals("detail", result.state.currentScreenId())
        state = preview.step(result.state, ProtoEvent.SetVariable("count", ProtoValue.Number(2.0))).state
        state = preview.step(state, ProtoEvent.ActivateNode("buy")).state
        assertEquals("checkout", state.currentScreenId())
        state = preview.step(state, ProtoEvent.Back).state
        assertEquals("detail", state.currentScreenId())
        state = preview.step(state, ProtoEvent.Back).state
        assertEquals("home", state.currentScreenId())
        val rejected = preview.step(state, ProtoEvent.Back)
        assertTrue(rejected.wasRejected())
    }

    @Test
    fun previewActionsVariablesDialogsAndTabs() {
        val graph =
            ProtoGraph(
                documentId = "d",
                name = "tabs",
                screens =
                    listOf(
                        ProtoScreenNode("feed", "Feed", "/feed", isEntry = true),
                        ProtoScreenNode("profile", "Profile", "/profile"),
                    ),
                edges = emptyList(),
                variables =
                    listOf(
                        ProtoVariable("likes", ProtoValue.Number(0.0)),
                        ProtoVariable("muted", ProtoValue.Bool(false)),
                    ),
                entryScreenId = "feed",
            )
        val preview = ProtoPreview(graph)
        var state = preview.initialState()
        state =
            preview
                .step(
                    state,
                    ProtoEvent.RunActions(
                        listOf(
                            ProtoAction.IncrementVariable("likes", 5.0, max = 3.0),
                            ProtoAction.ToggleVariable("muted"),
                            ProtoAction.OpenDialog("confirm"),
                            ProtoAction.ShowMessage("hello"),
                        ),
                    ),
                ).state
        assertEquals(ProtoValue.Number(3.0), state.variable("likes"))
        assertEquals(ProtoValue.Bool(true), state.variable("muted"))
        assertEquals(listOf("confirm"), state.dialogs)
        assertEquals("hello", state.lastMessage)
        state = preview.step(state, ProtoEvent.Back).state
        assertTrue(state.dialogs.isEmpty())
        assertEquals("feed", state.currentScreenId())
        state = preview.step(state, ProtoEvent.RunActions(listOf(ProtoAction.SelectTab("profile")))).state
        assertEquals("profile", state.currentScreenId())
        assertEquals("profile", state.selectedTab)
        assertEquals(1, state.depth())
    }

    @Test
    fun previewDeepLinkSetsArguments() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val preview = ProtoPreview(graph)
        val result = preview.step(preview.initialState(), ProtoEvent.OpenRoute("/detail/9?ref=email"))
        assertEquals("detail", result.state.currentScreenId())
        assertEquals(ProtoValue.Number(9.0), result.state.variable("id"))
        assertEquals(ProtoValue.Text("email"), result.state.variable("ref"))
        val missing = preview.step(preview.initialState(), ProtoEvent.OpenRoute("/nope"))
        assertTrue(missing.wasRejected())
    }

    @Test
    fun sessionUndoRedoAndCoverage() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val session = ProtoSession(ProtoPreview(graph))
        session.apply(ProtoEvent.ActivateNode("toDetail"))
        session.apply(ProtoEvent.Back)
        assertEquals(
            listOf("home", "detail", "home"),
            session.visitedScreens().let {
                listOf(it[0], it[1], session.state().currentScreenId()!!)
            },
        )
        assertTrue(session.undo())
        assertEquals("detail", session.state().currentScreenId())
        assertTrue(session.redo())
        assertEquals("home", session.state().currentScreenId())
        assertTrue(session.coverage().screenRatio() > 0.0)
    }

    @Test
    fun scenarioAssertions() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val scenario =
            ProtoScenario(
                name = "buy flow",
                events =
                    listOf(
                        ProtoEvent.SetVariable("count", ProtoValue.Number(1.0)),
                        ProtoEvent.ActivateNode("toDetail"),
                        ProtoEvent.ActivateNode("buy"),
                    ),
                assertionsAfterStep =
                    mapOf(
                        1 to listOf(ProtoAssertion.OnScreen("detail")),
                        2 to listOf(ProtoAssertion.OnScreen("checkout"), ProtoAssertion.StackDepth(3)),
                    ),
            )
        val result = runScenario(ProtoPreview(graph), scenario)
        assertTrue(result.passed, result.failures.joinToString())
        val failing =
            runScenario(
                ProtoPreview(graph),
                scenario.copy(assertionsAfterStep = mapOf(0 to listOf(ProtoAssertion.OnScreen("checkout")))),
            )
        assertFalse(failing.passed)
    }

    @Test
    fun stateSerializationRoundTrips() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val preview = ProtoPreview(graph)
        var state = preview.initialState()
        state = preview.step(state, ProtoEvent.OpenRoute("/detail/5?ref=x")).state
        state = preview.step(state, ProtoEvent.SetVariable("count", ProtoValue.Number(4.0))).state
        val restored = deserializeProtoState(state.serialize())
        assertEquals(state.currentScreenId(), restored.currentScreenId())
        assertEquals(state.depth(), restored.depth())
        assertEquals(ProtoValue.Number(4.0), restored.variable("count"))
        assertEquals(ProtoValue.Number(5.0), restored.stack.last().arguments["id"])
    }

    @Test
    fun validationCatchesDuplicatesAndMissingTargets() {
        val graph =
            ProtoGraph(
                documentId = "d",
                name = "bad",
                screens =
                    listOf(
                        ProtoScreenNode("a", "A", "/same", isEntry = true),
                        ProtoScreenNode("a", "A2", "/same"),
                        ProtoScreenNode("b", "B", "/b/{id}/{id}"),
                    ),
                edges = listOf(ProtoEdge("e1", "a", "ghost", guard = "nope > 1")),
                variables = listOf(ProtoVariable("1bad")),
                entryScreenId = "a",
            )
        val codes = ProtoValidation.validate(graph).map { it.code }.toSet()
        assertTrue("PROTO_DUPLICATE_SCREEN" in codes)
        assertTrue("PROTO_DUPLICATE_ROUTE" in codes)
        assertTrue("PROTO_ROUTE_DUPLICATE_PARAM" in codes)
        assertTrue("PROTO_EDGE_TO_MISSING" in codes)
        assertTrue("PROTO_VARIABLE_NAME" in codes)
        assertFalse(ProtoValidation.isValid(graph))
    }

    @Test
    fun transitionsSampleAndReverse() {
        val spec = defaultTransitionSpec(ProtoTransitionKind.SLIDE_LEFT)
        val start = spec.sampleAt(0)
        val end = spec.sampleAt(spec.totalMillis())
        assertEquals(1.0, start.enteringOffsetX, 0.001)
        assertEquals(0.0, end.enteringOffsetX, 0.001)
        assertTrue(end.isSettled())
        assertEquals(ProtoTransitionKind.SLIDE_RIGHT, spec.reversed().kind)
        assertEquals(5, spec.frames(5).size)
        assertEquals(0.0, ease(ProtoEasing.EASE_IN_OUT, 0.0), 0.001)
        assertEquals(1.0, ease(ProtoEasing.EASE_OUT_BOUNCE, 1.0), 0.001)
        assertTrue(interactiveCommits(0.6, 0.0))
        assertFalse(interactiveCommits(0.2, 100.0))
    }

    @Test
    fun explorationFindsScriptsAndGuardGatedScreens() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val preview = ProtoPreview(graph)
        val exploration = ProtoExplorer.explore(preview)
        assertTrue("detail" in exploration.reachedScreens)
        assertTrue("orphan" in exploration.unreachedScreens)
        assertNotNull(ProtoExplorer.scriptTo(preview, "settings"))
        assertTrue("checkout" in ProtoExplorer.guardGatedScreens(graph))
        assertTrue(ProtoExplorer.screensBeyondTapBudget(graph, 1).contains("checkout"))
    }

    @Test
    fun flowVerificationAndHeat() {
        val graph = ProtoGraphBuilder.fromDocument(document())
        val preview = ProtoPreview(graph)
        val ok = verifyFlow(preview, ProtoFlow("buy", listOf("home", "detail", "checkout")))
        assertTrue(ok.feasible)
        assertEquals(2, ok.script.size)
        val bad = verifyFlow(preview, ProtoFlow("bad", listOf("checkout", "home")))
        assertFalse(bad.feasible)
        assertTrue(graph.toMermaid().contains("flowchart TD"))
        assertTrue(graph.toDot().contains("digraph"))
    }

    @Test
    fun timerEdgesFireOnAdvanceTime() {
        val graph =
            ProtoGraph(
                documentId = "d",
                name = "splash",
                screens =
                    listOf(
                        ProtoScreenNode("splash", "Splash", isEntry = true),
                        ProtoScreenNode("main", "Main"),
                    ),
                edges =
                    listOf(
                        ProtoEdge("t1", "splash", "main", trigger = ProtoTrigger.TIMER, mode = ProtoNavMode.REPLACE),
                    ),
                entryScreenId = "splash",
            )
        val preview = ProtoPreview(graph)
        val result = preview.step(preview.initialState(), ProtoEvent.AdvanceTime(1500))
        assertEquals("main", result.state.currentScreenId())
        assertEquals(1500, result.state.simulatedMillis)
        assertEquals(1, result.state.depth())
    }
}
