package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Form validation: text fields carrying a `validation` prop become
 * `TextFormField`s with composable validators from the generated
 * `AppValidators` class, and screens containing them are wrapped in a
 * `Form` whose key submit actions validate before running.
 *
 * The validation grammar is a pipe separated rule list, for example
 * `required|email` or `required|minLength:8|match:password`. A list value
 * of rule strings is accepted as well.
 */
public object FlutterFormValidation {
    /** File path of the generated validators. */
    public const val VALIDATORS_PATH: String = "lib/forms/app_validators.dart"

    /**
     * One parsed validation rule.
     */
    public data class Rule(
        val name: String,
        val argument: String = "",
    )

    /**
     * Rule names the generated validators implement.
     */
    public val knownRules: Set<String> =
        setOf(
            "required",
            "email",
            "minLength",
            "maxLength",
            "numeric",
            "integer",
            "url",
            "phone",
            "match",
            "pattern",
            "min",
            "max",
        )

    /**
     * Parses the validation rules of [node], empty when the node carries
     * no validation prop.
     */
    public fun rulesOf(node: MtNode): List<Rule> {
        val raw =
            when (val value = node.prop("validation")) {
                is MtValue.Text -> {
                    value.value.split('|')
                }

                is MtValue.ListValue -> {
                    value.items
                        .filterIsInstance<MtValue.Text>()
                        .flatMap { it.value.split('|') }
                }

                else -> {
                    emptyList()
                }
            }
        return raw.map { it.trim() }.filter { it.isNotEmpty() }.map { rule ->
            Rule(
                name = rule.substringBefore(':').trim(),
                argument = rule.substringAfter(':', "").trim(),
            )
        }
    }

    /**
     * True when [node] is a text field with validation rules.
     */
    public fun isValidatedField(node: MtNode): Boolean = node.kind == "TextField" && rulesOf(node).isNotEmpty()

    /**
     * True when any node in [root] is a validated field.
     */
    public fun treeHasValidatedFields(root: MtNode): Boolean = walkNodes(root).any { isValidatedField(it) }

    /**
     * True when the document needs the validators file.
     */
    public fun documentNeedsValidators(document: MtDocument): Boolean =
        document.screens.any { treeHasValidatedFields(it.root) } ||
            document.components.any { treeHasValidatedFields(it.root) }

    /**
     * Dart validator expression for [node], composing every rule through
     * `AppValidators.compose`. Unknown rules are reported and skipped.
     */
    public fun validatorExpression(
        node: MtNode,
        report: FlutterReport,
    ): String? {
        val rules = rulesOf(node)
        if (rules.isEmpty()) return null
        val label = node.textOrNull("label") ?: "This field"
        val parts = mutableListOf<String>()
        for (rule in rules) {
            when (rule.name) {
                "required" -> {
                    parts +=
                        "AppValidators.required(${DartLiteral.string("$label is required")})"
                }

                "email" -> {
                    parts += "AppValidators.email()"
                }

                "minLength" -> {
                    val length = rule.argument.toIntOrNull()
                    if (length == null) {
                        report.warning(
                            FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                            "minLength rule on '${node.id.value}' needs a number, got '${rule.argument}'",
                            node.id,
                        )
                    } else {
                        parts += "AppValidators.minLength($length)"
                    }
                }

                "maxLength" -> {
                    val length = rule.argument.toIntOrNull()
                    if (length == null) {
                        report.warning(
                            FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                            "maxLength rule on '${node.id.value}' needs a number, got '${rule.argument}'",
                            node.id,
                        )
                    } else {
                        parts += "AppValidators.maxLength($length)"
                    }
                }

                "numeric" -> {
                    parts += "AppValidators.numeric()"
                }

                "integer" -> {
                    parts += "AppValidators.integer()"
                }

                "url" -> {
                    parts += "AppValidators.url()"
                }

                "phone" -> {
                    parts += "AppValidators.phone()"
                }

                "min" -> {
                    rule.argument.toDoubleOrNull()?.let {
                        parts += "AppValidators.minValue(${DartLiteral.number(it)})"
                    }
                }

                "max" -> {
                    rule.argument.toDoubleOrNull()?.let {
                        parts += "AppValidators.maxValue(${DartLiteral.number(it)})"
                    }
                }

                "pattern" -> {
                    parts +=
                        "AppValidators.pattern(${DartLiteral.string(rule.argument)})"
                }

                "match" -> {
                    val other = DartNames.controllerName(rule.argument)
                    parts += "AppValidators.matchController($other, " +
                        "${DartLiteral.string("$label does not match")})"
                }

                else -> {
                    report.warning(
                        FlutterDiagnosticCode.UNKNOWN_PROP,
                        "validation rule '${rule.name}' on '${node.id.value}' is not known and was skipped",
                        node.id,
                    )
                }
            }
        }
        if (parts.isEmpty()) return null
        if (parts.size == 1) return parts.single()
        return "AppValidators.compose([${parts.joinToString(", ")}])"
    }

    /**
     * Generates `lib/forms/app_validators.dart`.
     */
    public fun generateValidators(): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/widgets.dart';")
        writer.line()
        writer.doc(
            "Composable form validators generated for validated text fields. " +
                "Each validator returns an error message or null, following the " +
                "FormField validator contract.",
        )
        writer.braced("abstract final class AppValidators") {
            doc("Runs [validators] in order and returns the first error.")
            braced(
                "static FormFieldValidator<String> compose(" +
                    "List<FormFieldValidator<String>> validators)",
            ) {
                braced("return (value)") {
                    braced("for (final validator in validators)") {
                        line("final error = validator(value);")
                        line("if (error != null) return error;")
                    }
                    line("return null;")
                }
                line(";")
            }
            line()
            doc("Fails when the value is empty or only whitespace.")
            braced("static FormFieldValidator<String> required(String message)") {
                line("return (value) =>")
                line("    (value == null || value.trim().isEmpty) ? message : null;")
            }
            line()
            doc("Fails when the value is not a plausible email address.")
            braced("static FormFieldValidator<String> email([String? message])") {
                line("final pattern = RegExp(r'^[^@\\s]+@[^@\\s]+\\.[^@\\s]+\$');")
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  return pattern.hasMatch(value.trim())")
                line("      ? null")
                line("      : (message ?? 'Enter a valid email address');")
                line("};")
            }
            line()
            doc("Fails when the value is shorter than [length].")
            braced("static FormFieldValidator<String> minLength(int length)") {
                line("return (value) =>")
                line("    (value != null && value.length < length)")
                line("        ? 'Must be at least \$length characters'")
                line("        : null;")
            }
            line()
            doc("Fails when the value is longer than [length].")
            braced("static FormFieldValidator<String> maxLength(int length)") {
                line("return (value) =>")
                line("    (value != null && value.length > length)")
                line("        ? 'Must be at most \$length characters'")
                line("        : null;")
            }
            line()
            doc("Fails when the value is not a number.")
            braced("static FormFieldValidator<String> numeric()") {
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  return double.tryParse(value) == null ? 'Enter a number' : null;")
                line("};")
            }
            line()
            doc("Fails when the value is not a whole number.")
            braced("static FormFieldValidator<String> integer()") {
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  return int.tryParse(value) == null ? 'Enter a whole number' : null;")
                line("};")
            }
            line()
            doc("Fails when the numeric value is below [minimum].")
            braced("static FormFieldValidator<String> minValue(double minimum)") {
                line("return (value) {")
                line("  final parsed = double.tryParse(value ?? '');")
                line("  if (parsed == null) return null;")
                line("  return parsed < minimum ? 'Must be at least \$minimum' : null;")
                line("};")
            }
            line()
            doc("Fails when the numeric value is above [maximum].")
            braced("static FormFieldValidator<String> maxValue(double maximum)") {
                line("return (value) {")
                line("  final parsed = double.tryParse(value ?? '');")
                line("  if (parsed == null) return null;")
                line("  return parsed > maximum ? 'Must be at most \$maximum' : null;")
                line("};")
            }
            line()
            doc("Fails when the value is not an absolute URL.")
            braced("static FormFieldValidator<String> url()") {
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  final uri = Uri.tryParse(value.trim());")
                line("  final valid = uri != null && uri.hasScheme && uri.host.isNotEmpty;")
                line("  return valid ? null : 'Enter a valid URL';")
                line("};")
            }
            line()
            doc("Fails when the value has too few digits to be a phone number.")
            braced("static FormFieldValidator<String> phone()") {
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  final digits = value.replaceAll(RegExp(r'[^0-9]'), '');")
                line("  return digits.length < 7 ? 'Enter a valid phone number' : null;")
                line("};")
            }
            line()
            doc("Fails when the value does not match [pattern].")
            braced("static FormFieldValidator<String> pattern(String pattern)") {
                line("final regex = RegExp(pattern);")
                line("return (value) {")
                line("  if (value == null || value.isEmpty) return null;")
                line("  return regex.hasMatch(value) ? null : 'Invalid format';")
                line("};")
            }
            line()
            doc("Fails when the value differs from [other] controller text.")
            braced(
                "static FormFieldValidator<String> matchController(" +
                    "TextEditingController other, String message)",
            ) {
                line("return (value) => value == other.text ? null : message;")
            }
        }
        return writer.build()
    }
}
