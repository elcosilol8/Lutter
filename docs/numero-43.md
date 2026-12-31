# 43. Prototyping and navigation (related: 23)

- Module: `:core:analysis`
- Package: `dev.rotalex.lutter.analysis.multitarget`
- Base: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
- Status: delivered in zip, not closed. Close only after merge, green CI on the exact merge SHA, and verification against `dev`.

## What it is

Complete new implementation for this number, additive only: it does not modify
the existing Kotlin/Compose engine, Analyzer/ResolvedDocument, or in-flight
lanes 15/16 and 4/5. Declared losses per target are reported, never hidden;
no parity is faked between targets.

## Files in this zip for this number (11 files, 4174 lines in matched paths)

- `apps/editor/src/commonMain/kotlin/dev/rotalex/lutter/editor/multitarget/PrototypePreview.kt`
- `apps/editor/src/commonTest/kotlin/dev/rotalex/lutter/editor/multitarget/PrototypePreviewTest.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoExplorer.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGraph.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGraphDiff.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoGuard.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoModel.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoReplay.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoStateMachine.kt`
- `core/analysis/src/commonMain/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoTransition.kt`
- `core/analysis/src/commonTest/kotlin/dev/rotalex/lutter/analysis/multitarget/ProtoTest.kt`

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
