package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Dispatcher routing a node to its deepening emitter by kind.
 */
public object DrnDeepening {
    /**
     * Emits any known kind, declaring a loss for unknown kinds instead
     * of failing generation.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult =
        when (node.kind) {
            "Column" -> {
                DrnColumnEmitter.emit(node, ctx, children)
            }

            "Row" -> {
                DrnRowEmitter.emit(node, ctx, children)
            }

            "Box" -> {
                DrnBoxEmitter.emit(node, ctx, children)
            }

            "Text" -> {
                DrnTextEmitter.emit(node, ctx, children)
            }

            "Button" -> {
                DrnButtonEmitter.emit(node, ctx, children)
            }

            "Image" -> {
                DrnImageEmitter.emit(node, ctx, children)
            }

            "Icon" -> {
                DrnIconEmitter.emit(node, ctx, children)
            }

            "Spacer" -> {
                DrnSpacerEmitter.emit(node, ctx, children)
            }

            "Divider" -> {
                DrnDividerEmitter.emit(node, ctx, children)
            }

            "Progress" -> {
                DrnProgressEmitter.emit(node, ctx, children)
            }

            "Avatar" -> {
                DrnAvatarEmitter.emit(node, ctx, children)
            }

            "Badge" -> {
                DrnBadgeEmitter.emit(node, ctx, children)
            }

            "Conditional" -> {
                DrnConditionalEmitter.emit(node, ctx, children)
            }

            "Repeat" -> {
                DrnRepeatEmitter.emit(node, ctx, children)
            }

            "ComponentInstance" -> {
                DrnComponentInstanceEmitter.emit(node, ctx, children)
            }

            "Switch" -> {
                DrnSwitchEmitter.emit(node, ctx, children)
            }

            "Checkbox" -> {
                DrnCheckboxEmitter.emit(node, ctx, children)
            }

            "Slider" -> {
                DrnSliderEmitter.emit(node, ctx, children)
            }

            "TextField" -> {
                DrnTextFieldEmitter.emit(node, ctx, children)
            }

            "Chip" -> {
                DrnChipEmitter.emit(node, ctx, children)
            }

            "Fab" -> {
                DrnFabEmitter.emit(node, ctx, children)
            }

            "Card" -> {
                DrnCardEmitter.emit(node, ctx, children)
            }

            "List" -> {
                DrnListEmitter.emit(node, ctx, children)
            }

            "ListItem" -> {
                DrnListItemEmitter.emit(node, ctx, children)
            }

            "TopBar" -> {
                DrnTopBarEmitter.emit(node, ctx, children)
            }

            "BottomBar" -> {
                DrnBottomBarEmitter.emit(node, ctx, children)
            }

            "Tabs" -> {
                DrnTabsEmitter.emit(node, ctx, children)
            }

            "Dialog" -> {
                DrnDialogEmitter.emit(node, ctx, children)
            }

            "Scaffold" -> {
                DrnScaffoldEmitter.emit(node, ctx, children)
            }

            "Scroll" -> {
                DrnScrollEmitter.emit(node, ctx, children)
            }

            "Grid" -> {
                DrnGridEmitter.emit(node, ctx, children)
            }

            else -> {
                DrnResult(
                    code = "<View />",
                    losses =
                        listOf(
                            DrnLoss(
                                "reactnative.unknown.kind",
                                node.kind,
                                "kind",
                                DrnLossSeverity.DROPPED,
                                "unknown component kind",
                                "register an emitter or replace the node",
                            ),
                        ),
                    widgetName = node.kind,
                )
            }
        }

    /**
     * Every kind the dispatcher can emit.
     */
    public fun kinds(): List<String> = DrnCatalog.kinds()

    /**
     * True when the dispatcher knows the kind.
     */
    public fun supports(kind: String): Boolean = kind in kinds()
}
