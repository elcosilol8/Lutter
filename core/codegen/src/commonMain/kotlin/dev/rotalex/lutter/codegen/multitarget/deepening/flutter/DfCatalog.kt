package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

/**
 * Static catalog of deepening coverage for this target: every kind,
 * its emitted name, supported properties and declared losses. The
 * catalog is the contract tests and reports check against.
 */
public object DfCatalog {
    /**
     * Emitted name for Column in this target.
     */
    public fun columnName(): String = "Column"

    /**
     * Properties Column maps directly in this target.
     */
    public fun columnSupported(): List<String> = listOf("alignment", "mainAxisSize", "reverse")

    /**
     * Properties Column declares as losses in this target.
     */
    public fun columnLost(): List<String> =
        listOf("gap", "padding", "background", "scrollable", "width", "height", "borderRadius")

    /**
     * Variants Column understands, in declaration order.
     */
    public fun columnVariants(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Emitted name for Row in this target.
     */
    public fun rowName(): String = "Row"

    /**
     * Properties Row maps directly in this target.
     */
    public fun rowSupported(): List<String> = listOf("alignment", "reverse")

    /**
     * Properties Row declares as losses in this target.
     */
    public fun rowLost(): List<String> =
        listOf("gap", "padding", "background", "wrap", "scrollable", "width", "height", "borderRadius")

    /**
     * Variants Row understands, in declaration order.
     */
    public fun rowVariants(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Emitted name for Box in this target.
     */
    public fun boxName(): String = "Stack"

    /**
     * Properties Box maps directly in this target.
     */
    public fun boxSupported(): List<String> = listOf("clip", "fit")

    /**
     * Properties Box declares as losses in this target.
     */
    public fun boxLost(): List<String> =
        listOf("padding", "background", "width", "height", "borderRadius", "borderWidth", "borderColor", "elevation")

    /**
     * Variants Box understands, in declaration order.
     */
    public fun boxVariants(): List<String> = listOf("topStart", "center", "bottomEnd", "topEnd", "bottomStart")

    /**
     * Emitted name for Text in this target.
     */
    public fun textName(): String = "Text"

    /**
     * Properties Text maps directly in this target.
     */
    public fun textSupported(): List<String> =
        listOf(
            "text",
            "fontSize",
            "fontWeight",
            "color",
            "alignment",
            "maxLines",
            "overflow",
            "lineHeight",
            "letterSpacing",
            "italic",
            "decoration",
        )

    /**
     * Properties Text declares as losses in this target.
     */
    public fun textLost(): List<String> = listOf("selectable")

    /**
     * Variants Text understands, in declaration order.
     */
    public fun textVariants(): List<String> = listOf("display", "headline", "title", "body", "label", "caption")

    /**
     * Emitted name for Button in this target.
     */
    public fun buttonName(): String = "FilledButton"

    /**
     * Properties Button maps directly in this target.
     */
    public fun buttonSupported(): List<String> =
        listOf(
            "label",
            "onPress",
            "enabled",
            "background",
            "foreground",
            "padding",
            "borderRadius",
            "elevation",
            "icon",
            "loading",
            "autofocus",
        )

    /**
     * Properties Button declares as losses in this target.
     */
    public fun buttonLost(): List<String> = listOf("type")

    /**
     * Variants Button understands, in declaration order.
     */
    public fun buttonVariants(): List<String> = listOf("filled", "elevated", "outlined", "text", "tonal", "icon")

    /**
     * Emitted name for Image in this target.
     */
    public fun imageName(): String = "Image.network"

    /**
     * Properties Image maps directly in this target.
     */
    public fun imageSupported(): List<String> =
        listOf("src", "alt", "width", "height", "opacity", "loading", "placeholder", "tint", "repeat")

    /**
     * Properties Image declares as losses in this target.
     */
    public fun imageLost(): List<String> = listOf("borderRadius")

    /**
     * Variants Image understands, in declaration order.
     */
    public fun imageVariants(): List<String> = listOf("cover", "contain", "fill", "fitWidth", "fitHeight", "none")

    /**
     * Emitted name for Icon in this target.
     */
    public fun iconName(): String = "Icon"

    /**
     * Properties Icon maps directly in this target.
     */
    public fun iconSupported(): List<String> =
        listOf("name", "size", "color", "semanticLabel", "weight", "fill", "grade", "opticalSize", "textDirection")

    /**
     * Properties Icon declares as losses in this target.
     */
    public fun iconLost(): List<String> = listOf("opacity")

    /**
     * Variants Icon understands, in declaration order.
     */
    public fun iconVariants(): List<String> = listOf("material", "cupertino", "outlined", "rounded", "sharp")

    /**
     * Emitted name for Spacer in this target.
     */
    public fun spacerName(): String = "Spacer"

    /**
     * Properties Spacer maps directly in this target.
     */
    public fun spacerSupported(): List<String> = listOf("flex")

    /**
     * Properties Spacer declares as losses in this target.
     */
    public fun spacerLost(): List<String> = listOf("width", "height", "minWidth", "minHeight", "background")

    /**
     * Variants Spacer understands, in declaration order.
     */
    public fun spacerVariants(): List<String> = listOf("flex", "fixed", "expanded")

    /**
     * Emitted name for Divider in this target.
     */
    public fun dividerName(): String = "Divider"

    /**
     * Properties Divider maps directly in this target.
     */
    public fun dividerSupported(): List<String> = listOf("thickness", "color", "indent", "endIndent", "height", "width")

    /**
     * Properties Divider declares as losses in this target.
     */
    public fun dividerLost(): List<String> = listOf()

    /**
     * Variants Divider understands, in declaration order.
     */
    public fun dividerVariants(): List<String> = listOf("horizontal", "vertical", "inset")

    /**
     * Emitted name for Progress in this target.
     */
    public fun progressName(): String = "LinearProgressIndicator"

    /**
     * Properties Progress maps directly in this target.
     */
    public fun progressSupported(): List<String> =
        listOf("value", "color", "background", "strokeWidth", "label", "indeterminate")

    /**
     * Properties Progress declares as losses in this target.
     */
    public fun progressLost(): List<String> = listOf("min", "max", "size")

    /**
     * Variants Progress understands, in declaration order.
     */
    public fun progressVariants(): List<String> = listOf("linear", "circular", "adaptive")

    /**
     * Emitted name for Avatar in this target.
     */
    public fun avatarName(): String = "CircleAvatar"

    /**
     * Properties Avatar maps directly in this target.
     */
    public fun avatarSupported(): List<String> = listOf("src", "initials", "radius", "background", "foreground")

    /**
     * Properties Avatar declares as losses in this target.
     */
    public fun avatarLost(): List<String> = listOf("alt", "borderWidth", "borderColor", "status")

    /**
     * Variants Avatar understands, in declaration order.
     */
    public fun avatarVariants(): List<String> = listOf("circle", "rounded", "square")

    /**
     * Emitted name for Badge in this target.
     */
    public fun badgeName(): String = "Badge"

    /**
     * Properties Badge maps directly in this target.
     */
    public fun badgeSupported(): List<String> =
        listOf("count", "label", "background", "foreground", "maxCount", "visible", "offsetX", "offsetY", "padding")

    /**
     * Properties Badge declares as losses in this target.
     */
    public fun badgeLost(): List<String> = listOf()

    /**
     * Variants Badge understands, in declaration order.
     */
    public fun badgeVariants(): List<String> = listOf("count", "dot", "label")

    /**
     * Emitted name for Conditional in this target.
     */
    public fun conditionalName(): String = "Visibility"

    /**
     * Properties Conditional maps directly in this target.
     */
    public fun conditionalSupported(): List<String> =
        listOf("condition", "maintainState", "maintainAnimation", "maintainSize", "maintainSemantics", "replacement")

    /**
     * Properties Conditional declares as losses in this target.
     */
    public fun conditionalLost(): List<String> = listOf()

    /**
     * Variants Conditional understands, in declaration order.
     */
    public fun conditionalVariants(): List<String> = listOf("ifElse", "visibility", "switch")

    /**
     * Emitted name for Repeat in this target.
     */
    public fun repeatName(): String = "ListView.builder"

    /**
     * Properties Repeat maps directly in this target.
     */
    public fun repeatSupported(): List<String> =
        listOf("items", "keyField", "separator", "reverse", "shrinkWrap", "physics")

    /**
     * Properties Repeat declares as losses in this target.
     */
    public fun repeatLost(): List<String> = listOf("itemName", "emptyText", "headerText", "onEndReached")

    /**
     * Variants Repeat understands, in declaration order.
     */
    public fun repeatVariants(): List<String> = listOf("column", "list", "grid", "separated")

    /**
     * Emitted name for ComponentInstance in this target.
     */
    public fun componentInstanceName(): String = "Widget"

    /**
     * Properties ComponentInstance maps directly in this target.
     */
    public fun componentInstanceSupported(): List<String> = listOf("component", "keyValue")

    /**
     * Properties ComponentInstance declares as losses in this target.
     */
    public fun componentInstanceLost(): List<String> = listOf("visible")

    /**
     * Variants ComponentInstance understands, in declaration order.
     */
    public fun componentInstanceVariants(): List<String> = listOf("plain", "memo", "lazy")

    /**
     * Emitted name for Switch in this target.
     */
    public fun switchName(): String = "Switch"

    /**
     * Properties Switch maps directly in this target.
     */
    public fun switchSupported(): List<String> =
        listOf("value", "onChanged", "enabled", "activeColor", "inactiveColor", "thumbColor", "autofocus")

    /**
     * Properties Switch declares as losses in this target.
     */
    public fun switchLost(): List<String> = listOf("label", "name")

    /**
     * Variants Switch understands, in declaration order.
     */
    public fun switchVariants(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Emitted name for Checkbox in this target.
     */
    public fun checkboxName(): String = "Checkbox"

    /**
     * Properties Checkbox maps directly in this target.
     */
    public fun checkboxSupported(): List<String> =
        listOf("value", "onChanged", "tristate", "enabled", "activeColor", "checkColor", "autofocus")

    /**
     * Properties Checkbox declares as losses in this target.
     */
    public fun checkboxLost(): List<String> = listOf("label", "name")

    /**
     * Variants Checkbox understands, in declaration order.
     */
    public fun checkboxVariants(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Emitted name for Slider in this target.
     */
    public fun sliderName(): String = "Slider"

    /**
     * Properties Slider maps directly in this target.
     */
    public fun sliderSupported(): List<String> =
        listOf(
            "value",
            "onChanged",
            "min",
            "max",
            "step",
            "enabled",
            "activeColor",
            "inactiveColor",
            "thumbColor",
            "label",
        )

    /**
     * Properties Slider declares as losses in this target.
     */
    public fun sliderLost(): List<String> = listOf("showValue")

    /**
     * Variants Slider understands, in declaration order.
     */
    public fun sliderVariants(): List<String> = listOf("material", "adaptive", "cupertino", "range")

    /**
     * Emitted name for TextField in this target.
     */
    public fun textFieldName(): String = "TextField"

    /**
     * Properties TextField maps directly in this target.
     */
    public fun textFieldSupported(): List<String> =
        listOf(
            "value",
            "onChanged",
            "placeholder",
            "label",
            "helperText",
            "errorText",
            "keyboard",
            "obscure",
            "maxLength",
            "maxLines",
            "enabled",
            "autofocus",
            "readOnly",
            "autocomplete",
            "prefixIcon",
            "suffixIcon",
        )

    /**
     * Properties TextField declares as losses in this target.
     */
    public fun textFieldLost(): List<String> = listOf()

    /**
     * Variants TextField understands, in declaration order.
     */
    public fun textFieldVariants(): List<String> = listOf("outlined", "filled", "underlined", "search", "password")

    /**
     * Emitted name for Chip in this target.
     */
    public fun chipName(): String = "Chip"

    /**
     * Properties Chip maps directly in this target.
     */
    public fun chipSupported(): List<String> =
        listOf(
            "label",
            "selected",
            "onPress",
            "onDeleted",
            "avatar",
            "background",
            "foreground",
            "enabled",
            "borderColor",
            "padding",
        )

    /**
     * Properties Chip declares as losses in this target.
     */
    public fun chipLost(): List<String> = listOf()

    /**
     * Variants Chip understands, in declaration order.
     */
    public fun chipVariants(): List<String> = listOf("assist", "filter", "input", "choice", "suggestion")

    /**
     * Emitted name for Fab in this target.
     */
    public fun fabName(): String = "FloatingActionButton"

    /**
     * Properties Fab maps directly in this target.
     */
    public fun fabSupported(): List<String> =
        listOf("icon", "label", "onPress", "background", "foreground", "elevation", "tooltip", "heroTag", "shape")

    /**
     * Properties Fab declares as losses in this target.
     */
    public fun fabLost(): List<String> = listOf("position")

    /**
     * Variants Fab understands, in declaration order.
     */
    public fun fabVariants(): List<String> = listOf("regular", "small", "large", "extended")

    /**
     * Emitted name for Card in this target.
     */
    public fun cardName(): String = "Card"

    /**
     * Properties Card maps directly in this target.
     */
    public fun cardSupported(): List<String> =
        listOf("background", "elevation", "borderRadius", "borderColor", "margin", "clip", "shadowColor")

    /**
     * Properties Card declares as losses in this target.
     */
    public fun cardLost(): List<String> = listOf("borderWidth", "padding", "onPress")

    /**
     * Variants Card understands, in declaration order.
     */
    public fun cardVariants(): List<String> = listOf("elevated", "filled", "outlined")

    /**
     * Emitted name for List in this target.
     */
    public fun listName(): String = "ListView"

    /**
     * Properties List maps directly in this target.
     */
    public fun listSupported(): List<String> =
        listOf(
            "padding",
            "reverse",
            "shrinkWrap",
            "horizontal",
            "physics",
            "itemExtent",
            "cacheExtent",
            "keyboardDismiss",
        )

    /**
     * Properties List declares as losses in this target.
     */
    public fun listLost(): List<String> = listOf("separator", "background")

    /**
     * Variants List understands, in declaration order.
     */
    public fun listVariants(): List<String> = listOf("plain", "separated", "builder", "custom")

    /**
     * Emitted name for ListItem in this target.
     */
    public fun listItemName(): String = "ListTile"

    /**
     * Properties ListItem maps directly in this target.
     */
    public fun listItemSupported(): List<String> =
        listOf(
            "title",
            "subtitle",
            "leadingIcon",
            "trailingIcon",
            "onPress",
            "selected",
            "enabled",
            "dense",
            "background",
            "selectedBackground",
            "contentPadding",
            "shape",
        )

    /**
     * Properties ListItem declares as losses in this target.
     */
    public fun listItemLost(): List<String> = listOf()

    /**
     * Variants ListItem understands, in declaration order.
     */
    public fun listItemVariants(): List<String> = listOf("oneLine", "twoLine", "threeLine", "dense")

    /**
     * Emitted name for TopBar in this target.
     */
    public fun topBarName(): String = "AppBar"

    /**
     * Properties TopBar maps directly in this target.
     */
    public fun topBarSupported(): List<String> =
        listOf(
            "title",
            "background",
            "foreground",
            "elevation",
            "centerTitle",
            "showBack",
            "onBack",
            "actions",
            "height",
            "pinned",
            "floating",
            "scrolledElevation",
        )

    /**
     * Properties TopBar declares as losses in this target.
     */
    public fun topBarLost(): List<String> = listOf()

    /**
     * Variants TopBar understands, in declaration order.
     */
    public fun topBarVariants(): List<String> = listOf("material", "cupertino", "large", "medium", "transparent")

    /**
     * Emitted name for BottomBar in this target.
     */
    public fun bottomBarName(): String = "NavigationBar"

    /**
     * Properties BottomBar maps directly in this target.
     */
    public fun bottomBarSupported(): List<String> =
        listOf(
            "selectedIndex",
            "onSelect",
            "background",
            "indicatorColor",
            "elevation",
            "height",
            "labelBehavior",
            "animationDuration",
            "shadowColor",
            "surfaceTint",
        )

    /**
     * Properties BottomBar declares as losses in this target.
     */
    public fun bottomBarLost(): List<String> = listOf()

    /**
     * Variants BottomBar understands, in declaration order.
     */
    public fun bottomBarVariants(): List<String> = listOf("material", "cupertino", "legacy", "rail")

    /**
     * Emitted name for Tabs in this target.
     */
    public fun tabsName(): String = "TabBar"

    /**
     * Properties Tabs maps directly in this target.
     */
    public fun tabsSupported(): List<String> =
        listOf(
            "selectedIndex",
            "onSelect",
            "indicatorColor",
            "labelColor",
            "unselectedColor",
            "indicatorWeight",
            "scrollable",
            "padding",
            "dividerColor",
            "splashRadius",
        )

    /**
     * Properties Tabs declares as losses in this target.
     */
    public fun tabsLost(): List<String> = listOf()

    /**
     * Variants Tabs understands, in declaration order.
     */
    public fun tabsVariants(): List<String> = listOf("material", "segmented", "cupertino", "scrollable")

    /**
     * Emitted name for Dialog in this target.
     */
    public fun dialogName(): String = "AlertDialog"

    /**
     * Properties Dialog maps directly in this target.
     */
    public fun dialogSupported(): List<String> =
        listOf("title", "message", "barrierDismissible", "background", "elevation", "borderRadius", "insetPadding")

    /**
     * Properties Dialog declares as losses in this target.
     */
    public fun dialogLost(): List<String> = listOf("visible", "onDismiss", "animationType", "transparent")

    /**
     * Variants Dialog understands, in declaration order.
     */
    public fun dialogVariants(): List<String> = listOf("alert", "cupertino", "bottomSheet", "fullscreen", "simple")

    /**
     * Emitted name for Scaffold in this target.
     */
    public fun scaffoldName(): String = "Scaffold"

    /**
     * Properties Scaffold maps directly in this target.
     */
    public fun scaffoldSupported(): List<String> =
        listOf(
            "background",
            "resizeToAvoidKeyboard",
            "extendBody",
            "extendBehindTopBar",
            "drawerEnabled",
            "endDrawerEnabled",
            "primary",
            "restorationId",
        )

    /**
     * Properties Scaffold declares as losses in this target.
     */
    public fun scaffoldLost(): List<String> = listOf("safeArea")

    /**
     * Variants Scaffold understands, in declaration order.
     */
    public fun scaffoldVariants(): List<String> = listOf("material", "cupertino", "nested")

    /**
     * Emitted name for Scroll in this target.
     */
    public fun scrollName(): String = "SingleChildScrollView"

    /**
     * Properties Scroll maps directly in this target.
     */
    public fun scrollSupported(): List<String> =
        listOf("padding", "reverse", "physics", "horizontal", "keyboardDismiss", "clip", "primary", "restorationId")

    /**
     * Properties Scroll declares as losses in this target.
     */
    public fun scrollLost(): List<String> = listOf("showScrollbar", "background")

    /**
     * Variants Scroll understands, in declaration order.
     */
    public fun scrollVariants(): List<String> = listOf("vertical", "horizontal", "nested", "custom")

    /**
     * Emitted name for Grid in this target.
     */
    public fun gridName(): String = "GridView.count"

    /**
     * Properties Grid maps directly in this target.
     */
    public fun gridSupported(): List<String> =
        listOf("columns", "gap", "crossGap", "aspectRatio", "padding", "reverse", "shrinkWrap", "physics", "maxExtent")

    /**
     * Properties Grid declares as losses in this target.
     */
    public fun gridLost(): List<String> = listOf("background")

    /**
     * Variants Grid understands, in declaration order.
     */
    public fun gridVariants(): List<String> = listOf("count", "extent", "builder", "masonry")

    /**
     * Every kind covered by the deepening emitters.
     */
    public fun kinds(): List<String> =
        listOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Conditional",
            "Repeat",
            "ComponentInstance",
            "Switch",
            "Checkbox",
            "Slider",
            "TextField",
            "Chip",
            "Fab",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Dialog",
            "Scaffold",
            "Scroll",
            "Grid",
        )

    /**
     * Declared loss summary for a kind in this target.
     */
    public fun lossSummary(kind: String): String =
        when (kind) {
            "Column" -> "Column has no background or padding; wrap in Container/DecoratedBox"
            "Row" -> "Row cannot wrap; use Wrap widget instead"
            "Box" -> "Stack has no decoration; wrap in Container for background and border"
            "Text" -> "selectable text needs SelectableText widget swap"
            "Button" -> "form submit type has no Flutter equivalent"
            "Image" -> "borderRadius needs ClipRRect wrapper"
            "Icon" -> "icon opacity needs Opacity wrapper"
            "Spacer" -> "fixed spacer size needs SizedBox instead of Spacer"
            "Divider" -> "vertical divider width only applies in a Row"
            "Progress" -> "min and max must be normalized to 0..1 before emission"
            "Avatar" -> "status dot and border need a Stack wrapper"
            "Badge" -> "offset X and Y combine into a single Offset"
            "Conditional" -> "ternary form discards subtree state on toggle"
            "Repeat" -> "empty and header slots need sliver composition"
            "ComponentInstance" -> "instance props are checked against the component declaration"
            "Switch" -> "label needs a ListTile or Row wrapper"
            "Checkbox" -> "label needs CheckboxListTile wrapper"
            "Slider" -> "step becomes divisions only when range is integral"
            "TextField" -> "decoration props merge into one InputDecoration"
            "Chip" -> "plain Chip is not pressable; variant decides widget"
            "Fab" -> "position belongs to Scaffold floatingActionButtonLocation"
            "Card" -> "padding and tap need Padding and InkWell wrappers"
            "List" -> "separator needs ListView.separated constructor"
            "ListItem" -> "three-line layout is inferred from subtitle presence"
            "TopBar" -> "pinned and floating only apply to SliverAppBar"
            "BottomBar" -> "rail variant belongs in a Row, not Scaffold bottom bar"
            "Tabs" -> "TabBar needs a TabController from state"
            "Dialog" -> "visibility is imperative via showDialog, not a prop"
            "Scaffold" -> "safe area is handled by body SafeArea wrapper"
            "Scroll" -> "scrollbar needs Scrollbar wrapper widget"
            "Grid" -> "masonry needs flutter_staggered_grid_view package"
            else -> "unknown kind"
        }

    /**
     * Category of a kind: layout, content, input, container, navigation
     * or dynamic.
     */
    public fun category(kind: String): String =
        when (kind) {
            "Column" -> "Layout"
            "Row" -> "Layout"
            "Box" -> "Layout"
            "Text" -> "Content"
            "Button" -> "Input"
            "Image" -> "Content"
            "Icon" -> "Content"
            "Spacer" -> "Layout"
            "Divider" -> "Content"
            "Progress" -> "Content"
            "Avatar" -> "Content"
            "Badge" -> "Content"
            "Conditional" -> "Dynamic"
            "Repeat" -> "Dynamic"
            "ComponentInstance" -> "Dynamic"
            "Switch" -> "Input"
            "Checkbox" -> "Input"
            "Slider" -> "Input"
            "TextField" -> "Input"
            "Chip" -> "Input"
            "Fab" -> "Input"
            "Card" -> "Container"
            "List" -> "Container"
            "ListItem" -> "Container"
            "TopBar" -> "Navigation"
            "BottomBar" -> "Navigation"
            "Tabs" -> "Navigation"
            "Dialog" -> "Container"
            "Scaffold" -> "Container"
            "Scroll" -> "Container"
            "Grid" -> "Container"
            else -> "unknown"
        }
}
