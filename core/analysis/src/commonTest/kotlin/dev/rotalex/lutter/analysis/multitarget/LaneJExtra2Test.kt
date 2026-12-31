package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for replay, impact, catalog and API docs helpers.
 */
class LaneJExtra2Test {
    private fun preview(): ProtoPreview {
        val graph =
            ProtoGraph(
                documentId = "d",
                name = "flow",
                screens =
                    listOf(
                        ProtoScreenNode("a", "A", "/a", isEntry = true),
                        ProtoScreenNode("b", "B", "/b"),
                        ProtoScreenNode("c", "C", "/c"),
                    ),
                edges =
                    listOf(
                        ProtoEdge("e1", "a", "b"),
                        ProtoEdge("e2", "b", "c"),
                        ProtoEdge("e3", "c", "a", mode = ProtoNavMode.RESET_TO),
                    ),
                variables = listOf(ProtoVariable("n", ProtoValue.Number(0.0))),
                entryScreenId = "a",
            )
        return ProtoPreview(graph)
    }

    @Test
    fun fuzzWalkIsDeterministicPerSeed() {
        val first = fuzzWalk(preview(), seed = 42, steps = 50)
        val second = fuzzWalk(preview(), seed = 42, steps = 50)
        assertEquals(first.events.map { it.describe() }, second.events.map { it.describe() })
        assertEquals(first.finalState.currentScreenId(), second.finalState.currentScreenId())
        assertTrue(first.visitedScreens.size >= 2)
        val replayed = replayEvents(preview(), first.events)
        assertEquals(first.finalState.currentScreenId(), replayed.currentScreenId())
    }

    @Test
    fun eventScriptSerializationRoundTrips() {
        val events =
            listOf(
                ProtoEvent.FireEdge("e1"),
                ProtoEvent.SetVariable("n", ProtoValue.Number(3.0)),
                ProtoEvent.OpenRoute("/b?x=1"),
                ProtoEvent.Back,
                ProtoEvent.AdvanceTime(250),
            )
        val parsed = parseEvents(serializeEvents(events))
        assertEquals(events.map { it.describe() }, parsed.map { it.describe() })
    }

    @Test
    fun scriptComparisonAndMinimization() {
        val divergence =
            compareScripts(
                preview(),
                listOf(ProtoEvent.FireEdge("e1")),
                listOf(ProtoEvent.GoTo("c")),
            )
        assertFalse(divergence.identical())
        assertEquals(0, divergence.firstDivergingStep)
        val script =
            listOf(
                ProtoEvent.SetVariable("n", ProtoValue.Number(1.0)),
                ProtoEvent.FireEdge("e1"),
                ProtoEvent.SetVariable("n", ProtoValue.Number(2.0)),
                ProtoEvent.FireEdge("e2"),
            )
        val minimized =
            minimizeScript(script) { candidate ->
                replayEvents(preview(), candidate).currentScreenId() == "c"
            }
        assertEquals(2, minimized.size)
    }

    @Test
    fun outputDiffAndGoldenCheck() {
        val old = MtGeneratedFile("Main.kt", "a\nb\nc")
        val new = MtGeneratedFile("Main.kt", "a\nx\nc\nd")
        val diff = diffGeneratedFile(old, new)
        assertEquals(2, diff.unchangedLines)
        assertEquals(2, diff.addedLines)
        assertEquals(1, diff.removedLines)
        assertTrue(diffGeneratedFile(old, old).isIdentical())
        val checks = checkGolden(listOf(new), mapOf("Main.kt" to "a\nx\nc\nd", "Missing.kt" to "z"))
        assertTrue(checks.first { it.path == "Main.kt" }.matches)
        assertFalse(checks.first { it.path == "Missing.kt" }.matches)
        val setDiff = diffGeneratedSets(listOf(old), listOf(new, MtGeneratedFile("New.kt", "n")))
        assertEquals(2, setDiff.size)
    }

    @Test
    fun catalogSearchRankingAndPolicy() {
        val registry = PluginRegistry()
        registry.add(
            PluginManifest(
                id = "dev.example.charts",
                name = "Charts",
                version = SemVer(1, 0, 0),
                publisher = "example",
                description = "Chart nodes",
                capabilities = setOf(PluginCapability.CUSTOM_NODE_KIND),
                targets = setOf(MtTarget.FLUTTER),
                contributions = listOf(PluginContribution(ContributionKind.NODE_KIND, "chart")),
                entryPoint = "Main",
                license = "MIT",
            ),
        )
        registry.add(
            PluginManifest(
                id = "dev.example.maps",
                name = "Maps",
                version = SemVer(1, 0, 0),
                publisher = "example",
                description = "Map nodes",
                capabilities = setOf(PluginCapability.NETWORK),
                targets = setOf(MtTarget.COMPOSE_MP),
                contributions = listOf(PluginContribution(ContributionKind.NODE_KIND, "map")),
                entryPoint = "Main",
                license = "MIT",
            ),
        )
        val hits = searchCatalog(registry, PluginQuery(text = "chart"))
        assertEquals(1, hits.size)
        assertEquals("dev.example.charts", hits.first().manifest.id)
        val flutter = searchCatalog(registry, PluginQuery(target = MtTarget.FLUTTER))
        assertEquals(1, flutter.size)
        val policy = UpdatePolicy()
        val patch = PluginUpdate("p", SemVer(1, 0, 0), SemVer(1, 0, 1), emptySet(), false)
        assertEquals(UpdateAction.AUTO, policy.classify(patch))
        val risky = PluginUpdate("p", SemVer(1, 0, 0), SemVer(1, 1, 0), setOf(PluginCapability.NETWORK), false)
        assertEquals(UpdateAction.NEEDS_CONSENT, policy.classify(risky))
        assertTrue(pluginHealthScore(hits.first().manifest, TrustLevel.VERIFIED, SemVer(1, 0, 0), null) > 50)
        assertEquals(1, recommendPlugins(registry, setOf(MtTarget.FLUTTER), SemVer(1, 0, 0)).size)
    }

    @Test
    fun apiSurfaceBuilderAndReference() {
        val surface =
            ApiSurfaceBuilder("core", SemVer(1, 0, 0))
                .clazz("dev.example.Widget")
                .function(
                    "dev.example.render",
                    listOf(ApiParameter("document", "MtDocument")),
                    returnType = "String",
                ).enum("dev.example.Target", listOf("FLUTTER", "COMPOSE"))
                .property("dev.example.version", "String")
                .build()
        assertEquals(6, surface.publicDeclarations().size)
        val reference = surface.toReferenceMarkdown()
        assertTrue(reference.contains("core API 1.0.0"))
        assertTrue(reference.contains("render"))
        assertTrue(surface.readyToFreeze())
        assertEquals(6, surface.stabilitySummary()[ApiStability.STABLE])
    }
}
