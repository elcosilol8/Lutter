package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.schema.Schema
import dev.rotalex.lutter.schema.component.CodegenBinding
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.types.TypeSpec
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The Compose coverage wave: every component added against the placeable-component
 * denominator, asserted from the contract its spec declares.
 *
 * The table is the wave, not a second registry: registration itself is proven by building the
 * schema through `registerBuiltinSpecs` and counting it, and each row then pins the type, the
 * Compose call the binding names, and the exact property, event and slot surface both backends
 * read. A spec whose binding wires a property, event or slot it does not declare fails here
 * rather than in generated code.
 *
 * Plain and rich tooltips are not in either wave: they are `TooltipScope` receivers, not
 * standalone placeables, so a spec for them alone would emit an invalid call in both
 * backends. They need a `TooltipBox` design with its anchor first.
 */
class ComposeCoverageSpecsTest :
    FunSpec({

        val wave: List<ComponentSpec> =
            listOf(
                OutlinedButtonSpec.spec,
                TextButtonSpec.spec,
                ElevatedButtonSpec.spec,
                FilledTonalButtonSpec.spec,
                FilledIconButtonSpec.spec,
                FilledTonalIconButtonSpec.spec,
                OutlinedIconButtonSpec.spec,
                ElevatedCardSpec.spec,
                OutlinedCardSpec.spec,
                SmallFloatingActionButtonSpec.spec,
                LargeFloatingActionButtonSpec.spec,
                VerticalDividerSpec.spec,
                CircularProgressIndicatorSpec.spec,
                OutlinedTextFieldSpec.spec,
                AlertDialogSpec.spec,
                DropdownMenuSpec.spec,
                DropdownMenuItemSpec.spec,
                BottomAppBarSpec.spec,
                CenterAlignedTopAppBarSpec.spec,
                MediumTopAppBarSpec.spec,
                LargeTopAppBarSpec.spec,
                SnackbarSpec.spec,
                BadgedBoxSpec.spec,
                NavigationRailItemSpec.spec,
                NavigationDrawerItemSpec.spec,
                PrimaryTabRowSpec.spec,
                SecondaryTabRowSpec.spec,
                PrimaryScrollableTabRowSpec.spec,
                SecondaryScrollableTabRowSpec.spec,
                LazyHorizontalGridSpec.spec,
                LazyVerticalStaggeredGridSpec.spec,
                LazyHorizontalStaggeredGridSpec.spec,
            )

        test("the wave is thirty-two components and the registry holds ninety-five") {
            wave.size shouldBe 32
            wave.map { it.type }.toSet().size shouldBe wave.size

            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinSpecs()
                }
            schema.components.all().size shouldBe 95
            for (spec in wave) {
                schema.components[spec.type] shouldBe spec
            }
        }

        test("every wave spec names its Compose call and wires only what it declares") {
            for (spec in wave) {
                spec.version shouldBe 1
                spec.metadata.displayName.shouldNotBeBlank()
                spec.metadata.description.shouldNotBeBlank()
                spec.metadata.keywords.shouldNotBeEmpty()

                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                val declaredProps = spec.properties.map { it.key }.toSet()
                val declaredEvents = spec.events.map { it.key }.toSet()
                val declaredSlots = spec.slots.map { it.name }.toSet()
                for (param in call.params) {
                    for (key in param.from) {
                        (key in declaredProps) shouldBe true
                    }
                }
                for (event in call.events) {
                    (event.event in declaredEvents) shouldBe true
                }
                for (slot in call.slots) {
                    (slot.slot in declaredSlots) shouldBe true
                }
                call.slots.map { it.slot }.toSet() shouldBe declaredSlots
            }
        }

        test("every wave property carries a compatible editor hint") {
            for (spec in wave) {
                for (property in spec.properties) {
                    (property.editor != EditorHints.None) shouldBe true
                }
            }
        }

        test("the button and icon button variants share the press shape") {
            val variants =
                mapOf(
                    OutlinedButtonSpec.spec to
                        listOf(
                            "enabled",
                            "shape",
                            "colors",
                            "elevation",
                            "border",
                            "contentPadding",
                        ),
                    TextButtonSpec.spec to
                        listOf("enabled", "shape", "colors", "contentPadding"),
                    ElevatedButtonSpec.spec to
                        listOf(
                            "enabled",
                            "shape",
                            "colors",
                            "elevation",
                            "contentPadding",
                        ),
                    FilledTonalButtonSpec.spec to
                        listOf(
                            "enabled",
                            "shape",
                            "colors",
                            "elevation",
                            "contentPadding",
                        ),
                    FilledIconButtonSpec.spec to listOf("enabled", "shape", "colors"),
                    FilledTonalIconButtonSpec.spec to
                        listOf("enabled", "shape", "colors"),
                    OutlinedIconButtonSpec.spec to
                        listOf("enabled", "shape", "colors", "border"),
                )
            for ((spec, params) in variants) {
                spec.events.map { it.key.value } shouldBe listOf("onClick")
                spec.slots.map { it.name.value } shouldBe listOf("content")
                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                call.function.packageName shouldBe "androidx.compose.material3"
                call.function.name shouldBe spec.type.value.removePrefix("m3.")
                call.params.map { it.param } shouldBe params
            }
        }

        test("the alert dialog is guarded by visible and confirms through a slot") {
            AlertDialogSpec.spec.type shouldBe ComponentType("m3.AlertDialog")
            AlertDialogSpec.visible.required shouldBe true
            AlertDialogSpec.spec.slots.map { it.name.value } shouldBe
                listOf("title", "text", "icon", "confirmButton", "dismissButton")
            val call = AlertDialogSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.name shouldBe "AlertDialog"
            call.guard shouldBe AlertDialogSpec.visible.key
            call.events.map { it.param } shouldBe listOf("onDismissRequest")
        }

        test("the dropdown pair splits expansion from the choice") {
            DropdownMenuSpec.expanded.required shouldBe true
            DropdownMenuSpec.spec.slots.map { it.name.value } shouldBe listOf("content")
            DropdownMenuItemSpec.spec.slots.map { it.name.value } shouldBe
                listOf("text", "leadingIcon", "trailingIcon")
            DropdownMenuItemSpec.spec.events.map { it.key.value } shouldBe listOf("onClick")
        }

        test("the lazy grids iterate their list through the grid items symbol") {
            val grids =
                listOf(
                    LazyHorizontalGridSpec.spec,
                    LazyVerticalStaggeredGridSpec.spec,
                    LazyHorizontalStaggeredGridSpec.spec,
                )
            for (spec in grids) {
                spec.slots
                    .single()
                    .name.value shouldBe "children"
                (spec.slots.single().iteration != null) shouldBe true
                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                call.slots.map { it.slot.value } shouldBe listOf("children")
            }
            LazyHorizontalGridSpec.iteration.itemsSymbol.packageName shouldBe
                "androidx.compose.foundation.lazy.grid"
            LazyVerticalStaggeredGridSpec.iteration.itemsSymbol.packageName shouldBe
                "androidx.compose.foundation.lazy.staggeredgrid"
            LazyHorizontalStaggeredGridSpec.iteration.itemsSymbol.packageName shouldBe
                "androidx.compose.foundation.lazy.staggeredgrid"
        }

        test("the top app bar variants declare the experimental opt-in") {
            val bars =
                listOf(
                    CenterAlignedTopAppBarSpec.spec,
                    MediumTopAppBarSpec.spec,
                    LargeTopAppBarSpec.spec,
                )
            for (spec in bars) {
                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                call.requiresOptIn?.name shouldBe "ExperimentalMaterial3Api"
                spec.slots.map { it.name.value } shouldBe
                    listOf("title", "navigationIcon", "actions")
            }
        }

        val waveTwo: List<ComponentSpec> =
            listOf(
                TriStateCheckboxSpec.spec,
                DismissibleNavigationDrawerSpec.spec,
                PermanentNavigationDrawerSpec.spec,
                SelectionContainerSpec.spec,
                DisableSelectionSpec.spec,
                PullToRefreshBoxSpec.spec,
                DatePickerSpec.spec,
                DateRangePickerSpec.spec,
                TimePickerSpec.spec,
                HorizontalPagerSpec.spec,
                VerticalPagerSpec.spec,
                SwipeToDismissBoxSpec.spec,
                HorizontalMultiBrowseCarouselSpec.spec,
                HorizontalUncontainedCarouselSpec.spec,
                HorizontalCenteredHeroCarouselSpec.spec,
            )

        test("the second wave is fifteen components, registered like the first") {
            waveTwo.size shouldBe 15
            waveTwo.map { it.type }.toSet().size shouldBe waveTwo.size
            (wave.map { it.type }.toSet() intersect waveTwo.map { it.type }.toSet()) shouldBe
                emptySet()

            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinSpecs()
                }
            schema.components.all().size shouldBe 95
            for (spec in waveTwo) {
                schema.components[spec.type] shouldBe spec
            }
        }

        test("every second-wave spec names its Compose call and wires only what it declares") {
            for (spec in waveTwo) {
                spec.version shouldBe 1
                spec.metadata.displayName.shouldNotBeBlank()
                spec.metadata.description.shouldNotBeBlank()
                spec.metadata.keywords.shouldNotBeEmpty()

                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                val declaredProps = spec.properties.map { it.key }.toSet()
                val declaredEvents = spec.events.map { it.key }.toSet()
                val declaredSlots = spec.slots.map { it.name }.toSet()
                for (param in call.params) {
                    for (key in param.from) {
                        (key in declaredProps) shouldBe true
                    }
                }
                for (event in call.events) {
                    (event.event in declaredEvents) shouldBe true
                }
                for (slot in call.slots) {
                    (slot.slot in declaredSlots) shouldBe true
                }
                call.slots.map { it.slot }.toSet() shouldBe declaredSlots
                for (property in spec.properties) {
                    (property.editor != EditorHints.None) shouldBe true
                }
            }
        }

        test("the tri-state checkbox carries the enum and a bare press") {
            TriStateCheckboxSpec.state.required shouldBe true
            TriStateCheckboxSpec.spec.events.map { it.key.value } shouldBe listOf("onClick")
            val call =
                TriStateCheckboxSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe
                KotlinSymbol(
                    "androidx.compose.material3",
                    "TriStateCheckbox",
                )
            call.params.map { it.param } shouldBe listOf("state", "enabled", "colors")
        }

        test("the pickers seed their state through the emission case") {
            val dateCall =
                DatePickerSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            dateCall.params.map { it.param } shouldBe listOf("state", "showModeToggle")
            dateCall.requiresOptIn?.name shouldBe "ExperimentalMaterial3Api"
            DatePickerSpec.spec.slots.map { it.name.value } shouldBe listOf("title", "headline")

            val timeCall =
                TimePickerSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            timeCall.params.map { it.param } shouldBe listOf("state")
            timeCall.params
                .single()
                .from
                .map { it.value } shouldBe
                listOf("initialHour", "initialMinute", "is24Hour")
            timeCall.requiresOptIn?.name shouldBe "ExperimentalMaterial3Api"
        }

        test("the pagers and carousels seed their count through the state case") {
            val pagers = listOf(HorizontalPagerSpec.spec, VerticalPagerSpec.spec)
            for (spec in pagers) {
                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                call.function.packageName shouldBe "androidx.compose.foundation.pager"
                call.params.first().param shouldBe "state"
                call.params
                    .first()
                    .from
                    .map { it.value } shouldBe
                    listOf("pageCount", "initialPage")
                spec.slots.map { it.name.value } shouldBe listOf("content")
            }
            val carousels =
                listOf(
                    HorizontalMultiBrowseCarouselSpec.spec,
                    HorizontalUncontainedCarouselSpec.spec,
                    HorizontalCenteredHeroCarouselSpec.spec,
                )
            for (spec in carousels) {
                val call = spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
                call.function.packageName shouldBe "androidx.compose.material3.carousel"
                call.params.first().param shouldBe "state"
                call.params
                    .first()
                    .from
                    .map { it.value } shouldBe listOf("itemCount")
                call.requiresOptIn?.name shouldBe "ExperimentalMaterial3Api"
            }
            HorizontalPagerSpec.pageCount.bindable shouldBe false
            VerticalPagerSpec.pageCount.bindable shouldBe false
            HorizontalMultiBrowseCarouselSpec.itemCount.bindable shouldBe false
            HorizontalUncontainedCarouselSpec.itemCount.bindable shouldBe false
            HorizontalCenteredHeroCarouselSpec.itemCount.bindable shouldBe false
            HorizontalPagerSpec.initialPage.bindable shouldBe true
            VerticalPagerSpec.initialPage.bindable shouldBe true
        }

        test("the required bounds and the graphics layer derive their subset cases") {
            RequiredWidthInModifier.spec.emit.cases.size shouldBe 3
            RequiredHeightInModifier.spec.emit.cases.size shouldBe 3
            RequiredSizeInModifier.spec.emit.cases.size shouldBe 15
            GraphicsLayerModifier.spec.emit.cases.size shouldBe 16384
            GraphicsLayerModifier.spec.emit.cases
                .first()
                .whenPresent.size shouldBe 14
            GraphicsLayerModifier.spec.emit.cases
                .last()
                .whenPresent shouldBe
                setOf(
                    GraphicsLayerModifier.transformOriginX.key,
                    GraphicsLayerModifier.transformOriginY.key,
                )
            SelectableGroupModifier.spec.params shouldBe emptyList()
        }

        test("sizeIn derives one emission case per non-empty bound subset") {
            SizeInModifier.spec.emit.cases.size shouldBe 15
            SizeInModifier.spec.emit.cases
                .map { it.whenPresent.size } shouldBe
                listOf(4, 3, 3, 3, 3, 2, 2, 2, 2, 2, 2, 1, 1, 1, 1)
            DefaultMinSizeModifier.spec.emit.cases.size shouldBe 3
            MatchParentSizeModifier.spec.requiresScope shouldBe setOf(LayoutScopes.Box)
            MatchParentSizeModifier.spec.emit.scopeMember shouldBe true
        }
    })
