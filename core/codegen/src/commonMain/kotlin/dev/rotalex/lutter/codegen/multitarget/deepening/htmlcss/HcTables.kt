package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/** Semantic table generation from list and grid nodes with column props. */
public object HcTables {
    /** Column titles declared on a node, empty when not tabular. */
    public fun columns(node: MtNode): List<String> {
        val value = node.prop("columns") as? MtValue.ListValue ?: return emptyList()
        return value.items.mapNotNull { (it as? MtValue.Text)?.value }
    }

    /** True when a node should render as a table. */
    public fun isTable(node: MtNode): Boolean = HcProps.bool(node, "table") || columns(node).isNotEmpty()

    /** Table markup with caption, header row and body rows from children. */
    public fun tableMarkup(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        val cols = columns(node)
        val pad = ctx.indent(indent)
        val lines = mutableListOf<String>()
        val caption = HcProps.text(node, "caption").ifBlank { HcProps.text(node, "header") }
        lines += pad + "<table class=\"" + ctx.options.classPrefix + "-table\">"
        if (caption.isNotBlank()) {
            lines += ctx.indent(indent + 1) + "<caption>" + HcEscape.text(caption) + "</caption>"
        }
        if (cols.isNotEmpty()) {
            lines += ctx.indent(indent + 1) + "<thead>"
            lines += ctx.indent(indent + 2) + "<tr>"
            for (column in cols) {
                val sortable = HcProps.bool(node, "sortable")
                val sortAttr = if (sortable) " aria-sort=\"none\"" else ""
                lines += ctx.indent(indent + 3) + "<th scope=\"col\"" + sortAttr + ">" +
                    HcEscape.text(column) + "</th>"
            }
            lines += ctx.indent(indent + 2) + "</tr>"
            lines += ctx.indent(indent + 1) + "</thead>"
        }
        lines += ctx.indent(indent + 1) + "<tbody>"
        for (child in node.children) {
            lines += rowMarkup(child, ctx, indent + 2)
        }
        lines += ctx.indent(indent + 1) + "</tbody>"
        val footer = HcProps.text(node, "footer")
        if (footer.isNotBlank()) {
            lines += ctx.indent(indent + 1) + "<tfoot>"
            lines += ctx.indent(indent + 2) + "<tr><td colspan=\"" +
                cols.size.coerceAtLeast(1) + "\">" + HcEscape.text(footer) + "</td></tr>"
            lines += ctx.indent(indent + 1) + "</tfoot>"
        }
        lines += pad + "</table>"
        return lines.joinToString("\n")
    }

    /** One body row from a list item or generic child node. */
    public fun rowMarkup(
        node: MtNode,
        ctx: HcContext,
        indent: Int,
    ): String {
        val pad = ctx.indent(indent)
        val cells = mutableListOf<String>()
        val title = HcProps.firstText(node, "text", "title", "label")
        if (title.isNotBlank()) {
            cells += ctx.indent(indent + 1) + "<th scope=\"row\">" +
                HcEscape.text(title) + "</th>"
        }
        val supporting = HcProps.text(node, "supportingText")
        if (supporting.isNotBlank()) {
            cells += ctx.indent(indent + 1) + "<td>" + HcEscape.text(supporting) + "</td>"
        }
        val trailing = HcProps.text(node, "trailingText")
        if (trailing.isNotBlank()) {
            cells += ctx.indent(indent + 1) + "<td>" + HcEscape.text(trailing) + "</td>"
        }
        if (cells.isEmpty()) {
            val inner = HcDispatch.render(node, ctx, indent + 1)
            cells += ctx.indent(indent + 1) + "<td>\n" + inner + "\n" +
                ctx.indent(indent + 1) + "</td>"
        }
        return pad + "<tr>\n" + cells.joinToString("\n") + "\n" + pad + "</tr>"
    }

    /** Responsive table CSS with sticky header and zebra rows. */
    public fun tableCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "." + prefix + "-table {"
        lines += "  width: 100%;"
        lines += "  border-collapse: collapse;"
        lines += "  font-size: 0.875rem;"
        lines += "}"
        lines += "." + prefix + "-table caption {"
        lines += "  text-align: start;"
        lines += "  font-weight: 600;"
        lines += "  padding: 12px 16px;"
        lines += "}"
        lines += "." + prefix + "-table th, ." + prefix + "-table td {"
        lines += "  padding: 12px 16px;"
        lines += "  border-bottom: 1px solid var(--color-outline-variant);"
        lines += "  text-align: start;"
        lines += "}"
        lines += "." + prefix + "-table thead th {"
        lines += "  position: sticky;"
        lines += "  top: 0;"
        lines += "  background: var(--color-surface);"
        lines += "}"
        lines += "." + prefix + "-table tbody tr:nth-child(even) {"
        lines += "  background: var(--color-surface-variant);"
        lines += "}"
        lines += "@media (max-width: 599px) {"
        lines += "  ." + prefix + "-table {"
        lines += "    display: block;"
        lines += "    overflow-x: auto;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }
}
