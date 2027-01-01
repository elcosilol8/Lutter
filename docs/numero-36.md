# 36. HTML/CSS backend

- Module: `:core:codegen`
- Package: `dev.rotalex.lutter.codegen.multitarget.html`
- Base: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
- Status: delivered in zip, not closed. Close only after merge, green CI on the exact merge SHA, and verification against `dev`.

## What it is

Complete new implementation for this number, additive only: it does not modify
the existing Kotlin/Compose engine, Analyzer/ResolvedDocument, or in-flight
lanes 15/16 and 4/5. Declared losses per target are reported, never hidden;
no parity is faked between targets.

## Files in this zip for this number (30 files, 7513 lines in matched paths)

- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlA11y.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlCollectionRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlContainerRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlContext.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlCss.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlCssBackend.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlDiagnostics.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlDocumentRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlEscaping.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlFormRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlIcons.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlLayout.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlMediaRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlMeta.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlNavigationRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlNodeRenderer.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlReadme.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlResources.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlResponsive.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlScript.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlTheme.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlUtilities.kt`
- `core/codegen/src/commonMain/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlValues.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlA11yFormTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlBackendTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlDiagnosticsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlKindsTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlMetaTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlResourcesTest.kt`
- `core/codegen/src/commonTest/kotlin/dev/rotalex/lutter/codegen/multitarget/html/HtmlThemeCssTest.kt`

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
