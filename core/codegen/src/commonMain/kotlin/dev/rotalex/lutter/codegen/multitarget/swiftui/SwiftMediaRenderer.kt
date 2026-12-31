package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Text and media kinds: Text with Dynamic Type fonts and line limits,
 * Image as AsyncImage for remote sources or asset Image for local names,
 * Icon as SF Symbol, Avatar as circular image or initials, Badge as a
 * capsule count and Progress as native ProgressView bar or ring.
 */
public object SwiftMediaRenderer {
    /** Dispatches media kinds. */
    public fun render(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        when (node.kind) {
            "Text" -> renderText(node, ctx, writer)
            "Image" -> renderImage(node, ctx, writer)
            "Icon" -> renderIcon(node, ctx, writer)
            "Avatar" -> renderAvatar(node, ctx, writer)
            "Badge" -> renderBadge(node, ctx, writer)
            "Progress" -> renderProgress(node, ctx, writer)
            else -> SwiftNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Text view with font, colour, alignment and truncation modifiers. */
    public fun renderText(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val expr = SwiftState.textExpr(node, ctx)
        writer.line("Text($expr)")
        val modifiers = mutableListOf<String>()
        SwiftValues.fontExpr(node)?.let { modifiers += "font($it)" }
        val italic = SwiftValues.bool(node, "italic")
        if (italic) modifiers += "italic()"
        val underline = SwiftValues.bool(node, "underline")
        if (underline) modifiers += "underline()"
        val strikethrough = SwiftValues.bool(node, "strikethrough")
        if (strikethrough) modifiers += "strikethrough()"
        val alignment =
            SwiftValues.textAlignmentExpr(
                SwiftValues.firstString(node, "textAlign", "alignment"),
            )
        if (alignment != null) modifiers += "multilineTextAlignment($alignment)"
        val maxLines = SwiftValues.number(node, "maxLines")?.toInt()
        if (maxLines != null && maxLines > 0) {
            modifiers += "lineLimit($maxLines)"
            modifiers += "truncationMode(.tail)"
        }
        val lineSpacing = SwiftValues.number(node, "lineSpacing")
        if (lineSpacing != null) {
            modifiers += "lineSpacing(" + SwiftValues.doubleLiteral(lineSpacing) + ")"
        }
        val tracking = SwiftValues.number(node, "letterSpacing")
        if (tracking != null) {
            modifiers += "tracking(" + SwiftValues.doubleLiteral(tracking) + ")"
        }
        val minimumScale = SwiftValues.number(node, "minimumScaleFactor")
        if (minimumScale != null) {
            modifiers += "minimumScaleFactor(" +
                SwiftValues.doubleLiteral(minimumScale.coerceIn(0.1, 1.0)) + ")"
        }
        writer.modifiers(modifiers)
        SwiftLayout.writeModifiers(node, ctx, writer)
        SwiftNodeRenderer.renderChildren(node, ctx, writer)
    }

    /** True when a source looks like a remote URL. */
    public fun isRemote(src: String): Boolean = src.startsWith("http:") || src.startsWith("https:")

    /**
     * Image view. Remote sources use AsyncImage with placeholder and
     * failure states; local names use asset catalog Image; missing sources
     * render a placeholder symbol in a rounded rectangle.
     */
    public fun renderImage(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val src = SwiftValues.firstString(node, "src", "url", "image")
        val resource =
            ctx.document.resources.firstOrNull {
                it.name == src && it.kind in setOf("image", "drawable", "asset")
            }
        val resolved = resource?.value ?: src
        val contentMode =
            when (SwiftValues.string(node, "contentScale").lowercase()) {
                "contain", "fit" -> ".fit"
                else -> ".fill"
            }
        val binding = SwiftValues.binding(node, "src")
        when {
            binding != null -> {
                val expr = SwiftState.bindingValueExpr(binding, "String", "\"\"", node, ctx)
                writer.block("AsyncImage(url: URL(string: $expr))") {
                    writer.line("phase in")
                    writer.block("switch phase") {
                        writer.line("case .success(let image):")
                        writer.indented {
                            writer.line("image.resizable().aspectRatio(contentMode: $contentMode)")
                        }
                        writer.line("case .failure:")
                        writer.indented { writer.line("Image(systemName: \"photo\")") }
                        writer.line("default:")
                        writer.indented { writer.line("ProgressView()") }
                    }
                }
                ctx.loss(SwiftLosses.IMAGE_ASYNC)
            }

            resolved.isEmpty() -> {
                writer.block("ZStack") {
                    writer.line("RoundedRectangle(cornerRadius: Theme.radiusMedium)")
                    writer.line(".fill(theme.surfaceVariant)")
                    writer.line("Image(systemName: \"photo\")")
                    writer.line(".foregroundStyle(theme.onSurfaceVariant)")
                }
                ctx.diagnostic(
                    "swiftui.image-missing-src",
                    "error",
                    "Image has no src; a placeholder symbol was rendered.",
                    node.id,
                )
            }

            isRemote(resolved) -> {
                writer.block("AsyncImage(url: URL(string: " + SwiftNames.stringLiteral(resolved) + "))") {
                    writer.line("phase in")
                    writer.block("switch phase") {
                        writer.line("case .success(let image):")
                        writer.indented {
                            writer.line("image.resizable().aspectRatio(contentMode: $contentMode)")
                        }
                        writer.line("case .failure:")
                        writer.indented { writer.line("Image(systemName: \"photo\")") }
                        writer.line("default:")
                        writer.indented { writer.line("ProgressView()") }
                    }
                }
                ctx.loss(SwiftLosses.IMAGE_ASYNC)
            }

            else -> {
                writer.line("Image(" + SwiftNames.stringLiteral(resolved) + ")")
                writer.line(".resizable()")
                writer.line(".aspectRatio(contentMode: $contentMode)")
            }
        }
        val modifiers = SwiftLayout.modifiers(node, ctx).toMutableList()
        if (!SwiftValues.has(node, "cornerRadius")) {
            modifiers += "clipShape(RoundedRectangle(cornerRadius: Theme.radiusMedium))"
        }
        writer.modifiers(modifiers)
    }

    /** SF Symbol image with size, weight and rendering mode. */
    public fun renderIcon(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val icon = SwiftValues.firstString(node, "icon", "name", "src").ifEmpty { "help" }
        val symbol = SwiftSymbols.symbolOrFallback(icon)
        if (!SwiftSymbols.has(icon)) {
            ctx.diagnostic(
                "swiftui.icon-unknown",
                "warning",
                "Icon '$icon' has no SF Symbol mapping; a placeholder was rendered.",
                node.id,
            )
        }
        writer.line("Image(systemName: " + SwiftNames.stringLiteral(symbol) + ")")
        val size = SwiftValues.number(node, "size") ?: SwiftValues.number(node, "width")
        val modifiers = mutableListOf<String>()
        if (size != null) {
            modifiers += "font(.system(size: " + SwiftValues.doubleLiteral(size) + "))"
        }
        val weight = SwiftValues.fontWeightExpr(node)
        if (weight != null && size == null) modifiers += "fontWeight($weight)"
        if (SwiftValues.bool(node, "filled")) modifiers += "symbolVariant(.fill)"
        val rendering = SwiftValues.string(node, "renderingMode").lowercase()
        when (rendering) {
            "hierarchical" -> modifiers += "symbolRenderingMode(.hierarchical)"
            "palette" -> modifiers += "symbolRenderingMode(.palette)"
            "multicolor" -> modifiers += "symbolRenderingMode(.multicolor)"
            "monochrome" -> modifiers += "symbolRenderingMode(.monochrome)"
        }
        writer.modifiers(modifiers)
        SwiftLayout.writeModifiers(node, ctx, writer)
        ctx.loss(SwiftLosses.ICON_SYMBOL)
    }

    /** Circular avatar: async image, asset image or initials. */
    public fun renderAvatar(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val name = SwiftValues.firstString(node, "label", "name", "text", "contentDescription")
        val src = SwiftValues.firstString(node, "src", "url", "image")
        val size = SwiftValues.number(node, "size") ?: SwiftValues.number(node, "width") ?: 40.0
        val sizeLiteral = SwiftValues.doubleLiteral(size)
        when {
            src.isNotEmpty() && isRemote(src) -> {
                writer.block("AsyncImage(url: URL(string: " + SwiftNames.stringLiteral(src) + "))") {
                    writer.line("phase in")
                    writer.block("switch phase") {
                        writer.line("case .success(let image):")
                        writer.indented {
                            writer.line("image.resizable().aspectRatio(contentMode: .fill)")
                        }
                        writer.line("default:")
                        writer.indented {
                            writer.line("Text(" + SwiftNames.stringLiteral(SwiftNodeRenderer.initials(name)) + ")")
                        }
                    }
                }
                ctx.loss(SwiftLosses.IMAGE_ASYNC)
            }

            src.isNotEmpty() -> {
                writer.line("Image(" + SwiftNames.stringLiteral(src) + ")")
                writer.line(".resizable()")
                writer.line(".aspectRatio(contentMode: .fill)")
            }

            else -> {
                writer.block("ZStack") {
                    writer.line("Circle()")
                    writer.line(".fill(theme.primaryContainer)")
                    writer.line("Text(" + SwiftNames.stringLiteral(SwiftNodeRenderer.initials(name)) + ")")
                    writer.line(
                        ".font(.system(size: " + SwiftValues.doubleLiteral(size * 0.4) + ", weight: .semibold))",
                    )
                    writer.line(".foregroundStyle(theme.onPrimaryContainer)")
                }
            }
        }
        val modifiers = mutableListOf<String>()
        modifiers += "frame(width: $sizeLiteral, height: $sizeLiteral)"
        modifiers += "clipShape(Circle())"
        val border = SwiftValues.colorExpr(node.prop("borderColor"))
        if (border != null) modifiers += "overlay(Circle().stroke($border, lineWidth: 2))"
        writer.modifiers(modifiers)
        val layoutModifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("frame(") }
        writer.modifiers(layoutModifiers)
    }

    /** Capsule count badge or dot. */
    public fun renderBadge(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val count = SwiftValues.number(node, "value") ?: SwiftValues.number(node, "count")
        val text = SwiftValues.firstString(node, "text", "label")
        val max = SwiftValues.number(node, "max")?.toInt() ?: 99
        val display =
            when {
                text.isNotEmpty() -> text
                count != null && count > max -> "$max+"
                count != null -> count.toInt().toString()
                else -> ""
            }
        if (display.isEmpty()) {
            writer.line("Circle()")
            writer.line(".fill(theme.error)")
            writer.line(".frame(width: 8, height: 8)")
        } else {
            writer.line("Text(" + SwiftNames.stringLiteral(display) + ")")
            writer.line(".font(.caption2.weight(.bold))")
            writer.line(".foregroundStyle(theme.onError)")
            writer.line(".padding(.horizontal, 6)")
            writer.line(".padding(.vertical, 2)")
            writer.line(".background(theme.error, in: Capsule())")
        }
        SwiftLayout.writeModifiers(node, ctx, writer)
        SwiftNodeRenderer.renderChildren(node, ctx, writer)
    }

    /** Native progress bar or ring, determinate or indeterminate. */
    public fun renderProgress(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        val min = SwiftValues.number(node, "min") ?: 0.0
        val max = SwiftValues.number(node, "max") ?: 1.0
        val value = SwiftValues.number(node, "value")
        val circular = SwiftValues.string(node, "variant").lowercase() in setOf("circular", "ring")
        val label = SwiftValues.firstString(node, "label", "text")
        when {
            value == null && label.isNotEmpty() -> {
                writer.block("ProgressView") {
                    writer.line("Text(" + SwiftNames.stringLiteral(label) + ")")
                }
            }

            value == null -> {
                writer.line("ProgressView()")
            }

            else -> {
                val clamped = value.coerceIn(min, maxOf(min, max))
                val total = max - min
                val adjusted = clamped - min
                writer.line(
                    "ProgressView(value: " + SwiftValues.doubleLiteral(adjusted) +
                        ", total: " + SwiftValues.doubleLiteral(if (total <= 0.0) 1.0 else total) + ")",
                )
            }
        }
        if (circular) {
            writer.line(".progressViewStyle(.circular)")
        } else if (value != null) {
            writer.line(".progressViewStyle(.linear)")
        }
        val tint = SwiftValues.colorExpr(node.prop("color"))
        if (tint != null) writer.line(".tint($tint)")
        val modifiers =
            SwiftLayout
                .modifiers(node, ctx)
                .filter { !it.startsWith("foregroundStyle(") }
        writer.modifiers(modifiers)
        ctx.loss(SwiftLosses.PROGRESS_STYLE)
    }
}
