package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Form semantics: fieldsets, validation attributes and submission wiring. */
public object HcForms {
    /** Validation attributes for a text field node. */
    public fun validationAttrs(node: MtNode): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        val pattern = HcProps.text(node, "pattern")
        if (pattern.isNotBlank()) out += HcAttr("pattern", pattern)
        val minLength = HcProps.int(node, "minLength", 0)
        if (minLength > 0) out += HcAttr("minlength", minLength.toString())
        val min = HcProps.num(node, "min", Double.NaN)
        if (!min.isNaN()) out += HcAttr("min", HcValues.number(min))
        val max = HcProps.num(node, "max", Double.NaN)
        if (!max.isNaN()) out += HcAttr("max", HcValues.number(max))
        val step = HcProps.num(node, "step", 0.0)
        if (step > 0.0) out += HcAttr("step", HcValues.number(step))
        val title = HcProps.text(node, "validationMessage")
        if (title.isNotBlank()) out += HcAttr("title", title)
        return out
    }

    /** Field name attribute derived from label or binding path. */
    public fun fieldName(node: MtNode): String {
        val explicit = HcProps.text(node, "name")
        if (explicit.isNotBlank()) return explicit
        val binding =
            HcProps.bindingPath(node, "value")
                ?: HcProps.bindingPath(node, "checked")
        if (binding != null) return binding.substringAfterLast('.')
        val label = HcProps.text(node, "label")
        if (label.isNotBlank()) return HcNames.camel(label)
        return HcNames.camel(node.id.value)
    }

    /** Groups consecutive field nodes under fieldset legends by section prop. */
    public fun fieldsetSections(root: MtNode): Map<String, List<MtNode>> {
        val sections = linkedMapOf<String, MutableList<MtNode>>()
        hcWalk(root) { node, _ ->
            if (node.kind in setOf("TextField", "Switch", "Checkbox", "Slider")) {
                val section = HcProps.text(node, "section", "Fields")
                sections.getOrPut(section) { mutableListOf() } += node
            }
        }
        return sections
    }

    /** Form element attributes for a form container node. */
    public fun formAttrs(node: MtNode): List<HcAttr> {
        val out = mutableListOf<HcAttr>()
        out += HcAttr("method", HcProps.text(node, "method", "post"))
        val action = HcProps.text(node, "action")
        if (action.isNotBlank()) out += HcAttr("action", HcEscape.safeUrl(action))
        if (HcProps.bool(node, "noValidate")) out += HcAttr("novalidate")
        val autocomplete = HcProps.text(node, "autocomplete")
        if (autocomplete.isNotBlank()) out += HcAttr("autocomplete", autocomplete)
        out += HcAttr("data-lutter-form", "true")
        return out
    }

    /** Select element markup for an options list prop. */
    public fun selectMarkup(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        val options = (node.prop("options") as? MtValue.ListValue)?.items ?: emptyList()
        val selected = HcProps.text(node, "value")
        val lines = mutableListOf<String>()
        val pad = ctx.indent(indent)
        val id = HcNames.idFor(node, ctx.options.classPrefix) + "-input"
        lines += pad + "<label for=\"" + HcEscape.attr(id) + "\">" +
            HcEscape.text(HcProps.text(node, "label")) + "</label>"
        lines += pad + "<select id=\"" + HcEscape.attr(id) + "\" name=\"" +
            HcEscape.attr(fieldName(node)) + "\">"
        for (option in options) {
            val value = (option as? MtValue.Text)?.value ?: continue
            val isSelected = value == selected
            lines += ctx.indent(indent + 1) + "<option value=\"" + HcEscape.attr(value) +
                "\"" +
                if (isSelected) {
                    " selected"
                } else {
                    "" + ">" +
                        HcEscape.text(value) + "</option>"
                }
        }
        lines += pad + "</select>"
        return lines.joinToString("\n")
    }

    /** Radio group markup for an options list prop. */
    public fun radioGroupMarkup(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        val options = (node.prop("options") as? MtValue.ListValue)?.items ?: emptyList()
        val selected = HcProps.text(node, "value")
        val name = fieldName(node)
        val lines = mutableListOf<String>()
        val pad = ctx.indent(indent)
        lines += pad + "<fieldset>"
        lines += ctx.indent(indent + 1) + "<legend>" +
            HcEscape.text(HcProps.text(node, "label")) + "</legend>"
        for ((index, option) in options.withIndex()) {
            val value = (option as? MtValue.Text)?.value ?: continue
            val id = name + "-" + index
            val checked = if (value == selected) " checked" else ""
            lines += ctx.indent(indent + 1) + "<label for=\"" + HcEscape.attr(id) + "\">" +
                "<input type=\"radio\" id=\"" + HcEscape.attr(id) + "\" name=\"" +
                HcEscape.attr(name) + "\" value=\"" + HcEscape.attr(value) + "\"" + checked +
                "> " + HcEscape.text(value) + "</label>"
        }
        lines += pad + "</fieldset>"
        return lines.joinToString("\n")
    }
}
