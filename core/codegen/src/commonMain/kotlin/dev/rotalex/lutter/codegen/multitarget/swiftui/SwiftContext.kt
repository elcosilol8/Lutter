package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen

/** Options controlling the SwiftUI backend output shape. */
public data class SwiftUiOptions(
    val includePreviews: Boolean = true,
    val useObservableModel: Boolean = true,
    val deploymentTarget: String = "iOS 17",
    val appName: String? = null,
    val includeManifest: Boolean = true,
    val maxDepth: Int = 64,
)

/** One generated state property backing a control or binding. */
public data class SwiftStateField(
    val name: String,
    val type: String,
    val defaultExpr: String,
    val kind: String,
    val nodeId: MtId? = null,
    val bindingPath: String? = null,
)

/**
 * Indentation-aware writer for generated Swift. Renderers emit view
 * expressions and modifier lines; block helpers keep braces balanced.
 */
public class SwiftWriter(
    private val unit: String = "    ",
) {
    private val out = StringBuilder()
    private var depth: Int = 0

    /** Current nesting depth. */
    public val indentDepth: Int get() = depth

    /** Writes one indented line. */
    public fun line(text: String = "") {
        if (text.isEmpty()) {
            out.append('\n')
            return
        }
        repeat(depth) { out.append(unit) }
        out.append(text).append('\n')
    }

    /** Writes a header line ending in an opening brace, then the block. */
    public fun block(
        header: String,
        body: () -> Unit,
    ) {
        line("$header {")
        depth++
        body()
        if (depth > 0) depth--
        line("}")
    }

    /** Writes a trailing-closure block after a view expression line. */
    public fun closure(
        header: String,
        body: () -> Unit,
    ): Unit = block(header, body)

    /** Runs the block one level deeper without emitting text. */
    public fun indented(body: () -> Unit) {
        depth++
        body()
        if (depth > 0) depth--
    }

    /** Modifier lines at the current depth, each prefixed with a dot. */
    public fun modifiers(modifiers: List<String>) {
        for (modifier in modifiers) {
            line(".$modifier")
        }
    }

    /** Appends pre-rendered Swift lines re-indented to the current depth. */
    public fun raw(swift: String) {
        for (rawLine in swift.lines()) {
            if (rawLine.isBlank()) {
                out.append('\n')
                continue
            }
            repeat(depth) { out.append(unit) }
            out.append(rawLine).append('\n')
        }
    }

    override fun toString(): String = out.toString()
}

/**
 * Mutable state shared by SwiftUI renderers during one document
 * generation: diagnostics, declared losses, state fields collected for the
 * current screen or component, action methods, component lookup, routes
 * and the repeat item scope.
 */
public class SwiftRenderContext(
    public val document: MtDocument,
    public val options: SwiftUiOptions = SwiftUiOptions(),
) {
    /** Diagnostics accumulated while rendering. */
    public val diagnostics: MutableList<MtDiagnostic> = mutableListOf()

    /** Declared fidelity losses, deduplicated in first-seen order. */
    public val losses: LinkedHashSet<String> = LinkedHashSet()

    /** Components indexed by id value and display name. */
    public val componentsByKey: Map<String, MtComponent> =
        buildMap {
            for (component in document.components) {
                put(component.id.value, component)
                put(component.name, component)
            }
        }

    /** Screen currently being rendered. */
    public var screen: MtScreen? = null

    /** Component currently being rendered, when inside a component file. */
    public var component: MtComponent? = null

    /** Node nesting depth. */
    public var depth: Int = 0

    /** Component expansion depth guard. */
    public var componentDepth: Int = 0

    /** State fields for the current screen, keyed by node id value. */
    public val stateFields: LinkedHashMap<String, SwiftStateField> = LinkedHashMap()

    /** State fields keyed by binding path. */
    public val bindingFields: LinkedHashMap<String, SwiftStateField> = LinkedHashMap()

    /** Action method names collected for the current screen model. */
    public val actions: LinkedHashSet<String> = LinkedHashSet()

    /** Parameter names in scope inside a component body. */
    public var paramNames: Set<String> = emptySet()

    /** Repeat item variables in scope, innermost last. */
    public val itemVariables: MutableList<String> = mutableListOf()

    private val usedFieldNames: MutableSet<String> = mutableSetOf()

    /** Records a diagnostic. */
    public fun diagnostic(
        code: String,
        severity: String,
        message: String,
        nodeId: MtId? = null,
    ) {
        diagnostics += MtDiagnostic(code, severity, message, nodeId)
    }

    /** Records a declared loss once. */
    public fun loss(text: String) {
        losses += text
    }

    /** Resets per-screen state before rendering another screen. */
    public fun beginScreen(screen: MtScreen?) {
        this.screen = screen
        component = null
        depth = 0
        componentDepth = 0
        stateFields.clear()
        bindingFields.clear()
        actions.clear()
        paramNames = emptySet()
        itemVariables.clear()
        usedFieldNames.clear()
    }

    /** Resets state before rendering a component definition. */
    public fun beginComponent(component: MtComponent) {
        screen = null
        this.component = component
        depth = 0
        componentDepth = 0
        stateFields.clear()
        bindingFields.clear()
        actions.clear()
        paramNames = component.params.map { SwiftNames.camel(it.name, "value") }.toSet()
        itemVariables.clear()
        usedFieldNames.clear()
        usedFieldNames += paramNames
    }

    /** Claims a unique state field name. */
    public fun uniqueFieldName(preferred: String): String {
        val base = SwiftNames.identifier(SwiftNames.camel(preferred, "value"))
        if (usedFieldNames.add(base)) return base
        var counter = 2
        var candidate = base + counter
        while (!usedFieldNames.add(candidate)) {
            counter++
            candidate = base + counter
        }
        return candidate
    }

    /** Registers a state field for a node, returning the existing one on repeat. */
    public fun registerField(field: SwiftStateField): SwiftStateField {
        val key = field.nodeId?.value ?: field.name
        val existing = stateFields[key]
        if (existing != null) return existing
        stateFields[key] = field
        field.bindingPath?.let { bindingFields[it] = field }
        return field
    }

    /** Looks up a component by the reference stored on an instance node. */
    public fun componentFor(node: MtNode): MtComponent? {
        val ref =
            node
                .textProp("component")
                .ifEmpty { node.textProp("name") }
                .ifEmpty { node.textProp("ref") }
        if (ref.isNotEmpty()) componentsByKey[ref]?.let { return it }
        return componentsByKey[node.id.value]
    }

    /** True when state lives on an observable model rather than the view. */
    public val usesModel: Boolean get() = options.useObservableModel && component == null

    /** Member access prefix for state, for example model. or empty. */
    public val statePrefix: String get() = if (usesModel) "model." else ""

    /** Binding expression for a field, for example $model.name. */
    public fun bindingExpr(field: SwiftStateField): String = "\$" + statePrefix + field.name

    /** Value expression for a field. */
    public fun valueExpr(field: SwiftStateField): String = statePrefix + field.name

    public companion object {
        /** Maximum component expansion depth before a cycle is declared. */
        public const val MAX_COMPONENT_DEPTH: Int = 16
    }
}
