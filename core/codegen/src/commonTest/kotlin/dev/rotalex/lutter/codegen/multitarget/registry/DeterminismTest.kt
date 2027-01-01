package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Fingerprints, byte identity and determinism verification.
 */
class DeterminismTest {
    @Test
    fun sha256KnownVectors() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            MtFingerprints.sha256Hex(""),
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            MtFingerprints.sha256Hex("abc"),
        )
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            MtFingerprints.sha256Hex(
                "abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq",
            ),
        )
        assertEquals(32, MtFingerprints.sha256(ByteArray(0)).size)
        assertEquals(12, MtFingerprints.shortFingerprint("abc").length)
    }

    @Test
    fun utf8Encoding() {
        assertEquals(listOf(0x61.toByte()), MtFingerprints.utf8("a").toList())
        assertEquals(
            listOf(0xC3.toByte(), 0xB1.toByte()),
            MtFingerprints.utf8("\u00F1").toList(),
        )
        assertEquals(
            listOf(0xE2.toByte(), 0x82.toByte(), 0xAC.toByte()),
            MtFingerprints.utf8("\u20AC").toList(),
        )
        assertEquals(4, MtFingerprints.utf8("\uD83D\uDE00").size)
        assertNotEquals(
            MtFingerprints.sha256Hex("caf\u00E9"),
            MtFingerprints.sha256Hex("cafe"),
        )
    }

    @Test
    fun realBackendsAreDeterministic() {
        val report =
            MtDeterminism.verify(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                runs = 3,
            )
        assertTrue(
            report.isDeterministic,
            MtReportRendering.determinismText(report),
        )
        assertEquals(3, report.runs)
        assertEquals(1, report.fingerprints.distinct().size)
        assertTrue(report.unstableTargets.isEmpty())
        assertNull(report.difference)
        assertEquals(MtTarget.entries.toSet(), report.targetFingerprints.keys)
        assertTrue(report.summaryLine().contains("deterministic=true"))
    }

    @Test
    fun probeDocumentIsDeterministicAcrossTargets() {
        val report =
            MtDeterminism.verify(
                MtBackendRegistry.defaults(),
                MtCapabilityProbe.document(),
                runs = 2,
            )
        assertTrue(
            report.isDeterministic,
            MtReportRendering.determinismText(report),
        )
    }

    @Test
    fun unstableBackendIsCaught() {
        val registry =
            RegistryFixtures
                .fakeRegistry()
                .register(
                    RegistryFixtures.UnstableBackend(MtTarget.REACT_WEB),
                    replace = true,
                )
        val report =
            MtDeterminism.verify(
                registry,
                RegistryFixtures.shopDocument(),
                runs = 3,
            )
        assertFalse(report.isDeterministic)
        assertEquals(listOf(MtTarget.REACT_WEB), report.unstableTargets)
        val difference = report.difference
        assertNotNull(difference)
        assertEquals(MtTarget.REACT_WEB, difference.target)
        assertEquals("out.txt", difference.path)
        assertTrue(difference.description.contains("line 2"))
        assertTrue(difference.firstExcerpt.contains("call 1"))
        assertTrue(difference.secondExcerpt.contains("call 2"))
        val text = MtReportRendering.determinismText(report)
        assertTrue(text.contains("First difference"))
        assertTrue(text.contains("unstable=react-web"))
    }

    @Test
    fun verifyRequiresTwoRuns() {
        assertFailsWith<IllegalArgumentException> {
            MtDeterminism.verify(
                RegistryFixtures.fakeRegistry(),
                RegistryFixtures.shopDocument(),
                runs = 1,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            MtDeterminism.compare(emptyList())
        }
    }

    @Test
    fun bundleFingerprintsDistinguishDocuments() {
        val registry = MtBackendRegistry.defaults()
        val shop =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
            )
        val empty =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.emptyDocument(),
            )
        assertNotEquals(
            MtBundleFingerprints.fingerprint(shop),
            MtBundleFingerprints.fingerprint(empty),
        )
        assertFalse(MtBundleFingerprints.identical(shop, empty))
        val shopAgain =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
            )
        assertTrue(MtBundleFingerprints.identical(shop, shopAgain))
        assertEquals(
            MtBundleFingerprints.fingerprint(shop),
            MtBundleFingerprints.fingerprint(shopAgain),
        )
        val perTarget = MtBundleFingerprints.targetFingerprints(shop)
        assertEquals(7, perTarget.size)
        assertEquals(7, perTarget.values.distinct().size)
        assertNull(MtDeterminism.firstDifference(shop, shopAgain))
        val difference = MtDeterminism.firstDifference(shop, empty)
        assertNotNull(difference)
    }

    @Test
    fun canonicalFormIsOrderSensitive() {
        val registry = RegistryFixtures.fakeRegistry()
        val document = RegistryFixtures.shopDocument()
        val forward =
            MtMultiTargetGenerator.generate(
                registry,
                document,
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val reversedInput =
            MtMultiTargetGenerator.generate(
                registry,
                document,
                MtMultiTargetOptions(targets = listOf(MtTarget.SWIFTUI, MtTarget.FLUTTER)),
            )
        assertTrue(MtBundleFingerprints.identical(forward, reversedInput))
        val canonical = MtBundleFingerprints.canonicalForm(forward)
        assertTrue(canonical.contains("target[7]=flutter"))
        assertTrue(canonical.indexOf("flutter") < canonical.indexOf("swiftui"))
    }

    @Test
    fun pipelineAnalysisIsCoherent() {
        val analysis =
            MtRegistryPipeline.analyze(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        assertEquals(7, analysis.bundle.completed.size)
        assertEquals(analysis.bundle.document.name, analysis.consistency.documentName)
        assertEquals(analysis.bundle.document.name, analysis.capabilities.documentName)
        assertEquals(analysis.bundle.document.name, analysis.exportPlan.documentName)
        assertEquals(
            MtBundleFingerprints.fingerprint(analysis.bundle),
            analysis.fingerprint,
        )
        assertTrue(analysis.summaryText().contains("fingerprint="))
        assertTrue(analysis.allDiagnostics().isNotEmpty() || analysis.errors().isEmpty())
    }

    @Test
    fun pipelineWithDeterminism() {
        val (analysis, determinism) =
            MtRegistryPipeline.analyzeWithDeterminism(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                runs = 2,
            )
        assertTrue(determinism.isDeterministic)
        assertEquals(
            determinism.fingerprints.first(),
            analysis.fingerprint,
        )
    }

    @Test
    fun registryTextRendering() {
        val complete = MtReportRendering.registryText(MtBackendRegistry.defaults())
        assertTrue(complete.contains("[ok] flutter"))
        assertTrue(complete.contains("backends=7/7"))
        val partial = MtReportRendering.registryText(MtBackendRegistry.empty())
        assertTrue(partial.contains("[--] flutter"))
        assertTrue(partial.contains("backends=0/7"))
    }
}
