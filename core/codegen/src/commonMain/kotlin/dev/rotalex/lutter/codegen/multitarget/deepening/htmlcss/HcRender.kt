package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Shared markup assembly helpers used by every kind emitter. */
public object HcRender {
    /** Opening tag text without indentation or trailing newline. */
    public fun openTag(
        element: String,
        attrs: List<HcAttr>,
    ): String {
        val rendered = HcCommon.dedupeAttrs(attrs).joinToString(" ") { it.render() }
        return if (rendered.isEmpty()) "<" + element + ">" else "<" + element + " " + rendered + ">"
    }

    /** Closing tag text. */
    public fun closeTag(element: String): String = "</" + element + ">"

    /** Class attribute for a list of class names, or null when empty. */
    public fun classAttr(classes: List<String>): HcAttr? {
        val cleaned = classes.filter { it.isNotBlank() }.distinct()
        return if (cleaned.isEmpty()) null else HcAttr("class", cleaned.joinToString(" "))
    }

    /** Style attribute for declarations, or null when empty. */
    public fun styleAttr(decls: List<HcDecl>): HcAttr? =
        if (decls.isEmpty()) null else HcAttr("style", HcCommon.inlineStyle(decls))

    /** Renders children through the dispatcher, one block per child. */
    public fun children(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String = node.children.joinToString("\n") { HcDispatch.render(it, ctx, indent) }

    /** Renders children assigned to one slot. */
    public fun slotChildren(
        node: MtNode,
        slot: String?,
        ctx: HcContext,
        indent: Int,
    ): String = node.childrenInSlot(slot).joinToString("\n") { HcDispatch.render(it, ctx, indent) }

    /** Wraps inner markup in an element at the given indent. */
    public fun wrap(
        element: String,
        attrs: List<HcAttr>,
        inner: String,
        ctx: HcContext,
        indent: Int,
    ): String {
        val pad = ctx.indent(indent)
        if (element in HcKindSpec.VOID_ELEMENTS) {
            return pad + openTag(element, attrs)
        }
        if (inner.isBlank()) {
            return pad + openTag(element, attrs) + closeTag(element)
        }
        if (!inner.contains('\n') && inner.length < 72) {
            return pad + openTag(element, attrs) + inner + closeTag(element)
        }
        return pad + openTag(element, attrs) + "\n" + inner + "\n" + pad + closeTag(element)
    }

    /** Escaped text content for a node prop. */
    public fun textContent(
        node: MtNode,
        prop: String,
    ): String = HcEscape.text(HcEscape.stripControls(HcProps.text(node, prop)))

    /** Inner markup combining optional text and rendered children. */
    public fun innerWithText(
        node: MtNode,
        textProp: String,
        ctx: HcContext,
        indent: Int,
    ): String {
        val parts = mutableListOf<String>()
        val text = textContent(node, textProp)
        if (text.isNotBlank()) parts += ctx.indent(indent) + text
        val rendered = children(node, ctx, indent)
        if (rendered.isNotBlank()) parts += rendered
        return parts.joinToString("\n")
    }

    /** Label element wrapping a form control with its visible label. */
    public fun labelledControl(
        node: MtNode,
        controlMarkup: String,
        ctx: HcContext,
        indent: Int,
        controlId: String,
    ): String {
        val label = HcProps.text(node, "label")
        if (label.isBlank()) return controlMarkup
        val pad = ctx.indent(indent)
        val labelClass = ctx.options.classPrefix + "-field__label"
        val required =
            if (HcProps.bool(node, "required")) {
                " <span aria-hidden=\"true\">*</span>"
            } else {
                ""
            }
        val lines = mutableListOf<String>()
        lines += pad + "<label class=\"" + labelClass + "\" for=\"" +
            HcEscape.attr(controlId) + "\">" + HcEscape.text(label) + required + "</label>"
        lines += controlMarkup
        val supporting = HcProps.text(node, "supportingText")
        if (supporting.isNotBlank()) {
            lines += pad + "<p class=\"" + ctx.options.classPrefix +
                "-field__supporting\" id=\"" + HcEscape.attr(controlId) +
                "-supporting\">" + HcEscape.text(supporting) + "</p>"
        }
        val error = HcProps.text(node, "errorText")
        if (error.isNotBlank()) {
            lines += pad + "<p class=\"" + ctx.options.classPrefix +
                "-field__error\" id=\"" + HcEscape.attr(controlId) +
                "-error\" role=\"alert\">" + HcEscape.text(error) + "</p>"
        }
        return lines.joinToString("\n")
    }

    /** Described-by ids for supporting and error text of a field. */
    public fun describedBy(
        node: MtNode,
        controlId: String,
    ): String? {
        val ids = mutableListOf<String>()
        if (HcProps.text(node, "supportingText").isNotBlank()) ids += controlId + "-supporting"
        if (HcProps.text(node, "errorText").isNotBlank()) ids += controlId + "-error"
        return if (ids.isEmpty()) null else ids.joinToString(" ")
    }

    /** Icon markup as an inline SVG symbol reference. */
    public fun iconMarkup(
        icon: String,
        ctx: HcContext,
        decorative: Boolean,
    ): String {
        val symbol = HcNames.kebab(icon)
        val hidden = if (decorative) " aria-hidden=\"true\"" else ""
        return "<svg class=\"" + ctx.options.classPrefix + "-icon\" focusable=\"false\"" +
            hidden + "><use href=\"#icon-" + HcEscape.attr(symbol) + "\"></use></svg>"
    }
}
