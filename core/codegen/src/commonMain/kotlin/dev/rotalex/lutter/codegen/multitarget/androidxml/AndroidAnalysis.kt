
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Diagnostics and declared losses for the Android XML backend.
 *
 * Result of analyzing a document for the Android XML backend.
 */
internal data class AndroidAnalysis(
    val diagnostics: List<MtDiagnostic>,
    val losses: List<String>,
)

/**
 * Analyzes a document before generation.
 *
 * Losses declare every place where Views XML approximates the IR: dynamic
 * behavior that needs the generated binding, placeholder artwork, and layout
 * concepts without a direct Views equivalent.
 */
internal fun analyzeAndroidDocument(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): AndroidAnalysis {
    val diagnostics = mutableListOf<MtDiagnostic>()
    val losses = linkedSetOf<String>()
    for (problem in options.validationProblems()) {
        diagnostics.add(MtDiagnostic("android.options", "warning", problem))
    }
    if (document.screens.isEmpty()) {
        diagnostics.add(
            MtDiagnostic("android.noScreens", "warning", "Document has no screens to generate"),
        )
    }
    val screenNames = mutableSetOf<String>()
    val routes = mutableSetOf<String>()
    for (screen in document.screens) {
        if (!screenNames.add(androidResourceName(screen.name))) {
            diagnostics.add(
                MtDiagnostic(
                    "android.duplicateScreen",
                    "error",
                    "Duplicate screen name " + screen.name,
                ),
            )
        }
        val route = androidScreenRoute(screen)
        if (!routes.add(route)) {
            diagnostics.add(
                MtDiagnostic("android.duplicateRoute", "error", "Duplicate route $route"),
            )
        }
        analyzeAndroidTree(document, screen.root, diagnostics, losses)
    }
    val componentNames = mutableSetOf<String>()
    for (component in document.components) {
        if (!componentNames.add(androidResourceName(component.name))) {
            diagnostics.add(
                MtDiagnostic(
                    "android.duplicateComponent",
                    "error",
                    "Duplicate component name " + component.name,
                ),
            )
        }
        if (component.params.isNotEmpty()) {
            losses.add(
                "Component " + component.name + " parameters cannot be passed through " +
                    "layout includes; bind them in code after inflation",
            )
        }
        analyzeAndroidTree(document, component.root, diagnostics, losses)
    }
    analyzeAndroidTheme(document, diagnostics, losses)
    analyzeAndroidResources(document, diagnostics, losses)
    if (options.generateIconPlaceholders) {
        losses.add("Icon drawables are generated placeholders; replace them with real artwork")
    }
    if (!options.generateBinding) {
        losses.add("Binding generation is disabled; layouts are static without state or events")
    }
    if (options.hostType == AndroidHostType.LAYOUTS_ONLY) {
        losses.add("Layouts only mode generates no activity or fragment hosts")
    }
    return AndroidAnalysis(diagnostics, losses.toList())
}

/** Walks one node tree collecting diagnostics and losses. */
internal fun analyzeAndroidTree(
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
                    "android.duplicateNodeId",
                    "warning",
                    "Duplicate node id " + node.id.value + "; view ids are suffixed",
                    node.id,
                ),
            )
        }
        val spec = androidNodeSpec(node.kind)
        if (spec == null) {
            diagnostics.add(
                MtDiagnostic(
                    "android.unknownKind",
                    "error",
                    "Unknown node kind " + node.kind + " generated as a frame layout",
                    node.id,
                ),
            )
            losses.add("Unknown node kind " + node.kind + " is generated as a frame layout")
        }
        if (spec != null &&
            !spec.container &&
            node.children.isNotEmpty() &&
            node.kind !in setOf("Button", "Fab", "Badge")
        ) {
            diagnostics.add(
                MtDiagnostic(
                    "android.leafChildren",
                    "warning",
                    node.kind + " does not accept children; they are ignored",
                    node.id,
                ),
            )
            losses.add("Children of leaf node " + node.kind + " are not generated")
        }
        for (prop in node.props) {
            if (!androidIsKnownProp(prop.name)) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.unknownProp",
                        "warning",
                        "Unknown property " + prop.name + " on " + node.kind,
                        node.id,
                    ),
                )
            }
            val value = prop.value
            if (value is MtValue.Binding && !androidIsValidBindingPath(value.path)) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.invalidBinding",
                        "error",
                        "Invalid binding path " + value.path,
                        node.id,
                    ),
                )
            }
            if (value is MtValue.TokenRef &&
                document.theme.tokens[value.name] == null &&
                androidThemeAttribute(value.name) == null
            ) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.unknownToken",
                        "warning",
                        "Token " + value.name + " is not declared in the theme",
                        node.id,
                    ),
                )
            }
        }
        analyzeAndroidNode(document, node, parentKind, diagnostics, losses)
        for (child in node.children) visit(child, node.kind)
    }
    visit(root, null)
}

/** Per kind diagnostics and loss rules. */
internal fun analyzeAndroidNode(
    document: MtDocument,
    node: MtNode,
    parentKind: String?,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val gap = node.androidNumberProp("gap")
    if (gap != null && gap > 0 && node.kind in setOf("Row", "Column")) {
        losses.add("Gap in " + node.kind + " becomes margins on children after the first")
    }
    val arrangement = androidCatalogKey(node.androidFirstText("arrangement") ?: "")
    if (arrangement in setOf("spacebetween", "spacearound", "spaceevenly")) {
        losses.add("Arrangement $arrangement becomes weighted spacer views")
    }
    if (node.prop("cornerRadius") != null && node.kind in setOf("Text", "Row", "Column", "Box", "Image")) {
        losses.add("Corner radius on " + node.kind + " needs a background drawable or clipping in code")
    }
    if (node.prop("fillMaxWidth") is MtValue.Number) {
        losses.add("Fractional fillMaxWidth becomes match_parent or wrap_content in Views")
    }
    if (node.prop("fillMaxHeight") is MtValue.Number) {
        losses.add("Fractional fillMaxHeight becomes match_parent or wrap_content in Views")
    }
    if (node.androidNumberProp("rotation") != null || node.androidNumberProp("scale") != null) {
        losses.add("Rotation and scale transforms are applied in code, not in layout XML")
    }
    if (node.androidNumberProp("offsetX") != null || node.androidNumberProp("offsetY") != null) {
        losses.add("Offsets become margins in layout XML")
    }
    for (name in listOf("width", "height", "padding", "gap", "fontSize")) {
        val value = node.androidNumberProp(name)
        if (value != null && value < 0) {
            diagnostics.add(
                MtDiagnostic(
                    "android.negativeDimension",
                    "error",
                    "Negative $name on " + node.kind,
                    node.id,
                ),
            )
        }
    }
    when (node.kind) {
        "Text" -> {
            if (node.androidFirstText("text", "label") == null &&
                node.prop("text") !is MtValue.Binding &&
                node.prop("value") !is MtValue.Binding
            ) {
                diagnostics.add(
                    MtDiagnostic("android.emptyText", "warning", "Text node has no text", node.id),
                )
            }
            val weight = node.androidNumberProp("fontWeight")
            if (weight != null && weight !in listOf(300.0, 400.0, 500.0, 700.0)) {
                losses.add("Font weight $weight is approximated with the nearest font family")
            }
        }

        "Image", "Avatar" -> {
            val src = node.androidFirstText("src", "image")
            if (src == null && node.prop("src") !is MtValue.Binding && node.kind == "Image") {
                diagnostics.add(
                    MtDiagnostic("android.missingSrc", "warning", "Image has no source", node.id),
                )
            }
            if (src != null && androidIsRemoteSource(src)) {
                losses.add("Remote image $src becomes a placeholder; load it with an image library")
            }
            if (node.kind == "Avatar" && src != null && androidIsRemoteSource(src)) {
                losses.add("Remote avatar image falls back to initials")
            }
        }

        "Icon" -> {
            val icon = node.androidFirstText("icon", "name", "src")
            if (icon == null) {
                diagnostics.add(
                    MtDiagnostic("android.missingIcon", "warning", "Icon has no icon name", node.id),
                )
            } else if (!androidIsKnownIcon(icon)) {
                losses.add("Icon $icon is not in the known catalog; a placeholder is generated")
            }
        }

        "Slider", "Progress" -> {
            val min = node.androidNumberProp("min") ?: 0.0
            val max = node.androidNumberProp("max") ?: 1.0
            if (max <= min) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.invalidRange",
                        "error",
                        node.kind + " max must be greater than min",
                        node.id,
                    ),
                )
            }
            if (node.kind == "Progress" && node.prop("value") is MtValue.Binding) {
                losses.add("Bound progress is normalized by the generated binding")
            }
        }

        "ComponentInstance" -> {
            val reference = node.androidFirstText("component", "name", "text")
            val component =
                document.components.firstOrNull {
                    it.name == reference || it.id.value == reference
                }
            if (reference == null || component == null) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.unknownComponent",
                        "error",
                        "Component instance references unknown component " + (reference ?: ""),
                        node.id,
                    ),
                )
                losses.add("Unknown component instance includes a missing layout")
            } else if (node.props.any { it.name in component.params.map { param -> param.name } }) {
                losses.add(
                    "Component instance values for " + component.name +
                        " are bound in code, not in the include",
                )
            }
            if (node.children.isNotEmpty()) {
                losses.add("Children of a component instance cannot be slotted through an include")
            }
        }

        "Conditional" -> {
            if (node.prop("condition") == null && node.prop("visible") == null) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.missingCondition",
                        "warning",
                        "Conditional has no condition and always shows",
                        node.id,
                    ),
                )
            }
            losses.add("Conditional visibility is toggled by the generated binding")
        }

        "Repeat", "List", "Grid" -> {
            if (node.prop("items") == null && node.children.isEmpty()) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.missingItems",
                        "warning",
                        node.kind + " has neither items nor children",
                        node.id,
                    ),
                )
            }
            if (node.prop("items") != null) {
                losses.add(node.kind + " items are supplied through the generated adapter")
            }
            if (node.kind == "Grid" && node.prop("span") != null) {
                losses.add("Grid item spans need a span size lookup in code")
            }
        }

        "Tabs" -> {
            if (androidBarItems(node).isEmpty()) {
                diagnostics.add(
                    MtDiagnostic("android.emptyTabs", "warning", "Tabs has no tab items", node.id),
                )
            }
            if (node.children.any { it.slot == "panel" }) {
                losses.add("Tab panels need a pager adapter wired in code")
            }
        }

        "BottomBar" -> {
            val count = androidBarItems(node).size
            if (count in 1..2 || count > 5) {
                losses.add("Bottom navigation with $count items deviates from Material guidance")
            }
        }

        "Dialog" -> {
            losses.add("Dialog content is a separate layout shown by the generated binding")
        }

        "Scaffold" -> {
            val slots = node.children.mapNotNull { it.slot }.toSet()
            val unknown = slots - setOf("topBar", "bottomBar", "fab", "content")
            if (unknown.isNotEmpty()) {
                diagnostics.add(
                    MtDiagnostic(
                        "android.unknownSlot",
                        "warning",
                        "Unknown scaffold slots " + unknown.joinToString(", "),
                        node.id,
                    ),
                )
            }
        }

        "Badge" -> {
            val count = node.androidNumberProp("count")?.toInt()
            if (count != null && count > 99) {
                losses.add("Badge counts above 99 are shown as 99+")
            }
            if (node.children.isNotEmpty()) {
                losses.add("Badge overlay position is fixed to the top end corner")
            }
        }

        "TextField" -> {
            val inputType = node.androidFirstText("inputType")
            if (inputType != null && androidInputTypes[androidCatalogKey(inputType)] == null) {
                losses.add("Input type $inputType has no Android input type mapping")
            }
        }

        else -> {
            Unit
        }
    }
    if (parentKind == "Scaffold" &&
        node.slot == null &&
        node.kind in setOf("TopBar", "BottomBar", "Fab")
    ) {
        losses.add(node.kind + " inside Scaffold without a slot is treated as content")
    }
    val route = node.androidFirstText("route")
    if (route != null &&
        document.screens.none { androidScreenRoute(it) == route.trim('/') } &&
        route != "back"
    ) {
        diagnostics.add(
            MtDiagnostic(
                "android.unknownRoute",
                "warning",
                "Route $route does not match any screen",
                node.id,
            ),
        )
    }
}

/** Theme level diagnostics and losses. */
internal fun analyzeAndroidTheme(
    document: MtDocument,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val hasDark =
        document.theme.tokens.keys
            .any { androidIsDarkToken(it) }
    if (document.theme.tokens.isNotEmpty() && !hasDark && !document.theme.dark) {
        losses.add("No dark tokens are declared; night resources reuse the light palette")
    }
    for ((name, value) in document.theme.tokens) {
        if (value is MtValue.Color) {
            val alpha = (value.argb shr 24) and 0xFFL
            if (alpha in 1L..254L) {
                losses.add("Token $name carries alpha; theme colors are expected opaque")
            }
        }
        if (value is MtValue.ListValue || value is MtValue.MapValue) {
            diagnostics.add(
                MtDiagnostic(
                    "android.unsupportedToken",
                    "warning",
                    "Token $name has a composite value and is skipped",
                ),
            )
        }
    }
}

/** Resource level diagnostics and losses. */
internal fun analyzeAndroidResources(
    document: MtDocument,
    diagnostics: MutableList<MtDiagnostic>,
    losses: MutableSet<String>,
) {
    val names = mutableSetOf<String>()
    for (resource in document.resources) {
        val key = resource.kind + ":" + androidResourceName(resource.name)
        if (!names.add(key)) {
            diagnostics.add(
                MtDiagnostic(
                    "android.duplicateResource",
                    "warning",
                    "Duplicate resource " + resource.name,
                ),
            )
        }
        if (resource.kind !in
            setOf(
                "string",
                "text",
                "label",
                "image",
                "drawable",
                "icon",
                "font",
                "fontFamily",
            )
        ) {
            losses.add("Resource kind " + resource.kind + " is not generated for Android XML")
        }
    }
}
