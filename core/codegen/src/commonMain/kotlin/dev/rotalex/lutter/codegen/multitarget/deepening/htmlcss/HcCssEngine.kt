package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Stylesheet assembly: layers, reset, kind rules and adaptations. */
public object HcCssEngine {
    /** One CSS rule with a selector and declarations. */
    public data class Rule(
        val selector: String,
        val decls: List<HcDecl>,
    ) {
        /** Renders the rule block. */
        public fun render(indent: String = ""): String {
            val out = StringBuilder()
            out.append(indent).append(selector).append(" {\n")
            for (decl in decls) {
                out
                    .append(indent)
                    .append("  ")
                    .append(decl.render())
                    .append('\n')
            }
            out.append(indent).append("}\n")
            return out.toString()
        }
    }

    /** Parses a semicolon declaration string into declarations. */
    public fun parseDecls(css: String): List<HcDecl> =
        css.split(';').mapNotNull { part ->
            val trimmed = part.trim()
            if (trimmed.isEmpty()) {
                null
            } else {
                val colon = trimmed.indexOf(':')
                if (colon <= 0) {
                    null
                } else {
                    HcDecl(trimmed.substring(0, colon).trim(), trimmed.substring(colon + 1).trim())
                }
            }
        }

    /** Specificity tuple of a simple selector as a comparable score. */
    public fun specificity(selector: String): Int {
        var score = 0
        for (ch in selector) {
            when (ch) {
                '#' -> score += 100
                '.', '[', ':' -> score += 10
                else -> Unit
            }
        }
        val elements =
            selector.split(' ', '>', '+', '~').count {
                it.isNotEmpty() && it.first().isLetter()
            }
        return score + elements
    }

    /** Removes rules with identical selector and declarations. */
    public fun dedupeRules(rules: List<Rule>): List<Rule> {
        val seen = mutableSetOf<String>()
        return rules.filter { rule ->
            seen.add(rule.selector + "|" + rule.decls.joinToString(";") { it.render() })
        }
    }

    /** Merges rules sharing a selector, later declarations winning. */
    public fun mergeRules(rules: List<Rule>): List<Rule> {
        val bySelector = linkedMapOf<String, MutableList<HcDecl>>()
        for (rule in rules) {
            val existing = bySelector.getOrPut(rule.selector) { mutableListOf() }
            for (decl in rule.decls) {
                existing.removeAll { it.property == decl.property }
                existing += decl
            }
        }
        return bySelector.entries.map { (selector, decls) -> Rule(selector, decls.toList()) }
    }

    /** Modern reset and base element rules. */
    public fun resetCss(options: HcOptions): String {
        val lines = mutableListOf<String>()
        lines += "*, *::before, *::after {"
        lines += "  box-sizing: border-box;"
        lines += "}"
        lines += "body {"
        lines += "  margin: 0;"
        lines += "  font-family: system-ui, -apple-system, \"Segoe UI\", Roboto, sans-serif;"
        lines += "  background: var(--color-background);"
        lines += "  color: var(--color-on-background);"
        lines += "  line-height: 1.5;"
        lines += "  -webkit-font-smoothing: antialiased;"
        lines += "}"
        lines += "img, svg, video {"
        lines += "  display: block;"
        lines += "  max-width: 100%;"
        lines += "}"
        lines += "button, input, select, textarea {"
        lines += "  font: inherit;"
        lines += "  color: inherit;"
        lines += "}"
        lines += "h1, h2, h3, h4, h5, h6, p {"
        lines += "  margin: 0;"
        lines += "}"
        lines += "ul, ol {"
        lines += "  margin: 0;"
        lines += "  padding: 0;"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Utility rules for state classes shared across kinds. */
    public fun utilityCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += ".is-hidden {"
        lines += "  display: none;"
        lines += "}"
        lines += ".is-disabled {"
        lines += "  opacity: 0.5;"
        lines += "  pointer-events: none;"
        lines += "}"
        lines += ".is-loading {"
        lines += "  cursor: progress;"
        lines += "}"
        lines += "." + prefix + "-field {"
        lines += "  display: flex;"
        lines += "  flex-direction: column;"
        lines += "  gap: 6px;"
        lines += "}"
        lines += "." + prefix + "-field__label {"
        lines += "  font-size: 0.875rem;"
        lines += "  font-weight: 500;"
        lines += "}"
        lines += "." + prefix + "-field__supporting {"
        lines += "  font-size: 0.75rem;"
        lines += "  color: var(--color-on-surface-variant);"
        lines += "}"
        lines += "." + prefix + "-field__error {"
        lines += "  font-size: 0.75rem;"
        lines += "  color: var(--color-error);"
        lines += "}"
        lines += "." + prefix + "-icon {"
        lines += "  width: 24px;"
        lines += "  height: 24px;"
        lines += "  fill: currentColor;"
        lines += "  flex: none;"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Per-node override rules for nodes carrying responsive props. */
    public fun nodeOverrideCss(
        root: MtNode,
        options: HcOptions,
    ): String {
        val out = StringBuilder()
        hcWalk(root) { node, _ ->
            val selector = "#" + HcEscape.cssIdent(HcNames.idFor(node, options.classPrefix))
            out.append(HcCssResponsive.nodeMediaRules(node, selector, options))
        }
        return out.toString()
    }

    /** Complete component stylesheet for a document. */
    public fun stylesheet(
        document: MtDocument,
        options: HcOptions,
    ): String {
        val out = StringBuilder()
        if (options.cascadeLayers) {
            out.append("@layer reset, tokens, components, utilities, adaptations;\n")
        }

        fun layered(
            name: String,
            css: String,
        ) {
            if (css.isBlank()) return
            if (options.cascadeLayers) {
                out.append("@layer ").append(name).append(" {\n")
                out.append(css)
                out.append("}\n")
            } else {
                out.append(css)
            }
        }
        layered("reset", resetCss(options))
        layered("components", HcDispatch.allKindCss(options))
        layered("utilities", utilityCss(options) + HcA11y.focusCss(options.classPrefix))
        val adaptations = StringBuilder()
        adaptations.append(HcCssResponsive.shellMediaQueries(options))
        adaptations.append(HcCssResponsive.containerQueries(options))
        adaptations.append(HcCssResponsive.hoverQueries(options))
        adaptations.append(HcCssResponsive.orientationQueries(options))
        adaptations.append(HcCssResponsive.fluidTypeCss(options))
        adaptations.append(HcCssPrint.printCss(options))
        adaptations.append(HcCssPrint.forcedColorsCss(options))
        adaptations.append(HcCssPrint.reducedMotionCss(options))
        adaptations.append(HcCssPrint.contrastCss(options))
        adaptations.append(HcCssPrint.transparencyCss(options))
        for (screen in document.screens) {
            adaptations.append(nodeOverrideCss(screen.root, options))
        }
        layered("adaptations", adaptations.toString())
        val css = out.toString()
        return if (options.minifyCss) minify(css) else css
    }

    /** Conservative CSS minification preserving strings and calc spacing. */
    public fun minify(css: String): String {
        val out = StringBuilder()
        var inString = false
        var quote = ' '
        var previous = ' '
        for (ch in css) {
            if (inString) {
                out.append(ch)
                if (ch == quote && previous != '\\') inString = false
            } else if (ch == '"' || ch == '\'') {
                inString = true
                quote = ch
                out.append(ch)
            } else if (ch.isWhitespace()) {
                if (previous != ' ' && previous !in "{}:;,>") out.append(' ')
            } else {
                if (ch in "{}:;,>" && out.isNotEmpty() && out.last() == ' ') {
                    out.deleteAt(out.length - 1)
                }
                out.append(ch)
            }
            previous = if (ch.isWhitespace() && !inString) ' ' else ch
        }
        return out.toString().replace(";}", "}").trim() + "\n"
    }
}
