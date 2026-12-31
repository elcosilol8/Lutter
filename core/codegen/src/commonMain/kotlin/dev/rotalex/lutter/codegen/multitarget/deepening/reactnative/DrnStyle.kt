package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * StyleSheet generation: flex layout, spacing, shadows through
 * Platform.select and dimension handling for React Native styles.
 */
public object DrnStyle {
    /**
     * Style entries for common box properties present on the node.
     */
    public fun boxEntries(
        node: MtNode,
        ctx: DrnContext,
    ): List<String> {
        val entries = mutableListOf<String>()
        node.prop("padding")?.let { entries += "padding: " + DrnValues.number(it, ctx) }
        node.prop("paddingHorizontal")?.let { entries += "paddingHorizontal: " + DrnValues.number(it, ctx) }
        node.prop("paddingVertical")?.let { entries += "paddingVertical: " + DrnValues.number(it, ctx) }
        node.prop("margin")?.let { entries += "margin: " + DrnValues.number(it, ctx) }
        node.prop("marginHorizontal")?.let { entries += "marginHorizontal: " + DrnValues.number(it, ctx) }
        node.prop("marginVertical")?.let { entries += "marginVertical: " + DrnValues.number(it, ctx) }
        node.prop("width")?.let { entries += "width: " + DrnValues.number(it, ctx) }
        node.prop("height")?.let { entries += "height: " + DrnValues.number(it, ctx) }
        node.prop("minWidth")?.let { entries += "minWidth: " + DrnValues.number(it, ctx) }
        node.prop("minHeight")?.let { entries += "minHeight: " + DrnValues.number(it, ctx) }
        node.prop("maxWidth")?.let { entries += "maxWidth: " + DrnValues.number(it, ctx) }
        node.prop("maxHeight")?.let { entries += "maxHeight: " + DrnValues.number(it, ctx) }
        node.prop("background")?.let { entries += "backgroundColor: " + DrnValues.color(it, ctx) }
        node.prop("borderRadius")?.let { entries += "borderRadius: " + DrnValues.number(it, ctx) }
        node.prop("borderWidth")?.let { entries += "borderWidth: " + DrnValues.number(it, ctx) }
        node.prop("borderColor")?.let { entries += "borderColor: " + DrnValues.color(it, ctx) }
        node.prop("opacity")?.let { entries += "opacity: " + DrnValues.number(it, ctx) }
        node.prop("flex")?.let { entries += "flex: " + DrnValues.number(it, ctx) }
        node.prop("gap")?.let { entries += "gap: " + DrnValues.number(it, ctx) }
        return entries
    }

    /**
     * Platform.select shadow entries for an elevation value: iOS gets
     * shadow properties, Android gets elevation.
     */
    public fun shadowEntries(
        elevation: Double,
        ctx: DrnContext,
    ): List<String> {
        if (elevation <= 0) return emptyList()
        return when (ctx.options.platform) {
            DrnPlatform.IOS -> {
                listOf(
                    "shadowColor: '#000000'",
                    "shadowOpacity: " + (0.1 + elevation * 0.02),
                    "shadowRadius: " + elevation,
                    "shadowOffset: { width: 0, height: " + (elevation / 2) + " }",
                )
            }

            DrnPlatform.ANDROID -> {
                listOf("elevation: " + elevation)
            }

            DrnPlatform.BOTH -> {
                listOf(
                    "...Platform.select({",
                    "  ios: { shadowColor: '#000000', shadowOpacity: " +
                        (0.1 + elevation * 0.02) + ", shadowRadius: " + elevation +
                        ", shadowOffset: { width: 0, height: " + (elevation / 2) + " } },",
                    "  android: { elevation: " + elevation + " },",
                    "  default: {},",
                    "})",
                )
            }
        }
    }

    /**
     * Flex direction entry for a layout kind and reverse flag.
     */
    public fun flexDirection(
        horizontal: Boolean,
        reverse: Boolean,
    ): String =
        when {
            horizontal && reverse -> "flexDirection: 'row-reverse'"
            horizontal -> "flexDirection: 'row'"
            reverse -> "flexDirection: 'column-reverse'"
            else -> "flexDirection: 'column'"
        }

    /**
     * Justify content entry for an arrangement name.
     */
    public fun justifyContent(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "start" -> "justifyContent: 'flex-start'"
            "center" -> "justifyContent: 'center'"
            "end" -> "justifyContent: 'flex-end'"
            "spacebetween" -> "justifyContent: 'space-between'"
            "spacearound" -> "justifyContent: 'space-around'"
            "spaceevenly" -> "justifyContent: 'space-evenly'"
            else -> "justifyContent: 'flex-start'"
        }

    /**
     * Align items entry for an alignment name.
     */
    public fun alignItems(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "start" -> "alignItems: 'flex-start'"
            "center" -> "alignItems: 'center'"
            "end" -> "alignItems: 'flex-end'"
            "stretch" -> "alignItems: 'stretch'"
            "baseline" -> "alignItems: 'baseline'"
            else -> "alignItems: 'stretch'"
        }

    /**
     * Renders a StyleSheet.create block from named entry groups.
     */
    public fun styleSheet(groups: Map<String, List<String>>): String {
        val builder = StringBuilder()
        builder.appendLine("const styles = StyleSheet.create({")
        for ((name, entries) in groups) {
            builder.appendLine("  " + DrnNames.identifier(name) + ": {")
            for (entry in entries) builder.appendLine("    " + entry + ",")
            builder.appendLine("  },")
        }
        builder.append("});")
        return builder.toString()
    }

    /**
     * Inline style object literal from entries, for one off styles.
     */
    public fun inlineStyle(entries: List<String>): String = entries.joinToString(", ", "{{ ", " }}")

    /**
     * Dimension value: numbers stay density independent pixels,
     * percentages stay strings.
     */
    public fun dimension(
        value: MtValue,
        ctx: DrnContext,
    ): String =
        when (value) {
            is MtValue.Text -> {
                if (value.value.trim().endsWith("%")) {
                    DrnValues.stringLiteral(value.value.trim())
                } else {
                    DrnValues.number(value, ctx)
                }
            }

            else -> {
                DrnValues.number(value, ctx)
            }
        }
}
