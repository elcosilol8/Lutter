
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the EditText widget. Platform editable text field.
 *
 * @property text Current text value.
 * @property hint Hint shown while empty.
 * @property inputType Input type flags.
 * @property imeOptions IME action button.
 * @property maxLength Maximum characters, zero for unlimited.
 * @property singleLine Whether the field is single line.
 * @property minLines Minimum visible lines.
 * @property maxLines Maximum visible lines, zero for unlimited.
 * @property selectAllOnFocus Whether focus selects all text.
 * @property textColorHint Hint text color.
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
public data class EditTextDeepProps(
    val text: String = "",
    val hint: String = "",
    val inputType: String = "text",
    val imeOptions: String = "actionDone",
    val maxLength: Int = 0,
    val singleLine: Boolean = false,
    val minLines: Int = 1,
    val maxLines: Int = 0,
    val selectAllOnFocus: Boolean = false,
    val textColorHint: String = "",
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
 * Deepening Android XML emitters for inputs widgets.
 *
 * Emitter for the EditText widget: Platform editable text field.
 */
public object EditTextDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "EditText"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.EditText"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "hint",
            "inputType",
            "imeOptions",
            "maxLength",
            "singleLine",
            "minLines",
            "maxLines",
            "selectAllOnFocus",
            "textColorHint",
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
            "android:hint",
            "android:inputType",
            "android:imeOptions",
            "android:maxLength",
            "android:singleLine",
            "android:minLines",
            "android:maxLines",
            "android:selectAllOnFocus",
            "android:textColorHint",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): EditTextDeepProps = EditTextDeepProps(hint = "Email", inputType = "textEmailAddress")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: EditTextDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: EditTextDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: EditTextDeepProps): Map<String, String> {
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
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        if (props.imeOptions != "actionDone") attrs += "android:imeOptions" to props.imeOptions
        if (props.maxLength != 0) attrs += "android:maxLength" to props.maxLength.toString()
        if (props.singleLine != false) attrs += "android:singleLine" to props.singleLine.toString()
        if (props.minLines != 1) attrs += "android:minLines" to props.minLines.toString()
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.selectAllOnFocus != false) attrs += "android:selectAllOnFocus" to props.selectAllOnFocus.toString()
        if (props.textColorHint.isNotEmpty()) {
            attrs +=
                "android:textColorHint" to deepXmlResolveColorValue(props.textColorHint)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the EditText element for [props]. */
    public fun emit(
        props: EditTextDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: EditTextDeepProps,
        styleName: String = "Widget.App.EditText",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.textColorHint.isNotEmpty()) {
            items["android:textColorHint"] =
                deepXmlResolveColorValue(props.textColorHint)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the EditText element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: EditTextDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = true)
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        if (props.imeOptions != "actionDone") attrs += "android:imeOptions" to props.imeOptions
        if (props.maxLength != 0) attrs += "android:maxLength" to props.maxLength.toString()
        if (props.singleLine != false) attrs += "android:singleLine" to props.singleLine.toString()
        if (props.minLines != 1) attrs += "android:minLines" to props.minLines.toString()
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.selectAllOnFocus != false) attrs += "android:selectAllOnFocus" to props.selectAllOnFocus.toString()
        if (props.textColorHint.isNotEmpty()) {
            attrs +=
                "android:textColorHint" to deepXmlResolveColorValue(props.textColorHint)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: EditTextDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.inputType !in
            setOf(
                "text",
                "textPassword",
                "textEmailAddress",
                "number",
                "numberDecimal",
                "phone",
                "textUri",
                "textMultiLine",
                "textCapSentences",
                "date",
                "time",
            )
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "editText.inputType.enum",
                    "EditText inputType must be one of the supported values",
                    prop = "inputType",
                )
        }
        if (props.imeOptions !in
            setOf("actionDone", "actionNext", "actionSearch", "actionSend", "actionGo", "actionNone")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "editText.imeOptions.enum",
                    "EditText imeOptions must be one of the supported values",
                    prop = "imeOptions",
                )
        }
        if (props.textColorHint.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.textColorHint), "textColorHint")
        }
        if (props.maxLength <
            0
        ) {
            diagnostics +=
                DeepXmlDiagnostic("editText.maxLength.negative", "maxLength must not be negative", prop = "maxLength")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TextInputLayout widget. Material text field container with label, helper and error.
 *
 * @property hint Floating label text.
 * @property helperText Helper text below the field.
 * @property helperTextEnabled Whether helper text is enabled.
 * @property error Error text below the field.
 * @property errorEnabled Whether error display is enabled.
 * @property counterEnabled Whether the character counter shows.
 * @property counterMaxLength Counter maximum length.
 * @property boxBackgroundMode Box background mode.
 * @property boxCornerRadiusTopStart Top start corner radius.
 * @property boxCornerRadiusTopEnd Top end corner radius.
 * @property boxCornerRadiusBottomStart Bottom start corner radius.
 * @property boxCornerRadiusBottomEnd Bottom end corner radius.
 * @property boxStrokeWidth Box stroke width.
 * @property boxStrokeColor Box stroke color.
 * @property startIconDrawable Leading icon drawable.
 * @property endIconMode Trailing icon behavior.
 * @property prefixText Prefix text inside the field.
 * @property suffixText Suffix text inside the field.
 * @property hintEnabled Whether the floating label is enabled.
 * @property expandedHintEnabled Whether the hint expands while empty.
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
public data class TextInputLayoutDeepProps(
    val hint: String = "",
    val helperText: String = "",
    val helperTextEnabled: Boolean = false,
    val error: String = "",
    val errorEnabled: Boolean = false,
    val counterEnabled: Boolean = false,
    val counterMaxLength: Int = 0,
    val boxBackgroundMode: String = "filled",
    val boxCornerRadiusTopStart: Float = 4f,
    val boxCornerRadiusTopEnd: Float = 4f,
    val boxCornerRadiusBottomStart: Float = 0f,
    val boxCornerRadiusBottomEnd: Float = 0f,
    val boxStrokeWidth: Float = 1f,
    val boxStrokeColor: String = "",
    val startIconDrawable: String = "",
    val endIconMode: String = "none",
    val prefixText: String = "",
    val suffixText: String = "",
    val hintEnabled: Boolean = true,
    val expandedHintEnabled: Boolean = true,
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

/** Emitter for the TextInputLayout widget: Material text field container with label, helper and error. */
public object TextInputLayoutDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TextInputLayout"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.textfield.TextInputLayout"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "Widget.Material3.TextInputLayout.FilledBox"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "hint",
            "helperText",
            "helperTextEnabled",
            "error",
            "errorEnabled",
            "counterEnabled",
            "counterMaxLength",
            "boxBackgroundMode",
            "boxCornerRadiusTopStart",
            "boxCornerRadiusTopEnd",
            "boxCornerRadiusBottomStart",
            "boxCornerRadiusBottomEnd",
            "boxStrokeWidth",
            "boxStrokeColor",
            "startIconDrawable",
            "endIconMode",
            "prefixText",
            "suffixText",
            "hintEnabled",
            "expandedHintEnabled",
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
            "android:hint",
            "app:helperText",
            "app:helperTextEnabled",
            "app:error",
            "app:errorEnabled",
            "app:counterEnabled",
            "app:counterMaxLength",
            "app:boxBackgroundMode",
            "app:boxCornerRadiusTopStart",
            "app:boxCornerRadiusTopEnd",
            "app:boxCornerRadiusBottomStart",
            "app:boxCornerRadiusBottomEnd",
            "app:boxStrokeWidth",
            "app:boxStrokeColor",
            "app:startIconDrawable",
            "app:endIconMode",
            "app:prefixText",
            "app:suffixText",
            "app:hintEnabled",
            "app:expandedHintEnabled",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextInputLayoutDeepProps =
        TextInputLayoutDeepProps(
            hint = "Email",
            helperText = "We never share it",
            helperTextEnabled = true,
            childrenXml =
                "<TextView android:layout_width=\"wrap_content\" " +
                    "android:layout_height=\"wrap_content\" android:text=\"Child\" />",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TextInputLayoutDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TextInputLayoutDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TextInputLayoutDeepProps): Map<String, String> {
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
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.helperText.isNotEmpty()) attrs += "app:helperText" to props.helperText
        if (props.helperTextEnabled != false) attrs += "app:helperTextEnabled" to props.helperTextEnabled.toString()
        if (props.error.isNotEmpty()) attrs += "app:error" to props.error
        if (props.errorEnabled != false) attrs += "app:errorEnabled" to props.errorEnabled.toString()
        if (props.counterEnabled != false) attrs += "app:counterEnabled" to props.counterEnabled.toString()
        if (props.counterMaxLength != 0) attrs += "app:counterMaxLength" to props.counterMaxLength.toString()
        if (props.boxBackgroundMode != "filled") attrs += "app:boxBackgroundMode" to props.boxBackgroundMode
        if (props.boxCornerRadiusTopStart !=
            4f
        ) {
            attrs += "app:boxCornerRadiusTopStart" to deepXmlDp(props.boxCornerRadiusTopStart)
        }
        if (props.boxCornerRadiusTopEnd !=
            4f
        ) {
            attrs += "app:boxCornerRadiusTopEnd" to deepXmlDp(props.boxCornerRadiusTopEnd)
        }
        if (props.boxCornerRadiusBottomStart !=
            0f
        ) {
            attrs += "app:boxCornerRadiusBottomStart" to deepXmlDp(props.boxCornerRadiusBottomStart)
        }
        if (props.boxCornerRadiusBottomEnd !=
            0f
        ) {
            attrs += "app:boxCornerRadiusBottomEnd" to deepXmlDp(props.boxCornerRadiusBottomEnd)
        }
        if (props.boxStrokeWidth != 1f) attrs += "app:boxStrokeWidth" to deepXmlDp(props.boxStrokeWidth)
        if (props.boxStrokeColor.isNotEmpty()) {
            attrs +=
                "app:boxStrokeColor" to deepXmlResolveColorValue(props.boxStrokeColor)
        }
        if (props.startIconDrawable.isNotEmpty()) attrs += "app:startIconDrawable" to props.startIconDrawable
        if (props.endIconMode != "none") attrs += "app:endIconMode" to props.endIconMode
        if (props.prefixText.isNotEmpty()) attrs += "app:prefixText" to props.prefixText
        if (props.suffixText.isNotEmpty()) attrs += "app:suffixText" to props.suffixText
        if (props.hintEnabled != true) attrs += "app:hintEnabled" to props.hintEnabled.toString()
        if (props.expandedHintEnabled !=
            true
        ) {
            attrs += "app:expandedHintEnabled" to props.expandedHintEnabled.toString()
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TextInputLayout element for [props]. */
    public fun emit(
        props: TextInputLayoutDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TextInputLayoutDeepProps,
        styleName: String = "Widget.App.TextInputLayout",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.boxBackgroundMode != "filled") items["boxBackgroundMode"] = props.boxBackgroundMode
        if (props.boxCornerRadiusTopStart !=
            4f
        ) {
            items["boxCornerRadiusTopStart"] = deepXmlDp(props.boxCornerRadiusTopStart)
        }
        if (props.boxCornerRadiusTopEnd != 4f) items["boxCornerRadiusTopEnd"] = deepXmlDp(props.boxCornerRadiusTopEnd)
        if (props.boxCornerRadiusBottomStart !=
            0f
        ) {
            items["boxCornerRadiusBottomStart"] = deepXmlDp(props.boxCornerRadiusBottomStart)
        }
        if (props.boxCornerRadiusBottomEnd !=
            0f
        ) {
            items["boxCornerRadiusBottomEnd"] = deepXmlDp(props.boxCornerRadiusBottomEnd)
        }
        if (props.boxStrokeWidth != 1f) items["boxStrokeWidth"] = deepXmlDp(props.boxStrokeWidth)
        if (props.boxStrokeColor.isNotEmpty()) items["boxStrokeColor"] = deepXmlResolveColorValue(props.boxStrokeColor)
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TextInputLayout element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TextInputLayoutDeepProps,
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
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.helperText.isNotEmpty()) attrs += "app:helperText" to props.helperText
        if (props.helperTextEnabled != false) attrs += "app:helperTextEnabled" to props.helperTextEnabled.toString()
        attrs += "app:error" to deepXmlPropertyBinding(variable, "error", twoWay = false)
        if (props.errorEnabled != false) attrs += "app:errorEnabled" to props.errorEnabled.toString()
        if (props.counterEnabled != false) attrs += "app:counterEnabled" to props.counterEnabled.toString()
        if (props.counterMaxLength != 0) attrs += "app:counterMaxLength" to props.counterMaxLength.toString()
        if (props.boxBackgroundMode != "filled") attrs += "app:boxBackgroundMode" to props.boxBackgroundMode
        if (props.boxCornerRadiusTopStart !=
            4f
        ) {
            attrs += "app:boxCornerRadiusTopStart" to deepXmlDp(props.boxCornerRadiusTopStart)
        }
        if (props.boxCornerRadiusTopEnd !=
            4f
        ) {
            attrs += "app:boxCornerRadiusTopEnd" to deepXmlDp(props.boxCornerRadiusTopEnd)
        }
        if (props.boxCornerRadiusBottomStart !=
            0f
        ) {
            attrs += "app:boxCornerRadiusBottomStart" to deepXmlDp(props.boxCornerRadiusBottomStart)
        }
        if (props.boxCornerRadiusBottomEnd !=
            0f
        ) {
            attrs += "app:boxCornerRadiusBottomEnd" to deepXmlDp(props.boxCornerRadiusBottomEnd)
        }
        if (props.boxStrokeWidth != 1f) attrs += "app:boxStrokeWidth" to deepXmlDp(props.boxStrokeWidth)
        if (props.boxStrokeColor.isNotEmpty()) {
            attrs +=
                "app:boxStrokeColor" to deepXmlResolveColorValue(props.boxStrokeColor)
        }
        if (props.startIconDrawable.isNotEmpty()) attrs += "app:startIconDrawable" to props.startIconDrawable
        if (props.endIconMode != "none") attrs += "app:endIconMode" to props.endIconMode
        if (props.prefixText.isNotEmpty()) attrs += "app:prefixText" to props.prefixText
        if (props.suffixText.isNotEmpty()) attrs += "app:suffixText" to props.suffixText
        if (props.hintEnabled != true) attrs += "app:hintEnabled" to props.hintEnabled.toString()
        if (props.expandedHintEnabled !=
            true
        ) {
            attrs += "app:expandedHintEnabled" to props.expandedHintEnabled.toString()
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextInputLayoutDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.boxBackgroundMode !in
            setOf("filled", "outline", "none")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputLayout.boxBackgroundMode.enum",
                    "TextInputLayout boxBackgroundMode must be one of the supported values",
                    prop = "boxBackgroundMode",
                )
        }
        if (props.boxStrokeColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.boxStrokeColor), "boxStrokeColor")
        }
        if (props.startIconDrawable.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.startIconDrawable), "startIconDrawable")
        }
        if (props.endIconMode !in
            setOf("none", "password_toggle", "clear_text", "dropdown_menu", "custom")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputLayout.endIconMode.enum",
                    "TextInputLayout endIconMode must be one of the supported values",
                    prop = "endIconMode",
                )
        }
        if (props.counterEnabled &&
            props.counterMaxLength <= 0
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputLayout.counter.maxLength",
                    "Counter needs a positive maximum length",
                    prop = "counterEnabled",
                )
        }
        if (props.error.isNotEmpty() &&
            !props.errorEnabled
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputLayout.error.disabled",
                    "Error text will not show while error display is disabled",
                    prop = "error",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TextInputEditText widget. Edit text designed to live inside a TextInputLayout.
 *
 * @property text Current text value.
 * @property inputType Input type flags.
 * @property imeOptions IME action button.
 * @property maxLength Maximum characters, zero for unlimited.
 * @property singleLine Whether the field is single line.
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
public data class TextInputEditTextDeepProps(
    val text: String = "",
    val inputType: String = "text",
    val imeOptions: String = "actionDone",
    val maxLength: Int = 0,
    val singleLine: Boolean = true,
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

/** Emitter for the TextInputEditText widget: Edit text designed to live inside a TextInputLayout. */
public object TextInputEditTextDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TextInputEditText"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.textfield.TextInputEditText"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "inputType",
            "imeOptions",
            "maxLength",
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
        listOf("android:text", "android:inputType", "android:imeOptions", "android:maxLength", "android:singleLine")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextInputEditTextDeepProps = TextInputEditTextDeepProps(inputType = "textEmailAddress")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TextInputEditTextDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TextInputEditTextDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TextInputEditTextDeepProps): Map<String, String> {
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
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        if (props.imeOptions != "actionDone") attrs += "android:imeOptions" to props.imeOptions
        if (props.maxLength != 0) attrs += "android:maxLength" to props.maxLength.toString()
        if (props.singleLine != true) attrs += "android:singleLine" to props.singleLine.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TextInputEditText element for [props]. */
    public fun emit(
        props: TextInputEditTextDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TextInputEditTextDeepProps,
        styleName: String = "Widget.App.TextInputEditText",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TextInputEditText element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TextInputEditTextDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = true)
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        if (props.imeOptions != "actionDone") attrs += "android:imeOptions" to props.imeOptions
        if (props.maxLength != 0) attrs += "android:maxLength" to props.maxLength.toString()
        if (props.singleLine != true) attrs += "android:singleLine" to props.singleLine.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextInputEditTextDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.inputType !in
            setOf("text", "textPassword", "textEmailAddress", "number", "phone", "textMultiLine")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputEditText.inputType.enum",
                    "TextInputEditText inputType must be one of the supported values",
                    prop = "inputType",
                )
        }
        if (props.imeOptions !in
            setOf("actionDone", "actionNext", "actionSearch", "actionSend", "actionGo")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textInputEditText.imeOptions.enum",
                    "TextInputEditText imeOptions must be one of the supported values",
                    prop = "imeOptions",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the AutoCompleteTextView widget. Editable text field with completion suggestions.
 *
 * @property text Current text value.
 * @property hint Hint shown while empty.
 * @property completionThreshold Characters before suggestions appear.
 * @property dropDownHeight Suggestion dropdown height.
 * @property dropDownWidth Suggestion dropdown width.
 * @property inputType Input type flags.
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
public data class AutoCompleteTextViewDeepProps(
    val text: String = "",
    val hint: String = "",
    val completionThreshold: Int = 2,
    val dropDownHeight: Float = 0f,
    val dropDownWidth: Float = 0f,
    val inputType: String = "text",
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

/** Emitter for the AutoCompleteTextView widget: Editable text field with completion suggestions. */
public object AutoCompleteTextViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "AutoCompleteTextView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.AutoCompleteTextView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "hint",
            "completionThreshold",
            "dropDownHeight",
            "dropDownWidth",
            "inputType",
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
            "android:hint",
            "android:completionThreshold",
            "android:dropDownHeight",
            "android:dropDownWidth",
            "android:inputType",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): AutoCompleteTextViewDeepProps =
        AutoCompleteTextViewDeepProps(hint = "Country", completionThreshold = 1)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: AutoCompleteTextViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: AutoCompleteTextViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: AutoCompleteTextViewDeepProps): Map<String, String> {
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
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.completionThreshold !=
            2
        ) {
            attrs += "android:completionThreshold" to props.completionThreshold.toString()
        }
        if (props.dropDownHeight != 0f) attrs += "android:dropDownHeight" to deepXmlDp(props.dropDownHeight)
        if (props.dropDownWidth != 0f) attrs += "android:dropDownWidth" to deepXmlDp(props.dropDownWidth)
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the AutoCompleteTextView element for [props]. */
    public fun emit(
        props: AutoCompleteTextViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: AutoCompleteTextViewDeepProps,
        styleName: String = "Widget.App.AutoCompleteTextView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the AutoCompleteTextView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: AutoCompleteTextViewDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = true)
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.completionThreshold !=
            2
        ) {
            attrs += "android:completionThreshold" to props.completionThreshold.toString()
        }
        if (props.dropDownHeight != 0f) attrs += "android:dropDownHeight" to deepXmlDp(props.dropDownHeight)
        if (props.dropDownWidth != 0f) attrs += "android:dropDownWidth" to deepXmlDp(props.dropDownWidth)
        if (props.inputType != "text") attrs += "android:inputType" to props.inputType
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: AutoCompleteTextViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.inputType !in
            setOf("text", "textEmailAddress", "textCapWords")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "autoCompleteTextView.inputType.enum",
                    "AutoCompleteTextView inputType must be one of the supported values",
                    prop = "inputType",
                )
        }
        if (props.completionThreshold <
            1
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "autoComplete.threshold.positive",
                    "Completion threshold must be positive",
                    prop = "completionThreshold",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialAutoCompleteTextView widget. Material exposed dropdown text field.
 *
 * @property text Current selected text.
 * @property hint Hint shown while empty.
 * @property inputType None makes the dropdown non editable.
 * @property dropDownHeight Suggestion dropdown height.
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
public data class MaterialAutoCompleteTextViewDeepProps(
    val text: String = "",
    val hint: String = "",
    val inputType: String = "none",
    val dropDownHeight: Float = 0f,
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

/** Emitter for the MaterialAutoCompleteTextView widget: Material exposed dropdown text field. */
public object MaterialAutoCompleteTextViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialAutoCompleteTextView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.textfield.MaterialAutoCompleteTextView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "hint",
            "inputType",
            "dropDownHeight",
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
        listOf("android:text", "android:hint", "android:inputType", "android:dropDownHeight")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialAutoCompleteTextViewDeepProps =
        MaterialAutoCompleteTextViewDeepProps(text = "Kotlin")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialAutoCompleteTextViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialAutoCompleteTextViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialAutoCompleteTextViewDeepProps): Map<String, String> {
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
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.inputType != "none") attrs += "android:inputType" to props.inputType
        if (props.dropDownHeight != 0f) attrs += "android:dropDownHeight" to deepXmlDp(props.dropDownHeight)
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialAutoCompleteTextView element for [props]. */
    public fun emit(
        props: MaterialAutoCompleteTextViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialAutoCompleteTextViewDeepProps,
        styleName: String = "Widget.App.MaterialAutoCompleteTextView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialAutoCompleteTextView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialAutoCompleteTextViewDeepProps,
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
        attrs += "android:text" to deepXmlPropertyBinding(variable, "text", twoWay = true)
        if (props.hint.isNotEmpty()) attrs += "android:hint" to props.hint
        if (props.inputType != "none") attrs += "android:inputType" to props.inputType
        if (props.dropDownHeight != 0f) attrs += "android:dropDownHeight" to deepXmlDp(props.dropDownHeight)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialAutoCompleteTextViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.inputType !in
            setOf("none", "text")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialAutoCompleteTextView.inputType.enum",
                    "MaterialAutoCompleteTextView inputType must be one of the supported values",
                    prop = "inputType",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the SearchView widget. AppCompat search field with submit and close affordances.
 *
 * @property queryHint Hint shown while the query is empty.
 * @property iconifiedByDefault Whether the field starts collapsed to an icon.
 * @property submitButtonEnabled Whether a submit button shows.
 * @property maxWidth Maximum expanded width.
 * @property queryBackground Query area background drawable.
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
public data class SearchViewDeepProps(
    val queryHint: String = "",
    val iconifiedByDefault: Boolean = true,
    val submitButtonEnabled: Boolean = false,
    val maxWidth: Float = 0f,
    val queryBackground: String = "",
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

/** Emitter for the SearchView widget: AppCompat search field with submit and close affordances. */
public object SearchViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "SearchView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "androidx.appcompat.widget.SearchView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "queryHint",
            "iconifiedByDefault",
            "submitButtonEnabled",
            "maxWidth",
            "queryBackground",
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
            "app:queryHint",
            "app:iconifiedByDefault",
            "app:submitButtonEnabled",
            "app:maxWidth",
            "app:queryBackground",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SearchViewDeepProps =
        SearchViewDeepProps(queryHint = "Search apps", iconifiedByDefault = false)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SearchViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SearchViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SearchViewDeepProps): Map<String, String> {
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
        if (props.queryHint.isNotEmpty()) attrs += "app:queryHint" to props.queryHint
        if (props.iconifiedByDefault != true) attrs += "app:iconifiedByDefault" to props.iconifiedByDefault.toString()
        if (props.submitButtonEnabled !=
            false
        ) {
            attrs += "app:submitButtonEnabled" to props.submitButtonEnabled.toString()
        }
        if (props.maxWidth != 0f) attrs += "app:maxWidth" to deepXmlDp(props.maxWidth)
        if (props.queryBackground.isNotEmpty()) attrs += "app:queryBackground" to props.queryBackground
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the SearchView element for [props]. */
    public fun emit(
        props: SearchViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SearchViewDeepProps,
        styleName: String = "Widget.App.SearchView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the SearchView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SearchViewDeepProps,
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
        if (props.queryHint.isNotEmpty()) attrs += "app:queryHint" to props.queryHint
        if (props.iconifiedByDefault != true) attrs += "app:iconifiedByDefault" to props.iconifiedByDefault.toString()
        if (props.submitButtonEnabled !=
            false
        ) {
            attrs += "app:submitButtonEnabled" to props.submitButtonEnabled.toString()
        }
        if (props.maxWidth != 0f) attrs += "app:maxWidth" to deepXmlDp(props.maxWidth)
        if (props.queryBackground.isNotEmpty()) attrs += "app:queryBackground" to props.queryBackground
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SearchViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.queryBackground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.queryBackground), "queryBackground")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the Spinner widget. Platform dropdown spinner.
 *
 * @property entries String array resource with the options.
 * @property prompt Dialog prompt title.
 * @property spinnerMode Presentation mode.
 * @property dropDownWidth Dropdown width.
 * @property popupBackground Popup background drawable.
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
public data class SpinnerDeepProps(
    val entries: String = "",
    val prompt: String = "",
    val spinnerMode: String = "dropdown",
    val dropDownWidth: Float = 0f,
    val popupBackground: String = "",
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

/** Emitter for the Spinner widget: Platform dropdown spinner. */
public object SpinnerDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "Spinner"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.Spinner"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "entries",
            "prompt",
            "spinnerMode",
            "dropDownWidth",
            "popupBackground",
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
            "android:entries",
            "android:prompt",
            "android:spinnerMode",
            "android:dropDownWidth",
            "android:popupBackground",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): SpinnerDeepProps =
        SpinnerDeepProps(entries = "@array/languages", prompt = "Choose language")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: SpinnerDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: SpinnerDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: SpinnerDeepProps): Map<String, String> {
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
        if (props.entries.isNotEmpty()) attrs += "android:entries" to props.entries
        if (props.prompt.isNotEmpty()) attrs += "android:prompt" to props.prompt
        if (props.spinnerMode != "dropdown") attrs += "android:spinnerMode" to props.spinnerMode
        if (props.dropDownWidth != 0f) attrs += "android:dropDownWidth" to deepXmlDp(props.dropDownWidth)
        if (props.popupBackground.isNotEmpty()) attrs += "android:popupBackground" to props.popupBackground
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the Spinner element for [props]. */
    public fun emit(
        props: SpinnerDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: SpinnerDeepProps,
        styleName: String = "Widget.App.Spinner",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the Spinner element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: SpinnerDeepProps,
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
        if (props.entries.isNotEmpty()) attrs += "android:entries" to props.entries
        if (props.prompt.isNotEmpty()) attrs += "android:prompt" to props.prompt
        if (props.spinnerMode != "dropdown") attrs += "android:spinnerMode" to props.spinnerMode
        if (props.dropDownWidth != 0f) attrs += "android:dropDownWidth" to deepXmlDp(props.dropDownWidth)
        if (props.popupBackground.isNotEmpty()) attrs += "android:popupBackground" to props.popupBackground
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: SpinnerDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.entries.isNotEmpty()) diagnostics += deepXmlValidateResourceRefs(listOf(props.entries), "entries")
        if (props.spinnerMode !in
            setOf("dropdown", "dialog")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "spinner.spinnerMode.enum",
                    "Spinner spinnerMode must be one of the supported values",
                    prop = "spinnerMode",
                )
        }
        if (props.popupBackground.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.popupBackground), "popupBackground")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the NumberPicker widget. Platform number picker wheel.
 *
 * @property minValue Minimum selectable value.
 * @property maxValue Maximum selectable value.
 * @property value Initially selected value.
 * @property wrapSelectorWheel Whether the wheel wraps around.
 * @property descendantFocusability Focus handling for the inner edit text.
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
public data class NumberPickerDeepProps(
    val minValue: Int = 0,
    val maxValue: Int = 100,
    val value: Int = 0,
    val wrapSelectorWheel: Boolean = true,
    val descendantFocusability: String = "blocksDescendants",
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

/** Emitter for the NumberPicker widget: Platform number picker wheel. */
public object NumberPickerDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "NumberPicker"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.NumberPicker"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "minValue",
            "maxValue",
            "value",
            "wrapSelectorWheel",
            "descendantFocusability",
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
            "android:minValue",
            "android:maxValue",
            "android:value",
            "android:wrapSelectorWheel",
            "android:descendantFocusability",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): NumberPickerDeepProps = NumberPickerDeepProps(minValue = 1, maxValue = 12, value = 6)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: NumberPickerDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: NumberPickerDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: NumberPickerDeepProps): Map<String, String> {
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
        if (props.minValue != 0) attrs += "android:minValue" to props.minValue.toString()
        if (props.maxValue != 100) attrs += "android:maxValue" to props.maxValue.toString()
        if (props.value != 0) attrs += "android:value" to props.value.toString()
        if (props.wrapSelectorWheel != true) attrs += "android:wrapSelectorWheel" to props.wrapSelectorWheel.toString()
        if (props.descendantFocusability !=
            "blocksDescendants"
        ) {
            attrs += "android:descendantFocusability" to props.descendantFocusability
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the NumberPicker element for [props]. */
    public fun emit(
        props: NumberPickerDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: NumberPickerDeepProps,
        styleName: String = "Widget.App.NumberPicker",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the NumberPicker element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: NumberPickerDeepProps,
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
        attrs += "android:minValue" to deepXmlPropertyBinding(variable, "minValue", twoWay = false)
        attrs += "android:maxValue" to deepXmlPropertyBinding(variable, "maxValue", twoWay = false)
        attrs += "android:value" to deepXmlPropertyBinding(variable, "value", twoWay = true)
        if (props.wrapSelectorWheel != true) attrs += "android:wrapSelectorWheel" to props.wrapSelectorWheel.toString()
        if (props.descendantFocusability !=
            "blocksDescendants"
        ) {
            attrs += "android:descendantFocusability" to props.descendantFocusability
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: NumberPickerDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.descendantFocusability !in
            setOf("blocksDescendants", "beforeDescendants", "afterDescendants")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "numberPicker.descendantFocusability.enum",
                    "NumberPicker descendantFocusability must be one of the supported values",
                    prop = "descendantFocusability",
                )
        }
        if (props.minValue >
            props.maxValue
        ) {
            diagnostics +=
                DeepXmlDiagnostic("numberPicker.range.inverted", "minValue must not exceed maxValue", prop = "minValue")
        }
        if (props.value !in
            props.minValue..props.maxValue
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "numberPicker.value.range",
                    "Value must be inside the picker range",
                    prop = "minValue",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the DatePicker widget. Platform date picker with calendar or spinner mode.
 *
 * @property datePickerMode Presentation mode.
 * @property calendarViewShown Whether the calendar grid shows in spinner mode.
 * @property spinnersShown Whether spinners show in spinner mode.
 * @property minDate Earliest selectable date as MM/DD/YYYY.
 * @property maxDate Latest selectable date as MM/DD/YYYY.
 * @property firstDayOfWeek First day of week, 1 for Sunday.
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
public data class DatePickerDeepProps(
    val datePickerMode: String = "calendar",
    val calendarViewShown: Boolean = true,
    val spinnersShown: Boolean = true,
    val minDate: String = "",
    val maxDate: String = "",
    val firstDayOfWeek: Int = 1,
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

/** Emitter for the DatePicker widget: Platform date picker with calendar or spinner mode. */
public object DatePickerDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "DatePicker"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.DatePicker"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "datePickerMode",
            "calendarViewShown",
            "spinnersShown",
            "minDate",
            "maxDate",
            "firstDayOfWeek",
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
            "android:datePickerMode",
            "android:calendarViewShown",
            "android:spinnersShown",
            "android:minDate",
            "android:maxDate",
            "android:firstDayOfWeek",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): DatePickerDeepProps = DatePickerDeepProps(datePickerMode = "calendar")

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: DatePickerDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: DatePickerDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: DatePickerDeepProps): Map<String, String> {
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
        if (props.datePickerMode != "calendar") attrs += "android:datePickerMode" to props.datePickerMode
        if (props.calendarViewShown != true) attrs += "android:calendarViewShown" to props.calendarViewShown.toString()
        if (props.spinnersShown != true) attrs += "android:spinnersShown" to props.spinnersShown.toString()
        if (props.minDate.isNotEmpty()) attrs += "android:minDate" to props.minDate
        if (props.maxDate.isNotEmpty()) attrs += "android:maxDate" to props.maxDate
        if (props.firstDayOfWeek != 1) attrs += "android:firstDayOfWeek" to props.firstDayOfWeek.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the DatePicker element for [props]. */
    public fun emit(
        props: DatePickerDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: DatePickerDeepProps,
        styleName: String = "Widget.App.DatePicker",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the DatePicker element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: DatePickerDeepProps,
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
        if (props.datePickerMode != "calendar") attrs += "android:datePickerMode" to props.datePickerMode
        if (props.calendarViewShown != true) attrs += "android:calendarViewShown" to props.calendarViewShown.toString()
        if (props.spinnersShown != true) attrs += "android:spinnersShown" to props.spinnersShown.toString()
        if (props.minDate.isNotEmpty()) attrs += "android:minDate" to props.minDate
        if (props.maxDate.isNotEmpty()) attrs += "android:maxDate" to props.maxDate
        if (props.firstDayOfWeek != 1) attrs += "android:firstDayOfWeek" to props.firstDayOfWeek.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: DatePickerDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.datePickerMode !in
            setOf("calendar", "spinner")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "datePicker.datePickerMode.enum",
                    "DatePicker datePickerMode must be one of the supported values",
                    prop = "datePickerMode",
                )
        }
        if (props.firstDayOfWeek !in
            1..7
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "datePicker.firstDay.range",
                    "firstDayOfWeek must be between 1 and 7",
                    prop = "firstDayOfWeek",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the TimePicker widget. Platform time picker with clock or spinner mode.
 *
 * @property timePickerMode Presentation mode.
 * @property hour Initially selected hour.
 * @property minute Initially selected minute.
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
public data class TimePickerDeepProps(
    val timePickerMode: String = "clock",
    val hour: Int = 12,
    val minute: Int = 0,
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

/** Emitter for the TimePicker widget: Platform time picker with clock or spinner mode. */
public object TimePickerDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TimePicker"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.TimePicker"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "timePickerMode",
            "hour",
            "minute",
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
    public val attrNames: List<String> = listOf("android:timePickerMode", "android:hour", "android:minute")

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TimePickerDeepProps = TimePickerDeepProps(hour = 9, minute = 41)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TimePickerDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TimePickerDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TimePickerDeepProps): Map<String, String> {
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
        if (props.timePickerMode != "clock") attrs += "android:timePickerMode" to props.timePickerMode
        if (props.hour != 12) attrs += "android:hour" to props.hour.toString()
        if (props.minute != 0) attrs += "android:minute" to props.minute.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TimePicker element for [props]. */
    public fun emit(
        props: TimePickerDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TimePickerDeepProps,
        styleName: String = "Widget.App.TimePicker",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TimePicker element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TimePickerDeepProps,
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
        if (props.timePickerMode != "clock") attrs += "android:timePickerMode" to props.timePickerMode
        attrs += "android:hour" to deepXmlPropertyBinding(variable, "hour", twoWay = true)
        attrs += "android:minute" to deepXmlPropertyBinding(variable, "minute", twoWay = true)
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TimePickerDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.timePickerMode !in
            setOf("clock", "spinner")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "timePicker.timePickerMode.enum",
                    "TimePicker timePickerMode must be one of the supported values",
                    prop = "timePickerMode",
                )
        }
        if (props.hour !in
            0..23
        ) {
            diagnostics +=
                DeepXmlDiagnostic("timePicker.hour.range", "Hour must be between 0 and 23", prop = "hour")
        }
        if (props.minute !in
            0..59
        ) {
            diagnostics +=
                DeepXmlDiagnostic("timePicker.minute.range", "Minute must be between 0 and 59", prop = "minute")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the CalendarView widget. Platform calendar month view.
 *
 * @property firstDayOfWeek First day of week, 1 for Sunday.
 * @property minDate Earliest selectable date as MM/DD/YYYY.
 * @property maxDate Latest selectable date as MM/DD/YYYY.
 * @property showWeekNumber Whether week numbers show.
 * @property focusedMonthDateColor Color of dates in the focused month.
 * @property selectedWeekBackgroundColor Selected week background color.
 * @property weekSeparatorLineColor Week separator line color.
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
public data class CalendarViewDeepProps(
    val firstDayOfWeek: Int = 1,
    val minDate: String = "",
    val maxDate: String = "",
    val showWeekNumber: Boolean = true,
    val focusedMonthDateColor: String = "",
    val selectedWeekBackgroundColor: String = "",
    val weekSeparatorLineColor: String = "",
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

/** Emitter for the CalendarView widget: Platform calendar month view. */
public object CalendarViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "CalendarView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.CalendarView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "firstDayOfWeek",
            "minDate",
            "maxDate",
            "showWeekNumber",
            "focusedMonthDateColor",
            "selectedWeekBackgroundColor",
            "weekSeparatorLineColor",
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
            "android:firstDayOfWeek",
            "android:minDate",
            "android:maxDate",
            "android:showWeekNumber",
            "android:focusedMonthDateColor",
            "android:selectedWeekBackgroundColor",
            "android:weekSeparatorLineColor",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): CalendarViewDeepProps = CalendarViewDeepProps(showWeekNumber = false)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: CalendarViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: CalendarViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: CalendarViewDeepProps): Map<String, String> {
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
        if (props.firstDayOfWeek != 1) attrs += "android:firstDayOfWeek" to props.firstDayOfWeek.toString()
        if (props.minDate.isNotEmpty()) attrs += "android:minDate" to props.minDate
        if (props.maxDate.isNotEmpty()) attrs += "android:maxDate" to props.maxDate
        if (props.showWeekNumber != true) attrs += "android:showWeekNumber" to props.showWeekNumber.toString()
        if (props.focusedMonthDateColor.isNotEmpty()) {
            attrs +=
                "android:focusedMonthDateColor" to deepXmlResolveColorValue(props.focusedMonthDateColor)
        }
        if (props.selectedWeekBackgroundColor.isNotEmpty()) {
            attrs +=
                "android:selectedWeekBackgroundColor" to deepXmlResolveColorValue(props.selectedWeekBackgroundColor)
        }
        if (props.weekSeparatorLineColor.isNotEmpty()) {
            attrs +=
                "android:weekSeparatorLineColor" to deepXmlResolveColorValue(props.weekSeparatorLineColor)
        }
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the CalendarView element for [props]. */
    public fun emit(
        props: CalendarViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: CalendarViewDeepProps,
        styleName: String = "Widget.App.CalendarView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.focusedMonthDateColor.isNotEmpty()) {
            items["android:focusedMonthDateColor"] =
                deepXmlResolveColorValue(props.focusedMonthDateColor)
        }
        if (props.selectedWeekBackgroundColor.isNotEmpty()) {
            items["android:selectedWeekBackgroundColor"] =
                deepXmlResolveColorValue(props.selectedWeekBackgroundColor)
        }
        if (props.weekSeparatorLineColor.isNotEmpty()) {
            items["android:weekSeparatorLineColor"] =
                deepXmlResolveColorValue(props.weekSeparatorLineColor)
        }
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the CalendarView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: CalendarViewDeepProps,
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
        if (props.firstDayOfWeek != 1) attrs += "android:firstDayOfWeek" to props.firstDayOfWeek.toString()
        if (props.minDate.isNotEmpty()) attrs += "android:minDate" to props.minDate
        if (props.maxDate.isNotEmpty()) attrs += "android:maxDate" to props.maxDate
        if (props.showWeekNumber != true) attrs += "android:showWeekNumber" to props.showWeekNumber.toString()
        if (props.focusedMonthDateColor.isNotEmpty()) {
            attrs +=
                "android:focusedMonthDateColor" to deepXmlResolveColorValue(props.focusedMonthDateColor)
        }
        if (props.selectedWeekBackgroundColor.isNotEmpty()) {
            attrs +=
                "android:selectedWeekBackgroundColor" to deepXmlResolveColorValue(props.selectedWeekBackgroundColor)
        }
        if (props.weekSeparatorLineColor.isNotEmpty()) {
            attrs +=
                "android:weekSeparatorLineColor" to deepXmlResolveColorValue(props.weekSeparatorLineColor)
        }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: CalendarViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.focusedMonthDateColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.focusedMonthDateColor), "focusedMonthDateColor")
        }
        if (props.selectedWeekBackgroundColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.selectedWeekBackgroundColor), "selectedWeekBackgroundColor")
        }
        if (props.weekSeparatorLineColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.weekSeparatorLineColor), "weekSeparatorLineColor")
        }
        if (props.firstDayOfWeek !in
            1..7
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "calendarView.firstDay.range",
                    "firstDayOfWeek must be between 1 and 7",
                    prop = "firstDayOfWeek",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the RatingBar widget. Star rating bar.
 *
 * @property numStars Number of stars.
 * @property rating Current rating.
 * @property stepSize Rating step size.
 * @property isIndicator Whether the bar is display only.
 * @property progressDrawable Custom star drawable.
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
public data class RatingBarDeepProps(
    val numStars: Int = 5,
    val rating: Float = 0f,
    val stepSize: Float = 0.5f,
    val isIndicator: Boolean = false,
    val progressDrawable: String = "",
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

/** Emitter for the RatingBar widget: Star rating bar. */
public object RatingBarDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "RatingBar"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.RatingBar"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Inputs"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = ""

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "numStars",
            "rating",
            "stepSize",
            "isIndicator",
            "progressDrawable",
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
            "android:numStars",
            "android:rating",
            "android:stepSize",
            "android:isIndicator",
            "android:progressDrawable",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): RatingBarDeepProps = RatingBarDeepProps(rating = 4.5f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: RatingBarDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: RatingBarDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: RatingBarDeepProps): Map<String, String> {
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
        if (props.numStars != 5) attrs += "android:numStars" to props.numStars.toString()
        if (props.rating != 0f) attrs += "android:rating" to props.rating.toString()
        if (props.stepSize != 0.5f) attrs += "android:stepSize" to props.stepSize.toString()
        if (props.isIndicator != false) attrs += "android:isIndicator" to props.isIndicator.toString()
        if (props.progressDrawable.isNotEmpty()) attrs += "android:progressDrawable" to props.progressDrawable
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the RatingBar element for [props]. */
    public fun emit(
        props: RatingBarDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: RatingBarDeepProps,
        styleName: String = "Widget.App.RatingBar",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the RatingBar element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: RatingBarDeepProps,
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
        if (props.numStars != 5) attrs += "android:numStars" to props.numStars.toString()
        attrs += "android:rating" to deepXmlPropertyBinding(variable, "rating", twoWay = true)
        if (props.stepSize != 0.5f) attrs += "android:stepSize" to props.stepSize.toString()
        if (props.isIndicator != false) attrs += "android:isIndicator" to props.isIndicator.toString()
        if (props.progressDrawable.isNotEmpty()) attrs += "android:progressDrawable" to props.progressDrawable
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: RatingBarDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.progressDrawable.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.progressDrawable), "progressDrawable")
        }
        if (props.numStars <
            1
        ) {
            diagnostics +=
                DeepXmlDiagnostic("ratingBar.numStars.positive", "numStars must be positive", prop = "numStars")
        }
        if (props.rating < 0f ||
            props.rating > props.numStars
        ) {
            diagnostics +=
                DeepXmlDiagnostic("ratingBar.rating.range", "Rating must be inside the star range", prop = "numStars")
        }
        if (props.stepSize <=
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic("ratingBar.stepSize.positive", "stepSize must be positive", prop = "stepSize")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
