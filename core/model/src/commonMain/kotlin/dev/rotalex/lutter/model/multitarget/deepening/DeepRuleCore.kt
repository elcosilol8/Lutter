package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Severity of a deep validation finding.
 */
public enum class DeepSeverity { ERROR, WARNING, INFO }

/**
 * Category a deep validation rule belongs to.
 */
public enum class DeepRuleCategory { STRUCTURAL, PROP_TYPE, CROSS_NODE, ACCESSIBILITY, NAMING, LAYOUT, CONTENT, STATE }

/**
 * One finding produced by a deep validation rule.
 */
public data class DeepFinding(
    val code: String,
    val severity: DeepSeverity,
    val category: DeepRuleCategory,
    val message: String,
    val nodeId: MtId? = null,
    val path: String = "",
    val fixHint: String = "",
) {
    /**
     * True for error findings.
     */
    val isError: Boolean get() = severity == DeepSeverity.ERROR

    /**
     * One line rendering for reports and CLI output.
     */
    public fun render(): String =
        severity.name.lowercase() + " " + code + (if (path.isEmpty()) "" else " at " + path) + ": " + message
}

/**
 * A single validation rule over a whole document.
 */
public interface DeepRule {
    public val code: String
    public val title: String
    public val severity: DeepSeverity
    public val category: DeepRuleCategory
    public val rationale: String

    /**
     * Runs the rule and returns every finding, never throwing on odd input.
     */
    public fun check(document: MtDocument): List<DeepFinding>
}

/**
 * Shared helpers for rule implementations.
 */
public object DeepCheck {
    /**
     * All node contexts of a document.
     */
    public fun contexts(document: MtDocument): List<DeepNodeContext> = DeepTree.documentContexts(document)

    /**
     * Contexts whose node has the given kind.
     */
    public fun ofKind(
        document: MtDocument,
        kind: String,
    ): List<DeepNodeContext> = contexts(document).filter { it.node.kind == kind }

    /**
     * Builds a finding anchored at a context.
     */
    public fun finding(
        rule: DeepRule,
        ctx: DeepNodeContext,
        message: String,
        fixHint: String = "",
    ): DeepFinding = DeepFinding(rule.code, rule.severity, rule.category, message, ctx.node.id, ctx.path, fixHint)

    /**
     * Builds a document-level finding without a node anchor.
     */
    public fun documentFinding(
        rule: DeepRule,
        message: String,
        fixHint: String = "",
    ): DeepFinding = DeepFinding(rule.code, rule.severity, rule.category, message, null, "", fixHint)

    /**
     * Numeric prop value or null when absent or not numeric.
     */
    public fun number(
        node: MtNode,
        prop: String,
    ): Double? = (node.prop(prop) as? MtValue.Number)?.value

    /**
     * Text prop value or null when absent or not text.
     */
    public fun text(
        node: MtNode,
        prop: String,
    ): String? = (node.prop(prop) as? MtValue.Text)?.value

    /**
     * Boolean prop value or null when absent or not boolean.
     */
    public fun bool(
        node: MtNode,
        prop: String,
    ): Boolean? = (node.prop(prop) as? MtValue.Bool)?.value

    /**
     * Human name of a value type for messages.
     */
    public fun typeName(value: MtValue): String =
        when (value) {
            is MtValue.Text -> "text"
            is MtValue.Number -> "number"
            is MtValue.Bool -> "boolean"
            is MtValue.Color -> "color"
            is MtValue.TokenRef -> "token reference"
            is MtValue.Binding -> "binding"
            is MtValue.ListValue -> "list"
            is MtValue.MapValue -> "map"
            MtValue.Null -> "null"
        }

    /**
     * True when a value matches a named expected type.
     */
    public fun matchesType(
        value: MtValue,
        expected: String,
    ): Boolean =
        when (expected) {
            "text" -> value is MtValue.Text || value is MtValue.TokenRef || value is MtValue.Binding
            "number" -> value is MtValue.Number || value is MtValue.TokenRef || value is MtValue.Binding
            "boolean" -> value is MtValue.Bool || value is MtValue.Binding
            "color" -> value is MtValue.Color || value is MtValue.TokenRef || value is MtValue.Binding
            "list" -> value is MtValue.ListValue || value is MtValue.Binding
            "map" -> value is MtValue.MapValue || value is MtValue.Binding
            else -> true
        }

    /**
     * Relative luminance of an ARGB color, 0 for black and 1 for white.
     */
    public fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF).toDouble() / 255.0
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /**
     * WCAG contrast ratio between two ARGB colors, from 1 to 21.
     */
    public fun contrastRatio(
        a: Long,
        b: Long,
    ): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val lighter = maxOf(la, lb)
        val darker = minOf(la, lb)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * Descendant kinds of a node, excluding the node itself.
     */
    public fun descendantKinds(node: MtNode): Set<String> =
        node.children
            .flatMap { DeepTree.preorder(it) }
            .map { it.kind }
            .toSet()

    /**
     * True when a text value looks like a placeholder rather than real copy.
     */
    public fun isPlaceholderText(value: String): Boolean {
        val normalized = value.trim().lowercase()
        return normalized in setOf("lorem ipsum", "todo", "tbd", "placeholder", "text", "label", "title", "xxx", "...")
    }
}
