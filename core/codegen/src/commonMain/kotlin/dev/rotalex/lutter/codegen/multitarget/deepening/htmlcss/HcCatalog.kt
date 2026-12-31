package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

/** Aggregated catalog of deepened HTML kind specifications. */
public object HcCatalog {
    /** Every kind specification in catalog order. */
    public val specs: List<HcKindSpec> = HcDispatch.kinds.mapNotNull { HcDispatch.spec(it) }

    /** Specifications grouped by category. */
    public fun byCategory(): Map<String, List<HcKindSpec>> = specs.groupBy { it.category }

    /** Interactive kind specifications. */
    public fun interactive(): List<HcKindSpec> = specs.filter { it.kind in HcA11y.interactiveKinds }

    /** Container kind specifications that render children. */
    public fun containers(): List<HcKindSpec> = specs.filter { it.rendersChildren }

    /** Leaf kind specifications. */
    public fun leaves(): List<HcKindSpec> = specs.filter { !it.rendersChildren }

    /** Total declared variant count across kinds. */
    public fun variantCount(): Int = specs.sumOf { it.variants.size }

    /** Total declared loss message count across kinds. */
    public fun lossCount(): Int = specs.sumOf { it.lossMessages.size }

    /** Kinds whose element is a void element. */
    public fun voidKinds(): List<HcKindSpec> = specs.filter { it.isVoid }

    /** Markdown catalog table for documentation. */
    public fun markdownTable(options: HcOptions = HcOptions()): String {
        val lines = mutableListOf<String>()
        lines += "| Kind | Element | Category | Variants | Class |"
        lines += "| --- | --- | --- | --- | --- |"
        for (spec in specs) {
            lines += "| " + spec.kind + " | " + spec.element + " | " + spec.category +
                " | " + spec.variants.size + " | ." +
                HcNames.className(spec.kind, options.classPrefix) + " |"
        }
        return lines.joinToString("\n") + "\n"
    }

    /** Coverage check against the canonical kind list. */
    public fun missingKinds(canonical: List<String>): List<String> =
        canonical.filter { kind -> specs.none { it.kind == kind } }
}
