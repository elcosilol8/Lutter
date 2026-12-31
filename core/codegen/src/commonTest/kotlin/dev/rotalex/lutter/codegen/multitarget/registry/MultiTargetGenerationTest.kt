package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Multi-target generation over real and fake backends.
 */
class MultiTargetGenerationTest {
    @Test
    fun realBackendsGenerateEveryTarget() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        assertEquals(MtTarget.entries, bundle.targets)
        assertEquals(7, bundle.completed.size)
        assertTrue(bundle.failed.isEmpty())
        for (outcome in bundle.completed) {
            assertTrue(
                outcome.files.isNotEmpty(),
                "no files for " + outcome.target.slug,
            )
            assertTrue(outcome.files.all { it.path.isNotBlank() })
            assertTrue(outcome.files.all { it.content.isNotEmpty() })
        }
        assertTrue(bundle.totalFiles >= 7)
        assertTrue(bundle.totalLines > 0)
        assertTrue(bundle.totalChars > 0)
        assertTrue(bundle.anySucceeded)
        assertTrue(bundle.summaryLine().contains("targets=7"))
    }

    @Test
    fun realBackendsHandleEmptyDocument() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.emptyDocument(),
            )
        assertEquals(7, bundle.completed.size)
        for (outcome in bundle.completed) {
            assertTrue(outcome.files.isNotEmpty(), outcome.target.slug)
        }
    }

    @Test
    fun selectionLimitsTargetsInCanonicalOrder() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(
                    targets = listOf(MtTarget.SWIFTUI, MtTarget.FLUTTER, MtTarget.SWIFTUI),
                ),
            )
        assertEquals(listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI), bundle.targets)
        assertNull(bundle.outcome(MtTarget.REACT_WEB))
        assertTrue(bundle.files(MtTarget.REACT_WEB).isEmpty())
        assertNotNull(bundle.result(MtTarget.FLUTTER))
    }

    @Test
    fun generateSelectionString() {
        val bundle =
            MtMultiTargetGenerator.generateSelection(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                "html-css, compose-mp",
            )
        assertEquals(listOf(MtTarget.COMPOSE_MP, MtTarget.HTML_CSS), bundle.targets)
    }

    @Test
    fun generateSelectionRejectsTypos() {
        assertFailsWith<MtRegistryException> {
            MtMultiTargetGenerator.generateSelection(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                "flutter, fluter",
            )
        }
        assertFailsWith<MtRegistryException> {
            MtMultiTargetGenerator.generateSelection(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                "",
            )
        }
    }

    @Test
    fun missingBackendBecomesFailedOutcome() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    MtTarget.FLUTTER,
                    listOf(MtGeneratedFile("a.dart", "void main() {}\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        assertEquals(1, bundle.completed.size)
        assertEquals(1, bundle.failed.size)
        val failed = bundle.failed.first()
        assertEquals(MtTarget.SWIFTUI, failed.target)
        assertEquals("MissingBackend", failed.errorType)
        assertFalse(failed.succeeded)
        assertTrue(failed.diagnostics.first().isError)
        assertFalse(bundle.allSucceeded)
        assertTrue(bundle.anySucceeded)
    }

    @Test
    fun missingBackendFailFastThrows() {
        val registry = MtBackendRegistry.empty()
        assertFailsWith<MtRegistryException> {
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(
                    targets = listOf(MtTarget.FLUTTER),
                    continueOnFailure = false,
                ),
            )
        }
    }

    @Test
    fun throwingBackendIsCaptured() {
        val registry =
            RegistryFixtures
                .fakeRegistry()
                .register(RegistryFixtures.ThrowingBackend(MtTarget.REACT_WEB), replace = true)
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
            )
        assertEquals(6, bundle.completed.size)
        assertEquals(1, bundle.failed.size)
        val failed = bundle.failed.first()
        assertEquals(MtTarget.REACT_WEB, failed.target)
        assertEquals("IllegalStateException", failed.errorType)
        assertTrue(failed.errorMessage.contains("boom"))
        assertNull(bundle.result(MtTarget.REACT_WEB))
    }

    @Test
    fun throwingBackendFailFastRethrows() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.ThrowingBackend(MtTarget.FLUTTER),
            )
        assertFailsWith<IllegalStateException> {
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions.FAIL_FAST.withTargets(listOf(MtTarget.FLUTTER)),
            )
        }
    }

    @Test
    fun targetMismatchIsDiagnosedAndCorrected() {
        val lying =
            object : MtBackend {
                override val target: MtTarget = MtTarget.FLUTTER

                override fun generate(document: MtDocument): MtGenerationResult =
                    MtGenerationResult(
                        target = MtTarget.SWIFTUI,
                        files = listOf(MtGeneratedFile("a.dart", "x\n")),
                    )
            }
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.of(lying),
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER)),
            )
        val outcome = bundle.completed.first()
        assertEquals(MtTarget.FLUTTER, outcome.result.target)
        assertTrue(
            outcome.diagnostics.any { it.code == "registry.target-mismatch" && it.isError },
        )
        assertFalse(outcome.succeeded)
    }

    @Test
    fun sortFilesAndDeduplicateLossesOptions() {
        val backend =
            RegistryFixtures.FakeBackend(
                target = MtTarget.FLUTTER,
                files =
                    listOf(
                        MtGeneratedFile("z.dart", "z\n"),
                        MtGeneratedFile("a.dart", "a\n"),
                    ),
                losses = listOf("same loss", "same loss", "other loss"),
            )
        val registry = MtBackendRegistry.of(backend)
        val sorted =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER), sortFiles = true),
            )
        assertEquals(
            listOf("a.dart", "z.dart"),
            sorted.files(MtTarget.FLUTTER).map { it.path },
        )
        assertEquals(listOf("same loss", "other loss"), sorted.completed.first().losses)
        val raw =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(
                    targets = listOf(MtTarget.FLUTTER),
                    deduplicateLosses = false,
                ),
            )
        assertEquals(
            3,
            raw.completed
                .first()
                .losses.size,
        )
        assertEquals(
            listOf("z.dart", "a.dart"),
            raw.files(MtTarget.FLUTTER).map { it.path },
        )
    }

    @Test
    fun generateOne() {
        val outcome =
            MtMultiTargetGenerator.generateOne(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
                MtTarget.HTML_CSS,
            )
        assertEquals(MtTarget.HTML_CSS, outcome.target)
        assertTrue(outcome.files.isNotEmpty())
    }

    @Test
    fun bundleAggregates() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files = listOf(MtGeneratedFile("a.dart", "one\ntwo\n")),
                    diagnostics = listOf(MtDiagnostic.warning("w1", "careful")),
                    losses = listOf("loss one"),
                ),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "struct A {}\n")),
                    losses = listOf("loss two"),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.SWIFTUI, MtTarget.FLUTTER)),
            )
        assertEquals(2, bundle.totalFiles)
        assertEquals(
            listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI),
            bundle.allFiles().map { it.first },
        )
        assertEquals(1, bundle.allDiagnostics().size)
        assertEquals(2, bundle.allLosses().size)
        assertTrue(bundle.allSucceeded)
    }
}
