package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Declared-loss analysis for the SwiftUI target. */
public object SwLosses {
    /** Losses declared by every node in a tree. */
    public fun forTree(root: MtNode): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        swWalk(root) { node, _ -> out += SwDispatch.losses(node) }
        return out.distinctBy { it.code + "|" + it.kind + "|" + it.message }
    }

    /** Losses for a whole document including routes and tokens. */
    public fun forDocument(document: MtDocument): List<SwLoss> {
        val out = mutableListOf<SwLoss>()
        for (screen in document.screens) out += forTree(screen.root)
        for (component in document.components) out += forTree(component.root)
        for (route in SwNavigation.danglingRoutes(document)) {
            out +=
                SwLoss(
                    "swiftui.dangling-route",
                    "Navigation",
                    "Route " + route + " is referenced but no screen declares it.",
                )
        }
        for (token in SwTheme.missingTokens(document)) {
            out +=
                SwLoss(
                    "swiftui.missing-token",
                    "Theme",
                    "Token " + token + " is referenced but not defined; a fallback color is used.",
                )
        }
        return out.distinctBy { it.code + "|" + it.kind + "|" + it.message }
    }

    /** Loss code for a kind and a short slug. */
    public fun code(
        kind: String,
        slug: String,
    ): String = "swiftui." + kind.lowercase() + "." + slug

    /** Groups losses by severity for reporting. */
    public fun bySeverity(losses: List<SwLoss>): Map<String, List<SwLoss>> = losses.groupBy { it.severity }

    /** Markdown loss report grouped by kind. */
    public fun markdownReport(losses: List<SwLoss>): String {
        if (losses.isEmpty()) return "No declared losses.\n"
        val out = StringBuilder()
        out.append("Declared losses: ").append(losses.size).append("\n\n")
        for ((kind, group) in losses.groupBy { it.kind }.entries.sortedBy { it.key }) {
            out.append("## ").append(kind).append("\n\n")
            for (loss in group) {
                out
                    .append("- `")
                    .append(loss.code)
                    .append("` ")
                    .append(loss.message)
                    .append('\n')
            }
            out.append('\n')
        }
        return out.toString()
    }

    /** True when any loss has error severity. */
    public fun hasErrors(losses: List<SwLoss>): Boolean = losses.any { it.severity == "error" }
}
