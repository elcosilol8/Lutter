package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Leaf control emitters for React web with native form elements:
 * button, img, labelled inputs, switch, checkbox, range, progress,
 * avatar, badge, list item, component instance, conditional, repeat.
 *
 * Text as a heading or paragraph based on variant and size.
 */
internal fun rwEmitText(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val value = RwValue.firstProp(node, "text", "label", "value")
    val content = RwValue.jsxText(value, ctx.params)
    if (content.isEmpty()) {
        ctx.diagnostic("RW_TEXT_EMPTY", "warning", "Text node ${node.id.value} has no text.", node)
    }
    return RwJsx.textElement(
        RwAccessibility.headingElement(node),
        attrs,
        content,
        level,
    )
}

/** Button, or a router Link when it carries a route. */
internal fun rwEmitButton(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val route = RwValue.nodeText(node, "route", "href")
    val label = RwValue.firstProp(node, "label", "text", "title")
    val parts = mutableListOf<String>()
    val icon = RwValue.nodeText(node, "icon")
    if (icon.isNotEmpty()) parts += rwIconElement(node, ctx, level + 1, icon)
    if (label != null) {
        parts += RwJsx.pad(level + 1) + RwValue.jsxText(label, ctx.params)
    }
    val children = RwJsx.children(node, ctx, level + 1)
    if (children.isNotBlank()) parts += children
    if (parts.isEmpty()) {
        ctx.diagnostic(
            "RW_BUTTON_EMPTY",
            "warning",
            "Button node ${node.id.value} has no label, icon or children.",
            node,
        )
        parts += RwJsx.pad(level + 1) + "Button"
    }
    val inner = parts.joinToString("\n")
    if (route.isNotEmpty()) {
        ctx.imports.add("react-router-dom", "Link")
        val attrs = RwJsx.baseAttrs(node, ctx)
        attrs.string("to", if (route.startsWith("/")) route else "/$route")
        RwAccessibility.apply(attrs, node)
        return RwJsx.element("Link", attrs, inner, level)
    }
    val attrs = RwJsx.baseAttrs(node, ctx)
    val submit = RwValue.nodeBool(node, "submit", false)
    attrs.string("type", if (submit) "submit" else "button")
    val press = ctx.state.pressExpr(node)
    if (press != null) attrs.expr("onClick", press)
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RwAccessibility.apply(attrs, node)
    return RwJsx.element("button", attrs, inner, level)
}

/** Image with alt text, lazy loading and responsive sizing. */
internal fun rwEmitImage(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    val src = RwValue.firstProp(node, "src", "source", "uri", "url")
    when (src) {
        is MtValue.Text -> {
            attrs.string("src", src.value)
        }

        is MtValue.Binding -> {
            attrs.expr("src", RwValue.bindingExpr(src.path, ctx.params))
        }

        is MtValue.TokenRef -> {
            attrs.string("src", RwValue.tokenCss(src.name))
        }

        else -> {
            ctx.diagnostic(
                "RW_IMAGE_SRC",
                "error",
                "Image node ${node.id.value} has no src prop.",
                node,
            )
            attrs.string("src", "")
        }
    }
    val alt = RwAccessibility.altFor(node)
    attrs.string("alt", alt)
    if (alt.isEmpty() && !RwValue.nodeBool(node, "decorative", false)) {
        ctx.loss(
            "Image ${node.id.value} has no alt text; screen readers will " +
                "skip it or announce the file name.",
        )
    }
    val width = RwValue.numberOrNull(node.prop("width"))
    val height = RwValue.numberOrNull(node.prop("height"))
    if (width != null) attrs.expr("width", RwFormat.number(width.toInt().toDouble()))
    if (height != null) attrs.expr("height", RwFormat.number(height.toInt().toDouble()))
    attrs.string(
        "loading",
        if (RwValue.nodeBool(node, "eager", false)) "eager" else "lazy",
    )
    attrs.string("decoding", "async")
    RwAccessibility.apply(attrs, node)
    return RwJsx.selfClosing("img", attrs, level)
}

/** Icon glyph span; decorative when a label sits beside it. */
internal fun rwIconElement(
    node: MtNode,
    ctx: RwContext,
    level: Int,
    iconName: String,
): String {
    val attrs = RwAttrs()
    attrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "icon",
            listOf(
                RwCssDecl("display", "inline-flex"),
                RwCssDecl("align-items", "center"),
                RwCssDecl("justify-content", "center"),
                RwCssDecl("flex", "none"),
            ),
        ),
    )
    attrs.string("data-icon", RwNames.kebab(iconName, "icon"))
    attrs.bool("aria-hidden", true)
    ctx.loss(
        "Icon '$iconName' on ${node.id.value} renders as a data-icon span; " +
            "wire an SVG icon set to replace the placeholder glyph.",
    )
    return RwJsx.textElement(
        "span",
        attrs,
        RwFormat.escapeJsxText(rwIconGlyph(iconName)),
        level,
    )
}

/** Placeholder glyph per common icon name. */
internal fun rwIconGlyph(raw: String): String {
    val key =
        raw
            .trim()
            .lowercase()
            .replace(" ", "")
            .replace("_", "")
            .replace("-", "")
    return when (key) {
        "home" -> "⌂"
        "search" -> "⌕"
        "settings", "gear" -> "⚙"
        "person", "profile", "user" -> "◉"
        "favorite", "heart" -> "♥"
        "star" -> "★"
        "add", "plus" -> "+"
        "close" -> "×"
        "check" -> "✓"
        "delete", "trash" -> "🗑"
        "edit", "pencil" -> "✎"
        "arrowback", "back" -> "←"
        "arrowforward", "forward" -> "→"
        "menu" -> "☰"
        "more" -> "⋯"
        "share" -> "↗"
        "notifications", "bell" -> "🔔"
        "calendar" -> "📅"
        "camera" -> "📷"
        "play" -> "▶"
        "pause" -> "⏸"
        "download" -> "↓"
        "upload" -> "↑"
        "lock" -> "🔒"
        else -> "◆"
    }
}

/** Standalone icon, a button when it carries an action. */
internal fun rwEmitIcon(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val icon = RwValue.nodeText(node, "icon", "name", "text").ifEmpty { "help" }
    val press = ctx.state.pressExpr(node)
    if (press == null) {
        val attrs = RwJsx.baseAttrs(node, ctx)
        RwAccessibility.apply(attrs, node)
        attrs.string("data-icon", RwNames.kebab(icon, "icon"))
        return RwJsx.textElement(
            "span",
            attrs,
            RwFormat.escapeJsxText(rwIconGlyph(icon)),
            level,
        )
    }
    val attrs = RwAttrs()
    attrs.string("type", "button")
    attrs.expr("onClick", press)
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    attrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "icon-button",
            listOf(
                RwCssDecl("display", "inline-flex"),
                RwCssDecl("align-items", "center"),
                RwCssDecl("justify-content", "center"),
                RwCssDecl("width", "44px"),
                RwCssDecl("height", "44px"),
                RwCssDecl("background", "none"),
                RwCssDecl("border", "none"),
                RwCssDecl("border-radius", "50%"),
                RwCssDecl("cursor", "pointer"),
                RwCssDecl("color", "inherit"),
                RwCssDecl("font", "inherit"),
            ),
        ),
    )
    RwAccessibility.apply(attrs, node)
    val inner = rwIconElement(node, ctx, level + 1, icon)
    return RwJsx.element("button", attrs, inner, level)
}

/** Labelled text input or textarea with error description. */
internal fun rwEmitTextField(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val domId = RwNames.domId(node.id.value)
    val parts = mutableListOf<String>()
    val label = RwValue.firstProp(node, "label", "title")
    if (label != null) {
        val labelAttrs = RwAttrs()
        labelAttrs.string("htmlFor", domId)
        labelAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "label",
                listOf(
                    RwCssDecl("display", "block"),
                    RwCssDecl("font-size", "13px"),
                    RwCssDecl("font-weight", "500"),
                    RwCssDecl("margin-bottom", "6px"),
                    RwCssDecl("color", "var(--on-surface)"),
                ),
            ),
        )
        parts +=
            RwJsx.textElement(
                "label",
                labelAttrs,
                RwValue.jsxText(label, ctx.params),
                level + 1,
            )
    }
    val multiline = RwValue.nodeBool(node, "multiline", false)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("id", domId)
    attrs.string("name", RwNames.kebab(node.id.value, "field"))
    if (!multiline) attrs.string("type", RwAccessibility.inputTypeFor(node))
    if (variable != null) {
        attrs.expr("value", variable.name)
        attrs.expr(
            "onChange",
            "(event) => " + variable.setter + "(event.target.value)",
        )
    }
    val placeholder = RwValue.nodeText(node, "placeholder")
    if (placeholder.isNotEmpty()) attrs.string("placeholder", placeholder)
    RwAccessibility.autoCompleteFor(node)?.let { attrs.string("autoComplete", it) }
    RwAccessibility.inputModeFor(node)?.let { attrs.string("inputMode", it) }
    if (RwValue.nodeBool(node, "required", false)) attrs.bool("required", true)
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    val maxLength = RwValue.numberOrNull(node.prop("maxLength"))
    if (maxLength != null) {
        attrs.expr("maxLength", RwFormat.number(maxLength.toInt().toDouble()))
    }
    val error = RwValue.firstProp(node, "error", "errorText")
    val supporting = RwValue.firstProp(node, "supportingText", "hint")
    val describedBy =
        when {
            error != null -> RwNames.describedById(node.id.value)
            supporting != null -> RwNames.describedById(node.id.value)
            else -> null
        }
    if (describedBy != null) attrs.string("aria-describedby", describedBy)
    if (error != null) attrs.expr("aria-invalid", "true")
    if (label == null) {
        val ariaLabel = RwAccessibility.labelFor(node)
        if (ariaLabel.isNotEmpty()) attrs.string("aria-label", ariaLabel)
    }
    RwAccessibility.apply(attrs, node)
    if (multiline) {
        val rows = RwValue.nodeNumber(node, "lines", 4.0)
        attrs.expr("rows", RwFormat.number(rows.toInt().toDouble()))
        parts += RwJsx.selfClosing("textarea", attrs, level + 1)
    } else {
        parts += RwJsx.selfClosing("input", attrs, level + 1)
    }
    val message = error ?: supporting
    if (message != null && describedBy != null) {
        val messageAttrs = RwAttrs()
        messageAttrs.string("id", describedBy)
        messageAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                if (error != null) "error" else "supporting",
                listOf(
                    RwCssDecl("font-size", "12px"),
                    RwCssDecl(
                        "color",
                        if (error != null) "var(--error)" else "var(--on-surface-variant)",
                    ),
                    RwCssDecl("margin", "4px 0 0"),
                ),
            ),
        )
        if (error != null) messageAttrs.string("role", "alert")
        parts +=
            RwJsx.textElement(
                "p",
                messageAttrs,
                RwValue.jsxText(message, ctx.params),
                level + 1,
            )
    }
    if (parts.size == 1) return RwFormat.reindent(parts.single(), level)
    val wrapperAttrs = RwAttrs()
    wrapperAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "field",
            listOf(
                RwCssDecl("display", "flex"),
                RwCssDecl("flex-direction", "column"),
            ),
        ),
    )
    return RwJsx.element("div", wrapperAttrs, parts.joinToString("\n"), level)
}

/** Switch as a button with the switch role. */
internal fun rwEmitSwitch(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("type", "button")
    if (variable != null) {
        attrs.expr(
            "onClick",
            "() => " + variable.setter + "(!" + variable.name + ")",
        )
    }
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RwAccessibility.apply(attrs, node, checkedExpr = variable?.name ?: "false")
    val control = RwJsx.selfClosing("button", attrs, level + 1)
    return rwLabelledRow(node, ctx, level, control)
}

/** Native checkbox input with an associated label. */
internal fun rwEmitCheckbox(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val domId = RwNames.domId(node.id.value)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("type", "checkbox")
    attrs.string("id", domId)
    attrs.string("name", RwNames.kebab(node.id.value, "checkbox"))
    if (variable != null) {
        attrs.expr("checked", variable.name)
        attrs.expr(
            "onChange",
            "(event) => " + variable.setter + "(event.target.checked)",
        )
    }
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    if (RwValue.nodeBool(node, "required", false)) attrs.bool("required", true)
    RwAccessibility.apply(attrs, node)
    val control = RwJsx.selfClosing("input", attrs, level + 1)
    return rwLabelledRow(node, ctx, level, control, domId)
}

/** Row pairing a control with its visible label. */
internal fun rwLabelledRow(
    node: MtNode,
    ctx: RwContext,
    level: Int,
    control: String,
    labelForId: String? = null,
): String {
    val label = RwValue.firstProp(node, "label", "text", "title")
    if (label == null) return RwFormat.reindent(control, level)
    val rowAttrs = RwAttrs()
    rowAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "row",
            listOf(
                RwCssDecl("display", "flex"),
                RwCssDecl("align-items", "center"),
                RwCssDecl("gap", "10px"),
                RwCssDecl("min-height", "44px"),
            ),
        ),
    )
    val labelAttrs = RwAttrs()
    if (labelForId != null) labelAttrs.string("htmlFor", labelForId)
    labelAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "label",
            listOf(
                RwCssDecl("font-size", "14px"),
                RwCssDecl("color", "var(--on-surface)"),
                RwCssDecl("cursor", "pointer"),
            ),
        ),
    )
    val labelElement =
        RwJsx.textElement(
            "label",
            labelAttrs,
            RwValue.jsxText(label, ctx.params),
            level + 1,
        )
    val labelFirst = RwValue.nodeBool(node, "labelFirst", false)
    val inner =
        if (labelFirst) {
            labelElement + "\n" + control
        } else {
            control + "\n" + labelElement
        }
    return RwJsx.element("div", rowAttrs, inner, level)
}

/** Range input with min, max, step and value text. */
internal fun rwEmitSlider(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val min = RwValue.nodeNumber(node, "min", 0.0)
    val max = RwValue.nodeNumber(node, "max", 100.0)
    if (max <= min) {
        ctx.diagnostic(
            "RW_SLIDER_RANGE",
            "error",
            "Slider ${node.id.value} has max <= min.",
            node,
        )
    }
    val domId = RwNames.domId(node.id.value)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("type", "range")
    attrs.string("id", domId)
    attrs.string("name", RwNames.kebab(node.id.value, "slider"))
    attrs.expr("min", RwFormat.number(min))
    attrs.expr("max", RwFormat.number(max))
    val step = RwValue.numberOrNull(node.prop("step"))
    if (step != null && step > 0.0) attrs.expr("step", RwFormat.number(step))
    if (variable != null) {
        attrs.expr("value", variable.name)
        attrs.expr(
            "onChange",
            "(event) => " + variable.setter + "(Number(event.target.value))",
        )
        attrs.expr("aria-valuetext", "String(" + variable.name + ")")
    }
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RwAccessibility.apply(attrs, node)
    val control = RwJsx.selfClosing("input", attrs, level + 1)
    return rwLabelledRow(node, ctx, level, control, domId)
}

/** Selectable chip button with pressed state. */
internal fun rwEmitChip(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val variable = ctx.state.varFor(node)
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("type", "button")
    val press = ctx.state.pressExpr(node)
    when {
        press != null -> {
            attrs.expr("onClick", press)
        }

        variable != null -> {
            attrs.expr(
                "onClick",
                "() => " + variable.setter + "(!" + variable.name + ")",
            )
        }
    }
    if (variable != null) attrs.expr("aria-pressed", variable.name)
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    val icon = RwValue.nodeText(node, "icon")
    if (icon.isNotEmpty()) parts += rwIconElement(node, ctx, level + 1, icon)
    val label = RwValue.firstProp(node, "label", "text", "title")
    if (label != null) {
        parts += RwJsx.pad(level + 1) + RwValue.jsxText(label, ctx.params)
    }
    val children = RwJsx.children(node, ctx, level + 1)
    if (children.isNotBlank()) parts += children
    return RwJsx.element("button", attrs, parts.joinToString("\n"), level)
}

/** Floating action button fixed to the viewport corner. */
internal fun rwEmitFab(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.string("type", "button")
    val press = ctx.state.pressExpr(node)
    if (press != null) attrs.expr("onClick", press)
    if (!RwValue.nodeBool(node, "enabled", true)) attrs.bool("disabled", true)
    RwAccessibility.apply(attrs, node)
    val icon = RwValue.nodeText(node, "icon")
    val label = RwValue.firstProp(node, "label", "text")
    val inner =
        when {
            icon.isNotEmpty() -> rwIconElement(node, ctx, level + 1, icon)
            label != null -> RwJsx.pad(level + 1) + RwValue.jsxText(label, ctx.params)
            else -> rwIconElement(node, ctx, level + 1, "add")
        }
    ctx.loss(
        "Fab ${node.id.value} is fixed to the viewport corner and may " +
            "overlap footers or cookie banners on the web.",
    )
    return RwJsx.element("button", attrs, inner, level)
}

/** Fixed-size spacer hidden from assistive technology. */
internal fun rwEmitSpacer(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    attrs.bool("aria-hidden", true)
    attrs.string("data-testid", RwNames.testId(node.id.value))
    return RwJsx.selfClosing("div", attrs, level)
}

/** Thematic break. */
internal fun rwEmitDivider(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    return RwJsx.selfClosing("hr", attrs, level)
}

/** Native progress element, indeterminate without a value. */
internal fun rwEmitProgress(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    val min = RwValue.nodeNumber(node, "min", 0.0)
    val max = RwValue.nodeNumber(node, "max", 1.0)
    val value = RwValue.firstProp(node, "value", "progress")
    val indeterminate = RwValue.nodeBool(node, "indeterminate", false) || value == null
    if (!indeterminate) {
        val progressValue = value
        val normalized =
            when (progressValue) {
                is MtValue.Number -> {
                    RwFormat.number(
                        ((progressValue.value - min) / (max - min)).coerceIn(0.0, 1.0),
                    )
                }

                else -> {
                    RwValue.expr(progressValue, ctx.params)
                }
            }
        attrs.expr("value", normalized)
        attrs.expr("max", "1")
    }
    RwAccessibility.apply(attrs, node)
    val fallback = if (indeterminate) "Loading" else "Progress"
    return RwJsx.textElement("progress", attrs, fallback, level)
}

/** Avatar image or initials. */
internal fun rwEmitAvatar(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val src = RwValue.firstProp(node, "src", "source", "uri")
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    if (src != null) {
        val imageAttrs = RwAttrs()
        when (src) {
            is MtValue.Text -> {
                imageAttrs.string("src", src.value)
            }

            is MtValue.Binding -> {
                imageAttrs.expr(
                    "src",
                    RwValue.bindingExpr(src.path, ctx.params),
                )
            }

            else -> {
                imageAttrs.expr("src", RwValue.expr(src, ctx.params))
            }
        }
        imageAttrs.string("alt", RwAccessibility.altFor(node))
        imageAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "image",
                listOf(
                    RwCssDecl("width", "100%"),
                    RwCssDecl("height", "100%"),
                    RwCssDecl("object-fit", "cover"),
                    RwCssDecl("display", "block"),
                ),
            ),
        )
        val image = RwJsx.selfClosing("img", imageAttrs, level + 1)
        return RwJsx.element("span", attrs, image, level)
    }
    val name = RwValue.nodeText(node, "label", "text", "name")
    return RwJsx.textElement(
        "span",
        attrs,
        RwFormat.escapeJsxText(avatarInitialsWeb(name)),
        level,
    )
}

/** Up to two initials from a display name. */
internal fun avatarInitialsWeb(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "?"
    return words.take(2).joinToString("") { it.first().uppercase() }
}

/** Status badge. */
internal fun rwEmitBadge(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val value = RwValue.firstProp(node, "text", "label", "value", "count")
    val max = RwValue.nodeNumber(node, "max", 99.0).toInt()
    val content =
        when (value) {
            is MtValue.Number -> {
                val count = value.value.toInt()
                if (count > max) max.toString() + "+" else count.toString()
            }

            else -> {
                RwValue.jsxText(value, ctx.params)
            }
        }
    return RwJsx.textElement("span", attrs, content, level)
}

/** List item with leading, texts and trailing slots. */
internal fun rwEmitListItem(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val attrs = RwJsx.baseAttrs(node, ctx)
    RwAccessibility.apply(attrs, node)
    val parts = mutableListOf<String>()
    if (RwJsx.hasSlot(node, "leading")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "leading")
    }
    val icon = RwValue.nodeText(node, "icon")
    if (icon.isNotEmpty() && !RwJsx.hasSlot(node, "leading")) {
        parts += rwIconElement(node, ctx, level + 1, icon)
    }
    val title = RwValue.firstProp(node, "title", "label", "text")
    val subtitle = RwValue.firstProp(node, "subtitle", "description")
    if (title != null || subtitle != null) {
        val textAttrs = RwAttrs()
        textAttrs.expr(
            "className",
            ctx.auxClassExpr(
                node,
                "texts",
                listOf(
                    RwCssDecl("flex", "1 1 auto"),
                    RwCssDecl("display", "flex"),
                    RwCssDecl("flex-direction", "column"),
                    RwCssDecl("gap", "2px"),
                    RwCssDecl("min-width", "0"),
                ),
            ),
        )
        val textParts = mutableListOf<String>()
        if (title != null) {
            val titleAttrs = RwAttrs()
            titleAttrs.expr(
                "className",
                ctx.auxClassExpr(
                    node,
                    "title",
                    listOf(
                        RwCssDecl("font-size", "16px"),
                        RwCssDecl("color", "var(--on-surface)"),
                    ),
                ),
            )
            textParts +=
                RwJsx.textElement(
                    "span",
                    titleAttrs,
                    RwValue.jsxText(title, ctx.params),
                    level + 2,
                )
        }
        if (subtitle != null) {
            val subtitleAttrs = RwAttrs()
            subtitleAttrs.expr(
                "className",
                ctx.auxClassExpr(
                    node,
                    "subtitle",
                    listOf(
                        RwCssDecl("font-size", "13px"),
                        RwCssDecl("color", "var(--on-surface-variant)"),
                    ),
                ),
            )
            textParts +=
                RwJsx.textElement(
                    "span",
                    subtitleAttrs,
                    RwValue.jsxText(subtitle, ctx.params),
                    level + 2,
                )
        }
        parts += RwJsx.element("div", textAttrs, textParts.joinToString("\n"), level + 1)
    }
    val unslotted = RwJsx.childrenExcept(node, ctx, level + 1, setOf("leading", "trailing"))
    if (unslotted.isNotBlank() && title == null) parts += unslotted
    if (RwJsx.hasSlot(node, "trailing")) {
        parts += RwJsx.children(node, ctx, level + 1, slot = "trailing")
    }
    val inner = parts.filter { it.isNotBlank() }.joinToString("\n")
    val press = ctx.state.pressExpr(node)
    val route = RwValue.nodeText(node, "route", "href")
    if (press == null && route.isEmpty()) {
        return RwJsx.element("li", attrs, inner, level)
    }
    val actionAttrs = RwAttrs()
    actionAttrs.expr(
        "className",
        ctx.auxClassExpr(
            node,
            "action",
            listOf(
                RwCssDecl("display", "flex"),
                RwCssDecl("align-items", "center"),
                RwCssDecl("gap", "12px"),
                RwCssDecl("width", "100%"),
                RwCssDecl("background", "none"),
                RwCssDecl("border", "none"),
                RwCssDecl("cursor", "pointer"),
                RwCssDecl("font", "inherit"),
                RwCssDecl("color", "inherit"),
                RwCssDecl("text-align", "left"),
                RwCssDecl("padding", "0"),
                RwCssDecl("text-decoration", "none"),
            ),
        ),
    )
    val actionInner = RwFormat.reindent(inner, level + 2)
    val action =
        if (route.isNotEmpty()) {
            ctx.imports.add("react-router-dom", "Link")
            actionAttrs.string("to", if (route.startsWith("/")) route else "/$route")
            RwJsx.element("Link", actionAttrs, actionInner, level + 1)
        } else {
            actionAttrs.string("type", "button")
            if (press != null) actionAttrs.expr("onClick", press)
            if (!RwValue.nodeBool(node, "enabled", true)) {
                actionAttrs.bool("disabled", true)
            }
            RwJsx.element("button", actionAttrs, actionInner, level + 1)
        }
    return RwJsx.element("li", attrs, action, level)
}

/** Instance of a reusable component. */
internal fun rwEmitComponentInstance(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val rawName = RwValue.nodeText(node, "component", "name", "text")
    if (rawName.isEmpty()) {
        ctx.diagnostic(
            "RW_COMPONENT_NAME",
            "error",
            "ComponentInstance ${node.id.value} has no component prop.",
            node,
        )
        val attrs = RwJsx.baseAttrs(node, ctx)
        return RwJsx.element("div", attrs, RwJsx.children(node, ctx, level + 1), level)
    }
    val componentName = RwNames.pascal(rawName)
    val known = ctx.document.components.any { RwNames.pascal(it.name) == componentName }
    if (!known) {
        ctx.diagnostic(
            "RW_COMPONENT_UNKNOWN",
            "warning",
            "ComponentInstance ${node.id.value} references unknown component '$rawName'.",
            node,
        )
        ctx.loss(
            "Component '$rawName' is not defined in the document; the import " +
                "will not resolve until it is created.",
        )
    }
    val attrs = RwAttrs()
    for (prop in node.props) {
        if (prop.name in setOf("component", "name", "visible")) continue
        val attrName =
            if (prop.name == "onClick") {
                val action = RwValue.textOrNull(prop.value)
                if (action != null) RwNames.callbackProp(action) else "onClick"
            } else {
                RwNames.identifier(prop.name)
            }
        val value =
            if (prop.name == "onClick" && prop.value is MtValue.Text) {
                ctx.state.handlerFor((prop.value as MtValue.Text).value)
            } else {
                RwValue.expr(prop.value, ctx.params)
            }
        attrs.expr(attrName, value)
    }
    val children = RwJsx.children(node, ctx, level + 1)
    return if (children.isBlank()) {
        RwJsx.selfClosing(componentName, attrs, level)
    } else {
        RwJsx.element(componentName, attrs, children, level)
    }
}

/** Conditional branch rendering. */
internal fun rwEmitConditional(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val condition = ctx.state.conditionExpr(node)
    val thenChildren = node.children.filter { it.slot == "then" || it.slot == null }
    val elseChildren = node.children.filter { it.slot == "else" }

    fun branch(children: List<MtNode>): String {
        if (children.size == 1) {
            return RwFormat.reindent(rwEmitNode(children.single(), ctx, level + 1), level + 1)
        }
        return RwJsx.pad(level + 1) + "<>\n" +
            children.joinToString("\n") { rwEmitNode(it, ctx, level + 2) } +
            "\n" + RwJsx.pad(level + 1) + "</>"
    }
    val pad = RwJsx.pad(level)
    return if (elseChildren.isEmpty()) {
        pad + "{" + condition + " ? (\n" + branch(thenChildren) + "\n" + pad + ") : null}"
    } else {
        pad + "{" + condition + " ? (\n" + branch(thenChildren) + "\n" + pad +
            ") : (\n" + branch(elseChildren) + "\n" + pad + ")}"
    }
}

/** Repeat rendering through Array.map with keyed fragments. */
internal fun rwEmitRepeat(
    node: MtNode,
    ctx: RwContext,
    level: Int,
): String {
    val items = ctx.state.itemsExpr(node)
    val item = ctx.state.itemName(node)
    val key = ctx.state.keyExpr(node)
    val pad = RwJsx.pad(level)
    if (node.children.isEmpty()) {
        ctx.diagnostic(
            "RW_REPEAT_EMPTY",
            "warning",
            "Repeat ${node.id.value} has no template children.",
            node,
        )
        return pad + "{null}"
    }
    val template = node.children.joinToString("\n") { rwEmitNode(it, ctx, level + 2) }
    val builder = StringBuilder()
    builder
        .append(pad)
        .append("{")
        .append(items)
        .append(".map((")
        .append(item)
        .append(", index) => (\n")
    builder
        .append(RwJsx.pad(level + 1))
        .append("<Fragment key={")
        .append(key)
        .append("}>\n")
    builder.append(template).append("\n")
    builder.append(RwJsx.pad(level + 1)).append("</Fragment>\n")
    builder.append(pad).append("))}")
    return builder.toString()
}
