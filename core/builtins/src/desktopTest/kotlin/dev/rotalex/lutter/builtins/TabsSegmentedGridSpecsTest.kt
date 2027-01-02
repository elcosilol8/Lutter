package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.CodegenBinding
import dev.rotalex.lutter.schema.component.EventBinding
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.ValueEmit
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The tab, segmented and grid specs: the shapes renderers, validation and codegen share.
 *
 * Each assertion is the contract a consumer reads — the type name a document writes, the
 * properties and slots the editor offers, and the Compose call the generator spells — so a
 * drift in any of the three fails here rather than in a document.
 */
class TabsSegmentedGridSpecsTest :
    FunSpec({

        test("tab row is a selected index over a receiverless many slot") {
            TabRowSpec.spec.type shouldBe ComponentType("m3.TabRow")
            TabRowSpec.spec.version shouldBe 1
            TabRowSpec.spec.metadata.displayName shouldBe "Tab row"
            TabRowSpec.spec.metadata.category shouldBe Category.Layout
            TabRowSpec.spec.metadata.description
                .shouldNotBeEmpty()
            TabRowSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            TabRowSpec.spec.properties.map { it.key } shouldBe
                listOf(PropertyKey("selectedTabIndex"))
            TabRowSpec.selectedTabIndex.type shouldBe TypeRef.Int32
            TabRowSpec.selectedTabIndex.required shouldBe false
            TabRowSpec.selectedTabIndex.default shouldBe Value.Int32(0)
            TabRowSpec.content.cardinality shouldBe Cardinality.Many
            TabRowSpec.content.provides shouldBe emptySet()

            val call =
                TabRowSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "PrimaryTabRow")
            call.params.map { it.param } shouldBe listOf("selectedTabIndex")
            call.params.single().from shouldBe listOf(PropertyKey("selectedTabIndex"))
            call.params.single().emit shouldBe ValueEmit.Direct
            call.params.single().omitWhenDefault shouldBe false
            call.events shouldBe emptyList()
            call.guard shouldBe null
            call.requiresOptIn shouldBe null
            call.slots.single().slot shouldBe SlotName("content")
            call.slots.single().target shouldBe LambdaTarget.Trailing
        }

        test("tab is a required selection a press and two optional bare slots") {
            TabSpec.spec.type shouldBe ComponentType("m3.Tab")
            TabSpec.spec.metadata.displayName shouldBe "Tab"
            TabSpec.spec.metadata.category shouldBe Category.Basic
            TabSpec.spec.metadata.description
                .shouldNotBeEmpty()
            TabSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            TabSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("selected"),
                    PropertyKey("enabled"),
                    PropertyKey("selectedContentColor"),
                    PropertyKey("unselectedContentColor"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            TabSpec.selected.type shouldBe TypeRef.Bool
            TabSpec.selected.required shouldBe true
            TabSpec.enabled.default shouldBe Value.Bool(true)
            TabSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            TabSpec.text.cardinality shouldBe Cardinality.ZeroOrOne
            TabSpec.text.provides shouldBe emptySet()
            TabSpec.icon.cardinality shouldBe Cardinality.ZeroOrOne
            TabSpec.icon.provides shouldBe emptySet()

            val call =
                TabSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "Tab")
            call.params.map { it.param } shouldBe
                listOf(
                    "selected",
                    "enabled",
                    "selectedContentColor",
                    "unselectedContentColor",
                )
            call.events shouldBe listOf(EventBinding(EventKey("onClick"), "onClick"))
            call.guard shouldBe null
            call.requiresOptIn shouldBe null
            call.slots.map { it.slot to it.target } shouldBe
                listOf(
                    SlotName("text") to LambdaTarget.NamedParam("text"),
                    SlotName("icon") to LambdaTarget.NamedParam("icon"),
                )
        }

        test("segmented button row is one row of segments the row scope aligns") {
            SegmentedButtonRowSpec.spec.type shouldBe ComponentType("m3.SegmentedButtonRow")
            SegmentedButtonRowSpec.spec.metadata.displayName shouldBe "Segmented button row"
            SegmentedButtonRowSpec.spec.metadata.category shouldBe Category.Layout
            SegmentedButtonRowSpec.spec.metadata.description
                .shouldNotBeEmpty()
            SegmentedButtonRowSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            SegmentedButtonRowSpec.spec.properties.map { it.key } shouldBe emptyList()
            SegmentedButtonRowSpec.content.cardinality shouldBe Cardinality.Many
            SegmentedButtonRowSpec.content.provides shouldBe setOf(LayoutScopes.Row)

            val call =
                SegmentedButtonRowSpec.spec.codegen
                    .shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe
                KotlinSymbol("androidx.compose.material3", "SingleChoiceSegmentedButtonRow")
            call.params shouldBe emptyList()
            call.events shouldBe emptyList()
            call.guard shouldBe null
            call.requiresOptIn shouldBe null
            call.slots.single().slot shouldBe SlotName("content")
            call.slots.single().target shouldBe LambdaTarget.Trailing
        }

        test("segmented button cuts its shape from its declared position") {
            SegmentedButtonSpec.spec.type shouldBe ComponentType("m3.SegmentedButton")
            SegmentedButtonSpec.spec.metadata.displayName shouldBe "Segmented button"
            SegmentedButtonSpec.spec.metadata.category shouldBe Category.Basic
            SegmentedButtonSpec.spec.metadata.description
                .shouldNotBeEmpty()
            SegmentedButtonSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            SegmentedButtonSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("selected"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("borderWidth"),
                    PropertyKey("borderColor"),
                    PropertyKey("paddingStart"),
                    PropertyKey("paddingTop"),
                    PropertyKey("paddingEnd"),
                    PropertyKey("paddingBottom"),
                    PropertyKey("enabled"),
                    PropertyKey("index"),
                    PropertyKey("count"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            SegmentedButtonSpec.selected.required shouldBe true
            SegmentedButtonSpec.enabled.default shouldBe Value.Bool(true)
            SegmentedButtonSpec.index.type shouldBe TypeRef.Int32
            SegmentedButtonSpec.index.default shouldBe Value.Int32(0)
            SegmentedButtonSpec.count.type shouldBe TypeRef.Int32
            SegmentedButtonSpec.count.default shouldBe Value.Int32(1)
            SegmentedButtonSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            SegmentedButtonSpec.label.cardinality shouldBe Cardinality.ExactlyOne
            SegmentedButtonSpec.label.provides shouldBe setOf(LayoutScopes.Row)
            SegmentedButtonSpec.icon.cardinality shouldBe Cardinality.ZeroOrOne
            SegmentedButtonSpec.icon.provides shouldBe emptySet()

            val call =
                SegmentedButtonSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe KotlinSymbol("androidx.compose.material3", "SegmentedButton")
            call.params.map { it.param } shouldBe
                listOf(
                    "selected",
                    "shape",
                    "enabled",
                    "colors",
                    "border",
                    "contentPadding",
                )
            call.events shouldBe listOf(EventBinding(EventKey("onClick"), "onClick"))
            call.guard shouldBe null
            call.requiresOptIn shouldBe null
            call.slots.map { it.slot to it.target } shouldBe
                listOf(
                    SlotName("icon") to LambdaTarget.NamedParam("icon"),
                    SlotName("label") to LambdaTarget.Trailing,
                )

            val shape = call.params.single { it.param == "shape" }
            shape.from shouldBe listOf(PropertyKey("index"), PropertyKey("count"))
            shape.omitWhenDefault shouldBe false
            val cases = shape.emit.shouldBeInstanceOf<ValueEmit.Cases>()
            cases.cases.map { it.whenPresent } shouldBe
                listOf(
                    setOf(PropertyKey("index"), PropertyKey("count")),
                    setOf(PropertyKey("index")),
                    setOf(PropertyKey("count")),
                    emptySet(),
                )
            cases.cases.first().pattern shouldBe
                "SegmentedButtonDefaults.itemShape(index = {index}, count = {count})"
            cases.cases.last().pattern shouldBe
                "SegmentedButtonDefaults.itemShape(index = 0, count = 1)"
            cases.cases.forEach { kase ->
                kase.imports shouldBe
                    listOf(KotlinSymbol("androidx.compose.material3", "SegmentedButtonDefaults"))
            }
        }

        test("lazy vertical grid folds the iteration frame into fixed columns") {
            LazyVerticalGridSpec.spec.type shouldBe ComponentType("core.LazyVerticalGrid")
            LazyVerticalGridSpec.spec.metadata.displayName shouldBe "Lazy vertical grid"
            LazyVerticalGridSpec.spec.metadata.category shouldBe Category.Layout
            LazyVerticalGridSpec.spec.metadata.description
                .shouldNotBeEmpty()
            LazyVerticalGridSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            LazyVerticalGridSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("items"),
                    PropertyKey("paddingStart"),
                    PropertyKey("paddingTop"),
                    PropertyKey("paddingEnd"),
                    PropertyKey("paddingBottom"),
                    PropertyKey("reverseLayout"),
                    PropertyKey("userScrollEnabled"),
                    PropertyKey("columns"),
                    PropertyKey("spacing"),
                )
            LazyVerticalGridSpec.items.type shouldBe TypeRef.ListOf(TypeRef.Str)
            LazyVerticalGridSpec.items.required shouldBe true
            LazyVerticalGridSpec.columns.type shouldBe TypeRef.Int32
            LazyVerticalGridSpec.columns.default shouldBe Value.Int32(2)
            LazyVerticalGridSpec.iteration.itemName shouldBe "item"
            LazyVerticalGridSpec.iteration.itemType shouldBe TypeRef.Str
            LazyVerticalGridSpec.iteration.source shouldBe PropertyKey("items")
            LazyVerticalGridSpec.children.cardinality shouldBe Cardinality.Many
            LazyVerticalGridSpec.children.provides shouldBe emptySet()
            LazyVerticalGridSpec.children.iteration shouldBe LazyVerticalGridSpec.iteration

            val call =
                LazyVerticalGridSpec.spec.codegen
                    .shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function shouldBe
                KotlinSymbol("androidx.compose.foundation.lazy.grid", "LazyVerticalGrid")
            call.params.map { it.param } shouldBe
                listOf(
                    "columns",
                    "verticalArrangement",
                    "horizontalArrangement",
                    "contentPadding",
                    "reverseLayout",
                    "userScrollEnabled",
                )
            call.events shouldBe emptyList()
            call.guard shouldBe null
            call.requiresOptIn shouldBe null
            call.slots.single().slot shouldBe SlotName("children")
            call.slots.single().target shouldBe LambdaTarget.Trailing

            val columns = call.params.single { it.param == "columns" }
            columns.from shouldBe listOf(PropertyKey("columns"))
            columns.omitWhenDefault shouldBe false
            val columnCases = columns.emit.shouldBeInstanceOf<ValueEmit.Cases>()
            columnCases.cases.map { it.whenPresent } shouldBe
                listOf(setOf(PropertyKey("columns")), emptySet())
            columnCases.cases.first().pattern shouldBe "GridCells.Fixed({columns})"
            columnCases.cases.last().pattern shouldBe "GridCells.Fixed(2)"
            columnCases.cases.forEach { kase ->
                kase.imports shouldBe
                    listOf(
                        KotlinSymbol("androidx.compose.foundation.lazy.grid", "GridCells"),
                    )
            }

            val arrangements = call.params.filter { it.param.endsWith("Arrangement") }
            arrangements.map { it.from } shouldBe
                listOf(listOf(PropertyKey("spacing")), listOf(PropertyKey("spacing")))
            arrangements.forEach { arrangement ->
                val cases = arrangement.emit.shouldBeInstanceOf<ValueEmit.Cases>()
                cases.cases.single().pattern shouldBe "Arrangement.spacedBy({spacing})"
                cases.cases.single().imports shouldBe
                    listOf(KotlinSymbol("androidx.compose.foundation.layout", "Arrangement"))
            }
        }
    })
