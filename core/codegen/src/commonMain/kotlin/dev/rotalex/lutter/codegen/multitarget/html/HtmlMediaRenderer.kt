package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.PI

/**
 * Text and media kinds: Text maps to headings or paragraphs by style, Image
 * to a responsive img with srcset, Icon to inline SVG, Avatar to a circular
 * image or initials, Badge to a status pill and Progress to a bar or ring
 * with full ARIA value semantics.
 */
public object HtmlMediaRenderer {
    /** Dispatches media kinds. */
    public fun render(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        when (node.kind) {
            "Text" -> renderText(node, ctx, writer)
            "Image" -> renderImage(node, ctx, writer)
            "Icon" -> renderIcon(node, ctx, writer)
            "Avatar" -> renderAvatar(node, ctx, writer)
            "Badge" -> renderBadge(node, ctx, writer)
            "Progress" -> renderProgress(node, ctx, writer)
            else -> HtmlNodeRenderer.renderUnknown(node, ctx, writer)
        }
    }

    /** Heading when the style implies one, otherwise a paragraph or span. */
    public fun renderText(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val heading = HtmlA11y.headingLevel(node)
        val inline = HtmlValues.bool(node, "inline")
        val tag =
            when {
                heading != null -> "h$heading"
                inline -> "span"
                else -> "p"
            }
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val binding = HtmlValues.binding(node, "text")
        if (binding != null) {
            attrs["data-bind"] = binding
            ctx.loss(HtmlLosses.BINDING_STATIC)
        }
        writer.open(tag, attrs)
        val text = HtmlResources.resolveText(node, ctx.document)
        if (text.isNotEmpty()) writer.line(HtmlEscaping.text(text))
        HtmlNodeRenderer.renderChildren(node, ctx, writer)
        writer.close(tag)
    }

    /**
     * Responsive image. A srcset prop (list of width and url maps, or a raw
     * text value) and a sizes prop pass through after URL sanitising; unsafe
     * or missing sources render a labelled placeholder instead of a broken
     * image element.
     */
    public fun renderImage(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val rawSrc = HtmlValues.firstString(node, "src", "url", "image")
        val resourceSrc = resolveResource(rawSrc, ctx)
        val src = HtmlEscaping.safeUrl(resourceSrc)
        val alt =
            when {
                HtmlValues.has(node, "alt") -> HtmlValues.string(node, "alt")
                HtmlValues.bool(node, "decorative") -> ""
                else -> HtmlValues.string(node, "contentDescription")
            }
        if (src == null) {
            if (rawSrc.isNotEmpty()) {
                ctx.diagnostic(
                    "html.image-unsafe-src",
                    "error",
                    "Image src uses a disallowed scheme and was dropped.",
                    node.id,
                )
            }
            val attrs = HtmlLayout.commonAttrs(node, ctx, listOf("mt-image-placeholder"))
            attrs["role"] = "img"
            attrs["aria-label"] = alt.ifEmpty { "Image unavailable" }
            writer.open("div", attrs)
            writer.raw(HtmlIcons.svg("image", 32.0))
            writer.close("div")
            return
        }
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        attrs["src"] = src
        attrs["alt"] = alt
        srcsetAttr(node)?.let { attrs["srcset"] = it }
        val sizes = HtmlValues.string(node, "sizes")
        if (sizes.isNotEmpty()) attrs["sizes"] = sizes
        HtmlValues.number(node, "width")?.let { attrs["width"] = it.toInt().toString() }
        HtmlValues.number(node, "height")?.let { attrs["height"] = it.toInt().toString() }
        attrs["loading"] = if (HtmlValues.bool(node, "eager")) "eager" else "lazy"
        attrs["decoding"] = "async"
        val fit = HtmlValues.string(node, "contentScale").lowercase()
        if (fit in setOf("contain", "fill", "none", "scale-down")) {
            val style = attrs["style"]
            attrs["style"] = listOfNotNull(style, "object-fit: $fit").joinToString("; ")
        }
        ctx.loss(HtmlLosses.IMAGE_LOADING)
        writer.voidElement("img", attrs)
    }

    /** Builds a srcset attribute from a list prop or a raw text prop. */
    public fun srcsetAttr(node: MtNode): String? {
        val raw = node.prop("srcset") ?: return null
        return when (raw) {
            is MtValue.Text -> {
                val entries =
                    raw.value
                        .split(',')
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                val safe =
                    entries.filter { entry ->
                        val url = entry.substringBefore(' ')
                        HtmlEscaping.isSafeUrl(url)
                    }
                safe.joinToString(", ").ifEmpty { null }
            }

            is MtValue.ListValue -> {
                val entries =
                    raw.items.mapNotNull { item ->
                        when (item) {
                            is MtValue.MapValue -> {
                                val url =
                                    (item.entries["src"] as? MtValue.Text)?.value
                                        ?: (item.entries["url"] as? MtValue.Text)?.value
                                val width = (item.entries["width"] as? MtValue.Number)?.value
                                val density = (item.entries["density"] as? MtValue.Number)?.value
                                if (url == null || !HtmlEscaping.isSafeUrl(url)) {
                                    null
                                } else {
                                    when {
                                        width != null -> url + " " + width.toInt() + "w"
                                        density != null -> url + " " + HtmlValues.formatNumber(density) + "x"
                                        else -> url
                                    }
                                }
                            }

                            is MtValue.Text -> {
                                if (HtmlEscaping.isSafeUrl(item.value)) item.value else null
                            }

                            else -> {
                                null
                            }
                        }
                    }
                entries.joinToString(", ").ifEmpty { null }
            }

            else -> {
                null
            }
        }
    }

    /** Resolves a resource name to its declared value when one exists. */
    public fun resolveResource(
        src: String,
        ctx: HtmlRenderContext,
    ): String {
        if (src.isEmpty()) return src
        val resource =
            ctx.document.resources.firstOrNull {
                it.name == src && it.kind in setOf("image", "drawable", "asset")
            }
        return resource?.value ?: src
    }

    /** Inline SVG icon, decorative unless labelled. */
    public fun renderIcon(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val icon = HtmlValues.firstString(node, "icon", "name", "src").ifEmpty { "help" }
        val size =
            HtmlValues.number(node, "size")
                ?: HtmlValues.number(node, "width")
                ?: 24.0
        val label = HtmlA11y.labelFor(node)
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        if (label == null) attrs["aria-hidden"] = "true"
        ctx.loss(HtmlLosses.ICON_GLYPH)
        writer.open("span", attrs)
        writer.raw(HtmlIcons.svg(icon, size, label))
        writer.close("span")
    }

    /** Circular avatar: image when a source exists, initials otherwise. */
    public fun renderAvatar(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val name = HtmlValues.firstString(node, "label", "name", "text", "contentDescription")
        val rawSrc = HtmlValues.firstString(node, "src", "url", "image")
        val src = HtmlEscaping.safeUrl(resolveResource(rawSrc, ctx))
        val attrs = HtmlLayout.commonAttrs(node, ctx)
        val size = HtmlValues.number(node, "size") ?: HtmlValues.number(node, "width")
        if (size != null) {
            val style = attrs["style"]
            attrs["style"] =
                listOfNotNull(
                    style,
                    "width: " + HtmlValues.px(size),
                    "height: " + HtmlValues.px(size),
                ).joinToString("; ")
        }
        if (src != null) {
            writer.open("span", attrs)
            val imgAttrs =
                htmlAttrs(
                    "src" to src,
                    "alt" to name,
                    "loading" to "lazy",
                    "decoding" to "async",
                )
            writer.voidElement("img", imgAttrs)
            writer.close("span")
        } else {
            attrs["role"] = "img"
            if (name.isNotEmpty()) attrs["aria-label"] = name
            writer.element("span", attrs, HtmlNodeRenderer.initials(name))
        }
    }

    /** Count or dot badge with polite live announcement. */
    public fun renderBadge(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val count = HtmlValues.number(node, "value") ?: HtmlValues.number(node, "count")
        val text = HtmlValues.firstString(node, "text", "label")
        val max = HtmlValues.number(node, "max")?.toInt() ?: 99
        val display =
            when {
                text.isNotEmpty() -> text
                count != null && count > max -> "$max+"
                count != null -> count.toInt().toString()
                else -> ""
            }
        val extra = if (display.isEmpty()) listOf("mt-badge--dot") else emptyList()
        val attrs = HtmlLayout.commonAttrs(node, ctx, extra)
        if (display.isEmpty()) {
            val label = HtmlA11y.labelFor(node)
            if (label != null) attrs["aria-label"] = label else attrs["aria-hidden"] = "true"
        }
        writer.element("span", attrs, display)
        if (node.children.isNotEmpty()) HtmlNodeRenderer.renderChildren(node, ctx, writer)
    }

    /**
     * Determinate or indeterminate progress, as a bar by default and as an
     * SVG ring when the variant asks for circular. ARIA value attributes are
     * emitted by HtmlA11y; the visual fill is clamped to the range.
     */
    public fun renderProgress(
        node: MtNode,
        ctx: HtmlRenderContext,
        writer: HtmlWriter,
    ) {
        val min = HtmlValues.number(node, "min") ?: 0.0
        val max = HtmlValues.number(node, "max") ?: 1.0
        val value = HtmlValues.number(node, "value")
        val fraction =
            when {
                value == null -> null
                max <= min -> 0.0
                else -> ((value - min) / (max - min)).coerceIn(0.0, 1.0)
            }
        val circular = HtmlValues.string(node, "variant").lowercase() in setOf("circular", "ring")
        val extra = mutableListOf<String>()
        if (fraction == null) extra += "mt-progress--indeterminate"
        if (circular) extra += "mt-progress--circular"
        val attrs = HtmlLayout.commonAttrs(node, ctx, extra)
        val label = HtmlA11y.labelFor(node)
        if (label != null) attrs["aria-label"] = label
        ctx.loss(HtmlLosses.PROGRESS_ANIMATION)
        writer.open("div", attrs)
        if (circular) {
            writer.raw(circularRingSvg(fraction ?: 0.25))
        } else {
            val barAttrs = htmlAttrs("class" to "mt-progress__bar")
            if (fraction != null) {
                barAttrs["style"] = "width: " + HtmlValues.formatNumber(fraction * 100.0) + "%"
            }
            writer.element("div", barAttrs, "")
        }
        writer.close("div")
    }

    /** SVG ring markup for circular progress at the given fraction. */
    public fun circularRingSvg(fraction: Double): String {
        val radius = 20.0
        val circumference = 2.0 * PI * radius
        val dash = HtmlValues.formatNumber(circumference * fraction.coerceIn(0.0, 1.0))
        val total = HtmlValues.formatNumber(circumference)
        return "<svg class=\"mt-progress__ring\" width=\"48\" height=\"48\" viewBox=\"0 0 48 48\" " +
            "fill=\"none\" aria-hidden=\"true\">" +
            "<circle cx=\"24\" cy=\"24\" r=\"20\" stroke=\"var(--color-surface-variant)\" stroke-width=\"5\"/>" +
            "<circle cx=\"24\" cy=\"24\" r=\"20\" stroke=\"var(--color-primary)\" stroke-width=\"5\" " +
            "stroke-linecap=\"round\" stroke-dasharray=\"$dash $total\"/></svg>"
    }
}
