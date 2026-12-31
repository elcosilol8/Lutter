package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Interactive controls: Button with prominent, bordered or plain styles and
 * NavigationLink routing, TextField and SecureField with keyboard and
 * submit configuration, Toggle for Switch, a checkmark button for
 * Checkbox, Slider with range and step, Chip as a capsule toggle and Fab
 * as a circular overlay button. State binds to the screen model.
 */
public object SwiftFormRenderer {
    /** Dispatches form kinds. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        when (node.kind) {
            "Button" -> renderButton(node, ctx, writer)
            "TextField" -> renderTextField(node, ctx, writer)
            "Switch" -> renderSwitch(node, ctx, writer)
            "Checkbox" -> renderCheckbox(node, ctx, writer)
            "Slider" -> renderSlider(node, ctx, writer)
            "Chip" -> renderChip(node, ctx, writer)
            "Fab" -> renderFab(node, ctx, writer)
            else -> SwiftNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Button style expression from variant and style props. */
    public fun buttonStyle(node: MtNode): String {
        val variant = SwiftValues.firstString(node, "variant", "style").lowercase()
        return when (variant) {
            "outlined", "bordered" -> ".bordered"
            "text", "plain", "borderless" -> ".borderless"
            "tonal" -> ".borderedProminent"
            "danger", "destructive" -> ".borderedProminent"
            else -> ".borderedProminent"
        }
    }

    /** Button, or NavigationLink when the node routes to a screen. */
    public fun renderButton(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val action = SwiftLayout.actionClosure(node, ctx)
        val destructive =
            SwiftValues.firstString(node, "variant", "style").lowercase() in
                setOf("danger", "destructive")
        if (routeCase != null && SwiftLayout.hasRoute(node, ctx) && action.isEmpty()) {
            writer.block("NavigationLink(value: $routeCase)") {
                renderButtonLabel(node, ctx, writer)
            }
        } else {
            val role = if (destructive) "role: .destructive" else ""
            val header = if (role.isEmpty()) "Button" else "Button($role)"
            writer.block(header) {
                if (action.isNotEmpty()) writer.line(action)
            }
            writer.block("label:") {
                renderButtonLabel(node, ctx, writer)
            }
        }
        writer.line(".buttonStyle(" + buttonStyle(node) + ")")
        val tint =
            SwiftValues.colorExpr(node.prop("background"))
                ?: if (destructive) "theme.error" else null
        if (tint != null) writer.line(".tint($tint)")
        if (SwiftValues.bool(node, "fillMaxWidth")) {
            writer.line(".frame(maxWidth: .infinity)")
        }
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") && !it.startsWith("frame(maxWidth") }
        writer.modifiers(modifiers)
    }

    /** Icon plus text label shared by Button, Chip and Fab. */
    public fun renderButtonLabel(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val icon = SwiftValues.string(node, "icon")
        val text = SwiftValues.firstString(node, "text", "label")
        val hasTextChild = node.children.any { it.kind == "Text" }
        val hasIconChild = node.children.any { it.kind == "Icon" }
        when {
            icon.isNotEmpty() && text.isNotEmpty() && !hasTextChild && !hasIconChild -> {
                val symbol = SwiftSymbols.symbolOrFallback(icon)
                writer.line(
                    "Label(" + SwiftNames.stringLiteral(text) +
                        ", systemImage: " + SwiftNames.stringLiteral(symbol) + ")",
                )
                ctx.loss(SwiftLosses.ICON_SYMBOL)
            }

            icon.isNotEmpty() && !hasIconChild -> {
                val symbol = SwiftSymbols.symbolOrFallback(icon)
                writer.line("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")")
                ctx.loss(SwiftLosses.ICON_SYMBOL)
                if (text.isNotEmpty() && !hasTextChild) {
                    writer.line("Text(" + SwiftState.textExpr(node, ctx) + ")")
                }
            }

            text.isNotEmpty() && !hasTextChild -> {
                writer.line("Text(" + SwiftState.textExpr(node, ctx) + ")")
            }

            node.children.isEmpty() -> {
                writer.line("Text(\"Button\")")
            }
        }
        SwiftNodeRenderer.renderChildren(node, ctx, writer)
    }

    /** Keyboard type expression for a TextField. */
    public fun keyboardType(node: MtNode): String? {
        val raw = SwiftValues.firstString(node, "inputType", "keyboardType", "type").lowercase()
        return when (raw) {
            "email" -> ".emailAddress"
            "number", "numeric" -> ".numberPad"
            "decimal" -> ".decimalPad"
            "phone", "tel", "telephone" -> ".phonePad"
            "url", "uri" -> ".URL"
            "search" -> ".webSearch"
            "ascii" -> ".asciiCapable"
            else -> null
        }
    }

    /** Text content type expression for autofill. */
    public fun textContentType(node: MtNode): String? {
        val raw = SwiftValues.firstString(node, "inputType", "keyboardType", "type").lowercase()
        val label = SwiftValues.firstString(node, "label", "placeholder").lowercase()
        return when {
            raw == "email" -> ".emailAddress"
            raw == "password" && label.contains("new") -> ".newPassword"
            raw == "password" -> ".password"
            raw in setOf("phone", "tel") -> ".telephoneNumber"
            raw == "url" -> ".URL"
            label.contains("user") && label.contains("name") -> ".username"
            label == "name" || label.contains("full name") -> ".name"
            label.contains("address") -> ".fullStreetAddress"
            label.contains("city") -> ".addressCity"
            label.contains("postal") || label.contains("zip") -> ".postalCode"
            label.contains("country") -> ".countryName"
            label.contains("one-time") || label.contains("otp") || label.contains("code") -> ".oneTimeCode"
            else -> null
        }
    }

    /** Submit label expression from enter key hints. */
    public fun submitLabel(node: MtNode): String? =
        when (SwiftValues.string(node, "enterKeyHint").lowercase()) {
            "done" -> ".done"
            "go" -> ".go"
            "next" -> ".next"
            "search" -> ".search"
            "send" -> ".send"
            "continue" -> ".continue"
            "join" -> ".join"
            "return", "enter" -> ".return"
            else -> null
        }

    /**
     * Labelled text field with hint and error text, secure entry for
     * passwords, multiline axis support and keyboard configuration.
     */
    public fun renderTextField(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val label = SwiftValues.string(node, "label")
        val placeholder =
            SwiftValues
                .string(node, "placeholder")
                .ifEmpty { label.ifEmpty { "Text" } }
        val hint = SwiftValues.firstString(node, "hint", "supportingText", "helperText")
        val error = SwiftValues.firstString(node, "error", "errorText")
        val secure =
            SwiftValues.bool(node, "secure") ||
                SwiftValues.bool(node, "password") ||
                SwiftValues.string(node, "inputType").lowercase() == "password"
        val multiline =
            SwiftValues.bool(node, "multiline") ||
                SwiftValues.string(node, "inputType").lowercase() in setOf("multiline", "textarea")
        val binding = SwiftState.controlBinding(node, ctx)
        val needsWrapper = (label.isNotEmpty() && placeholder != label) || hint.isNotEmpty() || error.isNotEmpty()
        val renderField: () -> Unit = {
            if (secure) {
                writer.line(
                    "SecureField(" + SwiftNames.stringLiteral(placeholder) +
                        ", text: $binding)",
                )
            } else if (multiline) {
                writer.line(
                    "TextField(" + SwiftNames.stringLiteral(placeholder) +
                        ", text: $binding, axis: .vertical)",
                )
                val minLines = SwiftValues.number(node, "minLines")?.toInt() ?: 3
                val maxLines = SwiftValues.number(node, "maxLines")?.toInt() ?: 8
                writer.line(".lineLimit($minLines...$maxLines)")
            } else {
                writer.line(
                    "TextField(" + SwiftNames.stringLiteral(placeholder) +
                        ", text: $binding)",
                )
            }
            writer.line(".textFieldStyle(.roundedBorder)")
            keyboardType(node)?.let { writer.line(".keyboardType($it)") }
            textContentType(node)?.let { writer.line(".textContentType($it)") }
            submitLabel(node)?.let { writer.line(".submitLabel($it)") }
            if (SwiftValues.bool(node, "autocapitalizationOff") ||
                SwiftValues.string(node, "inputType").lowercase() in setOf("email", "url", "password")
            ) {
                writer.line(".textInputAutocapitalization(.never)")
                writer.line(".autocorrectionDisabled(true)")
            }
            val modifiers = SwiftLayout.modifiers(node, ctx)
            writer.modifiers(modifiers)
        }
        if (needsWrapper) {
            writer.block("VStack(alignment: .leading, spacing: 6)") {
                if (label.isNotEmpty() && placeholder != label) {
                    writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                    writer.line(".font(.subheadline.weight(.semibold))")
                }
                renderField()
                if (error.isNotEmpty()) {
                    writer.line("Text(" + SwiftNames.stringLiteral(error) + ")")
                    writer.line(".font(.caption)")
                    writer.line(".foregroundStyle(theme.error)")
                } else if (hint.isNotEmpty()) {
                    writer.line("Text(" + SwiftNames.stringLiteral(hint) + ")")
                    writer.line(".font(.caption)")
                    writer.line(".foregroundStyle(theme.onSurfaceVariant)")
                }
            }
        } else {
            renderField()
        }
        ctx.loss(SwiftLosses.KEYBOARD_AVOIDANCE)
    }

    /** Toggle for Switch with label and tint. */
    public fun renderSwitch(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val label = SwiftValues.firstString(node, "label", "text")
        val binding = SwiftState.controlBinding(node, ctx)
        if (label.isNotEmpty() || node.children.isNotEmpty()) {
            writer.block("Toggle(isOn: $binding)") {
                if (label.isNotEmpty()) {
                    writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                }
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
        } else {
            writer.line("Toggle(\"\", isOn: $binding)")
            writer.line(".labelsHidden()")
        }
        val tint = SwiftValues.colorExpr(node.prop("color")) ?: "theme.primary"
        writer.line(".tint($tint)")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("foregroundStyle(") }
        writer.modifiers(modifiers)
    }

    /**
     * Checkbox as a button toggling model state, with checkmark square,
     * indeterminate dash and VoiceOver value.
     */
    public fun renderCheckbox(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val label = SwiftValues.firstString(node, "label", "text")
        val field = SwiftState.fieldFor(node, ctx)
        val valueExpr = ctx.valueExpr(field)
        val indeterminate = SwiftValues.bool(node, "indeterminate")
        writer.block("Button") {
            writer.line("$valueExpr.toggle()")
        }
        writer.block("label:") {
            writer.block("HStack(spacing: Theme.spacingMd)") {
                val symbol =
                    when {
                        indeterminate -> "minus.square.fill"
                        else -> "checkmark.square.fill"
                    }
                writer.block("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")") {
                }
                writer.line(".foregroundStyle($valueExpr ? theme.primary : theme.onSurfaceVariant)")
                writer.line(".opacity($valueExpr || $indeterminate ? 1 : 0.35)")
                if (label.isNotEmpty()) {
                    writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                    writer.line(".foregroundStyle(theme.onSurface)")
                }
                SwiftNodeRenderer.renderChildren(node, ctx, writer)
            }
        }
        writer.line(".buttonStyle(.plain)")
        writer.line(".accessibilityValue($valueExpr ? \"Checked\" : \"Unchecked\")")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("accessibilityValue(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.CHECKBOX_STYLE)
    }

    /** Slider with repaired range, step, label and value readout. */
    public fun renderSlider(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        var min = SwiftValues.number(node, "min") ?: 0.0
        var max = SwiftValues.number(node, "max") ?: 100.0
        if (min >= max) {
            ctx.diagnostic(
                "swiftui.slider-range",
                "error",
                "Slider min must be below max; range repaired during generation.",
                node.id,
            )
            max = min + 1.0
            if (min >= max) min = max - 1.0
        }
        val label = SwiftValues.firstString(node, "label", "text")
        val binding = SwiftState.controlBinding(node, ctx)
        val field = SwiftState.fieldFor(node, ctx)
        val range = SwiftValues.doubleLiteral(min) + "..." + SwiftValues.doubleLiteral(max)
        val step = SwiftValues.number(node, "step")
        val steps = SwiftValues.number(node, "steps")?.toInt()
        val stepArg =
            when {
                step != null && step > 0.0 -> {
                    ", step: " + SwiftValues.doubleLiteral(step)
                }

                steps != null && steps > 0 -> {
                    ", step: " + SwiftValues.doubleLiteral((max - min) / (steps + 1))
                }

                else -> {
                    ""
                }
            }
        val renderControl: () -> Unit = {
            if (label.isNotEmpty()) {
                writer.block("Slider(value: $binding, in: $range$stepArg)") {
                    writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                }
            } else {
                writer.line("Slider(value: $binding, in: $range$stepArg)")
            }
            val tint = SwiftValues.colorExpr(node.prop("color"))
            if (tint != null) writer.line(".tint($tint)")
            val modifiers =
                SwiftLayout
                    .modifiers(node, ctx)
                    .filter { !it.startsWith("foregroundStyle(") }
            writer.modifiers(modifiers)
        }
        if (SwiftValues.bool(node, "showValue", true)) {
            writer.block("VStack(alignment: .leading, spacing: 6)") {
                renderControl()
                val unit = SwiftValues.string(node, "unit")
                val valueExpr = ctx.valueExpr(field)
                writer.line(
                    "Text(\"\\(Int($valueExpr.rounded()))" +
                        SwiftNames.stringLiteral(unit).removeSurrounding("\"") + "\")",
                )
                writer.line(".font(.subheadline)")
                writer.line(".foregroundStyle(theme.onSurfaceVariant)")
                writer.line(".monospacedDigit()")
            }
        } else {
            renderControl()
        }
        ctx.loss(SwiftLosses.SLIDER_TICKS)
    }

    /** Chip as capsule toggle or action button. */
    public fun renderChip(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val action = SwiftLayout.actionClosure(node, ctx)
        val selected = SwiftValues.bool(node, "selected") || SwiftValues.bool(node, "checked")
        val label: () -> Unit = {
            writer.block("HStack(spacing: 6)") {
                if (selected) {
                    writer.line("Image(systemName: \"checkmark\")")
                    writer.line(".font(.caption.weight(.bold))")
                }
                renderButtonLabel(node, ctx, writer)
                if (SwiftValues.bool(node, "deletable")) {
                    writer.line("Image(systemName: \"xmark\")")
                    writer.line(".font(.caption)")
                }
            }
            writer.line(".padding(.horizontal, 14)")
            writer.line(".padding(.vertical, 8)")
            if (selected) {
                writer.line(".background(theme.secondaryContainer, in: Capsule())")
                writer.line(".foregroundStyle(theme.onSecondaryContainer)")
            } else {
                writer.line(".background(theme.surface, in: Capsule())")
                writer.line(".overlay(Capsule().stroke(theme.outlineVariant, lineWidth: 1))")
            }
        }
        if (routeCase != null && SwiftLayout.hasRoute(node, ctx) && action.isEmpty()) {
            writer.block("NavigationLink(value: $routeCase)") { label() }
        } else {
            writer.block("Button") {
                if (action.isNotEmpty()) writer.line(action)
            }
            writer.block("label:") { label() }
        }
        writer.line(".buttonStyle(.plain)")
        if (SwiftValues.has(node, "selected") || SwiftValues.has(node, "checked")) {
            writer.line(".accessibilityAddTraits(" + if (selected) ".isSelected" else "[]" + ")")
        }
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") && !it.startsWith("padding(") }
        writer.modifiers(modifiers)
    }

    /** Floating action button, extended with a label when present. */
    public fun renderFab(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val routeCase = SwiftLayout.routeCaseExpr(node, ctx)
        val action = SwiftLayout.actionClosure(node, ctx)
        val label = SwiftValues.firstString(node, "label", "text")
        val icon = SwiftValues.string(node, "icon").ifEmpty { "plus" }
        val symbol = SwiftSymbols.symbolOrFallback(icon)
        val content: () -> Unit = {
            if (label.isNotEmpty() && SwiftValues.bool(node, "extended", true)) {
                writer.line(
                    "Label(" + SwiftNames.stringLiteral(label) +
                        ", systemImage: " + SwiftNames.stringLiteral(symbol) + ")",
                )
                writer.line(".font(.headline)")
                writer.line(".padding(.horizontal, Theme.spacingLg)")
                writer.line(".frame(height: Theme.fabSize)")
                writer.line(
                    ".background(theme.primaryContainer, in: RoundedRectangle(cornerRadius: Theme.radiusLarge))",
                )
            } else {
                writer.line("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")")
                writer.line(".font(.title2.weight(.semibold))")
                writer.line(".frame(width: Theme.fabSize, height: Theme.fabSize)")
                writer.line(
                    ".background(theme.primaryContainer, in: RoundedRectangle(cornerRadius: Theme.radiusLarge))",
                )
            }
            writer.line(".foregroundStyle(theme.onPrimaryContainer)")
            writer.line(".shadow(color: Color.black.opacity(0.25), radius: 8, x: 0, y: 4)")
            SwiftNodeRenderer.renderChildren(node, ctx, writer)
        }
        if (routeCase != null && SwiftLayout.hasRoute(node, ctx) && action.isEmpty()) {
            writer.block("NavigationLink(value: $routeCase)") { content() }
        } else {
            writer.block("Button") {
                if (action.isNotEmpty()) writer.line(action)
            }
            writer.block("label:") { content() }
        }
        writer.line(".buttonStyle(.plain)")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("background(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.ICON_SYMBOL)
    }
}
