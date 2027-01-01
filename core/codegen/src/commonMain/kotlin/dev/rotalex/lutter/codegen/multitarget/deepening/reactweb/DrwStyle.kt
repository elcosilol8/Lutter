package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * CSS generation for the three style strategies: CSS modules, inline
 * style objects and a global stylesheet, plus media queries and
 * pseudo class rules.
 */
public object DrwStyle {
    /**
     * CSS declarations for common box properties present on the node.
     */
    public fun boxDeclarations(
        node: MtNode,
        ctx: DrwContext,
    ): List<String> {
        val declarations = mutableListOf<String>()
        node.prop("padding")?.let { declarations += "padding: " + DrwValues.number(it, ctx) + "px" }
        node.prop("margin")?.let { declarations += "margin: " + DrwValues.number(it, ctx) + "px" }
        node.prop("width")?.let { declarations += "width: " + DrwValues.number(it, ctx) + "px" }
        node.prop("height")?.let { declarations += "height: " + DrwValues.number(it, ctx) + "px" }
        node.prop("minWidth")?.let { declarations += "min-width: " + DrwValues.number(it, ctx) + "px" }
        node.prop("minHeight")?.let { declarations += "min-height: " + DrwValues.number(it, ctx) + "px" }
        node.prop("maxWidth")?.let { declarations += "max-width: " + DrwValues.number(it, ctx) + "px" }
        node.prop("maxHeight")?.let { declarations += "max-height: " + DrwValues.number(it, ctx) + "px" }
        node.prop("background")?.let { declarations += "background-color: " + DrwValues.color(it, ctx).trim('\'') }
        node.prop("borderRadius")?.let { declarations += "border-radius: " + DrwValues.number(it, ctx) + "px" }
        node.prop("borderWidth")?.let { declarations += "border-width: " + DrwValues.number(it, ctx) + "px" }
        node.prop("borderColor")?.let { declarations += "border-color: " + DrwValues.color(it, ctx).trim('\'') }
        node.prop("opacity")?.let { declarations += "opacity: " + DrwValues.number(it, ctx) }
        node.prop("gap")?.let { declarations += "gap: " + DrwValues.number(it, ctx) + "px" }
        node.prop("flex")?.let { declarations += "flex: " + DrwValues.number(it, ctx) }
        return declarations
    }

    /**
     * Renders declarations according to the chosen strategy: a class
     * rule for CSS modules and global CSS, or a style object literal
     * for inline styles.
     */
    public fun render(
        className: String,
        declarations: List<String>,
        ctx: DrwContext,
    ): String =
        when (ctx.options.strategy) {
            DrwStyleStrategy.CSS_MODULE, DrwStyleStrategy.GLOBAL_CSS -> {
                val builder = StringBuilder()
                builder.appendLine("." + DrwNames.kebabCase(className) + " {")
                for (declaration in declarations) {
                    builder.appendLine("  " + declaration + ";")
                }
                builder.append("}")
                builder.toString()
            }

            DrwStyleStrategy.INLINE -> {
                declarations.joinToString(", ", "{{ ", " }}") {
                    inlineEntry(it)
                }
            }
        }

    private fun inlineEntry(declaration: String): String {
        val separator = declaration.indexOf(':')
        if (separator < 0) return declaration
        val property = DrwNames.identifier(declaration.substring(0, separator).trim())
        val value = declaration.substring(separator + 1).trim()
        val numeric = value.removeSuffix("px").toDoubleOrNull()
        return if (numeric != null && value.endsWith("px")) {
            property + ": " + DrwValues.numberText(numeric)
        } else {
            property + ": '" + value + "'"
        }
    }

    /**
     * className attribute expression for the chosen strategy.
     */
    public fun classAttribute(
        className: String,
        ctx: DrwContext,
    ): String? =
        when (ctx.options.strategy) {
            DrwStyleStrategy.CSS_MODULE -> {
                "className={styles." + DrwNames.identifier(className) + "}"
            }

            DrwStyleStrategy.GLOBAL_CSS -> {
                "className=" + DrwValues.stringLiteral(DrwNames.kebabCase(className))
            }

            DrwStyleStrategy.INLINE -> {
                null
            }
        }

    /**
     * Media query block wrapping declarations at a breakpoint.
     */
    public fun mediaQuery(
        breakpoint: String,
        className: String,
        declarations: List<String>,
    ): String {
        val width = DrwTheme.breakpointOf(breakpoint)
        val builder = StringBuilder()
        builder.appendLine("@media (min-width: " + width.toInt() + "px) {")
        builder.appendLine("  ." + DrwNames.kebabCase(className) + " {")
        for (declaration in declarations) builder.appendLine("    " + declaration + ";")
        builder.appendLine("  }")
        builder.append("}")
        return builder.toString()
    }

    /**
     * Pseudo class rule for hover, focus visible or active states.
     */
    public fun pseudoRule(
        className: String,
        pseudo: String,
        declarations: List<String>,
    ): String {
        val selector =
            when (pseudo.lowercase()) {
                "hover" -> ":hover"
                "focus" -> ":focus-visible"
                "active" -> ":active"
                "disabled" -> ":disabled"
                "checked" -> ":checked"
                else -> ":" + pseudo.lowercase()
            }
        val builder = StringBuilder()
        builder.appendLine("." + DrwNames.kebabCase(className) + selector + " {")
        for (declaration in declarations) builder.appendLine("  " + declaration + ";")
        builder.append("}")
        return builder.toString()
    }

    /**
     * Box shadow declaration for an elevation value.
     */
    public fun shadow(elevation: Double): String =
        "box-shadow: 0 " + elevation + "px " + (elevation * 2) +
            "px rgba(0, 0, 0, 0.2)"

    /**
     * Flex direction declaration for a layout axis and reverse flag.
     */
    public fun flexDirection(
        horizontal: Boolean,
        reverse: Boolean,
    ): String =
        when {
            horizontal && reverse -> "flex-direction: row-reverse"
            horizontal -> "flex-direction: row"
            reverse -> "flex-direction: column-reverse"
            else -> "flex-direction: column"
        }

    /**
     * Justify content declaration for an arrangement name.
     */
    public fun justifyContent(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "start" -> "justify-content: flex-start"
            "center" -> "justify-content: center"
            "end" -> "justify-content: flex-end"
            "spacebetween" -> "justify-content: space-between"
            "spacearound" -> "justify-content: space-around"
            "spaceevenly" -> "justify-content: space-evenly"
            else -> "justify-content: flex-start"
        }
}
