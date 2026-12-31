package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Text (content) in this target.
 * Variants: display, headline, title, body, label, caption. Declared loss: fade overflow is not supported by
 * ellipsizeMode
 */
public object DrnTextEmitter {
    /**
     * Emits Text source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Text mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Text, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "display"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.text.variant.unknown",
                    "Text",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Text"
        val variantValue =
            when (variant) {
                "display" -> "32"
                "headline" -> "24"
                "title" -> "16"
                "body" -> "14"
                "label" -> "11"
                "caption" -> "12"
                else -> "32"
            }
        styleEntries += "fontSize: " + variantValue
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("text")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.text.text.blank",
                        "Text",
                        "text",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("fontSize")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 8.0 || numeric > 96.0) {
                losses +=
                    DrnLoss(
                        "reactnative.text.fontSize.clamp",
                        "Text",
                        "fontSize",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(8.0, 96.0)), ctx)
            styleEntries += "fontSize: " + converted
        }
        node.prop("fontWeight")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "normal" -> {
                        "'normal'"
                    }

                    "medium" -> {
                        "'500'"
                    }

                    "semibold" -> {
                        "'600'"
                    }

                    "bold" -> {
                        "'bold'"
                    }

                    "black" -> {
                        "'900'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.text.fontWeight.unknown",
                                "Text",
                                "fontWeight",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'normal'"
                    }
                }
            styleEntries += "fontWeight: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.text.color.alpha",
                        "Text",
                        "color",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "'left'"
                    }

                    "center" -> {
                        "'center'"
                    }

                    "end" -> {
                        "'right'"
                    }

                    "justify" -> {
                        "'justify'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.text.alignment.unknown",
                                "Text",
                                "alignment",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'left'"
                    }
                }
            styleEntries += "textAlign: " + converted
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DrnLoss(
                        "reactnative.text.maxLines.clamp",
                        "Text",
                        "maxLines",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            jsxProps += "numberOfLines={" + (converted) + "}"
        }
        node.prop("overflow")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "clip" -> {
                        "'clip'"
                    }

                    "ellipsis" -> {
                        "'tail'"
                    }

                    "fade" -> {
                        "'clip'"
                    }

                    "visible" -> {
                        "'clip'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.text.overflow.unknown",
                                "Text",
                                "overflow",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'clip'"
                    }
                }
            jsxProps += "ellipsizeMode={" + (converted) + "}"
        }
        node.prop("selectable")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "selectable={" + (converted) + "}"
        }
        node.prop("lineHeight")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.8 || numeric > 3.0) {
                losses +=
                    DrnLoss(
                        "reactnative.text.lineHeight.clamp",
                        "Text",
                        "lineHeight",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.8, 3.0)), ctx)
            styleEntries += "lineHeight: " + converted
        }
        node.prop("letterSpacing")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < -2.0 || numeric > 16.0) {
                losses +=
                    DrnLoss(
                        "reactnative.text.letterSpacing.clamp",
                        "Text",
                        "letterSpacing",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(-2.0, 16.0)), ctx)
            styleEntries += "letterSpacing: " + converted
        }
        node.prop("italic")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "fontStyle: " + converted + " ? 'italic' : 'normal'"
        }
        node.prop("decoration")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "'none'"
                    }

                    "underline" -> {
                        "'underline'"
                    }

                    "linethrough" -> {
                        "'line-through'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.text.decoration.unknown",
                                "Text",
                                "decoration",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'none'"
                    }
                }
            styleEntries += "textDecorationLine: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "text")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.text.children",
                    "Text",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "text"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = true && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("display", "headline", "title", "body", "label", "caption")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf(
            "text",
            "fontSize",
            "fontWeight",
            "color",
            "alignment",
            "maxLines",
            "overflow",
            "selectable",
            "lineHeight",
            "letterSpacing",
            "italic",
            "decoration",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.text.summary",
                "Text",
                "component",
                DrnLossSeverity.DECLARED,
                "fade overflow is not supported by ellipsizeMode",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Text owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-text"),
            "Text",
            listOf(
                MtProp("variant", MtValue.Text("display")),
                MtProp("text", MtValue.Text("Sample text")),
                MtProp("fontSize", MtValue.Number(16.0)),
                MtProp("fontWeight", MtValue.Text("normal")),
                MtProp("color", MtValue.Color(0xFF6750A4L)),
                MtProp("alignment", MtValue.Text("start")),
            ),
        )
}

/**
 * Deepening emitter for Image (content) in this target.
 * Variants: cover, contain, fill, fitWidth, fitHeight, none. Declared loss: image repeat tiling is unsupported
 */
public object DrnImageEmitter {
    /**
     * Emits Image source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Image mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Image, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "cover"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.image.variant.unknown",
                    "Image",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Image"
        val variantValue =
            when (variant) {
                "cover" -> "cover"
                "contain" -> "contain"
                "fill" -> "stretch"
                "fitwidth" -> "cover"
                "fitheight" -> "contain"
                "none" -> "center"
                else -> "cover"
            }
        jsxProps += "resizeMode={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("src")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "source={" + ("{ uri: " + converted + " }") + "}"
        }
        node.prop("alt")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.image.alt.blank",
                        "Image",
                        "alt",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.image.width.clamp",
                        "Image",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.image.height.clamp",
                        "Image",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.image.borderRadius.clamp",
                        "Image",
                        "borderRadius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            styleEntries += "borderRadius: " + converted
        }
        node.prop("opacity")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.image.opacity.clamp",
                        "Image",
                        "opacity",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            styleEntries += "opacity: " + converted
        }
        node.prop("loading")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "eager" -> {
                        "undefined"
                    }

                    "lazy" -> {
                        "undefined"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.image.loading.unknown",
                                "Image",
                                "loading",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "undefined"
                    }
                }
            jsxProps += "loadingIndicatorSource={" + (converted) + "}"
        }
        node.prop("placeholder")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.image.placeholder.blank",
                        "Image",
                        "placeholder",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "defaultSource={" + ("{ uri: " + converted + " }") + "}"
        }
        node.prop("tint")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.image.tint.alpha",
                        "Image",
                        "tint",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "tintColor: " + converted
        }
        if (node.hasProp("repeat")) {
            losses +=
                DrnLoss(
                    "reactnative.image.repeat",
                    "Image",
                    "repeat",
                    DrnLossSeverity.DECLARED,
                    "image repeat tiling is unsupported",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "image")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.image.children",
                    "Image",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "image"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("cover", "contain", "fill", "fitWidth", "fitHeight", "none")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("src", "alt", "width", "height", "borderRadius", "opacity", "loading", "placeholder", "tint")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("repeat")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.image.summary",
                "Image",
                "component",
                DrnLossSeverity.DECLARED,
                "image repeat tiling is unsupported",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.image.repeat",
                "Image",
                "repeat",
                DrnLossSeverity.DECLARED,
                "image repeat tiling is unsupported",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Image owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-image"),
            "Image",
            listOf(
                MtProp("variant", MtValue.Text("cover")),
                MtProp("src", MtValue.Text("Sample src")),
                MtProp("alt", MtValue.Text("Sample alt")),
                MtProp("width", MtValue.Number(16.0)),
                MtProp("height", MtValue.Number(16.0)),
                MtProp("borderRadius", MtValue.Number(16.0)),
            ),
        )
}

/**
 * Deepening emitter for Icon (content) in this target.
 * Variants: material, cupertino, outlined, rounded, sharp. Declared loss: variable font axes need a custom icon font
 */
public object DrnIconEmitter {
    /**
     * Emits Icon source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Icon mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Text, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "material"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.icon.variant.unknown",
                    "Icon",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Text"
        val variantValue =
            when (variant) {
                "material" -> "material"
                "cupertino" -> "cupertino"
                "outlined" -> "outlined"
                "rounded" -> "rounded"
                "sharp" -> "sharp"
                else -> "material"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("name")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.icon.name.blank",
                        "Icon",
                        "name",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("size")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 8.0 || numeric > 128.0) {
                losses +=
                    DrnLoss(
                        "reactnative.icon.size.clamp",
                        "Icon",
                        "size",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(8.0, 128.0)), ctx)
            styleEntries += "fontSize: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.icon.color.alpha",
                        "Icon",
                        "color",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("semanticLabel")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        node.prop("opacity")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.icon.opacity.clamp",
                        "Icon",
                        "opacity",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            styleEntries += "opacity: " + converted
        }
        node.prop("weight")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 100.0 || numeric > 900.0) {
                losses +=
                    DrnLoss(
                        "reactnative.icon.weight.clamp",
                        "Icon",
                        "weight",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(100.0, 900.0)), ctx)
            styleEntries += "fontWeight: " + converted
        }
        if (node.hasProp("fill")) {
            losses +=
                DrnLoss(
                    "reactnative.icon.fill",
                    "Icon",
                    "fill",
                    DrnLossSeverity.DECLARED,
                    "variable font axes need a custom icon font",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("grade")) {
            losses +=
                DrnLoss(
                    "reactnative.icon.grade",
                    "Icon",
                    "grade",
                    DrnLossSeverity.DECLARED,
                    "variable font axes need a custom icon font",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("opticalSize")) {
            losses +=
                DrnLoss(
                    "reactnative.icon.opticalSize",
                    "Icon",
                    "opticalSize",
                    DrnLossSeverity.DECLARED,
                    "variable font axes need a custom icon font",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("textDirection")) {
            losses +=
                DrnLoss(
                    "reactnative.icon.textDirection",
                    "Icon",
                    "textDirection",
                    DrnLossSeverity.DECLARED,
                    "variable font axes need a custom icon font",
                    "see the declared loss catalog for the workaround",
                )
        }
        jsxProps += DrnA11y.args(node, ctx, "image")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.icon.children",
                    "Icon",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "icon"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = true && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("material", "cupertino", "outlined", "rounded", "sharp")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("name", "size", "color", "semanticLabel", "opacity", "weight")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("fill", "grade", "opticalSize", "textDirection")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.icon.summary",
                "Icon",
                "component",
                DrnLossSeverity.DECLARED,
                "variable font axes need a custom icon font",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.icon.fill",
                "Icon",
                "fill",
                DrnLossSeverity.DECLARED,
                "variable font axes need a custom icon font",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.icon.grade",
                "Icon",
                "grade",
                DrnLossSeverity.DECLARED,
                "variable font axes need a custom icon font",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.icon.opticalSize",
                "Icon",
                "opticalSize",
                DrnLossSeverity.DECLARED,
                "variable font axes need a custom icon font",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.icon.textDirection",
                "Icon",
                "textDirection",
                DrnLossSeverity.DECLARED,
                "variable font axes need a custom icon font",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Icon owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-icon"),
            "Icon",
            listOf(
                MtProp("variant", MtValue.Text("material")),
                MtProp("name", MtValue.Text("Sample name")),
                MtProp("size", MtValue.Number(16.0)),
                MtProp("color", MtValue.Color(0xFF6750A4L)),
                MtProp("semanticLabel", MtValue.Text("Sample semanticLabel")),
                MtProp("opacity", MtValue.Number(0.5)),
            ),
        )
}

/**
 * Deepening emitter for Divider (content) in this target.
 * Variants: horizontal, vertical, inset. Declared loss: divider semantics need accessibilityRole separator shim
 */
public object DrnDividerEmitter {
    /**
     * Emits Divider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Divider mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "horizontal"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.divider.variant.unknown",
                    "Divider",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "horizontal" -> "horizontal"
                "vertical" -> "vertical"
                "inset" -> "inset"
                else -> "horizontal"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("thickness")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.thickness.clamp",
                        "Divider",
                        "thickness",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            styleEntries += "height: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.color.alpha",
                        "Divider",
                        "color",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("indent")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.indent.clamp",
                        "Divider",
                        "indent",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "marginLeft: " + converted
        }
        node.prop("endIndent")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.endIndent.clamp",
                        "Divider",
                        "endIndent",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "marginRight: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.height.clamp",
                        "Divider",
                        "height",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "marginVertical: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrnLoss(
                        "reactnative.divider.width.clamp",
                        "Divider",
                        "width",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            styleEntries += "width: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "none")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.divider.children",
                    "Divider",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "divider"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = true && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("horizontal", "vertical", "inset")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("thickness", "color", "indent", "endIndent", "height", "width")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.divider.summary",
                "Divider",
                "component",
                DrnLossSeverity.DECLARED,
                "divider semantics need accessibilityRole separator shim",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Divider owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-divider"),
            "Divider",
            listOf(
                MtProp("variant", MtValue.Text("horizontal")),
                MtProp("thickness", MtValue.Number(16.0)),
                MtProp("color", MtValue.Color(0xFF6750A4L)),
                MtProp("indent", MtValue.Number(16.0)),
                MtProp("endIndent", MtValue.Number(16.0)),
                MtProp("height", MtValue.Number(16.0)),
            ),
        )
}

/**
 * Deepening emitter for Progress (content) in this target.
 * Variants: linear, circular, adaptive. Declared loss: determinate progress needs a custom bar view
 */
public object DrnProgressEmitter {
    /**
     * Emits Progress source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Progress mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { ActivityIndicator, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "linear"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.progress.variant.unknown",
                    "Progress",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "ActivityIndicator"
        val variantValue =
            when (variant) {
                "linear" -> "linear"
                "circular" -> "circular"
                "adaptive" -> "adaptive"
                else -> "linear"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        if (node.hasProp("value")) {
            losses +=
                DrnLoss(
                    "reactnative.progress.value",
                    "Progress",
                    "value",
                    DrnLossSeverity.DECLARED,
                    "determinate progress needs a custom bar view",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("min")) {
            losses +=
                DrnLoss(
                    "reactnative.progress.min",
                    "Progress",
                    "min",
                    DrnLossSeverity.DECLARED,
                    "determinate progress needs a custom bar view",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("max")) {
            losses +=
                DrnLoss(
                    "reactnative.progress.max",
                    "Progress",
                    "max",
                    DrnLossSeverity.DECLARED,
                    "determinate progress needs a custom bar view",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("color")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.progress.color.alpha",
                        "Progress",
                        "color",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            jsxProps += "color={" + (converted) + "}"
        }
        if (node.hasProp("background")) {
            losses +=
                DrnLoss(
                    "reactnative.progress.background",
                    "Progress",
                    "background",
                    DrnLossSeverity.DECLARED,
                    "determinate progress needs a custom bar view",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("strokeWidth")) {
            losses +=
                DrnLoss(
                    "reactnative.progress.strokeWidth",
                    "Progress",
                    "strokeWidth",
                    DrnLossSeverity.DECLARED,
                    "determinate progress needs a custom bar view",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("size")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "small" -> {
                        "'small'"
                    }

                    "large" -> {
                        "'large'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.progress.size.unknown",
                                "Progress",
                                "size",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'small'"
                    }
                }
            jsxProps += "size={" + (converted) + "}"
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.progress.label.blank",
                        "Progress",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        node.prop("indeterminate")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            jsxProps += "animating={" + (converted) + "}"
        }
        jsxProps += DrnA11y.args(node, ctx, "progressbar")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.progress.children",
                    "Progress",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "progress"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("linear", "circular", "adaptive")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> = listOf("color", "size", "label", "indeterminate")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("value", "min", "max", "background", "strokeWidth")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.progress.summary",
                "Progress",
                "component",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.progress.value",
                "Progress",
                "value",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.progress.min",
                "Progress",
                "min",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.progress.max",
                "Progress",
                "max",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.progress.background",
                "Progress",
                "background",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "omit or wrap",
            ),
            DrnLoss(
                "reactnative.progress.strokeWidth",
                "Progress",
                "strokeWidth",
                DrnLossSeverity.DECLARED,
                "determinate progress needs a custom bar view",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Progress owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-progress"),
            "Progress",
            listOf(
                MtProp("variant", MtValue.Text("linear")),
                MtProp("value", MtValue.Number(16.0)),
                MtProp("min", MtValue.Number(16.0)),
                MtProp("max", MtValue.Number(16.0)),
                MtProp("color", MtValue.Color(0xFF6750A4L)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
            ),
        )
}

/**
 * Deepening emitter for Avatar (content) in this target.
 * Variants: circle, rounded, square. Declared loss: initials fallback needs a Text sibling when image fails
 */
public object DrnAvatarEmitter {
    /**
     * Emits Avatar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Avatar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { Image, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "circle"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.avatar.variant.unknown",
                    "Avatar",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "Image"
        val variantValue =
            when (variant) {
                "circle" -> "circle"
                "rounded" -> "rounded"
                "square" -> "square"
                else -> "circle"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("src")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            jsxProps += "source={" + ("{ uri: " + converted + " }") + "}"
        }
        node.prop("initials")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.initials.blank",
                        "Avatar",
                        "initials",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "initials={" + (converted) + "}"
        }
        node.prop("radius")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 4.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.radius.clamp",
                        "Avatar",
                        "radius",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(4.0, 256.0)), ctx)
            styleEntries += "width: " + converted + " * 2"
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.background.alpha",
                        "Avatar",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.foreground.alpha",
                        "Avatar",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        node.prop("alt")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.alt.blank",
                        "Avatar",
                        "alt",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            jsxProps += "accessibilityLabel={" + (converted) + "}"
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.borderWidth.clamp",
                        "Avatar",
                        "borderWidth",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            styleEntries += "borderWidth: " + converted
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.avatar.borderColor.alpha",
                        "Avatar",
                        "borderColor",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "borderColor: " + converted
        }
        node.prop("status")?.let { value ->
            val raw =
                DrnValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "online" -> {
                        "'online'"
                    }

                    "away" -> {
                        "'away'"
                    }

                    "offline" -> {
                        "'offline'"
                    }

                    "busy" -> {
                        "'busy'"
                    }

                    else -> {
                        losses +=
                            DrnLoss(
                                "reactnative.avatar.status.unknown",
                                "Avatar",
                                "status",
                                DrnLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'online'"
                    }
                }
            jsxProps += "status={" + (converted) + "}"
        }
        jsxProps += DrnA11y.args(node, ctx, "image")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrnLoss(
                    "reactnative.avatar.children",
                    "Avatar",
                    "children",
                    DrnLossSeverity.DROPPED,
                    "leaf component cannot host children",
                    "move children to a container",
                )
        }
        val styleName = "avatar"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = false && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("circle", "rounded", "square")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("src", "initials", "radius", "background", "foreground", "alt", "borderWidth", "borderColor", "status")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.avatar.summary",
                "Avatar",
                "component",
                DrnLossSeverity.DECLARED,
                "initials fallback needs a Text sibling when image fails",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Avatar owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-avatar"),
            "Avatar",
            listOf(
                MtProp("variant", MtValue.Text("circle")),
                MtProp("src", MtValue.Text("Sample src")),
                MtProp("initials", MtValue.Text("Sample initials")),
                MtProp("radius", MtValue.Number(16.0)),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("foreground", MtValue.Color(0xFF6750A4L)),
            ),
        )
}

/**
 * Deepening emitter for Badge (content) in this target.
 * Variants: count, dot, label. Declared loss: maxCount capping must be computed before render
 */
public object DrnBadgeEmitter {
    /**
     * Emits Badge source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Badge mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrnContext = DrnContext(),
        children: List<String> = emptyList(),
    ): DrnResult {
        val losses = mutableListOf<DrnLoss>()
        val imports = linkedSetOf<String>()
        imports += "import { View, Platform, StyleSheet } from 'react-native';"
        val styleEntries = mutableListOf<String>()
        val jsxProps = mutableListOf<String>()
        var childrenContent = ""
        val variant =
            (
                (
                    node.prop(
                        "variant",
                    ) as? MtValue.Text
                )?.value ?: "count"
            ).lowercase().replace("-", "").replace("_", "")
        if (variant !in variantNames().map { it.lowercase().replace("-", "").replace("_", "") }) {
            losses +=
                DrnLoss(
                    "reactnative.badge.variant.unknown",
                    "Badge",
                    "variant",
                    DrnLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var componentName = "View"
        val variantValue =
            when (variant) {
                "count" -> "count"
                "dot" -> "dot"
                "label" -> "label"
                else -> "count"
            }
        jsxProps += "data-variant={" + DrnValues.stringLiteral(variantValue) + "}"
        when (ctx.options.platform) {
            DrnPlatform.IOS -> jsxProps += "data-platform={'ios'}"
            DrnPlatform.ANDROID -> jsxProps += "data-platform={'android'}"
            DrnPlatform.BOTH -> styleEntries += "...Platform.select({ ios: {}, android: {}, default: {} })"
        }
        val key = DrnKeys.rawKey(node, ctx.options)
        if (key != null) jsxProps += "key={" + DrnValues.stringLiteral(key) + "}"
        node.prop("count")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 9999.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.count.clamp",
                        "Badge",
                        "count",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 9999.0)), ctx)
            childrenContent = converted
        }
        node.prop("label")?.let { value ->
            val converted = DrnValues.text(value, ctx)
            if (DrnValues.rawText(value).isBlank()) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.label.blank",
                        "Badge",
                        "label",
                        DrnLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("background")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.background.alpha",
                        "Badge",
                        "background",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrnValues.color(value, ctx)
            if (DrnValues.alpha(value) < 1.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.foreground.alpha",
                        "Badge",
                        "foreground",
                        DrnLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleEntries += "color: " + converted
        }
        if (node.hasProp("maxCount")) {
            losses +=
                DrnLoss(
                    "reactnative.badge.maxCount",
                    "Badge",
                    "maxCount",
                    DrnLossSeverity.DECLARED,
                    "maxCount capping must be computed before render",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("visible")?.let { value ->
            val converted = DrnValues.bool(value, ctx)
            styleEntries += "opacity: " + converted + " ? 1 : 0"
        }
        node.prop("offsetX")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.offsetX.clamp",
                        "Badge",
                        "offsetX",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            styleEntries += "transform: [{ translateX: " + converted + " }]"
        }
        node.prop("offsetY")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.offsetY.clamp",
                        "Badge",
                        "offsetY",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            styleEntries += "transform: [{ translateY: " + converted + " }]"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrnValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrnLoss(
                        "reactnative.badge.padding.clamp",
                        "Badge",
                        "padding",
                        DrnLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrnValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            styleEntries += "padding: " + converted
        }
        jsxProps += DrnA11y.args(node, ctx, "text")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        val styleName = "badge"
        val styleCode = if (styleEntries.isEmpty()) "" else DrnStyle.styleSheet(mapOf(styleName to styleEntries))
        val code =
            buildString {
                append("<").append(componentName)
                for (prop in jsxProps) append(" ").append(prop)
                if (styleEntries.isNotEmpty()) {
                    if (ctx.options.useStyleSheet) {
                        append(" style={styles.").append(styleName).append("}")
                    } else {
                        append(" style=").append(DrnStyle.inlineStyle(styleEntries))
                    }
                }
                if (childrenContent.isEmpty()) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(componentName)
                        .append(">")
                }
            }
        val isConst = true && !DrnState.hasBinding(node)
        val result = DrnResult(code, styleCode, losses, imports, isConst, needsState(node), key, componentName)
        ctx.record(result)
        return result
    }

    /**
     * Variant names understood by this emitter.
     */
    public fun variantNames(): List<String> = listOf("count", "dot", "label")

    /**
     * Properties mapped directly by this emitter.
     */
    public fun supportedProps(): List<String> =
        listOf("count", "label", "background", "foreground", "visible", "offsetX", "offsetY", "padding")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("maxCount")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrnLoss> =
        listOf(
            DrnLoss(
                "reactnative.badge.summary",
                "Badge",
                "component",
                DrnLossSeverity.DECLARED,
                "maxCount capping must be computed before render",
                "see the loss catalog for per property workarounds",
            ),
            DrnLoss(
                "reactnative.badge.maxCount",
                "Badge",
                "maxCount",
                DrnLossSeverity.DECLARED,
                "maxCount capping must be computed before render",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrnState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Badge owns interactive state"
        } else {
            DrnState.decision(node)
        }

    /**
     * Representative node used by golden tests and previews.
     */
    public fun defaultNode(): MtNode =
        MtNode(
            MtId("sample-badge"),
            "Badge",
            listOf(
                MtProp("variant", MtValue.Text("count")),
                MtProp("count", MtValue.Number(16.0)),
                MtProp("label", MtValue.Text("Sample label")),
                MtProp("background", MtValue.Color(0xFF6750A4L)),
                MtProp("foreground", MtValue.Color(0xFF6750A4L)),
                MtProp("maxCount", MtValue.Number(16.0)),
            ),
            listOf(MtNode(MtId("sample-badge-child"), "Text", listOf(MtProp("text", MtValue.Text("Child"))))),
        )
}
