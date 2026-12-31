package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Declared fidelity losses and validation for the React web backend.
 */
internal object RwLosses {
    /** Node kinds this backend emits. */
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
            "ariaLabel",
            "alt",
            "decorative",
            "liveRegion",
            "testId",
            "testID",
            "onClick",
            "onPress",
            "onClose",
            "onSubmit",
            "route",
            "href",
            "src",
            "source",
            "uri",
            "url",
            "icon",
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
            "autoComplete",
            "autocomplete",
            "multiline",
            "lines",
            "maxLength",
            "maxLines",
            "numberOfLines",
            "error",
            "errorText",
            "supportingText",
            "hint",
            "resizeMode",
            "contentScale",
            "eager",
            "submit",
            "required",
            "tabs",
            "selectedIndex",
            "open",
            "closeLabel",
            "labelFirst",
            "fill",
            "ordered",
            "actionLabel",
            "variant",
            "style",
            "textStyle",
            "cursor",
        )

    /** Declared loss text per kind. */
    fun lossForKind(kind: String): String? =
        when (kind) {
            "Column" -> {
                "Column has no intrinsic semantics; labelled columns become sections, others plain divs."
            }

            "Row" -> {
                "Row layout is flexbox; baseline alignment across wrapped rows is approximated."
            }

            "Box" -> {
                "Box overlay order follows document order; explicit stacking needs zIndex props."
            }

            "Text" -> {
                "Text heading level is inferred from variant or font size and may not match the document outline."
            }

            "Button" -> {
                "Button elevation and ripple feedback are approximated with hover and active " +
                    "brightness filters."
            }

            "Image" -> {
                "Image responsive srcset generation is not included; one source is emitted with lazy loading."
            }

            "Icon" -> {
                "Icons render as data-icon placeholder glyphs; wire an SVG icon set for production artwork."
            }

            "TextField" -> {
                "TextField floating labels and input masking are not generated; labels sit above the field."
            }

            "Switch" -> {
                "Switch is a button with the switch role; native checkbox semantics are not used."
            }

            "Checkbox" -> {
                "Checkbox indeterminate state is not rendered by the native input without scripting."
            }

            "Slider" -> {
                "Slider tick marks and value bubble are not generated; aria-valuetext carries the value."
            }

            "Card" -> {
                "Card whole-surface click is an explicit action button to keep nested interactive content valid."
            }

            "List" -> {
                "List windowing for very large collections is not generated; rows render eagerly."
            }

            "ListItem" -> {
                "ListItem swipe actions are not generated on the web."
            }

            "TopBar" -> {
                "TopBar is a header landmark in the page flow, not a fixed app bar, unless position " +
                    "props say so."
            }

            "BottomBar" -> {
                "BottomBar is in-flow navigation, not a fixed tab bar; selection state resets per screen."
            }

            "Tabs" -> {
                "Tabs implement click selection and roving tabindex; arrow-key navigation is not generated."
            }

            "Chip" -> {
                "Chip delete affordance is not generated."
            }

            "Fab" -> {
                "Fab is fixed to the viewport corner and may overlap footers or banners."
            }

            "Dialog" -> {
                "Dialog uses the native dialog element; backdrop click dismissal is not generated."
            }

            "Spacer" -> {
                "Spacer is a fixed div; prefer gap or margin in authored layouts."
            }

            "Divider" -> {
                "Divider is an hr element; inset variants need margin props."
            }

            "Progress" -> {
                "Progress styling follows the browser accent color; custom track shapes are not generated."
            }

            "Avatar" -> {
                "Avatar image error fallback to initials is not generated."
            }

            "Badge" -> {
                "Badge does not anchor to another element automatically; position it inside a relative parent."
            }

            "Scaffold" -> {
                "Scaffold landmarks assume one main per screen; nested scaffolds duplicate landmarks."
            }

            "Scroll" -> {
                "Scroll regions are focusable divs; custom scrollbar styling is not generated."
            }

            "Grid" -> {
                "Grid collapses to fewer columns at 900px and 560px breakpoints regardless of authored intent."
            }

            "ComponentInstance" -> {
                "ComponentInstance prop types are checked only when the component exists " +
                    "in the document."
            }

            "Conditional" -> {
                "Conditional branches mount and unmount; exit animations are not generated."
            }

            "Repeat" -> {
                "Repeat renders eagerly with Array.map; large collections should paginate or virtualize."
            }

            else -> {
                "Kind '$kind' has no React web mapping and renders as a section."
            }
        }

    /** Props satisfying a kind's required content. */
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
            else -> emptyList()
        }

    /** Losses for individual props. */
    fun propLosses(node: MtNode): List<String> {
        val losses = mutableListOf<String>()
        for (prop in node.props) {
            when (prop.name) {
                "elevation" -> {
                    losses += "Elevation on ${node.id.value} maps to " +
                        "a single box-shadow; layered material shadows are approximated."
                }

                "fontFamily" -> {
                    losses += "fontFamily on ${node.id.value} is " +
                        "referenced by name only; web font loading is not generated."
                }

                "visible" -> {
                    if (prop.value is MtValue.Binding) {
                        losses += "Bound visibility on ${node.id.value} unmounts " +
                            "the subtree instead of hiding it, losing local state."
                    }
                }

                "width", "height" -> {
                    val number = RwValue.numberOrNull(prop.value)
                    if (number != null && number > 1200.0) {
                        losses += "Fixed ${prop.name} ${RwFormat.number(number)}px on " +
                            "${node.id.value} may overflow small viewports."
                    }
                }
            }
            if (prop.name !in knownProps) {
                losses += "Prop '${prop.name}' on ${node.kind} ${node.id.value} " +
                    "is not mapped to React web and was dropped."
            }
        }
        return losses
    }

    /** All declared losses for a document. */
    fun documentLosses(document: MtDocument): List<String> {
        val losses = mutableListOf<String>()
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        val kinds = mutableSetOf<String>()
        for (root in roots) {
            for (node in RwImports.walk(root)) {
                kinds += node.kind
                losses += propLosses(node)
            }
        }
        for (kind in kinds.sorted()) lossForKind(kind)?.let { losses += it }
        losses += "Server-side rendering and hydration are not generated; " +
            "the app is a client-rendered Vite project."
        if (document.resources.isNotEmpty()) {
            losses += "Document resources are listed in the README but not " +
                "copied into the web project; place them under public/ manually."
        }
        return losses.distinct().sorted()
    }

    /** Structural validation. */
    fun validate(document: MtDocument): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        if (document.screens.isEmpty()) {
            diagnostics +=
                MtDiagnostic(
                    "RW_NO_SCREENS",
                    "warning",
                    "Document has no screens; a placeholder screen was generated.",
                )
        }
        val screenNames = mutableSetOf<String>()
        for (screen in document.screens) {
            val component = RwNames.screenComponent(screen.name)
            if (!screenNames.add(component)) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_DUPLICATE_SCREEN",
                        "error",
                        "Duplicate screen component name '$component'.",
                    )
            }
        }
        val paths =
            document.screens.map {
                RwNavigation.routerPattern(RwNames.routePath(it.name, it.route))
            }
        for (path in paths.groupBy { it }.filterValues { it.size > 1 }.keys) {
            diagnostics +=
                MtDiagnostic(
                    "RW_DUPLICATE_ROUTE",
                    "error",
                    "Duplicate route path '$path'; later screens received suffixed paths.",
                )
        }
        val componentNames = mutableSetOf<String>()
        for (component in document.components) {
            val name = RwNames.pascal(component.name)
            if (!componentNames.add(name)) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_DUPLICATE_COMPONENT",
                        "error",
                        "Duplicate component name '$name'.",
                    )
            }
            val paramNames = mutableSetOf<String>()
            for (param in component.params) {
                if (!paramNames.add(RwNames.identifier(param.name))) {
                    diagnostics +=
                        MtDiagnostic(
                            "RW_DUPLICATE_PARAM",
                            "error",
                            "Duplicate param '${param.name}' on component '${component.name}'.",
                        )
                }
            }
        }
        val roots =
            document.screens.map { it.root } +
                document.components.map { it.root }
        for (root in roots) diagnostics += validateTree(root, document)
        val referenced = roots.flatMap { RwTheme.referencedTokens(it) }.toSet()
        for (missing in RwTheme.missingTokens(document.theme, referenced)) {
            diagnostics +=
                MtDiagnostic(
                    "RW_TOKEN_MISSING",
                    "warning",
                    "Theme token '$missing' is referenced but not defined as a " +
                        "CSS custom property.",
                )
        }
        return diagnostics
    }

    /** Validates one tree including heading order. */
    fun validateTree(
        root: MtNode,
        document: MtDocument,
    ): List<MtDiagnostic> {
        val diagnostics = mutableListOf<MtDiagnostic>()
        val ids = mutableSetOf<String>()
        var lastHeadingLevel = 0
        for (node in RwImports.walk(root)) {
            if (!ids.add(node.id.value)) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_DUPLICATE_ID",
                        "warning",
                        "Duplicate node id '${node.id.value}' in one tree.",
                        node.id,
                    )
            }
            if (node.kind !in knownKinds) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_UNKNOWN_KIND",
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
                        "RW_REQUIRED_PROP",
                        "warning",
                        "${node.kind} ${node.id.value} is missing one of " +
                            required.joinToString(", ") + ".",
                        node.id,
                    )
            }
            if (node.kind == "Text") {
                val element = RwAccessibility.headingElement(node)
                val level = element.removePrefix("h").toIntOrNull()
                if (level != null) {
                    if (lastHeadingLevel > 0 && level > lastHeadingLevel + 1) {
                        diagnostics +=
                            MtDiagnostic(
                                "RW_HEADING_ORDER",
                                "warning",
                                "Heading level jumps from h$lastHeadingLevel to " +
                                    "h$level at ${node.id.value}.",
                                node.id,
                            )
                    }
                    lastHeadingLevel = level
                }
            }
            if (node.kind == "Image" &&
                RwAccessibility.altFor(node).isEmpty() &&
                !RwValue.nodeBool(node, "decorative", false)
            ) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_IMAGE_ALT",
                        "warning",
                        "Image ${node.id.value} has no alt text.",
                        node.id,
                    )
            }
            diagnostics += validateNodeValues(node)
            if (node.kind == "ComponentInstance") {
                val name = RwValue.nodeText(node, "component", "name")
                val known =
                    document.components.any {
                        RwNames.pascal(it.name) == RwNames.pascal(name)
                    }
                if (name.isNotEmpty() && !known) {
                    diagnostics +=
                        MtDiagnostic(
                            "RW_COMPONENT_UNKNOWN",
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
        val min = RwValue.numberOrNull(node.prop("min"))
        val max = RwValue.numberOrNull(node.prop("max"))
        if (min != null && max != null && max <= min) {
            diagnostics +=
                MtDiagnostic(
                    "RW_RANGE",
                    "error",
                    "${node.kind} ${node.id.value} has max <= min.",
                    node.id,
                )
        }
        val opacity = RwValue.numberOrNull(node.prop("opacity"))
        if (opacity != null && (opacity < 0.0 || opacity > 1.0)) {
            diagnostics +=
                MtDiagnostic(
                    "RW_OPACITY",
                    "warning",
                    "Opacity $opacity on ${node.id.value} was clamped to 0..1.",
                    node.id,
                )
        }
        val columns = RwValue.numberOrNull(node.prop("columns"))
        if (node.kind == "Grid" && columns != null && (columns < 1.0 || columns > 12.0)) {
            diagnostics +=
                MtDiagnostic(
                    "RW_GRID_COLUMNS",
                    "warning",
                    "Grid ${node.id.value} columns $columns was clamped to 1..12.",
                    node.id,
                )
        }
        for (prop in node.props) {
            val binding = prop.value as? MtValue.Binding
            if (binding != null && !RwValue.isSimpleBinding(binding.path)) {
                diagnostics +=
                    MtDiagnostic(
                        "RW_BINDING",
                        "warning",
                        "Binding '${binding.path}' on ${node.id.value} is not a " +
                            "simple member path and was sanitized.",
                        node.id,
                    )
            }
        }
        return diagnostics
    }
}
