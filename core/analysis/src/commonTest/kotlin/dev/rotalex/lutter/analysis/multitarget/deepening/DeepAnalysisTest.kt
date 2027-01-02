package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for deep static analysis: dead code, reachability, duplicates,
 * complexity, accessibility, performance and incremental recomputation.
 */
class DeepAnalysisTest {
    private fun text(
        id: String,
        value: String,
    ): MtNode = MtNode(MtId(id), "Text", listOf(MtProp("text", MtValue.Text(value))))

    private fun button(
        id: String,
        label: String,
        route: String? = null,
    ): MtNode {
        val props = mutableListOf(MtProp("label", MtValue.Text(label)))
        if (route != null) props.add(MtProp("route", MtValue.Text(route)))
        return MtNode(MtId(id), "Button", props)
    }

    private fun document(): MtDocument {
        val header =
            MtComponent(
                MtId("header"),
                "Header",
                MtNode(
                    MtId("headerRoot"),
                    "Row",
                    children = listOf(text("headerText", "App")),
                ),
                params = listOf(MtParam("title", "text", required = true)),
            )
        val unused =
            MtComponent(
                MtId("unusedComp"),
                "Unused",
                MtNode(MtId("unusedRoot"), "Box", children = listOf(text("u1", "x"))),
            )
        val home =
            MtScreen(
                MtId("home"),
                "Home",
                MtNode(
                    MtId("homeRoot"),
                    "Column",
                    children =
                        listOf(
                            MtNode(
                                MtId("headerInstance"),
                                "ComponentInstance",
                                listOf(MtProp("component", MtValue.Text("Header"))),
                            ),
                            text("title", "Hello"),
                            button("toAbout", "About", "/about"),
                            MtNode(
                                MtId("hidden"),
                                "Box",
                                listOf(MtProp("visible", MtValue.Bool(false))),
                                children = listOf(text("hiddenText", "secret")),
                            ),
                            MtNode(
                                MtId("logo"),
                                "Image",
                                listOf(
                                    MtProp("src", MtValue.Text("logo")),
                                    MtProp("color", MtValue.TokenRef("primary")),
                                ),
                            ),
                        ),
                ),
                route = "/home",
            )
        val about =
            MtScreen(
                MtId("about"),
                "About",
                MtNode(
                    MtId("aboutRoot"),
                    "Column",
                    children = listOf(text("aboutText", "About us")),
                ),
                route = "/about",
            )
        val orphan =
            MtScreen(
                MtId("orphan"),
                "Orphan",
                MtNode(
                    MtId("orphanRoot"),
                    "Column",
                    children = listOf(text("orphanText", "Lost")),
                ),
                route = "/orphan",
            )
        return MtDocument(
            id = MtId("doc"),
            name = "App",
            screens = listOf(home, about, orphan),
            theme =
                MtTheme(
                    "brand",
                    mapOf(
                        "primary" to MtValue.Color(0xFF0000FF),
                        "accent" to MtValue.TokenRef("primary"),
                        "unusedToken" to MtValue.Color(0xFF00FF00),
                    ),
                ),
            components = listOf(header, unused),
            resources =
                listOf(
                    MtResource(MtId("resLogo"), "image", "logo", "logo.png"),
                    MtResource(MtId("resUnused"), "image", "banner", "banner.png"),
                ),
        )
    }

    private fun index(): DeepIrIndex = DeepIrIndex.of(document())

    @Test
    fun indexCountsNodesAcrossScreensAndComponents() {
        val index = index()
        assertTrue(index.nodeCount > index.screenNodeCount)
        assertEquals(
            index.nodeCount,
            index.screenNodeCount + index.componentNodeCount,
        )
    }

    @Test
    fun indexFindsEntryByOwner() {
        val entry = index().entry("screen:home", MtId("title"))
        assertNotNull(entry)
        assertEquals("Column/Text", entry.path)
        assertEquals(1, entry.depth)
    }

    @Test
    fun indexAncestorsAndDescendants() {
        val index = index()
        val hiddenText = index.entry("screen:home", MtId("hiddenText"))!!
        assertEquals(
            listOf("homeRoot", "hidden"),
            index.ancestorsOf(hiddenText).map { it.node.id.value },
        )
        val root = index.entry("screen:home", MtId("homeRoot"))!!
        assertTrue(index.descendantsOf(root).isNotEmpty())
        assertEquals(index.subtreeSize(root), index.descendantsOf(root).size + 1)
    }

    @Test
    fun kindHistogramIsSortedByFrequency() {
        val histogram = index().kindHistogram()
        assertEquals("Text" to 6, histogram.first())
        assertTrue(histogram.zipWithNext().all { it.first.second >= it.second.second })
    }

    @Test
    fun referencedTokensAndRoutes() {
        val index = index()
        assertTrue("primary" in index.referencedTokens())
        assertTrue("/about" in index.targetedRoutes())
        assertTrue("Header" in index.instantiatedComponentNames())
        assertTrue("logo" in index.referencedResources())
    }

    @Test
    fun deadNodeInvisibleDetected() {
        val dead = DeepDeadNodes.deadRoots(index())
        assertTrue(dead.any { it.entry.node.id == MtId("hidden") })
        assertEquals(
            DeepDeadReason.INVISIBLE,
            dead.first { it.entry.node.id == MtId("hidden") }.reason,
        )
    }

    @Test
    fun deadChildrenNotReportedSeparately() {
        val dead = DeepDeadNodes.deadRoots(index())
        assertFalse(dead.any { it.entry.node.id == MtId("hiddenText") })
        assertTrue(
            DeepDeadNodes
                .allDeadEntries(index())
                .any { it.node.id == MtId("hiddenText") },
        )
    }

    @Test
    fun deadReasonEmptyTextAndContainer() {
        assertEquals(
            DeepDeadReason.EMPTY_TEXT,
            DeepDeadNodes.deadReason(text("t", "")),
        )
        assertEquals(
            DeepDeadReason.EMPTY_CONTAINER,
            DeepDeadNodes.deadReason(MtNode(MtId("c"), "Column")),
        )
        assertNull(DeepDeadNodes.deadReason(text("t2", "hi")))
    }

    @Test
    fun deadReasonConditionalFalse() {
        val node =
            MtNode(
                MtId("cond"),
                "Conditional",
                listOf(MtProp("condition", MtValue.Bool(false))),
                children = listOf(text("inner", "x")),
            )
        assertEquals(
            DeepDeadReason.CONDITION_ALWAYS_FALSE,
            DeepDeadNodes.deadReason(node),
        )
    }

    @Test
    fun pruneRemovesDeadSubtrees() {
        val pruned = DeepDeadNodes.prune(document())
        val home = pruned.screen(MtId("home"))!!
        assertFalse(
            DeepTreeTransforms
                .preorder(home.root)
                .any { it.id == MtId("hidden") },
        )
    }

    @Test
    fun unreachableScreenDetected() {
        val unreachable = DeepReachability.unreachableScreens(document())
        assertEquals(listOf(MtId("orphan")), unreachable)
    }

    @Test
    fun reachableFromEntryIncludesAbout() {
        val reachable = DeepReachability.reachableFrom(document(), MtId("home"))
        assertTrue(MtId("about") in reachable)
        assertFalse(MtId("orphan") in reachable)
    }

    @Test
    fun navigationDistances() {
        val distances = DeepReachability.distancesFromEntry(document())
        assertEquals(0, distances[MtId("home")])
        assertEquals(1, distances[MtId("about")])
        assertNull(distances[MtId("orphan")])
    }

    @Test
    fun entryScreenPrefersHomeRoute() {
        assertEquals(MtId("home"), DeepReachability.entryScreen(document()))
    }

    @Test
    fun danglingAndDuplicateRoutes() {
        val doc =
            document().copy(
                screens =
                    document().screens +
                        MtScreen(
                            MtId("about2"),
                            "About2",
                            MtNode(
                                MtId("about2Root"),
                                "Column",
                                children = listOf(button("go", "Go", "/nowhere")),
                            ),
                            route = "/about",
                        ),
            )
        val index = DeepIrIndex.of(doc)
        assertTrue("/nowhere" in DeepReachability.danglingRoutes(index))
        assertTrue("/about" in DeepReachability.duplicateRoutes(doc))
    }

    @Test
    fun unusedTokenResourceComponent() {
        val index = index()
        assertTrue("unusedToken" in DeepUnusedDeclarations.unusedTokens(index))
        assertTrue("accent" in DeepUnusedDeclarations.unusedTokens(index))
        assertFalse("primary" in DeepUnusedDeclarations.unusedTokens(index))
        assertTrue("banner" in DeepUnusedDeclarations.unusedResources(index))
        assertTrue(
            "Unused" in DeepUnusedDeclarations.unusedComponents(document()),
        )
        assertFalse(
            "Header" in DeepUnusedDeclarations.unusedComponents(document()),
        )
    }

    @Test
    fun unusedParamDetected() {
        val unused = DeepUnusedDeclarations.unusedParams(document())
        assertEquals(listOf("title"), unused["Header"])
    }

    @Test
    fun missingDeclarations() {
        val doc =
            document().copy(
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("r"),
                                "Column",
                                children =
                                    listOf(
                                        MtNode(
                                            MtId("i"),
                                            "ComponentInstance",
                                            listOf(
                                                MtProp("component", MtValue.Text("Ghost")),
                                            ),
                                        ),
                                        MtNode(
                                            MtId("t"),
                                            "Text",
                                            listOf(
                                                MtProp("text", MtValue.Text("x")),
                                                MtProp("color", MtValue.TokenRef("nope")),
                                            ),
                                        ),
                                    ),
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val index = DeepIrIndex.of(doc)
        assertTrue("Ghost" in DeepUnusedDeclarations.missingComponents(index))
        assertTrue("nope" in DeepUnusedDeclarations.missingTokens(index))
    }

    @Test
    fun structuralHashIgnoresIdsAndPropOrder() {
        val first =
            MtNode(
                MtId("a"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Text("hi")),
                    MtProp("fontSize", MtValue.Number(16.0)),
                ),
            )
        val second =
            MtNode(
                MtId("b"),
                "Text",
                listOf(
                    MtProp("fontSize", MtValue.Number(16.0)),
                    MtProp("text", MtValue.Text("hi")),
                ),
            )
        assertEquals(
            DeepStructuralHash.merkleHash(first),
            DeepStructuralHash.merkleHash(second),
        )
        assertEquals(
            DeepStructuralHash.canonical(first),
            DeepStructuralHash.canonical(second),
        )
    }

    @Test
    fun structuralHashDistinguishesValues() {
        assertTrue(
            DeepStructuralHash.merkleHash(text("a", "one")) !=
                DeepStructuralHash.merkleHash(text("a", "two")),
        )
        assertEquals(
            DeepStructuralHash.shapeHash(text("a", "one")),
            DeepStructuralHash.shapeHash(text("b", "two")),
        )
    }

    @Test
    fun duplicateGroupsFound() {
        fun card(id: String): MtNode =
            MtNode(
                MtId(id),
                "Card",
                children =
                    listOf(
                        MtNode(
                            MtId(id + "Col"),
                            "Column",
                            children =
                                listOf(
                                    text(id + "Title", "Same"),
                                    text(id + "Body", "Body"),
                                ),
                        ),
                    ),
            )
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("root"),
                                "Column",
                                children = listOf(card("c1"), card("c2"), card("c3")),
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val groups = DeepDuplicates.exactGroups(DeepIrIndex.of(doc))
        assertTrue(groups.isNotEmpty())
        assertEquals(3, groups.first().occurrences.size)
        assertTrue(groups.first().potentialSaving > 0)
    }

    @Test
    fun similarityOfIdenticalTreesIsOne() {
        val tree =
            MtNode(
                MtId("r"),
                "Column",
                children = listOf(text("a", "x"), button("b", "Go")),
            )
        assertEquals(1.0, DeepDuplicates.similarity(tree, tree))
    }

    @Test
    fun repeatedSiblingsDetected() {
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("root"),
                                "Column",
                                children = (1..5).map { text("t" + it, "Item " + it) },
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val findings = DeepDuplicates.repeatedSiblings(DeepIrIndex.of(doc))
        assertTrue(findings.any { it.ruleId == "repeated-siblings" })
    }

    @Test
    fun complexityMetricsCompute() {
        val stats = DeepStatsExtractor.ofTree(document().screens[0].root)
        assertTrue(stats.get("nodes") > 0.0)
        assertTrue(stats.get("maxDepth") >= 2.0)
        val metrics = DeepMetricCatalog.computeAll(stats)
        assertEquals(DeepMetricCatalog.all.size, metrics.size)
        assertTrue(metrics.getValue("node-count") > 0.0)
    }

    @Test
    fun complexityPerScreenAndGrade() {
        val results = DeepComplexity.perScreen(index())
        assertEquals(3, results.size)
        assertTrue(results.all { it.maintainabilityIndex in 0.0..100.0 })
        assertTrue(results.all { it.grade in listOf("A", "B", "C", "D", "F") })
    }

    @Test
    fun percentileMedianHistogram() {
        val values = listOf(1.0, 2.0, 3.0, 4.0, 100.0)
        assertEquals(3.0, DeepComplexity.median(values))
        assertEquals(100.0, DeepComplexity.percentile(values, 1.0))
        assertEquals(5, DeepComplexity.histogram(values, 5).sum())
    }

    @Test
    fun contrastBlackOnWhiteIs21() {
        val ratio = DeepContrast.ratio(0xFF000000L, 0xFFFFFFFFL)
        assertTrue(ratio > 20.9 && ratio < 21.1)
        assertEquals(1.0, DeepContrast.ratio(0xFFFFFFFFL, 0xFFFFFFFFL))
    }

    @Test
    fun contrastPassesAndAdjust() {
        assertTrue(DeepContrast.passesAaNormal(0xFF000000L, 0xFFFFFFFFL))
        assertFalse(DeepContrast.passesAaNormal(0xFFAAAAAAL, 0xFFFFFFFFL))
        val adjusted =
            DeepContrast.adjustToRatio(
                0xFFAAAAAAL,
                0xFFFFFFFFL,
                4.5,
            )
        assertTrue(DeepContrast.effectiveRatio(adjusted, 0xFFFFFFFFL) >= 4.5)
        assertEquals(
            0xFF000000L,
            DeepContrast.bestTextOn(0xFFFFFFFFL),
        )
    }

    @Test
    fun accessibilityFindsMissingAltAndLabel() {
        val report = DeepAccessibilityAudit.audit(index())
        assertTrue(report.findings.any { it.ruleId == "a11y-image-alt" })
    }

    @Test
    fun accessibilityTouchTargetAndContrast() {
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("root"),
                                "Column",
                                listOf(MtProp("background", MtValue.Color(0xFFFFFFFFL))),
                                children =
                                    listOf(
                                        MtNode(
                                            MtId("small"),
                                            "Button",
                                            listOf(
                                                MtProp("label", MtValue.Text("Go")),
                                                MtProp("width", MtValue.Number(20.0)),
                                                MtProp("height", MtValue.Number(20.0)),
                                            ),
                                        ),
                                        MtNode(
                                            MtId("faint"),
                                            "Text",
                                            listOf(
                                                MtProp("text", MtValue.Text("Faint")),
                                                MtProp("color", MtValue.Color(0xFFCCCCCCL)),
                                            ),
                                        ),
                                    ),
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val report = DeepAccessibilityAudit.audit(DeepIrIndex.of(doc))
        assertTrue(report.findings.any { it.ruleId == "a11y-touch-target-min" })
        assertTrue(report.findings.any { it.ruleId == "a11y-contrast-text" })
    }

    @Test
    fun accessibilityCatalogCoversCriteria() {
        assertTrue(DeepA11yRules.all.size >= 40)
        assertTrue("1.4.3" in DeepA11yRules.criteria())
        assertTrue(DeepA11yRules.forKind("Button").isNotEmpty())
        assertTrue(DeepA11yRules.ofLevel("AA").isNotEmpty())
    }

    @Test
    fun performanceDeepNestingAndOverdraw() {
        var node = text("leaf", "deep")
        for (level in 1..14) {
            node =
                MtNode(
                    MtId("wrap" + level),
                    "Box",
                    listOf(MtProp("background", MtValue.Color(0xFF000000L))),
                    children = listOf(node),
                )
        }
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens = listOf(MtScreen(MtId("s"), "S", node, route = "/home")),
            )
        val report = DeepPerformanceLint.lint(DeepIrIndex.of(doc))
        assertTrue(report.findings.any { it.ruleId == "perf-deep-nesting" })
        assertTrue(report.findings.any { it.ruleId == "perf-overdraw-layers" })
    }

    @Test
    fun performanceUnvirtualizedList() {
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("root"),
                                "Column",
                                children = (1..30).map { text("t" + it, "Item") },
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val report = DeepPerformanceLint.lint(DeepIrIndex.of(doc))
        assertTrue(
            report.findings.any { it.ruleId == "perf-list-not-virtualized" },
        )
    }

    @Test
    fun frameCostRanksScreens() {
        val costs = DeepFrameCost.perScreen(index())
        assertEquals(3, costs.size)
        assertTrue(costs.zipWithNext().all { it.first.second >= it.second.second })
        assertTrue(DeepFrameCost.virtualizationSaving(100, 10, 2.0) == 180.0)
        assertEquals(16, DeepFrameCost.recommendedWindow(800.0, 100.0))
    }

    @Test
    fun dependencyGraphPropagationAndOrder() {
        val graph = DeepDependencyGraph()
        graph.addEdge("token", "node")
        graph.addEdge("node", "screen")
        graph.addEdge("other", "screen")
        assertEquals(
            setOf("token", "node", "screen"),
            graph.transitiveDependents(listOf("token")),
        )
        val order = graph.topologicalOrder(setOf("token", "node", "screen"))
        assertTrue(order.indexOf("token") < order.indexOf("node"))
        assertTrue(order.indexOf("node") < order.indexOf("screen"))
        assertTrue(graph.isAcyclic)
        assertEquals(3, graph.criticalPathLength())
    }

    @Test
    fun dependencyGraphCycleDetected() {
        val graph = DeepDependencyGraph()
        graph.addEdge("a", "b")
        graph.addEdge("b", "a")
        assertFalse(graph.isAcyclic)
        assertTrue(graph.findCycle().isNotEmpty())
    }

    @Test
    fun parallelWavesRespectDependencies() {
        val graph = DeepDependencyGraph()
        graph.addEdge("a", "c")
        graph.addEdge("b", "c")
        val waves = graph.parallelWaves(setOf("a", "b", "c"))
        assertEquals(2, waves.size)
        assertEquals(setOf("a", "b"), waves[0].toSet())
        assertEquals(listOf("c"), waves[1])
    }

    @Test
    fun memoCacheHitMissEvict() {
        val cache = DeepMemoCache<String>(2)
        assertNull(cache.get("a", 1L))
        cache.put("a", 1L, "A")
        assertEquals("A", cache.get("a", 1L))
        assertNull(cache.get("a", 2L))
        cache.put("b", 1L, "B")
        cache.put("c", 1L, "C")
        assertEquals(2, cache.size)
        assertTrue(cache.evictions >= 1)
        assertTrue(cache.hitRate > 0.0)
    }

    @Test
    fun incrementalPlanFromTokenEdit() {
        val plan = DeepIncrementalPlanner.planTokenEdit(document(), "primary")
        assertTrue(plan.dirtyUnits.isNotEmpty())
        assertTrue(plan.savingRatio >= 0.0)
        assertTrue(plan.steps.isNotEmpty())
    }

    @Test
    fun incrementalSessionSecondSubmitSmaller() {
        val session = DeepIncrementalSession()
        val first = session.submit(document())
        val second = session.submit(document())
        assertTrue(first.steps.isNotEmpty())
        assertTrue(second.steps.isEmpty())
        assertEquals(2, session.versions)
    }

    @Test
    fun incrementalDiffDetectsChangedUnits() {
        val before = DeepGraphBuilder.build(document())
        val changedDoc =
            document().copy(
                theme =
                    document().theme.withToken(
                        "primary",
                        MtValue.Color(0xFFFF0000),
                    ),
            )
        val after = DeepGraphBuilder.build(changedDoc)
        val changed = DeepIncrementalPlanner.changedUnits(before, after)
        assertTrue(changed.isNotEmpty())
        val plan = DeepIncrementalPlanner.plan(before, after)
        assertTrue(plan.dirtyUnits.isNotEmpty())
    }

    @Test
    fun tokenGraphResolveAndCycle() {
        assertEquals(
            MtValue.Color(0xFF0000FF),
            DeepTokenGraph.resolve(document(), "accent"),
        )
        val cyclic =
            document().copy(
                theme =
                    MtTheme(
                        "t",
                        mapOf(
                            "a" to MtValue.TokenRef("b"),
                            "b" to MtValue.TokenRef("a"),
                        ),
                    ),
            )
        assertTrue(DeepTokenGraph.cycles(cyclic).isNotEmpty())
        assertNull(DeepTokenGraph.resolve(cyclic, "a"))
    }

    @Test
    fun componentGraphAffectedScreens() {
        val affected = DeepComponentGraph.affectedScreens(document(), "Header")
        assertEquals(setOf(MtId("home")), affected)
        assertTrue(DeepComponentGraph.expansionDepth(document(), "Header") >= 1)
    }

    @Test
    fun graphAlgorithmsSccAndDominators() {
        val edges =
            mapOf(
                "a" to setOf("b"),
                "b" to setOf("a", "c"),
                "c" to setOf("d"),
                "d" to emptySet(),
            )
        val cyclic =
            DeepGraphAlgorithms.cyclicComponents(
                listOf("a", "b", "c", "d"),
                edges,
            )
        assertEquals(1, cyclic.size)
        assertEquals(setOf("a", "b"), cyclic.first())
        assertEquals(
            listOf("a", "b", "c", "d"),
            DeepGraphAlgorithms.shortestPath("a", "d", edges),
        )
        val dominators =
            DeepGraphAlgorithms.immediateDominators(
                "a",
                listOf("a", "b", "c", "d"),
                edges,
            )
        assertEquals("b", dominators["c"])
    }

    @Test
    fun reportScoringSuppressionBaseline() {
        val finding =
            DeepFinding(
                ruleId = "x",
                category = DeepCategory.PERFORMANCE,
                severity = DeepSeverity.ERROR,
                message = "bad",
                nodeId = MtId("n1"),
                score = 80.0,
            )
        val report =
            DeepReport(
                findings = listOf(finding),
                analyzedNodes = 100,
            )
        assertTrue(report.blocksGate)
        assertTrue(report.healthScore < 100.0)
        val suppressed =
            report.applyingSuppressions(
                listOf(DeepSuppression(ruleId = "x")),
                nowMs = 0L,
            )
        assertTrue(suppressed.findings.isEmpty())
        assertEquals(1, suppressed.suppressed.size)
        val diff = DeepReportComparison.diff(report, suppressed)
        assertEquals(1, diff.resolved.size)
        assertTrue(report.renderMarkdown().contains("x"))
        assertTrue(report.renderJson().contains("\"ruleId\":\"x\""))
    }

    @Test
    fun pipelineRunsAndCaches() {
        val cache = DeepPipelineCache()
        val first = cache.analyze(document())
        val second = cache.analyze(document())
        assertEquals(first.documentHash, second.documentHash)
        assertEquals(1, cache.cacheHits)
        assertTrue(first.report.findings.isNotEmpty())
        assertTrue(first.perAnalyzer.isNotEmpty())
    }

    @Test
    fun pipelineConfigs() {
        assertTrue(
            DeepPipelineConfig
                .editorFast()
                .enabledAnalyzers()
                .size < DeepPipelineConfig().enabledAnalyzers().size,
        )
        assertTrue(
            "AAA" in DeepPipelineConfig.ciStrict().accessibilityLevels,
        )
    }

    @Test
    fun bindingAnalysisHotAndUnwritten() {
        val doc =
            MtDocument(
                id = MtId("d"),
                name = "D",
                screens =
                    listOf(
                        MtScreen(
                            MtId("s"),
                            "S",
                            MtNode(
                                MtId("root"),
                                "Column",
                                children =
                                    listOf(
                                        MtNode(
                                            MtId("t"),
                                            "Text",
                                            listOf(
                                                MtProp(
                                                    "text",
                                                    MtValue.Binding("user.profile.name"),
                                                ),
                                            ),
                                        ),
                                        MtNode(
                                            MtId("b"),
                                            "Button",
                                            listOf(
                                                MtProp("label", MtValue.Text("Save")),
                                                MtProp("onClick", MtValue.Text("set:draft")),
                                            ),
                                        ),
                                    ),
                            ),
                            route = "/home",
                        ),
                    ),
            )
        val index = DeepIrIndex.of(doc)
        assertEquals(
            listOf("user" to 1),
            DeepBindingAnalysis.readsByRoot(index),
        )
        assertTrue("draft" in DeepBindingAnalysis.writtenNeverRead(index))
        assertEquals(3, DeepBindingAnalysis.maxPathDepth(index))
    }

    @Test
    fun textAnalysisRepeatedAndBudget() {
        assertTrue(DeepTextAnalysis.translationBudget("OK") > 2)
        val index = index()
        assertTrue(DeepTextAnalysis.distinctStrings(index).isNotEmpty())
    }

    @Test
    fun propSemanticsScopes() {
        assertEquals(
            DeepInvalidationScope.SUBTREE_PAINT,
            DeepPropSemantics.profile("color").invalidationScope,
        )
        assertEquals(
            DeepInvalidationScope.NODE_PAINT,
            DeepPropSemantics.profile("background").invalidationScope,
        )
        assertTrue(DeepPropSemantics.isPaintOnlyChange(listOf("color")))
        assertFalse(DeepPropSemantics.isPaintOnlyChange(listOf("width")))
        assertTrue("color" in DeepPropSemantics.tokenableNames())
    }

    @Test
    fun kindProfilesClassification() {
        assertTrue(DeepKindProfiles.profile("Button").isInteractive)
        assertTrue(DeepKindProfiles.profile("Column").isContainer)
        assertTrue(DeepKindProfiles.isSuspiciousNesting("Button", "Button"))
        assertFalse(DeepKindProfiles.isSuspiciousNesting("Column", "Text"))
        assertEquals(31, DeepKindProfiles.all.size)
    }

    @Test
    fun quickFixLookup() {
        val finding =
            DeepFinding(
                ruleId = "unused-token",
                category = DeepCategory.DEAD_CODE,
                severity = DeepSeverity.INFO,
                message = "unused",
            )
        val fix = DeepQuickFixes.forFinding(finding)
        assertNotNull(fix)
        assertTrue(fix.automatic)
    }

    @Test
    fun changeImpactTokenScreens() {
        val screens = DeepChangeImpact.screensAffectedByToken(index(), "primary")
        assertTrue(MtId("home") in screens)
    }
}
