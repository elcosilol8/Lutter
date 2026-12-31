package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Dispatcher routing a node to its deepening emitter by kind.
 */
public object DrwDeepening {
    /**
     * Emits any known kind, declaring a loss for unknown kinds instead
     * of failing generation.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult =
        when (node.kind) {
            "Column" -> {
                DrwColumnEmitter.emit(node, ctx, children)
            }

            "Row" -> {
                DrwRowEmitter.emit(node, ctx, children)
            }

            "Box" -> {
                DrwBoxEmitter.emit(node, ctx, children)
            }

            "Text" -> {
                DrwTextEmitter.emit(node, ctx, children)
            }

            "Button" -> {
                DrwButtonEmitter.emit(node, ctx, children)
            }

            "Image" -> {
                DrwImageEmitter.emit(node, ctx, children)
            }

            "Icon" -> {
                DrwIconEmitter.emit(node, ctx, children)
            }

            "Spacer" -> {
                DrwSpacerEmitter.emit(node, ctx, children)
            }

            "Divider" -> {
                DrwDividerEmitter.emit(node, ctx, children)
            }

            "Progress" -> {
                DrwProgressEmitter.emit(node, ctx, children)
            }

            "Avatar" -> {
                DrwAvatarEmitter.emit(node, ctx, children)
            }

            "Badge" -> {
                DrwBadgeEmitter.emit(node, ctx, children)
            }

            "Conditional" -> {
                DrwConditionalEmitter.emit(node, ctx, children)
            }

            "Repeat" -> {
                DrwRepeatEmitter.emit(node, ctx, children)
            }

            "ComponentInstance" -> {
                DrwComponentInstanceEmitter.emit(node, ctx, children)
            }

            "Switch" -> {
                DrwSwitchEmitter.emit(node, ctx, children)
            }

            "Checkbox" -> {
                DrwCheckboxEmitter.emit(node, ctx, children)
            }

            "Slider" -> {
                DrwSliderEmitter.emit(node, ctx, children)
            }

            "TextField" -> {
                DrwTextFieldEmitter.emit(node, ctx, children)
            }

            "Chip" -> {
                DrwChipEmitter.emit(node, ctx, children)
            }

            "Fab" -> {
                DrwFabEmitter.emit(node, ctx, children)
            }

            "Card" -> {
                DrwCardEmitter.emit(node, ctx, children)
            }

            "List" -> {
                DrwListEmitter.emit(node, ctx, children)
            }

            "ListItem" -> {
                DrwListItemEmitter.emit(node, ctx, children)
            }

            "TopBar" -> {
                DrwTopBarEmitter.emit(node, ctx, children)
            }

            "BottomBar" -> {
                DrwBottomBarEmitter.emit(node, ctx, children)
            }

            "Tabs" -> {
                DrwTabsEmitter.emit(node, ctx, children)
            }

            "Dialog" -> {
                DrwDialogEmitter.emit(node, ctx, children)
            }

            "Scaffold" -> {
                DrwScaffoldEmitter.emit(node, ctx, children)
            }

            "Scroll" -> {
                DrwScrollEmitter.emit(node, ctx, children)
            }

            "Grid" -> {
                DrwGridEmitter.emit(node, ctx, children)
            }

            else -> {
                DrwResult(
                    code = "<div />",
                    losses =
                        listOf(
                            DrwLoss(
                                "reactweb.unknown.kind",
                                node.kind,
                                "kind",
                                DrwLossSeverity.DROPPED,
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
    public fun kinds(): List<String> = DrwCatalog.kinds()

    /**
     * True when the dispatcher knows the kind.
     */
    public fun supports(kind: String): Boolean = kind in kinds()
}
