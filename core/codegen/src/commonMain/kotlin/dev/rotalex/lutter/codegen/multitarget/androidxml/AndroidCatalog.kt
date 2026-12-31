/**
 * Node, property, icon and theme catalogs used by the Android XML backend.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

/** Static description of one IR node kind and its Android view realization. */
internal data class AndroidNodeSpec(
    val kind: String,
    val viewTag: String,
    val viewClass: String,
    val container: Boolean,
    val description: String,
)

/** Every node kind understood by the Android XML backend. */
internal val androidNodeSpecs: Map<String, AndroidNodeSpec> =
    mapOf(
        "Column" to
            AndroidNodeSpec(
                "Column",
                "LinearLayout",
                "android.widget.LinearLayout",
                true,
                "Vertical linear stack.",
            ),
        "Row" to
            AndroidNodeSpec(
                "Row",
                "LinearLayout",
                "android.widget.LinearLayout",
                true,
                "Horizontal linear stack.",
            ),
        "Box" to
            AndroidNodeSpec(
                "Box",
                "FrameLayout",
                "android.widget.FrameLayout",
                true,
                "Overlapping children in a frame.",
            ),
        "Text" to AndroidNodeSpec("Text", "TextView", "android.widget.TextView", false, "Static or bound text."),
        "Button" to
            AndroidNodeSpec(
                "Button",
                "com.google.android.material.button.MaterialButton",
                "com.google.android.material.button.MaterialButton",
                true,
                "Material button.",
            ),
        "Image" to AndroidNodeSpec("Image", "ImageView", "android.widget.ImageView", false, "Drawable image."),
        "Icon" to AndroidNodeSpec("Icon", "ImageView", "android.widget.ImageView", false, "Icon drawable image."),
        "TextField" to
            AndroidNodeSpec(
                "TextField",
                "com.google.android.material.textfield.TextInputLayout",
                "com.google.android.material.textfield.TextInputLayout",
                false,
                "Material text input with hint and error.",
            ),
        "Switch" to
            AndroidNodeSpec(
                "Switch",
                "com.google.android.material.materialswitch.MaterialSwitch",
                "com.google.android.material.materialswitch.MaterialSwitch",
                false,
                "Material switch.",
            ),
        "Checkbox" to
            AndroidNodeSpec(
                "Checkbox",
                "com.google.android.material.checkbox.MaterialCheckBox",
                "com.google.android.material.checkbox.MaterialCheckBox",
                false,
                "Material checkbox.",
            ),
        "Slider" to
            AndroidNodeSpec(
                "Slider",
                "com.google.android.material.slider.Slider",
                "com.google.android.material.slider.Slider",
                false,
                "Material slider.",
            ),
        "Card" to
            AndroidNodeSpec(
                "Card",
                "com.google.android.material.card.MaterialCardView",
                "com.google.android.material.card.MaterialCardView",
                true,
                "Material card surface.",
            ),
        "List" to
            AndroidNodeSpec(
                "List",
                "androidx.recyclerview.widget.RecyclerView",
                "androidx.recyclerview.widget.RecyclerView",
                true,
                "Recycling item list.",
            ),
        "ListItem" to
            AndroidNodeSpec(
                "ListItem",
                "LinearLayout",
                "android.widget.LinearLayout",
                true,
                "Headline and supporting text row.",
            ),
        "TopBar" to
            AndroidNodeSpec(
                "TopBar",
                "com.google.android.material.appbar.MaterialToolbar",
                "com.google.android.material.appbar.MaterialToolbar",
                true,
                "Material toolbar.",
            ),
        "BottomBar" to
            AndroidNodeSpec(
                "BottomBar",
                "com.google.android.material.bottomnavigation.BottomNavigationView",
                "com.google.android.material.bottomnavigation.BottomNavigationView",
                true,
                "Bottom navigation view.",
            ),
        "Tabs" to
            AndroidNodeSpec(
                "Tabs",
                "com.google.android.material.tabs.TabLayout",
                "com.google.android.material.tabs.TabLayout",
                true,
                "Material tab strip.",
            ),
        "Chip" to
            AndroidNodeSpec(
                "Chip",
                "com.google.android.material.chip.Chip",
                "com.google.android.material.chip.Chip",
                false,
                "Material chip.",
            ),
        "Fab" to
            AndroidNodeSpec(
                "Fab",
                "com.google.android.material.floatingactionbutton.FloatingActionButton",
                "com.google.android.material.floatingactionbutton.FloatingActionButton",
                false,
                "Floating action button.",
            ),
        "Dialog" to
            AndroidNodeSpec(
                "Dialog",
                "FrameLayout",
                "android.widget.FrameLayout",
                true,
                "Dialog content inflated into an alert dialog.",
            ),
        "Spacer" to AndroidNodeSpec("Spacer", "Space", "android.widget.Space", false, "Fixed or weighted empty space."),
        "Divider" to AndroidNodeSpec("Divider", "View", "android.view.View", false, "Hairline separator view."),
        "Progress" to
            AndroidNodeSpec(
                "Progress",
                "com.google.android.material.progressindicator.LinearProgressIndicator",
                "com.google.android.material.progressindicator.LinearProgressIndicator",
                false,
                "Material progress indicator.",
            ),
        "Avatar" to
            AndroidNodeSpec(
                "Avatar",
                "com.google.android.material.imageview.ShapeableImageView",
                "com.google.android.material.imageview.ShapeableImageView",
                false,
                "Circular shapeable avatar.",
            ),
        "Badge" to
            AndroidNodeSpec("Badge", "TextView", "android.widget.TextView", true, "Badge text overlaid on content."),
        "Scaffold" to
            AndroidNodeSpec(
                "Scaffold",
                "androidx.coordinatorlayout.widget.CoordinatorLayout",
                "androidx.coordinatorlayout.widget.CoordinatorLayout",
                true,
                "Coordinator layout with app bar and fab.",
            ),
        "Scroll" to
            AndroidNodeSpec(
                "Scroll",
                "androidx.core.widget.NestedScrollView",
                "androidx.core.widget.NestedScrollView",
                true,
                "Nested scrolling container.",
            ),
        "Grid" to
            AndroidNodeSpec(
                "Grid",
                "GridLayout",
                "android.widget.GridLayout",
                true,
                "Static grid or recycling grid.",
            ),
        "ComponentInstance" to
            AndroidNodeSpec("ComponentInstance", "include", "android.view.View", true, "Included component layout."),
        "Conditional" to
            AndroidNodeSpec(
                "Conditional",
                "FrameLayout",
                "android.widget.FrameLayout",
                true,
                "Visibility controlled container.",
            ),
        "Repeat" to
            AndroidNodeSpec(
                "Repeat",
                "androidx.recyclerview.widget.RecyclerView",
                "androidx.recyclerview.widget.RecyclerView",
                true,
                "Recycling repeated item list.",
            ),
    )

/** Every property understood by the Android XML backend. */
internal val androidKnownProps: Set<String> =
    setOf(
        "text",
        "label",
        "placeholder",
        "color",
        "background",
        "fontSize",
        "fontWeight",
        "padding",
        "margin",
        "gap",
        "width",
        "height",
        "fillMaxWidth",
        "fillMaxHeight",
        "alignment",
        "arrangement",
        "cornerRadius",
        "elevation",
        "enabled",
        "visible",
        "contentDescription",
        "onClick",
        "route",
        "src",
        "icon",
        "checked",
        "value",
        "min",
        "max",
        "title",
        "subtitle",
        "supportingText",
        "headline",
        "component",
        "condition",
        "items",
        "itemKey",
        "columns",
        "selectedIndex",
        "variant",
        "inputType",
        "maxLines",
        "minLines",
        "singleLine",
        "alpha",
        "weight",
        "aspectRatio",
        "borderWidth",
        "borderColor",
        "tint",
        "size",
        "count",
        "indeterminate",
        "steps",
        "orientation",
        "direction",
        "selected",
        "readOnly",
        "error",
        "helperText",
        "leadingIcon",
        "trailingIcon",
        "shape",
        "overflow",
        "textAlign",
        "lineHeight",
        "letterSpacing",
        "offsetX",
        "offsetY",
        "rotation",
        "scale",
        "testTag",
        "role",
        "deepLink",
        "span",
        "cellSize",
        "contentScale",
        "strokeWidth",
        "thickness",
        "confirmLabel",
        "dismissLabel",
        "overline",
        "navigationIcon",
        "lazy",
    )

/** Icon names that resolve to generated placeholder drawables. */
internal val androidIconNames: Set<String> =
    setOf(
        "home",
        "search",
        "settings",
        "person",
        "favorite",
        "star",
        "add",
        "delete",
        "edit",
        "close",
        "check",
        "arrowback",
        "arrowforward",
        "menu",
        "morevert",
        "notifications",
        "mail",
        "phone",
        "calendar",
        "today",
        "locationon",
        "shoppingcart",
        "accountcircle",
        "lock",
        "visibility",
        "visibilityoff",
        "warning",
        "info",
        "error",
        "help",
        "refresh",
        "share",
        "download",
        "upload",
        "filterlist",
        "sort",
        "tune",
        "dashboard",
        "list",
        "gridview",
        "widgets",
        "palette",
        "brush",
        "image",
        "photocamera",
        "videocam",
        "mic",
        "musicnote",
        "playarrow",
        "pause",
        "stop",
        "skipnext",
        "skipprevious",
        "volumeup",
        "darkmode",
        "lightmode",
        "language",
        "translate",
        "attachfile",
        "send",
        "inbox",
        "archive",
        "label",
        "bookmark",
        "flag",
        "thumbup",
        "thumbdown",
        "comment",
        "chat",
        "group",
        "work",
        "school",
        "business",
        "store",
        "restaurant",
        "directionscar",
        "flight",
        "hotel",
        "map",
        "explore",
        "build",
        "science",
        "calculate",
        "code",
        "terminal",
        "security",
        "shield",
        "emojievents",
        "fitnesscenter",
        "spa",
        "eco",
        "bolt",
        "wifi",
        "bluetooth",
        "timer",
        "schedule",
        "history",
        "sync",
        "folder",
        "description",
        "article",
        "checklist",
        "taskalt",
        "keyboard",
        "print",
        "qrcode",
        "fingerprint",
        "payments",
        "creditcard",
        "savings",
        "receipt",
        "shoppingbag",
        "sell",
        "trendingup",
        "analytics",
        "piechart",
        "barchart",
        "showchart",
        "smartphone",
        "tablet",
        "computer",
        "tv",
        "watch",
        "headphones",
        "expandmore",
        "expandless",
        "chevronright",
        "chevronleft",
        "undo",
        "redo",
        "contentcopy",
        "draghandle",
        "swapvert",
        "zoomin",
        "zoomout",
        "fullscreen",
        "cast",
    )

/** Theme token names mapped to Material theme attributes. */
internal val androidThemeAttributes: Map<String, String> =
    mapOf(
        "primary" to "colorPrimary",
        "onprimary" to "colorOnPrimary",
        "primarycontainer" to "colorPrimaryContainer",
        "onprimarycontainer" to "colorOnPrimaryContainer",
        "secondary" to "colorSecondary",
        "onsecondary" to "colorOnSecondary",
        "secondarycontainer" to "colorSecondaryContainer",
        "onsecondarycontainer" to "colorOnSecondaryContainer",
        "tertiary" to "colorTertiary",
        "ontertiary" to "colorOnTertiary",
        "tertiarycontainer" to "colorTertiaryContainer",
        "ontertiarycontainer" to "colorOnTertiaryContainer",
        "error" to "colorError",
        "onerror" to "colorOnError",
        "errorcontainer" to "colorErrorContainer",
        "onerrorcontainer" to "colorOnErrorContainer",
        "background" to "android:colorBackground",
        "onbackground" to "colorOnBackground",
        "surface" to "colorSurface",
        "onsurface" to "colorOnSurface",
        "surfacevariant" to "colorSurfaceVariant",
        "onsurfacevariant" to "colorOnSurfaceVariant",
        "outline" to "colorOutline",
        "outlinevariant" to "colorOutlineVariant",
        "inversesurface" to "colorSurfaceInverse",
        "inverseonsurface" to "colorOnSurfaceInverse",
        "inverseprimary" to "colorPrimaryInverse",
        "surfacetint" to "colorSurface",
        "scrim" to "colorScrim",
    )

/** Gravity values for alignment names inside linear layouts. */
internal val androidGravities: Map<String, String> =
    mapOf(
        "start" to "start",
        "left" to "start",
        "center" to "center",
        "centerhorizontal" to "center_horizontal",
        "centerhorizontally" to "center_horizontal",
        "centervertical" to "center_vertical",
        "centervertically" to "center_vertical",
        "end" to "end",
        "right" to "end",
        "top" to "top",
        "bottom" to "bottom",
        "topleft" to "top|start",
        "topstart" to "top|start",
        "topcenter" to "top|center_horizontal",
        "topend" to "top|end",
        "topright" to "top|end",
        "centerleft" to "center_vertical|start",
        "centerstart" to "center_vertical|start",
        "centerright" to "center_vertical|end",
        "centerend" to "center_vertical|end",
        "bottomleft" to "bottom|start",
        "bottomstart" to "bottom|start",
        "bottomcenter" to "bottom|center_horizontal",
        "bottomend" to "bottom|end",
        "bottomright" to "bottom|end",
    )

/** Text gravity values for text alignment names. */
internal val androidTextGravities: Map<String, String> =
    mapOf(
        "start" to "start",
        "left" to "start",
        "center" to "center",
        "end" to "end",
        "right" to "end",
        "justify" to "start",
    )

/** Input type values for text field input kinds. */
internal val androidInputTypes: Map<String, String> =
    mapOf(
        "text" to "text",
        "email" to "textEmailAddress",
        "password" to "textPassword",
        "number" to "number",
        "decimal" to "numberDecimal",
        "phone" to "phone",
        "uri" to "textUri",
        "url" to "textUri",
        "search" to "text",
        "multiline" to "textMultiLine",
        "name" to "textPersonName",
        "postal" to "textPostalAddress",
        "date" to "date",
        "time" to "time",
    )

/** Scale type values for image content scale names. */
internal val androidScaleTypes: Map<String, String> =
    mapOf(
        "crop" to "centerCrop",
        "centercrop" to "centerCrop",
        "fit" to "fitCenter",
        "inside" to "centerInside",
        "fillbounds" to "fitXY",
        "fill" to "fitXY",
        "center" to "center",
        "none" to "center",
    )

/** Text appearance styles keyed by typography role. */
internal val androidTextAppearances: Map<String, String> =
    mapOf(
        "displaylarge" to "@style/TextAppearance.Material3.DisplayLarge",
        "displaymedium" to "@style/TextAppearance.Material3.DisplayMedium",
        "displaysmall" to "@style/TextAppearance.Material3.DisplaySmall",
        "headlinelarge" to "@style/TextAppearance.Material3.HeadlineLarge",
        "headlinemedium" to "@style/TextAppearance.Material3.HeadlineMedium",
        "headlinesmall" to "@style/TextAppearance.Material3.HeadlineSmall",
        "titlelarge" to "@style/TextAppearance.Material3.TitleLarge",
        "titlemedium" to "@style/TextAppearance.Material3.TitleMedium",
        "titlesmall" to "@style/TextAppearance.Material3.TitleSmall",
        "bodylarge" to "@style/TextAppearance.Material3.BodyLarge",
        "bodymedium" to "@style/TextAppearance.Material3.BodyMedium",
        "bodysmall" to "@style/TextAppearance.Material3.BodySmall",
        "labellarge" to "@style/TextAppearance.Material3.LabelLarge",
        "labelmedium" to "@style/TextAppearance.Material3.LabelMedium",
        "labelsmall" to "@style/TextAppearance.Material3.LabelSmall",
    )

/** Normalizes a catalog key by removing separators and lowercasing. */
internal fun androidCatalogKey(raw: String): String = raw.lowercase().filter { it.isLetterOrDigit() }

/** Returns the node spec for a kind, or null for an unknown kind. */
internal fun androidNodeSpec(kind: String): AndroidNodeSpec? = androidNodeSpecs[kind]

/** Returns whether a property name is understood by this backend. */
internal fun androidIsKnownProp(name: String): Boolean = name in androidKnownProps

/** Returns whether an icon name is in the known icon catalog. */
internal fun androidIsKnownIcon(raw: String): Boolean {
    val cleaned = raw.substringAfterLast('.').substringAfterLast('/')
    return androidCatalogKey(cleaned) in androidIconNames
}

/** Drawable resource name for an icon reference. */
internal fun androidIconDrawableName(raw: String): String {
    val cleaned = raw.substringAfterLast('/').substringBeforeLast('.')
    return "ic_" + androidResourceName(cleaned, "icon")
}

/** Theme attribute for a token name, when one exists. */
internal fun androidThemeAttribute(tokenName: String): String? {
    val leaf = tokenName.substringAfterLast('.').substringAfterLast('/')
    return androidThemeAttributes[androidCatalogKey(leaf)]
}

/** Whether a token name is scoped to the dark theme. */
internal fun androidIsDarkToken(name: String): Boolean = androidCatalogKey(name).startsWith("dark")

/** Whether a token name is scoped to the light theme. */
internal fun androidIsLightToken(name: String): Boolean = androidCatalogKey(name).startsWith("light")

/** Token name without a light or dark scope prefix. */
internal fun androidUnscopedTokenName(name: String): String {
    val segments = name.split('.', '/', '-').filter { it.isNotEmpty() }
    if (segments.isEmpty()) return name
    val head = androidCatalogKey(segments.first())
    return if (head == "dark" || head == "light") segments.drop(1).joinToString(".") else name
}
