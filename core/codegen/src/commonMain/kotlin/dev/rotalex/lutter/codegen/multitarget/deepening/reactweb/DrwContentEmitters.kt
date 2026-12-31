package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Deepening emitter for Text (content) in this target.
 * Variants: display, headline, title, body, label, caption. Declared loss: line clamp needs display -webkit-box
 * companion rules
 */
public object DrwTextEmitter {
    /**
     * Emits Text source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Text mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Text.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.text.variant.unknown",
                    "Text",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "p"
        val variantValue =
            when (variant) {
                "display" -> "2rem"
                "headline" -> "1.5rem"
                "title" -> "1.125rem"
                "body" -> "1rem"
                "label" -> "0.75rem"
                "caption" -> "0.8125rem"
                else -> "2rem"
            }
        if (ctx.options.semantic) {
            tag =
                when (variant) {
                    "display" -> "h1"
                    "headline" -> "h2"
                    "title" -> "h3"
                    "label", "caption" -> "span"
                    else -> "p"
                }
        }
        declarations += "font-size: " + variantValue
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("text")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.text.text.blank",
                        "Text",
                        "text",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("fontSize")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 8.0 || numeric > 96.0) {
                losses +=
                    DrwLoss(
                        "reactweb.text.fontSize.clamp",
                        "Text",
                        "fontSize",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(8.0, 96.0)), ctx)
            declarations += "font-size: " + converted + "px"
        }
        node.prop("fontWeight")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "normal" -> {
                        "400"
                    }

                    "medium" -> {
                        "500"
                    }

                    "semibold" -> {
                        "600"
                    }

                    "bold" -> {
                        "700"
                    }

                    "black" -> {
                        "900"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.text.fontWeight.unknown",
                                "Text",
                                "fontWeight",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "400"
                    }
                }
            declarations += "font-weight: " + converted
        }
        node.prop("color")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.text.color.alpha",
                        "Text",
                        "color",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("alignment")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "start" -> {
                        "start"
                    }

                    "center" -> {
                        "center"
                    }

                    "end" -> {
                        "end"
                    }

                    "justify" -> {
                        "justify"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.text.alignment.unknown",
                                "Text",
                                "alignment",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "start"
                    }
                }
            declarations += "text-align: " + converted
        }
        node.prop("maxLines")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 100.0) {
                losses +=
                    DrwLoss(
                        "reactweb.text.maxLines.clamp",
                        "Text",
                        "maxLines",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 100.0)), ctx)
            declarations += "-webkit-line-clamp: " + converted
        }
        node.prop("overflow")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "clip" -> {
                        "clip"
                    }

                    "ellipsis" -> {
                        "ellipsis"
                    }

                    "fade" -> {
                        "clip"
                    }

                    "visible" -> {
                        "visible"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.text.overflow.unknown",
                                "Text",
                                "overflow",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "clip"
                    }
                }
            declarations += "text-overflow: " + converted
        }
        node.prop("selectable")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "user-select: text" else "user-select: none"
        }
        node.prop("lineHeight")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.8 || numeric > 3.0) {
                losses +=
                    DrwLoss(
                        "reactweb.text.lineHeight.clamp",
                        "Text",
                        "lineHeight",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.8, 3.0)), ctx)
            declarations += "line-height: " + converted
        }
        node.prop("letterSpacing")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < -2.0 || numeric > 16.0) {
                losses +=
                    DrwLoss(
                        "reactweb.text.letterSpacing.clamp",
                        "Text",
                        "letterSpacing",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(-2.0, 16.0)), ctx)
            declarations += "letter-spacing: " + converted + "px"
        }
        node.prop("italic")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "font-style: italic" else "font-style: normal"
        }
        node.prop("decoration")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "none" -> {
                        "none"
                    }

                    "underline" -> {
                        "underline"
                    }

                    "linethrough" -> {
                        "line-through"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.text.decoration.unknown",
                                "Text",
                                "decoration",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "none"
                    }
                }
            declarations += "text-decoration: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "text")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.text.children",
                    "Text",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Text", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Text", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Text", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.text.summary",
                "Text",
                "component",
                DrwLossSeverity.DECLARED,
                "line clamp needs display -webkit-box companion rules",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Text owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: cover, contain, fill, fitWidth, fitHeight, none. Declared loss: tint via drop-shadow filter is approximate
 */
public object DrwImageEmitter {
    /**
     * Emits Image source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Image mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Image.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.image.variant.unknown",
                    "Image",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "img"
        val variantValue =
            when (variant) {
                "cover" -> "cover"
                "contain" -> "contain"
                "fill" -> "fill"
                "fitwidth" -> "cover"
                "fitheight" -> "contain"
                "none" -> "none"
                else -> "cover"
            }
        declarations += "object-fit: " + variantValue
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("src")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "src={" + (converted) + "}"
        }
        node.prop("alt")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.image.alt.blank",
                        "Image",
                        "alt",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "alt={" + (converted) + "}"
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.image.width.clamp",
                        "Image",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            attrs += "width={" + (converted) + "}"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.image.height.clamp",
                        "Image",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            attrs += "height={" + (converted) + "}"
        }
        node.prop("borderRadius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.image.borderRadius.clamp",
                        "Image",
                        "borderRadius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 999.0)), ctx)
            declarations += "border-radius: " + converted + "px"
        }
        node.prop("opacity")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.image.opacity.clamp",
                        "Image",
                        "opacity",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            declarations += "opacity: " + converted
        }
        node.prop("loading")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "eager" -> {
                        "'eager'"
                    }

                    "lazy" -> {
                        "'lazy'"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.image.loading.unknown",
                                "Image",
                                "loading",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'eager'"
                    }
                }
            attrs += "loading={" + (converted) + "}"
        }
        node.prop("placeholder")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.image.placeholder.blank",
                        "Image",
                        "placeholder",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "data-placeholder={" + (converted) + "}"
        }
        node.prop("tint")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.image.tint.alpha",
                        "Image",
                        "tint",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "filter: drop-shadow(0 0 0 " + converted + ")"
        }
        node.prop("repeat")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "norepeat" -> {
                        "no-repeat"
                    }

                    "repeat" -> {
                        "repeat"
                    }

                    "repeatx" -> {
                        "repeat-x"
                    }

                    "repeaty" -> {
                        "repeat-y"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.image.repeat.unknown",
                                "Image",
                                "repeat",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "no-repeat"
                    }
                }
            declarations += "background-repeat: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "img")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.image.children",
                    "Image",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Image", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Image", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Image", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf("src", "alt", "width", "height", "borderRadius", "opacity", "loading", "placeholder", "tint", "repeat")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.image.summary",
                "Image",
                "component",
                DrwLossSeverity.DECLARED,
                "tint via drop-shadow filter is approximate",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Image owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: material, cupertino, outlined, rounded, sharp. Declared loss: icon font must be loaded by the host page
 */
public object DrwIconEmitter {
    /**
     * Emits Icon source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Icon mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Icon.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.icon.variant.unknown",
                    "Icon",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "span"
        val variantValue =
            when (variant) {
                "material" -> "material-icons"
                "cupertino" -> "cupertino"
                "outlined" -> "material-icons-outlined"
                "rounded" -> "material-icons-round"
                "sharp" -> "material-icons-sharp"
                else -> "material-icons"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("name")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.name.blank",
                        "Icon",
                        "name",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("size")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 8.0 || numeric > 128.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.size.clamp",
                        "Icon",
                        "size",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(8.0, 128.0)), ctx)
            declarations += "font-size: " + converted + "px"
        }
        node.prop("color")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.color.alpha",
                        "Icon",
                        "color",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("semanticLabel")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("opacity")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.opacity.clamp",
                        "Icon",
                        "opacity",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            declarations += "opacity: " + converted
        }
        node.prop("weight")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 100.0 || numeric > 900.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.weight.clamp",
                        "Icon",
                        "weight",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(100.0, 900.0)), ctx)
            declarations += "font-variation-settings: 'wght' " + converted
        }
        node.prop("fill")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.fill.clamp",
                        "Icon",
                        "fill",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 1.0)), ctx)
            declarations += "font-variation-settings: 'FILL' " + converted
        }
        node.prop("grade")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < -50.0 || numeric > 200.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.grade.clamp",
                        "Icon",
                        "grade",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(-50.0, 200.0)), ctx)
            declarations += "font-variation-settings: 'GRAD' " + converted
        }
        node.prop("opticalSize")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 20.0 || numeric > 48.0) {
                losses +=
                    DrwLoss(
                        "reactweb.icon.opticalSize.clamp",
                        "Icon",
                        "opticalSize",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(20.0, 48.0)), ctx)
            declarations += "font-variation-settings: 'opsz' " + converted
        }
        node.prop("textDirection")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "ltr" -> {
                        "ltr"
                    }

                    "rtl" -> {
                        "rtl"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.icon.textDirection.unknown",
                                "Icon",
                                "textDirection",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "ltr"
                    }
                }
            declarations += "direction: " + converted
        }
        attrs += DrwA11y.args(node, ctx, "img")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.icon.children",
                    "Icon",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Icon", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Icon", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Icon", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf(
            "name",
            "size",
            "color",
            "semanticLabel",
            "opacity",
            "weight",
            "fill",
            "grade",
            "opticalSize",
            "textDirection",
        )

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.icon.summary",
                "Icon",
                "component",
                DrwLossSeverity.DECLARED,
                "icon font must be loaded by the host page",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Icon owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: horizontal, vertical, inset. Declared loss: hr styling resets vary by browser
 */
public object DrwDividerEmitter {
    /**
     * Emits Divider source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Divider mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Divider.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.divider.variant.unknown",
                    "Divider",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "hr"
        val variantValue =
            when (variant) {
                "horizontal" -> "horizontal"
                "vertical" -> "vertical"
                "inset" -> "inset"
                else -> "horizontal"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("thickness")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 24.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.thickness.clamp",
                        "Divider",
                        "thickness",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 24.0)), ctx)
            declarations += "border-top-width: " + converted + "px"
        }
        node.prop("color")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.color.alpha",
                        "Divider",
                        "color",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-top-color: " + converted
        }
        node.prop("indent")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.indent.clamp",
                        "Divider",
                        "indent",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "margin-inline-start: " + converted + "px"
        }
        node.prop("endIndent")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.endIndent.clamp",
                        "Divider",
                        "endIndent",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "margin-inline-end: " + converted + "px"
        }
        node.prop("height")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.height.clamp",
                        "Divider",
                        "height",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "margin-block: " + converted + "px"
        }
        node.prop("width")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 4096.0) {
                losses +=
                    DrwLoss(
                        "reactweb.divider.width.clamp",
                        "Divider",
                        "width",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 4096.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "separator")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.divider.children",
                    "Divider",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Divider", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Divider", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Divider", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.divider.summary",
                "Divider",
                "component",
                DrwLossSeverity.DECLARED,
                "hr styling resets vary by browser",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Divider owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: linear, circular, adaptive. Declared loss: circular progress needs SVG, progress element is linear
 */
public object DrwProgressEmitter {
    /**
     * Emits Progress source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Progress mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy ==
            DrwStyleStrategy.CSS_MODULE
        ) {
            imports += "import styles from './Progress.module.css';"
        }
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.progress.variant.unknown",
                    "Progress",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "progress"
        val variantValue =
            when (variant) {
                "linear" -> "linear"
                "circular" -> "circular"
                "adaptive" -> "adaptive"
                else -> "linear"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("value")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            attrs += "value={" + (converted) + "}"
        }
        node.prop("min")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            attrs += "min={" + (converted) + "}"
        }
        node.prop("max")?.let { value ->
            val converted = DrwValues.number(value, ctx)
            attrs += "max={" + (converted) + "}"
        }
        node.prop("color")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.progress.color.alpha",
                        "Progress",
                        "color",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "accent-color: " + converted
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.progress.background.alpha",
                        "Progress",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("strokeWidth")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrwLoss(
                        "reactweb.progress.strokeWidth.clamp",
                        "Progress",
                        "strokeWidth",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            declarations += "height: " + converted + "px"
        }
        node.prop("size")?.let { value ->
            val raw =
                DrwValues
                    .rawText(value)
                    .lowercase()
                    .replace("-", "")
                    .replace("_", "")
            val converted =
                when (raw) {
                    "small" -> {
                        "24px"
                    }

                    "large" -> {
                        "48px"
                    }

                    else -> {
                        losses +=
                            DrwLoss(
                                "reactweb.progress.size.unknown",
                                "Progress",
                                "size",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "24px"
                    }
                }
            declarations += "width: " + converted
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.progress.label.blank",
                        "Progress",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "aria-label={" + (converted) + "}"
        }
        node.prop("indeterminate")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            attrs += "data-indeterminate={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "progressbar")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.progress.children",
                    "Progress",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Progress", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Progress", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Progress", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
        listOf("value", "min", "max", "color", "background", "strokeWidth", "size", "label", "indeterminate")

    /**
     * Properties declared as losses by this emitter.
     */
    public fun lostProps(): List<String> = listOf()

    /**
     * Declared losses for this component in this target.
     */
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.progress.summary",
                "Progress",
                "component",
                DrwLossSeverity.DECLARED,
                "circular progress needs SVG, progress element is linear",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Progress owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: circle, rounded, square. Declared loss: initials fallback needs a span when src is absent
 */
public object DrwAvatarEmitter {
    /**
     * Emits Avatar source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Avatar mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Avatar.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.avatar.variant.unknown",
                    "Avatar",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "img"
        val variantValue =
            when (variant) {
                "circle" -> "50%"
                "rounded" -> "12px"
                "square" -> "0"
                else -> "50%"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("src")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            attrs += "src={" + (converted) + "}"
        }
        node.prop("initials")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.initials.blank",
                        "Avatar",
                        "initials",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "data-initials={" + (converted) + "}"
        }
        node.prop("radius")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 4.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.radius.clamp",
                        "Avatar",
                        "radius",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(4.0, 256.0)), ctx)
            declarations += "width: " + converted + "px"
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.background.alpha",
                        "Avatar",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.foreground.alpha",
                        "Avatar",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("alt")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.alt.blank",
                        "Avatar",
                        "alt",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            attrs += "alt={" + (converted) + "}"
        }
        node.prop("borderWidth")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 32.0) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.borderWidth.clamp",
                        "Avatar",
                        "borderWidth",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 32.0)), ctx)
            declarations += "border-width: " + converted + "px"
        }
        node.prop("borderColor")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.avatar.borderColor.alpha",
                        "Avatar",
                        "borderColor",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "border-color: " + converted
        }
        node.prop("status")?.let { value ->
            val raw =
                DrwValues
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
                            DrwLoss(
                                "reactweb.avatar.status.unknown",
                                "Avatar",
                                "status",
                                DrwLossSeverity.APPROXIMATED,
                                "unknown variant value",
                                "fall back to the first declared value",
                            )
                        "'online'"
                    }
                }
            attrs += "data-status={" + (converted) + "}"
        }
        attrs += DrwA11y.args(node, ctx, "img")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            losses +=
                DrwLoss(
                    "reactweb.avatar.children",
                    "Avatar",
                    "children",
                    DrwLossSeverity.DROPPED,
                    "void or leaf element cannot host children",
                    "move children to a container",
                )
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Avatar", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Avatar", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Avatar", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = false && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.avatar.summary",
                "Avatar",
                "component",
                DrwLossSeverity.DECLARED,
                "initials fallback needs a span when src is absent",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Avatar owns interactive state"
        } else {
            DrwState.decision(node)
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
 * Variants: count, dot, label. Declared loss: badge positioning needs a relative parent
 */
public object DrwBadgeEmitter {
    /**
     * Emits Badge source text. Children arrive pre-emitted so nesting,
     * keys and state decisions stay with the caller and this emitter
     * owns only the Badge mapping itself.
     */
    public fun emit(
        node: MtNode,
        ctx: DrwContext = DrwContext(),
        children: List<String> = emptyList(),
    ): DrwResult {
        val losses = mutableListOf<DrwLoss>()
        val imports = linkedSetOf<String>()
        if (ctx.options.strategy == DrwStyleStrategy.CSS_MODULE) imports += "import styles from './Badge.module.css';"
        val declarations = mutableListOf<String>()
        val attrs = mutableListOf<String>()
        var childrenContent = ""
        var componentName = ""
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
                DrwLoss(
                    "reactweb.badge.variant.unknown",
                    "Badge",
                    "variant",
                    DrwLossSeverity.APPROXIMATED,
                    "unknown variant",
                    "fall back to the default variant",
                )
        }
        var tag = "span"
        val variantValue =
            when (variant) {
                "count" -> "count"
                "dot" -> "dot"
                "label" -> "label"
                else -> "count"
            }
        attrs += "data-variant={" + DrwValues.stringLiteral(variantValue) + "}"
        val key = DrwKeys.rawKey(node, ctx.options)
        if (key != null) attrs += "key={" + DrwValues.stringLiteral(key) + "}"
        node.prop("count")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 9999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.count.clamp",
                        "Badge",
                        "count",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 9999.0)), ctx)
            childrenContent = converted
        }
        node.prop("label")?.let { value ->
            val converted = DrwValues.text(value, ctx)
            if (DrwValues.rawText(value).isBlank()) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.label.blank",
                        "Badge",
                        "label",
                        DrwLossSeverity.APPROXIMATED,
                        "blank text harms accessibility",
                        "supply a meaningful label",
                    )
            }
            childrenContent = converted
        }
        node.prop("background")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.background.alpha",
                        "Badge",
                        "background",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "background-color: " + converted
        }
        node.prop("foreground")?.let { value ->
            val converted = DrwValues.color(value, ctx).trim('\'')
            if (DrwValues.alpha(value) < 1.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.foreground.alpha",
                        "Badge",
                        "foreground",
                        DrwLossSeverity.APPROXIMATED,
                        "translucent color may composite differently",
                        "verify against the design background",
                    )
            }
            declarations += "color: " + converted
        }
        node.prop("maxCount")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 1.0 || numeric > 9999.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.maxCount.clamp",
                        "Badge",
                        "maxCount",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(1.0, 9999.0)), ctx)
            attrs += "data-max={" + (converted) + "}"
        }
        node.prop("visible")?.let { value ->
            val converted = DrwValues.bool(value, ctx)
            declarations += if (converted == "true") "visibility: visible" else "visibility: hidden"
        }
        node.prop("offsetX")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.offsetX.clamp",
                        "Badge",
                        "offsetX",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            declarations += "transform: translateX(" + converted + "px)"
        }
        node.prop("offsetY")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < -256.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.offsetY.clamp",
                        "Badge",
                        "offsetY",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(-256.0, 256.0)), ctx)
            declarations += "transform: translateY(" + converted + "px)"
        }
        node.prop("padding")?.let { value ->
            val numeric = DrwValues.numberValue(value)
            if (numeric < 0.0 || numeric > 256.0) {
                losses +=
                    DrwLoss(
                        "reactweb.badge.padding.clamp",
                        "Badge",
                        "padding",
                        DrwLossSeverity.APPROXIMATED,
                        "value outside the supported range",
                        "clamp to the supported range",
                    )
            }
            val converted = DrwValues.number(MtValue.Number(numeric.coerceIn(0.0, 256.0)), ctx)
            declarations += "padding: " + converted + "px"
        }
        attrs += DrwA11y.args(node, ctx, "status")
        if (children.isNotEmpty() && childrenContent.isEmpty()) {
            childrenContent = children.joinToString("\n")
        }
        if (componentName.isNotEmpty()) tag = componentName
        val styleCode = if (declarations.isEmpty()) "" else DrwStyle.render("Badge", declarations, ctx)
        val code =
            buildString {
                append("<").append(tag)
                for (attr in attrs) append(" ").append(attr)
                DrwStyle.classAttribute("Badge", ctx)?.let { if (declarations.isNotEmpty()) append(" ").append(it) }
                if (ctx.options.strategy == DrwStyleStrategy.INLINE && declarations.isNotEmpty()) {
                    append(" style=").append(DrwStyle.render("Badge", declarations, ctx))
                }
                if (childrenContent.isEmpty() && tag in setOf("img", "input", "hr", "br")) {
                    append(" />")
                } else {
                    append(">")
                        .append(childrenContent)
                        .append("</")
                        .append(tag)
                        .append(">")
                }
            }
        val isConst = true && !DrwState.hasBinding(node)
        val result = DrwResult(code, styleCode, losses, imports, isConst, needsState(node), key, tag)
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
    public fun declaredLosses(): List<DrwLoss> =
        listOf(
            DrwLoss(
                "reactweb.badge.summary",
                "Badge",
                "component",
                DrwLossSeverity.DECLARED,
                "badge positioning needs a relative parent",
                "see the loss catalog for per property workarounds",
            ),
        )

    /**
     * Whether this component needs state or hooks for the given node.
     */
    public fun needsState(node: MtNode): Boolean = false || DrwState.needsState(node)

    /**
     * Explanation of the state decision for the given node.
     */
    public fun stateDecision(node: MtNode): String =
        if (false) {
            "stateful: Badge owns interactive state"
        } else {
            DrwState.decision(node)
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
