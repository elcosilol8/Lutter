package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private fun comparisonDocument(): MtDocument =
    MtDocument(
        id = MtId("doc"),
        name = "App",
        screens =
            listOf(
                MtScreen(
                    MtId("home"),
                    "Home",
                    MtNode(
                        MtId("root"),
                        "Column",
                        children =
                            listOf(
                                MtNode(
                                    MtId("card"),
                                    "Card",
                                    children =
                                        listOf(
                                            MtNode(
                                                MtId("t"),
                                                "Text",
                                                listOf(MtProp("text", MtValue.Text("Hi"))),
                                            ),
                                        ),
                                ),
                                MtNode(
                                    MtId("cond"),
                                    "Conditional",
                                    props =
                                        listOf(
                                            MtProp("condition", MtValue.Binding("flag")),
                                        ),
                                    children =
                                        listOf(
                                            MtNode(
                                                MtId("b"),
                                                "Button",
                                                listOf(
                                                    MtProp("label", MtValue.Text("Go")),
                                                    MtProp("onClick", MtValue.Text("go")),
                                                ),
                                            ),
                                        ),
                                ),
                            ),
                    ),
                ),
            ),
    )

class TargetComparisonTest {
    @Test
    fun comparisonRanksComposeFirst() {
        val comparison = MtTargetComparison.of(comparisonDocument())
        assertEquals(7, comparison.rows.size)
        assertEquals(MtTarget.COMPOSE_MP, comparison.best?.target)
        assertEquals(MtTarget.ANDROID_XML, comparison.worst?.target)
        assertTrue(comparison.losslessTargets().isEmpty())
        assertTrue(MtTarget.ANDROID_XML in comparison.blockingTargets())
        val xml = comparison.rowFor(MtTarget.ANDROID_XML)
        assertNotNull(xml)
        assertTrue(xml.unsupportedCount >= 1)
        assertTrue(xml.fidelity < 1.0)
    }

    @Test
    fun recommendationExplainsChoice() {
        val recommendation = mtRecommendTarget(comparisonDocument())
        assertEquals(MtTarget.COMPOSE_MP, recommendation.target)
        assertTrue(recommendation.reason.contains("renders every node"))
        assertEquals(2, recommendation.alternatives.size)
        val liveOnly =
            mtRecommendTarget(
                comparisonDocument(),
                requireLivePreview = true,
            )
        assertTrue(
            MtTargetCatalog.profile(liveOnly.target).hasLivePreview,
        )
    }

    @Test
    fun preferredTargetRespectedWhenViable() {
        val recommendation =
            mtRecommendTarget(
                comparisonDocument(),
                preferred = MtTarget.FLUTTER,
            )
        assertEquals(MtTarget.FLUTTER, recommendation.target)
        val blocked =
            mtRecommendTarget(
                comparisonDocument(),
                preferred = MtTarget.ANDROID_XML,
            )
        assertFalse(blocked.target == MtTarget.ANDROID_XML)
    }

    @Test
    fun migrationEstimateDirections() {
        val document = comparisonDocument()
        val downgrade =
            mtMigrationEstimate(
                document,
                MtTarget.COMPOSE_MP,
                MtTarget.ANDROID_XML,
            )
        assertTrue(downgrade.isDowngrade)
        assertTrue("Conditional" in downgrade.regressedKinds)
        assertTrue("onClick" in downgrade.regressedProps)
        val upgrade =
            mtMigrationEstimate(
                document,
                MtTarget.ANDROID_XML,
                MtTarget.COMPOSE_MP,
            )
        assertTrue(upgrade.isUpgrade)
        assertTrue(upgrade.regressedKinds.isEmpty())
        val same =
            mtMigrationEstimate(
                document,
                MtTarget.FLUTTER,
                MtTarget.FLUTTER,
            )
        assertFalse(same.isUpgrade)
        assertFalse(same.isDowngrade)
        assertTrue(same.unchangedKinds > 0)
    }

    @Test
    fun everyMatrixCellHasFallbackWhenLossy() {
        for (cell in MtCapabilityMatrix.cells) {
            if (cell.support.isLossy) {
                assertTrue(
                    cell.fallback.isNotEmpty(),
                    cell.target.name + " " + cell.kind,
                )
            }
            assertTrue(cell.summary().contains(cell.kind))
        }
        for (cell in MtPropMatrix.cells) {
            if (cell.support.isLossy) {
                assertTrue(
                    cell.note.isNotEmpty(),
                    cell.target.name + " " + cell.prop,
                )
            }
        }
    }

    @Test
    fun everyActionResolvesInEmptyAndFullContext() {
        val contexts =
            listOf(
                MtActionContext(),
                MtActionContext(
                    selectionCount = 1,
                    primaryKind = "Card",
                    hasClipboard = true,
                    hasGuides = true,
                ),
                MtActionContext(selectionCount = 4, primaryKind = "Text"),
            )
        for (context in contexts) {
            for (action in MtActionCatalog.all) {
                val resolved = MtContextActions.resolve(action, context)
                if (!resolved.enabled) {
                    assertTrue(
                        resolved.disabledReason.isNotEmpty(),
                        action.id,
                    )
                }
            }
        }
    }

    @Test
    fun everyDevicePresetProducesValidConfig() {
        for (preset in MtDevicePresets.all) {
            for (orientation in MtOrientation.entries) {
                val size = preset.sizeIn(orientation)
                assertTrue(size.width > 0.0 && size.height > 0.0)
                val config =
                    MtPreviewConfig(
                        target = MtTarget.FLUTTER,
                        deviceId = preset.id,
                        width = size.width,
                        height = size.height,
                        orientation = orientation,
                    )
                assertTrue(config.id.isNotEmpty())
                assertTrue(config.label().contains(preset.label))
                val content = config.contentRect()
                assertTrue(content.width <= config.width)
                assertTrue(content.height <= config.height)
            }
        }
    }

    @Test
    fun everyTemplateCreatesUsableNode() {
        for (template in MtNodeFactory.templates) {
            val node = template.create(MtId("n-" + template.kind.lowercase()))
            assertEquals(template.kind, node.kind)
            val layout = mtLayoutTree(node)
            val result = MtAutoLayoutSolver.solve(layout, MtSize(360.0, 640.0))
            assertTrue(result.placed.isNotEmpty(), template.kind)
        }
    }
}
