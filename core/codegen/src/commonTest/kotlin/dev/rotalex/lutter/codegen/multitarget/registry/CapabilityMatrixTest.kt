package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Capability matrix derivation from real and fake results.
 */
class CapabilityMatrixTest {
    @Test
    fun probeDocumentExercisesEverything() {
        val document = MtCapabilityProbe.document()
        val inventory = MtDocumentInventories.of(document)
        assertEquals(MtNodeKinds.all.toSet(), inventory.usedKinds.toSet())
        assertTrue(inventory.unusedKinds.isEmpty())
        assertTrue(inventory.unknownKinds.isEmpty())
        assertTrue(inventory.duplicateNodeIds.isEmpty())
        assertTrue(inventory.hasNavigation)
        assertTrue(inventory.hasComponents)
        assertTrue(inventory.hasResources)
        assertTrue(inventory.hasActions)
        assertTrue(inventory.undefinedTokens.isEmpty())
        assertEquals(document, MtCapabilityProbe.document())
    }

    @Test
    fun probeMatrixOverRealBackends() {
        val matrix = MtCapabilityMatrices.probe(MtBackendRegistry.defaults())
        assertEquals(MtTarget.entries, matrix.targets)
        assertEquals(MtNodeKinds.all.size, matrix.kindRows.size)
        assertEquals(MtCapabilityMatrices.featureNames.size, matrix.featureRows.size)
        for (row in matrix.rows) {
            assertEquals(MtTarget.entries.toSet(), row.capabilityByTarget.keys)
            assertTrue(row.score in 0.0..1.0, row.item)
        }
        for (target in MtTarget.entries) {
            assertTrue(matrix.kindScore(target) in 0.0..1.0, target.slug)
            assertTrue(matrix.featureScore(target) in 0.0..1.0, target.slug)
            assertTrue(matrix.overallScore(target) in 0.0..1.0, target.slug)
        }
        assertNotNull(matrix.bestTarget)
        assertEquals(7, matrix.ranking().size)
        val rankingScores = matrix.ranking().map { it.second }
        assertEquals(rankingScores.sortedDescending(), rankingScores)
        assertTrue(matrix.summaryLine().contains("kinds=" + MtNodeKinds.all.size))
        val markdown = MtReportRendering.capabilityMarkdown(matrix)
        assertTrue(markdown.contains("## Kinds"))
        assertTrue(markdown.contains("## Ranking"))
        val csv = MtReportRendering.capabilityCsv(matrix)
        val csvLines = csv.trim().lines()
        assertEquals(1 + matrix.rows.size, csvLines.size)
        assertTrue(csvLines.first().startsWith("category,item,compose-mp"))
    }

    @Test
    fun matrixOverShopDocumentJudgesUsedKindsOnly() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        val matrix = MtCapabilityMatrices.of(bundle)
        val judged = matrix.kindRows.map { it.item }
        assertTrue(judged.containsAll(listOf("Column", "Text", "Button", "Switch")))
        assertFalse(judged.contains("Dialog"))
        assertEquals(
            MtCapability.NOT_APPLICABLE,
            matrix.capability("Dialog", MtTarget.FLUTTER),
        )
        val screens = matrix.featureRow("screens")
        assertNotNull(screens)
        assertTrue(screens.supportedTargets.isNotEmpty())
    }

    @Test
    fun fakeMatrixVerdicts() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files =
                        listOf(
                            MtGeneratedFile(
                                "a.dart",
                                "Home Detail PriceCard Column Text Button TextField Switch " +
                                    "Card ComponentInstance color.primary onBuy app_name\n",
                            ),
                        ),
                    losses = listOf("Button ripple animation is not generated"),
                ),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "unrelated\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val matrix = MtCapabilityMatrices.of(bundle)
        assertEquals(
            MtCapability.SUPPORTED,
            matrix.capability("Text", MtTarget.FLUTTER),
        )
        assertEquals(
            MtCapability.DEGRADED,
            matrix.capability("Button", MtTarget.FLUTTER),
        )
        assertEquals(
            MtCapability.ABSENT,
            matrix.capability("Text", MtTarget.SWIFTUI),
        )
        val textRow = matrix.kindRow("Text")
        assertNotNull(textRow)
        assertEquals(listOf(MtTarget.FLUTTER), textRow.supportedTargets)
        assertEquals(listOf(MtTarget.SWIFTUI), textRow.absentTargets)
        assertFalse(textRow.isUniversal)
        assertEquals(0.5, textRow.score)
        assertTrue(matrix.kindsWithGaps.isNotEmpty())
        assertTrue(matrix.kindScore(MtTarget.FLUTTER) > matrix.kindScore(MtTarget.SWIFTUI))
        assertEquals(MtTarget.FLUTTER, matrix.bestTarget)
    }

    @Test
    fun universalKindsWithFakeRegistry() {
        val bundle =
            MtMultiTargetGenerator.generate(
                RegistryFixtures.fakeRegistry(),
                RegistryFixtures.shopDocument(),
            )
        val matrix = MtCapabilityMatrices.of(bundle)
        assertTrue(matrix.universalKinds.contains("Text"))
        assertTrue(matrix.universalKinds.contains("Column"))
        assertTrue(matrix.kindsWithGaps.isEmpty())
        for (target in MtTarget.entries) {
            assertTrue(matrix.kindScore(target) > 0.9, target.slug)
        }
    }

    @Test
    fun failedTargetCells() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.ThrowingBackend(MtTarget.FLUTTER),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "Home Text\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val matrix = MtCapabilityMatrices.of(bundle)
        assertEquals(
            MtCapability.TARGET_FAILED,
            matrix.capability("Text", MtTarget.FLUTTER),
        )
        assertEquals(1.0, matrix.kindScore(MtTarget.FLUTTER))
    }

    @Test
    fun notApplicableFeaturesOnEmptyDocument() {
        val bundle =
            MtMultiTargetGenerator.generate(
                RegistryFixtures.fakeRegistry(),
                RegistryFixtures.emptyDocument(),
            )
        val matrix = MtCapabilityMatrices.of(bundle)
        assertTrue(matrix.kindRows.isEmpty())
        for (row in matrix.featureRows) {
            assertTrue(
                row.capabilityByTarget.values.all { it == MtCapability.NOT_APPLICABLE },
                row.item,
            )
            assertEquals(1.0, row.score)
        }
    }
}
