package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

/** Print, forced-colors, reduced-motion and contrast adaptations. */
public object HcCssPrint {
    /** Print stylesheet: paper layout, expanded links, hidden chrome. */
    public fun printCss(options: HcOptions): String {
        if (!options.includePrintStyles) return ""
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media print {"
        lines += "  :root {"
        lines += "    color-scheme: light;"
        lines += "  }"
        lines += "  body {"
        lines += "    background: #ffffff;"
        lines += "    color: #000000;"
        lines += "    font-size: 11pt;"
        lines += "  }"
        lines += "  ." + prefix + "-top-bar, ." + prefix + "-bottom-bar, ." + prefix + "-fab {"
        lines += "    display: none;"
        lines += "  }"
        lines += "  ." + prefix + "-card, ." + prefix + "-list-item {"
        lines += "    break-inside: avoid;"
        lines += "    box-shadow: none;"
        lines += "    border: 1px solid #999999;"
        lines += "  }"
        lines += "  ." + prefix + "-scaffold__content {"
        lines += "    max-width: none;"
        lines += "    margin: 0;"
        lines += "  }"
        lines += "  a[href]::after {"
        lines += "    content: \" (\" attr(href) \")\";"
        lines += "    font-size: 9pt;"
        lines += "  }"
        lines += "  a[href^=\"#\"]::after {"
        lines += "    content: \"\";"
        lines += "  }"
        lines += "  img {"
        lines += "    max-width: 100%;"
        lines += "  }"
        lines += "  @page {"
        lines += "    margin: 16mm;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Forced-colors adaptations for Windows high contrast mode. */
    public fun forcedColorsCss(options: HcOptions): String {
        if (!options.includeForcedColors) return ""
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media (forced-colors: active) {"
        lines += "  ." + prefix + "-button, ." + prefix + "-chip, ." + prefix + "-card {"
        lines += "    border: 1px solid ButtonText;"
        lines += "    forced-color-adjust: none;"
        lines += "  }"
        lines += "  ." + prefix + "-button--filled {"
        lines += "    background: ButtonFace;"
        lines += "    color: ButtonText;"
        lines += "  }"
        lines += "  ." + prefix + "-switch input:checked, ." + prefix + "-checkbox input:checked {"
        lines += "    accent-color: Highlight;"
        lines += "  }"
        lines += "  ." + prefix + "-badge {"
        lines += "    border: 1px solid CanvasText;"
        lines += "  }"
        lines += "  :focus-visible {"
        lines += "    outline-color: Highlight;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Reduced-motion adaptations disabling animation and transitions. */
    public fun reducedMotionCss(options: HcOptions): String {
        if (!options.includeReducedMotion) return ""
        val lines = mutableListOf<String>()
        lines += "@media (prefers-reduced-motion: reduce) {"
        lines += "  *, *::before, *::after {"
        lines += "    animation-duration: 0.01ms;"
        lines += "    animation-iteration-count: 1;"
        lines += "    transition-duration: 0.01ms;"
        lines += "    scroll-behavior: auto;"
        lines += "  }"
        lines += "}"
        lines += "@media (prefers-reduced-motion: no-preference) {"
        lines += "  html {"
        lines += "    scroll-behavior: smooth;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Increased-contrast adaptations. */
    public fun contrastCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media (prefers-contrast: more) {"
        lines += "  :root {"
        lines += "    --color-outline: #3f3a45;"
        lines += "    --color-on-surface-variant: #2b2830;"
        lines += "  }"
        lines += "  ." + prefix + "-card--outlined {"
        lines += "    border-width: 2px;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Reduced-transparency adaptations. */
    public fun transparencyCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@media (prefers-reduced-transparency: reduce) {"
        lines += "  ." + prefix + "-top-bar, ." + prefix + "-bottom-bar {"
        lines += "    backdrop-filter: none;"
        lines += "    background: var(--color-surface);"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }
}
