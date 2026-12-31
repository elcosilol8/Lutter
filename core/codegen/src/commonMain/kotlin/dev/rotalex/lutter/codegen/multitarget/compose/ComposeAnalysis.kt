
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Diagnostics and declared losses for the Compose backend.
 *
 * Result of analyzing a document for the Compose backend.
 */
internal data class ComposeAnalysis(
    val diagnostics: List<MtDiagnostic>,
    val losses: List<String>,
)

/**
 * Analyzes a document before generation.
 *
 * Diagnostics flag malformed input that still generates placeholder output.
 * Losses declare every place where Compose output approximates the IR, so
 * callers can surface them instead of discovering drift visually.
 */
internal fun analyzeComposeDocument(
    document: MtDocument,
    options: ComposeBackendOptions,
): ComposeAnalysis {
    val diagnostics = mutableListOf<MtDiagnostic>()
    val losses = linkedSetOf<String>()
    for (problem in options.validationProblems()) {
        diagnostics.add(MtDiagnostic("compose.options", "warning", problem))
    }
    if (document.screens.isEmpty()) {
        diagnostics.add(
            MtDiagnostic("compose.noScreens", "warning", "Document has no screens to generate"),
        )
    }
    val screenNames = mutableSetOf<String>()
    val routes = mutableSetOf<String>()
    for (screen in document.screens) {
        if (!screenNames.add(composePascalCase(screen.name))) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.duplicateScreen",
                    "error",
                    "Duplicate screen name " + screen.name,
                ),
            )
        }
        val route = composeScreenRoute(screen)
        if (!routes.add(route)) {
            diagnostics.add(
                MtDiagnostic("compose.duplicateRoute", "error", "Duplicate route $route"),
            )
        }
        if (route.contains(' ')) {
            diagnostics.add(
                MtDiagnostic("compose.routeSpaces", "warning", "Route contains spaces: $route"),
            )
        }
        analyzeComposeTree(document, screen.root, diagnostics, losses)
    }
    val componentNames = mutableSetOf<String>()
    for (component in document.components) {
        if (!componentNames.add(composePascalCase(component.name))) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.duplicateComponent",
                    "error",
                    "Duplicate component name " + component.name,
                ),
            )
        }
        val paramNames = mutableSetOf<String>()
        for (param in component.params) {
            if (!paramNames.add(param.name)) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.duplicateParam",
                        "error",
                        "Duplicate parameter " + param.name + " in " + component.name,
                    ),
                )
            }
            if (param.required && param.default != null) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.requiredWithDefault",
                        "warning",
                        "Parameter " + param.name + " is required but declares a default",
                    ),
                )
            }
        }
        analyzeComposeTree(document, component.root, diagnostics, losses)
    }
    analyzeComposeTheme(document, diagnostics, losses)
    analyzeComposeResources(document, diagnostics, losses)
    if (options.adaptiveWindowClasses) {
        losses.add("Adaptive window size classes are not generated; layouts use fixed arrangements")
    }
    if (!options.generateState) {
        losses.add("State generation is disabled; bindings resolve to bare field names")
    }
    if (!options.useNavigationCompose && options.generateNavigation && document.screens.size > 1) {
        losses.add("Navigation uses a when based host without back stack or deep links")
    }
    return ComposeAnalysis(diagnostics, losses.toList())
}

/** Walks one node tree collecting diagnostics and losses. */
internal fun analyzeComposeTree(
    document: MtDocument,
    root: MtNode,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val seenIds = mutableSetOf<String>()

    fun visit(
        node: MtNode,
        parentKind: String?,
    ) {
        if (!seenIds.add(node.id.value)) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.duplicateNodeId",
                    "warning",
                    "Duplicate node id " + node.id.value,
                    node.id,
                ),
            )
        }
        val spec = composeNodeSpec(node.kind)
        if (spec == null) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.unknownKind",
                    "error",
                    "Unknown node kind " + node.kind + " generated as an empty box",
                    node.id,
                ),
            )
            losses.add("Unknown node kind " + node.kind + " is generated as an empty box")
        }
        if (spec != null && !spec.container && node.children.isNotEmpty()) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.leafChildren",
                    "warning",
                    node.kind + " does not accept children; they are ignored",
                    node.id,
                ),
            )
            losses.add("Children of leaf node " + node.kind + " are not generated")
        }
        for (prop in node.props) {
            if (!composeIsKnownProp(prop.name)) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.unknownProp",
                        "warning",
                        "Unknown property " + prop.name + " on " + node.kind,
                        node.id,
                    ),
                )
            }
            val value = prop.value
            if (value is MtValue.Binding && !composeIsValidBindingPath(value.path)) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.invalidBinding",
                        "error",
                        "Invalid binding path " + value.path,
                        node.id,
                    ),
                )
            }
            if (value is MtValue.TokenRef &&
                document.theme.tokens[value.name] == null &&
                composeColorRole(value.name) == null &&
                composeTypographyRole(value.name) == null &&
                composeShapeRole(value.name) == null
            ) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.unknownToken",
                        "warning",
                        "Token " + value.name + " is not declared in the theme",
                        node.id,
                    ),
                )
            }
        }
        analyzeComposeNode(document, node, parentKind, diagnostics, losses)
        for (child in node.children) visit(child, node.kind)
    }
    visit(root, null)
}

/** Per kind diagnostics and loss rules. */
internal fun analyzeComposeNode(
    document: MtDocument,
    node: MtNode,
    parentKind: String?,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    if (node.prop("margin") != null) {
        losses.add("Margin on " + node.kind + " is approximated with outer padding")
    }
    val elevation = node.composeNumberProp("elevation")
    if (elevation != null && node.kind !in setOf("Card", "Fab", "Button")) {
        losses.add("Elevation on " + node.kind + " becomes a shadow without tonal overlay")
    }
    if (node.prop("cornerRadius") != null && node.kind in setOf("Text", "Row", "Column")) {
        losses.add("Corner radius on " + node.kind + " only clips; content is not reshaped")
    }
    for (name in listOf("width", "height", "padding", "gap", "fontSize")) {
        val value = node.composeNumberProp(name)
        if (value != null && value < 0) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.negativeDimension",
                    "error",
                    "Negative $name on " + node.kind,
                    node.id,
                ),
            )
        }
    }
    val alpha = node.composeNumberProp("alpha")
    if (alpha != null && (alpha < 0.0 || alpha > 1.0)) {
        diagnostics.add(
            MtDiagnostic("compose.alphaRange", "warning", "Alpha outside 0..1 is clamped", node.id),
        )
    }
    when (node.kind) {
        "Text" -> {
            if (node.composeFirstText("text", "label") == null &&
                node.prop("text") !is MtValue.Binding &&
                node.prop("value") !is MtValue.Binding
            ) {
                diagnostics.add(
                    MtDiagnostic("compose.emptyText", "warning", "Text node has no text", node.id),
                )
            }
        }

        "Image", "Avatar" -> {
            val src = node.composeFirstText("src", "image")
            if (src == null && node.prop("src") !is MtValue.Binding && node.kind == "Image") {
                diagnostics.add(
                    MtDiagnostic("compose.missingSrc", "warning", "Image has no source", node.id),
                )
            }
            if (src != null && composeIsRemoteSource(src)) {
                losses.add("Remote image $src becomes a placeholder; add an image loading library")
            }
            if (node.kind == "Avatar" && src != null && composeIsRemoteSource(src)) {
                losses.add("Remote avatar image falls back to initials")
            }
        }

        "Icon" -> {
            val icon = node.composeFirstText("icon", "name", "src")
            if (icon == null) {
                diagnostics.add(
                    MtDiagnostic("compose.missingIcon", "warning", "Icon has no icon name", node.id),
                )
            } else if (composeIconExpression(icon) == null) {
                losses.add("Icon $icon is not in the Material catalog and becomes Info")
            }
        }

        "Slider", "Progress" -> {
            val min = node.composeNumberProp("min") ?: 0.0
            val max = node.composeNumberProp("max") ?: 1.0
            if (max <= min) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.invalidRange",
                        "error",
                        node.kind + " max must be greater than min",
                        node.id,
                    ),
                )
            }
            val value = node.composeNumberProp("value")
            if (value != null && (value < min || value > max)) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.valueOutOfRange",
                        "warning",
                        node.kind + " value is outside its range",
                        node.id,
                    ),
                )
            }
        }

        "ComponentInstance" -> {
            val reference = node.composeFirstText("component", "name", "text")
            val component =
                document.components.firstOrNull {
                    it.name == reference || it.id.value == reference
                }
            if (reference == null || component == null) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.unknownComponent",
                        "error",
                        "Component instance references unknown component " + (reference ?: ""),
                        node.id,
                    ),
                )
                losses.add("Unknown component instance generates a call to a missing composable")
            } else {
                val declared = component.params.map { it.name }.toSet()
                for (prop in node.props) {
                    if (prop.name !in declared &&
                        prop.name !in composeInstanceReservedProps &&
                        composeIsKnownProp(prop.name)
                    ) {
                        losses.add(
                            "Property " + prop.name + " is not a parameter of " +
                                component.name + " and is dropped",
                        )
                    }
                }
            }
        }

        "Conditional" -> {
            if (node.prop("condition") == null && node.prop("visible") == null) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.missingCondition",
                        "warning",
                        "Conditional has no condition and always shows",
                        node.id,
                    ),
                )
            }
            val condition = node.prop("condition")
            if (condition is MtValue.Text && !composeIsValidBindingPath(condition.value)) {
                losses.add("Free form condition text becomes a non-empty string check")
            }
        }

        "Repeat", "List", "Grid" -> {
            if (node.prop("items") == null && node.children.isEmpty()) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.missingItems",
                        "warning",
                        node.kind + " has neither items nor children",
                        node.id,
                    ),
                )
            }
            if (node.prop("items") is MtValue.Binding &&
                node.composeFirstText("itemKey") == null &&
                node.kind == "Repeat"
            ) {
                losses.add("Repeat without itemKey cannot preserve item identity across updates")
            }
            if (node.kind == "Grid" && node.prop("span") != null) {
                losses.add("Grid item spans are not generated")
            }
        }

        "Tabs" -> {
            if (composeBarItems(node).isEmpty()) {
                diagnostics.add(
                    MtDiagnostic("compose.emptyTabs", "warning", "Tabs has no tab items", node.id),
                )
            }
            if (node.children.any { it.slot == "panel" || it.slot == "content" } &&
                node.children.none { it.slot == null }
            ) {
                losses.add("Tab panels without tab items are not generated")
            }
        }

        "BottomBar" -> {
            val count = composeBarItems(node).size
            if (count in 1..2 || count > 5) {
                losses.add("Bottom navigation with $count items deviates from Material guidance")
            }
        }

        "Dialog" -> {
            if (node.prop("visible") !is MtValue.Binding) {
                losses.add("Dialog visibility is local state; hoist it to control the dialog")
            }
        }

        "Scaffold" -> {
            val slots = node.children.mapNotNull { it.slot }.toSet()
            val unknown = slots - setOf("topBar", "bottomBar", "fab", "content")
            if (unknown.isNotEmpty()) {
                diagnostics.add(
                    MtDiagnostic(
                        "compose.unknownSlot",
                        "warning",
                        "Unknown scaffold slots " + unknown.joinToString(", "),
                        node.id,
                    ),
                )
            }
        }

        "Badge" -> {
            val count = node.composeNumberProp("count")?.toInt()
            if (count != null && count > 99) {
                losses.add("Badge counts above 99 are shown as 99+")
            }
        }

        "TextField" -> {
            val inputType = node.composeFirstText("inputType")
            if (inputType != null && composeKeyboardTypes[composeCatalogKey(inputType)] == null) {
                losses.add("Input type $inputType has no Compose keyboard mapping")
            }
        }

        else -> {
            Unit
        }
    }
    if (parentKind == "Scaffold" && node.slot == null && node.kind in setOf("TopBar", "BottomBar", "Fab")) {
        losses.add(node.kind + " inside Scaffold without a slot is treated as content")
    }
    val route = node.composeFirstText("route")
    if (route != null &&
        document.screens.none { composeScreenRoute(it) == route.trim('/') } &&
        route != "back"
    ) {
        diagnostics.add(
            MtDiagnostic(
                "compose.unknownRoute",
                "warning",
                "Route $route does not match any screen",
                node.id,
            ),
        )
    }
    val action = node.composeFirstText("onClick")
    if (action != null && !composeIsValidBindingPath(action)) {
        diagnostics.add(
            MtDiagnostic(
                "compose.invalidAction",
                "warning",
                "Action name $action is not a valid identifier",
                node.id,
            ),
        )
    }
}

/** Theme level diagnostics and losses. */
internal fun analyzeComposeTheme(
    document: MtDocument,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val hasDark =
        document.theme.tokens.keys
            .any { composeIsDarkToken(it) }
    val hasLight =
        document.theme.tokens.keys
            .any { composeIsLightToken(it) }
    if (document.theme.tokens.isNotEmpty() && !hasDark && !hasLight) {
        losses.add("Theme tokens are shared by light and dark schemes; scope tokens to split them")
    }
    for ((name, value) in document.theme.tokens) {
        if (value is MtValue.Color && composeArgbAlpha(value.argb) in 1L..254L) {
            losses.add("Token $name carries alpha; Material color roles expect opaque colors")
        }
        if (composeTokenKind(name, value) == ComposeTokenKind.OTHER) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.unsupportedToken",
                    "warning",
                    "Token $name has an unsupported value and is skipped",
                ),
            )
        }
    }
}

/** Resource level diagnostics and losses. */
internal fun analyzeComposeResources(
    document: MtDocument,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val names = mutableSetOf<String>()
    for (resource in document.resources) {
        val key = resource.kind + ":" + composeSnakeCase(resource.name)
        if (!names.add(key)) {
            diagnostics.add(
                MtDiagnostic(
                    "compose.duplicateResource",
                    "warning",
                    "Duplicate resource " + resource.name,
                ),
            )
        }
        if (resource.kind !in setOf("string", "text", "label", "image", "drawable", "icon", "font", "fontFamily")) {
            losses.add("Resource kind " + resource.kind + " is not generated for Compose")
        }
    }
}
