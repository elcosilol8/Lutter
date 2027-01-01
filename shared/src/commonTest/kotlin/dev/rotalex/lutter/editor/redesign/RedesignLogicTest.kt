package dev.rotalex.lutter.editor.redesign

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RedesignLogicTest {
    @Test
    fun auditIsClean() {
        assertTrue(RdRedesignAudit.passes(), RdRedesignAudit.report())
    }

    @Test
    fun everyScreenHasOnePrimaryAndOverflowRest() {
        assertEquals(8, RdScreens.all.size)
        for (screen in RdScreens.all) {
            assertEquals(RdActionRole.PRIMARY, screen.primaryAction.role)
            assertTrue(screen.overflowActions.all { it.inOverflow() })
            assertFalse(RdActionPolicy.looksDestructive(screen.primaryAction.label))
        }
    }

    @Test
    fun policyFlagsManyButtons() {
        val surface =
            RdSurfaceSpec(
                "card",
                listOf(
                    RdActionSpec("Save", RdActionRole.PRIMARY),
                    RdActionSpec("Delete", RdActionRole.OVERFLOW),
                ),
                labelledButtonCount = 3,
            )
        val kinds = RdActionPolicy.audit(surface).map { it.kind }
        assertTrue(RdViolationKind.SECONDARY_AS_BUTTON in kinds)
    }

    @Test
    fun normalizeDemotesExtraPrimaries() {
        val normalized =
            RdActionPolicy.normalize(
                listOf(
                    RdActionSpec("Save", RdActionRole.PRIMARY),
                    RdActionSpec("Publish", RdActionRole.PRIMARY),
                ),
            )
        assertEquals(1, normalized.count { it.role == RdActionRole.PRIMARY })
        assertEquals(RdActionRole.OVERFLOW, normalized[1].role)
    }

    @Test
    fun contrastCommitmentsHoldInBothModes() {
        assertTrue(RdContrastCommitments.allPass())
        assertTrue(rdContrastRatio(0xFF000000, 0xFFFFFFFF) > 20.0)
    }

    @Test
    fun tokensAreUniqueAndDeclared() {
        assertTrue(RdTokens.duplicateNames().isEmpty())
        assertTrue(RdComponents.withUndeclaredTokens().isEmpty())
        assertEquals(1, RdComponents.labelledButtons().size)
        assertTrue(RdColorRoles.undocumentedTokens().isEmpty())
        assertTrue(RdTypographyUsage.undocumentedTokens().isEmpty())
    }

    @Test
    fun paneAllocationProtectsCanvas() {
        val wide = RdPaneAllocator.allocate(1600.0, 900.0)
        assertEquals(RdPaneArrangement.THREE_PANE, wide.arrangement)
        assertTrue(wide.canvasProtected())
        val narrow = RdPaneAllocator.allocate(1000.0, 700.0)
        assertTrue(narrow.canvas.width >= RdBreakpoints.MIN_CANVAS_WIDTH_DP)
        val mobile = RdPaneAllocator.allocate(360.0, 640.0)
        assertEquals(RdFormFactor.MOBILE, mobile.formFactor)
        assertTrue(mobile.bottomBar != null)
        assertTrue(mobile.rail == null)
    }

    @Test
    fun responsiveTableAgreesWithBreakpoints() {
        for (width in listOf(320.0, 599.0, 600.0, 899.0, 900.0, 1239.0, 1240.0, 1920.0)) {
            assertTrue(RdResponsiveRules.agreesAt(width), "width " + width)
        }
    }

    @Test
    fun layoutsCompleteAndOverflowConsistent() {
        assertTrue(RdScreenLayouts.incompleteScreens().isEmpty())
        assertTrue(RdScreenLayouts.overflowConsistent())
        assertTrue(RdNavigation.allResolve())
        assertTrue(RdNavigation.allIconsDeclared())
        assertEquals(4, RdNavigation.visibleItems(RdFormFactor.MOBILE).size)
        assertEquals(4, RdNavigation.overflowItems(RdFormFactor.MOBILE).size)
    }

    @Test
    fun stateAndDensityTablesCoverEveryComponent() {
        assertTrue(RdStateMatrix.missingComponents().isEmpty())
        assertTrue(RdStateMatrix.undeclaredRows().isEmpty())
        assertTrue(RdDensityTable.missingComponents().isEmpty())
        assertTrue(RdDensityTable.nonMonotonic().isEmpty())
    }

    @Test
    fun layerTreeFlattensAndFilters() {
        val roots = RdLayerTree.sampleTree()
        val collapsed = RdLayerTree.flatten(roots, emptySet())
        assertEquals(1, collapsed.size)
        val expanded = RdLayerTree.flatten(roots, RdLayerTree.allBranchIds(roots))
        assertTrue(expanded.size > 6)
        val filtered = RdLayerTree.filter(roots, "title")
        assertEquals(listOf("Home", "Hero", "Title"), RdLayerTree.pathTo(filtered, "hero-title"))
    }

    @Test
    fun paletteAndCommandSearchRankPrefixFirst() {
        assertEquals("Button", RdPalette.search("but").first().name)
        assertEquals("Export project", RdCommands.search("export p").first().label)
        assertTrue(RdCommands.duplicateShortcuts().isEmpty())
        assertTrue(RdCommands.duplicateLabels().isEmpty())
    }

    @Test
    fun overflowMenusKeepDestructiveLast() {
        assertTrue(RdOverflowMenus.ruleBreakers().isEmpty())
        for (screen in RdScreens.all) {
            assertTrue(RdOverflowMenus.forScreen(screen.id) != null, screen.id)
        }
    }

    @Test
    fun copyDeckMatchesScreenSpecs() {
        assertTrue(RdCopyDeck.ruleBreakers().isEmpty())
        assertTrue(RdCopyDeck.primaryMismatches().isEmpty())
        assertTrue(RdSearch.missingScreens().isEmpty())
    }

    @Test
    fun validationClampsAndRejects() {
        assertEquals(100.0, RdValidation.commit("opacity", "140"))
        assertEquals(0.0, RdValidation.commit("opacity", "-5"))
        assertEquals(null, RdValidation.commit("opacity", "abc"))
        assertTrue(RdValidation.validRoute("/detail/:id"))
        assertFalse(RdValidation.validRoute("detail"))
    }

    @Test
    fun manifestMatchesScreens() {
        assertEquals(16, RdPreviewManifest.expectedCount())
        assertEquals(16, RdPreviewManifest.all().size)
        val desktop = RdPreviewManifest.forFormFactor(RdFormFactor.DESKTOP).first()
        assertEquals(1600, desktop.widthPx())
        assertEquals(900, desktop.heightPx())
        val mobile = RdPreviewManifest.forFormFactor(RdFormFactor.MOBILE).first()
        assertEquals(720, mobile.widthPx())
        assertEquals(1280, mobile.heightPx())
        assertEquals("canvas-inspector-desktop.png", desktop.fileName())
    }

    @Test
    fun inCourseLanesDeclaredNotHidden() {
        val touching = RdScreens.touchingInCourseLanes().map { it.id }
        assertEquals(listOf("pages", "code-view", "theme-tokens"), touching)
    }

    @Test
    fun miscCataloguesAreConsistent() {
        assertTrue(RdGestures.ruleBreakers().isEmpty())
        assertTrue(RdTransientSurfaces.vagueDialogs().isEmpty())
        assertTrue(RdStatusLine.undeclared().isEmpty())
        assertTrue(RdTokenUsage.offenders().isEmpty())
        assertTrue(RdHighContrast.undeclared().isEmpty())
        assertTrue(RdPages.startPageViolations(RdPages.sample).isEmpty())
        assertTrue(RdCodeView.undeclaredRoleTokens().isEmpty())
        assertTrue(RdPropertyCatalog.commonLabels().contains("visible"))
    }

    @Test
    fun tokensMatchRealDevTheme() {
        assertTrue(RdRealBase.allTokensDeclared())
        assertTrue(RdRealBase.valuesMatchTheme())
        assertEquals(0xFF3F51B5, RdTokens.color("accent")?.lightArgb)
        assertEquals(0xFFBAC3FF, RdTokens.color("accent")?.darkArgb)
        assertEquals(0xFFFBF8FF, RdTokens.color("surfacePanel")?.lightArgb)
        assertEquals(0xFF131318, RdTokens.color("surfacePanel")?.darkArgb)
        assertEquals(0xFFE3E1EC, RdTokens.color("surfaceCanvas")?.lightArgb)
        assertEquals(0xFF00696E, RdTokens.color("success")?.lightArgb)
        assertEquals(listOf(4, 8, 12, 16, 24), RdRealBase.spacingDp)
        assertEquals(listOf(4, 8, 12, 16, 24), RdRealBase.shapeDp)
        assertTrue(RdRealBase.components.size >= 10)
        assertTrue(RdRealBase.derivedTokens.all { RdTokens.hasColor(it) })
    }

    @Test
    fun iconsAreRealMaterialNames() {
        assertTrue(RdIcons.all.all { it.glyph.startsWith("Icons.") })
        assertEquals("Icons.Filled.MoreVert", RdIcons.byId("overflow")?.glyph)
        assertEquals("Icons.Filled.Layers", RdIcons.byId("layers")?.glyph)
        assertEquals("Icons.Filled.Code", RdIcons.byId("code")?.glyph)
    }
}
