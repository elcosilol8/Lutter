package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for plugin manifests, trust, sandbox and resolution.
 */
class PluginTest {
    private fun manifest(
        id: String = "dev.example.charts",
        version: String = "1.2.0",
        capabilities: Set<PluginCapability> =
            setOf(
                PluginCapability.READ_DOCUMENT,
                PluginCapability.CUSTOM_NODE_KIND,
            ),
        dependencies: List<PluginDependency> = emptyList(),
    ): PluginManifest =
        PluginManifest(
            id = id,
            name = "Charts",
            version = SemVer.parseOrThrow(version),
            publisher = "example",
            description = "Chart nodes",
            hostApiRange = "^1.0.0",
            capabilities = capabilities,
            contributions = listOf(PluginContribution(ContributionKind.NODE_KIND, "chart")),
            dependencies = dependencies,
            targets = setOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER),
            entryPoint = "ChartsPlugin",
            license = "MIT",
        )

    @Test
    fun manifestValidation() {
        assertTrue(validateManifest(manifest()).none { it.isBlocking() })
        val bad = manifest(id = "Bad ID!").copy(name = "", hostApiRange = "not-a-range!!")
        val codes = validateManifest(bad).map { it.code }.toSet()
        assertTrue("PLUGIN_ID_INVALID" in codes)
        assertTrue("PLUGIN_NAME_MISSING" in codes)
        assertTrue(manifest().hasValidId())
        assertTrue(manifest().supportsHost(SemVer(1, 5, 0)))
        assertFalse(manifest().supportsHost(SemVer(2, 0, 0)))
    }

    @Test
    fun manifestJsonRoundTrip() {
        val original =
            manifest(
                dependencies = listOf(PluginDependency("dev.example.core", "^1.0.0")),
            )
        val json = original.toJson()
        val parsed = parsePluginManifest(json)
        assertTrue(parsed.isOk(), parsed.diagnostics.joinToString { it.message })
        val restored = parsed.manifest
        assertNotNull(restored)
        assertEquals(original.id, restored.id)
        assertEquals(original.version, restored.version)
        assertEquals(original.capabilities, restored.capabilities)
        assertEquals(original.targets, restored.targets)
        assertEquals(1, restored.dependencies.size)
        assertEquals(original.hash(), restored.hash())
    }

    @Test
    fun manifestJsonRejectsMalformedInput() {
        val broken = parsePluginManifest("{not json")
        assertNull(broken.manifest)
        assertTrue(broken.diagnostics.any { it.isBlocking() })
        val unknownCapability =
            parsePluginManifest(
                """{"id":"a.b","name":"B","version":"1.0.0","publisher":"p","capabilities":["TELEPORT"]}""",
            )
        assertTrue(unknownCapability.diagnostics.any { it.code == "PLUGIN_CAPABILITY_UNKNOWN" })
    }

    @Test
    fun jsonParserHandlesEscapesAndNesting() {
        val parsed = JsonParser("""{"a":[1,2.5,true,null,"x\né"],"b":{"c":"d"}}""").parse()
        assertTrue(parsed.isOk())
        val root = parsed.value!!.asObject()
        assertEquals(5, root["a"]!!.asArray().size)
        assertEquals("d", root["b"]!!.asObject()["c"]!!.asString())
        val roundTrip = JsonParser(parsed.value.toJson(pretty = true)).parse()
        assertTrue(roundTrip.isOk())
        assertFalse(JsonParser("[1,]").parse().isOk())
        assertFalse(JsonParser("{} extra").parse().isOk())
    }

    @Test
    fun signingAndVerification() {
        val key = SigningKey("key-1", "publisher-secret")
        val store = TrustStore()
        store.registerPublisher("example", TrustLevel.VERIFIED, key)
        val pkg = signPackage(manifest(), "payload-bytes", key, atMillis = 100)
        val verification = verifyPackage(pkg, "payload-bytes", store)
        assertTrue(verification.signatureValid)
        assertTrue(verification.payloadHashValid)
        assertEquals(TrustLevel.VERIFIED, verification.trustLevel)
        assertTrue(verification.acceptable(TrustLevel.COMMUNITY))
        val tampered = verifyPackage(pkg, "evil-bytes", store)
        assertFalse(tampered.payloadHashValid)
        assertFalse(tampered.acceptable(TrustLevel.UNTRUSTED))
        val wrongKey = signPackage(manifest(), "payload-bytes", SigningKey("key-1", "other-secret"))
        assertFalse(verifyPackage(wrongKey, "payload-bytes", store).signatureValid)
    }

    @Test
    fun revocationBlocksInstall() {
        val key = SigningKey("key-1", "secret")
        val store = TrustStore()
        store.registerPublisher("example", TrustLevel.VERIFIED, key)
        val pkg = signPackage(manifest(version = "1.0.0"), "payload", key)
        store.revoke(Revocation("dev.example.charts", "compromised", appliesToVersionsBelow = SemVer(1, 1, 0)))
        val verification = verifyPackage(pkg, "payload", store)
        assertEquals(1, verification.revocations.size)
        assertFalse(verification.acceptable(TrustLevel.UNTRUSTED))
        val fixed = signPackage(manifest(version = "1.2.0"), "payload", key)
        assertTrue(verifyPackage(fixed, "payload", store).revocations.isEmpty())
    }

    @Test
    fun permissionPolicyDecisions() {
        val policy =
            PermissionPolicy(
                organizationCeiling = PluginCapability.entries.toSet() - PluginCapability.EXECUTE_PROCESS,
            )
        assertEquals(
            GrantState.GRANTED,
            policy.effectiveGrant(PluginCapability.READ_DOCUMENT, TrustLevel.COMMUNITY),
        )
        assertEquals(
            GrantState.DENIED,
            policy.effectiveGrant(PluginCapability.EXECUTE_PROCESS, TrustLevel.FIRST_PARTY),
        )
        assertEquals(
            GrantState.ASK,
            policy.effectiveGrant(PluginCapability.NETWORK, TrustLevel.VERIFIED),
        )
        val decided = policy.decide(PluginCapability.NETWORK, GrantState.GRANTED)
        assertEquals(GrantState.GRANTED, decided.effectiveGrant(PluginCapability.NETWORK, TrustLevel.COMMUNITY))
    }

    @Test
    fun installDecisionCombinesTrustRiskAndCapabilities() {
        val key = SigningKey("key-1", "secret")
        val store = TrustStore()
        store.registerPublisher("example", TrustLevel.COMMUNITY, key)
        val risky =
            manifest(
                capabilities = setOf(PluginCapability.NETWORK, PluginCapability.EXECUTE_PROCESS),
            )
        val pkg = signPackage(risky, "payload", key)
        val verification = verifyPackage(pkg, "payload", store)
        val decision = decideInstall(pkg, verification, PermissionPolicy(maxRiskScore = 10))
        assertFalse(decision.allowed)
        assertTrue(decision.reasons.any { it.contains("risk") })
        assertTrue(PluginCapability.EXECUTE_PROCESS in decision.denied)
        val safe = signPackage(manifest(), "payload", key)
        val safeDecision = decideInstall(safe, verifyPackage(safe, "payload", store), PermissionPolicy())
        assertTrue(safeDecision.allowed)
        assertTrue(permissionPrompt(manifest(), TrustLevel.COMMUNITY).render().contains("Charts"))
    }

    @Test
    fun sandboxPathAndUrlGuards() {
        assertEquals("a/b.txt", normalizeSandboxPath("a/./b.txt"))
        assertEquals("b.txt", normalizeSandboxPath("a/../b.txt"))
        assertNull(normalizeSandboxPath("../escape.txt"))
        assertNull(normalizeSandboxPath("/absolute.txt"))
        assertTrue(pathAllowed("assets/icon.png", listOf("assets")))
        assertFalse(pathAllowed("assets/../secret.txt", listOf("assets")))
        assertTrue(urlAllowed("https://api.example.com/data", listOf(".example.com")))
        assertFalse(urlAllowed("https://evil.com/data", listOf(".example.com")))
        assertFalse(urlAllowed("http://api.example.com/data", listOf(".example.com")))
        assertEquals("api.example.com", urlHost("https://user@api.example.com:443/x"))
    }

    @Test
    fun sandboxEnforcesCapabilitiesAndQuotas() {
        val plugin =
            manifest(
                capabilities =
                    setOf(
                        PluginCapability.READ_FILES,
                        PluginCapability.WRITE_FILES,
                        PluginCapability.NETWORK,
                    ),
            ).copy(
                limits = PluginLimits(maxFileBytes = 100, maxNetworkBytes = 50, maxCpuMillis = 1000),
            )
        val sandbox =
            buildSandbox(
                manifest = plugin,
                trust = TrustLevel.VERIFIED,
                policy =
                    PermissionPolicy(
                        grants =
                            mapOf(
                                PluginCapability.READ_FILES to GrantState.GRANTED,
                                PluginCapability.WRITE_FILES to GrantState.GRANTED,
                                PluginCapability.NETWORK to GrantState.GRANTED,
                            ),
                    ),
                allowedPathPrefixes = listOf("assets", "out"),
                allowedHosts = listOf("api.example.com"),
            )
        assertTrue(sandbox.checkReadFile("assets/a.png", 10).allowed)
        assertFalse(sandbox.checkReadFile("private/keys.txt").allowed)
        assertTrue(sandbox.checkWriteFile("out/result.txt", 50).allowed)
        assertFalse(sandbox.checkWriteFile("out/big.txt", 100).allowed)
        assertTrue(sandbox.checkNetwork("https://api.example.com/x", 10).allowed)
        assertFalse(sandbox.checkNetwork("https://tracker.example.net/x").allowed)
        assertFalse(sandbox.checkCapability(PluginCapability.EXECUTE_PROCESS).allowed)
        assertTrue(sandbox.auditLog.denials().isNotEmpty())
        assertTrue(sandbox.reportCpu(2000).allowed.not())
        assertTrue(sandbox.isTerminated())
        assertFalse(sandbox.checkReadFile("assets/a.png").allowed)
    }

    @Test
    fun resolverPicksHighestSatisfyingAndOrdersInstall() {
        val registry = PluginRegistry()
        registry.add(manifest(id = "dev.example.core", version = "1.0.0"))
        registry.add(manifest(id = "dev.example.core", version = "1.4.0"))
        registry.add(manifest(id = "dev.example.core", version = "2.0.0"))
        registry.add(
            manifest(
                id = "dev.example.charts",
                version = "1.0.0",
                dependencies = listOf(PluginDependency("dev.example.core", "^1.0.0")),
            ),
        )
        val result =
            PluginResolver.resolve(
                roots = listOf(PluginDependency("dev.example.charts", "^1.0.0")),
                registry = registry,
                hostApi = SemVer(1, 2, 0),
            )
        assertTrue(result.isOk(), result.diagnostics.joinToString { it.message })
        assertEquals(SemVer(1, 4, 0), result.selected["dev.example.core"]?.version)
        assertTrue(result.installOrder.indexOf("dev.example.core") < result.installOrder.indexOf("dev.example.charts"))
    }

    @Test
    fun resolverReportsConflictsAndCycles() {
        val registry = PluginRegistry()
        registry.add(
            manifest(id = "a.plugin", version = "1.0.0", dependencies = listOf(PluginDependency("b.plugin", "^1.0.0"))),
        )
        registry.add(
            manifest(id = "b.plugin", version = "1.0.0", dependencies = listOf(PluginDependency("a.plugin", "^1.0.0"))),
        )
        val cyclic =
            PluginResolver.resolve(
                listOf(PluginDependency("a.plugin", "^1.0.0")),
                registry,
                SemVer(1, 0, 0),
            )
        assertFalse(cyclic.isOk())
        assertTrue(cyclic.diagnostics.any { it.code == "PLUGIN_DEPENDENCY_CYCLE" })
        val missing =
            PluginResolver.resolve(
                listOf(PluginDependency("ghost.plugin", "^1.0.0")),
                registry,
                SemVer(1, 0, 0),
            )
        assertFalse(missing.isOk())
        val optional =
            PluginResolver.resolve(
                listOf(PluginDependency("ghost.plugin", "^1.0.0", optional = true)),
                registry,
                SemVer(1, 0, 0),
            )
        assertTrue(optional.isOk())
    }

    @Test
    fun updatesFlagCapabilityGrowth() {
        val registry = PluginRegistry()
        registry.add(manifest(version = "1.2.0"))
        registry.add(
            manifest(
                version = "1.3.0",
                capabilities =
                    setOf(
                        PluginCapability.READ_DOCUMENT,
                        PluginCapability.CUSTOM_NODE_KIND,
                        PluginCapability.NETWORK,
                    ),
            ),
        )
        val updates =
            findUpdates(
                installed = mapOf("dev.example.charts" to manifest(version = "1.2.0")),
                registry = registry,
                hostApi = SemVer(1, 0, 0),
            )
        assertEquals(1, updates.size)
        assertEquals(setOf(PluginCapability.NETWORK), updates.first().newCapabilities)
        assertTrue(updates.first().needsConsent())
    }

    @Test
    fun lockfileRoundTripAndVerification() {
        val key = SigningKey("key-1", "secret")
        val pkg = signPackage(manifest(), "payload", key)
        val lockfile = buildLockfile(SemVer(1, 0, 0), listOf(pkg))
        val parsed = parseLockfile(lockfile.serialize())
        assertNotNull(parsed)
        assertEquals(lockfile.entries, parsed.entries)
        assertTrue(parsed.verify(listOf(pkg)).none { it.isBlocking() })
        val tampered = pkg.copy(payloadHash = "0".repeat(64))
        assertTrue(parsed.verify(listOf(tampered)).any { it.code == "PLUGIN_LOCK_PAYLOAD_HASH" })
        assertTrue(parsed.verify(emptyList()).any { it.code == "PLUGIN_LOCK_MISSING" })
    }

    @Test
    fun contributionCollisionsAndEcosystemReport() {
        val first = manifest(id = "a.plugin")
        val second = manifest(id = "b.plugin")
        val collisions = contributionCollisions(listOf(first, second))
        assertEquals(1, collisions.size)
        val registry = PluginRegistry()
        registry.add(first)
        registry.add(second)
        val report = ecosystemReport(registry)
        assertEquals(2, report.pluginCount)
        assertTrue(report.toMarkdown().contains("Plugin ecosystem"))
        val compatibility = checkPluginCompatibility(listOf(first), SemVer(2, 0, 0))
        assertFalse(compatibility.isCompatible())
    }
}
