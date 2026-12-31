package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Form validation rule generation from field props. */
public object SwValidation {
    /** One validation rule derived from a field node. */
    public data class Rule(
        val field: String,
        val kind: String,
        val message: String,
        val swiftCheck: String,
    )

    /** Rules for one field node. */
    public fun rulesFor(node: MtNode): List<Rule> {
        val field = SwNames.stateName(node, "text")
        val label = SwProps.text(node, "label", "Field")
        val out = mutableListOf<Rule>()
        if (SwProps.bool(node, "required")) {
            out +=
                Rule(
                    field,
                    "required",
                    label + " is required",
                    "!" + field + ".trimmingCharacters(in: .whitespaces).isEmpty",
                )
        }
        val minLength = SwProps.int(node, "minLength", 0)
        if (minLength > 0) {
            out +=
                Rule(
                    field,
                    "minLength",
                    label + " needs at least " + minLength + " characters",
                    field + ".count >= " + minLength,
                )
        }
        val maxLength = SwProps.int(node, "maxLength", 0)
        if (maxLength > 0) {
            out +=
                Rule(
                    field,
                    "maxLength",
                    label + " allows at most " + maxLength + " characters",
                    field + ".count <= " + maxLength,
                )
        }
        if (SwProps.text(node, "inputType") == "email") {
            out +=
                Rule(
                    field,
                    "email",
                    label + " must be a valid email address",
                    field + ".contains(\"@\") && " + field + ".contains(\".\")",
                )
        }
        val pattern = SwProps.text(node, "pattern")
        if (pattern.isNotBlank()) {
            out +=
                Rule(
                    field,
                    "pattern",
                    label + " has an invalid format",
                    field + ".range(of: " + SwNames.stringLiteral(pattern) +
                        ", options: .regularExpression) != nil",
                )
        }
        return out
    }

    /** Rules for every field in a tree. */
    public fun rulesForTree(root: MtNode): List<Rule> {
        val out = mutableListOf<Rule>()
        swWalk(root) { node, _ ->
            if (node.kind == "TextField") out += rulesFor(node)
        }
        return out
    }

    /** Validation function source for a form tree. */
    public fun validationSource(
        root: MtNode,
        functionName: String = "validate",
    ): String {
        val rules = rulesForTree(root)
        val lines = mutableListOf<String>()
        lines += "private var " + functionName + "Errors: [String] {"
        lines += "    var errors: [String] = []"
        for (rule in rules) {
            lines += "    if !(" + rule.swiftCheck + ") {"
            lines += "        errors.append(" + SwNames.stringLiteral(rule.message) + ")"
            lines += "    }"
        }
        lines += "    return errors"
        lines += "}"
        lines += ""
        lines += "private var isFormValid: Bool { " + functionName + "Errors.isEmpty }"
        return lines.joinToString("\n") + "\n"
    }

    /** Submit button disabled modifier tied to validation state. */
    public fun submitModifier(root: MtNode): SwModifier? {
        if (rulesForTree(root).isEmpty()) return null
        return SwModifier("disabled", "!isFormValid", SwModifiers.Rank.INTERACTION)
    }
}
