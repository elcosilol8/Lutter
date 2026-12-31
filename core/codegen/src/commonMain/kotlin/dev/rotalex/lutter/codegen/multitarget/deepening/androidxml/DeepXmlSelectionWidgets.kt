/**
 * Deepening Android XML emitters for selection widgets.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the CheckBox widget. Platform checkbox with label.
 *
 * @property text Label beside the box.
 * @property checked Checked state.
 * @property buttonTint Box tint color.
 * @property textColor Label color.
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
public data class CheckBoxDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val buttonTint: String = "",
    val textColor: String = "",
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

/** Emitter for the CheckBox widget: Platform checkbox with label. */
public object CheckBoxDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CheckBox"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.CheckBox"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "buttonTint",
            "textColor",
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
        listOf("android:text", "android:checked", "android:buttonTint", "android:textColor")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CheckBoxDeepProps = CheckBoxDeepProps(text = "I agree", checked = true)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CheckBoxDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CheckBoxDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CheckBoxDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.buttonTint.isNotEmpty()) attrs += "android:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CheckBox element for [props]. */
    public fun emit(
        props: CheckBoxDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CheckBoxDeepProps,
        styleName: String = "Widget.App.CheckBox",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.buttonTint.isNotEmpty()) items["android:buttonTint"] = deepXmlResolveColorValue(props.buttonTint)
        if (props.textColor.isNotEmpty()) items["android:textColor"] = deepXmlResolveColorValue(props.textColor)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CheckBox element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CheckBoxDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.buttonTint.isNotEmpty()) attrs += "android:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CheckBoxDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.buttonTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.buttonTint), "buttonTint")
        }
        if (props.textColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.textColor), "textColor")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialCheckBox widget. Material checkbox with error and indeterminate states.
 *
 * @property text Label beside the box.
 * @property checked Checked state.
 * @property checkedState Tri state value, 0 unchecked, 1 checked, 2 indeterminate.
 * @property buttonTint Box tint color.
 * @property errorShown Whether the error state shows.
 * @property useMaterialThemeColors Whether theme colors apply.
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
public data class MaterialCheckBoxDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val checkedState: Int = 0,
    val buttonTint: String = "",
    val errorShown: Boolean = false,
    val useMaterialThemeColors: Boolean = true,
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

/** Emitter for the MaterialCheckBox widget: Material checkbox with error and indeterminate states. */
public object MaterialCheckBoxDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialCheckBox"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.checkbox.MaterialCheckBox"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.CompoundButton.CheckBox"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "checkedState",
            "buttonTint",
            "errorShown",
            "useMaterialThemeColors",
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
            "android:checked",
            "app:checkedState",
            "app:buttonTint",
            "app:errorShown",
            "app:useMaterialThemeColors",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialCheckBoxDeepProps =
        MaterialCheckBoxDeepProps(text = "Select all", checkedState = 2)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialCheckBoxDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialCheckBoxDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialCheckBoxDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.checkedState != 0) attrs += "app:checkedState" to props.checkedState.toString()
        if (props.buttonTint.isNotEmpty()) attrs += "app:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.errorShown != false) attrs += "app:errorShown" to props.errorShown.toString()
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialCheckBox element for [props]. */
    public fun emit(
        props: MaterialCheckBoxDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialCheckBoxDeepProps,
        styleName: String = "Widget.App.MaterialCheckBox",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.buttonTint.isNotEmpty()) items["buttonTint"] = deepXmlResolveColorValue(props.buttonTint)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialCheckBox element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialCheckBoxDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.checkedState != 0) attrs += "app:checkedState" to props.checkedState.toString()
        if (props.buttonTint.isNotEmpty()) attrs += "app:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.errorShown != false) attrs += "app:errorShown" to props.errorShown.toString()
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialCheckBoxDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.buttonTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.buttonTint), "buttonTint")
        }
        if (props.checkedState !in
            0..2
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialCheckBox.state.range",
                    "checkedState must be 0, 1 or 2",
                    prop = "checkedState",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the RadioButton widget. Platform radio button with label.
 *
 * @property text Label beside the button.
 * @property checked Checked state.
 * @property buttonTint Button tint color.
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
public data class RadioButtonDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val buttonTint: String = "",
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

/** Emitter for the RadioButton widget: Platform radio button with label. */
public object RadioButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RadioButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.RadioButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "buttonTint",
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
    public val attrNames: List<String> = listOf("android:text", "android:checked", "android:buttonTint")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RadioButtonDeepProps = RadioButtonDeepProps(text = "Light", checked = true)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RadioButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RadioButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RadioButtonDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.buttonTint.isNotEmpty()) attrs += "android:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RadioButton element for [props]. */
    public fun emit(
        props: RadioButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RadioButtonDeepProps,
        styleName: String = "Widget.App.RadioButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.buttonTint.isNotEmpty()) items["android:buttonTint"] = deepXmlResolveColorValue(props.buttonTint)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RadioButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RadioButtonDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.buttonTint.isNotEmpty()) attrs += "android:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RadioButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.buttonTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.buttonTint), "buttonTint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialRadioButton widget. Material radio button with error state.
 *
 * @property text Label beside the button.
 * @property checked Checked state.
 * @property buttonTint Button tint color.
 * @property errorShown Whether the error state shows.
 * @property useMaterialThemeColors Whether theme colors apply.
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
public data class MaterialRadioButtonDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val buttonTint: String = "",
    val errorShown: Boolean = false,
    val useMaterialThemeColors: Boolean = true,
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

/** Emitter for the MaterialRadioButton widget: Material radio button with error state. */
public object MaterialRadioButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialRadioButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.radiobutton.MaterialRadioButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.CompoundButton.RadioButton"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "buttonTint",
            "errorShown",
            "useMaterialThemeColors",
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
        listOf("android:text", "android:checked", "app:buttonTint", "app:errorShown", "app:useMaterialThemeColors")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialRadioButtonDeepProps = MaterialRadioButtonDeepProps(text = "Dark")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialRadioButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialRadioButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialRadioButtonDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.buttonTint.isNotEmpty()) attrs += "app:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.errorShown != false) attrs += "app:errorShown" to props.errorShown.toString()
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialRadioButton element for [props]. */
    public fun emit(
        props: MaterialRadioButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialRadioButtonDeepProps,
        styleName: String = "Widget.App.MaterialRadioButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.buttonTint.isNotEmpty()) items["buttonTint"] = deepXmlResolveColorValue(props.buttonTint)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialRadioButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialRadioButtonDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.buttonTint.isNotEmpty()) attrs += "app:buttonTint" to deepXmlResolveColorValue(props.buttonTint)
        if (props.errorShown != false) attrs += "app:errorShown" to props.errorShown.toString()
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialRadioButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.buttonTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.buttonTint), "buttonTint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the RadioGroup widget. Group enforcing single selection among radio buttons.
 *
 * @property orientation Layout orientation of the options.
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
public data class RadioGroupDeepProps(
    val orientation: String = "vertical",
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

/** Emitter for the RadioGroup widget: Group enforcing single selection among radio buttons. */
public object RadioGroupDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RadioGroup"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.RadioGroup"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "orientation",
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
    public val attrNames: List<String> = listOf("android:orientation", "android:checkedButton")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RadioGroupDeepProps =
        RadioGroupDeepProps(
            checkedButtonId = "@id/radioLight",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RadioGroupDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RadioGroupDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RadioGroupDeepProps): Map<String, String> {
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
        if (props.checkedButtonId.isNotEmpty()) {
            attrs +=
                "android:checkedButton" to deepXmlIdReference(props.checkedButtonId)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RadioGroup element for [props]. */
    public fun emit(
        props: RadioGroupDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RadioGroupDeepProps,
        styleName: String = "Widget.App.RadioGroup",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RadioGroup element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RadioGroupDeepProps,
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
        if (props.checkedButtonId.isNotEmpty()) {
            attrs +=
                "android:checkedButton" to deepXmlIdReference(props.checkedButtonId)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RadioGroupDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.orientation !in
            setOf("vertical", "horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "radioGroup.orientation.enum",
                    "RadioGroup orientation must be one of the supported values",
                    prop = "orientation",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Switch widget. Platform switch with on and off text.
 *
 * @property text Label beside the switch.
 * @property checked On state.
 * @property textOn Text shown while on.
 * @property textOff Text shown while off.
 * @property showText Whether on and off text shows inside the thumb.
 * @property thumbTint Thumb tint color.
 * @property trackTint Track tint color.
 * @property switchMinWidth Minimum switch width.
 * @property switchPadding Padding between label and switch.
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
public data class SwitchDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val textOn: String = "",
    val textOff: String = "",
    val showText: Boolean = false,
    val thumbTint: String = "",
    val trackTint: String = "",
    val switchMinWidth: Float = 48f,
    val switchPadding: Float = 0f,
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

/** Emitter for the Switch widget: Platform switch with on and off text. */
public object SwitchDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Switch"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.Switch"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "textOn",
            "textOff",
            "showText",
            "thumbTint",
            "trackTint",
            "switchMinWidth",
            "switchPadding",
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
            "android:checked",
            "android:textOn",
            "android:textOff",
            "android:showText",
            "android:thumbTint",
            "android:trackTint",
            "android:switchMinWidth",
            "android:switchPadding",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SwitchDeepProps = SwitchDeepProps(text = "Wi-Fi", checked = true)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SwitchDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SwitchDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SwitchDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.textOn.isNotEmpty()) attrs += "android:textOn" to props.textOn
        if (props.textOff.isNotEmpty()) attrs += "android:textOff" to props.textOff
        if (props.showText != false) attrs += "android:showText" to props.showText.toString()
        if (props.thumbTint.isNotEmpty()) attrs += "android:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) attrs += "android:trackTint" to deepXmlResolveColorValue(props.trackTint)
        if (props.switchMinWidth != 48f) attrs += "android:switchMinWidth" to deepXmlDp(props.switchMinWidth)
        if (props.switchPadding != 0f) attrs += "android:switchPadding" to deepXmlDp(props.switchPadding)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Switch element for [props]. */
    public fun emit(
        props: SwitchDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SwitchDeepProps,
        styleName: String = "Widget.App.Switch",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.thumbTint.isNotEmpty()) items["android:thumbTint"] = deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) items["android:trackTint"] = deepXmlResolveColorValue(props.trackTint)
        if (props.switchMinWidth != 48f) items["android:switchMinWidth"] = deepXmlDp(props.switchMinWidth)
        if (props.switchPadding != 0f) items["android:switchPadding"] = deepXmlDp(props.switchPadding)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Switch element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SwitchDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.textOn.isNotEmpty()) attrs += "android:textOn" to props.textOn
        if (props.textOff.isNotEmpty()) attrs += "android:textOff" to props.textOff
        if (props.showText != false) attrs += "android:showText" to props.showText.toString()
        if (props.thumbTint.isNotEmpty()) attrs += "android:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) attrs += "android:trackTint" to deepXmlResolveColorValue(props.trackTint)
        if (props.switchMinWidth != 48f) attrs += "android:switchMinWidth" to deepXmlDp(props.switchMinWidth)
        if (props.switchPadding != 0f) attrs += "android:switchPadding" to deepXmlDp(props.switchPadding)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SwitchDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.thumbTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbTint), "thumbTint")
        }
        if (props.trackTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackTint), "trackTint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialSwitch widget. Material switch with thumb icon support.
 *
 * @property text Label beside the switch.
 * @property checked On state.
 * @property thumbIcon Icon drawable inside the thumb.
 * @property thumbIconTint Thumb icon tint color.
 * @property thumbTint Thumb tint color.
 * @property trackTint Track tint color.
 * @property trackDecorationTint Track decoration tint color.
 * @property useMaterialThemeColors Whether theme colors apply.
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
public data class MaterialSwitchDeepProps(
    val text: String = "",
    val checked: Boolean = false,
    val thumbIcon: String = "",
    val thumbIconTint: String = "",
    val thumbTint: String = "",
    val trackTint: String = "",
    val trackDecorationTint: String = "",
    val useMaterialThemeColors: Boolean = true,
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

/** Emitter for the MaterialSwitch widget: Material switch with thumb icon support. */
public object MaterialSwitchDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialSwitch"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.materialswitch.MaterialSwitch"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.CompoundButton.MaterialSwitch"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checked",
            "thumbIcon",
            "thumbIconTint",
            "thumbTint",
            "trackTint",
            "trackDecorationTint",
            "useMaterialThemeColors",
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
            "android:checked",
            "app:thumbIcon",
            "app:thumbIconTint",
            "app:thumbTint",
            "app:trackTint",
            "app:trackDecorationTint",
            "app:useMaterialThemeColors",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialSwitchDeepProps =
        MaterialSwitchDeepProps(text = "Bluetooth", thumbIcon = "@drawable/ic_check")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialSwitchDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialSwitchDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialSwitchDeepProps): Map<String, String> {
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
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.thumbIcon.isNotEmpty()) attrs += "app:thumbIcon" to props.thumbIcon
        if (props.thumbIconTint.isNotEmpty()) {
            attrs +=
                "app:thumbIconTint" to deepXmlResolveColorValue(props.thumbIconTint)
        }
        if (props.thumbTint.isNotEmpty()) attrs += "app:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) attrs += "app:trackTint" to deepXmlResolveColorValue(props.trackTint)
        if (props.trackDecorationTint.isNotEmpty()) {
            attrs +=
                "app:trackDecorationTint" to deepXmlResolveColorValue(props.trackDecorationTint)
        }
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialSwitch element for [props]. */
    public fun emit(
        props: MaterialSwitchDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialSwitchDeepProps,
        styleName: String = "Widget.App.MaterialSwitch",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.thumbIconTint.isNotEmpty()) items["thumbIconTint"] = deepXmlResolveColorValue(props.thumbIconTint)
        if (props.thumbTint.isNotEmpty()) items["thumbTint"] = deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) items["trackTint"] = deepXmlResolveColorValue(props.trackTint)
        if (props.trackDecorationTint.isNotEmpty()) {
            items["trackDecorationTint"] =
                deepXmlResolveColorValue(props.trackDecorationTint)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialSwitch element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialSwitchDeepProps,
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
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.thumbIcon.isNotEmpty()) attrs += "app:thumbIcon" to props.thumbIcon
        if (props.thumbIconTint.isNotEmpty()) {
            attrs +=
                "app:thumbIconTint" to deepXmlResolveColorValue(props.thumbIconTint)
        }
        if (props.thumbTint.isNotEmpty()) attrs += "app:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.trackTint.isNotEmpty()) attrs += "app:trackTint" to deepXmlResolveColorValue(props.trackTint)
        if (props.trackDecorationTint.isNotEmpty()) {
            attrs +=
                "app:trackDecorationTint" to deepXmlResolveColorValue(props.trackDecorationTint)
        }
        if (props.useMaterialThemeColors !=
            true
        ) {
            attrs += "app:useMaterialThemeColors" to props.useMaterialThemeColors.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialSwitchDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.thumbIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbIcon), "thumbIcon")
        }
        if (props.thumbIconTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbIconTint), "thumbIconTint")
        }
        if (props.thumbTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbTint), "thumbTint")
        }
        if (props.trackTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackTint), "trackTint")
        }
        if (props.trackDecorationTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackDecorationTint), "trackDecorationTint")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the ToggleButton widget. Platform toggle button with on and off labels.
 *
 * @property textOn Label while on.
 * @property textOff Label while off.
 * @property checked On state.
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
public data class ToggleButtonDeepProps(
    val textOn: String = "ON",
    val textOff: String = "OFF",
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

/** Emitter for the ToggleButton widget: Platform toggle button with on and off labels. */
public object ToggleButtonDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ToggleButton"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.ToggleButton"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "textOn",
            "textOff",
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
    public val attrNames: List<String> = listOf("android:textOn", "android:textOff", "android:checked")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ToggleButtonDeepProps = ToggleButtonDeepProps(textOn = "Enabled", textOff = "Disabled")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ToggleButtonDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ToggleButtonDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ToggleButtonDeepProps): Map<String, String> {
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
        if (props.textOn != "ON") attrs += "android:textOn" to props.textOn
        if (props.textOff != "OFF") attrs += "android:textOff" to props.textOff
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ToggleButton element for [props]. */
    public fun emit(
        props: ToggleButtonDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ToggleButtonDeepProps,
        styleName: String = "Widget.App.ToggleButton",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ToggleButton element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ToggleButtonDeepProps,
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
        if (props.textOn != "ON") attrs += "android:textOn" to props.textOn
        if (props.textOff != "OFF") attrs += "android:textOff" to props.textOff
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ToggleButtonDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the SeekBar widget. Platform seek bar for a numeric range.
 *
 * @property progress Current progress value.
 * @property max Maximum progress value.
 * @property min Minimum progress value.
 * @property thumbTint Thumb tint color.
 * @property progressTint Progress tint color.
 * @property progressBackgroundTint Track tint color.
 * @property splitTrack Whether the track splits around the thumb.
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
public data class SeekBarDeepProps(
    val progress: Int = 0,
    val max: Int = 100,
    val min: Int = 0,
    val thumbTint: String = "",
    val progressTint: String = "",
    val progressBackgroundTint: String = "",
    val splitTrack: Boolean = true,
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

/** Emitter for the SeekBar widget: Platform seek bar for a numeric range. */
public object SeekBarDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "SeekBar"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.SeekBar"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "progress",
            "max",
            "min",
            "thumbTint",
            "progressTint",
            "progressBackgroundTint",
            "splitTrack",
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
            "android:min",
            "android:thumbTint",
            "android:progressTint",
            "android:progressBackgroundTint",
            "android:splitTrack",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SeekBarDeepProps = SeekBarDeepProps(progress = 40)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SeekBarDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SeekBarDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SeekBarDeepProps): Map<String, String> {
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
        if (props.min != 0) attrs += "android:min" to props.min.toString()
        if (props.thumbTint.isNotEmpty()) attrs += "android:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.progressTint.isNotEmpty()) {
            attrs +=
                "android:progressTint" to deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            attrs +=
                "android:progressBackgroundTint" to deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        if (props.splitTrack != true) attrs += "android:splitTrack" to props.splitTrack.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the SeekBar element for [props]. */
    public fun emit(
        props: SeekBarDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SeekBarDeepProps,
        styleName: String = "Widget.App.SeekBar",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.thumbTint.isNotEmpty()) items["android:thumbTint"] = deepXmlResolveColorValue(props.thumbTint)
        if (props.progressTint.isNotEmpty()) {
            items["android:progressTint"] =
                deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            items["android:progressBackgroundTint"] =
                deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the SeekBar element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SeekBarDeepProps,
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
        if (props.min != 0) attrs += "android:min" to props.min.toString()
        if (props.thumbTint.isNotEmpty()) attrs += "android:thumbTint" to deepXmlResolveColorValue(props.thumbTint)
        if (props.progressTint.isNotEmpty()) {
            attrs +=
                "android:progressTint" to deepXmlResolveColorValue(props.progressTint)
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            attrs +=
                "android:progressBackgroundTint" to deepXmlResolveColorValue(props.progressBackgroundTint)
        }
        if (props.splitTrack != true) attrs += "android:splitTrack" to props.splitTrack.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SeekBarDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.thumbTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbTint), "thumbTint")
        }
        if (props.progressTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.progressTint), "progressTint")
        }
        if (props.progressBackgroundTint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.progressBackgroundTint), "progressBackgroundTint")
        }
        if (props.min >
            props.max
        ) {
            diagnostics +=
                DeepXmlDiagnostic("seekBar.range.inverted", "min must not exceed max", prop = "min")
        }
        if (props.progress !in
            props.min..props.max
        ) {
            diagnostics +=
                DeepXmlDiagnostic("seekBar.progress.range", "Progress must be inside the seek range", prop = "progress")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Slider widget. Material slider with ticks, label and thumb customization.
 *
 * @property value Current slider value.
 * @property valueFrom Start of the value range.
 * @property valueTo End of the value range.
 * @property stepSize Discrete step size, zero for continuous.
 * @property thumbColor Thumb color.
 * @property thumbRadius Thumb radius.
 * @property thumbElevation Thumb elevation.
 * @property trackColorActive Active track color.
 * @property trackColorInactive Inactive track color.
 * @property trackHeight Track height.
 * @property tickColorActive Active tick color.
 * @property tickColorInactive Inactive tick color.
 * @property haloColor Halo color while pressed.
 * @property haloRadius Halo radius while pressed.
 * @property labelBehavior Value label behavior.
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
public data class SliderDeepProps(
    val value: Float = 0f,
    val valueFrom: Float = 0f,
    val valueTo: Float = 1f,
    val stepSize: Float = 0f,
    val thumbColor: String = "",
    val thumbRadius: Float = 10f,
    val thumbElevation: Float = 1f,
    val trackColorActive: String = "",
    val trackColorInactive: String = "",
    val trackHeight: Float = 4f,
    val tickColorActive: String = "",
    val tickColorInactive: String = "",
    val haloColor: String = "",
    val haloRadius: Float = 24f,
    val labelBehavior: String = "floating",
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

/** Emitter for the Slider widget: Material slider with ticks, label and thumb customization. */
public object SliderDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Slider"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.slider.Slider"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Slider"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "value",
            "valueFrom",
            "valueTo",
            "stepSize",
            "thumbColor",
            "thumbRadius",
            "thumbElevation",
            "trackColorActive",
            "trackColorInactive",
            "trackHeight",
            "tickColorActive",
            "tickColorInactive",
            "haloColor",
            "haloRadius",
            "labelBehavior",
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
            "android:value",
            "app:valueFrom",
            "app:valueTo",
            "app:stepSize",
            "app:thumbColor",
            "app:thumbRadius",
            "app:thumbElevation",
            "app:trackColorActive",
            "app:trackColorInactive",
            "app:trackHeight",
            "app:tickColorActive",
            "app:tickColorInactive",
            "app:haloColor",
            "app:haloRadius",
            "app:labelBehavior",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SliderDeepProps = SliderDeepProps(value = 0.4f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SliderDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SliderDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SliderDeepProps): Map<String, String> {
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
        if (props.value != 0f) attrs += "android:value" to props.value.toString()
        if (props.valueFrom != 0f) attrs += "app:valueFrom" to props.valueFrom.toString()
        if (props.valueTo != 1f) attrs += "app:valueTo" to props.valueTo.toString()
        if (props.stepSize != 0f) attrs += "app:stepSize" to props.stepSize.toString()
        if (props.thumbColor.isNotEmpty()) attrs += "app:thumbColor" to deepXmlResolveColorValue(props.thumbColor)
        if (props.thumbRadius != 10f) attrs += "app:thumbRadius" to deepXmlDp(props.thumbRadius)
        if (props.thumbElevation != 1f) attrs += "app:thumbElevation" to deepXmlDp(props.thumbElevation)
        if (props.trackColorActive.isNotEmpty()) {
            attrs +=
                "app:trackColorActive" to deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            attrs +=
                "app:trackColorInactive" to deepXmlResolveColorValue(props.trackColorInactive)
        }
        if (props.trackHeight != 4f) attrs += "app:trackHeight" to deepXmlDp(props.trackHeight)
        if (props.tickColorActive.isNotEmpty()) {
            attrs +=
                "app:tickColorActive" to deepXmlResolveColorValue(props.tickColorActive)
        }
        if (props.tickColorInactive.isNotEmpty()) {
            attrs +=
                "app:tickColorInactive" to deepXmlResolveColorValue(props.tickColorInactive)
        }
        if (props.haloColor.isNotEmpty()) attrs += "app:haloColor" to deepXmlResolveColorValue(props.haloColor)
        if (props.haloRadius != 24f) attrs += "app:haloRadius" to deepXmlDp(props.haloRadius)
        if (props.labelBehavior != "floating") attrs += "app:labelBehavior" to props.labelBehavior
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Slider element for [props]. */
    public fun emit(
        props: SliderDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SliderDeepProps,
        styleName: String = "Widget.App.Slider",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.thumbColor.isNotEmpty()) items["thumbColor"] = deepXmlResolveColorValue(props.thumbColor)
        if (props.thumbRadius != 10f) items["thumbRadius"] = deepXmlDp(props.thumbRadius)
        if (props.thumbElevation != 1f) items["thumbElevation"] = deepXmlDp(props.thumbElevation)
        if (props.trackColorActive.isNotEmpty()) {
            items["trackColorActive"] =
                deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            items["trackColorInactive"] =
                deepXmlResolveColorValue(props.trackColorInactive)
        }
        if (props.trackHeight != 4f) items["trackHeight"] = deepXmlDp(props.trackHeight)
        if (props.tickColorActive.isNotEmpty()) {
            items["tickColorActive"] =
                deepXmlResolveColorValue(props.tickColorActive)
        }
        if (props.tickColorInactive.isNotEmpty()) {
            items["tickColorInactive"] =
                deepXmlResolveColorValue(props.tickColorInactive)
        }
        if (props.haloColor.isNotEmpty()) items["haloColor"] = deepXmlResolveColorValue(props.haloColor)
        if (props.haloRadius != 24f) items["haloRadius"] = deepXmlDp(props.haloRadius)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Slider element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SliderDeepProps,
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
        attrs += "android:value" to deepXmlPropertyBinding(variable, "value", twoWay = true)
        if (props.valueFrom != 0f) attrs += "app:valueFrom" to props.valueFrom.toString()
        if (props.valueTo != 1f) attrs += "app:valueTo" to props.valueTo.toString()
        if (props.stepSize != 0f) attrs += "app:stepSize" to props.stepSize.toString()
        if (props.thumbColor.isNotEmpty()) attrs += "app:thumbColor" to deepXmlResolveColorValue(props.thumbColor)
        if (props.thumbRadius != 10f) attrs += "app:thumbRadius" to deepXmlDp(props.thumbRadius)
        if (props.thumbElevation != 1f) attrs += "app:thumbElevation" to deepXmlDp(props.thumbElevation)
        if (props.trackColorActive.isNotEmpty()) {
            attrs +=
                "app:trackColorActive" to deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            attrs +=
                "app:trackColorInactive" to deepXmlResolveColorValue(props.trackColorInactive)
        }
        if (props.trackHeight != 4f) attrs += "app:trackHeight" to deepXmlDp(props.trackHeight)
        if (props.tickColorActive.isNotEmpty()) {
            attrs +=
                "app:tickColorActive" to deepXmlResolveColorValue(props.tickColorActive)
        }
        if (props.tickColorInactive.isNotEmpty()) {
            attrs +=
                "app:tickColorInactive" to deepXmlResolveColorValue(props.tickColorInactive)
        }
        if (props.haloColor.isNotEmpty()) attrs += "app:haloColor" to deepXmlResolveColorValue(props.haloColor)
        if (props.haloRadius != 24f) attrs += "app:haloRadius" to deepXmlDp(props.haloRadius)
        if (props.labelBehavior != "floating") attrs += "app:labelBehavior" to props.labelBehavior
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SliderDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.thumbColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbColor), "thumbColor")
        }
        if (props.trackColorActive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColorActive), "trackColorActive")
        }
        if (props.trackColorInactive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColorInactive), "trackColorInactive")
        }
        if (props.tickColorActive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tickColorActive), "tickColorActive")
        }
        if (props.tickColorInactive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.tickColorInactive), "tickColorInactive")
        }
        if (props.haloColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.haloColor), "haloColor")
        }
        if (props.labelBehavior !in
            setOf("floating", "withinBounds", "gone", "visible")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "slider.labelBehavior.enum",
                    "Slider labelBehavior must be one of the supported values",
                    prop = "labelBehavior",
                )
        }
        if (props.valueFrom >=
            props.valueTo
        ) {
            diagnostics +=
                DeepXmlDiagnostic("slider.range.inverted", "valueFrom must be below valueTo", prop = "valueFrom")
        }
        if (props.value < props.valueFrom ||
            props.value > props.valueTo
        ) {
            diagnostics +=
                DeepXmlDiagnostic("slider.value.range", "Value must be inside the slider range", prop = "value")
        }
        if (props.stepSize <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic("slider.stepSize.negative", "stepSize must not be negative", prop = "stepSize")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the RangeSlider widget. Material range slider with two thumbs.
 *
 * @property values Array resource with the initial thumb values.
 * @property valueFrom Start of the value range.
 * @property valueTo End of the value range.
 * @property stepSize Discrete step size, zero for continuous.
 * @property minSeparation Minimum separation between thumbs.
 * @property thumbColor Thumb color.
 * @property trackColorActive Active track color.
 * @property trackColorInactive Inactive track color.
 * @property labelBehavior Value label behavior.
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
public data class RangeSliderDeepProps(
    val values: String = "",
    val valueFrom: Float = 0f,
    val valueTo: Float = 1f,
    val stepSize: Float = 0f,
    val minSeparation: Float = 0f,
    val thumbColor: String = "",
    val trackColorActive: String = "",
    val trackColorInactive: String = "",
    val labelBehavior: String = "floating",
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

/** Emitter for the RangeSlider widget: Material range slider with two thumbs. */
public object RangeSliderDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RangeSlider"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.slider.RangeSlider"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Slider"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "values",
            "valueFrom",
            "valueTo",
            "stepSize",
            "minSeparation",
            "thumbColor",
            "trackColorActive",
            "trackColorInactive",
            "labelBehavior",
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
            "app:values",
            "app:valueFrom",
            "app:valueTo",
            "app:stepSize",
            "app:minSeparation",
            "app:thumbColor",
            "app:trackColorActive",
            "app:trackColorInactive",
            "app:labelBehavior",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RangeSliderDeepProps = RangeSliderDeepProps(values = "@array/price_range", valueTo = 100f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RangeSliderDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RangeSliderDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RangeSliderDeepProps): Map<String, String> {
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
        if (props.values.isNotEmpty()) attrs += "app:values" to props.values
        if (props.valueFrom != 0f) attrs += "app:valueFrom" to props.valueFrom.toString()
        if (props.valueTo != 1f) attrs += "app:valueTo" to props.valueTo.toString()
        if (props.stepSize != 0f) attrs += "app:stepSize" to props.stepSize.toString()
        if (props.minSeparation != 0f) attrs += "app:minSeparation" to props.minSeparation.toString()
        if (props.thumbColor.isNotEmpty()) attrs += "app:thumbColor" to deepXmlResolveColorValue(props.thumbColor)
        if (props.trackColorActive.isNotEmpty()) {
            attrs +=
                "app:trackColorActive" to deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            attrs +=
                "app:trackColorInactive" to deepXmlResolveColorValue(props.trackColorInactive)
        }
        if (props.labelBehavior != "floating") attrs += "app:labelBehavior" to props.labelBehavior
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RangeSlider element for [props]. */
    public fun emit(
        props: RangeSliderDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RangeSliderDeepProps,
        styleName: String = "Widget.App.RangeSlider",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.thumbColor.isNotEmpty()) items["thumbColor"] = deepXmlResolveColorValue(props.thumbColor)
        if (props.trackColorActive.isNotEmpty()) {
            items["trackColorActive"] =
                deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            items["trackColorInactive"] =
                deepXmlResolveColorValue(props.trackColorInactive)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RangeSlider element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RangeSliderDeepProps,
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
        if (props.values.isNotEmpty()) attrs += "app:values" to props.values
        if (props.valueFrom != 0f) attrs += "app:valueFrom" to props.valueFrom.toString()
        if (props.valueTo != 1f) attrs += "app:valueTo" to props.valueTo.toString()
        if (props.stepSize != 0f) attrs += "app:stepSize" to props.stepSize.toString()
        if (props.minSeparation != 0f) attrs += "app:minSeparation" to props.minSeparation.toString()
        if (props.thumbColor.isNotEmpty()) attrs += "app:thumbColor" to deepXmlResolveColorValue(props.thumbColor)
        if (props.trackColorActive.isNotEmpty()) {
            attrs +=
                "app:trackColorActive" to deepXmlResolveColorValue(props.trackColorActive)
        }
        if (props.trackColorInactive.isNotEmpty()) {
            attrs +=
                "app:trackColorInactive" to deepXmlResolveColorValue(props.trackColorInactive)
        }
        if (props.labelBehavior != "floating") attrs += "app:labelBehavior" to props.labelBehavior
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RangeSliderDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.thumbColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.thumbColor), "thumbColor")
        }
        if (props.trackColorActive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColorActive), "trackColorActive")
        }
        if (props.trackColorInactive.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.trackColorInactive), "trackColorInactive")
        }
        if (props.labelBehavior !in
            setOf("floating", "withinBounds", "gone", "visible")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "rangeSlider.labelBehavior.enum",
                    "RangeSlider labelBehavior must be one of the supported values",
                    prop = "labelBehavior",
                )
        }
        if (props.valueFrom >=
            props.valueTo
        ) {
            diagnostics +=
                DeepXmlDiagnostic("rangeSlider.range.inverted", "valueFrom must be below valueTo", prop = "valueFrom")
        }
        if (props.minSeparation <
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "rangeSlider.separation.negative",
                    "minSeparation must not be negative",
                    prop = "minSeparation",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Chip widget. Material chip for filters, input and actions.
 *
 * @property text Chip label.
 * @property checkable Whether the chip can be checked.
 * @property checked Checked state for filter chips.
 * @property chipIcon Leading icon drawable.
 * @property chipIconVisible Whether the leading icon shows.
 * @property closeIcon Close icon drawable.
 * @property closeIconVisible Whether the close icon shows.
 * @property chipBackgroundColor Chip background color.
 * @property chipStrokeColor Chip stroke color.
 * @property chipStrokeWidth Chip stroke width.
 * @property chipCornerRadius Chip corner radius.
 * @property chipMinHeight Minimum chip height.
 * @property checkedIcon Icon shown while checked.
 * @property checkedIconVisible Whether the checked icon shows.
 * @property rippleColor Ripple color.
 * @property ensureMinTouchTargetSize Whether the touch target is at least 48dp.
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
public data class ChipDeepProps(
    val text: String = "",
    val checkable: Boolean = false,
    val checked: Boolean = false,
    val chipIcon: String = "",
    val chipIconVisible: Boolean = true,
    val closeIcon: String = "",
    val closeIconVisible: Boolean = false,
    val chipBackgroundColor: String = "",
    val chipStrokeColor: String = "",
    val chipStrokeWidth: Float = 1f,
    val chipCornerRadius: Float = 8f,
    val chipMinHeight: Float = 32f,
    val checkedIcon: String = "",
    val checkedIconVisible: Boolean = true,
    val rippleColor: String = "",
    val ensureMinTouchTargetSize: Boolean = true,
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

/** Emitter for the Chip widget: Material chip for filters, input and actions. */
public object ChipDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Chip"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.chip.Chip"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.Chip.Filter"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "checkable",
            "checked",
            "chipIcon",
            "chipIconVisible",
            "closeIcon",
            "closeIconVisible",
            "chipBackgroundColor",
            "chipStrokeColor",
            "chipStrokeWidth",
            "chipCornerRadius",
            "chipMinHeight",
            "checkedIcon",
            "checkedIconVisible",
            "rippleColor",
            "ensureMinTouchTargetSize",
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
            "app:checkable",
            "android:checked",
            "app:chipIcon",
            "app:chipIconVisible",
            "app:closeIcon",
            "app:closeIconVisible",
            "app:chipBackgroundColor",
            "app:chipStrokeColor",
            "app:chipStrokeWidth",
            "app:chipCornerRadius",
            "app:chipMinHeight",
            "app:checkedIcon",
            "app:checkedIconVisible",
            "app:rippleColor",
            "app:ensureMinTouchTargetSize",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ChipDeepProps = ChipDeepProps(text = "Free", checkable = true, checked = true)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ChipDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ChipDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ChipDeepProps): Map<String, String> {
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
        if (props.checkable != false) attrs += "app:checkable" to props.checkable.toString()
        if (props.checked != false) attrs += "android:checked" to props.checked.toString()
        if (props.chipIcon.isNotEmpty()) attrs += "app:chipIcon" to props.chipIcon
        if (props.chipIconVisible != true) attrs += "app:chipIconVisible" to props.chipIconVisible.toString()
        if (props.closeIcon.isNotEmpty()) attrs += "app:closeIcon" to props.closeIcon
        if (props.closeIconVisible != false) attrs += "app:closeIconVisible" to props.closeIconVisible.toString()
        if (props.chipBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:chipBackgroundColor" to deepXmlResolveColorValue(props.chipBackgroundColor)
        }
        if (props.chipStrokeColor.isNotEmpty()) {
            attrs +=
                "app:chipStrokeColor" to deepXmlResolveColorValue(props.chipStrokeColor)
        }
        if (props.chipStrokeWidth != 1f) attrs += "app:chipStrokeWidth" to deepXmlDp(props.chipStrokeWidth)
        if (props.chipCornerRadius != 8f) attrs += "app:chipCornerRadius" to deepXmlDp(props.chipCornerRadius)
        if (props.chipMinHeight != 32f) attrs += "app:chipMinHeight" to deepXmlDp(props.chipMinHeight)
        if (props.checkedIcon.isNotEmpty()) attrs += "app:checkedIcon" to props.checkedIcon
        if (props.checkedIconVisible != true) attrs += "app:checkedIconVisible" to props.checkedIconVisible.toString()
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.ensureMinTouchTargetSize !=
            true
        ) {
            attrs += "app:ensureMinTouchTargetSize" to props.ensureMinTouchTargetSize.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Chip element for [props]. */
    public fun emit(
        props: ChipDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ChipDeepProps,
        styleName: String = "Widget.App.Chip",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.chipBackgroundColor.isNotEmpty()) {
            items["chipBackgroundColor"] =
                deepXmlResolveColorValue(props.chipBackgroundColor)
        }
        if (props.chipStrokeColor.isNotEmpty()) {
            items["chipStrokeColor"] =
                deepXmlResolveColorValue(props.chipStrokeColor)
        }
        if (props.chipStrokeWidth != 1f) items["chipStrokeWidth"] = deepXmlDp(props.chipStrokeWidth)
        if (props.chipCornerRadius != 8f) items["chipCornerRadius"] = deepXmlDp(props.chipCornerRadius)
        if (props.chipMinHeight != 32f) items["chipMinHeight"] = deepXmlDp(props.chipMinHeight)
        if (props.rippleColor.isNotEmpty()) items["rippleColor"] = deepXmlResolveColorValue(props.rippleColor)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Chip element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ChipDeepProps,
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
        if (props.checkable != false) attrs += "app:checkable" to props.checkable.toString()
        attrs += "android:checked" to deepXmlPropertyBinding(variable, "checked", twoWay = true)
        if (props.chipIcon.isNotEmpty()) attrs += "app:chipIcon" to props.chipIcon
        if (props.chipIconVisible != true) attrs += "app:chipIconVisible" to props.chipIconVisible.toString()
        if (props.closeIcon.isNotEmpty()) attrs += "app:closeIcon" to props.closeIcon
        if (props.closeIconVisible != false) attrs += "app:closeIconVisible" to props.closeIconVisible.toString()
        if (props.chipBackgroundColor.isNotEmpty()) {
            attrs +=
                "app:chipBackgroundColor" to deepXmlResolveColorValue(props.chipBackgroundColor)
        }
        if (props.chipStrokeColor.isNotEmpty()) {
            attrs +=
                "app:chipStrokeColor" to deepXmlResolveColorValue(props.chipStrokeColor)
        }
        if (props.chipStrokeWidth != 1f) attrs += "app:chipStrokeWidth" to deepXmlDp(props.chipStrokeWidth)
        if (props.chipCornerRadius != 8f) attrs += "app:chipCornerRadius" to deepXmlDp(props.chipCornerRadius)
        if (props.chipMinHeight != 32f) attrs += "app:chipMinHeight" to deepXmlDp(props.chipMinHeight)
        if (props.checkedIcon.isNotEmpty()) attrs += "app:checkedIcon" to props.checkedIcon
        if (props.checkedIconVisible != true) attrs += "app:checkedIconVisible" to props.checkedIconVisible.toString()
        if (props.rippleColor.isNotEmpty()) attrs += "app:rippleColor" to deepXmlResolveColorValue(props.rippleColor)
        if (props.ensureMinTouchTargetSize !=
            true
        ) {
            attrs += "app:ensureMinTouchTargetSize" to props.ensureMinTouchTargetSize.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ChipDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.chipIcon.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.chipIcon), "chipIcon")
        if (props.closeIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.closeIcon), "closeIcon")
        }
        if (props.chipBackgroundColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.chipBackgroundColor), "chipBackgroundColor")
        }
        if (props.chipStrokeColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.chipStrokeColor), "chipStrokeColor")
        }
        if (props.checkedIcon.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.checkedIcon), "checkedIcon")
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
 * Properties for the ChipGroup widget. Group laying out chips with optional single selection.
 *
 * @property singleSelection Whether only one chip can be checked.
 * @property selectionRequired Whether at least one chip must stay checked.
 * @property checkedChipId Id of the initially checked chip.
 * @property chipSpacingHorizontal Horizontal space between chips.
 * @property chipSpacingVertical Vertical space between chip rows.
 * @property singleLine Whether chips stay on one line.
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
public data class ChipGroupDeepProps(
    val singleSelection: Boolean = false,
    val selectionRequired: Boolean = false,
    val checkedChipId: String = "",
    val chipSpacingHorizontal: Float = 8f,
    val chipSpacingVertical: Float = 8f,
    val singleLine: Boolean = false,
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

/** Emitter for the ChipGroup widget: Group laying out chips with optional single selection. */
public object ChipGroupDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "ChipGroup"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.chip.ChipGroup"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Selection"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "singleSelection",
            "selectionRequired",
            "checkedChipId",
            "chipSpacingHorizontal",
            "chipSpacingVertical",
            "singleLine",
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
            "app:singleSelection",
            "app:selectionRequired",
            "app:checkedChip",
            "app:chipSpacingHorizontal",
            "app:chipSpacingVertical",
            "app:singleLine",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): ChipGroupDeepProps =
        ChipGroupDeepProps(
            singleSelection = true,
            checkedChipId = "@id/chipFree",
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: ChipGroupDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: ChipGroupDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: ChipGroupDeepProps): Map<String, String> {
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
        if (props.singleSelection != false) attrs += "app:singleSelection" to props.singleSelection.toString()
        if (props.selectionRequired != false) attrs += "app:selectionRequired" to props.selectionRequired.toString()
        if (props.checkedChipId.isNotEmpty()) attrs += "app:checkedChip" to deepXmlIdReference(props.checkedChipId)
        if (props.chipSpacingHorizontal !=
            8f
        ) {
            attrs += "app:chipSpacingHorizontal" to deepXmlDp(props.chipSpacingHorizontal)
        }
        if (props.chipSpacingVertical != 8f) attrs += "app:chipSpacingVertical" to deepXmlDp(props.chipSpacingVertical)
        if (props.singleLine != false) attrs += "app:singleLine" to props.singleLine.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the ChipGroup element for [props]. */
    public fun emit(
        props: ChipGroupDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: ChipGroupDeepProps,
        styleName: String = "Widget.App.ChipGroup",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the ChipGroup element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: ChipGroupDeepProps,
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
        if (props.singleSelection != false) attrs += "app:singleSelection" to props.singleSelection.toString()
        if (props.selectionRequired != false) attrs += "app:selectionRequired" to props.selectionRequired.toString()
        if (props.checkedChipId.isNotEmpty()) attrs += "app:checkedChip" to deepXmlIdReference(props.checkedChipId)
        if (props.chipSpacingHorizontal !=
            8f
        ) {
            attrs += "app:chipSpacingHorizontal" to deepXmlDp(props.chipSpacingHorizontal)
        }
        if (props.chipSpacingVertical != 8f) attrs += "app:chipSpacingVertical" to deepXmlDp(props.chipSpacingVertical)
        if (props.singleLine != false) attrs += "app:singleLine" to props.singleLine.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: ChipGroupDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
