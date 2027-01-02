package dev.rotalex.lutter.builtins.compose

import dev.rotalex.lutter.builtins.AlignModifier
import dev.rotalex.lutter.builtins.AlphaModifier
import dev.rotalex.lutter.builtins.AnimateContentSizeModifier
import dev.rotalex.lutter.builtins.AspectRatioModifier
import dev.rotalex.lutter.builtins.BackgroundModifier
import dev.rotalex.lutter.builtins.BlurModifier
import dev.rotalex.lutter.builtins.BorderModifier
import dev.rotalex.lutter.builtins.ClickableModifier
import dev.rotalex.lutter.builtins.ClipModifier
import dev.rotalex.lutter.builtins.DefaultMinSizeModifier
import dev.rotalex.lutter.builtins.DisplayCutoutPaddingModifier
import dev.rotalex.lutter.builtins.FillMaxHeightModifier
import dev.rotalex.lutter.builtins.FillMaxSizeModifier
import dev.rotalex.lutter.builtins.FillMaxWidthModifier
import dev.rotalex.lutter.builtins.FocusableModifier
import dev.rotalex.lutter.builtins.GraphicsLayerModifier
import dev.rotalex.lutter.builtins.HeightInModifier
import dev.rotalex.lutter.builtins.HeightModifier
import dev.rotalex.lutter.builtins.ImePaddingModifier
import dev.rotalex.lutter.builtins.MandatorySystemGesturesPaddingModifier
import dev.rotalex.lutter.builtins.MatchParentSizeModifier
import dev.rotalex.lutter.builtins.NavigationBarsPaddingModifier
import dev.rotalex.lutter.builtins.OffsetModifier
import dev.rotalex.lutter.builtins.PaddingModifier
import dev.rotalex.lutter.builtins.RequiredHeightInModifier
import dev.rotalex.lutter.builtins.RequiredHeightModifier
import dev.rotalex.lutter.builtins.RequiredSizeInModifier
import dev.rotalex.lutter.builtins.RequiredSizeModifier
import dev.rotalex.lutter.builtins.RequiredWidthInModifier
import dev.rotalex.lutter.builtins.RequiredWidthModifier
import dev.rotalex.lutter.builtins.RotateModifier
import dev.rotalex.lutter.builtins.SafeContentPaddingModifier
import dev.rotalex.lutter.builtins.SafeDrawingPaddingModifier
import dev.rotalex.lutter.builtins.SafeGesturesPaddingModifier
import dev.rotalex.lutter.builtins.ScaleModifier
import dev.rotalex.lutter.builtins.SelectableGroupModifier
import dev.rotalex.lutter.builtins.SelectableModifier
import dev.rotalex.lutter.builtins.ShadowModifier
import dev.rotalex.lutter.builtins.SizeInModifier
import dev.rotalex.lutter.builtins.SizeModifier
import dev.rotalex.lutter.builtins.StatusBarsPaddingModifier
import dev.rotalex.lutter.builtins.SystemBarsPaddingModifier
import dev.rotalex.lutter.builtins.SystemGesturesPaddingModifier
import dev.rotalex.lutter.builtins.TestTagModifier
import dev.rotalex.lutter.builtins.ToggleableModifier
import dev.rotalex.lutter.builtins.WeightModifier
import dev.rotalex.lutter.builtins.WidthInModifier
import dev.rotalex.lutter.builtins.WidthModifier
import dev.rotalex.lutter.builtins.WrapContentHeightModifier
import dev.rotalex.lutter.builtins.WrapContentSizeModifier
import dev.rotalex.lutter.builtins.WrapContentWidthModifier
import dev.rotalex.lutter.builtins.ZIndexModifier
import dev.rotalex.lutter.runtime.ModifierApplierRegistryBuilder

/**
 * The runtime half of the modifier pair: one applier per spec in the same order.
 *
 * The schema half is `registerBuiltinModifiers` in `:core:builtins`. Keying by
 * `spec.type` is the whole wiring — a modifier added to a family without an applier here is
 * what `RuntimeCoverage` refuses at runtime construction.
 */
public fun ModifierApplierRegistryBuilder.registerBuiltinModifierAppliers() {
    register(FillMaxSizeModifier.spec.type, FillMaxSizeApplier)
    register(FillMaxWidthModifier.spec.type, FillMaxWidthApplier)
    register(FillMaxHeightModifier.spec.type, FillMaxHeightApplier)
    register(PaddingModifier.spec.type, PaddingApplier)
    register(SizeModifier.spec.type, SizeApplier)
    register(WidthModifier.spec.type, WidthApplier)
    register(HeightModifier.spec.type, HeightApplier)
    register(OffsetModifier.spec.type, OffsetApplier)
    register(WeightModifier.spec.type, WeightApplier)
    register(AlignModifier.spec.type, AlignApplier)
    register(BackgroundModifier.spec.type, BackgroundApplier)
    register(ClipModifier.spec.type, ClipApplier)
    register(BorderModifier.spec.type, BorderApplier)
    register(AlphaModifier.spec.type, AlphaApplier)
    register(AspectRatioModifier.spec.type, AspectRatioApplier)
    register(WidthInModifier.spec.type, WidthInApplier)
    register(HeightInModifier.spec.type, HeightInApplier)
    register(WrapContentSizeModifier.spec.type, WrapContentSizeApplier)
    register(WrapContentWidthModifier.spec.type, WrapContentWidthApplier)
    register(WrapContentHeightModifier.spec.type, WrapContentHeightApplier)
    register(ZIndexModifier.spec.type, ZIndexApplier)
    register(RotateModifier.spec.type, RotateApplier)
    register(ScaleModifier.spec.type, ScaleApplier)
    register(ShadowModifier.spec.type, ShadowApplier)
    register(ClickableModifier.spec.type, ClickableApplier)
    register(RequiredWidthModifier.spec.type, RequiredWidthApplier)
    register(RequiredHeightModifier.spec.type, RequiredHeightApplier)
    register(RequiredSizeModifier.spec.type, RequiredSizeApplier)
    register(SizeInModifier.spec.type, SizeInApplier)
    register(DefaultMinSizeModifier.spec.type, DefaultMinSizeApplier)
    register(MatchParentSizeModifier.spec.type, MatchParentSizeApplier)
    register(StatusBarsPaddingModifier.spec.type, StatusBarsPaddingApplier)
    register(NavigationBarsPaddingModifier.spec.type, NavigationBarsPaddingApplier)
    register(ImePaddingModifier.spec.type, ImePaddingApplier)
    register(SystemBarsPaddingModifier.spec.type, SystemBarsPaddingApplier)
    register(SafeDrawingPaddingModifier.spec.type, SafeDrawingPaddingApplier)
    register(AnimateContentSizeModifier.spec.type, AnimateContentSizeApplier)
    register(BlurModifier.spec.type, BlurApplier)
    register(SelectableModifier.spec.type, SelectableApplier)
    register(ToggleableModifier.spec.type, ToggleableApplier)
    register(FocusableModifier.spec.type, FocusableApplier)
    register(TestTagModifier.spec.type, TestTagApplier)
    register(RequiredWidthInModifier.spec.type, RequiredWidthInApplier)
    register(RequiredHeightInModifier.spec.type, RequiredHeightInApplier)
    register(RequiredSizeInModifier.spec.type, RequiredSizeInApplier)
    register(DisplayCutoutPaddingModifier.spec.type, DisplayCutoutPaddingApplier)
    register(SafeContentPaddingModifier.spec.type, SafeContentPaddingApplier)
    register(SafeGesturesPaddingModifier.spec.type, SafeGesturesPaddingApplier)
    register(SystemGesturesPaddingModifier.spec.type, SystemGesturesPaddingApplier)
    register(MandatorySystemGesturesPaddingModifier.spec.type, MandatorySystemGesturesPaddingApplier)
    register(GraphicsLayerModifier.spec.type, GraphicsLayerApplier)
    register(SelectableGroupModifier.spec.type, SelectableGroupApplier)
}
