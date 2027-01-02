package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * The node kinds and props the Flutter backend understands.
 *
 * This catalog is the single source for three behaviours: which props an
 * emitter consumes itself instead of through the common wrapper chain,
 * which props are reported as unknown, and which kinds are declared losses
 * when they appear. Keeping it data driven means validation, loss
 * detection and emission can never disagree.
 */
public object FlutterNodeCatalog {
    /**
     * Kind specific props per node kind, on top of [flutterCommonProps].
     */
    public val kindProps: Map<String, Set<String>> =
        mapOf(
            "Column" to setOf("gap", "arrangement", "alignment", "mainAxisSize"),
            "Row" to setOf("gap", "arrangement", "alignment", "mainAxisSize"),
            "Box" to setOf("alignment", "fit"),
            "Text" to
                setOf(
                    "text",
                    "color",
                    "fontSize",
                    "fontWeight",
                    "fontFamily",
                    "letterSpacing",
                    "lineHeight",
                    "decoration",
                    "fontStyle",
                    "textStyle",
                    "alignment",
                    "maxLines",
                    "overflow",
                    "selectable",
                ),
            "Button" to
                setOf(
                    "text",
                    "label",
                    "icon",
                    "variant",
                    "color",
                    "background",
                    "cornerRadius",
                    "elevation",
                    "onClick",
                    "enabled",
                    "route",
                ),
            "Image" to
                setOf(
                    "src",
                    "width",
                    "height",
                    "fit",
                    "contentDescription",
                    "color",
                ),
            "Icon" to setOf("icon", "size", "color", "contentDescription"),
            "TextField" to
                setOf(
                    "label",
                    "placeholder",
                    "value",
                    "onChanged",
                    "onSubmit",
                    "keyboardType",
                    "obscureText",
                    "maxLines",
                    "enabled",
                    "icon",
                    "helperText",
                    "errorText",
                    "prefixIcon",
                    "suffixIcon",
                    "validation",
                ),
            "Switch" to setOf("label", "checked", "onChanged", "enabled", "color"),
            "Checkbox" to setOf("label", "checked", "onChanged", "enabled", "color"),
            "Slider" to
                setOf(
                    "label",
                    "value",
                    "min",
                    "max",
                    "divisions",
                    "onChanged",
                    "enabled",
                    "color",
                    "showValue",
                ),
            "Card" to
                setOf(
                    "background",
                    "cornerRadius",
                    "elevation",
                    "onClick",
                    "padding",
                ),
            "List" to setOf("gap", "padding", "scrollDirection", "shrinkWrap"),
            "ListItem" to
                setOf(
                    "text",
                    "label",
                    "subtitle",
                    "icon",
                    "trailingIcon",
                    "onClick",
                    "route",
                    "selected",
                ),
            "TopBar" to setOf("text", "title", "icon", "actions", "background", "color"),
            "BottomBar" to setOf("value", "items", "labels", "icons", "onChanged"),
            "Tabs" to setOf("labels", "value", "onChanged", "icons"),
            "Chip" to
                setOf(
                    "text",
                    "label",
                    "icon",
                    "selected",
                    "onClick",
                    "onDeleted",
                    "color",
                    "background",
                ),
            "Fab" to setOf("icon", "label", "text", "onClick", "background", "color"),
            "Dialog" to setOf("title", "text", "label", "message", "actions"),
            "Spacer" to setOf("flex", "width", "height"),
            "Divider" to setOf("thickness", "color", "indent", "endIndent"),
            "Progress" to setOf("value", "color", "background", "variant", "label"),
            "Avatar" to setOf("src", "text", "label", "size", "background", "color"),
            "Badge" to setOf("text", "label", "count", "background", "color"),
            "Scaffold" to setOf("background"),
            "Scroll" to setOf("scrollDirection", "padding", "reverse"),
            "Grid" to
                setOf(
                    "columns",
                    "gap",
                    "crossAxisSpacing",
                    "mainAxisSpacing",
                    "childAspectRatio",
                    "padding",
                    "shrinkWrap",
                ),
            "ComponentInstance" to setOf("component", "componentId", "props"),
            "Conditional" to setOf("condition"),
            "Repeat" to setOf("items", "itemName", "gap", "direction"),
        )

    /**
     * Every node kind with a Flutter mapping.
     */
    public val knownKinds: Set<String> = kindProps.keys

    /**
     * Props the kind emitter consumes itself, so the common wrapper chain
     * must not apply them a second time.
     */
    public fun selfHandledProps(kind: String): Set<String> =
        when (kind) {
            "Button" -> setOf("onClick", "enabled", "background", "cornerRadius", "elevation")
            "Card" -> setOf("background", "cornerRadius", "elevation", "onClick", "padding")
            "TextField" -> setOf("enabled")
            "Switch", "Checkbox", "Slider" -> setOf("enabled")
            "Chip" -> setOf("onClick", "background")
            "Fab" -> setOf("onClick", "background")
            "ListItem" -> setOf("onClick")
            "Image" -> setOf("width", "height", "contentDescription")
            "Scaffold" -> setOf("background")
            "Spacer" -> setOf("flex", "width", "height")
            "Progress" -> setOf("background")
            "Avatar" -> setOf("background")
            "Badge" -> setOf("background")
            "TopBar" -> setOf("background")
            else -> emptySet()
        }

    /**
     * True when [prop] is understood on a node of [kind], either as a kind
     * prop, a common prop, or a component instance argument.
     */
    public fun isKnownProp(
        kind: String,
        prop: String,
    ): Boolean {
        if (prop in flutterCommonProps) return true
        if (kind == "ComponentInstance") return true
        return kindProps[kind]?.contains(prop) == true
    }

    /**
     * Short description of the Flutter widget a kind maps to, used in
     * generated documentation and diagnostics.
     */
    public fun flutterWidget(kind: String): String =
        when (kind) {
            "Column" -> "Column"
            "Row" -> "Row"
            "Box" -> "Stack"
            "Text" -> "Text"
            "Button" -> "ElevatedButton, FilledButton, OutlinedButton or TextButton"
            "Image" -> "Image.network or Image.asset"
            "Icon" -> "Icon"
            "TextField" -> "TextField with a TextEditingController"
            "Switch" -> "SwitchListTile or Switch"
            "Checkbox" -> "CheckboxListTile or Checkbox"
            "Slider" -> "Slider"
            "Card" -> "Card"
            "List" -> "ListView"
            "ListItem" -> "ListTile"
            "TopBar" -> "AppBar"
            "BottomBar" -> "NavigationBar"
            "Tabs" -> "DefaultTabController with TabBar and TabBarView"
            "Chip" -> "Chip, ChoiceChip or InputChip"
            "Fab" -> "FloatingActionButton"
            "Dialog" -> "AlertDialog"
            "Spacer" -> "Spacer or SizedBox"
            "Divider" -> "Divider"
            "Progress" -> "LinearProgressIndicator or CircularProgressIndicator"
            "Avatar" -> "CircleAvatar"
            "Badge" -> "Badge"
            "Scaffold" -> "Scaffold"
            "Scroll" -> "SingleChildScrollView"
            "Grid" -> "GridView.count"
            "ComponentInstance" -> "the generated component widget"
            "Conditional" -> "a conditional expression"
            "Repeat" -> "a collection for element or ListView.builder"
            else -> "SizedBox placeholder"
        }

    /**
     * Kinds whose children are slots of a scaffold rather than a plain
     * child list.
     */
    public val scaffoldSlots: Set<String> =
        setOf(
            "topBar",
            "appBar",
            "bottomBar",
            "fab",
            "floatingActionButton",
            "body",
            "drawer",
            "endDrawer",
        )
}
