package dev.rotalex.lutter.analysis.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Tests for graph diff and persistence, scheduling, audit and release train.
 */
class LaneJExtraTest {
    private fun graph(): ProtoGraph =
        ProtoGraph(
            documentId = "doc",
            name = "Flow",
            screens =
                listOf(
                    ProtoScreenNode("home", "Home", "/home", isEntry = true, nodeIds = listOf("btn")),
                    ProtoScreenNode("detail", "Detail", "/detail/{id}"),
                ),
            edges =
                listOf(
                    ProtoEdge(
                        id = "e1",
                        fromScreenId = "home",
                        toScreenId = "detail",
                        sourceNodeId = "btn",
                        guard = "count > 0",
                        label = "Open",
                    ),
                ),
            variables = listOf(ProtoVariable("count", ProtoValue.Number(1.0), persistent = true)),
            entryScreenId = "home",
        )

    @Test
    fun graphSerializationRoundTrips() {
        val original = graph()
        val restored = deserializeProtoGraph(original.serialize())
        assertNotNull(restored)
        assertEquals(original.screens.map { it.screenId }.toSet(), restored.screens.map { it.screenId }.toSet())
        assertEquals("count > 0", restored.edges.first().guard)
        assertEquals(ProtoValue.Number(1.0), restored.variables.first().initial)
        assertTrue(diffProtoGraphs(original, restored).isEmpty())
    }

    @Test
    fun graphDiffAndMergeAndRename() {
        val base = graph()
        val overlay =
            base.copy(
                screens = base.screens + ProtoScreenNode("extra", "Extra", "/extra"),
                edges = base.edges + ProtoEdge("e2", "detail", "extra"),
            )
        val diff = diffProtoGraphs(base, overlay)
        assertEquals(listOf("extra"), diff.addedScreens)
        assertEquals(listOf("e2"), diff.addedEdges)
        assertTrue(diff.summary().isNotEmpty())
        val merged = mergeProtoGraphs(base, overlay)
        assertEquals(3, merged.screens.size)
        val renamed = merged.renameScreen("extra", "bonus")
        assertNotNull(renamed.screen("bonus"))
        assertEquals("bonus", renamed.edges.first { it.id == "e2" }.toScreenId)
        assertEquals("home", accessibilityOrder(base).first())
    }

    @Test
    fun buildSchedulerRespectsDependenciesAndWorkers() {
        val tasks =
            listOf(
                BuildTask("a", 10.0),
                BuildTask("b", 10.0, setOf("a")),
                BuildTask("c", 10.0, setOf("a")),
                BuildTask("d", 5.0, setOf("b", "c")),
            )
        val single = BuildScheduler.schedule(tasks, workers = 1)
        assertEquals(35.0, single.makespanMillis(), 0.001)
        val parallel = BuildScheduler.schedule(tasks, workers = 2)
        assertEquals(25.0, parallel.makespanMillis(), 0.001)
        assertTrue(parallel.utilization() > 0.0)
        val assignmentD = parallel.assignments.first { it.unitId == "d" }
        val assignmentB = parallel.assignments.first { it.unitId == "b" }
        assertTrue(assignmentD.startMillis >= assignmentB.endMillis)
        assertTrue(BuildScheduler.recommendedWorkers(tasks) in 1..16)
        val sweep = BuildScheduler.sweepWorkers(tasks, listOf(1, 2, 4))
        assertTrue(sweep.getValue(4) <= sweep.getValue(1))
    }

    @Test
    fun durationHistoryEstimatesMedian() {
        val history = DurationHistory()
        assertEquals(9.0, history.estimate("screen", 9.0), 0.001)
        history.record("screen", 10.0)
        history.record("screen", 12.0)
        history.record("screen", 100.0)
        assertEquals(12.0, history.estimate("screen", 9.0), 0.001)
    }

    @Test
    fun pluginAuditAndCapabilityDiff() {
        val old =
            PluginManifest(
                id = "a.plugin",
                name = "A",
                version = SemVer(1, 0, 0),
                publisher = "pub",
                capabilities = setOf(PluginCapability.READ_DOCUMENT),
                contributions = listOf(PluginContribution(ContributionKind.COMMAND, "go")),
                entryPoint = "Main",
                license = "MIT",
            )
        val new =
            old.copy(
                version = SemVer(1, 1, 0),
                capabilities = setOf(PluginCapability.READ_DOCUMENT, PluginCapability.NETWORK),
            )
        val diff = capabilityDiff(old, new)
        assertEquals(setOf(PluginCapability.NETWORK), diff.added)
        assertTrue(diff.needsConsent())
        assertTrue(diff.lines().any { it.contains("network", ignoreCase = true) })
        val store = TrustStore()
        val findings =
            auditInstalledPlugins(
                manifests = listOf(new),
                hostApi = SemVer(2, 0, 0),
                policy = PermissionPolicy(),
                trustStore = store,
            )
        assertTrue(findings.any { it.message.contains("host API") })
        val usage = PluginUsage(capabilityCalls = mapOf(PluginCapability.READ_DOCUMENT to 3))
        assertEquals(setOf(PluginCapability.NETWORK), unusedCapabilities(new, usage))
        assertEquals(
            setOf(PluginCapability.READ_DOCUMENT),
            leastPrivilegeManifest(new, usage).capabilities,
        )
    }

    @Test
    fun denialClassification() {
        val log = AuditLog()
        log.record(AuditEvent(0, "p", "read:../secret", false, "path outside allowed roots"))
        log.record(AuditEvent(1, "p", "network:evil.com", false, "host not allowlisted"))
        log.record(AuditEvent(2, "p", "write:out/big", false, "file byte quota exceeded"))
        log.record(AuditEvent(3, "p", "read:assets/a", true))
        val report = classifyDenials(log)
        assertEquals(1, report.pathAttempts)
        assertEquals(1, report.networkAttempts)
        assertEquals(1, report.quotaDenials)
        assertEquals(3, report.total())
        assertFalse(report.looksLikeProbing())
        assertTrue(log.serialize().lines().size == 4)
    }

    @Test
    fun releaseTrainAndHotfixAndSkew() {
        val stops =
            planReleaseTrain(
                startVersion = SemVer(1, 2, 0),
                startDay = 0,
                cadenceDays = 30,
                stops = 3,
            )
        assertEquals(listOf(SemVer(1, 3, 0), SemVer(1, 4, 0), SemVer(1, 5, 0)), stops.map { it.version })
        assertEquals(7, stops.first().stabilizationDays())
        val assigned = assignCommitsToTrain(stops, listOf(1, 5, 40, 100))
        assertEquals(2, assigned[0].includedCommits)
        assertEquals(1, assigned[1].includedCommits)
        val hotfix =
            hotfixDecision(SemVer(1, 2, 0), ProtoSeverity.ERROR, affectsStable = true, workaroundExists = false)
        assertTrue(hotfix.needed)
        assertEquals(SemVer(1, 2, 1), hotfix.version)
        assertFalse(
            hotfixDecision(SemVer(1, 2, 0), ProtoSeverity.WARNING, true, false).needed,
        )
        val skew = versionSkew(mapOf("core" to SemVer(1, 5, 0), "editor" to SemVer(1, 3, 0)))
        assertEquals(1, skew.size)
        assertEquals("editor", skew.first().module)
    }

    @Test
    fun compatibilityPromise() {
        val previous =
            ApiSurface(
                "core",
                SemVer(1, 0, 0),
                listOf(ApiDeclaration("dev.example.a", ApiDeclKind.FUNCTION, returnType = "Unit")),
            )
        val compatible =
            ApiSurface(
                "core",
                SemVer(1, 1, 0),
                listOf(
                    ApiDeclaration("dev.example.a", ApiDeclKind.FUNCTION, returnType = "Unit"),
                    ApiDeclaration("dev.example.b", ApiDeclKind.FUNCTION, returnType = "Unit"),
                ),
            )
        assertTrue(compatibilityPromiseKept(previous, compatible, BumpKind.MINOR))
        val breaking = ApiSurface("core", SemVer(1, 1, 0), emptyList())
        assertFalse(compatibilityPromiseKept(previous, breaking, BumpKind.MINOR))
    }
}
