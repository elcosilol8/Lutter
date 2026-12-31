package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Dispatch from node kind to the deepened HTML emitter. */
public object HcDispatch {
    /** Every kind with a deepened HTML emitter, in catalog order. */
    public val kinds: List<String> =
        listOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    /** Specification for a kind, or null when unknown. */
    public fun spec(kind: String): HcKindSpec? =
        when (kind) {
            "Column" -> HcKindColumn.spec
            "Row" -> HcKindRow.spec
            "Box" -> HcKindBox.spec
            "Text" -> HcKindText.spec
            "Button" -> HcKindButton.spec
            "Image" -> HcKindImage.spec
            "Icon" -> HcKindIcon.spec
            "TextField" -> HcKindTextField.spec
            "Switch" -> HcKindSwitch.spec
            "Checkbox" -> HcKindCheckbox.spec
            "Slider" -> HcKindSlider.spec
            "Card" -> HcKindCard.spec
            "List" -> HcKindList.spec
            "ListItem" -> HcKindListItem.spec
            "TopBar" -> HcKindTopBar.spec
            "BottomBar" -> HcKindBottomBar.spec
            "Tabs" -> HcKindTabs.spec
            "Chip" -> HcKindChip.spec
            "Fab" -> HcKindFab.spec
            "Dialog" -> HcKindDialog.spec
            "Spacer" -> HcKindSpacer.spec
            "Divider" -> HcKindDivider.spec
            "Progress" -> HcKindProgress.spec
            "Avatar" -> HcKindAvatar.spec
            "Badge" -> HcKindBadge.spec
            "Scaffold" -> HcKindScaffold.spec
            "Scroll" -> HcKindScroll.spec
            "Grid" -> HcKindGrid.spec
            "ComponentInstance" -> HcKindComponentInstance.spec
            "Conditional" -> HcKindConditional.spec
            "Repeat" -> HcKindRepeat.spec
            else -> null
        }

    /** Renders a node, falling back to a labelled div for unknown kinds. */
    public fun render(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        if (!ctx.mayDescend()) {
            ctx.diagnostic("htmlcss.max-depth at " + node.id.value)
            ctx.loss(
                "htmlcss.max-depth",
                node.kind,
                "Node tree exceeds the maximum render depth; subtree truncated.",
                "error",
            )
            return ctx.indent(indent) + "<div data-truncated=\"true\"></div>"
        }
        ctx.depth++
        try {
            return when (node.kind) {
                "Column" -> HcKindColumn.render(node, ctx, indent)
                "Row" -> HcKindRow.render(node, ctx, indent)
                "Box" -> HcKindBox.render(node, ctx, indent)
                "Text" -> HcKindText.render(node, ctx, indent)
                "Button" -> HcKindButton.render(node, ctx, indent)
                "Image" -> HcKindImage.render(node, ctx, indent)
                "Icon" -> HcKindIcon.render(node, ctx, indent)
                "TextField" -> HcKindTextField.render(node, ctx, indent)
                "Switch" -> HcKindSwitch.render(node, ctx, indent)
                "Checkbox" -> HcKindCheckbox.render(node, ctx, indent)
                "Slider" -> HcKindSlider.render(node, ctx, indent)
                "Card" -> HcKindCard.render(node, ctx, indent)
                "List" -> HcKindList.render(node, ctx, indent)
                "ListItem" -> HcKindListItem.render(node, ctx, indent)
                "TopBar" -> HcKindTopBar.render(node, ctx, indent)
                "BottomBar" -> HcKindBottomBar.render(node, ctx, indent)
                "Tabs" -> HcKindTabs.render(node, ctx, indent)
                "Chip" -> HcKindChip.render(node, ctx, indent)
                "Fab" -> HcKindFab.render(node, ctx, indent)
                "Dialog" -> HcKindDialog.render(node, ctx, indent)
                "Spacer" -> HcKindSpacer.render(node, ctx, indent)
                "Divider" -> HcKindDivider.render(node, ctx, indent)
                "Progress" -> HcKindProgress.render(node, ctx, indent)
                "Avatar" -> HcKindAvatar.render(node, ctx, indent)
                "Badge" -> HcKindBadge.render(node, ctx, indent)
                "Scaffold" -> HcKindScaffold.render(node, ctx, indent)
                "Scroll" -> HcKindScroll.render(node, ctx, indent)
                "Grid" -> HcKindGrid.render(node, ctx, indent)
                "ComponentInstance" -> HcKindComponentInstance.render(node, ctx, indent)
                "Conditional" -> HcKindConditional.render(node, ctx, indent)
                "Repeat" -> HcKindRepeat.render(node, ctx, indent)
                else -> renderUnknown(node, ctx, indent)
            }
        } finally {
            ctx.depth--
        }
    }

    /** Fallback markup for unknown kinds. */
    public fun renderUnknown(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        ctx.diagnostic("htmlcss.unknown-kind " + node.kind)
        ctx.loss(
            "htmlcss.unknown-kind",
            node.kind,
            "Unknown kind " + node.kind + " renders as a generic div.",
        )
        val attrs = HcCommon.attrs(node, ctx) + HcAttr("data-kind", node.kind)
        val inner = HcRender.innerWithText(node, "text", ctx, indent + 1)
        return HcRender.wrap("div", attrs, inner, ctx, indent)
    }

    /** Declared losses for one node. */
    public fun losses(node: MtNode): List<HcLoss> =
        when (node.kind) {
            "Column" -> {
                HcKindColumn.losses(node)
            }

            "Row" -> {
                HcKindRow.losses(node)
            }

            "Box" -> {
                HcKindBox.losses(node)
            }

            "Text" -> {
                HcKindText.losses(node)
            }

            "Button" -> {
                HcKindButton.losses(node)
            }

            "Image" -> {
                HcKindImage.losses(node)
            }

            "Icon" -> {
                HcKindIcon.losses(node)
            }

            "TextField" -> {
                HcKindTextField.losses(node)
            }

            "Switch" -> {
                HcKindSwitch.losses(node)
            }

            "Checkbox" -> {
                HcKindCheckbox.losses(node)
            }

            "Slider" -> {
                HcKindSlider.losses(node)
            }

            "Card" -> {
                HcKindCard.losses(node)
            }

            "List" -> {
                HcKindList.losses(node)
            }

            "ListItem" -> {
                HcKindListItem.losses(node)
            }

            "TopBar" -> {
                HcKindTopBar.losses(node)
            }

            "BottomBar" -> {
                HcKindBottomBar.losses(node)
            }

            "Tabs" -> {
                HcKindTabs.losses(node)
            }

            "Chip" -> {
                HcKindChip.losses(node)
            }

            "Fab" -> {
                HcKindFab.losses(node)
            }

            "Dialog" -> {
                HcKindDialog.losses(node)
            }

            "Spacer" -> {
                HcKindSpacer.losses(node)
            }

            "Divider" -> {
                HcKindDivider.losses(node)
            }

            "Progress" -> {
                HcKindProgress.losses(node)
            }

            "Avatar" -> {
                HcKindAvatar.losses(node)
            }

            "Badge" -> {
                HcKindBadge.losses(node)
            }

            "Scaffold" -> {
                HcKindScaffold.losses(node)
            }

            "Scroll" -> {
                HcKindScroll.losses(node)
            }

            "Grid" -> {
                HcKindGrid.losses(node)
            }

            "ComponentInstance" -> {
                HcKindComponentInstance.losses(node)
            }

            "Conditional" -> {
                HcKindConditional.losses(node)
            }

            "Repeat" -> {
                HcKindRepeat.losses(node)
            }

            else -> {
                listOf(
                    HcLoss(
                        "htmlcss.unknown-kind",
                        node.kind,
                        "Unknown kind " + node.kind + " has no HTML emitter.",
                    ),
                )
            }
        }

    /** Stylesheet rules for every kind. */
    public fun allKindCss(options: HcOptions): String {
        val out = StringBuilder()
        out.append(HcKindColumn.cssRules(options))
        out.append(HcKindRow.cssRules(options))
        out.append(HcKindBox.cssRules(options))
        out.append(HcKindText.cssRules(options))
        out.append(HcKindButton.cssRules(options))
        out.append(HcKindImage.cssRules(options))
        out.append(HcKindIcon.cssRules(options))
        out.append(HcKindTextField.cssRules(options))
        out.append(HcKindSwitch.cssRules(options))
        out.append(HcKindCheckbox.cssRules(options))
        out.append(HcKindSlider.cssRules(options))
        out.append(HcKindCard.cssRules(options))
        out.append(HcKindList.cssRules(options))
        out.append(HcKindListItem.cssRules(options))
        out.append(HcKindTopBar.cssRules(options))
        out.append(HcKindBottomBar.cssRules(options))
        out.append(HcKindTabs.cssRules(options))
        out.append(HcKindChip.cssRules(options))
        out.append(HcKindFab.cssRules(options))
        out.append(HcKindDialog.cssRules(options))
        out.append(HcKindSpacer.cssRules(options))
        out.append(HcKindDivider.cssRules(options))
        out.append(HcKindProgress.cssRules(options))
        out.append(HcKindAvatar.cssRules(options))
        out.append(HcKindBadge.cssRules(options))
        out.append(HcKindScaffold.cssRules(options))
        out.append(HcKindScroll.cssRules(options))
        out.append(HcKindGrid.cssRules(options))
        out.append(HcKindComponentInstance.cssRules(options))
        out.append(HcKindConditional.cssRules(options))
        out.append(HcKindRepeat.cssRules(options))
        return out.toString()
    }
}
