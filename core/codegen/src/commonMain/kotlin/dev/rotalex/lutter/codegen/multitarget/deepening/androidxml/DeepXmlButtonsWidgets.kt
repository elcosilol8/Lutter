
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the Button widget. Platform button.
 *
 * @property text Button label.
 * @property textAllCaps Whether the label renders in all caps.
 * @property minWidth Minimum button width.
 * @property minHeight Minimum button height.
 * @property onClick Click handler method name in the host activity.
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
public data class ButtonDeepProps(
    val text: String = "",
    val textAllCaps: Boolean = true,
    val minWidth: Float = 88f,
    val minHeight: Float = 48f,
    val onClick: String = "",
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
    val focusable: Boolean = true,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/**
 * Deepening Android XML emitters for buttons widgets.
 *
 * Emitter for the Button widget: Platform button.
 */
public object ButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Button"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.Button"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Button"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "textAllCaps",
            "minWidth",
            "minHeight",
            "onClick",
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
        listOf("android:text", "android:textAllCaps", "android:minWidth", "android:minHeight", "android:onClick")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ButtonDeepProps = ButtonDeepProps(text = "Save", onClick = "onSaveClicked")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ButtonDeepProps): Map<String, String> {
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
        if (props.textAllCaps != true) attrs += "android:textAllCaps" to props.textAllCaps.toString()
        if (props.minWidth != 88f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 48f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        if (props.onClick.isNotEmpty()) attrs += "android:onClick" to props.onClick
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Button element for [props]. */
    public fun emit(
        props: ButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ButtonDeepProps,
        styleName: String = "Widget.App.Button",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.textAllCaps != true) items["android:textAllCaps"] = props.textAllCaps.toString()
        if (props.minWidth != 88f) items["android:minWidth"] = deepXmlDp(props.minWidth)
        if (props.minHeight != 48f) items["android:minHeight"] = deepXmlDp(props.minHeight)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Button element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ButtonDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = false)
        if (props.textAllCaps != true) attrs += "android:textAllCaps" to props.textAllCaps.toString()
        if (props.minWidth != 88f) attrs += "android:minWidth" to deepXmlDp(props.minWidth)
        if (props.minHeight != 48f) attrs += "android:minHeight" to deepXmlDp(props.minHeight)
        if (props.onClick.isNotEmpty()) attrs += "android:onClick" to props.onClick
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialButton widget. Material button with icon, stroke and corner radius.
 *
 * @property text Button label.
 * @property icon Icon drawable resource.
 * @property iconGravity Icon position relative to the label.
 * @property iconSize Icon size.
 * @property iconPadding Space between icon and label.
 * @property iconTint Icon tint color.
 * @property cornerRadius Corner radius.
 * @property strokeWidth Stroke width for outlined style.
 * @property strokeColor Stroke color.
 * @property backgroundTint Background tint color.
 * @property rippleColor Ripple color.
 * @property insetTop Top inset of the background.
 * @property insetBottom Bottom inset of the background.
 * @property checkable Whether the button can be checked in a toggle group.
 * @property checked Checked state inside a toggle group.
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
public data class MaterialButtonDeepProps(
    val text: String = "",
    val icon: String = "",
    val iconGravity: String = "start",
    val iconSize: Float = 18f,
    val iconPadding: Float = 8f,
    val iconTint: String = "",
    val cornerRadius: Float = 20f,
    val strokeWidth: Float = 0f,
    val strokeColor: String = "",
    val backgroundTint: String = "",
    val rippleColor: String = "",
    val insetTop: Float = 6f,
    val insetBottom: Float = 6f,
    val checkable: Boolean = false,
    val checked: Boolean = false,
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
    val focusable: Boolean = true,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the MaterialButton widget: Material button with icon, stroke and corner radius. */
public object MaterialButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.button.MaterialButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Button"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "icon",
            "iconGravity",
            "iconSize",
            "iconPadding",
            "iconTint",
            "cornerRadius",
            "strokeWidth",
            "strokeColor",
            "backgroundTint",
            "rippleColor",
            "insetTop",
            "insetBottom",
            "checkable",
            "checked",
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
            "android:text",
            "app:icon",
            "app:iconGravity",
            "app:iconSize",
            "app:iconPadding",
            "app:iconTint",
            "app:cornerRadius",
            "app:strokeWidth",
            "app:strokeColor",
            "app:backgroundTint",
            "app:rippleColor",
            "android:insetTop",
            "android:insetBottom",
            "app:checkable",
            "android:checked",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialButtonDeepProps =
        MaterialButtonDeepProps(text = "Save", icon = "@drawable/ic_check")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialButtonDeepProps): Map<String, String> {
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
        if (props.icon.isNotEmpty()) attrs += "app:icon" to props.icon
        if (props.iconGravity != "start") attrs += "app:iconGravity" to props.iconGravity
        if (props.iconSize != 18f) attrs += "app:iconSize" to deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) attrs += "app:iconPadding" to deepXmlDp(props.iconPadding)
        if (props.iconTint.isNotEmpty()) attrs += "app:iconTint" to deepXmlResolveColorValue(props.iconTint)
        if (props.cornerRadius != 20f) attrs += "app:cornerRadius" to deepXmlDp(props.cornerRadius)
        if (props.strokeWidth != 0f) attrs += "app:strokeWidth" to deepXmlDp(props.strokeWidth)
        if (props.strokeColor.isNotEmpty()) attrs += "app:strokeColor" to deepXmlResolveColorValue(props.strokeColor)
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.insetTop != 6f) attrs += "android:insetTop" to deepXmlDp(props.insetTop)
        if (props.insetBottom != 6f) attrs += "android:insetBottom" to deepXmlDp(props.insetBottom)
        if (props.checkable != false) attrs += "app:checkable" to props.checkable.toString()
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialButton element for [props]. */
    public fun emit(
        props: MaterialButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialButtonDeepProps,
        styleName: String = "Widget.App.MaterialButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.iconGravity != "start") items["iconGravity"] = props.iconGravity
        if (props.iconSize != 18f) items["iconSize"] = deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) items["iconPadding"] = deepXmlDp(props.iconPadding)
        if (props.iconTint.isNotEmpty()) items["iconTint"] = deepXmlResolveColorValue(props.iconTint)
        if (props.cornerRadius != 20f) items["cornerRadius"] = deepXmlDp(props.cornerRadius)
        if (props.strokeWidth != 0f) items["strokeWidth"] = deepXmlDp(props.strokeWidth)
        if (props.strokeColor.isNotEmpty()) items["strokeColor"] = deepXmlResolveColorValue(props.strokeColor)
        if (props.backgroundTint.isNotEmpty()) items["backgroundTint"] = deepXmlResolveColorValue(props.backgroundTint)
        if (props.rippleColor.isNotEmpty()) items["rippleColor"] = deepXmlResolveColorValue(props.rippleColor)
        if (props.insetTop != 6f) items["android:insetTop"] = deepXmlDp(props.insetTop)
        if (props.insetBottom != 6f) items["android:insetBottom"] = deepXmlDp(props.insetBottom)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialButtonDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = false)
        if (props.icon.isNotEmpty()) attrs += "app:icon" to props.icon
        if (props.iconGravity != "start") attrs += "app:iconGravity" to props.iconGravity
        if (props.iconSize != 18f) attrs += "app:iconSize" to deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) attrs += "app:iconPadding" to deepXmlDp(props.iconPadding)
        if (props.iconTint.isNotEmpty()) attrs += "app:iconTint" to deepXmlResolveColorValue(props.iconTint)
        if (props.cornerRadius != 20f) attrs += "app:cornerRadius" to deepXmlDp(props.cornerRadius)
        if (props.strokeWidth != 0f) attrs += "app:strokeWidth" to deepXmlDp(props.strokeWidth)
        if (props.strokeColor.isNotEmpty()) attrs += "app:strokeColor" to deepXmlResolveColorValue(props.strokeColor)
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.insetTop != 6f) attrs += "android:insetTop" to deepXmlDp(props.insetTop)
        if (props.insetBottom != 6f) attrs += "android:insetBottom" to deepXmlDp(props.insetBottom)
        if (props.checkable != false) attrs += "app:checkable" to props.checkable.toString()
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.icon.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.icon), "icon")
        if (props.iconGravity !in
            setOf("start", "end", "top", "textStart", "textEnd")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialButton.iconGravity.enum",
                    "MaterialButton iconGravity must be one of the supported values",
                    prop = "iconGravity",
                )
        }
        if (props.iconTint.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.iconTint), "iconTint")
        if (props.strokeColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.strokeColor), "strokeColor")
        }
        if (props.backgroundTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.backgroundTint), "backgroundTint")
        }
        if (props.rippleColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.rippleColor), "rippleColor")
        }
        if (props.cornerRadius <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialButton.cornerRadius.negative",
                    "Corner radius must not be negative",
                    prop = "cornerRadius",
                )
        }
        if (props.iconSize <= 0f &&
            props.icon.isNotEmpty()
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialButton.iconSize.positive",
                    "Icon size must be positive when an icon is set",
                    prop = "icon",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialButtonToggleGroup widget. Group of checkable material buttons with single or multiple
 * selection.
 *
 * @property singleSelection Whether only one button can be checked.
 * @property selectionRequired Whether at least one button must stay checked.
 * @property checkedButtonId Id of the initially checked button.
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
public data class MaterialButtonToggleGroupDeepProps(
    val singleSelection: Boolean = true,
    val selectionRequired: Boolean = false,
    val checkedButtonId: String = "",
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

/** Emitter for the MaterialButtonToggleGroup widget: Group of checkable material buttons with single or multiple
 * selection. */
public object MaterialButtonToggleGroupDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialButtonToggleGroup"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.button.MaterialButtonToggleGroup"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "singleSelection",
            "selectionRequired",
            "checkedButtonId",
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
    public val attrNames: List<String> = listOf("app:singleSelection", "app:selectionRequired", "app:checkedButton")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialButtonToggleGroupDeepProps =
        MaterialButtonToggleGroupDeepProps(
            checkedButtonId = "@id/buttonDay",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialButtonToggleGroupDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialButtonToggleGroupDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialButtonToggleGroupDeepProps): Map<String, String> {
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
        if (props.singleSelection != true) attrs += "app:singleSelection" to props.singleSelection.toString()
        if (props.selectionRequired != false) attrs += "app:selectionRequired" to props.selectionRequired.toString()
        if (props.checkedButtonId.isNotEmpty()) {
            attrs +=
                "app:checkedButton" to deepXmlIdReference(props.checkedButtonId)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialButtonToggleGroup element for [props]. */
    public fun emit(
        props: MaterialButtonToggleGroupDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialButtonToggleGroupDeepProps,
        styleName: String = "Widget.App.MaterialButtonToggleGroup",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialButtonToggleGroup element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialButtonToggleGroupDeepProps,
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
        if (props.singleSelection != true) attrs += "app:singleSelection" to props.singleSelection.toString()
        if (props.selectionRequired != false) attrs += "app:selectionRequired" to props.selectionRequired.toString()
        if (props.checkedButtonId.isNotEmpty()) {
            attrs +=
                "app:checkedButton" to deepXmlIdReference(props.checkedButtonId)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialButtonToggleGroupDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ImageButton widget. Button showing only an image.
 *
 * @property src Image drawable resource.
 * @property scaleType Image scaling mode.
 * @property tint Image tint color.
 * @property adjustViewBounds Whether bounds adjust to the drawable aspect.
 * @property onClick Click handler method name.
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
public data class ImageButtonDeepProps(
    val src: String = "",
    val scaleType: String = "center",
    val tint: String = "",
    val adjustViewBounds: Boolean = false,
    val onClick: String = "",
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
    val focusable: Boolean = true,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the ImageButton widget: Button showing only an image. */
public object ImageButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ImageButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ImageButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "src",
            "scaleType",
            "tint",
            "adjustViewBounds",
            "onClick",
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
        listOf("android:src", "android:scaleType", "android:tint", "android:adjustViewBounds", "android:onClick")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ImageButtonDeepProps =
        ImageButtonDeepProps(src = "@drawable/ic_close", contentDescription = "Close")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ImageButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ImageButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ImageButtonDeepProps): Map<String, String> {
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
        if (props.src.isNotEmpty()) attrs += "android:src" to props.src
        if (props.scaleType != "center") attrs += "android:scaleType" to props.scaleType
        if (props.tint.isNotEmpty()) attrs += "android:tint" to deepXmlResolveColorValue(props.tint)
        if (props.adjustViewBounds != false) attrs += "android:adjustViewBounds" to props.adjustViewBounds.toString()
        if (props.onClick.isNotEmpty()) attrs += "android:onClick" to props.onClick
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ImageButton element for [props]. */
    public fun emit(
        props: ImageButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ImageButtonDeepProps,
        styleName: String = "Widget.App.ImageButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.scaleType != "center") items["android:scaleType"] = props.scaleType
        if (props.tint.isNotEmpty()) items["android:tint"] = deepXmlResolveColorValue(props.tint)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ImageButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ImageButtonDeepProps,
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
        if (props.src.isNotEmpty()) attrs += "android:src" to props.src
        if (props.scaleType != "center") attrs += "android:scaleType" to props.scaleType
        if (props.tint.isNotEmpty()) attrs += "android:tint" to deepXmlResolveColorValue(props.tint)
        if (props.adjustViewBounds != false) attrs += "android:adjustViewBounds" to props.adjustViewBounds.toString()
        if (props.onClick.isNotEmpty()) attrs += "android:onClick" to props.onClick
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ImageButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.src.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.src), "src")
        if (props.scaleType !in
            setOf("center", "centerCrop", "centerInside", "fitCenter", "fitStart", "fitEnd", "fitXY", "matrix")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "imageButton.scaleType.enum",
                    "ImageButton scaleType must be one of the supported values",
                    prop = "scaleType",
                )
        }
        if (props.tint.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.tint), "tint")
        if (props.src.isEmpty()) {
            diagnostics +=
                DeepXmlDiagnostic("imageButton.src.missing", "ImageButton needs a source drawable", prop = "src")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the FloatingActionButton widget. Material floating action button.
 *
 * @property src Icon drawable resource.
 * @property fabSize Fab size preset.
 * @property backgroundTint Background tint color.
 * @property tint Icon tint color.
 * @property rippleColor Ripple color.
 * @property elevation Resting elevation.
 * @property hoveredFocusedTranslationZ Translation while hovered or focused.
 * @property pressedTranslationZ Translation while pressed.
 * @property borderWidth Border width for compatibility.
 * @property useCompatPadding Whether compat padding reserves shadow space.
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
public data class FloatingActionButtonDeepProps(
    val src: String = "",
    val fabSize: String = "normal",
    val backgroundTint: String = "",
    val tint: String = "",
    val rippleColor: String = "",
    val elevation: Float = 6f,
    val hoveredFocusedTranslationZ: Float = 8f,
    val pressedTranslationZ: Float = 12f,
    val borderWidth: Float = 0f,
    val useCompatPadding: Boolean = false,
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
    val focusable: Boolean = true,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the FloatingActionButton widget: Material floating action button. */
public object FloatingActionButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "FloatingActionButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.floatingactionbutton.FloatingActionButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.FloatingActionButton.Primary"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "src",
            "fabSize",
            "backgroundTint",
            "tint",
            "rippleColor",
            "elevation",
            "hoveredFocusedTranslationZ",
            "pressedTranslationZ",
            "borderWidth",
            "useCompatPadding",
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
            "android:src",
            "app:fabSize",
            "app:backgroundTint",
            "app:tint",
            "app:rippleColor",
            "app:elevation",
            "app:hoveredFocusedTranslationZ",
            "app:pressedTranslationZ",
            "app:borderWidth",
            "app:useCompatPadding",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): FloatingActionButtonDeepProps =
        FloatingActionButtonDeepProps(src = "@drawable/ic_add", contentDescription = "Create")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: FloatingActionButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: FloatingActionButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: FloatingActionButtonDeepProps): Map<String, String> {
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
        if (props.src.isNotEmpty()) attrs += "android:src" to props.src
        if (props.fabSize != "normal") attrs += "app:fabSize" to props.fabSize
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.tint.isNotEmpty()) attrs += "app:tint" to deepXmlResolveColorValue(props.tint)
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.elevation != 6f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.hoveredFocusedTranslationZ !=
            8f
        ) {
            attrs += "app:hoveredFocusedTranslationZ" to deepXmlDp(props.hoveredFocusedTranslationZ)
        }
        if (props.pressedTranslationZ != 12f) attrs += "app:pressedTranslationZ" to deepXmlDp(props.pressedTranslationZ)
        if (props.borderWidth != 0f) attrs += "app:borderWidth" to deepXmlDp(props.borderWidth)
        if (props.useCompatPadding != false) attrs += "app:useCompatPadding" to props.useCompatPadding.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the FloatingActionButton element for [props]. */
    public fun emit(
        props: FloatingActionButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: FloatingActionButtonDeepProps,
        styleName: String = "Widget.App.FloatingActionButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.fabSize != "normal") items["fabSize"] = props.fabSize
        if (props.backgroundTint.isNotEmpty()) items["backgroundTint"] = deepXmlResolveColorValue(props.backgroundTint)
        if (props.tint.isNotEmpty()) items["tint"] = deepXmlResolveColorValue(props.tint)
        if (props.rippleColor.isNotEmpty()) items["rippleColor"] = deepXmlResolveColorValue(props.rippleColor)
        if (props.elevation != 6f) items["elevation"] = deepXmlDp(props.elevation)
        if (props.hoveredFocusedTranslationZ !=
            8f
        ) {
            items["hoveredFocusedTranslationZ"] = deepXmlDp(props.hoveredFocusedTranslationZ)
        }
        if (props.pressedTranslationZ != 12f) items["pressedTranslationZ"] = deepXmlDp(props.pressedTranslationZ)
        if (props.borderWidth != 0f) items["borderWidth"] = deepXmlDp(props.borderWidth)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the FloatingActionButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: FloatingActionButtonDeepProps,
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
        if (props.src.isNotEmpty()) attrs += "android:src" to props.src
        if (props.fabSize != "normal") attrs += "app:fabSize" to props.fabSize
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.tint.isNotEmpty()) attrs += "app:tint" to deepXmlResolveColorValue(props.tint)
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.elevation != 6f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.hoveredFocusedTranslationZ !=
            8f
        ) {
            attrs += "app:hoveredFocusedTranslationZ" to deepXmlDp(props.hoveredFocusedTranslationZ)
        }
        if (props.pressedTranslationZ != 12f) attrs += "app:pressedTranslationZ" to deepXmlDp(props.pressedTranslationZ)
        if (props.borderWidth != 0f) attrs += "app:borderWidth" to deepXmlDp(props.borderWidth)
        if (props.useCompatPadding != false) attrs += "app:useCompatPadding" to props.useCompatPadding.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: FloatingActionButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.src.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.src), "src")
        if (props.fabSize !in
            setOf("auto", "mini", "normal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "floatingActionButton.fabSize.enum",
                    "FloatingActionButton fabSize must be one of the supported values",
                    prop = "fabSize",
                )
        }
        if (props.backgroundTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.backgroundTint), "backgroundTint")
        }
        if (props.tint.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.tint), "tint")
        if (props.rippleColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.rippleColor), "rippleColor")
        }
        if (props.elevation <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic("fab.elevation.negative", "Fab elevation must not be negative", prop = "elevation")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ExtendedFloatingActionButton widget. Extended fab with icon and label that can shrink.
 *
 * @property text Fab label.
 * @property icon Icon drawable resource.
 * @property iconGravity Icon position relative to the label.
 * @property iconSize Icon size.
 * @property iconPadding Space between icon and label.
 * @property backgroundTint Background tint color.
 * @property cornerRadius Corner radius.
 * @property elevation Resting elevation.
 * @property extended Whether the fab starts extended.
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
public data class ExtendedFloatingActionButtonDeepProps(
    val text: String = "",
    val icon: String = "",
    val iconGravity: String = "start",
    val iconSize: Float = 24f,
    val iconPadding: Float = 8f,
    val backgroundTint: String = "",
    val cornerRadius: Float = 16f,
    val elevation: Float = 6f,
    val extended: Boolean = true,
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
    val focusable: Boolean = true,
    val accessibilityHeading: Boolean = false,
    val accessibilityLiveRegion: String = "",
    val labelForId: String = "",
    val nextFocusForwardId: String = "",
    val childrenXml: String = "",
)

/** Emitter for the ExtendedFloatingActionButton widget: Extended fab with icon and label that can shrink. */
public object ExtendedFloatingActionButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ExtendedFloatingActionButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Buttons"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.ExtendedFloatingActionButton.Primary"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "icon",
            "iconGravity",
            "iconSize",
            "iconPadding",
            "backgroundTint",
            "cornerRadius",
            "elevation",
            "extended",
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
            "android:text",
            "app:icon",
            "app:iconGravity",
            "app:iconSize",
            "app:iconPadding",
            "app:backgroundTint",
            "app:cornerRadius",
            "app:elevation",
            "app:extended",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ExtendedFloatingActionButtonDeepProps =
        ExtendedFloatingActionButtonDeepProps(text = "Compose", icon = "@drawable/ic_edit")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ExtendedFloatingActionButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ExtendedFloatingActionButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ExtendedFloatingActionButtonDeepProps): Map<String, String> {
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
        if (props.icon.isNotEmpty()) attrs += "app:icon" to props.icon
        if (props.iconGravity != "start") attrs += "app:iconGravity" to props.iconGravity
        if (props.iconSize != 24f) attrs += "app:iconSize" to deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) attrs += "app:iconPadding" to deepXmlDp(props.iconPadding)
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.cornerRadius != 16f) attrs += "app:cornerRadius" to deepXmlDp(props.cornerRadius)
        if (props.elevation != 6f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.extended != true) attrs += "app:extended" to props.extended.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ExtendedFloatingActionButton element for [props]. */
    public fun emit(
        props: ExtendedFloatingActionButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ExtendedFloatingActionButtonDeepProps,
        styleName: String = "Widget.App.ExtendedFloatingActionButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.iconGravity != "start") items["iconGravity"] = props.iconGravity
        if (props.iconSize != 24f) items["iconSize"] = deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) items["iconPadding"] = deepXmlDp(props.iconPadding)
        if (props.backgroundTint.isNotEmpty()) items["backgroundTint"] = deepXmlResolveColorValue(props.backgroundTint)
        if (props.cornerRadius != 16f) items["cornerRadius"] = deepXmlDp(props.cornerRadius)
        if (props.elevation != 6f) items["elevation"] = deepXmlDp(props.elevation)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ExtendedFloatingActionButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ExtendedFloatingActionButtonDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = false)
        if (props.icon.isNotEmpty()) attrs += "app:icon" to props.icon
        if (props.iconGravity != "start") attrs += "app:iconGravity" to props.iconGravity
        if (props.iconSize != 24f) attrs += "app:iconSize" to deepXmlDp(props.iconSize)
        if (props.iconPadding != 8f) attrs += "app:iconPadding" to deepXmlDp(props.iconPadding)
        if (props.backgroundTint.isNotEmpty()) {
            attrs +=
                "app:backgroundTint" to deepXmlResolveColorValue(props.backgroundTint)
        }
        if (props.cornerRadius != 16f) attrs += "app:cornerRadius" to deepXmlDp(props.cornerRadius)
        if (props.elevation != 6f) attrs += "app:elevation" to deepXmlDp(props.elevation)
        if (props.extended != true) attrs += "app:extended" to props.extended.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ExtendedFloatingActionButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.icon.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.icon), "icon")
        if (props.iconGravity !in
            setOf("start", "end", "textStart", "textEnd")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "extendedFloatingActionButton.iconGravity.enum",
                    "ExtendedFloatingActionButton iconGravity must be one of the supported values",
                    prop = "iconGravity",
                )
        }
        if (props.backgroundTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.backgroundTint), "backgroundTint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
