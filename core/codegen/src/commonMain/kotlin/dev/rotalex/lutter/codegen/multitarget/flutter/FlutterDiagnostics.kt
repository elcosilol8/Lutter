package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtId

/**
 * Severity values used in [MtDiagnostic] records produced by this backend.
 * They are plain strings in the shared intermediate representation, so the
 * constants here keep every producer consistent.
 */
public object FlutterSeverity {
    /** Generation cannot honour the input; output is a placeholder. */
    public const val ERROR: String = "error"

    /** Generation succeeded with a declared loss or a repaired value. */
    public const val WARNING: String = "warning"

    /** Informational note about a mapping decision. */
    public const val INFO: String = "info"
}

/**
 * Stable diagnostic codes emitted by the Flutter backend. Codes are part of
 * the public surface: editor tooling can key help text and quick fixes off
 * them, so they never change spelling once published.
 */
public object FlutterDiagnosticCode {
    /** Options failed validation. */
    public const val INVALID_OPTIONS: String = "flutter.invalid_options"

    /** Document has no screens. */
    public const val NO_SCREENS: String = "flutter.no_screens"

    /** Two screens resolve to the same route. */
    public const val DUPLICATE_ROUTE: String = "flutter.duplicate_route"

    /** Two screens or components resolve to the same class name. */
    public const val DUPLICATE_NAME: String = "flutter.duplicate_name"

    /** Node kind has no Flutter mapping. */
    public const val UNKNOWN_NODE_KIND: String = "flutter.unknown_node_kind"

    /** Prop has no Flutter mapping for its node kind. */
    public const val UNKNOWN_PROP: String = "flutter.unknown_prop"

    /** Prop value has the wrong type and was replaced by a default. */
    public const val PROP_TYPE_MISMATCH: String = "flutter.prop_type_mismatch"

    /** Prop value is outside the range Flutter accepts. */
    public const val PROP_OUT_OF_RANGE: String = "flutter.prop_out_of_range"

    /** Component instance references a component that does not exist. */
    public const val MISSING_COMPONENT: String = "flutter.missing_component"

    /** Resource reference cannot be resolved. */
    public const val MISSING_RESOURCE: String = "flutter.missing_resource"

    /** Binding path is not a valid dotted identifier path. */
    public const val INVALID_BINDING: String = "flutter.invalid_binding"

    /** Action verb is not recognised and was routed to a callback. */
    public const val UNKNOWN_ACTION: String = "flutter.unknown_action"

    /** Navigation action targets a route that no screen provides. */
    public const val UNKNOWN_ROUTE: String = "flutter.unknown_route"

    /** Theme token cannot be mapped to a Flutter theme slot. */
    public const val UNMAPPED_TOKEN: String = "flutter.unmapped_token"

    /** Tabs node children do not match its tab labels. */
    public const val TAB_MISMATCH: String = "flutter.tab_mismatch"

    /** Slider minimum is not below its maximum. */
    public const val SLIDER_RANGE: String = "flutter.slider_range"

    /** Duplicate node id inside one document. */
    public const val DUPLICATE_NODE_ID: String = "flutter.duplicate_node_id"

    /** Generated Dart failed the internal source check. */
    public const val GENERATED_SOURCE_INVALID: String = "flutter.generated_source_invalid"

    /** A declared loss was recorded for the document. */
    public const val DECLARED_LOSS: String = "flutter.declared_loss"
}

/**
 * Collects diagnostics and declared losses during one generation run.
 *
 * Losses are deduplicated in first-seen order: a document with fifty
 * gradient backgrounds declares the gradient loss once, not fifty times.
 * Diagnostics keep every occurrence because each one points at a node.
 */
public class FlutterReport {
    private val diagnosticList = mutableListOf<MtDiagnostic>()
    private val lossSet = LinkedHashSet<String>()

    /**
     * Records a diagnostic.
     */
    public fun diagnostic(
        code: String,
        severity: String,
        message: String,
        nodeId: MtId? = null,
    ) {
        diagnosticList += MtDiagnostic(code, severity, message, nodeId)
    }

    /**
     * Records an error diagnostic.
     */
    public fun error(
        code: String,
        message: String,
        nodeId: MtId? = null,
    ): Unit = diagnostic(code, FlutterSeverity.ERROR, message, nodeId)

    /**
     * Records a warning diagnostic.
     */
    public fun warning(
        code: String,
        message: String,
        nodeId: MtId? = null,
    ): Unit = diagnostic(code, FlutterSeverity.WARNING, message, nodeId)

    /**
     * Records an informational diagnostic.
     */
    public fun info(
        code: String,
        message: String,
        nodeId: MtId? = null,
    ): Unit = diagnostic(code, FlutterSeverity.INFO, message, nodeId)

    /**
     * Records a declared loss: something the document expressed that the
     * Flutter output does not reproduce exactly.
     */
    public fun loss(description: String) {
        lossSet += description
    }

    /**
     * Records a loss together with a warning diagnostic pointing at the
     * node that caused it.
     */
    public fun lossAt(
        description: String,
        nodeId: MtId?,
    ) {
        loss(description)
        warning(FlutterDiagnosticCode.DECLARED_LOSS, description, nodeId)
    }

    /**
     * Diagnostics in emission order.
     */
    public fun diagnostics(): List<MtDiagnostic> = diagnosticList.toList()

    /**
     * Declared losses in first-seen order.
     */
    public fun losses(): List<String> = lossSet.toList()

    /**
     * True when any error diagnostic was recorded.
     */
    public fun hasErrors(): Boolean = diagnosticList.any { it.severity == FlutterSeverity.ERROR }

    /**
     * Diagnostics filtered by [code].
     */
    public fun byCode(code: String): List<MtDiagnostic> = diagnosticList.filter { it.code == code }

    /**
     * Merges another report into this one, preserving order.
     */
    public fun absorb(other: FlutterReport) {
        diagnosticList += other.diagnosticList
        lossSet += other.lossSet
    }
}
