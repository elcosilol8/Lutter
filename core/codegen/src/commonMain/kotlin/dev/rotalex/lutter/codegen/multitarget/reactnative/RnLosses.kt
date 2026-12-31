package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Declared fidelity losses and validation for the React Native backend.
 *
 * Every approximation the emitters make is named here per node kind and
 * per prop, and structural problems become diagnostics instead of
 * silently generating broken TypeScript.
 */
internal object RnLosses {
    /** Node kinds this backend knows how to emit. */
    val knownKinds: Set<String> =
        setOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    /** Props understood by at least one emitter. */
    val knownProps: Set<String> =
        setOf(
            "text",
            "label",
            "placeholder",
            "color",
            "background",
            "backgroundColor",
            "fontSize",
            "fontWeight",
            "fontStyle",
            "fontFamily",
            "lineHeight",
            "letterSpacing",
            "textAlign",
            "textDecoration",
            "padding",
            "margin",
            "gap",
            "spacing",
            "width",
            "height",
            "minWidth",
            "maxWidth",
            "minHeight",
            "maxHeight",
            "fillMaxWidth",
            "fillMaxHeight",
            "flex",
            "aspectRatio",
            "alignment",
            "arrangement",
            "alignSelf",
            "wrap",
            "cornerRadius",
            "elevation",
            "enabled",
            "visible",
            "contentDescription",
            "accessibilityLabel",
            "accessibilityHint",
            "hint",
            "accessible",
            "accessibilityHidden",
            "liveRegion",
            "testId",
            "testID",
            "onClick",
            "onPress",
            "onLongPress",
            "onClose",
            "onSubmit",
            "onBack",
            "route",
            "src",
            "source",
            "uri",
            "url",
            "icon",
            "iconSize",
            "checked",
            "selected",
            "value",
            "min",
            "max",
            "step",
            "title",
            "subtitle",
            "description",
            "name",
            "component",
            "condition",
            "items",
            "data",
            "itemName",
            "item",
            "key",
            "keyProp",
            "columns",
            "horizontal",
            "vertical",
            "thickness",
            "size",
            "count",
            "indeterminate",
            "progress",
            "busy",
            "expanded",
            "position",
            "top",
            "right",
            "bottom",
            "left",
            "zIndex",
            "rotate",
            "scale",
            "scaleX",
            "scaleY",
            "translateX",
            "translateY",
            "opacity",
            "overflow",
            "borderWidth",
            "borderColor",
            "borderStyle",
            "keyboardType",
            "inputType",
            "secure",
            "obscureText",
            "autoCapitalize",
            "multiline",
            "lines",
            "maxLength",
            "maxLines",
            "numberOfLines",
            "selectable",
            "error",
            "errorText",
            "supportingText",
            "resizeMode",
            "contentScale",
            "showBack",
            "tabs",
            "selectedIndex",
            "open",
            "animation",
            "closeLabel",
            "labelFirst",
            "fill",
            "nestedScroll",
            "separatorHeight",
        )

    /** Declared loss text for a node kind. */
    fun lossForKind(kind: String): String? =
        when (kind) {
            "Column" -> {
                "Column spacing uses flexbox gap, available from React Native 0.71; older versions " +
                    "need margins."
            }

            "Row" -> {
                "Row wrapping uses flexWrap; baseline alignment is approximated by flexbox alignItems."
            }

            "Box" -> {
                "Box overlay order follows document order; there is no explicit z-order beyond zIndex props."
            }

            "Text" -> {
                "Text has no rich spans; mixed inline styles need nested Text elements authored manually."
            }

            "Button" -> {
                "Button ripple and elevation states are approximated with Pressable opacity feedback."
            }

            "Image" -> {
                "Image caching, placeholders and progressive loading are not generated; add a " +
                    "dedicated image library if needed."
            }

            "Icon" -> {
                "Icons require react-native-vector-icons and native font linking; names are mapped to " +
                    "the Material set."
            }

            "TextField" -> {
                "TextField floating labels, helper text animation and input masking are not generated."
            }

            "Switch" -> {
                "Switch colors follow platform rendering; thumb and track sizing cannot be customized on iOS."
            }

            "Checkbox" -> {
                "Checkbox is a custom Pressable box; indeterminate state is not rendered."
            }

            "Slider" -> {
                "Slider requires @react-native-community/slider, an extra native dependency."
            }

            "Card" -> {
                "Card elevation shadow differs between iOS shadow props and Android elevation."
            }

            "List" -> {
                "List virtualization only applies to data-driven lists; static rows render eagerly."
            }

            "ListItem" -> {
                "ListItem swipe actions and dividers between rows are not generated."
            }

            "TopBar" -> {
                "TopBar is an in-screen view; the native stack header is hidden when a TopBar exists."
            }

            "BottomBar" -> {
                "BottomBar is an in-screen control, not a React Navigation tab navigator; state " +
                    "resets per screen."
            }

            "Tabs" -> {
                "Tabs are in-screen state, not a material top tab navigator; swipe between panels is " +
                    "not generated."
            }

            "Chip" -> {
                "Chip delete affordance and avatar slot are not generated."
            }

            "Fab" -> {
                "Fab is absolutely positioned in its parent and does not float above navigation chrome."
            }

            "Dialog" -> {
                "Dialog uses the core Modal; backdrop press-to-dismiss and focus trapping are not generated."
            }

            "Spacer" -> {
                "Spacer is a fixed View; flexible spacing uses flex only when fill is set."
            }

            "Divider" -> {
                "Divider insets need a wrapping View; margin applies on all sides."
            }

            "Progress" -> {
                "Progress animation between values is not generated; the bar jumps to the new width."
            }

            "Avatar" -> {
                "Avatar image fallback on load error is not generated; initials show only without a source."
            }

            "Badge" -> {
                "Badge does not anchor to another element automatically; position it inside a relative parent."
            }

            "Scaffold" -> {
                "Scaffold safe-area handling uses SafeAreaView, which only insets on iOS; Android " +
                    "needs manual padding."
            }

            "Scroll" -> {
                "Scroll pull-to-refresh, scrollbars styling and paging are not generated."
            }

            "Grid" -> {
                "Grid is approximated with flexWrap and percentage cells; masonry and spanning are not supported."
            }

            "ComponentInstance" -> {
                "ComponentInstance prop types are checked only when the component exists " +
                    "in the document."
            }

            "Conditional" -> {
                "Conditional branches mount and unmount; exit animations are not generated."
            }

            "Repeat" -> {
                "Repeat renders eagerly with Array.map; large collections should use a data-driven " +
                    "List instead."
            }

            else -> {
                "Kind '$kind' has no React Native mapping and renders as a labelled View."
            }
        }

    /** Prop names that satisfy a kind's required content. */
    fun requiredProps(kind: String): List<String> =
        when (kind) {
            "Text" -> listOf("text", "label")
            "Button" -> listOf("label", "text")
            "Image" -> listOf("src", "source")
            "Icon" -> listOf("icon", "name")
            "TextField" -> listOf("placeholder", "label")
            "ComponentInstance" -> listOf("component", "name")
            "Repeat" -> listOf("items", "data")
            "Conditional" -> listOf("condition", "visible")
            "Avatar" -> listOf("src", "label", "name")
            "Badge" -> listOf("text", "label", "value", "count")
            "Slider" -> listOf()
            "Switch" -> listOf()
            "Checkbox" -> listOf()
            else -> emptyList()
        }

    /** Losses for individual props that cannot map exactly. */
    fun propLosses(node: MtNode): List<String> {
        val losses = mutableListOf<String>()
        for (prop in node.props) {
            when (prop.name) {
                "elevation" -> {
                    losses += "Elevation on ${node.id.value} maps to " +
                        "Android elevation plus iOS shadow props, which render differently."
                }

                "cornerRadius" -> {
                    if (node.kind == "Text") {
                        losses += "cornerRadius on Text ${node.id.value} needs " +
                            "overflow hidden on a wrapping View in React Native."
                    }
                }

                "fontFamily" -> {
                    losses += "fontFamily on ${node.id.value} must be " +
                        "bundled and linked natively; it is not loaded by generated code."
                }

                "arrangement" -> {
                    val value = RnValue.textOrNull(prop.value)?.lowercase().orEmpty()
                    if (value.contains("space")) {
                        losses += "Arrangement '$value' on ${node.id.value} distributes " +
                            "free space only when the container has a fixed main-axis size."
                    }
                }

                "visible" -> {
                    if (prop.value is MtValue.Binding) {
                        losses += "Bound visibility on ${node.id.value} unmounts the " +
                            "subtree instead of hiding it, losing local state."
                    }
                }
            }
            if (prop.name !in knownProps) {
                losses += "Prop '${prop.name}' on ${node.kind} ${node.id.value} " +
                    "is not mapped to React Native and was dropped."
            }
        }
        RnAccessibility.touchTargetLoss(node)?.let { losses += it }
        return losses
    }

    /** All declared losses for a document, deduplicated and sorted. */
    fun documentLosses(document: MtDocument): List<String> {
        val losses = mutableListOf<String>()
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        val kindsPresent = mutableSetOf<String>()
        for (root in roots) {
            for (node in RnImports.walk(root)) {
                kindsPresent += node.kind
                losses += propLosses(node)
            }
        }
        for (kind in kindsPresent.sorted()) {
            lossForKind(kind)?.let { losses += it }
        }
        if (document.screens.size > 1) {
            losses += "Navigation uses a native stack; tab and drawer " +
                "navigators are not generated from screen structure."
        }
        if (document.resources.isNotEmpty()) {
            losses += "Document resources are listed in the README but not " +
                "copied into the React Native project; bundle them manually."
        }
        return losses.distinct().sorted()
    }

    /** Structural validation producing diagnostics. */
    fun validate(document: MtDocument): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        if (document.screens.isEmpty()) {
            diagnostics +=
                MtDiagnostic(
                    "RN_NO_SCREENS",
                    "warning",
                    "Document has no screens; a placeholder screen was generated.",
                )
        }
        val screenNames = mutableSetOf<String>()
        for (screen in document.screens) {
            val component = RnNames.screenComponent(screen.name)
            if (!screenNames.add(component)) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_DUPLICATE_SCREEN",
                        "error",
                        "Duplicate screen component name '$component'.",
                    )
            }
            if (screen.route.isNotBlank() && !screen.route.startsWith("/")) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_ROUTE_FORMAT",
                        "info",
                        "Route '${screen.route}' for screen '${screen.name}' is " +
                            "treated as a deep-link path.",
                    )
            }
        }
        val routes = document.screens.map { RnNavigation.linkPath(it) }
        for (route in routes.groupBy { it }.filterValues { it.size > 1 }.keys) {
            diagnostics +=
                MtDiagnostic(
                    "RN_DUPLICATE_ROUTE",
                    "error",
                    "Duplicate deep-link path '$route'.",
                )
        }
        val componentNames = mutableSetOf<String>()
        for (component in document.components) {
            val name = RnNames.pascal(component.name)
            if (!componentNames.add(name)) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_DUPLICATE_COMPONENT",
                        "error",
                        "Duplicate component name '$name'.",
                    )
            }
            val paramNames = mutableSetOf<String>()
            for (param in component.params) {
                if (!paramNames.add(RnNames.identifier(param.name))) {
                    diagnostics +=
                        MtDiagnostic(
                            "RN_DUPLICATE_PARAM",
                            "error",
                            "Duplicate param '${param.name}' on component '${component.name}'.",
                        )
                }
            }
        }
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        for (root in roots) {
            diagnostics += validateTree(root, document)
        }
        val referenced = roots.flatMap { RnTheme.referencedTokens(it) }.toSet()
        for (missing in RnTheme.missingTokens(document.theme, referenced)) {
            diagnostics +=
                MtDiagnostic(
                    "RN_TOKEN_MISSING",
                    "warning",
                    "Theme token '$missing' is referenced but not defined; " +
                        "the generated theme will not contain it.",
                )
        }
        return diagnostics
    }

    /** Validates one node tree. */
    fun validateTree(
        root: MtNode,
        document: MtDocument,
    ): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        val ids = mutableSetOf<String>()
        for (node in RnImports.walk(root)) {
            if (!ids.add(node.id.value)) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_DUPLICATE_ID",
                        "warning",
                        "Duplicate node id '${node.id.value}' in one tree; " +
                            "style and state names were deduplicated.",
                        node.id,
                    )
            }
            if (node.kind !in knownKinds) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_UNKNOWN_KIND",
                        "warning",
                        "Unknown node kind '${node.kind}'.",
                        node.id,
                    )
            }
            val required = requiredProps(node.kind)
            if (required.isNotEmpty() &&
                required.none { node.prop(it) != null } &&
                node.children.isEmpty()
            ) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_REQUIRED_PROP",
                        "warning",
                        "${node.kind} ${node.id.value} is missing one of " +
                            required.joinToString(", ") + ".",
                        node.id,
                    )
            }
            diagnostics += validateNodeValues(node)
            if (node.kind == "ComponentInstance") {
                val name = RnValue.nodeText(node, "component", "name")
                val known =
                    document.components.any {
                        RnNames.pascal(it.name) == RnNames.pascal(name)
                    }
                if (name.isNotEmpty() && !known) {
                    diagnostics +=
                        MtDiagnostic(
                            "RN_COMPONENT_UNKNOWN",
                            "warning",
                            "ComponentInstance references unknown component '$name'.",
                            node.id,
                        )
                }
            }
        }
        return diagnostics
    }

    /** Value-level checks for one node. */
    fun validateNodeValues(node: MtNode): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        val min = RnValue.numberOrNull(node.prop("min"))
        val max = RnValue.numberOrNull(node.prop("max"))
        if (min != null && max != null && max <= min) {
            diagnostics +=
                MtDiagnostic(
                    "RN_RANGE",
                    "error",
                    "${node.kind} ${node.id.value} has max <= min.",
                    node.id,
                )
        }
        val opacity = RnValue.numberOrNull(node.prop("opacity"))
        if (opacity != null && (opacity < 0.0 || opacity > 1.0)) {
            diagnostics +=
                MtDiagnostic(
                    "RN_OPACITY",
                    "warning",
                    "Opacity $opacity on ${node.id.value} was clamped to 0..1.",
                    node.id,
                )
        }
        val columns = RnValue.numberOrNull(node.prop("columns"))
        if (node.kind == "Grid" && columns != null && (columns < 1.0 || columns > 12.0)) {
            diagnostics +=
                MtDiagnostic(
                    "RN_GRID_COLUMNS",
                    "warning",
                    "Grid ${node.id.value} columns $columns was clamped to 1..12.",
                    node.id,
                )
        }
        for (prop in node.props) {
            val binding = prop.value as? MtValue.Binding
            if (binding != null && !RnValue.isSimpleBinding(binding.path)) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_BINDING",
                        "warning",
                        "Binding '${binding.path}' on ${node.id.value} is not a " +
                            "simple member path and was sanitized.",
                        node.id,
                    )
            }
            val color = prop.value as? MtValue.Color
            if (color != null && RnValue.colorAlpha(color.argb) == 0.0) {
                diagnostics +=
                    MtDiagnostic(
                        "RN_COLOR_TRANSPARENT",
                        "info",
                        "Color on ${node.id.value} is fully transparent.",
                        node.id,
                    )
            }
        }
        return diagnostics
    }
}
