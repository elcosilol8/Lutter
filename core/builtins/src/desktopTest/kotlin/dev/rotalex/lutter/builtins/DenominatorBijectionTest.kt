package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.schema.Schema
import dev.rotalex.lutter.schema.component.CodegenBinding
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.types.TypeSpec
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.File

/**
 * The denominator bijection: every pinned Compose overload is accounted for.
 *
 * The CSVs under `denominator/` are the versioned denominator for Compose
 * Multiplatform 1.11.1 and Material 3 1.12.0-alpha03. A covered or partial row
 * must name a registered spec, a missing row must name its planned wave and
 * claim no spec, and an excluded row must use a reason from the closed list.
 * In the other direction every registered component and modifier must appear
 * in the table, apart from the two documented non-denominator components, so
 * a new spec cannot land uncounted and a counted row cannot point at a spec
 * that does not exist. A spec emitting a deprecated Compose name fails here
 * even if its document type keeps a historical name.
 */
class DenominatorBijectionTest :
    FunSpec({
        val excludedReasons =
            setOf(
                "behavior-state",
                "code-lambda",
                "custom-layout-code",
                "debug-overlay",
                "defaults-member",
                "deprecated",
                "document-root-theme",
                "event-callback",
                "identity-object",
                "lambda-duplicate",
                "modifier-not-component",
                "platform-infra",
                "state-provider",
                "tooling",
                "transition-identity",
                "value-provider",
                "vector-dsl",
            )
        val deprecatedEmissions =
            setOf(
                "TabRow",
                "DockedSearchBar",
                "TonalToggleButton",
                "scrollbar",
            )

        fun denominatorDir(): File {
            var dir: File? = File(System.getProperty("user.dir")).absoluteFile
            while (dir != null) {
                val candidate = File(dir, "denominator")
                if (File(candidate, "modifiers.csv").isFile) return candidate
                dir = dir.parentFile
            }
            error("denominator directory not found from ${System.getProperty("user.dir")}")
        }

        fun parseCsv(file: File): List<Map<String, String>> {
            val text = file.readText()
            val rows = mutableListOf<List<String>>()
            var row = mutableListOf<String>()
            var field = StringBuilder()
            var quoted = false
            var index = 0
            while (index < text.length) {
                val char = text[index]
                when {
                    quoted && char == '"' && index + 1 < text.length && text[index + 1] == '"' -> {
                        field.append('"')
                        index++
                    }

                    char == '"' -> {
                        quoted = !quoted
                    }

                    !quoted && char == ',' -> {
                        row.add(field.toString())
                        field = StringBuilder()
                    }

                    !quoted && (char == '\n' || char == '\r') -> {
                        if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') index++
                        row.add(field.toString())
                        field = StringBuilder()
                        if (row.any { it.isNotEmpty() }) rows.add(row)
                        row = mutableListOf()
                    }

                    else -> {
                        field.append(char)
                    }
                }
                index++
            }
            if (field.isNotEmpty() || row.isNotEmpty()) {
                row.add(field.toString())
                rows.add(row)
            }
            val header = rows.first()
            return rows.drop(1).map { values ->
                header.zip(values + List(header.size - values.size) { "" }).toMap()
            }
        }

        fun checkRows(
            rows: List<Map<String, String>>,
            registered: Set<String>,
        ) {
            for (row in rows) {
                val status = row.getValue("status")
                val spec = row.getValue("spec")
                val wave = row.getValue("wave")
                row.getValue("source").contains(":") shouldBe true
                when {
                    status == "covered" || status == "partial" -> {
                        (spec in registered) shouldBe true
                        wave shouldBe "A"
                    }

                    status == "missing" -> {
                        spec shouldBe ""
                        (wave in setOf("B", "C", "D")) shouldBe true
                    }

                    status.startsWith("excluded:") -> {
                        (status.removePrefix("excluded:") in excludedReasons) shouldBe true
                        spec shouldBe ""
                    }

                    else -> {
                        error("unknown denominator status $status")
                    }
                }
            }
        }

        test("every denominator row is accounted for and no spec is orphaned") {
            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinSpecs()
                    registerBuiltinModifiers()
                    registerBuiltinEnums()
                }
            val componentTypes =
                schema.components
                    .all()
                    .map { it.type.value }
                    .toSet()
            val modifierTypes =
                schema.modifiers
                    .all()
                    .map { it.type.value }
                    .toSet()
            val modifiers = parseCsv(File(denominatorDir(), "modifiers.csv"))
            val components = parseCsv(File(denominatorDir(), "components.csv"))

            modifiers.size shouldBe 264
            components.size shouldBe 438
            checkRows(modifiers, modifierTypes)
            checkRows(components, componentTypes)

            val mappedModifiers = modifiers.map { it.getValue("spec") }.filter { it.isNotEmpty() }.toSet()
            val mappedComponents = components.map { it.getValue("spec") }.filter { it.isNotEmpty() }.toSet()
            (modifierTypes - mappedModifiers) shouldBe emptySet()
            (componentTypes - mappedComponents) shouldBe setOf("core.SlotOutlet", "m3.TabRow")

            val modifierCounts =
                modifiers
                    .filter { !it.getValue("status").startsWith("excluded:") }
                    .groupingBy { it.getValue("status") }
                    .eachCount()
            val componentCounts =
                components
                    .filter { !it.getValue("status").startsWith("excluded:") }
                    .groupingBy { it.getValue("status") }
                    .eachCount()
            modifierCounts.values.sum() shouldBe 145
            componentCounts.values.sum() shouldBe 255
        }

        test("no registered spec emits a deprecated Compose name") {
            val schema: Schema<ComponentSpec, ModifierSpec, String, String, TypeSpec> =
                Schema.build<ComponentSpec, ModifierSpec, String, String, TypeSpec> {
                    registerBuiltinSpecs()
                    registerBuiltinModifiers()
                    registerBuiltinEnums()
                }
            for (spec in schema.components.all()) {
                val call = spec.codegen as? CodegenBinding.ComposeCall ?: continue
                (call.function.name in deprecatedEmissions) shouldBe false
            }
            for (spec in schema.modifiers.all()) {
                (spec.emit.function.name in deprecatedEmissions) shouldBe false
            }
        }
    })
