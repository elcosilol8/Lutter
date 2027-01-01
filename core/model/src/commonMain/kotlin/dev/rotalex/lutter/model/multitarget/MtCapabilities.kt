package dev.rotalex.lutter.model.multitarget

/**
 * How faithfully a target can express a node kind.
 */
public enum class MtSupportLevel { NATIVE, PARTIAL, EMULATED, UNSUPPORTED }

/**
 * Support entry for one kind on one target.
 */
public data class MtKindSupport(
    val target: MtTarget,
    val kind: String,
    val level: MtSupportLevel,
    val nativeName: String,
    val note: String,
)

/**
 * Capability matrix shared by backends, editor warnings and loss reports.
 */
public object MtCapabilities {
    /**
     * Every support entry, grouped by target in catalog kind order.
     */
    public val entries: List<MtKindSupport> =
        listOf(
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "Column",
                note = "Direct mapping to Column.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "Row",
                note = "Direct mapping to Row.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "Box",
                note = "Direct mapping to Box.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "Text",
                note = "Direct mapping to Text.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "Button",
                note = "Direct mapping to Button.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "Image",
                note = "Direct mapping to Image.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "Icon",
                note = "Direct mapping to Icon.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "OutlinedTextField",
                note = "Direct mapping to OutlinedTextField.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Switch",
                level = MtSupportLevel.NATIVE,
                nativeName = "Switch",
                note = "Direct mapping to Switch.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Checkbox",
                level = MtSupportLevel.NATIVE,
                nativeName = "Checkbox",
                note = "Direct mapping to Checkbox.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Slider",
                note = "Direct mapping to Slider.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "Card",
                note = "Direct mapping to Card.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "LazyColumn",
                note = "Direct mapping to LazyColumn.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "ListItem",
                note = "Direct mapping to ListItem.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "TopAppBar",
                note = "Direct mapping to TopAppBar.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "NavigationBar",
                note = "Direct mapping to NavigationBar.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "TabRow",
                note = "Direct mapping to TabRow.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "FilterChip",
                note = "Direct mapping to FilterChip.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Fab",
                level = MtSupportLevel.NATIVE,
                nativeName = "FloatingActionButton",
                note = "Direct mapping to FloatingActionButton.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "AlertDialog",
                note = "Direct mapping to AlertDialog.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "Spacer",
                note = "Direct mapping to Spacer.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "HorizontalDivider",
                note = "Direct mapping to HorizontalDivider.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "LinearProgressIndicator",
                note = "Direct mapping to LinearProgressIndicator.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "AsyncImage in CircleShape",
                note = "Direct mapping to AsyncImage in CircleShape.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "Badge",
                note = "Direct mapping to Badge.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "Scaffold",
                note = "Direct mapping to Scaffold.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "verticalScroll",
                note = "Direct mapping to verticalScroll.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "LazyVerticalGrid",
                note = "Direct mapping to LazyVerticalGrid.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "composable call",
                note = "Direct mapping to composable call.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Conditional",
                level = MtSupportLevel.NATIVE,
                nativeName = "if branch",
                note = "Direct mapping to if branch.",
            ),
            MtKindSupport(
                target = MtTarget.COMPOSE_MP,
                kind = "Repeat",
                level = MtSupportLevel.NATIVE,
                nativeName = "items block",
                note = "Direct mapping to items block.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "Column",
                note = "Direct mapping to Column.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "Row",
                note = "Direct mapping to Row.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "Stack",
                note = "Direct mapping to Stack.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "Text",
                note = "Direct mapping to Text.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "ElevatedButton",
                note = "Direct mapping to ElevatedButton.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "Image.network",
                note = "Direct mapping to Image.network.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "Icon",
                note = "Direct mapping to Icon.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "TextField",
                note = "Direct mapping to TextField.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Switch",
                level = MtSupportLevel.NATIVE,
                nativeName = "Switch",
                note = "Direct mapping to Switch.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Checkbox",
                level = MtSupportLevel.NATIVE,
                nativeName = "Checkbox",
                note = "Direct mapping to Checkbox.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Slider",
                note = "Direct mapping to Slider.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "Card",
                note = "Direct mapping to Card.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "ListView.builder",
                note = "Direct mapping to ListView.builder.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "ListTile",
                note = "Direct mapping to ListTile.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "AppBar",
                note = "Direct mapping to AppBar.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "NavigationBar",
                note = "Direct mapping to NavigationBar.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "TabBar",
                note = "Direct mapping to TabBar.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "FilterChip",
                note = "Direct mapping to FilterChip.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Fab",
                level = MtSupportLevel.NATIVE,
                nativeName = "FloatingActionButton",
                note = "Direct mapping to FloatingActionButton.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "AlertDialog",
                note = "Direct mapping to AlertDialog.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "SizedBox",
                note = "Direct mapping to SizedBox.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Divider",
                note = "Direct mapping to Divider.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "LinearProgressIndicator",
                note = "Direct mapping to LinearProgressIndicator.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "CircleAvatar",
                note = "Direct mapping to CircleAvatar.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "Badge",
                note = "Direct mapping to Badge.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "Scaffold",
                note = "Direct mapping to Scaffold.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "SingleChildScrollView",
                note = "Direct mapping to SingleChildScrollView.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "GridView.count",
                note = "Direct mapping to GridView.count.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "widget constructor",
                note = "Direct mapping to widget constructor.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Conditional",
                level = MtSupportLevel.NATIVE,
                nativeName = "if element",
                note = "Direct mapping to if element.",
            ),
            MtKindSupport(
                target = MtTarget.FLUTTER,
                kind = "Repeat",
                level = MtSupportLevel.NATIVE,
                nativeName = "collection for",
                note = "Direct mapping to collection for.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "View column",
                note = "Direct mapping to View column.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "View row",
                note = "Direct mapping to View row.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "View absolute",
                note = "Direct mapping to View absolute.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "Text",
                note = "Direct mapping to Text.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "Pressable",
                note = "Direct mapping to Pressable.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "Image",
                note = "Direct mapping to Image.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Icon",
                level = MtSupportLevel.PARTIAL,
                nativeName = "vector icon component",
                note = "needs a vector icon package",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "TextInput",
                note = "Direct mapping to TextInput.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Switch",
                level = MtSupportLevel.NATIVE,
                nativeName = "Switch",
                note = "Direct mapping to Switch.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Checkbox",
                level = MtSupportLevel.PARTIAL,
                nativeName = "custom Pressable checkbox",
                note = "no core checkbox, custom control",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Slider",
                level = MtSupportLevel.PARTIAL,
                nativeName = "community Slider",
                note = "needs community slider package",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "View with shadow",
                note = "Direct mapping to View with shadow.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "FlatList",
                note = "Direct mapping to FlatList.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "Pressable row",
                note = "Direct mapping to Pressable row.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "custom header View",
                note = "Direct mapping to custom header View.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "custom tab bar View",
                note = "Direct mapping to custom tab bar View.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "custom tab strip",
                note = "Direct mapping to custom tab strip.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "Pressable chip",
                note = "Direct mapping to Pressable chip.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Fab",
                level = MtSupportLevel.NATIVE,
                nativeName = "absolute Pressable",
                note = "Direct mapping to absolute Pressable.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "Modal",
                note = "Direct mapping to Modal.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "View spacer",
                note = "Direct mapping to View spacer.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "View hairline",
                note = "Direct mapping to View hairline.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "custom progress View",
                note = "Direct mapping to custom progress View.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "Image rounded",
                note = "Direct mapping to Image rounded.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "absolute View badge",
                note = "Direct mapping to absolute View badge.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "SafeArea View",
                note = "Direct mapping to SafeArea View.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "ScrollView",
                note = "Direct mapping to ScrollView.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "FlatList numColumns",
                note = "Direct mapping to FlatList numColumns.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "component element",
                note = "Direct mapping to component element.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Conditional",
                level = MtSupportLevel.NATIVE,
                nativeName = "ternary render",
                note = "Direct mapping to ternary render.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_NATIVE,
                kind = "Repeat",
                level = MtSupportLevel.NATIVE,
                nativeName = "map render",
                note = "Direct mapping to map render.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "flex column div",
                note = "Direct mapping to flex column div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "flex row div",
                note = "Direct mapping to flex row div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "relative div",
                note = "Direct mapping to relative div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "span",
                note = "Direct mapping to span.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "button",
                note = "Direct mapping to button.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "img",
                note = "Direct mapping to img.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "svg icon",
                note = "Direct mapping to svg icon.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "input",
                note = "Direct mapping to input.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Switch",
                level = MtSupportLevel.PARTIAL,
                nativeName = "button role switch",
                note = "aria switch pattern",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Checkbox",
                level = MtSupportLevel.NATIVE,
                nativeName = "input checkbox",
                note = "Direct mapping to input checkbox.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "input range",
                note = "Direct mapping to input range.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "section card",
                note = "Direct mapping to section card.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "ul list",
                note = "Direct mapping to ul list.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "li row",
                note = "Direct mapping to li row.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "header",
                note = "Direct mapping to header.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "nav bottom",
                note = "Direct mapping to nav bottom.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "tablist div",
                note = "Direct mapping to tablist div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "button chip",
                note = "Direct mapping to button chip.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Fab",
                level = MtSupportLevel.NATIVE,
                nativeName = "fixed button",
                note = "Direct mapping to fixed button.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "dialog element",
                note = "Direct mapping to dialog element.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "spacer div",
                note = "Direct mapping to spacer div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "hr",
                note = "Direct mapping to hr.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "progress element",
                note = "Direct mapping to progress element.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "img rounded",
                note = "Direct mapping to img rounded.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "span badge",
                note = "Direct mapping to span badge.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "app shell div",
                note = "Direct mapping to app shell div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "overflow auto div",
                note = "Direct mapping to overflow auto div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "css grid div",
                note = "Direct mapping to css grid div.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "component element",
                note = "Direct mapping to component element.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Conditional",
                level = MtSupportLevel.NATIVE,
                nativeName = "ternary render",
                note = "Direct mapping to ternary render.",
            ),
            MtKindSupport(
                target = MtTarget.REACT_WEB,
                kind = "Repeat",
                level = MtSupportLevel.NATIVE,
                nativeName = "map render",
                note = "Direct mapping to map render.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "flex column div",
                note = "Direct mapping to flex column div.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "flex row div",
                note = "Direct mapping to flex row div.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "relative div",
                note = "Direct mapping to relative div.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "p element",
                note = "Direct mapping to p element.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "button",
                note = "Direct mapping to button.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "img",
                note = "Direct mapping to img.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "inline svg",
                note = "Direct mapping to inline svg.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "input",
                note = "Direct mapping to input.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Switch",
                level = MtSupportLevel.PARTIAL,
                nativeName = "checkbox styled switch",
                note = "checkbox styled as switch",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Checkbox",
                level = MtSupportLevel.NATIVE,
                nativeName = "input checkbox",
                note = "Direct mapping to input checkbox.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "input range",
                note = "Direct mapping to input range.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "article card",
                note = "Direct mapping to article card.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "ul",
                note = "Direct mapping to ul.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "li",
                note = "Direct mapping to li.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "header",
                note = "Direct mapping to header.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "nav",
                note = "Direct mapping to nav.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Tabs",
                level = MtSupportLevel.PARTIAL,
                nativeName = "radio tab pattern",
                note = "radio input pattern, no script",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "button chip",
                note = "Direct mapping to button chip.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Fab",
                level = MtSupportLevel.PARTIAL,
                nativeName = "fixed anchor button",
                note = "fixed positioned anchor",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Dialog",
                level = MtSupportLevel.PARTIAL,
                nativeName = "dialog element",
                note = "dialog element needs script to open",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "spacer div",
                note = "Direct mapping to spacer div.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "hr",
                note = "Direct mapping to hr.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "progress element",
                note = "Direct mapping to progress element.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "img rounded",
                note = "Direct mapping to img rounded.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "span badge",
                note = "Direct mapping to span badge.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "page shell",
                note = "Direct mapping to page shell.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "overflow container",
                note = "Direct mapping to overflow container.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "css grid",
                note = "Direct mapping to css grid.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "inlined markup",
                note = "Direct mapping to inlined markup.",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Conditional",
                level = MtSupportLevel.PARTIAL,
                nativeName = "both branches emitted",
                note = "no runtime, both branches in markup",
            ),
            MtKindSupport(
                target = MtTarget.HTML_CSS,
                kind = "Repeat",
                level = MtSupportLevel.PARTIAL,
                nativeName = "template repeated statically",
                note = "static expansion at generation time",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "VStack",
                note = "Direct mapping to VStack.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "HStack",
                note = "Direct mapping to HStack.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "ZStack",
                note = "Direct mapping to ZStack.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "Text",
                note = "Direct mapping to Text.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "Button",
                note = "Direct mapping to Button.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "AsyncImage",
                note = "Direct mapping to AsyncImage.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "Image systemName",
                note = "Direct mapping to Image systemName.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "TextField",
                note = "Direct mapping to TextField.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Switch",
                level = MtSupportLevel.NATIVE,
                nativeName = "Toggle",
                note = "Direct mapping to Toggle.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Checkbox",
                level = MtSupportLevel.PARTIAL,
                nativeName = "Toggle checkbox style",
                note = "toggle with checkbox style on macOS only",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Slider",
                note = "Direct mapping to Slider.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "RoundedRectangle card",
                note = "Direct mapping to RoundedRectangle card.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "List",
                note = "Direct mapping to List.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "HStack row",
                note = "Direct mapping to HStack row.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "navigationTitle toolbar",
                note = "Direct mapping to navigationTitle toolbar.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "TabView tab bar",
                note = "Direct mapping to TabView tab bar.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "Picker segmented",
                note = "Direct mapping to Picker segmented.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Chip",
                level = MtSupportLevel.PARTIAL,
                nativeName = "capsule Button",
                note = "capsule button approximation",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Fab",
                level = MtSupportLevel.PARTIAL,
                nativeName = "overlay Button",
                note = "overlay button, no native fab",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "alert modifier",
                note = "Direct mapping to alert modifier.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "Spacer",
                note = "Direct mapping to Spacer.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Divider",
                note = "Direct mapping to Divider.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "ProgressView",
                note = "Direct mapping to ProgressView.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "AsyncImage clipped circle",
                note = "Direct mapping to AsyncImage clipped circle.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Badge",
                level = MtSupportLevel.NATIVE,
                nativeName = "badge modifier",
                note = "Direct mapping to badge modifier.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "NavigationStack",
                note = "Direct mapping to NavigationStack.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "ScrollView",
                note = "Direct mapping to ScrollView.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "LazyVGrid",
                note = "Direct mapping to LazyVGrid.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "ComponentInstance",
                level = MtSupportLevel.NATIVE,
                nativeName = "view initializer",
                note = "Direct mapping to view initializer.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Conditional",
                level = MtSupportLevel.NATIVE,
                nativeName = "if view builder",
                note = "Direct mapping to if view builder.",
            ),
            MtKindSupport(
                target = MtTarget.SWIFTUI,
                kind = "Repeat",
                level = MtSupportLevel.NATIVE,
                nativeName = "ForEach",
                note = "Direct mapping to ForEach.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Column",
                level = MtSupportLevel.NATIVE,
                nativeName = "LinearLayout vertical",
                note = "Direct mapping to LinearLayout vertical.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Row",
                level = MtSupportLevel.NATIVE,
                nativeName = "LinearLayout horizontal",
                note = "Direct mapping to LinearLayout horizontal.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Box",
                level = MtSupportLevel.NATIVE,
                nativeName = "FrameLayout",
                note = "Direct mapping to FrameLayout.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Text",
                level = MtSupportLevel.NATIVE,
                nativeName = "TextView",
                note = "Direct mapping to TextView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Button",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialButton",
                note = "Direct mapping to MaterialButton.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Image",
                level = MtSupportLevel.NATIVE,
                nativeName = "ImageView",
                note = "Direct mapping to ImageView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Icon",
                level = MtSupportLevel.NATIVE,
                nativeName = "ImageView vector",
                note = "Direct mapping to ImageView vector.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "TextField",
                level = MtSupportLevel.NATIVE,
                nativeName = "TextInputLayout",
                note = "Direct mapping to TextInputLayout.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Switch",
                level = MtSupportLevel.NATIVE,
                nativeName = "SwitchMaterial",
                note = "Direct mapping to SwitchMaterial.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Checkbox",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialCheckBox",
                note = "Direct mapping to MaterialCheckBox.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Slider",
                level = MtSupportLevel.NATIVE,
                nativeName = "Slider",
                note = "Direct mapping to Slider.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Card",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialCardView",
                note = "Direct mapping to MaterialCardView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "List",
                level = MtSupportLevel.NATIVE,
                nativeName = "RecyclerView",
                note = "Direct mapping to RecyclerView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "ListItem",
                level = MtSupportLevel.NATIVE,
                nativeName = "list item layout",
                note = "Direct mapping to list item layout.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "TopBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialToolbar",
                note = "Direct mapping to MaterialToolbar.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "BottomBar",
                level = MtSupportLevel.NATIVE,
                nativeName = "BottomNavigationView",
                note = "Direct mapping to BottomNavigationView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Tabs",
                level = MtSupportLevel.NATIVE,
                nativeName = "TabLayout",
                note = "Direct mapping to TabLayout.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Chip",
                level = MtSupportLevel.NATIVE,
                nativeName = "Chip",
                note = "Direct mapping to Chip.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Fab",
                level = MtSupportLevel.NATIVE,
                nativeName = "FloatingActionButton",
                note = "Direct mapping to FloatingActionButton.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Dialog",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialAlertDialog",
                note = "Direct mapping to MaterialAlertDialog.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Spacer",
                level = MtSupportLevel.NATIVE,
                nativeName = "Space",
                note = "Direct mapping to Space.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Divider",
                level = MtSupportLevel.NATIVE,
                nativeName = "MaterialDivider",
                note = "Direct mapping to MaterialDivider.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Progress",
                level = MtSupportLevel.NATIVE,
                nativeName = "LinearProgressIndicator",
                note = "Direct mapping to LinearProgressIndicator.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Avatar",
                level = MtSupportLevel.NATIVE,
                nativeName = "ShapeableImageView",
                note = "Direct mapping to ShapeableImageView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Badge",
                level = MtSupportLevel.PARTIAL,
                nativeName = "BadgeDrawable",
                note = "badge drawable attached to an anchor",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Scaffold",
                level = MtSupportLevel.NATIVE,
                nativeName = "CoordinatorLayout",
                note = "Direct mapping to CoordinatorLayout.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Scroll",
                level = MtSupportLevel.NATIVE,
                nativeName = "NestedScrollView",
                note = "Direct mapping to NestedScrollView.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Grid",
                level = MtSupportLevel.NATIVE,
                nativeName = "RecyclerView grid",
                note = "Direct mapping to RecyclerView grid.",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "ComponentInstance",
                level = MtSupportLevel.PARTIAL,
                nativeName = "include layout",
                note = "include cannot pass typed arguments",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Conditional",
                level = MtSupportLevel.PARTIAL,
                nativeName = "visibility toggling",
                note = "visibility only, both branches inflate",
            ),
            MtKindSupport(
                target = MtTarget.ANDROID_XML,
                kind = "Repeat",
                level = MtSupportLevel.PARTIAL,
                nativeName = "adapter items",
                note = "requires an adapter written by hand",
            ),
        )

    /**
     * Support entry for a target and kind, or null for unknown kinds.
     */
    public fun support(
        target: MtTarget,
        kind: String,
    ): MtKindSupport? = entries.firstOrNull { it.target == target && it.kind == kind }

    /**
     * Support level, treating unknown kinds as unsupported.
     */
    public fun level(
        target: MtTarget,
        kind: String,
    ): MtSupportLevel = support(target, kind)?.level ?: MtSupportLevel.UNSUPPORTED

    /**
     * Entries for one target.
     */
    public fun forTarget(target: MtTarget): List<MtKindSupport> = entries.filter { it.target == target }

    /**
     * Entries for one kind across targets.
     */
    public fun forKind(kind: String): List<MtKindSupport> = entries.filter { it.kind == kind }

    /**
     * Kinds fully native on a target.
     */
    public fun nativeKinds(target: MtTarget): List<String> =
        forTarget(target).filter { it.level == MtSupportLevel.NATIVE }.map { it.kind }

    /**
     * Kinds only partially supported on a target.
     */
    public fun partialKinds(target: MtTarget): List<String> =
        forTarget(target).filter { it.level == MtSupportLevel.PARTIAL }.map { it.kind }

    /**
     * Fraction of kinds native on a target, zero to one.
     */
    public fun coverage(target: MtTarget): Double {
        val all = forTarget(target)
        if (all.isEmpty()) return 0.0
        return all.count { it.level == MtSupportLevel.NATIVE }.toDouble() / all.size
    }

    /**
     * Targets ranked by native coverage, best first.
     */
    public fun rankedTargets(): List<MtTarget> = MtTarget.entries.sortedByDescending { coverage(it) }
}

/**
 * Loss analysis: what a target cannot express faithfully in a document.
 */
public object MtLosses {
    /**
     * One lossy node for a target.
     */
    public data class Loss(
        val nodeId: MtId,
        val kind: String,
        val level: MtSupportLevel,
        val message: String,
    )

    /**
     * All losses of a document on a target.
     */
    public fun analyze(
        document: MtDocument,
        target: MtTarget,
    ): List<Loss> {
        val losses = mutableListOf<Loss>()
        for (node in MtDocumentOps.allNodes(document)) {
            val support = MtCapabilities.support(target, node.kind)
            when {
                support == null -> {
                    losses.add(
                        Loss(
                            node.id,
                            node.kind,
                            MtSupportLevel.UNSUPPORTED,
                            "Unknown kind " + node.kind + " cannot be generated for " + target.label,
                        ),
                    )
                }

                support.level != MtSupportLevel.NATIVE -> {
                    losses.add(
                        Loss(
                            node.id,
                            node.kind,
                            support.level,
                            node.kind + " on " + target.label + ": " + support.note,
                        ),
                    )
                }
            }
            losses.addAll(propLosses(node, target))
        }
        return losses
    }

    private fun propLosses(
        node: MtNode,
        target: MtTarget,
    ): List<Loss> {
        val losses = mutableListOf<Loss>()
        for (prop in node.props) {
            val reason =
                when {
                    target == MtTarget.ANDROID_XML && prop.value is MtValue.Binding -> {
                        "Bindings need data binding expressions in XML"
                    }

                    target == MtTarget.HTML_CSS &&
                        prop.name == MtProps.ON_CLICK &&
                        MtActions.parse(node.textProp(MtProps.ON_CLICK))?.verb !in
                        listOf("navigate", "push", null) -> {
                        "Static HTML cannot dispatch action " + node.textProp(MtProps.ON_CLICK)
                    }

                    target == MtTarget.ANDROID_XML &&
                        prop.name == "weight" &&
                        node.kind !in listOf(MtNodeKinds.COLUMN, MtNodeKinds.ROW) -> {
                        "Layout weight only applies inside linear layouts"
                    }

                    else -> {
                        null
                    }
                }
            if (reason != null) {
                losses.add(Loss(node.id, node.kind, MtSupportLevel.PARTIAL, reason))
            }
        }
        return losses
    }

    /**
     * Loss messages in the shape generation results carry.
     */
    public fun messages(
        document: MtDocument,
        target: MtTarget,
    ): List<String> = analyze(document, target).map { it.message }

    /**
     * True when the document generates losslessly for the target.
     */
    public fun isLossless(
        document: MtDocument,
        target: MtTarget,
    ): Boolean = analyze(document, target).isEmpty()

    /**
     * Loss count per target for the whole matrix.
     */
    public fun summary(document: MtDocument): Map<MtTarget, Int> =
        MtTarget.entries.associateWith { analyze(document, it).size }
}
