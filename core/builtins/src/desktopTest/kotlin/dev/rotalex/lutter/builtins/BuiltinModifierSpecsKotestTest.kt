package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.Schema
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.types.EnumTypeSpec
import dev.rotalex.lutter.schema.types.TypeSpec
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

/**
 * The builtin modifiers as a Kotest spec, mirroring
 * `BuiltinModifierSpecsTest` assertion for assertion.
 *
 * Fourth file of the T2 migration inside `:core:builtins`
 * (odd/tasks/test-stack-modernization.md): the kotlin.test original stays
 * until this spec has proven parity on the desktop target, then it is
 * deleted in its own commit.
 */
class BuiltinModifierSpecsKotestTest :
    FunSpec({

        val specs =
            LayoutModifiers.all + DecorationModifiers.all + InteractionModifiers.all +
                VariantModifiers.all

        test("weight is gated on the row scope and emits one call") {
            WeightModifier.spec.type shouldBe ModifierType("layout.weight")
            WeightModifier.spec.requiresScope shouldBe
                setOf(LayoutScopes.Row, LayoutScopes.Column)
            WeightModifier.spec.emit.function shouldBe
                KotlinSymbol("androidx.compose.foundation.layout", "weight")
            WeightModifier.spec.emit.cases
                .map { it.pattern } shouldBe
                listOf(
                    "weight(weight = {weight}, fill = {fill})",
                    "weight(weight = {weight})",
                    "weight(1f)",
                )
            WeightModifier.spec.params.map { it.key } shouldBe
                listOf(PropertyKey("weight"), PropertyKey("fill"))
            WeightModifier.spec.params
                .first()
                .default shouldBe Value.Float32(1f)
        }

        test("padding picks a call from which arguments are present") {
            PaddingModifier.spec.params.map { it.key } shouldBe
                listOf(
                    PropertyKey("all"),
                    PropertyKey("horizontal"),
                    PropertyKey("vertical"),
                    PropertyKey("start"),
                    PropertyKey("top"),
                    PropertyKey("end"),
                    PropertyKey("bottom"),
                    PropertyKey("asPaddingValues"),
                )
            val cases = PaddingModifier.spec.emit.cases
            cases.size shouldBe 6
            cases.map { it.pattern } shouldBe
                listOf(
                    "padding(PaddingValues(start = {start}, top = {top}, " +
                        "end = {end}, bottom = {bottom}))",
                    "padding(start = {start}, top = {top}, end = {end}, bottom = {bottom})",
                    "padding({all})",
                    "padding(horizontal = {horizontal}, vertical = {vertical})",
                    "padding(horizontal = {horizontal})",
                    "padding(vertical = {vertical})",
                )
            cases[2].whenPresent shouldBe setOf(PropertyKey("all"))
            cases[3].whenPresent shouldBe
                setOf(PropertyKey("horizontal"), PropertyKey("vertical"))
        }

        test("the fill modifiers carry an optional fraction and a bare case") {
            val fills: List<ModifierSpec> =
                listOf(
                    FillMaxSizeModifier.spec,
                    FillMaxWidthModifier.spec,
                    FillMaxHeightModifier.spec,
                )
            fills.forEach { spec ->
                spec.params.map { it.key } shouldBe listOf(PropertyKey("fraction"))
                spec.params.single().required shouldBe false
                spec.emit.cases.map { it.whenPresent } shouldBe
                    listOf(setOf(PropertyKey("fraction")), emptySet())
                spec.requiresScope shouldBe emptySet()
            }
            FillMaxSizeModifier.spec.emit.function.packageName shouldBe
                "androidx.compose.foundation.layout"
        }

        test("clickable emits the propertyless call with its trailing lambda") {
            ClickableModifier.spec.params.map { it.key } shouldBe
                listOf(
                    PropertyKey("enabled"),
                    PropertyKey("onClickLabel"),
                    PropertyKey("role"),
                )
            ClickableModifier.spec.requiresScope shouldBe emptySet()
            val cases = ClickableModifier.spec.emit.cases
            cases.last().whenPresent shouldBe emptySet()
            cases.last().pattern shouldBe "clickable {{ }}"
            ClickableModifier.spec.emit.function shouldBe
                KotlinSymbol("androidx.compose.foundation", "clickable")
        }

        test("the enum-typed arguments name the enum type they read") {
            AlignModifier.alignment.type shouldBe TypeRef.Enum(AlignmentSpec.Id)
            ClipModifier.shape.type shouldBe TypeRef.Enum(ShapeSpec.Id)
            ClipModifier.spec.emit.function.packageName shouldBe "androidx.compose.ui.draw"
        }

        test("the set is the seventy-nine, and no type is claimed twice") {
            specs.size shouldBe 79
            specs.map { it.type }.toSet().size shouldBe specs.size
            specs.map { it.type.value }.sorted() shouldBe
                listOf(
                    "decoration.alpha",
                    "decoration.background",
                    "decoration.basicMarquee",
                    "decoration.blur",
                    "decoration.border",
                    "decoration.clip",
                    "decoration.clipToBounds",
                    "decoration.dropShadow",
                    "decoration.graphicsLayer",
                    "decoration.innerShadow",
                    "decoration.rotate",
                    "decoration.scale",
                    "decoration.shadow",
                    "interaction.clickable",
                    "interaction.combinedClickable",
                    "interaction.focusGroup",
                    "interaction.focusTarget",
                    "interaction.focusable",
                    "interaction.pointerHoverIcon",
                    "interaction.progressSemantics",
                    "interaction.selectable",
                    "interaction.selectableGroup",
                    "interaction.testTag",
                    "interaction.toggleable",
                    "interaction.triStateToggleable",
                    "layout.absoluteOffset",
                    "layout.absolutePadding",
                    "layout.align",
                    "layout.alignByBaseline",
                    "layout.animateContentSize",
                    "layout.aspectRatio",
                    "layout.captionBarPadding",
                    "layout.clipScrollableContainer",
                    "layout.consumeWindowInsets",
                    "layout.defaultMinSize",
                    "layout.displayCutoutPadding",
                    "layout.fillMaxHeight",
                    "layout.fillMaxSize",
                    "layout.fillMaxWidth",
                    "layout.height",
                    "layout.heightIn",
                    "layout.imePadding",
                    "layout.layoutId",
                    "layout.mandatorySystemGesturesPadding",
                    "layout.matchParentSize",
                    "layout.navigationBarsPadding",
                    "layout.offset",
                    "layout.padding",
                    "layout.paddingFromBaseline",
                    "layout.paddingFromBaselineSp",
                    "layout.requiredHeight",
                    "layout.requiredHeightIn",
                    "layout.requiredSize",
                    "layout.requiredSizeIn",
                    "layout.requiredWidth",
                    "layout.requiredWidthIn",
                    "layout.safeContentPadding",
                    "layout.safeDrawingPadding",
                    "layout.safeGesturesPadding",
                    "layout.size",
                    "layout.sizeIn",
                    "layout.statusBarsPadding",
                    "layout.systemBarsPadding",
                    "layout.systemGesturesPadding",
                    "layout.visible",
                    "layout.waterfallPadding",
                    "layout.weight",
                    "layout.width",
                    "layout.widthIn",
                    "layout.windowInsetsBottomHeight",
                    "layout.windowInsetsEndWidth",
                    "layout.windowInsetsPadding",
                    "layout.windowInsetsStartWidth",
                    "layout.windowInsetsTopHeight",
                    "layout.wrapContentHeight",
                    "layout.wrapContentSize",
                    "layout.wrapContentWidth",
                    "layout.zIndex",
                    "m3.minimumInteractiveComponentSize",
                )
        }

        test("a scope has one spelling, shared by the slot that provides it") {
            LayoutScopes.Row.value shouldBe "compose.RowScope"
            LayoutScopes.Column.value shouldBe "compose.ColumnScope"
            LayoutScopes.Box.value shouldBe "compose.BoxScope"
            ColumnSpec.children.provides shouldBe setOf(LayoutScopes.Column)
            RowSpec.children.provides shouldBe setOf(LayoutScopes.Row)
            BoxSpec.children.provides shouldBe setOf(LayoutScopes.Box)
        }

        test("the schema pair wires the modifiers and the enums they read") {
            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinModifiers()
                    registerBuiltinEnums()
                }

            specs.forEach { spec ->
                schema.modifiers[spec.type] shouldBeSameInstanceAs spec
            }
            schema.modifiers.all().size shouldBe 79
            schema.types[AlignmentSpec.Id].shouldBeInstanceOf<EnumTypeSpec>()
            schema.types[ShapeSpec.Id].shouldBeInstanceOf<EnumTypeSpec>()
        }

        test("outside the pair nothing resolves") {
            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinModifiers()
                }

            schema.modifiers[ModifierType("layout.ghost")] shouldBe null
            schema.types[AlignmentSpec.Id] shouldBe null
        }

        test("the alignment enum is the nine entries with member-qualified symbols") {
            AlignmentSpec.entries.map { it.name } shouldBe
                listOf(
                    "TopLeft",
                    "TopCenter",
                    "TopRight",
                    "CenterLeft",
                    "Center",
                    "CenterRight",
                    "BottomLeft",
                    "BottomCenter",
                    "BottomRight",
                )
            AlignmentSpec.entries[4].kotlin shouldBe
                KotlinSymbol("androidx.compose.ui", "Alignment.Center")
            AlignmentSpec.entries[0].kotlin shouldBe
                KotlinSymbol("androidx.compose.ui", "AbsoluteAlignment.TopLeft")
            AlignmentSpec.spec.id shouldBe AlignmentSpec.Id
        }

        test("the shape enum names the two shapes a clip can carry") {
            ShapeSpec.entries.map { it.name } shouldBe listOf("Rectangle", "Circle")
            ShapeSpec.entries.map { it.kotlin } shouldBe
                listOf(
                    KotlinSymbol("androidx.compose.ui.graphics", "RectangleShape"),
                    KotlinSymbol("androidx.compose.foundation.shape", "CircleShape"),
                )
        }
    })
