package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode

/** Options controlling deepened SwiftUI generation. */
public data class SwOptions(
    val indentUnit: String = "    ",
    val includePreviews: Boolean = true,
    val previewDevices: List<String> = listOf("iPhone 15", "iPad Pro (11-inch)"),
    val includeDarkPreview: Boolean = true,
    val includeDynamicTypePreview: Boolean = true,
    val useNavigationStack: Boolean = true,
    val useObservableState: Boolean = true,
    val minimumDeployment: String = "17.0",
    val maxDepth: Int = 64,
    val emitAccessibilityIdentifiers: Boolean = true,
)

/** One SwiftUI view modifier with its semantic ordering rank. */
public data class SwModifier(
    val name: String,
    val arguments: String = "",
    val rank: Int = 50,
) {
    /** Renders the modifier call without a leading dot. */
    public fun render(): String = if (arguments.isEmpty()) name + "()" else name + "(" + arguments + ")"

    /** Renders the modifier as a chained call line. */
    public fun chained(indent: String): String = indent + "." + render()
}

/** Declared fidelity loss for the SwiftUI target. */
public data class SwLoss(
    val code: String,
    val kind: String,
    val message: String,
    val severity: String = "warning",
) {
    /** Single line rendering used in manifests and reports. */
    public fun render(): String = "[" + severity + "] " + code + " (" + kind + "): " + message
}

/** One visual variant of a component kind. */
public data class SwVariantSpec(
    val value: String,
    val style: String,
    val note: String,
)

/** Static description of one component kind for SwiftUI generation. */
public data class SwKindSpec(
    val kind: String,
    val view: String,
    val category: String,
    val childrenMode: String,
    val textProp: String,
    val variants: List<SwVariantSpec>,
    val lossMessages: List<String>,
    val props: List<String>,
) {
    /** Variant with the given value, falling back to the first variant. */
    public fun variant(value: String): SwVariantSpec = variants.firstOrNull { it.value == value } ?: variants.first()

    /** True when children render inside a view builder closure. */
    val rendersChildren: Boolean get() =
        childrenMode in setOf("flow", "items", "slots", "panels", "overlay", "logic")
}

/** One generated state or binding declaration. */
public data class SwStateDecl(
    val wrapper: String,
    val name: String,
    val type: String,
    val initialValue: String?,
    val isPrivate: Boolean = true,
) {
    /** Renders the property declaration line. */
    public fun render(): String {
        val visibility = if (isPrivate) "private " else ""
        val initializer = if (initialValue == null) "" else " = " + initialValue
        return "@" + wrapper + " " + visibility + "var " + name + ": " + type + initializer
    }

    /** Binding projection expression for this declaration. */
    public fun binding(): String = "$" + name
}

/** Mutable generation state shared across one SwiftUI render. */
public class SwContext(
    public val options: SwOptions = SwOptions(),
    public val document: MtDocument? = null,
) {
    /** Declared losses accumulated while rendering. */
    public val losses: MutableList<SwLoss> = mutableListOf()

    /** Diagnostic messages accumulated while rendering. */
    public val diagnostics: MutableList<String> = mutableListOf()

    /** State declarations collected from stateful controls. */
    public val stateDecls: MutableList<SwStateDecl> = mutableListOf()

    /** View names already emitted, for uniqueness. */
    public val usedNames: MutableSet<String> = mutableSetOf()

    /** Current tree depth used for the recursion cap. */
    public var depth: Int = 0

    /** Records a declared loss once per code, kind and message. */
    public fun loss(
        code: String,
        kind: String,
        message: String,
        severity: String = "warning",
    ) {
        val entry = SwLoss(code, kind, message, severity)
        if (losses.none { it.code == code && it.kind == kind && it.message == message }) {
            losses += entry
        }
    }

    /** Records a diagnostic message. */
    public fun diagnostic(message: String) {
        if (message !in diagnostics) diagnostics += message
    }

    /** Registers a state declaration when its name is new. */
    public fun registerState(decl: SwStateDecl): SwStateDecl {
        val existing = stateDecls.firstOrNull { it.name == decl.name }
        if (existing != null) return existing
        stateDecls += decl
        return decl
    }

    /** Indentation string for a nesting level. */
    public fun indent(level: Int): String = options.indentUnit.repeat(level.coerceAtLeast(0))

    /** True when rendering may descend one more level. */
    public fun mayDescend(): Boolean = depth < options.maxDepth
}

/** Result of a deepened SwiftUI generation run. */
public data class SwResult(
    val files: Map<String, String>,
    val losses: List<SwLoss>,
    val diagnostics: List<String>,
) {
    /** Total generated lines across all files. */
    val totalLines: Int get() = files.values.sumOf { if (it.isEmpty()) 0 else it.count { ch -> ch == '\n' } + 1 }

    /** Losses rendered as report lines. */
    public fun lossReport(): String = losses.joinToString("\n") { it.render() }
}

/** Walks a node tree depth first, parents before children. */
public fun swWalk(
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
public fun swCollect(node: MtNode): List<MtNode> {
    val out = mutableListOf<MtNode>()
    swWalk(node) { current, _ -> out += current }
    return out
}

/** Counts nodes of each kind in a tree. */
public fun swKindCounts(node: MtNode): Map<String, Int> {
    val counts = linkedMapOf<String, Int>()
    swWalk(node) { current, _ -> counts[current.kind] = (counts[current.kind] ?: 0) + 1 }
    return counts
}
