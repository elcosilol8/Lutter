package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

/**
 * Static catalog of deepening coverage for this target: every kind,
 * its emitted name, supported properties and declared losses. The
 * catalog is the contract tests and reports check against.
 */
public object DrwCatalog {
    /**
     * Emitted name for Column in this target.
     */
    public fun columnName(): String = "div"

    /**
     * Properties Column maps directly in this target.
     */
    public fun columnSupported(): List<String> =
        listOf(
            "gap",
            "padding",
            "background",
            "alignment",
            "mainAxisSize",
            "reverse",
            "scrollable",
            "width",
            "height",
            "borderRadius",
        )

    /**
     * Properties Column declares as losses in this target.
     */
    public fun columnLost(): List<String> = listOf()

    /**
     * Variants Column understands, in declaration order.
     */
    public fun columnVariants(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Emitted name for Row in this target.
     */
    public fun rowName(): String = "div"

    /**
     * Properties Row maps directly in this target.
     */
    public fun rowSupported(): List<String> =
        listOf(
            "gap",
            "padding",
            "background",
            "alignment",
            "wrap",
            "reverse",
            "scrollable",
            "width",
            "height",
            "borderRadius",
        )

    /**
     * Properties Row declares as losses in this target.
     */
    public fun rowLost(): List<String> = listOf()

    /**
     * Variants Row understands, in declaration order.
     */
    public fun rowVariants(): List<String> =
        listOf("start", "center", "end", "spaceBetween", "spaceAround", "spaceEvenly")

    /**
     * Emitted name for Box in this target.
     */
    public fun boxName(): String = "div"

    /**
     * Properties Box maps directly in this target.
     */
    public fun boxSupported(): List<String> =
        listOf(
            "padding",
            "background",
            "width",
            "height",
            "borderRadius",
            "borderWidth",
            "borderColor",
            "elevation",
            "clip",
            "fit",
        )

    /**
     * Properties Box declares as losses in this target.
     */
    public fun boxLost(): List<String> = listOf()

    /**
     * Variants Box understands, in declaration order.
     */
    public fun boxVariants(): List<String> = listOf("topStart", "center", "bottomEnd", "topEnd", "bottomStart")

    /**
     * Emitted name for Text in this target.
     */
    public fun textName(): String = "p"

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
            "selectable",
            "lineHeight",
            "letterSpacing",
            "italic",
            "decoration",
        )

    /**
     * Properties Text declares as losses in this target.
     */
    public fun textLost(): List<String> = listOf()

    /**
     * Variants Text understands, in declaration order.
     */
    public fun textVariants(): List<String> = listOf("display", "headline", "title", "body", "label", "caption")

    /**
     * Emitted name for Button in this target.
     */
    public fun buttonName(): String = "button"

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
            "type",
            "loading",
            "autofocus",
        )

    /**
     * Properties Button declares as losses in this target.
     */
    public fun buttonLost(): List<String> = listOf()

    /**
     * Variants Button understands, in declaration order.
     */
    public fun buttonVariants(): List<String> = listOf("filled", "elevated", "outlined", "text", "tonal", "icon")

    /**
     * Emitted name for Image in this target.
     */
    public fun imageName(): String = "img"

    /**
     * Properties Image maps directly in this target.
     */
    public fun imageSupported(): List<String> =
        listOf("src", "alt", "width", "height", "borderRadius", "opacity", "loading", "placeholder", "tint", "repeat")

    /**
     * Properties Image declares as losses in this target.
     */
    public fun imageLost(): List<String> = listOf()

    /**
     * Variants Image understands, in declaration order.
     */
    public fun imageVariants(): List<String> = listOf("cover", "contain", "fill", "fitWidth", "fitHeight", "none")

    /**
     * Emitted name for Icon in this target.
     */
    public fun iconName(): String = "span"

    /**
     * Properties Icon maps directly in this target.
     */
    public fun iconSupported(): List<String> =
        listOf(
            "name",
            "size",
            "color",
            "semanticLabel",
            "opacity",
            "weight",
            "fill",
            "grade",
            "opticalSize",
            "textDirection",
        )

    /**
     * Properties Icon declares as losses in this target.
     */
    public fun iconLost(): List<String> = listOf()

    /**
     * Variants Icon understands, in declaration order.
     */
    public fun iconVariants(): List<String> = listOf("material", "cupertino", "outlined", "rounded", "sharp")

    /**
     * Emitted name for Spacer in this target.
     */
    public fun spacerName(): String = "div"

    /**
     * Properties Spacer maps directly in this target.
     */
    public fun spacerSupported(): List<String> =
        listOf("flex", "width", "height", "minWidth", "minHeight", "background")

    /**
     * Properties Spacer declares as losses in this target.
     */
    public fun spacerLost(): List<String> = listOf()

    /**
     * Variants Spacer understands, in declaration order.
     */
    public fun spacerVariants(): List<String> = listOf("flex", "fixed", "expanded")

    /**
     * Emitted name for Divider in this target.
     */
    public fun dividerName(): String = "hr"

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
    public fun progressName(): String = "progress"

    /**
     * Properties Progress maps directly in this target.
     */
    public fun progressSupported(): List<String> =
        listOf("value", "min", "max", "color", "background", "strokeWidth", "size", "label", "indeterminate")

    /**
     * Properties Progress declares as losses in this target.
     */
    public fun progressLost(): List<String> = listOf()

    /**
     * Variants Progress understands, in declaration order.
     */
    public fun progressVariants(): List<String> = listOf("linear", "circular", "adaptive")

    /**
     * Emitted name for Avatar in this target.
     */
    public fun avatarName(): String = "img"

    /**
     * Properties Avatar maps directly in this target.
     */
    public fun avatarSupported(): List<String> =
        listOf("src", "initials", "radius", "background", "foreground", "alt", "borderWidth", "borderColor", "status")

    /**
     * Properties Avatar declares as losses in this target.
     */
    public fun avatarLost(): List<String> = listOf()

    /**
     * Variants Avatar understands, in declaration order.
     */
    public fun avatarVariants(): List<String> = listOf("circle", "rounded", "square")

    /**
     * Emitted name for Badge in this target.
     */
    public fun badgeName(): String = "span"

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
    public fun conditionalName(): String = "div"

    /**
     * Properties Conditional maps directly in this target.
     */
    public fun conditionalSupported(): List<String> =
        listOf("condition", "maintainSize", "maintainSemantics", "replacement")

    /**
     * Properties Conditional declares as losses in this target.
     */
    public fun conditionalLost(): List<String> = listOf("maintainState", "maintainAnimation")

    /**
     * Variants Conditional understands, in declaration order.
     */
    public fun conditionalVariants(): List<String> = listOf("ifElse", "visibility", "switch")

    /**
     * Emitted name for Repeat in this target.
     */
    public fun repeatName(): String = "ul"

    /**
     * Properties Repeat maps directly in this target.
     */
    public fun repeatSupported(): List<String> =
        listOf(
            "items",
            "keyField",
            "separator",
            "reverse",
            "shrinkWrap",
            "physics",
            "emptyText",
            "headerText",
            "onEndReached",
        )

    /**
     * Properties Repeat declares as losses in this target.
     */
    public fun repeatLost(): List<String> = listOf("itemName")

    /**
     * Variants Repeat understands, in declaration order.
     */
    public fun repeatVariants(): List<String> = listOf("column", "list", "grid", "separated")

    /**
     * Emitted name for ComponentInstance in this target.
     */
    public fun componentInstanceName(): String = "Component"

    /**
     * Properties ComponentInstance maps directly in this target.
     */
    public fun componentInstanceSupported(): List<String> = listOf("component", "keyValue", "visible")

    /**
     * Properties ComponentInstance declares as losses in this target.
     */
    public fun componentInstanceLost(): List<String> = listOf()

    /**
     * Variants ComponentInstance understands, in declaration order.
     */
    public fun componentInstanceVariants(): List<String> = listOf("plain", "memo", "lazy")

    /**
     * Emitted name for Switch in this target.
     */
    public fun switchName(): String = "input"

    /**
     * Properties Switch maps directly in this target.
     */
    public fun switchSupported(): List<String> =
        listOf(
            "value",
            "onChanged",
            "enabled",
            "activeColor",
            "inactiveColor",
            "thumbColor",
            "label",
            "autofocus",
            "name",
        )

    /**
     * Properties Switch declares as losses in this target.
     */
    public fun switchLost(): List<String> = listOf()

    /**
     * Variants Switch understands, in declaration order.
     */
    public fun switchVariants(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Emitted name for Checkbox in this target.
     */
    public fun checkboxName(): String = "input"

    /**
     * Properties Checkbox maps directly in this target.
     */
    public fun checkboxSupported(): List<String> =
        listOf("value", "onChanged", "tristate", "enabled", "activeColor", "checkColor", "label", "name", "autofocus")

    /**
     * Properties Checkbox declares as losses in this target.
     */
    public fun checkboxLost(): List<String> = listOf()

    /**
     * Variants Checkbox understands, in declaration order.
     */
    public fun checkboxVariants(): List<String> = listOf("material", "adaptive", "cupertino")

    /**
     * Emitted name for Slider in this target.
     */
    public fun sliderName(): String = "input"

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
            "showValue",
        )

    /**
     * Properties Slider declares as losses in this target.
     */
    public fun sliderLost(): List<String> = listOf()

    /**
     * Variants Slider understands, in declaration order.
     */
    public fun sliderVariants(): List<String> = listOf("material", "adaptive", "cupertino", "range")

    /**
     * Emitted name for TextField in this target.
     */
    public fun textFieldName(): String = "input"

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
    public fun chipName(): String = "button"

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
    public fun fabName(): String = "button"

    /**
     * Properties Fab maps directly in this target.
     */
    public fun fabSupported(): List<String> =
        listOf(
            "icon",
            "label",
            "onPress",
            "background",
            "foreground",
            "elevation",
            "tooltip",
            "heroTag",
            "shape",
            "position",
        )

    /**
     * Properties Fab declares as losses in this target.
     */
    public fun fabLost(): List<String> = listOf()

    /**
     * Variants Fab understands, in declaration order.
     */
    public fun fabVariants(): List<String> = listOf("regular", "small", "large", "extended")

    /**
     * Emitted name for Card in this target.
     */
    public fun cardName(): String = "article"

    /**
     * Properties Card maps directly in this target.
     */
    public fun cardSupported(): List<String> =
        listOf(
            "background",
            "elevation",
            "borderRadius",
            "borderColor",
            "borderWidth",
            "padding",
            "margin",
            "onPress",
            "clip",
            "shadowColor",
        )

    /**
     * Properties Card declares as losses in this target.
     */
    public fun cardLost(): List<String> = listOf()

    /**
     * Variants Card understands, in declaration order.
     */
    public fun cardVariants(): List<String> = listOf("elevated", "filled", "outlined")

    /**
     * Emitted name for List in this target.
     */
    public fun listName(): String = "ul"

    /**
     * Properties List maps directly in this target.
     */
    public fun listSupported(): List<String> =
        listOf("padding", "reverse", "shrinkWrap", "separator", "horizontal", "physics", "itemExtent", "background")

    /**
     * Properties List declares as losses in this target.
     */
    public fun listLost(): List<String> = listOf("cacheExtent", "keyboardDismiss")

    /**
     * Variants List understands, in declaration order.
     */
    public fun listVariants(): List<String> = listOf("plain", "separated", "builder", "custom")

    /**
     * Emitted name for ListItem in this target.
     */
    public fun listItemName(): String = "li"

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
    public fun topBarName(): String = "header"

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
    public fun bottomBarName(): String = "nav"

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
    public fun tabsName(): String = "div"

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
    public fun dialogName(): String = "dialog"

    /**
     * Properties Dialog maps directly in this target.
     */
    public fun dialogSupported(): List<String> =
        listOf(
            "title",
            "message",
            "visible",
            "onDismiss",
            "barrierDismissible",
            "background",
            "elevation",
            "borderRadius",
            "insetPadding",
            "animationType",
            "transparent",
        )

    /**
     * Properties Dialog declares as losses in this target.
     */
    public fun dialogLost(): List<String> = listOf()

    /**
     * Variants Dialog understands, in declaration order.
     */
    public fun dialogVariants(): List<String> = listOf("alert", "cupertino", "bottomSheet", "fullscreen", "simple")

    /**
     * Emitted name for Scaffold in this target.
     */
    public fun scaffoldName(): String = "div"

    /**
     * Properties Scaffold maps directly in this target.
     */
    public fun scaffoldSupported(): List<String> =
        listOf(
            "background",
            "extendBody",
            "extendBehindTopBar",
            "drawerEnabled",
            "endDrawerEnabled",
            "safeArea",
            "primary",
            "restorationId",
        )

    /**
     * Properties Scaffold declares as losses in this target.
     */
    public fun scaffoldLost(): List<String> = listOf("resizeToAvoidKeyboard")

    /**
     * Variants Scaffold understands, in declaration order.
     */
    public fun scaffoldVariants(): List<String> = listOf("material", "cupertino", "nested")

    /**
     * Emitted name for Scroll in this target.
     */
    public fun scrollName(): String = "div"

    /**
     * Properties Scroll maps directly in this target.
     */
    public fun scrollSupported(): List<String> =
        listOf(
            "padding",
            "reverse",
            "physics",
            "horizontal",
            "showScrollbar",
            "clip",
            "primary",
            "restorationId",
            "background",
        )

    /**
     * Properties Scroll declares as losses in this target.
     */
    public fun scrollLost(): List<String> = listOf("keyboardDismiss")

    /**
     * Variants Scroll understands, in declaration order.
     */
    public fun scrollVariants(): List<String> = listOf("vertical", "horizontal", "nested", "custom")

    /**
     * Emitted name for Grid in this target.
     */
    public fun gridName(): String = "div"

    /**
     * Properties Grid maps directly in this target.
     */
    public fun gridSupported(): List<String> =
        listOf(
            "columns",
            "gap",
            "crossGap",
            "aspectRatio",
            "padding",
            "reverse",
            "shrinkWrap",
            "physics",
            "maxExtent",
            "background",
        )

    /**
     * Properties Grid declares as losses in this target.
     */
    public fun gridLost(): List<String> = listOf()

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
            "Column" -> "mainAxisSize maps to height only approximately"
            "Row" -> "baseline alignment needs text children to take effect"
            "Box" -> "antiAlias clipping has no CSS distinction from hidden"
            "Text" -> "line clamp needs display -webkit-box companion rules"
            "Button" -> "elevation shadow is approximated, not Material elevation"
            "Image" -> "tint via drop-shadow filter is approximate"
            "Icon" -> "icon font must be loaded by the host page"
            "Spacer" -> "spacer div needs aria-hidden to stay presentational"
            "Divider" -> "hr styling resets vary by browser"
            "Progress" -> "circular progress needs SVG, progress element is linear"
            "Avatar" -> "initials fallback needs a span when src is absent"
            "Badge" -> "badge positioning needs a relative parent"
            "Conditional" -> "maintainState and animation have no DOM equivalent; keep mounted with hidden"
            "Repeat" -> "virtualization is absent; long lists render fully"
            "ComponentInstance" -> "lazy variant needs React.lazy and Suspense boundary"
            "Switch" -> "native checkbox styling varies; role switch needs CSS"
            "Checkbox" -> "tristate indeterminate must be set via ref effect"
            "Slider" -> "value bubble needs an output element sibling"
            "TextField" -> "multiline needs textarea element swap"
            "Chip" -> "delete button must be a separate focusable element"
            "Fab" -> "extended label and icon order needs flex layout"
            "Card" -> "clickable article needs keyboard handler and tabindex"
            "List" -> "cache extent and keyboard dismiss have no DOM equivalent"
            "ListItem" -> "li click handling needs inner button for keyboard access"
            "TopBar" -> "scrolled elevation needs scroll listener toggling a class"
            "BottomBar" -> "selected tab needs aria-current management"
            "Tabs" -> "arrow-key tab navigation must be implemented manually"
            "Dialog" -> "focus trap is native with showModal but not with open attribute"
            "Scaffold" -> "keyboard resize has no CSS equivalent"
            "Scroll" -> "keyboard dismiss has no DOM equivalent"
            "Grid" -> "grid role needs row and gridcell children for full semantics"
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
