# Prompt for the Lutter repo agent — multi-target engine, chained PRs

You receive a zip of complete new code (926 Kotlin files, 346,678 lines of
code + tests, plus 16 redesign PNG assets) written against `origin/dev` at
`d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`. This is the 300k expansion of
the earlier 152k package: same numbers, deepened by additive `deepening/`
subpackages per module plus an editor UI redesign (`editor/redesign/`
logic + `assets/redesign/` images with index). Read
`docs/expansion-300k.md` first for the lane map. The redesign preview file
`editor/redesign/preview/RedesignPreviews.kt` is render-only Fast Compose
code: exclude it from the app source set. Copy files to the same relative
paths. Read `AGENTS.md` first and load the skills it mandates for each area
touched. Artifacts in English, KDoc only, no inline `//` comments, no new
dependencies, never edit `rootLibs`, Gradle is CI-only (never run it locally;
local ktlint pre-checks are UNVERIFIED-CI until CI passes on the exact commit).

## Delivery shape: chained PRs, never one mega PR

Create a central integration branch from `dev`, then chained PRs into it by
lane, in this order, each squash-merged with required checks green on its
exact SHA before the next lane rebases:

1. PR-A numbers 29+30 — `core/model` multi-target IR, validation, migration,
   diff/undo, neutral JSON, plus `model/.../deepening` (rule engine,
   migrations, merge, journal, query, graph). No wiring into existing
   Analyzer/ResolvedDocument yet; additive layer only.
2. PR-B number 31 — `core/runtime` agnostic runtime on the IR, plus
   `runtime/.../deepening` (layout solvers, state, gestures, navigation,
   animation, semantics, theming).
3. PR-C numbers 32+38 — Compose Multiplatform and Android XML backends,
   plus `codegen/.../deepening/compose` and `deepening/androidxml`
   component emitters.
4. PR-D number 33 — Flutter/Dart backend plus `deepening/flutter`.
5. PR-E numbers 34+35 — React Native and React web backends plus
   `deepening/reactnative` and `deepening/reactweb`.
6. PR-F numbers 36+37 — HTML/CSS and SwiftUI backends plus
   `deepening/htmlcss` and `deepening/swiftui`.
7. PR-G number 47 — backend registry and cross-target consistency.
8. PR-H numbers 39+40 — CLI and MCP backends plus their `deepening`
   logic. Wiring: register the new multi-target commands/tools in the
   existing CLI/MCP registries with the smallest possible diff; do not
   restructure existing commands.
9. PR-I number 41 + logic 7, 8, 9, 10, 11, 12 — editor multi-target logic,
   editor `deepening`, and the UI redesign logic + assets
   (`editor/redesign/`, `assets/redesign/`; preview file excluded).
   Do not touch in-flight surfaces 15/16 (pages/code) or 4/5 (theme/resources);
   wiring into the editor shell is minimal and declared in the PR body.
   Generic reusable UI goes to `core/ui`; local surfaces stay local.
10. PR-J logic 17, 18, 19, 20 + number 42 — editing logic and catalog.
11. PR-K numbers 43, 44, 45, 46 — analysis: prototyping, incremental,
    plugins/trust, release/API.
12. Final PR: central integration branch -> `dev`, squash, conventional title.

Each PR body lists its numbers, files, tests run with exact counts, and the
close criterion from `docs/numero-XX.md`. A number closes only after merge +
green required checks on the exact merge SHA + verification against `dev`.

## Hard rules

- Deferrals are forbidden. New `@Ignore` is forbidden. Deleting, renaming or
  replacing a named test is failure. If something is impossible, stop and
  report before opening the PR; never defer silently inside it.
- Never fake green: no silent baseline/threshold/golden changes, no raised
  tolerances. Snapshot verify only in CI; recording goldens is a separate
  deliberate reviewed dispatch.
- Existing Kotlin/Compose behavior must not break: additive packages only,
  existing engine paths unchanged unless a PR body declares the exact wiring
  diff and why.
- Declared losses per target stay declared; never claim parity a backend
  does not have.
- PLAN.md stays truthful: dated Delivered records, Status column updated,
  every claim with `file:line` or named-test evidence beside it. If docs and
  code disagree, the docs are the bug.
- Final report per PR audits the exact commit line by line; summarizing
  PLAN.md or green CI is not a report.

## Verification required

- `gradle -p build-logic :convention:check` when build-logic is touched.
- `gradle check verifyModuleGraph checkKotlinAbi` (warnings are errors).
- Coverage: `gradle koverLog koverHtmlReport koverVerify` on main-gate success.
- Required checks on `dev`: Build, test and verify; Branch type and PR title;
  Runtime versus generated code; Fuzz batch of generated documents.
- Packaging verification already done standalone (kotlinc 2.1.0 + JRE 21,
  chunked joint compile exit 0 with 0 errors and 0 warnings, joint test run 6,136 passed, 0 failed, 0 skipped) does not
  replace CI on the exact commit; mark anything else UNVERIFIED-CI.
