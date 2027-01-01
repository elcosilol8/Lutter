package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for watch planning, key rotation, evidence and change impact.
 */
class LaneJExtra3Test {
    private fun fingerprint(): DocumentFingerprint {
        val document =
            MtDocument(
                id = MtId("doc"),
                name = "App",
                screens =
                    listOf(
                        MtScreen(MtId("home"), "Home", MtNode(MtId("root"), "Column"), "/home"),
                        MtScreen(MtId("about"), "About", MtNode(MtId("root2"), "Column"), "/about"),
                    ),
            )
        return Fingerprinter.fingerprint(document)
    }

    @Test
    fun watchCoalescingAndDecision() {
        val changes =
            listOf(
                FileChange("src/screens/home.json", FileChangeKind.MODIFIED, 1),
                FileChange("src/screens/home.json", FileChangeKind.MODIFIED, 2),
                FileChange("tmp/scratch.json", FileChangeKind.CREATED, 3),
                FileChange("tmp/scratch.json", FileChangeKind.DELETED, 4),
                FileChange("notes.txt", FileChangeKind.MODIFIED, 5),
            )
        val coalesced = coalesceChanges(changes)
        assertEquals(2, coalesced.size)
        val decision = decideWatchRebuild(changes, fingerprint())
        assertFalse(decision.fullRebuild)
        assertTrue("screen:home" in decision.unitsToRebuild)
        assertFalse("screen:about" in decision.unitsToRebuild)
        assertEquals(listOf("notes.txt"), decision.ignoredPaths)
        val full =
            decideWatchRebuild(
                listOf(FileChange("document.json", FileChangeKind.MODIFIED, 1)),
                fingerprint(),
            )
        assertTrue(full.fullRebuild)
    }

    @Test
    fun watchIgnoreRules() {
        val rules = WatchIgnoreRules(listOf("build/", "*.log", "!keep.log"))
        assertTrue(rules.isIgnored("build/output.txt"))
        assertTrue(rules.isIgnored("debug.log"))
        assertFalse(rules.isIgnored("keep.log"))
        assertFalse(rules.isIgnored("src/home.json"))
    }

    @Test
    fun keyRotationAndVouching() {
        val oldKey = SigningKey("key-1", "old-secret")
        val newKey = SigningKey("key-2", "new-secret")
        val store = TrustStore()
        store.registerPublisher("example", TrustLevel.VERIFIED, oldKey)
        val rotation = createKeyRotation("example", oldKey, newKey, atMillis = 100)
        assertTrue(verifyKeyRotation(rotation, "old-secret", "new-secret"))
        assertFalse(verifyKeyRotation(rotation, "wrong", "new-secret"))
        assertTrue(store.applyRotation(rotation, newKey, "old-secret"))
        assertEquals("key-2", store.publisher("example")?.keyId)
        assertTrue(store.isRevoked("key-1"))
        val voucherKey = SigningKey("voucher-key", "voucher-secret")
        store.registerPublisher("voucher", TrustLevel.FIRST_PARTY, voucherKey)
        val vouch = createVouch("voucher", "newcomer", TrustLevel.FIRST_PARTY, voucherKey)
        assertEquals(TrustLevel.VERIFIED, vouchedTrustLevel("newcomer", listOf(vouch), store))
    }

    @Test
    fun evidenceBundleAndReproducibility() {
        val bundle =
            EvidenceBundle(
                version = SemVer(1, 0, 0),
                items =
                    listOf(
                        evidenceFromContent("tests", "unit", "green", passed = true),
                        evidenceFromContent("api-freeze", "core", "hash", passed = true),
                        evidenceFromContent("changelog", "notes", "text", passed = true),
                    ),
            )
        val signed = signEvidence(bundle, "release-key")
        assertTrue(signed.allPassed())
        assertTrue(verifyEvidence(signed, "release-key").isEmpty())
        assertTrue(verifyEvidence(signed, "wrong-key").isNotEmpty())
        val incomplete = signEvidence(bundle.copy(items = bundle.items.drop(1)), "release-key")
        assertTrue(verifyEvidence(incomplete, "release-key").any { it.contains("missing") })
        val first = listOf(artifactFromContent("a.jar", "aaa"))
        val second = listOf(artifactFromContent("a.jar", "aaa"))
        assertTrue(checkReproducible(first, second).reproducible)
        val different = listOf(artifactFromContent("a.jar", "bbb"))
        assertFalse(checkReproducible(first, different).reproducible)
    }

    @Test
    fun changeImpactAcrossTargets() {
        val before =
            MtDocument(
                id = MtId("doc"),
                name = "App",
                screens = listOf(MtScreen(MtId("home"), "Home", MtNode(MtId("root"), "Column"), "/home")),
            )
        val after =
            before.copy(
                screens =
                    listOf(
                        MtScreen(
                            MtId("home"),
                            "Home",
                            MtNode(
                                MtId("root"),
                                "Column",
                                children = listOf(MtNode(MtId("label"), "Text")),
                            ),
                            "/home",
                        ),
                    ),
            )
        val impact =
            analyzeChangeImpact(
                before,
                after,
                listOf(MtTarget.COMPOSE_MP, MtTarget.HTML_CSS),
            )
        assertTrue(impact.affectedTargets().isNotEmpty())
        assertTrue(impact.toMarkdown().contains("Change impact"))
        val none = analyzeChangeImpact(before, before, listOf(MtTarget.COMPOSE_MP))
        assertTrue(none.perTarget.all { it.isUnaffected() })
    }
}
