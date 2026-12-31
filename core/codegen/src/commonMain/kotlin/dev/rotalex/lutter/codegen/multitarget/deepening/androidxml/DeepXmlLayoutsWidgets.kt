/**
 * Deepening Android XML emitters for layouts widgets.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the LinearLayout widget. Linear stack of children with weights and dividers.
 *
 * @property orientation Stack orientation.
 * @property gravity Gravity of children inside the layout.
 * @property weightSum Total weight sum for weighted children.
 * @property divider Divider drawable between children.
 * @property showDividers Where dividers show.
 * @property dividerPadding Padding around dividers.
 * @property measureWithLargestChild Whether weighted children match the largest child.
 * @property baselineAligned Whether children align by baseline.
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
public data class LinearLayoutDeepProps(
    val orientation: String = "vertical",
    val gravity: String = "",
    val weightSum: Float = 0f,
    val divider: String = "",
    val showDividers: String = "none",
    val dividerPadding: Float = 0f,
    val measureWithLargestChild: Boolean = false,
    val baselineAligned: Boolean = true,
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

/** Emitter for the LinearLayout widget: Linear stack of children with weights and dividers. */
public object LinearLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "LinearLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.LinearLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "orientation",
            "gravity",
            "weightSum",
            "divider",
            "showDividers",
            "dividerPadding",
            "measureWithLargestChild",
            "baselineAligned",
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
            "android:orientation",
            "android:gravity",
            "android:weightSum",
            "android:divider",
            "android:showDividers",
            "android:dividerPadding",
            "android:measureWithLargestChild",
            "android:baselineAligned",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LinearLayoutDeepProps =
        LinearLayoutDeepProps(
            orientation = "vertical",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: LinearLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: LinearLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: LinearLayoutDeepProps): Map<String, String> {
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
        if (props.orientation != "vertical") attrs += "android:orientation" to props.orientation
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.weightSum != 0f) attrs += "android:weightSum" to props.weightSum.toString()
        if (props.divider.isNotEmpty()) attrs += "android:divider" to props.divider
        if (props.showDividers != "none") attrs += "android:showDividers" to props.showDividers
        if (props.dividerPadding != 0f) attrs += "android:dividerPadding" to deepXmlDp(props.dividerPadding)
        if (props.measureWithLargestChild !=
            false
        ) {
            attrs += "android:measureWithLargestChild" to props.measureWithLargestChild.toString()
        }
        if (props.baselineAligned != true) attrs += "android:baselineAligned" to props.baselineAligned.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the LinearLayout element for [props]. */
    public fun emit(
        props: LinearLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: LinearLayoutDeepProps,
        styleName: String = "Widget.App.LinearLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.gravity.isNotEmpty()) items["android:gravity"] = props.gravity
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the LinearLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: LinearLayoutDeepProps,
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
        if (props.orientation != "vertical") attrs += "android:orientation" to props.orientation
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.weightSum != 0f) attrs += "android:weightSum" to props.weightSum.toString()
        if (props.divider.isNotEmpty()) attrs += "android:divider" to props.divider
        if (props.showDividers != "none") attrs += "android:showDividers" to props.showDividers
        if (props.dividerPadding != 0f) attrs += "android:dividerPadding" to deepXmlDp(props.dividerPadding)
        if (props.measureWithLargestChild !=
            false
        ) {
            attrs += "android:measureWithLargestChild" to props.measureWithLargestChild.toString()
        }
        if (props.baselineAligned != true) attrs += "android:baselineAligned" to props.baselineAligned.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LinearLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.orientation !in
            setOf("vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearLayout.orientation.enum",
                    "LinearLayout orientation must be one of the supported values",
                    prop = "orientation",
                )
        }
        if (props.gravity.isNotEmpty() &&
            props.gravity !in setOf("start", "center", "end", "top", "bottom", "center_vertical", "center_horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearLayout.gravity.enum",
                    "LinearLayout gravity must be one of the supported values",
                    prop = "gravity",
                )
        }
        if (props.divider.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.divider), "divider")
        if (props.showDividers !in
            setOf("none", "beginning", "middle", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearLayout.showDividers.enum",
                    "LinearLayout showDividers must be one of the supported values",
                    prop = "showDividers",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the FrameLayout widget. Overlapping children aligned inside a frame.
 *
 * @property foreground Foreground drawable over children.
 * @property foregroundGravity Foreground gravity.
 * @property measureAllChildren Whether gone children are measured.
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
public data class FrameLayoutDeepProps(
    val foreground: String = "",
    val foregroundGravity: String = "fill",
    val measureAllChildren: Boolean = false,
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

/** Emitter for the FrameLayout widget: Overlapping children aligned inside a frame. */
public object FrameLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "FrameLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.FrameLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "foreground",
            "foregroundGravity",
            "measureAllChildren",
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
        listOf("android:foreground", "android:foregroundGravity", "android:measureAllChildren")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FrameLayoutDeepProps =
        FrameLayoutDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: FrameLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: FrameLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: FrameLayoutDeepProps): Map<String, String> {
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
        if (props.foreground.isNotEmpty()) attrs += "android:foreground" to props.foreground
        if (props.foregroundGravity != "fill") attrs += "android:foregroundGravity" to props.foregroundGravity
        if (props.measureAllChildren !=
            false
        ) {
            attrs += "android:measureAllChildren" to props.measureAllChildren.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the FrameLayout element for [props]. */
    public fun emit(
        props: FrameLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: FrameLayoutDeepProps,
        styleName: String = "Widget.App.FrameLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the FrameLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: FrameLayoutDeepProps,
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
        if (props.foreground.isNotEmpty()) attrs += "android:foreground" to props.foreground
        if (props.foregroundGravity != "fill") attrs += "android:foregroundGravity" to props.foregroundGravity
        if (props.measureAllChildren !=
            false
        ) {
            attrs += "android:measureAllChildren" to props.measureAllChildren.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FrameLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.foreground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.foreground), "foreground")
        }
        if (props.foregroundGravity !in
            setOf("fill", "top", "bottom", "start", "end", "center")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "frameLayout.foregroundGravity.enum",
                    "FrameLayout foregroundGravity must be one of the supported values",
                    prop = "foregroundGravity",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the RelativeLayout widget. Children positioned relative to each other and the parent.
 *
 * @property gravity Gravity of children inside the layout.
 * @property ignoreGravityId Child id exempt from gravity.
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
public data class RelativeLayoutDeepProps(
    val gravity: String = "",
    val ignoreGravityId: String = "",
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

/** Emitter for the RelativeLayout widget: Children positioned relative to each other and the parent. */
public object RelativeLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RelativeLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.RelativeLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "gravity",
            "ignoreGravityId",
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
    public val attrNames: List<String> = listOf("android:gravity", "android:ignoreGravity")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RelativeLayoutDeepProps =
        RelativeLayoutDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RelativeLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RelativeLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RelativeLayoutDeepProps): Map<String, String> {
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
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.ignoreGravityId.isNotEmpty()) {
            attrs +=
                "android:ignoreGravity" to deepXmlIdReference(props.ignoreGravityId)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RelativeLayout element for [props]. */
    public fun emit(
        props: RelativeLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RelativeLayoutDeepProps,
        styleName: String = "Widget.App.RelativeLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.gravity.isNotEmpty()) items["android:gravity"] = props.gravity
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RelativeLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RelativeLayoutDeepProps,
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
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.ignoreGravityId.isNotEmpty()) {
            attrs +=
                "android:ignoreGravity" to deepXmlIdReference(props.ignoreGravityId)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RelativeLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.gravity.isNotEmpty() &&
            props.gravity !in setOf("start", "center", "end", "top", "bottom")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "relativeLayout.gravity.enum",
                    "RelativeLayout gravity must be one of the supported values",
                    prop = "gravity",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ConstraintLayout widget. Constraint based layout positioning children by constraints.
 *
 * @property constraintSet Constraint set resource applied at inflation.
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
public data class ConstraintLayoutDeepProps(
    val constraintSet: String = "",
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

/** Emitter for the ConstraintLayout widget: Constraint based layout positioning children by constraints. */
public object ConstraintLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ConstraintLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.constraintlayout.widget.ConstraintLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "constraintSet",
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
    public val attrNames: List<String> = listOf("app:constraintSet")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ConstraintLayoutDeepProps =
        ConstraintLayoutDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ConstraintLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ConstraintLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ConstraintLayoutDeepProps): Map<String, String> {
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
        if (props.constraintSet.isNotEmpty()) attrs += "app:constraintSet" to props.constraintSet
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ConstraintLayout element for [props]. */
    public fun emit(
        props: ConstraintLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ConstraintLayoutDeepProps,
        styleName: String = "Widget.App.ConstraintLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ConstraintLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ConstraintLayoutDeepProps,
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
        if (props.constraintSet.isNotEmpty()) attrs += "app:constraintSet" to props.constraintSet
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ConstraintLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.constraintSet.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.constraintSet), "constraintSet")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the CoordinatorLayout widget. Layout coordinating behaviors between children such as app bar and fab.
 *
 * @property statusBarBackground Status bar background drawable.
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
public data class CoordinatorLayoutDeepProps(
    val statusBarBackground: String = "",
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

/** Emitter for the CoordinatorLayout widget: Layout coordinating behaviors between children such as app bar and fab. */
public object CoordinatorLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CoordinatorLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.coordinatorlayout.widget.CoordinatorLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "statusBarBackground",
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
    public val attrNames: List<String> = listOf("app:statusBarBackground")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CoordinatorLayoutDeepProps =
        CoordinatorLayoutDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CoordinatorLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CoordinatorLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CoordinatorLayoutDeepProps): Map<String, String> {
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
        if (props.statusBarBackground.isNotEmpty()) attrs += "app:statusBarBackground" to props.statusBarBackground
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CoordinatorLayout element for [props]. */
    public fun emit(
        props: CoordinatorLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CoordinatorLayoutDeepProps,
        styleName: String = "Widget.App.CoordinatorLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CoordinatorLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CoordinatorLayoutDeepProps,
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
        if (props.statusBarBackground.isNotEmpty()) attrs += "app:statusBarBackground" to props.statusBarBackground
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CoordinatorLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.statusBarBackground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.statusBarBackground), "statusBarBackground")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ScrollView widget. Vertically scrolling container with one child.
 *
 * @property fillViewport Whether the child fills the viewport height.
 * @property scrollbars Visible scrollbars.
 * @property fadeScrollbars Whether scrollbars fade out.
 * @property scrollbarFadeDuration Scrollbar fade duration in milliseconds.
 * @property overScrollMode Overscroll glow behavior.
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
public data class ScrollViewDeepProps(
    val fillViewport: Boolean = false,
    val scrollbars: String = "vertical",
    val fadeScrollbars: Boolean = true,
    val scrollbarFadeDuration: Int = 1500,
    val overScrollMode: String = "ifContentScrolls",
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

/** Emitter for the ScrollView widget: Vertically scrolling container with one child. */
public object ScrollViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ScrollView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ScrollView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "fillViewport",
            "scrollbars",
            "fadeScrollbars",
            "scrollbarFadeDuration",
            "overScrollMode",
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
            "android:fillViewport",
            "android:scrollbars",
            "android:fadeScrollbars",
            "android:scrollbarFadeDuration",
            "android:overScrollMode",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ScrollViewDeepProps =
        ScrollViewDeepProps(
            fillViewport = true,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ScrollViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ScrollViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ScrollViewDeepProps): Map<String, String> {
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "vertical") attrs += "android:scrollbars" to props.scrollbars
        if (props.fadeScrollbars != true) attrs += "android:fadeScrollbars" to props.fadeScrollbars.toString()
        if (props.scrollbarFadeDuration !=
            1500
        ) {
            attrs += "android:scrollbarFadeDuration" to props.scrollbarFadeDuration.toString()
        }
        if (props.overScrollMode != "ifContentScrolls") attrs += "android:overScrollMode" to props.overScrollMode
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ScrollView element for [props]. */
    public fun emit(
        props: ScrollViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ScrollViewDeepProps,
        styleName: String = "Widget.App.ScrollView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ScrollView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ScrollViewDeepProps,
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "vertical") attrs += "android:scrollbars" to props.scrollbars
        if (props.fadeScrollbars != true) attrs += "android:fadeScrollbars" to props.fadeScrollbars.toString()
        if (props.scrollbarFadeDuration !=
            1500
        ) {
            attrs += "android:scrollbarFadeDuration" to props.scrollbarFadeDuration.toString()
        }
        if (props.overScrollMode != "ifContentScrolls") attrs += "android:overScrollMode" to props.overScrollMode
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ScrollViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.scrollbars !in
            setOf("none", "vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "scrollView.scrollbars.enum",
                    "ScrollView scrollbars must be one of the supported values",
                    prop = "scrollbars",
                )
        }
        if (props.overScrollMode !in
            setOf("always", "ifContentScrolls", "never")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "scrollView.overScrollMode.enum",
                    "ScrollView overScrollMode must be one of the supported values",
                    prop = "overScrollMode",
                )
        }
        if (props.scrollbarFadeDuration <
            0
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "scrollView.fadeDuration.negative",
                    "Fade duration must not be negative",
                    prop = "scrollbarFadeDuration",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the HorizontalScrollView widget. Horizontally scrolling container with one child.
 *
 * @property fillViewport Whether the child fills the viewport width.
 * @property scrollbars Visible scrollbars.
 * @property fadeScrollbars Whether scrollbars fade out.
 * @property overScrollMode Overscroll glow behavior.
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
public data class HorizontalScrollViewDeepProps(
    val fillViewport: Boolean = false,
    val scrollbars: String = "horizontal",
    val fadeScrollbars: Boolean = true,
    val overScrollMode: String = "ifContentScrolls",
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

/** Emitter for the HorizontalScrollView widget: Horizontally scrolling container with one child. */
public object HorizontalScrollViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "HorizontalScrollView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.HorizontalScrollView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "fillViewport",
            "scrollbars",
            "fadeScrollbars",
            "overScrollMode",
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
        listOf("android:fillViewport", "android:scrollbars", "android:fadeScrollbars", "android:overScrollMode")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): HorizontalScrollViewDeepProps =
        HorizontalScrollViewDeepProps(
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: HorizontalScrollViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: HorizontalScrollViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: HorizontalScrollViewDeepProps): Map<String, String> {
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "horizontal") attrs += "android:scrollbars" to props.scrollbars
        if (props.fadeScrollbars != true) attrs += "android:fadeScrollbars" to props.fadeScrollbars.toString()
        if (props.overScrollMode != "ifContentScrolls") attrs += "android:overScrollMode" to props.overScrollMode
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the HorizontalScrollView element for [props]. */
    public fun emit(
        props: HorizontalScrollViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: HorizontalScrollViewDeepProps,
        styleName: String = "Widget.App.HorizontalScrollView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the HorizontalScrollView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: HorizontalScrollViewDeepProps,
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "horizontal") attrs += "android:scrollbars" to props.scrollbars
        if (props.fadeScrollbars != true) attrs += "android:fadeScrollbars" to props.fadeScrollbars.toString()
        if (props.overScrollMode != "ifContentScrolls") attrs += "android:overScrollMode" to props.overScrollMode
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: HorizontalScrollViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.scrollbars !in
            setOf("none", "vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "horizontalScrollView.scrollbars.enum",
                    "HorizontalScrollView scrollbars must be one of the supported values",
                    prop = "scrollbars",
                )
        }
        if (props.overScrollMode !in
            setOf("always", "ifContentScrolls", "never")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "horizontalScrollView.overScrollMode.enum",
                    "HorizontalScrollView overScrollMode must be one of the supported values",
                    prop = "overScrollMode",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the NestedScrollView widget. Scrolling container participating in nested scrolling with app bars.
 *
 * @property fillViewport Whether the child fills the viewport height.
 * @property scrollbars Visible scrollbars.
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
public data class NestedScrollViewDeepProps(
    val fillViewport: Boolean = false,
    val scrollbars: String = "vertical",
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

/** Emitter for the NestedScrollView widget: Scrolling container participating in nested scrolling with app bars. */
public object NestedScrollViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "NestedScrollView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.core.widget.NestedScrollView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "fillViewport",
            "scrollbars",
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
    public val attrNames: List<String> = listOf("android:fillViewport", "android:scrollbars")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NestedScrollViewDeepProps =
        NestedScrollViewDeepProps(
            fillViewport = true,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: NestedScrollViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: NestedScrollViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: NestedScrollViewDeepProps): Map<String, String> {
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "vertical") attrs += "android:scrollbars" to props.scrollbars
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the NestedScrollView element for [props]. */
    public fun emit(
        props: NestedScrollViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: NestedScrollViewDeepProps,
        styleName: String = "Widget.App.NestedScrollView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the NestedScrollView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: NestedScrollViewDeepProps,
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
        if (props.fillViewport != false) attrs += "android:fillViewport" to props.fillViewport.toString()
        if (props.scrollbars != "vertical") attrs += "android:scrollbars" to props.scrollbars
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NestedScrollViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.scrollbars !in
            setOf("none", "vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "nestedScrollView.scrollbars.enum",
                    "NestedScrollView scrollbars must be one of the supported values",
                    prop = "scrollbars",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the GridLayout widget. Static grid of rows and columns.
 *
 * @property columnCount Number of columns.
 * @property rowCount Number of rows, zero for automatic.
 * @property orientation Fill orientation.
 * @property useDefaultMargins Whether default margins apply between cells.
 * @property alignmentMode Cell alignment mode.
 * @property rowOrderPreserved Whether row order is preserved.
 * @property columnOrderPreserved Whether column order is preserved.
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
public data class GridLayoutDeepProps(
    val columnCount: Int = 2,
    val rowCount: Int = 0,
    val orientation: String = "horizontal",
    val useDefaultMargins: Boolean = false,
    val alignmentMode: String = "alignMargins",
    val rowOrderPreserved: Boolean = true,
    val columnOrderPreserved: Boolean = true,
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

/** Emitter for the GridLayout widget: Static grid of rows and columns. */
public object GridLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "GridLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.GridLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "columnCount",
            "rowCount",
            "orientation",
            "useDefaultMargins",
            "alignmentMode",
            "rowOrderPreserved",
            "columnOrderPreserved",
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
            "android:columnCount",
            "android:rowCount",
            "android:orientation",
            "android:useDefaultMargins",
            "android:alignmentMode",
            "android:rowOrderPreserved",
            "android:columnOrderPreserved",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): GridLayoutDeepProps =
        GridLayoutDeepProps(
            columnCount = 3,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: GridLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: GridLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: GridLayoutDeepProps): Map<String, String> {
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
        if (props.columnCount != 2) attrs += "android:columnCount" to props.columnCount.toString()
        if (props.rowCount != 0) attrs += "android:rowCount" to props.rowCount.toString()
        if (props.orientation != "horizontal") attrs += "android:orientation" to props.orientation
        if (props.useDefaultMargins != false) attrs += "android:useDefaultMargins" to props.useDefaultMargins.toString()
        if (props.alignmentMode != "alignMargins") attrs += "android:alignmentMode" to props.alignmentMode
        if (props.rowOrderPreserved != true) attrs += "android:rowOrderPreserved" to props.rowOrderPreserved.toString()
        if (props.columnOrderPreserved !=
            true
        ) {
            attrs += "android:columnOrderPreserved" to props.columnOrderPreserved.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the GridLayout element for [props]. */
    public fun emit(
        props: GridLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: GridLayoutDeepProps,
        styleName: String = "Widget.App.GridLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the GridLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: GridLayoutDeepProps,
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
        if (props.columnCount != 2) attrs += "android:columnCount" to props.columnCount.toString()
        if (props.rowCount != 0) attrs += "android:rowCount" to props.rowCount.toString()
        if (props.orientation != "horizontal") attrs += "android:orientation" to props.orientation
        if (props.useDefaultMargins != false) attrs += "android:useDefaultMargins" to props.useDefaultMargins.toString()
        if (props.alignmentMode != "alignMargins") attrs += "android:alignmentMode" to props.alignmentMode
        if (props.rowOrderPreserved != true) attrs += "android:rowOrderPreserved" to props.rowOrderPreserved.toString()
        if (props.columnOrderPreserved !=
            true
        ) {
            attrs += "android:columnOrderPreserved" to props.columnOrderPreserved.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: GridLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.orientation !in
            setOf("horizontal", "vertical")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridLayout.orientation.enum",
                    "GridLayout orientation must be one of the supported values",
                    prop = "orientation",
                )
        }
        if (props.alignmentMode !in
            setOf("alignMargins", "alignBounds")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridLayout.alignmentMode.enum",
                    "GridLayout alignmentMode must be one of the supported values",
                    prop = "alignmentMode",
                )
        }
        if (props.columnCount <
            1
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridLayout.columnCount.positive",
                    "columnCount must be positive",
                    prop = "columnCount",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TableLayout widget. Table of rows with stretchable and shrinkable columns.
 *
 * @property stretchColumns Comma separated stretchable column indices.
 * @property shrinkColumns Comma separated shrinkable column indices.
 * @property collapseColumns Comma separated collapsed column indices.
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
public data class TableLayoutDeepProps(
    val stretchColumns: String = "",
    val shrinkColumns: String = "",
    val collapseColumns: String = "",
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

/** Emitter for the TableLayout widget: Table of rows with stretchable and shrinkable columns. */
public object TableLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TableLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.TableLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "stretchColumns",
            "shrinkColumns",
            "collapseColumns",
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
        listOf("android:stretchColumns", "android:shrinkColumns", "android:collapseColumns")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TableLayoutDeepProps =
        TableLayoutDeepProps(
            stretchColumns = "1",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TableLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TableLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TableLayoutDeepProps): Map<String, String> {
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
        if (props.stretchColumns.isNotEmpty()) attrs += "android:stretchColumns" to props.stretchColumns
        if (props.shrinkColumns.isNotEmpty()) attrs += "android:shrinkColumns" to props.shrinkColumns
        if (props.collapseColumns.isNotEmpty()) attrs += "android:collapseColumns" to props.collapseColumns
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TableLayout element for [props]. */
    public fun emit(
        props: TableLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TableLayoutDeepProps,
        styleName: String = "Widget.App.TableLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TableLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TableLayoutDeepProps,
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
        if (props.stretchColumns.isNotEmpty()) attrs += "android:stretchColumns" to props.stretchColumns
        if (props.shrinkColumns.isNotEmpty()) attrs += "android:shrinkColumns" to props.shrinkColumns
        if (props.collapseColumns.isNotEmpty()) attrs += "android:collapseColumns" to props.collapseColumns
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TableLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Space widget. Fixed empty space in a layout.
 *
 * @property minWidth Minimum space width.
 * @property minHeight Minimum space height.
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
public data class SpaceDeepProps(
    val minWidth: Float = 0f,
    val minHeight: Float = 0f,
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

/** Emitter for the Space widget: Fixed empty space in a layout. */
public object SpaceDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Space"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.Space"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "minWidth",
            "minHeight",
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
    public val attrNames: List<String> = listOf("android:minWidth", "android:minHeight")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SpaceDeepProps = SpaceDeepProps(minHeight = 16f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SpaceDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SpaceDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SpaceDeepProps): Map<String, String> {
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
        if (props.minWidth != 0f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 0f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Space element for [props]. */
    public fun emit(
        props: SpaceDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SpaceDeepProps,
        styleName: String = "Widget.App.Space",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Space element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SpaceDeepProps,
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
        if (props.minWidth != 0f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 0f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SpaceDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the View widget. Plain view used as divider, spacer or colored block.
 *
 * @property minWidth Minimum view width.
 * @property minHeight Minimum view height.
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
public data class ViewDeepProps(
    val minWidth: Float = 0f,
    val minHeight: Float = 1f,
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

/** Emitter for the View widget: Plain view used as divider, spacer or colored block. */
public object ViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "View"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.view.View"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "minWidth",
            "minHeight",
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
    public val attrNames: List<String> = listOf("android:minWidth", "android:minHeight")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ViewDeepProps = ViewDeepProps(background = "?attr/colorOutlineVariant")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ViewDeepProps): Map<String, String> {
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
        if (props.minWidth != 0f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 1f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the View element for [props]. */
    public fun emit(
        props: ViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ViewDeepProps,
        styleName: String = "Widget.App.View",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the View element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ViewDeepProps,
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
        if (props.minWidth != 0f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 1f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialDivider widget. Material divider line with inset control.
 *
 * @property dividerColor Divider color.
 * @property dividerThickness Divider thickness.
 * @property dividerInsetStart Inset from the start edge.
 * @property dividerInsetEnd Inset from the end edge.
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
public data class MaterialDividerDeepProps(
    val dividerColor: String = "",
    val dividerThickness: Float = 1f,
    val dividerInsetStart: Float = 0f,
    val dividerInsetEnd: Float = 0f,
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

/** Emitter for the MaterialDivider widget: Material divider line with inset control. */
public object MaterialDividerDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialDivider"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.divider.MaterialDivider"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Layouts"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.MaterialDivider"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "dividerColor",
            "dividerThickness",
            "dividerInsetStart",
            "dividerInsetEnd",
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
        listOf("app:dividerColor", "app:dividerThickness", "app:dividerInsetStart", "app:dividerInsetEnd")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialDividerDeepProps = MaterialDividerDeepProps(dividerInsetStart = 16f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialDividerDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialDividerDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialDividerDeepProps): Map<String, String> {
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
        if (props.dividerColor.isNotEmpty()) attrs += "app:dividerColor" to deepXmlResolveColorValue(props.dividerColor)
        if (props.dividerThickness != 1f) attrs += "app:dividerThickness" to deepXmlDp(props.dividerThickness)
        if (props.dividerInsetStart != 0f) attrs += "app:dividerInsetStart" to deepXmlDp(props.dividerInsetStart)
        if (props.dividerInsetEnd != 0f) attrs += "app:dividerInsetEnd" to deepXmlDp(props.dividerInsetEnd)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialDivider element for [props]. */
    public fun emit(
        props: MaterialDividerDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialDividerDeepProps,
        styleName: String = "Widget.App.MaterialDivider",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.dividerColor.isNotEmpty()) items["dividerColor"] = deepXmlResolveColorValue(props.dividerColor)
        if (props.dividerThickness != 1f) items["dividerThickness"] = deepXmlDp(props.dividerThickness)
        if (props.dividerInsetStart != 0f) items["dividerInsetStart"] = deepXmlDp(props.dividerInsetStart)
        if (props.dividerInsetEnd != 0f) items["dividerInsetEnd"] = deepXmlDp(props.dividerInsetEnd)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialDivider element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialDividerDeepProps,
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
        if (props.dividerColor.isNotEmpty()) attrs += "app:dividerColor" to deepXmlResolveColorValue(props.dividerColor)
        if (props.dividerThickness != 1f) attrs += "app:dividerThickness" to deepXmlDp(props.dividerThickness)
        if (props.dividerInsetStart != 0f) attrs += "app:dividerInsetStart" to deepXmlDp(props.dividerInsetStart)
        if (props.dividerInsetEnd != 0f) attrs += "app:dividerInsetEnd" to deepXmlDp(props.dividerInsetEnd)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialDividerDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.dividerColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.dividerColor), "dividerColor")
        }
        if (props.dividerThickness <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialDivider.thickness.negative",
                    "Divider thickness must not be negative",
                    prop = "dividerThickness",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
