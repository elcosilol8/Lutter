package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Text (content) in this target.
 * Variants: display, headline, title, body, label, caption. Declared loss: selectable text needs SelectableText
 * widget swap
 */
public object DfTextEmitter {
    /**
     * Emits Text source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Text mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.text.variant.unknown",
                    "Text",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Text"
        val variantStyle =
            when (variant) {
                "display" -> "displayLarge"
                "headline" -> "headlineMedium"
                "title" -> "titleMedium"
                "body" -> "bodyMedium"
                "label" -> "labelSmall"
                "caption" -> "bodySmall"
                else -> "displayLarge"
            }
        styleParts += "fontSize: " + DfTheme.typeStyle(variantStyle).size
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("text")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.text.text.blank",
                        "Text",
                        "text",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            positional = converted
        }
        node.prop("fontSize")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 8.0 || numeric > 96.0) {
                losses +=
                    DfLoss(
                        "flutter.text.fontSize.clamp",
                        "Text",
                        "fontSize",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(8.0, 96.0)), ctx)
            styleParts += "fontSize: " + converted
        }
        node.prop("fontWeight")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "normal" -> {
                        "FontWeight.normal"
                    }

                    "medium" -> {
                        "FontWeight.w500"
                    }

                    "semibold" -> {
                        "FontWeight.w600"
                    }

                    "bold" -> {
                        "FontWeight.bold"
                    }

                    "black" -> {
                        "FontWeight.w900"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.text.fontWeight.unknown",
                                "Text",
                                "fontWeight",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "FontWeight.normal"
                    }
                }
            styleParts += "fontWeight: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.text.color.alpha",
                        "Text",
                        "color",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            styleParts += "color: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "TextAlign.start"
                    }

                    "center" -> {
                        "TextAlign.center"
                    }

                    "end" -> {
                        "TextAlign.end"
                    }

                    "justify" -> {
                        "TextAlign.justify"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.text.alignment.unknown",
                                "Text",
                                "alignment",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "TextAlign.start"
                    }
                }
            args += "textAlign: " + converted
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DfLoss(
                        "flutter.text.maxLines.clamp",
                        "Text",
                        "maxLines",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            args += "maxLines: " + converted + ".toInt()"
        }
        node.prop("overflow")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "clip" -> {
                        "TextOverflow.clip"
                    }

                    "ellipsis" -> {
                        "TextOverflow.ellipsis"
                    }

                    "fade" -> {
                        "TextOverflow.fade"
                    }

                    "visible" -> {
                        "TextOverflow.visible"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.text.overflow.unknown",
                                "Text",
                                "overflow",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "TextOverflow.clip"
                    }
                }
            args += "overflow: " + converted
        }
        if (node.hasProp("selectable")) {
            losses +=
                DfLoss(
                    "flutter.text.selectable",
                    "Text",
                    "selectable",
                    DfLossSeverity.DECLARED,
                    "selectable text needs SelectableText widget swap",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("lineHeight")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.8 || numeric > 3.0) {
                losses +=
                    DfLoss(
                        "flutter.text.lineHeight.clamp",
                        "Text",
                        "lineHeight",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.8, 3.0)), ctx)
            styleParts += "height: " + converted
        }
        node.prop("letterSpacing")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < -2.0 || numeric > 16.0) {
                losses +=
                    DfLoss(
                        "flutter.text.letterSpacing.clamp",
                        "Text",
                        "letterSpacing",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(-2.0, 16.0)), ctx)
            styleParts += "letterSpacing: " + converted
        }
        node.prop("italic")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            styleParts += "fontStyle: " + converted + " ? FontStyle.italic : FontStyle.normal"
        }
        node.prop("decoration")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "TextDecoration.none"
                    }

                    "underline" -> {
                        "TextDecoration.underline"
                    }

                    "linethrough" -> {
                        "TextDecoration.lineThrough"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.text.decoration.unknown",
                                "Text",
                                "decoration",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "TextDecoration.none"
                    }
                }
            styleParts += "decoration: " + converted
        }
        args += DfA11y.args(node, ctx, "text")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.text.children",
                    "Text",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
            "lineHeight",
            "letterSpacing",
            "italic",
            "decoration",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("selectable")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.text.summary",
                "Text",
                "component",
                DfLossSeverity.DECLARED,
                "selectable text needs SelectableText widget swap",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.text.selectable",
                "Text",
                "selectable",
                DfLossSeverity.DECLARED,
                "selectable text needs SelectableText widget swap",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Text owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: cover, contain, fill, fitWidth, fitHeight, none. Declared loss: borderRadius needs ClipRRect wrapper
 */
public object DfImageEmitter {
    /**
     * Emits Image source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Image mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.image.variant.unknown",
                    "Image",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Image.network"
        val variantValue =
            when (variant) {
                "cover" -> "BoxFit.cover"
                "contain" -> "BoxFit.contain"
                "fill" -> "BoxFit.fill"
                "fitwidth" -> "BoxFit.fitWidth"
                "fitheight" -> "BoxFit.fitHeight"
                "none" -> "BoxFit.none"
                else -> "BoxFit.cover"
            }
        args += "fit: " + variantValue
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("src")?.let { value ->
            val converted = DfValues.text(value, ctx)
            positional = converted
        }
        node.prop("alt")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.image.alt.blank",
                        "Image",
                        "alt",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "semanticLabel: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.image.width.clamp",
                        "Image",
                        "width",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "width: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.image.height.clamp",
                        "Image",
                        "height",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "height: " + converted
        }
        if (node.hasProp("borderRadius")) {
            losses +=
                DfLoss(
                    "flutter.image.borderRadius",
                    "Image",
                    "borderRadius",
                    DfLossSeverity.DECLARED,
                    "borderRadius needs ClipRRect wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("opacity")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DfLoss(
                        "flutter.image.opacity.clamp",
                        "Image",
                        "opacity",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            args += "opacity: AlwaysStoppedAnimation(" + converted + ")"
        }
        node.prop("loading")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "eager" -> {
                        "null"
                    }

                    "lazy" -> {
                        "defaultLoadingBuilder"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.image.loading.unknown",
                                "Image",
                                "loading",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "null"
                    }
                }
            args += "loadingBuilder: " + converted
        }
        node.prop("placeholder")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.image.placeholder.blank",
                        "Image",
                        "placeholder",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "errorBuilder: (c, e, s) => Image.network(" + converted + ")"
        }
        node.prop("tint")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.image.tint.alpha",
                        "Image",
                        "tint",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "color: " + converted
        }
        node.prop("repeat")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "norepeat" -> {
                        "ImageRepeat.noRepeat"
                    }

                    "repeat" -> {
                        "ImageRepeat.repeat"
                    }

                    "repeatx" -> {
                        "ImageRepeat.repeatX"
                    }

                    "repeaty" -> {
                        "ImageRepeat.repeatY"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.image.repeat.unknown",
                                "Image",
                                "repeat",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "ImageRepeat.noRepeat"
                    }
                }
            args += "repeat: " + converted
        }
        args += DfA11y.args(node, ctx, "img")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.image.children",
                    "Image",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
        listOf("src", "alt", "width", "height", "opacity", "loading", "placeholder", "tint", "repeat")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("borderRadius")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.image.summary",
                "Image",
                "component",
                DfLossSeverity.DECLARED,
                "borderRadius needs ClipRRect wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.image.borderRadius",
                "Image",
                "borderRadius",
                DfLossSeverity.DECLARED,
                "borderRadius needs ClipRRect wrapper",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Image owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: material, cupertino, outlined, rounded, sharp. Declared loss: icon opacity needs Opacity wrapper
 */
public object DfIconEmitter {
    /**
     * Emits Icon source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Icon mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.icon.variant.unknown",
                    "Icon",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "Icon"
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("name")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.icon.name.blank",
                        "Icon",
                        "name",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "Icons." + converted
        }
        node.prop("size")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 8.0 || numeric > 128.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.size.clamp",
                        "Icon",
                        "size",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(8.0, 128.0)), ctx)
            args += "size: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.color.alpha",
                        "Icon",
                        "color",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "color: " + converted
        }
        node.prop("semanticLabel")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "semanticLabel: " + converted
        }
        if (node.hasProp("opacity")) {
            losses +=
                DfLoss(
                    "flutter.icon.opacity",
                    "Icon",
                    "opacity",
                    DfLossSeverity.DECLARED,
                    "icon opacity needs Opacity wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("weight")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 100.0 || numeric > 900.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.weight.clamp",
                        "Icon",
                        "weight",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(100.0, 900.0)), ctx)
            args += "weight: " + converted
        }
        node.prop("fill")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.fill.clamp",
                        "Icon",
                        "fill",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            args += "fill: " + converted
        }
        node.prop("grade")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < -50.0 || numeric > 200.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.grade.clamp",
                        "Icon",
                        "grade",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(-50.0, 200.0)), ctx)
            args += "grade: " + converted
        }
        node.prop("opticalSize")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 20.0 || numeric > 48.0) {
                losses +=
                    DfLoss(
                        "flutter.icon.opticalSize.clamp",
                        "Icon",
                        "opticalSize",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(20.0, 48.0)), ctx)
            args += "opticalSize: " + converted
        }
        node.prop("textDirection")?.let { value ->
            val raw =
                DfValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "ltr" -> {
                        "TextDirection.ltr"
                    }

                    "rtl" -> {
                        "TextDirection.rtl"
                    }

                    else -> {
                        losses +=
                            DfLoss(
                                "flutter.icon.textDirection.unknown",
                                "Icon",
                                "textDirection",
                                DfLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "TextDirection.ltr"
                    }
                }
            args += "textDirection: " + converted
        }
        args += DfA11y.args(node, ctx, "img")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.icon.children",
                    "Icon",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun supportedProps(): List<String> =
        listOf("name", "size", "color", "semanticLabel", "weight", "fill", "grade", "opticalSize", "textDirection")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("opacity")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.icon.summary",
                "Icon",
                "component",
                DfLossSeverity.DECLARED,
                "icon opacity needs Opacity wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.icon.opacity",
                "Icon",
                "opacity",
                DfLossSeverity.DECLARED,
                "icon opacity needs Opacity wrapper",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Icon owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: horizontal, vertical, inset. Declared loss: vertical divider width only applies in a Row
 */
public object DfDividerEmitter {
    /**
     * Emits Divider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Divider mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.divider.variant.unknown",
                    "Divider",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "horizontal" -> "Divider"
                "vertical" -> "VerticalDivider"
                "inset" -> "Divider"
                else -> "Divider"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("thickness")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.thickness.clamp",
                        "Divider",
                        "thickness",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            args += "thickness: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.color.alpha",
                        "Divider",
                        "color",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "color: " + converted
        }
        node.prop("indent")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.indent.clamp",
                        "Divider",
                        "indent",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "indent: " + converted
        }
        node.prop("endIndent")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.endIndent.clamp",
                        "Divider",
                        "endIndent",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "endIndent: " + converted
        }
        node.prop("height")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.height.clamp",
                        "Divider",
                        "height",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "height: " + converted
        }
        node.prop("width")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DfLoss(
                        "flutter.divider.width.clamp",
                        "Divider",
                        "width",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            args += "width: " + converted
        }
        args += DfA11y.args(node, ctx, "separator")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.divider.children",
                    "Divider",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.divider.summary",
                "Divider",
                "component",
                DfLossSeverity.DECLARED,
                "vertical divider width only applies in a Row",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Divider owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: linear, circular, adaptive. Declared loss: min and max must be normalized to 0..1 before emission
 */
public object DfProgressEmitter {
    /**
     * Emits Progress source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Progress mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.progress.variant.unknown",
                    "Progress",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "linear" -> "LinearProgressIndicator"
                "circular" -> "CircularProgressIndicator"
                "adaptive" -> "CircularProgressIndicator.adaptive"
                else -> "LinearProgressIndicator"
            }
        if (ctx.options.design == DfDesign.CUPERTINO) widget = "CupertinoActivityIndicator"
        if (ctx.options.design == DfDesign.ADAPTIVE && variant == "linear") {
            losses +=
                DfLoss(
                    "flutter.progress.adaptive",
                    "Progress",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "adaptive design resolves at runtime",
                    "verify both platforms",
                )
        }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("value")?.let { value ->
            val converted = DfValues.number(value, ctx)
            args += "value: " + converted
        }
        if (node.hasProp("min")) {
            losses +=
                DfLoss(
                    "flutter.progress.min",
                    "Progress",
                    "min",
                    DfLossSeverity.DECLARED,
                    "min and max must be normalized to 0..1 before emission",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("max")) {
            losses +=
                DfLoss(
                    "flutter.progress.max",
                    "Progress",
                    "max",
                    DfLossSeverity.DECLARED,
                    "min and max must be normalized to 0..1 before emission",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("color")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.progress.color.alpha",
                        "Progress",
                        "color",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "color: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.progress.background.alpha",
                        "Progress",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("strokeWidth")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DfLoss(
                        "flutter.progress.strokeWidth.clamp",
                        "Progress",
                        "strokeWidth",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            args += "strokeWidth: " + converted
        }
        if (node.hasProp("size")) {
            losses +=
                DfLoss(
                    "flutter.progress.size",
                    "Progress",
                    "size",
                    DfLossSeverity.DECLARED,
                    "min and max must be normalized to 0..1 before emission",
                    "see the declared loss catalog for the workaround",
                )
        }
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.progress.label.blank",
                        "Progress",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "semanticsLabel: " + converted
        }
        node.prop("indeterminate")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "value: " + converted + " ? null : value"
        }
        args += DfA11y.args(node, ctx, "progressbar")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.progress.children",
                    "Progress",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun supportedProps(): List<String> =
        listOf("value", "color", "background", "strokeWidth", "label", "indeterminate")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("min", "max", "size")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.progress.summary",
                "Progress",
                "component",
                DfLossSeverity.DECLARED,
                "min and max must be normalized to 0..1 before emission",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.progress.min",
                "Progress",
                "min",
                DfLossSeverity.DECLARED,
                "min and max must be normalized to 0..1 before emission",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.progress.max",
                "Progress",
                "max",
                DfLossSeverity.DECLARED,
                "min and max must be normalized to 0..1 before emission",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.progress.size",
                "Progress",
                "size",
                DfLossSeverity.DECLARED,
                "min and max must be normalized to 0..1 before emission",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Progress owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: circle, rounded, square. Declared loss: status dot and border need a Stack wrapper
 */
public object DfAvatarEmitter {
    /**
     * Emits Avatar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Avatar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.avatar.variant.unknown",
                    "Avatar",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget = "CircleAvatar"
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("src")?.let { value ->
            val converted = DfValues.text(value, ctx)
            args += "backgroundImage: NetworkImage(" + converted + ")"
        }
        node.prop("initials")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.avatar.initials.blank",
                        "Avatar",
                        "initials",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "child: Text(" + converted + ")"
        }
        node.prop("radius")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 4.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.avatar.radius.clamp",
                        "Avatar",
                        "radius",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(4.0, 256.0)), ctx)
            args += "radius: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.avatar.background.alpha",
                        "Avatar",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.avatar.foreground.alpha",
                        "Avatar",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "foregroundColor: " + converted
        }
        if (node.hasProp("alt")) {
            losses +=
                DfLoss(
                    "flutter.avatar.alt",
                    "Avatar",
                    "alt",
                    DfLossSeverity.DECLARED,
                    "status dot and border need a Stack wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderWidth")) {
            losses +=
                DfLoss(
                    "flutter.avatar.borderWidth",
                    "Avatar",
                    "borderWidth",
                    DfLossSeverity.DECLARED,
                    "status dot and border need a Stack wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("borderColor")) {
            losses +=
                DfLoss(
                    "flutter.avatar.borderColor",
                    "Avatar",
                    "borderColor",
                    DfLossSeverity.DECLARED,
                    "status dot and border need a Stack wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        if (node.hasProp("status")) {
            losses +=
                DfLoss(
                    "flutter.avatar.status",
                    "Avatar",
                    "status",
                    DfLossSeverity.DECLARED,
                    "status dot and border need a Stack wrapper",
                    "see the declared loss catalog for the workaround",
                )
        }
        args += DfA11y.args(node, ctx, "img")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty()) {
            losses +=
                DfLoss(
                    "flutter.avatar.children",
                    "Avatar",
                    "children",
                    DfLossSeverity.DROPPED,
                    "leaf widget cannot host children",
                    "move children to a container",
                )
        }
        val isConst =
            ctx.options.emitConst && false && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
    public fun supportedProps(): List<String> = listOf("src", "initials", "radius", "background", "foreground")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf("alt", "borderWidth", "borderColor", "status")

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.avatar.summary",
                "Avatar",
                "component",
                DfLossSeverity.DECLARED,
                "status dot and border need a Stack wrapper",
                "see the loss catalog for per property workarounds",
            ),
            DfLoss(
                "flutter.avatar.alt",
                "Avatar",
                "alt",
                DfLossSeverity.DECLARED,
                "status dot and border need a Stack wrapper",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.avatar.borderWidth",
                "Avatar",
                "borderWidth",
                DfLossSeverity.DECLARED,
                "status dot and border need a Stack wrapper",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.avatar.borderColor",
                "Avatar",
                "borderColor",
                DfLossSeverity.DECLARED,
                "status dot and border need a Stack wrapper",
                "omit or wrap",
            ),
            DfLoss(
                "flutter.avatar.status",
                "Avatar",
                "status",
                DfLossSeverity.DECLARED,
                "status dot and border need a Stack wrapper",
                "omit or wrap",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Avatar owns interactive state"
        } else {
            DfState.decision(node)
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
 * Variants: count, dot, label. Declared loss: offset X and Y combine into a single Offset
 */
public object DfBadgeEmitter {
    /**
     * Emits Badge source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Badge mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DfContext = DfContext(),
        children: List<String> = emptyList(),
    ): DfResult {
        val losses = mutableListOf<DfLoss>()
        val imports = linkedSetOf<String>()
        imports += "package:flutter/material.dart"
        if (ctx.options.design != DfDesign.MATERIAL) imports += "package:flutter/cupertino.dart"
        val args = mutableListOf<String>()
        val styleParts = mutableListOf<String>()
        val decorationParts = mutableListOf<String>()
        var positional: String? = null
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
                DfLoss(
                    "flutter.badge.variant.unknown",
                    "Badge",
                    "variant",
                    DfLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var widget =
            when (variant) {
                "count" -> "Badge.count"
                "dot" -> "Badge"
                "label" -> "Badge"
                else -> "Badge"
            }
        val key = DfKeys.rawKey(node, ctx.options)
        if (key != null) args += "key: ValueKey(" + DfValues.stringLiteral(key) + ")"
        node.prop("count")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 9999.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.count.clamp",
                        "Badge",
                        "count",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 9999.0)), ctx)
            args += "count: " + converted + ".toInt()"
        }
        node.prop("label")?.let { value ->
            val converted = DfValues.text(value, ctx)
            if (DfValues.rawText(value).isBlank()) {
                losses +=
                    DfLoss(
                        "flutter.badge.label.blank",
                        "Badge",
                        "label",
                        DfLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            args += "label: Text(" + converted + ")"
        }
        node.prop("background")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.background.alpha",
                        "Badge",
                        "background",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "backgroundColor: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DfValues.color(value, ctx)
            if (DfValues.alpha(value) < 1.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.foreground.alpha",
                        "Badge",
                        "foreground",
                        DfLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            args += "textColor: " + converted
        }
        node.prop("maxCount")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 1.0 || numeric > 9999.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.maxCount.clamp",
                        "Badge",
                        "maxCount",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(1.0, 9999.0)), ctx)
            args += "maxCount: " + converted + ".toInt()"
        }
        node.prop("visible")?.let { value ->
            val converted = DfValues.bool(value, ctx)
            args += "isLabelVisible: " + converted
        }
        node.prop("offsetX")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.offsetX.clamp",
                        "Badge",
                        "offsetX",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            args += "offset: Offset(" + converted + ", 0)"
        }
        node.prop("offsetY")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.offsetY.clamp",
                        "Badge",
                        "offsetY",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            args += "offset: Offset(0, " + converted + ")"
        }
        node.prop("padding")?.let { value ->
            val numeric = DfValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DfLoss(
                        "flutter.badge.padding.clamp",
                        "Badge",
                        "padding",
                        DfLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DfValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            args += "padding: EdgeInsets.all(" + converted + ")"
        }
        args += DfA11y.args(node, ctx, "status")
        if (styleParts.isNotEmpty()) args += "style: TextStyle(" + styleParts.joinToString(", ") + ")"
        if (decorationParts.isNotEmpty()) {
            args +=
                "decoration: InputDecoration(" + decorationParts.joinToString(", ") + ")"
        }
        if (children.isNotEmpty() && args.none { it.startsWith("child:") }) {
            args += "child: " + children.first()
        }
        if (children.size > 1) {
            losses +=
                DfLoss(
                    "flutter.badge.children.many",
                    "Badge",
                    "children",
                    DfLossSeverity.APPROXIMATED,
                    "single child slot received several children",
                    "wrap extras in a Column",
                )
        }
        val isConst =
            ctx.options.emitConst && true && DfConst.isConstNode(node) && positional?.contains("state.") != true
        val code =
            buildString {
                if (isConst) append("const ")
                append(widget).append("(\n")
                positional?.let { append("  ").append(it).append(",\n") }
                for (arg in args) append("  ").append(arg).append(",\n")
                append(")")
            }
        val result = DfResult(code, "", losses, imports, isConst, needsState(node), key, widget)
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
        listOf("count", "label", "background", "foreground", "maxCount", "visible", "offsetX", "offsetY", "padding")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DfLoss> =
        listOf(
            DfLoss(
                "flutter.badge.summary",
                "Badge",
                "component",
                DfLossSeverity.DECLARED,
                "offset X and Y combine into a single Offset",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DfState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Badge owns interactive state"
        } else {
            DfState.decision(node)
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
