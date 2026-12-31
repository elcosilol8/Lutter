/**
 * Deepening Android XML emitters for text widgets.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Properties for the TextView widget. Platform text view with typography and ellipsize control.
 *
 * @property text Text to display.
 * @property textColor Text color hex or resource.
 * @property textSize Text size in scalable pixels.
 * @property textStyle Text style flags.
 * @property fontFamily Font family name or resource.
 * @property gravity Text gravity inside the view.
 * @property maxLines Maximum lines, zero for unlimited.
 * @property minLines Minimum lines.
 * @property ellipsize Ellipsize mode for overflowing text.
 * @property lineSpacingExtra Extra line spacing.
 * @property letterSpacing Letter spacing in em units.
 * @property textAllCaps Whether text renders in all caps.
 * @property autoLink Automatic link detection.
 * @property selectable Whether text can be selected.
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
public data class TextViewDeepProps(
    val text: String = "",
    val textColor: String = "",
    val textSize: Float = 14f,
    val textStyle: String = "",
    val fontFamily: String = "",
    val gravity: String = "",
    val maxLines: Int = 0,
    val minLines: Int = 0,
    val ellipsize: String = "",
    val lineSpacingExtra: Float = 0f,
    val letterSpacing: Float = 0f,
    val textAllCaps: Boolean = false,
    val autoLink: String = "",
    val selectable: Boolean = false,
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

/** Emitter for the TextView widget: Platform text view with typography and ellipsize control. */
public object TextViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "TextView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "android.widget.TextView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Text"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "TextAppearance.Material3.BodyLarge"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "textColor",
            "textSize",
            "textStyle",
            "fontFamily",
            "gravity",
            "maxLines",
            "minLines",
            "ellipsize",
            "lineSpacingExtra",
            "letterSpacing",
            "textAllCaps",
            "autoLink",
            "selectable",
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
            "android:textColor",
            "android:textSize",
            "android:textStyle",
            "android:fontFamily",
            "android:gravity",
            "android:maxLines",
            "android:minLines",
            "android:ellipsize",
            "android:lineSpacingExtra",
            "android:letterSpacing",
            "android:textAllCaps",
            "android:autoLink",
            "android:textIsSelectable",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): TextViewDeepProps = TextViewDeepProps(text = "Hello world", textSize = 16f)

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: TextViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: TextViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: TextViewDeepProps): Map<String, String> {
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
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        if (props.textSize != 14f) attrs += "android:textSize" to deepXmlSp(props.textSize)
        if (props.textStyle.isNotEmpty()) attrs += "android:textStyle" to props.textStyle
        if (props.fontFamily.isNotEmpty()) attrs += "android:fontFamily" to props.fontFamily
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.minLines != 0) attrs += "android:minLines" to props.minLines.toString()
        if (props.ellipsize.isNotEmpty()) attrs += "android:ellipsize" to props.ellipsize
        if (props.lineSpacingExtra != 0f) attrs += "android:lineSpacingExtra" to deepXmlDp(props.lineSpacingExtra)
        if (props.letterSpacing != 0f) attrs += "android:letterSpacing" to props.letterSpacing.toString()
        if (props.textAllCaps != false) attrs += "android:textAllCaps" to props.textAllCaps.toString()
        if (props.autoLink.isNotEmpty()) attrs += "android:autoLink" to props.autoLink
        if (props.selectable != false) attrs += "android:textIsSelectable" to props.selectable.toString()
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the TextView element for [props]. */
    public fun emit(
        props: TextViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: TextViewDeepProps,
        styleName: String = "Widget.App.TextView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.text.isNotEmpty()) items["android:text"] = props.text
        if (props.textColor.isNotEmpty()) items["android:textColor"] = deepXmlResolveColorValue(props.textColor)
        if (props.textSize != 14f) items["android:textSize"] = deepXmlSp(props.textSize)
        if (props.textStyle.isNotEmpty()) items["android:textStyle"] = props.textStyle
        if (props.fontFamily.isNotEmpty()) items["android:fontFamily"] = props.fontFamily
        if (props.gravity.isNotEmpty()) items["android:gravity"] = props.gravity
        if (props.maxLines != 0) items["android:maxLines"] = props.maxLines.toString()
        if (props.minLines != 0) items["android:minLines"] = props.minLines.toString()
        if (props.ellipsize.isNotEmpty()) items["android:ellipsize"] = props.ellipsize
        if (props.lineSpacingExtra != 0f) items["android:lineSpacingExtra"] = deepXmlDp(props.lineSpacingExtra)
        if (props.letterSpacing != 0f) items["android:letterSpacing"] = props.letterSpacing.toString()
        if (props.textAllCaps != false) items["android:textAllCaps"] = props.textAllCaps.toString()
        if (props.autoLink.isNotEmpty()) items["android:autoLink"] = props.autoLink
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the TextView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: TextViewDeepProps,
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
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        if (props.textSize != 14f) attrs += "android:textSize" to deepXmlSp(props.textSize)
        if (props.textStyle.isNotEmpty()) attrs += "android:textStyle" to props.textStyle
        if (props.fontFamily.isNotEmpty()) attrs += "android:fontFamily" to props.fontFamily
        if (props.gravity.isNotEmpty()) attrs += "android:gravity" to props.gravity
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.minLines != 0) attrs += "android:minLines" to props.minLines.toString()
        if (props.ellipsize.isNotEmpty()) attrs += "android:ellipsize" to props.ellipsize
        if (props.lineSpacingExtra != 0f) attrs += "android:lineSpacingExtra" to deepXmlDp(props.lineSpacingExtra)
        if (props.letterSpacing != 0f) attrs += "android:letterSpacing" to props.letterSpacing.toString()
        if (props.textAllCaps != false) attrs += "android:textAllCaps" to props.textAllCaps.toString()
        if (props.autoLink.isNotEmpty()) attrs += "android:autoLink" to props.autoLink
        if (props.selectable != false) attrs += "android:textIsSelectable" to props.selectable.toString()
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: TextViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.textColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.textColor), "textColor")
        }
        if (props.textStyle.isNotEmpty() &&
            props.textStyle !in setOf("normal", "bold", "italic", "bold", "italic")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textView.textStyle.enum",
                    "TextView textStyle must be one of the supported values",
                    prop = "textStyle",
                )
        }
        if (props.gravity.isNotEmpty() &&
            props.gravity !in setOf("start", "center", "end", "top", "bottom", "center_vertical", "center_horizontal")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textView.gravity.enum",
                    "TextView gravity must be one of the supported values",
                    prop = "gravity",
                )
        }
        if (props.ellipsize.isNotEmpty() &&
            props.ellipsize !in setOf("none", "start", "middle", "end", "marquee")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textView.ellipsize.enum",
                    "TextView ellipsize must be one of the supported values",
                    prop = "ellipsize",
                )
        }
        if (props.autoLink.isNotEmpty() &&
            props.autoLink !in setOf("none", "web", "email", "phone", "map", "all")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "textView.autoLink.enum",
                    "TextView autoLink must be one of the supported values",
                    prop = "autoLink",
                )
        }
        if (props.textSize <=
            0f
        ) {
            diagnostics +=
                DeepXmlDiagnostic("textView.textSize.positive", "TextView textSize must be positive", prop = "textSize")
        }
        if (props.minLines > props.maxLines &&
            props.maxLines > 0
        ) {
            diagnostics +=
                DeepXmlDiagnostic("textView.lines.inverted", "minLines must not exceed maxLines", prop = "minLines")
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}

/**
 * Properties for the MaterialTextView widget. Material text view with line height and hyphenation support.
 *
 * @property text Text to display.
 * @property textAppearance Text appearance style resource.
 * @property textColor Text color hex or resource.
 * @property lineHeight Line height in density pixels.
 * @property hyphenationFrequency Hyphenation frequency.
 * @property breakStrategy Line break strategy.
 * @property maxLines Maximum lines, zero for unlimited.
 * @property ellipsize Ellipsize mode.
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
public data class MaterialTextViewDeepProps(
    val text: String = "",
    val textAppearance: String = "",
    val textColor: String = "",
    val lineHeight: Float = 0f,
    val hyphenationFrequency: String = "",
    val breakStrategy: String = "",
    val maxLines: Int = 0,
    val ellipsize: String = "",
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

/** Emitter for the MaterialTextView widget: Material text view with line height and hyphenation support. */
public object MaterialTextViewDeepEmitter {
    /** Widget name in the deepening catalog. */
    public val componentName: String = "MaterialTextView"

    /** XML tag emitted for this widget. */
    public val tagName: String = "com.google.android.material.textview.MaterialTextView"

    /** Category grouping this widget in the catalog. */
    public val category: String = "Text"

    /** Parent style used by the style emitter, empty for none. */
    public val styleParent: String = "TextAppearance.Material3.BodyLarge"

    /** Property names accepted by this emitter, in declaration order. */
    public val propNames: List<String> =
        listOf(
            "text",
            "textAppearance",
            "textColor",
            "lineHeight",
            "hyphenationFrequency",
            "breakStrategy",
            "maxLines",
            "ellipsize",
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
            "android:textAppearance",
            "android:textColor",
            "app:lineHeight",
            "android:hyphenationFrequency",
            "android:breakStrategy",
            "android:maxLines",
            "android:ellipsize",
        )

    /** Sample properties used for previews and golden tests. */
    public fun sampleProps(): MaterialTextViewDeepProps =
        MaterialTextViewDeepProps(
            text = "Material text",
            textAppearance = "@style/TextAppearance.Material3.TitleMedium",
        )

    /** Accessibility spec derived from [props]. */
    public fun accessibilitySpec(props: MaterialTextViewDeepProps): DeepXmlAccessibilitySpec =
        DeepXmlAccessibilitySpec(
            importantForAccessibility = props.importantForAccessibility,
            focusable = props.focusable,
            heading = props.accessibilityHeading,
            liveRegion = props.accessibilityLiveRegion,
            labelForId = props.labelForId,
            nextFocusId = props.nextFocusForwardId,
        )

    /** Accessibility attributes emitted for [props]. */
    public fun accessibilityAttrs(props: MaterialTextViewDeepProps): List<Pair<String, String>> =
        accessibilitySpec(props).emitAttrs()

    /** Attribute map emitted for [props], in canonical attribute order. */
    public fun attrMap(props: MaterialTextViewDeepProps): Map<String, String> {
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
        if (props.textAppearance.isNotEmpty()) attrs += "android:textAppearance" to props.textAppearance
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        if (props.lineHeight != 0f) attrs += "app:lineHeight" to deepXmlDp(props.lineHeight)
        if (props.hyphenationFrequency.isNotEmpty()) {
            attrs +=
                "android:hyphenationFrequency" to props.hyphenationFrequency
        }
        if (props.breakStrategy.isNotEmpty()) attrs += "android:breakStrategy" to props.breakStrategy
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.ellipsize.isNotEmpty()) attrs += "android:ellipsize" to props.ellipsize
        return deepXmlSortAttrs(attrs).toMap()
    }

    /** Emits the MaterialTextView element for [props]. */
    public fun emit(
        props: MaterialTextViewDeepProps,
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val attrs = attrMap(props).entries.map { it.key to it.value }
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Emits a style resource capturing the styleable properties of [props]. */
    public fun emitStyle(
        props: MaterialTextViewDeepProps,
        styleName: String = "Widget.App.MaterialTextView",
        options: DeepXmlOptions = DeepXmlOptions(),
    ): DeepXmlSnippet {
        val items = mutableMapOf<String, String>()
        if (props.text.isNotEmpty()) items["android:text"] = props.text
        if (props.textAppearance.isNotEmpty()) items["android:textAppearance"] = props.textAppearance
        if (props.textColor.isNotEmpty()) items["android:textColor"] = deepXmlResolveColorValue(props.textColor)
        if (props.lineHeight != 0f) items["lineHeight"] = deepXmlDp(props.lineHeight)
        if (props.hyphenationFrequency.isNotEmpty()) items["android:hyphenationFrequency"] = props.hyphenationFrequency
        if (props.breakStrategy.isNotEmpty()) items["android:breakStrategy"] = props.breakStrategy
        if (props.maxLines != 0) items["android:maxLines"] = props.maxLines.toString()
        if (props.ellipsize.isNotEmpty()) items["android:ellipsize"] = props.ellipsize
        val style = DeepXmlStyle(deepXmlSanitizeStyleName(styleName), styleParent, items)
        val document = deepXmlEmitStylesDocument(listOf(style), options)
        return DeepXmlSnippet(document.code, validate(props) + document.diagnostics)
    }

    /** Emits the MaterialTextView element with data binding expressions for bindable properties. */
    public fun emitDataBinding(
        props: MaterialTextViewDeepProps,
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
        if (props.textAppearance.isNotEmpty()) attrs += "android:textAppearance" to props.textAppearance
        if (props.textColor.isNotEmpty()) attrs += "android:textColor" to deepXmlResolveColorValue(props.textColor)
        if (props.lineHeight != 0f) attrs += "app:lineHeight" to deepXmlDp(props.lineHeight)
        if (props.hyphenationFrequency.isNotEmpty()) {
            attrs +=
                "android:hyphenationFrequency" to props.hyphenationFrequency
        }
        if (props.breakStrategy.isNotEmpty()) attrs += "android:breakStrategy" to props.breakStrategy
        if (props.maxLines != 0) attrs += "android:maxLines" to props.maxLines.toString()
        if (props.ellipsize.isNotEmpty()) attrs += "android:ellipsize" to props.ellipsize
        val code = deepXmlFormatElement(tagName, attrs, props.childrenXml, options)
        return DeepXmlSnippet(code, validate(props))
    }

    /** Validates [props], reporting enum, range and accessibility problems. */
    public fun validate(props: MaterialTextViewDeepProps): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        diagnostics +=
            deepXmlValidateCommon(componentName, props.layoutWidth, props.layoutHeight, props.visibility, props.alpha)
        if (props.textAppearance.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.textAppearance), "textAppearance")
        }
        if (props.textColor.isNotEmpty()) {
            diagnostics +=
                deepXmlValidateResourceRefs(listOf(props.textColor), "textColor")
        }
        if (props.hyphenationFrequency.isNotEmpty() &&
            props.hyphenationFrequency !in setOf("none", "normal", "full")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialTextView.hyphenationFrequency.enum",
                    "MaterialTextView hyphenationFrequency must be one of the supported values",
                    prop = "hyphenationFrequency",
                )
        }
        if (props.breakStrategy.isNotEmpty() &&
            props.breakStrategy !in setOf("simple", "high_quality", "balanced")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialTextView.breakStrategy.enum",
                    "MaterialTextView breakStrategy must be one of the supported values",
                    prop = "breakStrategy",
                )
        }
        if (props.ellipsize.isNotEmpty() &&
            props.ellipsize !in setOf("none", "start", "middle", "end")
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    "materialTextView.ellipsize.enum",
                    "MaterialTextView ellipsize must be one of the supported values",
                    prop = "ellipsize",
                )
        }
        diagnostics += accessibilitySpec(props).validate(componentName)
        return deepXmlSortDiagnostics(deepXmlDedupeDiagnostics(diagnostics))
    }
}
