package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** Media queries, container queries and adaptive layout rules. */
public object HcCssResponsive {
    /** Rules that adapt the page shell at each viewport breakpoint. */
    public fun shellMediaQueries(options: HcOptions): String {
        val prefix = options.classPrefix
        val out = StringBuilder()
        for (bp in options.breakpoints.filter { it.minWidthPx > 0 }) {
            out.append("@media ").append(bp.mediaCondition()).append(" {\n")
            out.append("  .").append(prefix).append("-scaffold {\n")
            out.append("    --columns: ").append(bp.columns).append(";\n")
            out.append("    --gutter: ").append(bp.gutterPx).append("px;\n")
            out.append("  }\n")
            out.append("  .").append(prefix).append("-grid {\n")
            out
                .append("    grid-template-columns: repeat(")
                .append(minOf(bp.columns, 6))
                .append(", minmax(0, 1fr));\n")
            out.append("  }\n")
            if (bp.minWidthPx >= 840) {
                out.append("  .").append(prefix).append("-bottom-bar {\n")
                out.append("    display: none;\n")
                out.append("  }\n")
                out.append("  .").append(prefix).append("-scaffold__rail {\n")
                out.append("    display: flex;\n")
                out.append("  }\n")
            }
            if (bp.minWidthPx >= 1200) {
                out.append("  .").append(prefix).append("-scaffold__content {\n")
                out.append("    max-width: 1200px;\n")
                out.append("    margin-inline: auto;\n")
                out.append("  }\n")
            }
            out.append("}\n")
        }
        return out.toString()
    }

    /** Container query rules for card-like components. */
    public fun containerQueries(options: HcOptions): String {
        if (!options.includeContainerQueries) return ""
        val prefix = options.classPrefix
        val out = StringBuilder()
        out
            .append(".")
            .append(prefix)
            .append("-card, .")
            .append(prefix)
            .append("-list-item {\n")
        out.append("  container-type: inline-size;\n")
        out.append("  container-name: ").append(prefix).append("-card;\n")
        out.append("}\n")
        for (bp in options.containerBreakpoints.filter { it.minWidthPx > 0 }) {
            out.append("@container ").append(bp.containerCondition(prefix + "-card")).append(" {\n")
            out.append("  .").append(prefix).append("-card__body {\n")
            out.append("    display: grid;\n")
            out.append("    grid-template-columns: repeat(").append(bp.columns).append(", minmax(0, 1fr));\n")
            out.append("    gap: ").append(bp.gutterPx).append("px;\n")
            out.append("  }\n")
            if (bp.minWidthPx >= 560) {
                out.append("  .").append(prefix).append("-list-item__supporting {\n")
                out.append("    display: block;\n")
                out.append("  }\n")
            }
            out.append("}\n")
        }
        return out.toString()
    }

    /** Hover-capable pointer refinements. */
    public fun hoverQueries(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media (hover: hover) and (pointer: fine) {"
        lines += "  ." + prefix + "-button:hover, ." + prefix + "-chip:hover {"
        lines += "    filter: brightness(1.06);"
        lines += "  }"
        lines += "  ." + prefix + "-card--clickable:hover {"
        lines += "    box-shadow: var(--elevation-level2);"
        lines += "  }"
        lines += "  ." + prefix + "-list-item--navigable:hover {"
        lines += "    background: var(--color-surface-variant);"
        lines += "  }"
        lines += "}"
        lines += "@media (pointer: coarse) {"
        lines += "  ." + prefix + "-button, ." + prefix + "-chip, ." + prefix + "-list-item {"
        lines += "    min-height: 48px;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Orientation and aspect-ratio adaptations. */
    public fun orientationQueries(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media (orientation: landscape) and (max-height: 500px) {"
        lines += "  ." + prefix + "-top-bar {"
        lines += "    min-height: 48px;"
        lines += "  }"
        lines += "  ." + prefix + "-fab {"
        lines += "    bottom: 16px;"
        lines += "  }"
        lines += "}"
        lines += "@media (min-aspect-ratio: 21 / 9) {"
        lines += "  ." + prefix + "-scaffold__content {"
        lines += "    max-width: 1440px;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Breakpoint name a node declares for its responsive behavior. */
    public fun nodeBreakpoint(node: MtNode): String = HcProps.text(node, "breakpoint", "medium")

    /** Per-node responsive declarations keyed by breakpoint name. */
    public fun nodeMediaRules(
        node: MtNode,
        selector: String,
        options: HcOptions,
    ): String {
        val hideBelow = HcProps.text(node, "hideBelow")
        val hideAbove = HcProps.text(node, "hideAbove")
        if (hideBelow.isBlank() && hideAbove.isBlank()) return ""
        val out = StringBuilder()
        for (bp in options.breakpoints) {
            if (bp.name == hideBelow && bp.minWidthPx > 0) {
                out.append("@media (max-width: ").append(bp.minWidthPx - 1).append("px) {\n")
                out.append("  ").append(selector).append(" { display: none; }\n")
                out.append("}\n")
            }
            if (bp.name == hideAbove && bp.minWidthPx > 0) {
                out.append("@media ").append(bp.mediaCondition()).append(" {\n")
                out.append("  ").append(selector).append(" { display: none; }\n")
                out.append("}\n")
            }
        }
        return out.toString()
    }

    /** Fluid type scale rules using clamp between breakpoints. */
    public fun fluidTypeCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val scales =
            listOf(
                Triple("display", 32.0, 57.0),
                Triple("title", 22.0, 28.0),
                Triple("headline", 20.0, 24.0),
                Triple("body", 15.0, 16.0),
                Triple("caption", 12.0, 12.0),
            )
        val out = StringBuilder()
        for ((name, min, max) in scales) {
            out
                .append(".")
                .append(prefix)
                .append("-text--")
                .append(name)
                .append(" {\n")
            out.append("  font-size: ").append(HcValues.fluidClamp(min, max)).append(";\n")
            out.append("}\n")
        }
        return out.toString()
    }
}
