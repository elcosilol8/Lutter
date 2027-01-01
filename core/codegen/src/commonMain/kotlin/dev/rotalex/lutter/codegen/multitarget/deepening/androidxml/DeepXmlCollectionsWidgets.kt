
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the RecyclerView widget. Recycling list or grid with a layout manager.
 *
 * @property layoutManager Layout manager class name.
 * @property spanCount Grid span count for grid layout managers.
 * @property orientation Scroll orientation.
 * @property reverseLayout Whether items lay out in reverse.
 * @property stackFromEnd Whether items stack from the end.
 * @property clipToPadding Whether content clips to padding.
 * @property nestedScrollingEnabled Whether nested scrolling is enabled.
 * @property itemAnimator Item animator class name.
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
public data class RecyclerViewDeepProps(
    val layoutManager: String = "",
    val spanCount: Int = 1,
    val orientation: String = "vertical",
    val reverseLayout: Boolean = false,
    val stackFromEnd: Boolean = false,
    val clipToPadding: Boolean = true,
    val nestedScrollingEnabled: Boolean = true,
    val itemAnimator: String = "",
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
 * Deepening Android XML emitters for collections widgets.
 *
 * Emitter for the RecyclerView widget: Recycling list or grid with a layout manager.
 */
public object RecyclerViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RecyclerView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.recyclerview.widget.RecyclerView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Collections"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "layoutManager",
            "spanCount",
            "orientation",
            "reverseLayout",
            "stackFromEnd",
            "clipToPadding",
            "nestedScrollingEnabled",
            "itemAnimator",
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
            "app:layoutManager",
            "app:spanCount",
            "android:orientation",
            "app:reverseLayout",
            "app:stackFromEnd",
            "android:clipToPadding",
            "android:nestedScrollingEnabled",
            "app:itemAnimator",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RecyclerViewDeepProps =
        RecyclerViewDeepProps(layoutManager = "androidx.recyclerview.widget.LinearLayoutManager")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RecyclerViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RecyclerViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RecyclerViewDeepProps): Map<String, String> {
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
        if (props.layoutManager.isNotEmpty()) attrs += "app:layoutManager" to props.layoutManager
        if (props.spanCount != 1) attrs += "app:spanCount" to props.spanCount.toString()
        if (props.orientation != "vertical") attrs += "android:orientation" to props.orientation
        if (props.reverseLayout != false) attrs += "app:reverseLayout" to props.reverseLayout.toString()
        if (props.stackFromEnd != false) attrs += "app:stackFromEnd" to props.stackFromEnd.toString()
        if (props.clipToPadding != true) attrs += "android:clipToPadding" to props.clipToPadding.toString()
        if (props.nestedScrollingEnabled !=
            true
        ) {
            attrs += "android:nestedScrollingEnabled" to props.nestedScrollingEnabled.toString()
        }
        if (props.itemAnimator.isNotEmpty()) attrs += "app:itemAnimator" to props.itemAnimator
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RecyclerView element for [props]. */
    public fun emit(
        props: RecyclerViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RecyclerViewDeepProps,
        styleName: String = "Widget.App.RecyclerView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RecyclerView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RecyclerViewDeepProps,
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
        if (props.layoutManager.isNotEmpty()) attrs += "app:layoutManager" to props.layoutManager
        if (props.spanCount != 1) attrs += "app:spanCount" to props.spanCount.toString()
        if (props.orientation != "vertical") attrs += "android:orientation" to props.orientation
        if (props.reverseLayout != false) attrs += "app:reverseLayout" to props.reverseLayout.toString()
        if (props.stackFromEnd != false) attrs += "app:stackFromEnd" to props.stackFromEnd.toString()
        if (props.clipToPadding != true) attrs += "android:clipToPadding" to props.clipToPadding.toString()
        if (props.nestedScrollingEnabled !=
            true
        ) {
            attrs += "android:nestedScrollingEnabled" to props.nestedScrollingEnabled.toString()
        }
        if (props.itemAnimator.isNotEmpty()) attrs += "app:itemAnimator" to props.itemAnimator
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RecyclerViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.orientation !in
            setOf("vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "recyclerView.orientation.enum",
                    "RecyclerView orientation must be one of the supported values",
                    prop = "orientation",
                )
        }
        if (props.spanCount <
            1
        ) {
            diagnostics +=
                DeepXmlDiagnostic("recyclerView.spanCount.positive", "spanCount must be positive", prop = "spanCount")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ListView widget. Platform scrolling list with dividers and choice modes.
 *
 * @property divider Divider drawable between rows.
 * @property dividerHeight Divider height.
 * @property choiceMode Row selection mode.
 * @property fastScrollEnabled Whether fast scroll thumb shows.
 * @property transcriptMode Auto scroll behavior for new rows.
 * @property stackFromBottom Whether rows stack from the bottom.
 * @property cacheColorHint Cache color hint for scrolling performance.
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
public data class ListViewDeepProps(
    val divider: String = "",
    val dividerHeight: Float = 1f,
    val choiceMode: String = "none",
    val fastScrollEnabled: Boolean = false,
    val transcriptMode: String = "disabled",
    val stackFromBottom: Boolean = false,
    val cacheColorHint: String = "",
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

/** Emitter for the ListView widget: Platform scrolling list with dividers and choice modes. */
public object ListViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ListView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ListView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Collections"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "divider",
            "dividerHeight",
            "choiceMode",
            "fastScrollEnabled",
            "transcriptMode",
            "stackFromBottom",
            "cacheColorHint",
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
            "android:divider",
            "android:dividerHeight",
            "android:choiceMode",
            "android:fastScrollEnabled",
            "android:transcriptMode",
            "android:stackFromBottom",
            "android:cacheColorHint",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ListViewDeepProps = ListViewDeepProps(choiceMode = "singleChoice")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ListViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ListViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ListViewDeepProps): Map<String, String> {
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
        if (props.divider.isNotEmpty()) attrs += "android:divider" to props.divider
        if (props.dividerHeight != 1f) attrs += "android:dividerHeight" to deepXmlDp(props.dividerHeight)
        if (props.choiceMode != "none") attrs += "android:choiceMode" to props.choiceMode
        if (props.fastScrollEnabled != false) attrs += "android:fastScrollEnabled" to props.fastScrollEnabled.toString()
        if (props.transcriptMode != "disabled") attrs += "android:transcriptMode" to props.transcriptMode
        if (props.stackFromBottom != false) attrs += "android:stackFromBottom" to props.stackFromBottom.toString()
        if (props.cacheColorHint.isNotEmpty()) {
            attrs +=
                "android:cacheColorHint" to deepXmlResolveColorValue(props.cacheColorHint)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ListView element for [props]. */
    public fun emit(
        props: ListViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ListViewDeepProps,
        styleName: String = "Widget.App.ListView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ListView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ListViewDeepProps,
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
        if (props.divider.isNotEmpty()) attrs += "android:divider" to props.divider
        if (props.dividerHeight != 1f) attrs += "android:dividerHeight" to deepXmlDp(props.dividerHeight)
        if (props.choiceMode != "none") attrs += "android:choiceMode" to props.choiceMode
        if (props.fastScrollEnabled != false) attrs += "android:fastScrollEnabled" to props.fastScrollEnabled.toString()
        if (props.transcriptMode != "disabled") attrs += "android:transcriptMode" to props.transcriptMode
        if (props.stackFromBottom != false) attrs += "android:stackFromBottom" to props.stackFromBottom.toString()
        if (props.cacheColorHint.isNotEmpty()) {
            attrs +=
                "android:cacheColorHint" to deepXmlResolveColorValue(props.cacheColorHint)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ListViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.divider.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.divider), "divider")
        if (props.choiceMode !in
            setOf("none", "singleChoice", "multipleChoice", "multipleChoiceModal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "listView.choiceMode.enum",
                    "ListView choiceMode must be one of the supported values",
                    prop = "choiceMode",
                )
        }
        if (props.transcriptMode !in
            setOf("disabled", "normal", "alwaysScroll")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "listView.transcriptMode.enum",
                    "ListView transcriptMode must be one of the supported values",
                    prop = "transcriptMode",
                )
        }
        if (props.cacheColorHint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.cacheColorHint), "cacheColorHint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the GridView widget. Platform scrolling grid of cells.
 *
 * @property numColumns Number of columns, or auto fit sentinel via generated code.
 * @property columnWidth Column width for auto fit.
 * @property horizontalSpacing Space between columns.
 * @property verticalSpacing Space between rows.
 * @property stretchMode How extra space stretches.
 * @property gravity Cell gravity.
 * @property choiceMode Cell selection mode.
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
public data class GridViewDeepProps(
    val numColumns: Int = 2,
    val columnWidth: Float = 0f,
    val horizontalSpacing: Float = 0f,
    val verticalSpacing: Float = 0f,
    val stretchMode: String = "columnWidth",
    val gravity: String = "center",
    val choiceMode: String = "none",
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

/** Emitter for the GridView widget: Platform scrolling grid of cells. */
public object GridViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "GridView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.GridView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Collections"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "numColumns",
            "columnWidth",
            "horizontalSpacing",
            "verticalSpacing",
            "stretchMode",
            "gravity",
            "choiceMode",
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
            "android:numColumns",
            "android:columnWidth",
            "android:horizontalSpacing",
            "android:verticalSpacing",
            "android:stretchMode",
            "android:gravity",
            "android:choiceMode",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): GridViewDeepProps =
        GridViewDeepProps(numColumns = 3, horizontalSpacing = 8f, verticalSpacing = 8f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: GridViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: GridViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: GridViewDeepProps): Map<String, String> {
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
        if (props.numColumns != 2) attrs += "android:numColumns" to props.numColumns.toString()
        if (props.columnWidth != 0f) attrs += "android:columnWidth" to deepXmlDp(props.columnWidth)
        if (props.horizontalSpacing != 0f) attrs += "android:horizontalSpacing" to deepXmlDp(props.horizontalSpacing)
        if (props.verticalSpacing != 0f) attrs += "android:verticalSpacing" to deepXmlDp(props.verticalSpacing)
        if (props.stretchMode != "columnWidth") attrs += "android:stretchMode" to props.stretchMode
        if (props.gravity != "center") attrs += "android:gravity" to props.gravity
        if (props.choiceMode != "none") attrs += "android:choiceMode" to props.choiceMode
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the GridView element for [props]. */
    public fun emit(
        props: GridViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: GridViewDeepProps,
        styleName: String = "Widget.App.GridView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the GridView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: GridViewDeepProps,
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
        if (props.numColumns != 2) attrs += "android:numColumns" to props.numColumns.toString()
        if (props.columnWidth != 0f) attrs += "android:columnWidth" to deepXmlDp(props.columnWidth)
        if (props.horizontalSpacing != 0f) attrs += "android:horizontalSpacing" to deepXmlDp(props.horizontalSpacing)
        if (props.verticalSpacing != 0f) attrs += "android:verticalSpacing" to deepXmlDp(props.verticalSpacing)
        if (props.stretchMode != "columnWidth") attrs += "android:stretchMode" to props.stretchMode
        if (props.gravity != "center") attrs += "android:gravity" to props.gravity
        if (props.choiceMode != "none") attrs += "android:choiceMode" to props.choiceMode
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: GridViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.stretchMode !in
            setOf("none", "spacingWidth", "columnWidth", "spacingWidthUniform")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridView.stretchMode.enum",
                    "GridView stretchMode must be one of the supported values",
                    prop = "stretchMode",
                )
        }
        if (props.gravity !in
            setOf("start", "center", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridView.gravity.enum",
                    "GridView gravity must be one of the supported values",
                    prop = "gravity",
                )
        }
        if (props.choiceMode !in
            setOf("none", "singleChoice", "multipleChoice")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "gridView.choiceMode.enum",
                    "GridView choiceMode must be one of the supported values",
                    prop = "choiceMode",
                )
        }
        if (props.numColumns <
            1
        ) {
            diagnostics +=
                DeepXmlDiagnostic("gridView.numColumns.positive", "numColumns must be positive", prop = "numColumns")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ExpandableListView widget. Two level expandable list with group indicators.
 *
 * @property groupIndicator Group expand indicator drawable.
 * @property childDivider Divider drawable between children.
 * @property indicatorStart Indicator start bound.
 * @property indicatorEnd Indicator end bound.
 * @property childIndicatorStart Child indicator start bound.
 * @property childIndicatorEnd Child indicator end bound.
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
public data class ExpandableListViewDeepProps(
    val groupIndicator: String = "",
    val childDivider: String = "",
    val indicatorStart: Float = 0f,
    val indicatorEnd: Float = 0f,
    val childIndicatorStart: Float = 0f,
    val childIndicatorEnd: Float = 0f,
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

/** Emitter for the ExpandableListView widget: Two level expandable list with group indicators. */
public object ExpandableListViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ExpandableListView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ExpandableListView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Collections"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "groupIndicator",
            "childDivider",
            "indicatorStart",
            "indicatorEnd",
            "childIndicatorStart",
            "childIndicatorEnd",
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
            "android:groupIndicator",
            "android:childDivider",
            "android:indicatorStart",
            "android:indicatorEnd",
            "android:childIndicatorStart",
            "android:childIndicatorEnd",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ExpandableListViewDeepProps = ExpandableListViewDeepProps()

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ExpandableListViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ExpandableListViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ExpandableListViewDeepProps): Map<String, String> {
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
        if (props.groupIndicator.isNotEmpty()) attrs += "android:groupIndicator" to props.groupIndicator
        if (props.childDivider.isNotEmpty()) attrs += "android:childDivider" to props.childDivider
        if (props.indicatorStart != 0f) attrs += "android:indicatorStart" to deepXmlDp(props.indicatorStart)
        if (props.indicatorEnd != 0f) attrs += "android:indicatorEnd" to deepXmlDp(props.indicatorEnd)
        if (props.childIndicatorStart !=
            0f
        ) {
            attrs += "android:childIndicatorStart" to deepXmlDp(props.childIndicatorStart)
        }
        if (props.childIndicatorEnd != 0f) attrs += "android:childIndicatorEnd" to deepXmlDp(props.childIndicatorEnd)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ExpandableListView element for [props]. */
    public fun emit(
        props: ExpandableListViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ExpandableListViewDeepProps,
        styleName: String = "Widget.App.ExpandableListView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ExpandableListView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ExpandableListViewDeepProps,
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
        if (props.groupIndicator.isNotEmpty()) attrs += "android:groupIndicator" to props.groupIndicator
        if (props.childDivider.isNotEmpty()) attrs += "android:childDivider" to props.childDivider
        if (props.indicatorStart != 0f) attrs += "android:indicatorStart" to deepXmlDp(props.indicatorStart)
        if (props.indicatorEnd != 0f) attrs += "android:indicatorEnd" to deepXmlDp(props.indicatorEnd)
        if (props.childIndicatorStart !=
            0f
        ) {
            attrs += "android:childIndicatorStart" to deepXmlDp(props.childIndicatorStart)
        }
        if (props.childIndicatorEnd != 0f) attrs += "android:childIndicatorEnd" to deepXmlDp(props.childIndicatorEnd)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ExpandableListViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.groupIndicator.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.groupIndicator), "groupIndicator")
        }
        if (props.childDivider.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.childDivider), "childDivider")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ViewPager2 widget. Paging container backed by RecyclerView.
 *
 * @property orientation Paging orientation.
 * @property offscreenPageLimit Pages kept offscreen, minus one for default.
 * @property userInputEnabled Whether swipe input is enabled.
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
public data class ViewPager2DeepProps(
    val orientation: String = "horizontal",
    val offscreenPageLimit: Int = 1,
    val userInputEnabled: Boolean = true,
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

/** Emitter for the ViewPager2 widget: Paging container backed by RecyclerView. */
public object ViewPager2DeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ViewPager2"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.viewpager2.widget.ViewPager2"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Collections"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "orientation",
            "offscreenPageLimit",
            "userInputEnabled",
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
    public val attrNames: List<String> = listOf("android:orientation", "app:offscreenPageLimit", "app:userInputEnabled")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ViewPager2DeepProps = ViewPager2DeepProps(offscreenPageLimit = 2)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ViewPager2DeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ViewPager2DeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ViewPager2DeepProps): Map<String, String> {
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
        if (props.orientation != "horizontal") attrs += "android:orientation" to props.orientation
        if (props.offscreenPageLimit != 1) attrs += "app:offscreenPageLimit" to props.offscreenPageLimit.toString()
        if (props.userInputEnabled != true) attrs += "app:userInputEnabled" to props.userInputEnabled.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ViewPager2 element for [props]. */
    public fun emit(
        props: ViewPager2DeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ViewPager2DeepProps,
        styleName: String = "Widget.App.ViewPager2",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ViewPager2 element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ViewPager2DeepProps,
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
        if (props.orientation != "horizontal") attrs += "android:orientation" to props.orientation
        if (props.offscreenPageLimit != 1) attrs += "app:offscreenPageLimit" to props.offscreenPageLimit.toString()
        if (props.userInputEnabled != true) attrs += "app:userInputEnabled" to props.userInputEnabled.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ViewPager2DeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.orientation !in
            setOf("horizontal", "vertical")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "viewPager2.orientation.enum",
                    "ViewPager2 orientation must be one of the supported values",
                    prop = "orientation",
                )
        }
        if (props.offscreenPageLimit ==
            0
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "viewPager2.offscreen.zero",
                    "offscreenPageLimit must be positive or the default sentinel",
                    prop = "offscreenPageLimit",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
