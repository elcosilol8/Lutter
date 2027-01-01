
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * Accessibility description for one generated view.
 *
 * @property contentDescription spoken description, empty to leave the view unlabeled.
 * @property importantForAccessibility importance mode, empty for the platform default.
 * @property focusable whether the view can take accessibility and keyboard focus.
 * @property heading whether the view is an accessibility heading.
 * @property liveRegion live region mode: none, polite or assertive.
 * @property paneTitle title announced when the pane appears.
 * @property labelForId id of the view this label describes.
 * @property nextFocusId id receiving focus after this view.
 * @property screenReaderFocusable whether screen readers can focus the view directly.
 */
public data class DeepXmlAccessibilitySpec(
    val contentDescription: String = "",
    val importantForAccessibility: String = "",
    val focusable: Boolean = false,
    val heading: Boolean = false,
    val liveRegion: String = "",
    val paneTitle: String = "",
    val labelForId: String = "",
    val nextFocusId: String = "",
    val screenReaderFocusable: Boolean = false,
) {
    /**
     * Accessibility attribute emission for generated Android layouts.
     *
     * Emits the accessibility attributes for this spec in canonical order.
     */
    public fun emitAttrs(): List<Pair<String, String>> {
        val attrs = mutableListOf<Pair<String, String>>()
        if (contentDescription.isNotEmpty()) {
            attrs += "android:contentDescription" to contentDescription
        }
        if (importantForAccessibility.isNotEmpty()) {
            attrs += "android:importantForAccessibility" to importantForAccessibility
        }
        if (focusable) attrs += "android:focusable" to "true"
        if (heading) attrs += "android:accessibilityHeading" to "true"
        if (liveRegion.isNotEmpty() && liveRegion != "none") {
            attrs += "android:accessibilityLiveRegion" to liveRegion
        }
        if (paneTitle.isNotEmpty()) {
            attrs += "android:accessibilityPaneTitle" to paneTitle
        }
        if (labelForId.isNotEmpty()) {
            attrs += "android:labelFor" to deepXmlIdReference(labelForId)
        }
        if (nextFocusId.isNotEmpty()) {
            attrs += "android:nextFocusForward" to deepXmlIdReference(nextFocusId)
        }
        if (screenReaderFocusable) {
            attrs += "android:screenReaderFocusable" to "true"
        }
        return deepXmlSortAttrs(attrs)
    }

    /** Validates the spec values against platform enumerations. */
    public fun validate(componentName: String): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        val importanceModes =
            setOf(
                "auto",
                "yes",
                "no",
                "noHideDescendants",
                "yesHideDescendants",
            )
        if (importantForAccessibility.isNotEmpty() &&
            importantForAccessibility !in importanceModes
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "a11y.importance.invalid",
                    message = "$componentName importantForAccessibility is invalid: $importantForAccessibility",
                    prop = "importantForAccessibility",
                )
        }
        if (liveRegion.isNotEmpty() && liveRegion !in setOf("none", "polite", "assertive")) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "a11y.liveRegion.invalid",
                    message = "$componentName live region is invalid: $liveRegion",
                    prop = "liveRegion",
                )
        }
        if (focusable &&
            contentDescription.isEmpty() &&
            importantForAccessibility != "noHideDescendants"
        ) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "a11y.focusable.unlabeled",
                    message = "$componentName is focusable but has no content description",
                    severity = DeepXmlSeverity.WARNING,
                    prop = "contentDescription",
                )
        }
        return diagnostics
    }
}

/** Importance modes understood by the accessibility emitters. */
public val deepXmlImportanceModes: Set<String> =
    setOf(
        "auto",
        "yes",
        "no",
        "noHideDescendants",
        "yesHideDescendants",
    )

/** Builds focus order attributes chaining the given view ids in sequence. */
public fun deepXmlFocusOrderAttrs(orderedIds: List<String>): Map<String, List<Pair<String, String>>> {
    val result = mutableMapOf<String, List<Pair<String, String>>>()
    for (index in orderedIds.indices) {
        val attrs = mutableListOf<Pair<String, String>>()
        if (index < orderedIds.lastIndex) {
            attrs += "android:nextFocusForward" to
                deepXmlIdReference(orderedIds[index + 1])
        }
        if (index > 0) {
            attrs += "android:nextFocusBackward" to
                deepXmlIdReference(orderedIds[index - 1])
        }
        result[orderedIds[index]] = attrs
    }
    return result
}

/** Builds directional focus attributes for one view in a grid. */
public fun deepXmlDirectionalFocusAttrs(
    leftId: String = "",
    rightId: String = "",
    upId: String = "",
    downId: String = "",
): List<Pair<String, String>> {
    val attrs = mutableListOf<Pair<String, String>>()
    if (leftId.isNotEmpty()) attrs += "android:nextFocusLeft" to deepXmlIdReference(leftId)
    if (rightId.isNotEmpty()) attrs += "android:nextFocusRight" to deepXmlIdReference(rightId)
    if (upId.isNotEmpty()) attrs += "android:nextFocusUp" to deepXmlIdReference(upId)
    if (downId.isNotEmpty()) attrs += "android:nextFocusDown" to deepXmlIdReference(downId)
    return deepXmlSortAttrs(attrs)
}

/** Checks a layout for images without content descriptions. */
public fun deepXmlValidateImageDescriptions(source: String): List<DeepXmlDiagnostic> {
    val root = deepXmlParse(source) ?: return emptyList()
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val imageTags =
        setOf(
            "ImageView",
            "ImageButton",
            "com.google.android.material.imageview.ShapeableImageView",
            "android.widget.ImageView",
            "android.widget.ImageButton",
        )

    fun visit(element: DeepXmlElement) {
        if (element.tag in imageTags &&
            element.attr("android:contentDescription").isEmpty() &&
            element.attr("android:importantForAccessibility") != "no" &&
            element.attr("tools:ignore") != "ContentDescription"
        ) {
            val id = element.attr("android:id").ifEmpty { element.tag }
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "a11y.image.unlabeled",
                    message = "Image $id has no content description",
                    severity = DeepXmlSeverity.WARNING,
                    prop = "contentDescription",
                )
        }
        for (child in element.children) visit(child)
    }
    visit(root)
    return diagnostics
}

/** Checks a layout for touch targets smaller than 48dp declared in dimensions. */
public fun deepXmlValidateTouchTargets(source: String): List<DeepXmlDiagnostic> {
    val root = deepXmlParse(source) ?: return emptyList()
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()

    fun dimensionDp(value: String): Float? =
        if (value.endsWith("dp")) value.removeSuffix("dp").toFloatOrNull() else null

    fun visit(element: DeepXmlElement) {
        val clickable =
            element.attr("android:clickable") == "true" ||
                element.attr("android:onClick").isNotEmpty() ||
                element.tag.contains("Button") ||
                element.tag.contains("Chip")
        if (clickable) {
            val width = dimensionDp(element.attr("android:layout_width"))
            val height = dimensionDp(element.attr("android:layout_height"))
            val minWidth = dimensionDp(element.attr("android:minWidth")) ?: 0f
            val minHeight = dimensionDp(element.attr("android:minHeight")) ?: 0f
            val effectiveWidth = maxOf(width ?: 48f, minWidth)
            val effectiveHeight = maxOf(height ?: 48f, minHeight)
            if (effectiveWidth < 48f || effectiveHeight < 48f) {
                val id = element.attr("android:id").ifEmpty { element.tag }
                diagnostics +=
                    DeepXmlDiagnostic(
                        code = "a11y.touchTarget.small",
                        message = "Touch target $id is smaller than 48dp",
                        severity = DeepXmlSeverity.WARNING,
                        prop = "layout_width",
                    )
            }
        }
        for (child in element.children) visit(child)
    }
    visit(root)
    return diagnostics
}

/** Emits tools attributes used only for design time previews. */
public fun deepXmlToolsAttrs(
    previewText: String = "",
    previewSrc: String = "",
    ignore: List<String> = emptyList(),
    contextName: String = "",
): List<Pair<String, String>> {
    val attrs = mutableListOf<Pair<String, String>>()
    if (previewText.isNotEmpty()) attrs += "tools:text" to previewText
    if (previewSrc.isNotEmpty()) attrs += "tools:src" to previewSrc
    if (ignore.isNotEmpty()) attrs += "tools:ignore" to ignore.joinToString(",")
    if (contextName.isNotEmpty()) attrs += "tools:context" to contextName
    return deepXmlSortAttrs(attrs)
}
