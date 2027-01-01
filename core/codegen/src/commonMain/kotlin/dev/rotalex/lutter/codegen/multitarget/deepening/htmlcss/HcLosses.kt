package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Declared-loss analysis for the HTML and CSS target. */
public object HcLosses {
    /** Losses declared by every node in a tree. */
    public fun forTree(root: MtNode): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        hcWalk(root) { node, _ -> out += HcDispatch.losses(node) }
        return out.distinctBy { it.code + "|" + it.kind + "|" + it.message }
    }

    /** Losses for a whole document including token problems. */
    public fun forDocument(document: MtDocument): List<HcLoss> {
        val out = mutableListOf<HcLoss>()
        for (screen in document.screens) out += forTree(screen.root)
        for (component in document.components) out += forTree(component.root)
        for (token in HcCssTokens.missingTokens(document)) {
            out +=
                HcLoss(
                    "htmlcss.missing-token",
                    "Theme",
                    "Token " + token + " is referenced but not defined; the var() fallback chain is used.",
                )
        }
        for (cycle in HcCssTokens.tokenCycles(document.theme)) {
            out +=
                HcLoss(
                    "htmlcss.token-cycle",
                    "Theme",
                    "Token reference cycle: " + cycle.joinToString(" -> "),
                    "error",
                )
        }
        return out.distinctBy { it.code + "|" + it.kind + "|" + it.message }
    }

    /** Loss code for a kind and a short slug. */
    public fun code(
        kind: String,
        slug: String,
    ): String = "htmlcss." + HcNames.kebab(kind) + "." + HcNames.kebab(slug)

    /** Groups losses by severity for reporting. */
    public fun bySeverity(losses: List<HcLoss>): Map<String, List<HcLoss>> = losses.groupBy { it.severity }

    /** Markdown loss report grouped by kind. */
    public fun markdownReport(losses: List<HcLoss>): String {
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
    public fun hasErrors(losses: List<HcLoss>): Boolean = losses.any { it.severity == "error" }
}
