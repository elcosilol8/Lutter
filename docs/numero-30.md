# 30. IR validation, migration, diff and undo

- Module: `:core:model`
- Package: `dev.rotalex.lutter.model.multitarget`
- Base: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
- Status: delivered in zip, not closed. Close only after merge, green CI on the exact merge SHA, and verification against `dev`.

## What it is

Complete new implementation for this number, additive only: it does not modify
the existing Kotlin/Compose engine, Analyzer/ResolvedDocument, or in-flight
lanes 15/16 and 4/5. Declared losses per target are reported, never hidden;
no parity is faked between targets.

## Files in this zip for this number (65 files, 32104 lines in matched paths)

- `core/builtins/src/commonMain/kotlin/dev/rotalex/lutter/builtins/multitarget/MtCatalog.kt`
- `core/builtins/src/desktopTest/kotlin/dev/rotalex/lutter/builtins/multitarget/MtCatalogTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/MtTestDocuments.kt`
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
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliCommands.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliEngine.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliSupport.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtDiagnosticCatalog.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtDocumentCodec.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtKindRules.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtPropRules.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtTargets.kt`
- `tools/cli/src/main/kotlin/dev/rotalex/lutter/cli/multitarget/MtValidator.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtCliCoreTest.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtKindRulesTest.kt`
- `tools/cli/src/test/kotlin/dev/rotalex/lutter/cli/multitarget/MtPropRulesTest.kt`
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
