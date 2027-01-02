package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

/** Aggregated catalog of deepened SwiftUI kind specifications. */
public object SwCatalog {
    /** Every kind specification in catalog order. */
    public val specs: List<SwKindSpec> = SwDispatch.kinds.mapNotNull { SwDispatch.spec(it) }

    /** Specifications grouped by category. */
    public fun byCategory(): Map<String, List<SwKindSpec>> = specs.groupBy { it.category }

    /** Interactive kind specifications. */
    public fun interactive(): List<SwKindSpec> = specs.filter { it.kind in SwA11y.interactiveKinds }

    /** Container kind specifications that render children. */
    public fun containers(): List<SwKindSpec> = specs.filter { it.rendersChildren }

    /** Leaf kind specifications. */
    public fun leaves(): List<SwKindSpec> = specs.filter { !it.rendersChildren }

    /** Total declared variant count across kinds. */
    public fun variantCount(): Int = specs.sumOf { it.variants.size }

    /** Total declared loss message count across kinds. */
    public fun lossCount(): Int = specs.sumOf { it.lossMessages.size }

    /** Stateful kind specifications. */
    public fun stateful(): List<SwKindSpec> = specs.filter { it.kind in SwState.statefulKinds }

    /** Markdown catalog table for documentation. */
    public fun markdownTable(): String {
        val lines = mutableListOf<String>()
        lines += "| Kind | View | Category | Variants |"
        lines += "| --- | --- | --- | --- |"
        for (spec in specs) {
            lines += "| " + spec.kind + " | " + spec.view + " | " + spec.category +
                " | " + spec.variants.size + " |"
        }
        return lines.joinToString("\n") + "\n"
    }

    /** Coverage check against the canonical kind list. */
    public fun missingKinds(canonical: List<String>): List<String> =
        canonical.filter { kind -> specs.none { it.kind == kind } }
}
