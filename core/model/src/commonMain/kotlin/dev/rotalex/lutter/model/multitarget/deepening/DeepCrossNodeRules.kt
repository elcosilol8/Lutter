package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument

/**
 * Slider min < max.
 */
public object DeepSliderMinLtMaxRule : DeepRule {
    override val code: String = "deep.slider.min-lt-max"
    override val title: String = "Slider min < max"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Cross-property invariant Slider min < max must hold for coherent rendering."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val left = DeepCheck.number(ctx.node, "min") ?: return@flatMap emptyList()
            val right = DeepCheck.number(ctx.node, "max") ?: return@flatMap emptyList()
            if (!(left < right)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider requires min < max but got " + left + " >= " + right,
                        "Adjust min or max so min < max holds",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider value >= min.
 */
public object DeepSliderValueGteMinRule : DeepRule {
    override val code: String = "deep.slider.value-gte-min"
    override val title: String = "Slider value >= min"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Cross-property invariant Slider value >= min must hold for coherent rendering."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val left = DeepCheck.number(ctx.node, "value") ?: return@flatMap emptyList()
            val right = DeepCheck.number(ctx.node, "min") ?: return@flatMap emptyList()
            if (!(left >= right)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider requires value >= min but got " + left + " < " + right,
                        "Adjust value or min so value >= min holds",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Slider value <= max.
 */
public object DeepSliderValueLteMaxRule : DeepRule {
    override val code: String = "deep.slider.value-lte-max"
    override val title: String = "Slider value <= max"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Cross-property invariant Slider value <= max must hold for coherent rendering."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Slider").flatMap { ctx ->
            val left = DeepCheck.number(ctx.node, "value") ?: return@flatMap emptyList()
            val right = DeepCheck.number(ctx.node, "max") ?: return@flatMap emptyList()
            if (!(left <= right)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Slider requires value <= max but got " + left + " > " + right,
                        "Adjust value or max so value <= max holds",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * ListItem lives inside List.
 */
public object DeepListItemInsideListRule : DeepRule {
    override val code: String = "deep.list-item.inside-list"
    override val title: String = "ListItem lives inside List"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "ListItem outside List loses its layout slot semantics."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "ListItem").flatMap { ctx ->
            if (!ctx.hasAncestor("List")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem is not inside a List",
                        "Move this ListItem under a List",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * TopBar lives inside Scaffold.
 */
public object DeepTopBarInsideScaffoldRule : DeepRule {
    override val code: String = "deep.top-bar.inside-scaffold"
    override val title: String = "TopBar lives inside Scaffold"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "TopBar outside Scaffold loses its layout slot semantics."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "TopBar").flatMap { ctx ->
            if (!ctx.hasAncestor("Scaffold")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TopBar is not inside a Scaffold",
                        "Move this TopBar under a Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * BottomBar lives inside Scaffold.
 */
public object DeepBottomBarInsideScaffoldRule : DeepRule {
    override val code: String = "deep.bottom-bar.inside-scaffold"
    override val title: String = "BottomBar lives inside Scaffold"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "BottomBar outside Scaffold loses its layout slot semantics."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "BottomBar").flatMap { ctx ->
            if (!ctx.hasAncestor("Scaffold")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "BottomBar is not inside a Scaffold",
                        "Move this BottomBar under a Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Fab lives inside Scaffold.
 */
public object DeepFabInsideScaffoldRule : DeepRule {
    override val code: String = "deep.fab.inside-scaffold"
    override val title: String = "Fab lives inside Scaffold"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Fab outside Scaffold loses its layout slot semantics."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Fab").flatMap { ctx ->
            if (!ctx.hasAncestor("Scaffold")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Fab is not inside a Scaffold",
                        "Move this Fab under a Scaffold",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * Dialog does not nest Dialog.
 */
public object DeepDialogNoNestedDialogRule : DeepRule {
    override val code: String = "deep.dialog.no-nested-dialog"
    override val title: String = "Dialog does not nest Dialog"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Nested Dialog inside Dialog breaks focus, routing and back handling."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Dialog").flatMap { ctx ->
            val nested =
                ctx.node.children
                    .flatMap { DeepTree.preorder(it) }
                    .filter { it.kind == "Dialog" }
            nested.map {
                DeepCheck.finding(
                    this,
                    ctx,
                    "Dialog contains nested Dialog '" + it.id.value + "'",
                    "Hoist the inner Dialog out",
                )
            }
        }
}

/**
 * Progress value is a unit fraction.
 */
public object DeepProgressValueUnitValueRule : DeepRule {
    override val code: String = "deep.progress.value-unit-value"
    override val title: String = "Progress value is a unit fraction"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String =
        "Cross-property invariant Progress value is a unit fraction must hold " +
            "for coherent rendering."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.ofKind(document, "Progress").flatMap { ctx ->
            val value = DeepCheck.number(ctx.node, "value") ?: return@flatMap emptyList()
            val indeterminate = DeepCheck.bool(ctx.node, "indeterminate") == true
            if (!indeterminate && (value < 0.0 || value > 1.0)) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Progress value=" + value + " is outside the unit interval",
                        "Normalize value to 0..1",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Scaffold does not nest Scaffold.
 */
public object DeepScaffoldNoNestedScaffoldRule : DeepRule {
    override val code: String = "deep.scaffold.no-nested-scaffold"
    override val title: String = "Scaffold does not nest Scaffold"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Nested Scaffold inside Scaffold breaks focus, routing and back handling."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.ofKind(document, "Scaffold").flatMap { ctx ->
            val nested =
                ctx.node.children
                    .flatMap { DeepTree.preorder(it) }
                    .filter { it.kind == "Scaffold" }
            nested.map {
                DeepCheck.finding(
                    this,
                    ctx,
                    "Scaffold contains nested Scaffold '" + it.id.value + "'",
                    "Hoist the inner Scaffold out",
                )
            }
        }
}

/**
 * width conflicts with fillMaxWidth.
 */
public object DeepConflictWidthFillMaxWidthRule : DeepRule {
    override val code: String = "deep.conflict.width-fill-max-width"
    override val title: String = "width conflicts with fillMaxWidth"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Fixed width fights fillmaxwidth."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).flatMap { ctx ->
            if (ctx.node.hasProp("width") && ctx.node.hasProp("fillMaxWidth")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " sets both width and fillMaxWidth: fixed width fights " +
                            "fillMaxWidth",
                        "Keep only one of width and fillMaxWidth",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * height conflicts with fillMaxHeight.
 */
public object DeepConflictHeightFillMaxHeightRule : DeepRule {
    override val code: String = "deep.conflict.height-fill-max-height"
    override val title: String = "height conflicts with fillMaxHeight"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Fixed height fights fillmaxheight."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).flatMap { ctx ->
            if (ctx.node.hasProp("height") && ctx.node.hasProp("fillMaxHeight")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " sets both height and fillMaxHeight: fixed height fights " +
                            "fillMaxHeight",
                        "Keep only one of height and fillMaxHeight",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * visible conflicts with onClick.
 */
public object DeepConflictVisibleOnClickRule : DeepRule {
    override val code: String = "deep.conflict.visible-on-click"
    override val title: String = "visible conflicts with onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Invisible node still handles clicks."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).flatMap { ctx ->
            val flag = DeepCheck.bool(ctx.node, "visible")
            if (flag == false && ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " has visible=false but declares onClick",
                        "Remove onClick or re-enable the node",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * enabled conflicts with onClick.
 */
public object DeepConflictEnabledOnClickRule : DeepRule {
    override val code: String = "deep.conflict.enabled-on-click"
    override val title: String = "enabled conflicts with onClick"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Disabled node still declares a click handler."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).flatMap { ctx ->
            val flag = DeepCheck.bool(ctx.node, "enabled")
            if (flag == false && ctx.node.hasProp("onClick")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " has enabled=false but declares onClick",
                        "Remove onClick or re-enable the node",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * opacity conflicts with visible.
 */
public object DeepConflictOpacityVisibleRule : DeepRule {
    override val code: String = "deep.conflict.opacity-visible"
    override val title: String = "opacity conflicts with visible"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Opacity and visibility both control presence."

    override fun check(document: MtDocument): List<DeepFinding> =
        DeepCheck.contexts(document).flatMap { ctx ->
            if (ctx.node.hasProp("opacity") && ctx.node.hasProp("visible")) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " sets both opacity and visible: opacity and visibility both control " +
                            "presence",
                        "Keep only one of opacity and visible",
                    ),
                )
            } else {
                emptyList()
            }
        }
}

/**
 * minWidth conflicts with maxWidth.
 */
public object DeepConflictMinWidthMaxWidthRule : DeepRule {
    override val code: String = "deep.conflict.min-width-max-width"
    override val title: String = "minWidth conflicts with maxWidth"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Min and max width must be ordered."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val lo = DeepCheck.number(ctx.node, "minWidth") ?: return@flatMap emptyList()
            val hi = DeepCheck.number(ctx.node, "maxWidth") ?: return@flatMap emptyList()
            if (lo > hi) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " minWidth=" + lo + " exceeds maxWidth=" + hi,
                        "Order minWidth below maxWidth",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * minHeight conflicts with maxHeight.
 */
public object DeepConflictMinHeightMaxHeightRule : DeepRule {
    override val code: String = "deep.conflict.min-height-max-height"
    override val title: String = "minHeight conflicts with maxHeight"
    override val severity: DeepSeverity = DeepSeverity.WARNING
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Min and max height must be ordered."

    override fun check(document: MtDocument): List<DeepFinding> {
        return DeepCheck.contexts(document).flatMap { ctx ->
            val lo = DeepCheck.number(ctx.node, "minHeight") ?: return@flatMap emptyList()
            val hi = DeepCheck.number(ctx.node, "maxHeight") ?: return@flatMap emptyList()
            if (lo > hi) {
                listOf(
                    DeepCheck.finding(
                        this,
                        ctx,
                        ctx.node.kind + " minHeight=" + lo + " exceeds maxHeight=" + hi,
                        "Order minHeight below maxHeight",
                    ),
                )
            } else {
                emptyList()
            }
        }
    }
}

/**
 * Text text values are unique per screen.
 */
public object DeepTextUniqueTextRule : DeepRule {
    override val code: String = "deep.text.unique-text"
    override val title: String = "Text text values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated text on Text usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Text")) {
            val value = DeepCheck.text(ctx.node, "text") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Text text '" + value + "' duplicates " + first.path,
                        "Differentiate the text",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Button label values are unique per screen.
 */
public object DeepButtonUniqueLabelRule : DeepRule {
    override val code: String = "deep.button.unique-label"
    override val title: String = "Button label values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated label on Button usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Button")) {
            val value = DeepCheck.text(ctx.node, "label") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Button label '" + value + "' duplicates " + first.path,
                        "Differentiate the label",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Chip label values are unique per screen.
 */
public object DeepChipUniqueLabelRule : DeepRule {
    override val code: String = "deep.chip.unique-label"
    override val title: String = "Chip label values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated label on Chip usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Chip")) {
            val value = DeepCheck.text(ctx.node, "label") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Chip label '" + value + "' duplicates " + first.path,
                        "Differentiate the label",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * ListItem title values are unique per screen.
 */
public object DeepListItemUniqueTitleRule : DeepRule {
    override val code: String = "deep.list-item.unique-title"
    override val title: String = "ListItem title values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated title on ListItem usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "ListItem")) {
            val value = DeepCheck.text(ctx.node, "title") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "ListItem title '" + value + "' duplicates " + first.path,
                        "Differentiate the title",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Tabs label values are unique per screen.
 */
public object DeepTabsUniqueLabelRule : DeepRule {
    override val code: String = "deep.tabs.unique-label"
    override val title: String = "Tabs label values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated label on Tabs usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Tabs")) {
            val value = DeepCheck.text(ctx.node, "label") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Tabs label '" + value + "' duplicates " + first.path,
                        "Differentiate the label",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Image src values are unique per screen.
 */
public object DeepImageUniqueSrcRule : DeepRule {
    override val code: String = "deep.image.unique-src"
    override val title: String = "Image src values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated src on Image usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Image")) {
            val value = DeepCheck.text(ctx.node, "src") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Image src '" + value + "' duplicates " + first.path,
                        "Differentiate the src",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Icon icon values are unique per screen.
 */
public object DeepIconUniqueIconRule : DeepRule {
    override val code: String = "deep.icon.unique-icon"
    override val title: String = "Icon icon values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated icon on Icon usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "Icon")) {
            val value = DeepCheck.text(ctx.node, "icon") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "Icon icon '" + value + "' duplicates " + first.path,
                        "Differentiate the icon",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * TextField label values are unique per screen.
 */
public object DeepTextFieldUniqueLabelRule : DeepRule {
    override val code: String = "deep.text-field.unique-label"
    override val title: String = "TextField label values are unique per screen"
    override val severity: DeepSeverity = DeepSeverity.INFO
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicated label on TextField usually means copy-paste leftovers."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableMapOf<String, DeepNodeContext>()
        val out = mutableListOf<DeepFinding>()
        for (ctx in DeepCheck.ofKind(document, "TextField")) {
            val value = DeepCheck.text(ctx.node, "label") ?: continue
            val key = (ctx.screenId?.value ?: "") + "|" + value.lowercase()
            val first = seen[key]
            if (first != null) {
                out.add(
                    DeepCheck.finding(
                        this,
                        ctx,
                        "TextField label '" + value + "' duplicates " + first.path,
                        "Differentiate the label",
                    ),
                )
            } else {
                seen[key] = ctx
            }
        }
        return out
    }
}

/**
 * Screen routes are unique.
 */
public object DeepScreenRouteUniqueRule : DeepRule {
    override val code: String = "deep.screen.route-unique"
    override val title: String = "Screen routes are unique"
    override val severity: DeepSeverity = DeepSeverity.ERROR
    override val category: DeepRuleCategory = DeepRuleCategory.CROSS_NODE
    override val rationale: String = "Duplicate routes make navigation ambiguous."

    override fun check(document: MtDocument): List<DeepFinding> {
        val seen = mutableSetOf<String>()
        val out = mutableListOf<DeepFinding>()
        for (screen in document.screens) {
            if (screen.route.isEmpty()) continue
            if (!seen.add(screen.route)) {
                out.add(
                    DeepCheck.documentFinding(
                        this,
                        "Route '" + screen.route + "' is used by more than one screen",
                        "Give each screen its own route",
                    ),
                )
            }
        }
        return out
    }
}

/**
 * Catalog of 26 crossnode validation rules.
 */
public object DeepCrossNodeRules {
    /**
     * Every rule in this catalog, in declaration order.
     */
    public val all: List<DeepRule> =
        listOf(
            DeepSliderMinLtMaxRule,
            DeepSliderValueGteMinRule,
            DeepSliderValueLteMaxRule,
            DeepListItemInsideListRule,
            DeepTopBarInsideScaffoldRule,
            DeepBottomBarInsideScaffoldRule,
            DeepFabInsideScaffoldRule,
            DeepDialogNoNestedDialogRule,
            DeepProgressValueUnitValueRule,
            DeepScaffoldNoNestedScaffoldRule,
            DeepConflictWidthFillMaxWidthRule,
            DeepConflictHeightFillMaxHeightRule,
            DeepConflictVisibleOnClickRule,
            DeepConflictEnabledOnClickRule,
            DeepConflictOpacityVisibleRule,
            DeepConflictMinWidthMaxWidthRule,
            DeepConflictMinHeightMaxHeightRule,
            DeepTextUniqueTextRule,
            DeepButtonUniqueLabelRule,
            DeepChipUniqueLabelRule,
            DeepListItemUniqueTitleRule,
            DeepTabsUniqueLabelRule,
            DeepImageUniqueSrcRule,
            DeepIconUniqueIconRule,
            DeepTextFieldUniqueLabelRule,
            DeepScreenRouteUniqueRule,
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
