package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Pre-generation validation of a document against what the Flutter
 * backend can honour.
 *
 * Validation never blocks generation: every problem becomes a diagnostic
 * and generation proceeds with the documented fallback, so the editor can
 * show the full problem list from one run instead of failing on the first.
 */
public object FlutterValidation {
    /**
     * Validates [document] under [options], recording diagnostics on
     * [report].
     */
    public fun validate(
        document: MtDocument,
        options: FlutterOptions,
        report: FlutterReport,
    ) {
        for (problem in options.validate()) {
            report.error(FlutterDiagnosticCode.INVALID_OPTIONS, problem)
        }
        if (document.screens.isEmpty()) {
            report.error(
                FlutterDiagnosticCode.NO_SCREENS,
                "document '${document.name}' has no screens; an empty app was generated",
            )
        }
        validateNodeIds(document, report)
        validateScreens(document, report)
        validateComponents(document, report)
        FlutterResources.validate(document, report)
        for (screen in document.screens) {
            validateTree(screen.root, document, report)
        }
        for (component in document.components) {
            validateTree(component.root, document, report)
        }
    }

    private fun validateNodeIds(
        document: MtDocument,
        report: FlutterReport,
    ) {
        val seen = LinkedHashMap<String, Int>()
        val roots = document.screens.map { it.root } + document.components.map { it.root }
        for (root in roots) {
            for (node in walkNodes(root)) {
                seen[node.id.value] = (seen[node.id.value] ?: 0) + 1
            }
        }
        for ((id, count) in seen.entries.sortedBy { it.key }) {
            if (count > 1) {
                report.warning(
                    FlutterDiagnosticCode.DUPLICATE_NODE_ID,
                    "node id '$id' appears $count times in the document",
                )
            }
        }
    }

    private fun validateScreens(
        document: MtDocument,
        report: FlutterReport,
    ) {
        val names = document.screens.map { it.name }
        for ((name, group) in names.groupBy { it }.filterValues { it.size > 1 }) {
            report.warning(
                FlutterDiagnosticCode.DUPLICATE_NAME,
                "screen name '$name' is used by ${group.size} screens",
            )
        }
        for (screen in document.screens) {
            if (screen.name.isBlank()) {
                report.warning(
                    FlutterDiagnosticCode.DUPLICATE_NAME,
                    "screen '${screen.id.value}' has a blank name",
                )
            }
            val route = DartNames.route(screen.route, screen.name)
            for (parameter in FlutterNavigation.routeParameters(route)) {
                if (!DartNames.isValidIdentifier(parameter)) {
                    report.warning(
                        FlutterDiagnosticCode.INVALID_BINDING,
                        "route '$route' parameter '$parameter' is not a valid identifier",
                    )
                }
            }
        }
    }

    private fun validateComponents(
        document: MtDocument,
        report: FlutterReport,
    ) {
        val names = document.components.map { it.name }
        for ((name, group) in names.groupBy { it }.filterValues { it.size > 1 }) {
            report.warning(
                FlutterDiagnosticCode.DUPLICATE_NAME,
                "component name '$name' is used by ${group.size} components",
            )
        }
        for (component in document.components) {
            val paramNames = component.params.map { it.name }
            for ((name, group) in paramNames.groupBy { it }.filterValues { it.size > 1 }) {
                report.error(
                    FlutterDiagnosticCode.DUPLICATE_NAME,
                    "component '${component.name}' declares param '$name' ${group.size} times",
                )
            }
            for (param in component.params) {
                if (FlutterComponents.dartType(param.type) == "dynamic" &&
                    param.type.lowercase() !in setOf("dynamic", "any")
                ) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "component '${component.name}' param '${param.name}' has unknown " +
                            "type '${param.type}' and was generated as dynamic",
                    )
                }
            }
        }
    }

    private fun validateTree(
        root: MtNode,
        document: MtDocument,
        report: FlutterReport,
    ) {
        for (node in walkNodes(root)) {
            if (node.kind !in FlutterNodeCatalog.knownKinds) {
                continue
            }
            for (prop in node.props) {
                if (!FlutterNodeCatalog.isKnownProp(node.kind, prop.name)) {
                    report.warning(
                        FlutterDiagnosticCode.UNKNOWN_PROP,
                        "prop '${prop.name}' is not understood on ${node.kind} node " +
                            "'${node.id.value}' and was ignored",
                        node.id,
                    )
                }
                val value = prop.value
                if (value is MtValue.Binding &&
                    !FlutterStateAnalysis.isValidBindingPath(value.path)
                ) {
                    report.error(
                        FlutterDiagnosticCode.INVALID_BINDING,
                        "binding path '${value.path}' on node '${node.id.value}' is invalid",
                        node.id,
                    )
                }
                if (value is MtValue.TokenRef &&
                    document.theme.tokens.keys.none {
                        FlutterColors.normalizeTokenName(it) ==
                            FlutterColors.normalizeTokenName(value.name)
                    } &&
                    FlutterColors.colorSchemeSlot(value.name) == null
                ) {
                    report.warning(
                        FlutterDiagnosticCode.UNMAPPED_TOKEN,
                        "token '${value.name}' on node '${node.id.value}' is not defined in the theme",
                        node.id,
                    )
                }
            }
            validateNodeSpecific(node, document, report)
        }
    }

    private fun validateNodeSpecific(
        node: MtNode,
        document: MtDocument,
        report: FlutterReport,
    ) {
        when (node.kind) {
            "Slider" -> {
                val min = node.numberPropOrNull("min") ?: 0.0
                val max = node.numberPropOrNull("max") ?: 1.0
                if (min >= max) {
                    report.error(
                        FlutterDiagnosticCode.SLIDER_RANGE,
                        "slider '${node.id.value}' has min $min which is not below max $max",
                        node.id,
                    )
                }
                val value = node.numberPropOrNull("value")
                if (value != null && (value < min || value > max)) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_OUT_OF_RANGE,
                        "slider '${node.id.value}' value $value is outside $min..$max",
                        node.id,
                    )
                }
            }

            "Tabs" -> {
                val labels = node.textListProp("labels")
                if (labels.isNotEmpty() && labels.size != node.children.size) {
                    report.warning(
                        FlutterDiagnosticCode.TAB_MISMATCH,
                        "tabs node '${node.id.value}' has ${labels.size} labels for " +
                            "${node.children.size} bodies",
                        node.id,
                    )
                }
            }

            "Image" -> {
                val src = node.textOrNull("src")
                if (src != null && !src.startsWith("http") && !src.contains('/')) {
                    val known = document.resources.any { it.name == src || it.id.value == src }
                    if (!known) {
                        report.warning(
                            FlutterDiagnosticCode.MISSING_RESOURCE,
                            "image '${node.id.value}' src '$src' matches no resource " +
                                "and is not a path or URL",
                            node.id,
                        )
                    }
                }
            }

            "ComponentInstance" -> {
                val reference = node.textOrNull("component") ?: node.textOrNull("componentId")
                if (reference == null) {
                    report.error(
                        FlutterDiagnosticCode.MISSING_COMPONENT,
                        "component instance '${node.id.value}' names no component",
                        node.id,
                    )
                }
            }

            "Text" -> {
                if (node.prop("text") == null && node.prop("label") == null) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "text node '${node.id.value}' has no text",
                        node.id,
                    )
                }
            }

            "Button" -> {
                if (node.prop("text") == null &&
                    node.prop("label") == null &&
                    node.textOrNull("icon") == null
                ) {
                    report.warning(
                        FlutterDiagnosticCode.PROP_TYPE_MISMATCH,
                        "button '${node.id.value}' has no label or icon",
                        node.id,
                    )
                }
            }

            else -> {
                Unit
            }
        }
        val opacity = node.numberPropOrNull("opacity")
        if (opacity != null && (opacity < 0.0 || opacity > 1.0)) {
            report.warning(
                FlutterDiagnosticCode.PROP_OUT_OF_RANGE,
                "opacity $opacity on node '${node.id.value}' is outside 0.0..1.0 and was clamped",
                node.id,
            )
        }
        val fontSize = node.numberPropOrNull("fontSize")
        if (fontSize != null && fontSize <= 0.0) {
            report.warning(
                FlutterDiagnosticCode.PROP_OUT_OF_RANGE,
                "fontSize $fontSize on node '${node.id.value}' must be positive",
                node.id,
            )
        }
    }
}
