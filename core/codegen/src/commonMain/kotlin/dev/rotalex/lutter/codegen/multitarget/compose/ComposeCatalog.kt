
package dev.rotalex.lutter.codegen.multitarget.compose

/**
 * Static description of one IR node kind and its Compose realization.
 */
internal data class ComposeNodeSpec(
    val kind: String,
    val composable: String,
    val importPath: String,
    val container: Boolean,
    val stateful: Boolean,
    val description: String,
)

/**
 * Static description of one supported IR property.
 */
internal data class ComposePropSpec(
    val name: String,
    val valueKind: String,
    val description: String,
)

/**
 * Node, property, icon and theme catalogs used by the Compose backend.
 *
 * Every node kind understood by the Compose backend.
 */
internal val composeNodeSpecs: Map<String, ComposeNodeSpec> =
    mapOf(
        "Column" to
            ComposeNodeSpec(
                "Column",
                "Column",
                "androidx.compose.foundation.layout.Column",
                true,
                false,
                "Vertical stack of children.",
            ),
        "Row" to
            ComposeNodeSpec(
                "Row",
                "Row",
                "androidx.compose.foundation.layout.Row",
                true,
                false,
                "Horizontal stack of children.",
            ),
        "Box" to
            ComposeNodeSpec(
                "Box",
                "Box",
                "androidx.compose.foundation.layout.Box",
                true,
                false,
                "Overlapping children aligned inside a box.",
            ),
        "Text" to
            ComposeNodeSpec("Text", "Text", "androidx.compose.material3.Text", false, false, "Static or bound text."),
        "Button" to
            ComposeNodeSpec(
                "Button",
                "Button",
                "androidx.compose.material3.Button",
                true,
                false,
                "Filled, outlined or text button.",
            ),
        "Image" to
            ComposeNodeSpec(
                "Image",
                "Image",
                "androidx.compose.foundation.Image",
                false,
                false,
                "Bitmap or vector image from a resource.",
            ),
        "Icon" to
            ComposeNodeSpec("Icon", "Icon", "androidx.compose.material3.Icon", false, false, "Material icon glyph."),
        "TextField" to
            ComposeNodeSpec(
                "TextField",
                "OutlinedTextField",
                "androidx.compose.material3.OutlinedTextField",
                false,
                true,
                "Editable single or multi line text input.",
            ),
        "Switch" to
            ComposeNodeSpec("Switch", "Switch", "androidx.compose.material3.Switch", false, true, "On off switch."),
        "Checkbox" to
            ComposeNodeSpec(
                "Checkbox",
                "Checkbox",
                "androidx.compose.material3.Checkbox",
                false,
                true,
                "Checkable box with optional label row.",
            ),
        "Slider" to
            ComposeNodeSpec(
                "Slider",
                "Slider",
                "androidx.compose.material3.Slider",
                false,
                true,
                "Continuous or stepped value slider.",
            ),
        "Card" to
            ComposeNodeSpec(
                "Card",
                "Card",
                "androidx.compose.material3.Card",
                true,
                false,
                "Elevated surface grouping children.",
            ),
        "List" to
            ComposeNodeSpec(
                "List",
                "LazyColumn",
                "androidx.compose.foundation.lazy.LazyColumn",
                true,
                false,
                "Vertically scrolling item list.",
            ),
        "ListItem" to
            ComposeNodeSpec(
                "ListItem",
                "ListItem",
                "androidx.compose.material3.ListItem",
                true,
                false,
                "Headline, supporting text and slots row.",
            ),
        "TopBar" to
            ComposeNodeSpec(
                "TopBar",
                "TopAppBar",
                "androidx.compose.material3.TopAppBar",
                true,
                false,
                "Top app bar with title and actions.",
            ),
        "BottomBar" to
            ComposeNodeSpec(
                "BottomBar",
                "NavigationBar",
                "androidx.compose.material3.NavigationBar",
                true,
                false,
                "Bottom navigation bar.",
            ),
        "Tabs" to
            ComposeNodeSpec(
                "Tabs",
                "TabRow",
                "androidx.compose.material3.TabRow",
                true,
                true,
                "Selectable tab strip with optional content.",
            ),
        "Chip" to
            ComposeNodeSpec(
                "Chip",
                "FilterChip",
                "androidx.compose.material3.FilterChip",
                false,
                true,
                "Compact selectable or assist chip.",
            ),
        "Fab" to
            ComposeNodeSpec(
                "Fab",
                "FloatingActionButton",
                "androidx.compose.material3.FloatingActionButton",
                true,
                false,
                "Floating action button.",
            ),
        "Dialog" to
            ComposeNodeSpec(
                "Dialog",
                "AlertDialog",
                "androidx.compose.material3.AlertDialog",
                true,
                true,
                "Modal alert dialog.",
            ),
        "Spacer" to
            ComposeNodeSpec(
                "Spacer",
                "Spacer",
                "androidx.compose.foundation.layout.Spacer",
                false,
                false,
                "Fixed or weighted empty space.",
            ),
        "Divider" to
            ComposeNodeSpec(
                "Divider",
                "HorizontalDivider",
                "androidx.compose.material3.HorizontalDivider",
                false,
                false,
                "Hairline separator.",
            ),
        "Progress" to
            ComposeNodeSpec(
                "Progress",
                "LinearProgressIndicator",
                "androidx.compose.material3.LinearProgressIndicator",
                false,
                false,
                "Linear or circular progress.",
            ),
        "Avatar" to
            ComposeNodeSpec(
                "Avatar",
                "Box",
                "androidx.compose.foundation.layout.Box",
                false,
                false,
                "Circular avatar with image or initials.",
            ),
        "Badge" to
            ComposeNodeSpec(
                "Badge",
                "Badge",
                "androidx.compose.material3.Badge",
                false,
                false,
                "Small count or dot badge.",
            ),
        "Scaffold" to
            ComposeNodeSpec(
                "Scaffold",
                "Scaffold",
                "androidx.compose.material3.Scaffold",
                true,
                false,
                "Screen scaffold with bars and content.",
            ),
        "Scroll" to
            ComposeNodeSpec(
                "Scroll",
                "Column",
                "androidx.compose.foundation.layout.Column",
                true,
                false,
                "Scrollable column or row.",
            ),
        "Grid" to
            ComposeNodeSpec(
                "Grid",
                "LazyVerticalGrid",
                "androidx.compose.foundation.lazy.grid.LazyVerticalGrid",
                true,
                false,
                "Lazy grid of cells.",
            ),
        "ComponentInstance" to
            ComposeNodeSpec("ComponentInstance", "", "", true, false, "Instantiation of a document component."),
        "Conditional" to ComposeNodeSpec("Conditional", "", "", true, false, "Children shown when a condition holds."),
        "Repeat" to ComposeNodeSpec("Repeat", "", "", true, false, "Children repeated for each item of a collection."),
    )

/** Every property understood by the Compose backend. */
internal val composePropSpecs: Map<String, ComposePropSpec> =
    mapOf(
        "text" to ComposePropSpec("text", "text", "Displayed or initial text."),
        "label" to ComposePropSpec("label", "text", "Label for inputs, buttons, tabs and chips."),
        "placeholder" to ComposePropSpec("placeholder", "text", "Hint shown while an input is empty."),
        "color" to ComposePropSpec("color", "color", "Foreground or content color."),
        "background" to ComposePropSpec("background", "color", "Background color."),
        "fontSize" to ComposePropSpec("fontSize", "dimension", "Text size in scalable pixels."),
        "fontWeight" to ComposePropSpec("fontWeight", "weight", "Numeric or named font weight."),
        "padding" to ComposePropSpec("padding", "insets", "Inner padding in density pixels."),
        "margin" to ComposePropSpec("margin", "insets", "Outer spacing, approximated with padding."),
        "gap" to ComposePropSpec("gap", "dimension", "Space between stacked children."),
        "width" to ComposePropSpec("width", "dimension", "Fixed width in density pixels."),
        "height" to ComposePropSpec("height", "dimension", "Fixed height in density pixels."),
        "fillMaxWidth" to ComposePropSpec("fillMaxWidth", "fraction", "Whether or how much width is filled."),
        "fillMaxHeight" to ComposePropSpec("fillMaxHeight", "fraction", "Whether or how much height is filled."),
        "alignment" to ComposePropSpec("alignment", "alignment", "Cross axis or content alignment."),
        "arrangement" to ComposePropSpec("arrangement", "arrangement", "Main axis arrangement of children."),
        "cornerRadius" to ComposePropSpec("cornerRadius", "dimension", "Corner radius for clipping and shapes."),
        "elevation" to ComposePropSpec("elevation", "dimension", "Shadow or tonal elevation."),
        "enabled" to ComposePropSpec("enabled", "boolean", "Interactive enabled state."),
        "visible" to ComposePropSpec("visible", "boolean", "Visibility condition or flag."),
        "contentDescription" to ComposePropSpec("contentDescription", "text", "Accessibility description."),
        "onClick" to ComposePropSpec("onClick", "action", "Name of the click action callback."),
        "route" to ComposePropSpec("route", "route", "Navigation route opened on activation."),
        "src" to ComposePropSpec("src", "resource", "Image or media source name or address."),
        "icon" to ComposePropSpec("icon", "icon", "Material icon name."),
        "checked" to ComposePropSpec("checked", "boolean", "Checked or selected state."),
        "value" to ComposePropSpec("value", "number", "Current numeric or text value."),
        "min" to ComposePropSpec("min", "number", "Minimum numeric value."),
        "max" to ComposePropSpec("max", "number", "Maximum numeric value."),
        "title" to ComposePropSpec("title", "text", "Title for bars, dialogs and cards."),
        "subtitle" to ComposePropSpec("subtitle", "text", "Secondary title text."),
        "supportingText" to ComposePropSpec("supportingText", "text", "Supporting text of a list item."),
        "headline" to ComposePropSpec("headline", "text", "Headline text of a list item."),
        "component" to ComposePropSpec("component", "component", "Component instantiated by a component instance."),
        "condition" to ComposePropSpec("condition", "binding", "Condition guarding conditional children."),
        "items" to ComposePropSpec("items", "collection", "Collection repeated or listed."),
        "itemKey" to ComposePropSpec("itemKey", "binding", "Stable key path for repeated items."),
        "columns" to ComposePropSpec("columns", "number", "Grid column count."),
        "selectedIndex" to ComposePropSpec("selectedIndex", "number", "Initially selected tab or bar index."),
        "variant" to ComposePropSpec("variant", "variant", "Visual variant such as outlined or text."),
        "inputType" to ComposePropSpec("inputType", "input", "Keyboard and input semantics."),
        "maxLines" to ComposePropSpec("maxLines", "number", "Maximum text lines."),
        "minLines" to ComposePropSpec("minLines", "number", "Minimum text lines."),
        "singleLine" to ComposePropSpec("singleLine", "boolean", "Whether text stays on one line."),
        "alpha" to ComposePropSpec("alpha", "number", "Opacity in the range zero to one."),
        "weight" to ComposePropSpec("weight", "number", "Layout weight inside a row or column."),
        "aspectRatio" to ComposePropSpec("aspectRatio", "number", "Width to height ratio."),
        "borderWidth" to ComposePropSpec("borderWidth", "dimension", "Border stroke width."),
        "borderColor" to ComposePropSpec("borderColor", "color", "Border stroke color."),
        "tint" to ComposePropSpec("tint", "color", "Icon or image tint."),
        "size" to ComposePropSpec("size", "dimension", "Square size for icons and avatars."),
        "count" to ComposePropSpec("count", "number", "Badge count."),
        "indeterminate" to ComposePropSpec("indeterminate", "boolean", "Indeterminate progress flag."),
        "steps" to ComposePropSpec("steps", "number", "Discrete slider steps."),
        "orientation" to ComposePropSpec("orientation", "variant", "Horizontal or vertical orientation."),
        "direction" to ComposePropSpec("direction", "variant", "Scroll or stack direction."),
        "selected" to ComposePropSpec("selected", "boolean", "Selected state alias."),
        "readOnly" to ComposePropSpec("readOnly", "boolean", "Read only input flag."),
        "error" to ComposePropSpec("error", "text", "Input error message."),
        "helperText" to ComposePropSpec("helperText", "text", "Input helper message."),
        "leadingIcon" to ComposePropSpec("leadingIcon", "icon", "Leading icon name."),
        "trailingIcon" to ComposePropSpec("trailingIcon", "icon", "Trailing icon name."),
        "shape" to ComposePropSpec("shape", "variant", "Shape variant name."),
        "overflow" to ComposePropSpec("overflow", "variant", "Text overflow behavior."),
        "textAlign" to ComposePropSpec("textAlign", "alignment", "Text alignment."),
        "lineHeight" to ComposePropSpec("lineHeight", "dimension", "Text line height."),
        "letterSpacing" to ComposePropSpec("letterSpacing", "dimension", "Text letter spacing."),
        "offsetX" to ComposePropSpec("offsetX", "dimension", "Horizontal offset."),
        "offsetY" to ComposePropSpec("offsetY", "dimension", "Vertical offset."),
        "rotation" to ComposePropSpec("rotation", "number", "Rotation in degrees."),
        "scale" to ComposePropSpec("scale", "number", "Uniform scale factor."),
        "testTag" to ComposePropSpec("testTag", "text", "Semantics test tag."),
        "role" to ComposePropSpec("role", "variant", "Accessibility role."),
        "deepLink" to ComposePropSpec("deepLink", "route", "Deep link pattern for a screen."),
    )

/** Material icon names keyed by the normalized IR icon name. */
internal val composeIconNames: Map<String, String> =
    mapOf(
        "home" to "Icons.Filled.Home",
        "search" to "Icons.Filled.Search",
        "settings" to "Icons.Filled.Settings",
        "person" to "Icons.Filled.Person",
        "favorite" to "Icons.Filled.Favorite",
        "star" to "Icons.Filled.Star",
        "add" to "Icons.Filled.Add",
        "delete" to "Icons.Filled.Delete",
        "edit" to "Icons.Filled.Edit",
        "close" to "Icons.Filled.Close",
        "check" to "Icons.Filled.Check",
        "arrowback" to "Icons.Filled.ArrowBack",
        "arrowforward" to "Icons.Filled.ArrowForward",
        "menu" to "Icons.Filled.Menu",
        "morevert" to "Icons.Filled.MoreVert",
        "notifications" to "Icons.Filled.Notifications",
        "mail" to "Icons.Filled.Mail",
        "phone" to "Icons.Filled.Phone",
        "calendar" to "Icons.Filled.Calendar",
        "today" to "Icons.Filled.Today",
        "locationon" to "Icons.Filled.LocationOn",
        "shoppingcart" to "Icons.Filled.ShoppingCart",
        "accountcircle" to "Icons.Filled.AccountCircle",
        "lock" to "Icons.Filled.Lock",
        "visibility" to "Icons.Filled.Visibility",
        "visibilityoff" to "Icons.Filled.VisibilityOff",
        "warning" to "Icons.Filled.Warning",
        "info" to "Icons.Filled.Info",
        "error" to "Icons.Filled.Error",
        "help" to "Icons.Filled.Help",
        "refresh" to "Icons.Filled.Refresh",
        "share" to "Icons.Filled.Share",
        "download" to "Icons.Filled.Download",
        "upload" to "Icons.Filled.Upload",
        "filterlist" to "Icons.Filled.FilterList",
        "sort" to "Icons.Filled.Sort",
        "tune" to "Icons.Filled.Tune",
        "dashboard" to "Icons.Filled.Dashboard",
        "list" to "Icons.Filled.List",
        "gridview" to "Icons.Filled.GridView",
        "viewmodule" to "Icons.Filled.ViewModule",
        "widgets" to "Icons.Filled.Widgets",
        "palette" to "Icons.Filled.Palette",
        "brush" to "Icons.Filled.Brush",
        "image" to "Icons.Filled.Image",
        "photocamera" to "Icons.Filled.PhotoCamera",
        "videocam" to "Icons.Filled.Videocam",
        "mic" to "Icons.Filled.Mic",
        "musicnote" to "Icons.Filled.MusicNote",
        "playarrow" to "Icons.Filled.PlayArrow",
        "pause" to "Icons.Filled.Pause",
        "stop" to "Icons.Filled.Stop",
        "skipnext" to "Icons.Filled.SkipNext",
        "skipprevious" to "Icons.Filled.SkipPrevious",
        "volumeup" to "Icons.Filled.VolumeUp",
        "brightnessdark" to "Icons.Filled.BrightnessDark",
        "darkmode" to "Icons.Filled.DarkMode",
        "lightmode" to "Icons.Filled.LightMode",
        "language" to "Icons.Filled.Language",
        "translate" to "Icons.Filled.Translate",
        "attachfile" to "Icons.Filled.AttachFile",
        "send" to "Icons.Filled.Send",
        "draft" to "Icons.Filled.Draft",
        "inbox" to "Icons.Filled.Inbox",
        "archive" to "Icons.Filled.Archive",
        "label" to "Icons.Filled.Label",
        "bookmark" to "Icons.Filled.Bookmark",
        "flag" to "Icons.Filled.Flag",
        "thumbup" to "Icons.Filled.ThumbUp",
        "thumbdown" to "Icons.Filled.ThumbDown",
        "comment" to "Icons.Filled.Comment",
        "chat" to "Icons.Filled.Chat",
        "forum" to "Icons.Filled.Forum",
        "group" to "Icons.Filled.Group",
        "groups" to "Icons.Filled.Groups",
        "work" to "Icons.Filled.Work",
        "school" to "Icons.Filled.School",
        "business" to "Icons.Filled.Business",
        "store" to "Icons.Filled.Store",
        "restaurant" to "Icons.Filled.Restaurant",
        "localcafe" to "Icons.Filled.LocalCafe",
        "directionscar" to "Icons.Filled.DirectionsCar",
        "flight" to "Icons.Filled.Flight",
        "hotel" to "Icons.Filled.Hotel",
        "map" to "Icons.Filled.Map",
        "explore" to "Icons.Filled.Explore",
        "compass" to "Icons.Filled.Compass",
        "build" to "Icons.Filled.Build",
        "handyman" to "Icons.Filled.Handyman",
        "science" to "Icons.Filled.Science",
        "calculate" to "Icons.Filled.Calculate",
        "code" to "Icons.Filled.Code",
        "terminal" to "Icons.Filled.Terminal",
        "bugreport" to "Icons.Filled.BugReport",
        "security" to "Icons.Filled.Security",
        "shield" to "Icons.Filled.Shield",
        "verified" to "Icons.Filled.Verified",
        "workspacepremium" to "Icons.Filled.WorkspacePremium",
        "emojievents" to "Icons.Filled.EmojiEvents",
        "sportsesports" to "Icons.Filled.SportsEsports",
        "fitnesscenter" to "Icons.Filled.FitnessCenter",
        "selfimprovement" to "Icons.Filled.SelfImprovement",
        "spa" to "Icons.Filled.Spa",
        "eco" to "Icons.Filled.Eco",
        "recycling" to "Icons.Filled.Recycling",
        "bolt" to "Icons.Filled.Bolt",
        "batteryfull" to "Icons.Filled.BatteryFull",
        "wifi" to "Icons.Filled.Wifi",
        "bluetooth" to "Icons.Filled.Bluetooth",
        "gpsfixed" to "Icons.Filled.GpsFixed",
        "timer" to "Icons.Filled.Timer",
        "schedule" to "Icons.Filled.Schedule",
        "history" to "Icons.Filled.History",
        "update" to "Icons.Filled.Update",
        "sync" to "Icons.Filled.Sync",
        "cloudupload" to "Icons.Filled.CloudUpload",
        "clouddownload" to "Icons.Filled.CloudDownload",
        "folder" to "Icons.Filled.Folder",
        "folderopen" to "Icons.Filled.FolderOpen",
        "description" to "Icons.Filled.Description",
        "article" to "Icons.Filled.Article",
        "note" to "Icons.Filled.Note",
        "stickynote" to "Icons.Filled.StickyNote",
        "checklist" to "Icons.Filled.Checklist",
        "taskalt" to "Icons.Filled.TaskAlt",
        "radiobuttonchecked" to "Icons.Filled.RadioButtonChecked",
        "toggleon" to "Icons.Filled.ToggleOn",
        "toggleoff" to "Icons.Filled.ToggleOff",
        "slidersettings" to "Icons.Filled.SliderSettings",
        "keyboard" to "Icons.Filled.Keyboard",
        "mouse" to "Icons.Filled.Mouse",
        "print" to "Icons.Filled.Print",
        "scanner" to "Icons.Filled.Scanner",
        "qrcode" to "Icons.Filled.QrCode",
        "barcode" to "Icons.Filled.Barcode",
        "fingerprint" to "Icons.Filled.Fingerprint",
        "face" to "Icons.Filled.Face",
        "recognition" to "Icons.Filled.Recognition",
        "payments" to "Icons.Filled.Payments",
        "creditcard" to "Icons.Filled.CreditCard",
        "accountbalance" to "Icons.Filled.AccountBalance",
        "savings" to "Icons.Filled.Savings",
        "receipt" to "Icons.Filled.Receipt",
        "shoppingbag" to "Icons.Filled.ShoppingBag",
        "sell" to "Icons.Filled.Sell",
        "pricechange" to "Icons.Filled.PriceChange",
        "trendingup" to "Icons.Filled.TrendingUp",
        "trendingdown" to "Icons.Filled.TrendingDown",
        "analytics" to "Icons.Filled.Analytics",
        "insights" to "Icons.Filled.Insights",
        "piechart" to "Icons.Filled.PieChart",
        "barchart" to "Icons.Filled.BarChart",
        "showchart" to "Icons.Filled.ShowChart",
        "tablechart" to "Icons.Filled.TableChart",
        "gridon" to "Icons.Filled.GridOn",
        "viewlist" to "Icons.Filled.ViewList",
        "viewcolumn" to "Icons.Filled.ViewColumn",
        "viewstream" to "Icons.Filled.ViewStream",
        "dashboardcustomize" to "Icons.Filled.DashboardCustomize",
        "web" to "Icons.Filled.Web",
        "apps" to "Icons.Filled.Apps",
        "smartphone" to "Icons.Filled.Smartphone",
        "tablet" to "Icons.Filled.Tablet",
        "computer" to "Icons.Filled.Computer",
        "desktopwindows" to "Icons.Filled.DesktopWindows",
        "tv" to "Icons.Filled.Tv",
        "watch" to "Icons.Filled.Watch",
        "headphones" to "Icons.Filled.Headphones",
        "speaker" to "Icons.Filled.Speaker",
        "keyboardarrowdown" to "Icons.Filled.KeyboardArrowDown",
        "keyboardarrowup" to "Icons.Filled.KeyboardArrowUp",
        "keyboardarrowleft" to "Icons.Filled.KeyboardArrowLeft",
        "keyboardarrowright" to "Icons.Filled.KeyboardArrowRight",
        "expandmore" to "Icons.Filled.ExpandMore",
        "expandless" to "Icons.Filled.ExpandLess",
        "chevronright" to "Icons.Filled.ChevronRight",
        "chevronleft" to "Icons.Filled.ChevronLeft",
        "firstpage" to "Icons.Filled.FirstPage",
        "lastpage" to "Icons.Filled.LastPage",
        "undo" to "Icons.Filled.Undo",
        "redo" to "Icons.Filled.Redo",
        "contentcopy" to "Icons.Filled.ContentCopy",
        "contentpaste" to "Icons.Filled.ContentPaste",
        "contentcut" to "Icons.Filled.ContentCut",
        "selectall" to "Icons.Filled.SelectAll",
        "draghandle" to "Icons.Filled.DragHandle",
        "reorder" to "Icons.Filled.Reorder",
        "swapvert" to "Icons.Filled.SwapVert",
        "swaphoriz" to "Icons.Filled.SwapHoriz",
        "unfoldmore" to "Icons.Filled.UnfoldMore",
        "unfoldless" to "Icons.Filled.UnfoldLess",
        "zoomin" to "Icons.Filled.ZoomIn",
        "zoomout" to "Icons.Filled.ZoomOut",
        "fullscreen" to "Icons.Filled.Fullscreen",
        "fullscreenexit" to "Icons.Filled.FullscreenExit",
        "pictureinpicture" to "Icons.Filled.PictureInPicture",
        "cast" to "Icons.Filled.Cast",
        "airplay" to "Icons.Filled.Airplay",
        "bluetoothaudio" to "Icons.Filled.BluetoothAudio",
    )

/** Theme token names that map onto Material 3 color scheme roles. */
internal val composeColorRoles: Map<String, String> =
    mapOf(
        "primary" to "primary",
        "onprimary" to "onPrimary",
        "primarycontainer" to "primaryContainer",
        "onprimarycontainer" to "onPrimaryContainer",
        "secondary" to "secondary",
        "onsecondary" to "onSecondary",
        "secondarycontainer" to "secondaryContainer",
        "onsecondarycontainer" to "onSecondaryContainer",
        "tertiary" to "tertiary",
        "ontertiary" to "onTertiary",
        "tertiarycontainer" to "tertiaryContainer",
        "ontertiarycontainer" to "onTertiaryContainer",
        "error" to "error",
        "onerror" to "onError",
        "errorcontainer" to "errorContainer",
        "onerrorcontainer" to "onErrorContainer",
        "background" to "background",
        "onbackground" to "onBackground",
        "surface" to "surface",
        "onsurface" to "onSurface",
        "surfacevariant" to "surfaceVariant",
        "onsurfacevariant" to "onSurfaceVariant",
        "surfacetint" to "surfaceTint",
        "inversesurface" to "inverseSurface",
        "inverseonsurface" to "inverseOnSurface",
        "inverseprimary" to "inversePrimary",
        "outline" to "outline",
        "outlinevariant" to "outlineVariant",
        "scrim" to "scrim",
        "surfacebright" to "surfaceBright",
        "surfacedim" to "surfaceDim",
        "surfacecontainer" to "surfaceContainer",
        "surfacecontainerhigh" to "surfaceContainerHigh",
        "surfacecontainerhighest" to "surfaceContainerHighest",
        "surfacecontainerlow" to "surfaceContainerLow",
        "surfacecontainerlowest" to "surfaceContainerLowest",
        "primaryfixed" to "primaryFixed",
        "primaryfixeddim" to "primaryFixedDim",
        "onprimaryfixed" to "onPrimaryFixed",
        "onprimaryfixedvariant" to "onPrimaryFixedVariant",
        "secondaryfixed" to "secondaryFixed",
        "secondaryfixeddim" to "secondaryFixedDim",
        "onsecondaryfixed" to "onSecondaryFixed",
        "onsecondaryfixedvariant" to "onSecondaryFixedVariant",
        "tertiaryfixed" to "tertiaryFixed",
        "tertiaryfixeddim" to "tertiaryFixedDim",
        "ontertiaryfixed" to "onTertiaryFixed",
        "ontertiaryfixedvariant" to "onTertiaryFixedVariant",
    )

/** Typography token names that map onto Material 3 text styles. */
internal val composeTypographyRoles: Map<String, String> =
    mapOf(
        "displaylarge" to "displayLarge",
        "displaymedium" to "displayMedium",
        "displaysmall" to "displaySmall",
        "headlinelarge" to "headlineLarge",
        "headlinemedium" to "headlineMedium",
        "headlinesmall" to "headlineSmall",
        "titlelarge" to "titleLarge",
        "titlemedium" to "titleMedium",
        "titlesmall" to "titleSmall",
        "bodylarge" to "bodyLarge",
        "bodymedium" to "bodyMedium",
        "bodysmall" to "bodySmall",
        "labellarge" to "labelLarge",
        "labelmedium" to "labelMedium",
        "labelsmall" to "labelSmall",
    )

/** Shape token names that map onto Material 3 shapes. */
internal val composeShapeRoles: Map<String, String> =
    mapOf(
        "extrasmall" to "extraSmall",
        "small" to "small",
        "medium" to "medium",
        "large" to "large",
        "extralarge" to "extraLarge",
    )

/** Horizontal alignment names mapped to Compose alignment expressions. */
internal val composeHorizontalAlignments: Map<String, String> =
    mapOf(
        "start" to "Alignment.Start",
        "left" to "Alignment.Start",
        "center" to "Alignment.CenterHorizontally",
        "centerhorizontally" to "Alignment.CenterHorizontally",
        "end" to "Alignment.End",
        "right" to "Alignment.End",
    )

/** Vertical alignment names mapped to Compose alignment expressions. */
internal val composeVerticalAlignments: Map<String, String> =
    mapOf(
        "top" to "Alignment.Top",
        "center" to "Alignment.CenterVertically",
        "centervertically" to "Alignment.CenterVertically",
        "bottom" to "Alignment.Bottom",
        "baseline" to "Alignment.CenterVertically",
    )

/** Box content alignment names mapped to Compose alignment expressions. */
internal val composeBoxAlignments: Map<String, String> =
    mapOf(
        "topleft" to "Alignment.TopStart",
        "topstart" to "Alignment.TopStart",
        "topcenter" to "Alignment.TopCenter",
        "topend" to "Alignment.TopEnd",
        "topright" to "Alignment.TopEnd",
        "centerleft" to "Alignment.CenterStart",
        "centerstart" to "Alignment.CenterStart",
        "center" to "Alignment.Center",
        "centerright" to "Alignment.CenterEnd",
        "centerend" to "Alignment.CenterEnd",
        "bottomleft" to "Alignment.BottomStart",
        "bottomstart" to "Alignment.BottomStart",
        "bottomcenter" to "Alignment.BottomCenter",
        "bottomend" to "Alignment.BottomEnd",
        "bottomright" to "Alignment.BottomEnd",
        "start" to "Alignment.CenterStart",
        "end" to "Alignment.CenterEnd",
        "top" to "Alignment.TopCenter",
        "bottom" to "Alignment.BottomCenter",
    )

/** Arrangement names mapped to Compose arrangement expressions. */
internal val composeArrangements: Map<String, String> =
    mapOf(
        "start" to "Arrangement.Start",
        "top" to "Arrangement.Top",
        "end" to "Arrangement.End",
        "bottom" to "Arrangement.Bottom",
        "center" to "Arrangement.Center",
        "spacebetween" to "Arrangement.SpaceBetween",
        "spacearound" to "Arrangement.SpaceAround",
        "spaceevenly" to "Arrangement.SpaceEvenly",
    )

/** Named font weights mapped to Compose font weight expressions. */
internal val composeFontWeights: Map<String, String> =
    mapOf(
        "thin" to "FontWeight.Thin",
        "extralight" to "FontWeight.ExtraLight",
        "light" to "FontWeight.Light",
        "normal" to "FontWeight.Normal",
        "regular" to "FontWeight.Normal",
        "medium" to "FontWeight.Medium",
        "semibold" to "FontWeight.SemiBold",
        "bold" to "FontWeight.Bold",
        "extrabold" to "FontWeight.ExtraBold",
        "black" to "FontWeight.Black",
    )

/** Text alignment names mapped to Compose text alignment expressions. */
internal val composeTextAlignments: Map<String, String> =
    mapOf(
        "start" to "TextAlign.Start",
        "left" to "TextAlign.Start",
        "center" to "TextAlign.Center",
        "end" to "TextAlign.End",
        "right" to "TextAlign.End",
        "justify" to "TextAlign.Justify",
    )

/** Keyboard type names mapped to Compose keyboard type expressions. */
internal val composeKeyboardTypes: Map<String, String> =
    mapOf(
        "text" to "KeyboardType.Text",
        "email" to "KeyboardType.Email",
        "password" to "KeyboardType.Password",
        "number" to "KeyboardType.Number",
        "decimal" to "KeyboardType.Decimal",
        "phone" to "KeyboardType.Phone",
        "uri" to "KeyboardType.Uri",
        "url" to "KeyboardType.Uri",
        "search" to "KeyboardType.Text",
        "multiline" to "KeyboardType.Text",
    )

/** Normalizes a catalog key by removing separators and lowercasing. */
internal fun composeCatalogKey(raw: String): String = raw.lowercase().filter { it.isLetterOrDigit() }

/** Returns the node spec for a kind, or null for an unknown kind. */
internal fun composeNodeSpec(kind: String): ComposeNodeSpec? = composeNodeSpecs[kind]

/** Returns whether a property name is understood by this backend. */
internal fun composeIsKnownProp(name: String): Boolean = name in composePropSpecs

/** Resolves an IR icon name to a Material icon expression. */
internal fun composeIconExpression(raw: String): String? {
    val cleaned = raw.substringAfterLast('.').substringAfterLast('/')
    return composeIconNames[composeCatalogKey(cleaned)]
}

/** Resolves a theme token name to a color scheme role, when one exists. */
internal fun composeColorRole(tokenName: String): String? {
    val leaf = tokenName.substringAfterLast('.').substringAfterLast('/')
    return composeColorRoles[composeCatalogKey(leaf)]
}

/** Resolves a theme token name to a typography role, when one exists. */
internal fun composeTypographyRole(tokenName: String): String? {
    val leaf = tokenName.substringAfterLast('.').substringAfterLast('/')
    return composeTypographyRoles[composeCatalogKey(leaf)]
}

/** Resolves a theme token name to a shape role, when one exists. */
internal fun composeShapeRole(tokenName: String): String? {
    val leaf = tokenName.substringAfterLast('.').substringAfterLast('/')
    return composeShapeRoles[composeCatalogKey(leaf)]
}
