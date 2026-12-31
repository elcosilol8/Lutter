# 33. Flutter/Dart backend

- Module: `:core:codegen`
- Package: `dev.rotalex.lutter.codegen.multitarget.flutter`
- Base: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
- Status: delivered in zip, not closed. Close only after merge, green CI on the exact merge SHA, and verification against `dev`.

## What it is

Complete new implementation for this number, additive only: it does not modify
the existing Kotlin/Compose engine, Analyzer/ResolvedDocument, or in-flight
lanes 15/16 and 4/5. Declared losses per target are reported, never hidden;
no parity is faked between targets.

## Files in this zip for this number (46 files, 13828 lines in matched paths)

- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/DartLiteral.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/DartNames.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/DartSourceCheck.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/DartWriter.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterAccessibility.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterActions.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterBackend.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterColors.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterComponents.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterContainers.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterContext.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterControls.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterDiagnostics.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterFormValidation.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterIcons.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterImports.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterLayout.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterLocalization.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterLosses.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterNavigation.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterNodeCatalog.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterOptions.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterProject.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterProps.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterResources.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterResponsive.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterScreens.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterState.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterTheme.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterTypography.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterValidation.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterWidgets.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/DartNamesLiteralTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterAccessibilityFormTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterCatalogGoldenTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterColorsTypographyTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterFixtures.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterGoldenTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterLocalizationTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterMoreWidgetsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterProjectTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterStateActionsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterStrategyMatrixTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterThemeComponentsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterValidationLossesTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/flutter/FlutterWidgetsTest.kt`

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
