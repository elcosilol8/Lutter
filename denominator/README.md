# Compose denominator

Versioned overload denominator for the Compose versions this repository compiles:
Compose Multiplatform 1.11.1 and Material 3 1.12.0-alpha03, `commonMain` only.

Each CSV row is one public overload from the pinned sources jars. The `source`
column names the source file and line in that jar. `status` is `covered`,
`partial`, `missing`, or `excluded:<reason>` with a closed reason list enforced
by `DenominatorBijectionTest`. Covered and partial rows name the registered
document spec in `spec`; missing rows name their planned wave in `wave` and
must not claim a spec. Excluded rows are outside the denominator.

Counts are derived from the CSVs, never maintained by hand in prose. A row may
move to covered only when the variant is editable in the inspector, rendered,
and emitted by codegen, with generated code compiling in CI.
