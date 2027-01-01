package dev.rotalex.lutter.editor.redesign

/**
 * Inspector fields per node kind.
 *
 * The inspector shows the fields of the selected node's kind, in this
 * order, in the one alignment. Common fields (position, opacity,
 * visibility) keep the same place across kinds so muscle memory survives
 * switching selection.
 *
 * Field set for one node kind.
 */
public data class RdNodePropertySet(
    val nodeKind: String,
    val fields: List<RdPropertyField>,
) {
    /** Field labels in display order. */
    public fun labels(): List<String> = fields.map { it.label }

    /** Whether this kind exposes [label]. */
    public fun has(label: String): Boolean = fields.any { it.label == label }
}

/** The property catalogue. */
public object RdPropertyCatalog {
    /** Field sets by node kind. */
    public val sets: List<RdNodePropertySet> =
        listOf(
            RdNodePropertySet(
                nodeKind = "Frame",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "frame-x",
                            label = "x",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-y",
                            label = "y",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-width",
                            label = "width",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-height",
                            label = "height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-fill",
                            label = "fill",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-radius",
                            label = "radius",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-clip-content",
                            label = "clip content",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-direction",
                            label = "direction",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-gap",
                            label = "gap",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-padding",
                            label = "padding",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-align",
                            label = "align",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-arrange",
                            label = "arrange",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "frame-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Text",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "text-content",
                            label = "content",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-style",
                            label = "style",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-size",
                            label = "size",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-weight",
                            label = "weight",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-line-height",
                            label = "line height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-letter-spacing",
                            label = "letter spacing",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-colour",
                            label = "colour",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-align",
                            label = "align",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-max-lines",
                            label = "max lines",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-overflow",
                            label = "overflow",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Button",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "button-label",
                            label = "label",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-variant",
                            label = "variant",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-enabled",
                            label = "enabled",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-on-tap",
                            label = "on tap",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-destination",
                            label = "destination",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-fill",
                            label = "fill",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-radius",
                            label = "radius",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-padding",
                            label = "padding",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-icon",
                            label = "icon",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-icon-position",
                            label = "icon position",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "button-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Image",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "image-source",
                            label = "source",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-fit",
                            label = "fit",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-width",
                            label = "width",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-height",
                            label = "height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-radius",
                            label = "radius",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-alt-text",
                            label = "alt text",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-tint",
                            label = "tint",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "image-border",
                            label = "border",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Text field",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "text-field-label",
                            label = "label",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-placeholder",
                            label = "placeholder",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-value",
                            label = "value",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-keyboard",
                            label = "keyboard",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-max-length",
                            label = "max length",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-error-text",
                            label = "error text",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-enabled",
                            label = "enabled",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-on-change",
                            label = "on change",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "text-field-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Switch",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "switch-label",
                            label = "label",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "switch-checked",
                            label = "checked",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "switch-enabled",
                            label = "enabled",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "switch-on-change",
                            label = "on change",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "switch-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "switch-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Slider",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "slider-label",
                            label = "label",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-value",
                            label = "value",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-min",
                            label = "min",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-max",
                            label = "max",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-steps",
                            label = "steps",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-enabled",
                            label = "enabled",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-on-change",
                            label = "on change",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "slider-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Icon",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "icon-glyph",
                            label = "glyph",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "icon-size",
                            label = "size",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "icon-colour",
                            label = "colour",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "icon-content-description",
                            label = "content description",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "icon-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "icon-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Divider",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "divider-orientation",
                            label = "orientation",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "divider-thickness",
                            label = "thickness",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "divider-colour",
                            label = "colour",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "divider-inset",
                            label = "inset",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "divider-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "divider-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
            RdNodePropertySet(
                nodeKind = "Spacer",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "spacer-width",
                            label = "width",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "spacer-height",
                            label = "height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "spacer-weight",
                            label = "weight",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "",
                        ),
                        RdPropertyField(
                            id = "spacer-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "",
                        ),
                    ),
            ),
        )

    /** Field set for [nodeKind], or null for unknown kinds. */
    public fun forKind(nodeKind: String): RdNodePropertySet? = sets.firstOrNull { it.nodeKind == nodeKind }

    /** Labels shared by every kind: the stable tail of the inspector. */
    public fun commonLabels(): List<String> =
        sets
            .map { it.labels().toSet() }
            .reduceOrNull { acc, labels -> acc intersect labels }
            ?.sorted() ?: emptyList()

    /** Total field declarations across kinds. */
    public fun totalFields(): Int = sets.sumOf { it.fields.size }
}
