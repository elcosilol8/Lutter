package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Golden expectations for the static matrices and catalogs: exact counts
 * so an accidental matrix edit shows up as a test failure with a diff.
 */
class GoldenMatrixTest {
    @Test
    fun kindCountGolden() {
        assertEquals(31, MtCapabilityMatrix.kinds.size)
        assertEquals(29, MtPropMatrix.props.size)
        assertEquals(7, MtTarget.entries.size)
        assertEquals(217, MtCapabilityMatrix.cells.size)
        assertEquals(203, MtPropMatrix.cells.size)
    }

    @Test
    fun composeIsNativeExceptLogicWrappers() {
        assertEquals(
            MtCapabilityMatrix.kinds.size - 2,
            MtCapabilityMatrix.nativeKinds(MtTarget.COMPOSE_MP).size,
        )
        assertEquals(
            listOf("Conditional", "Repeat"),
            MtCapabilityMatrix
                .lossyKinds(MtTarget.COMPOSE_MP)
                .map { it.kind }
                .sorted(),
        )
    }

    @Test
    fun androidXmlUnsupportedGolden() {
        val unsupported =
            MtCapabilityMatrix.cells
                .filter {
                    it.target == MtTarget.ANDROID_XML &&
                        it.support == MtSupport.UNSUPPORTED
                }.map { it.kind }
                .sorted()
        assertEquals(
            listOf("ComponentInstance", "Conditional", "Repeat"),
            unsupported,
        )
    }

    @Test
    fun diagnosticCatalogGolden() {
        assertEquals(60, MtDiagnosticCatalog.all.size)
        assertEquals(
            MtDiagnosticCatalog.all.size,
            MtDiagnosticCatalog.all
                .map { it.code }
                .distinct()
                .size,
        )
        val codes = MtDiagnosticCatalog.all.map { it.code }
        assertEquals(codes.sorted(), codes)
        assertTrue(MtDiagnosticCatalog.ofSeverity(MtSeverity.ERROR).isNotEmpty())
    }

    @Test
    fun actionCatalogGolden() {
        assertEquals(59, MtActionCatalog.all.size)
        assertEquals(
            MtActionCatalog.all.size,
            MtActionCatalog.all
                .map { it.id }
                .distinct()
                .size,
        )
        for (group in MtActionGroup.entries) {
            assertTrue(
                MtActionCatalog.ofGroup(group).isNotEmpty(),
                group.name,
            )
        }
    }

    @Test
    fun devicePresetGolden() {
        assertEquals(34, MtDevicePresets.all.size)
        for (target in MtTarget.entries) {
            val preset = MtDevicePresets.defaultFor(target)
            assertTrue(preset.width >= 320.0, target.name)
        }
    }

    @Test
    fun targetProfileGolden() {
        val extensions = MtTargetCatalog.profiles.map { it.fileExtension }
        assertEquals(
            listOf("kt", "dart", "tsx", "tsx", "html", "swift", "xml"),
            extensions,
        )
        val languages = MtTargetCatalog.profiles.map { it.language }
        assertEquals(
            listOf(
                "Kotlin",
                "Dart",
                "TypeScript",
                "TypeScript",
                "HTML",
                "Swift",
                "XML",
            ),
            languages,
        )
    }
}

class LayoutPresetsTest {
    @Test
    fun presetsSolveWithoutOverflowOnPhone() {
        for ((name, preset) in MtLayoutPresets.all()) {
            val result = MtAutoLayoutSolver.solve(preset, MtSize(360.0, 800.0))
            assertFalse(result.hasOverflow, name + " overflowed")
            assertTrue(result.placed.size > 3, name)
            for (placed in result.placed) {
                assertTrue(placed.rect.right <= 360.5, name + " " + placed.id.value)
            }
        }
    }

    @Test
    fun presetsSolveOnSmallAndLargeScreens() {
        for ((name, preset) in MtLayoutPresets.all()) {
            val small = MtAutoLayoutSolver.solve(preset, MtSize(320.0, 568.0))
            assertTrue(small.placed.isNotEmpty(), name)
            val large = MtAutoLayoutSolver.solve(preset, MtSize(1280.0, 800.0))
            assertFalse(large.hasOverflow, name)
        }
    }

    @Test
    fun loginFieldsFillWidth() {
        val result =
            MtAutoLayoutSolver.solve(
                MtLayoutPresets.login(),
                MtSize(360.0, 800.0),
            )
        val email =
            result.rectOf(
                dev.rotalex.lutter.model.multitarget
                    .MtId("login-email"),
            )
        assertTrue(email != null)
        assertEquals(312.0, email!!.width, 0.5)
    }

    @Test
    fun dashboardGridCardsDoNotOverlap() {
        val result =
            MtAutoLayoutSolver.solve(
                MtLayoutPresets.dashboard(),
                MtSize(360.0, 800.0),
            )
        val cards = result.placed.filter { it.kind == "Card" }
        assertEquals(4, cards.size)
        for (i in cards.indices) {
            for (j in i + 1 until cards.size) {
                assertFalse(
                    cards[i].rect.intersects(cards[j].rect),
                    cards[i].id.value + " overlaps " + cards[j].id.value,
                )
            }
        }
    }

    @Test
    fun baselineOffsetsAlignText() {
        val children =
            listOf(
                MtLayoutNode(
                    dev.rotalex.lutter.model.multitarget
                        .MtId("a"),
                    "Text",
                    text = "Big",
                    fontSize = 24.0,
                ),
                MtLayoutNode(
                    dev.rotalex.lutter.model.multitarget
                        .MtId("b"),
                    "Text",
                    text = "small",
                    fontSize = 12.0,
                ),
            )
        val offsets =
            MtBaseline.rowBaselineOffsets(
                children,
                listOf(30.0, 15.0),
            )
        assertEquals(0.0, offsets[0], 0.001)
        assertTrue(offsets[1] > 0.0)
        val baselineA = offsets[0] + MtBaseline.baselineOffset(24.0)
        val baselineB = offsets[1] + MtBaseline.baselineOffset(12.0)
        assertEquals(baselineA, baselineB, 0.001)
    }

    @Test
    fun minContentWidthPredictsClipping() {
        val login = MtLayoutPresets.login()
        val minWidth = MtBaseline.minContentWidth(login)
        assertTrue(minWidth > 0.0)
        assertTrue(MtBaseline.fitsWidth(login, 360.0))
        assertFalse(MtBaseline.fitsWidth(login, 80.0))
    }

    @Test
    fun settingsRowsKeepSwitchAtEnd() {
        val result =
            MtAutoLayoutSolver.solve(
                MtLayoutPresets.settings(),
                MtSize(360.0, 800.0),
            )
        val switch =
            result.rectOf(
                dev.rotalex.lutter.model.multitarget
                    .MtId("setting-switch-0"),
            )
        assertTrue(switch != null)
        assertEquals(344.0, switch!!.right, 0.5)
    }
}

class EditorIntegrationTest {
    @Test
    fun fullFlowFromDocumentToExportGate() {
        val document =
            dev.rotalex.lutter.model.multitarget.MtDocument(
                id =
                    dev.rotalex.lutter.model.multitarget
                        .MtId("doc"),
                name = "App",
                screens =
                    listOf(
                        dev.rotalex.lutter.model.multitarget.MtScreen(
                            dev.rotalex.lutter.model.multitarget
                                .MtId("home"),
                            "Home",
                            dev.rotalex.lutter.model.multitarget.MtNode(
                                dev.rotalex.lutter.model.multitarget
                                    .MtId("root"),
                                "Column",
                                children =
                                    listOf(
                                        dev.rotalex.lutter.model.multitarget.MtNode(
                                            dev.rotalex.lutter.model.multitarget
                                                .MtId("t"),
                                            "Text",
                                            listOf(
                                                dev.rotalex.lutter.model.multitarget.MtProp(
                                                    "text",
                                                    dev.rotalex.lutter.model.multitarget
                                                        .MtValue
                                                        .Text("Hello"),
                                                ),
                                            ),
                                        ),
                                    ),
                            ),
                        ),
                    ),
            )
        var state = MtEditorState.forDocument(document)
        assertTrue(state.canExport)
        state = state.enableTarget(MtTarget.ANDROID_XML)
        assertTrue(state.canExport)
        state = state.documentEdited(document)
        assertTrue(state.previews.staleCount > 0)
        val readiness = mtReadiness(state)
        assertEquals(2, readiness.size)
        assertTrue(readiness.all { it.diagnosticsClean })
    }

    @Test
    fun compareStateDefaultsAndSwipe() {
        val session =
            MtPreviewSession.forTargets(
                listOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER),
            )
        var compare = MtCompareState.defaultFor(session)
        assertTrue(compare.isReady)
        val left = compare.leftConfigId
        compare = compare.swap()
        assertEquals(left, compare.rightConfigId)
        compare = compare.withSwipe(0.25)
        val clip = compare.swipeClipRect(MtRect(0.0, 0.0, 400.0, 800.0))
        assertEquals(100.0, clip.left)
        assertEquals(300.0, clip.width)
    }
}
