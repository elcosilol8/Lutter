package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Button touch target at least 48dp.
 */
public object DeepButtonTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.button-touch-target"
    override val title: String = "Button touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Image has an accessibility label.
 */
public object DeepImageAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.image-label"
    override val title: String = "Image has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Image through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Image").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Image contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Image purpose",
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
 * Icon has an accessibility label.
 */
public object DeepIconAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.icon-label"
    override val title: String = "Icon has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Icon through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Icon").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Icon contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Icon purpose",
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
 * Switch has an accessibility label.
 */
public object DeepSwitchAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.switch-label"
    override val title: String = "Switch has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Switch through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Switch contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Switch purpose",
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
 * Switch touch target at least 48dp.
 */
public object DeepSwitchTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.switch-touch-target"
    override val title: String = "Switch touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Switch").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Switch touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Checkbox has an accessibility label.
 */
public object DeepCheckboxAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.checkbox-label"
    override val title: String = "Checkbox has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Checkbox through contentDescription; without " +
            "it the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox has no contentDescription for screen " +
                                "readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Checkbox contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Checkbox purpose",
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
 * Checkbox touch target at least 48dp.
 */
public object DeepCheckboxTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.checkbox-touch-target"
    override val title: String = "Checkbox touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Checkbox").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Checkbox touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider has an accessibility label.
 */
public object DeepSliderAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.slider-label"
    override val title: String = "Slider has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Slider through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Slider contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Slider purpose",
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
 * ListItem touch target at least 48dp.
 */
public object DeepListItemTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.list-item-touch-target"
    override val title: String = "ListItem touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip touch target at least 48dp.
 */
public object DeepChipTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.chip-touch-target"
    override val title: String = "Chip touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Fab has an accessibility label.
 */
public object DeepFabAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.fab-label"
    override val title: String = "Fab has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Fab through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Fab contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Fab purpose",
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
 * Fab touch target at least 48dp.
 */
public object DeepFabTouchTargetRule : DeepRule {
    override val code: String = "deep.a11y.fab-touch-target"
    override val title: String = "Fab touch target at least 48dp"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "Touch targets below 48dp fail platform accessibility guidance."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            val height = DeepCheck.number(ctx.node, "height")
            val size = DeepCheck.number(ctx.node, "size")
            val effective = height ?: size ?: return@flatMap emptyList()
            if (effective < 48.0) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab touch target is " + effective + "dp, below 48dp",
                        "Raise height or size to at least 48",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Progress has an accessibility label.
 */
public object DeepProgressAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.progress-label"
    override val title: String = "Progress has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Progress through contentDescription; without " +
            "it the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress has no contentDescription for screen " +
                                "readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Progress contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Progress purpose",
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
 * Avatar has an accessibility label.
 */
public object DeepAvatarAccessibilityLabelRule : DeepRule {
    override val code: String = "deep.a11y.avatar-label"
    override val title: String = "Avatar has an accessibility label"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String =
        "Screen readers announce Avatar through contentDescription; without it " +
            "the node is unnamed."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Avatar").flatMap { ctx ->
            val label = DeepCheck.text(ctx.node, "contentDescription")
            val decorative = DeepCheck.bool(ctx.node, "decorative") == true
            when {
                decorative -> {
                    emptyList()
                }

                label.isNullOrBlank() -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar has no contentDescription for screen readers",
                            "Set contentDescription or mark decorative",
                        ),
                    )
                }

                label.length < 3 -> {
                    listOf(
                        DeepCheck.finding(
                            this,
                            ctx,
                            "Avatar contentDescription '" + label + "' is too short to be descriptive",
                            "Describe the Avatar purpose",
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
 * Text color contrast at least 4.5.
 */
public object DeepTextContrastRule : DeepRule {
    override val code: String = "deep.a11y.text-contrast"
    override val title: String = "Text color contrast at least 4.5"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "WCAG AA requires a 4.5 contrast ratio for normal text."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Text").flatMap { ctx ->
            val fg = (ctx.node.prop("color") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val bg = (ctx.node.prop("background") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val ratio = DeepCheck.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text contrast ratio " + (ratio * 100).toInt() / 100.0 + " is below WCAG AA 4.5",
                        "Darken the text or lighten the background",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Button color contrast at least 4.5.
 */
public object DeepButtonContrastRule : DeepRule {
    override val code: String = "deep.a11y.button-contrast"
    override val title: String = "Button color contrast at least 4.5"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "WCAG AA requires a 4.5 contrast ratio for normal text."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Button").flatMap { ctx ->
            val fg = (ctx.node.prop("color") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val bg = (ctx.node.prop("background") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val ratio = DeepCheck.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button contrast ratio " + (ratio * 100).toInt() / 100.0 + " is below WCAG AA 4.5",
                        "Darken the text or lighten the background",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Chip color contrast at least 4.5.
 */
public object DeepChipContrastRule : DeepRule {
    override val code: String = "deep.a11y.chip-contrast"
    override val title: String = "Chip color contrast at least 4.5"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "WCAG AA requires a 4.5 contrast ratio for normal text."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Chip").flatMap { ctx ->
            val fg = (ctx.node.prop("color") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val bg = (ctx.node.prop("background") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val ratio = DeepCheck.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip contrast ratio " + (ratio * 100).toInt() / 100.0 + " is below WCAG AA 4.5",
                        "Darken the text or lighten the background",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ListItem color contrast at least 4.5.
 */
public object DeepListItemContrastRule : DeepRule {
    override val code: String = "deep.a11y.list-item-contrast"
    override val title: String = "ListItem color contrast at least 4.5"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "WCAG AA requires a 4.5 contrast ratio for normal text."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            val fg = (ctx.node.prop("color") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val bg = (ctx.node.prop("background") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val ratio = DeepCheck.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem contrast ratio " + (ratio * 100).toInt() / 100.0 + " is below WCAG AA 4.5",
                        "Darken the text or lighten the background",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * TopBar color contrast at least 4.5.
 */
public object DeepTopBarContrastRule : DeepRule {
    override val code: String = "deep.a11y.top-bar-contrast"
    override val title: String = "TopBar color contrast at least 4.5"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.ACCESSIBILITY
    override val rationale: String = "WCAG AA requires a 4.5 contrast ratio for normal text."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            val fg = (ctx.node.prop("color") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val bg = (ctx.node.prop("background") as? MtValue.Color)?.argb ?: return@flatMap emptyList()
            val ratio = DeepCheck.contrastRatio(fg, bg)
            if (ratio < 4.5) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar contrast ratio " + (ratio * 100).toInt() / 100.0 + " is below WCAG AA 4.5",
                        "Darken the text or lighten the background",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Catalog of 19 accessibility validation rules.
 */
public object DeepAccessibilityRules {
    /**
     * Every rule in this catalog, in declaration order.
     */
    public val all: List<DeepRule> =
        listOf(
            DeepButtonTouchTargetRule,
            DeepImageAccessibilityLabelRule,
            DeepIconAccessibilityLabelRule,
            DeepSwitchAccessibilityLabelRule,
            DeepSwitchTouchTargetRule,
            DeepCheckboxAccessibilityLabelRule,
            DeepCheckboxTouchTargetRule,
            DeepSliderAccessibilityLabelRule,
            DeepListItemTouchTargetRule,
            DeepChipTouchTargetRule,
            DeepFabAccessibilityLabelRule,
            DeepFabTouchTargetRule,
            DeepProgressAccessibilityLabelRule,
            DeepAvatarAccessibilityLabelRule,
            DeepTextContrastRule,
            DeepButtonContrastRule,
            DeepChipContrastRule,
            DeepListItemContrastRule,
            DeepTopBarContrastRule,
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
