package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.depth

/**
 * Column has at least 1 children.
 */
public object DeepColumnMinChildrenRule : DeepRule {
    override val code: String = "deep.column.min-children"
    override val title: String = "Column has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Column with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column has " + count + " children, needs at least 1",
                        "Add children to this Column",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Column has at most 64 children.
 */
public object DeepColumnMaxChildrenRule : DeepRule {
    override val code: String = "deep.column.max-children"
    override val title: String = "Column has at most 64 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Column with more than 64 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 64) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column has " + count + " children, allows at most 64",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Column id is descriptive.
 */
public object DeepColumnIdNamingRule : DeepRule {
    override val code: String = "deep.naming.column-id"
    override val title: String = "Column id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Column", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Column nesting depth budget 24.
 */
public object DeepColumnDepthRule : DeepRule {
    override val code: String = "deep.column.depth-budget"
    override val title: String = "Column nesting depth budget 24"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            if (ctx.depth > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column sits at depth " + ctx.depth + ", over the 24 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Row has at least 1 children.
 */
public object DeepRowMinChildrenRule : DeepRule {
    override val code: String = "deep.row.min-children"
    override val title: String = "Row has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Row with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row has " + count + " children, needs at least 1",
                        "Add children to this Row",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Row has at most 32 children.
 */
public object DeepRowMaxChildrenRule : DeepRule {
    override val code: String = "deep.row.max-children"
    override val title: String = "Row has at most 32 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Row with more than 32 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row has " + count + " children, allows at most 32",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Row id is descriptive.
 */
public object DeepRowIdNamingRule : DeepRule {
    override val code: String = "deep.naming.row-id"
    override val title: String = "Row id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Row", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Row nesting depth budget 24.
 */
public object DeepRowDepthRule : DeepRule {
    override val code: String = "deep.row.depth-budget"
    override val title: String = "Row nesting depth budget 24"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            if (ctx.depth > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row sits at depth " + ctx.depth + ", over the 24 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Box has at most 16 children.
 */
public object DeepBoxMaxChildrenRule : DeepRule {
    override val code: String = "deep.box.max-children"
    override val title: String = "Box has at most 16 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Box with more than 16 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 16) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Box has " + count + " children, allows at most 16",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Box id is descriptive.
 */
public object DeepBoxIdNamingRule : DeepRule {
    override val code: String = "deep.naming.box-id"
    override val title: String = "Box id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Box", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Box nesting depth budget 24.
 */
public object DeepBoxDepthRule : DeepRule {
    override val code: String = "deep.box.depth-budget"
    override val title: String = "Box nesting depth budget 24"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            if (ctx.depth > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Box sits at depth " + ctx.depth + ", over the 24 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text requires text.
 */
public object DeepTextRequiresTextRule : DeepRule {
    override val code: String = "deep.text.requires-text"
    override val title: String = "Text requires text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Text without text cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = ctx.node.prop("text")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text is missing required property 'text'",
                        "Set text on this Text",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text text must not be blank.
 */
public object DeepTextNonBlankTextRule : DeepRule {
    override val code: String = "deep.text.nonblank-text"
    override val title: String = "Text text must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank text on Text produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "text")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text text is blank",
                            "Provide visible text text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text text has surrounding whitespace",
                            "Trim the text text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Text text must not be placeholder copy.
 */
public object DeepTextPlaceholderTextRule : DeepRule {
    override val code: String = "deep.text.placeholder-text"
    override val title: String = "Text text must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "text") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text text contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text text length budget.
 */
public object DeepTextLongTextRule : DeepRule {
    override val code: String = "deep.text.long-text"
    override val title: String = "Text text length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long text text on Text truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "text") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text text is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten text or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text has at most 0 children.
 */
public object DeepTextMaxChildrenRule : DeepRule {
    override val code: String = "deep.text.max-children"
    override val title: String = "Text has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Text with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text id is descriptive.
 */
public object DeepTextIdNamingRule : DeepRule {
    override val code: String = "deep.naming.text-id"
    override val title: String = "Text id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Text", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Text nesting depth budget 32.
 */
public object DeepTextDepthRule : DeepRule {
    override val code: String = "deep.text.depth-budget"
    override val title: String = "Text nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Button requires label.
 */
public object DeepButtonRequiresLabelRule : DeepRule {
    override val code: String = "deep.button.requires-label"
    override val title: String = "Button requires label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Button without label cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = ctx.node.prop("label")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button is missing required property 'label'",
                        "Set label on this Button",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Button label must not be blank.
 */
public object DeepButtonNonBlankLabelRule : DeepRule {
    override val code: String = "deep.button.nonblank-label"
    override val title: String = "Button label must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank label on Button produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button label is blank",
                            "Provide visible label text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button label has surrounding whitespace",
                            "Trim the label text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Button label must not be placeholder copy.
 */
public object DeepButtonPlaceholderLabelRule : DeepRule {
    override val code: String = "deep.button.placeholder-label"
    override val title: String = "Button label must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button label contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button label length budget.
 */
public object DeepButtonLongLabelRule : DeepRule {
    override val code: String = "deep.button.long-label"
    override val title: String = "Button label length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long label text on Button truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button label is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten label or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button has at most 2 children.
 */
public object DeepButtonMaxChildrenRule : DeepRule {
    override val code: String = "deep.button.max-children"
    override val title: String = "Button has at most 2 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Button with more than 2 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button has " + count + " children, allows at most 2",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Button id is descriptive.
 */
public object DeepButtonIdNamingRule : DeepRule {
    override val code: String = "deep.naming.button-id"
    override val title: String = "Button id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Button", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Button nesting depth budget 32.
 */
public object DeepButtonDepthRule : DeepRule {
    override val code: String = "deep.button.depth-budget"
    override val title: String = "Button nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image requires src.
 */
public object DeepImageRequiresSrcRule : DeepRule {
    override val code: String = "deep.image.requires-src"
    override val title: String = "Image requires src"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Image without src cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = ctx.node.prop("src")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image is missing required property 'src'",
                        "Set src on this Image",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image src must not be blank.
 */
public object DeepImageNonBlankSrcRule : DeepRule {
    override val code: String = "deep.image.nonblank-src"
    override val title: String = "Image src must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank src on Image produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "src")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image src is blank",
                            "Provide visible src text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image src has surrounding whitespace",
                            "Trim the src text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Image src must not be placeholder copy.
 */
public object DeepImagePlaceholderSrcRule : DeepRule {
    override val code: String = "deep.image.placeholder-src"
    override val title: String = "Image src must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "src") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image src contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Image src length budget.
 */
public object DeepImageLongSrcRule : DeepRule {
    override val code: String = "deep.image.long-src"
    override val title: String = "Image src length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long src text on Image truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "src") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image src is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten src or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Image has at most 0 children.
 */
public object DeepImageMaxChildrenRule : DeepRule {
    override val code: String = "deep.image.max-children"
    override val title: String = "Image has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Image with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image id is descriptive.
 */
public object DeepImageIdNamingRule : DeepRule {
    override val code: String = "deep.naming.image-id"
    override val title: String = "Image id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Image", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Image nesting depth budget 32.
 */
public object DeepImageDepthRule : DeepRule {
    override val code: String = "deep.image.depth-budget"
    override val title: String = "Image nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Icon requires icon.
 */
public object DeepIconRequiresIconRule : DeepRule {
    override val code: String = "deep.icon.requires-icon"
    override val title: String = "Icon requires icon"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Icon without icon cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = ctx.node.prop("icon")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon is missing required property 'icon'",
                        "Set icon on this Icon",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Icon icon must not be blank.
 */
public object DeepIconNonBlankIconRule : DeepRule {
    override val code: String = "deep.icon.nonblank-icon"
    override val title: String = "Icon icon must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank icon on Icon produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon icon is blank",
                            "Provide visible icon text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon icon has surrounding whitespace",
                            "Trim the icon text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Icon icon must not be placeholder copy.
 */
public object DeepIconPlaceholderIconRule : DeepRule {
    override val code: String = "deep.icon.placeholder-icon"
    override val title: String = "Icon icon must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon icon contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Icon icon length budget.
 */
public object DeepIconLongIconRule : DeepRule {
    override val code: String = "deep.icon.long-icon"
    override val title: String = "Icon icon length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long icon text on Icon truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon icon is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten icon or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Icon has at most 0 children.
 */
public object DeepIconMaxChildrenRule : DeepRule {
    override val code: String = "deep.icon.max-children"
    override val title: String = "Icon has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Icon with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Icon id is descriptive.
 */
public object DeepIconIdNamingRule : DeepRule {
    override val code: String = "deep.naming.icon-id"
    override val title: String = "Icon id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Icon", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Icon nesting depth budget 32.
 */
public object DeepIconDepthRule : DeepRule {
    override val code: String = "deep.icon.depth-budget"
    override val title: String = "Icon nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TextField requires label.
 */
public object DeepTextFieldRequiresLabelRule : DeepRule {
    override val code: String = "deep.text-field.requires-label"
    override val title: String = "TextField requires label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A TextField without label cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = ctx.node.prop("label")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField is missing required property 'label'",
                        "Set label on this TextField",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TextField label must not be blank.
 */
public object DeepTextFieldNonBlankLabelRule : DeepRule {
    override val code: String = "deep.text-field.nonblank-label"
    override val title: String = "TextField label must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank label on TextField produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField label is blank",
                            "Provide visible label text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField label has surrounding whitespace",
                            "Trim the label text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * TextField label must not be placeholder copy.
 */
public object DeepTextFieldPlaceholderLabelRule : DeepRule {
    override val code: String = "deep.text-field.placeholder-label"
    override val title: String = "TextField label must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField label contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField label length budget.
 */
public object DeepTextFieldLongLabelRule : DeepRule {
    override val code: String = "deep.text-field.long-label"
    override val title: String = "TextField label length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long label text on TextField truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField label is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten label or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField has at most 2 children.
 */
public object DeepTextFieldMaxChildrenRule : DeepRule {
    override val code: String = "deep.text-field.max-children"
    override val title: String = "TextField has at most 2 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A TextField with more than 2 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField has " + count + " children, allows at most 2",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TextField id is descriptive.
 */
public object DeepTextFieldIdNamingRule : DeepRule {
    override val code: String = "deep.naming.text-field-id"
    override val title: String = "TextField id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("TextField", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * TextField nesting depth budget 32.
 */
public object DeepTextFieldDepthRule : DeepRule {
    override val code: String = "deep.text-field.depth-budget"
    override val title: String = "TextField nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Switch requires checked.
 */
public object DeepSwitchRequiresCheckedRule : DeepRule {
    override val code: String = "deep.switch.requires-checked"
    override val title: String = "Switch requires checked"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Switch without checked cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val value = ctx.node.prop("checked")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch is missing required property 'checked'",
                        "Set checked on this Switch",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Switch has at most 0 children.
 */
public object DeepSwitchMaxChildrenRule : DeepRule {
    override val code: String = "deep.switch.max-children"
    override val title: String = "Switch has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Switch with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Switch id is descriptive.
 */
public object DeepSwitchIdNamingRule : DeepRule {
    override val code: String = "deep.naming.switch-id"
    override val title: String = "Switch id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Switch", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Switch nesting depth budget 32.
 */
public object DeepSwitchDepthRule : DeepRule {
    override val code: String = "deep.switch.depth-budget"
    override val title: String = "Switch nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Checkbox requires checked.
 */
public object DeepCheckboxRequiresCheckedRule : DeepRule {
    override val code: String = "deep.checkbox.requires-checked"
    override val title: String = "Checkbox requires checked"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Checkbox without checked cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val value = ctx.node.prop("checked")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox is missing required property 'checked'",
                        "Set checked on this Checkbox",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Checkbox has at most 0 children.
 */
public object DeepCheckboxMaxChildrenRule : DeepRule {
    override val code: String = "deep.checkbox.max-children"
    override val title: String = "Checkbox has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Checkbox with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Checkbox id is descriptive.
 */
public object DeepCheckboxIdNamingRule : DeepRule {
    override val code: String = "deep.naming.checkbox-id"
    override val title: String = "Checkbox id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Checkbox", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Checkbox nesting depth budget 32.
 */
public object DeepCheckboxDepthRule : DeepRule {
    override val code: String = "deep.checkbox.depth-budget"
    override val title: String = "Checkbox nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider requires value.
 */
public object DeepSliderRequiresValueRule : DeepRule {
    override val code: String = "deep.slider.requires-value"
    override val title: String = "Slider requires value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Slider without value cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("value")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider is missing required property 'value'",
                        "Set value on this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider requires min.
 */
public object DeepSliderRequiresMinRule : DeepRule {
    override val code: String = "deep.slider.requires-min"
    override val title: String = "Slider requires min"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Slider without min cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("min")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider is missing required property 'min'",
                        "Set min on this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider requires max.
 */
public object DeepSliderRequiresMaxRule : DeepRule {
    override val code: String = "deep.slider.requires-max"
    override val title: String = "Slider requires max"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Slider without max cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("max")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider is missing required property 'max'",
                        "Set max on this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider has at most 0 children.
 */
public object DeepSliderMaxChildrenRule : DeepRule {
    override val code: String = "deep.slider.max-children"
    override val title: String = "Slider has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Slider with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider id is descriptive.
 */
public object DeepSliderIdNamingRule : DeepRule {
    override val code: String = "deep.naming.slider-id"
    override val title: String = "Slider id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Slider", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Slider nesting depth budget 32.
 */
public object DeepSliderDepthRule : DeepRule {
    override val code: String = "deep.slider.depth-budget"
    override val title: String = "Slider nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Card has at least 1 children.
 */
public object DeepCardMinChildrenRule : DeepRule {
    override val code: String = "deep.card.min-children"
    override val title: String = "Card has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Card with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Card has " + count + " children, needs at least 1",
                        "Add children to this Card",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Card has at most 24 children.
 */
public object DeepCardMaxChildrenRule : DeepRule {
    override val code: String = "deep.card.max-children"
    override val title: String = "Card has at most 24 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Card with more than 24 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Card has " + count + " children, allows at most 24",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Card id is descriptive.
 */
public object DeepCardIdNamingRule : DeepRule {
    override val code: String = "deep.naming.card-id"
    override val title: String = "Card id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Card", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Card nesting depth budget 24.
 */
public object DeepCardDepthRule : DeepRule {
    override val code: String = "deep.card.depth-budget"
    override val title: String = "Card nesting depth budget 24"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            if (ctx.depth > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Card sits at depth " + ctx.depth + ", over the 24 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * List has at least 1 children.
 */
public object DeepListMinChildrenRule : DeepRule {
    override val code: String = "deep.list.min-children"
    override val title: String = "List has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A List with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List has " + count + " children, needs at least 1",
                        "Add children to this List",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * List has at most 500 children.
 */
public object DeepListMaxChildrenRule : DeepRule {
    override val code: String = "deep.list.max-children"
    override val title: String = "List has at most 500 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A List with more than 500 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 500) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List has " + count + " children, allows at most 500",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * List children are ListItem, Divider, Text, Card, ComponentInstance, Conditional, Repeat.
 */
public object DeepListChildKindsRule : DeepRule {
    override val code: String = "deep.list.child-kinds"
    override val title: String =
        "List children are ListItem, Divider, Text, Card, ComponentInstance, " +
            "Conditional, Repeat"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unexpected child kinds inside List render inconsistently."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val allowed = setOf("ListItem", "Divider", "Text", "Card", "ComponentInstance", "Conditional", "Repeat")
            ctx.node.children.filter { it.kind !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "List child '" + child.id.value + "' has unexpected kind " + child.kind,
                    "Wrap it in an allowed child kind",
                )
            }
        }
}

/**
 * List id is descriptive.
 */
public object DeepListIdNamingRule : DeepRule {
    override val code: String = "deep.naming.list-id"
    override val title: String = "List id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("List", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * List nesting depth budget 32.
 */
public object DeepListDepthRule : DeepRule {
    override val code: String = "deep.list.depth-budget"
    override val title: String = "List nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * ListItem has at most 6 children.
 */
public object DeepListItemMaxChildrenRule : DeepRule {
    override val code: String = "deep.list-item.max-children"
    override val title: String = "ListItem has at most 6 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A ListItem with more than 6 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 6) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem has " + count + " children, allows at most 6",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * ListItem id is descriptive.
 */
public object DeepListItemIdNamingRule : DeepRule {
    override val code: String = "deep.naming.list-item-id"
    override val title: String = "ListItem id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("ListItem", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * ListItem nesting depth budget 32.
 */
public object DeepListItemDepthRule : DeepRule {
    override val code: String = "deep.list-item.depth-budget"
    override val title: String = "ListItem nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TopBar title must not be blank.
 */
public object DeepTopBarNonBlankTitleRule : DeepRule {
    override val code: String = "deep.top-bar.nonblank-title"
    override val title: String = "TopBar title must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank title on TopBar produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar title is blank",
                            "Provide visible title text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar title has surrounding whitespace",
                            "Trim the title text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * TopBar title must not be placeholder copy.
 */
public object DeepTopBarPlaceholderTitleRule : DeepRule {
    override val code: String = "deep.top-bar.placeholder-title"
    override val title: String = "TopBar title must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar title contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TopBar title length budget.
 */
public object DeepTopBarLongTitleRule : DeepRule {
    override val code: String = "deep.top-bar.long-title"
    override val title: String = "TopBar title length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long title text on TopBar truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar title is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten title or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TopBar has at most 4 children.
 */
public object DeepTopBarMaxChildrenRule : DeepRule {
    override val code: String = "deep.top-bar.max-children"
    override val title: String = "TopBar has at most 4 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A TopBar with more than 4 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 4) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar has " + count + " children, allows at most 4",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TopBar id is descriptive.
 */
public object DeepTopBarIdNamingRule : DeepRule {
    override val code: String = "deep.naming.top-bar-id"
    override val title: String = "TopBar id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("TopBar", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * TopBar nesting depth budget 32.
 */
public object DeepTopBarDepthRule : DeepRule {
    override val code: String = "deep.top-bar.depth-budget"
    override val title: String = "TopBar nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar has at least 2 children.
 */
public object DeepBottomBarMinChildrenRule : DeepRule {
    override val code: String = "deep.bottom-bar.min-children"
    override val title: String = "BottomBar has at least 2 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A BottomBar with fewer than 2 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar has " + count + " children, needs at least 2",
                        "Add children to this BottomBar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar has at most 5 children.
 */
public object DeepBottomBarMaxChildrenRule : DeepRule {
    override val code: String = "deep.bottom-bar.max-children"
    override val title: String = "BottomBar has at most 5 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A BottomBar with more than 5 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar has " + count + " children, allows at most 5",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar id is descriptive.
 */
public object DeepBottomBarIdNamingRule : DeepRule {
    override val code: String = "deep.naming.bottom-bar-id"
    override val title: String = "BottomBar id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("BottomBar", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * BottomBar nesting depth budget 32.
 */
public object DeepBottomBarDepthRule : DeepRule {
    override val code: String = "deep.bottom-bar.depth-budget"
    override val title: String = "BottomBar nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Tabs has at least 2 children.
 */
public object DeepTabsMinChildrenRule : DeepRule {
    override val code: String = "deep.tabs.min-children"
    override val title: String = "Tabs has at least 2 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Tabs with fewer than 2 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Tabs has " + count + " children, needs at least 2",
                        "Add children to this Tabs",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Tabs has at most 8 children.
 */
public object DeepTabsMaxChildrenRule : DeepRule {
    override val code: String = "deep.tabs.max-children"
    override val title: String = "Tabs has at most 8 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Tabs with more than 8 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 8) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Tabs has " + count + " children, allows at most 8",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Tabs id is descriptive.
 */
public object DeepTabsIdNamingRule : DeepRule {
    override val code: String = "deep.naming.tabs-id"
    override val title: String = "Tabs id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Tabs", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Tabs nesting depth budget 32.
 */
public object DeepTabsDepthRule : DeepRule {
    override val code: String = "deep.tabs.depth-budget"
    override val title: String = "Tabs nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Tabs sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Chip requires label.
 */
public object DeepChipRequiresLabelRule : DeepRule {
    override val code: String = "deep.chip.requires-label"
    override val title: String = "Chip requires label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Chip without label cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = ctx.node.prop("label")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip is missing required property 'label'",
                        "Set label on this Chip",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Chip label must not be blank.
 */
public object DeepChipNonBlankLabelRule : DeepRule {
    override val code: String = "deep.chip.nonblank-label"
    override val title: String = "Chip label must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank label on Chip produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip label is blank",
                            "Provide visible label text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip label has surrounding whitespace",
                            "Trim the label text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Chip label must not be placeholder copy.
 */
public object DeepChipPlaceholderLabelRule : DeepRule {
    override val code: String = "deep.chip.placeholder-label"
    override val title: String = "Chip label must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip label contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip label length budget.
 */
public object DeepChipLongLabelRule : DeepRule {
    override val code: String = "deep.chip.long-label"
    override val title: String = "Chip label length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long label text on Chip truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "label") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip label is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten label or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip has at most 1 children.
 */
public object DeepChipMaxChildrenRule : DeepRule {
    override val code: String = "deep.chip.max-children"
    override val title: String = "Chip has at most 1 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Chip with more than 1 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip has " + count + " children, allows at most 1",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Chip id is descriptive.
 */
public object DeepChipIdNamingRule : DeepRule {
    override val code: String = "deep.naming.chip-id"
    override val title: String = "Chip id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Chip", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Chip nesting depth budget 32.
 */
public object DeepChipDepthRule : DeepRule {
    override val code: String = "deep.chip.depth-budget"
    override val title: String = "Chip nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Fab requires icon.
 */
public object DeepFabRequiresIconRule : DeepRule {
    override val code: String = "deep.fab.requires-icon"
    override val title: String = "Fab requires icon"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Fab without icon cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = ctx.node.prop("icon")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab is missing required property 'icon'",
                        "Set icon on this Fab",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Fab icon must not be blank.
 */
public object DeepFabNonBlankIconRule : DeepRule {
    override val code: String = "deep.fab.nonblank-icon"
    override val title: String = "Fab icon must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank icon on Fab produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab icon is blank",
                            "Provide visible icon text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab icon has surrounding whitespace",
                            "Trim the icon text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Fab icon must not be placeholder copy.
 */
public object DeepFabPlaceholderIconRule : DeepRule {
    override val code: String = "deep.fab.placeholder-icon"
    override val title: String = "Fab icon must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab icon contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Fab icon length budget.
 */
public object DeepFabLongIconRule : DeepRule {
    override val code: String = "deep.fab.long-icon"
    override val title: String = "Fab icon length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long icon text on Fab truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "icon") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab icon is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten icon or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Fab has at most 1 children.
 */
public object DeepFabMaxChildrenRule : DeepRule {
    override val code: String = "deep.fab.max-children"
    override val title: String = "Fab has at most 1 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Fab with more than 1 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab has " + count + " children, allows at most 1",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Fab id is descriptive.
 */
public object DeepFabIdNamingRule : DeepRule {
    override val code: String = "deep.naming.fab-id"
    override val title: String = "Fab id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Fab", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Fab nesting depth budget 32.
 */
public object DeepFabDepthRule : DeepRule {
    override val code: String = "deep.fab.depth-budget"
    override val title: String = "Fab nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Dialog requires title.
 */
public object DeepDialogRequiresTitleRule : DeepRule {
    override val code: String = "deep.dialog.requires-title"
    override val title: String = "Dialog requires title"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Dialog without title cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = ctx.node.prop("title")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog is missing required property 'title'",
                        "Set title on this Dialog",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Dialog title must not be blank.
 */
public object DeepDialogNonBlankTitleRule : DeepRule {
    override val code: String = "deep.dialog.nonblank-title"
    override val title: String = "Dialog title must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Blank title on Dialog produces empty UI and broken accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog title is blank",
                            "Provide visible title text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog title has surrounding whitespace",
                            "Trim the title text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Dialog title must not be placeholder copy.
 */
public object DeepDialogPlaceholderTitleRule : DeepRule {
    override val code: String = "deep.dialog.placeholder-title"
    override val title: String = "Dialog title must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog title contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Dialog title length budget.
 */
public object DeepDialogLongTitleRule : DeepRule {
    override val code: String = "deep.dialog.long-title"
    override val title: String = "Dialog title length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Very long title text on Dialog truncates unpredictably across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "title") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog title is " + value.length + " chars / " + words + " words, over the 120 char budget",
                        "Shorten title or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Dialog has at least 1 children.
 */
public object DeepDialogMinChildrenRule : DeepRule {
    override val code: String = "deep.dialog.min-children"
    override val title: String = "Dialog has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Dialog with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog has " + count + " children, needs at least 1",
                        "Add children to this Dialog",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Dialog has at most 12 children.
 */
public object DeepDialogMaxChildrenRule : DeepRule {
    override val code: String = "deep.dialog.max-children"
    override val title: String = "Dialog has at most 12 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Dialog with more than 12 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 12) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog has " + count + " children, allows at most 12",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Dialog id is descriptive.
 */
public object DeepDialogIdNamingRule : DeepRule {
    override val code: String = "deep.naming.dialog-id"
    override val title: String = "Dialog id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Dialog", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Dialog nesting depth budget 32.
 */
public object DeepDialogDepthRule : DeepRule {
    override val code: String = "deep.dialog.depth-budget"
    override val title: String = "Dialog nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Dialog sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer has at most 0 children.
 */
public object DeepSpacerMaxChildrenRule : DeepRule {
    override val code: String = "deep.spacer.max-children"
    override val title: String = "Spacer has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Spacer with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer id is descriptive.
 */
public object DeepSpacerIdNamingRule : DeepRule {
    override val code: String = "deep.naming.spacer-id"
    override val title: String = "Spacer id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Spacer", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Spacer nesting depth budget 32.
 */
public object DeepSpacerDepthRule : DeepRule {
    override val code: String = "deep.spacer.depth-budget"
    override val title: String = "Spacer nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Divider has at most 0 children.
 */
public object DeepDividerMaxChildrenRule : DeepRule {
    override val code: String = "deep.divider.max-children"
    override val title: String = "Divider has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Divider with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Divider id is descriptive.
 */
public object DeepDividerIdNamingRule : DeepRule {
    override val code: String = "deep.naming.divider-id"
    override val title: String = "Divider id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Divider", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Divider nesting depth budget 32.
 */
public object DeepDividerDepthRule : DeepRule {
    override val code: String = "deep.divider.depth-budget"
    override val title: String = "Divider nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Progress has at most 0 children.
 */
public object DeepProgressMaxChildrenRule : DeepRule {
    override val code: String = "deep.progress.max-children"
    override val title: String = "Progress has at most 0 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Progress with more than 0 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress has " + count + " children, allows at most 0",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Progress id is descriptive.
 */
public object DeepProgressIdNamingRule : DeepRule {
    override val code: String = "deep.naming.progress-id"
    override val title: String = "Progress id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Progress", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Progress nesting depth budget 32.
 */
public object DeepProgressDepthRule : DeepRule {
    override val code: String = "deep.progress.depth-budget"
    override val title: String = "Progress nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Avatar has at most 1 children.
 */
public object DeepAvatarMaxChildrenRule : DeepRule {
    override val code: String = "deep.avatar.max-children"
    override val title: String = "Avatar has at most 1 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Avatar with more than 1 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Avatar has " + count + " children, allows at most 1",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Avatar id is descriptive.
 */
public object DeepAvatarIdNamingRule : DeepRule {
    override val code: String = "deep.naming.avatar-id"
    override val title: String = "Avatar id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Avatar", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Avatar nesting depth budget 32.
 */
public object DeepAvatarDepthRule : DeepRule {
    override val code: String = "deep.avatar.depth-budget"
    override val title: String = "Avatar nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Avatar sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Badge has at most 2 children.
 */
public object DeepBadgeMaxChildrenRule : DeepRule {
    override val code: String = "deep.badge.max-children"
    override val title: String = "Badge has at most 2 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Badge with more than 2 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Badge").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Badge has " + count + " children, allows at most 2",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Badge id is descriptive.
 */
public object DeepBadgeIdNamingRule : DeepRule {
    override val code: String = "deep.naming.badge-id"
    override val title: String = "Badge id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Badge").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Badge", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Badge nesting depth budget 32.
 */
public object DeepBadgeDepthRule : DeepRule {
    override val code: String = "deep.badge.depth-budget"
    override val title: String = "Badge nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Badge").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Badge sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold has at least 1 children.
 */
public object DeepScaffoldMinChildrenRule : DeepRule {
    override val code: String = "deep.scaffold.min-children"
    override val title: String = "Scaffold has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Scaffold with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scaffold has " + count + " children, needs at least 1",
                        "Add children to this Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold has at most 6 children.
 */
public object DeepScaffoldMaxChildrenRule : DeepRule {
    override val code: String = "deep.scaffold.max-children"
    override val title: String = "Scaffold has at most 6 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Scaffold with more than 6 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 6) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scaffold has " + count + " children, allows at most 6",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold id is descriptive.
 */
public object DeepScaffoldIdNamingRule : DeepRule {
    override val code: String = "deep.naming.scaffold-id"
    override val title: String = "Scaffold id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Scaffold", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scaffold id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scaffold id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scaffold id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Scaffold nesting depth budget 32.
 */
public object DeepScaffoldDepthRule : DeepRule {
    override val code: String = "deep.scaffold.depth-budget"
    override val title: String = "Scaffold nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scaffold sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scroll has at least 1 children.
 */
public object DeepScrollMinChildrenRule : DeepRule {
    override val code: String = "deep.scroll.min-children"
    override val title: String = "Scroll has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Scroll with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll has " + count + " children, needs at least 1",
                        "Add children to this Scroll",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scroll has at most 4 children.
 */
public object DeepScrollMaxChildrenRule : DeepRule {
    override val code: String = "deep.scroll.max-children"
    override val title: String = "Scroll has at most 4 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Scroll with more than 4 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 4) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll has " + count + " children, allows at most 4",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scroll id is descriptive.
 */
public object DeepScrollIdNamingRule : DeepRule {
    override val code: String = "deep.naming.scroll-id"
    override val title: String = "Scroll id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Scroll", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Scroll nesting depth budget 24.
 */
public object DeepScrollDepthRule : DeepRule {
    override val code: String = "deep.scroll.depth-budget"
    override val title: String = "Scroll nesting depth budget 24"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            if (ctx.depth > 24) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll sits at depth " + ctx.depth + ", over the 24 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid requires columns.
 */
public object DeepGridRequiresColumnsRule : DeepRule {
    override val code: String = "deep.grid.requires-columns"
    override val title: String = "Grid requires columns"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Grid without columns cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val value = ctx.node.prop("columns")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid is missing required property 'columns'",
                        "Set columns on this Grid",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid has at least 1 children.
 */
public object DeepGridMinChildrenRule : DeepRule {
    override val code: String = "deep.grid.min-children"
    override val title: String = "Grid has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Grid with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid has " + count + " children, needs at least 1",
                        "Add children to this Grid",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid has at most 500 children.
 */
public object DeepGridMaxChildrenRule : DeepRule {
    override val code: String = "deep.grid.max-children"
    override val title: String = "Grid has at most 500 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Grid with more than 500 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 500) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid has " + count + " children, allows at most 500",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid id is descriptive.
 */
public object DeepGridIdNamingRule : DeepRule {
    override val code: String = "deep.naming.grid-id"
    override val title: String = "Grid id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Grid", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Grid nesting depth budget 32.
 */
public object DeepGridDepthRule : DeepRule {
    override val code: String = "deep.grid.depth-budget"
    override val title: String = "Grid nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * ComponentInstance requires component.
 */
public object DeepComponentInstanceRequiresComponentRule : DeepRule {
    override val code: String = "deep.component-instance.requires-component"
    override val title: String = "ComponentInstance requires component"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A ComponentInstance without component cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val value = ctx.node.prop("component")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance is missing required property " +
                            "'component'",
                        "Set component on this ComponentInstance",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * ComponentInstance component must not be blank.
 */
public object DeepComponentInstanceNonBlankComponentRule : DeepRule {
    override val code: String = "deep.component-instance.nonblank-component"
    override val title: String = "ComponentInstance component must not be blank"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String =
        "Blank component on ComponentInstance produces empty UI and broken " +
            "accessibility labels."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "component")
            when {
                value == null -> {
                    emptyList()
                }

                value.isBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ComponentInstance component is blank",
                            "Provide visible component text",
                        ),
                    )
                }

                value.trim() != value -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ComponentInstance component has surrounding whitespace",
                            "Trim the component text",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * ComponentInstance component must not be placeholder copy.
 */
public object DeepComponentInstancePlaceholderComponentRule : DeepRule {
    override val code: String = "deep.component-instance.placeholder-component"
    override val title: String = "ComponentInstance component must not be placeholder copy"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String = "Placeholder copy shipped to users signals an unfinished screen."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "component") ?: return@flatMap emptyList()
            if (DeepCheck.isPlaceholderText(value)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance component contains placeholder copy '" + value + "'",
                        "Replace with final copy",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ComponentInstance component length budget.
 */
public object DeepComponentInstanceLongComponentRule : DeepRule {
    override val code: String = "deep.component-instance.long-component"
    override val title: String = "ComponentInstance component length budget"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CONTENT
    override val rationale: String =
        "Very long component text on ComponentInstance truncates unpredictably " +
            "across targets."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "component") ?: return@flatMap emptyList()
            val words = value.split(Regex("\\s+")).count { it.isNotEmpty() }
            if (value.length > 120 || words > 20) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance component is " + value.length + " chars / " + words +
                            " words, over the 120 char budget",
                        "Shorten component or move detail into body text",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ComponentInstance has at most 8 children.
 */
public object DeepComponentInstanceMaxChildrenRule : DeepRule {
    override val code: String = "deep.component-instance.max-children"
    override val title: String = "ComponentInstance has at most 8 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A ComponentInstance with more than 8 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 8) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance has " + count + " children, allows at most 8",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * ComponentInstance id is descriptive.
 */
public object DeepComponentInstanceIdNamingRule : DeepRule {
    override val code: String = "deep.naming.component-instance-id"
    override val title: String = "ComponentInstance id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("ComponentInstance", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ComponentInstance id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ComponentInstance id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ComponentInstance id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * ComponentInstance nesting depth budget 32.
 */
public object DeepComponentInstanceDepthRule : DeepRule {
    override val code: String = "deep.component-instance.depth-budget"
    override val title: String = "ComponentInstance nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Conditional requires condition.
 */
public object DeepConditionalRequiresConditionRule : DeepRule {
    override val code: String = "deep.conditional.requires-condition"
    override val title: String = "Conditional requires condition"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Conditional without condition cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            val value = ctx.node.prop("condition")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Conditional is missing required property 'condition'",
                        "Set condition on this Conditional",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Conditional has at least 1 children.
 */
public object DeepConditionalMinChildrenRule : DeepRule {
    override val code: String = "deep.conditional.min-children"
    override val title: String = "Conditional has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Conditional with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Conditional has " + count + " children, needs at least 1",
                        "Add children to this Conditional",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Conditional has at most 4 children.
 */
public object DeepConditionalMaxChildrenRule : DeepRule {
    override val code: String = "deep.conditional.max-children"
    override val title: String = "Conditional has at most 4 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Conditional with more than 4 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 4) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Conditional has " + count + " children, allows at most 4",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Conditional id is descriptive.
 */
public object DeepConditionalIdNamingRule : DeepRule {
    override val code: String = "deep.naming.conditional-id"
    override val title: String = "Conditional id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Conditional", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Conditional id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Conditional id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Conditional id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Conditional nesting depth budget 32.
 */
public object DeepConditionalDepthRule : DeepRule {
    override val code: String = "deep.conditional.depth-budget"
    override val title: String = "Conditional nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Conditional sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Repeat requires items.
 */
public object DeepRepeatRequiresItemsRule : DeepRule {
    override val code: String = "deep.repeat.requires-items"
    override val title: String = "Repeat requires items"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Repeat without items cannot render meaningfully on any target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            val value = ctx.node.prop("items")
            if (value == null || value == MtValue.Null) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Repeat is missing required property 'items'",
                        "Set items on this Repeat",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Repeat has at least 1 children.
 */
public object DeepRepeatMinChildrenRule : DeepRule {
    override val code: String = "deep.repeat.min-children"
    override val title: String = "Repeat has at least 1 children"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Repeat with fewer than 1 children is structurally incomplete."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count < 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Repeat has " + count + " children, needs at least 1",
                        "Add children to this Repeat",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Repeat has at most 2 children.
 */
public object DeepRepeatMaxChildrenRule : DeepRule {
    override val code: String = "deep.repeat.max-children"
    override val title: String = "Repeat has at most 2 children"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A Repeat with more than 2 children exceeds its layout contract."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            val count = ctx.node.children.size
            if (count > 2) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Repeat has " + count + " children, allows at most 2",
                        "Move excess children into a container",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Repeat id is descriptive.
 */
public object DeepRepeatIdNamingRule : DeepRule {
    override val code: String = "deep.naming.repeat-id"
    override val title: String = "Repeat id is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Descriptive ids make diffs, diagnostics and generated code readable."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            val id = ctx.node.id.value
            when {
                id.equals("Repeat", ignoreCase = true) -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Repeat id is just its kind name",
                            "Rename the id to its role",
                        ),
                    )
                }

                id.any { it == ' ' } -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Repeat id '" + id + "' contains spaces",
                            "Use kebab-case ids",
                        ),
                    )
                }

                id.length > 64 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Repeat id is " + id.length + " chars, over 64",
                            "Shorten the id",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
}

/**
 * Repeat nesting depth budget 32.
 */
public object DeepRepeatDepthRule : DeepRule {
    override val code: String = "deep.repeat.depth-budget"
    override val title: String = "Repeat nesting depth budget 32"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.LAYOUT
    override val rationale: String = "Deep nesting hurts layout performance and readability on every target."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            if (ctx.depth > 32) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Repeat sits at depth " + ctx.depth + ", over the 32 budget",
                        "Flatten intermediate containers",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text must not carry onClick.
 */
public object DeepTextForbidsOnClickRule : DeepRule {
    override val code: String = "deep.text.forbids-on-click"
    override val title: String = "Text must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Text and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text carries meaningless property 'onClick'",
                        "Remove onClick from this Text",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text must not carry checked.
 */
public object DeepTextForbidsCheckedRule : DeepRule {
    override val code: String = "deep.text.forbids-checked"
    override val title: String = "Text must not carry checked"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "checked has no meaning on Text and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            if (ctx.node.hasProp("checked")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text carries meaningless property 'checked'",
                        "Remove checked from this Text",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text must not carry src.
 */
public object DeepTextForbidsSrcRule : DeepRule {
    override val code: String = "deep.text.forbids-src"
    override val title: String = "Text must not carry src"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "src has no meaning on Text and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            if (ctx.node.hasProp("src")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text carries meaningless property 'src'",
                        "Remove src from this Text",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Text must not carry icon.
 */
public object DeepTextForbidsIconRule : DeepRule {
    override val code: String = "deep.text.forbids-icon"
    override val title: String = "Text must not carry icon"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "icon has no meaning on Text and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            if (ctx.node.hasProp("icon")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text carries meaningless property 'icon'",
                        "Remove icon from this Text",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer must not carry text.
 */
public object DeepSpacerForbidsTextRule : DeepRule {
    override val code: String = "deep.spacer.forbids-text"
    override val title: String = "Spacer must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Spacer and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer carries meaningless property 'text'",
                        "Remove text from this Spacer",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer must not carry label.
 */
public object DeepSpacerForbidsLabelRule : DeepRule {
    override val code: String = "deep.spacer.forbids-label"
    override val title: String = "Spacer must not carry label"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "label has no meaning on Spacer and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            if (ctx.node.hasProp("label")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer carries meaningless property 'label'",
                        "Remove label from this Spacer",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer must not carry onClick.
 */
public object DeepSpacerForbidsOnClickRule : DeepRule {
    override val code: String = "deep.spacer.forbids-on-click"
    override val title: String = "Spacer must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Spacer and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer carries meaningless property 'onClick'",
                        "Remove onClick from this Spacer",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Spacer must not carry background.
 */
public object DeepSpacerForbidsBackgroundRule : DeepRule {
    override val code: String = "deep.spacer.forbids-background"
    override val title: String = "Spacer must not carry background"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "background has no meaning on Spacer and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            if (ctx.node.hasProp("background")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Spacer carries meaningless property 'background'",
                        "Remove background from this Spacer",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Divider must not carry text.
 */
public object DeepDividerForbidsTextRule : DeepRule {
    override val code: String = "deep.divider.forbids-text"
    override val title: String = "Divider must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Divider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider carries meaningless property 'text'",
                        "Remove text from this Divider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Divider must not carry label.
 */
public object DeepDividerForbidsLabelRule : DeepRule {
    override val code: String = "deep.divider.forbids-label"
    override val title: String = "Divider must not carry label"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "label has no meaning on Divider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            if (ctx.node.hasProp("label")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider carries meaningless property 'label'",
                        "Remove label from this Divider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Divider must not carry onClick.
 */
public object DeepDividerForbidsOnClickRule : DeepRule {
    override val code: String = "deep.divider.forbids-on-click"
    override val title: String = "Divider must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Divider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider carries meaningless property 'onClick'",
                        "Remove onClick from this Divider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image must not carry text.
 */
public object DeepImageForbidsTextRule : DeepRule {
    override val code: String = "deep.image.forbids-text"
    override val title: String = "Image must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Image and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image carries meaningless property 'text'",
                        "Remove text from this Image",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image must not carry checked.
 */
public object DeepImageForbidsCheckedRule : DeepRule {
    override val code: String = "deep.image.forbids-checked"
    override val title: String = "Image must not carry checked"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "checked has no meaning on Image and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            if (ctx.node.hasProp("checked")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image carries meaningless property 'checked'",
                        "Remove checked from this Image",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Image must not carry onClick.
 */
public object DeepImageForbidsOnClickRule : DeepRule {
    override val code: String = "deep.image.forbids-on-click"
    override val title: String = "Image must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Image and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image carries meaningless property 'onClick'",
                        "Remove onClick from this Image",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Icon must not carry text.
 */
public object DeepIconForbidsTextRule : DeepRule {
    override val code: String = "deep.icon.forbids-text"
    override val title: String = "Icon must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Icon and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon carries meaningless property 'text'",
                        "Remove text from this Icon",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Icon must not carry placeholder.
 */
public object DeepIconForbidsPlaceholderRule : DeepRule {
    override val code: String = "deep.icon.forbids-placeholder"
    override val title: String = "Icon must not carry placeholder"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "placeholder has no meaning on Icon and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            if (ctx.node.hasProp("placeholder")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon carries meaningless property 'placeholder'",
                        "Remove placeholder from this Icon",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Switch must not carry text.
 */
public object DeepSwitchForbidsTextRule : DeepRule {
    override val code: String = "deep.switch.forbids-text"
    override val title: String = "Switch must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Switch and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch carries meaningless property 'text'",
                        "Remove text from this Switch",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Switch must not carry src.
 */
public object DeepSwitchForbidsSrcRule : DeepRule {
    override val code: String = "deep.switch.forbids-src"
    override val title: String = "Switch must not carry src"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "src has no meaning on Switch and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            if (ctx.node.hasProp("src")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch carries meaningless property 'src'",
                        "Remove src from this Switch",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Checkbox must not carry text.
 */
public object DeepCheckboxForbidsTextRule : DeepRule {
    override val code: String = "deep.checkbox.forbids-text"
    override val title: String = "Checkbox must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Checkbox and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox carries meaningless property 'text'",
                        "Remove text from this Checkbox",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Checkbox must not carry src.
 */
public object DeepCheckboxForbidsSrcRule : DeepRule {
    override val code: String = "deep.checkbox.forbids-src"
    override val title: String = "Checkbox must not carry src"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "src has no meaning on Checkbox and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            if (ctx.node.hasProp("src")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox carries meaningless property 'src'",
                        "Remove src from this Checkbox",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider must not carry text.
 */
public object DeepSliderForbidsTextRule : DeepRule {
    override val code: String = "deep.slider.forbids-text"
    override val title: String = "Slider must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Slider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider carries meaningless property 'text'",
                        "Remove text from this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider must not carry src.
 */
public object DeepSliderForbidsSrcRule : DeepRule {
    override val code: String = "deep.slider.forbids-src"
    override val title: String = "Slider must not carry src"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "src has no meaning on Slider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            if (ctx.node.hasProp("src")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider carries meaningless property 'src'",
                        "Remove src from this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Slider must not carry icon.
 */
public object DeepSliderForbidsIconRule : DeepRule {
    override val code: String = "deep.slider.forbids-icon"
    override val title: String = "Slider must not carry icon"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "icon has no meaning on Slider and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            if (ctx.node.hasProp("icon")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider carries meaningless property 'icon'",
                        "Remove icon from this Slider",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Progress must not carry onClick.
 */
public object DeepProgressForbidsOnClickRule : DeepRule {
    override val code: String = "deep.progress.forbids-on-click"
    override val title: String = "Progress must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Progress and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress carries meaningless property 'onClick'",
                        "Remove onClick from this Progress",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Progress must not carry text.
 */
public object DeepProgressForbidsTextRule : DeepRule {
    override val code: String = "deep.progress.forbids-text"
    override val title: String = "Progress must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Progress and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress carries meaningless property 'text'",
                        "Remove text from this Progress",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Avatar must not carry text.
 */
public object DeepAvatarForbidsTextRule : DeepRule {
    override val code: String = "deep.avatar.forbids-text"
    override val title: String = "Avatar must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Avatar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Avatar carries meaningless property 'text'",
                        "Remove text from this Avatar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Avatar must not carry onClick.
 */
public object DeepAvatarForbidsOnClickRule : DeepRule {
    override val code: String = "deep.avatar.forbids-on-click"
    override val title: String = "Avatar must not carry onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "onClick has no meaning on Avatar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            if (ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Avatar carries meaningless property 'onClick'",
                        "Remove onClick from this Avatar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TopBar must not carry checked.
 */
public object DeepTopBarForbidsCheckedRule : DeepRule {
    override val code: String = "deep.top-bar.forbids-checked"
    override val title: String = "TopBar must not carry checked"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "checked has no meaning on TopBar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            if (ctx.node.hasProp("checked")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar carries meaningless property 'checked'",
                        "Remove checked from this TopBar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TopBar must not carry src.
 */
public object DeepTopBarForbidsSrcRule : DeepRule {
    override val code: String = "deep.top-bar.forbids-src"
    override val title: String = "TopBar must not carry src"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "src has no meaning on TopBar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            if (ctx.node.hasProp("src")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar carries meaningless property 'src'",
                        "Remove src from this TopBar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar must not carry text.
 */
public object DeepBottomBarForbidsTextRule : DeepRule {
    override val code: String = "deep.bottom-bar.forbids-text"
    override val title: String = "BottomBar must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on BottomBar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar carries meaningless property 'text'",
                        "Remove text from this BottomBar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar must not carry checked.
 */
public object DeepBottomBarForbidsCheckedRule : DeepRule {
    override val code: String = "deep.bottom-bar.forbids-checked"
    override val title: String = "BottomBar must not carry checked"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "checked has no meaning on BottomBar and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            if (ctx.node.hasProp("checked")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar carries meaningless property 'checked'",
                        "Remove checked from this BottomBar",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid must not carry text.
 */
public object DeepGridForbidsTextRule : DeepRule {
    override val code: String = "deep.grid.forbids-text"
    override val title: String = "Grid must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Grid and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid carries meaningless property 'text'",
                        "Remove text from this Grid",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Grid must not carry label.
 */
public object DeepGridForbidsLabelRule : DeepRule {
    override val code: String = "deep.grid.forbids-label"
    override val title: String = "Grid must not carry label"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "label has no meaning on Grid and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            if (ctx.node.hasProp("label")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid carries meaningless property 'label'",
                        "Remove label from this Grid",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * List must not carry text.
 */
public object DeepListForbidsTextRule : DeepRule {
    override val code: String = "deep.list.forbids-text"
    override val title: String = "List must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on List and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List carries meaningless property 'text'",
                        "Remove text from this List",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * List must not carry label.
 */
public object DeepListForbidsLabelRule : DeepRule {
    override val code: String = "deep.list.forbids-label"
    override val title: String = "List must not carry label"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "label has no meaning on List and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "List").flatMap { ctx ->
            if (ctx.node.hasProp("label")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List carries meaningless property 'label'",
                        "Remove label from this List",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scroll must not carry text.
 */
public object DeepScrollForbidsTextRule : DeepRule {
    override val code: String = "deep.scroll.forbids-text"
    override val title: String = "Scroll must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Scroll and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll carries meaningless property 'text'",
                        "Remove text from this Scroll",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scroll must not carry label.
 */
public object DeepScrollForbidsLabelRule : DeepRule {
    override val code: String = "deep.scroll.forbids-label"
    override val title: String = "Scroll must not carry label"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "label has no meaning on Scroll and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            if (ctx.node.hasProp("label")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll carries meaningless property 'label'",
                        "Remove label from this Scroll",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold must not carry text.
 */
public object DeepScaffoldForbidsTextRule : DeepRule {
    override val code: String = "deep.scaffold.forbids-text"
    override val title: String = "Scaffold must not carry text"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "text has no meaning on Scaffold and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            if (ctx.node.hasProp("text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scaffold carries meaningless property 'text'",
                        "Remove text from this Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold must not carry checked.
 */
public object DeepScaffoldForbidsCheckedRule : DeepRule {
    override val code: String = "deep.scaffold.forbids-checked"
    override val title: String = "Scaffold must not carry checked"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "checked has no meaning on Scaffold and is silently dropped by backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            if (ctx.node.hasProp("checked")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scaffold carries meaningless property 'checked'",
                        "Remove checked from this Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Scaffold child slots are known.
 */
public object DeepScaffoldSlotRule : DeepRule {
    override val code: String = "deep.scaffold.slots"
    override val title: String = "Scaffold child slots are known"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown slots on Scaffold children are dropped by slot-based backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            val allowed = setOf("topBar", "content", "bottomBar", "fab", "drawer")
            ctx.node.children.filter { it.slot != null && it.slot !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "Scaffold child '" + child.id.value + "' uses unknown slot '" + child.slot + "'",
                    "Use one of " + allowed.joinToString(", "),
                )
            }
        }
}

/**
 * Card child slots are known.
 */
public object DeepCardSlotRule : DeepRule {
    override val code: String = "deep.card.slots"
    override val title: String = "Card child slots are known"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown slots on Card children are dropped by slot-based backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val allowed = setOf("header", "content", "actions", "media")
            ctx.node.children.filter { it.slot != null && it.slot !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "Card child '" + child.id.value + "' uses unknown slot '" + child.slot + "'",
                    "Use one of " + allowed.joinToString(", "),
                )
            }
        }
}

/**
 * Dialog child slots are known.
 */
public object DeepDialogSlotRule : DeepRule {
    override val code: String = "deep.dialog.slots"
    override val title: String = "Dialog child slots are known"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown slots on Dialog children are dropped by slot-based backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val allowed = setOf("title", "content", "actions")
            ctx.node.children.filter { it.slot != null && it.slot !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "Dialog child '" + child.id.value + "' uses unknown slot '" + child.slot + "'",
                    "Use one of " + allowed.joinToString(", "),
                )
            }
        }
}

/**
 * ListItem child slots are known.
 */
public object DeepListItemSlotRule : DeepRule {
    override val code: String = "deep.list-item.slots"
    override val title: String = "ListItem child slots are known"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown slots on ListItem children are dropped by slot-based backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val allowed = setOf("leading", "content", "trailing")
            ctx.node.children.filter { it.slot != null && it.slot !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "ListItem child '" + child.id.value + "' uses unknown slot '" + child.slot + "'",
                    "Use one of " + allowed.joinToString(", "),
                )
            }
        }
}

/**
 * TopBar child slots are known.
 */
public object DeepTopBarSlotRule : DeepRule {
    override val code: String = "deep.top-bar.slots"
    override val title: String = "TopBar child slots are known"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown slots on TopBar children are dropped by slot-based backends."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val allowed = setOf("navigation", "title", "actions")
            ctx.node.children.filter { it.slot != null && it.slot !in allowed }.map { child ->
                DeepCheck.finding(
                    this,
                    ctx,
                    "TopBar child '" + child.id.value + "' uses unknown slot '" + child.slot + "'",
                    "Use one of " + allowed.joinToString(", "),
                )
            }
        }
}

/**
 * Document has at least one screen.
 */
public object DeepDocumentHasScreenRule : DeepRule {
    override val code: String = "deep.document.has-screen"
    override val title: String = "Document has at least one screen"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "A document without screens generates nothing."

    override fun check(document: MtDocument): List<DeepFinding> =
        if (document.screens.isEmpty()) {
            listOf(
                DeepCheck.documentFinding(
                    this,
                    "Document has no screens",
                    "Add at least one screen",
                ),
            )
        } else {
            emptyList()
        }
}

/**
 * Document name is descriptive.
 */
public object DeepDocumentNameRule : DeepRule {
    override val code: String = "deep.document.name"
    override val title: String = "Document name is descriptive"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Document names surface in generated project metadata."

    override fun check(document: MtDocument): List<DeepFinding> =
        when {
            document.name.isBlank() -> {
                listOf(
                    DeepCheck.documentFinding(
                        this,
                        "Document name is blank",
                        "Name the document",
                    ),
                )
            }

            document.name.length < 3 -> {
                listOf(
                    DeepCheck.documentFinding(
                        this,
                        "Document name '" + document.name + "' is very short",
                        "Use a descriptive name",
                    ),
                )
            }

            else -> {
                emptyList()
            }
        }
}

/**
 * Screen routes start with a slash.
 */
public object DeepScreenRouteRule : DeepRule {
    override val code: String = "deep.screen.route-format"
    override val title: String = "Screen routes start with a slash"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Route conventions keep deep links predictable across targets."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.screens.filter { it.route.isNotEmpty() && !it.route.startsWith("/") }.map { screen ->
            DeepCheck.documentFinding(
                this,
                "Screen '" + screen.name + "' route '" + screen.route + "' does not start with /",
                "Prefix the route with /",
            )
        }
}

/**
 * Screen names are unique.
 */
public object DeepScreenNameUniqueRule : DeepRule {
    override val code: String = "deep.screen.name-unique"
    override val title: String = "Screen names are unique"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Duplicate screen names confuse generated navigation code."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.screens.groupBy { it.name.lowercase() }.filter { it.value.size > 1 }.map { (name, screens) ->
            DeepCheck.documentFinding(
                this,
                "Screen name '" + name + "' is used " + screens.size + " times",
                "Rename duplicate screens",
            )
        }
}

/**
 * Component names are PascalCase.
 */
public object DeepComponentNameRule : DeepRule {
    override val code: String = "deep.component.name-case"
    override val title: String = "Component names are PascalCase"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Component names become type names in generated code."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.components
            .filter { component ->
                component.name.isEmpty() ||
                    !component.name.first().isUpperCase() ||
                    component.name.any {
                        it == ' ' ||
                            it == '-'
                    }
            }.map { component ->
                DeepCheck.documentFinding(
                    this,
                    "Component name '" + component.name + "' is not PascalCase",
                    "Rename to PascalCase",
                )
            }
}

/**
 * Component params are camelCase.
 */
public object DeepComponentParamRule : DeepRule {
    override val code: String = "deep.component.param-naming"
    override val title: String = "Component params are camelCase"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Param names become constructor parameters in generated code."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.components.flatMap { component ->
            component.params
                .filter { param ->
                    param.name.isEmpty() ||
                        !param.name.first().isLowerCase() ||
                        param.name.any { it == ' ' || it == '-' }
                }.map { param ->
                    DeepCheck.documentFinding(
                        this,
                        "Param '" + param.name + "' of " + component.name + " is not camelCase",
                        "Rename the param to camelCase",
                    )
                }
        }
}

/**
 * Resource names look like file names.
 */
public object DeepResourceNameRule : DeepRule {
    override val code: String = "deep.resource.name"
    override val title: String = "Resource names look like file names"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Resource names map to asset files on most targets."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.resources.filter { it.name.isBlank() || it.name.any { ch -> ch == ' ' } }.map { resource ->
            DeepCheck.documentFinding(
                this,
                "Resource name '" + resource.name + "' is blank or contains spaces",
                "Use a file-like resource name",
            )
        }
}

/**
 * Theme tokens use dotted lowercase names.
 */
public object DeepThemeTokenNamingRule : DeepRule {
    override val code: String = "deep.theme.token-naming"
    override val title: String = "Theme tokens use dotted lowercase names"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.NAMING
    override val rationale: String = "Token naming conventions keep theme lookups predictable."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.theme.tokens.keys
            .filter { name ->
                name != name.lowercase() || name.startsWith(".") || name.endsWith(".") || name.contains("..")
            }.map { name ->
                DeepCheck.documentFinding(
                    this,
                    "Theme token '" + name + "' is not dotted lowercase",
                    "Rename the token",
                )
            }
}

/**
 * Node ids are unique in the document.
 */
public object DeepDuplicateNodeIdRule : DeepRule {
    override val code: String = "deep.document.duplicate-ids"
    override val title: String = "Node ids are unique in the document"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Duplicate ids break diffing, undo and generated keys."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepTree.duplicateIds(document).map { (id, count) ->
            DeepCheck.documentFinding(
                this,
                "Node id '" + id.value + "' occurs " + count + " times",
                "Make node ids unique",
            )
        }
}

/**
 * Node kinds are canonical.
 */
public object DeepUnknownKindRule : DeepRule {
    override val code: String = "deep.document.unknown-kind"
    override val title: String = "Node kinds are canonical"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "Unknown kinds need a custom backend mapping or they are dropped."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).filter { !MtNodeKinds.isKnown(it.node.kind) }.map { ctx ->
            DeepCheck.finding(
                this,
                ctx,
                "Unknown node kind '" + ctx.node.kind + "'",
                "Use a canonical kind or register a mapping",
            )
        }
}

/**
 * Screens are not empty containers.
 */
public object DeepEmptyScreenRule : DeepRule {
    override val code: String = "deep.screen.empty"
    override val title: String = "Screens are not empty containers"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.STRUCTURAL
    override val rationale: String = "An empty screen root usually means unfinished work."

    override fun check(document: MtDocument): List<DeepFinding> =
        document.screens
            .filter {
                it.root.children.isEmpty() &&
                    it.root.kind in
                    setOf(
                        "Column",
                        "Row",
                        "Box",
                        "Scaffold",
                    )
            }.map { screen ->
                DeepCheck.documentFinding(
                    this,
                    "Screen '" + screen.name + "' root " + screen.root.kind + " has no children",
                    "Add content to the screen",
                )
            }
}

/**
 * Catalog of 208 structural validation rules.
 */
public object DeepStructuralRules {
    /**
     * Every rule in this catalog, in declaration order.
     */
    public val all: List<DeepRule> =
        listOf(
            DeepColumnMinChildrenRule,
            DeepColumnMaxChildrenRule,
            DeepColumnIdNamingRule,
            DeepColumnDepthRule,
            DeepRowMinChildrenRule,
            DeepRowMaxChildrenRule,
            DeepRowIdNamingRule,
            DeepRowDepthRule,
            DeepBoxMaxChildrenRule,
            DeepBoxIdNamingRule,
            DeepBoxDepthRule,
            DeepTextRequiresTextRule,
            DeepTextNonBlankTextRule,
            DeepTextPlaceholderTextRule,
            DeepTextLongTextRule,
            DeepTextMaxChildrenRule,
            DeepTextIdNamingRule,
            DeepTextDepthRule,
            DeepButtonRequiresLabelRule,
            DeepButtonNonBlankLabelRule,
            DeepButtonPlaceholderLabelRule,
            DeepButtonLongLabelRule,
            DeepButtonMaxChildrenRule,
            DeepButtonIdNamingRule,
            DeepButtonDepthRule,
            DeepImageRequiresSrcRule,
            DeepImageNonBlankSrcRule,
            DeepImagePlaceholderSrcRule,
            DeepImageLongSrcRule,
            DeepImageMaxChildrenRule,
            DeepImageIdNamingRule,
            DeepImageDepthRule,
            DeepIconRequiresIconRule,
            DeepIconNonBlankIconRule,
            DeepIconPlaceholderIconRule,
            DeepIconLongIconRule,
            DeepIconMaxChildrenRule,
            DeepIconIdNamingRule,
            DeepIconDepthRule,
            DeepTextFieldRequiresLabelRule,
            DeepTextFieldNonBlankLabelRule,
            DeepTextFieldPlaceholderLabelRule,
            DeepTextFieldLongLabelRule,
            DeepTextFieldMaxChildrenRule,
            DeepTextFieldIdNamingRule,
            DeepTextFieldDepthRule,
            DeepSwitchRequiresCheckedRule,
            DeepSwitchMaxChildrenRule,
            DeepSwitchIdNamingRule,
            DeepSwitchDepthRule,
            DeepCheckboxRequiresCheckedRule,
            DeepCheckboxMaxChildrenRule,
            DeepCheckboxIdNamingRule,
            DeepCheckboxDepthRule,
            DeepSliderRequiresValueRule,
            DeepSliderRequiresMinRule,
            DeepSliderRequiresMaxRule,
            DeepSliderMaxChildrenRule,
            DeepSliderIdNamingRule,
            DeepSliderDepthRule,
            DeepCardMinChildrenRule,
            DeepCardMaxChildrenRule,
            DeepCardIdNamingRule,
            DeepCardDepthRule,
            DeepListMinChildrenRule,
            DeepListMaxChildrenRule,
            DeepListChildKindsRule,
            DeepListIdNamingRule,
            DeepListDepthRule,
            DeepListItemMaxChildrenRule,
            DeepListItemIdNamingRule,
            DeepListItemDepthRule,
            DeepTopBarNonBlankTitleRule,
            DeepTopBarPlaceholderTitleRule,
            DeepTopBarLongTitleRule,
            DeepTopBarMaxChildrenRule,
            DeepTopBarIdNamingRule,
            DeepTopBarDepthRule,
            DeepBottomBarMinChildrenRule,
            DeepBottomBarMaxChildrenRule,
            DeepBottomBarIdNamingRule,
            DeepBottomBarDepthRule,
            DeepTabsMinChildrenRule,
            DeepTabsMaxChildrenRule,
            DeepTabsIdNamingRule,
            DeepTabsDepthRule,
            DeepChipRequiresLabelRule,
            DeepChipNonBlankLabelRule,
            DeepChipPlaceholderLabelRule,
            DeepChipLongLabelRule,
            DeepChipMaxChildrenRule,
            DeepChipIdNamingRule,
            DeepChipDepthRule,
            DeepFabRequiresIconRule,
            DeepFabNonBlankIconRule,
            DeepFabPlaceholderIconRule,
            DeepFabLongIconRule,
            DeepFabMaxChildrenRule,
            DeepFabIdNamingRule,
            DeepFabDepthRule,
            DeepDialogRequiresTitleRule,
            DeepDialogNonBlankTitleRule,
            DeepDialogPlaceholderTitleRule,
            DeepDialogLongTitleRule,
            DeepDialogMinChildrenRule,
            DeepDialogMaxChildrenRule,
            DeepDialogIdNamingRule,
            DeepDialogDepthRule,
            DeepSpacerMaxChildrenRule,
            DeepSpacerIdNamingRule,
            DeepSpacerDepthRule,
            DeepDividerMaxChildrenRule,
            DeepDividerIdNamingRule,
            DeepDividerDepthRule,
            DeepProgressMaxChildrenRule,
            DeepProgressIdNamingRule,
            DeepProgressDepthRule,
            DeepAvatarMaxChildrenRule,
            DeepAvatarIdNamingRule,
            DeepAvatarDepthRule,
            DeepBadgeMaxChildrenRule,
            DeepBadgeIdNamingRule,
            DeepBadgeDepthRule,
            DeepScaffoldMinChildrenRule,
            DeepScaffoldMaxChildrenRule,
            DeepScaffoldIdNamingRule,
            DeepScaffoldDepthRule,
            DeepScrollMinChildrenRule,
            DeepScrollMaxChildrenRule,
            DeepScrollIdNamingRule,
            DeepScrollDepthRule,
            DeepGridRequiresColumnsRule,
            DeepGridMinChildrenRule,
            DeepGridMaxChildrenRule,
            DeepGridIdNamingRule,
            DeepGridDepthRule,
            DeepComponentInstanceRequiresComponentRule,
            DeepComponentInstanceNonBlankComponentRule,
            DeepComponentInstancePlaceholderComponentRule,
            DeepComponentInstanceLongComponentRule,
            DeepComponentInstanceMaxChildrenRule,
            DeepComponentInstanceIdNamingRule,
            DeepComponentInstanceDepthRule,
            DeepConditionalRequiresConditionRule,
            DeepConditionalMinChildrenRule,
            DeepConditionalMaxChildrenRule,
            DeepConditionalIdNamingRule,
            DeepConditionalDepthRule,
            DeepRepeatRequiresItemsRule,
            DeepRepeatMinChildrenRule,
            DeepRepeatMaxChildrenRule,
            DeepRepeatIdNamingRule,
            DeepRepeatDepthRule,
            DeepTextForbidsOnClickRule,
            DeepTextForbidsCheckedRule,
            DeepTextForbidsSrcRule,
            DeepTextForbidsIconRule,
            DeepSpacerForbidsTextRule,
            DeepSpacerForbidsLabelRule,
            DeepSpacerForbidsOnClickRule,
            DeepSpacerForbidsBackgroundRule,
            DeepDividerForbidsTextRule,
            DeepDividerForbidsLabelRule,
            DeepDividerForbidsOnClickRule,
            DeepImageForbidsTextRule,
            DeepImageForbidsCheckedRule,
            DeepImageForbidsOnClickRule,
            DeepIconForbidsTextRule,
            DeepIconForbidsPlaceholderRule,
            DeepSwitchForbidsTextRule,
            DeepSwitchForbidsSrcRule,
            DeepCheckboxForbidsTextRule,
            DeepCheckboxForbidsSrcRule,
            DeepSliderForbidsTextRule,
            DeepSliderForbidsSrcRule,
            DeepSliderForbidsIconRule,
            DeepProgressForbidsOnClickRule,
            DeepProgressForbidsTextRule,
            DeepAvatarForbidsTextRule,
            DeepAvatarForbidsOnClickRule,
            DeepTopBarForbidsCheckedRule,
            DeepTopBarForbidsSrcRule,
            DeepBottomBarForbidsTextRule,
            DeepBottomBarForbidsCheckedRule,
            DeepGridForbidsTextRule,
            DeepGridForbidsLabelRule,
            DeepListForbidsTextRule,
            DeepListForbidsLabelRule,
            DeepScrollForbidsTextRule,
            DeepScrollForbidsLabelRule,
            DeepScaffoldForbidsTextRule,
            DeepScaffoldForbidsCheckedRule,
            DeepScaffoldSlotRule,
            DeepCardSlotRule,
            DeepDialogSlotRule,
            DeepListItemSlotRule,
            DeepTopBarSlotRule,
            DeepDocumentHasScreenRule,
            DeepDocumentNameRule,
            DeepScreenRouteRule,
            DeepScreenNameUniqueRule,
            DeepComponentNameRule,
            DeepComponentParamRule,
            DeepResourceNameRule,
            DeepThemeTokenNamingRule,
            DeepDuplicateNodeIdRule,
            DeepUnknownKindRule,
            DeepEmptyScreenRule,
        )

    /**
     * Looks up a rule in this catalog by code.
     */
    public fun byCode(code: String): DeepRule? = all.firstOrNull { it.code == code }

    /**
     * Rules in this catalog with the given severity.
     */
    public fun bySeverity(severity: DeepSeverity): List<DeepRule> = all.filter { it.severity == severity }
}
