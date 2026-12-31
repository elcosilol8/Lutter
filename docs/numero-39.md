# 39. Multi-target CLI backend

- Module: `:tools:cli`
- Package: `dev.rotalex.lutter.cli.multitarget`
- Base: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
- Status: delivered in zip, not closed. Close only after merge, green CI on the exact merge SHA, and verification against `dev`.

## What it is

Complete new implementation for this number, additive only: it does not modify
the existing Kotlin/Compose engine, Analyzer/ResolvedDocument, or in-flight
lanes 15/16 and 4/5. Declared losses per target are reported, never hidden;
no parity is faked between targets.

## Files in this zip for this number (216 files, 96778 lines in matched paths)

- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/AutoLayout.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/AutoLayoutSolver.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/CapabilityMatrix.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Clipboard.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/CommandPalette.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/ContextActions.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/CursorLogic.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/DevicePresets.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Diagnostics.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/DocumentValidation.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/DragDrop.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/EditorState.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/ExportPlan.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Geo.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Gestures.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/GridSnap.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Handles.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/LayoutPresets.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/LossReport.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/NavigationGraph.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/NodeFactory.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/NodeTreeOps.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/OutlineLogic.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/PreviewConfig.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/PropMatrix.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/PropVisibility.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/PrototypePreview.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Scales.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/ScreenTabs.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Selection.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/SpacingTools.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/TargetCatalog.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/TargetComparison.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/TargetSelector.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/ThemeContrast.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/Viewport.kt`
- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/WorkspaceLayout.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/AutoLayoutTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/EdgeCasesTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/GoldenPresetsTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/HandlesActionsTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/NavigationCursorTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/OutlinePreviewDataTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/PrototypePreviewTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/SelectionViewportTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/TargetComparisonTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/TargetLogicTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/TreeOpsClipboardTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/ValidationDefectTest.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/WorkspaceLayoutTest.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ApiDocs.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ApiSurface.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ApiUsage.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/BuildCache.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/BuildScheduler.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ChangeImpact.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/Changelog.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/Hashing.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/IncrementalEngine.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/IncrementalModel.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/IncrementalPersistence.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PerfBudget.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginAudit.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginCatalog.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginKeyRotation.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginManifestJson.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginModel.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginResolver.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginSandbox.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginTrust.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoExplorer.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGraph.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGraphDiff.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGuard.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoModel.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoReplay.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoStateMachine.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoTransition.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ReleaseEvidence.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ReleasePlan.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ReleaseTrain.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/SemVer.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/WatchPlanner.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/IncrementalTest.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/LaneJExtra2Test.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/LaneJExtra3Test.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/LaneJExtraTest.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/PluginTest.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoTest.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/ReleaseTest.kt`
- `core/builtins/src/commonMain/kotlin/dev/rotalex/lutter/builtins/multitarget/MtCatalog.kt`
- `core/builtins/src/desktopTest/kotlin/dev/rotalex/lutter/builtins/multitarget/MtCatalogTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/AndroidKindCoverageTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/AndroidXmlBackendTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ComposeBackendTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ComposeKindCoverageTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/MtTestDocuments.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactNativeBackendTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactNativeGoldenTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactNativeUnitsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactWebBackendTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactWebGoldenTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/ReactWebUnitsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/RnRwGeneratedTestsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/RnRwStoriesAuditTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/RnRwTestFixtures.kt`
- `core/editing/src/commonMain/kotlin/dev/rotalex/lutter/editing/multitarget/DesktopPanels.kt`
- `core/editing/src/commonMain/kotlin/dev/rotalex/lutter/editing/multitarget/DocumentManagement.kt`
- `core/editing/src/commonMain/kotlin/dev/rotalex/lutter/editing/multitarget/ShortcutsPalette.kt`
- `core/editing/src/commonMain/kotlin/dev/rotalex/lutter/editing/multitarget/TouchShell.kt`
- `core/editing/src/commonTest/kotlin/dev/rotalex/lutter/editing/multitarget/DesktopPanelsTest.kt`
- `core/editing/src/commonTest/kotlin/dev/rotalex/lutter/editing/multitarget/DocumentManagementTest.kt`
- `core/editing/src/commonTest/kotlin/dev/rotalex/lutter/editing/multitarget/ShortcutsPaletteTest.kt`
- `core/editing/src/commonTest/kotlin/dev/rotalex/lutter/editing/multitarget/TouchShellTest.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtAccessibility.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtBindings.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtBuilders.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtCapabilities.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtCore.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtDiff.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtDocumentOps.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtExpansion.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtExpressions.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtIds.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtJson.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtJsonCodec.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtJsonShape.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtKindCatalog.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtMerge.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtMigrations.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtNodeDefaults.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtNormalization.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtPropCatalog.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtQuery.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtReport.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtSamples.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtStateSchema.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtTemplates.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtTextCatalog.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtTokens.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtTree.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtUndo.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtValidation.kt`
- `core/model/src/commonMain/kotlin/dev/rotalex/lutter/model/multitarget/MtValues.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtAccessibilityCapabilitiesTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtBuildersTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtCatalogTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtCoreTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtDefaultsShapeTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtDiffUndoTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtExpansionTextTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtExpressionsTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtJsonCodecTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtJsonTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtMergeIntegrityTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtMigrationsTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtQueryNormalizationTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtStateNavigationTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtTemplatesTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtTokensBindingsTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtTreeTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtValidationTest.kt`
- `core/model/src/commonTest/kotlin/dev/rotalex/lutter/model/multitarget/MtValuesTest.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Accessibility.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Animation.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Binding.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Diagnostics.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/DisplayList.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Events.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Expression.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Geometry.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Input.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/KindSpec.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/LayoutEngine.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Navigation.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/PlacedTree.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Preview.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Runtime.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/ScrollPhysics.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/StateStore.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/TextLayout.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Theming.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/Utilities.kt`
- `core/runtime/src/commonMain/kotlin/dev/rotalex/lutter/runtime/multitarget/ValueOps.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/ExpressionTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/GeometryTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/GoldenMatrixTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/KindSmokeTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/LayoutTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/NavigationTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/RuntimeTest.kt`
- `core/runtime/src/desktopTest/kotlin/dev/rotalex/lutter/runtime/multitarget/TestSupport.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/CliArgs.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/CliJson.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/CliProject.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliCommands.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliEngine.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliSupport.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtDiagnosticCatalog.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtDocumentCodec.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtKindRules.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtPropRules.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtTargets.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtValidator.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/CliTestHelpers.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliCoreTest.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtKindRulesTest.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtPropRulesTest.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpDocumentCodec.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpJson.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpProtocol.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpServer.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpToolCatalog.kt`
- `tools/mcp/src/main/kotlin/dev/rotalex/lutter/mcp/multitarget/McpValidator.kt`
- `tools/mcp/src/test/kotlin/dev/rotalex/lutter/mcp/multitarget/McpTestHelpers.kt`
- `tools/mcp/src/test/kotlin/dev/rotalex/lutter/mcp/multitarget/MtMcpServerTest.kt`

## Integration

Copy each file to the same relative path in the repo. Wire only where
PROMPT.md says; generic reusable UI belongs in `core/ui`, local surfaces stay
local. No new dependencies. `rootLibs` is untouched.

## Tests

Kotlin tests ship beside the code in the module test tree and were compiled
and run standalone with kotlinc + JRE 21 before packaging (see README.md for
the exact joint count). Gradle/CI verification is the repo agent's gate:
`gradle check verifyModuleGraph checkKotlinAbi` on the exact commit.

## Left for the repo agent

Wiring into existing registries/shells (exact insertions in PROMPT.md),
Spotless formatting, ABI dumps if the module requires them, goldens recorded
only as a deliberate reviewed dispatch, and PLAN.md truth updates with
file:line or named-test evidence beside every claim.

## Close criterion

Merged to `dev`, required checks green on the exact merge SHA, behavior
verified against code (not PLAN/CI summary), no deferrals, no new `@Ignore`,
no deleted/renamed/replaced named tests.
