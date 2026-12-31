package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.model.multitarget.mapValues

/**
 * Named predicate library for common IR queries.
 */
public object DeepPredicates {
    /**
     * Nodes of kind Column.
     */
    public val isColumn: DeepPredicate = DeepPredicate.KindIs("Column")

    /**
     * Nodes of kind Row.
     */
    public val isRow: DeepPredicate = DeepPredicate.KindIs("Row")

    /**
     * Nodes of kind Box.
     */
    public val isBox: DeepPredicate = DeepPredicate.KindIs("Box")

    /**
     * Nodes of kind Text.
     */
    public val isText: DeepPredicate = DeepPredicate.KindIs("Text")

    /**
     * Nodes of kind Button.
     */
    public val isButton: DeepPredicate = DeepPredicate.KindIs("Button")

    /**
     * Nodes of kind Image.
     */
    public val isImage: DeepPredicate = DeepPredicate.KindIs("Image")

    /**
     * Nodes of kind Icon.
     */
    public val isIcon: DeepPredicate = DeepPredicate.KindIs("Icon")

    /**
     * Nodes of kind TextField.
     */
    public val isTextField: DeepPredicate = DeepPredicate.KindIs("TextField")

    /**
     * Nodes of kind Switch.
     */
    public val isSwitch: DeepPredicate = DeepPredicate.KindIs("Switch")

    /**
     * Nodes of kind Checkbox.
     */
    public val isCheckbox: DeepPredicate = DeepPredicate.KindIs("Checkbox")

    /**
     * Nodes of kind Slider.
     */
    public val isSlider: DeepPredicate = DeepPredicate.KindIs("Slider")

    /**
     * Nodes of kind Card.
     */
    public val isCard: DeepPredicate = DeepPredicate.KindIs("Card")

    /**
     * Nodes of kind List.
     */
    public val isList: DeepPredicate = DeepPredicate.KindIs("List")

    /**
     * Nodes of kind ListItem.
     */
    public val isListItem: DeepPredicate = DeepPredicate.KindIs("ListItem")

    /**
     * Nodes of kind TopBar.
     */
    public val isTopBar: DeepPredicate = DeepPredicate.KindIs("TopBar")

    /**
     * Nodes of kind BottomBar.
     */
    public val isBottomBar: DeepPredicate = DeepPredicate.KindIs("BottomBar")

    /**
     * Nodes of kind Tabs.
     */
    public val isTabs: DeepPredicate = DeepPredicate.KindIs("Tabs")

    /**
     * Nodes of kind Chip.
     */
    public val isChip: DeepPredicate = DeepPredicate.KindIs("Chip")

    /**
     * Nodes of kind Fab.
     */
    public val isFab: DeepPredicate = DeepPredicate.KindIs("Fab")

    /**
     * Nodes of kind Dialog.
     */
    public val isDialog: DeepPredicate = DeepPredicate.KindIs("Dialog")

    /**
     * Nodes of kind Spacer.
     */
    public val isSpacer: DeepPredicate = DeepPredicate.KindIs("Spacer")

    /**
     * Nodes of kind Divider.
     */
    public val isDivider: DeepPredicate = DeepPredicate.KindIs("Divider")

    /**
     * Nodes of kind Progress.
     */
    public val isProgress: DeepPredicate = DeepPredicate.KindIs("Progress")

    /**
     * Nodes of kind Avatar.
     */
    public val isAvatar: DeepPredicate = DeepPredicate.KindIs("Avatar")

    /**
     * Nodes of kind Badge.
     */
    public val isBadge: DeepPredicate = DeepPredicate.KindIs("Badge")

    /**
     * Nodes of kind Scaffold.
     */
    public val isScaffold: DeepPredicate = DeepPredicate.KindIs("Scaffold")

    /**
     * Nodes of kind Scroll.
     */
    public val isScroll: DeepPredicate = DeepPredicate.KindIs("Scroll")

    /**
     * Nodes of kind Grid.
     */
    public val isGrid: DeepPredicate = DeepPredicate.KindIs("Grid")

    /**
     * Nodes of kind ComponentInstance.
     */
    public val isComponentInstance: DeepPredicate = DeepPredicate.KindIs("ComponentInstance")

    /**
     * Nodes of kind Conditional.
     */
    public val isConditional: DeepPredicate = DeepPredicate.KindIs("Conditional")

    /**
     * Nodes of kind Repeat.
     */
    public val isRepeat: DeepPredicate = DeepPredicate.KindIs("Repeat")

    /**
     * Layout containers.
     */
    public val isContainer: DeepPredicate =
        DeepPredicate.KindIn(
            setOf(
                "Column",
                "Row",
                "Box",
                "Card",
                "List",
                "Grid",
                "Scroll",
                "Scaffold",
            ),
        )

    /**
     * Interactive controls.
     */
    public val isInteractive: DeepPredicate =
        DeepPredicate.KindIn(
            setOf(
                "Button",
                "TextField",
                "Switch",
                "Checkbox",
                "Slider",
                "Chip",
                "Fab",
                "ListItem",
            ),
        )

    /**
     * Text-bearing nodes.
     */
    public val isTextual: DeepPredicate = DeepPredicate.KindIn(setOf("Text", "Button", "Chip", "ListItem", "TopBar"))

    /**
     * Media nodes.
     */
    public val isMedia: DeepPredicate = DeepPredicate.KindIn(setOf("Image", "Icon", "Avatar"))

    /**
     * Overlay nodes.
     */
    public val isOverlay: DeepPredicate = DeepPredicate.KindIn(setOf("Dialog", "Fab", "Badge"))

    /**
     * Navigation nodes.
     */
    public val isNavigation: DeepPredicate = DeepPredicate.KindIn(setOf("TopBar", "BottomBar", "Tabs", "Fab"))

    /**
     * Input controls.
     */
    public val isInput: DeepPredicate = DeepPredicate.KindIn(setOf("TextField", "Switch", "Checkbox", "Slider"))

    /**
     * Decorative nodes.
     */
    public val isDecorative: DeepPredicate = DeepPredicate.KindIn(setOf("Spacer", "Divider", "Badge"))

    /**
     * Nodes declaring a click handler.
     */
    public val hasOnClick: DeepPredicate = DeepPredicate.PropCompare("onClick", DeepCompareOp.EXISTS, null)

    /**
     * Nodes with a label.
     */
    public val hasLabel: DeepPredicate = DeepPredicate.PropCompare("label", DeepCompareOp.EXISTS, null)

    /**
     * Nodes with a content description.
     */
    public val hasContentDescription: DeepPredicate =
        DeepPredicate.PropCompare(
            "contentDescription",
            DeepCompareOp.EXISTS,
            null,
        )

    /**
     * Explicitly disabled nodes.
     */
    public val isDisabled: DeepPredicate = DeepPredicate.PropCompare("enabled", DeepCompareOp.EQ, MtValue.Bool(false))

    /**
     * Explicitly invisible nodes.
     */
    public val isHidden: DeepPredicate = DeepPredicate.PropCompare("visible", DeepCompareOp.EQ, MtValue.Bool(false))

    /**
     * Checked toggle nodes.
     */
    public val isChecked: DeepPredicate = DeepPredicate.PropCompare("checked", DeepCompareOp.EQ, MtValue.Bool(true))

    /**
     * Nodes filling max width.
     */
    public val fillsWidth: DeepPredicate =
        DeepPredicate.PropCompare(
            "fillMaxWidth",
            DeepCompareOp.EQ,
            MtValue.Bool(true),
        )

    /**
     * Nodes filling max height.
     */
    public val fillsHeight: DeepPredicate =
        DeepPredicate.PropCompare(
            "fillMaxHeight",
            DeepCompareOp.EQ,
            MtValue.Bool(true),
        )

    /**
     * Nodes with a background.
     */
    public val hasBackground: DeepPredicate = DeepPredicate.PropCompare("background", DeepCompareOp.EXISTS, null)

    /**
     * Nodes whose color comes from a token.
     */
    public val hasTokenColor: DeepPredicate = DeepPredicate.PropTypeIs("color", "token reference")

    /**
     * Nodes whose text is bound to state.
     */
    public val hasBoundText: DeepPredicate = DeepPredicate.PropTypeIs("text", "binding")

    /**
     * Text at 20sp or larger.
     */
    public val largeText: DeepPredicate =
        DeepPredicate.And(
            listOf(
                DeepPredicate.KindIs("Text"),
                DeepPredicate.PropCompare("fontSize", DeepCompareOp.GTE, MtValue.Number(20.0)),
            ),
        )

    /**
     * Text below 12sp.
     */
    public val smallText: DeepPredicate =
        DeepPredicate.And(
            listOf(
                DeepPredicate.KindIs("Text"),
                DeepPredicate.PropCompare("fontSize", DeepCompareOp.LT, MtValue.Number(12.0)),
            ),
        )

    /**
     * Nodes deeper than six levels.
     */
    public val deepNode: DeepPredicate = DeepPredicate.DepthCompare(DeepCompareOp.GT, 6)

    /**
     * Nodes within two levels of a root.
     */
    public val shallowNode: DeepPredicate = DeepPredicate.DepthCompare(DeepCompareOp.LTE, 2)

    /**
     * Containers with more than eight children.
     */
    public val manyChildren: DeepPredicate = DeepPredicate.ChildCountCompare(DeepCompareOp.GT, 8)

    /**
     * Containers with exactly one child.
     */
    public val singleChild: DeepPredicate = DeepPredicate.ChildCountCompare(DeepCompareOp.EQ, 1)

    /**
     * Leaf nodes.
     */
    public val leaf: DeepPredicate = DeepPredicate.IsLeaf

    /**
     * Tree roots.
     */
    public val root: DeepPredicate = DeepPredicate.IsRoot

    /**
     * Nodes inside a Scaffold.
     */
    public val inScaffold: DeepPredicate = DeepPredicate.HasAncestor("Scaffold")

    /**
     * Nodes inside a Dialog.
     */
    public val inDialog: DeepPredicate = DeepPredicate.HasAncestor("Dialog")

    /**
     * Nodes inside a List.
     */
    public val inList: DeepPredicate = DeepPredicate.HasAncestor("List")

    /**
     * Nodes inside a Card.
     */
    public val inCard: DeepPredicate = DeepPredicate.HasAncestor("Card")

    /**
     * Subtrees containing a Button.
     */
    public val containsButton: DeepPredicate = DeepPredicate.HasDescendant("Button")

    /**
     * Subtrees containing an Image.
     */
    public val containsImage: DeepPredicate = DeepPredicate.HasDescendant("Image")

    /**
     * Subtrees containing a TextField.
     */
    public val containsTextField: DeepPredicate = DeepPredicate.HasDescendant("TextField")

    /**
     * Nodes in the content slot.
     */
    public val slottedContent: DeepPredicate = DeepPredicate.SlotIs("content")

    /**
     * Nodes in the topBar slot.
     */
    public val slottedTopBar: DeepPredicate = DeepPredicate.SlotIs("topBar")

    /**
     * Nodes without a slot.
     */
    public val unslotted: DeepPredicate = DeepPredicate.SlotIs(null)

    /**
     * Interactive nodes lacking any label.
     */
    public val interactiveWithoutLabel: DeepPredicate =
        DeepPredicate.And(
            listOf(
                isInteractive,
                DeepPredicate.Not(DeepPredicate.Or(listOf(hasLabel, hasContentDescription))),
            ),
        )

    /**
     * Hidden but interactive nodes.
     */
    public val hiddenInteractive: DeepPredicate = DeepPredicate.And(listOf(isInteractive, isHidden))

    /**
     * Disabled nodes still declaring handlers.
     */
    public val disabledWithHandler: DeepPredicate = DeepPredicate.And(listOf(isDisabled, hasOnClick))

    /**
     * Every named predicate by name.
     */
    public val byName: Map<String, DeepPredicate> =
        mapOf(
            "isColumn" to isColumn,
            "isRow" to isRow,
            "isBox" to isBox,
            "isText" to isText,
            "isButton" to isButton,
            "isImage" to isImage,
            "isIcon" to isIcon,
            "isTextField" to isTextField,
            "isSwitch" to isSwitch,
            "isCheckbox" to isCheckbox,
            "isSlider" to isSlider,
            "isCard" to isCard,
            "isList" to isList,
            "isListItem" to isListItem,
            "isTopBar" to isTopBar,
            "isBottomBar" to isBottomBar,
            "isTabs" to isTabs,
            "isChip" to isChip,
            "isFab" to isFab,
            "isDialog" to isDialog,
            "isSpacer" to isSpacer,
            "isDivider" to isDivider,
            "isProgress" to isProgress,
            "isAvatar" to isAvatar,
            "isBadge" to isBadge,
            "isScaffold" to isScaffold,
            "isScroll" to isScroll,
            "isGrid" to isGrid,
            "isComponentInstance" to isComponentInstance,
            "isConditional" to isConditional,
            "isRepeat" to isRepeat,
            "isContainer" to isContainer,
            "isInteractive" to isInteractive,
            "isTextual" to isTextual,
            "isMedia" to isMedia,
            "isOverlay" to isOverlay,
            "isNavigation" to isNavigation,
            "isInput" to isInput,
            "isDecorative" to isDecorative,
            "hasOnClick" to hasOnClick,
            "hasLabel" to hasLabel,
            "hasContentDescription" to hasContentDescription,
            "isDisabled" to isDisabled,
            "isHidden" to isHidden,
            "isChecked" to isChecked,
            "fillsWidth" to fillsWidth,
            "fillsHeight" to fillsHeight,
            "hasBackground" to hasBackground,
            "hasTokenColor" to hasTokenColor,
            "hasBoundText" to hasBoundText,
            "largeText" to largeText,
            "smallText" to smallText,
            "deepNode" to deepNode,
            "shallowNode" to shallowNode,
            "manyChildren" to manyChildren,
            "singleChild" to singleChild,
            "leaf" to leaf,
            "root" to root,
            "inScaffold" to inScaffold,
            "inDialog" to inDialog,
            "inList" to inList,
            "inCard" to inCard,
            "containsButton" to containsButton,
            "containsImage" to containsImage,
            "containsTextField" to containsTextField,
            "slottedContent" to slottedContent,
            "slottedTopBar" to slottedTopBar,
            "unslotted" to unslotted,
            "interactiveWithoutLabel" to interactiveWithoutLabel,
            "hiddenInteractive" to hiddenInteractive,
            "disabledWithHandler" to disabledWithHandler,
        )

    /**
     * Runs a named predicate over a document.
     */
    public fun run(
        document: MtDocument,
        name: String,
    ): List<DeepNodeContext> {
        val predicate = byName[name] ?: return emptyList()
        return DeepTree.documentContexts(document).filter { predicate.test(it) }
    }

    /**
     * Counts matches for every named predicate.
     */
    public fun census(document: MtDocument): Map<String, Int> {
        val contexts = DeepTree.documentContexts(document)
        return byName.mapValues { (_, predicate) -> contexts.count { predicate.test(it) } }
    }
}
