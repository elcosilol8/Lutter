package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Dispatch from node kind to the deepened SwiftUI emitter. */
public object SwDispatch {
    /** Every kind with a deepened SwiftUI emitter, in catalog order. */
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
    public fun spec(kind: String): SwKindSpec? =
        when (kind) {
            "Column" -> SwKindColumn.spec
            "Row" -> SwKindRow.spec
            "Box" -> SwKindBox.spec
            "Text" -> SwKindText.spec
            "Button" -> SwKindButton.spec
            "Image" -> SwKindImage.spec
            "Icon" -> SwKindIcon.spec
            "TextField" -> SwKindTextField.spec
            "Switch" -> SwKindSwitch.spec
            "Checkbox" -> SwKindCheckbox.spec
            "Slider" -> SwKindSlider.spec
            "Card" -> SwKindCard.spec
            "List" -> SwKindList.spec
            "ListItem" -> SwKindListItem.spec
            "TopBar" -> SwKindTopBar.spec
            "BottomBar" -> SwKindBottomBar.spec
            "Tabs" -> SwKindTabs.spec
            "Chip" -> SwKindChip.spec
            "Fab" -> SwKindFab.spec
            "Dialog" -> SwKindDialog.spec
            "Spacer" -> SwKindSpacer.spec
            "Divider" -> SwKindDivider.spec
            "Progress" -> SwKindProgress.spec
            "Avatar" -> SwKindAvatar.spec
            "Badge" -> SwKindBadge.spec
            "Scaffold" -> SwKindScaffold.spec
            "Scroll" -> SwKindScroll.spec
            "Grid" -> SwKindGrid.spec
            "ComponentInstance" -> SwKindComponentInstance.spec
            "Conditional" -> SwKindConditional.spec
            "Repeat" -> SwKindRepeat.spec
            else -> null
        }

    /** Renders a node, falling back to EmptyView for unknown kinds. */
    public fun render(
        node: MtNode,
        ctx: SwContext,
        indent: Int,
    ): String {
        if (!ctx.mayDescend()) {
            ctx.diagnostic("swiftui.max-depth at " + node.id.value)
            ctx.loss(
                "swiftui.max-depth",
                node.kind,
                "Node tree exceeds the maximum render depth; subtree truncated.",
                "error",
            )
            return ctx.indent(indent) + "EmptyView()"
        }
        ctx.depth++
        try {
            return when (node.kind) {
                "Column" -> SwKindColumn.render(node, ctx, indent)
                "Row" -> SwKindRow.render(node, ctx, indent)
                "Box" -> SwKindBox.render(node, ctx, indent)
                "Text" -> SwKindText.render(node, ctx, indent)
                "Button" -> SwKindButton.render(node, ctx, indent)
                "Image" -> SwKindImage.render(node, ctx, indent)
                "Icon" -> SwKindIcon.render(node, ctx, indent)
                "TextField" -> SwKindTextField.render(node, ctx, indent)
                "Switch" -> SwKindSwitch.render(node, ctx, indent)
                "Checkbox" -> SwKindCheckbox.render(node, ctx, indent)
                "Slider" -> SwKindSlider.render(node, ctx, indent)
                "Card" -> SwKindCard.render(node, ctx, indent)
                "List" -> SwKindList.render(node, ctx, indent)
                "ListItem" -> SwKindListItem.render(node, ctx, indent)
                "TopBar" -> SwKindTopBar.render(node, ctx, indent)
                "BottomBar" -> SwKindBottomBar.render(node, ctx, indent)
                "Tabs" -> SwKindTabs.render(node, ctx, indent)
                "Chip" -> SwKindChip.render(node, ctx, indent)
                "Fab" -> SwKindFab.render(node, ctx, indent)
                "Dialog" -> SwKindDialog.render(node, ctx, indent)
                "Spacer" -> SwKindSpacer.render(node, ctx, indent)
                "Divider" -> SwKindDivider.render(node, ctx, indent)
                "Progress" -> SwKindProgress.render(node, ctx, indent)
                "Avatar" -> SwKindAvatar.render(node, ctx, indent)
                "Badge" -> SwKindBadge.render(node, ctx, indent)
                "Scaffold" -> SwKindScaffold.render(node, ctx, indent)
                "Scroll" -> SwKindScroll.render(node, ctx, indent)
                "Grid" -> SwKindGrid.render(node, ctx, indent)
                "ComponentInstance" -> SwKindComponentInstance.render(node, ctx, indent)
                "Conditional" -> SwKindConditional.render(node, ctx, indent)
                "Repeat" -> SwKindRepeat.render(node, ctx, indent)
                else -> renderUnknown(node, ctx, indent)
            }
        } finally {
            ctx.depth--
        }
    }

    /** Fallback view for unknown kinds. */
    public fun renderUnknown(
        node: MtNode,
        ctx: SwContext,
        indent: Int,
    ): String {
        ctx.diagnostic("swiftui.unknown-kind " + node.kind)
        ctx.loss(
            "swiftui.unknown-kind",
            node.kind,
            "Unknown kind " + node.kind + " renders as EmptyView.",
        )
        val text = SwProps.text(node, "text")
        return if (text.isNotBlank()) {
            ctx.indent(indent) + "Text(" + SwNames.stringLiteral(text) + ")"
        } else {
            ctx.indent(indent) + "EmptyView()"
        }
    }

    /** Declared losses for one node. */
    public fun losses(node: MtNode): List<SwLoss> =
        when (node.kind) {
            "Column" -> {
                SwKindColumn.losses(node)
            }

            "Row" -> {
                SwKindRow.losses(node)
            }

            "Box" -> {
                SwKindBox.losses(node)
            }

            "Text" -> {
                SwKindText.losses(node)
            }

            "Button" -> {
                SwKindButton.losses(node)
            }

            "Image" -> {
                SwKindImage.losses(node)
            }

            "Icon" -> {
                SwKindIcon.losses(node)
            }

            "TextField" -> {
                SwKindTextField.losses(node)
            }

            "Switch" -> {
                SwKindSwitch.losses(node)
            }

            "Checkbox" -> {
                SwKindCheckbox.losses(node)
            }

            "Slider" -> {
                SwKindSlider.losses(node)
            }

            "Card" -> {
                SwKindCard.losses(node)
            }

            "List" -> {
                SwKindList.losses(node)
            }

            "ListItem" -> {
                SwKindListItem.losses(node)
            }

            "TopBar" -> {
                SwKindTopBar.losses(node)
            }

            "BottomBar" -> {
                SwKindBottomBar.losses(node)
            }

            "Tabs" -> {
                SwKindTabs.losses(node)
            }

            "Chip" -> {
                SwKindChip.losses(node)
            }

            "Fab" -> {
                SwKindFab.losses(node)
            }

            "Dialog" -> {
                SwKindDialog.losses(node)
            }

            "Spacer" -> {
                SwKindSpacer.losses(node)
            }

            "Divider" -> {
                SwKindDivider.losses(node)
            }

            "Progress" -> {
                SwKindProgress.losses(node)
            }

            "Avatar" -> {
                SwKindAvatar.losses(node)
            }

            "Badge" -> {
                SwKindBadge.losses(node)
            }

            "Scaffold" -> {
                SwKindScaffold.losses(node)
            }

            "Scroll" -> {
                SwKindScroll.losses(node)
            }

            "Grid" -> {
                SwKindGrid.losses(node)
            }

            "ComponentInstance" -> {
                SwKindComponentInstance.losses(node)
            }

            "Conditional" -> {
                SwKindConditional.losses(node)
            }

            "Repeat" -> {
                SwKindRepeat.losses(node)
            }

            else -> {
                listOf(
                    SwLoss(
                        "swiftui.unknown-kind",
                        node.kind,
                        "Unknown kind " + node.kind + " has no SwiftUI emitter.",
                    ),
                )
            }
        }
}
