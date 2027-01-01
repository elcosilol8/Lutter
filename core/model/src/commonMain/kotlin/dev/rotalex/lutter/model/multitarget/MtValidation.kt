package dev.rotalex.lutter.model.multitarget

/**
 * Options controlling validation strictness.
 */
public data class MtValidationOptions(
    val strictUnknownProps: Boolean = false,
    val requireRoutes: Boolean = false,
    val requireAccessibilityLabels: Boolean = true,
    val checkContrast: Boolean = false,
    val maxDepth: Int = 64,
    val maxNodesPerScreen: Int = 5000,
)

/**
 * Validation outcome with grouped diagnostics.
 */
public data class MtValidationResult(
    val diagnostics: List<MtDiagnostic>,
) {
    /**
     * True when there are no error diagnostics.
     */
    val isValid: Boolean get() = diagnostics.none { it.isError }

    /**
     * Error diagnostics only.
     */
    val errors: List<MtDiagnostic> get() = diagnostics.filter { it.isError }

    /**
     * Warning diagnostics only.
     */
    val warnings: List<MtDiagnostic> get() = diagnostics.filter { it.isWarning }

    /**
     * Diagnostics grouped by code.
     */
    public fun byCode(): Map<String, List<MtDiagnostic>> = diagnostics.groupBy { it.code }

    /**
     * Diagnostics attached to one node.
     */
    public fun forNode(id: MtId): List<MtDiagnostic> = diagnostics.filter { it.nodeId == id }

    /**
     * One line summary for status bars.
     */
    public fun summary(): String = errors.size.toString() + " errors, " + warnings.size + " warnings"
}

/**
 * Structural and semantic validation of documents and trees.
 * Every rule emits a stable code so editors can link documentation.
 */
public object MtValidator {
    /**
     * Validates a whole document.
     */
    public fun validate(
        document: MtDocument,
        options: MtValidationOptions = MtValidationOptions(),
    ): MtValidationResult {
        val diagnostics = mutableListOf<MtDiagnostic>()
        validateDocumentShape(document, options, diagnostics)
        validateTheme(document, diagnostics)
        val seenNodeIds = mutableSetOf<MtId>()
        for (screen in document.screens) {
            validateTree(screen.root, document, options, diagnostics, seenNodeIds)
            val count = MtTree.count(screen.root)
            if (count > options.maxNodesPerScreen) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "screen.too-large",
                        "Screen " + screen.name + " has " + count + " nodes",
                        screen.root.id,
                    ),
                )
            }
        }
        for (component in document.components) {
            validateTree(component.root, document, options, diagnostics, seenNodeIds)
            validateComponent(document, component, diagnostics)
        }
        validateReferences(document, diagnostics)
        return MtValidationResult(diagnostics)
    }

    private fun validateDocumentShape(
        document: MtDocument,
        options: MtValidationOptions,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        if (document.name.isBlank()) {
            diagnostics.add(MtDiagnostic.error("document.blank-name", "Document name is blank"))
        }
        if (!MtId.isValid(document.id.value)) {
            diagnostics.add(
                MtDiagnostic.error("document.bad-id", "Document id is malformed: " + document.id),
            )
        }
        if (!MtSchema.isSupported(document.schemaVersion)) {
            diagnostics.add(
                MtDiagnostic.error(
                    "document.bad-schema",
                    "Unsupported schema version " + document.schemaVersion,
                ),
            )
        }
        if (document.screens.isEmpty()) {
            diagnostics.add(
                MtDiagnostic.warning("document.no-screens", "Document has no screens"),
            )
        }
        val screenIds = mutableSetOf<MtId>()
        for (screen in document.screens) {
            if (!screenIds.add(screen.id)) {
                diagnostics.add(
                    MtDiagnostic.error("screen.duplicate-id", "Duplicate screen id " + screen.id),
                )
            }
            if (screen.name.isBlank()) {
                diagnostics.add(
                    MtDiagnostic.error("screen.blank-name", "Screen " + screen.id + " has no name"),
                )
            }
            if (options.requireRoutes && screen.route.isBlank()) {
                diagnostics.add(
                    MtDiagnostic.error("screen.missing-route", "Screen " + screen.name + " has no route"),
                )
            }
            if (screen.route.isNotBlank() && !screen.route.startsWith("/")) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "screen.route-not-rooted",
                        "Route " + screen.route + " should start with a slash",
                    ),
                )
            }
            if (screen.route.contains(' ')) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "screen.route-has-space",
                        "Route " + screen.route + " contains spaces",
                    ),
                )
            }
        }
        val routes = document.screens.map { it.route }.filter { it.isNotBlank() }
        for (route in routes.groupBy { it }.filterValues { it.size > 1 }.keys) {
            diagnostics.add(
                MtDiagnostic.error("screen.duplicate-route", "Duplicate route " + route),
            )
        }
        val componentNames = mutableSetOf<String>()
        for (component in document.components) {
            if (!componentNames.add(component.name)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "component.duplicate-name",
                        "Duplicate component name " + component.name,
                    ),
                )
            }
            if (component.name.isBlank() || !component.name.first().isUpperCase()) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "component.name-style",
                        "Component name should be PascalCase: " + component.name,
                    ),
                )
            }
        }
        val resourceNames = mutableSetOf<String>()
        for (resource in document.resources) {
            if (!resourceNames.add(resource.name)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "resource.duplicate-name",
                        "Duplicate resource name " + resource.name,
                    ),
                )
            }
            if (resource.value.isBlank()) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "resource.blank-value",
                        "Resource " + resource.name + " has no value",
                    ),
                )
            }
            if (resource.kind !in listOf("image", "string", "font", "icon", "audio", "video")) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "resource.unknown-kind",
                        "Unknown resource kind " + resource.kind,
                    ),
                )
            }
        }
    }

    private fun validateTheme(
        document: MtDocument,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        for ((name, reason) in MtTokens.brokenTokens(document.theme)) {
            diagnostics.add(
                MtDiagnostic.error("theme.broken-token", "Token " + name + " " + reason),
            )
        }
        for (missing in MtTokens.missingStandardTokens(document.theme)) {
            diagnostics.add(
                MtDiagnostic.info("theme.missing-standard", "Standard token missing: " + missing),
            )
        }
        for (name in document.theme.tokens.keys) {
            if (name.isBlank() || name.any { it.isWhitespace() }) {
                diagnostics.add(
                    MtDiagnostic.error("theme.bad-token-name", "Malformed token name: " + name),
                )
            }
        }
    }

    private fun validateComponent(
        document: MtDocument,
        component: MtComponent,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        val paramNames = mutableSetOf<String>()
        for (param in component.params) {
            if (!paramNames.add(param.name)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "component.duplicate-param",
                        "Duplicate param " + param.name + " in " + component.name,
                    ),
                )
            }
            if (param.type !in listOf("text", "number", "bool", "color", "node", "list", "map")) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "component.unknown-param-type",
                        "Param " + param.name + " has unknown type " + param.type,
                    ),
                )
            }
            if (param.required && param.default != null) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "component.required-with-default",
                        "Required param " + param.name + " also declares a default",
                    ),
                )
            }
            val default = param.default
            if (default != null) {
                val typeOk = paramTypeAccepts(param.type, default)
                if (!typeOk) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "component.param-default-type",
                            "Default of param " + param.name + " is not " + param.type,
                        ),
                    )
                }
            }
        }
        val usedBindings =
            MtTree
                .preorder(component.root)
                .flatMap { node -> node.props.flatMap { it.value.bindingPaths() } }
                .mapNotNull { MtBindings.rootOf(it) }
                .toSet()
        for (param in component.params) {
            if (param.name !in usedBindings) {
                diagnostics.add(
                    MtDiagnostic.info(
                        "component.unused-param",
                        "Param " + param.name + " of " + component.name + " is never bound",
                    ),
                )
            }
        }
    }

    private fun paramTypeAccepts(
        type: String,
        value: MtValue,
    ): Boolean {
        val typeName = type
        return when (typeName) {
            "text" -> {
                value is MtValue.Text || value is MtValue.Binding
            }

            "number" -> {
                value is MtValue.Number || value is MtValue.Binding
            }

            "bool" -> {
                value is MtValue.Bool || value is MtValue.Binding
            }

            "color" -> {
                value is MtValue.Color ||
                    value is MtValue.TokenRef ||
                    value is MtValue.Binding
            }

            "list" -> {
                value is MtValue.ListValue || value is MtValue.Binding
            }

            "map" -> {
                value is MtValue.MapValue || value is MtValue.Binding
            }

            else -> {
                true
            }
        }
    }

    private fun validateReferences(
        document: MtDocument,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        val routes = MtDocumentOps.routes(document).toSet()
        for (target in MtActions.navigationTargets(document)) {
            val normalized = MtNormalization.normalizeRoute(target)
            if (routes.isNotEmpty() &&
                normalized !in routes &&
                routes.none { MtNormalization.normalizeRoute(it) == normalized }
            ) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "navigation.unknown-route",
                        "Navigation target has no screen: " + target,
                    ),
                )
            }
        }
        val declared = document.components.map { it.name }.toSet()
        for (node in MtDocumentOps.allNodes(document)) {
            if (node.kind == MtNodeKinds.COMPONENT_INSTANCE) {
                val name = node.textProp("component")
                if (name.isNotBlank() && name !in declared) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "component.unknown-instance",
                            "Instance of undeclared component " + name,
                            node.id,
                        ),
                    )
                }
                val component = document.componentByName(name)
                if (component != null) {
                    for (param in component.requiredParams()) {
                        if (!node.hasProp(param.name)) {
                            diagnostics.add(
                                MtDiagnostic.error(
                                    "component.missing-argument",
                                    "Instance of " + name + " misses required " + param.name,
                                    node.id,
                                ),
                            )
                        }
                    }
                    val known = component.params.map { it.name }.toSet() + "component"
                    for (prop in node.props) {
                        val param = component.params.firstOrNull { it.name == prop.name }
                        if (param != null && !paramTypeAccepts(param.type, prop.value)) {
                            diagnostics.add(
                                MtDiagnostic.error(
                                    "component.argument-type",
                                    "Argument " + param.name + " of " + name +
                                        " expects " + param.type + ", found " +
                                        prop.value.typeName(),
                                    node.id,
                                ),
                            )
                        }
                        if (prop.name !in known) {
                            diagnostics.add(
                                MtDiagnostic.warning(
                                    "component.unknown-argument",
                                    "Instance of " + name + " passes unknown " + prop.name,
                                    node.id,
                                ),
                            )
                        }
                    }
                }
            }
            if (node.kind == MtNodeKinds.IMAGE) {
                val src = node.textProp(MtProps.SRC)
                if (src.isNotBlank() &&
                    document.resources.isNotEmpty() &&
                    document.resourceByName(src) == null &&
                    !src.contains("://") &&
                    !src.startsWith("data:")
                ) {
                    diagnostics.add(
                        MtDiagnostic.info(
                            "resource.undeclared-src",
                            "Image source is not a declared resource: " + src,
                            node.id,
                        ),
                    )
                }
            }
        }
        for (token in MtDocumentOps.tokenRefs(document)) {
            if (token !in document.theme.tokens) {
                diagnostics.add(
                    MtDiagnostic.error("theme.unknown-token", "Unknown token referenced: " + token),
                )
            }
        }
    }

    /**
     * Validates one tree in isolation.
     */
    public fun validateTree(
        root: MtNode,
        document: MtDocument? = null,
        options: MtValidationOptions = MtValidationOptions(),
    ): MtValidationResult {
        val diagnostics = mutableListOf<MtDiagnostic>()
        validateTree(root, document, options, diagnostics, mutableSetOf())
        return MtValidationResult(diagnostics)
    }

    private fun validateTree(
        root: MtNode,
        document: MtDocument?,
        options: MtValidationOptions,
        diagnostics: MutableList<MtDiagnostic>,
        seenNodeIds: MutableSet<MtId>,
    ) {
        for (visit in MtTree.visits(root)) {
            val node = visit.node
            if (!seenNodeIds.add(node.id)) {
                diagnostics.add(
                    MtDiagnostic.error("node.duplicate-id", "Duplicate node id " + node.id, node.id),
                )
            }
            if (!MtId.isValid(node.id.value)) {
                diagnostics.add(
                    MtDiagnostic.warning("node.bad-id", "Malformed node id " + node.id, node.id),
                )
            }
            if (visit.depth > options.maxDepth) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "node.too-deep",
                        "Node nested deeper than " + options.maxDepth,
                        node.id,
                    ),
                )
            }
            val spec = MtKindCatalog.spec(node.kind)
            if (spec == null) {
                val suggestion = MtNodeKinds.canonical(node.kind)
                diagnostics.add(
                    MtDiagnostic.error(
                        "node.unknown-kind",
                        "Unknown kind " + node.kind +
                            (suggestion?.let { ", did you mean " + it } ?: ""),
                        node.id,
                    ),
                )
                continue
            }
            if (!spec.acceptsChildCount(node.children.size)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "node.child-count",
                        node.kind + " expects " + arityText(spec) +
                            " children, found " + node.children.size,
                        node.id,
                    ),
                )
            }
            for (missing in spec.missingRequiredProps(node)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "node.missing-prop",
                        node.kind + " requires prop " + missing,
                        node.id,
                    ),
                )
            }
            for (child in node.children) {
                if (!spec.acceptsSlot(child.slot)) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "node.bad-slot",
                            node.kind + " has no slot " + child.slot,
                            child.id,
                        ),
                    )
                }
                if (!MtKindCatalog.mayContain(node.kind, child.kind)) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "node.bad-child",
                            node.kind + " should not contain " + child.kind,
                            child.id,
                        ),
                    )
                }
            }
            validateProps(node, options, diagnostics)
            validateKindSemantics(node, options, diagnostics)
        }
    }

    private fun arityText(spec: MtKindSpec): String =
        when {
            spec.maxChildren < 0 -> "at least " + spec.minChildren
            spec.minChildren == spec.maxChildren -> spec.minChildren.toString()
            else -> spec.minChildren.toString() + " to " + spec.maxChildren
        }

    private fun validateProps(
        node: MtNode,
        options: MtValidationOptions,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        val seen = mutableSetOf<String>()
        for (prop in node.props) {
            if (!seen.add(prop.name)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "prop.duplicate",
                        "Duplicate prop " + prop.name + " on " + node.kind,
                        node.id,
                    ),
                )
            }
            if (prop.name.isBlank()) {
                diagnostics.add(
                    MtDiagnostic.error("prop.blank-name", "Blank prop name on " + node.kind, node.id),
                )
                continue
            }
            if (node.kind == MtNodeKinds.COMPONENT_INSTANCE && prop.name != "component") {
                for (path in prop.value.bindingPaths()) {
                    if (!MtBindings.isValidPath(path)) {
                        diagnostics.add(
                            MtDiagnostic.error(
                                "binding.bad-path",
                                "Malformed binding path " + path,
                                node.id,
                            ),
                        )
                    }
                }
                continue
            }
            val spec = MtPropCatalog.spec(prop.name)
            if (spec == null) {
                if (options.strictUnknownProps &&
                    node.kind != MtNodeKinds.COMPONENT_INSTANCE
                ) {
                    val suggestion = MtPropCatalog.suggest(prop.name)
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "prop.unknown",
                            "Unknown prop " + prop.name +
                                (suggestion?.let { ", did you mean " + it } ?: ""),
                            node.id,
                        ),
                    )
                }
                continue
            }
            if (!spec.accepts(prop.value)) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "prop.bad-value",
                        "Prop " + prop.name + " expects " + spec.expectation() +
                            ", found " + prop.value.typeName() + " " + prop.value.display(),
                        node.id,
                    ),
                )
            }
            for (path in prop.value.bindingPaths()) {
                if (!MtBindings.isValidPath(path)) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "binding.bad-path",
                            "Malformed binding path " + path,
                            node.id,
                        ),
                    )
                }
            }
            if (prop.name == MtProps.ON_CLICK &&
                prop.value is MtValue.Text &&
                prop.value.value.isNotBlank() &&
                !MtActions.isValid(prop.value.value)
            ) {
                diagnostics.add(
                    MtDiagnostic.warning(
                        "action.unknown",
                        "Unknown or malformed action " + prop.value.value,
                        node.id,
                    ),
                )
            }
            if (prop.name == MtProps.ROUTE &&
                prop.value is MtValue.Text &&
                prop.value.value.contains(' ')
            ) {
                diagnostics.add(
                    MtDiagnostic.error(
                        "prop.bad-route",
                        "Route prop contains spaces: " + prop.value.value,
                        node.id,
                    ),
                )
            }
        }
    }

    private fun validateKindSemantics(
        node: MtNode,
        options: MtValidationOptions,
        diagnostics: MutableList<MtDiagnostic>,
    ) {
        when (node.kind) {
            MtNodeKinds.SLIDER, MtNodeKinds.PROGRESS -> {
                val min = node.numberProp(MtProps.MIN, 0.0)
                val max = node.numberProp(MtProps.MAX, 1.0)
                if (max <= min) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "range.inverted",
                            node.kind + " max must exceed min",
                            node.id,
                        ),
                    )
                }
                val value = node.prop(MtProps.VALUE)
                if (value is MtValue.Number && (value.value < min || value.value > max)) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "range.value-outside",
                            node.kind + " value outside its range",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.CONDITIONAL -> {
                val condition = node.textProp("condition")
                if (condition.isNotBlank() && MtExpressions.parseOrNull(condition) == null) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "condition.unparseable",
                            "Condition does not parse: " + condition,
                            node.id,
                        ),
                    )
                }
                val slots = node.children.mapNotNull { it.slot }.toSet()
                if ("then" !in slots && node.children.isNotEmpty()) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "condition.no-then",
                            "Conditional has no then branch",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.REPEAT -> {
                val items = node.textProp("items")
                if (items.isNotBlank() && !MtBindings.isValidPath(items)) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "repeat.bad-items",
                            "Repeat items is not a binding path: " + items,
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.GRID -> {
                val columns = node.numberProp("columns", 2.0)
                if (!MtNumbers.isIntegral(columns) || columns < 1) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "grid.bad-columns",
                            "Grid columns must be a positive integer",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.IMAGE -> {
                if (options.requireAccessibilityLabels &&
                    node.textProp(MtProps.CONTENT_DESCRIPTION).isBlank()
                ) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "a11y.image-unlabeled",
                            "Image has no content description",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.BUTTON, MtNodeKinds.CHIP, MtNodeKinds.FAB -> {
                if (options.requireAccessibilityLabels &&
                    MtAccessibility.labelOf(node).isBlank()
                ) {
                    diagnostics.add(
                        MtDiagnostic.error(
                            "a11y.missing-label",
                            node.kind + " has no accessible label",
                            node.id,
                        ),
                    )
                }
                if (node.textProp(MtProps.ON_CLICK).isBlank() &&
                    node.textProp(MtProps.ROUTE).isBlank() &&
                    node.boolProp(MtProps.ENABLED, true)
                ) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "action.missing",
                            node.kind + " has no onClick action or route",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.TEXT_FIELD -> {
                if (node.textProp(MtProps.LABEL).isBlank() &&
                    node.textProp(MtProps.PLACEHOLDER).isBlank()
                ) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "a11y.field-unlabeled",
                            "TextField needs a label or placeholder",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.SCAFFOLD -> {
                val slots = node.children.mapNotNull { it.slot }
                for (slot in slots.groupBy { it }.filterValues { it.size > 1 }.keys) {
                    if (slot != "content") {
                        diagnostics.add(
                            MtDiagnostic.error(
                                "scaffold.duplicate-slot",
                                "Scaffold slot " + slot + " used more than once",
                                node.id,
                            ),
                        )
                    }
                }
            }

            MtNodeKinds.TABS -> {
                if (node.children.size == 1) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "tabs.single",
                            "Tabs with a single tab should be a plain label",
                            node.id,
                        ),
                    )
                }
            }

            MtNodeKinds.DIALOG -> {
                val hasActions = node.children.any { it.slot == "actions" }
                if (!hasActions) {
                    diagnostics.add(
                        MtDiagnostic.warning(
                            "dialog.no-actions",
                            "Dialog has no actions slot children",
                            node.id,
                        ),
                    )
                }
            }
        }
        if (options.checkContrast) {
            val theme = MtTokens.defaultLight()
            val findings =
                MtAccessibility
                    .audit(node, theme)
                    .filter { it.code == "a11y.low-contrast" && it.nodeId == node.id }
            for (finding in findings) {
                diagnostics.add(
                    MtDiagnostic.warning(finding.code, finding.message, finding.nodeId),
                )
            }
        }
    }
}
