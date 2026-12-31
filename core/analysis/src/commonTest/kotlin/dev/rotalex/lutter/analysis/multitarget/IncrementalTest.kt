package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for hashing, fingerprinting, invalidation, cache and budgets.
 */
class IncrementalTest {
    private fun textNode(
        id: String,
        text: String,
    ): MtNode =
        MtNode(
            MtId(id),
            "Text",
            listOf(MtProp("text", MtValue.Text(text))),
        )

    private fun document(
        themeColor: Long = 0xFF0000,
        title: String = "Hello",
    ): MtDocument {
        val header =
            MtComponent(
                MtId("header"),
                "Header",
                MtNode(MtId("headerRoot"), "Row", children = listOf(textNode("headerText", "App"))),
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
                            textNode("title", title),
                        ),
                ),
                route = "/home",
            )
        val about =
            MtScreen(
                MtId("about"),
                "About",
                MtNode(MtId("aboutRoot"), "Column", children = listOf(textNode("aboutText", "About us"))),
                route = "/about",
            )
        return MtDocument(
            id = MtId("doc"),
            name = "App",
            screens = listOf(home, about),
            theme = MtTheme("brand", mapOf("primary" to MtValue.Color(themeColor))),
            components = listOf(header),
        )
    }

    @Test
    fun sha256MatchesKnownVectors() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            MtHashing.sha256Hex(""),
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            MtHashing.sha256Hex("abc"),
        )
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            MtHashing.sha256Hex("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"),
        )
    }

    @Test
    fun hmacMatchesKnownVector() {
        assertEquals(
            "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8",
            MtHashing.hmacSha256Hex("key", "The quick brown fox jumps over the lazy dog"),
        )
        assertTrue(MtHashing.constantTimeEquals("abcd", "abcd"))
        assertFalse(MtHashing.constantTimeEquals("abcd", "abce"))
        assertFalse(MtHashing.constantTimeEquals("abc", "abcd"))
    }

    @Test
    fun canonicalFormIsOrderStable() {
        val first =
            MtNode(
                MtId("n"),
                "Text",
                listOf(
                    MtProp("text", MtValue.Text("hi")),
                    MtProp("fontSize", MtValue.Number(16.0)),
                ),
            )
        val second =
            MtNode(
                MtId("n"),
                "Text",
                listOf(
                    MtProp("fontSize", MtValue.Number(16.0)),
                    MtProp("text", MtValue.Text("hi")),
                ),
            )
        assertEquals(first.contentHash(), second.contentHash())
        assertNotEquals(first.contentHash(), textNode("n", "bye").contentHash())
        assertEquals("16", MtCanonical.canonicalNumber(16.0))
        assertEquals("0", MtCanonical.canonicalNumber(-0.0))
    }

    @Test
    fun merkleDiffPrunesEqualSubtrees() {
        val before =
            MtNode(
                MtId("root"),
                "Column",
                children = listOf(textNode("a", "1"), textNode("b", "2")),
            )
        val after =
            MtNode(
                MtId("root"),
                "Column",
                children = listOf(textNode("a", "1"), textNode("b", "changed")),
            )
        val changed = merkleTree(before).changedIds(merkleTree(after))
        assertEquals(setOf("b"), changed)
        assertTrue(merkleTree(before).changedIds(merkleTree(before)).isEmpty())
    }

    @Test
    fun fingerprintDependenciesFlowThroughComponentsAndTheme() {
        val fingerprint = Fingerprinter.fingerprint(document())
        val homeDeps = fingerprint.units.getValue("screen:home").dependencies
        assertTrue("theme" in homeDeps)
        assertTrue("component:header" in homeDeps)
        val aboutDeps = fingerprint.units.getValue("screen:about").dependencies
        assertFalse("component:header" in aboutDeps)
    }

    @Test
    fun themeChangeInvalidatesEveryScreen() {
        val before = Fingerprinter.fingerprint(document(themeColor = 1))
        val after = Fingerprinter.fingerprint(document(themeColor = 2))
        val plan = planRebuild(before, after)
        val rebuilt = plan.steps.map { it.unitId }.toSet()
        assertTrue("theme" in rebuilt)
        assertTrue("screen:home" in rebuilt)
        assertTrue("screen:about" in rebuilt)
        assertEquals(RebuildReason.CHANGED, plan.steps.first { it.unitId == "theme" }.reason)
        assertEquals(
            RebuildReason.DEPENDENCY_CHANGED,
            plan.steps.first { it.unitId == "screen:home" }.reason,
        )
    }

    @Test
    fun singleScreenChangeSkipsOtherScreens() {
        val before = Fingerprinter.fingerprint(document(title = "Hello"))
        val after = Fingerprinter.fingerprint(document(title = "Hola"))
        val plan = planRebuild(before, after)
        assertTrue("screen:home" in plan.steps.map { it.unitId })
        assertTrue("screen:about" in plan.skipped)
        assertTrue(plan.skipRatio() > 0.0)
        val diff = diffFingerprints(before, after)
        assertTrue(diff.changedIds().contains("screen:home"))
        assertFalse(diff.isEmpty())
        assertTrue(diffFingerprints(before, before).isEmpty())
    }

    @Test
    fun dependencyGraphLevelsAndCriticalPath() {
        val units =
            listOf(
                BuildUnit("a", UnitKind.ASSET, "ha"),
                BuildUnit("b", UnitKind.ASSET, "hb", dependencies = setOf("a")),
                BuildUnit("c", UnitKind.ASSET, "hc", dependencies = setOf("a")),
                BuildUnit("d", UnitKind.ASSET, "hd", dependencies = setOf("b", "c")),
            )
        val graph = DependencyGraph(units)
        assertEquals(setOf("a", "b", "c", "d"), graph.invalidatedBy(listOf("a")))
        assertEquals(setOf("b", "d"), graph.invalidatedBy(listOf("b")))
        val levels = graph.parallelLevels(units.map { it.id })
        assertEquals(listOf("a"), levels[0])
        assertEquals(setOf("b", "c"), levels[1].toSet())
        assertEquals(3, graph.criticalPath().size)
        assertTrue(graph.cycles().isEmpty())
        val cyclic =
            DependencyGraph(
                listOf(
                    BuildUnit("x", UnitKind.ASSET, "hx", dependencies = setOf("y")),
                    BuildUnit("y", UnitKind.ASSET, "hy", dependencies = setOf("x")),
                ),
            )
        assertEquals(1, cyclic.cycles().size)
        assertEquals(2, cyclic.rebuildOrder(listOf("x", "y")).size)
    }

    @Test
    fun lruCacheEvictsAndExpires() {
        var now = 0L
        val cache = LruCache<String>(maxEntries = 2, maxBytes = 100, ttlMillis = 1000, clock = { now })
        cache.put("a", "A", 10)
        cache.put("b", "B", 10)
        assertEquals("A", cache.get("a"))
        cache.put("c", "C", 10)
        assertNull(cache.peek("b"))
        assertEquals("A", cache.peek("a"))
        assertEquals(1, cache.stats().evictions)
        now = 2000
        assertNull(cache.get("a"))
        assertTrue(cache.stats().expirations >= 1)
        assertFalse(cache.put("huge", "H", 10_000))
    }

    @Test
    fun contentAddressedStoreDeduplicatesAndCollects() {
        val store = ContentAddressedStore()
        val first = store.put("hello")
        val second = store.put("hello")
        assertEquals(first, second)
        assertEquals(1, store.size())
        assertEquals(1, store.deduplicatedCount())
        assertTrue(store.verify(first))
        val other = store.put("world")
        assertEquals(1, store.collectGarbage(setOf(first)))
        assertNull(store.get(other))
    }

    @Test
    fun engineReusesUnchangedScreensAcrossRuns() {
        var generations = 0
        val engine =
            IncrementalEngine(
                generator =
                    ScreenGenerator { _, screenId, target ->
                        generations++
                        listOf(MtGeneratedFile(screenId + "." + target.name, "content-" + screenId))
                    },
                generatorVersion = "1",
            )
        val targets = listOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER)
        val first = engine.run(document(), targets)
        assertEquals(4, generations)
        assertTrue(first.outputs.none { it.fromCache })
        val second = engine.run(document(), targets)
        assertEquals(4, generations)
        assertTrue(second.outputs.all { it.fromCache })
        assertTrue(second.plan.isNoOp())
        val third = engine.run(document(title = "Changed"), targets)
        assertEquals(6, generations)
        assertTrue(third.forTarget(MtTarget.COMPOSE_MP).first { it.screenId == "about" }.fromCache)
        assertFalse(third.forTarget(MtTarget.COMPOSE_MP).first { it.screenId == "home" }.fromCache)
        val fourth = engine.run(document(title = "Changed", themeColor = 99), targets)
        assertEquals(10, generations)
        assertTrue(fourth.outputs.none { it.fromCache })
    }

    @Test
    fun nodeDiffClassifiesChanges() {
        val before =
            MtNode(
                MtId("root"),
                "Column",
                children = listOf(textNode("a", "hi")),
            )
        val after =
            MtNode(
                MtId("root"),
                "Column",
                children =
                    listOf(
                        MtNode(
                            MtId("a"),
                            "Text",
                            listOf(
                                MtProp("text", MtValue.Text("bye")),
                                MtProp("color", MtValue.Color(1)),
                            ),
                        ),
                        textNode("b", "new"),
                    ),
            )
        val diff = diffNodes(before, after)
        assertEquals(setOf("b"), diff.addedNodeIds)
        assertTrue("a" in diff.modifiedNodeIds)
        assertTrue(ChangeCategory.TEXT in diff.categories)
        assertTrue(ChangeCategory.STYLE in diff.categories)
        assertTrue(ChangeCategory.STRUCTURE in diff.categories)
    }

    @Test
    fun statisticsAndBudgets() {
        val stats = sampleStats(listOf(10.0, 12.0, 11.0, 13.0, 100.0))
        assertEquals(5, stats.count)
        assertEquals(12.0, stats.median, 0.001)
        assertEquals(100.0, stats.p95, 0.001)
        val budget = PerfBudget("gen", 50.0)
        assertEquals(BudgetStatus.WITHIN, budget.classify(10.0))
        assertEquals(BudgetStatus.WARNING, budget.classify(45.0))
        assertEquals(BudgetStatus.EXCEEDED, budget.classify(60.0))
        assertEquals(RegressionVerdict.REGRESSED, regressionVerdict(100.0, 130.0))
        assertEquals(RegressionVerdict.STABLE, regressionVerdict(100.0, 105.0))
        assertEquals(RegressionVerdict.IMPROVED, regressionVerdict(100.0, 70.0))
        assertEquals(RegressionVerdict.NO_BASELINE, regressionVerdict(null, 10.0))
    }

    @Test
    fun benchmarkWithScriptedClock() {
        var now = 0L
        var calls = 0
        val result =
            benchmark(
                name = "op",
                warmupRuns = 1,
                measuredRuns = 3,
                nanoClock = { now },
            ) {
                calls++
                now += 2_000_000
            }
        assertEquals(4, calls)
        assertEquals(2.0, result.stats.median, 0.001)
        assertEquals(BudgetStatus.WITHIN, result.against(PerfBudget("op", 10.0)).status)
    }

    @Test
    fun fingerprintAndManifestPersistenceRoundTrip() {
        val fingerprint = Fingerprinter.fingerprint(document())
        val restored = deserializeFingerprint(fingerprint.serialize())
        assertNotNull(restored)
        assertEquals(fingerprint.documentHash, restored.documentHash)
        assertEquals(fingerprint.units.keys, restored.units.keys)
        assertNull(deserializeFingerprint("garbage"))
        val manifest =
            CacheManifest(
                entries = listOf(CacheManifestEntry("k1", "abc", 10, 5)),
                generatorVersion = "1",
            )
        val restoredManifest = deserializeCacheManifest(manifest.serialize())
        assertNotNull(restoredManifest)
        assertEquals(1, restoredManifest.entries.size)
        assertNull(deserializeCacheManifest(manifest.serialize().replace("abc", "xyz")))
        assertTrue(manifestEntriesToKeep(manifest, "2", setOf("k1")).isEmpty())
        assertEquals(1, manifestEntriesToKeep(manifest, "1", setOf("k1")).size)
    }

    @Test
    fun debouncerAndParallelEstimate() {
        val debouncer = EditDebouncer(quietMillis = 250, maxWaitMillis = 1000)
        debouncer.record("screen:home", 0)
        debouncer.record("screen:about", 100)
        assertFalse(debouncer.shouldFlush(200))
        assertTrue(debouncer.shouldFlush(400))
        assertEquals(setOf("screen:home", "screen:about"), debouncer.drain())
        val before = Fingerprinter.fingerprint(document())
        val plan = planRebuild(null, before)
        val estimate = estimateParallel(plan, perUnitMillis = 10.0, workers = 4)
        assertTrue(estimate.parallelMillis <= estimate.sequentialMillis)
        assertTrue(estimatedSpeedup(plan, 10.0) > 0.0)
    }

    @Test
    fun failureCacheCooldown() {
        var now = 0L
        val failures = FailureCache(cooldownMillis = 1000, clock = { now })
        failures.record("screen:home", "boom")
        assertTrue(failures.shouldSkip("screen:home"))
        now = 2000
        assertFalse(failures.shouldSkip("screen:home"))
        assertEquals(1, failures.failureCount("screen:home"))
        failures.clear("screen:home")
        assertEquals(0, failures.failureCount("screen:home"))
    }
}
