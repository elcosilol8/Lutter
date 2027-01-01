package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TargetCatalogTest {
    @Test
    fun everyTargetHasExactlyOneProfile() {
        assertEquals(MtTarget.entries.size, MtTargetCatalog.profiles.size)
        for (target in MtTarget.entries) {
            assertEquals(target, MtTargetCatalog.profile(target).target)
        }
    }

    @Test
    fun labelsAreNonEmptyAndUnique() {
        val labels = MtTargetCatalog.profiles.map { it.label }
        assertTrue(labels.all { it.isNotBlank() })
        assertEquals(labels.size, labels.distinct().size)
    }

    @Test
    fun screenFileNamesFollowTargetConventions() {
        val xml = MtTargetCatalog.profile(MtTarget.ANDROID_XML)
        assertEquals("screen_home_screen.xml", xml.screenFileName("Home Screen"))
        val flutter = MtTargetCatalog.profile(MtTarget.FLUTTER)
        assertEquals("home_screen.dart", flutter.screenFileName("HomeScreen"))
        val html = MtTargetCatalog.profile(MtTarget.HTML_CSS)
        assertEquals("home-screen.html", html.screenFileName("Home Screen"))
        val compose = MtTargetCatalog.profile(MtTarget.COMPOSE_MP)
        assertEquals("HomeScreen.kt", compose.screenFileName("Home Screen"))
    }

    @Test
    fun findMatchesLabelShortLabelAndEnumName() {
        assertEquals(MtTarget.FLUTTER, MtTargetCatalog.find("flutter"))
        assertEquals(MtTarget.REACT_NATIVE, MtTargetCatalog.find("React Native"))
        assertEquals(MtTarget.SWIFTUI, MtTargetCatalog.find("SWIFTUI"))
        assertNull(MtTargetCatalog.find("cobol"))
        assertNull(MtTargetCatalog.find(""))
    }

    @Test
    fun searchFiltersByPlatformAndLanguage() {
        val dart = MtTargetCatalog.search("dart")
        assertEquals(listOf(MtTarget.FLUTTER), dart.map { it.target })
        assertEquals(MtTargetCatalog.profiles, MtTargetCatalog.search(""))
    }

    @Test
    fun livePreviewTargetsExcludeStaticRender() {
        val live = MtTargetCatalog.livePreviewTargets()
        assertTrue(MtTarget.COMPOSE_MP in live)
        assertFalse(MtTarget.ANDROID_XML in live)
    }
}

class CapabilityMatrixTest {
    @Test
    fun matrixCoversEveryKindAndTarget() {
        assertEquals(
            MtCapabilityMatrix.kinds.size * MtTarget.entries.size,
            MtCapabilityMatrix.cells.size,
        )
    }

    @Test
    fun unknownKindIsUnsupportedWithPlaceholder() {
        val capability = MtCapabilityMatrix.capability(MtTarget.FLUTTER, "Hologram")
        assertEquals(MtSupport.UNSUPPORTED, capability.support)
        assertTrue(capability.fallback.isNotEmpty())
    }

    @Test
    fun conditionalUnsupportedOnAndroidXmlOnly() {
        assertEquals(
            listOf(MtTarget.ANDROID_XML),
            MtCapabilityMatrix.unsupportedTargets("Conditional"),
        )
    }

    @Test
    fun coverageBetweenZeroAndOne() {
        for (target in MtTarget.entries) {
            val coverage = MtCapabilityMatrix.coverage(target)
            assertTrue(coverage in 0.0..1.0, target.name)
        }
        assertTrue(
            MtCapabilityMatrix.coverage(MtTarget.COMPOSE_MP) >
                MtCapabilityMatrix.coverage(MtTarget.ANDROID_XML),
        )
    }

    @Test
    fun lossyKindsSortedWorstFirst() {
        val lossy = MtCapabilityMatrix.lossyKinds(MtTarget.ANDROID_XML)
        assertTrue(lossy.isNotEmpty())
        val ranks = lossy.map { it.support.lossRank }
        assertEquals(ranks.sortedDescending(), ranks)
    }

    @Test
    fun propMatrixCoversCommonProps() {
        assertEquals(
            MtPropMatrix.props.size * MtTarget.entries.size,
            MtPropMatrix.cells.size,
        )
        assertEquals(
            MtSupport.UNSUPPORTED,
            MtPropMatrix.support(MtTarget.ANDROID_XML, "onClick"),
        )
        assertEquals(
            MtSupport.FULL,
            MtPropMatrix.support(MtTarget.COMPOSE_MP, "padding"),
        )
    }
}

class TargetSelectorTest {
    @Test
    fun selectPrimaryEnablesAndRecordsRecent() {
        val state = MtTargetSelectorState.DEFAULT.selectPrimary(MtTarget.FLUTTER)
        assertEquals(MtTarget.FLUTTER, state.primary)
        assertTrue(state.isEnabled(MtTarget.FLUTTER))
        assertTrue(state.isEnabled(MtTarget.COMPOSE_MP))
        assertEquals(MtTarget.FLUTTER, state.recent.first())
    }

    @Test
    fun disablingPrimaryMovesPrimaryToRecentRemaining() {
        val state =
            MtTargetSelectorState.DEFAULT
                .enable(MtTarget.FLUTTER)
                .enable(MtTarget.HTML_CSS)
                .disable(MtTarget.COMPOSE_MP)
        assertTrue(state.primary in state.enabled)
        assertFalse(state.isEnabled(MtTarget.COMPOSE_MP))
    }

    @Test
    fun disablingLastTargetIsRejected() {
        val state = MtTargetSelectorState.DEFAULT.disable(MtTarget.COMPOSE_MP)
        assertEquals(MtTarget.COMPOSE_MP, state.primary)
        assertEquals(1, state.enabledCount)
    }

    @Test
    fun toggleEnablesAndDisables() {
        val on = MtTargetSelectorState.DEFAULT.toggle(MtTarget.SWIFTUI)
        assertTrue(on.isEnabled(MtTarget.SWIFTUI))
        val off = on.toggle(MtTarget.SWIFTUI)
        assertFalse(off.isEnabled(MtTarget.SWIFTUI))
    }

    @Test
    fun compareModeEnablesSecondTargetWhenNeeded() {
        val state = MtTargetSelectorState.DEFAULT.setCompareMode(true)
        assertTrue(state.compareMode)
        assertEquals(2, state.enabledCount)
        val off = state.setCompareMode(false)
        assertFalse(off.compareMode)
    }

    @Test
    fun cyclePrimaryWraps() {
        var state =
            MtTargetSelectorState.DEFAULT
                .enable(MtTarget.FLUTTER)
                .enable(MtTarget.HTML_CSS)
        state = state.cyclePrimary()
        assertEquals(MtTarget.FLUTTER, state.primary)
        state = state.cyclePrimary()
        assertEquals(MtTarget.HTML_CSS, state.primary)
        state = state.cyclePrimary()
        assertEquals(MtTarget.COMPOSE_MP, state.primary)
        state = state.cyclePrimary(-1)
        assertEquals(MtTarget.HTML_CSS, state.primary)
    }

    @Test
    fun pickerOrderPutsPinnedFirst() {
        val state =
            MtTargetSelectorState.DEFAULT
                .togglePin(MtTarget.SWIFTUI)
                .selectPrimary(MtTarget.FLUTTER)
        assertEquals(MtTarget.SWIFTUI, state.pickerOrder().first())
        assertEquals(MtTarget.entries.size, state.pickerOrder().size)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val state =
            MtTargetSelectorState.DEFAULT
                .enable(MtTarget.FLUTTER)
                .enable(MtTarget.HTML_CSS)
                .selectPrimary(MtTarget.FLUTTER)
                .togglePin(MtTarget.HTML_CSS)
                .setCompareMode(true)
        val decoded = MtTargetSelectorState.decode(state.encode())
        assertEquals(state.primary, decoded.primary)
        assertEquals(state.enabled, decoded.enabled)
        assertEquals(state.pinned, decoded.pinned)
        assertEquals(state.compareMode, decoded.compareMode)
    }

    @Test
    fun decodeToleratesGarbage() {
        assertEquals(
            MtTargetSelectorState.DEFAULT,
            MtTargetSelectorState.decode(""),
        )
        val decoded = MtTargetSelectorState.decode("primary=NOPE;enabled=ALSO_NOPE")
        assertEquals(MtTarget.COMPOSE_MP, decoded.primary)
    }

    @Test
    fun switchAssessmentNamesRealLosses() {
        val state = MtTargetSelectorState.DEFAULT
        val assessment =
            mtAssessSwitch(
                state,
                MtTarget.ANDROID_XML,
                usedKinds = setOf("Column", "Conditional", "Card"),
                usedProps = setOf("padding", "onClick"),
            )
        assertEquals(listOf("Conditional"), assessment.unsupportedKinds)
        assertTrue(MtSwitchWarning.UNSUPPORTED_KINDS in assessment.warnings)
        assertTrue(MtSwitchWarning.STATIC_PREVIEW in assessment.warnings)
        assertTrue(assessment.needsConfirmation)
        assertTrue(assessment.summary().contains("Android XML"))
    }

    @Test
    fun cleanSwitchHasNoWarnings() {
        val assessment =
            mtAssessSwitch(
                MtTargetSelectorState.DEFAULT,
                MtTarget.FLUTTER,
                usedKinds = setOf("Column", "Text"),
                usedProps = setOf("padding"),
            )
        assertTrue(assessment.isClean)
    }

    @Test
    fun paletteBadgeMixesAcrossTargets() {
        val single = MtTargetSelectorState.DEFAULT
        assertEquals(MtPaletteBadge.NATIVE, mtPaletteBadge("Card", single))
        val multi = single.enable(MtTarget.HTML_CSS)
        assertEquals(MtPaletteBadge.MIXED, mtPaletteBadge("Card", multi))
        assertTrue(mtPaletteBadgeTooltip("Card", multi).contains("Compose"))
    }
}

class PreviewConfigTest {
    @Test
    fun defaultConfigUsesDefaultDevice() {
        val config = MtPreviewConfig.defaultFor(MtTarget.SWIFTUI)
        assertEquals("iphone-15", config.deviceId)
        assertEquals(MtOrientation.PORTRAIT, config.orientation)
        assertTrue(config.id.startsWith("swiftui-iphone-15"))
    }

    @Test
    fun orientationToggleSwapsSize() {
        val config = MtPreviewConfig.defaultFor(MtTarget.FLUTTER)
        val landscape = config.toggledOrientation()
        assertEquals(config.width, landscape.height)
        assertEquals(config.height, landscape.width)
        assertEquals(config, landscape.toggledOrientation())
    }

    @Test
    fun safeAreasDependOnDeviceClass() {
        val phone = MtPreviewConfig.defaultFor(MtTarget.COMPOSE_MP)
        assertTrue(phone.safeAreaInsets().top > 0.0)
        val desktop = MtPreviewConfig.defaultFor(MtTarget.REACT_WEB)
        assertEquals(MtInsets.ZERO, desktop.safeAreaInsets())
        assertTrue(phone.contentRect().height < phone.height)
    }

    @Test
    fun matrixRespectsBudgetAndKeepsEveryTarget() {
        val matrix =
            MtPreviewMatrix.build(
                targets = listOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER, MtTarget.HTML_CSS),
                devices = MtDevicePresets.ofClass(MtDeviceClass.PHONE).take(4),
                darkThemes = listOf(false, true),
                budget = 6,
            )
        assertEquals(6, matrix.size)
        assertTrue(matrix.wasTruncated)
        assertEquals(3, matrix.byTarget().keys.size)
        assertTrue(matrix.summary().contains("budget"))
    }

    @Test
    fun matrixDeduplicatesIdenticalConfigs() {
        val device = MtDevicePresets.byId("pixel-8")
        assertNotNull(device)
        val matrix =
            MtPreviewMatrix.build(
                targets = listOf(MtTarget.FLUTTER),
                devices = listOf(device, device),
            )
        assertEquals(1, matrix.requestedCount)
    }

    @Test
    fun sessionStaleTrackingAndRenderQueue() {
        var session =
            MtPreviewSession.forTargets(
                listOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER),
            )
        assertEquals(2, session.configs.size)
        session = session.documentEdited()
        assertEquals(2, session.staleCount)
        val queue = session.renderQueue()
        assertEquals(session.focused?.id, queue.first().id)
        session = session.markTargetRendered(MtTarget.COMPOSE_MP)
        assertEquals(1, session.staleCount)
        session = session.documentEdited()
        assertEquals(2, session.staleCount)
    }

    @Test
    fun sessionCloseMovesFocusToNeighbour() {
        var session =
            MtPreviewSession.forTargets(
                listOf(MtTarget.COMPOSE_MP, MtTarget.FLUTTER, MtTarget.HTML_CSS),
            )
        val firstId = session.configs[0].id
        session = session.focus(firstId).close(firstId)
        assertEquals(2, session.configs.size)
        assertEquals(session.configs[0].id, session.focusedId)
    }

    @Test
    fun tileLayoutColumnsRespectMinimumWidth() {
        val wide = mtPreviewTileLayout(count = 6, areaWidth = 1200.0)
        assertEquals(4, wide.columns)
        assertEquals(2, wide.rows)
        val narrow = mtPreviewTileLayout(count = 6, areaWidth = 300.0)
        assertEquals(1, narrow.columns)
        assertEquals(6, narrow.rows)
        val empty = mtPreviewTileLayout(count = 0, areaWidth = 800.0)
        assertEquals(0, empty.columns)
    }

    @Test
    fun devicePresetsAreConsistent() {
        val ids = MtDevicePresets.all.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        for (preset in MtDevicePresets.all) {
            assertTrue(preset.width > 0.0 && preset.height > 0.0)
            assertTrue(preset.density >= 1.0)
        }
        assertEquals(
            "galaxy-a05",
            MtDevicePresets.defaultFor(MtTarget.ANDROID_XML).id,
        )
    }

    @Test
    fun breakpointsBucketWidths() {
        assertEquals(MtBreakpoint.COMPACT, MtBreakpoint.forWidth(360.0))
        assertEquals(MtBreakpoint.MEDIUM, MtBreakpoint.forWidth(700.0))
        assertEquals(MtBreakpoint.EXPANDED, MtBreakpoint.forWidth(1000.0))
        assertEquals(MtBreakpoint.EXTRA_LARGE, MtBreakpoint.forWidth(2000.0))
    }
}

class DiagnosticsAndLossTest {
    private fun sampleDocument(): MtDocument {
        val root =
            MtNode(
                id = MtId("root"),
                kind = "Column",
                props = listOf(MtProp("padding", MtValue.Number(16.0))),
                children =
                    listOf(
                        MtNode(
                            id = MtId("title"),
                            kind = "Text",
                            props = listOf(MtProp("text", MtValue.Text("Hello"))),
                        ),
                        MtNode(
                            id = MtId("cond"),
                            kind = "Conditional",
                            children = listOf(MtNode(MtId("card"), "Card")),
                        ),
                        MtNode(
                            id = MtId("btn"),
                            kind = "Button",
                            props =
                                listOf(
                                    MtProp("label", MtValue.Text("Go")),
                                    MtProp("onClick", MtValue.Text("submit")),
                                ),
                        ),
                    ),
            )
        return MtDocument(
            id = MtId("doc"),
            name = "Sample",
            screens = listOf(MtScreen(MtId("s1"), "Home", root, "home")),
        )
    }

    @Test
    fun scanCountsNodesKindsAndProps() {
        val scan = mtScanDocument(sampleDocument())
        assertEquals(5, scan.nodeCount)
        assertEquals(1, scan.kindCount("Text"))
        assertEquals(1, scan.propCount("onClick"))
        assertEquals(3, scan.maxDepth)
    }

    @Test
    fun nodePathFindsAncestry() {
        val path = mtNodePath(sampleDocument(), MtId("card"))
        assertEquals(listOf("root", "cond", "card"), path.map { it.value })
        assertTrue(mtNodePath(sampleDocument(), MtId("nope")).isEmpty())
    }

    @Test
    fun predictedLossesFlagUnsupportedOnXml() {
        val losses = mtPredictLosses(sampleDocument(), MtTarget.ANDROID_XML)
        assertTrue(
            losses.any {
                it.category == MtLossCategory.UNSUPPORTED_KIND && it.kind == "Conditional"
            },
        )
        assertTrue(
            losses.any {
                it.category == MtLossCategory.DROPPED_PROP && it.prop == "onClick"
            },
        )
        val composeLosses = mtPredictLosses(sampleDocument(), MtTarget.COMPOSE_MP)
        assertTrue(
            composeLosses.none {
                it.category == MtLossCategory.UNSUPPORTED_KIND
            },
        )
    }

    @Test
    fun lossBoardAcknowledgementAndExportGate() {
        val document = sampleDocument()
        var board =
            MtLossBoard().refreshPredictions(
                document,
                listOf(MtTarget.ANDROID_XML),
            )
        assertTrue(board.blocksExport(MtTarget.ANDROID_XML))
        board = board.acknowledgeAll(MtTarget.ANDROID_XML)
        assertFalse(board.blocksExport(MtTarget.ANDROID_XML))
        assertEquals(0, board.unacknowledgedFor(MtTarget.ANDROID_XML))
        assertTrue(board.summaryLine(MtTarget.ANDROID_XML).contains("unsupported"))
        val fidelity = board.fidelity(MtTarget.ANDROID_XML, nodeCount = 5)
        assertTrue(fidelity in 0.0..1.0)
    }

    @Test
    fun backendLossesReplacePredictions() {
        val result =
            MtGenerationResult(
                target = MtTarget.FLUTTER,
                files = listOf(MtGeneratedFile("lib/home.dart", "code")),
                losses = listOf("Card elevation approximated"),
            )
        val board =
            MtLossBoard()
                .refreshPredictions(sampleDocument(), listOf(MtTarget.FLUTTER))
                .withBackendResult(result)
        assertEquals(1, board.lossesFor(MtTarget.FLUTTER).size)
        assertEquals(
            MtLossCategory.BACKEND_REPORTED,
            board.lossesFor(MtTarget.FLUTTER).first().category,
        )
    }

    @Test
    fun diagnosticBoardAggregatesAndFilters() {
        var board = MtDiagnosticBoard()
        board =
            board.withTargetResult(
                MtTarget.FLUTTER,
                listOf(
                    MtDiagnostic("MT001", "error", "Unsupported", MtId("cond")),
                    MtDiagnostic("MT010", "warning", "Small target", MtId("btn")),
                ),
            )
        board =
            board.withTargetResult(
                MtTarget.COMPOSE_MP,
                listOf(MtDiagnostic("MT012", "info", "No description", MtId("btn"))),
            )
        assertEquals(1, board.errorCount)
        assertEquals(1, board.warningCount)
        assertTrue(board.blocksExport)
        assertEquals(listOf(MtTarget.FLUTTER), board.blockingTargets())
        assertEquals(setOf(MtId("cond")), board.errorNodeIds())
        assertEquals(2, board.forNode(MtId("btn")).size)
        val errorsOnly =
            board.withFilter(
                MtDiagnosticFilter(severities = setOf(MtSeverity.ERROR)),
            )
        assertEquals(1, errorsOnly.visible.size)
        val searched = board.withFilter(MtDiagnosticFilter(query = "small"))
        assertEquals(1, searched.visible.size)
    }

    @Test
    fun suppressionSurvivesRegeneration() {
        var board =
            MtDiagnosticBoard().withTargetResult(
                MtTarget.FLUTTER,
                listOf(MtDiagnostic("MT001", "error", "Unsupported", MtId("cond"))),
            )
        val diagnostic = board.all.first()
        board = board.suppress(diagnostic)
        assertFalse(board.blocksExport)
        assertEquals(0, board.visible.size)
        board =
            board.withTargetResult(
                MtTarget.FLUTTER,
                listOf(MtDiagnostic("MT001", "error", "Unsupported again", MtId("cond"))),
            )
        assertEquals(0, board.visible.size)
        assertEquals(1, board.suppressedCount)
    }

    @Test
    fun diagnosticCatalogExplainsCodes() {
        val info = MtDiagnosticCatalog.info("MT001")
        assertNotNull(info)
        assertTrue(info.fixHint.isNotEmpty())
        assertEquals("MT999", MtDiagnosticCatalog.title("MT999"))
        assertTrue(MtDiagnosticCatalog.all.size >= 50)
    }

    @Test
    fun exportPlanBlocksAndPredicts() {
        val document = sampleDocument()
        val predicted =
            MtExportPlan.predictFiles(
                document,
                listOf(MtTarget.FLUTTER, MtTarget.ANDROID_XML),
            )
        assertTrue(predicted.any { it.path.endsWith("home.dart") })
        assertTrue(predicted.any { it.path.endsWith("screen_home.xml") })
        val result =
            MtGenerationResult(
                target = MtTarget.FLUTTER,
                files = listOf(MtGeneratedFile("lib/home.dart", "x".repeat(100))),
            )
        val plan =
            MtExportPlan.build(
                results = listOf(result),
                diagnostics = MtDiagnosticBoard(),
                losses = MtLossBoard(),
                existingPaths = setOf("lib/home.dart"),
            )
        assertTrue(plan.canExportAll)
        assertEquals(1, plan.steps.first().overwriteCount)
        assertTrue(plan.pathConflicts().isEmpty())
    }

    @Test
    fun editorStateSwitchPreservesSelectionAndViewport() {
        val document = sampleDocument()
        var state = MtEditorState.forDocument(document)
        state = state.withSelection(MtSelectionState().select(MtId("btn")))
        state = state.withViewport(MtViewport(2.0, 10.0, 20.0))
        state =
            state
                .enableTarget(MtTarget.ANDROID_XML)
                .selectTarget(MtTarget.ANDROID_XML)
                .documentEdited(document)
        assertEquals(MtId("btn"), state.selection.primary)
        assertEquals(2.0, state.viewport.scale)
        assertTrue(state.previews.configs.any { it.target == MtTarget.ANDROID_XML })
        assertFalse(state.canExport)
        assertTrue(state.statusLine().contains("Android XML"))
    }

    @Test
    fun editorStateEncodeDecodeRoundTrip() {
        val state =
            MtEditorState()
                .selectTarget(MtTarget.FLUTTER)
                .withViewport(MtViewport(1.5, 4.0, 8.0))
                .withTool(MtTool.HAND)
        val decoded = MtEditorState.decode(state.encode())
        assertEquals(MtTarget.FLUTTER, decoded.primaryTarget)
        assertEquals(1.5, decoded.viewport.scale)
        assertEquals(MtTool.HAND, decoded.tool)
    }

    @Test
    fun propVisibilityReflectsTargetSupport() {
        val node =
            MtNode(
                MtId("btn"),
                "Button",
                props = listOf(MtProp("onClick", MtValue.Text("go"))),
            )
        val xmlState =
            MtTargetSelectorState.DEFAULT
                .selectPrimary(MtTarget.ANDROID_XML)
        val rows = MtPropVisibilityLogic.rows(node, xmlState)
        val onClick = rows.first { it.name == "onClick" }
        assertEquals(MtPropVisibility.DISABLED, onClick.visibility)
        assertFalse(onClick.isEditable)
        assertEquals(
            "route",
            MtPropVisibilityLogic.replacementFor("onClick", MtTarget.ANDROID_XML),
        )
    }

    @Test
    fun previewDiffDetectsChanges() {
        val before = IntArray(100) { 0xFF000000.toInt() }
        val after = before.copyOf()
        after[55] = 0xFFFFFFFF.toInt()
        val stats = MtPreviewDiff.compare(before, after)
        assertEquals(1, stats.changedPixels)
        assertTrue(stats.isSignificant())
        val bounds = MtPreviewDiff.changedBounds(before, after, width = 10)
        assertNotNull(bounds)
        assertEquals(5.0, bounds.left)
        assertEquals(5.0, bounds.top)
        assertTrue(MtPreviewDiff.compare(before, before).isIdentical)
    }
}
