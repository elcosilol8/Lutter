
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the MaterialToolbar widget. Material top app bar with title, navigation icon and menu.
 *
 * @property title Bar title text.
 * @property subtitle Bar subtitle text.
 * @property navigationIcon Navigation icon drawable.
 * @property menu Menu resource with actions.
 * @property titleTextColor Title text color.
 * @property subtitleTextColor Subtitle text color.
 * @property titleCentered Whether the title centers.
 * @property logo Logo drawable before the title.
 * @property logoDescription Logo content description.
 * @property contentInsetStart Content inset from the start.
 * @property elevation Bar elevation.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class MaterialToolbarDeepProps(
    val title: String = "",
    val subtitle: String = "",
    val navigationIcon: String = "",
    val menu: String = "",
    val titleTextColor: String = "",
    val subtitleTextColor: String = "",
    val titleCentered: Boolean = false,
    val logo: String = "",
    val logoDescription: String = "",
    val contentInsetStart: Float = 16f,
    val elevation: Float = 0f,
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/**
 * Deepening Android XML emitters for navigation widgets.
 *
 * Emitter for the MaterialToolbar widget: Material top app bar with title, navigation icon and menu.
 */
public object MaterialToolbarDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialToolbar"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.appbar.MaterialToolbar"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Toolbar"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "subtitle",
            "navigationIcon",
            "menu",
            "titleTextColor",
            "subtitleTextColor",
            "titleCentered",
            "logo",
            "logoDescription",
            "contentInsetStart",
            "elevation",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:title",
            "app:subtitle",
            "app:navigationIcon",
            "app:menu",
            "app:titleTextColor",
            "app:subtitleTextColor",
            "app:titleCentered",
            "app:logo",
            "app:logoDescription",
            "app:contentInsetStart",
            "app:elevation",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialToolbarDeepProps =
        MaterialToolbarDeepProps(title = "Home", navigationIcon = "@drawable/ic_menu", menu = "@menu/top_bar")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialToolbarDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialToolbarDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialToolbarDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.title.isNotEmpty()) attrs += "app:title" to props.title
        if (props.subtitle.isNotEmpty()) attrs += "app:subtitle" to props.subtitle
        if (props.navigationIcon.isNotEmpty()) attrs += "app:navigationIcon" to props.navigationIcon
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.titleTextColor.isNotEmpty()) {
            attrs +=
                "app:titleTextColor" to deepXmlResolveColorValue(props.titleTextColor)
        }
        if (props.subtitleTextColor.isNotEmpty()) {
            attrs +=
                "app:subtitleTextColor" to deepXmlResolveColorValue(props.subtitleTextColor)
        }
        if (props.titleCentered != false) attrs += "app:titleCentered" to props.titleCentered.toString()
        if (props.logo.isNotEmpty()) attrs += "app:logo" to props.logo
        if (props.logoDescription.isNotEmpty()) attrs += "app:logoDescription" to props.logoDescription
        if (props.contentInsetStart != 16f) attrs += "app:contentInsetStart" to deepXmlDp(props.contentInsetStart)
        if (props.elevation != 0f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialToolbar element for [props]. */
    public fun emit(
        props: MaterialToolbarDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialToolbarDeepProps,
        styleName: String = "Widget.App.MaterialToolbar",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.titleTextColor.isNotEmpty()) items["titleTextColor"] = deepXmlResolveColorValue(props.titleTextColor)
        if (props.subtitleTextColor.isNotEmpty()) {
            items["subtitleTextColor"] =
                deepXmlResolveColorValue(props.subtitleTextColor)
        }
        if (props.contentInsetStart != 16f) items["contentInsetStart"] = deepXmlDp(props.contentInsetStart)
        if (props.elevation != 0f) items["elevation"] = deepXmlDp(props.elevation)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialToolbar element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialToolbarDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        attrs += "app:title" to deepXmlPropertyBinding(variable, "title", twoWay = false)
        if (props.subtitle.isNotEmpty()) attrs += "app:subtitle" to props.subtitle
        if (props.navigationIcon.isNotEmpty()) attrs += "app:navigationIcon" to props.navigationIcon
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.titleTextColor.isNotEmpty()) {
            attrs +=
                "app:titleTextColor" to deepXmlResolveColorValue(props.titleTextColor)
        }
        if (props.subtitleTextColor.isNotEmpty()) {
            attrs +=
                "app:subtitleTextColor" to deepXmlResolveColorValue(props.subtitleTextColor)
        }
        if (props.titleCentered != false) attrs += "app:titleCentered" to props.titleCentered.toString()
        if (props.logo.isNotEmpty()) attrs += "app:logo" to props.logo
        if (props.logoDescription.isNotEmpty()) attrs += "app:logoDescription" to props.logoDescription
        if (props.contentInsetStart != 16f) attrs += "app:contentInsetStart" to deepXmlDp(props.contentInsetStart)
        if (props.elevation != 0f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialToolbarDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.navigationIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.navigationIcon), "navigationIcon")
        }
        if (props.menu.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.menu), "menu")
        if (props.titleTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.titleTextColor), "titleTextColor")
        }
        if (props.subtitleTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.subtitleTextColor), "subtitleTextColor")
        }
        if (props.logo.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.logo), "logo")
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Toolbar widget. AppCompat toolbar.
 *
 * @property title Bar title text.
 * @property subtitle Bar subtitle text.
 * @property navigationIcon Navigation icon drawable.
 * @property menu Menu resource with actions.
 * @property titleTextAppearance Title text appearance style.
 * @property popupTheme Popup menu theme overlay.
 * @property contentInsetStart Content inset from the start.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class ToolbarDeepProps(
    val title: String = "",
    val subtitle: String = "",
    val navigationIcon: String = "",
    val menu: String = "",
    val titleTextAppearance: String = "",
    val popupTheme: String = "",
    val contentInsetStart: Float = 16f,
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the Toolbar widget: AppCompat toolbar. */
public object ToolbarDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Toolbar"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.appcompat.widget.Toolbar"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "subtitle",
            "navigationIcon",
            "menu",
            "titleTextAppearance",
            "popupTheme",
            "contentInsetStart",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:title",
            "app:subtitle",
            "app:navigationIcon",
            "app:menu",
            "app:titleTextAppearance",
            "app:popupTheme",
            "app:contentInsetStart",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ToolbarDeepProps = ToolbarDeepProps(title = "Settings")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ToolbarDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ToolbarDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ToolbarDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.title.isNotEmpty()) attrs += "app:title" to props.title
        if (props.subtitle.isNotEmpty()) attrs += "app:subtitle" to props.subtitle
        if (props.navigationIcon.isNotEmpty()) attrs += "app:navigationIcon" to props.navigationIcon
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.titleTextAppearance.isNotEmpty()) attrs += "app:titleTextAppearance" to props.titleTextAppearance
        if (props.popupTheme.isNotEmpty()) attrs += "app:popupTheme" to props.popupTheme
        if (props.contentInsetStart != 16f) attrs += "app:contentInsetStart" to deepXmlDp(props.contentInsetStart)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Toolbar element for [props]. */
    public fun emit(
        props: ToolbarDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ToolbarDeepProps,
        styleName: String = "Widget.App.Toolbar",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.titleTextAppearance.isNotEmpty()) items["titleTextAppearance"] = props.titleTextAppearance
        if (props.contentInsetStart != 16f) items["contentInsetStart"] = deepXmlDp(props.contentInsetStart)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Toolbar element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ToolbarDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        attrs += "app:title" to deepXmlPropertyBinding(variable, "title", twoWay = false)
        if (props.subtitle.isNotEmpty()) attrs += "app:subtitle" to props.subtitle
        if (props.navigationIcon.isNotEmpty()) attrs += "app:navigationIcon" to props.navigationIcon
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.titleTextAppearance.isNotEmpty()) attrs += "app:titleTextAppearance" to props.titleTextAppearance
        if (props.popupTheme.isNotEmpty()) attrs += "app:popupTheme" to props.popupTheme
        if (props.contentInsetStart != 16f) attrs += "app:contentInsetStart" to deepXmlDp(props.contentInsetStart)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ToolbarDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.navigationIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.navigationIcon), "navigationIcon")
        }
        if (props.menu.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.menu), "menu")
        if (props.titleTextAppearance.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.titleTextAppearance), "titleTextAppearance")
        }
        if (props.popupTheme.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.popupTheme), "popupTheme")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the AppBarLayout widget. Container coordinating collapsing toolbars with scrolling content.
 *
 * @property elevation App bar elevation.
 * @property liftOnScroll Whether the bar lifts while content scrolls.
 * @property liftOnScrollTargetViewId Scrolling view driving the lift.
 * @property expanded Whether the bar starts expanded.
 * @property statusBarForeground Status bar foreground drawable.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class AppBarLayoutDeepProps(
    val elevation: Float = 0f,
    val liftOnScroll: Boolean = false,
    val liftOnScrollTargetViewId: String = "",
    val expanded: Boolean = true,
    val statusBarForeground: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the AppBarLayout widget: Container coordinating collapsing toolbars with scrolling content. */
public object AppBarLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "AppBarLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.appbar.AppBarLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "elevation",
            "liftOnScroll",
            "liftOnScrollTargetViewId",
            "expanded",
            "statusBarForeground",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:elevation",
            "app:liftOnScroll",
            "app:liftOnScrollTargetViewId",
            "app:expanded",
            "app:statusBarForeground",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AppBarLayoutDeepProps =
        AppBarLayoutDeepProps(
            liftOnScroll = true,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: AppBarLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: AppBarLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: AppBarLayoutDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.elevation != 0f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.liftOnScroll != false) attrs += "app:liftOnScroll" to props.liftOnScroll.toString()
        if (props.liftOnScrollTargetViewId.isNotEmpty()) {
            attrs +=
                "app:liftOnScrollTargetViewId" to deepXmlIdReference(props.liftOnScrollTargetViewId)
        }
        if (props.expanded != true) attrs += "app:expanded" to props.expanded.toString()
        if (props.statusBarForeground.isNotEmpty()) attrs += "app:statusBarForeground" to props.statusBarForeground
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the AppBarLayout element for [props]. */
    public fun emit(
        props: AppBarLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: AppBarLayoutDeepProps,
        styleName: String = "Widget.App.AppBarLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.elevation != 0f) items["elevation"] = deepXmlDp(props.elevation)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the AppBarLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: AppBarLayoutDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.elevation != 0f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.liftOnScroll != false) attrs += "app:liftOnScroll" to props.liftOnScroll.toString()
        if (props.liftOnScrollTargetViewId.isNotEmpty()) {
            attrs +=
                "app:liftOnScrollTargetViewId" to deepXmlIdReference(props.liftOnScrollTargetViewId)
        }
        if (props.expanded != true) attrs += "app:expanded" to props.expanded.toString()
        if (props.statusBarForeground.isNotEmpty()) attrs += "app:statusBarForeground" to props.statusBarForeground
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: AppBarLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.statusBarForeground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.statusBarForeground), "statusBarForeground")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the CollapsingToolbarLayout widget. Collapsing toolbar with parallax and title scaling.
 *
 * @property title Collapsing title text.
 * @property expandedTitleGravity Expanded title gravity.
 * @property collapsedTitleGravity Collapsed title gravity.
 * @property contentScrim Scrim drawable when collapsed.
 * @property statusBarScrim Status bar scrim drawable.
 * @property expandedTitleMarginStart Expanded title start margin.
 * @property expandedTitleMarginBottom Expanded title bottom margin.
 * @property titleEnabled Whether the collapsing title is enabled.
 * @property scrimAnimationDuration Scrim animation duration in milliseconds.
 * @property toolbarId Id of the toolbar child.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class CollapsingToolbarLayoutDeepProps(
    val title: String = "",
    val expandedTitleGravity: String = "start",
    val collapsedTitleGravity: String = "start",
    val contentScrim: String = "",
    val statusBarScrim: String = "",
    val expandedTitleMarginStart: Float = 16f,
    val expandedTitleMarginBottom: Float = 16f,
    val titleEnabled: Boolean = true,
    val scrimAnimationDuration: Int = 600,
    val toolbarId: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the CollapsingToolbarLayout widget: Collapsing toolbar with parallax and title scaling. */
public object CollapsingToolbarLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CollapsingToolbarLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.appbar.CollapsingToolbarLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "title",
            "expandedTitleGravity",
            "collapsedTitleGravity",
            "contentScrim",
            "statusBarScrim",
            "expandedTitleMarginStart",
            "expandedTitleMarginBottom",
            "titleEnabled",
            "scrimAnimationDuration",
            "toolbarId",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:title",
            "app:expandedTitleGravity",
            "app:collapsedTitleGravity",
            "app:contentScrim",
            "app:statusBarScrim",
            "app:expandedTitleMarginStart",
            "app:expandedTitleMarginBottom",
            "app:titleEnabled",
            "app:scrimAnimationDuration",
            "app:toolbarId",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CollapsingToolbarLayoutDeepProps =
        CollapsingToolbarLayoutDeepProps(
            title = "Discover",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CollapsingToolbarLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CollapsingToolbarLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CollapsingToolbarLayoutDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.title.isNotEmpty()) attrs += "app:title" to props.title
        if (props.expandedTitleGravity != "start") attrs += "app:expandedTitleGravity" to props.expandedTitleGravity
        if (props.collapsedTitleGravity != "start") attrs += "app:collapsedTitleGravity" to props.collapsedTitleGravity
        if (props.contentScrim.isNotEmpty()) attrs += "app:contentScrim" to props.contentScrim
        if (props.statusBarScrim.isNotEmpty()) attrs += "app:statusBarScrim" to props.statusBarScrim
        if (props.expandedTitleMarginStart !=
            16f
        ) {
            attrs += "app:expandedTitleMarginStart" to deepXmlDp(props.expandedTitleMarginStart)
        }
        if (props.expandedTitleMarginBottom !=
            16f
        ) {
            attrs += "app:expandedTitleMarginBottom" to deepXmlDp(props.expandedTitleMarginBottom)
        }
        if (props.titleEnabled != true) attrs += "app:titleEnabled" to props.titleEnabled.toString()
        if (props.scrimAnimationDuration !=
            600
        ) {
            attrs += "app:scrimAnimationDuration" to props.scrimAnimationDuration.toString()
        }
        if (props.toolbarId.isNotEmpty()) attrs += "app:toolbarId" to deepXmlIdReference(props.toolbarId)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CollapsingToolbarLayout element for [props]. */
    public fun emit(
        props: CollapsingToolbarLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CollapsingToolbarLayoutDeepProps,
        styleName: String = "Widget.App.CollapsingToolbarLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.expandedTitleMarginStart !=
            16f
        ) {
            items["expandedTitleMarginStart"] = deepXmlDp(props.expandedTitleMarginStart)
        }
        if (props.expandedTitleMarginBottom !=
            16f
        ) {
            items["expandedTitleMarginBottom"] = deepXmlDp(props.expandedTitleMarginBottom)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CollapsingToolbarLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CollapsingToolbarLayoutDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.title.isNotEmpty()) attrs += "app:title" to props.title
        if (props.expandedTitleGravity != "start") attrs += "app:expandedTitleGravity" to props.expandedTitleGravity
        if (props.collapsedTitleGravity != "start") attrs += "app:collapsedTitleGravity" to props.collapsedTitleGravity
        if (props.contentScrim.isNotEmpty()) attrs += "app:contentScrim" to props.contentScrim
        if (props.statusBarScrim.isNotEmpty()) attrs += "app:statusBarScrim" to props.statusBarScrim
        if (props.expandedTitleMarginStart !=
            16f
        ) {
            attrs += "app:expandedTitleMarginStart" to deepXmlDp(props.expandedTitleMarginStart)
        }
        if (props.expandedTitleMarginBottom !=
            16f
        ) {
            attrs += "app:expandedTitleMarginBottom" to deepXmlDp(props.expandedTitleMarginBottom)
        }
        if (props.titleEnabled != true) attrs += "app:titleEnabled" to props.titleEnabled.toString()
        if (props.scrimAnimationDuration !=
            600
        ) {
            attrs += "app:scrimAnimationDuration" to props.scrimAnimationDuration.toString()
        }
        if (props.toolbarId.isNotEmpty()) attrs += "app:toolbarId" to deepXmlIdReference(props.toolbarId)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CollapsingToolbarLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.expandedTitleGravity !in
            setOf("start", "center", "end", "bottom")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "collapsingToolbarLayout.expandedTitleGravity.enum",
                    "CollapsingToolbarLayout expandedTitleGravity must be one of the supported values",
                    prop = "expandedTitleGravity",
                )
        }
        if (props.collapsedTitleGravity !in
            setOf("start", "center", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "collapsingToolbarLayout.collapsedTitleGravity.enum",
                    "CollapsingToolbarLayout collapsedTitleGravity must be one of the supported values",
                    prop = "collapsedTitleGravity",
                )
        }
        if (props.contentScrim.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.contentScrim), "contentScrim")
        }
        if (props.statusBarScrim.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.statusBarScrim), "statusBarScrim")
        }
        if (props.scrimAnimationDuration <
            0
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "collapsingToolbar.scrimDuration.negative",
                    "Scrim duration must not be negative",
                    prop = "scrimAnimationDuration",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the BottomNavigationView widget. Material bottom navigation bar with menu destinations.
 *
 * @property menu Menu resource with destinations.
 * @property itemIconTint Destination icon tint selector.
 * @property itemTextColor Destination label color selector.
 * @property labelVisibilityMode Label visibility behavior.
 * @property itemActiveIndicatorStyle Active indicator style.
 * @property itemRippleColor Item ripple color.
 * @property elevation Bar elevation.
 * @property selectedItemId Initially selected destination id.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class BottomNavigationViewDeepProps(
    val menu: String = "",
    val itemIconTint: String = "",
    val itemTextColor: String = "",
    val labelVisibilityMode: String = "auto",
    val itemActiveIndicatorStyle: String = "",
    val itemRippleColor: String = "",
    val elevation: Float = 8f,
    val selectedItemId: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the BottomNavigationView widget: Material bottom navigation bar with menu destinations. */
public object BottomNavigationViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "BottomNavigationView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.bottomnavigation.BottomNavigationView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.BottomNavigationView"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "menu",
            "itemIconTint",
            "itemTextColor",
            "labelVisibilityMode",
            "itemActiveIndicatorStyle",
            "itemRippleColor",
            "elevation",
            "selectedItemId",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:menu",
            "app:itemIconTint",
            "app:itemTextColor",
            "app:labelVisibilityMode",
            "app:itemActiveIndicatorStyle",
            "app:itemRippleColor",
            "app:elevation",
            "app:selectedItemId",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BottomNavigationViewDeepProps =
        BottomNavigationViewDeepProps(menu = "@menu/bottom_navigation", selectedItemId = "@id/navHome")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: BottomNavigationViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: BottomNavigationViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: BottomNavigationViewDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.itemIconTint.isNotEmpty()) attrs += "app:itemIconTint" to props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) attrs += "app:itemTextColor" to props.itemTextColor
        if (props.labelVisibilityMode != "auto") attrs += "app:labelVisibilityMode" to props.labelVisibilityMode
        if (props.itemActiveIndicatorStyle.isNotEmpty()) {
            attrs +=
                "app:itemActiveIndicatorStyle" to props.itemActiveIndicatorStyle
        }
        if (props.itemRippleColor.isNotEmpty()) {
            attrs +=
                "app:itemRippleColor" to deepXmlResolveColorValue(props.itemRippleColor)
        }
        if (props.elevation != 8f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.selectedItemId.isNotEmpty()) attrs += "app:selectedItemId" to deepXmlIdReference(props.selectedItemId)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the BottomNavigationView element for [props]. */
    public fun emit(
        props: BottomNavigationViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: BottomNavigationViewDeepProps,
        styleName: String = "Widget.App.BottomNavigationView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.itemIconTint.isNotEmpty()) items["itemIconTint"] = props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) items["itemTextColor"] = props.itemTextColor
        if (props.itemActiveIndicatorStyle.isNotEmpty()) {
            items["itemActiveIndicatorStyle"] =
                props.itemActiveIndicatorStyle
        }
        if (props.itemRippleColor.isNotEmpty()) {
            items["itemRippleColor"] =
                deepXmlResolveColorValue(props.itemRippleColor)
        }
        if (props.elevation != 8f) items["elevation"] = deepXmlDp(props.elevation)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the BottomNavigationView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: BottomNavigationViewDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.itemIconTint.isNotEmpty()) attrs += "app:itemIconTint" to props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) attrs += "app:itemTextColor" to props.itemTextColor
        if (props.labelVisibilityMode != "auto") attrs += "app:labelVisibilityMode" to props.labelVisibilityMode
        if (props.itemActiveIndicatorStyle.isNotEmpty()) {
            attrs +=
                "app:itemActiveIndicatorStyle" to props.itemActiveIndicatorStyle
        }
        if (props.itemRippleColor.isNotEmpty()) {
            attrs +=
                "app:itemRippleColor" to deepXmlResolveColorValue(props.itemRippleColor)
        }
        if (props.elevation != 8f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.selectedItemId.isNotEmpty()) attrs += "app:selectedItemId" to deepXmlIdReference(props.selectedItemId)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BottomNavigationViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.menu.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.menu), "menu")
        if (props.itemIconTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemIconTint), "itemIconTint")
        }
        if (props.itemTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemTextColor), "itemTextColor")
        }
        if (props.labelVisibilityMode !in
            setOf("auto", "labeled", "unlabeled", "selected")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "bottomNavigationView.labelVisibilityMode.enum",
                    "BottomNavigationView labelVisibilityMode must be one of the supported values",
                    prop = "labelVisibilityMode",
                )
        }
        if (props.itemActiveIndicatorStyle.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemActiveIndicatorStyle), "itemActiveIndicatorStyle")
        }
        if (props.itemRippleColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemRippleColor), "itemRippleColor")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the NavigationRailView widget. Material navigation rail for larger screens.
 *
 * @property menu Menu resource with destinations.
 * @property headerLayout Header layout resource above destinations.
 * @property labelVisibilityMode Label visibility behavior.
 * @property itemGravity Destination gravity inside the rail.
 * @property menuGravity Menu gravity inside the rail.
 * @property selectedItemId Initially selected destination id.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class NavigationRailViewDeepProps(
    val menu: String = "",
    val headerLayout: String = "",
    val labelVisibilityMode: String = "labeled",
    val itemGravity: String = "start",
    val menuGravity: String = "start",
    val selectedItemId: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the NavigationRailView widget: Material navigation rail for larger screens. */
public object NavigationRailViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "NavigationRailView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.navigationrail.NavigationRailView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "menu",
            "headerLayout",
            "labelVisibilityMode",
            "itemGravity",
            "menuGravity",
            "selectedItemId",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:menu",
            "app:headerLayout",
            "app:labelVisibilityMode",
            "app:itemGravity",
            "app:menuGravity",
            "app:selectedItemId",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationRailViewDeepProps = NavigationRailViewDeepProps(menu = "@menu/navigation_rail")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: NavigationRailViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: NavigationRailViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: NavigationRailViewDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.headerLayout.isNotEmpty()) attrs += "app:headerLayout" to props.headerLayout
        if (props.labelVisibilityMode != "labeled") attrs += "app:labelVisibilityMode" to props.labelVisibilityMode
        if (props.itemGravity != "start") attrs += "app:itemGravity" to props.itemGravity
        if (props.menuGravity != "start") attrs += "app:menuGravity" to props.menuGravity
        if (props.selectedItemId.isNotEmpty()) attrs += "app:selectedItemId" to deepXmlIdReference(props.selectedItemId)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the NavigationRailView element for [props]. */
    public fun emit(
        props: NavigationRailViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: NavigationRailViewDeepProps,
        styleName: String = "Widget.App.NavigationRailView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the NavigationRailView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: NavigationRailViewDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.headerLayout.isNotEmpty()) attrs += "app:headerLayout" to props.headerLayout
        if (props.labelVisibilityMode != "labeled") attrs += "app:labelVisibilityMode" to props.labelVisibilityMode
        if (props.itemGravity != "start") attrs += "app:itemGravity" to props.itemGravity
        if (props.menuGravity != "start") attrs += "app:menuGravity" to props.menuGravity
        if (props.selectedItemId.isNotEmpty()) attrs += "app:selectedItemId" to deepXmlIdReference(props.selectedItemId)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationRailViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.menu.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.menu), "menu")
        if (props.headerLayout.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.headerLayout), "headerLayout")
        }
        if (props.labelVisibilityMode !in
            setOf("auto", "labeled", "unlabeled", "selected")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "navigationRailView.labelVisibilityMode.enum",
                    "NavigationRailView labelVisibilityMode must be one of the supported values",
                    prop = "labelVisibilityMode",
                )
        }
        if (props.itemGravity !in
            setOf("start", "center", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "navigationRailView.itemGravity.enum",
                    "NavigationRailView itemGravity must be one of the supported values",
                    prop = "itemGravity",
                )
        }
        if (props.menuGravity !in
            setOf("start", "center", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "navigationRailView.menuGravity.enum",
                    "NavigationRailView menuGravity must be one of the supported values",
                    prop = "menuGravity",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the NavigationView widget. Material navigation drawer sheet with header and menu.
 *
 * @property menu Menu resource with destinations.
 * @property headerLayout Header layout resource.
 * @property itemIconTint Destination icon tint selector.
 * @property itemTextColor Destination label color selector.
 * @property itemBackground Destination background drawable.
 * @property checkedItemId Initially checked destination id.
 * @property elevation Drawer elevation.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class NavigationViewDeepProps(
    val menu: String = "",
    val headerLayout: String = "",
    val itemIconTint: String = "",
    val itemTextColor: String = "",
    val itemBackground: String = "",
    val checkedItemId: String = "",
    val elevation: Float = 16f,
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the NavigationView widget: Material navigation drawer sheet with header and menu. */
public object NavigationViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "NavigationView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.navigation.NavigationView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "menu",
            "headerLayout",
            "itemIconTint",
            "itemTextColor",
            "itemBackground",
            "checkedItemId",
            "elevation",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:menu",
            "app:headerLayout",
            "app:itemIconTint",
            "app:itemTextColor",
            "app:itemBackground",
            "app:checkedItem",
            "app:elevation",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NavigationViewDeepProps =
        NavigationViewDeepProps(menu = "@menu/drawer", headerLayout = "@layout/drawer_header")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: NavigationViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: NavigationViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: NavigationViewDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.headerLayout.isNotEmpty()) attrs += "app:headerLayout" to props.headerLayout
        if (props.itemIconTint.isNotEmpty()) attrs += "app:itemIconTint" to props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) attrs += "app:itemTextColor" to props.itemTextColor
        if (props.itemBackground.isNotEmpty()) attrs += "app:itemBackground" to props.itemBackground
        if (props.checkedItemId.isNotEmpty()) attrs += "app:checkedItem" to deepXmlIdReference(props.checkedItemId)
        if (props.elevation != 16f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the NavigationView element for [props]. */
    public fun emit(
        props: NavigationViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: NavigationViewDeepProps,
        styleName: String = "Widget.App.NavigationView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.itemIconTint.isNotEmpty()) items["itemIconTint"] = props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) items["itemTextColor"] = props.itemTextColor
        if (props.itemBackground.isNotEmpty()) items["itemBackground"] = props.itemBackground
        if (props.elevation != 16f) items["elevation"] = deepXmlDp(props.elevation)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the NavigationView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: NavigationViewDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.menu.isNotEmpty()) attrs += "app:menu" to props.menu
        if (props.headerLayout.isNotEmpty()) attrs += "app:headerLayout" to props.headerLayout
        if (props.itemIconTint.isNotEmpty()) attrs += "app:itemIconTint" to props.itemIconTint
        if (props.itemTextColor.isNotEmpty()) attrs += "app:itemTextColor" to props.itemTextColor
        if (props.itemBackground.isNotEmpty()) attrs += "app:itemBackground" to props.itemBackground
        if (props.checkedItemId.isNotEmpty()) attrs += "app:checkedItem" to deepXmlIdReference(props.checkedItemId)
        if (props.elevation != 16f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NavigationViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.menu.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.menu), "menu")
        if (props.headerLayout.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.headerLayout), "headerLayout")
        }
        if (props.itemIconTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemIconTint), "itemIconTint")
        }
        if (props.itemTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemTextColor), "itemTextColor")
        }
        if (props.itemBackground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.itemBackground), "itemBackground")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the DrawerLayout widget. Layout hosting a sliding drawer over main content.
 *
 * @property scrimColor Scrim color behind the open drawer.
 * @property drawerElevation Drawer elevation.
 * @property openDrawer Gravity of the drawer opened at start.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class DrawerLayoutDeepProps(
    val scrimColor: String = "",
    val drawerElevation: Float = 16f,
    val openDrawer: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the DrawerLayout widget: Layout hosting a sliding drawer over main content. */
public object DrawerLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "DrawerLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.drawerlayout.widget.DrawerLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "scrimColor",
            "drawerElevation",
            "openDrawer",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> = listOf("app:scrimColor", "app:drawerElevation", "app:openDrawer")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DrawerLayoutDeepProps =
        DrawerLayoutDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: DrawerLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: DrawerLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: DrawerLayoutDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.scrimColor.isNotEmpty()) attrs += "app:scrimColor" to deepXmlResolveColorValue(props.scrimColor)
        if (props.drawerElevation != 16f) attrs += "app:drawerElevation" to deepXmlDp(props.drawerElevation)
        if (props.openDrawer.isNotEmpty()) attrs += "app:openDrawer" to props.openDrawer
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the DrawerLayout element for [props]. */
    public fun emit(
        props: DrawerLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: DrawerLayoutDeepProps,
        styleName: String = "Widget.App.DrawerLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the DrawerLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: DrawerLayoutDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.scrimColor.isNotEmpty()) attrs += "app:scrimColor" to deepXmlResolveColorValue(props.scrimColor)
        if (props.drawerElevation != 16f) attrs += "app:drawerElevation" to deepXmlDp(props.drawerElevation)
        if (props.openDrawer.isNotEmpty()) attrs += "app:openDrawer" to props.openDrawer
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DrawerLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.scrimColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.scrimColor), "scrimColor")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TabLayout widget. Material tab strip with indicator and scroll modes.
 *
 * @property tabMode Tab layout mode.
 * @property tabGravity Tab gravity inside the strip.
 * @property tabIndicatorColor Indicator color.
 * @property tabIndicatorHeight Indicator height.
 * @property tabIndicatorFullWidth Whether the indicator spans the tab width.
 * @property tabSelectedTextColor Selected tab text color.
 * @property tabTextColor Unselected tab text color.
 * @property tabRippleColor Tab ripple color.
 * @property tabIconTint Tab icon tint selector.
 * @property tabMinWidth Minimum tab width.
 * @property tabMaxWidth Maximum tab width, zero for unlimited.
 * @property tabContentStart Content start inset in scrollable mode.
 * @property tabInlineLabel Whether icon and label sit inline.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class TabLayoutDeepProps(
    val tabMode: String = "fixed",
    val tabGravity: String = "fill",
    val tabIndicatorColor: String = "",
    val tabIndicatorHeight: Float = 3f,
    val tabIndicatorFullWidth: Boolean = true,
    val tabSelectedTextColor: String = "",
    val tabTextColor: String = "",
    val tabRippleColor: String = "",
    val tabIconTint: String = "",
    val tabMinWidth: Float = 72f,
    val tabMaxWidth: Float = 0f,
    val tabContentStart: Float = 0f,
    val tabInlineLabel: Boolean = false,
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the TabLayout widget: Material tab strip with indicator and scroll modes. */
public object TabLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TabLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.tabs.TabLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.TabLayout"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tabMode",
            "tabGravity",
            "tabIndicatorColor",
            "tabIndicatorHeight",
            "tabIndicatorFullWidth",
            "tabSelectedTextColor",
            "tabTextColor",
            "tabRippleColor",
            "tabIconTint",
            "tabMinWidth",
            "tabMaxWidth",
            "tabContentStart",
            "tabInlineLabel",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> =
        listOf(
            "app:tabMode",
            "app:tabGravity",
            "app:tabIndicatorColor",
            "app:tabIndicatorHeight",
            "app:tabIndicatorFullWidth",
            "app:tabSelectedTextColor",
            "app:tabTextColor",
            "app:tabRippleColor",
            "app:tabIconTint",
            "app:tabMinWidth",
            "app:tabMaxWidth",
            "app:tabContentStart",
            "app:tabInlineLabel",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TabLayoutDeepProps =
        TabLayoutDeepProps(
            tabMode = "scrollable",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TabLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TabLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TabLayoutDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.tabMode != "fixed") attrs += "app:tabMode" to props.tabMode
        if (props.tabGravity != "fill") attrs += "app:tabGravity" to props.tabGravity
        if (props.tabIndicatorColor.isNotEmpty()) {
            attrs +=
                "app:tabIndicatorColor" to deepXmlResolveColorValue(props.tabIndicatorColor)
        }
        if (props.tabIndicatorHeight != 3f) attrs += "app:tabIndicatorHeight" to deepXmlDp(props.tabIndicatorHeight)
        if (props.tabIndicatorFullWidth !=
            true
        ) {
            attrs += "app:tabIndicatorFullWidth" to props.tabIndicatorFullWidth.toString()
        }
        if (props.tabSelectedTextColor.isNotEmpty()) {
            attrs +=
                "app:tabSelectedTextColor" to deepXmlResolveColorValue(props.tabSelectedTextColor)
        }
        if (props.tabTextColor.isNotEmpty()) attrs += "app:tabTextColor" to deepXmlResolveColorValue(props.tabTextColor)
        if (props.tabRippleColor.isNotEmpty()) {
            attrs +=
                "app:tabRippleColor" to deepXmlResolveColorValue(props.tabRippleColor)
        }
        if (props.tabIconTint.isNotEmpty()) attrs += "app:tabIconTint" to props.tabIconTint
        if (props.tabMinWidth != 72f) attrs += "app:tabMinWidth" to deepXmlDp(props.tabMinWidth)
        if (props.tabMaxWidth != 0f) attrs += "app:tabMaxWidth" to deepXmlDp(props.tabMaxWidth)
        if (props.tabContentStart != 0f) attrs += "app:tabContentStart" to deepXmlDp(props.tabContentStart)
        if (props.tabInlineLabel != false) attrs += "app:tabInlineLabel" to props.tabInlineLabel.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TabLayout element for [props]. */
    public fun emit(
        props: TabLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TabLayoutDeepProps,
        styleName: String = "Widget.App.TabLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.tabIndicatorColor.isNotEmpty()) {
            items["tabIndicatorColor"] =
                deepXmlResolveColorValue(props.tabIndicatorColor)
        }
        if (props.tabIndicatorHeight != 3f) items["tabIndicatorHeight"] = deepXmlDp(props.tabIndicatorHeight)
        if (props.tabSelectedTextColor.isNotEmpty()) {
            items["tabSelectedTextColor"] =
                deepXmlResolveColorValue(props.tabSelectedTextColor)
        }
        if (props.tabTextColor.isNotEmpty()) items["tabTextColor"] = deepXmlResolveColorValue(props.tabTextColor)
        if (props.tabRippleColor.isNotEmpty()) items["tabRippleColor"] = deepXmlResolveColorValue(props.tabRippleColor)
        if (props.tabIconTint.isNotEmpty()) items["tabIconTint"] = props.tabIconTint
        if (props.tabMinWidth != 72f) items["tabMinWidth"] = deepXmlDp(props.tabMinWidth)
        if (props.tabMaxWidth != 0f) items["tabMaxWidth"] = deepXmlDp(props.tabMaxWidth)
        if (props.tabContentStart != 0f) items["tabContentStart"] = deepXmlDp(props.tabContentStart)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TabLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TabLayoutDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.tabMode != "fixed") attrs += "app:tabMode" to props.tabMode
        if (props.tabGravity != "fill") attrs += "app:tabGravity" to props.tabGravity
        if (props.tabIndicatorColor.isNotEmpty()) {
            attrs +=
                "app:tabIndicatorColor" to deepXmlResolveColorValue(props.tabIndicatorColor)
        }
        if (props.tabIndicatorHeight != 3f) attrs += "app:tabIndicatorHeight" to deepXmlDp(props.tabIndicatorHeight)
        if (props.tabIndicatorFullWidth !=
            true
        ) {
            attrs += "app:tabIndicatorFullWidth" to props.tabIndicatorFullWidth.toString()
        }
        if (props.tabSelectedTextColor.isNotEmpty()) {
            attrs +=
                "app:tabSelectedTextColor" to deepXmlResolveColorValue(props.tabSelectedTextColor)
        }
        if (props.tabTextColor.isNotEmpty()) attrs += "app:tabTextColor" to deepXmlResolveColorValue(props.tabTextColor)
        if (props.tabRippleColor.isNotEmpty()) {
            attrs +=
                "app:tabRippleColor" to deepXmlResolveColorValue(props.tabRippleColor)
        }
        if (props.tabIconTint.isNotEmpty()) attrs += "app:tabIconTint" to props.tabIconTint
        if (props.tabMinWidth != 72f) attrs += "app:tabMinWidth" to deepXmlDp(props.tabMinWidth)
        if (props.tabMaxWidth != 0f) attrs += "app:tabMaxWidth" to deepXmlDp(props.tabMaxWidth)
        if (props.tabContentStart != 0f) attrs += "app:tabContentStart" to deepXmlDp(props.tabContentStart)
        if (props.tabInlineLabel != false) attrs += "app:tabInlineLabel" to props.tabInlineLabel.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TabLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.tabMode !in
            setOf("fixed", "scrollable", "auto")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "tabLayout.tabMode.enum",
                    "TabLayout tabMode must be one of the supported values",
                    prop = "tabMode",
                )
        }
        if (props.tabGravity !in
            setOf("fill", "center", "start")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "tabLayout.tabGravity.enum",
                    "TabLayout tabGravity must be one of the supported values",
                    prop = "tabGravity",
                )
        }
        if (props.tabIndicatorColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tabIndicatorColor), "tabIndicatorColor")
        }
        if (props.tabSelectedTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tabSelectedTextColor), "tabSelectedTextColor")
        }
        if (props.tabTextColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tabTextColor), "tabTextColor")
        }
        if (props.tabRippleColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tabRippleColor), "tabRippleColor")
        }
        if (props.tabIconTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tabIconTint), "tabIconTint")
        }
        if (props.tabIndicatorHeight <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "tabLayout.indicatorHeight.negative",
                    "Indicator height must not be negative",
                    prop = "tabIndicatorHeight",
                )
        }
        if (props.tabMaxWidth > 0f &&
            props.tabMaxWidth < props.tabMinWidth
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "tabLayout.widths.inverted",
                    "tabMaxWidth must not be below tabMinWidth",
                    prop = "tabMinWidth",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TabItem widget. One tab declared inside a TabLayout.
 *
 * @property text Tab label text.
 * @property icon Tab icon drawable.
 * @property customLayout Custom tab layout resource.
 * @property id View id name without the id prefix.
 * @property layoutWidth Layout width: match_parent, wrap_content or a dimension.
 * @property layoutHeight Layout height: match_parent, wrap_content or a dimension.
 * @property layoutMarginDp Uniform layout margin in density pixels.
 * @property layoutWeight Layout weight inside a linear parent.
 * @property layoutGravity Gravity inside the parent layout.
 * @property visibility Visibility: visible, invisible or gone.
 * @property contentDescription Accessibility content description.
 * @property background Background drawable or color.
 * @property alpha Opacity from zero to one.
 * @property styleName Style resource name applied to the view.
 * @property enabled Whether the view is enabled.
 * @property importantForAccessibility Accessibility importance mode.
 * @property focusable Whether the view can take focus.
 * @property accessibilityHeading Whether the view is an accessibility heading.
 * @property accessibilityLiveRegion Live region mode: none, polite or assertive.
 * @property labelForId Id of the view this view labels.
 * @property nextFocusForwardId Id receiving focus after this view.
 * @property childrenXml Child element XML for container widgets.
 */
public data class TabItemDeepProps(
    val text: String = "",
    val icon: String = "",
    val customLayout: String = "",
    val id: String = "",
    val layoutWidth: String = "wrap_content",
    val layoutHeight: String = "wrap_content",
    val layoutMarginDp: Float = 0f,
    val layoutWeight: Float = 0f,
    val layoutGravity: String = "",
    val visibility: String = "visible",
    val contentDescription: String = "",
    val background: String = "",
    val alpha: Float = 1f,
    val styleName: String = "",
    val enabled: Boolean = true,
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the TabItem widget: One tab declared inside a TabLayout. */
public object TabItemDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TabItem"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.tabs.TabItem"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Navigation"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "icon",
            "customLayout",
            "id",
            "layoutWidth",
            "layoutHeight",
            "layoutMarginDp",
            "layoutWeight",
            "layoutGravity",
            "visibility",
            "contentDescription",
            "background",
            "alpha",
            "styleName",
            "enabled",
            "importantForAccessibility",
            "focusable",
            "accessibilityHeading",
            "accessibilityLiveRegion",
            "labelForId",
            "nextFocusForwardId",
            "childrenXml",
        )

    /** Attribute names this emitter can produce, in declaration order. */
    public val attrNames: List<String> = listOf("android:text", "android:icon", "android:customLayout")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TabItemDeepProps = TabItemDeepProps(text = "Overview", icon = "@drawable/ic_home")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TabItemDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TabItemDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TabItemDeepProps): Map<String, String> {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.text.isNotEmpty()) attrs += "android:text" to props.text
        if (props.icon.isNotEmpty()) attrs += "android:icon" to props.icon
        if (props.customLayout.isNotEmpty()) attrs += "android:customLayout" to props.customLayout
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TabItem element for [props]. */
    public fun emit(
        props: TabItemDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TabItemDeepProps,
        styleName: String = "Widget.App.TabItem",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TabItem element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TabItemDeepProps,
        variable: String = "viewModel",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = mutableListOf<Pair<String, String>>()
        attrs +=
            deepXmlCommonAttrs(
                props.id,
                props.layoutWidth,
                props.layoutHeight,
                props.layoutMarginDp,
                props.visibility,
                props.contentDescription,
                props.background,
                props.alpha,
                props.enabled,
            )
        if (props.layoutWeight != 0f) attrs += "android:layout_weight" to props.layoutWeight.toString()
        if (props.layoutGravity.isNotEmpty()) attrs += "android:layout_gravity" to props.layoutGravity
        if (props.styleName.isNotEmpty()) attrs += "style" to "@style/" + deepXmlSanitizeStyleName(props.styleName)
        attrs += accessibilityAttrs(props)
        if (props.text.isNotEmpty()) attrs += "android:text" to props.text
        if (props.icon.isNotEmpty()) attrs += "android:icon" to props.icon
        if (props.customLayout.isNotEmpty()) attrs += "android:customLayout" to props.customLayout
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TabItemDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.icon.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.icon), "icon")
        if (props.customLayout.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.customLayout), "customLayout")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
