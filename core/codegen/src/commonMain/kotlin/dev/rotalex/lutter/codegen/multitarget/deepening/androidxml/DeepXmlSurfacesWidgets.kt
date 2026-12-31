/**
 * Deepening Android XML emitters for surfaces widgets.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the CardView widget. Card with corner radius and shadow elevation.
 *
 * @property cardCornerRadius Corner radius.
 * @property cardElevation Shadow elevation.
 * @property cardMaxElevation Maximum shadow elevation reserving padding.
 * @property cardBackgroundColor Card background color.
 * @property cardUseCompatPadding Whether compat padding reserves shadow space.
 * @property cardPreventCornerOverlap Whether content avoids corner overlap.
 * @property contentPadding Uniform content padding.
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
public data class CardViewDeepProps(
    val cardCornerRadius: Float = 4f,
    val cardElevation: Float = 2f,
    val cardMaxElevation: Float = 2f,
    val cardBackgroundColor: String = "",
    val cardUseCompatPadding: Boolean = false,
    val cardPreventCornerOverlap: Boolean = true,
    val contentPadding: Float = 0f,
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

/** Emitter for the CardView widget: Card with corner radius and shadow elevation. */
public object CardViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CardView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.cardview.widget.CardView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Surfaces"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "cardCornerRadius",
            "cardElevation",
            "cardMaxElevation",
            "cardBackgroundColor",
            "cardUseCompatPadding",
            "cardPreventCornerOverlap",
            "contentPadding",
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
            "app:cardCornerRadius",
            "app:cardElevation",
            "app:cardMaxElevation",
            "app:cardBackgroundColor",
            "app:cardUseCompatPadding",
            "app:cardPreventCornerOverlap",
            "app:contentPadding",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CardViewDeepProps =
        CardViewDeepProps(
            contentPadding = 16f,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CardViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CardViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CardViewDeepProps): Map<String, String> {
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
        if (props.cardCornerRadius != 4f) attrs += "app:cardCornerRadius" to deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 2f) attrs += "app:cardElevation" to deepXmlDp(props.cardElevation)
        if (props.cardMaxElevation != 2f) attrs += "app:cardMaxElevation" to deepXmlDp(props.cardMaxElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:cardBackgroundColor" to deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        if (props.cardUseCompatPadding !=
            false
        ) {
            attrs += "app:cardUseCompatPadding" to props.cardUseCompatPadding.toString()
        }
        if (props.cardPreventCornerOverlap !=
            true
        ) {
            attrs += "app:cardPreventCornerOverlap" to props.cardPreventCornerOverlap.toString()
        }
        if (props.contentPadding != 0f) attrs += "app:contentPadding" to deepXmlDp(props.contentPadding)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CardView element for [props]. */
    public fun emit(
        props: CardViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CardViewDeepProps,
        styleName: String = "Widget.App.CardView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.cardCornerRadius != 4f) items["cardCornerRadius"] = deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 2f) items["cardElevation"] = deepXmlDp(props.cardElevation)
        if (props.cardMaxElevation != 2f) items["cardMaxElevation"] = deepXmlDp(props.cardMaxElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            items["cardBackgroundColor"] =
                deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CardView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CardViewDeepProps,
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
        if (props.cardCornerRadius != 4f) attrs += "app:cardCornerRadius" to deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 2f) attrs += "app:cardElevation" to deepXmlDp(props.cardElevation)
        if (props.cardMaxElevation != 2f) attrs += "app:cardMaxElevation" to deepXmlDp(props.cardMaxElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:cardBackgroundColor" to deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        if (props.cardUseCompatPadding !=
            false
        ) {
            attrs += "app:cardUseCompatPadding" to props.cardUseCompatPadding.toString()
        }
        if (props.cardPreventCornerOverlap !=
            true
        ) {
            attrs += "app:cardPreventCornerOverlap" to props.cardPreventCornerOverlap.toString()
        }
        if (props.contentPadding != 0f) attrs += "app:contentPadding" to deepXmlDp(props.contentPadding)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CardViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.cardBackgroundColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.cardBackgroundColor), "cardBackgroundColor")
        }
        if (props.cardElevation <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "cardView.elevation.negative",
                    "Card elevation must not be negative",
                    prop = "cardElevation",
                )
        }
        if (props.cardMaxElevation <
            props.cardElevation
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "cardView.maxElevation.below",
                    "cardMaxElevation must cover cardElevation",
                    prop = "cardElevation",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialCardView widget. Material card with stroke, checkable state and ripple.
 *
 * @property cardCornerRadius Corner radius.
 * @property cardElevation Shadow elevation.
 * @property cardBackgroundColor Card background color.
 * @property strokeColor Stroke color.
 * @property strokeWidth Stroke width.
 * @property checkedIcon Icon shown while checked.
 * @property checkedIconTint Checked icon tint color.
 * @property checkedIconMargin Checked icon margin.
 * @property checkable Whether the card can be checked.
 * @property checked Checked state.
 * @property rippleColor Ripple color.
 * @property draggable Whether the card supports drag handling.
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
public data class MaterialCardViewDeepProps(
    val cardCornerRadius: Float = 12f,
    val cardElevation: Float = 1f,
    val cardBackgroundColor: String = "",
    val strokeColor: String = "",
    val strokeWidth: Float = 1f,
    val checkedIcon: String = "",
    val checkedIconTint: String = "",
    val checkedIconMargin: Float = 8f,
    val checkable: Boolean = false,
    val checked: Boolean = false,
    val rippleColor: String = "",
    val draggable: Boolean = false,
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

/** Emitter for the MaterialCardView widget: Material card with stroke, checkable state and ripple. */
public object MaterialCardViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialCardView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.card.MaterialCardView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Surfaces"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.CardView.Outlined"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "cardCornerRadius",
            "cardElevation",
            "cardBackgroundColor",
            "strokeColor",
            "strokeWidth",
            "checkedIcon",
            "checkedIconTint",
            "checkedIconMargin",
            "checkable",
            "checked",
            "rippleColor",
            "draggable",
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
            "app:cardCornerRadius",
            "app:cardElevation",
            "app:cardBackgroundColor",
            "app:strokeColor",
            "app:strokeWidth",
            "app:checkedIcon",
            "app:checkedIconTint",
            "app:checkedIconMargin",
            "android:checkable",
            "android:checked",
            "app:rippleColor",
            "app:draggable",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialCardViewDeepProps =
        MaterialCardViewDeepProps(
            checkable = true,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialCardViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialCardViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialCardViewDeepProps): Map<String, String> {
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
        if (props.cardCornerRadius != 12f) attrs += "app:cardCornerRadius" to deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 1f) attrs += "app:cardElevation" to deepXmlDp(props.cardElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:cardBackgroundColor" to deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        if (props.strokeColor.isNotEmpty()) attrs += "app:strokeColor" to deepXmlResolveColorValue(props.strokeColor)
        if (props.strokeWidth != 1f) attrs += "app:strokeWidth" to deepXmlDp(props.strokeWidth)
        if (props.checkedIcon.isNotEmpty()) attrs += "app:checkedIcon" to props.checkedIcon
        if (props.checkedIconTint.isNotEmpty()) {
            attrs +=
                "app:checkedIconTint" to deepXmlResolveColorValue(props.checkedIconTint)
        }
        if (props.checkedIconMargin != 8f) attrs += "app:checkedIconMargin" to deepXmlDp(props.checkedIconMargin)
        if (props.checkable != false) attrs += "android:checkable" to props.checkable.toString()
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.draggable != false) attrs += "app:draggable" to props.draggable.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialCardView element for [props]. */
    public fun emit(
        props: MaterialCardViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialCardViewDeepProps,
        styleName: String = "Widget.App.MaterialCardView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.cardCornerRadius != 12f) items["cardCornerRadius"] = deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 1f) items["cardElevation"] = deepXmlDp(props.cardElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            items["cardBackgroundColor"] =
                deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        if (props.strokeColor.isNotEmpty()) items["strokeColor"] = deepXmlResolveColorValue(props.strokeColor)
        if (props.strokeWidth != 1f) items["strokeWidth"] = deepXmlDp(props.strokeWidth)
        if (props.checkedIconTint.isNotEmpty()) {
            items["checkedIconTint"] =
                deepXmlResolveColorValue(props.checkedIconTint)
        }
        if (props.checkedIconMargin != 8f) items["checkedIconMargin"] = deepXmlDp(props.checkedIconMargin)
        if (props.rippleColor.isNotEmpty()) items["rippleColor"] = deepXmlResolveColorValue(props.rippleColor)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialCardView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialCardViewDeepProps,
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
        if (props.cardCornerRadius != 12f) attrs += "app:cardCornerRadius" to deepXmlDp(props.cardCornerRadius)
        if (props.cardElevation != 1f) attrs += "app:cardElevation" to deepXmlDp(props.cardElevation)
        if (props.cardBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:cardBackgroundColor" to deepXmlResolveColorValue(props.cardBackgroundColor)
        }
        if (props.strokeColor.isNotEmpty()) attrs += "app:strokeColor" to deepXmlResolveColorValue(props.strokeColor)
        if (props.strokeWidth != 1f) attrs += "app:strokeWidth" to deepXmlDp(props.strokeWidth)
        if (props.checkedIcon.isNotEmpty()) attrs += "app:checkedIcon" to props.checkedIcon
        if (props.checkedIconTint.isNotEmpty()) {
            attrs +=
                "app:checkedIconTint" to deepXmlResolveColorValue(props.checkedIconTint)
        }
        if (props.checkedIconMargin != 8f) attrs += "app:checkedIconMargin" to deepXmlDp(props.checkedIconMargin)
        if (props.checkable != false) attrs += "android:checkable" to props.checkable.toString()
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.draggable != false) attrs += "app:draggable" to props.draggable.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialCardViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.cardBackgroundColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.cardBackgroundColor), "cardBackgroundColor")
        }
        if (props.strokeColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.strokeColor), "strokeColor")
        }
        if (props.checkedIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.checkedIcon), "checkedIcon")
        }
        if (props.checkedIconTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.checkedIconTint), "checkedIconTint")
        }
        if (props.rippleColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.rippleColor), "rippleColor")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the BottomSheetBehaviorView widget. Drag handle shown at the top of a bottom sheet.
 *
 * @property tint Handle tint color.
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
public data class BottomSheetBehaviorViewDeepProps(
    val tint: String = "",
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

/** Emitter for the BottomSheetBehaviorView widget: Drag handle shown at the top of a bottom sheet. */
public object BottomSheetBehaviorViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "BottomSheetBehaviorView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.bottomsheet.BottomSheetDragHandleView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Surfaces"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "tint",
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
    public val attrNames: List<String> = listOf("app:tint")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): BottomSheetBehaviorViewDeepProps = BottomSheetBehaviorViewDeepProps()

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: BottomSheetBehaviorViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: BottomSheetBehaviorViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: BottomSheetBehaviorViewDeepProps): Map<String, String> {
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
        if (props.tint.isNotEmpty()) attrs += "app:tint" to deepXmlResolveColorValue(props.tint)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the BottomSheetBehaviorView element for [props]. */
    public fun emit(
        props: BottomSheetBehaviorViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: BottomSheetBehaviorViewDeepProps,
        styleName: String = "Widget.App.BottomSheetBehaviorView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.tint.isNotEmpty()) items["tint"] = deepXmlResolveColorValue(props.tint)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the BottomSheetBehaviorView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: BottomSheetBehaviorViewDeepProps,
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
        if (props.tint.isNotEmpty()) attrs += "app:tint" to deepXmlResolveColorValue(props.tint)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: BottomSheetBehaviorViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.tint.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.tint), "tint")
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
