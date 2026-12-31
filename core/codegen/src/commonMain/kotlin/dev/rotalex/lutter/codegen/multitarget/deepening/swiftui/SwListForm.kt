package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** List, form and section builder generation. */
public object SwListForm {
    /** List style expression for a list variant. */
    public fun listStyle(variant: String): String =
        when (variant) {
            "plain" -> ".plain"
            "inset" -> ".inset"
            "grouped" -> ".grouped"
            "insetGrouped" -> ".insetGrouped"
            "sidebar" -> ".sidebar"
            else -> ".automatic"
        }

    /** Section header and footer lines for a list or form node. */
    public fun sectionLines(
        node: MtNode,
        indent: String,
    ): List<String> {
        val header = SwProps.text(node, "header")
        val footer = SwProps.text(node, "footer")
        if (header.isBlank() && footer.isBlank()) return emptyList()
        val lines = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (header.isNotBlank()) {
            args += "header: Text(" + SwNames.stringLiteral(header) + ")"
        }
        if (footer.isNotBlank()) {
            args += "footer: Text(" + SwNames.stringLiteral(footer) + ")"
        }
        lines += indent + "Section(" + args.joinToString(", ") + ") {"
        return lines
    }

    /** Swipe action modifiers for a list item node. */
    public fun swipeModifiers(node: MtNode): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        val deleteAction = SwProps.text(node, "onDelete")
        if (deleteAction.isNotBlank()) {
            out +=
                SwModifier(
                    "swipeActions",
                    "edge: .trailing, allowsFullSwipe: true",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        val archiveAction = SwProps.text(node, "onArchive")
        if (archiveAction.isNotBlank()) {
            out +=
                SwModifier(
                    "swipeActions",
                    "edge: .leading, allowsFullSwipe: false",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        return out
    }

    /** Form field wrapper lines with validation message support. */
    public fun fieldLines(
        node: MtNode,
        indent: String,
    ): List<String> {
        val error = SwProps.text(node, "errorText")
        if (error.isBlank()) return emptyList()
        return listOf(
            indent + "Text(" + SwNames.stringLiteral(error) + ")",
            indent + "    .font(.caption)",
            indent + "    .foregroundStyle(Color.red)",
        )
    }

    /** True when a container should render as a Form. */
    public fun isForm(node: MtNode): Boolean {
        if (SwProps.bool(node, "form")) return true
        var fields = 0
        var submits = 0
        swWalk(node) { current, _ ->
            if (current.kind in setOf("TextField", "Switch", "Checkbox", "Slider")) fields++
            if (current.kind == "Button" && SwProps.text(current, "onClick") == "submit") submits++
        }
        return fields >= 2 && submits >= 1
    }

    /** Grid column expressions for a grid node. */
    public fun gridColumns(node: MtNode): String {
        val columns = SwProps.int(node, "columns", 0)
        val minCell = SwProps.num(node, "minCellWidth", 0.0)
        val gap = SwProps.num(node, "gap", 12.0)
        return when {
            columns > 0 -> {
                "Array(repeating: GridItem(.flexible(), spacing: " +
                    SwValues.number(gap) + "), count: " + columns + ")"
            }

            minCell > 0.0 -> {
                "[GridItem(.adaptive(minimum: " + SwValues.number(minCell) +
                    "), spacing: " + SwValues.number(gap) + ")]"
            }

            else -> {
                "[GridItem(.adaptive(minimum: 160), spacing: " +
                    SwValues.number(gap) + ")]"
            }
        }
    }

    /** Searchable modifier for a list node with a search prop. */
    public fun searchableModifier(
        node: MtNode,
        ctx: SwContext,
    ): SwModifier? {
        if (!SwProps.bool(node, "searchable")) return null
        val decl =
            ctx.registerState(
                SwStateDecl("State", SwNames.stateName(node, "searchText"), "String", "\"\""),
            )
        return SwModifier(
            "searchable",
            "text: " + decl.binding() + ", prompt: " +
                SwNames.stringLiteral(SwProps.text(node, "searchPrompt", "Search")),
            SwModifiers.Rank.INTERACTION,
        )
    }

    /** Refreshable modifier for a scrollable collection node. */
    public fun refreshableModifier(node: MtNode): SwModifier? {
        val action = SwProps.text(node, "onRefresh")
        if (action.isBlank()) return null
        return SwModifier(
            "refreshable",
            "",
            SwModifiers.Rank.INTERACTION,
        )
    }
}
