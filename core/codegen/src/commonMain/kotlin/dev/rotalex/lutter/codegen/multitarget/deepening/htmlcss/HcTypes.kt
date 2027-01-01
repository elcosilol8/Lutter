package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Options controlling deepened HTML and CSS generation. */
public data class HcOptions(
    val classPrefix: String = "lt",
    val indentUnit: String = "  ",
    val includePrintStyles: Boolean = true,
    val includeDarkMode: Boolean = true,
    val includeContainerQueries: Boolean = true,
    val includeReducedMotion: Boolean = true,
    val includeForcedColors: Boolean = true,
    val cascadeLayers: Boolean = true,
    val semanticLandmarks: Boolean = true,
    val inlineCriticalCss: Boolean = false,
    val minifyCss: Boolean = false,
    val lang: String = "en",
    val maxDepth: Int = 64,
    val breakpoints: List<HcBreakpoint> = HcBreakpoint.defaults,
    val containerBreakpoints: List<HcBreakpoint> = HcBreakpoint.containerDefaults,
)

/** One responsive breakpoint translated to a media or container query. */
public data class HcBreakpoint(
    val name: String,
    val minWidthPx: Int,
    val columns: Int,
    val gutterPx: Int,
) {
    /** Media query condition for this breakpoint. */
    public fun mediaCondition(): String = "(min-width: " + minWidthPx + "px)"

    /** Container query condition for this breakpoint. */
    public fun containerCondition(containerName: String): String = containerName + " (min-width: " + minWidthPx + "px)"

    /** True when a viewport width activates this breakpoint. */
    public fun matches(widthPx: Int): Boolean = widthPx >= minWidthPx

    public companion object {
        /** Default viewport breakpoints in ascending order. */
        public val defaults: List<HcBreakpoint> =
            listOf(
                HcBreakpoint("compact", 0, 4, 16),
                HcBreakpoint("medium", 600, 8, 24),
                HcBreakpoint("expanded", 840, 12, 24),
                HcBreakpoint("large", 1200, 12, 32),
                HcBreakpoint("extraLarge", 1600, 12, 40),
            )

        /** Default container breakpoints in ascending order. */
        public val containerDefaults: List<HcBreakpoint> =
            listOf(
                HcBreakpoint("cardCompact", 0, 1, 12),
                HcBreakpoint("cardMedium", 360, 2, 16),
                HcBreakpoint("cardExpanded", 560, 3, 20),
                HcBreakpoint("cardLarge", 800, 4, 24),
            )

        /** Largest breakpoint matching a width, or the first when none match. */
        public fun forWidth(
            widthPx: Int,
            all: List<HcBreakpoint> = defaults,
        ): HcBreakpoint = all.filter { it.matches(widthPx) }.maxByOrNull { it.minWidthPx } ?: all.first()
    }
}

/** One HTML attribute; a null value renders as a bare boolean attribute. */
public data class HcAttr(
    val name: String,
    val value: String? = null,
) {
    /** Renders the attribute with escaping applied to the value. */
    public fun render(): String = if (value == null) name else name + "=\"" + HcEscape.attr(value) + "\""
}

/** One CSS declaration inside a rule block. */
public data class HcDecl(
    val property: String,
    val value: String,
) {
    /** Renders the declaration terminated by a semicolon. */
    public fun render(): String = property + ": " + value + ";"
}

/** Declared fidelity loss for the HTML and CSS target. */
public data class HcLoss(
    val code: String,
    val kind: String,
    val message: String,
    val severity: String = "warning",
) {
    /** Single line rendering used in manifests and reports. */
    public fun render(): String = "[" + severity + "] " + code + " (" + kind + "): " + message
}

/** One visual variant of a component kind. */
public data class HcVariantSpec(
    val value: String,
    val classSuffix: String,
    val css: String,
)

/** Static description of one component kind for HTML generation. */
public data class HcKindSpec(
    val kind: String,
    val element: String,
    val role: String,
    val category: String,
    val childrenMode: String,
    val textProp: String,
    val variants: List<HcVariantSpec>,
    val lossMessages: List<String>,
    val props: List<String>,
) {
    /** Variant with the given value, falling back to the first variant. */
    public fun variant(value: String): HcVariantSpec = variants.firstOrNull { it.value == value } ?: variants.first()

    /** True when the element is a void element with no closing tag. */
    val isVoid: Boolean get() = element in VOID_ELEMENTS

    /** True when children render as flow content. */
    val rendersChildren: Boolean get() = childrenMode in setOf("flow", "items", "slots", "panels", "overlay", "logic")

    public companion object {
        /** HTML void elements that never take a closing tag. */
        public val VOID_ELEMENTS: Set<String> =
            setOf(
                "area",
                "base",
                "br",
                "col",
                "embed",
                "hr",
                "img",
                "input",
                "link",
                "meta",
                "source",
                "track",
                "wbr",
            )
    }
}

/** Mutable generation state shared across one HTML document render. */
public class HcContext(
    public val options: HcOptions = HcOptions(),
    public val document: MtDocument? = null,
) {
    /** Declared losses accumulated while rendering. */
    public val losses: MutableList<HcLoss> = mutableListOf()

    /** Diagnostic messages accumulated while rendering. */
    public val diagnostics: MutableList<String> = mutableListOf()

    /** Element ids already emitted, for uniqueness. */
    public val usedIds: MutableSet<String> = mutableSetOf()

    /** Class names already emitted into the stylesheet. */
    public val usedClasses: MutableSet<String> = mutableSetOf()

    /** Current heading depth used for semantic heading levels. */
    public var headingDepth: Int = 1

    /** Current tree depth used for the recursion cap. */
    public var depth: Int = 0

    /** Records a declared loss once per code and kind pair. */
    public fun loss(
        code: String,
        kind: String,
        message: String,
        severity: String = "warning",
    ) {
        val entry = HcLoss(code, kind, message, severity)
        if (losses.none { it.code == code && it.kind == kind && it.message == message }) {
            losses += entry
        }
    }

    /** Records a diagnostic message. */
    public fun diagnostic(message: String) {
        if (message !in diagnostics) diagnostics += message
    }

    /** Returns a document-unique id derived from the given base. */
    public fun uniqueId(base: String): String {
        val cleaned = HcNames.idBase(base)
        if (usedIds.add(cleaned)) return cleaned
        var counter = 2
        while (true) {
            val candidate = cleaned + "-" + counter
            if (usedIds.add(candidate)) return candidate
            counter++
        }
    }

    /** Indentation string for a nesting level. */
    public fun indent(level: Int): String = options.indentUnit.repeat(level.coerceAtLeast(0))

    /** True when rendering may descend one more level. */
    public fun mayDescend(): Boolean = depth < options.maxDepth
}

/** Result of a deepened HTML generation run. */
public data class HcResult(
    val files: Map<String, String>,
    val losses: List<HcLoss>,
    val diagnostics: List<String>,
) {
    /** Total generated lines across all files. */
    val totalLines: Int get() = files.values.sumOf { if (it.isEmpty()) 0 else it.count { ch -> ch == '\n' } + 1 }

    /** Losses rendered as report lines. */
    public fun lossReport(): String = losses.joinToString("\n") { it.render() }
}

/** Walks a node tree depth first, parents before children. */
public fun hcWalk(
    node: MtNode,
    visit: (MtNode, Int) -> Unit,
) {
    fun recurse(
        current: MtNode,
        depth: Int,
    ) {
        visit(current, depth)
        for (child in current.children) recurse(child, depth + 1)
    }
    recurse(node, 0)
}

/** Collects every node in a tree in depth-first order. */
public fun hcCollect(node: MtNode): List<MtNode> {
    val out = mutableListOf<MtNode>()
    hcWalk(node) { current, _ -> out += current }
    return out
}

/** Counts nodes of each kind in a tree. */
public fun hcKindCounts(node: MtNode): Map<String, Int> {
    val counts = linkedMapOf<String, Int>()
    hcWalk(node) { current, _ -> counts[current.kind] = (counts[current.kind] ?: 0) + 1 }
    return counts
}
