package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Shared state for one generation run: the document, options, report, the
 * analysed state plan, resolved screen routes and class names, and the
 * component and resource indexes emitters look up.
 *
 * Name resolution happens once here so every file agrees on class names,
 * file names and routes even when document names collide.
 */
public class FlutterEmitContext(
    public val document: MtDocument,
    public val options: FlutterOptions,
    public val report: FlutterReport = FlutterReport(),
) {
    /** Document level state derived from bindings and actions. */
    public val statePlan: FlutterStatePlan = FlutterStateAnalysis.analyze(document, report)

    private val screenClassNames = LinkedHashMap<String, String>()
    private val screenFileBases = LinkedHashMap<String, String>()
    private val screenRoutes = LinkedHashMap<String, String>()
    private val routeConstants = LinkedHashMap<String, String>()
    private val componentClassNames = LinkedHashMap<String, String>()
    private val componentFileBases = LinkedHashMap<String, String>()

    /** Components indexed by their document name. */
    public val componentsByName: Map<String, MtComponent> =
        document.components.associateBy { it.name }

    /** Components indexed by their document id. */
    public val componentsById: Map<String, MtComponent> =
        document.components.associateBy { it.id.value }

    /** Resources indexed by name. */
    public val resourcesByName: Map<String, MtResource> =
        document.resources.associateBy { it.name }

    /** Resources indexed by id. */
    public val resourcesById: Map<String, MtResource> =
        document.resources.associateBy { it.id.value }

    init {
        val classRegistry = DartNameRegistry(DartNames.frameworkClassNames)
        val fileRegistry = DartNameRegistry()
        val routeRegistry = DartNameRegistry()
        val constantRegistry = DartNameRegistry()
        for (screen in document.screens) {
            val baseClass = DartNames.className(screen.name, "Screen") + "Screen"
            val claimed = classRegistry.claim(baseClass)
            if (claimed != baseClass) {
                report.warning(
                    FlutterDiagnosticCode.DUPLICATE_NAME,
                    "screen '${screen.name}' class name '$baseClass' collides and was renamed to '$claimed'",
                )
            }
            screenClassNames[screen.id.value] = claimed
            screenFileBases[screen.id.value] =
                fileRegistry.claim(DartNames.fileBase(screen.name, "screen") + "_screen")
            val route = DartNames.route(screen.route, screen.name)
            if (route in screenRoutes.values) {
                report.error(
                    FlutterDiagnosticCode.DUPLICATE_ROUTE,
                    "screen '${screen.name}' route '$route' is already used by another screen",
                )
                screenRoutes[screen.id.value] = routeRegistry.claim(route)
            } else {
                routeRegistry.claim(route)
                screenRoutes[screen.id.value] = route
            }
        }
        for (screen in document.screens) {
            routeConstants[screen.id.value] =
                constantRegistry.claim(DartNames.routeConstant(screenRoutes[screen.id.value] ?: "/"))
        }
        for (component in document.components) {
            val baseClass = DartNames.className(component.name, "Component")
            val claimed = classRegistry.claim(baseClass)
            if (claimed != baseClass) {
                report.warning(
                    FlutterDiagnosticCode.DUPLICATE_NAME,
                    "component '${component.name}' class name '$baseClass' collides and was renamed to '$claimed'",
                )
            }
            componentClassNames[component.id.value] = claimed
            componentFileBases[component.id.value] =
                fileRegistry.claim(DartNames.fileBase(component.name, "component"))
        }
    }

    /**
     * Generated widget class name for [screen].
     */
    public fun screenClass(screen: MtScreen): String =
        screenClassNames[screen.id.value] ?: (DartNames.className(screen.name, "Screen") + "Screen")

    /**
     * Generated file path for [screen].
     */
    public fun screenPath(screen: MtScreen): String =
        "lib/screens/${screenFileBases[screen.id.value] ?: DartNames.fileBase(screen.name)}.dart"

    /**
     * Normalised route for [screen].
     */
    public fun screenRoute(screen: MtScreen): String =
        screenRoutes[screen.id.value] ?: DartNames.route(screen.route, screen.name)

    /**
     * Generated route constant name for [screen], unique across screens.
     */
    public fun routeConstant(screen: MtScreen): String =
        routeConstants[screen.id.value] ?: DartNames.routeConstant(screenRoute(screen))

    /**
     * Every screen route in document order.
     */
    public fun allRoutes(): List<String> = document.screens.map { screenRoute(it) }

    /**
     * The screen providing [route], matching parameterised routes segment
     * by segment, or null.
     */
    public fun screenForRoute(route: String): MtScreen? {
        val normalized = DartNames.route(route, route)
        return document.screens.firstOrNull { screen ->
            routeMatches(screenRoute(screen), normalized)
        }
    }

    /**
     * Generated widget class name for [component].
     */
    public fun componentClass(component: MtComponent): String =
        componentClassNames[component.id.value] ?: DartNames.className(component.name, "Component")

    /**
     * Generated file path for [component].
     */
    public fun componentPath(component: MtComponent): String =
        "lib/widgets/${componentFileBases[component.id.value] ?: DartNames.fileBase(component.name)}.dart"

    /**
     * Resolves a component reference stored in a node prop: by id first,
     * then by exact name, then by normalised name.
     */
    public fun resolveComponent(reference: String): MtComponent? =
        componentsById[reference]
            ?: componentsByName[reference]
            ?: document.components.firstOrNull {
                DartNames.className(it.name) == DartNames.className(reference)
            }

    /**
     * Resolves a resource reference by id or name.
     */
    public fun resolveResource(reference: String): MtResource? = resourcesById[reference] ?: resourcesByName[reference]

    /**
     * Dart expression for a theme token reference. Colour scheme slots read
     * from `Theme.of(context)`, custom colour tokens read from the
     * generated `AppTokens` class, and unknown tokens fall back to a
     * visible magenta with a loss so the mistake is obvious in review.
     */
    public fun tokenExpression(
        tokenName: String,
        node: MtNode? = null,
    ): DartExpr {
        val slot = FlutterColors.colorSchemeSlot(tokenName)
        if (slot != null) {
            return DartExpr.runtime("Theme.of(context).colorScheme.$slot")
        }
        val tokenValue =
            document.theme.tokens.entries
                .firstOrNull {
                    FlutterColors.normalizeTokenName(it.key) ==
                        FlutterColors.normalizeTokenName(tokenName)
                }?.value
        if (tokenValue != null) {
            return DartExpr.const("AppTokens.${DartNames.identifier(tokenName)}")
        }
        report.lossAt(
            "theme token '$tokenName' is not defined and was replaced with a magenta placeholder",
            node?.id,
        )
        return DartExpr.const("Color(0xFFFF00FF)")
    }

    /**
     * Dart colour expression for [value], or null when the value is not a
     * colour.
     */
    public fun colorExpression(
        value: MtValue,
        node: MtNode? = null,
    ): DartExpr? = FlutterColors.expression(value) { tokenName -> tokenExpression(tokenName, node) }

    public companion object {
        /**
         * True when [pattern] (which may contain `:param` segments) matches
         * the concrete [route].
         */
        public fun routeMatches(
            pattern: String,
            route: String,
        ): Boolean {
            val patternSegments = pattern.split('/').filter { it.isNotEmpty() }
            val routeSegments = route.split('/').filter { it.isNotEmpty() }
            if (patternSegments.size != routeSegments.size) return false
            return patternSegments.zip(routeSegments).all { (expected, actual) ->
                expected.startsWith(":") || expected == actual
            }
        }
    }
}

/**
 * Emission scope for one widget tree: a screen or a component.
 *
 * The scope knows the local ephemeral fields, the component parameters in
 * scope, the repeat item variables currently bound, and whether the emitted
 * code ended up reading document state, which decides whether the build
 * method needs a `state` local or a listenable builder wrapper.
 */
public class FlutterScope(
    public val context: FlutterEmitContext,
    public val localFields: List<FlutterLocalField>,
    public val paramNames: Set<String> = emptySet(),
    public val isStateful: Boolean = false,
    public val ownerName: String = "",
) {
    /** Set when emitted code reads document state through `state.`. */
    public var usesState: Boolean = false
        private set

    /** Set when emitted code writes document state through a callback. */
    public var writesState: Boolean = false
        private set

    /** Set when emitted code calls the generated actions interface. */
    public var usesActions: Boolean = false
        private set

    private val itemVariables = mutableListOf<String>()

    /**
     * Name of the form key field when the owning screen wraps its body in
     * a `Form`, so submit actions can validate before running.
     */
    public var formKeyName: String? = null

    /**
     * Runs [body] with [variable] bound as the current repeat item.
     */
    public fun <T> withItem(
        variable: String,
        body: () -> T,
    ): T {
        itemVariables += variable
        try {
            return body()
        } finally {
            itemVariables.removeAt(itemVariables.lastIndex)
        }
    }

    /**
     * The innermost repeat item variable, or null outside a repeat.
     */
    public fun currentItem(): String? = itemVariables.lastOrNull()

    /**
     * Marks that generated code reads document state.
     */
    public fun markUsesState() {
        usesState = true
    }

    /**
     * Marks that generated code writes document state.
     */
    public fun markWritesState() {
        writesState = true
    }

    /**
     * Marks that generated code calls the actions interface.
     */
    public fun markUsesActions() {
        usesActions = true
    }

    /**
     * Dart read expression for a binding [path] in this scope.
     *
     * Resolution order: repeat item fields, component parameters, local
     * ephemeral fields, then document state according to the configured
     * strategy. Unknown roots are still generated as document state reads
     * when the strategy supports it, because the analysis pass normally
     * creates the field; under the none strategy a typed placeholder is
     * emitted with a declared loss.
     */
    public fun bindingExpression(
        path: String,
        node: MtNode? = null,
    ): DartExpr {
        val trimmed = path.trim()
        if (!FlutterStateAnalysis.isValidBindingPath(trimmed)) {
            context.report.error(
                FlutterDiagnosticCode.INVALID_BINDING,
                "binding path '$path' is not a valid dotted identifier path",
                node?.id,
            )
            return DartExpr.const("''")
        }
        val root = trimmed.substringBefore('.')
        val rest = trimmed.removePrefix(root)
        val item = currentItem()
        if (item != null && (root == "item" || root == item)) {
            return DartExpr.runtime(item + rest)
        }
        if (root in paramNames) {
            val prefix = if (isStateful) "widget." else ""
            return DartExpr.runtime(prefix + root + rest)
        }
        val local = localFields.firstOrNull { it.name == root }
        if (local != null) {
            return DartExpr.runtime(root + rest)
        }
        return when (context.options.stateStrategy) {
            FlutterStateStrategy.PROVIDER -> {
                markUsesState()
                DartExpr.runtime("state.$trimmed")
            }

            FlutterStateStrategy.VALUE_NOTIFIER -> {
                markUsesState()
                DartExpr.runtime("appState.$root.value$rest")
            }

            FlutterStateStrategy.STATEFUL -> {
                markUsesState()
                DartExpr.runtime(trimmed)
            }

            FlutterStateStrategy.NONE -> {
                val field = context.statePlan.field(root)
                context.report.lossAt(
                    "binding '$path' has no state under the none strategy and was replaced with a placeholder",
                    node?.id,
                )
                DartExpr.const(field?.type?.defaultLiteral ?: "''")
            }
        }
    }

    /**
     * Dart write statement for assigning [valueCode] to the binding
     * [path], used by control change handlers and set actions. Returns
     * null when the binding cannot be written in this scope.
     */
    public fun bindingAssignment(
        path: String,
        valueCode: String,
        node: MtNode? = null,
    ): String? {
        val trimmed = path.trim()
        val root = trimmed.substringBefore('.')
        if (root in paramNames) {
            context.report.lossAt(
                "binding '$path' writes to a component parameter, which is read-only in Flutter",
                node?.id,
            )
            return null
        }
        if (trimmed.contains('.')) {
            context.report.lossAt(
                "binding '$path' writes through a nested path; only the root field setter was generated",
                node?.id,
            )
        }
        return when (context.options.stateStrategy) {
            FlutterStateStrategy.PROVIDER -> {
                markWritesState()
                "context.read<AppState>().${DartNames.setterName(root)}($valueCode);"
            }

            FlutterStateStrategy.VALUE_NOTIFIER -> {
                markWritesState()
                "appState.$root.value = $valueCode;"
            }

            FlutterStateStrategy.STATEFUL -> {
                markWritesState()
                "setState(() { $root = $valueCode; });"
            }

            FlutterStateStrategy.NONE -> {
                context.report.lossAt(
                    "binding '$path' cannot be written under the none strategy",
                    node?.id,
                )
                null
            }
        }
    }

    /**
     * Dart expression for any intermediate value in this scope, resolving
     * bindings and tokens.
     */
    public fun valueExpression(
        value: MtValue,
        node: MtNode? = null,
    ): DartExpr =
        when (value) {
            is MtValue.Binding -> {
                bindingExpression(value.path, node)
            }

            is MtValue.TokenRef -> {
                context.tokenExpression(value.name, node)
            }

            else -> {
                DartExpr(
                    DartLiteral.value(value) { reference ->
                        when (reference) {
                            is MtValue.Binding -> bindingExpression(reference.path, node).code
                            is MtValue.TokenRef -> context.tokenExpression(reference.name, node).code
                            else -> "null"
                        }
                    },
                    isConst = DartLiteral.isConst(value),
                )
            }
        }

    /**
     * Dart string expression for a text bearing prop: literal text stays a
     * literal, bindings become interpolation when the bound value is not
     * already a string, and token references resolve to their text.
     */
    public fun textExpression(
        value: MtValue?,
        node: MtNode? = null,
    ): DartExpr =
        when (value) {
            null -> {
                DartExpr.const("''")
            }

            is MtValue.Text -> {
                DartExpr.const(DartLiteral.string(value.value))
            }

            is MtValue.Number -> {
                DartExpr.const(
                    DartLiteral.string(DartLiteral.number(value.value, forceDouble = false)),
                )
            }

            is MtValue.Bool -> {
                DartExpr.const(DartLiteral.string(value.value.toString()))
            }

            is MtValue.Binding -> {
                val root = value.path.substringBefore('.')
                val field = context.statePlan.field(root)
                val read = bindingExpression(value.path, node)
                if (field == null ||
                    field.type == FlutterStateType.STRING ||
                    root in paramNames
                ) {
                    read
                } else {
                    DartExpr.runtime("'\${${read.code}}'")
                }
            }

            is MtValue.TokenRef -> {
                val tokenValue = context.document.theme.tokens[value.name]
                if (tokenValue is MtValue.Text) {
                    DartExpr.const(DartLiteral.string(tokenValue.value))
                } else {
                    DartExpr.runtime("AppTokens.${DartNames.identifier(value.name)}.toString()")
                }
            }

            else -> {
                DartExpr.const(DartLiteral.string(describeValue(value)))
            }
        }
}
