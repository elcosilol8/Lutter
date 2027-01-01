package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Inventory and consistency report behaviour.
 */
class ConsistencyReportTest {
    @Test
    fun inventoryOfShopDocument() {
        val inventory = MtDocumentInventories.of(RegistryFixtures.shopDocument())
        assertEquals(listOf("Home", "Detail"), inventory.screenNames)
        assertEquals(listOf("/home", "/detail"), inventory.routes)
        assertEquals(listOf("PriceCard"), inventory.componentNames)
        assertEquals(listOf("app_name"), inventory.resourceNames)
        assertEquals(2, inventory.countOf("Column"))
        assertEquals(1, inventory.countOf("Button"))
        assertEquals(1, inventory.countOf("TextField"))
        assertTrue(inventory.usedKinds.containsAll(listOf("Text", "Switch", "Card")))
        assertTrue(inventory.unusedKinds.contains("Dialog"))
        assertEquals(listOf("Home"), inventory.screensUsing("Button"))
        assertEquals(listOf("Detail"), inventory.screensUsing("Switch"))
        assertEquals(listOf("onBuy"), inventory.actionNames)
        assertTrue(inventory.bindingPaths.containsAll(listOf("form.name", "title")))
        assertEquals(listOf("color.primary"), inventory.referencedTokens)
        assertEquals(listOf("color.surface"), inventory.unusedTokens)
        assertTrue(inventory.undefinedTokens.isEmpty())
        assertEquals(listOf("PriceCard"), inventory.componentInstances)
        assertTrue(inventory.duplicateNodeIds.isEmpty())
        assertTrue(inventory.unknownKinds.isEmpty())
        assertTrue(inventory.hasNavigation)
        assertTrue(inventory.hasBindings)
        assertTrue(inventory.hasActions)
        assertTrue(inventory.hasThemeTokens)
        assertTrue(inventory.hasComponents)
        assertTrue(inventory.hasResources)
        assertTrue(inventory.nodeCount >= 9)
        assertTrue(inventory.maxDepth >= 2)
        assertTrue(inventory.accessibilityLabelRatio > 0.0)
        assertTrue(inventory.summaryLine().contains("screens=2"))
    }

    @Test
    fun inventoryDetectsProblems() {
        val document = RegistryFixtures.shopDocument()
        val broken =
            document.copy(
                screens =
                    listOf(
                        document.screens.first().copy(
                            root =
                                document.screens.first().root.copy(
                                    children =
                                        document.screens
                                            .first()
                                            .root.children +
                                            listOf(
                                                document.screens.first().root.children.first().copy(
                                                    kind = "MysteryWidget",
                                                ),
                                            ),
                                ),
                        ),
                    ),
            )
        val inventory = MtDocumentInventories.of(broken)
        assertEquals(listOf("MysteryWidget"), inventory.unknownKinds)
        assertTrue(inventory.duplicateNodeIds.isNotEmpty())
    }

    @Test
    fun inventoryNodesPreOrder() {
        val nodes = MtDocumentInventories.nodes(RegistryFixtures.shopDocument())
        assertEquals("home-root", nodes.first().id.value)
        assertTrue(nodes.any { it.id.value == "price-card-root" })
        val inventory = MtDocumentInventories.of(RegistryFixtures.shopDocument())
        assertEquals(inventory.nodeCount, nodes.size)
    }

    @Test
    fun nameVariants() {
        val variants = MtConsistencyReports.nameVariants("TextField")
        assertTrue(variants.containsAll(listOf("TextField", "textField", "text_field", "text-field")))
        val screenVariants = MtConsistencyReports.nameVariants("ProbeScreen0")
        assertTrue(screenVariants.contains("ProbeScreen0"))
        assertTrue(MtConsistencyReports.nameVariants("Fab").contains("fab"))
    }

    @Test
    fun reportOverRealBackends() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        val report = MtConsistencyReports.of(bundle)
        assertEquals(MtTarget.entries, report.targets)
        assertEquals(7, report.summaries.size)
        for (summary in report.summaries) {
            assertTrue(summary.fileCount > 0, summary.target.slug)
            assertTrue(summary.totalChars > 0)
            assertTrue(summary.extensions.isNotEmpty())
            assertNotNull(summary.largestFile)
            assertEquals(
                summary.fileCount,
                summary.extensions.values.sum(),
            )
        }
        assertEquals(
            report.summaries.sumOf { it.errorCount },
            report.totalErrors,
        )
        assertTrue(report.screenCoverageRatio in 0.0..1.0)
        assertTrue(report.kindCoverageRatio in 0.0..1.0)
        assertEquals(2, report.screenCoverage.size)
        assertTrue(report.kindCoverage.isNotEmpty())
        assertNotNull(report.lowestLossTarget)
        assertNotNull(report.highestLossTarget)
        assertTrue(report.summaryLine().contains("targets=7"))
        val text = MtReportRendering.consistencyText(report)
        assertTrue(text.contains("Multi-target consistency: Shop"))
        val markdown = MtReportRendering.consistencyMarkdown(report)
        assertTrue(markdown.contains("| Target | Files |"))
        assertTrue(markdown.contains("## Kind coverage"))
        val json = MtReportRendering.consistencyJson(report)
        assertTrue(json.contains("\"document\": \"Shop\""))
        assertTrue(json.contains("\"target\": \"flutter\""))
    }

    @Test
    fun reportLossComparisonWithFakes() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files = listOf(MtGeneratedFile("a.dart", "Home Detail\n")),
                    losses = listOf("Shared navigation loss", "Flutter only icon loss"),
                ),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "Home Detail\n")),
                    losses = listOf("Shared navigation loss", "SwiftUI only theme loss"),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val report = MtConsistencyReports.of(bundle)
        assertEquals(3, report.losses.size)
        assertEquals(1, report.universalLosses.size)
        assertEquals("Shared navigation loss", report.universalLosses.first().loss)
        assertEquals(2, report.uniqueLosses.size)
        assertEquals(
            listOf("Flutter only icon loss"),
            report.uniqueLossesOf(MtTarget.FLUTTER),
        )
        val navigationTheme = report.lossThemes.firstOrNull { it.theme == "navigation" }
        assertNotNull(navigationTheme)
        assertEquals(2, navigationTheme.affectedTargets.size)
        assertEquals(2, navigationTheme.totalLosses)
        assertEquals(MtTarget.FLUTTER, report.lowestLossTarget)
    }

    @Test
    fun reportDiagnosticAggregation() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files = listOf(MtGeneratedFile("a.dart", "Home\n")),
                    diagnostics =
                        listOf(
                            MtDiagnostic.error("bad-thing", "broken", MtId("home-buy")),
                            MtDiagnostic.warning("meh", "meh"),
                        ),
                ),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "Home\n")),
                    diagnostics =
                        listOf(
                            MtDiagnostic.error("bad-thing", "also broken", MtId("home-buy")),
                        ),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val report = MtConsistencyReports.of(bundle)
        assertEquals(2, report.diagnosticGroups.size)
        val errors = report.diagnosticGroups.first()
        assertEquals("bad-thing", errors.code)
        assertEquals(2, errors.count)
        assertEquals(listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI), errors.targets)
        assertEquals(listOf("home-buy"), errors.nodeIds)
        assertEquals(2, report.totalErrors)
        assertEquals(1, report.totalWarnings)
        assertFalse(report.isConsistent)
    }

    @Test
    fun coverageDetectsSilentDropsAndDeclaredGaps() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files =
                        listOf(
                            MtGeneratedFile("a.dart", "Home Detail Column Text Button\n"),
                        ),
                    losses = listOf("Switch becomes a plain toggle"),
                ),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "nothing relevant\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val report = MtConsistencyReports.of(bundle)
        val home = report.screenCoverage.first { it.item == "Home" }
        assertEquals(
            MtCoverageStatus.EVIDENCED,
            home.statusByTarget[MtTarget.FLUTTER],
        )
        assertEquals(
            MtCoverageStatus.NOT_EVIDENCED,
            home.statusByTarget[MtTarget.SWIFTUI],
        )
        assertEquals(listOf(MtTarget.SWIFTUI), home.missingTargets)
        assertFalse(home.isFullyCovered)
        val switch = report.kindCoverage.first { it.item == "Switch" }
        assertEquals(
            MtCoverageStatus.DECLARED_GAP,
            switch.statusByTarget[MtTarget.FLUTTER],
        )
        assertEquals(listOf(MtTarget.FLUTTER), switch.gapTargets)
        assertTrue(report.uncoveredScreens.isNotEmpty())
        assertFalse(report.isConsistent)
    }

    @Test
    fun coverageMarksFailedTargets() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.ThrowingBackend(MtTarget.FLUTTER),
                RegistryFixtures.FakeBackend(
                    target = MtTarget.SWIFTUI,
                    files = listOf(MtGeneratedFile("A.swift", "Home Detail\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val report = MtConsistencyReports.of(bundle)
        val home = report.screenCoverage.first { it.item == "Home" }
        assertEquals(
            MtCoverageStatus.TARGET_FAILED,
            home.statusByTarget[MtTarget.FLUTTER],
        )
        assertEquals(1.0, home.evidencedRatio)
        val summary = report.summary(MtTarget.FLUTTER)
        assertNotNull(summary)
        assertFalse(summary.succeeded)
        assertNotNull(summary.failure)
        assertEquals(0, summary.fileCount)
    }

    @Test
    fun duplicateAndEmptyFilesAreReported() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    target = MtTarget.FLUTTER,
                    files =
                        listOf(
                            MtGeneratedFile("a.dart", "x\n"),
                            MtGeneratedFile("a.dart", "y\n"),
                            MtGeneratedFile("empty.dart", ""),
                        ),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER)),
            )
        val summary = MtConsistencyReports.of(bundle).summaries.first()
        assertEquals(listOf("a.dart"), summary.duplicatePaths)
        assertEquals(listOf("empty.dart"), summary.emptyFiles)
        assertEquals(3, summary.fileCount)
    }

    @Test
    fun percentFormatting() {
        assertEquals("0%", MtConsistencyReport.percent(0.0))
        assertEquals("50%", MtConsistencyReport.percent(0.5))
        assertEquals("100%", MtConsistencyReport.percent(1.0))
        assertEquals("100%", MtConsistencyReport.percent(1.7))
        assertEquals("0%", MtConsistencyReport.percent(-0.2))
    }
}
