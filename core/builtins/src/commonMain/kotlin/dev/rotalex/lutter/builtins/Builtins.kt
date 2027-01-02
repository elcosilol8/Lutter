package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.builtins.actions.FlowActions
import dev.rotalex.lutter.builtins.actions.HostActions
import dev.rotalex.lutter.builtins.actions.NavActions
import dev.rotalex.lutter.builtins.actions.StateActions
import dev.rotalex.lutter.builtins.actions.UiActions
import dev.rotalex.lutter.builtins.enums.ContentScaleSpec
import dev.rotalex.lutter.builtins.enums.HorizontalArrangementSpec
import dev.rotalex.lutter.builtins.enums.ToggleableStateSpec
import dev.rotalex.lutter.builtins.enums.VerticalArrangementSpec
import dev.rotalex.lutter.builtins.functions.CoreFunctions
import dev.rotalex.lutter.builtins.functions.ListFunctions
import dev.rotalex.lutter.builtins.functions.NumberFunctions
import dev.rotalex.lutter.builtins.functions.StringFunctions
import dev.rotalex.lutter.interpreter.eval.FunctionImpl
import dev.rotalex.lutter.interpreter.eval.FunctionImpls
import dev.rotalex.lutter.model.ids.FunctionId
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.SchemaBuilder
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.schema.action.action
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.component
import dev.rotalex.lutter.schema.function.FunctionSpec
import dev.rotalex.lutter.schema.function.function
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.modifier.modifier
import dev.rotalex.lutter.schema.types.TypeSpec
import dev.rotalex.lutter.schema.types.type

/**
 * The schema half of the plugin pair: the skeleton components and the modifier set.
 *
 * Two builders rather than one, because the modifier registry is typed: a schema that binds
 * its components to a stub cannot also bind modifiers to [ModifierSpec]. The runtime halves
 * are `registerBuiltinRenderers` and `registerBuiltinModifierAppliers` in
 * `:core:builtins-compose`.
 *
 * Plain and rich tooltips are deliberately absent: Material 3 declares them on a
 * `TooltipScope` receiver, so they are not standalone placeables — neither the renderer nor
 * the generated call can name them outside a `TooltipBox`. They return only with a
 * `TooltipBox` design that carries the anchor both backends need.
 */
public fun <M : Any, A : Any, F : Any, T : Any> SchemaBuilder<ComponentSpec, M, A, F, T>.registerBuiltinSpecs() {
    component(ColumnSpec.spec)
    component(RowSpec.spec)
    component(BoxSpec.spec)
    component(SpacerSpec.spec)
    component(DividerSpec.spec)
    component(ProgressIndicatorSpec.spec)
    component(IconSpec.spec)
    component(ImageSpec.spec)
    component(TextSpec.spec)
    component(ButtonSpec.spec)
    component(TextFieldSpec.spec)
    component(CheckboxSpec.spec)
    component(SwitchSpec.spec)
    component(RadioButtonSpec.spec)
    component(SliderSpec.spec)
    component(FlowRowSpec.spec)
    component(FlowColumnSpec.spec)
    component(LazyColumnSpec.spec)
    component(LazyRowSpec.spec)
    component(CardSpec.spec)
    component(SlotOutletSpec.spec)
    component(SurfaceSpec.spec)
    component(ClickableSurfaceSpec.spec)
    component(SelectableSurfaceSpec.spec)
    component(ToggleableSurfaceSpec.spec)
    component(BoxWithConstraintsSpec.spec)
    component(DialogSpec.spec)
    component(BottomSheetSpec.spec)
    component(ScaffoldSpec.spec)
    component(NavigationBarSpec.spec)
    component(NavigationRailSpec.spec)
    component(NavigationDrawerSpec.spec)
    component(NavigationItemSpec.spec)
    component(TopAppBarSpec.spec)
    component(FloatingActionButtonSpec.spec)
    component(IconButtonSpec.spec)
    component(ExtendedFloatingActionButtonSpec.spec)
    component(AssistChipSpec.spec)
    component(FilterChipSpec.spec)
    component(InputChipSpec.spec)
    component(SuggestionChipSpec.spec)
    component(BadgeSpec.spec)
    component(ListItemSpec.spec)
    component(TabRowSpec.spec)
    component(TabSpec.spec)
    component(SegmentedButtonRowSpec.spec)
    component(SegmentedButtonSpec.spec)
    component(LazyVerticalGridSpec.spec)
    component(OutlinedButtonSpec.spec)
    component(TextButtonSpec.spec)
    component(ElevatedButtonSpec.spec)
    component(FilledTonalButtonSpec.spec)
    component(FilledIconButtonSpec.spec)
    component(FilledTonalIconButtonSpec.spec)
    component(OutlinedIconButtonSpec.spec)
    component(ElevatedCardSpec.spec)
    component(OutlinedCardSpec.spec)
    component(SmallFloatingActionButtonSpec.spec)
    component(LargeFloatingActionButtonSpec.spec)
    component(VerticalDividerSpec.spec)
    component(CircularProgressIndicatorSpec.spec)
    component(OutlinedTextFieldSpec.spec)
    component(AlertDialogSpec.spec)
    component(DropdownMenuSpec.spec)
    component(DropdownMenuItemSpec.spec)
    component(BottomAppBarSpec.spec)
    component(CenterAlignedTopAppBarSpec.spec)
    component(MediumTopAppBarSpec.spec)
    component(LargeTopAppBarSpec.spec)
    component(SnackbarSpec.spec)
    component(BadgedBoxSpec.spec)
    component(NavigationRailItemSpec.spec)
    component(NavigationDrawerItemSpec.spec)
    component(PrimaryTabRowSpec.spec)
    component(SecondaryTabRowSpec.spec)
    component(PrimaryScrollableTabRowSpec.spec)
    component(SecondaryScrollableTabRowSpec.spec)
    component(LazyHorizontalGridSpec.spec)
    component(LazyVerticalStaggeredGridSpec.spec)
    component(LazyHorizontalStaggeredGridSpec.spec)
    component(TriStateCheckboxSpec.spec)
    component(DismissibleNavigationDrawerSpec.spec)
    component(PermanentNavigationDrawerSpec.spec)
    component(SelectionContainerSpec.spec)
    component(DisableSelectionSpec.spec)
    component(PullToRefreshBoxSpec.spec)
    component(DatePickerSpec.spec)
    component(DateRangePickerSpec.spec)
    component(TimePickerSpec.spec)
    component(HorizontalPagerSpec.spec)
    component(VerticalPagerSpec.spec)
    component(SwipeToDismissBoxSpec.spec)
    component(HorizontalMultiBrowseCarouselSpec.spec)
    component(HorizontalUncontainedCarouselSpec.spec)
    component(HorizontalCenteredHeroCarouselSpec.spec)
}

/** Registers every builtin modifier. The applier half is `registerBuiltinModifierAppliers`. */
public fun <A : Any, F : Any, T : Any> SchemaBuilder<ComponentSpec, ModifierSpec, A, F, T>.registerBuiltinModifiers() {
    for (spec in LayoutModifiers.all) modifier(spec)
    for (spec in DecorationModifiers.all) modifier(spec)
    for (spec in InteractionModifiers.all) modifier(spec)
    for (spec in VariantModifiers.all) modifier(spec)
}

/** Registers the enum types the modifier and layout properties name. */
public fun <C : Any, M : Any, A : Any, F : Any> SchemaBuilder<C, M, A, F, TypeSpec>.registerBuiltinEnums() {
    type(AlignmentSpec.spec)
    type(ShapeSpec.spec)
    type(VerticalArrangementSpec.spec)
    type(HorizontalArrangementSpec.spec)
    type(ContentScaleSpec.spec)
    type(ToggleableStateSpec.spec)
    type(IntrinsicSizeSpec.spec)
    type(RoleSpec.spec)
    type(OrientationSpec.spec)
    type(WindowInsetsKindSpec.spec)
    type(PointerIconKindSpec.spec)
    type(BlurredEdgeTreatmentSpec.spec)
    type(MarqueeAnimationModeSpec.spec)
    type(HorizontalAlignmentSpec.spec)
    type(VerticalAlignmentSpec.spec)
    type(StrokeCapSpec.spec)
    type(TextAlignSpec.spec)
    type(TextOverflowSpec.spec)
    type(FontWeightSpec.spec)
    type(KeyboardTypeSpec.spec)
}

/** Registers builtin icon set. The runtime resolver half is `MaterialIconImages`. */
public fun <C : Any, M : Any, A : Any, F : Any, T : Any> SchemaBuilder<C, M, A, F, T>.registerBuiltinIconSets() {
    iconSet(MaterialIconSet.set)
}

/**
 * Registers fifteen seed functions, which are the whole of the expression vocabulary
 * for the first production-capable version.
 *
 * other half is [builtinFunctionImpls]: a spec is only half a function, and an
 * assembly that registers these without wiring those gets every call refused at run time.
 */
public fun <C : Any, M : Any, A : Any, T : Any> SchemaBuilder<C, M, A, FunctionSpec, T>.registerBuiltinFunctions() {
    for (spec in ListFunctions.all) function(spec)
    for (spec in StringFunctions.all) function(spec)
    for (spec in NumberFunctions.all) function(spec)
    for (spec in CoreFunctions.all) function(spec)
}

/**
 * Registers six MVP action specs, all intrinsic because calls state, navigation,
 * control flow and host calls engine-owned. Descriptions only: `IntrinsicHandlers` owns the
 * runtime half, and `CoverageTests` holds the bijection, because a registered spec alone is
 * not handler coverage.
 */
public fun <C : Any, M : Any, F : Any, T : Any> SchemaBuilder<C, M, ActionSpec, F, T>.registerBuiltinActions() {
    for (spec in NavActions.all) action(spec)
    for (spec in StateActions.all) action(spec)
    for (spec in FlowActions.all) action(spec)
    for (spec in HostActions.all) action(spec)
    for (spec in UiActions.all) action(spec)
}

/**
 * Every builtin [FunctionImpl], keyed by the id its `FunctionSpec` is filed under.
 *
 * Its own constructor rather than a `SchemaBuilder` extension because two halves live
 * in two registries that two assemblies build separately; coverage test is what holds
 * them together, because there is nowhere at construction time that sees both.
 */
public fun builtinFunctionImpls(): FunctionImpls =
    FunctionImpls.of(
        ListFunctions.impls + StringFunctions.impls + NumberFunctions.impls + CoreFunctions.impls,
    )

/**
 * The argument a `ParamSig` declared, or the refusal that says the checker and the
 * implementation disagree.
 *
 * makes a *value* the document does not have a `Value.Null`; this is the other half, the
 * document that could not have got here at all. It throws for the same reason `Evaluator` does:
 * pass 5 already refused a call whose arguments do not fill the signature, so reaching this
 * means the two halves have stopped agreeing and hiding it would let a document render on one
 * backend and fail on the other.
 */
internal inline fun <reified T : Value> declaredArgument(
    args: List<Value>,
    index: Int,
    id: FunctionId,
): T =
    args.getOrNull(index) as? T ?: throw IllegalStateException(
        "'$id' argument ${index + 1} is not the type its ParamSig declares",
    )
