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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The chip, badge and list item specs: type, surface and composeCall binding, asserted from
 * the contract each spec declares rather than from how its renderer happens to read it.
 */
class ChipsBadgeListItemSpecsTest :
    FunSpec({

        test("assist chip is a press, a label and two optional icons") {
            AssistChipSpec.spec.type shouldBe ComponentType("m3.AssistChip")
            AssistChipSpec.spec.version shouldBe 1
            AssistChipSpec.spec.metadata.displayName shouldBe "Assist chip"
            AssistChipSpec.spec.metadata.category shouldBe Category.Basic
            AssistChipSpec.spec.metadata.description
                .shouldNotBeBlank()
            AssistChipSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            AssistChipSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("enabled"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("elevation"),
                    PropertyKey("borderWidth"),
                    PropertyKey("borderColor"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            AssistChipSpec.enabled.type shouldBe TypeRef.Bool
            AssistChipSpec.enabled.required shouldBe false
            AssistChipSpec.enabled.default shouldBe Value.Bool(true)
            AssistChipSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            AssistChipSpec.onClick.args shouldBe emptyList()
            AssistChipSpec.spec.slots.map { it.name } shouldBe
                listOf(SlotName("label"), SlotName("leadingIcon"), SlotName("trailingIcon"))
            AssistChipSpec.label.cardinality shouldBe Cardinality.ExactlyOne
            AssistChipSpec.leadingIcon.cardinality shouldBe Cardinality.ZeroOrOne
            AssistChipSpec.trailingIcon.cardinality shouldBe Cardinality.ZeroOrOne

            val call = AssistChipSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "AssistChip"
            call.params.map { it.param } shouldBe
                listOf("enabled", "shape", "colors", "elevation", "border")
            call.params.first().from shouldBe listOf(PropertyKey("enabled"))
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot } shouldBe
                listOf(SlotName("label"), SlotName("leadingIcon"), SlotName("trailingIcon"))
        }

        test("filter chip carries a required selection and a bare press") {
            FilterChipSpec.spec.type shouldBe ComponentType("m3.FilterChip")
            FilterChipSpec.spec.version shouldBe 1
            FilterChipSpec.spec.metadata.displayName shouldBe "Filter chip"
            FilterChipSpec.spec.metadata.category shouldBe Category.Input
            FilterChipSpec.spec.metadata.description
                .shouldNotBeBlank()
            FilterChipSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            FilterChipSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("selected"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("elevation"),
                    PropertyKey("borderWidth"),
                    PropertyKey("borderColor"),
                    PropertyKey("enabled"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            FilterChipSpec.selected.type shouldBe TypeRef.Bool
            FilterChipSpec.selected.required shouldBe true
            FilterChipSpec.enabled.type shouldBe TypeRef.Bool
            FilterChipSpec.enabled.default shouldBe Value.Bool(true)
            FilterChipSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            FilterChipSpec.onClick.args shouldBe emptyList()
            FilterChipSpec.spec.slots.map { it.name } shouldBe
                listOf(SlotName("label"), SlotName("leadingIcon"), SlotName("trailingIcon"))
            FilterChipSpec.label.cardinality shouldBe Cardinality.ExactlyOne
            FilterChipSpec.leadingIcon.cardinality shouldBe Cardinality.ZeroOrOne
            FilterChipSpec.trailingIcon.cardinality shouldBe Cardinality.ZeroOrOne

            val call = FilterChipSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "FilterChip"
            call.params.map { it.param } shouldBe
                listOf("selected", "enabled", "shape", "colors", "elevation", "border")
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot } shouldBe
                listOf(SlotName("label"), SlotName("leadingIcon"), SlotName("trailingIcon"))
        }

        test("input chip adds an avatar beside its icons") {
            InputChipSpec.spec.type shouldBe ComponentType("m3.InputChip")
            InputChipSpec.spec.version shouldBe 1
            InputChipSpec.spec.metadata.displayName shouldBe "Input chip"
            InputChipSpec.spec.metadata.category shouldBe Category.Input
            InputChipSpec.spec.metadata.description
                .shouldNotBeBlank()
            InputChipSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            InputChipSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("selected"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("borderWidth"),
                    PropertyKey("borderColor"),
                    PropertyKey("enabled"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            InputChipSpec.selected.type shouldBe TypeRef.Bool
            InputChipSpec.selected.required shouldBe true
            InputChipSpec.enabled.default shouldBe Value.Bool(true)
            InputChipSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            InputChipSpec.onClick.args shouldBe emptyList()
            InputChipSpec.spec.slots.map { it.name } shouldBe
                listOf(
                    SlotName("label"),
                    SlotName("leadingIcon"),
                    SlotName("avatar"),
                    SlotName("trailingIcon"),
                )
            InputChipSpec.label.cardinality shouldBe Cardinality.ExactlyOne
            InputChipSpec.avatar.cardinality shouldBe Cardinality.ZeroOrOne

            val call = InputChipSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "InputChip"
            call.params.map { it.param } shouldBe
                listOf("selected", "enabled", "shape", "colors", "border")
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot } shouldBe
                listOf(
                    SlotName("label"),
                    SlotName("leadingIcon"),
                    SlotName("avatar"),
                    SlotName("trailingIcon"),
                )
        }

        test("suggestion chip spells its one icon the way Material does") {
            SuggestionChipSpec.spec.type shouldBe ComponentType("m3.SuggestionChip")
            SuggestionChipSpec.spec.version shouldBe 1
            SuggestionChipSpec.spec.metadata.displayName shouldBe "Suggestion chip"
            SuggestionChipSpec.spec.metadata.category shouldBe Category.Basic
            SuggestionChipSpec.spec.metadata.description
                .shouldNotBeBlank()
            SuggestionChipSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            SuggestionChipSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("enabled"),
                    PropertyKey("shape"),
                    PropertyKey("cornerRadius"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                    PropertyKey("elevation"),
                    PropertyKey("borderWidth"),
                    PropertyKey("borderColor"),
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                )
            SuggestionChipSpec.enabled.type shouldBe TypeRef.Bool
            SuggestionChipSpec.enabled.default shouldBe Value.Bool(true)
            SuggestionChipSpec.spec.events.map { it.key } shouldBe listOf(EventKey("onClick"))
            SuggestionChipSpec.onClick.args shouldBe emptyList()
            SuggestionChipSpec.spec.slots.map { it.name } shouldBe
                listOf(SlotName("label"), SlotName("icon"))
            SuggestionChipSpec.label.cardinality shouldBe Cardinality.ExactlyOne
            SuggestionChipSpec.icon.cardinality shouldBe Cardinality.ZeroOrOne

            val call =
                SuggestionChipSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "SuggestionChip"
            call.params.map { it.param } shouldBe
                listOf("enabled", "shape", "colors", "elevation", "border")
            call.events.map { it.event to it.param } shouldBe
                listOf(EventKey("onClick") to "onClick")
            call.slots.map { it.slot } shouldBe listOf(SlotName("label"), SlotName("icon"))
        }

        test("badge is an optional trailing content and no press") {
            BadgeSpec.spec.type shouldBe ComponentType("m3.Badge")
            BadgeSpec.spec.version shouldBe 1
            BadgeSpec.spec.metadata.displayName shouldBe "Badge"
            BadgeSpec.spec.metadata.category shouldBe Category.Basic
            BadgeSpec.spec.metadata.description
                .shouldNotBeBlank()
            BadgeSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            BadgeSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("a11yLabel"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                    PropertyKey("containerColor"),
                    PropertyKey("contentColor"),
                )
            BadgeSpec.spec.events shouldBe emptyList()
            BadgeSpec.spec.slots.map { it.name } shouldBe listOf(SlotName("content"))
            BadgeSpec.content.cardinality shouldBe Cardinality.ZeroOrOne

            val call = BadgeSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "Badge"
            call.params.map { it.param } shouldBe listOf("containerColor", "contentColor")
            call.events shouldBe emptyList()
            call.slots.map { it.slot } shouldBe listOf(SlotName("content"))
        }

        test("list item is five slots, a required headline and no invented press") {
            ListItemSpec.spec.type shouldBe ComponentType("m3.ListItem")
            ListItemSpec.spec.version shouldBe 1
            ListItemSpec.spec.metadata.displayName shouldBe "List item"
            ListItemSpec.spec.metadata.category shouldBe Category.Basic
            ListItemSpec.spec.metadata.description
                .shouldNotBeBlank()
            ListItemSpec.spec.metadata.keywords
                .shouldNotBeEmpty()
            ListItemSpec.spec.properties.map { it.key } shouldBe
                listOf(
                    PropertyKey("a11yLabel"),
                    PropertyKey("containerColor"),
                    PropertyKey("headlineColor"),
                    PropertyKey("supportingColor"),
                    PropertyKey("a11yRole"),
                    PropertyKey("a11yHidden"),
                    PropertyKey("a11yFocusOrder"),
                    PropertyKey("tonalElevation"),
                    PropertyKey("shadowElevation"),
                )
            ListItemSpec.spec.events shouldBe emptyList()
            ListItemSpec.spec.slots.map { it.name } shouldBe
                listOf(
                    SlotName("headlineContent"),
                    SlotName("overlineContent"),
                    SlotName("supportingContent"),
                    SlotName("leadingContent"),
                    SlotName("trailingContent"),
                )
            ListItemSpec.headlineContent.cardinality shouldBe Cardinality.ExactlyOne
            ListItemSpec.overlineContent.cardinality shouldBe Cardinality.ZeroOrOne
            ListItemSpec.supportingContent.cardinality shouldBe Cardinality.ZeroOrOne
            ListItemSpec.leadingContent.cardinality shouldBe Cardinality.ZeroOrOne
            ListItemSpec.trailingContent.cardinality shouldBe Cardinality.ZeroOrOne

            val call = ListItemSpec.spec.codegen.shouldBeInstanceOf<CodegenBinding.ComposeCall>()
            call.function.packageName shouldBe "androidx.compose.material3"
            call.function.name shouldBe "ListItem"
            call.params.map { it.param } shouldBe
                listOf("colors", "tonalElevation", "shadowElevation")
            call.events shouldBe emptyList()
            call.slots.map { it.slot } shouldBe
                listOf(
                    SlotName("headlineContent"),
                    SlotName("overlineContent"),
                    SlotName("supportingContent"),
                    SlotName("leadingContent"),
                    SlotName("trailingContent"),
                )
        }
    })
