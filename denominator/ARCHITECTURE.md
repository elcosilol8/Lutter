# Architecture gaps found while closing Wave A

Wave A completed overload variants against the denominator in this folder.
Coverage forced the transversal parameter types (colors, shape, border,
padding, elevation) through every spec, renderer, inspector row and emission
case, which exposed where those four paths derive the same fact separately.
This file records each gap, what Wave A closed, and the numbered follow-ups
that are too large for one wave. Every claim names its evidence.

## Closed in Wave A

### Shape: preview forced a rectangle the generated code never spells

`shapeOf` answered `RectangleShape` when neither shape nor corner radius was
written, and every renderer passed that answer explicitly, while codegen
omitted the parameter and kept the component's themed default shape. The
preview and the generated code therefore disagreed on the most common case:
an untouched button, card or chip.

Closed by making the default explicit at the one shared derivation:
`shapeOf(shape, cornerRadius, defaultShape)` in
`core/builtins-compose/.../TransversalRender.kt:19`, with each renderer
naming its own defaults object (for example `ButtonDefaults.shape` in
`ButtonRenderer.kt:34`, `CardDefaults.elevatedShape` in
`ElevatedCardRenderer.kt:39`). Surface variants keep `RectangleShape`,
which is their real API default. Codegen already omitted the parameter, so
both sides now keep the same default.

### Padding: one written edge was silently ignored on both sides

`contentPaddingEmit` had a single case requiring all four edges, and
`paddingOf` returned null until all four were written, so writing one edge
in the inspector changed nothing anywhere. Closed by subset cases in
`core/builtins/.../TransversalProps.kt` (`contentPaddingEmit`, every
non-empty subset, unwritten edges spell `0.dp`) mirrored by `paddingOf` in
`TransversalRender.kt` (any written edge makes the padding, unwritten edges
are zero). Writing no edge still omits the parameter and keeps the
component default on both sides. The inspector doc on each edge field says
so, declared once in `TransversalProps`.

### Transversal fields carried no inspector doc

The shared factories in `TransversalProps` declared type and editor hint but
no doc, so every component inherited a bare friendly label with no
explanation, and any wording fix would have been per-component. Closed by
declaring the doc once per transversal field in `TransversalProps`
(container/content colour, shape, corner radius, border width/colour,
elevation, four padding edges), threaded through `dpProp`/`colorProp` in
`VariantModifiers.kt`. The inspector already derives label and doc from the
property spec, so one declaration now reaches every spec that binds the
field.

### Deprecated emission had no guard

`m3.TabRow` emitted the deprecated `TabRow`. Wave A emits and renders
`PrimaryTabRow` instead, and `DenominatorBijectionTest` fails if any
registered component or modifier emits a name on the deprecated list
(`TabRow`, `DockedSearchBar`, `TonalToggleButton`, `scrollbar`), so the
class of bug is closed, not only the instance.

### Scope gate required every scope instead of any scope

`ModifierSpec.requiresScope` was enforced as all-of in `SchemaPass`, the
document generator and the inspector catalog, which made a modifier that is
a member of two scopes unusable in either: `layout.weight` is a member of
both `RowScope` and `ColumnScope`, and no node sits in both at once, so
widening weight from row-only to row-or-column broke every fixture that
used it. Closed by making the gate any-of in all three derivations and
saying so on the declaration itself
(`core/schema/.../ModifierSpec.kt`), with the refusal message naming the
alternatives. The one test asserting the old message now asserts the
row-or-column wording.

### Cases emission could not spell a resource reference

A direct parameter binding resolved a `Value.Ref` resource through
`resourceValue`, but a cases pattern embedding the same property
(`AnnotatedString({text})` for the annotated Text overload) went through
`valueOf`, which refused the value kind. Adding the annotated variant
therefore broke every document whose text is a string resource. Closed by
resolving resource references inside `valueOf` itself
(`core/codegen/.../KotlinGenerator.kt`), so direct, cases and modifier
patterns share the one spelling path.

### Component cases counted defaulted properties as written

Modifier emission cases match only properties the document wrote, but
component parameter presence counted default-filled properties too. A case
keyed on a defaulted flag therefore matched everywhere: adding
`asAnnotated` (default false) to Text made every generated `Text` spell the
annotated overload. Closed by reading presence the same way on both paths
in `KotlinGenerator.keptParams`, honouring `omitWhenDefault = false`
bindings that spell defaults on purpose. A flag explicitly written false
still selects its variant spelling; the value is semantically the same, and
value-conditioned cases belong to ARCH-1.

## Numbered follow-ups

### ARCH-1: Emission cases enumerate subsets; codegen should omit named arguments

Evidence: `colorsEmit` builds `2^n - 1` cases
(`TransversalProps.kt:78`), `contentPaddingEmit` builds 15, and
`decoration.graphicsLayer` reaches 16,384 cases
(`ComposeCoverageSpecsTest.kt:333` asserts the count;
`DecorationModifiers.kt:545` declares the spec). The enumeration exists only
because an `EmitCase` pattern cannot say "spell this named argument only
when its property is written".

Design: add a `ValueEmit.NamedArgs` form to the schema
(`core/schema/.../CodegenBinding.kt`, beside `EmitCase` at line 139): a
factory symbol plus a list of (property, parameter name, pattern) fields.
`KotlinGenerator` spells exactly the written fields as named arguments and
omits the parameter when none is written. `colorsEmit`, `borderEmit`,
`contentPaddingEmit`, `elevationEmit` and the graphicsLayer/shadow/clickable
subset builders then collapse to one declaration each, and the 16,384-case
spec becomes 14 field declarations. Acceptance: generated output for every
existing golden is byte-identical, and the case-count assertions are
replaced by field-list assertions (declared test change).

### ARCH-2: Transversal types are loose scalars, not first-class schema types

Evidence: `TransversalProps` declares eleven scalar fields
(`TransversalProps.kt:21` onwards); a border is two unrelated properties, a
padding is four, a brush is a gradient start/end colour pair spelled inline
(`DecorationModifiers.kt:61`), and there is no `Brush`, `BorderStroke`,
`PaddingValues` or themed-shape value a document can write, bind or reuse.
The inspector therefore shows eleven rows where the API has four values,
and "border width without colour" is representable but meaningless
(`borderEmit` at `TransversalProps.kt:118` requires both).

Design: introduce struct value types in the model (`Value.Struct` with a
declared field list in `TypeRef`), then declare `Border`, `Padding`,
`Brush` (solid, linear gradient with stops, radial) and `Shape` (token,
rounded radius, rectangle, circle) once in the schema. Each transversal
binding becomes one property of that type; the inspector renders one
grouped editor per struct from the field declarations; emission and
rendering derive from the same field list (see ARCH-4). Document migration:
the scalar keys fold into the struct on read, so existing documents keep
working. This is the change that makes colors/shape/border/brush/padding
first-class instead of per-component spelling conventions.

### ARCH-3: Variant modeling is hand-wired; the denominator only audits

Evidence: each spec hand-lists properties, slots and emission cases (for
example `ButtonSpec.kt`), while `denominator/*.csv` plus
`DenominatorBijectionTest` only check accounting after the fact: every row
covered/partial/missing/excluded, no orphan specs, no deprecated emission.
Nothing generates a spec, a checklist or a failing test from a denominator
row, so closing a row is manual work repeated per component and the table
can drift from the code between waves (the test catches status claims, not
missing parameters on a row marked partial).

Design: make the CSV the input to a checked-in generator (Bash entry point
under `scripts/`, per the repository contract) that emits, per row, the
expected parameter list as a test fixture. A conformance test then asserts
each covered row's spec binds every parameter the row names, and each
partial row names its missing parameters explicitly in a `missing_params`
column. Hand-written specs stay, but completeness becomes derived from the
denominator instead of remembered.

### ARCH-4: Colors field lists are duplicated between spec and renderer

Evidence: `ButtonSpec` pairs properties with factory parameters for
`colorsEmit`, while `ButtonRenderer.kt:36` hand-writes the same fields as a
`.copy(...)` over `ButtonDefaults.buttonColors()`. The two lists must agree
by convention; Wave A proved they drift (checkbox, list item and navigation
drawer item field names were wrong on one side and only CI compile errors
caught it, and `NavigationDrawerItemColors` has no usable `copy`, so its
renderer branches by hand).

Design: one `ColorsBinding` descriptor in the schema: factory symbol,
defaults expression, and the (property, factory parameter, copy field)
triples. Codegen derives emission from it (with ARCH-1), and a conformance
test derives the expected renderer field set from it and checks the
renderer registry entry declares the same set, so a field added on one side
fails a test instead of silently rendering the themed default. Renderers
keep hand-written Compose calls; what converges is the field list, which is
the part that drifts.

### ARCH-5: One opt-in marker per binding

Evidence: `CodegenBinding.ComposeCall.requiresOptIn` is a single nullable
symbol (`CodegenBinding.kt:50`), and the DSL setter overwrites
(`ComponentSpecDsl.kt:191`). `TopAppBar` with a subtitle needs both
`ExperimentalMaterial3Api` and `ExperimentalMaterial3ExpressiveApi`
(`TopAppBarSpec.kt:92` can name only the expressive one), so generated code
depends on the expressive marker implying the other, which the pinned API
does not guarantee.

Design: `requiresOptIn: List<KotlinSymbol>` in the binding, DSL accumulates,
generator emits every marker, ABI dump updated by CI. Small change; blocked
only on touching every binding construction site.

### ARCH-6: Shape vocabulary is two entries; themed shapes are unreachable

Evidence: `ShapeSpec.entries` is `Rectangle` and `Circle` only
(`Shapes.kt:24`), plus the corner-radius escape. A document cannot name
`MaterialTheme.shapes.medium`, a component's own default shape token, or a
cut-corner shape, so "the usual shape, but from the theme" is inexpressible
even though every renderer now knows its default (see the closed shape gap
above).

Design: fold shape into ARCH-2's struct type with variants token
(extraSmall..extraLarge, resolved against `MaterialTheme.shapes` in the
renderer and spelled as such in codegen), rounded radius, cut radius,
rectangle and circle. Until then the denominator rows whose shape parameter
is covered mean "rectangle, circle or a radius", which the table's partial
rows should keep saying.

### ARCH-7: Renderer fallback defaults are hardcoded away from the spec

Evidence: where codegen omits a parameter and keeps the API default, several
renderers hardcode a guessed fallback instead of reading a declared
default: progress track gap `4.dp` in the progress renderers, border
fallbacks in `OutlinedCardRenderer` and `SegmentedButtonRenderer`, scrim
alpha in the drawer renderer. Each guess is a place preview and generated
code can disagree without any test noticing, because the guess lives only
in the renderer.

Design: declare the fallback once on the property spec (a `renderDefault`
beside the existing document default), have renderers read it through the
shared transversal helpers, and add a conformance test that every property
whose emission omits when unwritten either declares a render default or is
listed as renderer-owned with a reason. The shape fix above is the first
instance of this pattern; ARCH-7 generalises it.
