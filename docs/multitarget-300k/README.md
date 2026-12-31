# Lutter multi-target engine — zip package

Origin: new code written for Jessica against `rotalexdev/Lutter`
`origin/dev` at `d3f5a1f4abc2e2820ec70c4e449b9d25f957c556`.
Destination: copy every file to the same relative path in the repo.
Only added files are included; no existing repo file is replaced in this zip.
Wiring insertions into existing registries/shells are specified exactly in
`PROMPT.md` (the packaging environment could not copy existing repo files:
the clone failed its execution-risk check, so only plain-text reading of the
repo contract/structure was used and all shipped code is new).

## Totals (real, counted)

- 926 Kotlin files, 346,678 lines of code + tests (300k expansion over the
  earlier 410 files / 152,084 lines; see `docs/expansion-300k.md`).
- 16 redesign PNG assets (8 screens x desktop/mobile) in
  `assets/redesign/`, indexed in `assets/redesign/INDEX.md`; images are
  not counted as lines. `editor/redesign/preview/RedesignPreviews.kt`
  (2,185 lines) is render-only Fast Compose code, excluded from the app
  source set and from the joint compile.
- Joint chunked compile with kotlinc 2.1.0 + JRE 21 (module by module,
  main+tests together, preview excluded): every chunk exit 0, 0 errors.
- Joint test run: 6,136 passed, 0 failed, 0 skipped.
- Gradle was not run locally (repo contract: Gradle is CI-only, and the
  wrapper cannot download in the packaging VM). CI on the exact commit is
  the gate: `gradle check verifyModuleGraph checkKotlinAbi`.

## Map: number -> module -> package

| Numbers | Module | Package |
|---|---|---|
| 29, 30 | `:core:model` | `dev.rotalex.lutter.model.multitarget` |
| 31 | `:core:runtime` | `dev.rotalex.lutter.runtime.multitarget` |
| 32, 38 | `:core:codegen` | `dev.rotalex.lutter.codegen.multitarget.compose` / `.androidxml` |
| 33 | `:core:codegen` | `dev.rotalex.lutter.codegen.multitarget.flutter` |
| 34, 35 | `:core:codegen` | `dev.rotalex.lutter.codegen.multitarget.reactnative` / `.reactweb` |
| 36, 37 | `:core:codegen` | `dev.rotalex.lutter.codegen.multitarget.html` / `.swiftui` |
| 39 | `:tools:cli` | `dev.rotalex.lutter.cli.multitarget` |
| 40 | `:tools:mcp` | `dev.rotalex.lutter.mcp.multitarget` |
| 41, 7, 8, 9, 10, 11, 12 | `:apps:editor` | `dev.rotalex.lutter.editor.multitarget` |
| 17, 18, 19, 20 | `:core:editing` | `dev.rotalex.lutter.editing.multitarget` |
| 42 (related 21) | `:core:builtins` | `dev.rotalex.lutter.builtins.multitarget` |
| 43 (23), 44 (24), 45 (27), 46 (28) | `:core:analysis` | `dev.rotalex.lutter.analysis.multitarget` |
| 47 | `:core:codegen` | `dev.rotalex.lutter.codegen.multitarget.registry` |

Each number has `docs/numero-XX.md` with files, integration, tests, what is
left for the repo agent, and its close criterion. Numbers are not closed by
this zip: close only after merge + green CI on the exact merge SHA +
verification against `dev`.

## Rules honored

Additive only; existing Kotlin/Compose engine and Analyzer/ResolvedDocument
untouched; in-flight lanes 15/16 and 4/5 not stepped on; no new dependencies;
`rootLibs` untouched; English artifacts; KDoc only; declared losses per
target, no faked parity. Generic reusable UI goes to `core/ui`; local
surfaces stay local.

CI iteration note: spotless formatting applied on the iteration branch.
