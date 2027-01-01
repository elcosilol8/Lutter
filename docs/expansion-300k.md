# Expansion to 300k — what was added on top of the 152k package

Origin: Jessica asked (2026-12-30) to raise the Lutter multi-target zip from
~150k to ~300k lines, plus an editor UI redesign with rendered assets.
Base unchanged: `origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`
(re-fetched and re-verified before packaging; it had not moved).
Destination: copy every file to the same relative path in the repo.
Only added files; no existing repo file is replaced. In-course lanes
4, 5, 15, 16 are not stepped on (pages/code/theme redesign screens are
design-only, declared in `assets/redesign/INDEX.md`).

## Totals (real, counted with wc -l over .kt files)

- 926 Kotlin files, 346,678 lines (code + tests), of which the expansion
  added 516 files / 194,594 lines over the 410 files / 152,084 lines base.
- 2,185 of those lines are `editor/redesign/preview/RedesignPreviews.kt`,
  render-only Fast Compose preview code, declared and excluded from the
  app source set and from the joint compile.
- 6,136 `@Test` methods in the tree. Assets (16 PNG, ~2 MB) are images and
  are never counted as lines.

## Added by lane (all additive, `deepening/` subpackages unless noted)

- A `core/model` deepening (+25,333): validation rule engine with 382
  concrete rules, 78 schema migration transforms v1→v14, diff/patch/
  three-way merge, undo journal, canonical JSON + pure-Kotlin SHA-256,
  IR query language, graph algorithms, constraints, capability matrix.
- B `core/runtime` deepening (+20,026): flex/grid/stack layout solvers,
  state binding, event/gesture state machines, navigation + deep links,
  animation/springs/timeline, focus, semantics, theming, color science.
- C `core/codegen` deepening/compose + androidxml (+41,102): 97 Compose
  component emitters and 72 Android XML widget emitters with distinct
  prop/semantics mappings, import optimizer, formatter, golden diff,
  state hoisting, data binding, styles/themes/drawables.
- D `core/codegen` deepening/flutter + reactnative + reactweb (+31,522):
  per-component emitters for the 31 IR kinds per target, type/expression
  transpilation, theme/style systems, declared-loss reporting.
- E `core/codegen` deepening/htmlcss + swiftui (+24,949): semantic HTML
  + CSS engine (tokens, dark, container queries, print), SwiftUI emitters
  with modifier-order semantics, navigation, previews, declared losses.
- F `core/analysis` + `core/editing` deepening (+23,224): dead code,
  duplicates, complexity, WCAG accessibility audit, performance lint,
  incremental recomputation, invertible edit ops, OT-lite, snapping,
  alignment, clipboard, selection.
- G `tools/cli` + `tools/mcp` + `apps/editor` deepening (+20,202): CLI
  parsing/scaffold/export pipeline/watch planner, MCP tools/validation/
  response shaping/rate budget, editor preview/target/export logic.
- H `apps/editor/.../redesign/` (+8,149 incl. preview and tests): editor
  UI redesign grounded in the real dev theme (indigo `#3F51B5` light /
  `#BAC3FF` dark, evidence file:line in `assets/redesign/INDEX.md`),
  one primary per surface, secondary/destructive in overflow, same
  structure at desktop/mobile density. 16 Fast Compose assets:
  8 screens × desktop 1600×900 + mobile 720×1280 in
  `assets/redesign/{desktop,mobile}/` with `assets/redesign/INDEX.md`.
  Icons are real Material Icons Extended names; Fast Compose 0.3.0
  bundles a subset (56 of 80 probed), declared in the index.

## Verification

Joint chunked compile (module by module, main+tests together, kotlinc
2.1.0 + JRE 21, preview file excluded): every chunk exit 0, 0 errors
(one pre-existing unchecked-cast warning in runtime deepening).
Full test run: 6,136 tests, 6,136 passed, 0 failed, 0 skipped
(JUnit Platform Console over the jointly compiled classes). Gradle is CI-only per repo contract;
CI on the exact commit is the gate. Generated target code (Compose,
Dart, TS, Swift, HTML) is emitted text and was not compiled by those
toolchains here; declared losses per target stay declared.

## Delivery shape

Same as the base package: chained PRs by lane over a central integration
branch, one final PR to `dev`; never one mega PR. The deepening lanes
slot into the existing PR order by module (A with PR-A, B with PR-B,
C with PR-C, D with PR-D/E, E with PR-F, F with PR-J/K, G with PR-H/I,
H redesign logic + assets with PR-I). Numbers are not closed by this
zip: close only after merge + green CI on the exact merge SHA +
verification against `dev`.
