package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Interactive controls: Button and Fab as buttons or links, TextField as a
 * labelled input or textarea with validation attributes, Switch and
 * Checkbox as labelled checkbox inputs with custom tracks, Slider as a
 * range input with a live value readout, and Chip as a toggle or action
 * button. Every control gets a programmatic label.
 */
public object HtmlFormRenderer {
    /** Input types the backend emits directly. */
    public val knownInputTypes: Set<String> =
        setOf(
            "text",
            "email",
            "password",
            "number",
            "tel",
            "url",
            "search",
            "date",
            "time",
            "datetime-local",
            "month",
            "week",
            "color",
            "file",
            "hidden",
        )

    /** Dispatches form kinds. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        when (node.kind) {
            "Button" -> renderButton(node, ctx, writer)
            "TextField" -> renderTextField(node, ctx, writer)
            "Switch" -> renderSwitch(node, ctx, writer)
            "Checkbox" -> renderCheckbox(node, ctx, writer)
            "Slider" -> renderSlider(node, ctx, writer)
            "Chip" -> renderChip(node, ctx, writer)
            "Fab" -> renderFab(node, ctx, writer)
            else -> HtmlNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /**
     * Button, or an anchor when it navigates by route. Icon and text
     * children compose inside; a plain text prop renders directly.
     */
    public fun renderButton(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val enabled = HtmlValues.bool(node, "enabled", true)
        val tag =
            if (route.isNotEmpty()) {
                attrs["href"] = ctx.hrefForRoute(route)
                if (!enabled) {
                    attrs["aria-disabled"] = "true"
                    attrs["tabindex"] = "-1"
                    attrs.remove("href")
                }
                "a"
            } else {
                attrs["type"] = if (HtmlValues.bool(node, "submit")) "submit" else "button"
                if (!enabled) attrs["disabled"] = null
                "button"
            }
        if (HtmlValues.string(node, "onClick").isNotEmpty()) ctx.loss(HtmlLosses.ACTION_NAME_ONLY)
        writer.open(tag, attrs)
        renderButtonContent(node, ctx, writer)
        writer.close(tag)
    }

    /** Icon plus label content shared by Button, Chip and Fab. */
    public fun renderButtonContent(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val icon = HtmlValues.string(node, "icon")
        if (icon.isNotEmpty() && node.children.none { it.kind == "Icon" }) {
            writer.raw(HtmlIcons.svg(icon, 20.0))
            ctx.loss(HtmlLosses.ICON_GLYPH)
        }
        val text = HtmlValues.firstString(node, "text", "label")
        if (text.isNotEmpty() && node.children.none { it.kind == "Text" }) {
            val binding = HtmlValues.binding(node, "text")
            if (binding != null) {
                writer.element("span", htmlAttrs("data-bind" to binding), text)
            } else {
                writer.line(HtmlEscaping.text(text))
            }
        }
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
    }

    /** Input type for a TextField from inputType, keyboardType or secure flag. */
    public fun inputTypeFor(node: MtNode): String {
        if (HtmlValues.bool(node, "secure") || HtmlValues.bool(node, "password")) return "password"
        val raw = HtmlValues.firstString(node, "inputType", "keyboardType", "type").lowercase()
        return when (raw) {
            "email" -> "email"
            "password" -> "password"
            "number", "numeric", "decimal" -> "number"
            "phone", "tel", "telephone" -> "tel"
            "url", "uri" -> "url"
            "search" -> "search"
            "date" -> "date"
            "time" -> "time"
            "datetime", "datetime-local" -> "datetime-local"
            "multiline", "textarea" -> "textarea"
            in knownInputTypes -> raw
            else -> "text"
        }
    }

    /** Autocomplete token inferred from the input type and label. */
    public fun autocompleteFor(
        node: MtNode,
        inputType: String,
    ): String? {
        val explicit = HtmlValues.string(node, "autocomplete")
        if (explicit.isNotEmpty()) return explicit
        val label = HtmlValues.firstString(node, "label", "placeholder").lowercase()
        return when {
            inputType == "email" -> "email"
            inputType == "tel" -> "tel"
            inputType == "url" -> "url"
            inputType == "password" && label.contains("new") -> "new-password"
            inputType == "password" -> "current-password"
            label.contains("name") && label.contains("user") -> "username"
            label.contains("full name") || label == "name" -> "name"
            label.contains("address") -> "street-address"
            label.contains("city") -> "address-level2"
            label.contains("postal") || label.contains("zip") -> "postal-code"
            label.contains("country") -> "country-name"
            else -> null
        }
    }

    /**
     * Labelled text field with hint and error text wired through
     * aria-describedby, validation attributes from props, and a data-bind
     * attribute when the value is bound.
     */
    public fun renderTextField(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val inputType = inputTypeFor(node)
        val multiline = inputType == "textarea" || HtmlValues.bool(node, "multiline")
        val label = HtmlValues.firstString(node, "label", "placeholder")
        val hint = HtmlValues.firstString(node, "hint", "supportingText", "helperText")
        val error = HtmlValues.firstString(node, "error", "errorText")
        val required = HtmlValues.bool(node, "required")
        val fieldAttrs = htmlAttrs("class" to "mt-field")
        writer.open("div", fieldAttrs)
        val controlId = ctx.uniqueId(node.id.value + "-input")
        if (label.isNotEmpty() && HtmlValues.has(node, "label")) {
            val labelAttrs = htmlAttrs("class" to "mt-field__label", "for" to controlId)
            writer.open("label", labelAttrs)
            writer.line(
                HtmlEscaping.text(label) +
                    if (required) "<span class=\"mt-required-mark\" aria-hidden=\"true\">*</span>" else "",
            )
            writer.close("label")
        }
        val attrs = HtmlLayout.commonAttrs(node, ctx, includeId = false)
        attrs["id"] = controlId
        val describedBy = mutableListOf<String>()
        if (hint.isNotEmpty()) describedBy += controlId + "-hint"
        if (error.isNotEmpty()) describedBy += controlId + "-error"
        if (describedBy.isNotEmpty()) attrs["aria-describedby"] = describedBy.joinToString(" ")
        if (error.isNotEmpty()) attrs["aria-invalid"] = "true"
        if (label.isNotEmpty() && !HtmlValues.has(node, "label")) attrs["aria-label"] = label
        val placeholder = HtmlValues.string(node, "placeholder")
        if (placeholder.isNotEmpty() && placeholder != label) attrs["placeholder"] = placeholder
        val name = HtmlValues.string(node, "name").ifEmpty { HtmlEscaping.slug(node.id.value) }
        attrs["name"] = name
        if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
        if (HtmlValues.bool(node, "readOnly")) attrs["readonly"] = null
        if (required) attrs["required"] = null
        autocompleteFor(node, inputType)?.let { attrs["autocomplete"] = it }
        val binding = HtmlValues.binding(node, "value") ?: HtmlValues.binding(node, "text")
        if (binding != null) {
            attrs["data-bind"] = binding
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        val initial = HtmlValues.firstString(node, "value", "text")
        if (multiline) {
            val rows =
                HtmlValues.number(node, "rows")?.toInt()
                    ?: HtmlValues.number(node, "minLines")?.toInt()
                    ?: 4
            attrs["rows"] = rows.coerceIn(1, 40).toString()
            applyLengthValidation(node, attrs)
            writer.element("textarea", attrs, initial)
        } else {
            attrs["type"] = inputType
            if (initial.isNotEmpty()) attrs["value"] = initial
            applyLengthValidation(node, attrs)
            applyNumericValidation(node, attrs, inputType)
            val pattern = HtmlValues.string(node, "pattern")
            if (pattern.isNotEmpty()) attrs["pattern"] = pattern
            val enterKey = HtmlValues.string(node, "enterKeyHint").lowercase()
            if (enterKey in setOf("enter", "done", "go", "next", "previous", "search", "send")) {
                attrs["enterkeyhint"] = enterKey
            }
            if (inputType in setOf("number", "tel")) {
                attrs["inputmode"] =
                    if (inputType == "number") "decimal" else "tel"
            }
            writer.voidElement("input", attrs)
        }
        if (hint.isNotEmpty()) {
            writer.element("p", htmlAttrs("class" to "mt-field__hint", "id" to controlId + "-hint"), hint)
        }
        if (error.isNotEmpty()) {
            val errorAttrs =
                htmlAttrs(
                    "class" to "mt-field__error",
                    "id" to controlId + "-error",
                    "role" to "alert",
                )
            writer.element("p", errorAttrs, error)
        }
        writer.close("div")
    }

    private fun applyLengthValidation(
        node: MtNode,
        attrs: HtmlAttrs,
    ) {
        HtmlValues.number(node, "minLength")?.let {
            attrs["minlength"] = it.toInt().coerceAtLeast(0).toString()
        }
        HtmlValues.number(node, "maxLength")?.let {
            attrs["maxlength"] = it.toInt().coerceAtLeast(0).toString()
        }
    }

    private fun applyNumericValidation(
        node: MtNode,
        attrs: HtmlAttrs,
        inputType: String,
    ) {
        if (inputType !in setOf("number", "date", "time", "datetime-local", "month", "week")) return
        HtmlValues.number(node, "min")?.let { attrs["min"] = HtmlValues.formatNumber(it) }
        HtmlValues.number(node, "max")?.let { attrs["max"] = HtmlValues.formatNumber(it) }
        HtmlValues.number(node, "step")?.let {
            if (it > 0.0) attrs["step"] = HtmlValues.formatNumber(it)
        }
    }

    /** Switch as a checkbox input with role switch and a styled track. */
    public fun renderSwitch(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val label = HtmlValues.firstString(node, "label", "text")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        attrs["for"] = ctx.uniqueId(node.id.value + "-input")
        writer.open("label", attrs)
        val inputAttrs =
            htmlAttrs(
                "class" to "mt-switch__input",
                "type" to "checkbox",
                "role" to "switch",
                "id" to attrs["for"],
                "aria-checked" to HtmlValues.bool(node, "checked").toString(),
            )
        if (HtmlValues.bool(node, "checked")) inputAttrs["checked"] = null
        if (!HtmlValues.bool(node, "enabled", true)) inputAttrs["disabled"] = null
        HtmlValues.binding(node, "checked")?.let {
            inputAttrs["data-bind"] = it
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        if (label.isEmpty()) {
            HtmlA11y.labelFor(node)?.let { inputAttrs["aria-label"] = it }
        }
        writer.voidElement("input", inputAttrs)
        writer.open("span", htmlAttrs("class" to "mt-switch__track", "aria-hidden" to "true"))
        writer.element("span", htmlAttrs("class" to "mt-switch__thumb"), "")
        writer.close("span")
        if (label.isNotEmpty()) {
            writer.element("span", htmlAttrs("class" to "mt-switch__label"), label)
        }
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close("label")
        ctx.loss(HtmlLosses.SWITCH_STYLING)
    }

    /** Checkbox with indeterminate support and a wrapping label. */
    public fun renderCheckbox(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val label = HtmlValues.firstString(node, "label", "text")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        attrs["for"] = ctx.uniqueId(node.id.value + "-input")
        writer.open("label", attrs)
        val inputAttrs =
            htmlAttrs(
                "class" to "mt-checkbox__input",
                "type" to "checkbox",
                "id" to attrs["for"],
            )
        if (HtmlValues.bool(node, "checked")) inputAttrs["checked"] = null
        if (HtmlValues.bool(node, "indeterminate")) {
            inputAttrs["data-indeterminate"] = "true"
            inputAttrs["aria-checked"] = "mixed"
        }
        if (!HtmlValues.bool(node, "enabled", true)) inputAttrs["disabled"] = null
        if (HtmlValues.bool(node, "required")) inputAttrs["required"] = null
        HtmlValues.binding(node, "checked")?.let {
            inputAttrs["data-bind"] = it
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        if (label.isEmpty()) {
            HtmlA11y.labelFor(node)?.let { inputAttrs["aria-label"] = it }
        }
        writer.voidElement("input", inputAttrs)
        if (label.isNotEmpty()) {
            writer.element("span", htmlAttrs("class" to "mt-checkbox__label"), label)
        }
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close("label")
    }

    /**
     * Range slider with repaired range, clamped value, fill custom property
     * for the webkit track gradient and a tabular value readout.
     */
    public fun renderSlider(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        var min = HtmlValues.number(node, "min") ?: 0.0
        var max = HtmlValues.number(node, "max") ?: 100.0
        if (min >= max) {
            val repaired = min + 1.0
            ctx.diagnostic(
                "html.slider-range",
                "error",
                "Slider min must be below max; range repaired during generation.",
                node.id,
            )
            max = repaired
            if (min >= max) min = max - 1.0
        }
        val rawValue = HtmlValues.number(node, "value") ?: min
        val value = rawValue.coerceIn(min, max)
        val label = HtmlValues.firstString(node, "label", "text")
        val showValue = HtmlValues.bool(node, "showValue", true)
        writer.open("div", htmlAttrs("class" to "mt-slider-field"))
        val controlId = ctx.uniqueId(node.id.value + "-input")
        if (label.isNotEmpty()) {
            writer.element(
                "label",
                htmlAttrs("class" to "mt-field__label", "for" to controlId),
                label,
            )
        }
        val attrs = HtmlLayout.commonAttrs(node, ctx, includeId = false)
        attrs["id"] = controlId
        attrs["type"] = "range"
        attrs["min"] = HtmlValues.formatNumber(min)
        attrs["max"] = HtmlValues.formatNumber(max)
        attrs["value"] = HtmlValues.formatNumber(value)
        val step = HtmlValues.number(node, "step")
        if (step != null && step > 0.0) attrs["step"] = HtmlValues.formatNumber(step)
        val steps = HtmlValues.number(node, "steps")?.toInt()
        if (steps != null && steps > 0 && step == null) {
            attrs["step"] = HtmlValues.formatNumber((max - min) / (steps + 1))
        }
        if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
        if (label.isEmpty()) HtmlA11y.labelFor(node)?.let { attrs["aria-label"] = it }
        val fillPercent = if (max > min) (value - min) / (max - min) * 100.0 else 0.0
        val style = attrs["style"]
        attrs["style"] =
            listOfNotNull(
                style,
                "--mt-slider-fill: " + HtmlValues.formatNumber(fillPercent) + "%",
            ).joinToString("; ")
        HtmlValues.binding(node, "value")?.let {
            attrs["data-bind"] = it
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        writer.voidElement("input", attrs)
        if (showValue) {
            val unit = HtmlValues.string(node, "unit")
            val outputAttrs =
                htmlAttrs(
                    "class" to "mt-slider__value",
                    "for" to controlId,
                    "data-slider-output" to controlId,
                )
            writer.element("output", outputAttrs, HtmlValues.formatNumber(value) + unit)
        }
        writer.close("div")
        ctx.loss(HtmlLosses.SLIDER_STYLING)
    }

    /** Chip as toggle button, filter switch or plain action. */
    public fun renderChip(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val selected = HtmlValues.bool(node, "selected") || HtmlValues.bool(node, "checked")
        val tag =
            if (route.isNotEmpty()) {
                attrs["href"] = ctx.hrefForRoute(route)
                "a"
            } else {
                attrs["type"] = "button"
                if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
                "button"
            }
        if (HtmlValues.has(node, "selected") || HtmlValues.has(node, "checked")) {
            attrs["aria-pressed"] = selected.toString()
        }
        writer.open(tag, attrs)
        renderButtonContent(node, ctx, writer)
        if (HtmlValues.bool(node, "deletable")) {
            writer.raw(HtmlIcons.svg("close", 16.0))
        }
        writer.close(tag)
    }

    /** Floating action button, extended when it carries a text label. */
    public fun renderFab(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val route = HtmlValues.string(node, "route")
        val label = HtmlValues.firstString(node, "label", "text")
        val extra =
            if (label.isNotEmpty() && HtmlValues.bool(node, "extended", true)) {
                listOf("mt-fab--extended")
            } else {
                emptyList()
            }
        val attrs = HtmlLayout.commonAttrs(node, ctx, extra)
        val tag =
            if (route.isNotEmpty()) {
                attrs["href"] = ctx.hrefForRoute(route)
                "a"
            } else {
                attrs["type"] = "button"
                if (!HtmlValues.bool(node, "enabled", true)) attrs["disabled"] = null
                "button"
            }
        if (label.isEmpty()) {
            attrs["aria-label"] = HtmlA11y.labelFor(node) ?: "Action"
        }
        writer.open(tag, attrs)
        val icon = HtmlValues.string(node, "icon").ifEmpty { "plus" }
        writer.raw(HtmlIcons.svg(icon, 24.0))
        ctx.loss(HtmlLosses.ICON_GLYPH)
        if (label.isNotEmpty() && extra.isNotEmpty()) {
            writer.element("span", htmlAttrs("class" to "mt-fab__label"), label)
        }
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }
}
