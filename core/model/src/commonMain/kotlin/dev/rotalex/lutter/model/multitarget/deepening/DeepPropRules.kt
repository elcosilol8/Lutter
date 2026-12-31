package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.typeName

/**
 * Column padding within [0, 96].
 */
public object DeepColumnPaddingRangeRule : DeepRule {
    override val code: String = "deep.column.padding-range"
    override val title: String = "Column padding within [0, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 96] on Column breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column padding=" + value + " exceeds the maximum 96",
                            "Lower padding to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Column gap within [0, 64].
 */
public object DeepColumnGapRangeRule : DeepRule {
    override val code: String = "deep.column.gap-range"
    override val title: String = "Column gap within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "gap outside [0, 64] on Column breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "gap") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column gap is not finite: " + value,
                            "Use a finite gap",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column gap=" + value + " is below the minimum 0",
                            "Raise gap to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column gap=" + value + " exceeds the maximum 64",
                            "Lower gap to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Column margin within [0, 96].
 */
public object DeepColumnMarginRangeRule : DeepRule {
    override val code: String = "deep.column.margin-range"
    override val title: String = "Column margin within [0, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "margin outside [0, 96] on Column breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "margin") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column margin is not finite: " + value,
                            "Use a finite margin",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column margin=" + value + " is below the minimum 0",
                            "Raise margin to at least 0",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Column margin=" + value + " exceeds the maximum 96",
                            "Lower margin to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Column alignment is a known value.
 */
public object DeepColumnAlignmentEnumRule : DeepRule {
    override val code: String = "deep.column.alignment-enum"
    override val title: String = "Column alignment is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown alignment values on Column fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val raw = ctx.node.prop("alignment") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("start", "center", "end", "stretch")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column alignment='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical alignment value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Column arrangement is a known value.
 */
public object DeepColumnArrangementEnumRule : DeepRule {
    override val code: String = "deep.column.arrangement-enum"
    override val title: String = "Column arrangement is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown arrangement values on Column fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val raw = ctx.node.prop("arrangement") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column arrangement='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical arrangement value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Column padding has type number.
 */
public object DeepColumnPaddingTypeRule : DeepRule {
    override val code: String = "deep.column.padding-type"
    override val title: String = "Column padding has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect padding on Column to be number; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val value = ctx.node.prop("padding") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column padding must be number but is " + DeepCheck.typeName(value),
                        "Change padding to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Column gap has type number.
 */
public object DeepColumnGapTypeRule : DeepRule {
    override val code: String = "deep.column.gap-type"
    override val title: String = "Column gap has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect gap on Column to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Column").flatMap { ctx ->
            val value = ctx.node.prop("gap") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Column gap must be number but is " + DeepCheck.typeName(value),
                        "Change gap to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Row padding within [0, 96].
 */
public object DeepRowPaddingRangeRule : DeepRule {
    override val code: String = "deep.row.padding-range"
    override val title: String = "Row padding within [0, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 96] on Row breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row padding=" + value + " exceeds the maximum 96",
                            "Lower padding to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Row gap within [0, 64].
 */
public object DeepRowGapRangeRule : DeepRule {
    override val code: String = "deep.row.gap-range"
    override val title: String = "Row gap within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "gap outside [0, 64] on Row breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "gap") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row gap is not finite: " + value,
                            "Use a finite gap",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row gap=" + value + " is below the minimum 0",
                            "Raise gap to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row gap=" + value + " exceeds the maximum 64",
                            "Lower gap to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Row margin within [0, 96].
 */
public object DeepRowMarginRangeRule : DeepRule {
    override val code: String = "deep.row.margin-range"
    override val title: String = "Row margin within [0, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "margin outside [0, 96] on Row breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "margin") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row margin is not finite: " + value,
                            "Use a finite margin",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row margin=" + value + " is below the minimum 0",
                            "Raise margin to at least 0",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Row margin=" + value + " exceeds the maximum 96",
                            "Lower margin to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Row alignment is a known value.
 */
public object DeepRowAlignmentEnumRule : DeepRule {
    override val code: String = "deep.row.alignment-enum"
    override val title: String = "Row alignment is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown alignment values on Row fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val raw = ctx.node.prop("alignment") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("start", "center", "end", "stretch", "baseline")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row alignment='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical alignment value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Row arrangement is a known value.
 */
public object DeepRowArrangementEnumRule : DeepRule {
    override val code: String = "deep.row.arrangement-enum"
    override val title: String = "Row arrangement is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown arrangement values on Row fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val raw = ctx.node.prop("arrangement") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row arrangement='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical arrangement value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Row padding has type number.
 */
public object DeepRowPaddingTypeRule : DeepRule {
    override val code: String = "deep.row.padding-type"
    override val title: String = "Row padding has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect padding on Row to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val value = ctx.node.prop("padding") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row padding must be number but is " + DeepCheck.typeName(value),
                        "Change padding to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Row gap has type number.
 */
public object DeepRowGapTypeRule : DeepRule {
    override val code: String = "deep.row.gap-type"
    override val title: String = "Row gap has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect gap on Row to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Row").flatMap { ctx ->
            val value = ctx.node.prop("gap") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Row gap must be number but is " + DeepCheck.typeName(value),
                        "Change gap to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Box padding within [0, 96].
 */
public object DeepBoxPaddingRangeRule : DeepRule {
    override val code: String = "deep.box.padding-range"
    override val title: String = "Box padding within [0, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 96] on Box breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box padding=" + value + " exceeds the maximum 96",
                            "Lower padding to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Box cornerRadius within [0, 64].
 */
public object DeepBoxCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.box.corner-radius-range"
    override val title: String = "Box cornerRadius within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 64] on Box breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box cornerRadius=" + value + " exceeds the maximum 64",
                            "Lower cornerRadius to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Box elevation within [0, 24].
 */
public object DeepBoxElevationRangeRule : DeepRule {
    override val code: String = "deep.box.elevation-range"
    override val title: String = "Box elevation within [0, 24]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 24] on Box breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 24.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Box elevation=" + value + " exceeds the maximum 24",
                            "Lower elevation to at most 24",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Box alignment is a known value.
 */
public object DeepBoxAlignmentEnumRule : DeepRule {
    override val code: String = "deep.box.alignment-enum"
    override val title: String = "Box alignment is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown alignment values on Box fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Box").flatMap { ctx ->
            val raw = ctx.node.prop("alignment") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed =
                setOf(
                    "topStart",
                    "topCenter",
                    "topEnd",
                    "centerStart",
                    "center",
                    "centerEnd",
                    "bottomStart",
                    "bottomCenter",
                    "bottomEnd",
                )
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Box alignment='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical alignment value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text fontSize within [8, 96].
 */
public object DeepTextFontSizeRangeRule : DeepRule {
    override val code: String = "deep.text.font-size-range"
    override val title: String = "Text fontSize within [8, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "fontSize outside [8, 96] on Text breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "fontSize") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text fontSize is not finite: " + value,
                            "Use a finite fontSize",
                        ),
                    )
                }

                value < 8.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text fontSize=" + value + " is below the minimum 8",
                            "Raise fontSize to at least 8",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text fontSize=" + value + " exceeds the maximum 96",
                            "Lower fontSize to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Text lineHeight within [10, 140].
 */
public object DeepTextLineHeightRangeRule : DeepRule {
    override val code: String = "deep.text.line-height-range"
    override val title: String = "Text lineHeight within [10, 140]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "lineHeight outside [10, 140] on Text breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "lineHeight") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text lineHeight is not finite: " + value,
                            "Use a finite lineHeight",
                        ),
                    )
                }

                value < 10.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text lineHeight=" + value + " is below the minimum 10",
                            "Raise lineHeight to at least 10",
                        ),
                    )
                }

                value > 140.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text lineHeight=" + value + " exceeds the maximum 140",
                            "Lower lineHeight to at most 140",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Text letterSpacing within [-2, 8].
 */
public object DeepTextLetterSpacingRangeRule : DeepRule {
    override val code: String = "deep.text.letter-spacing-range"
    override val title: String = "Text letterSpacing within [-2, 8]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "letterSpacing outside [-2, 8] on Text breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "letterSpacing") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text letterSpacing is not finite: " + value,
                            "Use a finite letterSpacing",
                        ),
                    )
                }

                value < -2.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text letterSpacing=" + value + " is below the minimum -2",
                            "Raise letterSpacing to at least -2",
                        ),
                    )
                }

                value > 8.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text letterSpacing=" + value + " exceeds the maximum 8",
                            "Lower letterSpacing to at most 8",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Text maxLines within [1, 50].
 */
public object DeepTextMaxLinesRangeRule : DeepRule {
    override val code: String = "deep.text.max-lines-range"
    override val title: String = "Text maxLines within [1, 50]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "maxLines outside [1, 50] on Text breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxLines") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text maxLines is not finite: " + value,
                            "Use a finite maxLines",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text maxLines=" + value + " is below the minimum 1",
                            "Raise maxLines to at least 1",
                        ),
                    )
                }

                value > 50.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Text maxLines=" + value + " exceeds the maximum 50",
                            "Lower maxLines to at most 50",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Text fontWeight is a known value.
 */
public object DeepTextFontWeightEnumRule : DeepRule {
    override val code: String = "deep.text.font-weight-enum"
    override val title: String = "Text fontWeight is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown fontWeight values on Text fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val raw = ctx.node.prop("fontWeight") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("normal", "medium", "semibold", "bold")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text fontWeight='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical fontWeight value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text textAlign is a known value.
 */
public object DeepTextTextAlignEnumRule : DeepRule {
    override val code: String = "deep.text.text-align-enum"
    override val title: String = "Text textAlign is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown textAlign values on Text fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val raw = ctx.node.prop("textAlign") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("start", "center", "end", "justify")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text textAlign='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical textAlign value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text overflow is a known value.
 */
public object DeepTextOverflowEnumRule : DeepRule {
    override val code: String = "deep.text.overflow-enum"
    override val title: String = "Text overflow is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown overflow values on Text fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val raw = ctx.node.prop("overflow") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("clip", "ellipsis", "visible")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text overflow='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical overflow value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text text has type text.
 */
public object DeepTextTextTypeRule : DeepRule {
    override val code: String = "deep.text.text-type"
    override val title: String = "Text text has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect text on Text to be text; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = ctx.node.prop("text") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text text must be text but is " + DeepCheck.typeName(value),
                        "Change text to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text fontSize has type number.
 */
public object DeepTextFontSizeTypeRule : DeepRule {
    override val code: String = "deep.text.font-size-type"
    override val title: String = "Text fontSize has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect fontSize on Text to be number; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = ctx.node.prop("fontSize") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text fontSize must be number but is " + DeepCheck.typeName(value),
                        "Change fontSize to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text color has type color.
 */
public object DeepTextColorTypeRule : DeepRule {
    override val code: String = "deep.text.color-type"
    override val title: String = "Text color has type color"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect color on Text to be color; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val value = ctx.node.prop("color") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "color")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text color must be color but is " + DeepCheck.typeName(value),
                        "Change color to a color value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button height within [32, 96].
 */
public object DeepButtonHeightRangeRule : DeepRule {
    override val code: String = "deep.button.height-range"
    override val title: String = "Button height within [32, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [32, 96] on Button breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 32.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button height=" + value + " is below the minimum 32",
                            "Raise height to at least 32",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button height=" + value + " exceeds the maximum 96",
                            "Lower height to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Button cornerRadius within [0, 48].
 */
public object DeepButtonCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.button.corner-radius-range"
    override val title: String = "Button cornerRadius within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 48] on Button breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button cornerRadius=" + value + " exceeds the maximum 48",
                            "Lower cornerRadius to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Button elevation within [0, 16].
 */
public object DeepButtonElevationRangeRule : DeepRule {
    override val code: String = "deep.button.elevation-range"
    override val title: String = "Button elevation within [0, 16]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 16] on Button breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button elevation=" + value + " exceeds the maximum 16",
                            "Lower elevation to at most 16",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Button fontSize within [10, 32].
 */
public object DeepButtonFontSizeRangeRule : DeepRule {
    override val code: String = "deep.button.font-size-range"
    override val title: String = "Button fontSize within [10, 32]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "fontSize outside [10, 32] on Button breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "fontSize") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button fontSize is not finite: " + value,
                            "Use a finite fontSize",
                        ),
                    )
                }

                value < 10.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button fontSize=" + value + " is below the minimum 10",
                            "Raise fontSize to at least 10",
                        ),
                    )
                }

                value > 32.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Button fontSize=" + value + " exceeds the maximum 32",
                            "Lower fontSize to at most 32",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Button variant is a known value.
 */
public object DeepButtonVariantEnumRule : DeepRule {
    override val code: String = "deep.button.variant-enum"
    override val title: String = "Button variant is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown variant values on Button fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val raw = ctx.node.prop("variant") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("filled", "outlined", "text", "tonal", "elevated")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button variant='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical variant value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button label has type text.
 */
public object DeepButtonLabelTypeRule : DeepRule {
    override val code: String = "deep.button.label-type"
    override val title: String = "Button label has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect label on Button to be text; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = ctx.node.prop("label") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button label must be text but is " + DeepCheck.typeName(value),
                        "Change label to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button enabled has type boolean.
 */
public object DeepButtonEnabledTypeRule : DeepRule {
    override val code: String = "deep.button.enabled-type"
    override val title: String = "Button enabled has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect enabled on Button to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val value = ctx.node.prop("enabled") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button enabled must be boolean but is " + DeepCheck.typeName(value),
                        "Change enabled to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Image width within [1, 4096].
 */
public object DeepImageWidthRangeRule : DeepRule {
    override val code: String = "deep.image.width-range"
    override val title: String = "Image width within [1, 4096]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "width outside [1, 4096] on Image breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "width") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image width is not finite: " + value,
                            "Use a finite width",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image width=" + value + " is below the minimum 1",
                            "Raise width to at least 1",
                        ),
                    )
                }

                value > 4096.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image width=" + value + " exceeds the maximum 4096",
                            "Lower width to at most 4096",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Image height within [1, 4096].
 */
public object DeepImageHeightRangeRule : DeepRule {
    override val code: String = "deep.image.height-range"
    override val title: String = "Image height within [1, 4096]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [1, 4096] on Image breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image height=" + value + " is below the minimum 1",
                            "Raise height to at least 1",
                        ),
                    )
                }

                value > 4096.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image height=" + value + " exceeds the maximum 4096",
                            "Lower height to at most 4096",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Image cornerRadius within [0, 128].
 */
public object DeepImageCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.image.corner-radius-range"
    override val title: String = "Image cornerRadius within [0, 128]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 128] on Image breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 128.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image cornerRadius=" + value + " exceeds the maximum 128",
                            "Lower cornerRadius to at most 128",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Image contentScale is a known value.
 */
public object DeepImageContentScaleEnumRule : DeepRule {
    override val code: String = "deep.image.content-scale-enum"
    override val title: String = "Image contentScale is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown contentScale values on Image fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val raw = ctx.node.prop("contentScale") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("crop", "fit", "fillBounds", "inside", "none")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image contentScale='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical contentScale value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Image src has type text.
 */
public object DeepImageSrcTypeRule : DeepRule {
    override val code: String = "deep.image.src-type"
    override val title: String = "Image src has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect src on Image to be text; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val value = ctx.node.prop("src") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image src must be text but is " + DeepCheck.typeName(value),
                        "Change src to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Icon size within [12, 96].
 */
public object DeepIconSizeRangeRule : DeepRule {
    override val code: String = "deep.icon.size-range"
    override val title: String = "Icon size within [12, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "size outside [12, 96] on Icon breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "size") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon size is not finite: " + value,
                            "Use a finite size",
                        ),
                    )
                }

                value < 12.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon size=" + value + " is below the minimum 12",
                            "Raise size to at least 12",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon size=" + value + " exceeds the maximum 96",
                            "Lower size to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Icon icon has type text.
 */
public object DeepIconIconTypeRule : DeepRule {
    override val code: String = "deep.icon.icon-type"
    override val title: String = "Icon icon has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect icon on Icon to be text; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = ctx.node.prop("icon") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon icon must be text but is " + DeepCheck.typeName(value),
                        "Change icon to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Icon color has type color.
 */
public object DeepIconColorTypeRule : DeepRule {
    override val code: String = "deep.icon.color-type"
    override val title: String = "Icon color has type color"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect color on Icon to be color; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val value = ctx.node.prop("color") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "color")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon color must be color but is " + DeepCheck.typeName(value),
                        "Change color to a color value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField maxLength within [1, 10000].
 */
public object DeepTextFieldMaxLengthRangeRule : DeepRule {
    override val code: String = "deep.text-field.max-length-range"
    override val title: String = "TextField maxLength within [1, 10000]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "maxLength outside [1, 10000] on TextField breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxLength") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField maxLength is not finite: " + value,
                            "Use a finite maxLength",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField maxLength=" + value + " is below the minimum 1",
                            "Raise maxLength to at least 1",
                        ),
                    )
                }

                value > 10000.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField maxLength=" + value + " exceeds the maximum 10000",
                            "Lower maxLength to at most 10000",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * TextField fontSize within [10, 32].
 */
public object DeepTextFieldFontSizeRangeRule : DeepRule {
    override val code: String = "deep.text-field.font-size-range"
    override val title: String = "TextField fontSize within [10, 32]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "fontSize outside [10, 32] on TextField breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "fontSize") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField fontSize is not finite: " + value,
                            "Use a finite fontSize",
                        ),
                    )
                }

                value < 10.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField fontSize=" + value + " is below the minimum 10",
                            "Raise fontSize to at least 10",
                        ),
                    )
                }

                value > 32.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField fontSize=" + value + " exceeds the maximum 32",
                            "Lower fontSize to at most 32",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * TextField cornerRadius within [0, 32].
 */
public object DeepTextFieldCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.text-field.corner-radius-range"
    override val title: String = "TextField cornerRadius within [0, 32]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 32] on TextField breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 32.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TextField cornerRadius=" + value + " exceeds the maximum 32",
                            "Lower cornerRadius to at most 32",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * TextField keyboardType is a known value.
 */
public object DeepTextFieldKeyboardTypeEnumRule : DeepRule {
    override val code: String = "deep.text-field.keyboard-type-enum"
    override val title: String = "TextField keyboardType is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown keyboardType values on TextField fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val raw = ctx.node.prop("keyboardType") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("text", "email", "password", "number", "phone", "url", "decimal")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField keyboardType='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical keyboardType value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField imeAction is a known value.
 */
public object DeepTextFieldImeActionEnumRule : DeepRule {
    override val code: String = "deep.text-field.ime-action-enum"
    override val title: String = "TextField imeAction is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown imeAction values on TextField fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val raw = ctx.node.prop("imeAction") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("done", "next", "search", "send", "go")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField imeAction='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical imeAction value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField label has type text.
 */
public object DeepTextFieldLabelTypeRule : DeepRule {
    override val code: String = "deep.text-field.label-type"
    override val title: String = "TextField label has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect label on TextField to be text; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = ctx.node.prop("label") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField label must be text but is " + DeepCheck.typeName(value),
                        "Change label to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField placeholder has type text.
 */
public object DeepTextFieldPlaceholderTypeRule : DeepRule {
    override val code: String = "deep.text-field.placeholder-type"
    override val title: String = "TextField placeholder has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect placeholder on TextField to be text; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = ctx.node.prop("placeholder") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField placeholder must be text but is " + DeepCheck.typeName(value),
                        "Change placeholder to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TextField enabled has type boolean.
 */
public object DeepTextFieldEnabledTypeRule : DeepRule {
    override val code: String = "deep.text-field.enabled-type"
    override val title: String = "TextField enabled has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect enabled on TextField to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TextField").flatMap { ctx ->
            val value = ctx.node.prop("enabled") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField enabled must be boolean but is " + DeepCheck.typeName(value),
                        "Change enabled to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Switch width within [36, 96].
 */
public object DeepSwitchWidthRangeRule : DeepRule {
    override val code: String = "deep.switch.width-range"
    override val title: String = "Switch width within [36, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "width outside [36, 96] on Switch breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "width") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch width is not finite: " + value,
                            "Use a finite width",
                        ),
                    )
                }

                value < 36.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch width=" + value + " is below the minimum 36",
                            "Raise width to at least 36",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch width=" + value + " exceeds the maximum 96",
                            "Lower width to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Switch height within [20, 64].
 */
public object DeepSwitchHeightRangeRule : DeepRule {
    override val code: String = "deep.switch.height-range"
    override val title: String = "Switch height within [20, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [20, 64] on Switch breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 20.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch height=" + value + " is below the minimum 20",
                            "Raise height to at least 20",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch height=" + value + " exceeds the maximum 64",
                            "Lower height to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Switch checked has type boolean.
 */
public object DeepSwitchCheckedTypeRule : DeepRule {
    override val code: String = "deep.switch.checked-type"
    override val title: String = "Switch checked has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect checked on Switch to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val value = ctx.node.prop("checked") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch checked must be boolean but is " + DeepCheck.typeName(value),
                        "Change checked to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Switch enabled has type boolean.
 */
public object DeepSwitchEnabledTypeRule : DeepRule {
    override val code: String = "deep.switch.enabled-type"
    override val title: String = "Switch enabled has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect enabled on Switch to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val value = ctx.node.prop("enabled") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch enabled must be boolean but is " + DeepCheck.typeName(value),
                        "Change enabled to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Checkbox size within [16, 64].
 */
public object DeepCheckboxSizeRangeRule : DeepRule {
    override val code: String = "deep.checkbox.size-range"
    override val title: String = "Checkbox size within [16, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "size outside [16, 64] on Checkbox breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "size") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox size is not finite: " + value,
                            "Use a finite size",
                        ),
                    )
                }

                value < 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox size=" + value + " is below the minimum 16",
                            "Raise size to at least 16",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox size=" + value + " exceeds the maximum 64",
                            "Lower size to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Checkbox checked has type boolean.
 */
public object DeepCheckboxCheckedTypeRule : DeepRule {
    override val code: String = "deep.checkbox.checked-type"
    override val title: String = "Checkbox checked has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect checked on Checkbox to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val value = ctx.node.prop("checked") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox checked must be boolean but is " + DeepCheck.typeName(value),
                        "Change checked to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider value within [-100000, 100000].
 */
public object DeepSliderValueRangeRule : DeepRule {
    override val code: String = "deep.slider.value-range"
    override val title: String = "Slider value within [-100000, 100000]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "value outside [-100000, 100000] on Slider breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "value") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider value is not finite: " + value,
                            "Use a finite value",
                        ),
                    )
                }

                value < -100000.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider value=" + value + " is below the minimum -100000",
                            "Raise value to at least -100000",
                        ),
                    )
                }

                value > 100000.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider value=" + value + " exceeds the maximum 100000",
                            "Lower value to at most 100000",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Slider steps within [0, 1000].
 */
public object DeepSliderStepsRangeRule : DeepRule {
    override val code: String = "deep.slider.steps-range"
    override val title: String = "Slider steps within [0, 1000]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "steps outside [0, 1000] on Slider breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "steps") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider steps is not finite: " + value,
                            "Use a finite steps",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider steps=" + value + " is below the minimum 0",
                            "Raise steps to at least 0",
                        ),
                    )
                }

                value > 1000.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider steps=" + value + " exceeds the maximum 1000",
                            "Lower steps to at most 1000",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Slider value has type number.
 */
public object DeepSliderValueTypeRule : DeepRule {
    override val code: String = "deep.slider.value-type"
    override val title: String = "Slider value has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect value on Slider to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("value") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider value must be number but is " + DeepCheck.typeName(value),
                        "Change value to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider min has type number.
 */
public object DeepSliderMinTypeRule : DeepRule {
    override val code: String = "deep.slider.min-type"
    override val title: String = "Slider min has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect min on Slider to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("min") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider min must be number but is " + DeepCheck.typeName(value),
                        "Change min to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider max has type number.
 */
public object DeepSliderMaxTypeRule : DeepRule {
    override val code: String = "deep.slider.max-type"
    override val title: String = "Slider max has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect max on Slider to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val value = ctx.node.prop("max") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider max must be number but is " + DeepCheck.typeName(value),
                        "Change max to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Card padding within [0, 64].
 */
public object DeepCardPaddingRangeRule : DeepRule {
    override val code: String = "deep.card.padding-range"
    override val title: String = "Card padding within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 64] on Card breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card padding=" + value + " exceeds the maximum 64",
                            "Lower padding to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Card cornerRadius within [0, 48].
 */
public object DeepCardCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.card.corner-radius-range"
    override val title: String = "Card cornerRadius within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 48] on Card breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card cornerRadius=" + value + " exceeds the maximum 48",
                            "Lower cornerRadius to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Card elevation within [0, 24].
 */
public object DeepCardElevationRangeRule : DeepRule {
    override val code: String = "deep.card.elevation-range"
    override val title: String = "Card elevation within [0, 24]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 24] on Card breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Card").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 24.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Card elevation=" + value + " exceeds the maximum 24",
                            "Lower elevation to at most 24",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * List gap within [0, 48].
 */
public object DeepListGapRangeRule : DeepRule {
    override val code: String = "deep.list.gap-range"
    override val title: String = "List gap within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "gap outside [0, 48] on List breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "gap") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List gap is not finite: " + value,
                            "Use a finite gap",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List gap=" + value + " is below the minimum 0",
                            "Raise gap to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List gap=" + value + " exceeds the maximum 48",
                            "Lower gap to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * List padding within [0, 64].
 */
public object DeepListPaddingRangeRule : DeepRule {
    override val code: String = "deep.list.padding-range"
    override val title: String = "List padding within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 64] on List breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "List padding=" + value + " exceeds the maximum 64",
                            "Lower padding to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * List orientation is a known value.
 */
public object DeepListOrientationEnumRule : DeepRule {
    override val code: String = "deep.list.orientation-enum"
    override val title: String = "List orientation is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown orientation values on List fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "List").flatMap { ctx ->
            val raw = ctx.node.prop("orientation") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("vertical", "horizontal")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "List orientation='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical orientation value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ListItem height within [40, 160].
 */
public object DeepListItemHeightRangeRule : DeepRule {
    override val code: String = "deep.list-item.height-range"
    override val title: String = "ListItem height within [40, 160]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [40, 160] on ListItem breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 40.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem height=" + value + " is below the minimum 40",
                            "Raise height to at least 40",
                        ),
                    )
                }

                value > 160.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem height=" + value + " exceeds the maximum 160",
                            "Lower height to at most 160",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * ListItem padding within [0, 48].
 */
public object DeepListItemPaddingRangeRule : DeepRule {
    override val code: String = "deep.list-item.padding-range"
    override val title: String = "ListItem padding within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 48] on ListItem breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "ListItem padding=" + value + " exceeds the maximum 48",
                            "Lower padding to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * TopBar height within [40, 112].
 */
public object DeepTopBarHeightRangeRule : DeepRule {
    override val code: String = "deep.top-bar.height-range"
    override val title: String = "TopBar height within [40, 112]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [40, 112] on TopBar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 40.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar height=" + value + " is below the minimum 40",
                            "Raise height to at least 40",
                        ),
                    )
                }

                value > 112.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar height=" + value + " exceeds the maximum 112",
                            "Lower height to at most 112",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * TopBar elevation within [0, 16].
 */
public object DeepTopBarElevationRangeRule : DeepRule {
    override val code: String = "deep.top-bar.elevation-range"
    override val title: String = "TopBar elevation within [0, 16]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 16] on TopBar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "TopBar elevation=" + value + " exceeds the maximum 16",
                            "Lower elevation to at most 16",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * BottomBar height within [48, 112].
 */
public object DeepBottomBarHeightRangeRule : DeepRule {
    override val code: String = "deep.bottom-bar.height-range"
    override val title: String = "BottomBar height within [48, 112]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [48, 112] on BottomBar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar height=" + value + " is below the minimum 48",
                            "Raise height to at least 48",
                        ),
                    )
                }

                value > 112.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar height=" + value + " exceeds the maximum 112",
                            "Lower height to at most 112",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * BottomBar elevation within [0, 16].
 */
public object DeepBottomBarElevationRangeRule : DeepRule {
    override val code: String = "deep.bottom-bar.elevation-range"
    override val title: String = "BottomBar elevation within [0, 16]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 16] on BottomBar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "BottomBar elevation=" + value + " exceeds the maximum 16",
                            "Lower elevation to at most 16",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Tabs height within [40, 96].
 */
public object DeepTabsHeightRangeRule : DeepRule {
    override val code: String = "deep.tabs.height-range"
    override val title: String = "Tabs height within [40, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [40, 96] on Tabs breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 40.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs height=" + value + " is below the minimum 40",
                            "Raise height to at least 40",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Tabs height=" + value + " exceeds the maximum 96",
                            "Lower height to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Tabs scrollable is a known value.
 */
public object DeepTabsScrollableEnumRule : DeepRule {
    override val code: String = "deep.tabs.scrollable-enum"
    override val title: String = "Tabs scrollable is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown scrollable values on Tabs fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Tabs").flatMap { ctx ->
            val raw = ctx.node.prop("scrollable") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("true", "false")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Tabs scrollable='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical scrollable value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip height within [24, 64].
 */
public object DeepChipHeightRangeRule : DeepRule {
    override val code: String = "deep.chip.height-range"
    override val title: String = "Chip height within [24, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [24, 64] on Chip breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 24.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip height=" + value + " is below the minimum 24",
                            "Raise height to at least 24",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip height=" + value + " exceeds the maximum 64",
                            "Lower height to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Chip cornerRadius within [0, 32].
 */
public object DeepChipCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.chip.corner-radius-range"
    override val title: String = "Chip cornerRadius within [0, 32]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 32] on Chip breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 32.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Chip cornerRadius=" + value + " exceeds the maximum 32",
                            "Lower cornerRadius to at most 32",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Chip variant is a known value.
 */
public object DeepChipVariantEnumRule : DeepRule {
    override val code: String = "deep.chip.variant-enum"
    override val title: String = "Chip variant is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown variant values on Chip fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val raw = ctx.node.prop("variant") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("assist", "filter", "input", "suggestion")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip variant='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical variant value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip selected has type boolean.
 */
public object DeepChipSelectedTypeRule : DeepRule {
    override val code: String = "deep.chip.selected-type"
    override val title: String = "Chip selected has type boolean"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect selected on Chip to be boolean; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val value = ctx.node.prop("selected") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "boolean")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip selected must be boolean but is " + DeepCheck.typeName(value),
                        "Change selected to a boolean value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Fab size within [40, 96].
 */
public object DeepFabSizeRangeRule : DeepRule {
    override val code: String = "deep.fab.size-range"
    override val title: String = "Fab size within [40, 96]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "size outside [40, 96] on Fab breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "size") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab size is not finite: " + value,
                            "Use a finite size",
                        ),
                    )
                }

                value < 40.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab size=" + value + " is below the minimum 40",
                            "Raise size to at least 40",
                        ),
                    )
                }

                value > 96.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab size=" + value + " exceeds the maximum 96",
                            "Lower size to at most 96",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Fab elevation within [0, 16].
 */
public object DeepFabElevationRangeRule : DeepRule {
    override val code: String = "deep.fab.elevation-range"
    override val title: String = "Fab elevation within [0, 16]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "elevation outside [0, 16] on Fab breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "elevation") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab elevation is not finite: " + value,
                            "Use a finite elevation",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab elevation=" + value + " is below the minimum 0",
                            "Raise elevation to at least 0",
                        ),
                    )
                }

                value > 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab elevation=" + value + " exceeds the maximum 16",
                            "Lower elevation to at most 16",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Fab sizeVariant is a known value.
 */
public object DeepFabSizeVariantEnumRule : DeepRule {
    override val code: String = "deep.fab.size-variant-enum"
    override val title: String = "Fab sizeVariant is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown sizeVariant values on Fab fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val raw = ctx.node.prop("sizeVariant") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("small", "medium", "large")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab sizeVariant='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical sizeVariant value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Dialog cornerRadius within [0, 48].
 */
public object DeepDialogCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.dialog.corner-radius-range"
    override val title: String = "Dialog cornerRadius within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 48] on Dialog breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog cornerRadius=" + value + " exceeds the maximum 48",
                            "Lower cornerRadius to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Dialog padding within [0, 64].
 */
public object DeepDialogPaddingRangeRule : DeepRule {
    override val code: String = "deep.dialog.padding-range"
    override val title: String = "Dialog padding within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 64] on Dialog breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog padding=" + value + " exceeds the maximum 64",
                            "Lower padding to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Dialog maxWidth within [240, 720].
 */
public object DeepDialogMaxWidthRangeRule : DeepRule {
    override val code: String = "deep.dialog.max-width-range"
    override val title: String = "Dialog maxWidth within [240, 720]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "maxWidth outside [240, 720] on Dialog breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxWidth") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog maxWidth is not finite: " + value,
                            "Use a finite maxWidth",
                        ),
                    )
                }

                value < 240.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog maxWidth=" + value + " is below the minimum 240",
                            "Raise maxWidth to at least 240",
                        ),
                    )
                }

                value > 720.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Dialog maxWidth=" + value + " exceeds the maximum 720",
                            "Lower maxWidth to at most 720",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Spacer width within [0, 512].
 */
public object DeepSpacerWidthRangeRule : DeepRule {
    override val code: String = "deep.spacer.width-range"
    override val title: String = "Spacer width within [0, 512]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "width outside [0, 512] on Spacer breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "width") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer width is not finite: " + value,
                            "Use a finite width",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer width=" + value + " is below the minimum 0",
                            "Raise width to at least 0",
                        ),
                    )
                }

                value > 512.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer width=" + value + " exceeds the maximum 512",
                            "Lower width to at most 512",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Spacer height within [0, 512].
 */
public object DeepSpacerHeightRangeRule : DeepRule {
    override val code: String = "deep.spacer.height-range"
    override val title: String = "Spacer height within [0, 512]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "height outside [0, 512] on Spacer breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Spacer").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "height") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer height is not finite: " + value,
                            "Use a finite height",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer height=" + value + " is below the minimum 0",
                            "Raise height to at least 0",
                        ),
                    )
                }

                value > 512.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Spacer height=" + value + " exceeds the maximum 512",
                            "Lower height to at most 512",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Divider thickness within [0.5, 8].
 */
public object DeepDividerThicknessRangeRule : DeepRule {
    override val code: String = "deep.divider.thickness-range"
    override val title: String = "Divider thickness within [0.5, 8]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "thickness outside [0.5, 8] on Divider breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "thickness") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider thickness is not finite: " + value,
                            "Use a finite thickness",
                        ),
                    )
                }

                value < 0.5 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider thickness=" + value + " is below the minimum 0.5",
                            "Raise thickness to at least 0.5",
                        ),
                    )
                }

                value > 8.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider thickness=" + value + " exceeds the maximum 8",
                            "Lower thickness to at most 8",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Divider indent within [0, 128].
 */
public object DeepDividerIndentRangeRule : DeepRule {
    override val code: String = "deep.divider.indent-range"
    override val title: String = "Divider indent within [0, 128]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "indent outside [0, 128] on Divider breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "indent") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider indent is not finite: " + value,
                            "Use a finite indent",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider indent=" + value + " is below the minimum 0",
                            "Raise indent to at least 0",
                        ),
                    )
                }

                value > 128.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Divider indent=" + value + " exceeds the maximum 128",
                            "Lower indent to at most 128",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Divider orientation is a known value.
 */
public object DeepDividerOrientationEnumRule : DeepRule {
    override val code: String = "deep.divider.orientation-enum"
    override val title: String = "Divider orientation is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown orientation values on Divider fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Divider").flatMap { ctx ->
            val raw = ctx.node.prop("orientation") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("horizontal", "vertical")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Divider orientation='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical orientation value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Progress value within [0, 1].
 */
public object DeepProgressValueRangeRule : DeepRule {
    override val code: String = "deep.progress.value-range"
    override val title: String = "Progress value within [0, 1]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "value outside [0, 1] on Progress breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "value") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress value is not finite: " + value,
                            "Use a finite value",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress value=" + value + " is below the minimum 0",
                            "Raise value to at least 0",
                        ),
                    )
                }

                value > 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress value=" + value + " exceeds the maximum 1",
                            "Lower value to at most 1",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Progress strokeWidth within [1, 24].
 */
public object DeepProgressStrokeWidthRangeRule : DeepRule {
    override val code: String = "deep.progress.stroke-width-range"
    override val title: String = "Progress strokeWidth within [1, 24]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "strokeWidth outside [1, 24] on Progress breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "strokeWidth") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress strokeWidth is not finite: " + value,
                            "Use a finite strokeWidth",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress strokeWidth=" + value + " is below the minimum 1",
                            "Raise strokeWidth to at least 1",
                        ),
                    )
                }

                value > 24.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress strokeWidth=" + value + " exceeds the maximum 24",
                            "Lower strokeWidth to at most 24",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Progress size within [16, 256].
 */
public object DeepProgressSizeRangeRule : DeepRule {
    override val code: String = "deep.progress.size-range"
    override val title: String = "Progress size within [16, 256]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "size outside [16, 256] on Progress breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "size") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress size is not finite: " + value,
                            "Use a finite size",
                        ),
                    )
                }

                value < 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress size=" + value + " is below the minimum 16",
                            "Raise size to at least 16",
                        ),
                    )
                }

                value > 256.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress size=" + value + " exceeds the maximum 256",
                            "Lower size to at most 256",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Progress variant is a known value.
 */
public object DeepProgressVariantEnumRule : DeepRule {
    override val code: String = "deep.progress.variant-enum"
    override val title: String = "Progress variant is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown variant values on Progress fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val raw = ctx.node.prop("variant") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("linear", "circular")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress variant='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical variant value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Avatar size within [16, 256].
 */
public object DeepAvatarSizeRangeRule : DeepRule {
    override val code: String = "deep.avatar.size-range"
    override val title: String = "Avatar size within [16, 256]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "size outside [16, 256] on Avatar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "size") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar size is not finite: " + value,
                            "Use a finite size",
                        ),
                    )
                }

                value < 16.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar size=" + value + " is below the minimum 16",
                            "Raise size to at least 16",
                        ),
                    )
                }

                value > 256.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar size=" + value + " exceeds the maximum 256",
                            "Lower size to at most 256",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Avatar cornerRadius within [0, 128].
 */
public object DeepAvatarCornerRadiusRangeRule : DeepRule {
    override val code: String = "deep.avatar.corner-radius-range"
    override val title: String = "Avatar cornerRadius within [0, 128]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "cornerRadius outside [0, 128] on Avatar breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "cornerRadius") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar cornerRadius is not finite: " + value,
                            "Use a finite cornerRadius",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar cornerRadius=" + value + " is below the minimum 0",
                            "Raise cornerRadius to at least 0",
                        ),
                    )
                }

                value > 128.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar cornerRadius=" + value + " exceeds the maximum 128",
                            "Lower cornerRadius to at most 128",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Badge maxCount within [1, 9999].
 */
public object DeepBadgeMaxCountRangeRule : DeepRule {
    override val code: String = "deep.badge.max-count-range"
    override val title: String = "Badge maxCount within [1, 9999]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "maxCount outside [1, 9999] on Badge breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Badge").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxCount") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge maxCount is not finite: " + value,
                            "Use a finite maxCount",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge maxCount=" + value + " is below the minimum 1",
                            "Raise maxCount to at least 1",
                        ),
                    )
                }

                value > 9999.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Badge maxCount=" + value + " exceeds the maximum 9999",
                            "Lower maxCount to at most 9999",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Scroll padding within [0, 64].
 */
public object DeepScrollPaddingRangeRule : DeepRule {
    override val code: String = "deep.scroll.padding-range"
    override val title: String = "Scroll padding within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 64] on Scroll breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Scroll padding=" + value + " exceeds the maximum 64",
                            "Lower padding to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Scroll orientation is a known value.
 */
public object DeepScrollOrientationEnumRule : DeepRule {
    override val code: String = "deep.scroll.orientation-enum"
    override val title: String = "Scroll orientation is a known value"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown orientation values on Scroll fall back differently per target."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Scroll").flatMap { ctx ->
            val raw = ctx.node.prop("orientation") ?: return@flatMap emptyList()
            val value = (raw as? MtValue.Text)?.value ?: return@flatMap emptyList()
            val allowed = setOf("vertical", "horizontal", "both")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Scroll orientation='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical orientation value",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Grid columns within [1, 12].
 */
public object DeepGridColumnsRangeRule : DeepRule {
    override val code: String = "deep.grid.columns-range"
    override val title: String = "Grid columns within [1, 12]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "columns outside [1, 12] on Grid breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "columns") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid columns is not finite: " + value,
                            "Use a finite columns",
                        ),
                    )
                }

                value < 1.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid columns=" + value + " is below the minimum 1",
                            "Raise columns to at least 1",
                        ),
                    )
                }

                value > 12.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid columns=" + value + " exceeds the maximum 12",
                            "Lower columns to at most 12",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Grid gap within [0, 48].
 */
public object DeepGridGapRangeRule : DeepRule {
    override val code: String = "deep.grid.gap-range"
    override val title: String = "Grid gap within [0, 48]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "gap outside [0, 48] on Grid breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "gap") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid gap is not finite: " + value,
                            "Use a finite gap",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid gap=" + value + " is below the minimum 0",
                            "Raise gap to at least 0",
                        ),
                    )
                }

                value > 48.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid gap=" + value + " exceeds the maximum 48",
                            "Lower gap to at most 48",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Grid padding within [0, 64].
 */
public object DeepGridPaddingRangeRule : DeepRule {
    override val code: String = "deep.grid.padding-range"
    override val title: String = "Grid padding within [0, 64]"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "padding outside [0, 64] on Grid breaks layout or target constraints."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "padding") ?: return@flatMap emptyList()
            when {
                value.isNaN() || value.isInfinite() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid padding is not finite: " + value,
                            "Use a finite padding",
                        ),
                    )
                }

                value < 0.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid padding=" + value + " is below the minimum 0",
                            "Raise padding to at least 0",
                        ),
                    )
                }

                value > 64.0 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Grid padding=" + value + " exceeds the maximum 64",
                            "Lower padding to at most 64",
                        ),
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    }
}

/**
 * Grid columns has type number.
 */
public object DeepGridColumnsTypeRule : DeepRule {
    override val code: String = "deep.grid.columns-type"
    override val title: String = "Grid columns has type number"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect columns on Grid to be number; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Grid").flatMap { ctx ->
            val value = ctx.node.prop("columns") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "number")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Grid columns must be number but is " + DeepCheck.typeName(value),
                        "Change columns to a number value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ComponentInstance component has type text.
 */
public object DeepComponentInstanceComponentTypeRule : DeepRule {
    override val code: String = "deep.component-instance.component-type"
    override val title: String = "ComponentInstance component has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect component on ComponentInstance to be text; other " +
            "types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ComponentInstance").flatMap { ctx ->
            val value = ctx.node.prop("component") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ComponentInstance component must be text but is " + DeepCheck.typeName(value),
                        "Change component to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Conditional condition has type text.
 */
public object DeepConditionalConditionTypeRule : DeepRule {
    override val code: String = "deep.conditional.condition-type"
    override val title: String = "Conditional condition has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String =
        "Backends expect condition on Conditional to be text; other types are " +
            "dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Conditional").flatMap { ctx ->
            val value = ctx.node.prop("condition") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Conditional condition must be text but is " + DeepCheck.typeName(value),
                        "Change condition to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Repeat items has type text.
 */
public object DeepRepeatItemsTypeRule : DeepRule {
    override val code: String = "deep.repeat.items-type"
    override val title: String = "Repeat items has type text"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Backends expect items on Repeat to be text; other types are dropped or coerced."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Repeat").flatMap { ctx ->
            val value = ctx.node.prop("items") ?: return@flatMap emptyList()
            if (!DeepCheck.matchesType(value, "text")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Repeat items must be text but is " + DeepCheck.typeName(value),
                        "Change items to a text value, token or binding",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * opacity within [0, 1] on any node.
 */
public object DeepCommonOpacityRangeRule : DeepRule {
    override val code: String = "deep.common.opacity-range"
    override val title: String = "opacity within [0, 1] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property opacity is only meaningful inside [0, 1]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "opacity") ?: return@flatMap emptyList()
            if (value < 0 || value > 1) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " opacity=" + value + " is outside [0, 1]",
                        "Clamp opacity into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * rotation within [-360, 360] on any node.
 */
public object DeepCommonRotationRangeRule : DeepRule {
    override val code: String = "deep.common.rotation-range"
    override val title: String = "rotation within [-360, 360] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property rotation is only meaningful inside [-360, 360]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "rotation") ?: return@flatMap emptyList()
            if (value < -360 || value > 360) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " rotation=" + value + " is outside [-360, 360]",
                        "Clamp rotation into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * scale within [0.1, 10] on any node.
 */
public object DeepCommonScaleRangeRule : DeepRule {
    override val code: String = "deep.common.scale-range"
    override val title: String = "scale within [0.1, 10] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property scale is only meaningful inside [0.1, 10]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "scale") ?: return@flatMap emptyList()
            if (value < 0.1 || value > 10) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " scale=" + value + " is outside [0.1, 10]",
                        "Clamp scale into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * zIndex within [-100, 100] on any node.
 */
public object DeepCommonZIndexRangeRule : DeepRule {
    override val code: String = "deep.common.z-index-range"
    override val title: String = "zIndex within [-100, 100] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property zIndex is only meaningful inside [-100, 100]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "zIndex") ?: return@flatMap emptyList()
            if (value < -100 || value > 100) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " zIndex=" + value + " is outside [-100, 100]",
                        "Clamp zIndex into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * aspectRatio within [0.1, 10] on any node.
 */
public object DeepCommonAspectRatioRangeRule : DeepRule {
    override val code: String = "deep.common.aspect-ratio-range"
    override val title: String = "aspectRatio within [0.1, 10] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property aspectRatio is only meaningful inside [0.1, 10]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "aspectRatio") ?: return@flatMap emptyList()
            if (value < 0.1 || value > 10) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " aspectRatio=" + value + " is outside [0.1, 10]",
                        "Clamp aspectRatio into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * borderWidth within [0, 16] on any node.
 */
public object DeepCommonBorderWidthRangeRule : DeepRule {
    override val code: String = "deep.common.border-width-range"
    override val title: String = "borderWidth within [0, 16] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property borderWidth is only meaningful inside [0, 16]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "borderWidth") ?: return@flatMap emptyList()
            if (value < 0 || value > 16) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " borderWidth=" + value + " is outside [0, 16]",
                        "Clamp borderWidth into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * shadowRadius within [0, 64] on any node.
 */
public object DeepCommonShadowRadiusRangeRule : DeepRule {
    override val code: String = "deep.common.shadow-radius-range"
    override val title: String = "shadowRadius within [0, 64] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property shadowRadius is only meaningful inside [0, 64]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "shadowRadius") ?: return@flatMap emptyList()
            if (value < 0 || value > 64) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " shadowRadius=" + value + " is outside [0, 64]",
                        "Clamp shadowRadius into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * blurRadius within [0, 64] on any node.
 */
public object DeepCommonBlurRadiusRangeRule : DeepRule {
    override val code: String = "deep.common.blur-radius-range"
    override val title: String = "blurRadius within [0, 64] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property blurRadius is only meaningful inside [0, 64]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "blurRadius") ?: return@flatMap emptyList()
            if (value < 0 || value > 64) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " blurRadius=" + value + " is outside [0, 64]",
                        "Clamp blurRadius into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * minWidth within [0, 4096] on any node.
 */
public object DeepCommonMinWidthRangeRule : DeepRule {
    override val code: String = "deep.common.min-width-range"
    override val title: String = "minWidth within [0, 4096] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property minWidth is only meaningful inside [0, 4096]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "minWidth") ?: return@flatMap emptyList()
            if (value < 0 || value > 4096) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " minWidth=" + value + " is outside [0, 4096]",
                        "Clamp minWidth into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * minHeight within [0, 4096] on any node.
 */
public object DeepCommonMinHeightRangeRule : DeepRule {
    override val code: String = "deep.common.min-height-range"
    override val title: String = "minHeight within [0, 4096] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property minHeight is only meaningful inside [0, 4096]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "minHeight") ?: return@flatMap emptyList()
            if (value < 0 || value > 4096) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " minHeight=" + value + " is outside [0, 4096]",
                        "Clamp minHeight into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * maxWidth within [0, 8192] on any node.
 */
public object DeepCommonMaxWidthRangeRule : DeepRule {
    override val code: String = "deep.common.max-width-range"
    override val title: String = "maxWidth within [0, 8192] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property maxWidth is only meaningful inside [0, 8192]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxWidth") ?: return@flatMap emptyList()
            if (value < 0 || value > 8192) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " maxWidth=" + value + " is outside [0, 8192]",
                        "Clamp maxWidth into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * maxHeight within [0, 8192] on any node.
 */
public object DeepCommonMaxHeightRangeRule : DeepRule {
    override val code: String = "deep.common.max-height-range"
    override val title: String = "maxHeight within [0, 8192] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property maxHeight is only meaningful inside [0, 8192]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "maxHeight") ?: return@flatMap emptyList()
            if (value < 0 || value > 8192) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " maxHeight=" + value + " is outside [0, 8192]",
                        "Clamp maxHeight into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * weight within [0.01, 100] on any node.
 */
public object DeepCommonWeightRangeRule : DeepRule {
    override val code: String = "deep.common.weight-range"
    override val title: String = "weight within [0.01, 100] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property weight is only meaningful inside [0.01, 100]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "weight") ?: return@flatMap emptyList()
            if (value < 0.01 || value > 100) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " weight=" + value + " is outside [0.01, 100]",
                        "Clamp weight into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * flex within [0, 100] on any node.
 */
public object DeepCommonFlexRangeRule : DeepRule {
    override val code: String = "deep.common.flex-range"
    override val title: String = "flex within [0, 100] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property flex is only meaningful inside [0, 100]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "flex") ?: return@flatMap emptyList()
            if (value < 0 || value > 100) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " flex=" + value + " is outside [0, 100]",
                        "Clamp flex into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * order within [-1000, 1000] on any node.
 */
public object DeepCommonOrderRangeRule : DeepRule {
    override val code: String = "deep.common.order-range"
    override val title: String = "order within [-1000, 1000] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property order is only meaningful inside [-1000, 1000]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "order") ?: return@flatMap emptyList()
            if (value < -1000 || value > 1000) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " order=" + value + " is outside [-1000, 1000]",
                        "Clamp order into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * lineClamp within [1, 100] on any node.
 */
public object DeepCommonLineClampRangeRule : DeepRule {
    override val code: String = "deep.common.line-clamp-range"
    override val title: String = "lineClamp within [1, 100] on any node"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "The common property lineClamp is only meaningful inside [1, 100]."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "lineClamp") ?: return@flatMap emptyList()
            if (value < 1 || value > 100) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " lineClamp=" + value + " is outside [1, 100]",
                        "Clamp lineClamp into range",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * visibility is a known value on any node.
 */
public object DeepCommonVisibilityEnumRule : DeepRule {
    override val code: String = "deep.common.visibility-enum"
    override val title: String = "visibility is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown visibility values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "visibility") ?: return@flatMap emptyList()
            val allowed = setOf("visible", "hidden", "gone")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " visibility='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical visibility",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * position is a known value on any node.
 */
public object DeepCommonPositionEnumRule : DeepRule {
    override val code: String = "deep.common.position-enum"
    override val title: String = "position is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown position values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "position") ?: return@flatMap emptyList()
            val allowed = setOf("static", "relative", "absolute", "fixed", "sticky")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " position='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical position",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * overflow is a known value on any node.
 */
public object DeepCommonOverflowEnumRule : DeepRule {
    override val code: String = "deep.common.overflow-enum"
    override val title: String = "overflow is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown overflow values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "overflow") ?: return@flatMap emptyList()
            val allowed = setOf("visible", "hidden", "scroll", "clip")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " overflow='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical overflow",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * pointerEvents is a known value on any node.
 */
public object DeepCommonPointerEventsEnumRule : DeepRule {
    override val code: String = "deep.common.pointer-events-enum"
    override val title: String = "pointerEvents is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown pointerEvents values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "pointerEvents") ?: return@flatMap emptyList()
            val allowed = setOf("auto", "none")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " pointerEvents='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical pointerEvents",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * textDirection is a known value on any node.
 */
public object DeepCommonTextDirectionEnumRule : DeepRule {
    override val code: String = "deep.common.text-direction-enum"
    override val title: String = "textDirection is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown textDirection values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "textDirection") ?: return@flatMap emptyList()
            val allowed = setOf("ltr", "rtl", "auto")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " textDirection='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical textDirection",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * cursor is a known value on any node.
 */
public object DeepCommonCursorEnumRule : DeepRule {
    override val code: String = "deep.common.cursor-enum"
    override val title: String = "cursor is a known value on any node"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.PROP_TYPE
    override val rationale: String = "Unknown cursor values degrade differently per backend."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val value = DeepCheck.text(ctx.node, "cursor") ?: return@flatMap emptyList()
            val allowed = setOf("default", "pointer", "text", "notAllowed", "grab")
            if (value !in allowed) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " cursor='" + value + "' is not one of " + allowed.joinToString(", "),
                        "Use a canonical cursor",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Catalog of 129 prop validation rules.
 */
public object DeepPropRules {
    /**
     * Every rule in this catalog, in declaration order.
     */
    public val all: List<DeepRule> =
        listOf(
            DeepColumnPaddingRangeRule,
            DeepColumnGapRangeRule,
            DeepColumnMarginRangeRule,
            DeepColumnAlignmentEnumRule,
            DeepColumnArrangementEnumRule,
            DeepColumnPaddingTypeRule,
            DeepColumnGapTypeRule,
            DeepRowPaddingRangeRule,
            DeepRowGapRangeRule,
            DeepRowMarginRangeRule,
            DeepRowAlignmentEnumRule,
            DeepRowArrangementEnumRule,
            DeepRowPaddingTypeRule,
            DeepRowGapTypeRule,
            DeepBoxPaddingRangeRule,
            DeepBoxCornerRadiusRangeRule,
            DeepBoxElevationRangeRule,
            DeepBoxAlignmentEnumRule,
            DeepTextFontSizeRangeRule,
            DeepTextLineHeightRangeRule,
            DeepTextLetterSpacingRangeRule,
            DeepTextMaxLinesRangeRule,
            DeepTextFontWeightEnumRule,
            DeepTextTextAlignEnumRule,
            DeepTextOverflowEnumRule,
            DeepTextTextTypeRule,
            DeepTextFontSizeTypeRule,
            DeepTextColorTypeRule,
            DeepButtonHeightRangeRule,
            DeepButtonCornerRadiusRangeRule,
            DeepButtonElevationRangeRule,
            DeepButtonFontSizeRangeRule,
            DeepButtonVariantEnumRule,
            DeepButtonLabelTypeRule,
            DeepButtonEnabledTypeRule,
            DeepImageWidthRangeRule,
            DeepImageHeightRangeRule,
            DeepImageCornerRadiusRangeRule,
            DeepImageContentScaleEnumRule,
            DeepImageSrcTypeRule,
            DeepIconSizeRangeRule,
            DeepIconIconTypeRule,
            DeepIconColorTypeRule,
            DeepTextFieldMaxLengthRangeRule,
            DeepTextFieldFontSizeRangeRule,
            DeepTextFieldCornerRadiusRangeRule,
            DeepTextFieldKeyboardTypeEnumRule,
            DeepTextFieldImeActionEnumRule,
            DeepTextFieldLabelTypeRule,
            DeepTextFieldPlaceholderTypeRule,
            DeepTextFieldEnabledTypeRule,
            DeepSwitchWidthRangeRule,
            DeepSwitchHeightRangeRule,
            DeepSwitchCheckedTypeRule,
            DeepSwitchEnabledTypeRule,
            DeepCheckboxSizeRangeRule,
            DeepCheckboxCheckedTypeRule,
            DeepSliderValueRangeRule,
            DeepSliderStepsRangeRule,
            DeepSliderValueTypeRule,
            DeepSliderMinTypeRule,
            DeepSliderMaxTypeRule,
            DeepCardPaddingRangeRule,
            DeepCardCornerRadiusRangeRule,
            DeepCardElevationRangeRule,
            DeepListGapRangeRule,
            DeepListPaddingRangeRule,
            DeepListOrientationEnumRule,
            DeepListItemHeightRangeRule,
            DeepListItemPaddingRangeRule,
            DeepTopBarHeightRangeRule,
            DeepTopBarElevationRangeRule,
            DeepBottomBarHeightRangeRule,
            DeepBottomBarElevationRangeRule,
            DeepTabsHeightRangeRule,
            DeepTabsScrollableEnumRule,
            DeepChipHeightRangeRule,
            DeepChipCornerRadiusRangeRule,
            DeepChipVariantEnumRule,
            DeepChipSelectedTypeRule,
            DeepFabSizeRangeRule,
            DeepFabElevationRangeRule,
            DeepFabSizeVariantEnumRule,
            DeepDialogCornerRadiusRangeRule,
            DeepDialogPaddingRangeRule,
            DeepDialogMaxWidthRangeRule,
            DeepSpacerWidthRangeRule,
            DeepSpacerHeightRangeRule,
            DeepDividerThicknessRangeRule,
            DeepDividerIndentRangeRule,
            DeepDividerOrientationEnumRule,
            DeepProgressValueRangeRule,
            DeepProgressStrokeWidthRangeRule,
            DeepProgressSizeRangeRule,
            DeepProgressVariantEnumRule,
            DeepAvatarSizeRangeRule,
            DeepAvatarCornerRadiusRangeRule,
            DeepBadgeMaxCountRangeRule,
            DeepScrollPaddingRangeRule,
            DeepScrollOrientationEnumRule,
            DeepGridColumnsRangeRule,
            DeepGridGapRangeRule,
            DeepGridPaddingRangeRule,
            DeepGridColumnsTypeRule,
            DeepComponentInstanceComponentTypeRule,
            DeepConditionalConditionTypeRule,
            DeepRepeatItemsTypeRule,
            DeepCommonOpacityRangeRule,
            DeepCommonRotationRangeRule,
            DeepCommonScaleRangeRule,
            DeepCommonZIndexRangeRule,
            DeepCommonAspectRatioRangeRule,
            DeepCommonBorderWidthRangeRule,
            DeepCommonShadowRadiusRangeRule,
            DeepCommonBlurRadiusRangeRule,
            DeepCommonMinWidthRangeRule,
            DeepCommonMinHeightRangeRule,
            DeepCommonMaxWidthRangeRule,
            DeepCommonMaxHeightRangeRule,
            DeepCommonWeightRangeRule,
            DeepCommonFlexRangeRule,
            DeepCommonOrderRangeRule,
            DeepCommonLineClampRangeRule,
            DeepCommonVisibilityEnumRule,
            DeepCommonPositionEnumRule,
            DeepCommonOverflowEnumRule,
            DeepCommonPointerEventsEnumRule,
            DeepCommonTextDirectionEnumRule,
            DeepCommonCursorEnumRule,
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
