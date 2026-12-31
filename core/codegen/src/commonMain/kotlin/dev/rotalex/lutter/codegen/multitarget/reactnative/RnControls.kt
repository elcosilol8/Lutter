package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Leaf control emitters for React Native: text, button, image, icon,
 * inputs, toggles, slider, chip, fab, progress, avatar, badge, list
 * item, component instance, conditional and repeat.
 *
 * Text run with typography props and optional line limit.
 */
internal fun rnEmitText(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnJsx.baseAttrs(node, ctx)
    val maxLines =
        RnValue.numberOrNull(
            RnValue.firstProp(node, "maxLines", "numberOfLines"),
        )
    if (maxLines != null) attrs.expr("numberOfLines", RnFormat.number(maxLines.toInt().toDouble()))
    if (RnValue.nodeBool(node, "selectable", false)) attrs.bool("selectable", true)
    RnAccessibility.apply(attrs, node, ctx.params)
    val value = RnValue.firstProp(node, "text", "label", "value")
    val content = RnValue.jsxText(value, ctx.params)
    if (content.isEmpty()) {
        ctx.diagnostic("RN_TEXT_EMPTY", "warning", "Text node ${node.id.value} has no text.", node)
    }
    return RnJsx.textElement("Text", attrs, content, level)
}

/** Pressable button with label and optional leading icon. */
internal fun rnEmitButton(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", RnJsx.pressedStyleExpr(node, ctx))
    val press = ctx.state.pressExpr(node)
    if (press != null) attrs.expr("onPress", press)
    val longPress = ctx.state.pressExpr(node, "onLongPress")
    if (longPress != null) attrs.expr("onLongPress", longPress)
    val enabled = RnValue.nodeBool(node, "enabled", true)
    if (!enabled) attrs.bool("disabled", true)
    RnAccessibility.hitSlopExpr(node)?.let { attrs.expr("hitSlop", it) }
    RnAccessibility.apply(attrs, node, ctx.params, forceRole = "button")
    val parts = mutableListOf<String>()
    val icon = RnValue.nodeText(node, "icon")
    if (icon.isNotEmpty()) {
        parts += rnIconElement(node, ctx, level + 1, icon, 18.0)
    }
    val label = RnValue.firstProp(node, "label", "text", "title")
    if (label != null) {
        val labelAttrs = RnAttrs()
        labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
        parts +=
            RnJsx.textElement(
                "Text",
                labelAttrs,
                RnValue.jsxText(label, ctx.params),
                level + 1,
            )
    }
    val children = RnJsx.children(node, ctx, level + 1)
    if (children.isNotBlank()) parts += children
    if (parts.isEmpty()) {
        ctx.diagnostic(
            "RN_BUTTON_EMPTY",
            "warning",
            "Button node ${node.id.value} has no label, icon or children.",
            node,
        )
        parts += RnJsx.textElement("Text", RnAttrs(), "Button", level + 1)
    }
    return RnJsx.element("Pressable", attrs, parts.joinToString("\n"), level)
}

/** Image from a remote uri, a bundled require, or a binding. */
internal fun rnEmitImage(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    val src = RnValue.firstProp(node, "src", "source", "uri", "url")
    val sourceExpr =
        when (src) {
            is MtValue.Text -> imageSourceExpr(src.value)
            is MtValue.Binding -> RnValue.bindingExpr(src.path, ctx.params)
            is MtValue.TokenRef -> RnValue.tokenExpr(src.name)
            else -> null
        }
    if (sourceExpr == null) {
        ctx.diagnostic(
            "RN_IMAGE_SRC",
            "error",
            "Image node ${node.id.value} has no src prop.",
            node,
        )
        attrs.expr("source", "{ uri: '' }")
    } else {
        attrs.expr("source", sourceExpr)
    }
    val resizeMode = RnValue.nodeText(node, "resizeMode", "contentScale").lowercase()
    val mappedResize =
        when (resizeMode) {
            "cover", "crop" -> "cover"
            "contain", "fit" -> "contain"
            "stretch", "fillbounds" -> "stretch"
            "center" -> "center"
            "repeat" -> "repeat"
            else -> "cover"
        }
    attrs.string("resizeMode", mappedResize)
    RnAccessibility.apply(attrs, node, ctx.params)
    if (RnAccessibility.labelFor(node).isEmpty()) {
        ctx.loss(
            "Image ${node.id.value} has no contentDescription; it is exposed " +
                "to screen readers without a label.",
        )
    }
    return RnJsx.selfClosing("Image", attrs, level)
}

/** Source expression for an image path or uri. */
internal fun imageSourceExpr(src: String): String {
    val trimmed = src.trim()
    return when {
        trimmed.startsWith("http://") ||
            trimmed.startsWith("https://") ||
            trimmed.startsWith("data:") -> {
            "{ uri: " + RnFormat.stringLiteral(trimmed) + " }"
        }

        trimmed.startsWith("./") || trimmed.startsWith("../") -> {
            "require(" + RnFormat.stringLiteral(trimmed) + ")"
        }

        trimmed.contains("/") -> {
            "require(" + RnFormat.stringLiteral("./" + trimmed) + ")"
        }

        else -> {
            "{ uri: " + RnFormat.stringLiteral(trimmed) + " }"
        }
    }
}

/** Vector icon element shared by Icon, Button and Fab. */
internal fun rnIconElement(
    node: MtNode,
    ctx: RnContext,
    level: Int,
    iconName: String,
    defaultSize: Double,
): String {
    ctx.imports.addDefault(RnImports.iconImportPath(ctx.options.iconSet), "Icon")
    val attrs = RnAttrs()
    attrs.string("name", rnIconName(iconName))
    val size = RnValue.nodeNumber(node, "iconSize", RnValue.nodeNumber(node, "size", defaultSize))
    attrs.expr("size", RnFormat.number(size))
    val color = RnValue.colorExpr(node.prop("color"), ctx.params)
    attrs.expr("color", color ?: "theme.colors.onSurface")
    ctx.usesTheme = true
    return RnJsx.selfClosing("Icon", attrs, level)
}

/** Maps editor icon names to Material icon names. */
internal fun rnIconName(raw: String): String {
    val known =
        mapOf(
            "home" to "home",
            "search" to "search",
            "settings" to "settings",
            "person" to "person",
            "profile" to "person",
            "favorite" to "favorite",
            "heart" to "favorite",
            "star" to "star",
            "add" to "add",
            "plus" to "add",
            "close" to "close",
            "check" to "check",
            "delete" to "delete",
            "trash" to "delete",
            "edit" to "edit",
            "arrowback" to "arrow-back",
            "back" to "arrow-back",
            "arrowforward" to "arrow-forward",
            "menu" to "menu",
            "more" to "more-vert",
            "share" to "share",
            "notifications" to "notifications",
            "bell" to "notifications",
            "calendar" to "event",
            "camera" to "photo-camera",
            "image" to "image",
            "play" to "play-arrow",
            "pause" to "pause",
            "stop" to "stop",
            "download" to "download",
            "upload" to "upload",
            "lock" to "lock",
            "visibility" to "visibility",
            "eye" to "visibility",
            "shoppingcart" to "shopping-cart",
            "cart" to "shopping-cart",
        )
    val key =
        raw
            .trim()
            .lowercase()
            .replace(" ", "")
            .replace("_", "")
            .replace("-", "")
    return known[key] ?: RnNames.kebab(raw, "help-outline")
}

/** Standalone icon, pressable when it carries an action. */
internal fun rnEmitIcon(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val icon = RnValue.nodeText(node, "icon", "name", "text").ifEmpty { "help-outline" }
    val element = rnIconElement(node, ctx, level, icon, 24.0)
    val press = ctx.state.pressExpr(node)
    if (press == null) return element
    val attrs = RnAttrs()
    attrs.expr("onPress", press)
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RnAccessibility.apply(attrs, node, ctx.params, forceRole = "button")
    val inner = RnFormat.reindent(element, level + 1)
    return RnJsx.element("Pressable", attrs, inner, level)
}

/** Text input with label, placeholder, keyboard and secure entry. */
internal fun rnEmitTextField(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val parts = mutableListOf<String>()
    val label = RnValue.firstProp(node, "label", "title")
    if (label != null) {
        val labelStyle =
            ctx.auxStyleExpr(
                node,
                "FieldLabel",
                listOf(
                    RnStyleEntry("fontSize", "13"),
                    RnStyleEntry("fontWeight", "'500'"),
                    RnStyleEntry("color", "theme.colors.onSurface"),
                    RnStyleEntry("marginBottom", "6"),
                ),
            )
        val labelAttrs = RnAttrs()
        labelAttrs.exprIf("style", labelStyle)
        parts +=
            RnJsx.textElement(
                "Text",
                labelAttrs,
                RnValue.jsxText(label, ctx.params),
                level + 1,
            )
    }
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    if (variable != null) {
        attrs.expr("value", variable.name)
        attrs.expr("onChangeText", variable.setter)
    }
    val placeholder = RnValue.nodeText(node, "placeholder")
    if (placeholder.isNotEmpty()) attrs.string("placeholder", placeholder)
    attrs.expr("placeholderTextColor", "theme.colors.onSurfaceVariant")
    ctx.usesTheme = true
    val keyboard = RnValue.nodeText(node, "keyboardType", "inputType").lowercase()
    val mappedKeyboard =
        when (keyboard) {
            "email", "emailaddress" -> "email-address"
            "number", "numeric", "int" -> "numeric"
            "decimal" -> "decimal-pad"
            "phone", "telephone" -> "phone-pad"
            "url" -> "url"
            "password" -> "default"
            else -> null
        }
    if (mappedKeyboard != null) attrs.string("keyboardType", mappedKeyboard)
    if (keyboard == "password" ||
        RnValue.nodeBool(node, "secure", false) ||
        RnValue.nodeBool(node, "obscureText", false)
    ) {
        attrs.bool("secureTextEntry", true)
    }
    val autoCapitalize = RnValue.nodeText(node, "autoCapitalize").lowercase()
    if (autoCapitalize in setOf("none", "sentences", "words", "characters")) {
        attrs.string("autoCapitalize", autoCapitalize)
    } else if (keyboard == "email") {
        attrs.string("autoCapitalize", "none")
    }
    if (RnValue.nodeBool(node, "multiline", false)) {
        attrs.bool("multiline", true)
        val lines = RnValue.nodeNumber(node, "lines", 4.0)
        attrs.expr("numberOfLines", RnFormat.number(lines.toInt().toDouble()))
    }
    val maxLength = RnValue.numberOrNull(node.prop("maxLength"))
    if (maxLength != null) {
        attrs.expr("maxLength", RnFormat.number(maxLength.toInt().toDouble()))
    }
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("editable", false)
    val submit = ctx.state.pressExpr(node, "onSubmit")
    if (submit != null) attrs.expr("onSubmitEditing", submit)
    RnAccessibility.apply(attrs, node, ctx.params)
    parts += RnJsx.selfClosing("TextInput", attrs, level + 1)
    val error = RnValue.firstProp(node, "error", "errorText", "supportingText")
    if (error != null) {
        val errorStyle =
            ctx.auxStyleExpr(
                node,
                "Error",
                listOf(
                    RnStyleEntry("fontSize", "12"),
                    RnStyleEntry("color", "theme.colors.error"),
                    RnStyleEntry("marginTop", "4"),
                ),
            )
        val errorAttrs = RnAttrs()
        errorAttrs.exprIf("style", errorStyle)
        errorAttrs.string("accessibilityLiveRegion", "polite")
        parts +=
            RnJsx.textElement(
                "Text",
                errorAttrs,
                RnValue.jsxText(error, ctx.params),
                level + 1,
            )
    }
    if (parts.size == 1) {
        return RnFormat.reindent(parts.single(), level)
    }
    val wrapperAttrs = RnAttrs()
    val wrapperStyle =
        ctx.auxStyleExpr(
            node,
            "Field",
            listOf(RnStyleEntry("alignSelf", "'stretch'")),
        )
    wrapperAttrs.exprIf("style", wrapperStyle)
    return RnJsx.element("View", wrapperAttrs, parts.joinToString("\n"), level)
}

/** Switch with optional label row. */
internal fun rnEmitSwitch(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    if (variable != null) {
        attrs.expr("value", variable.name)
        attrs.expr("onValueChange", variable.setter)
    }
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    val trackColor = RnValue.colorExpr(node.prop("color"), ctx.params)
    if (trackColor != null) {
        attrs.expr("trackColor", "{ false: theme.colors.outline, true: " + trackColor + " }")
        ctx.usesTheme = true
    }
    RnAccessibility.apply(attrs, node, ctx.params, checkedExpr = variable?.name)
    val control = RnJsx.selfClosing("Switch", attrs, level + 1)
    return rnLabelledRow(node, ctx, level, control)
}

/** Checkbox built from a pressable box with a check glyph. */
internal fun rnEmitCheckbox(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val boxStyle =
        ctx.auxStyleExpr(
            node,
            "Box",
            listOf(
                RnStyleEntry("width", "22"),
                RnStyleEntry("height", "22"),
                RnStyleEntry("borderRadius", "4"),
                RnStyleEntry("borderWidth", "2"),
                RnStyleEntry("borderColor", "theme.colors.primary"),
                RnStyleEntry("alignItems", "'center'"),
                RnStyleEntry("justifyContent", "'center'"),
            ),
        )
    val checkedStyle =
        ctx.auxStyleExpr(
            node,
            "BoxChecked",
            listOf(RnStyleEntry("backgroundColor", "theme.colors.primary")),
        )
    val boxAttrs = RnAttrs()
    if (variable != null && boxStyle != null && checkedStyle != null) {
        boxAttrs.expr(
            "style",
            "[" + boxStyle + ", " + variable.name + " && " + checkedStyle + "]",
        )
    } else {
        boxAttrs.exprIf("style", boxStyle)
    }
    val checkAttrs = RnAttrs()
    val checkStyle =
        ctx.auxStyleExpr(
            node,
            "Check",
            listOf(
                RnStyleEntry("color", "theme.colors.onPrimary"),
                RnStyleEntry("fontSize", "14"),
                RnStyleEntry("fontWeight", "'700'"),
            ),
        )
    checkAttrs.exprIf("style", checkStyle)
    val check =
        if (variable != null) {
            RnJsx.pad(level + 3) + "{" + variable.name + " ? (\n" +
                RnJsx.textElement("Text", checkAttrs, "✓", level + 4) + "\n" +
                RnJsx.pad(level + 3) + ") : null}"
        } else {
            RnJsx.textElement("Text", checkAttrs, "✓", level + 3)
        }
    val box = RnJsx.element("View", boxAttrs, check, level + 2)
    val attrs = RnAttrs()
    if (variable != null) {
        attrs.expr("onPress", "() => " + variable.setter + "(!" + variable.name + ")")
    }
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RnAccessibility.apply(attrs, node, ctx.params, checkedExpr = variable?.name)
    val control = RnJsx.element("Pressable", attrs, box, level + 1)
    return rnLabelledRow(node, ctx, level, control)
}

/** Row wrapper pairing a control with its label text. */
internal fun rnLabelledRow(
    node: MtNode,
    ctx: RnContext,
    level: Int,
    control: String,
): String {
    val label = RnValue.firstProp(node, "label", "text", "title")
    if (label == null) return RnFormat.reindent(control, level)
    val rowStyle =
        ctx.auxStyleExpr(
            node,
            "Row",
            listOf(
                RnStyleEntry("flexDirection", "'row'"),
                RnStyleEntry("alignItems", "'center'"),
                RnStyleEntry("gap", "10"),
                RnStyleEntry("minHeight", "44"),
            ),
        )
    val rowAttrs = RnAttrs()
    rowAttrs.exprIf("style", rowStyle)
    val labelAttrs = RnAttrs()
    labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
    val labelElement =
        RnJsx.textElement(
            "Text",
            labelAttrs,
            RnValue.jsxText(label, ctx.params),
            level + 1,
        )
    val labelFirst = RnValue.nodeBool(node, "labelFirst", false)
    val inner =
        if (labelFirst) {
            labelElement + "\n" + control
        } else {
            control + "\n" + labelElement
        }
    return RnJsx.element("View", rowAttrs, inner, level)
}

/** Community slider with range, step and tint colors. */
internal fun rnEmitSlider(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val min = RnValue.nodeNumber(node, "min", 0.0)
    val max = RnValue.nodeNumber(node, "max", 100.0)
    if (max <= min) {
        ctx.diagnostic(
            "RN_SLIDER_RANGE",
            "error",
            "Slider ${node.id.value} has max <= min; generated range may be invalid.",
            node,
        )
    }
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    attrs.expr("minimumValue", RnFormat.number(min))
    attrs.expr("maximumValue", RnFormat.number(max))
    val step = RnValue.numberOrNull(node.prop("step"))
    if (step != null && step > 0.0) attrs.expr("step", RnFormat.number(step))
    if (variable != null) {
        attrs.expr("value", variable.name)
        attrs.expr("onValueChange", variable.setter)
    }
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    val tint = RnValue.colorExpr(node.prop("color"), ctx.params) ?: "theme.colors.primary"
    attrs.expr("minimumTrackTintColor", tint)
    attrs.expr("maximumTrackTintColor", "theme.colors.surfaceVariant")
    attrs.expr("thumbTintColor", tint)
    ctx.usesTheme = true
    RnAccessibility.apply(attrs, node, ctx.params, valueCurrentExpr = variable?.name)
    ctx.loss(
        "Slider ${node.id.value} uses @react-native-community/slider, an " +
            "extra native dependency not bundled with React Native core.",
    )
    val control = RnJsx.selfClosing("Slider", attrs, level + 1)
    return rnLabelledRow(node, ctx, level, control)
}

/** Selectable chip. */
internal fun rnEmitChip(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RnAttrs()
    val baseStyle = RnJsx.pressedStyleExpr(node, ctx)
    val selectedStyle =
        ctx.auxStyleExpr(
            node,
            "Selected",
            listOf(RnStyleEntry("backgroundColor", "theme.colors.primaryContainer")),
        )
    if (variable != null && selectedStyle != null) {
        attrs.expr(
            "style",
            "({ pressed }) => [" + (ctx.styleExpr(node) ?: "undefined") +
                ", " + variable.name + " && " + selectedStyle +
                ", pressed && { opacity: 0.75 }]",
        )
    } else {
        attrs.exprIf("style", baseStyle)
    }
    val press = ctx.state.pressExpr(node)
    when {
        press != null -> {
            attrs.expr("onPress", press)
        }

        variable != null -> {
            attrs.expr(
                "onPress",
                "() => " + variable.setter + "(!" + variable.name + ")",
            )
        }
    }
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RnAccessibility.apply(attrs, node, ctx.params, checkedExpr = variable?.name)
    val parts = mutableListOf<String>()
    val icon = RnValue.nodeText(node, "icon")
    if (icon.isNotEmpty()) parts += rnIconElement(node, ctx, level + 1, icon, 16.0)
    val label = RnValue.firstProp(node, "label", "text", "title")
    if (label != null) {
        val labelAttrs = RnAttrs()
        labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
        parts +=
            RnJsx.textElement(
                "Text",
                labelAttrs,
                RnValue.jsxText(label, ctx.params),
                level + 1,
            )
    }
    val children = RnJsx.children(node, ctx, level + 1)
    if (children.isNotBlank()) parts += children
    return RnJsx.element("Pressable", attrs, parts.joinToString("\n"), level)
}

/** Floating action button anchored to a corner. */
internal fun rnEmitFab(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", RnJsx.pressedStyleExpr(node, ctx))
    val press = ctx.state.pressExpr(node)
    if (press != null) attrs.expr("onPress", press)
    if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RnAccessibility.apply(attrs, node, ctx.params, forceRole = "button")
    val icon = RnValue.nodeText(node, "icon")
    val label = RnValue.firstProp(node, "label", "text")
    val parts = mutableListOf<String>()
    if (icon.isNotEmpty()) {
        parts += rnIconElement(node, ctx, level + 1, icon, 24.0)
    } else if (label != null) {
        val labelAttrs = RnAttrs()
        labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
        parts +=
            RnJsx.textElement(
                "Text",
                labelAttrs,
                RnValue.jsxText(label, ctx.params),
                level + 1,
            )
    } else {
        parts += rnIconElement(node, ctx, level + 1, "add", 24.0)
    }
    ctx.loss(
        "Fab ${node.id.value} is absolutely positioned inside its parent; " +
            "it does not float above navigation chrome like a platform FAB.",
    )
    return RnJsx.element("Pressable", attrs, parts.joinToString("\n"), level)
}

/** Fixed-size spacer. */
internal fun rnEmitSpacer(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    attrs.string("importantForAccessibility", "no-hide-descendants")
    attrs.string("testID", RnNames.testId(node.id.value))
    return RnJsx.selfClosing("View", attrs, level)
}

/** Hairline divider. */
internal fun rnEmitDivider(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    RnAccessibility.apply(attrs, node, ctx.params)
    val margin = RnValue.numberOrNull(node.prop("margin"))
    if (margin != null) {
        ctx.loss(
            "Divider ${node.id.value} margin applies on all sides in " +
                "React Native; inset dividers need a wrapping View.",
        )
    }
    return RnJsx.selfClosing("View", attrs, level)
}

/** Determinate progress bar or indeterminate spinner. */
internal fun rnEmitProgress(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val indeterminate =
        RnValue.nodeBool(node, "indeterminate", false) ||
            (node.prop("value") == null && node.prop("progress") == null)
    if (indeterminate) {
        val attrs = RnAttrs()
        attrs.exprIf("style", ctx.styleExpr(node))
        val color =
            RnValue.colorExpr(node.prop("color"), ctx.params)
                ?: "theme.colors.primary"
        attrs.expr("color", color)
        ctx.usesTheme = true
        val size = RnValue.nodeText(node, "size").lowercase()
        attrs.string("size", if (size == "large") "large" else "small")
        RnAccessibility.apply(attrs, node, ctx.params)
        return RnJsx.selfClosing("ActivityIndicator", attrs, level)
    }
    val min = RnValue.nodeNumber(node, "min", 0.0)
    val max = RnValue.nodeNumber(node, "max", 1.0)
    val value = RnValue.firstProp(node, "value", "progress")
    val valueExpr = value?.let { RnValue.expr(it, ctx.params) } ?: "0"
    val percentExpr =
        "Math.max(0, Math.min(100, ((" + valueExpr + " - " +
            RnFormat.number(min) + ") / " + RnFormat.number(max - min) + ") * 100))"
    val fillStyle =
        ctx.auxStyleExpr(
            node,
            "Fill",
            listOf(
                RnStyleEntry("height", "'100%'"),
                RnStyleEntry("borderRadius", "2"),
                RnStyleEntry(
                    "backgroundColor",
                    RnValue.colorExpr(node.prop("color"), ctx.params) ?: "theme.colors.primary",
                ),
            ),
        )
    ctx.usesTheme = true
    val fillAttrs = RnAttrs()
    fillAttrs.expr(
        "style",
        "[" + (fillStyle ?: "undefined") + ", { width: `\$" + "{" + percentExpr + "}%` }]",
    )
    val fill = RnJsx.selfClosing("View", fillAttrs, level + 1)
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    RnAccessibility.apply(attrs, node, ctx.params, valueCurrentExpr = valueExpr)
    return RnJsx.element("View", attrs, fill, level)
}

/** Circular avatar with image or initials fallback. */
internal fun rnEmitAvatar(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val src = RnValue.firstProp(node, "src", "source", "uri")
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    RnAccessibility.apply(attrs, node, ctx.params)
    if (src != null) {
        val sourceExpr =
            when (src) {
                is MtValue.Text -> imageSourceExpr(src.value)
                is MtValue.Binding -> RnValue.bindingExpr(src.path, ctx.params)
                else -> RnValue.expr(src, ctx.params)
            }
        val imageStyle =
            ctx.auxStyleExpr(
                node,
                "Image",
                listOf(RnStyleEntry("width", "'100%'"), RnStyleEntry("height", "'100%'")),
            )
        val imageAttrs = RnAttrs()
        imageAttrs.exprIf("style", imageStyle)
        imageAttrs.expr("source", sourceExpr)
        imageAttrs.string("resizeMode", "cover")
        val image = RnJsx.selfClosing("Image", imageAttrs, level + 1)
        return RnJsx.element("View", attrs, image, level)
    }
    val name = RnValue.nodeText(node, "label", "text", "name")
    val initials = avatarInitials(name)
    val initialsStyle =
        ctx.auxStyleExpr(
            node,
            "Initials",
            listOf(
                RnStyleEntry("color", "theme.colors.onPrimary"),
                RnStyleEntry("fontWeight", "'600'"),
            ),
        )
    ctx.usesTheme = true
    val backgroundAttrs = RnAttrs()
    val backgroundStyle =
        ctx.auxStyleExpr(
            node,
            "Background",
            listOf(RnStyleEntry("backgroundColor", "theme.colors.primary")),
        )
    backgroundAttrs.expr(
        "style",
        "[" + (ctx.styleExpr(node) ?: "undefined") + ", " +
            (backgroundStyle ?: "undefined") + "]",
    )
    RnAccessibility.apply(backgroundAttrs, node, ctx.params)
    val textAttrs = RnAttrs()
    textAttrs.exprIf("style", initialsStyle)
    val inner =
        RnJsx.textElement(
            "Text",
            textAttrs,
            RnFormat.escapeJsxText(initials),
            level + 1,
        )
    return RnJsx.element("View", backgroundAttrs, inner, level)
}

/** Up to two initials from a display name. */
internal fun avatarInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "?"
    return words.take(2).joinToString("") { it.first().uppercase() }
}

/** Small count or status badge. */
internal fun rnEmitBadge(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val attrs = RnAttrs()
    attrs.exprIf("style", ctx.styleExpr(node))
    RnAccessibility.apply(attrs, node, ctx.params)
    val value = RnValue.firstProp(node, "text", "label", "value", "count")
    val max = RnValue.nodeNumber(node, "max", 99.0).toInt()
    val content =
        when (value) {
            is MtValue.Number -> {
                val count = value.value.toInt()
                if (count > max) max.toString() + "+" else count.toString()
            }

            else -> {
                RnValue.jsxText(value, ctx.params)
            }
        }
    val labelAttrs = RnAttrs()
    labelAttrs.exprIf("style", ctx.labelStyleExpr(node))
    val inner = RnJsx.textElement("Text", labelAttrs, content, level + 1)
    return RnJsx.element("View", attrs, inner, level)
}

/** List row with leading, title, subtitle and trailing slots. */
internal fun rnEmitListItem(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val press = ctx.state.pressExpr(node)
    val parts = mutableListOf<String>()
    if (RnJsx.hasSlot(node, "leading")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "leading")
    }
    val icon = RnValue.nodeText(node, "icon")
    if (icon.isNotEmpty() && !RnJsx.hasSlot(node, "leading")) {
        parts += rnIconElement(node, ctx, level + 1, icon, 24.0)
    }
    val title = RnValue.firstProp(node, "title", "label", "text")
    val subtitle = RnValue.firstProp(node, "subtitle", "description")
    if (title != null || subtitle != null) {
        val textStyle =
            ctx.auxStyleExpr(
                node,
                "Texts",
                listOf(RnStyleEntry("flex", "1"), RnStyleEntry("gap", "2")),
            )
        val textAttrs = RnAttrs()
        textAttrs.exprIf("style", textStyle)
        val textParts = mutableListOf<String>()
        if (title != null) {
            val titleStyle =
                ctx.auxStyleExpr(
                    node,
                    "Title",
                    listOf(
                        RnStyleEntry("fontSize", "16"),
                        RnStyleEntry("color", "theme.colors.onSurface"),
                    ),
                )
            val titleAttrs = RnAttrs()
            titleAttrs.exprIf("style", titleStyle)
            titleAttrs.expr("numberOfLines", "1")
            textParts +=
                RnJsx.textElement(
                    "Text",
                    titleAttrs,
                    RnValue.jsxText(title, ctx.params),
                    level + 2,
                )
        }
        if (subtitle != null) {
            val subtitleStyle =
                ctx.auxStyleExpr(
                    node,
                    "Subtitle",
                    listOf(
                        RnStyleEntry("fontSize", "13"),
                        RnStyleEntry("color", "theme.colors.onSurfaceVariant"),
                    ),
                )
            val subtitleAttrs = RnAttrs()
            subtitleAttrs.exprIf("style", subtitleStyle)
            subtitleAttrs.expr("numberOfLines", "2")
            textParts +=
                RnJsx.textElement(
                    "Text",
                    subtitleAttrs,
                    RnValue.jsxText(subtitle, ctx.params),
                    level + 2,
                )
        }
        ctx.usesTheme = true
        parts += RnJsx.element("View", textAttrs, textParts.joinToString("\n"), level + 1)
    }
    val unslotted = RnJsx.childrenExcept(node, ctx, level + 1, setOf("leading", "trailing"))
    if (unslotted.isNotBlank() && title == null) parts += unslotted
    if (RnJsx.hasSlot(node, "trailing")) {
        parts += RnJsx.children(node, ctx, level + 1, slot = "trailing")
    }
    val inner = parts.filter { it.isNotBlank() }.joinToString("\n")
    return if (press != null) {
        val attrs = RnAttrs()
        attrs.exprIf("style", RnJsx.pressedStyleExpr(node, ctx))
        attrs.expr("onPress", press)
        if (!RnValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
        RnAccessibility.apply(attrs, node, ctx.params, forceRole = "button")
        RnJsx.element("Pressable", attrs, inner, level)
    } else {
        val attrs = RnJsx.baseAttrs(node, ctx)
        RnAccessibility.apply(attrs, node, ctx.params)
        RnJsx.element("View", attrs, inner, level)
    }
}

/** Instance of a reusable component with prop forwarding. */
internal fun rnEmitComponentInstance(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val rawName = RnValue.nodeText(node, "component", "name", "text")
    if (rawName.isEmpty()) {
        ctx.diagnostic(
            "RN_COMPONENT_NAME",
            "error",
            "ComponentInstance ${node.id.value} has no component prop.",
            node,
        )
        val attrs = RnJsx.baseAttrs(node, ctx)
        return RnJsx.element(
            "View",
            attrs,
            RnJsx.children(node, ctx, level + 1),
            level,
        )
    }
    val componentName = RnNames.pascal(rawName)
    val known = ctx.document.components.any { RnNames.pascal(it.name) == componentName }
    if (!known) {
        ctx.diagnostic(
            "RN_COMPONENT_UNKNOWN",
            "warning",
            "ComponentInstance ${node.id.value} references unknown component '$rawName'.",
            node,
        )
        ctx.loss(
            "Component '$rawName' is not defined in the document; the import " +
                "in generated code will not resolve until it is created.",
        )
    }
    val attrs = RnAttrs()
    for (prop in node.props) {
        if (prop.name in setOf("component", "name", "visible")) continue
        val attrName =
            if (prop.name == "onClick") {
                val action = RnValue.textOrNull(prop.value)
                if (action != null) RnNames.callbackProp(action) else "onPress"
            } else {
                RnNames.identifier(prop.name)
            }
        val value =
            if (prop.name == "onClick" && prop.value is MtValue.Text) {
                ctx.state.handlerFor((prop.value as MtValue.Text).value)
            } else {
                RnValue.expr(prop.value, ctx.params)
            }
        attrs.expr(attrName, value)
    }
    val children = RnJsx.children(node, ctx, level + 1)
    return if (children.isBlank()) {
        RnJsx.selfClosing(componentName, attrs, level)
    } else {
        RnJsx.element(componentName, attrs, children, level)
    }
}

/** Conditional branch rendering. */
internal fun rnEmitConditional(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val condition = ctx.state.conditionExpr(node)
    val thenChildren = node.children.filter { it.slot == "then" || it.slot == null }
    val elseChildren = node.children.filter { it.slot == "else" }
    val thenJsx = thenChildren.joinToString("\n") { rnEmitNode(it, ctx, level + 1) }
    val pad = RnJsx.pad(level)
    return if (elseChildren.isEmpty()) {
        val inner =
            if (thenChildren.size == 1) {
                RnFormat.reindent(thenJsx, level + 1)
            } else {
                RnJsx.pad(level + 1) + "<>\n" +
                    thenChildren.joinToString("\n") { rnEmitNode(it, ctx, level + 2) } +
                    "\n" + RnJsx.pad(level + 1) + "</>"
            }
        pad + "{" + condition + " ? (\n" + inner + "\n" + pad + ") : null}"
    } else {
        val elseJsx = elseChildren.joinToString("\n") { rnEmitNode(it, ctx, level + 1) }
        val thenInner =
            if (thenChildren.size == 1) {
                RnFormat.reindent(thenJsx, level + 1)
            } else {
                RnJsx.pad(level + 1) + "<>\n" +
                    thenChildren.joinToString("\n") { rnEmitNode(it, ctx, level + 2) } +
                    "\n" + RnJsx.pad(level + 1) + "</>"
            }
        val elseInner =
            if (elseChildren.size == 1) {
                RnFormat.reindent(elseJsx, level + 1)
            } else {
                RnJsx.pad(level + 1) + "<>\n" +
                    elseChildren.joinToString("\n") { rnEmitNode(it, ctx, level + 2) } +
                    "\n" + RnJsx.pad(level + 1) + "</>"
            }
        pad + "{" + condition + " ? (\n" + thenInner + "\n" + pad + ") : (\n" +
            elseInner + "\n" + pad + ")}"
    }
}

/** Repeat rendering through Array.map with keyed fragments. */
internal fun rnEmitRepeat(
    node: MtNode,
    ctx: RnContext,
    level: Int,
): String {
    val items = ctx.state.itemsExpr(node)
    val item = ctx.state.itemName(node)
    val key = ctx.state.keyExpr(node)
    val pad = RnJsx.pad(level)
    if (node.children.isEmpty()) {
        ctx.diagnostic(
            "RN_REPEAT_EMPTY",
            "warning",
            "Repeat ${node.id.value} has no template children.",
            node,
        )
        return pad + "{null}"
    }
    val template = node.children.joinToString("\n") { rnEmitNode(it, ctx, level + 2) }
    val builder = StringBuilder()
    builder
        .append(pad)
        .append("{")
        .append(items)
        .append(".map((")
        .append(item)
        .append(", index) => (\n")
    builder
        .append(RnJsx.pad(level + 1))
        .append("<Fragment key={")
        .append(key)
        .append("}>\n")
    builder.append(template).append("\n")
    builder.append(RnJsx.pad(level + 1)).append("</Fragment>\n")
    builder.append(pad).append("))}")
    return builder.toString()
}
