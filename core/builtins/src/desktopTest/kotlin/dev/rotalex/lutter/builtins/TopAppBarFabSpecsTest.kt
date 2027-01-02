package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.CodegenBinding
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The top app bar and floating button specs: types, slots, events and call bindings.
 *
 * Each assertion reads the spec the way validation, the palette and codegen read it, so a
 * renamed slot, a dropped event or a binding that stops naming the real Material parameter
 * fails here rather than in a generated file that no longer compiles.
 */
class TopAppBarFabSpecsTest :
    FunSpec({

        test("top app bar carries a title, an optional navigation icon and row actions") {
            TopAppBarSpec.spec.type shouldBe ComponentType("m3.TopAppBar")
            TopAppBarSpec.spec.version shouldBe 1
            TopAppBarSpec.spec.metadata.displayName shouldBe "Top app bar"
            TopAppBarSpec.spec.metadata.category shouldBe Category.Layout
            TopAppBarSpec.spec.metadata.description
                .shouldNotBeEmpty()
            TopAppBarSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            TopAppBarSpec.spec.slots.map { it.name } shouldBe
                listOf(
                    SlotName("subtitle"),
                    SlotName("title"),
                    SlotName("navigationIcon"),
                    SlotName("actions"),
                )
            TopAppBarSpec.title.cardinality shouldBe Cardinality.ExactlyOne
            TopAppBarSpec.navigationIcon.cardinality shouldBe Cardinality.ZeroOrOne
            TopAppBarSpec.actions.cardinality shouldBe Cardinality.Many
            TopAppBarSpec.actions.provides shouldBe setOf(LayoutScopes.Row)
            TopAppBarSpec.spec.events shouldBe emptyList()
            TopAppBarSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("a11yLabel"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )

            val call = TopAppBarSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "TopAppBar")
            call.params.map { it.param } shouldBe listOf("colors")
            call.events shouldBe emptyList()
            call.slots.map { it.slot to it.target } shouldBe
                listOf(
                    SlotName("title") to LambdaTarget.NamedParam("title"),
                    SlotName("subtitle") to LambdaTarget.NamedParam("subtitle"),
                    SlotName("navigationIcon") to LambdaTarget.NamedParam("navigationIcon"),
                    SlotName("actions") to LambdaTarget.NamedParam("actions"),
                )
            call.requiresOptIn shouldBe
                KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3ExpressiveApi")
        }

        test("floating action button carries one content slot and a bound press") {
            FloatingActionButtonSpec.spec.type shouldBe ComponentType("m3.FloatingActionButton")
            FloatingActionButtonSpec.spec.version shouldBe 1
            FloatingActionButtonSpec.spec.metadata.displayName shouldBe "Floating action button"
            FloatingActionButtonSpec.spec.metadata.category shouldBe Category.Basic
            FloatingActionButtonSpec.spec.metadata.description
                .shouldNotBeEmpty()
            FloatingActionButtonSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            FloatingActionButtonSpec.content.cardinality shouldBe Cardinality.ExactlyOne
            FloatingActionButtonSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            FloatingActionButtonSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("a11yLabel"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("elevation"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )

            val call =
                FloatingActionButtonSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "FloatingActionButton")
            call.params.map { it.param } shouldBe
                listOf("shape", "containerColor", "contentColor", "elevation")
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot to it.target } shouldBe
                listOf(SlotName("content") to LambdaTarget.Trailing)
            call.requiresOptIn shouldBe null
        }

        test("icon button carries an enabled state, one content slot and a bound press") {
            IconButtonSpec.spec.type shouldBe ComponentType("m3.IconButton")
            IconButtonSpec.spec.version shouldBe 1
            IconButtonSpec.spec.metadata.displayName shouldBe "Icon button"
            IconButtonSpec.spec.metadata.category shouldBe Category.Basic
            IconButtonSpec.spec.metadata.description
                .shouldNotBeEmpty()
            IconButtonSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            IconButtonSpec.enabled.default shouldBe Value.Bool(true)
            IconButtonSpec.content.cardinality shouldBe Cardinality.ExactlyOne
            IconButtonSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            IconButtonSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("enabled"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )

            val call = IconButtonSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "IconButton")
            call.params.map { it.param } shouldBe listOf("enabled", "shape", "colors")
            call.params.first().from shouldBe listOf(PropertyKey("enabled"))
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot to it.target } shouldBe
                listOf(SlotName("content") to LambdaTarget.Trailing)
            call.requiresOptIn shouldBe null
        }

        test("extended floating action button carries text and icon slots and an expanded state") {
            ExtendedFloatingActionButtonSpec.spec.type shouldBe
                ComponentType("m3.ExtendedFloatingActionButton")
            ExtendedFloatingActionButtonSpec.spec.version shouldBe 1
            ExtendedFloatingActionButtonSpec.spec.metadata.displayName shouldBe
                "Extended floating action button"
            ExtendedFloatingActionButtonSpec.spec.metadata.category shouldBe Category.Basic
            ExtendedFloatingActionButtonSpec.spec.metadata.description
                .shouldNotBeEmpty()
            ExtendedFloatingActionButtonSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            ExtendedFloatingActionButtonSpec.expanded.default shouldBe Value.Bool(true)
            ExtendedFloatingActionButtonSpec.spec.slots.map { it.name } shouldBe
                listOf(SlotName("text"), SlotName("icon"))
            ExtendedFloatingActionButtonSpec.text.cardinality shouldBe Cardinality.ExactlyOne
            ExtendedFloatingActionButtonSpec.icon.cardinality shouldBe Cardinality.ExactlyOne
            ExtendedFloatingActionButtonSpec.spec.events.map { it.key } shouldBe
                listOf(EventKey("onClick"))
            ExtendedFloatingActionButtonSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("expanded"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("elevation"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )

            val call =
                ExtendedFloatingActionButtonSpec.spec.codegen
                    .shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe
                KotlinSymbol("androidx.compose.material3", "ExtendedFloatingActionButton")
            call.params.map { it.param } shouldBe
                listOf(
                    "shape",
                    "containerColor",
                    "contentColor",
                    "elevation",
                    "expanded",
                )
            call.params.last().from shouldBe listOf(PropertyKey("expanded"))
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot to it.target } shouldBe
                listOf(
                    SlotName("text") to LambdaTarget.NamedParam("text"),
                    SlotName("icon") to LambdaTarget.NamedParam("icon"),
                )
            call.requiresOptIn shouldBe null
        }
    })
