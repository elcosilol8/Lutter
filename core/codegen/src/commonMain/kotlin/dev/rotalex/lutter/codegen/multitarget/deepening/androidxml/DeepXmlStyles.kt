
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * One style definition with an optional parent and attribute items.
 *
 * @property name dotted style name.
 * @property parent parent style name, empty to inherit by name prefix only.
 * @property items attribute name to value entries.
 */
public data class DeepXmlStyle(
    val name: String,
    val parent: String = "",
    val items: Map<String, String> = emptyMap(),
) {
    /**
     * Style, theme, shape drawable and selector drawable emission for Android XML.
     *
     * Parent implied by the dotted name, for example `Widget.Button` implies `Widget`.
     */
    val impliedParent: String
        get() = name.substringBeforeLast('.', "")

    /** Effective parent: the explicit parent, else the implied one. */
    val effectiveParent: String
        get() = parent.ifEmpty { impliedParent }
}

/** Canonical item order inside styles: colors, typography, shape, then the rest. */
public fun deepXmlStyleItemRank(name: String): Int =
    when {
        name.contains("color", ignoreCase = true) -> 0
        name.contains("text", ignoreCase = true) || name.contains("font", ignoreCase = true) -> 1
        name.contains("corner", ignoreCase = true) || name.contains("shape", ignoreCase = true) -> 2
        name.contains("elevation", ignoreCase = true) -> 3
        name.contains("padding", ignoreCase = true) || name.contains("margin", ignoreCase = true) -> 4
        else -> 5
    }

/** Sorts style items deterministically by category then name. */
public fun deepXmlSortStyleItems(items: Map<String, String>): List<Pair<String, String>> =
    items.entries
        .map { it.key to it.value }
        .sortedWith(
            compareBy<Pair<String, String>> { deepXmlStyleItemRank(it.first) }
                .thenBy { it.first },
        )

/** Emits one `<style>` element. */
public fun deepXmlEmitStyle(
    style: DeepXmlStyle,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val attrs = mutableListOf("name" to deepXmlSanitizeStyleName(style.name))
    if (style.parent.isNotEmpty()) {
        attrs += "parent" to deepXmlSanitizeStyleName(style.parent)
    }
    val children =
        deepXmlSortStyleItems(style.items).map { (name, value) ->
            DeepXmlElement("item", listOf("name" to name), text = value)
        }
    return deepXmlRender(DeepXmlElement("style", attrs, children), options)
}

/**
 * Emits a `themes.xml` or `styles.xml` document with styles in dependency order.
 *
 * Parents defined in the same document are emitted before their children; remaining ties
 * break alphabetically so output is deterministic.
 */
public fun deepXmlEmitStylesDocument(
    styles: List<DeepXmlStyle>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val names = styles.map { deepXmlSanitizeStyleName(it.name) }
    val duplicates = names.groupBy { it }.filterValues { it.size > 1 }.keys
    for (duplicate in duplicates.sorted()) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "style.duplicate",
                message = "Duplicate style definition: $duplicate",
                prop = duplicate,
            )
    }
    val ordered = deepXmlOrderStyles(styles)
    val body =
        ordered.joinToString("\n\n") { style ->
            deepXmlIndentLines(deepXmlEmitStyle(style, options), options.indentWidth)
        }
    val document =
        buildString {
            if (options.includeXmlDeclaration) {
                append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
            }
            append("<resources>\n")
            append(body).append("\n")
            append("</resources>\n")
        }
    return DeepXmlSnippet(document, diagnostics)
}

/** Orders styles so in-document parents come before children. */
public fun deepXmlOrderStyles(styles: List<DeepXmlStyle>): List<DeepXmlStyle> {
    val byName = styles.associateBy { deepXmlSanitizeStyleName(it.name) }
    val remaining = styles.toMutableList()
    val emitted = mutableSetOf<String>()
    val result = mutableListOf<DeepXmlStyle>()
    while (remaining.isNotEmpty()) {
        val ready =
            remaining
                .filter { style ->
                    val parent = deepXmlSanitizeStyleName(style.effectiveParent)
                    parent.isEmpty() ||
                        parent !in byName ||
                        parent in emitted ||
                        parent == deepXmlSanitizeStyleName(style.name)
                }.sortedBy { deepXmlSanitizeStyleName(it.name) }
        if (ready.isEmpty()) {
            result += remaining.sortedBy { deepXmlSanitizeStyleName(it.name) }
            break
        }
        for (style in ready) {
            result += style
            emitted += deepXmlSanitizeStyleName(style.name)
            remaining -= style
        }
    }
    return result
}

/** Resolves the full item set of a style by walking its parent chain in [styles]. */
public fun deepXmlResolveStyleItems(
    style: DeepXmlStyle,
    styles: List<DeepXmlStyle>,
): Map<String, String> {
    val byName = styles.associateBy { deepXmlSanitizeStyleName(it.name) }
    val chain = mutableListOf<DeepXmlStyle>()
    var current: DeepXmlStyle? = style
    val visited = mutableSetOf<String>()
    while (current != null) {
        val name = deepXmlSanitizeStyleName(current.name)
        if (!visited.add(name)) break
        chain += current
        val parent = deepXmlSanitizeStyleName(current.effectiveParent)
        current = if (parent.isEmpty()) null else byName[parent]
    }
    val resolved = mutableMapOf<String, String>()
    for (entry in chain.reversed()) {
        resolved.putAll(entry.items)
    }
    return resolved
}

/** Emits a shape drawable with fill, stroke, corners and padding. */
public fun deepXmlEmitShapeDrawable(
    shape: String = "rectangle",
    fillColor: String = "",
    strokeWidthDp: Float = 0f,
    strokeColor: String = "",
    cornerRadiusDp: Float = 0f,
    cornerRadiiDp: Map<String, Float> = emptyMap(),
    paddingDp: Float = 0f,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val validShapes = setOf("rectangle", "oval", "line", "ring")
    if (shape !in validShapes) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "drawable.shape.unknown",
                message = "Unknown shape drawable type: $shape",
                prop = "shape",
            )
    }
    if (cornerRadiusDp < 0f || strokeWidthDp < 0f || paddingDp < 0f) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "drawable.dimension.negative",
                message = "Shape drawable dimensions must not be negative",
                prop = "cornerRadius",
            )
    }
    val children = mutableListOf<DeepXmlElement>()
    if (cornerRadiusDp > 0f || cornerRadiiDp.isNotEmpty()) {
        val attrs = mutableListOf<Pair<String, String>>()
        if (cornerRadiusDp > 0f) attrs += "android:radius" to deepXmlDp(cornerRadiusDp)
        for ((corner, radius) in cornerRadiiDp.entries.sortedBy { it.key }) {
            attrs += "android:${corner}Radius" to deepXmlDp(radius)
        }
        children += DeepXmlElement("corners", attrs)
    }
    if (fillColor.isNotEmpty()) {
        children +=
            DeepXmlElement(
                "solid",
                listOf("android:color" to deepXmlResolveColorValue(fillColor)),
            )
    }
    if (strokeWidthDp > 0f) {
        val attrs = mutableListOf("android:width" to deepXmlDp(strokeWidthDp))
        if (strokeColor.isNotEmpty()) {
            attrs += "android:color" to deepXmlResolveColorValue(strokeColor)
        }
        children += DeepXmlElement("stroke", attrs)
    }
    if (paddingDp > 0f) {
        val padding = deepXmlDp(paddingDp)
        children +=
            DeepXmlElement(
                "padding",
                listOf(
                    "android:left" to padding,
                    "android:top" to padding,
                    "android:right" to padding,
                    "android:bottom" to padding,
                ),
            )
    }
    val root =
        DeepXmlElement(
            "shape",
            deepXmlRootNamespaces(includeApp = false) + ("android:shape" to shape),
            children,
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** One state entry of a selector drawable. */
public data class DeepXmlSelectorItem(
    val drawable: String,
    val states: Map<String, Boolean> = emptyMap(),
)

/** Emits a selector drawable from state entries, default entry last. */
public fun deepXmlEmitSelectorDrawable(
    items: List<DeepXmlSelectorItem>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    if (items.none { it.states.isEmpty() }) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "drawable.selector.noDefault",
                message = "Selector drawable should define a default item without states",
                severity = DeepXmlSeverity.WARNING,
                prop = "items",
            )
    }
    val ordered = items.sortedBy { if (it.states.isEmpty()) 1 else 0 }
    val children =
        ordered.map { item ->
            val attrs = mutableListOf<Pair<String, String>>()
            for ((state, enabled) in item.states.entries.sortedBy { it.key }) {
                attrs += "android:state_$state" to enabled.toString()
            }
            attrs += "android:drawable" to item.drawable
            DeepXmlElement("item", attrs)
        }
    val root =
        DeepXmlElement(
            "selector",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(
        deepXmlLayoutDocument(deepXmlRender(root, options), options),
        diagnostics,
    )
}

/** One layer of a layer list drawable. */
public data class DeepXmlLayerItem(
    val drawable: String,
    val leftDp: Float = 0f,
    val topDp: Float = 0f,
    val rightDp: Float = 0f,
    val bottomDp: Float = 0f,
    val gravity: String = "",
    val widthDp: Float = 0f,
    val heightDp: Float = 0f,
)

/** Emits a layer list drawable stacking items in order. */
public fun deepXmlEmitLayerListDrawable(
    items: List<DeepXmlLayerItem>,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val children =
        items.map { item ->
            val attrs = mutableListOf("android:drawable" to item.drawable)
            if (item.leftDp != 0f) attrs += "android:left" to deepXmlDp(item.leftDp)
            if (item.topDp != 0f) attrs += "android:top" to deepXmlDp(item.topDp)
            if (item.rightDp != 0f) attrs += "android:right" to deepXmlDp(item.rightDp)
            if (item.bottomDp != 0f) attrs += "android:bottom" to deepXmlDp(item.bottomDp)
            if (item.gravity.isNotEmpty()) attrs += "android:gravity" to item.gravity
            if (item.widthDp > 0f) attrs += "android:width" to deepXmlDp(item.widthDp)
            if (item.heightDp > 0f) attrs += "android:height" to deepXmlDp(item.heightDp)
            DeepXmlElement("item", attrs)
        }
    val root =
        DeepXmlElement(
            "layer-list",
            deepXmlRootNamespaces(includeApp = false),
            children,
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}

/** Emits a ripple drawable with a mask and content. */
public fun deepXmlEmitRippleDrawable(
    rippleColor: String,
    contentDrawable: String = "",
    maskDrawable: String = "",
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val children = mutableListOf<DeepXmlElement>()
    if (maskDrawable.isNotEmpty()) {
        children +=
            DeepXmlElement(
                "item",
                listOf("android:id" to "@android:id/mask", "android:drawable" to maskDrawable),
            )
    }
    if (contentDrawable.isNotEmpty()) {
        children += DeepXmlElement("item", listOf("android:drawable" to contentDrawable))
    }
    val root =
        DeepXmlElement(
            "ripple",
            deepXmlRootNamespaces(includeApp = false) +
                ("android:color" to deepXmlResolveColorValue(rippleColor)),
            children,
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}

/** Emits an inset drawable wrapping another drawable with insets. */
public fun deepXmlEmitInsetDrawable(
    drawable: String,
    insetDp: Float,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val inset = deepXmlDp(insetDp)
    val root =
        DeepXmlElement(
            "inset",
            deepXmlRootNamespaces(includeApp = false) +
                listOf(
                    "android:drawable" to drawable,
                    "android:insetLeft" to inset,
                    "android:insetTop" to inset,
                    "android:insetRight" to inset,
                    "android:insetBottom" to inset,
                ),
        )
    return DeepXmlSnippet(deepXmlLayoutDocument(deepXmlRender(root, options), options))
}
