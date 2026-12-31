/**
 * Deepening Android XML emitters for progress widgets.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the ProgressBar widget. Platform progress bar, horizontal or circular.
 *
 * @property progress Current progress value.
 * @property max Maximum progress value.
 * @property indeterminate Whether progress is indeterminate.
 * @property progressTint Progress tint color.
 * @property progressBackgroundTint Track tint color.
 * @property indeterminateTint Indeterminate tint color.
 * @property minHeight Minimum bar height.
 * @property maxHeight Maximum bar height.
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
public data class ProgressBarDeepProps(
    val progress: Int = 0,
    val max: Int = 100,
    val indeterminate: Boolean = true,
    val progressTint: String = "",
    val progressBackgroundTint: String = "",
    val indeterminateTint: String = "",
    val minHeight: Float = 0f,
    val maxHeight: Float = 0f,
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

/** Emitter for the ProgressBar widget: Platform progress bar, horizontal or circular. */
public object ProgressBarDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ProgressBar"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ProgressBar"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Progress"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "progress",
            "max",
            "indeterminate",
            "progressTint",
            "progressBackgroundTint",
            "indeterminateTint",
            "minHeight",
            "maxHeight",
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
            "android:progress",
            "android:max",
            "android:indeterminate",
            "android:progressTint",
            "android:progressBackgroundTint",
            "android:indeterminateTint",
            "android:minHeight",
            "android:maxHeight",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ProgressBarDeepProps = ProgressBarDeepProps(progress = 65, indeterminate = false)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ProgressBarDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ProgressBarDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ProgressBarDeepProps): Map<String, String> {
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
        if (props.progress != 0) attrs += "android:progress" to props.progress.toString()
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != true) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.progressTint.isNotEmpty()) {
            attrs +=
                "android:progressTint" to deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            attrs +=
                "android:progressBackgroundTint" to deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        if (props.indeterminateTint.isNotEmpty()) {
            attrs +=
                "android:indeterminateTint" to deepXmlResolveColorValue(props.indeterminateTint)
        }
        if (props.minHeight != 0f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        if (props.maxHeight != 0f) attrs += "android:maxHeight" to deepXmlDp(props.maxHeight)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ProgressBar element for [props]. */
    public fun emit(
        props: ProgressBarDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ProgressBarDeepProps,
        styleName: String = "Widget.App.ProgressBar",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.progressTint.isNotEmpty()) {
            items["android:progressTint"] =
                deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            items["android:progressBackgroundTint"] =
                deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        if (props.indeterminateTint.isNotEmpty()) {
            items["android:indeterminateTint"] =
                deepXmlResolveColorValue(props.indeterminateTint)
        }
        if (props.minHeight != 0f) items["android:minHeight"] = deepXmlDp(props.minHeight)
        if (props.maxHeight != 0f) items["android:maxHeight"] = deepXmlDp(props.maxHeight)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ProgressBar element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ProgressBarDeepProps,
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
        attrs += "android:progress" to deepXmlPropertyBinding(variable, "progress", twoWay = true)
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != true) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.progressTint.isNotEmpty()) {
            attrs +=
                "android:progressTint" to deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            attrs +=
                "android:progressBackgroundTint" to deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        if (props.indeterminateTint.isNotEmpty()) {
            attrs +=
                "android:indeterminateTint" to deepXmlResolveColorValue(props.indeterminateTint)
        }
        if (props.minHeight != 0f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        if (props.maxHeight != 0f) attrs += "android:maxHeight" to deepXmlDp(props.maxHeight)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ProgressBarDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.progressTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.progressTint), "progressTint")
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.progressBackgroundTint), "progressBackgroundTint")
        }
        if (props.indeterminateTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.indeterminateTint), "indeterminateTint")
        }
        if (props.max <=
            0
        ) {
            diagnostics += DeepXmlDiagnostic("progressBar.max.positive", "max must be positive", prop = "max")
        }
        if (props.progress < 0 ||
            props.progress > props.max
        ) {
            diagnostics +=
                DeepXmlDiagnostic("progressBar.progress.range", "Progress must be inside the range", prop = "progress")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the LinearProgressIndicator widget. Material linear progress indicator.
 *
 * @property progress Current progress value.
 * @property max Maximum progress value.
 * @property indeterminate Whether progress is indeterminate.
 * @property indicatorColor Indicator color.
 * @property trackColor Track color.
 * @property trackThickness Track thickness.
 * @property trackCornerRadius Track corner radius.
 * @property indicatorDirectionLinear Direction the indicator grows.
 * @property showAnimationBehavior Show animation behavior.
 * @property hideAnimationBehavior Hide animation behavior.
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
public data class LinearProgressIndicatorDeepProps(
    val progress: Int = 0,
    val max: Int = 100,
    val indeterminate: Boolean = false,
    val indicatorColor: String = "",
    val trackColor: String = "",
    val trackThickness: Float = 4f,
    val trackCornerRadius: Float = 2f,
    val indicatorDirectionLinear: String = "startToEnd",
    val showAnimationBehavior: String = "none",
    val hideAnimationBehavior: String = "none",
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

/** Emitter for the LinearProgressIndicator widget: Material linear progress indicator. */
public object LinearProgressIndicatorDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "LinearProgressIndicator"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.progressindicator.LinearProgressIndicator"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Progress"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.LinearProgressIndicator"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "progress",
            "max",
            "indeterminate",
            "indicatorColor",
            "trackColor",
            "trackThickness",
            "trackCornerRadius",
            "indicatorDirectionLinear",
            "showAnimationBehavior",
            "hideAnimationBehavior",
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
            "android:progress",
            "android:max",
            "android:indeterminate",
            "app:indicatorColor",
            "app:trackColor",
            "app:trackThickness",
            "app:trackCornerRadius",
            "app:indicatorDirectionLinear",
            "app:showAnimationBehavior",
            "app:hideAnimationBehavior",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): LinearProgressIndicatorDeepProps = LinearProgressIndicatorDeepProps(progress = 65)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: LinearProgressIndicatorDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: LinearProgressIndicatorDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: LinearProgressIndicatorDeepProps): Map<String, String> {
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
        if (props.progress != 0) attrs += "android:progress" to props.progress.toString()
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != false) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.indicatorColor.isNotEmpty()) {
            attrs +=
                "app:indicatorColor" to deepXmlResolveColorValue(props.indicatorColor)
        }
        if (props.trackColor.isNotEmpty()) attrs += "app:trackColor" to deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) attrs += "app:trackThickness" to deepXmlDp(props.trackThickness)
        if (props.trackCornerRadius != 2f) attrs += "app:trackCornerRadius" to deepXmlDp(props.trackCornerRadius)
        if (props.indicatorDirectionLinear !=
            "startToEnd"
        ) {
            attrs += "app:indicatorDirectionLinear" to props.indicatorDirectionLinear
        }
        if (props.showAnimationBehavior != "none") attrs += "app:showAnimationBehavior" to props.showAnimationBehavior
        if (props.hideAnimationBehavior != "none") attrs += "app:hideAnimationBehavior" to props.hideAnimationBehavior
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the LinearProgressIndicator element for [props]. */
    public fun emit(
        props: LinearProgressIndicatorDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: LinearProgressIndicatorDeepProps,
        styleName: String = "Widget.App.LinearProgressIndicator",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.indicatorColor.isNotEmpty()) items["indicatorColor"] = deepXmlResolveColorValue(props.indicatorColor)
        if (props.trackColor.isNotEmpty()) items["trackColor"] = deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) items["trackThickness"] = deepXmlDp(props.trackThickness)
        if (props.trackCornerRadius != 2f) items["trackCornerRadius"] = deepXmlDp(props.trackCornerRadius)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the LinearProgressIndicator element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: LinearProgressIndicatorDeepProps,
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
        attrs += "android:progress" to deepXmlPropertyBinding(variable, "progress", twoWay = true)
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != false) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.indicatorColor.isNotEmpty()) {
            attrs +=
                "app:indicatorColor" to deepXmlResolveColorValue(props.indicatorColor)
        }
        if (props.trackColor.isNotEmpty()) attrs += "app:trackColor" to deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) attrs += "app:trackThickness" to deepXmlDp(props.trackThickness)
        if (props.trackCornerRadius != 2f) attrs += "app:trackCornerRadius" to deepXmlDp(props.trackCornerRadius)
        if (props.indicatorDirectionLinear !=
            "startToEnd"
        ) {
            attrs += "app:indicatorDirectionLinear" to props.indicatorDirectionLinear
        }
        if (props.showAnimationBehavior != "none") attrs += "app:showAnimationBehavior" to props.showAnimationBehavior
        if (props.hideAnimationBehavior != "none") attrs += "app:hideAnimationBehavior" to props.hideAnimationBehavior
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: LinearProgressIndicatorDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.indicatorColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.indicatorColor), "indicatorColor")
        }
        if (props.trackColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColor), "trackColor")
        }
        if (props.indicatorDirectionLinear !in
            setOf("startToEnd", "endToStart")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearProgressIndicator.indicatorDirectionLinear.enum",
                    "LinearProgressIndicator indicatorDirectionLinear must be one of the supported values",
                    prop = "indicatorDirectionLinear",
                )
        }
        if (props.showAnimationBehavior !in
            setOf("none", "inward", "outward")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearProgressIndicator.showAnimationBehavior.enum",
                    "LinearProgressIndicator showAnimationBehavior must be one of the supported values",
                    prop = "showAnimationBehavior",
                )
        }
        if (props.hideAnimationBehavior !in
            setOf("none", "inward", "outward")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearProgressIndicator.hideAnimationBehavior.enum",
                    "LinearProgressIndicator hideAnimationBehavior must be one of the supported values",
                    prop = "hideAnimationBehavior",
                )
        }
        if (props.progress < 0 ||
            props.progress > props.max
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearProgress.progress.range",
                    "Progress must be inside the range",
                    prop = "progress",
                )
        }
        if (props.trackThickness <=
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "linearProgress.thickness.positive",
                    "Track thickness must be positive",
                    prop = "trackThickness",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the CircularProgressIndicator widget. Material circular progress indicator.
 *
 * @property progress Current progress value.
 * @property max Maximum progress value.
 * @property indeterminate Whether progress is indeterminate.
 * @property indicatorColor Indicator color.
 * @property trackColor Track color.
 * @property trackThickness Track thickness.
 * @property indicatorSize Indicator diameter.
 * @property indicatorInset Inset between indicator and bounds.
 * @property trackCornerRadius Track corner radius.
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
public data class CircularProgressIndicatorDeepProps(
    val progress: Int = 0,
    val max: Int = 100,
    val indeterminate: Boolean = true,
    val indicatorColor: String = "",
    val trackColor: String = "",
    val trackThickness: Float = 4f,
    val indicatorSize: Float = 48f,
    val indicatorInset: Float = 4f,
    val trackCornerRadius: Float = 2f,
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

/** Emitter for the CircularProgressIndicator widget: Material circular progress indicator. */
public object CircularProgressIndicatorDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CircularProgressIndicator"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.progressindicator.CircularProgressIndicator"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Progress"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.CircularProgressIndicator"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "progress",
            "max",
            "indeterminate",
            "indicatorColor",
            "trackColor",
            "trackThickness",
            "indicatorSize",
            "indicatorInset",
            "trackCornerRadius",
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
            "android:progress",
            "android:max",
            "android:indeterminate",
            "app:indicatorColor",
            "app:trackColor",
            "app:trackThickness",
            "app:indicatorSize",
            "app:indicatorInset",
            "app:trackCornerRadius",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CircularProgressIndicatorDeepProps =
        CircularProgressIndicatorDeepProps(progress = 30, indeterminate = false)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CircularProgressIndicatorDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CircularProgressIndicatorDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CircularProgressIndicatorDeepProps): Map<String, String> {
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
        if (props.progress != 0) attrs += "android:progress" to props.progress.toString()
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != true) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.indicatorColor.isNotEmpty()) {
            attrs +=
                "app:indicatorColor" to deepXmlResolveColorValue(props.indicatorColor)
        }
        if (props.trackColor.isNotEmpty()) attrs += "app:trackColor" to deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) attrs += "app:trackThickness" to deepXmlDp(props.trackThickness)
        if (props.indicatorSize != 48f) attrs += "app:indicatorSize" to deepXmlDp(props.indicatorSize)
        if (props.indicatorInset != 4f) attrs += "app:indicatorInset" to deepXmlDp(props.indicatorInset)
        if (props.trackCornerRadius != 2f) attrs += "app:trackCornerRadius" to deepXmlDp(props.trackCornerRadius)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CircularProgressIndicator element for [props]. */
    public fun emit(
        props: CircularProgressIndicatorDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CircularProgressIndicatorDeepProps,
        styleName: String = "Widget.App.CircularProgressIndicator",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.indicatorColor.isNotEmpty()) items["indicatorColor"] = deepXmlResolveColorValue(props.indicatorColor)
        if (props.trackColor.isNotEmpty()) items["trackColor"] = deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) items["trackThickness"] = deepXmlDp(props.trackThickness)
        if (props.indicatorSize != 48f) items["indicatorSize"] = deepXmlDp(props.indicatorSize)
        if (props.indicatorInset != 4f) items["indicatorInset"] = deepXmlDp(props.indicatorInset)
        if (props.trackCornerRadius != 2f) items["trackCornerRadius"] = deepXmlDp(props.trackCornerRadius)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CircularProgressIndicator element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CircularProgressIndicatorDeepProps,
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
        attrs += "android:progress" to deepXmlPropertyBinding(variable, "progress", twoWay = true)
        if (props.max != 100) attrs += "android:max" to props.max.toString()
        if (props.indeterminate != true) attrs += "android:indeterminate" to props.indeterminate.toString()
        if (props.indicatorColor.isNotEmpty()) {
            attrs +=
                "app:indicatorColor" to deepXmlResolveColorValue(props.indicatorColor)
        }
        if (props.trackColor.isNotEmpty()) attrs += "app:trackColor" to deepXmlResolveColorValue(props.trackColor)
        if (props.trackThickness != 4f) attrs += "app:trackThickness" to deepXmlDp(props.trackThickness)
        if (props.indicatorSize != 48f) attrs += "app:indicatorSize" to deepXmlDp(props.indicatorSize)
        if (props.indicatorInset != 4f) attrs += "app:indicatorInset" to deepXmlDp(props.indicatorInset)
        if (props.trackCornerRadius != 2f) attrs += "app:trackCornerRadius" to deepXmlDp(props.trackCornerRadius)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CircularProgressIndicatorDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.indicatorColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.indicatorColor), "indicatorColor")
        }
        if (props.trackColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColor), "trackColor")
        }
        if (props.indicatorSize <=
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "circularProgress.size.positive",
                    "Indicator size must be positive",
                    prop = "indicatorSize",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
